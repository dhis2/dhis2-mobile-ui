package org.hisp.dhis.mobile.ui.designsystem.component

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import org.hisp.dhis.mobile.ui.designsystem.resource.provideStringResource
import org.hisp.dhis.mobile.ui.designsystem.theme.Border
import org.hisp.dhis.mobile.ui.designsystem.theme.DHIS2Theme
import org.hisp.dhis.mobile.ui.designsystem.theme.Radius
import org.hisp.dhis.mobile.ui.designsystem.theme.Spacing
import org.hisp.dhis.mobile.ui.designsystem.theme.SurfaceColor
import org.hisp.dhis.mobile.ui.designsystem.theme.TextColor

/**
 * DHIS2 Input Shell.
 * Used internally for most inputs.
 * @param title: is the value of the text to be shown.
 * @param state: controls the  state of the component. Will be Unfocused by default.
 * @param legend: controls the optional legend composable.
 * @param isRequiredField: controls whether the field is mandatory.
 * @param inputStyle: manages the InputShell style.
 * @param modifier: optional modifier.
 * @param primaryButton: controls the primary button composable if null will show nothing.
 * @param secondaryButton: controls  action button composable, if null will show nothing.
 * @param inputField: controls the input field composable.
 * @param supportingText: controls the supporting text data.
 * @param onFocusChange: gives access to the onFocusChange returns true if
 * item is focused.
 */
@Composable
internal fun InputShell(
    title: String,
    state: InputShellState,
    legend: @Composable (ColumnScope.() -> Unit)?,
    isRequiredField: Boolean,
    inputStyle: InputStyle,
    modifier: Modifier = Modifier,
    primaryButton: @Composable (() -> Unit)? = null,
    secondaryButton: @Composable (() -> Unit)? = null,
    inputField: @Composable (() -> Unit)? = null,
    supportingText: List<SupportingTextData>? = null,
    supportingTextTestTag: String = "",
    onFocusChange: ((Boolean) -> Unit)? = null,
    paddingValues: PaddingValues =
        PaddingValues(
            start = Spacing.Spacing16,
            top = Spacing.Spacing8,
            end = Spacing.Spacing0,
            bottom = Spacing.Spacing8,
        ),
) {
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(shape = RoundedCornerShape(Radius.XS, Radius.XS))
                .animateContentSize(),
    ) {
        // null until the first focus event after a state change, as the colors used to be reset then.
        var isFocused by remember(state) { mutableStateOf<Boolean?>(null) }
        val labelColor = isFocused?.let { getLabelColor(state, it) } ?: state.themedColor
        val indicatorColor = isFocused?.let { getIndicatorColor(state, it, inputStyle) } ?: state.themedColor
        var indicatorThickness by remember { mutableStateOf(Border.Thin) }
        val backgroundColor = getBackgroundColor(state, inputStyle)

        val focusRequester = remember { FocusRequester() }

        Box {
            InputShellRow(
                modifier =
                    Modifier
                        .focusRequester(focusRequester)
                        .pointerInput(Unit) {
                            if (state != InputShellState.DISABLED) {
                                detectTapGestures(
                                    onTap = { focusRequester.requestFocus() },
                                )
                            }
                        }.onFocusChanged {
                            isFocused = it.isFocused

                            indicatorThickness = getIndicatorThickness(state, it.isFocused)

                            onFocusChange?.invoke(it.isFocused)
                        }.padding(start = inputStyle.startIndent),
                paddingValues = paddingValues,
                backgroundColor = backgroundColor,
            ) {
                Column(
                    Modifier
                        .weight(4f, false)
                        .padding(end = Spacing.Spacing4)
                        .fillMaxWidth(1f),
                    verticalArrangement = Arrangement.Center,
                ) {
                    InputShellLabelText(
                        title,
                        textColor = labelColor,
                        isRequiredField =
                        isRequiredField,
                    )

                    inputField?.invoke()
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.height(Spacing.Spacing48).align(Alignment.CenterVertically),
                ) {
                    primaryButton?.invoke()
                    if (primaryButton != null && secondaryButton != null) {
                        InputShellButtonSeparator()
                        Spacer(modifier = Modifier.width(Spacing.Spacing4))
                    }
                    secondaryButton?.let {
                        Box(
                            Modifier
                                .padding(end = Spacing.Spacing4)
                                .size(Spacing.Spacing48),
                        ) {
                            it.invoke()
                        }
                    }
                }
            }
            InputShellIndicator(
                modifier = Modifier.align(Alignment.BottomStart),
                color = indicatorColor,
                thickness = indicatorThickness,
            )
        }

        legend?.invoke(this)
        SupportingTextSection(
            supportingText = supportingText,
            state = state,
            inputStyle = inputStyle,
            supportingTextTestTag = supportingTextTestTag,
            isRequiredField = isRequiredField,
        )
    }
}

