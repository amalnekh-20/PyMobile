package com.ensa.pymobile.presentation

import androidx.lifecycle.SavedStateHandle
import com.ensa.pymobile.MainDispatcherExtension
import com.ensa.pymobile.domain.model.ExecutionResult
import com.ensa.pymobile.domain.model.UserPreferences
import com.ensa.pymobile.domain.usecase.ExecutePythonCodeUseCase
import com.ensa.pymobile.domain.usecase.GetExerciseUseCase
import com.ensa.pymobile.domain.usecase.GetPreferencesUseCase
import com.ensa.pymobile.domain.usecase.ValidateExerciseUseCase
import com.ensa.pymobile.presentation.screens.editor.EditorStatus
import com.ensa.pymobile.presentation.screens.editor.EditorViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension

class EditorViewModelTest {
    @JvmField @RegisterExtension val main = MainDispatcherExtension()

    private val execute = mockk<ExecutePythonCodeUseCase>()
    private val prefs = mockk<GetPreferencesUseCase> { every { this@mockk() } returns flowOf(UserPreferences(editorFontSizeSp = 18)) }
    private fun sandbox(code: String = "print(1)") = EditorViewModel(
        SavedStateHandle(mapOf("code" to code)), execute, mockk<ValidateExerciseUseCase>(), mockk<GetExerciseUseCase>(), prefs,
    )
    private fun result(timeout: Boolean = false, error: Boolean = false) =
        ExecutionResult("1\n", if (error) "NameError" else "", if (error || timeout) "msg" else null, 5, !error && !timeout, timeout)

    @Test fun `sandbox pret avec le code recu et les preferences`() {
        val s = sandbox("x = 2").uiState.value
        assertEquals(EditorStatus.READY, s.status)
        assertEquals("x = 2", s.code.text)
        assertEquals(18, s.fontSizeSp)
    }

    @Test fun `executer passe par Executing puis Success`() = runTest {
        val gate = CompletableDeferred<ExecutionResult>()
        coEvery { execute("print(1)", any()) } coAnswers { gate.await() }
        val vm = sandbox()
        vm.onRunClicked()
        assertEquals(EditorStatus.EXECUTING, vm.uiState.value.status)
        vm.onRunClicked() // ignoré : pas d'empilement
        gate.complete(result())
        assertEquals(EditorStatus.SUCCESS, vm.uiState.value.status)
        coVerify(exactly = 1) { execute(any(), any()) }
    }

    @Test fun `timeout et erreur sont distingues`() = runTest {
        coEvery { execute(any(), any()) } returns result(timeout = true)
        val vm = sandbox()
        vm.onRunClicked()
        assertEquals(EditorStatus.TIMEOUT, vm.uiState.value.status)
        coEvery { execute(any(), any()) } returns result(error = true)
        vm.onRunClicked()
        assertEquals(EditorStatus.ERROR, vm.uiState.value.status)
    }

    @Test fun `raccourci insere au curseur`() {
        val vm = sandbox("")
        vm.insertShortcut("Tab")
        vm.insertShortcut(":")
        assertTrue(vm.uiState.value.code.text == "    :")
    }
}
