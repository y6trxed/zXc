package com.college26.app.notification

import android.content.Context
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequest
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.college26.app.domain.TimerState
import java.util.concurrent.TimeUnit

/**
 * Планировщик уведомлений на базе WorkManager.
 *
 * Создаёт одноразовые задачи с задержкой, соответствующей моменту события
 * (за 5 мин до пары, за 1 мин до конца, начало перемены, начало следующей пары).
 * Android не гарантирует посекундную срабатываемость WorkManager в фоне, поэтому
 * точность ограничена рамками фоновой работы ОС (как и требуется TZ).
 */
object NotificationScheduler {

    private const val WORK_PREFIX = "college_notification_"

    private fun workName(type: String, id: String): String = "$WORK_PREFIX$type $id"

    /** Запланировать уведомление с задержкой delaySeconds. */
    private fun schedule(
        context: Context,
        type: String,
        id: String,
        subject: String,
        classroom: String,
        time: String,
        delaySeconds: Long
    ) {
        if (delaySeconds <= 0) return // событие уже наступило или прошло
        val request = OneTimeWorkRequestBuilder<LessonNotificationWorker>()
            .setTag(workName(type, id))
            .setInitialDelay(delaySeconds, TimeUnit.SECONDS)
            .setInputData(
                workDataOf(
                    "type" to type,
                    "subject" to subject,
                    "classroom" to classroom,
                    "time" to time
                )
            )
            .build()
        WorkManager.getInstance(context)
            .enqueueUniqueWork(workName(type, id), androidx.work.ExistingWorkPolicy.REPLACE, request)
    }

    /** Отменить все запланированные уведомления приложения. */
    fun cancelAll(context: Context) {
        WorkManager.getInstance(context).cancelAllWork()
    }

    /**
     * Подобрать и запланировать уведомления для текущего состояния таймера.
     * Вызывается при изменении состояния (каждый новый день/пара/перемена).
     */
    fun scheduleForState(context: Context, state: TimerState) {
        // Сначала отменяем старые задачи этого типа, чтобы не дублировать.
        cancelAll(context)

        when (state) {
            is TimerState.BeforeLessons -> {
                // За 5 мин до начала первой пары.
                val delay = state.secondsUntilStart - 300
                schedule(
                    context = context,
                    type = "lesson_start_soon",
                    id = state.nextLesson.id,
                    subject = state.nextLesson.subject.name,
                    classroom = state.nextLesson.classroomDisplay(),
                    time = com.college26.app.domain.formatTime(state.nextLesson.startMinute),
                    delaySeconds = delay
                )
            }
            is TimerState.InLesson -> {
                // За 1 мин до окончания пары.
                val delay = state.secondsRemaining - 60
                schedule(
                    context = context,
                    type = "lesson_end_soon",
                    id = state.lesson.id,
                    subject = state.lesson.subject.name,
                    classroom = state.lesson.classroomDisplay(),
                    time = com.college26.app.domain.formatTime(state.lesson.endMinute),
                    delaySeconds = delay
                )
            }
            is TimerState.InBreak -> {
                // Уведомление о начале перемены (сейчас) и о начале следующей пары.
                NotificationHelper.notifyBreakStarted(
                    context,
                    state.nextLesson.subject.name,
                    com.college26.app.domain.formatTime(state.nextLesson.startMinute)
                )
                // Следующая пара начинается когда перемена закончится.
                schedule(
                    context = context,
                    type = "next_lesson_started",
                    id = state.nextLesson.id,
                    subject = state.nextLesson.subject.name,
                    classroom = state.nextLesson.classroomDisplay(),
                    time = com.college26.app.domain.formatTime(state.nextLesson.startMinute),
                    delaySeconds = state.secondsRemaining
                )
            }
            is TimerState.AfterLessons,
            TimerState.NoLessonsToday -> {
                // Уведомлений не требуется.
            }
        }
    }
}
