package dev.sentinel.android

import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.content.pm.PermissionInfo
import android.os.Build

internal data class AppFinding(
    val packageName: String,
    val label: String,
    val exposure: Exposure,
    val permissionNames: List<String>,
)

internal data class ScanReport(
    val appsChecked: Int,
    val findings: List<AppFinding>,
) {
    val elevatedCount: Int
        get() = findings.count { it.exposure == Exposure.ELEVATED }
    val reviewCount: Int
        get() = findings.count { it.exposure == Exposure.REVIEW }
}

internal object AppScanner {
    fun scan(packageManager: PackageManager): ScanReport {
        val packages = installedPackages(packageManager)
        val findings = packages.mapNotNull { packageInfo ->
            val applicationInfo = packageInfo.applicationInfo ?: return@mapNotNull null
            if (applicationInfo.flags and ApplicationInfo.FLAG_SYSTEM != 0) {
                return@mapNotNull null
            }

            val grantedDangerousPermissions = grantedDangerousPermissions(
                packageInfo = packageInfo,
                packageManager = packageManager,
            )
            val exposure = ExposureClassifier.classify(grantedDangerousPermissions)
            if (exposure == Exposure.LOW) return@mapNotNull null

            AppFinding(
                packageName = packageInfo.packageName,
                label = applicationInfo.loadLabel(packageManager).toString(),
                exposure = exposure,
                permissionNames = grantedDangerousPermissions.sorted(),
            )
        }.sortedWith(
            compareBy<AppFinding> { it.exposure.ordinal }
                .thenBy { it.label.lowercase() },
        )

        val thirdPartyAppCount = packages.count { packageInfo ->
            packageInfo.applicationInfo?.flags
                ?.and(ApplicationInfo.FLAG_SYSTEM) == 0
        }
        return ScanReport(appsChecked = thirdPartyAppCount, findings = findings)
    }

    @Suppress("DEPRECATION")
    private fun installedPackages(packageManager: PackageManager): List<PackageInfo> =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.getInstalledPackages(
                PackageManager.PackageInfoFlags.of(PackageManager.GET_PERMISSIONS.toLong()),
            )
        } else {
            packageManager.getInstalledPackages(PackageManager.GET_PERMISSIONS)
        }

    @Suppress("DEPRECATION")
    private fun grantedDangerousPermissions(
        packageInfo: PackageInfo,
        packageManager: PackageManager,
    ): Set<String> {
        val requested = packageInfo.requestedPermissions ?: return emptySet()
        val flags = packageInfo.requestedPermissionsFlags ?: return emptySet()

        return requested.indices
            .filter { index ->
                (flags.getOrNull(index)
                    ?.and(PackageInfo.REQUESTED_PERMISSION_GRANTED) ?: 0) != 0 &&
                    isDangerousPermission(packageManager, requested[index])
            }
            .map { requested[it] }
            .toSet()
    }

    @Suppress("DEPRECATION")
    private fun isDangerousPermission(
        packageManager: PackageManager,
        permission: String,
    ): Boolean = try {
        val permissionInfo = packageManager.getPermissionInfo(permission, 0)
        (permissionInfo.protectionLevel and PermissionInfo.PROTECTION_MASK_BASE) ==
            PermissionInfo.PROTECTION_DANGEROUS
    } catch (_: PackageManager.NameNotFoundException) {
        false
    }
}
