package dev.pointy.app

import android.view.InputDevice

object ExperimentalInputSources {
    val MOUSE_MASK = InputDevice.SOURCE_MOUSE or InputDevice.SOURCE_MOUSE_RELATIVE
    val STYLUS_MASK = InputDevice.SOURCE_STYLUS or InputDevice.SOURCE_BLUETOOTH_STYLUS

    fun mask(mouseEnabled: Boolean, stylusEnabled: Boolean): Int {
        var mask = 0
        if (mouseEnabled) {
            mask = mask or MOUSE_MASK
        }
        if (stylusEnabled) {
            mask = mask or STYLUS_MASK
        }
        return mask
    }
}
