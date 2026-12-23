package org.hisp.dhis.mobile.ui.designsystem.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import org.hisp.dhis.mobile.designsystem.generated.resources.Res
import org.hisp.dhis.mobile.designsystem.generated.resources.navigate_back
import org.hisp.dhis.mobile.ui.designsystem.theme.DHIS2Theme
import org.jetbrains.compose.resources.stringResource

internal expect fun fullScreenDialogProperties(): DialogProperties

@Composable
internal expect fun ConfigureDialogSystemBars()

/**
 * DHIS2 Full Screen Dialog.
 * @param modifier: allows a modifier to be passed externally.
 * @param onDismissRequest: is a callback to dismiss the full screen dialog component.
 */
@Composable
fun FullScreenDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Dialog(
        properties = fullScreenDialogProperties(),
        onDismissRequest = onDismissRequest,
    ) {
        ConfigureDialogSystemBars()
        Scaffold(
            modifier = modifier,
            containerColor = DHIS2Theme.colorScheme.surfaceBright,
            topBar = {
                TopBar(
                    colors =
                        TopAppBarDefaults.topAppBarColors(
                            containerColor = DHIS2Theme.colorScheme.surfaceBright,
                        ),
                    navigationIcon = {
                        IconButton(
                            onClick = onDismissRequest,
                            modifier = Modifier.testTag("FULL_SCREEN_DIALOG_BACK_BUTTON"),
                            icon = {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                    contentDescription = stringResource(Res.string.navigate_back),
                                )
                            },
                        )
                    },
                    title = {},
                    actions = {},
                )
            },
            content = {
                Column(Modifier.padding(it)) {
                    content()
                }
            },
        )
    }
}
