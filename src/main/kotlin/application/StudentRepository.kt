package org.example.application

import org.example.domain.Student
import java.util.UUID

interface StudentRepository {
    fun save(student: Student)
    fun findById(id: UUID): Student?
    fun findAll(): List<Student>
}
