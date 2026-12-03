package org.shopbotics.receiptscanner

import platform.Foundation.NSData
import platform.Foundation.NSFileManager
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSURL
import platform.Foundation.dataWithBytes
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned

@OptIn(ExperimentalForeignApi::class)
actual fun shareFile(bytes: ByteArray, filename: String, context: Any?) {
    val nsData = bytes.usePinned {
        NSData.dataWithBytes(it.addressOf(0), bytes.size.toULong())
    }
    val path = NSTemporaryDirectory() + filename
    NSFileManager.defaultManager.createFileAtPath(path, contents = nsData, attributes = null)
    val url = NSURL.fileURLWithPath(path)

    val activityController = UIActivityViewController(
        activityItems = listOf(url),
        applicationActivities = null
    )
    UIApplication.sharedApplication.keyWindow?.rootViewController
        ?.presentViewController(activityController, animated = true, completion = null)
}
