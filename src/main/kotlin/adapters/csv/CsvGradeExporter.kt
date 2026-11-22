package org.example.adapters.csv

import org.example.application.GradeExporter
import org.example.application.GradeReport
import java.io.IOException
import java.nio.charset.StandardCharsets.UTF_8
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardOpenOption.CREATE_NEW
import java.nio.file.StandardOpenOption.WRITE

class CsvGradeExporter : GradeExporter {
    override fun write(report: GradeReport, destination: Path): Path {
        val path = destination.toAbsolutePath()
        val status = if (report.isOfficial) "official" else "preliminary"
        val row = listOf(
            report.student.id.toString(),
            report.student.name,
            report.score.toPlainString(),
            status,
            report.evaluatedCriteriaCount.toString(),
            report.totalCriteriaCount.toString(),
        ).joinToString(",", transform = ::escapeField)

        val writer = Files.newBufferedWriter(path, UTF_8, CREATE_NEW, WRITE)
        try {
            writer.use {
                it.write("student_id,student_name,grade_out_of_10,status,evaluated_criteria,total_criteria\r\n")
                it.write(row)
                it.write("\r\n")
            }
        } catch (failure: IOException) {
            try {
                Files.deleteIfExists(path)
            } catch (cleanupFailure: IOException) {
                failure.addSuppressed(cleanupFailure)
            }
            throw failure
        }
        return path
    }

    private fun escapeField(value: String): String =
        if (value.any { it == ',' || it == '"' || it == '\r' || it == '\n' }) {
            "\"${value.replace("\"", "\"\"")}\""
        } else {
            value
        }
}
