package com.example.relay

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.relay.theme.RelayTheme
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
@Composable
fun App(){
    RelayTheme{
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
        val activeTaskCount = tasks.count { !it.completed }
        val completedTaskCount = tasks.count { it.completed }


        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.onBackground
        ){
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .padding(horizontal = 12.dp)
            ){
                Text(
                    text = "Tasks",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(
                        top = 16.dp,
                        bottom = 2.dp
                    )
                )
                Text(
                    text = "$activeTaskCount active · $completedTaskCount completed",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(
                        items = tasks,
                        key = { _, task -> task.id}
                    ){ _, task ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                        ){
                            Column(
                                modifier = Modifier.padding(12.dp)
                            ){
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
                            }
                        }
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
                    shape = RoundedCornerShape(8.dp)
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
                            },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                cursorColor = MaterialTheme.colorScheme.primary,
                                focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                                unfocusedIndicatorColor = MaterialTheme.colorScheme.outline
                            )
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
                        TextButton(
                            onClick = {
                                taskTitle = ""
                                showAddTaskDialog = false
                            }
                        ) {
                            Text("Cancel")
                        }
                    },
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    textContentColor = MaterialTheme.colorScheme.onSurfaceVariant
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
                            },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                cursorColor = MaterialTheme.colorScheme.primary,
                                focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                                unfocusedIndicatorColor = MaterialTheme.colorScheme.outline
                            )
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
                        TextButton(
                            onClick = {
                                subtaskTitle = ""
                                targetTask = null
                                showAddSubtaskDialog = false
                            }
                        ){
                            Text("Cancel")
                        }
                    },
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    textContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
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
        RelayCheckbox(
            checked = subtask.completed,
            onCheckedChange = onCompletedChange,
            visibleSize = 18.dp,
            checkedColor = MaterialTheme.colorScheme.secondary,
            uncheckedBorderColor = MaterialTheme.colorScheme.secondary,
            checkmarkColor = MaterialTheme.colorScheme.background,
            modifier = Modifier.padding(start = 16.dp)
        )
        Text(
            text = subtask.title,
            fontSize = 14.sp,
            modifier = Modifier.weight(1f).padding(start = 8.dp),
            color = if (subtask.completed){
                MaterialTheme.colorScheme.onSurfaceVariant
            } else {
                MaterialTheme.colorScheme.onSurface
            }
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
            RelayCheckbox(
                checked = task.completed,
                onCheckedChange = onCompletedChange,
                visibleSize = 26.dp,
                checkedColor = MaterialTheme.colorScheme.primary,
                uncheckedBorderColor = MaterialTheme.colorScheme.primary,
                checkmarkColor = MaterialTheme.colorScheme.background
            )
            Text(
                text = task.title,
                modifier = Modifier.weight(1f).padding(start = 12.dp),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (task.completed){
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
            IconButton(
                onClick = {
                    onRemoveClicked()
                },
                modifier = Modifier.padding(end = 16.dp)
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
    Surface(
        modifier = Modifier
            .padding(horizontal = 8.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurface
    ){
        Column(
            modifier = Modifier.padding(8.dp)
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
                    horizontal = 14.dp,
                    vertical = 8.dp
                ),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                    contentColor = MaterialTheme.colorScheme.primary
                ),
                border = BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                )
            ){
                Text(
                    text = "+  Subtask",
                    fontSize = 14.sp
                )
            }
        }
    }
}