package com.college26.app.data

/**
 * Предметы, используемые в расписании группы 26ОСТ05.
 */
object Subjects {
    val ForeignLanguage = Subject("foreign_language", "Иностранный язык")
    val Physics = Subject("physics", "Физика")
    val Mathematics = Subject("mathematics", "Математика")
    val ProfessionalBasics = Subject("professional_basics", "Практические основы профессии")
    val History = Subject("history", "История")
    val Geography = Subject("geography", "География")
    val SocialStudies = Subject("social_studies", "Обществознание")
    val NativeLiterature = Subject("native_literature", "Родная литература")
    val SafetyBasics = Subject("safety_basics", "Основы безопасности")
    val Informatics = Subject("informatics", "Информатика")
    val Biology = Subject("biology", "Биология")
    val Chemistry = Subject("chemistry", "Химия")
    val Literature = Subject("literature", "Литература")
    val PhysicalEducation = Subject("physical_education", "Физкультура")
}

/**
 * Кабинеты. Данные взяты из существующего проекта.
 * Если кабинет не указан — roomNumber = null (отображается "Не указан").
 */
object Classrooms {
    val Unspecified = Classroom("unspecified", null)
}

/**
 * Расписание звонков (периоды).
 * Понедельник–пятница: пара 45 мин.
 * Суббота: пара 30 мин.
 * Время указано в минутах от полуночи.
 */
object BellSchedule {

    // Пн–Пт: 45-минутные пары
    val WeekdayPeriods = listOf(
        BellInterval(1, 8 * 60 + 30, 9 * 60 + 15, false),   // 08:30–09:15
        BellInterval(2, 9 * 60 + 25, 10 * 60 + 10, false),  // 09:25–10:10
        BellInterval(3, 10 * 60 + 20, 11 * 60 + 5, false),  // 10:20–11:05
        BellInterval(4, 11 * 60 + 15, 12 * 60 + 0, false),  // 11:15–12:00
        BellInterval(5, 12 * 60 + 10, 12 * 60 + 55, false), // 12:10–12:55
        BellInterval(6, 13 * 60 + 5, 13 * 60 + 50, false)   // 13:05–13:50
    )

    // Суббота: 30-минутные пары
    val SaturdayPeriods = listOf(
        BellInterval(1, 8 * 60 + 30, 9 * 60 + 0, false),    // 08:30–09:00
        BellInterval(2, 9 * 60 + 10, 9 * 60 + 40, false),   // 09:10–09:40
        BellInterval(3, 9 * 60 + 50, 10 * 60 + 20, false),  // 09:50–10:20
        BellInterval(4, 10 * 60 + 30, 11 * 60 + 0, false),  // 10:30–11:00
        BellInterval(5, 11 * 60 + 10, 11 * 60 + 40, false), // 11:10–11:40
        BellInterval(6, 11 * 60 + 50, 12 * 60 + 20, false)  // 11:50–12:20
    )

    // Перемены между парами (общие для всех дней, между end одного и start следующего)
    // Рассчитываются динамически, но храним ориентиры для отображения.
    fun breaksBetween(periods: List<BellInterval>): List<BellInterval> {
        val breaks = mutableListOf<BellInterval>()
        for (i in periods.indices.dropLast(1)) {
            val current = periods[i]
            val next = periods[i + 1]
            if (next.startMinute > current.endMinute) {
                breaks.add(BellInterval(i + 1, current.endMinute, next.startMinute, true))
            }
        }
        return breaks
    }

    fun periodsForDay(dayOfWeek: Int): List<BellInterval> {
        return if (dayOfWeek == java.util.Calendar.SATURDAY) SaturdayPeriods else WeekdayPeriods
    }

    fun isSchoolDay(dayOfWeek: Int): Boolean {
        return dayOfWeek != java.util.Calendar.SUNDAY
    }
}
