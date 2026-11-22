package org.example.application

import java.util.UUID

class CancelEvaluation(
    private val students: StudentRepository,
    private val criteria: CriterionRepository,
    private val evaluations: EvaluationRepository,
) {
    fun execute(studentId: UUID, criterionId: UUID) {
        requireNotNull(students.findById(studentId)) { "Студент с таким ID не найден." }
        requireNotNull(criteria.findById(criterionId)) { "Критерий с таким ID не найден." }
        require(evaluations.delete(studentId, criterionId)) { "У студента нет оценки по этому критерию." }
    }
}
