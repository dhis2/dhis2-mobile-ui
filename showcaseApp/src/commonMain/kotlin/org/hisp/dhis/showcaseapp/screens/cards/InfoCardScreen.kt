package org.hisp.dhis.showcaseapp.screens.cards

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.hisp.dhis.mobile.ui.designsystem.component.AdditionalInfoItem
import org.hisp.dhis.mobile.ui.designsystem.component.Button
import org.hisp.dhis.mobile.ui.designsystem.component.ButtonState
import org.hisp.dhis.mobile.ui.designsystem.component.ButtonStyle
import org.hisp.dhis.mobile.ui.designsystem.component.ColumnComponentContainer
import org.hisp.dhis.mobile.ui.designsystem.component.ColumnScreenContainer
import org.hisp.dhis.mobile.ui.designsystem.component.InfoCard
import org.hisp.dhis.mobile.ui.designsystem.component.ListCardDescriptionModel
import org.hisp.dhis.mobile.ui.designsystem.component.ListCardTitleModel
import org.hisp.dhis.mobile.ui.designsystem.component.state.rememberAdditionalInfoColumnState
import org.hisp.dhis.mobile.ui.designsystem.component.state.rememberListCardState
import org.hisp.dhis.mobile.ui.designsystem.theme.DHIS2Theme
import org.hisp.dhis.mobile.ui.designsystem.theme.Spacing

private val aboutInfoList =
    listOf(
        AdditionalInfoItem(key = "Version", value = "3.6.0", isConstantItem = true),
        AdditionalInfoItem(key = "Server", value = "https://play.dhis2.org", isConstantItem = true),
        AdditionalInfoItem(key = "User", value = "admin", isConstantItem = true),
    )

@Composable
fun InfoCardScreen() {
    ColumnScreenContainer(title = Cards.INFO_CARD.label) {
        ColumnComponentContainer(subTitle = "Info card with additional content (not clickable)") {
            InfoCard(
                listCardState =
                    rememberListCardState(
                        title = ListCardTitleModel(text = "About the app"),
                        description = ListCardDescriptionModel(text = "DHIS2 Android Capture App"),
                        additionalInfoColumnState =
                            rememberAdditionalInfoColumnState(
                                additionalInfoList = aboutInfoList,
                            ),
                    ),
                listAvatar = {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = DHIS2Theme.colorScheme.primary,
                    )
                },
                additionalContent = {
                    Text(
                        modifier = Modifier.padding(vertical = Spacing.Spacing8),
                        text = "Any custom content can be placed here, below the additional info list.",
                    )
                },
            )
        }

        ColumnComponentContainer(subTitle = "Clickable info card with action button") {
            InfoCard(
                listCardState =
                    rememberListCardState(
                        title = ListCardTitleModel(text = "Privacy policy"),
                        additionalInfoColumnState =
                            rememberAdditionalInfoColumnState(
                                additionalInfoList = emptyList(),
                            ),
                    ),
                additionalContent = {
                    Text(
                        modifier = Modifier.padding(bottom = Spacing.Spacing8),
                        text = "Tap the card to read the privacy policy.",
                    )
                },
                actionButton = {
                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        state = ButtonState(text = "Open", style = ButtonStyle.TONAL),
                        onClick = {},
                    )
                },
                onCardClick = {},
            )
        }
    }
}
