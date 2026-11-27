package com.example.relay.database

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import java.io.File
import java.util.Properties

class JvmDatabaseDriverFactory : DatabaseDriverFactory {
    override fun createDriver() : SqlDriver {
        val dataDirectory = System.getenv("LOCALAPPDATA")
            ?.takeIf { it.isNotBlank() }
            ?.let { File(it, "Relay") }
            ?: File(System.getProperty("user.home"), ".relay")

        if (!dataDirectory.exists() && !dataDirectory.mkdirs()){
            error("Could not create database directory: $dataDirectory")
        }

        val databaseFile = File(dataDirectory, "relay.db")
        val databaseUrl =
            "jdbc:sqlite:${databaseFile.absolutePath.replace('\\', '/')}"

        val properties = Properties().apply {
            put("foreign_keys", "true")
        }

        return JdbcSqliteDriver(
            databaseUrl,
            properties,
            RelayDatabase.Schema
        )
    }
}