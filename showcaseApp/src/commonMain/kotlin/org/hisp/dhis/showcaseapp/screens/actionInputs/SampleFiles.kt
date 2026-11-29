package org.hisp.dhis.showcaseapp.screens.actionInputs

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import mobile_ui.showcaseapp.generated.resources.Res
import org.jetbrains.compose.resources.ExperimentalResourceApi

/** Writes [bytes] to a file in the temporary directory of the app and returns its path. */
internal expect fun writeTempFile(
    name: String,
    bytes: ByteArray,
): String

/**
 * Copies the sample files bundled as resources to the temporary directory, because file
 * previews read real files from disk. Maps each file name to its path; empty while copying.
 */
@OptIn(ExperimentalResourceApi::class)
@Composable
internal fun rememberSampleFiles(vararg names: String): State<Map<String, String>> =
    produceState(emptyMap()) {
        value =
            withContext(Dispatchers.IO) {
                names.associateWith { writeTempFile(it, Res.readBytes("files/filepreview/$it")) }
            }
    }
