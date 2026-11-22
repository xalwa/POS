package org.example.domain

import java.math.BigDecimal
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class EvaluationTest {
    private val student = Student(UUID(0, 1), "Иванов")
    private val criterion = Criterion(UUID(0, 2), "Проект", BigDecimal.TEN, BigDecimal.ONE)

    @Test
    fun `accepts zero and maximum score`() {
        for (score in listOf(BigDecimal.ZERO, criterion.maxScore)) {
            val evaluation = Evaluation.record(student, criterion, score)

            assertEquals(score, evaluation.score)
        }
    }

    @Test
    fun `rejects score below zero`() {
        assertFailsWith<IllegalArgumentException> {
            Evaluation.record(student, criterion, "-0.01".toBigDecimal())
        }
    }

    @Test
    fun `rejects score above maximum`() {
        assertFailsWith<IllegalArgumentException> {
            Evaluation.record(student, criterion, "10.01".toBigDecimal())
        }
    }
}
