package com.example.schooldiary.data

import kotlinx.serialization.Serializable
import java.util.UUID

/**
 * Модель урока в расписании.
 */
@Serializable
data class Lesson(
    val id: String = UUID.randomUUID().toString(),
    val subject: String,
    val time: String,
    val room: String = ""
)

/**
 * Модель домашнего задания.
 */
@Serializable
data class Homework(
    val id: String = UUID.randomUUID().toString(),
    val subject: String,
    val task: String,
    val isDone: Boolean = false
)

/**
 * Модель оценки по предмету.
 */
@Serializable
data class SubjectGrade(
    val id: String = UUID.randomUUID().toString(),
    val subject: String,
    val grades: List<Int>
) {
    /**
     * Вычисляет средний балл по предмету.
     */
    fun average(): Double {
        return if (grades.isEmpty()) 0.0 else grades.average()
    }
}

/**
 * Общее состояние дневника, сохраняемое на устройстве.
 */
@Serializable
data class DiaryState(
    val city: String = "Москва",
    val weatherTemp: String = "-2°C",
    val weatherDesc: String = "Пасмурно",
    val diaryUrl: String = "https://school.mos.ru",
    val lessons: List<Lesson> = defaultLessons(),
    val homeworks: List<Homework> = defaultHomeworks(),
    val grades: List<SubjectGrade> = defaultGrades()
) {
    /**
     * Общий средний балл по всем предметам.
     */
    fun totalAverageGrade(): Double {
        val allGrades = grades.flatMap { it.grades }
        return if (allGrades.isEmpty()) 0.0 else allGrades.average()
    }
}

private fun defaultLessons() = listOf(
    Lesson(subject = "Математика", time = "08:30 - 09:15", room = "каб. 204"),
    Lesson(subject = "Русский язык", time = "09:25 - 10:10", room = "каб. 112"),
    Lesson(subject = "Физика", time = "10:30 - 11:15", room = "каб. 301"),
    Lesson(subject = "Английский язык", time = "11:25 - 12:10", room = "каб. 215"),
    Lesson(subject = "История", time = "12:20 - 13:05", room = "каб. 108")
)

private fun defaultHomeworks() = listOf(
    Homework(subject = "Математика", task = "№ 412, 415 (а, б)"),
    Homework(subject = "Физика", task = "§ 18, ответить на вопросы 1–4"),
    Homework(subject = "Русский язык", task = "Упр. 204, выучить правило")
)

private fun defaultGrades() = listOf(
    SubjectGrade(subject = "Математика", grades = listOf(5, 4, 5, 5)),
    SubjectGrade(subject = "Русский язык", grades = listOf(4, 5, 4)),
    SubjectGrade(subject = "Физика", grades = listOf(5, 5, 4)),
    SubjectGrade(subject = "Английский язык", grades = listOf(5, 5, 5)),
    SubjectGrade(subject = "История", grades = listOf(4, 4, 5))
)
