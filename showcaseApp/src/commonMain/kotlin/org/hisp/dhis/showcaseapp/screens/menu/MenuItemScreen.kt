package org.hisp.dhis.showcaseapp.screens.menu

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowRight
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Done
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.hisp.dhis.mobile.ui.designsystem.component.ColumnComponentContainer
import org.hisp.dhis.mobile.ui.designsystem.component.ColumnScreenContainer
import org.hisp.dhis.mobile.ui.designsystem.component.menu.MenuItem
import org.hisp.dhis.mobile.ui.designsystem.component.menu.MenuItemData
import org.hisp.dhis.mobile.ui.designsystem.component.menu.MenuItemState
import org.hisp.dhis.mobile.ui.designsystem.component.menu.MenuItemStyle
import org.hisp.dhis.mobile.ui.designsystem.component.menu.MenuLeadingElement
import org.hisp.dhis.mobile.ui.designsystem.component.menu.MenuTrailingElement
import org.hisp.dhis.showcaseapp.screens.Groups

@Composable
fun MenuItemScreen() {
    ColumnScreenContainer(title = Groups.MENU.label) {
        ColumnComponentContainer(subTitle = "Menu list item") {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    MenuItem(
                        modifier = Modifier.weight(1f),
                        menuItemData =
                            MenuItemData(
                                id = "menu_item",
                                label = "Menu Item",
                                supportingText = "Support Text",
                                showDivider = true,
                                leadingElement =
                                    MenuLeadingElement.Icon(
                                        icon = Icons.Outlined.Done,
                                    ),
                                trailingElement =
                                    MenuTrailingElement.Icon(
                                        icon = Icons.AutoMirrored.Outlined.ArrowRight,
                                    ),
                            ),
                        onItemClick = {},
                    )

                    MenuItem(
                        modifier = Modifier.weight(1f),
                        menuItemData =
                            MenuItemData(
                                id = "menu_item",
                                label = "Menu Item",
                                supportingText = "Support Text",
                                showDivider = true,
                                style = MenuItemStyle.ALERT,
                                leadingElement =
                                    MenuLeadingElement.Icon(
                                        icon = Icons.Outlined.Done,
                                    ),
                                trailingElement =
                                    MenuTrailingElement.Icon(
                                        icon = Icons.AutoMirrored.Outlined.ArrowRight,
                                    ),
                            ),
                        onItemClick = {},
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    MenuItem(
                        modifier = Modifier.weight(1f),
                        menuItemData =
                            MenuItemData(
                                id = "menu_item",
                                label = "Menu Item",
                                supportingText = "Support Text",
                                showDivider = true,
                                state = MenuItemState.SELECTED,
                                leadingElement =
                                    MenuLeadingElement.Icon(
                                        icon = Icons.Outlined.Done,
                                    ),
                                trailingElement =
                                    MenuTrailingElement.Icon(
                                        icon = Icons.AutoMirrored.Outlined.ArrowRight,
                                    ),
                            ),
                        onItemClick = {},
                    )

                    MenuItem(
                        modifier = Modifier.weight(1f),
                        menuItemData =
                            MenuItemData(
                                id = "menu_item",
                                label = "Menu Item",
                                supportingText = "Support Text",
                                showDivider = true,
                                state = MenuItemState.SELECTED,
                                style = MenuItemStyle.ALERT,
                                leadingElement =
                                    MenuLeadingElement.Icon(
                                        icon = Icons.Outlined.Done,
                                    ),
                                trailingElement =
                                    MenuTrailingElement.Icon(
                                        icon = Icons.AutoMirrored.Outlined.ArrowRight,
                                    ),
                            ),
                        onItemClick = {},
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    MenuItem(
                        modifier = Modifier.weight(1f),
                        menuItemData =
                            MenuItemData(
                                id = "menu_item",
                                label = "Menu Item",
                                supportingText = "Support Text",
                                showDivider = true,
                                state = MenuItemState.DISABLED,
                                leadingElement =
                                    MenuLeadingElement.Icon(
                                        icon = Icons.Outlined.Done,
                                    ),
                                trailingElement =
                                    MenuTrailingElement.Icon(
                                        icon = Icons.AutoMirrored.Outlined.ArrowRight,
                                    ),
                            ),
                        onItemClick = {},
                    )

                    MenuItem(
                        modifier = Modifier.weight(1f),
                        menuItemData =
                            MenuItemData(
                                id = "menu_item",
                                label = "Menu Item",
                                supportingText = "Support Text",
                                showDivider = true,
                                state = MenuItemState.DISABLED,
                                style = MenuItemStyle.ALERT,
                                leadingElement =
                                    MenuLeadingElement.Icon(
                                        icon = Icons.Outlined.Done,
                                    ),
                                trailingElement =
                                    MenuTrailingElement.Icon(
                                        icon = Icons.AutoMirrored.Outlined.ArrowRight,
                                    ),
                            ),
                        onItemClick = {},
                    )
                }
            }
        }

        ColumnComponentContainer(subTitle = "Menu item with leading element variations") {
            MenuItem(
                menuItemData =
                    MenuItemData(
                        id = "menu_item",
                        label = "No Leading Element",
                    ),
                onItemClick = {},
            )

            MenuItem(
                menuItemData =
                    MenuItemData(
                        id = "menu_item",
                        label = "Indent Leading Element",
                        leadingElement = MenuLeadingElement.Indent,
                    ),
                onItemClick = {},
            )

            MenuItem(
                menuItemData =
                    MenuItemData(
                        id = "menu_item",
                        label = "Icon Leading Element",
                        leadingElement =
                            MenuLeadingElement.Icon(
                                icon = Icons.Outlined.Check,
                            ),
                    ),
                onItemClick = {},
            )

            MenuItem(
                menuItemData =
                    MenuItemData(
                        id = "menu_item",
                        label = "Selected Indent Leading Element",
                        leadingElement = MenuLeadingElement.Indent,
                        state = MenuItemState.SELECTED,
                    ),
                onItemClick = {},
            )

            MenuItem(
                menuItemData =
                    MenuItemData(
                        id = "menu_item",
                        label = "Selected Icon Leading Element",
                        leadingElement =
                            MenuLeadingElement.Icon(
                                icon = Icons.Outlined.Check,
                            ),
                        state = MenuItemState.SELECTED,
                    ),
                onItemClick = {},
            )

            MenuItem(
                menuItemData =
                    MenuItemData(
                        id = "menu_item",
                        label = "Disabled Indent Leading Element",
                        leadingElement = MenuLeadingElement.Indent,
                        state = MenuItemState.DISABLED,
                    ),
                onItemClick = {},
            )

            MenuItem(
                menuItemData =
                    MenuItemData(
                        id = "menu_item",
                        label = "Disabled Icon Leading Element",
                        leadingElement =
                            MenuLeadingElement.Icon(
                                icon = Icons.Outlined.Check,
                            ),
                        state = MenuItemState.DISABLED,
                    ),
                onItemClick = {},
            )
        }

        ColumnComponentContainer(subTitle = "Menu item with divider") {
            MenuItem(
                menuItemData =
                    MenuItemData(
                        id = "menu_item",
                        label = "Menu Item",
                        showDivider = true,
                    ),
                onItemClick = {},
            )
        }

        ColumnComponentContainer(subTitle = "Menu item with trailing element variations") {
            MenuItem(
                menuItemData =
                    MenuItemData(
                        id = "menu_item",
                        label = "No Trailing Element",
                        leadingElement =
                            MenuLeadingElement.Icon(
                                icon = Icons.Outlined.Check,
                            ),
                    ),
                onItemClick = {},
            )

            MenuItem(
                menuItemData =
                    MenuItemData(
                        id = "menu_item",
                        label = "Icon Trailing Element",
                        leadingElement =
                            MenuLeadingElement.Icon(
                                icon = Icons.Outlined.Check,
                            ),
                        trailingElement =
                            MenuTrailingElement.Icon(
                                icon = Icons.AutoMirrored.Outlined.ArrowRight,
                            ),
                    ),
                onItemClick = {},
            )

            MenuItem(
                menuItemData =
                    MenuItemData(
                        id = "menu_item",
                        label = "Text Trailing Element",
                        leadingElement =
                            MenuLeadingElement.Icon(
                                icon = Icons.Outlined.Check,
                            ),
                        trailingElement =
                            MenuTrailingElement.Text(
                                text = "⌘C",
                            ),
                    ),
                onItemClick = {},
            )

            MenuItem(
                menuItemData =
                    MenuItemData(
                        id = "menu_item",
                        label = "Selected Icon Trailing Element",
                        state = MenuItemState.SELECTED,
                        leadingElement =
                            MenuLeadingElement.Icon(
                                icon = Icons.Outlined.Check,
                            ),
                        trailingElement =
                            MenuTrailingElement.Icon(
                                icon = Icons.AutoMirrored.Outlined.ArrowRight,
                            ),
                    ),
                onItemClick = {},
            )

            MenuItem(
                menuItemData =
                    MenuItemData(
                        id = "menu_item",
                        label = "Selected Text Trailing Element",
                        state = MenuItemState.SELECTED,
                        leadingElement =
                            MenuLeadingElement.Icon(
                                icon = Icons.Outlined.Check,
                            ),
                        trailingElement =
                            MenuTrailingElement.Text(
                                text = "⌘C",
                            ),
                    ),
                onItemClick = {},
            )

            MenuItem(
                menuItemData =
                    MenuItemData(
                        id = "menu_item",
                        label = "Disabled Icon Trailing Element",
                        state = MenuItemState.DISABLED,
                        leadingElement =
                            MenuLeadingElement.Icon(
                                icon = Icons.Outlined.Check,
                            ),
                        trailingElement =
                            MenuTrailingElement.Icon(
                                icon = Icons.AutoMirrored.Outlined.ArrowRight,
                            ),
                    ),
                onItemClick = {},
            )

            MenuItem(
                menuItemData =
                    MenuItemData(
                        id = "menu_item",
                        label = "Disabled Text Trailing Element",
                        state = MenuItemState.DISABLED,
                        leadingElement =
                            MenuLeadingElement.Icon(
                                icon = Icons.Outlined.Check,
                            ),
                        trailingElement =
                            MenuTrailingElement.Text(
                                text = "⌘C",
                            ),
                    ),
                onItemClick = {},
            )
        }

        ColumnComponentContainer(subTitle = "Alert Menu item with leading element variations") {
            MenuItem(
                menuItemData =
                    MenuItemData(
                        id = "menu_item",
                        label = "No Leading Element",
                        style = MenuItemStyle.ALERT,
                    ),
                onItemClick = {},
            )

            MenuItem(
                menuItemData =
                    MenuItemData(
                        id = "menu_item",
                        label = "Indent Leading Element",
                        leadingElement = MenuLeadingElement.Indent,
                        style = MenuItemStyle.ALERT,
                    ),
                onItemClick = {},
            )

            MenuItem(
                menuItemData =
                    MenuItemData(
                        id = "menu_item",
                        label = "Icon Leading Element",
                        leadingElement =
                            MenuLeadingElement.Icon(
                                icon = Icons.Outlined.Check,
                            ),
                        style = MenuItemStyle.ALERT,
                    ),
                onItemClick = {},
            )

            MenuItem(
                menuItemData =
                    MenuItemData(
                        id = "menu_item",
                        label = "Selected Indent Leading Element",
                        leadingElement = MenuLeadingElement.Indent,
                        style = MenuItemStyle.ALERT,
                        state = MenuItemState.SELECTED,
                    ),
                onItemClick = {},
            )

            MenuItem(
                menuItemData =
                    MenuItemData(
                        id = "menu_item",
                        label = "Selected Icon Leading Element",
                        leadingElement =
                            MenuLeadingElement.Icon(
                                icon = Icons.Outlined.Check,
                            ),
                        style = MenuItemStyle.ALERT,
                        state = MenuItemState.SELECTED,
                    ),
                onItemClick = {},
            )

            MenuItem(
                menuItemData =
                    MenuItemData(
                        id = "menu_item",
                        label = "Disabled Indent Leading Element",
                        leadingElement = MenuLeadingElement.Indent,
                        style = MenuItemStyle.ALERT,
                        state = MenuItemState.DISABLED,
                    ),
                onItemClick = {},
            )

            MenuItem(
                menuItemData =
                    MenuItemData(
                        id = "menu_item",
                        label = "Diasbled Icon Leading Element",
                        leadingElement =
                            MenuLeadingElement.Icon(
                                icon = Icons.Outlined.Check,
                            ),
                        style = MenuItemStyle.ALERT,
                        state = MenuItemState.DISABLED,
                    ),
                onItemClick = {},
            )
        }

        ColumnComponentContainer(subTitle = "Alert Menu item with divider") {
            MenuItem(
                menuItemData =
                    MenuItemData(
                        id = "menu_item",
                        label = "Menu Item",
                        showDivider = true,
                        style = MenuItemStyle.ALERT,
                    ),
                onItemClick = {},
            )
        }

        ColumnComponentContainer(subTitle = "Alert Menu item with trailing element variations") {
            MenuItem(
                menuItemData =
                    MenuItemData(
                        id = "menu_item",
                        label = "No Trailing Element",
                        style = MenuItemStyle.ALERT,
                        leadingElement =
                            MenuLeadingElement.Icon(
                                icon = Icons.Outlined.Check,
                            ),
                    ),
                onItemClick = {},
            )

            MenuItem(
                menuItemData =
                    MenuItemData(
                        id = "menu_item",
                        label = "Icon Trailing Element",
                        style = MenuItemStyle.ALERT,
                        leadingElement =
                            MenuLeadingElement.Icon(
                                icon = Icons.Outlined.Check,
                            ),
                        trailingElement =
                            MenuTrailingElement.Icon(
                                icon = Icons.AutoMirrored.Outlined.ArrowRight,
                            ),
                    ),
                onItemClick = {},
            )

            MenuItem(
                menuItemData =
                    MenuItemData(
                        id = "menu_item",
                        label = "Text Trailing Element",
                        style = MenuItemStyle.ALERT,
                        leadingElement =
                            MenuLeadingElement.Icon(
                                icon = Icons.Outlined.Check,
                            ),
                        trailingElement =
                            MenuTrailingElement.Text(
                                text = "⌘C",
                            ),
                    ),
                onItemClick = {},
            )

            MenuItem(
                menuItemData =
                    MenuItemData(
                        id = "menu_item",
                        label = "Selected Icon Trailing Element",
                        style = MenuItemStyle.ALERT,
                        state = MenuItemState.SELECTED,
                        leadingElement =
                            MenuLeadingElement.Icon(
                                icon = Icons.Outlined.Check,
                            ),
                        trailingElement =
                            MenuTrailingElement.Icon(
                                icon = Icons.AutoMirrored.Outlined.ArrowRight,
                            ),
                    ),
                onItemClick = {},
            )

            MenuItem(
                menuItemData =
                    MenuItemData(
                        id = "menu_item",
                        label = "Selected Text Trailing Element",
                        style = MenuItemStyle.ALERT,
                        state = MenuItemState.SELECTED,
                        leadingElement =
                            MenuLeadingElement.Icon(
                                icon = Icons.Outlined.Check,
                            ),
                        trailingElement =
                            MenuTrailingElement.Text(
                                text = "⌘C",
                            ),
                    ),
                onItemClick = {},
            )

            MenuItem(
                menuItemData =
                    MenuItemData(
                        id = "menu_item",
                        label = "Disabled Icon Trailing Element",
                        state = MenuItemState.DISABLED,
                        style = MenuItemStyle.ALERT,
                        leadingElement =
                            MenuLeadingElement.Icon(
                                icon = Icons.Outlined.Check,
                            ),
                        trailingElement =
                            MenuTrailingElement.Icon(
                                icon = Icons.AutoMirrored.Outlined.ArrowRight,
                            ),
                    ),
                onItemClick = {},
            )

            MenuItem(
                menuItemData =
                    MenuItemData(
                        id = "menu_item",
                        label = "Disabled Text Trailing Element",
                        state = MenuItemState.DISABLED,
                        style = MenuItemStyle.ALERT,
                        leadingElement =
                            MenuLeadingElement.Icon(
                                icon = Icons.Outlined.Check,
                            ),
                        trailingElement =
                            MenuTrailingElement.Text(
                                text = "⌘C",
                            ),
                    ),
                onItemClick = {},
            )
        }
    }
}
