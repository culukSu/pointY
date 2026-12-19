package dev.pointy.app

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppFilterPolicyTest {
    @Test
    fun disabledFilterAllowsEveryPackage() {
        assertTrue(AppFilterPolicy.isPackageAllowed(false, emptySet(), null))
        assertTrue(AppFilterPolicy.isPackageAllowed(false, emptySet(), "com.example.app"))
    }

    @Test
    fun enabledFilterAllowsOnlySelectedPackage() {
        val allowed = setOf("com.example.selected")

        assertTrue(AppFilterPolicy.isPackageAllowed(true, allowed, "com.example.selected"))
        assertFalse(AppFilterPolicy.isPackageAllowed(true, allowed, "com.example.other"))
    }

    @Test
    fun enabledFilterBlocksUnknownPackageAndEmptyList() {
        assertFalse(AppFilterPolicy.isPackageAllowed(true, emptySet(), null))
        assertFalse(AppFilterPolicy.isPackageAllowed(true, emptySet(), "com.example.app"))
    }
}
