package dev.pointy.app

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.View

internal class FloatingToggleView(context: Context) : View(context) {
    var onToggle: ((Boolean) -> Unit)? = null

    private var pointerActive = false
    private var pointerRequested = false
    private var filtered = false
    private val density = resources.displayMetrics.density
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 15f * density
        textAlign = Paint.Align.CENTER
    }

    init {
        isClickable = true
        isFocusable = false
        setBackgroundResource(R.drawable.floating_toggle_background)
        setOnClickListener { onToggle?.invoke(!pointerRequested) }
        setState(pointerActive = false, pointerRequested = false, filtered = false)
    }

    fun setState(pointerActive: Boolean, pointerRequested: Boolean, filtered: Boolean) {
        this.pointerActive = pointerActive
        this.pointerRequested = pointerRequested
        this.filtered = filtered
        isSelected = pointerActive
        isActivated = filtered && !pointerActive
        val label = context.getString(
            when {
                pointerActive -> R.string.floating_pointer
                filtered -> R.string.floating_filtered
                else -> R.string.floating_normal
            }
        )
        contentDescription = "$label. ${context.getString(R.string.floating_toggle_description)}"
        invalidate()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val desiredWidth = (160 * density).toInt()
        val desiredHeight = (52 * density).toInt()
        setMeasuredDimension(
            resolveSize(desiredWidth, widthMeasureSpec),
            resolveSize(desiredHeight, heightMeasureSpec)
        )
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val label = context.getString(
            when {
                pointerActive -> R.string.floating_pointer
                filtered -> R.string.floating_filtered
                else -> R.string.floating_normal
            }
        )
        textPaint.color = if (pointerActive) Color.rgb(124, 199, 255) else Color.WHITE
        val baseline = height / 2f - (textPaint.ascent() + textPaint.descent()) / 2f
        canvas.drawText(label, width / 2f, baseline, textPaint)
    }
}
