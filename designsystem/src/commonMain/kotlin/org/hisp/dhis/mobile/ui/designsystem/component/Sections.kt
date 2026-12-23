package org.hisp.dhis.mobile.ui.designsystem.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Arrangement.spacedBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsPropertyKey
import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.hisp.dhis.mobile.designsystem.generated.resources.Res
import org.hisp.dhis.mobile.designsystem.generated.resources.error_count
import org.hisp.dhis.mobile.designsystem.generated.resources.warning_count
import org.hisp.dhis.mobile.ui.designsystem.component.SectionSemantics.stateSemantic
import org.hisp.dhis.mobile.ui.designsystem.component.internal.bottomBorder
import org.hisp.dhis.mobile.ui.designsystem.resource.provideStringResource
import org.hisp.dhis.mobile.ui.designsystem.theme.Color.Ash600
import org.hisp.dhis.mobile.ui.designsystem.theme.DHIS2Theme
import org.hisp.dhis.mobile.ui.designsystem.theme.Shape
import org.hisp.dhis.mobile.ui.designsystem.theme.Spacing
import org.hisp.dhis.mobile.ui.designsystem.theme.Spacing.Spacing16
import org.hisp.dhis.mobile.ui.designsystem.theme.Spacing.Spacing24
import org.jetbrains.compose.resources.pluralStringResource

enum class SectionState {
    OPEN,
    CLOSE,
    FIXED,
    NO_HEADER,
    ;

    fun getNextState(): SectionState =
        when (this) {
            OPEN -> CLOSE
            CLOSE -> OPEN
            FIXED -> FIXED
            NO_HEADER -> NO_HEADER
        }
}

/**
 * DHIS2 Section
 * @param title: the title to be shown.
 * @param description: optional description to be shown.
 * @param completedFields: number of completed fields.
 * @param totalFields: total number of fields.
 * @param state: [SectionState] can be OPEN, CLOSE, FIXED or NO_HEADER.
 * @param errorCount: number of errors in section.
 * @param warningCount: number of warnings in section.
 * @param onNextSection: access to next section clicked event.
 * @param onSectionClick: access to section clicked event.
 * @param modifier: optional modifier.
 * @param isLastSection: whether section is last or not.
 * @param errorMessage: error message to be used.
 * @param warningMessage: warning message to be used.
 * @param content: composable content to be displayed within the section.
 */
@Composable
fun Section(
    title: String,
    description: String?,
    completedFields: Int,
    totalFields: Int,
    state: SectionState,
    errorCount: Int,
    warningCount: Int,
    onNextSection: () -> Unit,
    onSectionClick: () -> Unit,
    modifier: Modifier = Modifier,
    isLastSection: Boolean = false,
    errorMessage: String? = null,
    warningMessage: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    when (state) {
        SectionState.NO_HEADER -> SectionContent(spacedBy(Spacing24)) { content() }
        else ->
            SectionBlock(
                modifier = modifier,
                isLastSection = isLastSection,
                title = title,
                description = description,
                completedFields = completedFields,
                totalFields = totalFields,
                state = state,
                errorCount = errorCount,
                errorMessage = errorMessage,
                warningCount = warningCount,
                warningMessage = warningMessage,
                onNextSection = onNextSection,
                onSectionClick = onSectionClick,
            ) {
                content()
            }
    }
}

