package org.example.domain

import java.math.BigDecimal
import java.util.UUID

class Criterion(val id: UUID, name: String, val maxScore: BigDecimal, val weight: BigDecimal) {
    val name: String = name.trim()

    init {
        require(this.name.isNotEmpty()) { "Название критерия не может быть пустым." }
        require(maxScore.signum() > 0) { "Максимальный балл должен быть больше нуля." }
        require(weight.signum() > 0) { "Вес критерия должен быть больше нуля." }
    }
}
