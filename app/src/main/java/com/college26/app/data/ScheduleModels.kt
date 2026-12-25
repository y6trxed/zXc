package com.college26.app.data

import kotlinx.serialization.Serializable

/**
 * Предмет занятия.
 */
@Serializable
data class Subject(
    val id: String,
    val name: String,
    val colorHex: String = "#8B5CF6"
)

/**
 * Кабинет. Если кабинет неизвестен,roomNumber == null и отображается "Не указан".
 */
@Serializable
data class Classroom(
    val id: String,
    val roomNumber: String?
)

/**
 * Пара (занятие) в расписании.
 */
@Serializable
data class Lesson(
    val id: String,
    val dayOfWeek: Int,           // Calendar.MONDAY .. Calendar.SUNDAY
    val periodIndex: Int,         // номер пары (1-based)
    val subject: Subject,
    val classroom: Classroom?,
    val startMinute: Int,         // начало, минуты от полуночи
    val endMinute: Int            // конец, минуты от полуночи
) {
    fun classroomDisplay(): String = classroom?.roomNumber ?: "Не указан"
}

/**
 * Интервал звонка (перемена или пара).
 */
@Serializable
data class BellInterval(
    val periodIndex: Int,
    val startMinute: Int,
    val endMinute: Int,
    val isBreak: Boolean
)
