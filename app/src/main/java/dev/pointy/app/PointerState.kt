package dev.pointy.app

data class PointerPoint(val x: Float, val y: Float, val timestamp: Long)

class PointerState(
    private val maxTrailPoints: Int = 48,
    private var trailDurationMillis: Long = 1_000L
) {
    init {
        require(maxTrailPoints > 0)
        require(trailDurationMillis > 0)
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

    fun moveTo(x: Float, y: Float, pressure: Float, timestamp: Long) {
        if (!isVisible) {
            trailPoints.clear()
        }
        this.x = x
        this.y = y
        this.pressure = pressure.coerceIn(0f, 1f)
        isVisible = true
        trailPoints.add(PointerPoint(x, y, timestamp))
        pruneTrail(timestamp)
        while (trailPoints.size > maxTrailPoints) {
            trailPoints.removeAt(0)
        }
    }

    fun trail(now: Long): List<PointerPoint> {
        pruneTrail(now)
        return trailPoints
    }

    fun trailAlpha(point: PointerPoint, now: Long): Float {
        val age = (now - point.timestamp).coerceIn(0L, trailDurationMillis)
        return 1f - age.toFloat() / trailDurationMillis.toFloat()
    }

    fun setTrailDuration(durationMillis: Long) {
        require(durationMillis > 0)
        trailDurationMillis = durationMillis
    }

    fun getTrailDurationMillis(): Long = trailDurationMillis

    fun setPressed(pressed: Boolean) {
        isPressed = pressed
    }

    fun hide() {
        isVisible = false
        isPressed = false
        pressure = 0f
        trailPoints.clear()
    }

    private fun pruneTrail(now: Long) {
        while (
            trailPoints.isNotEmpty() &&
            now - trailPoints.first().timestamp >= trailDurationMillis
        ) {
            trailPoints.removeAt(0)
        }
    }
}
