package com.ensa.pymobile.data.python

import com.ensa.pymobile.domain.model.ExecutionResult
import com.ensa.pymobile.domain.model.TestCase
import com.ensa.pymobile.domain.model.ValidationResult

/** Moteur d'exécution Python (Open/Closed : Chaquopy aujourd'hui, une API distante demain). */
interface PythonExecutionEngine {
    suspend fun run(script: String, timeoutMs: Long): ExecutionResult
    suspend fun runTests(script: String, testCases: List<TestCase>, timeoutMs: Long): ValidationResult
}
