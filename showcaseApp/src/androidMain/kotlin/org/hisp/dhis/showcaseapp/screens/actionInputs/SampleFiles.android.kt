package org.hisp.dhis.showcaseapp.screens.actionInputs

import java.io.File

// Android points java.io.tmpdir to the cache directory of the app.
internal actual fun writeTempFile(
    name: String,
    bytes: ByteArray,
): String = File(System.getProperty("java.io.tmpdir"), name).apply { writeBytes(bytes) }.absolutePath
