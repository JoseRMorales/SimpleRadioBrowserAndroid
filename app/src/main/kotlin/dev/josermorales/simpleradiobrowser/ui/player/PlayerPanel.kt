package dev.josermorales.simpleradiobrowser.ui.player

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import dev.josermorales.simpleradiobrowser.R
import dev.josermorales.simpleradiobrowser.playback.PlaybackStatus
import dev.josermorales.simpleradiobrowser.stations.Station
import dev.josermorales.simpleradiobrowser.ui.stations.StationLogo
import dev.josermorales.simpleradiobrowser.ui.theme.Dimens
import dev.josermorales.simpleradiobrowser.ui.theme.LocalScreenSizes

/**
 * The part of the screen that never moves: station, status, the three main buttons and the favourite one.
 *
 * The logo takes the space left by the rest, so the buttons are always whole.
 *
 * @param station chosen one, or `null` when there is none.
 * @param title what is on air, or `null` when the station does not say it.
 * @param isFavourite whether the chosen station is saved.
 */
@Composable
fun PlayerPanel(
    station: Station?,
    title: String?,
    status: PlaybackStatus,
    isFavourite: Boolean,
    onPrevious: () -> Unit,
    onPlay: () -> Unit,
    onPause: () -> Unit,
    onNext: () -> Unit,
    onToggleFavourite: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sizes = LocalScreenSizes.current
    Column(
        modifier =
            modifier
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(Dimens.panelCorner))
                .padding(sizes.panelPadding),
        verticalArrangement = Arrangement.spacedBy(Dimens.smallGap),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (!sizes.isCompact) Brand(modifier = Modifier.align(Alignment.Start))
        Row(modifier = Modifier.weight(1f).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                StationLogo(
                    url = station?.logoUrl,
                    shape = RoundedCornerShape(Dimens.panelCorner),
                    modifier =
                        Modifier
                            .sizeIn(maxWidth = sizes.cover, maxHeight = sizes.cover)
                            .aspectRatio(1f, matchHeightConstraintsFirst = true)
                )
            }
            if (sizes.isCompact && station != null) FavouriteIconButton(isFavourite, onToggleFavourite)
        }
        PanelText(station?.name ?: stringResource(R.string.player_empty), MaterialTheme.typography.headlineLarge)
        if (title != null) {
            PanelText(title, MaterialTheme.typography.titleLarge, MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (station != null) {
            PanelText(
                text = stringResource(status.label()),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.tertiary
            )
        }
        PlayerButtons(status = status, onPrevious = onPrevious, onPlay = onPlay, onPause = onPause, onNext = onNext)
        if (!sizes.isCompact) {
            FavouriteButton(isFavourite = isFavourite, isEnabled = station != null, onClick = onToggleFavourite)
        }
    }
}

@Composable
private fun Brand(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(Dimens.smallGap),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(R.drawable.ic_logo),
            contentDescription = null,
            modifier = Modifier.size(Dimens.brandIcon)
        )
        Text(text = stringResource(R.string.app_name), style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun PanelText(text: String, style: TextStyle, color: Color = MaterialTheme.colorScheme.onSurface) {
    Text(
        text = text,
        style = style,
        color = color,
        textAlign = TextAlign.Center,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
private fun PlayerButtons(
    status: PlaybackStatus,
    onPrevious: () -> Unit,
    onPlay: () -> Unit,
    onPause: () -> Unit,
    onNext: () -> Unit
) {
    val sizes = LocalScreenSizes.current
    val canPlay = status == PlaybackStatus.PAUSED || status == PlaybackStatus.FAILED
    Row(
        modifier = Modifier.padding(top = Dimens.smallGap),
        horizontalArrangement = Arrangement.spacedBy(sizes.buttonGap),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FilledTonalIconButton(onClick = onPrevious, modifier = Modifier.size(sizes.sideButton)) {
            PlayerIcon(R.drawable.ic_previous, R.string.player_previous)
        }
        FilledIconButton(onClick = if (canPlay) onPlay else onPause, modifier = Modifier.size(sizes.mainButton)) {
            if (canPlay) {
                PlayerIcon(R.drawable.ic_play, R.string.player_play)
            } else {
                PlayerIcon(R.drawable.ic_pause, R.string.player_pause)
            }
        }
        FilledTonalIconButton(onClick = onNext, modifier = Modifier.size(sizes.sideButton)) {
            PlayerIcon(R.drawable.ic_next, R.string.player_next)
        }
    }
}

@Composable
private fun FavouriteButton(isFavourite: Boolean, isEnabled: Boolean, onClick: () -> Unit) {
    FilledTonalButton(
        onClick = onClick,
        enabled = isEnabled,
        modifier = Modifier.padding(top = Dimens.smallGap).height(Dimens.touchTarget)
    ) {
        Icon(
            painter = painterResource(favouriteIcon(isFavourite)),
            contentDescription = null,
            modifier = Modifier.size(Dimens.smallIcon)
        )
        Spacer(modifier = Modifier.width(Dimens.smallGap))
        Text(
            text = stringResource(if (isFavourite) R.string.favourite_saved else R.string.favourite_add),
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1
        )
    }
}

@Composable
private fun FavouriteIconButton(isFavourite: Boolean, onClick: () -> Unit) {
    FilledTonalIconButton(onClick = onClick, modifier = Modifier.size(Dimens.touchTarget)) {
        PlayerIcon(
            icon = favouriteIcon(isFavourite),
            description = if (isFavourite) R.string.favourite_remove else R.string.favourite_add
        )
    }
}

@DrawableRes
private fun favouriteIcon(isFavourite: Boolean): Int =
    if (isFavourite) R.drawable.ic_star else R.drawable.ic_star_outline

@Composable
private fun PlayerIcon(@DrawableRes icon: Int, @StringRes description: Int) {
    Icon(
        painter = painterResource(icon),
        contentDescription = stringResource(description),
        modifier = Modifier.size(Dimens.icon)
    )
}

@StringRes
private fun PlaybackStatus.label(): Int = when (this) {
    PlaybackStatus.CONNECTING -> R.string.player_connecting
    PlaybackStatus.PLAYING -> R.string.player_playing
    PlaybackStatus.PAUSED -> R.string.player_paused
    PlaybackStatus.INTERRUPTED -> R.string.player_interrupted
    PlaybackStatus.OFFLINE -> R.string.player_offline
    PlaybackStatus.RECONNECTING -> R.string.player_reconnecting
    PlaybackStatus.FAILED -> R.string.player_failed
}
