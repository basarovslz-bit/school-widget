package com.example.schooldiary

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.glance.appwidget.updateAll
import com.example.schooldiary.data.DiaryRepository
import com.example.schooldiary.data.DiaryState
import com.example.schooldiary.ui.screens.EditScreen
import com.example.schooldiary.ui.screens.HomeScreen
import com.example.schooldiary.ui.screens.WebViewScreen
import com.example.schooldiary.ui.theme.SchoolDiaryTheme
import com.example.schooldiary.widget.DiaryWidget
import kotlinx.coroutines.launch

/**
 * Главная активность приложения с нижней навигацией.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = DiaryRepository(applicationContext)

        setContent {
            SchoolDiaryTheme {
                val state by repository.diaryStateFlow.collectAsState(initial = DiaryState())
                val scope = rememberCoroutineScope()
                var selectedTab by remember { mutableIntStateOf(0) }

                val saveAndRefreshWidget: (DiaryState) -> Unit = { newState ->
                    scope.launch {
                        repository.saveState(newState)
                        DiaryWidget().updateAll(applicationContext)
                    }
                }

                Scaffold(
                    bottomBar = {
                        NavigationBar {
                            NavigationBarItem(
                                selected = selectedTab == 0,
                                onClick = { selectedTab = 0 },
                                icon = { Icon(Icons.Default.Home, contentDescription = "Главная") },
                                label = { Text("Главная") }
                            )
                            NavigationBarItem(
                                selected = selectedTab == 1,
                                onClick = { selectedTab = 1 },
                                icon = { Icon(Icons.Default.Edit, contentDescription = "Редактор") },
                                label = { Text("Редактор") }
                            )
                            NavigationBarItem(
                                selected = selectedTab == 2,
                                onClick = { selectedTab = 2 },
                                icon = { Icon(Icons.Default.Language, contentDescription = "Дневник") },
                                label = { Text("Дневник") }
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        when (selectedTab) {
                            0 -> HomeScreen(
                                state = state,
                                onToggleHomework = { hwId ->
                                    val updated = state.homeworks.map {
                                        if (it.id == hwId) it.copy(isDone = !it.isDone) else it
                                    }
                                    saveAndRefreshWidget(state.copy(homeworks = updated))
                                }
                            )
                            1 -> EditScreen(
                                state = state,
                                onSaveState = saveAndRefreshWidget
                            )
                            2 -> WebViewScreen(url = state.diaryUrl)
                        }
                    }
                }
            }
        }
    }
}
