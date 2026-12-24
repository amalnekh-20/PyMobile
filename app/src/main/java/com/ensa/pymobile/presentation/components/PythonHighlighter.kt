package com.ensa.pymobile.presentation.components

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import com.ensa.pymobile.presentation.theme.SyntaxColors

/** Coloration syntaxique Python (mots-clés, chaînes, nombres, builtins/appels, commentaires). */
object PythonHighlighter {
    private val keywords = setOf(
        "False", "None", "True", "and", "as", "assert", "async", "await", "break", "class", "continue",
        "def", "del", "elif", "else", "except", "finally", "for", "from", "global", "if", "import", "in",
        "is", "lambda", "nonlocal", "not", "or", "pass", "raise", "return", "try", "while", "with", "yield", "self",
    )
    private val literals = setOf("True", "False", "None")
    private val builtins = setOf(
        "print", "len", "range", "input", "int", "str", "float", "bool", "list", "dict", "set", "tuple",
        "type", "isinstance", "sum", "min", "max", "abs", "sorted", "enumerate", "zip", "map", "filter",
        "round", "super", "reversed", "any", "all",
    )
    private val token = Regex(
        "(#[^\\n]*)" +
            "|([rbfRBF]{0,2}(?:\"\"\"[\\s\\S]*?(?:\"\"\"|$)|'''[\\s\\S]*?(?:'''|$)|\"(?:\\\\.|[^\"\\\\\\n])*\"?|'(?:\\\\.|[^'\\\\\\n])*'?))" +
            "|(\\b\\d+(?:\\.\\d+)?\\b)" +
            "|(\\b[A-Za-z_][A-Za-z0-9_]*\\b)",
    )

    fun highlight(code: String, colors: SyntaxColors): AnnotatedString = buildAnnotatedString {
        append(code)
        addStyle(SpanStyle(color = colors.plain), 0, code.length)
        for (m in token.findAll(code)) {
            val r = m.range
            val style = when {
                m.groups[1] != null -> SpanStyle(color = colors.comment, fontStyle = FontStyle.Italic)
                m.groups[2] != null -> SpanStyle(color = colors.string)
                m.groups[3] != null -> SpanStyle(color = colors.number)
                else -> {
                    val word = m.value
                    val isCall = code.getOrNull(r.last + 1) == '('
                    when {
                        word in literals -> SpanStyle(color = colors.number)
                        word in keywords -> SpanStyle(color = colors.keyword)
                        word in builtins || isCall -> SpanStyle(color = colors.builtin)
                        else -> null
                    }
                }
            }
            if (style != null) addStyle(style, r.first, r.last + 1)
        }
    }
}

/** VisualTransformation de l'éditeur : ne change pas le texte, seulement les couleurs. */
class PythonVisualTransformation(private val colors: SyntaxColors) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText =
        TransformedText(PythonHighlighter.highlight(text.text, colors), OffsetMapping.Identity)
}
