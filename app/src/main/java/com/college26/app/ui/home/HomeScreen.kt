package com.college26.app.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateFloatAsState
import androidx.compose.animation.tween
import androidx.compose.animation.spring
import androidx.compose.animation.FastOutSlowInEasing
import androidx.compose.animation.DampingRatio
import androidx.compose.animation.Stiffness
import androidx.compose.foundation.background
import androidx.compose.foundation.border.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsStateWithLifecycle
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.drawRoundRect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.college26.app.data.ScheduleRepository
import com.college26.app.domain.ScheduleEngine
import com.college26.app.domain.TimerState
import com.college26.app.domain.formatProgress
import com.college26.app.domain.formatRemaining
import com.college26.app.domain.formatTime
import com.college26.app.notification.NotificationScheduler
import com.college26.app.ui.theme.CollegeTypography
import com.college26.app.ui.theme.CollegeTheme
import com.college26.app.ui.navigation.Screens
import androidx.navigation.NavController
import java.util.Calendar

@Composable
fun HomeScreen(
    container: com.college26.app.di.AppContainer,
    navController: NavController
) {
    val engine: ScheduleEngine = container.scheduleEngine

    val state by engine.state.collectAsStateWithLifecycle()

    val context = LocalContext.current
    var previousPhase by remember { mutableStateOf("") }

    LaunchedEffect(state) {
        val phase = when (state) {
            is TimerState.InLesson -> "in_lesson|${state.lesson.id}"
            is TimerState.InBreak -> "in_break|${state.currentLesson.id}"
            is TimerState.BeforeLessons -> "before|${state.nextLesson.id}"
            is TimerState.AfterLessons -> "after"
            TimerState.NoLessonsToday -> "none"
        }
        if (phase != previousPhase) {
            previousPhase = phase
            NotificationScheduler.scheduleForState(context, state)
        }
    }

    CollegeTheme {
        CollegeHomeContent(
            state = state,
            onLessonClick = { navController.navigate(Screens.Schedule) }
        )
    }
}

@Composable
private fun CollegeHomeContent(
    state: TimerState,
    onLessonClick: () -> Unit
) {
    val calendar = Calendar.getInstance()
    val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
    val dayName = when (dayOfWeek) {
        Calendar.MONDAY -> "Понедельник"
        Calendar.TUESDAY -> "Вторник"
        Calendar.WEDNESDAY -> "Среда"
        Calendar.THURSDAY -> "Четверг"
        Calendar.FRIDAY -> "Пятница"
        Calendar.SATURDAY -> "Суббота"
        Calendar.SUNDAY -> "Воскресенье"
        else -> "—"
    }
    val date = String.format("%02d.%02d.%04d",
        calendar.get(Calendar.DAY_OF_MONTH),
        calendar.get(Calendar.MONTH) + 1,
        calendar.get(Calendar.YEAR)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "COLLEGE 26",
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Группа 26ОСТ05 • $dayName, $date",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        when (state) {
            is TimerState.InLesson -> {
                CurrentLessonCard(
                    lesson = state.lesson,
                    secondsRemaining = state.secondsRemaining,
                    progressPercent = state.progressPercent,
                    onClick = onLessonClick
                )
                TimeToNextLesson(
                    secondsRemaining = state.secondsRemaining,
                    currentLesson = state.lesson
                )
                LessonsRemaining(dayOfWeek = dayOfWeek, currentIndex = state.lesson.periodIndex)
            }
            is TimerState.InBreak -> {
                BreakCard(
                    currentLesson = state.currentLesson,
                    nextLesson = state.nextLesson,
                    secondsRemaining = state.secondsRemaining,
                    onClick = onLessonClick
                )
                LessonsRemaining(dayOfWeek = dayOfWeek, currentIndex = state.currentLesson.periodIndex)
            }
            is TimerState.BeforeLessons -> {
                BeforeLessonsCard(
                    nextLesson = state.nextLesson,
                    secondsUntilStart = state.secondsUntilStart
                )
                LessonsRemaining(dayOfWeek = dayOfWeek, currentIndex = 0)
            }
            is TimerState.AfterLessons -> {
                AfterLessonsCard(lastLesson = state.lastLesson)
                LessonsRemaining(dayOfWeek = dayOfWeek, currentIndex = 99)
            }
            TimerState.NoLessonsToday -> {
                NoLessonsCard(dayName = dayName)
                LessonsRemaining(dayOfWeek = dayOfWeek, currentIndex = 0)
            }
        }
    }
}

