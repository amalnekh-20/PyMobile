package com.ensa.pymobile.data.python

import android.content.Context
import com.chaquo.python.Python
import com.chaquo.python.android.AndroidPlatform
import dagger.hilt.android.qualifiers.ApplicationContext
import com.ensa.pymobile.domain.model.ExecutionResult
import com.ensa.pymobile.domain.model.TestCase
import com.ensa.pymobile.domain.model.TestCaseOutcome
import com.ensa.pymobile.domain.model.ValidationResult
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Named

/**
 * Exécute le code via `runner.py` (Chaquopy, hors-ligne).
 *
 * Watchdog Kotlin : l'appel Python (bloquant) tourne dans un scope dédié sur [dispatcher]
 * (Dispatchers.Default) ; on l'attend avec `withTimeoutOrNull`. Si Python ne rend pas la main
 * (appel C bloquant, cf. limite documentée dans runner.py), l'UI reçoit quand même un résultat Timeout.
 */
@javax.inject.Singleton
class ChaquopyPythonEngine @Inject constructor(
    @ApplicationContext private val context: Context,
    private val errorTranslator: PythonErrorTranslator,
    @Named("python") private val dispatcher: CoroutineDispatcher,
) : PythonExecutionEngine {

    private val scope = CoroutineScope(SupervisorJob() + dispatcher)
    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun run(script: String, timeoutMs: Long): ExecutionResult {
        val start = System.currentTimeMillis()
        val raw = callWithWatchdog(timeoutMs) {
            runner().callAttr("run", script, timeoutMs / 1000.0).toString()
        } ?: return timeoutResult(System.currentTimeMillis() - start)
        return json.decodeFromString<RunnerResult>(raw).toExecutionResult()
    }

    override suspend fun runTests(script: String, testCases: List<TestCase>, timeoutMs: Long): ValidationResult {
        val start = System.currentTimeMillis()
        val payload = json.encodeToString(testCases.map { TestPayload(it.id, it.assertionCode) })
        val raw = callWithWatchdog(timeoutMs) {
            runner().callAttr("run_tests", script, payload, timeoutMs / 1000.0).toString()
        }
        if (raw == null) {
            val outcomes = testCases.map { TestCaseOutcome(it, passed = false, message = "Temps dépassé") }
            return ValidationResult(false, 0, testCases.size, outcomes, timeoutResult(System.currentTimeMillis() - start))
        }
        val result = json.decodeFromString<RunnerResult>(raw)
        val byId = result.tests.associateBy { it.id }
        val outcomes = testCases.map { tc ->
            val o = byId[tc.id]
            TestCaseOutcome(tc, passed = o?.passed == true, message = o?.message)
        }
        val passed = outcomes.count { it.passed }
        return ValidationResult(
            allPassed = passed == testCases.size && testCases.isNotEmpty(),
            passedCount = passed,
            totalCount = testCases.size,
            caseResults = outcomes,
            executionResult = result.toExecutionResult(),
        )
    }

    /** Démarre le module runner pour que la première exécution soit rapide. */
    fun warmUp() {
        scope.async { runCatching { runner().callAttr("warm_up") } }
    }

    private suspend fun callWithWatchdog(timeoutMs: Long, block: () -> String): String? {
        val deferred = scope.async { block() }
        // Marge : runner.py s'arrête lui-même à timeoutMs (+0,5 s pour son thread).
        return withTimeoutOrNull(timeoutMs + WATCHDOG_MARGIN_MS) { deferred.await() }
    }

    private fun runner(): com.chaquo.python.PyObject {
        synchronized(this) {
            // Démarrage paresseux hors MainThread (évite de bloquer le lancement de l'app).
            if (!Python.isStarted()) Python.start(AndroidPlatform(context))
        }
        return Python.getInstance().getModule("runner")
    }

    private fun timeoutResult(elapsed: Long) = ExecutionResult(
        stdout = "",
        stderrRaw = "TimeoutError",
        stderrFriendly = PythonErrorTranslator.TIMEOUT_MESSAGE,
        executionTimeMs = elapsed,
        isSuccess = false,
        isTimeout = true,
    )

    private fun RunnerResult.toExecutionResult() = ExecutionResult(
        stdout = stdout,
        stderrRaw = stderr,
        stderrFriendly = when {
            timeout -> PythonErrorTranslator.TIMEOUT_MESSAGE
            errorType != null -> errorTranslator.translate(errorType, stderr.substringAfter(": ").replace(LINE_SUFFIX, ""), errorLine)
            else -> null
        },
        executionTimeMs = timeMs,
        isSuccess = errorType == null && !timeout,
        isTimeout = timeout,
    )

    @Serializable
    private data class TestPayload(val id: String, @SerialName("assertion_code") val assertionCode: String)

    @Serializable
    private data class RunnerTest(val id: String, val passed: Boolean, val message: String? = null)

    @Serializable
    private data class RunnerResult(
        val stdout: String = "",
        val stderr: String = "",
        @SerialName("error_type") val errorType: String? = null,
        @SerialName("error_line") val errorLine: Int? = null,
        @SerialName("time_ms") val timeMs: Long = 0,
        val timeout: Boolean = false,
        val tests: List<RunnerTest> = emptyList(),
    )

    private companion object {
        const val WATCHDOG_MARGIN_MS = 1_500L
        val LINE_SUFFIX = Regex("\\s*\\(line \\d+\\)$")
    }
}
