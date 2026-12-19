package dev.pointy.app

object AppFilterPolicy {
    fun isPackageAllowed(
        filterEnabled: Boolean,
        allowedPackages: Set<String>,
        foregroundPackage: String?
    ): Boolean = !filterEnabled ||
        (foregroundPackage != null && allowedPackages.contains(foregroundPackage))
}
