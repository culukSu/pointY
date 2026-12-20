package dev.pointy.app

import android.view.MotionEvent

internal enum class FloatingToggleTouchResult {
    IGNORED,
    CONSUMED,
    CLICK
}

internal class FloatingTogglePressTracker {
    private var pressed = false

    fun onEvent(
        action: Int,
        x: Float,
        y: Float,
        left: Float,
        top: Float,
        right: Float,
        bottom: Float
    ): FloatingToggleTouchResult {
        val inside = x >= left && x < right && y >= top && y < bottom
        return when (action) {
            MotionEvent.ACTION_DOWN -> {
                pressed = inside
                if (pressed) FloatingToggleTouchResult.CONSUMED else FloatingToggleTouchResult.IGNORED
            }
            MotionEvent.ACTION_UP -> {
                val wasPressed = pressed
                pressed = false
                when {
                    wasPressed && inside -> FloatingToggleTouchResult.CLICK
                    wasPressed -> FloatingToggleTouchResult.CONSUMED
                    else -> FloatingToggleTouchResult.IGNORED
                }
            }
            MotionEvent.ACTION_CANCEL -> {
                val wasPressed = pressed
                pressed = false
                if (wasPressed) {
                    FloatingToggleTouchResult.CONSUMED
                } else {
                    FloatingToggleTouchResult.IGNORED
                }
            }
            else -> {
                if (pressed) FloatingToggleTouchResult.CONSUMED else FloatingToggleTouchResult.IGNORED
            }
        }
    }

    fun reset() {
        pressed = false
    }
}
