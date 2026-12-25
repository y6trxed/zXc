package com.college26.app.ui.schedule

import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.college26.app.data.ScheduleRepository
import com.college26.app.data.Lesson
import com.college26.app.domain.ScheduleEngine
import com.college26.app.domain.formatTime
import com.college26.app.ui.theme.CollegeTheme
import com.college26.app.ui.theme.CollegeTypography
import java.util.Calendar
import androidx.navigation.NavController

@Composable
fun ScheduleScreen(
    container: com.college26.app.di.AppContainer,
    navController: NavController,
    initialDay: Int? = null
) {
    val repository: ScheduleRepository = container.scheduleRepository
    val engine: ScheduleEngine = container.scheduleEngine

    var selectedDay by rememberSaveable { mutableStateOf(initialDay ?: Calendar.getInstance().get(Calendar.DAY_OF_WEEK)) }

    CollegeTheme {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.navigate(com.college26.app.ui.navigation.Screens.Home) }) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.ArrowBack,
                        contentDescription = "Назад",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Расписание",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Группа 26ОСТ05",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Селектор дней
            DaySelector(selectedDay = selectedDay, onDaySelected = { selectedDay = it })

            Spacer(modifier = Modifier.height(20.dp))

            val lessons = repository.lessonsForDay(selectedDay)
            val isSunday = selectedDay == Calendar.SUNDAY

            if (isSunday || lessons.isEmpty()) {
                NoLessonsDay(dayName = repository.dayName(selectedDay))
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(lessons, key = { it.id }) { lesson ->
                        LessonRow(
                            lesson = lesson,
                            isCurrent = isCurrentLesson(engine, lesson, selectedDay)
                        )
                    }
                }
            }
        }
    }
}

private fun isCurrentLesson(engine: ScheduleEngine, lesson: Lesson, day: Int): Boolean {
    // Проверяем через engine — но здесь нет состояния. Определим по времени напрямую.
    val calendar = Calendar.getInstance()
    if (calendar.get(Calendar.DAY_OF_WEEK) != day) return false
    val nowMinute = calendar.get(Calendar.HOUR_OF_DAY) * 60 + calendar.get(Calendar.MINUTE)
    return nowMinute >= lesson.startMinute && nowMinute < lesson.endMinute
}

@Composable
private fun DaySelector(selectedDay: Int, onDaySelected: (Int) -> Unit) {
    val days = listOf(
        Calendar.MONDAY to "Пн",
        Calendar.TUESDAY to "Вт",
        Calendar.WEDNESDAY to "Ср",
        Calendar.THURSDAY to "Чт",
        Calendar.FRIDAY to "Пт",
        Calendar.SATURDAY to "Сб",
        Calendar.SUNDAY to "Вс"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        days.forEach { (day, short) ->
            val isSelected = day == selectedDay
            val isToday = day == Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
            DayChip(
                text = short,
                isSelected = isSelected,
                isToday = isToday,
                onClick = { onDaySelected(day) }
            )
        }
    }
}

@Composable
private fun DayChip(
    text: String,
    isSelected: Boolean,
    isToday: Boolean,
    onClick: () -> Unit
) {
    val borderColor = if (isSelected) MaterialTheme.colorScheme.primary else Color(0xFF332E4A)
    val bgColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer
    val textColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface

    Surface(
        modifier = Modifier
            .clickable(onClick = onClick)
            .size(44.dp, 40.dp)
            .clipToBounds(),
        color = bgColor,
        shape = RoundedCornerShape(12.dp),
        border = if (isToday && !isSelected) BorderStroke(1.dp, Color(0xFF8B5CF6, 0.4f)) else null
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = text,
                style = if (isSelected) CollegeTypography.TitleMedium else MaterialTheme.typography.bodyMedium,
                color = textColor
            )
            if (isToday && !isSelected) {
                Text(
                    text = "сегодня",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

private data class BorderStroke(val width: androidx.compose.ui.unit.Dp, val color: Color)

@Composable
private fun LessonRow(lesson: Lesson, isCurrent: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(40.dp, 40.dp).clipToBounds(),
            color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = lesson.periodIndex.toString(),
                style = MaterialTheme.typography.titleMedium,
                color = if (isCurrent) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.align(Alignment.Center)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = lesson.subject.name,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${formatTime(lesson.startMinute)} – ${formatTime(lesson.endMinute)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "• ${lesson.classroomDisplay()}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(modifier = Modifier.weight(1f))
        if (isCurrent) {
            Text(
                text = "сейчас",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun NoLessonsDay(dayName: String) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).clipToBounds(),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(16.dp),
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
