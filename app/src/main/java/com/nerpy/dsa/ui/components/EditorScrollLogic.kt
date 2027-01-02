package com.nerpy.dsa.ui.components

import androidx.compose.ui.geometry.Rect
import kotlin.math.roundToInt

/**
 * Pure cursor-visibility scroll calculations shared by PlaygroundScreen and ProblemScreen
 * through PythonCodeEditor. Kept framework-light so it is directly unit-testable on the JVM.
 */
object EditorScrollLogic {

    /**
     * Returns true only when auto-scrolling is warranted: text changed (typing/Enter/paste/delete/symbol),
     * cursor moved, or the soft keyboard opened/grew while the editor is focused.
     * Never returns true merely because the user manually scrolled the viewport.
     */
    fun shouldAutoScroll(
        previousText: String,
        previousCursorOffset: Int,
        newText: String,
        newCursorOffset: Int,
        imeJustOpenedOrGrew: Boolean
    ): Boolean {
        return imeJustOpenedOrGrew ||
            newText != previousText ||
            newCursorOffset != previousCursorOffset
    }

    /**
     * Ensures we never compute a cursor rect against a stale TextLayoutResult from the previous frame.
     */
    fun isLayoutFresh(layoutText: String?, currentText: String): Boolean {
        return layoutText == currentText
    }

    /**
     * True while the soft keyboard inset height is increasing (opening animation or taller IME),
     * false when steady or closing.
     */
    fun imeGrew(previousImeBottomPx: Int, newImeBottomPx: Int): Boolean {
        return newImeBottomPx > 0 && newImeBottomPx > previousImeBottomPx
    }

    /**
     * Expands the cursor rectangle vertically by one full line of margin (and a small horizontal
     * padding) so Compose BringIntoView keeps the active line comfortably clear of the bottom
     * Run/Submit bar and coding shortcut toolbar.
     */
    fun computeVerticalBringIntoViewRect(
        cursorLeftPx: Float,
        cursorTopPx: Float,
        cursorRightPx: Float,
        cursorBottomPx: Float,
        verticalMarginPx: Float,
        horizontalMarginPx: Float = 0f
    ): Rect {
        val top = (cursorTopPx - verticalMarginPx).coerceAtLeast(0f)
        val left = (cursorLeftPx - horizontalMarginPx).coerceAtLeast(0f)
        val bottom = (cursorBottomPx + verticalMarginPx).coerceAtLeast(top + 1f)
        val right = (cursorRightPx + horizontalMarginPx).coerceAtLeast(left + 1f)
        return Rect(left = left, top = top, right = right, bottom = bottom)
    }

    /**
     * Computes the target horizontal scroll offset in pixels so [cursorLeftPx, cursorRightPx]
     * remains visible inside the horizontal viewport with [horizontalMarginPx] breathing room.
     * Returns [currentScrollPx] unchanged if the cursor is already visible.
     */
    fun computeHorizontalScrollTarget(
        cursorLeftPx: Float,
        cursorRightPx: Float,
        currentScrollPx: Int,
        viewportWidthPx: Int,
        maxScrollPx: Int,
        horizontalMarginPx: Float
    ): Int {
        if (viewportWidthPx <= 0 || maxScrollPx <= 0) return currentScrollPx.coerceIn(0, maxScrollPx.coerceAtLeast(0))

        val visibleLeft = currentScrollPx.toFloat()
        val visibleRight = currentScrollPx.toFloat() + viewportWidthPx.toFloat()

        val desiredLeft = (cursorLeftPx - horizontalMarginPx).coerceAtLeast(0f)
        val desiredRight = cursorRightPx + horizontalMarginPx

        val target = when {
            desiredRight > visibleRight -> desiredRight - viewportWidthPx.toFloat()
            desiredLeft < visibleLeft -> desiredLeft
            else -> currentScrollPx.toFloat()
        }
        return target.roundToInt().coerceIn(0, maxScrollPx)
    }
}
