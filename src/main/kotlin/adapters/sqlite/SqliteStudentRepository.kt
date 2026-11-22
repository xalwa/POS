package org.example.adapters.sqlite

import org.example.application.StudentRepository
import org.example.domain.Student
import java.nio.file.Path
import java.sql.ResultSet
import java.util.UUID

class SqliteStudentRepository(private val databasePath: Path) : StudentRepository {
    init {
        withSqliteConnection(databasePath) { connection ->
            connection.createStatement().use { statement ->
                statement.executeUpdate(
                    """
                    CREATE TABLE IF NOT EXISTS students (
                        id TEXT PRIMARY KEY NOT NULL,
                        name TEXT NOT NULL
                    )
                    """.trimIndent(),
                )
            }
        }
    }

    override fun save(student: Student) {
        val sql = """
            INSERT INTO students (id, name) VALUES (?, ?)
            ON CONFLICT(id) DO UPDATE SET name = excluded.name
        """.trimIndent()
        withSqliteConnection(databasePath) { connection ->
            connection.prepareStatement(sql).use { statement ->
                statement.setString(1, student.id.toString())
                statement.setString(2, student.name)
                statement.executeUpdate()
            }
        }
    }

    override fun findById(id: UUID): Student? = withSqliteConnection(databasePath) { connection ->
        connection.prepareStatement("SELECT id, name FROM students WHERE id = ?").use { statement ->
            statement.setString(1, id.toString())
            statement.executeQuery().use { rows ->
                if (rows.next()) rows.toStudent() else null
            }
        }
    }

    override fun findAll(): List<Student> = buildList {
        withSqliteConnection(databasePath) { connection ->
            connection.createStatement().use { statement ->
                // Keep the insertion order of the in-memory repository.
                statement.executeQuery("SELECT id, name FROM students ORDER BY rowid").use { rows ->
                    while (rows.next()) {
                        add(rows.toStudent())
                    }
                }
            }
        }
    }

    private fun ResultSet.toStudent(): Student = Student(UUID.fromString(getString("id")), getString("name"))
}
