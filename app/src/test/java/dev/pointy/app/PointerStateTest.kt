package dev.pointy.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PointerStateTest {
    @Test
    fun moveToUpdatesPositionPressureAndVisibility() {
        val state = PointerState()

        state.moveTo(10f, 20f, 0.4f, 100L)

        assertEquals(10f, state.x, 0f)
        assertEquals(20f, state.y, 0f)
        assertEquals(0.4f, state.pressure, 0f)
        assertTrue(state.isVisible)
        assertEquals(listOf(PointerPoint(10f, 20f, 100L)), state.trail(100L))
    }

    @Test
    fun trailKeepsNewestPointsWithinLimit() {
        val state = PointerState(maxTrailPoints = 3)

        repeat(5) { index ->
            state.moveTo(index.toFloat(), 0f, 0f, index * 10L)
        }

        assertEquals(listOf(2f, 3f, 4f), state.trail(40L).map { it.x })
    }

    @Test
    fun pressureIsCoercedToSupportedRange() {
        val state = PointerState()

        state.moveTo(0f, 0f, 2f, 0L)
        assertEquals(1f, state.pressure, 0f)

        state.moveTo(0f, 0f, -1f, 1L)
        assertEquals(0f, state.pressure, 0f)
    }

    @Test
    fun hideClearsVisibilityPressPressureAndTrail() {
        val state = PointerState()
        state.moveTo(10f, 20f, 0.5f, 100L)
        state.setPressed(true)

        state.hide()

        assertFalse(state.isVisible)
        assertFalse(state.isPressed)
        assertEquals(0f, state.pressure, 0f)
        assertTrue(state.trail(100L).isEmpty())
    }

    @Test
    fun moveAfterHideStartsANewTrail() {
        val state = PointerState()
        state.moveTo(1f, 1f, 0f, 100L)
        state.hide()

        state.moveTo(2f, 2f, 0f, 200L)

        assertEquals(listOf(PointerPoint(2f, 2f, 200L)), state.trail(200L))
    }

    @Test
    fun trailAlphaDecreasesAsPointAges() {
        val state = PointerState(trailDurationMillis = 1_000L)
        state.moveTo(0f, 0f, 0f, 100L)
        val point = state.trail(100L).single()

        assertEquals(1f, state.trailAlpha(point, 100L), 0f)
        assertEquals(0.5f, state.trailAlpha(point, 600L), 0.0001f)
        assertEquals(0f, state.trailAlpha(point, 1_100L), 0f)
    }

    @Test
    fun trailExpiresOldPoints() {
        val state = PointerState(trailDurationMillis = 1_000L)
        state.moveTo(0f, 0f, 0f, 0L)
        state.moveTo(10f, 0f, 0f, 500L)

        assertEquals(2, state.trail(999L).size)
        assertEquals(listOf(10f), state.trail(1_000L).map { it.x })
        assertTrue(state.trail(1_500L).isEmpty())
    }

    @Test
    fun trailDurationCanBeChanged() {
        val state = PointerState(trailDurationMillis = 1_000L)
        state.setTrailDuration(250L)
        state.moveTo(0f, 0f, 0f, 0L)
        val point = state.trail(0L).single()

        assertEquals(250L, state.getTrailDurationMillis())
        assertEquals(0.5f, state.trailAlpha(point, 125L), 0.0001f)
        assertTrue(state.trail(250L).isEmpty())
    }

    @Test(expected = IllegalArgumentException::class)
    fun trailDurationSetterMustBePositive() {
        PointerState().setTrailDuration(0L)
    }

    @Test(expected = IllegalArgumentException::class)
    fun maxTrailPointsMustBePositive() {
        PointerState(maxTrailPoints = 0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun trailDurationMustBePositive() {
        PointerState(trailDurationMillis = 0L)
    }
}
