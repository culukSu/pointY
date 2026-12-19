package dev.pointy.app

import android.view.MotionEvent
import org.junit.Assert.assertEquals
import org.junit.Test

class FloatingTogglePressTrackerTest {
    private val tracker = FloatingTogglePressTracker()

    @Test
    fun completedPressInsideBoundsClicks() {
        assertEquals(
            FloatingToggleTouchResult.CONSUMED,
            tracker.onEvent(MotionEvent.ACTION_DOWN, 10f, 10f, 0f, 0f, 52f, 52f)
        )
        assertEquals(
            FloatingToggleTouchResult.CLICK,
            tracker.onEvent(MotionEvent.ACTION_UP, 10f, 10f, 0f, 0f, 52f, 52f)
        )
    }

    @Test
    fun pressOutsideBoundsIsIgnored() {
        assertEquals(
            FloatingToggleTouchResult.IGNORED,
            tracker.onEvent(MotionEvent.ACTION_DOWN, 60f, 10f, 0f, 0f, 52f, 52f)
        )
        assertEquals(
            FloatingToggleTouchResult.IGNORED,
            tracker.onEvent(MotionEvent.ACTION_UP, 60f, 10f, 0f, 0f, 52f, 52f)
        )
    }

    @Test
    fun releaseOutsideBoundsDoesNotClick() {
        tracker.onEvent(MotionEvent.ACTION_DOWN, 10f, 10f, 0f, 0f, 52f, 52f)

        assertEquals(
            FloatingToggleTouchResult.CONSUMED,
            tracker.onEvent(MotionEvent.ACTION_UP, 60f, 10f, 0f, 0f, 52f, 52f)
        )
    }

    @Test
    fun cancelResetsCompletedPress() {
        tracker.onEvent(MotionEvent.ACTION_DOWN, 10f, 10f, 0f, 0f, 52f, 52f)

        assertEquals(
            FloatingToggleTouchResult.CONSUMED,
            tracker.onEvent(MotionEvent.ACTION_CANCEL, 10f, 10f, 0f, 0f, 52f, 52f)
        )
        assertEquals(
            FloatingToggleTouchResult.IGNORED,
            tracker.onEvent(MotionEvent.ACTION_UP, 10f, 10f, 0f, 0f, 52f, 52f)
        )
    }

    @Test
    fun rightAndBottomBoundsAreExclusive() {
        assertEquals(
            FloatingToggleTouchResult.IGNORED,
            tracker.onEvent(MotionEvent.ACTION_DOWN, 52f, 52f, 0f, 0f, 52f, 52f)
        )
    }
}
