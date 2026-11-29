package org.hisp.dhis.showcaseapp.screens.actionInputs

import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.Foundation.NSData
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.create
import platform.Foundation.writeToFile

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
internal actual fun writeTempFile(
    name: String,
    bytes: ByteArray,
): String {
    val path = NSTemporaryDirectory() + name
    val data =
        bytes.usePinned {
            NSData.create(bytes = it.addressOf(0), length = bytes.size.toULong())
        }
    data.writeToFile(path, atomically = true)
    return path
}
