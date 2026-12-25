package com.college26.app.di

import android.app.Application
import com.college26.app.data.ScheduleRepository
import com.college26.app.domain.ScheduleEngine
import com.college26.app.notification.NotificationHelper

class AppContainer {
    val scheduleRepository = ScheduleRepository()
    val scheduleEngine = ScheduleEngine(scheduleRepository).also { it.start() }
}

class AppApplication : android.app.Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer()
        // Создаём канал уведомлений при запуске приложения (требуется на Android 8+).
        NotificationHelper.createChannels(this)
    }

    companion object {
        @Volatile private var instance: AppApplication? = null
        fun get(context: android.content.Context): AppApplication {
            return context.applicationContext as AppApplication
        }
    }
}
