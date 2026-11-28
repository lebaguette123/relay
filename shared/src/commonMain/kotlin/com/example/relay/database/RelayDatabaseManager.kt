package com.example.relay.database

import app.cash.sqldelight.db.SqlDriver

class RelayDatabaseManager(
    driverFactory: DatabaseDriverFactory
) {
    private val driver: SqlDriver = driverFactory.createDriver()

    val database = RelayDatabase(driver)

    fun close() {
        driver.close()
    }
}