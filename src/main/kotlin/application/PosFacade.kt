package org.example.application

import java.math.BigDecimal
import java.nio.file.Path
import java.util.UUID

class PosFacade(
    private val addStudent: AddStudent,
    private val listStudents: ListStudents,
    private val addCriterion: AddCriterion,
    private val listCriteria: ListCriteria,
    private val recordEvaluation: RecordEvaluation,
    private val listEvaluations: ListEvaluations,
    private val calculateGrade: CalculateGrade,
    private val exportGrade: ExportGrade,
    private val cancelEvaluation: CancelEvaluation,
) {
    fun addStudent(name: String) = addStudent.execute(name)

    fun listStudents() = listStudents.execute()

    fun addCriterion(name: String, maxScore: BigDecimal, weight: BigDecimal) =
        addCriterion.execute(name, maxScore, weight)

    fun listCriteria() = listCriteria.execute()

    fun recordEvaluation(studentId: UUID, criterionId: UUID, score: BigDecimal) =
        recordEvaluation.execute(studentId, criterionId, score)

    fun listEvaluations(studentId: UUID) = listEvaluations.execute(studentId)

    fun calculateGrade(studentId: UUID) = calculateGrade.execute(studentId)

    fun exportGrade(studentId: UUID, destination: Path) = exportGrade.execute(studentId, destination)

    fun cancelEvaluation(studentId: UUID, criterionId: UUID) = cancelEvaluation.execute(studentId, criterionId)
}
