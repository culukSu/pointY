package dev.pointy.app

import android.os.Build

data class ExperimentalPointerEvent(
    val source: Int,
    val action: Int,
    val x: Float,
    val y: Float,
    val pressure: Float,
    val count: Long
)

data class ExperimentalPointerStatus(
    val serviceConnected: Boolean = false,
    val running: Boolean = false,
    val overlayVisible: Boolean = false,
    val floatingVisible: Boolean = false,
    val pointerRequested: Boolean = false,
    val foregroundPackage: String? = null,
    val lastExternalPackage: String? = null,
    val filterEnabled: Boolean = false,
    val allowedPackages: Set<String> = emptySet(),
    val event: ExperimentalPointerEvent? = null,
    val message: String? = null
)

object ExperimentalPointerSession {
    @Volatile
    var status: ExperimentalPointerStatus = ExperimentalPointerStatus()
        private set

    private var service: PointerAccessibilityService? = null
    private val listeners = mutableListOf<(ExperimentalPointerStatus) -> Unit>()

    internal fun attach(service: PointerAccessibilityService) {
        this.service = service
    }

    internal fun detach(service: PointerAccessibilityService) {
        if (this.service === service) {
            this.service = null
        }
    }

    fun start(mouseEnabled: Boolean, stylusEnabled: Boolean): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            return false
        }
        val target = service ?: return false
        target.startExperimental(mouseEnabled, stylusEnabled)
        return true
    }

    fun stop() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            service?.stopExperimental()
        }
    }

    internal fun update(transform: (ExperimentalPointerStatus) -> ExperimentalPointerStatus) {
        status = transform(status)
        listeners.toList().forEach { listener -> listener(status) }
    }

    fun listen(listener: (ExperimentalPointerStatus) -> Unit): () -> Unit {
        listeners.add(listener)
        listener(status)
        return {
            listeners.remove(listener)
            Unit
        }
    }
}
