package com.ensa.pymobile.presentation.screens.editor

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ensa.pymobile.domain.model.CodeExercise
import com.ensa.pymobile.domain.model.ExecutionResult
import com.ensa.pymobile.domain.model.ValidationResult
import com.ensa.pymobile.domain.usecase.ExecutePythonCodeUseCase
import com.ensa.pymobile.domain.usecase.GetExerciseUseCase
import com.ensa.pymobile.domain.usecase.GetPreferencesUseCase
import com.ensa.pymobile.domain.usecase.ValidateExerciseUseCase
import com.ensa.pymobile.presentation.components.EditorText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** États de 04-navigation-state.md : Loading → Ready → Executing → Success | Error | Timeout. */
enum class EditorStatus { LOADING, READY, EXECUTING, SUCCESS, ERROR, TIMEOUT }

data class EditorUiState(
    val status: EditorStatus = EditorStatus.LOADING,
    val code: TextFieldValue = TextFieldValue(""),
    val exercise: CodeExercise? = null,
    val executionResult: ExecutionResult? = null,
    val validationResult: ValidationResult? = null,
    val showHint: Boolean = false,
    val promptExpanded: Boolean = true,
    val consoleExpanded: Boolean = true,
    val fontSizeSp: Int = 14,
    val autoIndent: Boolean = true,
) {
    val isRunning: Boolean get() = status == EditorStatus.EXECUTING
}

/**
 * ViewModel de l'éditeur (diagramme de classes) : mode Défi si `chapterId` est fourni, sinon Sandbox.
 * Une seule exécution à la fois (les actions sont ignorées pendant un run).
 */
@HiltViewModel
class EditorViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val executePythonCode: ExecutePythonCodeUseCase,
    private val validateExercise: ValidateExerciseUseCase,
    private val getExercise: GetExerciseUseCase,
    private val getPreferences: GetPreferencesUseCase,
) : ViewModel() {

    private val chapterId: String? = savedStateHandle.get<String>("chapterId")
    private val _uiState = MutableStateFlow(EditorUiState())
    val uiState: StateFlow<EditorUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getPreferences().collect { p -> _uiState.update { it.copy(fontSizeSp = p.editorFontSizeSp, autoIndent = p.autoIndentEnabled) } }
        }
        viewModelScope.launch {
            if (chapterId != null) {
                val exercise = getExercise(chapterId).filterNotNull().first()
                val saved = savedStateHandle.get<String>(KEY_CODE)
                _uiState.update {
                    it.copy(status = EditorStatus.READY, exercise = exercise, code = TextFieldValue(saved ?: exercise.starterCode))
                }
            } else {
                val initial = savedStateHandle.get<String>(KEY_CODE) ?: savedStateHandle.get<String>("code") ?: SANDBOX_DEFAULT
                _uiState.update { it.copy(status = EditorStatus.READY, code = TextFieldValue(initial, TextRange(initial.length))) }
            }
        }
    }

    fun onCodeChanged(newCode: TextFieldValue) {
        savedStateHandle[KEY_CODE] = newCode.text
        _uiState.update {
            val edited = newCode.text != it.code.text
            it.copy(code = newCode, status = if (edited && !it.isRunning) EditorStatus.READY else it.status)
        }
    }

    fun insertShortcut(symbol: String) = onCodeChanged(EditorText.insert(_uiState.value.code, symbol))

    fun onRunClicked() {
        if (_uiState.value.isRunning) return
        val code = _uiState.value.code.text
        _uiState.update { it.copy(status = EditorStatus.EXECUTING, consoleExpanded = true, validationResult = null) }
        viewModelScope.launch {
            val result = executePythonCode(code)
            _uiState.update { it.copy(status = result.toStatus(), executionResult = result) }
        }
    }

    fun onValidateClicked() {
        val exercise = _uiState.value.exercise ?: return
        if (_uiState.value.isRunning) return
        val code = _uiState.value.code.text
        _uiState.update { it.copy(status = EditorStatus.EXECUTING, consoleExpanded = true) }
        viewModelScope.launch {
            val validation = validateExercise(exercise.id, code)
            val status = when {
                validation.executionResult.isTimeout -> EditorStatus.TIMEOUT
                validation.allPassed -> EditorStatus.SUCCESS
                else -> EditorStatus.ERROR
            }
            _uiState.update { it.copy(status = status, executionResult = validation.executionResult, validationResult = validation) }
        }
    }

    fun onResetClicked() {
        val initial = _uiState.value.exercise?.starterCode ?: SANDBOX_DEFAULT
        onCodeChanged(TextFieldValue(initial))
        _uiState.update { it.copy(status = EditorStatus.READY, executionResult = null, validationResult = null) }
    }

    fun onToggleHint() = _uiState.update { it.copy(showHint = !it.showHint) }
    fun onTogglePrompt() = _uiState.update { it.copy(promptExpanded = !it.promptExpanded) }
    fun onToggleConsole() = _uiState.update { it.copy(consoleExpanded = !it.consoleExpanded) }

    private fun ExecutionResult.toStatus() = when {
        isTimeout -> EditorStatus.TIMEOUT
        isSuccess -> EditorStatus.SUCCESS
        else -> EditorStatus.ERROR
    }

    companion object {
        private const val KEY_CODE = "editor_code"
        const val SANDBOX_DEFAULT = "# Compte à rebours\nn = 5\nwhile n > 0:\n    print(n)\n    n = n - 1\n\nprint(\"Fin !\")\n"
    }
}
