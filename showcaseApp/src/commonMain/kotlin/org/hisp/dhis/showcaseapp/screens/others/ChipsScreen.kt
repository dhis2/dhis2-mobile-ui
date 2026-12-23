package org.hisp.dhis.showcaseapp.screens.others

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import org.hisp.dhis.mobile.ui.designsystem.component.AssistChip
import org.hisp.dhis.mobile.ui.designsystem.component.ColumnComponentContainer
import org.hisp.dhis.mobile.ui.designsystem.component.ColumnScreenContainer
import org.hisp.dhis.mobile.ui.designsystem.component.FadingRowComponentContainer
import org.hisp.dhis.mobile.ui.designsystem.component.FilterChip
import org.hisp.dhis.mobile.ui.designsystem.component.InputChip

@Composable
fun ChipsScreen() {
    ColumnScreenContainer(title = "Chip component") {
        ColumnComponentContainer(subTitle = "Input Chips") {
            var isSelected by remember { mutableStateOf(false) }
            var isSelected1 by remember { mutableStateOf(true) }
            var isSelected2 by remember { mutableStateOf(false) }
            var isSelected3 by remember { mutableStateOf(true) }
            InputChip(label = "Label", selected = isSelected, onSelectedChange = { isSelected = it })
            InputChip(label = "Label", selected = !isSelected1, onSelectedChange = { isSelected1 = !it })
            InputChip(
                label = "Label",
                selected = !isSelected2,
                withTrailingIcon = true,
                onSelectedChange = { isSelected2 = !it },
                onIconClick = {},
            )
            InputChip(
                label = "Label",
                selected = !isSelected3,
                withTrailingIcon = true,
                onSelectedChange = { isSelected3 = !it },
                onIconClick = {},
            )
            InputChip(
                label = "Label",
                enabled = false,
            )
        }

        ColumnComponentContainer(subTitle = "Input Chips With badges") {
            InputChip(label = "Label", selected = false, badge = "3")
            InputChip(label = "Label", selected = true, badge = "3")
        }

        ColumnComponentContainer(subTitle = "Filter Chips") {
            var isSelected4 by remember { mutableStateOf(false) }
            FilterChip(label = "Label", selected = isSelected4, onSelectedChange = { isSelected4 = it })
            FilterChip(label = "Label", selected = !isSelected4, onSelectedChange = { isSelected4 = !it })
        }

        ColumnComponentContainer(subTitle = "Filter Chips With badges") {
            FilterChip(label = "Label", selected = true, badge = "3")
            FilterChip(label = "Label", selected = false, badge = "3")
        }

        ColumnComponentContainer(subTitle = "Assist Chips") {
            AssistChip(
                label = "Label",
                onClick = { },
            )
            AssistChip(
                label = "Label",
                icon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "search icon",
                        modifier =
                            Modifier
                                .size(AssistChipDefaults.IconSize),
                    )
                },
                onClick = { },
            )
        }

        ColumnComponentContainer(subTitle = "Assist Chips With badges") {
            AssistChip(
                label = "Label",
                icon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "search icon",
                        modifier =
                            Modifier
                                .size(AssistChipDefaults.IconSize),
                    )
                },
                onClick = {},
                badge = "2",
            )
            AssistChip(
                label = "Label",
                onClick = {},
                badge = "4",
            )
        }

        FadingRowComponentContainer(title = "Fading Row Assist Chips") {
            item {
                AssistChip(
                    label = "This is a Chip",
                    icon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "search icon",
                            modifier =
                                Modifier
                                    .size(AssistChipDefaults.IconSize),
                        )
                    },
                    onClick = {},
                )
            }

            item {
                AssistChip(
                    label = "This is a Chip with a long name to display the fading edge",
                    icon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "search icon",
                            modifier =
                                Modifier
                                    .size(AssistChipDefaults.IconSize),
                        )
                    },
                    onClick = {},
                )
            }
        }
    }
}
