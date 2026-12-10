package dev.danielc.fudge

import platform.NetworkExtension.NEHotspotConfiguration
import platform.NetworkExtension.NEHotspotConfigurationErrorAlreadyAssociated
import platform.NetworkExtension.NEHotspotConfigurationErrorDomain
import platform.NetworkExtension.NEHotspotConfigurationErrorUserDenied
import platform.NetworkExtension.NEHotspotConfigurationManager

/**
 * iOS has one Wi-Fi interface and no API to scan or to bind sockets to a network:
 * sockets use whatever network the phone is joined to. Joining a camera's access
 * point goes through NEHotspotConfiguration, which asks the user once.
 */
actual object WiFi {
    actual fun interruptAll() {}

    actual val requiresManualAccessPointConnection: Boolean = false

    // Local network access is requested by iOS on the first socket use.
    actual fun checkPermission(): Boolean = true
    actual fun requestConnectPermission() {}

    actual val isVpnActive: Boolean = false

    private val adapter = Adapter()
    actual val primaryAdapter: Adapter? get() = adapter
    actual val isWiFiEnabled: Boolean = true

    actual fun isHandlingConflictingConnections(a: Adapter, b: Adapter): Boolean = false

    actual fun connectToAccessPointCompanion(
        apFilters: MutableList<ApFilter>,
        companionName: String,
        wifiCallback: WiFiDiscoveryCallback,
        dontAssociate: Boolean,
    ): PakReturnCode {
        val filter = apFilters.firstOrNull { it.ssidPattern != null }
            ?: return PakReturnCode.UNSUPPORTED.also {
                wifiCallback.failed("iOS can only join a network by its exact name", it.code)
            }
        val ssid = filter.ssidPattern!!
        wifiCallback.onConnecting(ssid)
        val configuration = if (filter.password != null) {
            NEHotspotConfiguration(sSID = ssid, passphrase = filter.password, isWEP = false)
        } else {
            NEHotspotConfiguration(sSID = ssid)
        }
        configuration.joinOnce = false
        NEHotspotConfigurationManager.sharedManager.applyConfiguration(configuration) { error ->
            when {
                error == null -> wifiCallback.onConnected(adapter)
                error.domain == NEHotspotConfigurationErrorDomain &&
                    error.code == NEHotspotConfigurationErrorAlreadyAssociated -> wifiCallback.onConnected(adapter)
                error.domain == NEHotspotConfigurationErrorDomain &&
                    error.code == NEHotspotConfigurationErrorUserDenied -> wifiCallback.onUserCancelled()
                else -> wifiCallback.failed(error.localizedDescription, PakReturnCode.NO_CONNECTION.code)
            }
        }
        return PakReturnCode.DEFERRED
    }

    actual class Adapter {
        actual val isAvailable: Boolean get() = true
        actual fun disassociate() {}
        actual fun invalidateNetwork() {}
    }

    actual class ApFilter actual constructor(
        actual val ssidPattern: String?,
        actual val bssid: String?,
        actual val password: String?,
        actual val band: Int,
        actual val hidden: Boolean,
    ) {
        actual val securityType: String = "wpa2"
    }

    actual abstract class WiFiDiscoveryCallback actual constructor() {
        actual abstract fun onConnected(net: Adapter)
        actual abstract fun failed(reason: String, code: Int)
        actual open fun onUserCancelled() {}
        actual open fun onConnecting(ssid: String?) {}
    }
}
