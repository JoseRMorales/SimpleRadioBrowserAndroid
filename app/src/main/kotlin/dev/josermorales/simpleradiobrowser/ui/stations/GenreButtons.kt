package dev.josermorales.simpleradiobrowser.ui.stations

import androidx.annotation.StringRes
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import dev.josermorales.simpleradiobrowser.R
import dev.josermorales.simpleradiobrowser.stations.Genre
import dev.josermorales.simpleradiobrowser.ui.theme.Dimens
import dev.josermorales.simpleradiobrowser.ui.theme.LocalScreenSizes

/**
 * A button for every genre, and a first one for all the stations. On a small screen they stay in one line that scrolls.
 *
 * @param selected the chosen genre, or `null` for all.
 */
@Composable
fun GenreButtons(genres: Set<Genre>, selected: Genre?, onSelect: (Genre?) -> Unit, modifier: Modifier = Modifier) {
    val spacing = Arrangement.spacedBy(Dimens.smallGap)
    val buttons: @Composable () -> Unit = {
        GenreButton(R.string.genre_all, isSelected = selected == null, onClick = { onSelect(null) })
        genres.forEach { genre ->
            GenreButton(genre.label, isSelected = genre == selected, onClick = { onSelect(genre) })
        }
    }
    if (LocalScreenSizes.current.isCompact) {
        Row(modifier = modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = spacing) { buttons() }
    } else {
        FlowRow(modifier = modifier, horizontalArrangement = spacing, verticalArrangement = spacing) { buttons() }
    }
}

@Composable
private fun GenreButton(@StringRes label: Int, isSelected: Boolean, onClick: () -> Unit) {
    val colors =
        if (isSelected) {
            ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer
            )
        } else {
            ButtonDefaults.filledTonalButtonColors()
        }
    Button(
        onClick = onClick,
        colors = colors,
        contentPadding = PaddingValues(horizontal = Dimens.genrePadding),
        modifier =
            Modifier
                .height(Dimens.touchTarget)
                .widthIn(min = Dimens.touchTarget)
                .semantics { this.selected = isSelected }
    ) {
        Text(text = stringResource(label), style = MaterialTheme.typography.titleMedium, maxLines = 1)
    }
}

private val Genre.label: Int
    @StringRes get() =
        when (this) {
            Genre.NEWS -> R.string.genre_news
            Genre.POP -> R.string.genre_pop
            Genre.ROCK -> R.string.genre_rock
            Genre.DANCE -> R.string.genre_dance
            Genre.DECADES -> R.string.genre_decades
            Genre.LATIN -> R.string.genre_latin
            Genre.SPORTS -> R.string.genre_sports
            Genre.CLASSICAL -> R.string.genre_classical
        }
