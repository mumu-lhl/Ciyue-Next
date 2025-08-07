package org.eu.mumulhl.ciyue.next.db

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import org.eu.mumulhl.ciyue.next.Database
import java.io.File

actual class DatabaseDriverFactory {
    actual fun createDriver(): SqlDriver {
        val driver: SqlDriver = JdbcSqliteDriver("jdbc:sqlite:app.db")
        if (!File("app.db").exists()) {
            Database.Schema.create(driver)
        }
        return driver
    }
}
