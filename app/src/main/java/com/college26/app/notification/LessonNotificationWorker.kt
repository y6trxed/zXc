package com.college26.app.notification

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.ListenableWorker.Result
import androidx.work.Result.success
import androidx.work.Result.failure

/**
 * Работник уведомлений: получает параметры через inputData и показывает
 * соответствующее уведомление через NotificationHelper.
 */
class LessonNotificationWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val type = inputData.getString("type") ?: return failure()
        val subject = inputData.getString("subject") ?: ""
        val classroom = inputData.getString("classroom") ?: ""
        val time = inputData.getString("time") ?: ""

        return try {
            when (type) {
                "lesson_start_soon" -> {
                    NotificationHelper.notifyLessonStartsSoon(context, subject, classroom, time)
                    success()
                }
                "lesson_end_soon" -> {
                    NotificationHelper.notifyLessonEndsSoon(context, subject, time)
                    success()
                }
                "break_started" -> {
                    NotificationHelper.notifyBreakStarted(context, subject, time)
                    success()
                }
                "next_lesson_started" -> {
                    NotificationHelper.notifyNextLessonStarted(context, subject, classroom, time)
                    success()
                }
                else -> failure()
            }
        } catch (e: Exception) {
            failure()
        }
    }
}
