@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package dev.danielc.fudge

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.launch
import org.jetbrains.skia.Canvas
import org.jetbrains.skia.Image
import org.jetbrains.skia.Surface
import platform.Foundation.NSBundle
import platform.Foundation.NSFileManager
import platform.UIKit.UIApplication

actual object NativeRuntime {
    private var databaseInstance: AppDatabase? = null

    /** Called once from the iOS entry point before the first composition. */
    fun setup() {
        if (databaseInstance != null) return
        databaseInstance = Room.databaseBuilder<AppDatabase>(name = FileLayer.appSupportPath("app_database.db"))
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .fallbackToDestructiveMigration(true)
            .build()
        init()
    }

    actual fun getDatabaseNullable(): AppDatabase? = databaseInstance

    actual fun resetEverything() {
        // Room on iOS has no clearAllTables(): drop the database file and reopen it.
        databaseInstance?.close()
        databaseInstance = null
        NSFileManager.defaultManager.removeItemAtPath(FileLayer.appSupportPath("app_database.db"), null)
        setup()
    }

    /** iOS has no companion device associations to remove. */
    actual fun disassociateFromSavedDevice(saved: SavedDeviceEntity) {}

    actual suspend fun updateAppSetting(block: (AppSettingEntity) -> AppSettingEntity) {
        databaseInstance!!.settingsDao().save(block(Runtime.appSettings.value))
    }

    actual fun keepScreenOn(on: Boolean) {
        UIApplication.sharedApplication.idleTimerDisabled = on
    }

    actual fun decodeImageContents(data: ByteArray, orientation: Int?): ImageBitmap? {
        return try {
            rotate(Image.makeFromEncoded(data), orientation).toComposeImageBitmap()
        } catch (_: Exception) {
            null
        }
    }

    actual fun decodeImageFile(data: FileLayer.Handle, orientation: Int?): ImageBitmap? {
        val bytes = FileLayer.readFile(data.getPath()) ?: return null
        return decodeImageContents(bytes, orientation)
    }

    private fun rotate(image: Image, orientation: Int?): Image {
        val degrees = ((orientation ?: 0) % 360 + 360) % 360
        if (degrees == 0) return image
        val swap = degrees == 90 || degrees == 270
        val w = if (swap) image.height else image.width
        val h = if (swap) image.width else image.height
        val surface = Surface.makeRasterN32Premul(w, h)
        val canvas: Canvas = surface.canvas
        canvas.translate(w / 2f, h / 2f)
        canvas.rotate(degrees.toFloat())
        canvas.translate(-image.width / 2f, -image.height / 2f)
        canvas.drawImage(image, 0f, 0f)
        return surface.makeImageSnapshot()
    }

    /** Module manifests are bundled in the app's `modules` resource folder. */
    actual fun getJsonManifestList(): List<String> {
        val dir = NSBundle.mainBundle.resourcePath + "/modules"
        val names = NSFileManager.defaultManager.contentsOfDirectoryAtPath(dir, null) ?: return emptyList()
        return names.mapNotNull { it as? String }.filter { it.endsWith(".json") }.map { "$dir/$it" }
    }

    fun logGlobalLine(s: String) {
        println("pak_global_log: $s")
        Runtime.logGlobalLine(s)
    }

    actual fun init() {}

    actual fun setupSharedLibraryModule(mod: ModuleInstance, path: String): Int = PakReturnCode.UNSUPPORTED.code
    actual fun setupJavascriptModule(mod: ModuleInstance, fileContents: ByteArray): Int = PakReturnCode.UNIMPLEMENTED.code
    actual fun setupWebassemblyModule(mod: ModuleInstance, fileContents: ByteArray): Int = PakReturnCode.UNIMPLEMENTED.code
}
