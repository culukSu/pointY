package dev.pointy.app

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.SharedPreferences
import android.content.res.Configuration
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
    private var floatingView: FloatingToggleView? = null
    private var floatingParams: WindowManager.LayoutParams? = null
    private var floatingDragStartX = 0
    private var floatingDragStartY = 0
    private var eventCount = 0L
    private var lastStatusUpdate = 0L
    private var selectedSources = 0
    private var pointerRequested = false
    private var filterEnabled = false
    private var allowedPackages = emptySet<String>()
    private var foregroundPackage: String? = null
    private var lastExternalPackage: String? = null
    private val floatingPressTracker = FloatingTogglePressTracker()
    private val floatingLocation = IntArray(2)

    private val preferencesListener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
        if (floatingView != null) {
            refreshPreferences()
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        ExperimentalPointerSession.attach(this)
        PointerSettingsStore.registerListener(this, preferencesListener)
        filterEnabled = PointerSettingsStore.isAppFilterEnabled(this)
        allowedPackages = PointerSettingsStore.allowedPackages(this)
        configureSources(0)
        ExperimentalPointerSession.update { status ->
            status.copy(
                serviceConnected = true,
                running = false,
                overlayVisible = false,
                floatingVisible = false,
                pointerRequested = false,
                foregroundPackage = null,
                lastExternalPackage = null,
                filterEnabled = filterEnabled,
                allowedPackages = allowedPackages,
                message = getString(R.string.experimental_service_connected)
            )
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (floatingView == null ||
            event == null ||
            event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
        ) {
            return
        }
        val packageName = event.packageName?.toString() ?: return
        if (packageName.isBlank()) {
            return
        }
        foregroundPackage = packageName
        if (packageName != this.packageName) {
            lastExternalPackage = packageName
        }
        updateMode()
    }

    override fun onInterrupt() {
        stopExperimental()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        val view = floatingView ?: return
        val params = floatingParams ?: return
        if ((params.gravity and Gravity.RELATIVE_HORIZONTAL_GRAVITY_MASK) != Gravity.START) {
            return
        }
        view.post {
            if (!view.isAttachedToWindow || floatingParams !== params) {
                return@post
            }
            params.x = coerceFloatingToggleCoordinate(
                params.x.toFloat(),
                resources.displayMetrics.widthPixels - view.width
            )
            params.y = coerceFloatingToggleCoordinate(
                params.y.toFloat(),
                resources.displayMetrics.heightPixels - view.height
            )
            windowManager.updateViewLayout(view, params)
        }
    }

    override fun onMotionEvent(event: MotionEvent) {
        val running = ExperimentalPointerSession.status.running
        if (running && handleFloatingToggleMotion(event)) {
            return
        }
        if (!running) {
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

    private fun handleFloatingToggleMotion(event: MotionEvent): Boolean {
        val view = floatingView ?: return false
        view.getLocationOnScreen(floatingLocation)
        val left = floatingLocation[0].toFloat()
        val top = floatingLocation[1].toFloat()
        val result = floatingPressTracker.onEvent(
            event.actionMasked,
            event.x,
            event.y,
            left,
            top,
            left + view.width,
            top + view.height
        )
        return when (result) {
            FloatingToggleTouchResult.IGNORED -> false
            FloatingToggleTouchResult.CONSUMED -> true
            FloatingToggleTouchResult.CLICK -> {
                view.performClick()
                true
            }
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
        selectedSources = sources
        filterEnabled = PointerSettingsStore.isAppFilterEnabled(this)
        allowedPackages = PointerSettingsStore.allowedPackages(this)
        pointerRequested = false
        showFloatingToggle()
        if (floatingView != null) {
            updateMode()
        }
    }

    internal fun stopExperimental() {
        eventCount = 0L
        lastStatusUpdate = 0L
        pointerRequested = false
        selectedSources = 0
        hideOverlay()
        hideFloatingToggle()
        configureSources(0)
        ExperimentalPointerSession.update { status ->
            status.copy(
                running = false,
                overlayVisible = false,
                floatingVisible = false,
                pointerRequested = false,
                filterEnabled = filterEnabled,
                allowedPackages = allowedPackages,
                message = getString(R.string.experimental_stopped)
            )
        }
    }

    override fun onDestroy() {
        PointerSettingsStore.unregisterListener(this, preferencesListener)
        hideOverlay()
        hideFloatingToggle()
        ExperimentalPointerSession.detach(this)
        ExperimentalPointerSession.update { status ->
            status.copy(
                serviceConnected = false,
                running = false,
                overlayVisible = false,
                floatingVisible = false,
                pointerRequested = false,
                message = null
            )
        }
        super.onDestroy()
    }

    private fun refreshPreferences() {
        val updatedFilterEnabled = PointerSettingsStore.isAppFilterEnabled(this)
        val updatedAllowedPackages = PointerSettingsStore.allowedPackages(this)
        if (updatedFilterEnabled == filterEnabled && updatedAllowedPackages == allowedPackages) {
            return
        }
        filterEnabled = updatedFilterEnabled
        allowedPackages = updatedAllowedPackages
        updateMode()
    }

    private fun updateMode() {
        if (floatingView == null) {
            return
        }
        if (!Settings.canDrawOverlays(this)) {
            stopExperimental()
            return
        }
        val packageAllowed = AppFilterPolicy.isPackageAllowed(
            filterEnabled,
            allowedPackages,
            foregroundPackage
        )
        val shouldRun = pointerRequested && packageAllowed
        if (!shouldRun) {
            floatingPressTracker.reset()
        }
        if (shouldRun) {
            showOverlay()
        } else {
            hideOverlay()
        }
        if (shouldRun && overlayView == null) {
            updateFloatingToggle(packageAllowed)
            return
        }
        configureSources(if (shouldRun) selectedSources else 0)
        updateFloatingToggle(packageAllowed)
        val filtered = pointerRequested && filterEnabled && !packageAllowed
        ExperimentalPointerSession.update { status ->
            status.copy(
                running = shouldRun,
                overlayVisible = overlayView != null,
                floatingVisible = true,
                pointerRequested = pointerRequested,
                foregroundPackage = foregroundPackage,
                lastExternalPackage = lastExternalPackage,
                filterEnabled = filterEnabled,
                allowedPackages = allowedPackages,
                message = when {
                    shouldRun -> getString(R.string.experimental_running)
                    filtered -> getString(R.string.experimental_filter_blocked)
                    else -> getString(R.string.experimental_normal_mode)
                }
            )
        }
    }

    private fun configureSources(sources: Int) {
        val info = AccessibilityServiceInfo()
        info.eventTypes = if (floatingView != null) {
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
        } else {
            0
        }
        info.motionEventSources = sources
        setServiceInfo(info)
    }

    private fun showFloatingToggle() {
        if (floatingView != null) {
            return
        }
        val view = FloatingToggleView(this).apply {
            onToggle = { requested ->
                pointerRequested = requested
                updateMode()
            }
            onDragStart = ::beginFloatingDrag
            onDrag = ::dragFloatingToggle
        }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )
        params.gravity = Gravity.TOP or Gravity.END
        params.x = dp(16)
        params.y = dp(16)
        params.layoutInDisplayCutoutMode =
            WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        try {
            windowManager.addView(view, params)
        } catch (error: RuntimeException) {
            configureSources(0)
            ExperimentalPointerSession.update { status ->
                status.copy(
                    running = false,
                    floatingVisible = false,
                    message = getString(
                        R.string.experimental_overlay_error_detail,
                        error.javaClass.simpleName
                    )
                )
            }
            return
        }
        floatingView = view
        floatingParams = params
    }

    private fun beginFloatingDrag() {
        val view = floatingView ?: return
        val params = floatingParams ?: return
        view.getLocationOnScreen(floatingLocation)
        floatingDragStartX = floatingLocation[0]
        floatingDragStartY = floatingLocation[1]
        params.gravity = Gravity.TOP or Gravity.START
        params.x = floatingDragStartX
        params.y = floatingDragStartY
    }

    private fun dragFloatingToggle(deltaX: Float, deltaY: Float) {
        val view = floatingView ?: return
        val params = floatingParams ?: return
        val maximumX = resources.displayMetrics.widthPixels - view.width
        val maximumY = resources.displayMetrics.heightPixels - view.height
        params.x = coerceFloatingToggleCoordinate(floatingDragStartX + deltaX, maximumX)
        params.y = coerceFloatingToggleCoordinate(floatingDragStartY + deltaY, maximumY)
        windowManager.updateViewLayout(view, params)
    }

    private fun hideFloatingToggle() {
        floatingPressTracker.reset()
        floatingParams = null
        val view = floatingView ?: return
        if (view.isAttachedToWindow) {
            windowManager.removeView(view)
        }
        floatingView = null
    }

    private fun updateFloatingToggle(packageAllowed: Boolean) {
        val active = pointerRequested && packageAllowed && overlayView != null
        floatingView?.setState(
            pointerActive = active,
            pointerRequested = pointerRequested,
            filtered = pointerRequested && filterEnabled && !packageAllowed
        )
    }

    private fun showOverlay() {
        if (overlayView != null) {
            return
        }
        val view = PointerInputView(this).apply {
            inputEnabled = false
        }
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

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
