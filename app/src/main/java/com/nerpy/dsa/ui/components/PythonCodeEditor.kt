package com.nerpy.dsa.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nerpy.dsa.ui.theme.JetBrainsMonoFontFamily
import com.nerpy.dsa.ui.theme.NerpyBorder
import com.nerpy.dsa.ui.theme.NerpyCodeBg
import com.nerpy.dsa.ui.theme.NerpyCodeGutter
import com.nerpy.dsa.ui.theme.NerpyPrimary
import com.nerpy.dsa.ui.theme.NerpyPrimarySoft
import com.nerpy.dsa.ui.theme.NerpySurface
import com.nerpy.dsa.ui.theme.NerpyTextPrimary
import com.nerpy.dsa.ui.theme.NerpyTextSecondary

private val PYTHON_KEYWORDS = setOf(
    "False", "None", "True", "and", "as", "assert", "async", "await",
    "break", "class", "continue", "def", "del", "elif", "else", "except",
    "finally", "for", "from", "global", "if", "import", "in", "is",
    "lambda", "nonlocal", "not", "or", "pass", "raise", "return", "try",
    "while", "with", "yield"
)

private val PYTHON_BUILTINS = setOf(
    "abs", "all", "any", "bin", "bool", "chr", "dict", "enumerate",
    "filter", "float", "frozenset", "int", "isinstance", "len", "list",
    "map", "max", "min", "ord", "pow", "print", "range", "reversed",
    "round", "set", "sorted", "str", "sum", "tuple", "zip", "deque",
    "defaultdict", "Counter", "heapq", "math", "ListNode", "TreeNode", "Node"
)

/**
 * Required LeetCode-style coding keyboard shortcuts followed by additional useful Python keys.
 */
val CODING_SHORTCUT_KEYS: List<Pair<String, String>> = listOf(
    "(" to "(",
    ")" to ")",
    ":" to ":",
    ";" to ";",
    "!" to "!",
    "\"" to "\"",
    "*" to "*",
    "<" to "<",
    ">" to ">",
    "[" to "[",
    "]" to "]",
    "{" to "{",
    "}" to "}",
    "'" to "'",
    "=" to "=",
    "_" to "_",
    "," to ",",
    "." to ".",
    "Tab" to PythonEditEngine.INDENT_UNIT
)

class PythonSyntaxTransformation : VisualTransformation {
    private var lastRaw: String? = null
    private var lastTransformed: TransformedText? = null

    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        val cached = lastTransformed
        if (raw == lastRaw && cached != null) {
            return cached
        }
        return TransformedText(highlightPython(raw), OffsetMapping.Identity).also {
            lastRaw = raw
            lastTransformed = it
        }
    }

    companion object {
        // High-contrast, soft light-theme syntax palette
        private val COLOR_KEYWORD = Color(0xFF6B5BA8) // Muted lavender-indigo
        private val COLOR_BUILTIN = Color(0xFF2D6A9F) // Calm slate blue
        private val COLOR_STRING = Color(0xFF2D7A5E)  // Soft forest mint
        private val COLOR_COMMENT = Color(0xFF8A94A6) // Muted gray
        private val COLOR_NUMBER = Color(0xFFB36E24)  // Warm bronze
        private val COLOR_FUNC = Color(0xFF1F4E78)    // Deep slate blue

        fun highlightPython(code: String): AnnotatedString = buildAnnotatedString {
            append(code)
            val n = code.length
            var i = 0
            var afterDefOrClass = false
            while (i < n) {
                val ch = code[i]
                when {
                    ch == '#' -> {
                        val end = code.indexOf('\n', i).let { if (it == -1) n else it }
                        addStyle(SpanStyle(color = COLOR_COMMENT), i, end)
                        i = end
                    }
                    ch == '"' || ch == '\'' -> {
                        val quote = ch
                        val isTriple = i + 2 < n && code[i + 1] == quote && code[i + 2] == quote
                        val start = i
                        i += if (isTriple) 3 else 1
                        while (i < n) {
                            if (code[i] == '\\') {
                                i += 2
                                continue
                            }
                            if (isTriple) {
                                if (i + 2 < n && code[i] == quote && code[i + 1] == quote && code[i + 2] == quote) {
                                    i += 3
                                    break
                                }
                            } else {
                                if (code[i] == quote || code[i] == '\n') {
                                    if (code[i] == quote) i++
                                    break
                                }
                            }
                            i++
                        }
                        addStyle(SpanStyle(color = COLOR_STRING), start, i.coerceAtMost(n))
                        afterDefOrClass = false
                    }
                    ch.isDigit() -> {
                        val start = i
                        while (i < n && (code[i].isLetterOrDigit() || code[i] == '.' || code[i] == '_')) {
                            i++
                        }
                        addStyle(SpanStyle(color = COLOR_NUMBER), start, i)
                        afterDefOrClass = false
                    }
                    ch.isLetter() || ch == '_' -> {
                        val start = i
                        while (i < n && (code[i].isLetterOrDigit() || code[i] == '_')) {
                            i++
                        }
                        val word = code.substring(start, i)
                        when {
                            afterDefOrClass -> {
                                addStyle(SpanStyle(color = COLOR_FUNC, fontWeight = FontWeight.SemiBold), start, i)
                                afterDefOrClass = false
                            }
                            word in PYTHON_KEYWORDS -> {
                                addStyle(SpanStyle(color = COLOR_KEYWORD, fontWeight = FontWeight.SemiBold), start, i)
                                if (word == "def" || word == "class") afterDefOrClass = true
                            }
                            word in PYTHON_BUILTINS -> {
                                addStyle(SpanStyle(color = COLOR_BUILTIN), start, i)
                            }
                        }
                    }
                    !ch.isWhitespace() -> {
                        afterDefOrClass = false
                        i++
                    }
                    else -> i++
                }
            }
        }
    }
}

