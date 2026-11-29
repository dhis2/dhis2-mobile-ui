package org.hisp.dhis.mobile.ui.filepreview

import org.hisp.dhis.mobile.ui.designsystem.component.filepreview.FilePreviewType

/**
 * Returns the family of preview this file gets, or null when it has no preview and the field
 * should keep showing only its name and weight. The MIME type wins when it is known; otherwise
 * the file extension decides.
 */
fun FileSource.previewType(): FilePreviewType? = previewTypeForMimeType(mimeType) ?: previewTypeForExtension(path)

private val mimeTypes: Map<String, FilePreviewType> =
    buildMap {
        listOf("jpeg", "jpg", "png", "webp", "gif", "bmp", "heic", "heif", "svg+xml")
            .forEach { put("image/$it", FilePreviewType.IMAGE) }
        put("application/pdf", FilePreviewType.PDF)
        listOf("mp4", "3gpp", "webm", "quicktime")
            .forEach { put("video/$it", FilePreviewType.VIDEO) }
        listOf("mpeg", "mp3", "aac", "mp4", "x-m4a", "ogg", "wav", "x-wav", "wave", "amr")
            .forEach { put("audio/$it", FilePreviewType.AUDIO) }
    }

private val extensions: Map<String, FilePreviewType> =
    buildMap {
        listOf("jpg", "jpeg", "png", "webp", "gif", "bmp", "heic", "heif", "svg")
            .forEach { put(it, FilePreviewType.IMAGE) }
        put("pdf", FilePreviewType.PDF)
        listOf("mp4", "3gp", "webm", "mov")
            .forEach { put(it, FilePreviewType.VIDEO) }
        listOf("mp3", "aac", "m4a", "ogg", "oga", "wav", "amr")
            .forEach { put(it, FilePreviewType.AUDIO) }
    }

internal fun previewTypeForMimeType(mimeType: String?): FilePreviewType? =
    mimeType
        ?.substringBefore(';')
        ?.trim()
        ?.lowercase()
        ?.let { mimeTypes[it] }

internal fun previewTypeForExtension(path: String): FilePreviewType? {
    val fileName = path.substringBefore('?').substringAfterLast('/')
    if (!fileName.contains('.')) return null
    return extensions[fileName.substringAfterLast('.').lowercase()]
}
