package com.nerpy.dsa.ui.components

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue

/**
 * Pure Kotlin Python editing engine handling auto-indentation, colon blocks,
 * smart backspace dedent, bracket/quote pairing, closer skip-over, and symbol insertion.
 */
object PythonEditEngine {
    const val INDENT_UNIT = "    "

    private val BRACKET_PAIRS = mapOf(
        '(' to ')',
        '[' to ']',
        '{' to '}'
    )
    private val CLOSING_BRACKETS = setOf(')', ']', '}')
    private val QUOTE_CHARS = setOf('"', '\'')
    private val ALL_PAIRS = BRACKET_PAIRS + mapOf('"' to '"', '\'' to '\'')

    fun applyChange(old: TextFieldValue, new: TextFieldValue): TextFieldValue {
        val oldText = old.text
        val newText = new.text

        // Pure cursor movement / selection change — never alter text
        if (oldText == newText) return new

        val oldStart = old.selection.min.coerceIn(0, oldText.length)
        val oldEnd = old.selection.max.coerceIn(0, oldText.length)
        val hadSelection = oldStart != oldEnd

        val diffLen = newText.length - oldText.length

        // Single-character insertion (no previous selection replacement, avoids corrupting pastes)
        if (!hadSelection && diffLen == 1) {
            val insertedPos = (new.selection.start - 1).coerceIn(0, newText.length - 1)
            val expectedMatches =
                newText.substring(0, insertedPos) == oldText.substring(0, insertedPos) &&
                    newText.substring(insertedPos + 1) == oldText.substring(insertedPos)

            if (expectedMatches) {
                val ch = newText[insertedPos]
                return when {
                    ch == '\n' -> handleNewline(oldText, insertedPos)
                    ch in BRACKET_PAIRS -> handleOpenBracket(oldText, insertedPos, ch)
                    ch in CLOSING_BRACKETS -> handleCloseBracket(oldText, insertedPos, ch) ?: new
                    ch in QUOTE_CHARS -> handleQuote(oldText, insertedPos, ch) ?: new
                    else -> new
                }
            }
        }

        // Single-character deletion (Backspace)
        if (!hadSelection && diffLen == -1) {
            val deletedPos = new.selection.start.coerceIn(0, oldText.length - 1)
            val expectedMatches =
                newText.substring(0, deletedPos) == oldText.substring(0, deletedPos) &&
                    newText.substring(deletedPos) == oldText.substring(deletedPos + 1)

            if (expectedMatches) {
                val deletedChar = oldText[deletedPos]
                val nextChar = oldText.getOrNull(deletedPos + 1)

                // Delete matching closer when backspacing inside an empty pair like () or ""
                if (deletedChar in ALL_PAIRS && ALL_PAIRS[deletedChar] == nextChar) {
                    val updated = oldText.removeRange(deletedPos, deletedPos + 2)
                    return TextFieldValue(updated, TextRange(deletedPos))
                }

                // Smart dedent: when deleting a space in pure leading indentation on a line
                if (deletedChar == ' ') {
                    return handleSmartDedent(oldText, deletedPos) ?: new
                }
            }
        }

        return new
    }

    fun insertSymbol(current: TextFieldValue, rawInsert: String): TextFieldValue {
        val text = current.text
        val start = current.selection.min.coerceIn(0, text.length)
        val end = current.selection.max.coerceIn(0, text.length)

        // Wrap selected text when inserting a single opening bracket or quote
        if (start != end && rawInsert.length == 1 && rawInsert[0] in ALL_PAIRS) {
            val open = rawInsert[0]
            val close = ALL_PAIRS[open]!!
            val selected = text.substring(start, end)
            val replacement = "$open$selected$close"
            val updated = text.replaceRange(start, end, replacement)
            return TextFieldValue(updated, TextRange(start + 1, end + 1))
        }

        // Single-character smart insert reuses applyChange
        if (start == end && rawInsert.length == 1) {
            val tentativeText = text.replaceRange(start, end, rawInsert)
            val tentative = TextFieldValue(tentativeText, TextRange(start + 1))
            return applyChange(current, tentative)
        }

        val updated = text.replaceRange(start, end, rawInsert)
        return TextFieldValue(updated, TextRange(start + rawInsert.length))
    }

    fun activeLineIndex(text: String, cursorOffset: Int): Int {
        val safe = cursorOffset.coerceIn(0, text.length)
        var line = 0
        for (i in 0 until safe) {
            if (text[i] == '\n') line++
        }
        return line
    }