/**
 * Compact LeetCode-style coding keyboard toolbar meant to be placed immediately above the
 * Android soft keyboard when the Python editor is focused and the IME is visible.
 */
@Composable
fun CodingKeyboardToolbar(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(NerpySurface)
    ) {
        HorizontalDivider(color = NerpyBorder, thickness = 1.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CODING_SHORTCUT_KEYS.forEach { (label, insertText) ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(NerpyPrimarySoft)
                        .border(1.dp, NerpyBorder, RoundedCornerShape(8.dp))
                        .clickable {
                            onValueChange(PythonEditEngine.insertSymbol(value, insertText))
                        }
                        .widthIn(min = 36.dp)
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = NerpyPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = JetBrainsMonoFontFamily
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PythonCodeEditor(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
    minHeight: Dp = 220.dp,
    maxHeight: Dp = Dp.Unspecified,
    readOnly: Boolean = false,
    onFocusChanged: (Boolean) -> Unit = {}
) {
    val transformation = remember { PythonSyntaxTransformation() }
    val horizontalScroll = rememberScrollState()
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    val density = LocalDensity.current

    var textLayoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }
    var viewportWidthPx by remember { mutableIntStateOf(0) }
    var isFocused by remember { mutableStateOf(false) }

    // Track last state that triggered auto-scroll so manual scrolling never pulls the view back
    var lastAutoText by remember { mutableStateOf(value.text) }
    var lastAutoCursor by remember { mutableIntStateOf(value.selection.end) }
    var lastImeBottomPx by remember { mutableIntStateOf(0) }

    val imeBottomPx = WindowInsets.ime.getBottom(density)
    val lineHeightSp = 21.sp
    val lineHeightPx = with(density) { lineHeightSp.toPx() }
    val horizontalMarginPx = with(density) { 28.dp.toPx() }

    val lineCount = remember(value.text) {
        maxOf(1, value.text.count { it == '\n' } + 1)
    }
    val activeLine = remember(value.text, value.selection.start) {
        PythonEditEngine.activeLineIndex(value.text, value.selection.start)
    }

    val sharedLineStyle = remember {
        LineHeightStyle(
            alignment = LineHeightStyle.Alignment.Center,
            trim = LineHeightStyle.Trim.None
        )
    }
    val sharedPlatformStyle = remember {
        PlatformTextStyle(includeFontPadding = false)
    }

    // Re-check cursor visibility when text/cursor changes or while the keyboard opens/grows.
    // Intentionally NOT keyed on scrollState.value so manual scrolling is never overridden.
    LaunchedEffect(value.text, value.selection.end, imeBottomPx, isFocused, textLayoutResult) {
        val imeGrew = EditorScrollLogic.imeGrew(lastImeBottomPx, imeBottomPx)
        if (imeBottomPx != lastImeBottomPx) {
            lastImeBottomPx = imeBottomPx
        }

        if (readOnly || !isFocused) {
            return@LaunchedEffect
        }

        val layout = textLayoutResult ?: return@LaunchedEffect
        // Wait for Compose to emit the TextLayoutResult matching the latest value.text
        // so Enter/paste/delete never compute a cursor rect from a stale previous frame.
        if (!EditorScrollLogic.isLayoutFresh(layout.layoutInput.text.text, value.text)) {
            return@LaunchedEffect
        }

        val cursorOffset = value.selection.end.coerceIn(0, value.text.length)
        if (!EditorScrollLogic.shouldAutoScroll(
                previousText = lastAutoText,
                previousCursorOffset = lastAutoCursor,
                newText = value.text,
                newCursorOffset = cursorOffset,
                imeJustOpenedOrGrew = imeGrew
            )
        ) {
            return@LaunchedEffect
        }

        lastAutoText = value.text
        lastAutoCursor = cursorOffset

        withFrameNanos { }

        val freshLayout = textLayoutResult ?: layout
        if (!EditorScrollLogic.isLayoutFresh(freshLayout.layoutInput.text.text, value.text)) {
            return@LaunchedEffect
        }
        val safeOffset = cursorOffset.coerceIn(0, freshLayout.layoutInput.text.length)
        val cursorRect = freshLayout.getCursorRect(safeOffset)

        // 1. Horizontal scroll so cursor stays clear of the right/left edge
        val targetH = EditorScrollLogic.computeHorizontalScrollTarget(
            cursorLeftPx = cursorRect.left,
            cursorRightPx = cursorRect.right,
            currentScrollPx = horizontalScroll.value,
            viewportWidthPx = viewportWidthPx,
            maxScrollPx = horizontalScroll.maxValue,
            horizontalMarginPx = horizontalMarginPx
        )
        if (targetH != horizontalScroll.value) {
            horizontalScroll.scrollTo(targetH)
        }

        // 2. Vertical scroll (outer or internal verticalScroll) with 1 full line of margin
        val expandedVerticalRect = EditorScrollLogic.computeVerticalBringIntoViewRect(
            cursorLeftPx = cursorRect.left,
            cursorTopPx = cursorRect.top,
            cursorRightPx = cursorRect.right,
            cursorBottomPx = cursorRect.bottom,
            verticalMarginPx = lineHeightPx,
            horizontalMarginPx = 0f
        )
        bringIntoViewRequester.bringIntoView(expandedVerticalRect)
    }

    // FIX: Only attach internal verticalScroll when maxHeight is explicitly bounded.
    // Embedding an unbounded verticalScroll inside a scrollable parent causes a fatal
    // Compose IllegalStateException ("measured with an infinity maximum height constraints").
    val containerModifier = if (maxHeight != Dp.Unspecified) {
        val internalVerticalScroll = rememberScrollState()
        Modifier
            .heightIn(min = minHeight, max = maxHeight)
            .verticalScroll(internalVerticalScroll)
    } else {
        Modifier.heightIn(min = minHeight)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, NerpyBorder, RoundedCornerShape(14.dp))
            .background(NerpyCodeBg)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(containerModifier)
                .background(NerpyCodeBg)
        ) {
            // Line-number gutter — shares exact lineHeight and PlatformTextStyle with code field
            Column(
                modifier = Modifier
                    .background(NerpyCodeGutter)
                    .padding(start = 10.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
                horizontalAlignment = Alignment.End
            ) {
                for (line in 0 until lineCount) {
                    val isActive = !readOnly && line == activeLine
                    Text(
                        text = (line + 1).toString(),
                        style = TextStyle(
                            color = if (isActive) NerpyPrimary else NerpyTextSecondary.copy(alpha = 0.65f),
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 13.sp,
                            lineHeight = lineHeightSp,
                            fontFamily = JetBrainsMonoFontFamily,
                            platformStyle = sharedPlatformStyle,
                            lineHeightStyle = sharedLineStyle
                        )
                    )
                }
            }

            // Code editing canvas with smart PythonEditEngine + IME settings + auto-scroll
            Box(
                modifier = Modifier
                    .weight(1f)
                    .onSizeChanged { size -> viewportWidthPx = size.width }
                    .horizontalScroll(horizontalScroll)
                    .padding(start = 10.dp, end = 14.dp, top = 12.dp, bottom = 12.dp)
            ) {
                BasicTextField(
                    value = value,
                    onValueChange = { incoming ->
                        if (!readOnly) {
                            onValueChange(PythonEditEngine.applyChange(value, incoming))
                        }
                    },
                    readOnly = readOnly,
                    onTextLayout = { layout -> textLayoutResult = layout },
                    textStyle = TextStyle(
                        color = NerpyTextPrimary,
                        fontSize = 13.5.sp,
                        lineHeight = lineHeightSp,
                        fontFamily = JetBrainsMonoFontFamily,
                        platformStyle = sharedPlatformStyle,
                        lineHeightStyle = sharedLineStyle
                    ),
                    cursorBrush = SolidColor(NerpyPrimary),
                    visualTransformation = transformation,
                    keyboardOptions = KeyboardOptions(
                        autoCorrectEnabled = false,
                        capitalization = KeyboardCapitalization.None,
                        keyboardType = KeyboardType.Ascii
                    ),
                    modifier = Modifier
                        .bringIntoViewRequester(bringIntoViewRequester)
                        .widthIn(min = 280.dp)
                        .heightIn(min = (minHeight - 24.dp).coerceAtLeast(100.dp))
                        .onFocusChanged { state ->
                            isFocused = state.isFocused
                            onFocusChanged(state.isFocused)
                        }
                )
            }
        }
    }
}

@Composable
fun PythonCodeBlock(
    code: String,
    modifier: Modifier = Modifier
) {
    val highlighted = remember(code) { PythonSyntaxTransformation.highlightPython(code) }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(NerpyCodeBg)
            .border(1.dp, NerpyBorder, RoundedCornerShape(12.dp))
            .horizontalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        Text(
            text = highlighted,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 12.5.sp,
            lineHeight = 19.sp
        )
    }
}
