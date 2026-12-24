package com.ensa.pymobile.presentation.components

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue

/** Opérations d'édition pures (testables) : insertion au curseur et indentation automatique. */
object EditorText {
    const val INDENT = "    "

    /** Insère [text] à la place de la sélection courante. `Tab` insère 4 espaces. */
    fun insert(value: TextFieldValue, symbol: String): TextFieldValue {
        val text = if (symbol == "Tab") INDENT else symbol
        val start = value.selection.min
        val end = value.selection.max
        val newText = value.text.replaceRange(start, end, text)
        return value.copy(text = newText, selection = TextRange(start + text.length))
    }

    /**
     * Si l'utilisateur vient de taper un retour à la ligne, recopie l'indentation de la ligne précédente
     * et ajoute 4 espaces si elle se termine par `:`.
     */
    fun autoIndent(old: TextFieldValue, new: TextFieldValue): TextFieldValue {
        val cursor = new.selection.start
        val justTypedNewline = new.selection.collapsed &&
            new.text.length == old.text.length + 1 &&
            cursor > 0 && new.text[cursor - 1] == '\n'
        if (!justTypedNewline) return new
        val before = new.text.substring(0, cursor - 1)
        val previousLine = before.substringAfterLast('\n')
        val baseIndent = previousLine.takeWhile { it == ' ' }
        val extra = if (previousLine.trimEnd().endsWith(":")) INDENT else ""
        val indent = baseIndent + extra
        if (indent.isEmpty()) return new
        val text = new.text.substring(0, cursor) + indent + new.text.substring(cursor)
        return new.copy(text = text, selection = TextRange(cursor + indent.length))
    }
}
