package org.example.application

import org.example.domain.Student

class ListStudents(private val repository: StudentRepository) {
    fun execute(): List<Student> = repository.findAll()
}
