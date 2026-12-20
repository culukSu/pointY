package dev.pointy.app

import android.view.MotionEvent
import kotlin.math.roundToInt

internal enum class FloatingToggleDragType {
    NONE,
    DRAG_START,
    DRAG,
    DRAG_END,
    CLICK
}

internal data class FloatingToggleDragResult(
    val type: FloatingToggleDragType,
    val deltaX: Float = 0f,
    val deltaY: Float = 0f
)

internal class FloatingToggleDragTracker(private val touchSlop: Float) {
    private var tracking = false
    private var dragging = false
    private var downX = 0f
    private var downY = 0f

    init {
        require(touchSlop >= 0f)
    }

    fun onEvent(action: Int, rawX: Float, rawY: Float): FloatingToggleDragResult {
        if (action == MotionEvent.ACTION_DOWN) {
            tracking = true
            dragging = false
            downX = rawX
            downY = rawY
            return FloatingToggleDragResult(FloatingToggleDragType.NONE)
        }
        if (!tracking) {
            return FloatingToggleDragResult(FloatingToggleDragType.NONE)
        }
        return when (action) {
            MotionEvent.ACTION_MOVE -> moveEvent(rawX, rawY)
            MotionEvent.ACTION_UP -> {
                val type = if (dragging) {
                    FloatingToggleDragType.DRAG_END
                } else {
                    FloatingToggleDragType.CLICK
                }
                reset()
                FloatingToggleDragResult(type)
            }
            MotionEvent.ACTION_CANCEL -> {
                val type = if (dragging) {
                    FloatingToggleDragType.DRAG_END
                } else {
                    FloatingToggleDragType.NONE
                }
                reset()
                FloatingToggleDragResult(type)
            }
            else -> FloatingToggleDragResult(FloatingToggleDragType.NONE)
        }
    }

    private fun moveEvent(rawX: Float, rawY: Float): FloatingToggleDragResult {
        val deltaX = rawX - downX
        val deltaY = rawY - downY
        if (!dragging && deltaX * deltaX + deltaY * deltaY > touchSlop * touchSlop) {
            dragging = true
            return FloatingToggleDragResult(FloatingToggleDragType.DRAG_START, deltaX, deltaY)
        }
        return if (dragging) {
            FloatingToggleDragResult(FloatingToggleDragType.DRAG, deltaX, deltaY)
        } else {
            FloatingToggleDragResult(FloatingToggleDragType.NONE)
        }
    }

    private fun reset() {
        tracking = false
        dragging = false
    }
}

internal fun coerceFloatingToggleCoordinate(value: Float, maximum: Int): Int =
    value.roundToInt().coerceIn(0, maximum.coerceAtLeast(0))
