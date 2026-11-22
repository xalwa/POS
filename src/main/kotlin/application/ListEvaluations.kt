package org.example.application

import org.example.domain.Evaluation
import java.util.UUID

class ListEvaluations(
    private val students: StudentRepository,
    private val evaluations: EvaluationRepository,
) {
    fun execute(studentId: UUID): List<Evaluation> {
        val student = requireNotNull(students.findById(studentId)) { "Студент с таким ID не найден." }
        return evaluations.findByStudent(student)
    }
}
