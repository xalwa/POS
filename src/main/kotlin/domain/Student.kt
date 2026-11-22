package org.example.domain

import java.util.UUID

class Student(val id: UUID, name: String) {
    val name: String = name.trim()

    init {
        require(this.name.isNotEmpty()) { "Имя студента не может быть пустым." }
    }
}
