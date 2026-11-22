package org.example.application

import org.example.domain.Evaluation
import java.math.BigDecimal
import java.util.UUID

class RecordEvaluation(
    private val students: StudentRepository,
    private val criteria: CriterionRepository,
    private val evaluations: EvaluationRepository,
) {
    fun execute(studentId: UUID, criterionId: UUID, score: BigDecimal): Evaluation {
        val student = requireNotNull(students.findById(studentId)) { "Студент с таким ID не найден." }
        val criterion = requireNotNull(criteria.findById(criterionId)) { "Критерий с таким ID не найден." }
        val evaluation = Evaluation.record(student, criterion, score)
        evaluations.save(evaluation)
        return evaluation
    }
}
