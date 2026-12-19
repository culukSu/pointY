package dev.pointy.app

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.graphics.PixelFormat
import android.os.Build
import android.os.SystemClock
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import androidx.annotation.RequiresApi

@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
class PointerAccessibilityService : AccessibilityService() {
    private val windowManager by lazy { getSystemService(WindowManager::class.java) }
    private var overlayView: PointerInputView? = null
    private var eventCount = 0L
    private var lastStatusUpdate = 0L

    override fun onServiceConnected() {
        super.onServiceConnected()
        ExperimentalPointerSession.attach(this)
        configureSources(0)
        ExperimentalPointerSession.update { status ->
            status.copy(
                serviceConnected = true,
                running = false,
                overlayVisible = false,
                message = getString(R.string.experimental_service_connected)
            )
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    override fun onInterrupt() {
        stopExperimental()
    }

    override fun onMotionEvent(event: MotionEvent) {
        if (!ExperimentalPointerSession.status.running) {
            return
        }
        eventCount += 1L
        overlayView?.handleExternalMotionEvent(event)
        val now = SystemClock.uptimeMillis()
        if (now - lastStatusUpdate < 50L) {
            return
        }
        lastStatusUpdate = now
        ExperimentalPointerSession.update { status ->
            status.copy(
                event = ExperimentalPointerEvent(
                    source = event.source,
                    action = event.actionMasked,
                    x = event.x,
                    y = event.y,
                    pressure = event.pressure,
                    count = eventCount
                )
            )
        }
    }

    internal fun startExperimental(mouseEnabled: Boolean, stylusEnabled: Boolean) {
        stopExperimental()
        val sources = ExperimentalInputSources.mask(mouseEnabled, stylusEnabled)
        if (sources == 0) {
            updateMessage(getString(R.string.experimental_select_source))
            return
        }
        if (!Settings.canDrawOverlays(this)) {
            updateMessage(getString(R.string.experimental_overlay_permission_required))
            return
        }
        configureSources(sources)
        showOverlay()
        if (overlayView != null) {
            ExperimentalPointerSession.update { status ->
                status.copy(
                    running = true,
                    message = getString(R.string.experimental_running)
                )
            }
        }
    }

    internal fun stopExperimental() {
        eventCount = 0L
        lastStatusUpdate = 0L
        configureSources(0)
        hideOverlay()
        ExperimentalPointerSession.update { status ->
            status.copy(
                running = false,
                overlayVisible = false,
                message = getString(R.string.experimental_stopped)
            )
        }
    }

    override fun onDestroy() {
        hideOverlay()
        ExperimentalPointerSession.detach(this)
        ExperimentalPointerSession.update { status ->
            status.copy(
                serviceConnected = false,
                running = false,
                overlayVisible = false,
                message = null
            )
        }
        super.onDestroy()
    }

    private fun configureSources(sources: Int) {
        val info = AccessibilityServiceInfo()
        info.eventTypes = 0
        info.motionEventSources = sources
        setServiceInfo(info)
    }

    private fun showOverlay() {
        if (overlayView != null) {
            return
        }
        val view = PointerInputView(this).apply { inputEnabled = false }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )
        params.gravity = Gravity.TOP or Gravity.START
        params.layoutInDisplayCutoutMode =
            WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        try {
            windowManager.addView(view, params)
        } catch (error: RuntimeException) {
            configureSources(0)
            ExperimentalPointerSession.update { status ->
                status.copy(
                    running = false,
                    overlayVisible = false,
                    message = getString(
                        R.string.experimental_overlay_error_detail,
                        error.javaClass.simpleName
                    )
                )
            }
            return
        }
        overlayView = view
        ExperimentalPointerSession.update { status -> status.copy(overlayVisible = true) }
    }

    private fun hideOverlay() {
        val view = overlayView ?: return
        if (view.isAttachedToWindow) {
            windowManager.removeView(view)
        }
        overlayView = null
        ExperimentalPointerSession.update { status -> status.copy(overlayVisible = false) }
    }

    private fun updateMessage(message: String) {
        ExperimentalPointerSession.update { status -> status.copy(message = message) }
    }
}
