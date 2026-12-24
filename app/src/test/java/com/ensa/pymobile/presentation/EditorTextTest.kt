package com.ensa.pymobile.presentation

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import com.ensa.pymobile.presentation.components.EditorText
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class EditorTextTest {
    private fun typed(before: String, after: String) =
        EditorText.autoIndent(TextFieldValue(before, TextRange(before.length)), TextFieldValue(after, TextRange(after.length)))

    @Test fun `ajoute 4 espaces apres les deux-points`() {
        val r = typed("if x > 0:", "if x > 0:\n")
        assertEquals("if x > 0:\n    ", r.text)
        assertEquals(r.text.length, r.selection.start)
    }

    @Test fun `conserve l'indentation courante`() =
        assertEquals("def f():\n    a = 1\n    ", typed("def f():\n    a = 1", "def f():\n    a = 1\n").text)

    @Test fun `bloc imbrique`() =
        assertEquals("    for i in l:\n        ", typed("    for i in l:", "    for i in l:\n").text)

    @Test fun `pas d'indentation au niveau 0`() = assertEquals("x = 1\n", typed("x = 1", "x = 1\n").text)

    @Test fun `Tab insere 4 espaces au curseur`() {
        val r = EditorText.insert(TextFieldValue("ab", TextRange(1)), "Tab")
        assertEquals("a    b", r.text)
        assertEquals(TextRange(5), r.selection)
    }

    @Test fun `un symbole remplace la selection`() =
        assertEquals("f(:)", EditorText.insert(TextFieldValue("f(x)", TextRange(2, 3)), ":").text)
}
