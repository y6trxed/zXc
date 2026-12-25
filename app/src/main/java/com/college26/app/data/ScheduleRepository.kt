package com.college26.app.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Репозиторий расписания. Единый источник правды о занятиях и звонках.
 */
class ScheduleRepository {

    private val data = ScheduleData

    fun lessonsForDay(dayOfWeek: Int): List<Lesson> = data.lessonsForDay(dayOfWeek)

    fun allLessons(): List<Lesson> = data.allLessons

    fun dayName(dayOfWeek: Int): String = data.dayName(dayOfWeek)

    fun dayShortName(dayOfWeek: Int): String = data.dayShortName(dayOfWeek)

    fun periodsForDay(dayOfWeek: Int): List<BellInterval> = BellSchedule.periodsForDay(dayOfWeek)

    fun isSchoolDay(dayOfWeek: Int): Boolean = BellSchedule.isSchoolDay(dayOfWeek)

    fun breaksForDay(dayOfWeek: Int): List<BellInterval> {
        val periods = periodsForDay(dayOfWeek)
        return BellSchedule.breaksBetween(periods)
    }

    /** Поток всех уроков (для наблюдения в UI). */
    fun lessonsFlow(): Flow<List<Lesson>> = flow { emit(allLessons()) }
}
