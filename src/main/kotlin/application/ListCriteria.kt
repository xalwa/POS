package org.example.application

import org.example.domain.Criterion

class ListCriteria(private val repository: CriterionRepository) {
    fun execute(): List<Criterion> = repository.findAll()
}
