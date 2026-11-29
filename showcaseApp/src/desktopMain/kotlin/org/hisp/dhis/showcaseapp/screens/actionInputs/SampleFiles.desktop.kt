package org.hisp.dhis.showcaseapp.screens.actionInputs

import java.io.File

internal actual fun writeTempFile(
    name: String,
    bytes: ByteArray,
): String = File(System.getProperty("java.io.tmpdir"), name).apply { writeBytes(bytes) }.absolutePath
