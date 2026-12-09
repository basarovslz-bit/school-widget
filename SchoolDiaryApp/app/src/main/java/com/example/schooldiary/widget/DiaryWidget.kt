package com.example.schooldiary.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.schooldiary.MainActivity
import com.example.schooldiary.data.DiaryRepository
import com.example.schooldiary.data.DiaryState
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Приёмник виджета для обновления на главном экране.
 */
class DiaryWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = DiaryWidget()
}

/**
 * Современный тёмный виджет школьного дневника на базе Jetpack Glance.
 */
class DiaryWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repository = DiaryRepository(context)
        val state = repository.getState()

        provideContent {
            DiaryWidgetContent(state = state)
        }
    }
}

@Composable
private fun DiaryWidgetContent(state: DiaryState) {
    val now = LocalDateTime.now()
    val timeText = now.format(DateTimeFormatter.ofPattern("HH:mm"))
    val dateText = now.format(DateTimeFormatter.ofPattern("d MMM, E", Locale("ru")))

    val bgDark = ColorProvider(Color(0xFF12141A))
    val cardDark = ColorProvider(Color(0xFF1C2029))
    val textPrimary = ColorProvider(Color(0xFFF3F4F6))
    val textSecondary = ColorProvider(Color(0xFF9CA3AF))
    val accentBlue = ColorProvider(Color(0xFF60A5FA))
    val accentGreen = ColorProvider(Color(0xFF34D399))

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(bgDark)
            .cornerRadius(20.dp)
            .padding(12.dp)
            .clickable(actionStartActivity<MainActivity>())
    ) {
        // Верхняя панель: время, дата и погода
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = timeText,
                    style = TextStyle(
                        color = textPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = dateText,
                    style = TextStyle(
                        color = textSecondary,
                        fontSize = 11.sp
                    )
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${state.city}: ${state.weatherTemp}",
                    style = TextStyle(
                        color = accentBlue,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                )
                Text(
                    text = state.weatherDesc,
                    style = TextStyle(
                        color = textSecondary,
                        fontSize = 10.sp
                    )
                )
            }
        }

        Spacer(modifier = GlanceModifier.height(8.dp))

        // Основная часть: расписание и домашка/средний балл
        Row(modifier = GlanceModifier.fillMaxWidth().defaultWeight()) {
            // Левая колонка — уроки
            Column(
                modifier = GlanceModifier
                    .defaultWeight()
                    .background(cardDark)
                    .cornerRadius(12.dp)
                    .padding(8.dp)
            ) {
                Text(
                    text = "Уроки",
                    style = TextStyle(
                        color = accentBlue,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(modifier = GlanceModifier.height(4.dp))
                state.lessons.take(3).forEach { lesson ->
                    Text(
                        text = "• ${lesson.subject}",
                        style = TextStyle(color = textPrimary, fontSize = 10.sp),
                        maxLines = 1
                    )
                }
                if (state.lessons.isEmpty()) {
                    Text(
                        text = "Нет уроков",
                        style = TextStyle(color = textSecondary, fontSize = 10.sp)
                    )
                }
            }

            Spacer(modifier = GlanceModifier.width(8.dp))

            // Правая колонка — ДЗ и средний балл
            Column(
                modifier = GlanceModifier
                    .defaultWeight()
                    .background(cardDark)
                    .cornerRadius(12.dp)
                    .padding(8.dp)
            ) {
                val avgText = String.format(Locale.US, "%.2f", state.totalAverageGrade())
                Text(
                    text = "Ср. балл: $avgText",
                    style = TextStyle(
                        color = accentGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(modifier = GlanceModifier.height(4.dp))
                val activeHw = state.homeworks.filter { !it.isDone }.take(2)
                activeHw.forEach { hw ->
                    Text(
                        text = "${hw.subject}: ${hw.task}",
                        style = TextStyle(color = textPrimary, fontSize = 10.sp),
                        maxLines = 1
                    )
                }
                if (activeHw.isEmpty()) {
                    Text(
                        text = "Всё выполнено!",
                        style = TextStyle(color = textSecondary, fontSize = 10.sp)
                    )
                }
            }
        }
    }
}
