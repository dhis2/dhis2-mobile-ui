package org.hisp.dhis.mobile.ui.designsystem

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import org.hisp.dhis.mobile.ui.designsystem.component.AdditionalInfoItem
import org.hisp.dhis.mobile.ui.designsystem.component.Button
import org.hisp.dhis.mobile.ui.designsystem.component.ButtonState
import org.hisp.dhis.mobile.ui.designsystem.component.ButtonStyle
import org.hisp.dhis.mobile.ui.designsystem.component.InfoCard
import org.hisp.dhis.mobile.ui.designsystem.component.ListCardDescriptionModel
import org.hisp.dhis.mobile.ui.designsystem.component.ListCardTitleModel
import org.hisp.dhis.mobile.ui.designsystem.component.state.rememberAdditionalInfoColumnState
import org.hisp.dhis.mobile.ui.designsystem.component.state.rememberListCardState
import org.hisp.dhis.mobile.ui.designsystem.theme.DHIS2Theme
import org.hisp.dhis.mobile.ui.designsystem.theme.Spacing
import org.jetbrains.compose.resources.PreviewContextConfigurationEffect
import org.junit.Rule
import org.junit.Test

class InfoCardSnapshotTest {
    @get:Rule
    val paparazzi = paparazzi()

    @Test
    fun launchInfoCard() {
        paparazzi.themedSnapshots {
            CompositionLocalProvider(LocalInspectionMode provides true) {
                PreviewContextConfigurationEffect()
            }
            Column(
                verticalArrangement = Arrangement.spacedBy(Spacing.Spacing4),
                modifier = Modifier.padding(horizontal = Spacing.Spacing8),
            ) {
                // Avatar, description, additional info list and additional content.
                InfoCard(
                    listCardState =
                        rememberListCardState(
                            title = ListCardTitleModel(text = "About the app"),
                            description = ListCardDescriptionModel(text = "DHIS2 Android Capture App"),
                            additionalInfoColumnState =
                                rememberAdditionalInfoColumnState(
                                    additionalInfoList =
                                        listOf(
                                            AdditionalInfoItem(key = "Version", value = "3.6.0", isConstantItem = true),
                                            AdditionalInfoItem(
                                                key = "Server",
                                                value = "https://play.dhis2.org",
                                                isConstantItem = true,
                                            ),
                                        ),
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
                            color = DHIS2Theme.colorScheme.onSurface,
                            text = "Custom content placed below the additional info list.",
                        )
                    },
                )

                // Loading without a sync progress item (no syncing row), additional content and action button.
                InfoCard(
                    listCardState =
                        rememberListCardState(
                            title = ListCardTitleModel(text = "Privacy policy"),
                            additionalInfoColumnState =
                                rememberAdditionalInfoColumnState(
                                    additionalInfoList = emptyList(),
                                ),
                            loading = true,
                        ),
                    additionalContent = {
                        Text(
                            modifier = Modifier.padding(bottom = Spacing.Spacing8),
                            text = "Tap the card to read the privacy policy.",
                            color = DHIS2Theme.colorScheme.onSurface,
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
}
