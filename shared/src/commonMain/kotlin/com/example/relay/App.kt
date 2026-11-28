package com.example.relay

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.relay.data.TaskRepository
import com.example.relay.presentation.TaskUiState
import com.example.relay.presentation.TaskViewModel
import com.example.relay.theme.RelayTheme

@Composable
fun App(taskRepository: TaskRepository){
    val viewModel: TaskViewModel = viewModel {
        TaskViewModel(taskRepository)
    }

    val uiState by viewModel.uiState.collectAsState()

    AppContent(
        uiState = uiState,
        onAddTask = viewModel::addTask,
        onDeleteTask = viewModel::deleteTask,
        onSetTaskCompletion = viewModel::setTaskCompletion,
        onAddSubtask = viewModel::addSubtask,
        onDeleteSubtask = viewModel::deleteSubtask,
        onSetSubtaskCompletion = viewModel::setSubtaskCompletion,
    )
}

@Composable
fun AppContent(
    uiState: TaskUiState,
    onAddTask: (String) -> Unit,
    onDeleteTask: (String) -> Unit,
    onSetTaskCompletion: (String, Boolean) -> Unit,
    onAddSubtask: (String, String) -> Unit,
    onDeleteSubtask: (String, String) -> Unit,
    onSetSubtaskCompletion: (String, String, Boolean) -> Unit
){
    RelayTheme{
        val tasks = uiState.tasks

        var taskTitle by remember { mutableStateOf("") }
        var showAddSubtaskDialog by remember { mutableStateOf(false) }
        var targetTaskId by remember{ mutableStateOf<String?>(null) }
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
                if(!uiState.isLoading){
                    Text(
                        text = "$activeTaskCount active · $completedTaskCount completed",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                }
                if (uiState.errorMessage != null){
                    Text(
                        text = uiState.errorMessage,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    if (uiState.isLoading){
                        CircularProgressIndicator()
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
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
                                                onSetTaskCompletion(task.id, checked)
                                            },
                                            onRemoveClicked = {
                                                onDeleteTask(task.id)
                                            },
                                            onSubtaskCompletedChange = { subtask, checked ->
                                                onSetSubtaskCompletion(task.id, subtask.id, checked)
                                            },
                                            onSubtaskRemoveClicked = { subtask ->
                                                onDeleteSubtask(task.id, subtask.id)
                                            },
                                            onAddSubtaskClicked = {
                                                targetTaskId = task.id
                                                showAddSubtaskDialog = true
                                            }
                                        )
                                    }
                                }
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
                                onAddTask(taskTitle)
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

                                onAddSubtask(targetTaskId ?: return@Button, subtaskTitle)
                                subtaskTitle = ""
                                targetTaskId = null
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
                                targetTaskId = null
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