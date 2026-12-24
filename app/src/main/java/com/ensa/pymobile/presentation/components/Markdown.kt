package com.ensa.pymobile.presentation.components

import com.ensa.pymobile.presentation.components.PyIcons
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.ensa.pymobile.presentation.theme.CodeTextStyle
import com.ensa.pymobile.presentation.theme.DarkSyntax
import com.ensa.pymobile.presentation.theme.MonoFamily
import com.ensa.pymobile.presentation.theme.PyRadius
import com.ensa.pymobile.presentation.theme.PyTheme
import com.ensa.pymobile.presentation.theme.PythonGold

/** Bloc Markdown reconnu par le lecteur de leçon. */
sealed interface MdBlock {
    data class Heading(val level: Int, val text: String) : MdBlock
    data class Paragraph(val text: String) : MdBlock
    data class Bullet(val text: String) : MdBlock
    data class Tip(val text: String) : MdBlock
    data class Code(val code: String, val language: String) : MdBlock
}

/** Parseur Markdown minimal : titres, paragraphes, listes, citations « astuce », blocs de code. */
object MarkdownParser {
    fun parse(markdown: String): List<MdBlock> {
        val blocks = mutableListOf<MdBlock>()
        val lines = markdown.lines()
        val paragraph = StringBuilder()
        fun flush() {
            if (paragraph.isNotBlank()) blocks += MdBlock.Paragraph(paragraph.toString().trim())
            paragraph.clear()
        }
        var i = 0
        while (i < lines.size) {
            val line = lines[i]
            val trimmed = line.trim()
            when {
                trimmed.startsWith("```") -> {
                    flush()
                    val lang = trimmed.removePrefix("```").trim().ifEmpty { "text" }
                    val code = StringBuilder()
                    i++
                    while (i < lines.size && !lines[i].trim().startsWith("```")) {
                        code.appendLine(lines[i]); i++
                    }
                    blocks += MdBlock.Code(code.toString().trimEnd(), lang)
                }
                trimmed.startsWith("#") -> {
                    flush()
                    val level = trimmed.takeWhile { it == '#' }.length
                    blocks += MdBlock.Heading(level, trimmed.drop(level).trim())
                }
                trimmed.startsWith("> ") -> { flush(); blocks += MdBlock.Tip(trimmed.removePrefix("> ").trim()) }
                trimmed.startsWith("- ") -> { flush(); blocks += MdBlock.Bullet(trimmed.removePrefix("- ").trim()) }
                trimmed.isEmpty() -> flush()
                else -> paragraph.append(trimmed).append(' ')
            }
            i++
        }
        flush()
        return blocks
    }
}

/** Gras (**x**) et code en ligne (`x`). */
@Composable
fun inlineMarkdown(text: String): AnnotatedString {
    val codeBg = MaterialTheme.colorScheme.surfaceVariant
    return remember(text, codeBg) {
        buildAnnotatedString {
            val regex = Regex("\\*\\*(.+?)\\*\\*|`([^`]+)`")
            var last = 0
            for (m in regex.findAll(text)) {
                append(text.substring(last, m.range.first))
                if (m.groups[1] != null) withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(m.groupValues[1]) }
                else withStyle(SpanStyle(fontFamily = MonoFamily, background = codeBg)) { append(m.groupValues[2]) }
                last = m.range.last + 1
            }
            append(text.substring(last))
        }
    }
}

/** Rend une leçon Markdown ; [onTryCode] est appelé par le bouton « Essayer ». */
@Composable
fun MarkdownContent(markdown: String, onTryCode: (String) -> Unit, modifier: Modifier = Modifier) {
    val blocks = remember(markdown) { MarkdownParser.parse(markdown) }
    val pythonBlocks = remember(blocks) { blocks.filterIsInstance<MdBlock.Code>().filter { it.language == "python" } }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        blocks.forEach { block ->
            when (block) {
                is MdBlock.Heading -> Text(
                    inlineMarkdown(block.text),
                    style = when (block.level) {
                        1 -> MaterialTheme.typography.headlineSmall
                        2 -> MaterialTheme.typography.titleLarge
                        else -> MaterialTheme.typography.titleMedium
                    },
                    color = MaterialTheme.colorScheme.onBackground,
                )
                is MdBlock.Paragraph -> Text(inlineMarkdown(block.text), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                is MdBlock.Bullet -> Row {
                    Text("•  ", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary)
                    Text(inlineMarkdown(block.text), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                is MdBlock.Tip -> TipBox(block.text.removePrefix("💡").trim())
                is MdBlock.Code -> if (block.language == "python") {
                    CodeBlock(block.code, onTry = {
                        val upTo = pythonBlocks.indexOf(block)
                        onTryCode(pythonBlocks.take(upTo + 1).joinToString("\n\n") { it.code })
                    })
                } else OutputBlock(block.code)
            }
        }
    }
}

/** Bloc de code sombre « exemple.py » avec bouton Essayer ▶. */
@Composable
fun CodeBlock(code: String, onTry: (() -> Unit)?, modifier: Modifier = Modifier, fileName: String = "exemple.py") {
    val highlighted = remember(code) { PythonHighlighter.highlight(code, DarkSyntax) }
    Column(modifier.fillMaxWidth().clip(PyRadius.button).background(PyTheme.colors.codeBackground)) {
        if (onTry != null) {
            Row(
                Modifier.fillMaxWidth().background(PyTheme.colors.codeHeader).padding(start = 14.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(fileName, style = CodeTextStyle, color = Color(0xFF94A3B8), modifier = Modifier.weight(1f))
                Button(
                    onClick = onTry,
                    shape = PyRadius.small,
                    colors = ButtonDefaults.buttonColors(containerColor = PythonGold, contentColor = Color(0xFF1E293B)),
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    modifier = Modifier.heightIn(min = 40.dp),
                ) {
                    Text("Essayer", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            }
        }
        Text(
            highlighted,
            style = CodeTextStyle,
            softWrap = false,
            modifier = Modifier.horizontalScroll(rememberScrollState()).padding(14.dp),
        )
    }
}

/** Résultat affiché (texte monospace sur fond clair). */
@Composable
fun OutputBlock(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        style = CodeTextStyle,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = modifier.fillMaxWidth().clip(PyRadius.button).background(MaterialTheme.colorScheme.surfaceContainer).padding(14.dp),
    )
}

/** Encadré « Astuce Python ». */
@Composable
fun TipBox(text: String, modifier: Modifier = Modifier) {
    val gold = PyTheme.colors.gold
    Row(
        modifier
            .fillMaxWidth()
            .clip(PyRadius.button)
            .background(PyTheme.colors.goldContainer)
            .border(1.dp, gold.copy(alpha = 0.5f), PyRadius.button)
            .padding(14.dp),
    ) {
        Icon(PyIcons.Lightbulb, contentDescription = "Astuce", tint = gold, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Text(inlineMarkdown(text), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
    }
}
