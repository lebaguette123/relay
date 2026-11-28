package com.example.relay.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.relay.Subtask
import com.example.relay.Task
import com.example.relay.data.TaskRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlin.uuid.Uuid

class TaskViewModel(
    private val repository: TaskRepository
) : ViewModel() {
    private val _uiState: MutableStateFlow<TaskUiState> = MutableStateFlow(TaskUiState())
    val uiState: StateFlow<TaskUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeTasks()
                .catch { error ->
                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Failed to load tasks."
                        )
                    }

                }
                .collect { tasks ->
                    _uiState.update { currentState ->
                        currentState.copy(
                            tasks = tasks,
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                }
        }
    }

    private fun launchOperation(operation: suspend () -> Unit){
        viewModelScope.launch {
            try{
                operation()
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception){
                _uiState.update { currentState ->
                    currentState.copy(
                        errorMessage = error.message ?: "An operation failed."
                    )
                }
            }
        }
    }


    fun addTask(title: String){
        if (title.isBlank()) { return }

        val task = Task(
            id = Uuid.random().toString(),
            title = title.trim()
        )

        launchOperation {
            repository.addTask(task)
        }
    }

    fun deleteTask(taskId: String){
        launchOperation {
            repository.deleteTask(taskId)
        }
    }

    fun setTaskCompletion(taskId: String, completed: Boolean){
        launchOperation {
            repository.setTaskCompletion(taskId, completed)
        }
    }

    fun updateTaskDetails(
        taskId: String,
        title: String,
        dueDate: LocalDate?,
        dueTime: LocalTime?
    ) {
        if (title.isBlank()) { return }

        launchOperation {
            repository.updateTaskDetails(
                taskId,
                title = title.trim(),
                dueDate,
                dueTime
            )
        }
    }

    fun addSubtask(taskId: String, title: String){
        if (title.isBlank()) { return }

        val subtask = Subtask(
            id = Uuid.random().toString(),
            title = title.trim()
        )

        launchOperation {
            repository.addSubtask(
                taskId,
                subtask
            )
        }
    }

    fun deleteSubtask(taskId: String, subtaskId: String){
        launchOperation {
            repository.deleteSubtask(
                taskId,
                subtaskId
            )
        }
    }

    fun updateSubtaskDetails(
        subtaskId: String,
        title: String,
        dueDate: LocalDate?,
        dueTime: LocalTime?
    ){
        if (title.isBlank()) { return }

        launchOperation {
            repository.updateSubtaskDetails(
                subtaskId,
                title = title.trim(),
                dueDate,
                dueTime
            )
        }
    }

    fun setSubtaskCompletion(
        taskId: String,
        subtaskId: String,
        completed: Boolean
    ){
        launchOperation {
            repository.setSubtaskCompletion(
                taskId,
                subtaskId,
                completed
            )
        }
    }

    fun reorderSubtasks(
        taskId: String,
        orderedSubtaskIds: List<String>
    ) {
        launchOperation {
            repository.reorderSubtasks(
                taskId,
                orderedSubtaskIds
            )
        }
    }

    fun reorderTasks(
        orderedSubtaskIds: List<String>
    ) {
        launchOperation {
            repository.reorderTasks(orderedSubtaskIds)
        }
    }

}