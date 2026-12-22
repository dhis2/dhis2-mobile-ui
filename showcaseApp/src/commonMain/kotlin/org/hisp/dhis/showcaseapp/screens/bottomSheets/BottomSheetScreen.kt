package org.hisp.dhis.showcaseapp.screens.bottomSheets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.hisp.dhis.mobile.ui.designsystem.component.BottomSheetShell
import org.hisp.dhis.mobile.ui.designsystem.component.Button
import org.hisp.dhis.mobile.ui.designsystem.component.ButtonBlock
import org.hisp.dhis.mobile.ui.designsystem.component.ButtonState
import org.hisp.dhis.mobile.ui.designsystem.component.ButtonStyle
import org.hisp.dhis.mobile.ui.designsystem.component.ColorStyle
import org.hisp.dhis.mobile.ui.designsystem.component.ColumnComponentContainer
import org.hisp.dhis.mobile.ui.designsystem.component.ColumnScreenContainer
import org.hisp.dhis.mobile.ui.designsystem.component.LegendRange
import org.hisp.dhis.mobile.ui.designsystem.component.model.DraggableType
import org.hisp.dhis.mobile.ui.designsystem.component.modifier.draggableList
import org.hisp.dhis.mobile.ui.designsystem.component.state.BottomSheetShellDefaults
import org.hisp.dhis.mobile.ui.designsystem.component.state.BottomSheetShellUIState
import org.hisp.dhis.mobile.ui.designsystem.theme.DHIS2Theme
import org.hisp.dhis.mobile.ui.designsystem.theme.Spacing
import org.hisp.dhis.showcaseapp.screens.previews.LOREM
import org.hisp.dhis.showcaseapp.screens.previews.longLegendList
import org.hisp.dhis.showcaseapp.screens.previews.regularLegendList