    private fun handleNewline(oldText: String, cursor: Int): TextFieldValue {
        val lineStart = oldText.lastIndexOf('\n', startIndex = (cursor - 1).coerceAtLeast(0))
            .let { if (it == -1 || cursor == 0) 0 else it + 1 }
        val beforeCursorOnLine = oldText.substring(lineStart, cursor)

        // Preserve leading spaces/tabs exactly
        val leadingWs = beforeCursorOnLine.takeWhile { it == ' ' || it == '\t' }

        // Check whether code (stripping comments & trailing whitespace) ends with ':'
        val codeBeforeComment = stripInlineComment(beforeCursorOnLine).trimEnd()
        val extraIndent = if (codeBeforeComment.endsWith(':')) INDENT_UNIT else ""
        val newIndent = leadingWs + extraIndent

        // If cursor is right between matching brackets like (), expand cleanly across 3 lines
        val prevChar = oldText.getOrNull(cursor - 1)
        val nextChar = oldText.getOrNull(cursor)
        if (prevChar != null && nextChar != null && BRACKET_PAIRS[prevChar] == nextChar) {
            val insideIndent = leadingWs + INDENT_UNIT
            val insertion = "\n$insideIndent\n$leadingWs"
            val updated = oldText.replaceRange(cursor, cursor, insertion)
            val newCursor = cursor + 1 + insideIndent.length
            return TextFieldValue(updated, TextRange(newCursor))
        }

        val insertion = "\n$newIndent"
        val updated = oldText.replaceRange(cursor, cursor, insertion)
        return TextFieldValue(updated, TextRange(cursor + insertion.length))
    }

    private fun handleOpenBracket(oldText: String, cursor: Int, open: Char): TextFieldValue {
        val close = BRACKET_PAIRS[open]!!
        val pair = "$open$close"
        val updated = oldText.replaceRange(cursor, cursor, pair)
        return TextFieldValue(updated, TextRange(cursor + 1))
    }

    private fun handleCloseBracket(oldText: String, cursor: Int, close: Char): TextFieldValue? {
        // Skip over an already-present closing bracket right at the cursor
        if (oldText.getOrNull(cursor) == close) {
            return TextFieldValue(oldText, TextRange(cursor + 1))
        }
        return null
    }

    private fun handleQuote(oldText: String, cursor: Int, quote: Char): TextFieldValue? {
        // Skip over closing quote if already directly ahead
        if (oldText.getOrNull(cursor) == quote) {
            return TextFieldValue(oldText, TextRange(cursor + 1))
        }
        // Do not auto-pair after backslash escape or identifier char (e.g. don't / f"...")
        val prev = oldText.getOrNull(cursor - 1)
        if (prev == '\\') return null
        if (prev != null && (prev.isLetterOrDigit() || prev == '_')) {
            // Allow Python string prefixes like f"..." or r'...'
            val isPrefix = prev in setOf('f', 'r', 'b', 'u', 'F', 'R', 'B', 'U') &&
                (oldText.getOrNull(cursor - 2)?.let { !it.isLetterOrDigit() && it != '_' } ?: true)
            if (!isPrefix) return null
        }
        val updated = oldText.replaceRange(cursor, cursor, "$quote$quote")
        return TextFieldValue(updated, TextRange(cursor + 1))
    }

    private fun handleSmartDedent(oldText: String, deletedPos: Int): TextFieldValue? {
        val lineStart = oldText.lastIndexOf('\n', startIndex = (deletedPos - 1).coerceAtLeast(0))
            .let { if (it == -1 || deletedPos == 0) 0 else it + 1 }
        val prefix = oldText.substring(lineStart, deletedPos + 1)

        // Only dedent when cursor is strictly inside pure leading spaces
        if (prefix.isEmpty() || !prefix.all { it == ' ' }) return null

        val col = prefix.length
        val removeCount = when {
            col % 4 == 0 -> minOf(4, col)
            else -> col % 4
        }
        val removeStart = (deletedPos + 1 - removeCount).coerceAtLeast(lineStart)
        val updated = oldText.removeRange(removeStart, deletedPos + 1)
        return TextFieldValue(updated, TextRange(removeStart))
    }

    private fun stripInlineComment(line: String): String {
        var inSingle = false
        var inDouble = false
        var i = 0
        while (i < line.length) {
            val ch = line[i]
            if (ch == '\\') {
                i += 2
                continue
            }
            when {
                ch == '\'' && !inDouble -> inSingle = !inSingle
                ch == '"' && !inSingle -> inDouble = !inDouble
                ch == '#' && !inSingle && !inDouble -> return line.substring(0, i)
            }
            i++
        }
        return line
    }
}
