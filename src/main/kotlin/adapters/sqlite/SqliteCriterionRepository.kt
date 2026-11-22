package org.example.adapters.sqlite

import org.example.application.CriterionRepository
import org.example.domain.Criterion
import java.nio.file.Path
import java.sql.ResultSet
import java.util.UUID

class SqliteCriterionRepository(private val databasePath: Path) : CriterionRepository {
    init {
        withSqliteConnection(databasePath) { connection ->
            connection.createStatement().use { statement ->
                statement.executeUpdate(
                    """
                    CREATE TABLE IF NOT EXISTS criteria (
                        id TEXT PRIMARY KEY NOT NULL,
                        name TEXT NOT NULL,
                        max_score TEXT NOT NULL,
                        weight TEXT NOT NULL
                    )
                    """.trimIndent(),
                )
            }
        }
    }

    override fun save(criterion: Criterion) {
        val sql = """
            INSERT INTO criteria (id, name, max_score, weight) VALUES (?, ?, ?, ?)
            ON CONFLICT(id) DO UPDATE SET
                name = excluded.name,
                max_score = excluded.max_score,
                weight = excluded.weight
        """.trimIndent()
        withSqliteConnection(databasePath) { connection ->
            connection.prepareStatement(sql).use { statement ->
                statement.setString(1, criterion.id.toString())
                statement.setString(2, criterion.name)
                statement.setString(3, criterion.maxScore.toString())
                statement.setString(4, criterion.weight.toString())
                statement.executeUpdate()
            }
        }
    }

    override fun findById(id: UUID): Criterion? = withSqliteConnection(databasePath) { connection ->
        val sql = "SELECT id, name, max_score, weight FROM criteria WHERE id = ?"
        connection.prepareStatement(sql).use { statement ->
            statement.setString(1, id.toString())
            statement.executeQuery().use { rows ->
                if (rows.next()) rows.toCriterion() else null
            }
        }
    }

    override fun findAll(): List<Criterion> = buildList {
        withSqliteConnection(databasePath) { connection ->
            connection.createStatement().use { statement ->
                val sql = "SELECT id, name, max_score, weight FROM criteria ORDER BY rowid"
                statement.executeQuery(sql).use { rows ->
                    while (rows.next()) {
                        add(rows.toCriterion())
                    }
                }
            }
        }
    }
}

internal fun ResultSet.toCriterion(): Criterion = Criterion(
    id = UUID.fromString(getString("id")),
    name = getString("name"),
    maxScore = getString("max_score").toBigDecimal(),
    weight = getString("weight").toBigDecimal(),
)
