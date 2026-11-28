package com.example.relay

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.relay.presentation.TaskUiState

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)

        val taskRepository = (application as RelayApplication).taskRepository

        setContent {
            App(taskRepository = taskRepository)
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    AppContent(
        uiState = TaskUiState(
            tasks = listOf(
                Task(
                    id = "preview-1",
                    title = "PSAT practice",
                    subtasks = listOf(
                        Subtask(
                            id = "subtask-1",
                            title = "Math practice"
                        ),
                        Subtask(
                            id = "subtask-2",
                            title = "Reading practice",
                            completed = true
                        )
                    )
                ),
                Task(
                    id = "preview-2",
                    title = "Buy groceries",
                    completed = true
                )
            ),
            isLoading = false
        ),
        onAddTask = { _ -> },
        onDeleteTask = { _ -> },
        onSetTaskCompletion = { _, _ -> },
        onAddSubtask = { _, _ -> },
        onDeleteSubtask = { _, _ -> },
        onSetSubtaskCompletion = { _, _, _ -> }
    )
}