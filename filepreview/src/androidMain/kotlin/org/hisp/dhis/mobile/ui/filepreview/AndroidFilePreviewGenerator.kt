package org.hisp.dhis.mobile.ui.filepreview

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.pdf.PdfRenderer
import android.media.ExifInterface
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.os.ParcelFileDescriptor
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import org.hisp.dhis.mobile.ui.designsystem.component.filepreview.FilePreviewType
import java.io.File
import java.io.FileNotFoundException
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Android generator. [FileSource.path] can be a file path, a `file://` URI or a `content://` URI.
 */
internal class AndroidFilePreviewGenerator(
    private val context: Context,
) : FilePreviewGenerator {
    override suspend fun thumbnail(
        source: FileSource,
        type: FilePreviewType,
        maxSizePx: Int,
    ): ImageBitmap? =
        when (type) {
            FilePreviewType.IMAGE -> decodeImage(source, maxSizePx)
            FilePreviewType.PDF -> renderFirstPdfPage(source, maxSizePx)
            FilePreviewType.VIDEO -> videoFrame(source, maxSizePx)
            FilePreviewType.AUDIO -> null
        }?.asImageBitmap()

    override suspend fun mediaInfo(
        source: FileSource,
        type: FilePreviewType,
    ): MediaInfo =
        when (type) {
            FilePreviewType.PDF -> MediaInfo(pageCount = openPdf(source) { it.pageCount })
            FilePreviewType.VIDEO, FilePreviewType.AUDIO -> MediaInfo(durationMs = withRetriever(source) { it.durationMs() })
            FilePreviewType.IMAGE -> MediaInfo()
        }

    override fun audioPlayer(source: FileSource): AudioPlayer = AndroidAudioPlayer(context, source)

    override suspend fun fileStamp(source: FileSource): FileStamp? {
        val uri = source.contentUri()
        if (uri == null) {
            val file = File(source.filePath())
            return if (file.isFile) FileStamp(file.length(), file.lastModified()) else null
        }
        // Without a modification date a changed file cannot be told apart: do not cache it.
        val projection = arrayOf(OpenableColumns.SIZE, DocumentsContract.Document.COLUMN_LAST_MODIFIED)
        return context.contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
            val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
            val modifiedIndex = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_LAST_MODIFIED)
            if (cursor.moveToFirst() && sizeIndex >= 0 && modifiedIndex >= 0 && !cursor.isNull(modifiedIndex)) {
                FileStamp(cursor.getLong(sizeIndex), cursor.getLong(modifiedIndex))
            } else {
                null
            }
        }
    }

    private fun decodeImage(
        source: FileSource,
        maxSizePx: Int,
    ): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        open(source).use { BitmapFactory.decodeFileDescriptor(it.fileDescriptor, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        val options = BitmapFactory.Options().apply { inSampleSize = sampleSize(bounds.outWidth, bounds.outHeight, maxSizePx) }
        val decoded =
            open(source).use { BitmapFactory.decodeFileDescriptor(it.fileDescriptor, null, options) }
                ?: return null
        return decoded.applyOrientation(exifOrientation(source)).scaledToFit(maxSizePx)
    }

    private fun exifOrientation(source: FileSource): Int {
        // ExifInterface only reads from a file descriptor from API 24 on.
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return ExifInterface.ORIENTATION_NORMAL
        return try {
            open(source).use {
                ExifInterface(it.fileDescriptor).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
            }
        } catch (_: Exception) {
            ExifInterface.ORIENTATION_NORMAL
        }
    }

    private fun renderFirstPdfPage(
        source: FileSource,
        maxSizePx: Int,
    ): Bitmap? =
        openPdf(source) { renderer ->
            if (renderer.pageCount == 0) return@openPdf null
            renderer.openPage(0).use { page ->
                val scale = maxSizePx.toFloat() / max(page.width, page.height)
                val bitmap =
                    Bitmap.createBitmap(
                        (page.width * scale).roundToInt().coerceAtLeast(1),
                        (page.height * scale).roundToInt().coerceAtLeast(1),
                        Bitmap.Config.ARGB_8888,
                    )
                // PDF pages are transparent: paint the paper first.
                bitmap.eraseColor(Color.WHITE)
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                bitmap
            }
        }

    /** A frame about one second in (or halfway, for shorter clips), avoiding black first frames. */
    private fun videoFrame(
        source: FileSource,
        maxSizePx: Int,
    ): Bitmap? =
        withRetriever(source) { retriever ->
            val timeUs = min(FRAME_TIME_US, (retriever.durationMs() ?: 0L) * 1000 / 2)
            val frame =
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                    retriever.getScaledFrameAtTime(timeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC, maxSizePx, maxSizePx)
                } else {
                    retriever.getFrameAtTime(timeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                }
            frame?.scaledToFit(maxSizePx)
        }

    private fun <T> withRetriever(
        source: FileSource,
        block: (MediaMetadataRetriever) -> T,
    ): T {
        val retriever = MediaMetadataRetriever()
        try {
            val uri = source.contentUri()
            if (uri != null) retriever.setDataSource(context, uri) else retriever.setDataSource(source.filePath())
            return block(retriever)
        } finally {
            retriever.release()
        }
    }

    private fun MediaMetadataRetriever.durationMs(): Long? = extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()

    /** Password-protected PDFs make PdfRenderer throw a SecurityException, handled by the caller. */
    private fun <T> openPdf(
        source: FileSource,
        block: (PdfRenderer) -> T,
    ): T = PdfRenderer(open(source)).use(block)

    private fun open(source: FileSource): ParcelFileDescriptor {
        val uri = source.contentUri()
        return if (uri != null) {
            context.contentResolver.openFileDescriptor(uri, "r")
                ?: throw FileNotFoundException("No file descriptor for $uri")
        } else {
            ParcelFileDescriptor.open(File(source.filePath()), ParcelFileDescriptor.MODE_READ_ONLY)
        }
    }

    private companion object {
        const val FRAME_TIME_US = 1_000_000L
    }
}

internal fun FileSource.contentUri(): Uri? = if (path.startsWith("content://")) Uri.parse(path) else null

internal fun FileSource.filePath(): String = if (path.startsWith("file://")) Uri.parse(path).path.orEmpty() else path

/** Largest power of two that keeps both sides of the decoded image at or above [maxSizePx]. */
internal fun sampleSize(
    width: Int,
    height: Int,
    maxSizePx: Int,
): Int {
    var sample = 1
    while (max(width, height) / (sample * 2) >= maxSizePx) {
        sample *= 2
    }
    return sample
}

private fun Bitmap.scaledToFit(maxSizePx: Int): Bitmap {
    val largestSide = max(width, height)
    if (largestSide <= maxSizePx) return this
    val scale = maxSizePx.toFloat() / largestSide
    return Bitmap.createScaledBitmap(
        this,
        (width * scale).roundToInt().coerceAtLeast(1),
        (height * scale).roundToInt().coerceAtLeast(1),
        true,
    )
}

private fun Bitmap.applyOrientation(orientation: Int): Bitmap {
    val matrix = Matrix()
    when (orientation) {
        ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
        ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
        ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
        ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
        ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
        ExifInterface.ORIENTATION_TRANSPOSE -> {
            matrix.postRotate(90f)
            matrix.postScale(-1f, 1f)
        }
        ExifInterface.ORIENTATION_TRANSVERSE -> {
            matrix.postRotate(270f)
            matrix.postScale(-1f, 1f)
        }
        else -> return this
    }
    return Bitmap.createBitmap(this, 0, 0, width, height, matrix, true)
}
