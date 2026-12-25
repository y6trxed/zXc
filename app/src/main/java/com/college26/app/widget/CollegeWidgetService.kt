package com.college26.app.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.content.ComponentName
import android.os.Bundle

/**
 * Сервис привязки удалённых представлений виджета.
 * Требуется манифестом для android.permission.BIND_REMOTEVIEWS.
 */
class CollegeWidgetService : android.app.Service() {

    private lateinit var appWidgetManager: AppWidgetManager

    override fun onBind(intent: Intent): android.os.IBinder? {
        return null
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        appWidgetManager = AppWidgetManager.getInstance(this)
        val ids = appWidgetManager.getAppWidgetIds(
            ComponentName(this, CollegeWidgetProvider::class.java)
        )
        for (id in ids) {
            CollegeWidgetProvider().updateAppWidget(this, appWidgetManager, id)
        }
        return android.app.Service.START_NOT_STICKY
    }
}

/** После перезагрузки устройства обновляем виджет и каналы уведомлений. */
class BootWidgetReceiver : android.content.BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == "android.intent.action.BOOT_COMPLETED") {
            val manager = android.appwidget.AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, CollegeWidgetProvider::class.java)
            )
            for (id in ids) {
                CollegeWidgetProvider().updateAppWidget(context, manager, id)
            }
        }
    }
}