@Composable
private fun getBackgroundColor(
    state: InputShellState,
    inputStyle: InputStyle,
): Color =
    when {
        state != InputShellState.DISABLED -> inputStyle.themedBackGroundColor()
        else -> inputStyle.themedDisabledBackGroundColor()
    }

@Composable
private fun SupportingTextSection(
    supportingText: List<SupportingTextData>?,
    state: InputShellState,
    inputStyle: InputStyle,
    supportingTextTestTag: String,
    isRequiredField: Boolean,
) {
    supportingText?.let {
        Column(
            Modifier
                .background(inputStyle.themedSupportingTextBackgroundColor(supportingText))
                .padding(
                    start = inputStyle.startIndent,
                    bottom = inputStyle.supportingTextLowerPadding,
                ).fillMaxWidth(),
        ) {
            it.forEach { label ->
                SupportingText(
                    label.text,
                    state = label.state,
                    modifier = Modifier.testTag(supportingTextTestTag),
                )
            }
        }
    }

    if (isRequiredField && state == InputShellState.ERROR && supportingText == null) {
        SupportingText(
            provideStringResource("required"),
            state = SupportingTextState.ERROR,
        )
    }
}

private fun getIndicatorThickness(
    state: InputShellState,
    isFocused: Boolean,
): Dp =
    when {
        state == InputShellState.DISABLED -> Border.Thin
        isFocused -> Border.Regular
        else -> Border.Thin
    }

@Composable
private fun getIndicatorColor(
    state: InputShellState,
    isFocused: Boolean,
    inputStyle: InputStyle,
): Color =
    when {
        state == InputShellState.DISABLED ->
            inputStyle.themedDisabledIndicatorColor()
                ?: InputShellState.DISABLED.themedColor

        isFocused &&
            state != InputShellState.ERROR &&
            state != InputShellState.WARNING -> InputShellState.FOCUSED.themedColor

        state == InputShellState.UNFOCUSED ->
            inputStyle.themedUnfocusedIndicatorColor()
                ?: state.themedColor

        else -> state.themedColor
    }

@Composable
private fun getLabelColor(
    state: InputShellState,
    isFocused: Boolean,
): Color =
    when {
        state == InputShellState.DISABLED -> InputShellState.DISABLED.themedColor
        isFocused &&
            state != InputShellState.ERROR &&
            state != InputShellState.WARNING -> InputShellState.FOCUSED.themedColor

        else -> state.themedColor
    }

/**
 * DHIS2 InputShellRow, wraps Compose [Row]
 * Row used in Input shell component for title, input field
 * and buttons.
 * @param backgroundColor controls the containers color
 * @param content controls the content to be shown
 */
@Composable
private fun InputShellRow(
    modifier: Modifier = Modifier,
    backgroundColor: Color,
    paddingValues: PaddingValues,
    content: @Composable (RowScope.() -> Unit),
) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier =
            modifier
                .fillMaxWidth()
                .background(backgroundColor)
                .padding(paddingValues),
    ) {
        content()
    }
}

/**
 * DHIS2 InputShellButtonSeparator, wraps Material 3 [VerticalDivider]
 * used in the [InputShell] component
 */
@Composable
private fun InputShellButtonSeparator(modifier: Modifier = Modifier) {
    VerticalDivider(
        color = DHIS2Theme.extendedColors.outlineMedium,
        thickness = Border.Thin,
        modifier =
            modifier
                .height(Spacing.Spacing40),
    )
}

/**
 * DHIS2 InputShellIndicator, wraps Material 3 [HorizontalDivider]
 *  used in the [InputShell] component
 */
@Composable
private fun InputShellIndicator(
    color: Color,
    modifier: Modifier = Modifier,
    thickness: Dp = Border.Thin,
) {
    HorizontalDivider(
        modifier = modifier.fillMaxWidth(),
        thickness = thickness,
        color = color,
    )
}

/**
 * DHIS2 InputShellState,
 *  enum class to control the state [InputShell] component
 */
enum class InputShellState(
    val color: Color,
) {
    FOCUSED(SurfaceColor.Primary),
    UNFOCUSED(TextColor.OnSurfaceVariant),
    ERROR(SurfaceColor.Error),
    DISABLED(TextColor.OnDisabledSurface),
    WARNING(SurfaceColor.Warning),
}

/**
 * Theme-aware version of [InputShellState.color]. [InputShellState.color] keeps the light palette
 * value for consumers that read it outside a composition.
 */
internal val InputShellState.themedColor: Color
    @Composable
    @ReadOnlyComposable
    get() =
        when (this) {
            InputShellState.FOCUSED -> DHIS2Theme.colorScheme.primary
            InputShellState.UNFOCUSED -> DHIS2Theme.colorScheme.onSurfaceVariant
            InputShellState.ERROR -> DHIS2Theme.colorScheme.error
            InputShellState.DISABLED -> DHIS2Theme.extendedColors.onDisabledSurface
            InputShellState.WARNING -> DHIS2Theme.extendedColors.warning
        }
