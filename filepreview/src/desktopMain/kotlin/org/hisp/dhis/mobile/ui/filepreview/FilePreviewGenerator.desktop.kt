package org.hisp.dhis.mobile.ui.filepreview

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

@Composable
internal actual fun rememberDefaultFilePreviewGenerator(): FilePreviewGenerator = remember { DesktopFilePreviewGenerator() }
