package dev.danielc.fudge

import androidx.compose.ui.graphics.ImageBitmap
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.Foundation.NSData
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSFileModificationDate
import platform.Foundation.NSFileSize
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSNumber
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSURL
import platform.Foundation.NSUserDomainMask
import platform.Foundation.dataWithContentsOfFile
import platform.Photos.PHAccessLevelAddOnly
import platform.Photos.PHAssetChangeRequest
import platform.Photos.PHPhotoLibrary
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.posix.FILE
import platform.posix.fclose
import platform.posix.fopen
import platform.posix.fwrite
import platform.posix.memcpy
import kotlinx.cinterop.CPointer

/**
 * Files live in the app's Documents folder (visible in the Files app).
 * Finished image downloads are also added to the Photos library.
 */
@OptIn(ExperimentalForeignApi::class)
actual object FileLayer {
    private val documents: String =
        NSSearchPathForDirectoriesInDomains(NSDocumentDirectory, NSUserDomainMask, true).first() as String

    fun appSupportPath(name: String): String {
        val dir = NSSearchPathForDirectoriesInDomains(NSApplicationSupportDirectory, NSUserDomainMask, true).first() as String
        NSFileManager.defaultManager.createDirectoryAtPath(dir, true, null, null)
        return "$dir/$name"
    }

    actual class MediaStoreFile(
        val path: String,
        actual val metadata: FileMetadata,
    )

    actual class Handle(
        private val path: String,
        private val file: CPointer<FILE>?,
        private val mimeType: String?,
    ) {
        actual fun write(byteArray: ByteArray) {
            if (file == null || byteArray.isEmpty()) return
            byteArray.usePinned { fwrite(it.addressOf(0), 1u, byteArray.size.toULong(), file) }
        }
        actual fun close() {
            if (file == null) return
            fclose(file)
            if (mimeType?.startsWith("image/") == true || mimeType?.startsWith("video/") == true) {
                addToPhotos(path, mimeType.startsWith("video/"))
            }
        }
        actual fun getPath(): String = path
    }

    actual class Directory actual constructor(
        actual val folder: String,
        actual val subfolder: String?,
        actual val customFullPath: String?,
    ) {
        actual fun getPath(): String =
            customFullPath ?: ("$documents/$folder" + if (subfolder == null) "" else "/$subfolder")
    }

    private fun addToPhotos(path: String, video: Boolean) {
        val url = NSURL.fileURLWithPath(path)
        PHPhotoLibrary.requestAuthorizationForAccessLevel(PHAccessLevelAddOnly) { _ ->
            PHPhotoLibrary.sharedPhotoLibrary().performChanges({
                if (video) {
                    PHAssetChangeRequest.creationRequestForAssetFromVideoAtFileURL(url)
                } else {
                    PHAssetChangeRequest.creationRequestForAssetFromImageAtFileURL(url)
                }
            }, null)
        }
    }

    actual fun getDefaultDownloadDirectory(): String = "$documents/fudge"

    actual fun requestLegacyPermissions() {}

    actual fun readFile(path: String): ByteArray? {
        val data = NSData.dataWithContentsOfFile(path) ?: return null
        val size = data.length.toInt()
        if (size == 0) return ByteArray(0)
        val bytes = ByteArray(size)
        bytes.usePinned { memcpy(it.addressOf(0), data.bytes, data.length) }
        return bytes
    }

    actual fun deleteFile(file: Handle) {
        NSFileManager.defaultManager.removeItemAtPath(file.getPath(), null)
    }

    actual fun openImageInDefaultApp(file: MediaStoreFile) {
        val controller = UIActivityViewController(listOf(NSURL.fileURLWithPath(file.path)), null)
        UIApplication.sharedApplication.keyWindow?.rootViewController
            ?.presentViewController(controller, true, null)
    }

    actual fun openFileForReading(ref: MediaStoreFile): Handle? {
        if (!NSFileManager.defaultManager.fileExistsAtPath(ref.path)) return null
        return Handle(ref.path, null, null)
    }

    actual fun doesFileExist(filename: String, dir: Directory): Boolean =
        NSFileManager.defaultManager.fileExistsAtPath("${dir.getPath()}/$filename")

    actual fun openFileForWriting(filename: String, mimeType: String?, dir: Directory, mode: String): Handle? {
        val folder = dir.getPath()
        NSFileManager.defaultManager.createDirectoryAtPath(folder, true, null, null)
        val path = "$folder/$filename"
        val file = fopen(path, if (mode.contains('a')) "ab" else "wb") ?: return null
        return Handle(path, file, mimeType)
    }

    actual fun getMediaThumbnail(file: MediaStoreFile): ImageBitmap? {
        val bytes = readFile(file.path) ?: return null
        return NativeRuntime.decodeImageContents(bytes, file.metadata.orientation)
    }

    /** Adding to Photos asks for permission on first use; nothing to request up front. */
    actual fun requestExternalImagesPermission() {}

    actual fun getDownloadedMediaFiles(subfolder: String): List<MediaStoreFile> {
        val dir = "$documents/$subfolder"
        val manager = NSFileManager.defaultManager
        val names = manager.subpathsOfDirectoryAtPath(dir, null) ?: return emptyList()
        return names.mapNotNull { it as? String }.mapNotNull { name ->
            val path = "$dir/$name"
            val attrs = manager.attributesOfItemAtPath(path, null) ?: return@mapNotNull null
            if (attrs["NSFileType"] == "NSFileTypeDirectory") return@mapNotNull null
            val size = (attrs[NSFileSize] as? NSNumber)?.intValue ?: 0
            MediaStoreFile(
                path = path,
                metadata = FileMetadata(
                    filename = name.substringAfterLast('/'),
                    filesize = size,
                    updatedDate = attrs[NSFileModificationDate]?.toString(),
                ),
            )
        }
    }
}
