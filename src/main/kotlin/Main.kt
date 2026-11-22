package org.example

import org.example.adapters.console.ConsoleApp
import org.example.adapters.csv.CsvGradeExporter
import org.example.adapters.sqlite.SqliteCriterionRepository
import org.example.adapters.sqlite.SqliteEvaluationRepository
import org.example.adapters.sqlite.SqliteStudentRepository
import org.example.application.AddCriterion
import org.example.application.AddStudent
import org.example.application.CalculateGrade
import org.example.application.CancelEvaluation
import org.example.application.CriterionRepository
import org.example.application.EvaluationRepository
import org.example.application.ExportGrade
import org.example.application.GradeExporter
import org.example.application.ListCriteria
import org.example.application.ListEvaluations
import org.example.application.ListStudents
import org.example.application.PosFacade
import org.example.application.RecordEvaluation
import org.example.application.StudentRepository
import org.example.domain.GradeCalculator
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import java.nio.file.Path

fun main() {
    val databasePath = Path.of("pos.db")
    val app = koinApplication {
        modules(module {
            single<StudentRepository> { SqliteStudentRepository(databasePath) }
            single<CriterionRepository> { SqliteCriterionRepository(databasePath) }
            single<EvaluationRepository> { SqliteEvaluationRepository(databasePath) }
            single<GradeExporter> { CsvGradeExporter() }
            single { AddStudent(get()) }
            single { ListStudents(get()) }
            single { AddCriterion(get()) }
            single { ListCriteria(get()) }
            single { RecordEvaluation(get(), get(), get()) }
            single { ListEvaluations(get(), get()) }
            single { GradeCalculator() }
            single { CalculateGrade(get(), get(), get()) }
            single { ExportGrade(get(), get(), get()) }
            single { CancelEvaluation(get(), get(), get()) }
            single {
                PosFacade(
                    addStudent = get(),
                    listStudents = get(),
                    addCriterion = get(),
                    listCriteria = get(),
                    recordEvaluation = get(),
                    listEvaluations = get(),
                    calculateGrade = get(),
                    exportGrade = get(),
                    cancelEvaluation = get(),
                )
            }
            single { ConsoleApp(get()) }
        })
    }

    try {
        app.koin.get<ConsoleApp>().run()
    } finally {
        app.close()
    }
}
