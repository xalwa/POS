package org.example.application

import org.example.domain.Criterion
import java.math.BigDecimal
import java.util.UUID

class AddCriterion(private val repository: CriterionRepository) {
    fun execute(name: String, maxScore: BigDecimal, weight: BigDecimal): Criterion {
        val criterion = Criterion(UUID.randomUUID(), name, maxScore, weight)
        repository.save(criterion)
        return criterion
    }
}
