package com.ensa.pymobile.data.python

import javax.inject.Inject

/**
 * Traduit les erreurs Python (stderr) en messages pédagogiques en français,
 * avec le numéro de ligne dans le code de l'apprenant.
 */
class PythonErrorTranslator @Inject constructor() {

    /** Erreur Python décomposée. */
    data class ParsedError(val type: String, val message: String, val line: Int?)

    /** Traduit un stderr brut au format `Type: message (line N)`. */
    fun translate(rawStderr: String): String {
        val parsed = parse(rawStderr) ?: return "Une erreur est survenue : ${rawStderr.trim()}"
        return translate(parsed.type, parsed.message, parsed.line)
    }

    fun parse(rawStderr: String): ParsedError? {
        val lastLine = rawStderr.trim().lines().lastOrNull { it.isNotBlank() } ?: return null
        val match = HEADER.find(lastLine) ?: return null
        var message = match.groupValues[2].trim()
        val line = LINE.find(message)?.groupValues?.get(1)?.toIntOrNull()
        message = message.replace(LINE, "").trim()
        return ParsedError(match.groupValues[1], message, line)
    }

    fun translate(type: String, message: String, line: Int?): String {
        val at = line?.let { " à la ligne $it" } ?: ""
        val l = line?.let { " (ligne $it)" } ?: ""
        return when (type) {
            "SyntaxError" -> when {
                "expected ':'" in message ->
                    "Erreur de syntaxe$at : il manque les deux-points (:) à la fin de la ligne (après if, for, while, def ou class)."
                "was never closed" in message || "unexpected EOF" in message ->
                    "Erreur de syntaxe$at : une parenthèse, un crochet ou un guillemet n'a pas été fermé."
                "unterminated string" in message ->
                    "Erreur de syntaxe$at : une chaîne de caractères n'est pas fermée. Vérifie tes guillemets."
                "invalid character" in message ->
                    "Erreur de syntaxe$at : caractère invalide. Utilise des guillemets droits \" ou ' et non « » ou “ ”."
                "'=' " in message || "cannot assign" in message || "Maybe you meant '=='" in message ->
                    "Erreur de syntaxe$at : pour comparer deux valeurs, utilise == (et non =)."
                else -> "Erreur de syntaxe$at : vérifie les deux-points (:), les parenthèses et les guillemets."
            }
            "IndentationError" -> when {
                "unexpected indent" in message ->
                    "Problème d'indentation$at : cette ligne est décalée alors qu'elle ne devrait pas l'être."
                "unindent does not match" in message ->
                    "Problème d'indentation$at : le retrait ne correspond à aucun bloc précédent. Aligne-la sur 4 espaces."
                else ->
                    "Problème d'indentation$at : en Python, les blocs après if, for, while ou def doivent être décalés de 4 espaces."
            }
            "TabError" -> "Problème d'indentation$at : tu mélanges tabulations et espaces. Utilise uniquement 4 espaces."
            "NameError" -> {
                val name = QUOTED.find(message)?.groupValues?.get(1)
                if (name != null) "La variable ou fonction '$name' n'est pas encore définie avant son utilisation$l. Vérifie l'orthographe ou définis-la plus haut."
                else "Un nom utilisé n'est pas défini$l."
            }
            "TypeError" -> when {
                "can only concatenate str" in message || "unsupported operand" in message ->
                    "Erreur de type$at : tu combines des types incompatibles (par exemple du texte et un nombre). Convertis avec str() ou int()."
                "missing" in message && "argument" in message ->
                    "Erreur de type$at : il manque un argument lors de l'appel de la fonction. Vérifie le nombre de paramètres."
                "takes" in message && "given" in message ->
                    "Erreur de type$at : la fonction reçoit trop d'arguments. Compare l'appel avec sa définition."
                "not callable" in message ->
                    "Erreur de type$at : tu essaies d'appeler comme une fonction quelque chose qui n'en est pas une."
                "not subscriptable" in message ->
                    "Erreur de type$at : cette valeur ne s'utilise pas avec des crochets []."
                else -> "Erreur de type$at : une opération est utilisée avec un type de valeur inadapté ($message)."
            }
            "ValueError" -> if ("invalid literal for int()" in message)
                "Valeur invalide$at : int() ne peut convertir que du texte contenant un nombre entier (ex. \"42\")."
            else "Valeur invalide$at : le type est correct mais la valeur ne convient pas ($message)."
            "ZeroDivisionError" -> "Division par zéro$at : impossible de diviser par 0. Vérifie la valeur du diviseur avant le calcul."
            "IndexError" -> "Indice hors limites$at : tu accèdes à une position qui n'existe pas. Les indices vont de 0 à len(liste) - 1."
            "KeyError" -> "Clé absente$at : la clé $message n'existe pas dans le dictionnaire. Utilise .get() ou vérifie avec 'in'."
            "AttributeError" -> {
                val attr = Regex("attribute '([^']+)'").find(message)?.groupValues?.get(1)
                "Attribut inconnu$at : ${attr?.let { "'$it'" } ?: "cet attribut"} n'existe pas pour cet objet. Vérifie l'orthographe ou le type de la valeur."
            }
            "RecursionError" -> "Récursion infinie$at : ta fonction s'appelle sans jamais s'arrêter. Ajoute un cas de base."
            "ImportError", "ModuleNotFoundError" -> "Import impossible$at : $message."
            "PermissionError" -> "Action interdite$at : $message."
            "TimeoutError" -> TIMEOUT_MESSAGE
            else -> "$type$at : $message"
        }
    }

    companion object {
        const val TIMEOUT_MESSAGE =
            "Temps dépassé (3 s) : boucle infinie ? Vérifie que la condition de ta boucle finit par devenir fausse."
        private val HEADER = Regex("^([A-Za-z_][A-Za-z0-9_]*(?:Error|Exception|Warning|Exit|Interrupt)?):?\\s?(.*)$")
        private val LINE = Regex("\\(line (\\d+)\\)")
        private val QUOTED = Regex("'([^']+)'")
    }
}
