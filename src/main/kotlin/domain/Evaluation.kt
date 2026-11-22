package org.example.domain

import java.math.BigDecimal

class Evaluation private constructor(val student: Student, val criterion: Criterion, val score: BigDecimal) {
    companion object {
        fun record(student: Student, criterion: Criterion, score: BigDecimal): Evaluation {
            require(score.signum() >= 0 && score <= criterion.maxScore) {
                "Балл должен быть от 0 до ${criterion.maxScore} включительно."
            }
            return Evaluation(student, criterion, score)
        }
    }
}
