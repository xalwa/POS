package org.example.adapters.memory

import org.example.application.StudentRepository
import org.example.domain.Student
import java.util.UUID

class InMemoryStudentRepository : StudentRepository {
    private val students = linkedMapOf<UUID, Student>()

    override fun save(student: Student) {
        students[student.id] = student
    }

    override fun findById(id: UUID): Student? = students[id]

    override fun findAll(): List<Student> = students.values.toList()
}