/* ---------------- Карточки ---------------- */

@Composable
private fun CurrentLessonCard(
    lesson: com.college26.app.data.Lesson,
    secondsRemaining: Long,
    progressPercent: Float,
    onClick: () -> Unit
) {
    val progressAnimation by animateFloatAsState(
        targetValue = progressPercent,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing)
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable(onClick = onClick)
            .clipToBounds(),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.5.dp, Color(0xFF8B5CF6, 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Сейчас на паре",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "Пара №${lesson.periodIndex}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = lesson.subject.name,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                InfoChip(text = lesson.classroomDisplay(), icon = "🏫")
                InfoChip(text = "${formatTime(lesson.startMinute)} – ${formatTime(lesson.endMinute)}", icon = "🕐")
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formatProgress(progressAnimation),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                ProgressBar(progress = progressAnimation)
            }

            Text(
                text = formatRemaining(secondsRemaining),
                style = CollegeTypography.TimerDigits,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            Text(
                text = "до конца занятия",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

@Composable
private fun BreakCard(
    currentLesson: com.college26.app.data.Lesson,
    nextLesson: com.college26.app.data.Lesson,
    secondsRemaining: Long,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable(onClick = onClick)
            .clipToBounds(),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.5.dp, Color(0xFFC084FC, 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Перемена",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.tertiary
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "Пара №${currentLesson.periodIndex}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = currentLesson.subject.name,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Кабинет ${currentLesson.classroomDisplay()}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Divider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Следующая:",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = nextLesson.subject.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }

            Text(
                text = formatRemaining(secondsRemaining),
                style = CollegeTypography.TimerDigits,
                color = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            Text(
                text = "до следующей пары",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

@Composable
private fun BeforeLessonsCard(
    nextLesson: com.college26.app.data.Lesson,
    secondsUntilStart: Long
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clipToBounds(),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.5.dp, Color(0xFF8B5CF6, 0.2f))
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Занятия ещё не начались",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "${nextLesson.subject.name} — пара №${nextLesson.periodIndex}",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Начало в ${formatTime(nextLesson.startMinute)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = formatRemaining(secondsUntilStart),
                style = CollegeTypography.TimerDigits,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 8.dp)
            )
            Text(
                text = "до начала первой пары",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AfterLessonsCard(lastLesson: com.college26.app.data.Lesson) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clipToBounds(),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.5.dp, Color(0xFF8B5CF6, 0.2f))
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Занятия на сегодня закончились",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Последняя пара: ${lastLesson.subject.name} (№${lastLesson.periodIndex})",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Окончание в ${formatTime(lastLesson.endMinute)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun NoLessonsCard(dayName: String) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clipToBounds(),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.5.dp, Color(0xFF8B5CF6, 0.2f))
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Сегодня выходной",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "$dayName — занятий нет",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TimeToNextLesson(
    secondsRemaining: Long,
    currentLesson: com.college26.app.data.Lesson
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = "До окончания текущей пары",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = formatRemaining(secondsRemaining.coerceAtLeast(0)),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.secondary
        )
    }
}

@Composable
private fun LessonsRemaining(dayOfWeek: Int, currentIndex: Int) {
    val total = if (dayOfWeek == java.util.Calendar.SUNDAY) 0 else 6
    val remaining = if (currentIndex >= total) 0 else (total - currentIndex).coerceAtLeast(0)

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Осталось занятий:",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = remaining.toString(),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = "Группа 26ОСТ05",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/* ---------------- Компоненты ---------------- */

@Composable
private fun InfoChip(text: String, icon: String) {
    Row(
        modifier = Modifier.padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = icon, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun Divider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(MaterialTheme.colorScheme.outlineVariant)
    )
}

@Composable
private fun ProgressBar(progress: Float) {
    LinearProgressIndicator(
        modifier = Modifier.fillMaxWidth().height(6.dp),
        progress = progress.coerceIn(0f, 1f) / 100f,
        color = MaterialTheme.colorScheme.primary,
        trackColor = MaterialTheme.colorScheme.surfaceContainer
    )
}
