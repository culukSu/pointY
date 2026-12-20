package dev.pointy.app

import android.view.InputDevice
import org.junit.Assert.assertEquals
import org.junit.Test

class ExperimentalInputSourcesTest {
    @Test
    fun maskIsZeroWhenNoSourcesAreSelected() {
        assertEquals(0, ExperimentalInputSources.mask(mouseEnabled = false, stylusEnabled = false))
    }

    @Test
    fun mouseMaskIncludesAbsoluteAndRelativeSources() {
        val mask = ExperimentalInputSources.mask(mouseEnabled = true, stylusEnabled = false)

        assertEquals(ExperimentalInputSources.MOUSE_MASK, mask)
        assertEquals(InputDevice.SOURCE_MOUSE, mask and InputDevice.SOURCE_MOUSE)
        assertEquals(
            InputDevice.SOURCE_MOUSE_RELATIVE,
            mask and InputDevice.SOURCE_MOUSE_RELATIVE
        )
    }

    @Test
    fun stylusMaskIncludesNormalAndBluetoothSources() {
        val mask = ExperimentalInputSources.mask(mouseEnabled = false, stylusEnabled = true)

        assertEquals(ExperimentalInputSources.STYLUS_MASK, mask)
        assertEquals(InputDevice.SOURCE_STYLUS, mask and InputDevice.SOURCE_STYLUS)
        assertEquals(
            InputDevice.SOURCE_BLUETOOTH_STYLUS,
            mask and InputDevice.SOURCE_BLUETOOTH_STYLUS
        )
    }

    @Test
    fun combinedMaskContainsBothSourceFamilies() {
        val mask = ExperimentalInputSources.mask(mouseEnabled = true, stylusEnabled = true)

        assertEquals(
            ExperimentalInputSources.MOUSE_MASK or ExperimentalInputSources.STYLUS_MASK,
            mask
        )
    }
}
