package org.hisp.dhis.mobile.ui.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement.Absolute.spacedBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.TravelExplore
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.WatchLater
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment.Companion.Center
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Alignment.Companion.Top
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.hisp.dhis.mobile.designsystem.generated.resources.Res
import org.hisp.dhis.mobile.designsystem.generated.resources.search_location
import org.hisp.dhis.mobile.ui.designsystem.component.internal.modifiers.clickableWithRipple
import org.hisp.dhis.mobile.ui.designsystem.component.model.DraggableType
import org.hisp.dhis.mobile.ui.designsystem.component.model.LocationItemModel
import org.hisp.dhis.mobile.ui.designsystem.component.modifier.draggableList
import org.hisp.dhis.mobile.ui.designsystem.resource.provideStringResource
import org.hisp.dhis.mobile.ui.designsystem.theme.DHIS2SCustomTextStyles
import org.hisp.dhis.mobile.ui.designsystem.theme.DHIS2Theme
import org.hisp.dhis.mobile.ui.designsystem.theme.Shape
import org.hisp.dhis.mobile.ui.designsystem.theme.Spacing
import org.jetbrains.compose.resources.stringResource

/**
 * DHIS2 Location Bar modes
 * BUTTON: the Location Bar is displayed as a button and shows current search query if available.
 * SEARCH: The Location Bar is displayed as an input and displays available location items.
 */
enum class SearchBarMode {
    BUTTON,
    SEARCH,
}

/**
 * DHIS2 Location Bar search actions
 * Default: The user will need to select a result to mark it as selected
 * OnOneItemSelect: If only one item is available, it will be selected automatically
 * */
enum class OnSearchAction {
    Default,
    OnOneItemSelect,
}

/**
 * DHIS2 Location Bar.
 * @param currentResults: the available location items to display before/after search.
 * @param searching: whether the search is currently in progress.
 * @param onBackClick: callback for when the back button is clicked.
 * @param onClear: callback for when the clear location button is clicked.
 * @param onSearchLocation: callback for when the search location button is clicked.
 * @param onLocationSelected: callback for when a location item is selected.
 * @param modifier: optional modifier.
 * @param mode: the initial mode for the composable.
 * @param searchAction: How the search result selection is carried out.
 * @param onModeChange: optional callback for when the mode is changed.
 */
@Composable
fun LocationBar(
    currentResults: List<LocationItemModel>,
    searching: Boolean,
    onBackClick: () -> Unit,
    onClear: () -> Unit,
    onSearchLocation: (query: String) -> Unit,
    onLocationSelected: (LocationItemModel) -> Unit,
    modifier: Modifier = Modifier,
    mode: SearchBarMode = SearchBarMode.BUTTON,
    searchAction: OnSearchAction = OnSearchAction.Default,
    onModeChange: (currentMode: SearchBarMode) -> Unit = {},
) {
    var currentMode by remember { mutableStateOf(mode) }
    var currentSearch: String by remember { mutableStateOf("") }

    fun selectItem(item: LocationItemModel) {
        currentSearch = item.title
        currentMode = SearchBarMode.BUTTON
        onLocationSelected(item)
    }

    LaunchedEffect(currentMode) {
        onModeChange(currentMode)
    }

    LaunchedEffect(searchAction, currentResults) {
        if (searchAction == OnSearchAction.OnOneItemSelect) {
            currentResults
                .filterIsInstance<LocationItemModel.SearchResult>()
                .takeIf { it.size == 1 }
                ?.let {
                    selectItem(it.first())
                }
        }
    }

    when (currentMode) {
        SearchBarMode.BUTTON ->
            LocationSearchBarButton(
                modifier = modifier,
                currentSearch = currentSearch,
                onBackClick = onBackClick,
                onClear = {
                    currentSearch = ""
                    onClear()
                },
                onClick = {
                    currentMode = SearchBarMode.SEARCH
                },
            )

        SearchBarMode.SEARCH ->
            LocationSearchBar(
                modifier = modifier,
                currentSearch = currentSearch,
                currentResults = currentResults,
                activeSearching = searching,
                onSearchChanged = {
                    currentSearch = it
                    onSearchLocation(currentSearch)
                },
                onBackClick = {
                    currentMode = SearchBarMode.BUTTON
                },
                onSearch = { _ ->
                    currentMode = SearchBarMode.BUTTON
                },
                onLocationSelected = {
                    selectItem(it)
                    currentSearch = it.title
                    currentMode = SearchBarMode.BUTTON
                    onLocationSelected(it)
                },
            )
    }
}

