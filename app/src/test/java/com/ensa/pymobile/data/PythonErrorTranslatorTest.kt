package com.ensa.pymobile.data

import com.ensa.pymobile.data.python.PythonErrorTranslator
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

class PythonErrorTranslatorTest {
    private val translator = PythonErrorTranslator()

    @Test fun `parse le type, le message et la ligne`() {
        val parsed = translator.parse("NameError: name 'x' is not defined (line 3)")
        assertEquals(PythonErrorTranslator.ParsedError("NameError", "name 'x' is not defined", 3), parsed)
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource(
        delimiter = '|',
        quoteCharacter = '~',
        value = [
            "SyntaxError: expected ':' (line 1)|Erreur de syntaxe à la ligne 1|deux-points",
            "IndentationError: expected an indented block after 'if' statement on line 1 (line 2)|Problème d'indentation à la ligne 2|4 espaces",
            "NameError: name 'total' is not defined (line 4)|'total' n'est pas encore définie|ligne 4",
            "TypeError: can only concatenate str (not \"int\") to str (line 2)|Erreur de type à la ligne 2|str()",
            "ValueError: invalid literal for int() with base 10: 'abc' (line 1)|Valeur invalide à la ligne 1|int()",
            "ZeroDivisionError: division by zero (line 5)|Division par zéro à la ligne 5|diviser par 0",
            "IndexError: list index out of range (line 3)|Indice hors limites à la ligne 3|len(liste) - 1",
            "KeyError: 'age' (line 2)|Clé absente à la ligne 2|'age'",
            "AttributeError: 'str' object has no attribute 'push' (line 6)|Attribut inconnu à la ligne 6|'push'",
        ],
    )
    fun `traduit les erreurs courantes en francais avec la ligne`(raw: String, start: String, contains: String) {
        val message = translator.translate(raw)
        assertTrue(message.contains(start), "« $message » devrait contenir « $start »")
        assertTrue(message.contains(contains), "« $message » devrait contenir « $contains »")
    }

    @Test fun `timeout`() =
        assertTrue(translator.translate("TimeoutError", "", null).startsWith("Temps dépassé (3 s)"))

    @Test fun `erreur sans ligne`() =
        assertEquals("Division par zéro : impossible de diviser par 0. Vérifie la valeur du diviseur avant le calcul.",
            translator.translate("ZeroDivisionError", "division by zero", null))
}
