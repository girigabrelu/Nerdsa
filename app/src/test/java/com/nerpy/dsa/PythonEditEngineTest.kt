package com.nerpy.dsa

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import com.nerpy.dsa.ui.components.PythonEditEngine
import org.junit.Assert.assertEquals
import org.junit.Test

class PythonEditEngineTest {

    private fun typeChar(text: String, cursor: Int, ch: Char): TextFieldValue {
        val old = TextFieldValue(text, TextRange(cursor))
        val inserted = text.replaceRange(cursor, cursor, ch.toString())
        val tentative = TextFieldValue(inserted, TextRange(cursor + 1))
        return PythonEditEngine.applyChange(old, tentative)
    }

    private fun backspace(text: String, cursor: Int): TextFieldValue {
        val old = TextFieldValue(text, TextRange(cursor))
        val deleted = text.removeRange(cursor - 1, cursor)
        val tentative = TextFieldValue(deleted, TextRange(cursor - 1))
        return PythonEditEngine.applyChange(old, tentative)
    }

    @Test
    fun enterMaintainsPreviousLineIndentation() {
        val res = typeChar("    x = 1", 9, '\n')
        assertEquals("    x = 1\n    ", res.text)
        assertEquals(TextRange(14), res.selection)
    }

    @Test
    fun enterAfterColonIncreasesIndentationByFourSpaces() {
        val res = typeChar("def solve(a):", 13, '\n')
        assertEquals("def solve(a):\n    ", res.text)
        assertEquals(TextRange(18), res.selection)
    }

    @Test
    fun enterAfterColonWithTrailingCommentIncreasesIndent() {
        val line = "if x > 0:  # positive"
        val res = typeChar(line, line.length, '\n')
        assertEquals("if x > 0:  # positive\n    ", res.text)
    }

    @Test
    fun enterPreservesTabsIndentation() {
        val res = typeChar("\tfor i in range(n):", 19, '\n')
        assertEquals("\tfor i in range(n):\n\t    ", res.text)
    }

    @Test
    fun enterInsideEmptyBracketsExpandsCleanly() {
        val res = typeChar("nums = []", 8, '\n')
        assertEquals("nums = [\n    \n]", res.text)
        assertEquals(TextRange(13), res.selection)
    }

    @Test
    fun backspaceSmartDedentsFourSpaces() {
        val res = backspace("        x = 1", 8)
        assertEquals("    x = 1", res.text)
        assertEquals(TextRange(4), res.selection)
    }

    @Test
    fun backspaceSmartDedentsPartialIndentToTabStop() {
        val res = backspace("      x = 1", 6)
        assertEquals("    x = 1", res.text)
        assertEquals(TextRange(4), res.selection)
    }

    @Test
    fun typingOpenBracketAutoPairsAndCentersCursor() {
        val p = typeChar("print", 5, '(')
        assertEquals("print()", p.text)
        assertEquals(TextRange(6), p.selection)

        val sq = typeChar("a = ", 4, '[')
        assertEquals("a = []", sq.text)
        assertEquals(TextRange(5), sq.selection)

        val br = typeChar("d = ", 4, '{')
        assertEquals("d = {}", br.text)
        assertEquals(TextRange(5), br.selection)
    }

    @Test
    fun typingClosingBracketSkipsExistingCloser() {
        val res = typeChar("foo()", 4, ')')
        assertEquals("foo()", res.text)
        assertEquals(TextRange(5), res.selection)
    }

    @Test
    fun typingQuotesAutoPairsAndSkipsOver() {
        val open = typeChar("s = ", 4, '"')
        assertEquals("s = \"\"", open.text)
        assertEquals(TextRange(5), open.selection)

        val skip = typeChar("s = \"hi\"", 7, '"')
        assertEquals("s = \"hi\"", skip.text)
        assertEquals(TextRange(8), skip.selection)
    }

    @Test
    fun backspaceInsideEmptyPairDeletesBoth() {
        val res = backspace("print()", 6)
        assertEquals("print", res.text)
        assertEquals(TextRange(5), res.selection)
    }

    @Test
    fun activeLineIndexCountsNewlinesBeforeCursor() {
        val code = "def f():\n    x = 1\n    return x"
        assertEquals(0, PythonEditEngine.activeLineIndex(code, 3))
        assertEquals(1, PythonEditEngine.activeLineIndex(code, 10))
        assertEquals(2, PythonEditEngine.activeLineIndex(code, code.length))
    }

    @Test
    fun insertSymbolWrapsSelectionInBrackets() {
        val selected = TextFieldValue("items", TextRange(0, 5))
        val wrapped = PythonEditEngine.insertSymbol(selected, "(")
        assertEquals("(items)", wrapped.text)
        assertEquals(TextRange(1, 6), wrapped.selection)
    }

    @Test
    fun allRequiredShortcutKeysInsertAtCursorAndPreserveContent() {
        val requiredKeys = listOf("(", ")", ":", ";", "!", "\"", "*", "<", ">", "[", "]", "{", "}", "'", "=", "_", ",", ".")
        requiredKeys.forEach { key ->
            val before = TextFieldValue("ab cd", TextRange(2))
            val after = PythonEditEngine.insertSymbol(before, key)
            assert(after.text.startsWith("ab")) { "Lost prefix for key $key: ${after.text}" }
            assert(after.text.endsWith(" cd")) { "Lost suffix for key $key: ${after.text}" }
            assert(after.text.contains(key)) { "Missing inserted key $key in ${after.text}" }
        }
    }

    @Test
    fun insertSymbolReplacesSelectedTextForNonPairingKey() {
        val selected = TextFieldValue("x == y", TextRange(2, 4))
        val replaced = PythonEditEngine.insertSymbol(selected, "!")
        assertEquals("x ! y", replaced.text)
        assertEquals(TextRange(3), replaced.selection)
    }
}
