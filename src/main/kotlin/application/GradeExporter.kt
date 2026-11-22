package org.example.application

import org.example.domain.Student
import java.math.BigDecimal
import java.nio.file.Path

data class GradeReport(
    val student: Student,
    val score: BigDecimal,
    val isOfficial: Boolean,
    val evaluatedCriteriaCount: Int,
    val totalCriteriaCount: Int,
)

interface GradeExporter {
    fun write(report: GradeReport, destination: Path): Path
}
