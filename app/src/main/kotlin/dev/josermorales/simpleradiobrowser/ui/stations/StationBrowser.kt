package dev.josermorales.simpleradiobrowser.ui.stations

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import dev.josermorales.simpleradiobrowser.R
import dev.josermorales.simpleradiobrowser.stations.Station
import dev.josermorales.simpleradiobrowser.ui.StationListState
import dev.josermorales.simpleradiobrowser.ui.theme.Dimens

/**
 * Search box and the stations it finds. The keyboard opens by itself if nothing is written yet.
 *
 * @param query text on screen, which can be a moment ahead of the results.
 */
@Composable
fun StationSearchPanel(
    query: String,
    list: StationListState.Ready,
    selectedId: String?,
    isPlaying: Boolean,
    onQueryChange: (String) -> Unit,
    onSelect: (Station) -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }
    val gridState = rememberLazyGridState()
    LaunchedEffect(Unit) { if (query.isEmpty()) focusRequester.requestFocus() }
    LaunchedEffect(list.query) { gridState.scrollToItem(0) }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Dimens.gap)) {
        SearchField(
            query = query,
            total = list.popular.size,
            onQueryChange = onQueryChange,
            onDone = { focusManager.clearFocus() },
            modifier = Modifier.fillMaxWidth().focusRequester(focusRequester)
        )
        when {
            list.query.isBlank() -> ListMessage(stringResource(R.string.search_start))

            list.found.isEmpty() -> ListMessage(stringResource(R.string.search_empty))

            else ->
                StationGrid(
                    stations = list.found,
                    selectedId = selectedId,
                    isPlaying = isPlaying,
                    onSelect = { station ->
                        focusManager.clearFocus()
                        onSelect(station)
                    },
                    gridState = gridState
                )
        }
    }
}

/** A short notice in the place of the stations. */
@Composable
fun ListMessage(text: String, modifier: Modifier = Modifier) {
    Text(text = text, style = MaterialTheme.typography.titleLarge, modifier = modifier)
}

@Composable
private fun SearchField(
    query: String,
    total: Int,
    onQueryChange: (String) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.heightIn(min = Dimens.touchTarget),
        textStyle = MaterialTheme.typography.titleLarge,
        shape = CircleShape,
        singleLine = true,
        placeholder = {
            Text(text = stringResource(R.string.search_hint, total), style = MaterialTheme.typography.titleLarge)
        },
        leadingIcon = {
            Icon(
                painter = painterResource(R.drawable.ic_search),
                contentDescription = null,
                modifier = Modifier.padding(start = Dimens.gap).size(Dimens.smallIcon)
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }, modifier = Modifier.size(Dimens.touchTarget)) {
                    Icon(
                        painter = painterResource(R.drawable.ic_clear),
                        contentDescription = stringResource(R.string.search_clear),
                        modifier = Modifier.size(Dimens.smallIcon)
                    )
                }
            }
        },
        keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onDone() })
    )
}
