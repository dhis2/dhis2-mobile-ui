package org.hisp.dhis.mobile.ui.filepreview

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

@Composable
internal actual fun rememberDefaultFilePreviewGenerator(): FilePreviewGenerator {
    val context = LocalContext.current.applicationContext
    return remember(context) { AndroidFilePreviewGenerator(context) }
}
