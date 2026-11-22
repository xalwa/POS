package org.example.application

import org.example.domain.Evaluation
import org.example.domain.Student
import java.util.UUID

interface EvaluationRepository {
    fun save(evaluation: Evaluation)
    fun findByStudent(student: Student): List<Evaluation>
    fun delete(studentId: UUID, criterionId: UUID): Boolean
}
