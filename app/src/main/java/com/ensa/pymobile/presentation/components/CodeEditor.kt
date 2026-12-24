package com.ensa.pymobile.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ensa.pymobile.presentation.theme.CodeTextStyle
import com.ensa.pymobile.presentation.theme.PyRadius
import com.ensa.pymobile.presentation.theme.PyTheme

/**
 * Éditeur Python : gouttière numérotée (36 dp), coloration syntaxique, JetBrains Mono,
 * indentation automatique optionnelle et taille de police réglable.
 */
@Composable
fun CodeEditor(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
    fontSizeSp: Int = 14,
    autoIndent: Boolean = true,
    minLines: Int = 6,
    readOnly: Boolean = false,
) {
    val syntax = PyTheme.syntax
    val style = CodeTextStyle.copy(
        fontSize = fontSizeSp.sp,
        lineHeight = (fontSizeSp * 1.5f).sp,
        color = syntax.plain,
    )
    val transformation = remember(syntax) { PythonVisualTransformation(syntax) }
    val lineCount = maxOf(value.text.count { it == '\n' } + 1, minLines)
    val vScroll = rememberScrollState()

    Row(
        modifier
            .clip(PyRadius.card)
            .background(MaterialTheme.colorScheme.surface)
            .verticalScroll(vScroll)
            .padding(vertical = 12.dp),
    ) {
        Text(
            text = (1..lineCount).joinToString("\n"),
            style = style.copy(color = syntax.gutter, textAlign = TextAlign.End),
            modifier = Modifier.width(36.dp).padding(end = 10.dp),
        )
        BasicTextField(
            value = value,
            onValueChange = { new -> onValueChange(if (autoIndent) EditorText.autoIndent(value, new) else new) },
            readOnly = readOnly,
            textStyle = style,
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            visualTransformation = transformation,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.None,
                autoCorrectEnabled = false,
                keyboardType = KeyboardType.Ascii,
            ),
            minLines = minLines,
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(rememberScrollState())
                .padding(end = 12.dp)
                .semantics { contentDescription = "Éditeur de code Python" },
        )
    }
}
