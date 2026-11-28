package com.example.relay

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.example.relay.data.TaskRepository
import com.example.relay.database.JvmDatabaseDriverFactory
import com.example.relay.database.RelayDatabaseManager

fun main() {
    val databaseManager = RelayDatabaseManager(
        JvmDatabaseDriverFactory()
    )
    val taskRepository = TaskRepository(databaseManager.database)

    try {
        application {
            Window(
                onCloseRequest = ::exitApplication,
                title = "Relay",
            ) {
                App(taskRepository = taskRepository)
            }
        }
    } finally {
        databaseManager.close()
    }
}
