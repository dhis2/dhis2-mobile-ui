@file:Suppress("DEPRECATION")

package org.hisp.dhis.mobile.ui.designsystem

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.SyncDisabled
import androidx.compose.material3.Icon
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalInspectionMode
import org.hisp.dhis.mobile.ui.designsystem.component.AdditionalInfoItem
import org.hisp.dhis.mobile.ui.designsystem.component.Avatar
import org.hisp.dhis.mobile.ui.designsystem.component.AvatarStyleData
import org.hisp.dhis.mobile.ui.designsystem.component.Button
import org.hisp.dhis.mobile.ui.designsystem.component.ButtonState
import org.hisp.dhis.mobile.ui.designsystem.component.ButtonStyle
import org.hisp.dhis.mobile.ui.designsystem.component.ExpandableItemColumn
import org.hisp.dhis.mobile.ui.designsystem.component.ImageCardData
import org.hisp.dhis.mobile.ui.designsystem.component.ListCardDescriptionModel
import org.hisp.dhis.mobile.ui.designsystem.component.ListCardTitleModel
import org.hisp.dhis.mobile.ui.designsystem.component.MetadataAvatarSize
import org.hisp.dhis.mobile.ui.designsystem.component.VerticalInfoListCard
import org.hisp.dhis.mobile.ui.designsystem.component.state.rememberAdditionalInfoColumnState
import org.hisp.dhis.mobile.ui.designsystem.component.state.rememberListCardState
import org.hisp.dhis.mobile.ui.designsystem.theme.DHIS2Theme
import org.jetbrains.compose.resources.PreviewContextConfigurationEffect
import org.junit.Ignore
import org.junit.Rule
import org.junit.Test

class ExpandableItemColumnSnapshotTest {
    @get:Rule
    val paparazzi = paparazzi()

    @Ignore(
        "This screen is performing layout calculations and does an 'animation effect'" +
            "causing the screenshot to be taken before the final layout is displayed." +
            "Paparazzi has an issue but as of version 1.3.5 it is not fixed." +
            "https://github.com/cashapp/paparazzi/issues/1757",
    )
    @Test
    fun launchAvatarTest() {
        paparazzi.themedSnapshots {
            CompositionLocalProvider(LocalInspectionMode provides true) {
                PreviewContextConfigurationEffect()
            }
            val items = listOf("Program number 1", "Program number 2")
            ExpandableItemColumn(
                modifier = Modifier.fillMaxSize().graphicsLayer { clip = false },
                itemList = items,
            ) { item, verticalPadding, onSizeChanged ->
                print("itemVerticalPadding: $verticalPadding")
                val index = items.indexOf(item)
                VerticalInfoListCard(
                    listCardState =
                        rememberListCardState(
                            title = ListCardTitleModel(text = item),
                            lastUpdated = "12 min",
                            description = ListCardDescriptionModel(text = "200 patients"),
                            additionalInfoColumnState =
                                rememberAdditionalInfoColumnState(
                                    additionalInfoList =
                                        buildList {
                                            if (index != 0) {
                                                add(
                                                    AdditionalInfoItem(
                                                        icon = {
                                                            Icon(
                                                                imageVector = Icons.Outlined.SyncDisabled,
                                                                contentDescription = "Sync disabled",
                                                                tint = DHIS2Theme.extendedColors.onSurfaceLight,
                                                            )
                                                        },
                                                        value = "Not synced",
                                                        color = DHIS2Theme.extendedColors.onSurfaceLight,
                                                    ),
                                                )
                                            }
                                            add(
                                                AdditionalInfoItem(
                                                    value = "this is a description",
                                                    color = DHIS2Theme.extendedColors.onSurfaceLight,
                                                ),
                                            )
                                        },
                                    expandLabelText = "Show description",
                                    shrinkLabelText = "Hide description",
                                    syncProgressItem =
                                        AdditionalInfoItem(
                                            icon = {
                                                Icon(
                                                    imageVector = Icons.Outlined.Sync,
                                                    contentDescription = "Icon Button",
                                                    tint = DHIS2Theme.colorScheme.primary,
                                                )
                                            },
                                            value = "Syncing...",
                                            color = DHIS2Theme.colorScheme.primary,
                                            isConstantItem = false,
                                        ),
                                ),
                            loading = false,
                            expandable = true,
                            itemVerticalPadding = verticalPadding,
                        ),
                    listAvatar = {
                        Avatar(
                            style =
                                AvatarStyleData.Metadata(
                                    imageCardData =
                                        ImageCardData.IconCardData(
                                            uid = "",
                                            label = "",
                                            iconRes = "dhis2_microscope_outline",
                                            iconTint = DHIS2Theme.colorScheme.primary,
                                        ),
                                    avatarSize = MetadataAvatarSize.L(),
                                    tintColor = DHIS2Theme.colorScheme.primary,
                                ),
                        )
                    },
                    onCardClick = {},
                    actionButton = {
                        if (index != 0) {
                            Button(
                                state = ButtonState(text = "Retry sync", style = ButtonStyle.TONAL),
                                icon = {
                                    Icon(
                                        imageVector = Icons.Outlined.Sync,
                                        contentDescription = "Icon Button",
                                        tint = DHIS2Theme.colorScheme.onPrimaryContainer,
                                    )
                                },
                                onClick = {},
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    },
                    onSizeChanged = onSizeChanged,
                )
            }
        }
    }
}
