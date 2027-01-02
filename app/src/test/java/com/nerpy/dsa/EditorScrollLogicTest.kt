package com.nerpy.dsa

import com.nerpy.dsa.ui.components.EditorScrollLogic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EditorScrollLogicTest {

    private val fortyLineProgram: String = (1..40).joinToString("\n") { i ->
        if (i == 40) "    return total  # line 40 with a long trailing comment to test horizontal scroll"
        else "def step_$i(value): return value + $i"
    }

    @Test
    fun verticalBringIntoViewAddsOneFullLineMarginAboveAndBelow() {
        val lineHeight = 21f
        val cursorTop = 39 * lineHeight // line 40 of 40-line program
        val cursorBottom = cursorTop + lineHeight

        val rect = EditorScrollLogic.computeVerticalBringIntoViewRect(
            cursorLeftPx = 120f,
            cursorTopPx = cursorTop,
            cursorRightPx = 122f,
            cursorBottomPx = cursorBottom,
            verticalMarginPx = lineHeight,
            horizontalMarginPx = 28f
        )

        assertEquals(cursorTop - lineHeight, rect.top, 0.01f)
        assertEquals(cursorBottom + lineHeight, rect.bottom, 0.01f)
        assertEquals(92f, rect.left, 0.01f)
        assertEquals(150f, rect.right, 0.01f)
    }

    @Test
    fun verticalBringIntoViewClampsTopAndLeftAtZeroForLineOne() {
        val rect = EditorScrollLogic.computeVerticalBringIntoViewRect(
            cursorLeftPx = 4f,
            cursorTopPx = 0f,
            cursorRightPx = 6f,
            cursorBottomPx = 21f,
            verticalMarginPx = 21f,
            horizontalMarginPx = 28f
        )

        assertEquals(0f, rect.top, 0.01f)
        assertEquals(0f, rect.left, 0.01f)
        assertEquals(42f, rect.bottom, 0.01f)
    }

    @Test
    fun horizontalScrollFollowsCursorPastRightEdgeWithMargin() {
        val target = EditorScrollLogic.computeHorizontalScrollTarget(
            cursorLeftPx = 420f,
            cursorRightPx = 422f,
            currentScrollPx = 0,
            viewportWidthPx = 300,
            maxScrollPx = 350,
            horizontalMarginPx = 28f
        )
        // desiredRight = 450, target = 450 - 300 = 150
        assertEquals(150, target)
    }

    @Test
    fun horizontalScrollFollowsCursorBackLeftAndClamps() {
        val backLeft = EditorScrollLogic.computeHorizontalScrollTarget(
            cursorLeftPx = 80f,
            cursorRightPx = 82f,
            currentScrollPx = 150,
            viewportWidthPx = 300,
            maxScrollPx = 350,
            horizontalMarginPx = 28f
        )
        // desiredLeft = 52
        assertEquals(52, backLeft)

        val clampedMax = EditorScrollLogic.computeHorizontalScrollTarget(
            cursorLeftPx = 900f,
            cursorRightPx = 902f,
            currentScrollPx = 100,
            viewportWidthPx = 300,
            maxScrollPx = 350,
            horizontalMarginPx = 28f
        )
        assertEquals(350, clampedMax)
    }

    @Test
    fun horizontalScrollDoesNotMoveWhenCursorIsAlreadyVisible() {
        val target = EditorScrollLogic.computeHorizontalScrollTarget(
            cursorLeftPx = 150f,
            cursorRightPx = 152f,
            currentScrollPx = 100,
            viewportWidthPx = 300,
            maxScrollPx = 500,
            horizontalMarginPx = 28f
        )
        assertEquals(100, target)
    }

    @Test
    fun manualScrollWithoutTypingOrCursorMoveDoesNotTriggerAutoScroll() {
        val cursorEnd = fortyLineProgram.length
        assertFalse(
            EditorScrollLogic.shouldAutoScroll(
                previousText = fortyLineProgram,
                previousCursorOffset = cursorEnd,
                newText = fortyLineProgram,
                newCursorOffset = cursorEnd,
                imeJustOpenedOrGrew = false
            )
        )
    }

    @Test
    fun typingEnterPasteCursorMoveAndImeOpenTriggerAutoScroll() {
        val base = fortyLineProgram
        val pos = base.length

        // Typing / Enter / Symbol insert
        assertTrue(EditorScrollLogic.shouldAutoScroll(base, pos, "$base\nprint(1)", pos + 9, false))
        // Cursor move without text change
        assertTrue(EditorScrollLogic.shouldAutoScroll(base, pos, base, 10, false))
        // Keyboard opened or grew while focused
        assertTrue(EditorScrollLogic.shouldAutoScroll(base, pos, base, pos, true))
    }

    @Test
    fun detectsStaleLayoutAndImeHeightGrowth() {
        assertFalse(EditorScrollLogic.isLayoutFresh("old line", "old line\nnew line"))
        assertTrue(EditorScrollLogic.isLayoutFresh("old line\nnew line", "old line\nnew line"))

        assertTrue(EditorScrollLogic.imeGrew(0, 120))
        assertTrue(EditorScrollLogic.imeGrew(120, 780))
        assertFalse(EditorScrollLogic.imeGrew(780, 780))
        assertFalse(EditorScrollLogic.imeGrew(780, 200))
        assertFalse(EditorScrollLogic.imeGrew(0, 0))
    }
}
