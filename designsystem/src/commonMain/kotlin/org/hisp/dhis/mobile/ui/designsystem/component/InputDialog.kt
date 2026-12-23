package org.hisp.dhis.mobile.ui.designsystem.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import org.hisp.dhis.mobile.designsystem.generated.resources.Res
import org.hisp.dhis.mobile.designsystem.generated.resources.close
import org.hisp.dhis.mobile.designsystem.generated.resources.show_details
import org.hisp.dhis.mobile.ui.designsystem.component.table.ui.internal.InputDialogContainer
import org.hisp.dhis.mobile.ui.designsystem.resource.provideStringResource
import org.hisp.dhis.mobile.ui.designsystem.theme.DHIS2Theme
import org.hisp.dhis.mobile.ui.designsystem.theme.Shape
import org.hisp.dhis.mobile.ui.designsystem.theme.Spacing
import org.jetbrains.compose.resources.stringResource

/**
 * DHIS2 Expandable Input Shell is a component designed to contain an Input with additional details
 * that will be shown bellow the component.
 * To ensure that the keyboard does not cover the component in android devices [android:windowSoftInputMode="adjustResize"]
 * must be enabled at the activity level in the android manifest.
 * @param input: is a lambda that contains the input component.
 * @param actionButton: is a lambda that contains the action button component.
 * @param onDismissRequest: is a lambda that contains the dismiss event.
 * @param modifier: allows a modifier to be passed externally.
 * @param details: is a lambda that contains the details component.
 */
@Composable
fun InputDialog(
    input: @Composable () -> Unit,
    actionButton: @Composable () -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    details: @Composable (ColumnScope.() -> Unit)? = null,
) {
    var detailShown by remember { mutableStateOf(false) }
    val scrollState = rememberLazyListState()

    var isScrollActive by remember(scrollState) { mutableStateOf(false) }
    InputDialogContainer(
        isFullyExpanded = isScrollActive,
        content = {
            LazyColumn(
                state = scrollState,
                contentPadding = PaddingValues(horizontal = Spacing.Spacing8),
                verticalArrangement = Arrangement.Bottom,
                modifier = modifier,
            ) {
                isScrollActive = scrollState.canScrollForward || scrollState.canScrollBackward
                item {
                    Spacer(Modifier.size(Spacing.Spacing24))
                    Box {
                        Card(
                            shape = Shape.Large,
                            modifier = Modifier.clip(Shape.Large),
                            content = {
                                Column(
                                    modifier = Modifier.background(color = DHIS2Theme.colorScheme.surfaceBright),
                                ) {
                                    input()
                                    if (detailShown) {
                                        Button(
                                            modifier =
                                                Modifier
                                                    .padding(Spacing.Spacing16)
                                                    .fillMaxWidth(),
                                            state =
                                                ButtonState(
                                                    text = provideStringResource("hide_details"),
                                                    style = ButtonStyle.TONAL,
                                                ),
                                            icon = {
                                                Icon(
                                                    imageVector = Icons.Filled.ArrowDropUp,
                                                    contentDescription = null,
                                                )
                                            },
                                            onClick = {
                                                detailShown = !detailShown
                                            },
                                        )
                                    } else {
                                        Row(
                                            modifier =
                                                Modifier
                                                    .padding(
                                                        start = Spacing.Spacing12,
                                                        top = Spacing.Spacing12,
                                                        end = Spacing.Spacing16,
                                                        bottom = Spacing.Spacing12,
                                                    ).background(DHIS2Theme.colorScheme.surfaceBright),
                                        ) {
                                            IconButton(
                                                modifier = Modifier.testTag("INPUT_DIALOG_DISMISS_TAG"),
                                                style = IconButtonStyle.TONAL,
                                                icon = {
                                                    Icon(
                                                        imageVector = Icons.Outlined.KeyboardArrowDown,
                                                        contentDescription = stringResource(Res.string.close),
                                                    )
                                                },
                                                onClick = {
                                                    onDismissRequest.invoke()
                                                },
                                            )
                                            Spacer(Modifier.size(Spacing.Spacing10))
                                            if (details != null) {
                                                IconButton(
                                                    style = IconButtonStyle.TONAL,
                                                    icon = {
                                                        Icon(
                                                            imageVector = Icons.Outlined.Info,
                                                            contentDescription = stringResource(Res.string.show_details),
                                                        )
                                                    },
                                                    onClick = {
                                                        detailShown = !detailShown
                                                    },
                                                )
                                                Spacer(Modifier.size(Spacing.Spacing10))
                                            }
                                            actionButton()
                                        }
                                    }
                                }
                            },
                        )
                    }
                }
                item {
                    AnimatedVisibility(
                        visible = detailShown,
                        enter =
                            slideInVertically(
                                initialOffsetY = { it },
                                animationSpec = tween(durationMillis = 400),
                            ),
                        exit =
                            slideOutVertically(
                                targetOffsetY = { it },
                                animationSpec = tween(durationMillis = 400),
                            ),
                    ) {
                        details?.let {
                            Column(Modifier.padding(Spacing.Spacing0)) {
                                details()
                                Button(
                                    modifier =
                                        Modifier
                                            .fillMaxWidth(),
                                    state =
                                        ButtonState(
                                            text = provideStringResource("hide_details"),
                                            style = ButtonStyle.TONAL,
                                        ),
                                    icon = {
                                        Icon(
                                            imageVector = Icons.Filled.ArrowDropUp,
                                            contentDescription = null,
                                        )
                                    },
                                    onClick = {
                                        detailShown = !detailShown
                                    },
                                )
                                Spacer(Modifier.size(Spacing.Spacing4))
                            }
                        }
                    }
                }
            }
        },
    )
}
