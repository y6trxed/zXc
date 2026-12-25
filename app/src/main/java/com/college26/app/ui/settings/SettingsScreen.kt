package com.college26.app.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.college26.app.data.SettingsKeys
import com.college26.app.data.settingsDataStore
import com.college26.app.di.AppContainer
import com.college26.app.ui.theme.CollegeTheme
import androidx.navigation.NavController

@Composable
fun SettingsScreen(container: AppContainer, navController: NavController) {
    val context = LocalContext.current
    val settings = context.settingsDataStore
    val scope = rememberCoroutineScope()

    val notificationsEnabled by settings.notificationsEnabled.collectAsState(initial = false)
    val notifyLessonStart5Min by settings.notifyLessonStart5Min.collectAsState(initial = true)
    val notifyLessonEnd1Min by settings.notifyLessonEnd1Min.collectAsState(initial = true)
    val notifyBreakStarted by settings.notifyBreakStarted.collectAsState(initial = true)
    val notifyNextLessonStarted by settings.notifyNextLessonStarted.collectAsState(initial = true)
    val timeFormat24h by settings.timeFormat24h.collectAsState(initial = true)
    val widgetEnabled by settings.widgetEnabled.collectAsState(initial = true)

    CollegeTheme {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.navigate(com.college26.app.ui.navigation.Screens.Home) }) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.ArrowBack,
                        contentDescription = "Назад",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Настройки",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            SectionTitle(text = "Уведомления")

            SettingsRow(
                title = "Включить уведомления",
                subtitle = "Получать напоминания о парах и переменах",
                checked = notificationsEnabled,
                onCheckedChange = { value ->
                    scope.launch {
                        settings.setBoolean(SettingsKeys.NotificationsEnabled, value)
                    }
                }
            )
            SettingsRow(
                title = "За 5 минут до начала пары",
                subtitle = "Напомнить заранее, чтобы не опоздать",
                checked = notifyLessonStart5Min,
                onCheckedChange = { value ->
                    scope.launch {
                        settings.setBoolean(SettingsKeys.NotifyLessonStart5Min, value)
                    }
                }
            )
            SettingsRow(
                title = "За 1 минуту до окончания пары",
                subtitle = "Предупредить о скором завершении занятия",
                checked = notifyLessonEnd1Min,
                onCheckedChange = { value ->
                    scope.launch {
                        settings.setBoolean(SettingsKeys.NotifyLessonEnd1Min, value)
                    }
                }
            )
            SettingsRow(
                title = "Начало перемены",
                subtitle = "Сообщить о начале перерыва между парами",
                checked = notifyBreakStarted,
                onCheckedChange = { value ->
                    scope.launch {
                        settings.setBoolean(SettingsKeys.NotifyBreakStarted, value)
                    }
                }
            )
            SettingsRow(
                title = "Начало следующего занятия",
                subtitle = "Уведомить, когда начинается следующая пара",
                checked = notifyNextLessonStarted,
                onCheckedChange = { value ->
                    scope.launch {
                        settings.setBoolean(SettingsKeys.NotifyNextLessonStarted, value)
                    }
                }
            )

            SectionTitle(text = "Отображение")

            SettingsRow(
                title = "Формат времени",
                subtitle = "24-часовой формат",
                checked = timeFormat24h,
                onCheckedChange = { value ->
                    scope.launch {
                        settings.setBoolean(SettingsKeys.TimeFormat24h, value)
                    }
                }
            )

            SettingsRow(
                title = "Показывать виджет на рабочем столе",
                subtitle = "Краткая информация о текущей паре",
                checked = widgetEnabled,
                onCheckedChange = { value ->
                    scope.launch {
                        settings.setBoolean(SettingsKeys.WidgetEnabled, value)
                    }
                }
            )

            SectionTitle(text = "О приложении")

            SettingsAction(
                title = "Версия приложения",
                subtitle = "1.0.0",
                onClick = { navController.navigate(com.college26.app.ui.navigation.Screens.About) }
            )

            androidx.compose.foundation.layout.Spacer(
                modifier = Modifier.height(24.dp)
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SettingsRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable { onCheckedChange(!checked) },
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.weight(1f))
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = androidx.compose.material3.SwitchDefaults.colors(
                    checkedColor = MaterialTheme.colorScheme.primary,
                    uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

@Composable
private fun SettingsAction(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.weight(1f))
            Icon(
                imageVector = androidx.compose.material.icons.Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
