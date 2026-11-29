package org.hisp.dhis.mobile.ui.filepreview

import androidx.compose.runtime.Composable

// The desktop generator comes with the ImageIO and PDFBox implementations.
@Composable
internal actual fun rememberDefaultFilePreviewGenerator(): FilePreviewGenerator = UnsupportedFilePreviewGenerator
