package org.example.domain

import java.math.BigDecimal
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class GradeCalculatorTest {
    private val student = Student(UUID(0, 1), "Иванов")
    private val project = Criterion(UUID(0, 2), "Проект", BigDecimal.TEN, "2".toBigDecimal())
    private val presentation = Criterion(UUID(0, 3), "Защита", "5".toBigDecimal(), "3".toBigDecimal())
    private val calculator = GradeCalculator()

    @Test
    fun `calculates official grade with unequal weights and maxima`() {
        val result = calculator.calculate(
            listOf(project, presentation),
            listOf(evaluate(project, "8"), evaluate(presentation, "3")),
        )

        assertEquals("6.80".toBigDecimal(), result.officialScore)
        assertEquals(2, result.evaluatedCriteriaCount)
        assertEquals(2, result.totalCriteriaCount)
    }

    @Test
    fun `renormalizes preliminary grade across evaluated criteria`() {
        val result = calculator.calculate(listOf(project, presentation), listOf(evaluate(project, "8")))

        assertNull(result.officialScore)
        assertEquals("8.00".toBigDecimal(), result.preliminaryScore)
        assertEquals(1, result.evaluatedCriteriaCount)
        assertEquals(2, result.totalCriteriaCount)
    }

    @Test
    fun `reports unavailable grade when there are no evaluations`() {
        for (rubric in listOf(emptyList(), listOf(project))) {
            val result = calculator.calculate(rubric, emptyList())

            assertNull(result.officialScore)
            assertNull(result.preliminaryScore)
            assertEquals(0, result.evaluatedCriteriaCount)
            assertEquals(rubric.size, result.totalCriteriaCount)
        }
    }

    @Test
    fun `rounds the sum of repeating fractions only at the end`() {
        val first = Criterion(UUID(0, 4), "Первый критерий", "3".toBigDecimal(), BigDecimal.ONE)
        val second = Criterion(UUID(0, 5), "Второй критерий", "3".toBigDecimal(), BigDecimal.ONE)
        val result = calculator.calculate(
            listOf(first, second),
            listOf(evaluate(first, "0.5"), evaluate(second, "0.703")),
        )

        assertEquals("2.01".toBigDecimal(), result.officialScore)
    }

    private fun evaluate(criterion: Criterion, score: String): Evaluation =
        Evaluation.record(student, criterion, score.toBigDecimal())
}
