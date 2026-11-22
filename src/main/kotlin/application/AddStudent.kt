package org.example.application

import org.example.domain.Student
import java.util.UUID

class AddStudent(private val repository: StudentRepository) {
    fun execute(name: String): Student {
        val student = Student(UUID.randomUUID(), name)
        repository.save(student)
        return student
    }
}
