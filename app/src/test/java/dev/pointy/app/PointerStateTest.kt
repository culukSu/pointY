package dev.pointy.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PointerStateTest {
    @Test
    fun moveToUpdatesPositionPressureAndVisibility() {
        val state = PointerState()

        state.moveTo(10f, 20f, 0.4f)

        assertEquals(10f, state.x, 0f)
        assertEquals(20f, state.y, 0f)
        assertEquals(0.4f, state.pressure, 0f)
        assertTrue(state.isVisible)
        assertEquals(listOf(PointerPoint(10f, 20f)), state.trail)
    }

    @Test
    fun trailKeepsNewestPointsWithinLimit() {
        val state = PointerState(maxTrailPoints = 3)

        repeat(5) { index ->
            state.moveTo(index.toFloat(), 0f, 0f)
        }

        assertEquals(listOf(2f, 3f, 4f), state.trail.map { it.x })
    }

    @Test
    fun pressureIsCoercedToSupportedRange() {
        val state = PointerState()

        state.moveTo(0f, 0f, 2f)
        assertEquals(1f, state.pressure, 0f)

        state.moveTo(0f, 0f, -1f)
        assertEquals(0f, state.pressure, 0f)
    }

    @Test
    fun hideClearsVisibilityPressPressureAndTrail() {
        val state = PointerState()
        state.moveTo(10f, 20f, 0.5f)
        state.setPressed(true)

        state.hide()

        assertFalse(state.isVisible)
        assertFalse(state.isPressed)
        assertEquals(0f, state.pressure, 0f)
        assertTrue(state.trail.isEmpty())
    }

    @Test
    fun moveAfterHideStartsANewTrail() {
        val state = PointerState()
        state.moveTo(1f, 1f, 0f)
        state.hide()

        state.moveTo(2f, 2f, 0f)

        assertEquals(listOf(PointerPoint(2f, 2f)), state.trail)
    }

    @Test(expected = IllegalArgumentException::class)
    fun maxTrailPointsMustBePositive() {
        PointerState(maxTrailPoints = 0)
    }
}