@Composable
fun BottomSheetScreen() {
    var showBottomSheetShellScrollableContent by rememberSaveable { mutableStateOf(false) }

    var showLegendBottomSheetShell by rememberSaveable { mutableStateOf(false) }
    var showBottomSheetShellMaxExpansion by rememberSaveable { mutableStateOf(false) }
    var showBottomSheetShellSingleButton by rememberSaveable { mutableStateOf(false) }
    var showBottomSheetShellTwoButtons by rememberSaveable { mutableStateOf(false) }
    var showBottomSheetWithSearchBar by rememberSaveable { mutableStateOf(false) }
    var showBottomSheetWithoutTitle by rememberSaveable { mutableStateOf(false) }
    var showBottomSheetWithoutContent by rememberSaveable { mutableStateOf(false) }
    var showBottomSheetWithAndroid35Paddings by rememberSaveable { mutableStateOf(false) }

    if (showLegendBottomSheetShell) {
        BottomSheetShell(
            uiState =
                BottomSheetShellUIState(
                    title = "Legend name ",
                ),
            content = {
                Column {
                    LegendRange(
                        regularLegendList,
                    )
                }
            },
            icon = {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = "Button",
                    tint = DHIS2Theme.colorScheme.primary,
                )
            },
            onDismissRequest = {
                showLegendBottomSheetShell = false
            },
        )
    }
    if (showBottomSheetShellScrollableContent) {
        val scrollState = rememberLazyListState()
        BottomSheetShell(
            uiState =
                BottomSheetShellUIState(
                    title = "Legend name ",
                ),
            content = {
                LazyColumn(
                    modifier =
                        Modifier.draggableList(
                            scrollState = scrollState,
                            draggableType = DraggableType.Vertical,
                        ),
                    state = scrollState,
                ) {
                    items(longLegendList) { item ->
                        Column {
                            Text(
                                text = item.text,
                                modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                            )
                            HorizontalDivider()
                        }
                    }
                }
            },
            contentScrollState = scrollState,
            icon = {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = "Button",
                    tint = DHIS2Theme.colorScheme.primary,
                )
            },
            onDismissRequest = {
                showBottomSheetShellScrollableContent = false
            },
        )
    }
    if (showBottomSheetShellMaxExpansion) {
        val scrollState = rememberScrollState()

        BottomSheetShell(
            uiState =
                BottomSheetShellUIState(
                    title = "Legend name ",
                    subtitle = "Subtitle",
                    description = LOREM + LOREM,
                ),
            content = {
                Column(modifier = Modifier.verticalScroll(state = scrollState)) {
                    LegendRange(
                        longLegendList,
                    )
                }
            },
            icon = {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = "Button",
                    tint = DHIS2Theme.colorScheme.primary,
                )
            },
            buttonBlock = {
                ButtonBlock(
                    modifier = Modifier.padding(BottomSheetShellDefaults.buttonBlockPaddings()),
                    primaryButton = {
                        Button(
                            state = ButtonState(text = "Label", enabled = true, style = ButtonStyle.FILLED),
                            icon = {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = "Button",
                                )
                            },
                            onClick = {
                                showBottomSheetShellMaxExpansion = false
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    },
                )
            },
            onDismissRequest = {
                showBottomSheetShellMaxExpansion = false
            },
        )
    }

    if (showBottomSheetWithAndroid35Paddings) {
        val scrollState = rememberScrollState()

        BottomSheetShell(
            uiState =
                BottomSheetShellUIState(
                    title = "Legend name ",
                    subtitle = "Subtitle",
                    description = LOREM + LOREM,
                ),
            content = {
                Column(modifier = Modifier.verticalScroll(state = scrollState)) {
                    LegendRange(
                        longLegendList,
                    )
                }
            },
            icon = {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = "Button",
                    tint = DHIS2Theme.colorScheme.primary,
                )
            },
            buttonBlock = {
                ButtonBlock(
                    modifier =
                        Modifier.padding(
                            BottomSheetShellDefaults.buttonBlockPaddings(),
                        ),
                    primaryButton = {
                        Button(
                            state = ButtonState(text = "Label", enabled = true, style = ButtonStyle.FILLED),
                            icon = {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = "Button",
                                )
                            },
                            onClick = {
                                showBottomSheetShellMaxExpansion = false
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    },
                )
            },
            onDismissRequest = {
                showBottomSheetWithAndroid35Paddings = false
            },
        )
    }

    if (showBottomSheetShellSingleButton) {
        BottomSheetShell(
            uiState =
                BottomSheetShellUIState(
                    title = "Legend name ",
                    subtitle = "Subtitle",
                    description = LOREM,
                ),
            content = {
                Column {
                    LegendRange(
                        regularLegendList,
                    )
                }
            },
            icon = {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = "Button",
                    tint = DHIS2Theme.colorScheme.primary,
                )
            },
            buttonBlock = {
                ButtonBlock(
                    primaryButton = {
                        Button(
                            state = ButtonState(text = "Label", enabled = true, style = ButtonStyle.FILLED),
                            icon = {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = "Button",
                                )
                            },
                            onClick = {
                                showBottomSheetShellSingleButton = false
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    },
                    modifier = Modifier.padding(BottomSheetShellDefaults.buttonBlockPaddings()),
                )
            },
            onDismissRequest = {
                showBottomSheetShellSingleButton = false
            },
        )
    }

    if (showBottomSheetShellTwoButtons) {
        BottomSheetShell(
            uiState =
                BottomSheetShellUIState(
                    title = "Legend name ",
                    subtitle = "Subtitle",
                    description = LOREM,
                ),
            content = {
                Column {
                    LegendRange(
                        regularLegendList,
                    )
                }
            },
            icon = {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = "Button",
                    tint = DHIS2Theme.colorScheme.primary,
                )
            },
            buttonBlock = {
                Row(
                    modifier = Modifier.padding(BottomSheetShellDefaults.buttonBlockPaddings()),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Button(
                        state = ButtonState(text = "Label", enabled = true, style = ButtonStyle.OUTLINED),
                        modifier = Modifier.weight(0.5f),
                        icon = {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = "Button",
                            )
                        },
                        onClick = {
                            showBottomSheetShellTwoButtons = false
                        },
                    )

                    Spacer(Modifier.size(Spacing.Spacing8))
                    Button(
                        state = ButtonState(text = "Label", enabled = true, style = ButtonStyle.FILLED),
                        modifier = Modifier.weight(0.5f),
                        icon = {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = "Button",
                            )
                        },
                        onClick = {
                        },
                    )
                }
            },
            onDismissRequest = {
                showBottomSheetShellTwoButtons = false
            },
        )
    }

    if (showBottomSheetWithSearchBar) {
        var searchQuery by rememberSaveable { mutableStateOf("") }

        BottomSheetShell(
            uiState =
                BottomSheetShellUIState(
                    title = "Bottom Sheet with Search Bar",
                    subtitle = "Subtitle",
                    description = LOREM,
                ),
            content = {
                Column {
                    LegendRange(
                        regularLegendList,
                    )
                }
            },
            icon = {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = "Button",
                    tint = DHIS2Theme.colorScheme.primary,
                )
            },
            buttonBlock = {
                ButtonBlock(
                    modifier = Modifier.padding(BottomSheetShellDefaults.buttonBlockPaddings()),
                    primaryButton = {
                        Button(
                            state = ButtonState(text = "Label", enabled = true, style = ButtonStyle.OUTLINED),
                            icon = {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = "Button",
                                )
                            },
                            onClick = {
                                showBottomSheetShellTwoButtons = false
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    },
                    secondaryButton = {
                        Button(
                            state = ButtonState(text = "Label", enabled = true, style = ButtonStyle.FILLED),
                            icon = {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = "Button",
                                )
                            },
                            onClick = {
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    },
                )
            },
            onSearchQueryChange = { searchQuery = it },
            onSearch = { searchQuery = it },
            onDismissRequest = {
                showBottomSheetWithSearchBar = false
            },
        )
    }

    if (showBottomSheetWithoutTitle) {
        var searchQuery by rememberSaveable { mutableStateOf("") }

        BottomSheetShell(
            uiState = BottomSheetShellUIState(),
            content = {
                Column {
                    LegendRange(
                        regularLegendList,
                    )
                }
            },
            icon = {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = "Button",
                    tint = DHIS2Theme.colorScheme.primary,
                )
            },
            onSearchQueryChange = { searchQuery = it },
            onSearch = { searchQuery = it },
            onDismissRequest = {
                showBottomSheetWithoutTitle = false
            },
        )
    }

    if (showBottomSheetWithoutContent) {
        BottomSheetShell(
            uiState =
                BottomSheetShellUIState(
                    showTopSectionDivider = true,
                    showBottomSectionDivider = false,
                ),
            content = null,
            icon = {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = "Button",
                    tint = DHIS2Theme.colorScheme.primary,
                )
            },
            buttonBlock = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(BottomSheetShellDefaults.buttonBlockPaddings()),
                ) {
                    Button(
                        state = ButtonState(text = "Cancel"),
                        modifier = Modifier.weight(1f),
                        onClick = {
                            showBottomSheetWithoutContent = false
                        },
                    )

                    Spacer(Modifier.requiredWidth(16.dp))

                    Button(
                        state = ButtonState(text = "Delete", style = ButtonStyle.FILLED, colorStyle = ColorStyle.ERROR),
                        modifier = Modifier.weight(1f),
                        onClick = {
                            showBottomSheetWithoutContent = false
                        },
                    )
                }
            },
            onDismissRequest = {
                showBottomSheetWithoutContent = false
            },
        )
    }

    ColumnScreenContainer(title = BottomSheets.BOTTOM_SHEET.label) {
        ColumnComponentContainer(subTitle = "Legend type bottom sheet shell") {
            Button(
                state = ButtonState(text = "Show Modal", enabled = true, style = ButtonStyle.FILLED),
                onClick = {
                    showLegendBottomSheetShell = !showLegendBottomSheetShell
                },
            )
        }

        ColumnComponentContainer(subTitle = "Bottom sheet shell with scrollable content") {
            Button(
                state = ButtonState(text = "Show Modal", enabled = true, style = ButtonStyle.FILLED),
                onClick = {
                    showBottomSheetShellScrollableContent = !showBottomSheetShellScrollableContent
                },
            )
        }

        ColumnComponentContainer(subTitle = "Bottom sheet shell with with maximum expansion ") {
            Button(
                state = ButtonState(text = "Show Modal", enabled = true, style = ButtonStyle.FILLED),
                onClick = {
                    showBottomSheetShellMaxExpansion = !showBottomSheetShellScrollableContent
                },
            )
        }
        ColumnComponentContainer(subTitle = "Bottom sheet shell with single button") {
            Button(
                state = ButtonState(text = "Show Modal", enabled = true, style = ButtonStyle.FILLED),
                onClick = {
                    showBottomSheetShellSingleButton = !showBottomSheetShellSingleButton
                },
            )
        }

        ColumnComponentContainer(subTitle = "Bottom sheet shell with two buttons") {
            Button(
                state = ButtonState(text = "Show Modal", enabled = true, style = ButtonStyle.FILLED),
                onClick = {
                    showBottomSheetShellTwoButtons = !showBottomSheetShellTwoButtons
                },
            )
        }

        ColumnComponentContainer(subTitle = "Bottom sheet shell with for devices with edge to edge enabled") {
            Button(
                state = ButtonState(text = "Show Modal", enabled = true, style = ButtonStyle.FILLED),
                onClick = {
                    showBottomSheetWithAndroid35Paddings = !showBottomSheetWithAndroid35Paddings
                },
            )
        }

        ColumnComponentContainer(subTitle = "Bottom sheet shell with search bar") {
            Button(
                state = ButtonState(text = "Show Modal", enabled = true, style = ButtonStyle.FILLED),
                onClick = {
                    showBottomSheetWithSearchBar = !showBottomSheetWithSearchBar
                },
            )
        }

        ColumnComponentContainer(subTitle = "Bottom sheet shell without title") {
            Button(
                state = ButtonState(text = "Show Modal", enabled = true, style = ButtonStyle.FILLED),
                onClick = {
                    showBottomSheetWithoutTitle = !showBottomSheetWithoutTitle
                },
            )
        }

        ColumnComponentContainer(subTitle = "Bottom sheet shell without content") {
            Button(
                state = ButtonState(text = "Show Modal", enabled = true, style = ButtonStyle.FILLED),
                onClick = {
                    showBottomSheetWithoutContent = !showBottomSheetWithoutContent
                },
            )
        }
    }
}
