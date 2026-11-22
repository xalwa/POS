package org.example.application

import java.nio.file.Path
import java.util.UUID

class ExportGrade(
    private val students: StudentRepository,
    private val calculateGrade: CalculateGrade,
    private val exporter: GradeExporter,
) {
    fun execute(studentId: UUID, destination: Path): Path {
        val student = requireNotNull(students.findById(studentId)) { "Студент с таким ID не найден." }
        val grade = calculateGrade.execute(studentId)
        val score = requireNotNull(grade.officialScore ?: grade.preliminaryScore) {
            "Итог пока недоступен для экспорта."
        }
        return exporter.write(
            GradeReport(
                student = student,
                score = score,
                isOfficial = grade.officialScore != null,
                evaluatedCriteriaCount = grade.evaluatedCriteriaCount,
                totalCriteriaCount = grade.totalCriteriaCount,
            ),
            destination,
        )
    }
}
