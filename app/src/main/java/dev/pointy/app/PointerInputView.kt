package dev.pointy.app

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.PointerIcon
import android.view.View

class PointerInputView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {
    private val state = PointerState()
    private val density = resources.displayMetrics.density
    private val pointerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
    }
    private val centerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val trailPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val pressurePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 14f * density
    }

    var pointerColor: Int = Color.rgb(124, 199, 255)
        set(value) {
            field = value
            invalidate()
        }
    var pointerRadiusDp: Float = 24f
        set(value) {
            field = value.coerceIn(12f, 48f)
            invalidate()
        }
    var trailEnabled: Boolean = true
        set(value) {
            field = value
            invalidate()
        }

    init {
        isFocusable = true
        isFocusableInTouchMode = true
        isClickable = true
        setBackgroundColor(Color.rgb(16, 20, 24))
        contentDescription = context.getString(R.string.pointer_area_description)
        pointerIcon = PointerIcon.getSystemIcon(context, PointerIcon.TYPE_NULL)
    }

    override fun onGenericMotionEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_HOVER_ENTER -> {
                requestFocus()
                updatePointer(event)
                return true
            }
            MotionEvent.ACTION_HOVER_MOVE -> {
                updatePointer(event)
                return true
            }
            MotionEvent.ACTION_HOVER_EXIT -> {
                state.hide()
                invalidate()
                return true
            }
            MotionEvent.ACTION_BUTTON_PRESS -> {
                state.setPressed(true)
                invalidate()
                return true
            }
            MotionEvent.ACTION_BUTTON_RELEASE -> {
                state.setPressed(false)
                invalidate()
                return true
            }
        }
        return super.onGenericMotionEvent(event)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                requestFocus()
                updatePointer(event)
                state.setPressed(true)
                invalidate()
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                updatePointer(event)
                return true
            }
            MotionEvent.ACTION_UP -> {
                updatePointer(event)
                state.setPressed(false)
                invalidate()
                performClick()
                return true
            }
            MotionEvent.ACTION_CANCEL -> {
                state.hide()
                invalidate()
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (!state.isVisible) {
            return
        }
        if (trailEnabled) {
            drawTrail(canvas)
        }
        pointerPaint.color = pointerColor
        pointerPaint.strokeWidth = (if (state.isPressed) 6f else 3f) * density
        centerPaint.color = pointerColor
        val radius = pointerRadiusDp * density * (1f + state.pressure * 0.35f)
        canvas.drawCircle(state.x, state.y, radius, pointerPaint)
        canvas.drawCircle(
            state.x,
            state.y,
            (if (state.isPressed) 6f else 3.5f) * density,
            centerPaint
        )
        if (state.pressure > 0f) {
            canvas.drawText(
                context.getString(R.string.pressure_format, state.pressure),
                16f * density,
                32f * density,
                pressurePaint
            )
        }
    }

    private fun updatePointer(event: MotionEvent) {
        for (index in 0 until event.historySize) {
            state.moveTo(
                event.getHistoricalX(index),
                event.getHistoricalY(index),
                event.getHistoricalPressure(index)
            )
        }
        state.moveTo(event.x, event.y, event.pressure)
        invalidate()
    }

    private fun drawTrail(canvas: Canvas) {
        val points = state.trail
        trailPaint.color = pointerColor
        for (index in 0 until points.size - 1) {
            trailPaint.alpha = ((index + 1) * 120 / points.size).coerceIn(0, 120)
            val point = points[index]
            canvas.drawCircle(
                point.x,
                point.y,
                (2f + 4f * index / points.size) * density,
                trailPaint
            )
        }
        trailPaint.alpha = 255
    }
}
