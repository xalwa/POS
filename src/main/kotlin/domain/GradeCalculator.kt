package org.example.domain

import java.math.BigDecimal
import java.math.RoundingMode

data class GradeSummary(
    val officialScore: BigDecimal?,
    val preliminaryScore: BigDecimal?,
    val evaluatedCriteriaCount: Int,
    val totalCriteriaCount: Int,
)

class GradeCalculator {
    fun calculate(criteria: List<Criterion>, evaluations: List<Evaluation>): GradeSummary {
        val evaluationsByCriterion = evaluations.associateBy { it.criterion.id }
        val gradedCriteria = criteria.mapNotNull { criterion ->
            evaluationsByCriterion[criterion.id]?.let { criterion to it.score }
        }
        val evaluatedCount = gradedCriteria.size
        val totalCount = criteria.size
        val score = gradedCriteria.takeIf { it.isNotEmpty() }?.let(::weightedScore)

        return GradeSummary(
            officialScore = score?.takeIf { GradeStrategy.OFFICIAL.accepts(evaluatedCount, totalCount) },
            preliminaryScore = score?.takeIf { GradeStrategy.PRELIMINARY.accepts(evaluatedCount, totalCount) },
            evaluatedCriteriaCount = evaluatedCount,
            totalCriteriaCount = totalCount,
        )
    }

    private fun weightedScore(gradedCriteria: List<Pair<Criterion, BigDecimal>>): BigDecimal {
        var numerator = BigDecimal.ZERO
        var denominator = BigDecimal.ONE
        var totalWeight = BigDecimal.ZERO

        // Add the weighted fractions exactly and round only the final grade.
        for ((criterion, score) in gradedCriteria) {
            numerator = numerator * criterion.maxScore + score * criterion.weight * denominator
            denominator *= criterion.maxScore
            totalWeight += criterion.weight
        }

        return (numerator * BigDecimal.TEN).divide(denominator * totalWeight, 2, RoundingMode.HALF_UP)
    }
}

private enum class GradeStrategy(private val coverageRule: (Int, Int) -> Boolean) {
    OFFICIAL({ evaluated, total -> evaluated > 0 && evaluated == total }),
    PRELIMINARY({ evaluated, _ -> evaluated > 0 });

    fun accepts(evaluated: Int, total: Int): Boolean = coverageRule(evaluated, total)
}
