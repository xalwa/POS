package org.example.adapters.console

import org.example.application.PosFacade
import org.example.domain.Criterion
import org.example.domain.Student
import java.io.IOException
import java.math.BigDecimal
import java.nio.file.FileAlreadyExistsException
import java.nio.file.Path
import java.util.UUID

class ConsoleApp(private val pos: PosFacade) {
    fun run() {
        println("ПОС — преподавательская оценка студентов")

        while (true) {
            println()
            println("1. Добавить студента")
            println("2. Показать список студентов")
            println("3. Добавить критерий")
            println("4. Показать рубрикатор")
            println("5. Выставить или исправить оценку")
            println("6. Показать оценки студента")
            println("7. Показать итог студента")
            println("8. Экспортировать итог в CSV")
            println("9. Отменить оценку")
            println("0. Выйти")
            print("Выберите команду: ")

            try {
                when (readlnOrNull()?.trim()) {
                    "1" -> {
                        val name = readInput("Введите имя студента: ") ?: return
                        handleAddStudent(name)
                    }
                    "2" -> showStudents()
                    "3" -> {
                        val name = readInput("Введите название критерия: ") ?: return
                        val maxScore = readInput("Введите максимальный балл: ") ?: return
                        val weight = readInput("Введите вес критерия: ") ?: return
                        handleAddCriterion(name, maxScore, weight)
                    }
                    "4" -> showCriteria()
                    "5" -> {
                        val studentId = readStudentId() ?: return
                        val criterionId = readCriterionId() ?: return
                        val score = readInput("Введите балл: ") ?: return
                        handleRecordEvaluation(studentId, criterionId, score)
                    }
                    "6" -> showEvaluations(readStudentId() ?: return)
                    "7" -> showGrade(readStudentId() ?: return)
                    "8" -> {
                        val studentId = readStudentId() ?: return
                        val destination = readInput("Путь к CSV (Enter — имя по умолчанию): ") ?: return
                        handleExportGrade(studentId, destination)
                    }
                    "9" -> {
                        val studentId = readStudentId() ?: return
                        val criterionId = readCriterionId() ?: return
                        handleCancelEvaluation(studentId, criterionId)
                    }
                    "0", null -> return
                    else -> println("Неизвестная команда.")
                }
            } catch (error: IllegalArgumentException) {
                println(error.message)
            }
        }
    }

    private fun readInput(prompt: String): String? {
        print(prompt)
        return readlnOrNull()
    }

    private fun readStudentId(): UUID? {
        val students = pos.listStudents()
        require(students.isNotEmpty()) { "Список студентов пуст." }
        showStudents(students)
        return readSelectedId("Введите номер или UUID студента: ", students.map { it.id })
    }

    private fun readCriterionId(): UUID? {
        val criteria = pos.listCriteria()
        require(criteria.isNotEmpty()) { "Рубрикатор пуст." }
        showCriteria(criteria)
        return readSelectedId("Введите номер или UUID критерия: ", criteria.map { it.id })
    }

    private fun readSelectedId(prompt: String, ids: List<UUID>): UUID? {
        val input = readInput(prompt)?.trim() ?: return null
        val number = input.toIntOrNull()
        if (number != null) {
            require(number in 1..ids.size) { "Выберите номер от 1 до ${ids.size}." }
            return ids[number - 1]
        }

        return try {
            UUID.fromString(input)
        } catch (_: IllegalArgumentException) {
            throw IllegalArgumentException("Введите номер от 1 до ${ids.size} или UUID.")
        }
    }

    private fun handleAddStudent(name: String) {
        val student = pos.addStudent(name)
        println("Студент добавлен: ${student.name} (ID: ${student.id})")
    }

    private fun showStudents(students: List<Student> = pos.listStudents()) {
        if (students.isEmpty()) {
            println("Список студентов пуст.")
            return
        }

        for ((index, student) in students.withIndex()) {
            println("${index + 1}. ${student.id} — ${student.name}")
        }
    }

    private fun handleAddCriterion(name: String, maxScoreInput: String, weightInput: String) {
        val maxScore = parseDecimal(maxScoreInput, "Максимальный балл должен быть числом.")
        val weight = parseDecimal(weightInput, "Вес критерия должен быть числом.")
        val criterion = pos.addCriterion(name, maxScore, weight)
        println("Критерий добавлен: ${criterion.name} (ID: ${criterion.id})")
    }

    private fun showCriteria(criteria: List<Criterion> = pos.listCriteria()) {
        if (criteria.isEmpty()) {
            println("Рубрикатор пуст.")
            return
        }

        for ((index, criterion) in criteria.withIndex()) {
            println(
                "${index + 1}. ${criterion.id} — ${criterion.name} " +
                    "(максимум: ${criterion.maxScore}, вес: ${criterion.weight})",
            )
        }
    }

    private fun handleRecordEvaluation(studentId: UUID, criterionId: UUID, scoreInput: String) {
        val score = parseDecimal(scoreInput, "Балл должен быть числом.")
        val evaluation = pos.recordEvaluation(studentId, criterionId, score)

        println(
            "Оценка сохранена: ${evaluation.student.name} — ${evaluation.criterion.name}, " +
                "${evaluation.score} из ${evaluation.criterion.maxScore}",
        )
    }

    private fun showEvaluations(studentId: UUID) {
        val evaluations = pos.listEvaluations(studentId)

        if (evaluations.isEmpty()) {
            println("У студента пока нет оценок.")
            return
        }

        for (evaluation in evaluations) {
            println("${evaluation.criterion.name} — ${evaluation.score} из ${evaluation.criterion.maxScore}")
        }
    }

    private fun showGrade(studentId: UUID) {
        val grade = pos.calculateGrade(studentId)

        when {
            grade.officialScore != null -> println("Официальный итог: ${grade.officialScore} из 10.")
            grade.preliminaryScore != null -> println("Предварительный итог: ${grade.preliminaryScore} из 10.")
            grade.totalCriteriaCount == 0 -> println("Итог пока недоступен: рубрикатор пуст.")
            else -> println("Итог пока недоступен: у студента ещё нет оценок.")
        }

        if (grade.totalCriteriaCount > 0) {
            println("Оценено критериев: ${grade.evaluatedCriteriaCount} из ${grade.totalCriteriaCount}.")
        }
    }

    private fun handleExportGrade(studentId: UUID, destinationInput: String) {
        val destination = try {
            val path = destinationInput.trim().ifEmpty { "pos-grade-$studentId.csv" }
            pos.exportGrade(studentId, Path.of(path))
        } catch (failure: FileAlreadyExistsException) {
            println("Файл уже существует. Укажите другой путь.")
            return
        } catch (failure: IOException) {
            println("Не удалось записать CSV: ${failure.message}")
            return
        }

        println("Итог экспортирован в CSV: $destination")
    }

    private fun handleCancelEvaluation(studentId: UUID, criterionId: UUID) {
        pos.cancelEvaluation(studentId, criterionId)
        println("Оценка отменена.")
    }

    private fun parseDecimal(input: String, errorMessage: String): BigDecimal =
        requireNotNull(input.trim().replace(',', '.').toBigDecimalOrNull()) { errorMessage }
}
