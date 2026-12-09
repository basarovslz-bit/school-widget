package com.example.schooldiary.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.schooldiary.data.DiaryState
import com.example.schooldiary.data.Homework
import com.example.schooldiary.data.Lesson
import com.example.schooldiary.data.SubjectGrade

/**
 * Экран редактирования расписания, домашних заданий, оценок и настроек виджета.
 */
@Composable
fun EditScreen(
    state: DiaryState,
    onSaveState: (DiaryState) -> Unit
) {
    var city by remember(state.city) { mutableStateOf(state.city) }
    var temp by remember(state.weatherTemp) { mutableStateOf(state.weatherTemp) }
    var desc by remember(state.weatherDesc) { mutableStateOf(state.weatherDesc) }
    var diaryUrl by remember(state.diaryUrl) { mutableStateOf(state.diaryUrl) }

    var newLessonSubject by remember { mutableStateOf("") }
    var newLessonTime by remember { mutableStateOf("") }
    var newLessonRoom by remember { mutableStateOf("") }

    var newHwSubject by remember { mutableStateOf("") }
    var newHwTask by remember { mutableStateOf("") }

    var newGradeSubject by remember { mutableStateOf("") }
    var newGradeValue by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))
            // Блок настроек погоды и ссылки дневника
            EditorCard(title = "Погода и электронный дневник") {
                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it },
                    label = { Text("Город") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = temp,
                        onValueChange = { temp = it },
                        label = { Text("Температура") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        label = { Text("Описание") },
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = diaryUrl,
                    onValueChange = { diaryUrl = it },
                    label = { Text("URL электронного дневника") },
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        onSaveState(
                            state.copy(
                                city = city.trim(),
                                weatherTemp = temp.trim(),
                                weatherDesc = desc.trim(),
                                diaryUrl = diaryUrl.trim()
                            )
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Сохранить настройки")
                }
            }
        }

        // Блок редактирования уроков
        item {
            EditorCard(title = "Уроки") {
                state.lessons.forEach { lesson ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${lesson.subject} (${lesson.time})", modifier = Modifier.weight(1f))
                        IconButton(onClick = {
                            onSaveState(state.copy(lessons = state.lessons.filterNot { it.id == lesson.id }))
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Удалить урок")
                        }
                    }
                }
                OutlinedTextField(
                    value = newLessonSubject,
                    onValueChange = { newLessonSubject = it },
                    label = { Text("Предмет") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newLessonTime,
                        onValueChange = { newLessonTime = it },
                        label = { Text("Время (08:30 - 09:15)") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = newLessonRoom,
                        onValueChange = { newLessonRoom = it },
                        label = { Text("Кабинет") },
                        modifier = Modifier.weight(1f)
                    )
                }
                Button(
                    onClick = {
                        if (newLessonSubject.isNotBlank()) {
                            val updated = state.lessons + Lesson(
                                subject = newLessonSubject.trim(),
                                time = newLessonTime.trim().ifBlank { "08:30 - 09:15" },
                                room = newLessonRoom.trim()
                            )
                            onSaveState(state.copy(lessons = updated))
                            newLessonSubject = ""
                            newLessonTime = ""
                            newLessonRoom = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Добавить урок")
                }
            }
        }

        // Блок редактирования домашних заданий
        item {
            EditorCard(title = "Домашние задания") {
                state.homeworks.forEach { hw ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${hw.subject}: ${hw.task}", modifier = Modifier.weight(1f))
                        IconButton(onClick = {
                            onSaveState(state.copy(homeworks = state.homeworks.filterNot { it.id == hw.id }))
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Удалить задание")
                        }
                    }
                }
                OutlinedTextField(
                    value = newHwSubject,
                    onValueChange = { newHwSubject = it },
                    label = { Text("Предмет") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = newHwTask,
                    onValueChange = { newHwTask = it },
                    label = { Text("Задание") },
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        if (newHwSubject.isNotBlank() && newHwTask.isNotBlank()) {
                            val updated = state.homeworks + Homework(
                                subject = newHwSubject.trim(),
                                task = newHwTask.trim()
                            )
                            onSaveState(state.copy(homeworks = updated))
                            newHwSubject = ""
                            newHwTask = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Добавить ДЗ")
                }
            }
        }

        // Блок редактирования оценок
        item {
            EditorCard(title = "Оценки") {
                state.grades.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${item.subject}: ${item.grades.joinToString(", ")}", modifier = Modifier.weight(1f))
                        IconButton(onClick = {
                            onSaveState(state.copy(grades = state.grades.filterNot { it.id == item.id }))
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Удалить предмет")
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newGradeSubject,
                        onValueChange = { newGradeSubject = it },
                        label = { Text("Предмет") },
                        modifier = Modifier.weight(1.5f)
                    )
                    OutlinedTextField(
                        value = newGradeValue,
                        onValueChange = { newGradeValue = it },
                        label = { Text("Оценка (2-5)") },
                        modifier = Modifier.weight(1f)
                    )
                }
                Button(
                    onClick = {
                        val gradeInt = newGradeValue.trim().toIntOrNull()
                        if (newGradeSubject.isNotBlank() && gradeInt != null && gradeInt in 1..5) {
                            val existing = state.grades.find {
                                it.subject.equals(newGradeSubject.trim(), ignoreCase = true)
                            }
                            val updatedGrades = if (existing != null) {
                                state.grades.map {
                                    if (it.id == existing.id) it.copy(grades = it.grades + gradeInt) else it
                                }
                            } else {
                                state.grades + SubjectGrade(
                                    subject = newGradeSubject.trim(),
                                    grades = listOf(gradeInt)
                                )
                            }
                            onSaveState(state.copy(grades = updatedGrades))
                            newGradeSubject = ""
                            newGradeValue = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Добавить оценку")
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun EditorCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            content()
        }
    }
}
