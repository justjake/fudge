package dev.danielc.fudge

import dev.danielc.fudge.SavedDeviceEntity.WiFiInfo

/** Bluetooth is not ported to iOS yet: no devices, every request is unsupported. */
actual object Bluetooth {
    @Suppress("ArrayInDataClass")
    actual data class BtFilter actual constructor(
        actual val namePattern: String?,
        actual val isClassic: Boolean,
        actual val serviceUuids: Array<String>?,
        actual val manufacData: ByteArray?,
        actual val manufacDataMask: ByteArray?,
    )

    actual class Device(actual val name: String, actual val address: String) {
        actual fun getServiceUuids(): List<String> = emptyList()
        actual val isConnected: Boolean = false
        actual val isBonded: Boolean = false
    }

    actual abstract class ScanCallback actual constructor() {
        actual abstract fun onFound(device: Device)
        actual abstract fun onFailure(reason: String)
        actual abstract fun onCancel()
    }

    actual fun getBondedDevices(): Array<Device> = emptyArray()
    actual fun interruptAll() {}
    actual fun checkPermission(): Boolean = false
    actual fun requestConnectPermission() {}
    actual fun fromAddress(address: String): Device = Device(address, address)
    actual fun pairWithDeviceCompanion(
        filters: List<BtFilter>,
        companionName: String,
        deviceType: dev.danielc.fudge.Device?,
        scanCallback: ScanCallback,
        deleteOldBond: Boolean,
    ): PakReturnCode {
        scanCallback.onFailure("Bluetooth is not supported on iOS yet")
        return PakReturnCode.UNSUPPORTED
    }
    actual fun openEnableBluetoothDialog() {}
    actual val isBluetoothEnabled: Boolean = false
}

/** iOS apps cannot open arbitrary USB devices. */
actual object USB {
    actual class Device {
        actual val pid: Int = 0
        actual val vid: Int = 0
        actual val usbClass: Int = 0
        actual val name: String = ""
    }
    actual fun interruptAll() {}
    actual val connectedDevices: Array<Device> = emptyArray()
}

actual object Pak {
    actual fun interruptAll() {
        WiFi.interruptAll()
    }
}

/**
 * Module runtime bridge. Until the C runtime is linked on iOS every module call
 * reports UNIMPLEMENTED, so the app runs and shows its screens.
 */
actual open class NativeModule actual constructor() {
    private val lock = platform.Foundation.NSRecursiveLock()
    actual fun <T> withMapLock(action: () -> T): T {
        lock.lock()
        try {
            return action()
        } finally {
            lock.unlock()
        }
    }

    private var wifi: WiFi.Adapter? = null
    actual fun setBluetoothDevice(dev: Bluetooth.Device?) {}
    actual fun setWiFiDevice(dev: WiFi.Adapter?) { wifi = dev }
    actual fun takeAndroidAssocationId(): Int? = null
    actual fun getConnectedMacAddress(): String? = null
    actual fun getWiFiInfo(): WiFiInfo? = null
    actual fun close() {}

    private val unimplemented = PakReturnCode.UNIMPLEMENTED.code
    actual fun onFindConnection(job: Int): Int = unimplemented
    actual fun onTryConnectUSB(device: USB.Device, saved: SavedDeviceInfo?, job: Int): Int = unimplemented
    actual fun onTryConnectWiFi(adapter: WiFi.Adapter, saved: SavedDeviceInfo?, job: Int): Int = unimplemented
    actual fun onTryConnectBluetooth(adapter: Bluetooth.Device, saved: SavedDeviceInfo?, job: Int): Int = unimplemented
    actual fun onIdleTick(usSinceLastTick: Int): Int = 0
    actual fun onDisconnect(): Int = 0
    actual fun onSwitchScreen(oldScreen: Int, newScreen: Int, job: Int): Int = unimplemented
    actual fun onRequestFileContents(job: Int, file: ObjectHandle): Int = unimplemented
    actual fun onRequestFileThumbnail(job: Int, file: ObjectHandle): Int = unimplemented
    actual fun onRequestFileMetadata(job: Int, file: ObjectHandle): Int = unimplemented
    actual fun onSwitchStorageDevice(job: Int, name: String): Int = unimplemented
    actual fun onRunCommand(job: Int, arg0: String?, arg1: String?, arg2: String?, arg3: String?): Int = unimplemented
    actual fun onPropChanged(job: Int, pane: Widget): Int = unimplemented
    actual fun init(): Int = 0
    actual fun free() {}
    actual fun setSetupOptionName(name: String) {}
    actual fun nativeLiveviewThread() {}
    actual fun getVerboseLog(): String = ""
}
