package com.example.relay

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

data class Task(
    val id: String,
    val title: String,
    val subtasks: List<Subtask> = emptyList(),
    val completed: Boolean = false,
    val dueDate: LocalDate? = null,
    val dueTime: LocalTime? = null
)
