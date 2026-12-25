package com.college26.app.domain

import com.college26.app.data.BellInterval
import com.college26.app.data.Lesson
import com.college26.app.data.ScheduleRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import java.util.Calendar
import java.util.concurrent.TimeUnit

/**
 * Состояние таймера в данный момент.
 */
sealed class TimerState {
    object NoLessonsToday : TimerState()
    data class BeforeLessons(
        val nextLesson: Lesson,
        val secondsUntilStart: Long
    ) : TimerState()
    data class InLesson(
        val lesson: Lesson,
        val secondsRemaining: Long,
        val progressPercent: Float
    ) : TimerState()
    data class InBreak(
        val currentLesson: Lesson,
        val nextLesson: Lesson,
        val secondsRemaining: Long
    ) : TimerState()
    data class AfterLessons(
        val lastLesson: Lesson
    ) : TimerState()
}

/**
 * Движок расписания.
 *
 * Вычисляет текущую пару/перемену/статус на основе РЕАЛЬНОГО системного времени
 * и расписания звонков. Время считается по системным часам телефона — никакого
 * искусственного отсчёта "просто секунд" не используется.
 *
 * Фоновая корутина пересчитывает состояние каждую минуту. При смене системного
 * времени/часового пояса достаточно вызвать {@link #recalculateNow}.
 */
class ScheduleEngine(private val repository: ScheduleRepository) {

    private val _state = MutableStateFlow<TimerState>(TimerState.NoLessonsToday)
    val state: StateFlow<TimerState> = _state.asStateFlow()

    private var job: Job? = null

    /** Запустить фоновый пересчёт (вызвать один раз на生命周期е приложения). */
    fun start() {
        stop()
        job = CoroutineScope(Dispatchers.Default).launch {
            while (isActive) {
                _state.value = calculateAt(System.currentTimeMillis())
                // Спим до начала следующей минуты + небольшое смещение.
                val now = System.currentTimeMillis()
                val nextMinute = ((now / 1000) / 60 + 1) * 60 * 1000
                val sleepMs = (nextMinute - now + 700).coerceAtLeast(1000)
                delay(sleepMs)
            }
        }
    }

    /** Остановить фоновый пересчёт. */
    fun stop() {
        job?.cancel()
        job = null
    }

    /** Принудительный пересчёт (вызывается при смене времени/часового пояса). */
    fun recalculateNow() {
        _state.value = calculateAt(System.currentTimeMillis())
    }

    private fun calculateAt(nowMillis: Long): TimerState {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = nowMillis
        val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
        val nowMinute = calendar.get(Calendar.HOUR_OF_DAY) * 60 + calendar.get(Calendar.MINUTE)

        val lessons = repository.lessonsForDay(dayOfWeek)
        val periods = repository.periodsForDay(dayOfWeek)

        if (lessons.isEmpty() || !repository.isSchoolDay(dayOfWeek)) {
            return TimerState.NoLessonsToday
        }

        // Индекс текущего периода по часам звонков
        val currentPeriodIndex = periods.indexOfFirst { nowMinute >= it.startMinute && nowMinute < it.endMinute }

        if (currentPeriodIndex >= 0) {
            val period = periods[currentPeriodIndex]
            if (!period.isBreak) {
                // Идёт урок
                val lesson = lessons.find { it.periodIndex == period.periodIndex }
                    ?: return TimerState.NoLessonsToday
                val totalSeconds = (period.endMinute - period.startMinute).toLong() * 60
                val elapsedSeconds = (nowMinute - period.startMinute).toLong() * 60
                val remainingSeconds = (totalSeconds - elapsedSeconds).coerceAtLeast(0)
                val progress = if (totalSeconds > 0) (elapsedSeconds.toFloat() / totalSeconds) * 100f else 0f
                return TimerState.InLesson(
                    lesson = lesson,
                    secondsRemaining = remainingSeconds,
                    progressPercent = progress.coerceIn(0f, 100f)
                )
            } else {
                // Перемена
                val currentLesson = lessons.find { it.periodIndex == period.periodIndex }
                val nextLesson = lessons.find { it.periodIndex == period.periodIndex + 1 }
                if (currentLesson == null || nextLesson == null) {
                    return TimerState.NoLessonsToday
                }
                val remainingSeconds = ((period.endMinute - nowMinute).toLong() * 60).coerceAtLeast(0)
                return TimerState.InBreak(
                    currentLesson = currentLesson,
                    nextLesson = nextLesson,
                    secondsRemaining = remainingSeconds
                )
            }
        }

        // Не внутри периода — до первого урока или после последнего
        val firstPeriod = periods.first()
        val lastPeriod = periods.last()
        val firstLesson = lessons.find { it.periodIndex == firstPeriod.periodIndex }
        val lastLesson = lessons.find { it.periodIndex == lastPeriod.periodIndex }

        if (nowMinute < firstPeriod.startMinute) {
            val seconds = ((firstPeriod.startMinute - nowMinute).toLong() * 60).coerceAtLeast(0)
            return TimerState.BeforeLessons(nextLesson = firstLesson ?: lessons.first(), secondsUntilStart = seconds)
        }

        return TimerState.AfterLessons(lastLesson = lastLesson ?: lessons.last())
    }
}

/** Форматирование оставшегося времени в ММ:СС. */
fun formatRemaining(seconds: Long): String {
    val total = seconds.coerceAtLeast(0)
    val min = TimeUnit.SECONDS.toMinutes(total)
    val sec = TimeUnit.SECONDS.toSeconds(total) - TimeUnit.MINUTES.toSeconds(min)
    return String.format("%02d:%02d", min, sec)
}

/** Форматирование времени в ЧЧ:ММ. */
fun formatTime(minute: Int): String {
    val h = minute / 60
    val m = minute % 60
    return String.format("%02d:%02d", h, m)
}

/** Прогресс в процентах (строка). */
fun formatProgress(percent: Float): String = "${percent.coerceIn(0f, 100f).roundToInt()}%"
