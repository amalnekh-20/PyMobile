package com.ensa.pymobile.data.repository

import com.ensa.pymobile.data.python.PythonExecutionEngine
import com.ensa.pymobile.domain.model.ExecutionResult
import com.ensa.pymobile.domain.model.TestCase
import com.ensa.pymobile.domain.model.ValidationResult
import com.ensa.pymobile.domain.repository.PythonRepository
import javax.inject.Inject

class PythonRepositoryImpl @Inject constructor(private val engine: PythonExecutionEngine) : PythonRepository {
    override suspend fun executeCode(code: String, timeoutMs: Long): ExecutionResult = engine.run(code, timeoutMs)

    override suspend fun runTests(userCode: String, testCases: List<TestCase>, timeoutMs: Long): ValidationResult =
        engine.runTests(userCode, testCases, timeoutMs)
}