@Composable
internal fun SectionBlock(
    isLastSection: Boolean,
    title: String,
    description: String?,
    completedFields: Int,
    totalFields: Int,
    state: SectionState,
    errorCount: Int,
    errorMessage: String?,
    warningCount: Int,
    warningMessage: String?,
    onNextSection: () -> Unit,
    onSectionClick: () -> Unit,
    modifier: Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    var sectionState by remember(state) { mutableStateOf(state) }

    val bottomPadding =
        when (sectionState) {
            SectionState.FIXED -> Spacing.Spacing40
            else -> Spacing16
        }

    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .background(DHIS2Theme.colorScheme.surfaceBright)
                .run {
                    if (sectionState != SectionState.FIXED) {
                        bottomBorder(1.dp, Ash600)
                    } else {
                        this
                    }
                }.padding(top = Spacing.Spacing8, bottom = bottomPadding),
        verticalArrangement = spacedBy(Spacing24),
    ) {
        SectionHeader(
            title = title,
            description = description,
            completedFields = completedFields,
            totalFields = totalFields,
            sectionState = sectionState,
            errorCount = errorCount,
            errorMessage = errorMessage,
            warningCount = warningCount,
            warningMessage = warningMessage,
            onSectionClick = {
                sectionState = sectionState.getNextState()
                onSectionClick()
            },
        )
        AnimatedVisibility(
            visible = sectionState != SectionState.CLOSE,
            enter = expandVertically(expandFrom = Alignment.CenterVertically),
            exit = shrinkVertically(shrinkTowards = Alignment.CenterVertically),
        ) {
            SectionContent(verticalArrangement = spacedBy(Spacing24)) { content() }
        }
        if (!isLastSection && sectionState == SectionState.OPEN) {
            NextSectionButton(
                modifier = Modifier.align(Alignment.End),
                onClick = { onNextSection() },
            )
        }
    }
}

@Composable
internal fun SectionContent(
    verticalArrangement: Arrangement.HorizontalOrVertical,
    content:
        @Composable
        (ColumnScope.() -> Unit),
) {
    Column(
        modifier =
            Modifier
                .testTag(SectionTestTag.CONTENT)
                .fillMaxWidth(),
        verticalArrangement = verticalArrangement,
    ) {
        content()
    }
}

