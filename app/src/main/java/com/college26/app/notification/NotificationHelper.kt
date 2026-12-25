package com.college26.app.notification

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.college26.app.R
import com.college26.app.ui.MainActivity

object NotificationHelper {

    private const val CHANNEL_LESSONS = "college_lessons"
    private const val CHANNEL_LESSONS_NAME = "Уведомления о парах"

    // Коды запросов для PendingIntent (должны быть уникальными)
    private const val REQ_LESSON_START_5MIN = 1001
    private const val REQ_LESSON_END_1MIN = 1002
    private const val REQ_BREAK_START = 1003
    private const val REQ_NEXT_LESSON = 1004

    fun createChannels(context: Context) {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_LESSONS,
                CHANNEL_LESSONS_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Напоминания о начале/окончании пар и переменах"
                enableLights(true)
                lightColor = 0xFF8B5CF6
                enableVibration(true)
                lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    private fun builder(context: Context, channel: String): NotificationCompat.Builder {
        return NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(0xFF8B5CF6)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
    }

    private fun contentIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("open_screen", "schedule")
        }
        return PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    /** За 5 минут до начала пары. */
    fun notifyLessonStartsSoon(context: Context, subject: String, classroom: String, startsAt: String) {
        val n = builder(context, CHANNEL_LESSONS)
            .setContentTitle("Пара начнётся через 5 минут")
            .setContentText("$subject • $classroom • начинается в $startsAt")
            .setContentIntent(contentIntent(context))
            .build()
        notify(context, REQ_LESSON_START_5MIN, n)
    }

    /** За 1 минуту до окончания пары. */
    fun notifyLessonEndsSoon(context: Context, subject: String, endsAt: String) {
        val n = builder(context, CHANNEL_LESSONS)
            .setContentTitle("Пара заканчивается через 1 минуту")
            .setContentText("$subject • заканчивается в $endsAt")
            .setContentIntent(contentIntent(context))
            .build()
        notify(context, REQ_LESSON_END_1MIN, n)
    }

    /** Начало перемены. */
    fun notifyBreakStarted(context: Context, nextSubject: String, nextStartsAt: String) {
        val n = builder(context, CHANNEL_LESSONS)
            .setContentTitle("Перемена")
            .setContentText("Следующая пара: $nextSubject, начинается в $nextStartsAt")
            .setContentIntent(contentIntent(context))
            .build()
        notify(context, REQ_BREAK_START, n)
    }

    /** Начало следующего занятия. */
    fun notifyNextLessonStarted(context: Context, subject: String, classroom: String, endsAt: String) {
        val n = builder(context, CHANNEL_LESSONS)
            .setContentTitle("Пара началась")
            .setContentText("$subject • $classroom • до конца $endsAt")
            .setContentIntent(contentIntent(context))
            .build()
        notify(context, REQ_NEXT_LESSON, n)
    }

    private fun notify(context: Context, id: Int, notification: Notification) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(id, notification)
    }
}
