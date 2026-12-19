package dev.pointy.app

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.SystemClock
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
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val pressurePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 14f * density
    }
    private val preferencesListener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
        post {
            if (isAttachedToWindow) {
                applySettings()
            }
        }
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
    var trailDurationMillis: Long
        get() = state.getTrailDurationMillis()
        set(value) {
            state.setTrailDuration(value)
            invalidate()
        }
    var pressureRingEnabled: Boolean = true
        set(value) {
            field = value
            invalidate()
        }
    var inputEnabled: Boolean = true
        set(value) {
            field = value
            isFocusable = value
            isFocusableInTouchMode = value
            isClickable = value
            setBackgroundColor(if (value) Color.rgb(16, 20, 24) else Color.TRANSPARENT)
            pointerIcon = PointerIcon.getSystemIcon(
                context,
                if (value) PointerIcon.TYPE_NULL else PointerIcon.TYPE_ARROW
            )
        }

    init {
        isFocusable = true
        isFocusableInTouchMode = true
        isClickable = true
        setBackgroundColor(Color.rgb(16, 20, 24))
        contentDescription = context.getString(R.string.pointer_area_description)
        pointerIcon = PointerIcon.getSystemIcon(context, PointerIcon.TYPE_NULL)
        applySettings()
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        PointerSettingsStore.registerListener(context, preferencesListener)
        applySettings()
    }

    override fun onDetachedFromWindow() {
        PointerSettingsStore.unregisterListener(context, preferencesListener)
        super.onDetachedFromWindow()
    }

    override fun onGenericMotionEvent(event: MotionEvent): Boolean {
        if (!inputEnabled) {
            return false
        }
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
        if (!inputEnabled) {
            return false
        }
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

    fun handleExternalMotionEvent(event: MotionEvent) {
        when (event.actionMasked) {
            MotionEvent.ACTION_SCROLL -> return
            MotionEvent.ACTION_HOVER_EXIT, MotionEvent.ACTION_CANCEL -> state.hide()
            else -> {
                updatePointer(event)
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN, MotionEvent.ACTION_BUTTON_PRESS -> state.setPressed(true)
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_BUTTON_RELEASE -> state.setPressed(false)
                }
            }
        }
        invalidate()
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
        val now = SystemClock.uptimeMillis()
        val trailPoints = if (trailEnabled) state.trail(now) else emptyList()
        drawTrail(canvas, trailPoints, now)
        pointerPaint.color = pointerColor
        pointerPaint.strokeWidth = (if (state.isPressed) 6f else 3f) * density
        centerPaint.color = pointerColor
        val pressureScale = if (pressureRingEnabled) 1f + state.pressure * 0.35f else 1f
        val radius = pointerRadiusDp * density * pressureScale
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
        if (trailPoints.size > 1) {
            postInvalidateOnAnimation()
        }
    }

    private fun applySettings() {
        pointerColor = PointerSettingsStore.pointerColor(context).toInt()
        pointerRadiusDp = PointerSettingsStore.pointerRadiusDp(context)
        trailDurationMillis = PointerSettingsStore.trailDurationMillis(context)
        trailEnabled = PointerSettingsStore.isTrailEnabled(context)
        pressureRingEnabled = PointerSettingsStore.isPressureRingEnabled(context)
    }

    private fun updatePointer(event: MotionEvent) {
        for (index in 0 until event.historySize) {
            state.moveTo(
                event.getHistoricalX(index),
                event.getHistoricalY(index),
                event.getHistoricalPressure(index),
                event.getHistoricalEventTime(index)
            )
        }
        state.moveTo(event.x, event.y, event.pressure, event.eventTime)
        invalidate()
    }

    private fun drawTrail(canvas: Canvas, points: List<PointerPoint>, now: Long) {
        if (points.size < 2) {
            return
        }
        trailPaint.color = pointerColor
        for (index in 1 until points.size) {
            val previous = points[index - 1]
            val current = points[index]
            val alpha = state.trailAlpha(previous, now)
            trailPaint.alpha = (alpha * 200f).toInt().coerceIn(0, 200)
            trailPaint.strokeWidth = (1f + 5f * alpha) * density
            canvas.drawLine(previous.x, previous.y, current.x, current.y, trailPaint)
        }
        trailPaint.alpha = 255
    }
}