@Composable
internal fun SectionHeader(
    title: String,
    description: String?,
    completedFields: Int,
    totalFields: Int,
    sectionState: SectionState,
    errorCount: Int,
    warningCount: Int,
    onSectionClick: () -> Unit,
    modifier: Modifier = Modifier,
    errorMessage: String? = null,
    warningMessage: String? = null,
    showFieldsLabel: String = provideStringResource("show_fields"),
    hideFieldsLabel: String = provideStringResource("hide_fields"),
) {
    val sectionStateButtonLabel by remember(sectionState) {
        derivedStateOf {
            when (sectionState) {
                SectionState.OPEN -> hideFieldsLabel
                SectionState.CLOSE -> showFieldsLabel
                SectionState.FIXED -> ""
                SectionState.NO_HEADER -> ""
            }
        }
    }

    val sectionStateButtonIcon by remember(sectionState) {
        derivedStateOf {
            when (sectionState) {
                SectionState.OPEN -> Icons.Filled.KeyboardArrowUp
                SectionState.CLOSE -> Icons.Filled.KeyboardArrowDown
                SectionState.FIXED -> null
                SectionState.NO_HEADER -> null
            }
        }
    }

    val interactionSource = remember { MutableInteractionSource() }

    Column(
        modifier =
            modifier
                .testTag(SectionTestTag.HEADER)
                .semantics {
                    stateSemantic = sectionState
                }.fillMaxWidth()
                .background(color = DHIS2Theme.colorScheme.surfaceBright, Shape.Small)
                .clip(Shape.Small)
                .let {
                    if (sectionState == SectionState.FIXED) {
                        it
                    } else {
                        it.clickable(
                            role = Role.Button,
                            interactionSource = interactionSource,
                            indication =
                                ripple(
                                    color = DHIS2Theme.colorScheme.primary,
                                ),
                        ) {
                            onSectionClick()
                        }
                    }
                }.padding(vertical = Spacing.Spacing8),
    ) {
        Row(
            verticalAlignment = Alignment.Top,
        ) {
            Column(
                modifier = Modifier.weight(1f),
            ) {
                SectionTitle(
                    modifier =
                        modifier
                            .fillMaxWidth()
                            .testTag(SectionTestTag.TITLE),
                    title = title,
                )
                description?.let {
                    SupportingText(
                        modifier = Modifier.testTag(SectionTestTag.DESCRIPTION),
                        text = it,
                        maxLines = 2,
                        paddingValues = PaddingValues(Spacing.Spacing0),
                        onNoInteraction = {
                            Pair(interactionSource, onSectionClick)
                        },
                    )
                }
            }

            CompletionLabel(
                modifier = Modifier.testTag(SectionTestTag.FIELD_PROGRESS),
                completedFields = completedFields,
                totalFields = totalFields,
            )
        }

        Spacer(modifier = Modifier.size(Spacing.Spacing8))
        Row(
            modifier = Modifier.wrapContentHeight(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = spacedBy(Spacing.Spacing8),
        ) {
            if (sectionState != SectionState.FIXED) {
                StateIndicator(
                    label = sectionStateButtonLabel,
                    icon = sectionStateButtonIcon,
                )
            }
            if (errorCount > 0 || errorMessage != null) {
                Tag(
                    modifier = Modifier.testTag(SectionTestTag.ERROR_LABEL),
                    label = errorMessage ?: pluralStringResource(Res.plurals.error_count, errorCount, errorCount),
                    type = TagType.ERROR,
                )
            }
            if (warningCount > 0 || warningMessage != null) {
                Tag(
                    modifier = Modifier.testTag(SectionTestTag.WARNING_LABEL),
                    label = warningMessage ?: pluralStringResource(Res.plurals.warning_count, warningCount, warningCount),
                    type = TagType.WARNING,
                )
            }
        }
    }
}

@Composable
internal fun SectionTitle(
    title: String,
    modifier: Modifier = Modifier,
) {
    Text(
        modifier = modifier,
        text = title,
        style = MaterialTheme.typography.titleLarge,
        color = DHIS2Theme.colorScheme.onSurface,
    )
}

@Composable
internal fun CompletionLabel(
    completedFields: Int,
    totalFields: Int,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            Modifier.padding(
                start = Spacing.Spacing8,
                top = Spacing.Spacing4,
                bottom = Spacing.Spacing4,
            ),
    ) {
        Text(
            modifier = modifier,
            text = "$completedFields/$totalFields",
            style = MaterialTheme.typography.bodyMedium,
            color = DHIS2Theme.extendedColors.onSurfaceLight,
        )
    }
}

@Composable
internal fun StateIndicator(
    label: String,
    icon: ImageVector?,
) {
    Row(
        modifier =
            Modifier
                .testTag(SectionTestTag.STATE_LABEL)
                .requiredHeight(20.dp)
                .padding(end = Spacing.Spacing4),
        horizontalArrangement = spacedBy(Spacing.Spacing8),
    ) {
        icon?.let {
            Icon(imageVector = it, "Icon Button", tint = DHIS2Theme.colorScheme.primary)
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = DHIS2Theme.colorScheme.primary,
        )
    }
}

@Composable
internal fun NextSectionButton(
    onClick: () -> Unit,
    modifier: Modifier,
) {
    Button(
        modifier = modifier,
        state =
            ButtonState(
                text = provideStringResource("action_next"),
                style = ButtonStyle.TEXT,
            ),
        icon = {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
            )
        },
        onClick = onClick,
    )
}

internal object SectionTestTag {
    const val CONTENT = "CONTENT"
    const val HEADER = "HEADER"
    const val TITLE = "TITLE"
    const val DESCRIPTION = "DESCRIPTION"
    const val FIELD_PROGRESS = "FIELD_PROGRESS"
    const val STATE_LABEL = "STATE_LABEL"
    const val ERROR_LABEL = "ERROR_LABEL"
    const val WARNING_LABEL = "WARNING_LABEL"
}

internal object SectionSemantics {
    val State = SemanticsPropertyKey<SectionState>("STATE")
    var SemanticsPropertyReceiver.stateSemantic by State
}
