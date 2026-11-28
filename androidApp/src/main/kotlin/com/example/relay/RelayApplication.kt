package com.example.relay

import android.app.Application
import com.example.relay.data.TaskRepository
import com.example.relay.database.AndroidDatabaseDriverFactory
import com.example.relay.database.RelayDatabaseManager

class RelayApplication : Application() {
    lateinit var taskRepository: TaskRepository
        private set
    lateinit var databaseManager: RelayDatabaseManager
        private set

    override fun onCreate() {
        super.onCreate()

        databaseManager = RelayDatabaseManager(
            AndroidDatabaseDriverFactory(this)
        )
        taskRepository = TaskRepository(databaseManager.database)
    }
}