package com.college26.app.data

import java.util.*

/**
 * Статическое расписание группы 26ОСТ05 (исходные данные из старого проекта).
 *
 * Понедельник:    Иностранный язык ×2, Физика ×2, Математика ×2
 * Вторник:        Практические основы профессии, История ×2, Иностранный язык ×2, География
 * Среда:          Иностранный язык ×2, Обществознание ×2, Математика ×2
 * Четверг:        Родная литература ×2, Математика ×2, Физика ×2
 * Пятница:        История, Основы безопасности, Информатика, Биология, Химия, Физика
 * Суббота:        Математика ×2, Литература ×2, Физкультура ×2
 * Воскресенье:    Выходной
 *
 * Длительность: Пн–Пт — 45 мин, Сб — 30 мин, Вс — выходной.
 */
object ScheduleData {

    private val MON = Calendar.MONDAY
    private val TUE = Calendar.TUESDAY
    private val WED = Calendar.WEDNESDAY
    private val THU = Calendar.THURSDAY
    private val FRI = Calendar.FRIDAY
    private val SAT = Calendar.SATURDAY

    private fun m(h: Int, mm: Int) = h * 60 + mm

    val allLessons: List<Lesson> = listOf(

        // ---------- ПОНЕДЕЛЬНИК ----------
        Lesson("mon_1", MON, 1, Subjects.ForeignLanguage, Classrooms.Unspecified, m(8, 30), m(9, 15)),
        Lesson("mon_2", MON, 2, Subjects.ForeignLanguage, Classrooms.Unspecified, m(9, 25), m(10, 10)),
        Lesson("mon_3", MON, 3, Subjects.Physics, Classrooms.Unspecified, m(10, 20), m(11, 5)),
        Lesson("mon_4", MON, 4, Subjects.Physics, Classrooms.Unspecified, m(11, 15), m(12, 0)),
        Lesson("mon_5", MON, 5, Subjects.Mathematics, Classrooms.Unspecified, m(12, 10), m(12, 55)),
        Lesson("mon_6", MON, 6, Subjects.Mathematics, Classrooms.Unspecified, m(13, 5), m(13, 50)),

        // ---------- ВТОРНИК ----------
        Lesson("tue_1", TUE, 1, Subjects.ProfessionalBasics, Classrooms.Unspecified, m(8, 30), m(9, 15)),
        Lesson("tue_2", TUE, 2, Subjects.History, Classrooms.Unspecified, m(9, 25), m(10, 10)),
        Lesson("tue_3", TUE, 3, Subjects.History, Classrooms.Unspecified, m(10, 20), m(11, 5)),
        Lesson("tue_4", TUE, 4, Subjects.ForeignLanguage, Classrooms.Unspecified, m(11, 15), m(12, 0)),
        Lesson("tue_5", TUE, 5, Subjects.ForeignLanguage, Classrooms.Unspecified, m(12, 10), m(12, 55)),
        Lesson("tue_6", TUE, 6, Subjects.Geography, Classrooms.Unspecified, m(13, 5), m(13, 50)),

        // ---------- СРЕДА ----------
        Lesson("wed_1", WED, 1, Subjects.ForeignLanguage, Classrooms.Unspecified, m(8, 30), m(9, 15)),
        Lesson("wed_2", WED, 2, Subjects.ForeignLanguage, Classrooms.Unspecified, m(9, 25), m(10, 10)),
        Lesson("wed_3", WED, 3, Subjects.SocialStudies, Classrooms.Unspecified, m(10, 20), m(11, 5)),
        Lesson("wed_4", WED, 4, Subjects.SocialStudies, Classrooms.Unspecified, m(11, 15), m(12, 0)),
        Lesson("wed_5", WED, 5, Subjects.Mathematics, Classrooms.Unspecified, m(12, 10), m(12, 55)),
        Lesson("wed_6", WED, 6, Subjects.Mathematics, Classrooms.Unspecified, m(13, 5), m(13, 50)),

        // ---------- ЧЕТВЕРГ ----------
        Lesson("thu_1", THU, 1, Subjects.NativeLiterature, Classrooms.Unspecified, m(8, 30), m(9, 15)),
        Lesson("thu_2", THU, 2, Subjects.NativeLiterature, Classrooms.Unspecified, m(9, 25), m(10, 10)),
        Lesson("thu_3", THU, 3, Subjects.Mathematics, Classrooms.Unspecified, m(10, 20), m(11, 5)),
        Lesson("thu_4", THU, 4, Subjects.Mathematics, Classrooms.Unspecified, m(11, 15), m(12, 0)),
        Lesson("thu_5", THU, 5, Subjects.Physics, Classrooms.Unspecified, m(12, 10), m(12, 55)),
        Lesson("thu_6", THU, 6, Subjects.Physics, Classrooms.Unspecified, m(13, 5), m(13, 50)),

        // ---------- ПЯТНИЦА ----------
        Lesson("fri_1", FRI, 1, Subjects.History, Classrooms.Unspecified, m(8, 30), m(9, 15)),
        Lesson("fri_2", FRI, 2, Subjects.SafetyBasics, Classrooms.Unspecified, m(9, 25), m(10, 10)),
        Lesson("fri_3", FRI, 3, Subjects.Informatics, Classrooms.Unspecified, m(10, 20), m(11, 5)),
        Lesson("fri_4", FRI, 4, Subjects.Biology, Classrooms.Unspecified, m(11, 15), m(12, 0)),
        Lesson("fri_5", FRI, 5, Subjects.Chemistry, Classrooms.Unspecified, m(12, 10), m(12, 55)),
        Lesson("fri_6", FRI, 6, Subjects.Physics, Classrooms.Unspecified, m(13, 5), m(13, 50)),

        // ---------- СУББОТА (30 мин пары) ----------
        Lesson("sat_1", SAT, 1, Subjects.Mathematics, Classrooms.Unspecified, m(8, 30), m(9, 0)),
        Lesson("sat_2", SAT, 2, Subjects.Mathematics, Classrooms.Unspecified, m(9, 10), m(9, 40)),
        Lesson("sat_3", SAT, 3, Subjects.Literature, Classrooms.Unspecified, m(9, 50), m(10, 20)),
        Lesson("sat_4", SAT, 4, Subjects.Literature, Classrooms.Unspecified, m(10, 30), m(11, 0)),
        Lesson("sat_5", SAT, 5, Subjects.PhysicalEducation, Classrooms.Unspecified, m(11, 10), m(11, 40)),
        Lesson("sat_6", SAT, 6, Subjects.PhysicalEducation, Classrooms.Unspecified, m(11, 50), m(12, 20))

        // Воскресенье: занятий нет
    )

    fun lessonsForDay(dayOfWeek: Int): List<Lesson> =
        allLessons.filter { it.dayOfWeek == dayOfWeek }.sortedBy { it.periodIndex }

    fun dayName(dayOfWeek: Int): String = when (dayOfWeek) {
        Calendar.MONDAY -> "Понедельник"
        Calendar.TUESDAY -> "Вторник"
        Calendar.WEDNESDAY -> "Среда"
        Calendar.THURSDAY -> "Четверг"
        Calendar.FRIDAY -> "Пятница"
        Calendar.SATURDAY -> "Суббота"
        Calendar.SUNDAY -> "Воскресенье"
        else -> "Неизвестно"
    }

    fun dayShortName(dayOfWeek: Int): String = when (dayOfWeek) {
        Calendar.MONDAY -> "Пн"
        Calendar.TUESDAY -> "Вт"
        Calendar.WEDNESDAY -> "Ср"
        Calendar.THURSDAY -> "Чт"
        Calendar.FRIDAY -> "Пт"
        Calendar.SATURDAY -> "Сб"
        Calendar.SUNDAY -> "Вс"
        else -> "?"
    }
}
