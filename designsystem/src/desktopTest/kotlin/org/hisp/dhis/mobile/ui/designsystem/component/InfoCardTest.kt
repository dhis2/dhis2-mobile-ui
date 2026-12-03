package org.hisp.dhis.mobile.ui.designsystem.component

import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import org.hisp.dhis.mobile.ui.designsystem.component.state.rememberAdditionalInfoColumnState
import org.hisp.dhis.mobile.ui.designsystem.component.state.rememberListCardState
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class InfoCardTest {
    @get:Rule
    val rule = createComposeRule()

    private val additionalItemList =
        listOf(
            AdditionalInfoItem(key = "Version", value = "3.6.0", isConstantItem = true),
            AdditionalInfoItem(key = "Server", value = "https://play.dhis2.org", isConstantItem = true),
        )

    @Test
    fun shouldDisplayAdditionalContentWithoutSyncProgressItem() {
        rule.setContent {
            InfoCard(
                modifier = Modifier.testTag("INFO_CARD"),
                listCardState =
                    rememberListCardState(
                        title = ListCardTitleModel(text = "About"),
                        additionalInfoColumnState =
                            rememberAdditionalInfoColumnState(additionalInfoList = additionalItemList),
                        loading = true,
                    ),
                additionalContent = {
                    Text(text = "Custom content", modifier = Modifier.testTag("INFO_CARD_ADDITIONAL_CONTENT"))
                },
                actionButton = {
                    Text(text = "Action", modifier = Modifier.testTag("INFO_CARD_ACTION_BUTTON"))
                },
            )
        }
        rule.onNodeWithTag("INFO_CARD").assertExists()
        rule.onNodeWithTag("INFO_CARD_ADDITIONAL_CONTENT").assertExists()
        rule.onNodeWithTag("INFO_CARD_ACTION_BUTTON").assertExists()
    }

    @Test
    fun shouldNotBeClickableWhenNoClickActionIsProvided() {
        rule.setContent {
            InfoCard(
                modifier = Modifier.testTag("INFO_CARD"),
                listCardState =
                    rememberListCardState(
                        title = ListCardTitleModel(text = "About"),
                        additionalInfoColumnState =
                            rememberAdditionalInfoColumnState(additionalInfoList = additionalItemList),
                    ),
            )
        }
        rule.onNodeWithTag("INFO_CARD").assertHasNoClickAction()
    }

    @Test
    fun shouldBeClickableWhenClickActionIsProvided() {
        var clicked = false
        rule.setContent {
            InfoCard(
                modifier = Modifier.testTag("INFO_CARD"),
                listCardState =
                    rememberListCardState(
                        title = ListCardTitleModel(text = "About"),
                        additionalInfoColumnState =
                            rememberAdditionalInfoColumnState(additionalInfoList = additionalItemList),
                    ),
                onCardClick = { clicked = true },
            )
        }
        rule.onNodeWithTag("INFO_CARD").assertHasClickAction().performClick()
        assertTrue(clicked)
    }
}
