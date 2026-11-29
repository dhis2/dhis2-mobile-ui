package org.hisp.dhis.mobile.ui.filepreview

import androidx.compose.runtime.Composable

// The iOS generator comes with the ImageIO, PDFKit and AVFoundation implementations.
@Composable
internal actual fun rememberDefaultFilePreviewGenerator(): FilePreviewGenerator = UnsupportedFilePreviewGenerator
