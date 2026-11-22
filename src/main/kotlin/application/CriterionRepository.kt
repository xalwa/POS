package org.example.application

import org.example.domain.Criterion
import java.util.UUID

interface CriterionRepository {
    fun save(criterion: Criterion)
    fun findById(id: UUID): Criterion?
    fun findAll(): List<Criterion>
}
