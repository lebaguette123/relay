package com.example.relay

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlin.uuid.Uuid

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

        var tasks by remember {
            mutableStateOf(
                listOf(
                    Task(
                        id="1",
                        title="PSAT practice",
                        subtasks = subtasks
                    ),
                    Task(
                        id="2",
                        title = "Buy groceries",
                        subtasks = subtasks
                    ),
                )
            )
        }

        fun addTask(title: String){
            val newTask = Task(
                id = Uuid.random().toString(),
                title = title,
            )

            tasks = tasks + newTask
        }

        fun removeTask(target: Task){
            tasks = tasks-target
        }

        fun addSubtask(targetTask: Task, title: String){
            val newSubtask = Subtask(
                id = Uuid.random().toString(),
                title = title
            )
            val newSubtaskList = targetTask.subtasks + newSubtask
            val newTask = targetTask.copy(
                subtasks = newSubtaskList
            )
            tasks = tasks.map{ task ->
                if(task.id == targetTask.id){
                    newTask
                } else {
                    task
                }
            }
        }

        fun removeSubtask(targetTask: Task, targetSubtask: Subtask){
            val newTask = targetTask.copy(
                subtasks = targetTask.subtasks-targetSubtask
            )
            tasks = tasks.map{ task ->
                if(task.id == targetTask.id){
                    newTask
                } else {
                    task
                }
            }
        }

        fun updateTask(target: Task, completed:Boolean){
            tasks = tasks.map{ task ->
                if(task.id == target.id){
                    task.copy(
                        completed = completed,
                        subtasks = task.subtasks.map{ subtask ->
                            subtask.copy(completed = completed)
                        }
                    )
                } else {
                    task
                }
            }
        }

        fun updateSubTask(targetTask: Task, targetSubtask: Subtask, completed: Boolean){
            val newSubtasks = targetTask.subtasks.map { subtask ->
                if (subtask.id == targetSubtask.id) {
                    subtask.copy(completed = completed)
                } else {
                    subtask
                }
            }
            tasks = tasks.map { task ->
                if (task.id == targetTask.id){
                    task.copy(
                        subtasks = newSubtasks,
                        completed = newSubtasks.all { subtask -> subtask.completed }
                    )
                } else {
                    task
                }
            }
        }

        var taskTitle by remember {
            mutableStateOf("")
        }

        Column{
            tasks.forEach { task ->
                Row{
                    Checkbox(
                        checked = task.completed,
                        onCheckedChange = { checked ->
                            updateTask(task, checked)
                        }
                    )
                    Text(task.title)
                }

                task.subtasks.forEach { subtask ->
                    SubtaskRow(
                        subtask = subtask,
                        onCompletedChange = { checked ->
                            updateSubTask(task,subtask, checked)
                        }
                    )
                }
                Button(
                    onClick = {
                        addSubtask(task, "Test")
                    },
                    content = { Text("Add subtask")}
                )
            }
            Button(
                onClick = {
                    if(taskTitle.isBlank()) return@Button
                    addTask(taskTitle)
                    taskTitle = ""
                }
            ) {
                Text("Add Task")
            }

            TextField(
                value = taskTitle,
                onValueChange = { newText ->
                    taskTitle = newText
                },
                placeholder = { Text("New task title") }
            )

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