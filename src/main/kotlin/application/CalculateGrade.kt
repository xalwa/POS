package org.example.application

import org.example.domain.GradeCalculator
import org.example.domain.GradeSummary
import java.util.UUID

class CalculateGrade(
    private val criteria: CriterionRepository,
    private val listEvaluations: ListEvaluations,
    private val calculator: GradeCalculator,
) {
    fun execute(studentId: UUID): GradeSummary {
        val evaluations = listEvaluations.execute(studentId)
        return calculator.calculate(criteria.findAll(), evaluations)
    }
}
