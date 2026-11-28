package com.example.relay.data

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.example.relay.Task
import com.example.relay.Subtask
import com.example.relay.database.RelayDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

class TaskRepository(
    private val database: RelayDatabase
) {
    fun observeTasks(): Flow<List<Task>>{
        val tasksFlow = database.tasksQueries
            .getAllTasks()
            .asFlow()
            .mapToList(Dispatchers.IO)

        val subtasksFlow = database.subtasksQueries
            .getAllSubtasks()
            .asFlow()
            .mapToList(Dispatchers.IO)

        return combine(tasksFlow, subtasksFlow) { tasks, subtasks ->
            val subtasksByTask = subtasks.groupBy { it.task_id }

            tasks.map { task ->
                Task(
                    id = task.id,
                    title = task.title,
                    completed = task.completed,
                    dueDate = task.due_date?.let { LocalDate.parse(it) },
                    dueTime = task.due_time?.let { LocalTime.parse(it) },
                    subtasks = subtasksByTask[task.id].orEmpty().map { subtask ->
                        Subtask(
                            id = subtask.id,
                            title = subtask.title,
                            completed = subtask.completed,
                            dueDate = subtask.due_date?.let { LocalDate.parse(it) },
                            dueTime = subtask.due_time?.let { LocalTime.parse(it) }
                        )
                    }
                )
            }
        }
    }

    suspend fun addTask(task: Task) {
        withContext(Dispatchers.IO) {
            database.transaction {
                val position = database.tasksQueries
                    .getNextTaskPosition()
                    .executeAsOne()

                val taskCompleted = if (task.subtasks.isEmpty()){
                    task.completed
                } else {
                    task.subtasks.all { it.completed }
                }

                database.tasksQueries.insertTask(
                    task.id,
                    task.title,
                    taskCompleted,
                    task.dueDate?.toString(),
                    task.dueTime?.toString(),
                    position
                )

                task.subtasks.forEachIndexed { index, subtask ->
                    database.subtasksQueries.insertSubtask(
                        subtask.id,
                        task.id,
                        subtask.title,
                        subtask.completed,
                        subtask.dueDate?.toString(),
                        subtask.dueTime?.toString(),
                        index.toLong()
                    )
                }
            }
        }
    }

    suspend fun deleteTask(taskId: String){
        withContext(Dispatchers.IO){
            database.tasksQueries.deleteTask(taskId)
        }
    }

    suspend fun updateTaskDetails(
        taskId: String,
        title: String,
        dueDate: LocalDate?,
        dueTime: LocalTime?
    ) {
        withContext(Dispatchers.IO){
            database.tasksQueries.updateTaskDetails(
                title,
                dueDate?.toString(),
                dueTime?.toString(),
                taskId
            )
        }
    }

    suspend fun setTaskCompletion(
        taskId: String,
        completed: Boolean
    ){
        withContext(Dispatchers.IO) {
            database.transaction {
                database.tasksQueries.setTaskCompletion(
                    completed,
                    taskId
                )

                database.subtasksQueries.setSubtasksCompletionForTask(
                    completed,
                    taskId
                )
            }
        }
    }

    suspend fun addSubtask(taskId: String, subtask: Subtask) {
        withContext(Dispatchers.IO) {
            database.transaction {
                val position = database.subtasksQueries
                    .getNextSubtaskPosition(taskId)
                    .executeAsOne()

                database.subtasksQueries.insertSubtask(
                    subtask.id,
                    taskId,
                    subtask.title,
                    subtask.completed,
                    subtask.dueDate?.toString(),
                    subtask.dueTime?.toString(),
                    position
                )

                val subtasks = database.subtasksQueries
                    .getSubtasksForTask(taskId)
                    .executeAsList()

                database.tasksQueries.setTaskCompletion(
                    subtasks.all { it.completed },
                    taskId
                )
            }
        }
    }

    suspend fun updateSubtaskDetails(
        subtaskId: String,
        title: String,
        dueDate: LocalDate?,
        dueTime: LocalTime?
    ) {
        withContext(Dispatchers.IO) {
            database.subtasksQueries.updateSubtaskDetails(
                title,
                dueDate?.toString(),
                dueTime?.toString(),
                subtaskId
            )
        }
    }

    suspend fun setSubtaskCompletion(
        taskId: String,
        subtaskId: String,
        completed: Boolean
    ) {
        withContext(Dispatchers.IO) {
            database.transaction {
                val targetSubtask = database.subtasksQueries
                    .getSubtaskForTask(subtaskId, taskId)
                    .executeAsOneOrNull()

                if (targetSubtask != null) {
                    database.subtasksQueries.setSubtaskCompletion(
                        completed,
                        subtaskId,
                        taskId
                    )

                    val subtasks = database.subtasksQueries
                        .getSubtasksForTask(taskId)
                        .executeAsList()

                    database.tasksQueries.setTaskCompletion(
                        subtasks.all { it.completed },
                        taskId
                    )
                }
            }
        }
    }

    suspend fun deleteSubtask(
        taskId: String,
        subtaskId: String
    ) {
        withContext(Dispatchers.IO) {
            database.transaction {
                val targetSubtask = database.subtasksQueries
                    .getSubtaskForTask(subtaskId, taskId)
                    .executeAsOneOrNull()

                if (targetSubtask != null) {
                    database.subtasksQueries.deleteSubtask(
                        subtaskId,
                        taskId
                    )

                    val subtasks = database.subtasksQueries
                        .getSubtasksForTask(taskId)
                        .executeAsList()

                    if (subtasks.isNotEmpty()) {
                        database.tasksQueries.setTaskCompletion(
                            subtasks.all { it.completed },
                            taskId
                        )
                    }
                }
            }
        }
    }

    suspend fun reorderTasks(orderedTaskIds: List<String>){
        withContext(Dispatchers.IO){
            database.transaction {
                val existingIds = database.tasksQueries
                    .getAllTasks()
                    .executeAsList()
                    .map { it.id }

                require(
                    orderedTaskIds.size == existingIds.size &&
                    orderedTaskIds.toSet() == existingIds.toSet()
                ) {
                    "Reordered task IDs must contain every existing task exactly once."
                }

                orderedTaskIds.forEachIndexed { index, taskId ->
                    database.tasksQueries.updateTaskPosition(
                        index.toLong(),
                        taskId
                    )
                }
            }
        }
    }

    suspend fun reorderSubtasks(
        taskId: String,
        orderedSubtaskIds: List<String>
    ) {
        withContext(Dispatchers.IO) {
            database.transaction {
                val existingIds = database.subtasksQueries
                    .getSubtasksForTask(taskId)
                    .executeAsList()
                    .map { it.id }

                require(
                    orderedSubtaskIds.size == existingIds.size &&
                            orderedSubtaskIds.toSet() == existingIds.toSet()
                ) {
                    "Reordered subtask IDs must contain every existing subtask exactly once."
                }

                orderedSubtaskIds.forEachIndexed { index, subtaskId ->
                    database.subtasksQueries.updateSubtaskPosition(
                        index.toLong(),
                        subtaskId
                    )
                }
            }
        }
    }
}