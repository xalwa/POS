package org.example.adapters.sqlite

import java.nio.file.Path
import java.sql.Connection
import java.sql.DriverManager

internal fun <T> withSqliteConnection(databasePath: Path, action: (Connection) -> T): T =
    DriverManager.getConnection("jdbc:sqlite:${databasePath.toAbsolutePath()}").use { connection ->
        connection.createStatement().use { it.execute("PRAGMA foreign_keys = ON") }
        action(connection)
    }
