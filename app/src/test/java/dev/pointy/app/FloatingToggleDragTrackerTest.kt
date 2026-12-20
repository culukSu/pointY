package dev.pointy.app

import android.view.MotionEvent
import org.junit.Assert.assertEquals
import org.junit.Test

class FloatingToggleDragTrackerTest {
    private val tracker = FloatingToggleDragTracker(touchSlop = 10f)

    @Test
    fun shortPressClicks() {
        tracker.onEvent(MotionEvent.ACTION_DOWN, 100f, 100f)

        assertEquals(
            FloatingToggleDragType.NONE,
            tracker.onEvent(MotionEvent.ACTION_MOVE, 105f, 100f).type
        )
        assertEquals(
            FloatingToggleDragType.CLICK,
            tracker.onEvent(MotionEvent.ACTION_UP, 105f, 100f).type
        )
    }

    @Test
    fun dragStartsAfterTouchSlopAndReleaseDoesNotClick() {
        tracker.onEvent(MotionEvent.ACTION_DOWN, 100f, 100f)

        val start = tracker.onEvent(MotionEvent.ACTION_MOVE, 115f, 100f)
        assertEquals(FloatingToggleDragType.DRAG_START, start.type)
        assertEquals(15f, start.deltaX, 0f)
        assertEquals(0f, start.deltaY, 0f)
        assertEquals(
            FloatingToggleDragType.DRAG,
            tracker.onEvent(MotionEvent.ACTION_MOVE, 120f, 130f).type
        )
        assertEquals(
            FloatingToggleDragType.DRAG_END,
            tracker.onEvent(MotionEvent.ACTION_UP, 120f, 130f).type
        )
    }

    @Test
    fun cancelEndsDragAndIgnoresLaterUp() {
        tracker.onEvent(MotionEvent.ACTION_DOWN, 100f, 100f)
        tracker.onEvent(MotionEvent.ACTION_MOVE, 120f, 100f)

        assertEquals(
            FloatingToggleDragType.DRAG_END,
            tracker.onEvent(MotionEvent.ACTION_CANCEL, 120f, 100f).type
        )
        assertEquals(
            FloatingToggleDragType.NONE,
            tracker.onEvent(MotionEvent.ACTION_UP, 120f, 100f).type
        )
    }

    @Test
    fun eventsWithoutDownAreIgnored() {
        assertEquals(
            FloatingToggleDragType.NONE,
            tracker.onEvent(MotionEvent.ACTION_MOVE, 120f, 100f).type
        )
        assertEquals(
            FloatingToggleDragType.NONE,
            tracker.onEvent(MotionEvent.ACTION_UP, 120f, 100f).type
        )
    }

    @Test
    fun coordinatesAreClampedToScreen() {
        assertEquals(0, coerceFloatingToggleCoordinate(-20f, 500))
        assertEquals(500, coerceFloatingToggleCoordinate(550f, 500))
        assertEquals(0, coerceFloatingToggleCoordinate(20f, -1))
        assertEquals(125, coerceFloatingToggleCoordinate(125f, 500))
    }
}
