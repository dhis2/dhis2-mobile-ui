package org.hisp.dhis.mobile.ui.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntSize
import org.hisp.dhis.mobile.ui.designsystem.component.state.ListCardState

/**
 * DHIS2 InfoCard.
 * Component that replicates the behaviour of [ListCard] but allows custom content to be added.
 * The additional info column does not require a sync progress item.
 * @param listCardState: state containing all configurations for the card.
 * @param modifier: allows a modifier to be passed externally.
 * @param listAvatar: composable element to be used as avatar.
 * @param additionalContent: composable placed under the additional info list and above the action button.
 * @param actionButton: composable parameter for the action button.
 * @param onCardClick: gives access to click event on the main container. When null, and the card is not
 * selectable, the card is not clickable and no ripple is shown.
 * @param onSizeChanged: callback for size changes, required if the card is expandable.
 * @param onCardSelected: gives access to the selection event of the card.
 */
@Composable
fun InfoCard(
    listCardState: ListCardState,
    modifier: Modifier = Modifier,
    listAvatar: (@Composable () -> Unit)? = null,
    additionalContent: (@Composable () -> Unit)? = null,
    actionButton: @Composable (() -> Unit)? = null,
    onCardClick: (() -> Unit)? = null,
    onSizeChanged: ((IntSize) -> Unit)? = null,
    onCardSelected: ((SelectionState) -> Unit)? = null,
) {
    BaseCard(
        modifier = modifier,
        showShadow = listCardState.shadow,
        onCardClick = onCardClick,
        expandable = listCardState.expandable,
        itemVerticalPadding = listCardState.itemVerticalPadding,
        onSizeChanged = onSizeChanged,
        selectionMode = listCardState.selectionState,
        onCardSelected =
            onCardSelected?.let { onSelectedChange ->
                { onSelectedChange(listCardState.selectionState.changeState()) }
            },
        paddingValues =
            getPaddingValues(
                expandable = listCardState.expandable,
                hasShadow = listCardState.shadow,
                hasAvatar = listAvatar != null,
            ),
    ) {
        HorizontalListCardContent(
            listCardState = listCardState,
            listAvatar = listAvatar,
            additionalContent = additionalContent,
            actionButton = actionButton,
        )
    }
}
