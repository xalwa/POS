package org.example.adapters.sqlite

import org.example.application.EvaluationRepository
import org.example.domain.Evaluation
import org.example.domain.Student
import java.nio.file.Path
import java.util.UUID

class SqliteEvaluationRepository(private val databasePath: Path) : EvaluationRepository {
    init {
        withSqliteConnection(databasePath) { connection ->
            connection.createStatement().use { statement ->
                statement.executeUpdate(
                    """
                    CREATE TABLE IF NOT EXISTS evaluations (
                        student_id TEXT NOT NULL REFERENCES students(id),
                        criterion_id TEXT NOT NULL REFERENCES criteria(id),
                        score TEXT NOT NULL,
                        PRIMARY KEY (student_id, criterion_id)
                    )
                    """.trimIndent(),
                )
            }
        }
    }

    override fun save(evaluation: Evaluation) {
        val sql = """
            INSERT INTO evaluations (student_id, criterion_id, score) VALUES (?, ?, ?)
            ON CONFLICT(student_id, criterion_id) DO UPDATE SET score = excluded.score
        """.trimIndent()
        withSqliteConnection(databasePath) { connection ->
            connection.prepareStatement(sql).use { statement ->
                statement.setString(1, evaluation.student.id.toString())
                statement.setString(2, evaluation.criterion.id.toString())
                statement.setString(3, evaluation.score.toString())
                statement.executeUpdate()
            }
        }
    }

    override fun findByStudent(student: Student): List<Evaluation> = buildList {
        val sql = """
            SELECT criteria.id, criteria.name, criteria.max_score, criteria.weight, evaluations.score
            FROM evaluations
            JOIN criteria ON criteria.id = evaluations.criterion_id
            WHERE evaluations.student_id = ?
            ORDER BY evaluations.rowid
        """.trimIndent()
        withSqliteConnection(databasePath) { connection ->
            connection.prepareStatement(sql).use { statement ->
                statement.setString(1, student.id.toString())
                statement.executeQuery().use { rows ->
                    while (rows.next()) {
                        val criterion = rows.toCriterion()
                        val score = rows.getString("score").toBigDecimal()
                        add(Evaluation.record(student, criterion, score))
                    }
                }
            }
        }
    }

    override fun delete(studentId: UUID, criterionId: UUID): Boolean =
        withSqliteConnection(databasePath) { connection ->
            val sql = "DELETE FROM evaluations WHERE student_id = ? AND criterion_id = ?"
            connection.prepareStatement(sql).use { statement ->
                statement.setString(1, studentId.toString())
                statement.setString(2, criterionId.toString())
                statement.executeUpdate() > 0
            }
        }
}
