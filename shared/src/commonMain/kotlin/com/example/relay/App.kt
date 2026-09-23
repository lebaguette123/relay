package com.example.relay

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
                subtasks = newSubtaskList,
                completed = newSubtaskList.all { subtask -> subtask.completed }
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
            val newSubtaskList = targetTask.subtasks-targetSubtask
            val newTask = targetTask.copy(
                subtasks = newSubtaskList,
                completed = if (newSubtaskList.isEmpty()){
                    targetTask.completed
                } else {
                    newSubtaskList.all{ subtask -> subtask.completed}
                }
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

        fun updateSubtask(targetTask: Task, targetSubtask: Subtask, completed: Boolean){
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

        var taskTitle by remember { mutableStateOf("") }
        var showAddSubtaskDialog by remember { mutableStateOf(false) }
        var targetTask by remember{ mutableStateOf<Task?>(null) }
        var subtaskTitle by remember{ mutableStateOf("") }
        var showAddTaskDialog by remember { mutableStateOf(false) }


        Column(
            modifier = Modifier
                .safeDrawingPadding()
                .padding(horizontal = 12.dp)
        ){
            tasks.forEachIndexed { index, task ->
                TaskRow(
                    task = task,
                    onCompletedChange = { checked ->
                        updateTask(task, checked)
                    },
                    onRemoveClicked = {
                        removeTask(task)
                    },
                    onSubtaskCompletedChange = { subtask, checked ->
                        updateSubtask(task, subtask, checked)
                    },
                    onSubtaskRemoveClicked = { subtask ->
                        removeSubtask(task, subtask)
                    },
                    onAddSubtaskClicked = {
                        targetTask = task
                        showAddSubtaskDialog = true
                    }
                )
                if (index < tasks.lastIndex){
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }
            Button(
                onClick = {
                    showAddTaskDialog = true
                },
                modifier = Modifier.padding(top = 12.dp),
                contentPadding = PaddingValues(
                    horizontal = 20.dp,
                    vertical = 8.dp
                ),
                shape = RoundedCornerShape(4.dp)
            ) {
                Text(
                    text = "+  Task",
                    fontSize = 16.sp
                )
            }
        }

        if(showAddTaskDialog){
            AlertDialog(
                onDismissRequest = {
                    showAddTaskDialog = false
                },
                title = {
                    Text("Add Task")
                },
                text = {
                    TextField(
                        value = taskTitle,
                        onValueChange = { newText ->
                            taskTitle = newText
                        },
                        placeholder = {
                            Text("Task name")
                        }
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if(taskTitle.isBlank()) return@Button
                            addTask(taskTitle)
                            taskTitle = ""
                            showAddTaskDialog = false
                        }
                    ){
                        Text("Add")
                    }
                },
                dismissButton = {
                    Button(
                        onClick = {
                            taskTitle = ""
                            showAddTaskDialog = false
                        }
                    ){
                        Text("Cancel")
                    }
                }
            )
        }

        if(showAddSubtaskDialog){
            AlertDialog(
                onDismissRequest = {
                    showAddSubtaskDialog = false
                },
                title = {
                    Text("Add Subtask")
                },
                text = {
                    TextField(
                        value = subtaskTitle,
                        onValueChange = { newText ->
                            subtaskTitle = newText
                        },
                        placeholder = {
                            Text("Subtask name")
                        }
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if(subtaskTitle.isBlank()) return@Button

                            targetTask?.let { task ->
                                addSubtask(task, subtaskTitle)
                            }
                            subtaskTitle = ""
                            targetTask = null
                            showAddSubtaskDialog = false
                        }
                    ){
                        Text("Add")
                    }
                },
                dismissButton = {
                    Button(
                        onClick = {
                            subtaskTitle = ""
                            targetTask = null
                            showAddSubtaskDialog = false
                        }
                    ){
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
fun SubtaskRow(
    subtask: Subtask,
    onCompletedChange: (Boolean) -> Unit,
    onRemoveClicked: () -> Unit
){
    Row(
        verticalAlignment = Alignment.CenterVertically
    ){
        Checkbox(
            checked=subtask.completed,
            onCheckedChange = { checked ->
                onCompletedChange(checked)
            },
            modifier = Modifier.padding(start = 16.dp).size(20.dp),
            checkmarkStroke = Stroke(width = 2.0f),
            outlineStroke = Stroke(width = 2.0f),
            colors = CheckboxDefaults.colors(

            )
        )
        Text(
            text = subtask.title,
            fontSize = 14.sp,
            modifier = Modifier.padding(start = 4.dp).weight(1f)
        )
        IconButton(
            onClick = {
                onRemoveClicked()
            }
        ){
            Icon(
                imageVector = CloseSmall,
                contentDescription = "Remove",
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun TaskRow(
    task: Task,
    onCompletedChange: (Boolean) -> Unit,
    onRemoveClicked: () -> Unit,
    onSubtaskCompletedChange: (Subtask, Boolean) -> Unit,
    onSubtaskRemoveClicked: (Subtask) -> Unit,
    onAddSubtaskClicked: () -> Unit
){
    var expanded by remember { mutableStateOf(false) }
    Column{
        Row(
            verticalAlignment = Alignment.CenterVertically
        ){
            IconButton(
                onClick = {
                    expanded = !expanded
                }
            ){
                Icon(
                    imageVector = if(expanded){
                        KeyboardArrowDown
                    } else {
                        KeyboardArrowRight
                    },
                    contentDescription = "Expand task"
                )
            }
            Checkbox(
                checked = task.completed,
                onCheckedChange = { checked ->
                    onCompletedChange(checked)
                },
                modifier = Modifier.size(24.dp),
                checkmarkStroke = Stroke(width = 2f),
                outlineStroke = Stroke(width = 2f)
            )
            Text(
                text = task.title,
                modifier = Modifier.weight(1f).padding(start = 4.dp),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
            IconButton(
                onClick = {
                    onRemoveClicked()
                }
            ){
                Icon(
                    imageVector = CloseSmall,
                    contentDescription = "Remove",
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        if(expanded){
            ExpandedTaskContent(task,
                onSubtaskCompletedChange,
                onSubtaskRemoveClicked,
                onAddSubtaskClicked)
        }
    }
}

@Composable
fun ExpandedTaskContent(
    task:Task,
    onSubtaskCompletedChange: (Subtask, Boolean) -> Unit,
    onSubtaskRemoveClicked: (Subtask) -> Unit,
    onAddSubtaskClicked: () -> Unit
){
    Column(
        modifier = Modifier.padding(start = 52.dp)
    ){
        task.subtasks.forEach{ subtask ->
            SubtaskRow(
                subtask = subtask,
                onCompletedChange = { checked ->
                    onSubtaskCompletedChange(subtask, checked)
                },
                onRemoveClicked = {
                    onSubtaskRemoveClicked(subtask)
                }
            )
        }
        Spacer(
            modifier = Modifier.height(4.dp)
        )
        OutlinedButton(
            onClick = {
                onAddSubtaskClicked()
            },
            modifier = Modifier.padding(
                start = 32.dp,
                top = 2.dp
            ),
            contentPadding = PaddingValues(
                horizontal = 8.dp,
                vertical = 2.dp
            ),
            shape = RoundedCornerShape(4.dp)
        ){
            Text(
                text = "+  Subtask",
                fontSize = 14.sp
            )
        }
    }
}