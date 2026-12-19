package dev.pointy.app

data class PointerPoint(val x: Float, val y: Float)

class PointerState(private val maxTrailPoints: Int = 20) {
    init {
        require(maxTrailPoints > 0)
    }

    var x: Float = 0f
        private set
    var y: Float = 0f
        private set
    var pressure: Float = 0f
        private set
    var isVisible: Boolean = false
        private set
    var isPressed: Boolean = false
        private set

    private val trailPoints = mutableListOf<PointerPoint>()
    val trail: List<PointerPoint>
        get() = trailPoints

    fun moveTo(x: Float, y: Float, pressure: Float) {
        if (!isVisible) {
            trailPoints.clear()
        }
        this.x = x
        this.y = y
        this.pressure = pressure.coerceIn(0f, 1f)
        isVisible = true
        trailPoints.add(PointerPoint(x, y))
        while (trailPoints.size > maxTrailPoints) {
            trailPoints.removeAt(0)
        }
    }

    fun setPressed(pressed: Boolean) {
        isPressed = pressed
    }

    fun hide() {
        isVisible = false
        isPressed = false
        pressure = 0f
        trailPoints.clear()
    }
}
