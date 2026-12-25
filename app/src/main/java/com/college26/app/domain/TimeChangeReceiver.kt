package com.college26.app.domain

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.college26.app.di.AppApplication

/**
 * Слушает изменение системного времени и часового пояса и пересчитывает
 * состояние таймера без перезапуска приложения.
 */
class TimeChangeReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        if (action == null) return
        when (action) {
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_DATE_CHANGED -> {
                try {
                    val app = context.applicationContext as AppApplication
                    app.container.scheduleEngine.recalculateNow()
                } catch (e: Exception) {
                    // Игнорируем — фоновый пересчёт движка догонит состояние в течение минуты.
                }
            }
        }
    }
}