@Composable
private fun LocationSearchBarButton(
    onBackClick: () -> Unit,
    onClear: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    currentSearch: String = "",
) {
    Row(
        modifier =
            modifier
                .testTag("SEARCH_BAR_BUTTON")
                .fillMaxWidth()
                .wrapContentHeight()
                .clip(Shape.Full)
                .clickable(onClick = onClick)
                .background(
                    color = DHIS2Theme.colorScheme.surfaceContainerLow,
                    shape = Shape.Full,
                ).padding(Spacing.Spacing4),
        verticalAlignment = CenterVertically,
        horizontalArrangement = spacedBy(4.dp),
    ) {
        IconButton(
            style = IconButtonStyle.STANDARD,
            onClick = onBackClick,
            icon = {
                Icon(imageVector = Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = null)
            },
        )
        Text(
            modifier = Modifier.weight(1f),
            text = currentSearch.takeIf { it.isNotBlank() } ?: stringResource(Res.string.search_location),
            style = MaterialTheme.typography.bodyLarge,
            color =
                if (currentSearch.isBlank()) {
                    DHIS2Theme.extendedColors.onDisabledSurface
                } else {
                    DHIS2Theme.colorScheme.onSurface
                },
        )
        if (currentSearch.isEmpty()) {
            IconButton(
                style = IconButtonStyle.STANDARD,
                onClick = {},
                icon = {
                    Icon(imageVector = Icons.Outlined.Search, contentDescription = null)
                },
            )
        } else {
            IconButton(
                style = IconButtonStyle.STANDARD,
                onClick = onClear,
                icon = {
                    Icon(imageVector = Icons.Outlined.Cancel, contentDescription = null)
                },
            )
        }
    }
}

@Composable
private fun LocationSearchBar(
    currentResults: List<LocationItemModel>,
    activeSearching: Boolean,
    onSearchChanged: (String) -> Unit,
    onSearch: (String) -> Unit,
    onBackClick: () -> Unit,
    onLocationSelected: (LocationItemModel) -> Unit,
    modifier: Modifier = Modifier,
    currentSearch: String = "",
) {
    val scrollState = rememberLazyListState()
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    var needsToFocus by remember { mutableStateOf(true) }
    var searching by remember(currentSearch) { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = spacedBy(Spacing.Spacing16),
    ) {
        SearchBar(
            text = currentSearch,
            placeHolderText = provideStringResource("search_location"),
            onActiveChange = {},
            onQueryChange = onSearchChanged,
            onSearch = onSearch,
            leadingIcon = {
                IconButton(
                    style = IconButtonStyle.STANDARD,
                    onClick = onBackClick,
                    icon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = null,
                        )
                    },
                )
            },
            focusRequester = focusRequester,
        )

        LaunchedEffect(scrollState.isScrollInProgress, needsToFocus) {
            if (scrollState.isScrollInProgress) {
                focusRequester.freeFocus()
                keyboardController?.hide()
            } else if (needsToFocus) {
                focusRequester.requestFocus()
                needsToFocus = false
            }
        }

        LazyColumn(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .draggableList(
                        scrollState = scrollState,
                        draggableType = DraggableType.Vertical,
                    ),
            state = scrollState,
        ) {
            when {
                activeSearching ->
                    item {
                        SearchProgressMessage()
                    }

                currentResults.isNotEmpty() ->
                    itemsIndexed(items = currentResults) { index, locationItemModel ->
                        SearchResultLocationItem(
                            modifier = Modifier.testTag("LOCATION_ITEM_$index"),
                            locationItemModel,
                        ) {
                            onLocationSelected(locationItemModel)
                        }
                    }

                else ->
                    item {
                        NoResultsMessage(isSearching = currentSearch.isNotBlank())
                    }
            }

            item {
                HorizontalDivider(
                    thickness = 1.dp,
                    color = DHIS2Theme.extendedColors.outlineMedium,
                    modifier = Modifier.padding(vertical = Spacing.Spacing16),
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                ) {
                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        state =
                            ButtonState(
                                text = provideStringResource("select_in_map"),
                                style = ButtonStyle.TONAL,
                            ),
                        icon = {
                            Icon(
                                imageVector = Icons.Outlined.Map,
                                contentDescription = null,
                            )
                        },
                        onClick = onBackClick,
                    )
                }
            }
        }
    }
}

