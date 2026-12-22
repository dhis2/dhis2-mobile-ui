package org.hisp.dhis.mobile.ui.designsystem.component.menu

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import org.hisp.dhis.mobile.ui.designsystem.theme.DHIS2Theme
import org.hisp.dhis.mobile.ui.designsystem.theme.DHISShapes
import org.hisp.dhis.mobile.ui.designsystem.theme.Shape

@Composable
fun <T> DropDownMenu(
    items: List<MenuItemData<T>>,
    onDismissRequest: () -> Unit,
    onItemClick: (T) -> Unit,
    modifier: Modifier = Modifier,
    expanded: Boolean = false,
    offset: DpOffset = DpOffset(0.dp, 0.dp),
    selectedItemIndex: Int? = null,
) {
    MaterialTheme(shapes = DHISShapes.copy(extraSmall = Shape.Small)) {
        DropdownMenu(
            modifier =
                modifier
                    .background(DHIS2Theme.colorScheme.surfaceContainerLow)
                    .widthIn(min = 270.dp),
            expanded = expanded,
            onDismissRequest = onDismissRequest,
            offset = offset,
        ) {
            items.forEachIndexed { index, item ->
                MenuItem(
                    menuItemData =
                        item.copy(
                            state =
                                if (selectedItemIndex == index) {
                                    MenuItemState.SELECTED
                                } else {
                                    item.state
                                },
                        ),
                    onItemClick = {
                        onItemClick(item.id)
                    },
                )
            }
        }
    }
}
