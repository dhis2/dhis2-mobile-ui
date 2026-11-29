package org.hisp.dhis.mobile.ui.filepreview

/**
 * Reference to a file whose preview should be shown.
 *
 * @param path Location of the file on the device.
 * @param mimeType MIME type of the file when known (for example the content type of a file
 * resource). When null, the type is inferred from the file extension.
 */
data class FileSource(
    val path: String,
    val mimeType: String? = null,
)
