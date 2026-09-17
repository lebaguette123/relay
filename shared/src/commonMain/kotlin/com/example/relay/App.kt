package com.example.relay

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

@Composable
fun App(){
    MaterialTheme{
        val mathPractice = Subtask(
            id="1",
            title = "Math practice"
        )
        val readingPractice = Subtask(
            id="2",
            title = "Reading practice"
        )
        val mistakesReview = Subtask(
            id = "3",
            title = "Review mistakes"
        )
        val recordScore = Subtask(
            id ="4",
            title = "Record score"
        )

        val subtasks = listOf(
            mathPractice,
            readingPractice,
            mistakesReview,
            recordScore
        )

        var psatPractice by remember { mutableStateOf(
                Task(
                    id ="1",
                    title = "PSAT Practice",
                    subtasks = subtasks
                )
            )
        }

        fun updateTask(completed:Boolean){
            psatPractice = psatPractice.copy(
                completed = completed,
                subtasks = psatPractice.subtasks.map{ subtask ->
                    subtask.copy(completed = completed)
                }
            )
        }

        fun updateSubTask(target: Subtask, completed: Boolean){
            val newSubtasks = psatPractice.subtasks.map { subtask ->
                if (subtask.id == target.id) {
                    subtask.copy(completed = completed)
                } else {
                    subtask
                }
            }
            psatPractice = psatPractice.copy(
                subtasks = newSubtasks,
                completed = newSubtasks.all{ subtask -> subtask.completed }
            )
        }

        Column{
            Row{
                Checkbox(
                    checked = psatPractice.completed,
                    onCheckedChange = { checked ->
                        updateTask(checked)
                    }
                )
                Text(psatPractice.title)
            }

            psatPractice.subtasks.forEach { subtask ->
                SubtaskRow(
                    subtask = subtask,
                    onCompletedChange = { checked ->
                        updateSubTask(subtask, checked)
                    }
                )
            }
        }
    }
}

@Composable
fun SubtaskRow(
    subtask: Subtask,
    onCompletedChange: (Boolean) -> Unit
){
    Row{
        Checkbox(
            checked=subtask.completed,
            onCheckedChange = { checked ->
                onCompletedChange(checked)
            }
        )
        Text(subtask.title)
    }
}