@Composable
fun LocationItem(
    locationItemModel: LocationItemModel,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(Shape.Small)
                .clickableWithRipple(onClick = onClick)
                .padding(Spacing.Spacing8),
        horizontalArrangement = spacedBy(Spacing.Spacing16),
        verticalAlignment = Top,
    ) {
        icon()

        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = locationItemModel.title,
                style = DHIS2SCustomTextStyles.titleMediumBold,
                color = DHIS2Theme.colorScheme.onPrimaryContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = locationItemModel.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = DHIS2Theme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SearchResultLocationItem(
    modifier: Modifier = Modifier,
    locationItemModel: LocationItemModel,
    onClick: () -> Unit,
) {
    val icon =
        when (locationItemModel) {
            is LocationItemModel.StoredResult -> Icons.Outlined.WatchLater
            is LocationItemModel.SearchResult -> Icons.Outlined.Place
        }
    val tintedColor =
        when (locationItemModel) {
            is LocationItemModel.StoredResult -> DHIS2Theme.extendedColors.warning
            is LocationItemModel.SearchResult -> DHIS2Theme.colorScheme.primary
        }

    val bgColor =
        when (locationItemModel) {
            is LocationItemModel.StoredResult -> DHIS2Theme.extendedColors.warningContainer
            is LocationItemModel.SearchResult -> DHIS2Theme.colorScheme.primaryContainer
        }

    LocationItem(
        modifier = modifier,
        locationItemModel = locationItemModel,
        icon = {
            LocationItemIcon(
                icon = icon,
                tintedColor = tintedColor,
                bgColor = bgColor,
            )
        },
        onClick = onClick,
    )
}

/**
 * DHIS2 Location Item icon.
 * @param icon: the ImageVector to display as an icon.
 * @param tintedColor: the color to tint the icon with.
 * @param bgColor: the color for the background.
 * @param modifier: optional modifier.
 */
@Composable
fun LocationItemIcon(
    icon: ImageVector,
    tintedColor: Color,
    bgColor: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .size(Spacing.Spacing40)
                .clip(Shape.Full)
                .background(color = bgColor, shape = Shape.Full),
        contentAlignment = Center,
    ) {
        Icon(
            imageVector = icon,
            tint = tintedColor,
            contentDescription = null,
        )
    }
}

@Composable
private fun NoResultsMessage(isSearching: Boolean) {
    val message =
        if (!isSearching) {
            provideStringResource("no_recent_results")
        } else {
            provideStringResource("no_results")
        }

    Column(
        modifier =
            Modifier
                .testTag(if (!isSearching) "NO_RECENT_RESULTS" else "NO_RESULTS")
                .fillMaxWidth()
                .padding(vertical = 64.dp),
        verticalArrangement = spacedBy(16.dp),
        horizontalAlignment = CenterHorizontally,
    ) {
        Icon(
            modifier = Modifier.size(48.dp),
            imageVector = Icons.Filled.TravelExplore,
            tint = DHIS2Theme.colorScheme.surfaceContainerHighest,
            contentDescription = null,
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = DHIS2Theme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SearchProgressMessage() {
    val message = provideStringResource("searching_location")

    Column(
        modifier =
            Modifier
                .testTag("SEARCHING_LOCATION")
                .fillMaxWidth()
                .padding(vertical = 64.dp),
        verticalArrangement = spacedBy(16.dp),
        horizontalAlignment = CenterHorizontally,
    ) {
        ProgressIndicator(type = ProgressIndicatorType.CIRCULAR)
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = DHIS2Theme.colorScheme.onSurfaceVariant,
        )
    }
}
