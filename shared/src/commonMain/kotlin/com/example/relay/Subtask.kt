package com.example.relay

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

data class Subtask(
    val id: String,
    val title: String,
    val completed: Boolean = false,
    val dueDate: LocalDate? = null,
    val dueTime: LocalTime? = null
)
