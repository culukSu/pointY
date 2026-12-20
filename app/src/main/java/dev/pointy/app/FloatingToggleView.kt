package dev.pointy.app

import android.content.Context
import android.graphics.Canvas
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import androidx.core.content.ContextCompat

internal class FloatingToggleView(context: Context) : View(context) {
    var onToggle: ((Boolean) -> Unit)? = null
    var onDragStart: (() -> Unit)? = null
    var onDrag: ((Float, Float) -> Unit)? = null

    private var pointerActive = false
    private var pointerRequested = false
    private val density = resources.displayMetrics.density
    private val dragTracker = FloatingToggleDragTracker(
        ViewConfiguration.get(context).scaledTouchSlop.toFloat()
    )
    private val handIcon = ContextCompat.getDrawable(context, R.drawable.ic_pointer_hand)
    private val laserIcon = ContextCompat.getDrawable(context, R.drawable.ic_pointer_laser)

    init {
        isClickable = true
        isFocusable = false
        setBackgroundResource(R.drawable.floating_toggle_background)
        setOnClickListener { onToggle?.invoke(!pointerRequested) }
        setState(pointerActive = false, pointerRequested = false, filtered = false)
    }

    override fun performClick(): Boolean = super.performClick()

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val result = dragTracker.onEvent(event.actionMasked, event.rawX, event.rawY)
        when (result.type) {
            FloatingToggleDragType.DRAG_START -> {
                onDragStart?.invoke()
                onDrag?.invoke(result.deltaX, result.deltaY)
            }
            FloatingToggleDragType.DRAG -> onDrag?.invoke(result.deltaX, result.deltaY)
            FloatingToggleDragType.CLICK -> performClick()
            FloatingToggleDragType.NONE,
            FloatingToggleDragType.DRAG_END -> Unit
        }
        return true
    }

    fun setState(pointerActive: Boolean, pointerRequested: Boolean, filtered: Boolean) {
        this.pointerActive = pointerActive
        this.pointerRequested = pointerRequested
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
        val desiredSize = (52 * density).toInt()
        setMeasuredDimension(
            resolveSize(desiredSize, widthMeasureSpec),
            resolveSize(desiredSize, heightMeasureSpec)
        )
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val icon = (if (pointerActive) laserIcon else handIcon) ?: return
        val iconSize = (28 * density).toInt()
        val left = (width - iconSize) / 2
        val top = (height - iconSize) / 2
        icon.setBounds(left, top, left + iconSize, top + iconSize)
        icon.draw(canvas)
    }
}
