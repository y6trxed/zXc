package com.college26.app.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.RemoteViews
import com.college26.app.R
import com.college26.app.domain.TimerState
import com.college26.app.domain.formatRemaining
import com.college26.app.domain.formatProgress
import com.college26.app.domain.formatTime

/**
 * Провайдер виджета рабочего стола COLLEGE 26.
 *
 * Обновляется:
 *  - по истечении периода appWidgetUpdateIntervalMs (минимум 30 мин — лимит Android);
 *  - по широковещательному действию REFRESH_WIDGET из приложения/ресивера времени;
 *  - после перезагрузки устройства (BootWidgetReceiver).
 *
 * Посеточное обновление через стандартный AppWidgetProvider Android не гарантирует
 * (минимальный интервал — 30 минут), поэтому актуальное время до конца отображается
 * на момент последнего обновления, а в приложении — в реальном времени.
 */
class CollegeWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action
        when (action) {
            "com.college26.app.action.REFRESH_WIDGET",
            android.appwidget.AppWidgetManager.ACTION_APPWIDGET_UPDATE -> {
                val manager = AppWidgetManager.getInstance(context)
                val ids = manager.getAppWidgetIds(
                    android.content.ComponentName(context, CollegeWidgetProvider::class.java)
                )
                // Состояние передаётся через extra, если есть
                val stateExtra = intent.getStringExtra("timer_state")
                val seconds = intent.getLongExtra("seconds_remaining", 0)
                for (id in ids) {
                    updateAppWidget(context, manager, id, stateExtra, seconds)
                }
            }
        }
    }

    internal fun updateAppWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        stateOverride: String? = null,
        secondsOverride: Long = 0
    ) {
        val views = RemoteViews(context.packageName, R.layout.college_widget_layout)

        val state = when (stateOverride) {
            "in_lesson" -> TimerStatePlaceholder.InLesson(secondsOverride)
            "in_break" -> TimerStatePlaceholder.InBreak(secondsOverride)
            "before_lessons" -> TimerStatePlaceholder.BeforeLessons(secondsOverride)
            "after_lessons" -> TimerStatePlaceholder.AfterLessons
            "no_lessons" -> TimerStatePlaceholder.NoLessons
            else -> TimerStatePlaceholder.Unknown
        }

        views.setTextViewText(R.id.widget_title, context.getString(R.string.app_name))
        views.setTextViewText(R.id.widget_group, "26ОСТ05")

        when (state) {
            is TimerStatePlaceholder.InLesson -> {
                views.setTextViewText(R.id.widget_current, "Сейчас на паре")
                views.setTextViewText(R.id.widget_time, formatRemaining(state.secondsRemaining))
                views.setTextViewText(R.id.widget_next, "До конца занятия")
                views.setViewVisibility(R.id.widget_break_label, android.view.View.GONE)
                views.setViewVisibility(R.id.widget_progress, android.view.View.VISIBLE)
                // Процент отображаем как текст (RemoteViews не支持 progressBar анимацию просто)
                views.setTextViewText(R.id.widget_progress_text, formatProgress(100f))
            }
            is TimerStatePlaceholder.InBreak -> {
                views.setTextViewText(R.id.widget_current, "Перемена")
                views.setTextViewText(R.id.widget_time, formatRemaining(state.secondsRemaining))
                views.setTextViewText(R.id.widget_next, "До следующей пары")
                views.setViewVisibility(R.id.widget_break_label, android.view.View.VISIBLE)
                views.setViewVisibility(R.id.widget_progress, android.view.View.GONE)
            }
            TimerStatePlaceholder.BeforeLessons -> {
                views.setTextViewText(R.id.widget_current, "Занятия ещё не начались")
                views.setTextViewText(R.id.widget_time, formatRemaining(state.secondsRemaining))
                views.setTextViewText(R.id.widget_next, "До первой пары")
                views.setViewVisibility(R.id.widget_break_label, android.view.View.GONE)
                views.setViewVisibility(R.id.widget_progress, android.view.View.GONE)
            }
            TimerStatePlaceholder.AfterLessons -> {
                views.setTextViewText(R.id.widget_current, "Занятия на сегодня закончились")
                views.setTextViewText(R.id.widget_time, "")
                views.setTextViewText(R.id.widget_next, "")
                views.setViewVisibility(R.id.widget_break_label, android.view.View.GONE)
                views.setViewVisibility(R.id.widget_progress, android.view.View.GONE)
            }
            TimerStatePlaceholder.NoLessons -> {
                views.setTextViewText(R.id.widget_current, "Сегодня выходной")
                views.setTextViewText(R.id.widget_time, "")
                views.setTextViewText(R.id.widget_next, "")
                views.setViewVisibility(R.id.widget_break_label, android.view.View.GONE)
                views.setViewVisibility(R.id.widget_progress, android.view.View.GONE)
            }
            TimerStatePlaceholder.Unknown -> {
                views.setTextViewText(R.id.widget_current, "--")
                views.setTextViewText(R.id.widget_time, "")
                views.setTextViewText(R.id.widget_next, "")
                views.setViewVisibility(R.id.widget_break_label, android.view.View.GONE)
                views.setViewVisibility(R.id.widget_progress, android.view.View.GONE)
            }
        }

        // Открытие приложения по клику на виджет
        val clickIntent = Intent(context, MainActivityPlaceholder::class.java).apply {
            // MainActivity не существует как Java класс, используем действие запуска пакета
            setPackage(context.packageName)
            action = android.content.Intent.ACTION_MAIN
            addCategory(android.content.Intent.CATEGORY_LAUNCHER)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pending = android.app.PendingIntent.getActivity(
            context, 0, clickIntent,
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_root, pending)

        appWidgetManager.updateAppWidget(appWidgetId, views)
    }

    // Вспомогательные placeholder-классы, чтобы не зависеть от domain.TimerState в RemoteViews-логике
    private sealed class TimerStatePlaceholder {
        object NoLessons : TimerStatePlaceholder()
        object AfterLessons : TimerStatePlaceholder()
        object Unknown : TimerStatePlaceholder()
        data class InLesson(val seconds: Long) : TimerStatePlaceholder()
        data class InBreak(val seconds: Long) : TimerStatePlaceholder()
        data class BeforeLessons(val seconds: Long) : TimerStatePlaceholder()
    }
}

/** Заглушка типа для PendingIntent (MainActivity — Kotlin, не сгенерирован Java-класс). */
private class MainActivityPlaceholder : android.app.Activity()
