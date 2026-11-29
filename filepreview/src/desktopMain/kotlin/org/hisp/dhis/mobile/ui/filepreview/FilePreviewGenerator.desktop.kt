package org.hisp.dhis.mobile.ui.filepreview

// The desktop generator comes with the ImageIO and PDFBox implementations.
internal actual fun defaultFilePreviewGenerator(): FilePreviewGenerator = UnsupportedFilePreviewGenerator
