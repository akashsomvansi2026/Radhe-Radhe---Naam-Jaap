package com.skysoftsolutions.localaiapp.feature.bhajan.presentation

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.skysoftsolutions.localaiapp.R
import com.skysoftsolutions.localaiapp.core.designsystem.DevotionalPalette
import com.skysoftsolutions.localaiapp.core.designsystem.RadheTheme
import com.skysoftsolutions.localaiapp.core.designsystem.component.DevotionalTopBar
import com.skysoftsolutions.localaiapp.core.designsystem.component.EmptyState
import com.skysoftsolutions.localaiapp.core.designsystem.component.GoldenGradientButton
import com.skysoftsolutions.localaiapp.core.media.PlaybackState
import java.util.Locale

@Composable
fun DevotionalMediaRoute(
    initialCategory: MediaCategory,
    contentPadding: PaddingValues,
    onBackClick: () -> Unit,
    viewModel: DevotionalMediaViewModel = hiltViewModel()
) {
    LaunchedEffect(initialCategory) {
        viewModel.selectCategory(initialCategory)
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    DevotionalMediaScreen(
        uiState = uiState,
        contentPadding = contentPadding,
        onBackClick = onBackClick,
        onSelectCategory = viewModel::selectCategory,
        onAddAudio = { uri -> viewModel.addLocalAudio(uri, uiState.selectedCategory) },
        onPlayTrack = viewModel::playOrToggleTrack,
        onToggleFavorite = viewModel::toggleFavorite,
        onRemoveTrack = viewModel::removeLocalAudio,
        onTogglePlayPause = viewModel::togglePlayPause,
        onSeekTo = viewModel::seekTo,
        onStop = viewModel::stopPlayback
    )
}

@Composable
fun DevotionalMediaScreen(
    uiState: DevotionalMediaUiState,
    contentPadding: PaddingValues,
    onBackClick: () -> Unit,
    onSelectCategory: (MediaCategory) -> Unit,
    onAddAudio: (android.net.Uri) -> Unit,
    onPlayTrack: (DevotionalTrack) -> Unit,
    onToggleFavorite: (DevotionalTrack) -> Unit,
    onRemoveTrack: (DevotionalTrack) -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onStop: () -> Unit
) {
    val colors = RadheTheme.colors
    val isHindi = uiState.languageCode == "hi"

    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onAddAudio(uri)
        }
    }

    val title = when (uiState.selectedCategory) {
        MediaCategory.PRAVACHAN -> stringResource(id = R.string.shortcut_pravachan)
        MediaCategory.RADHA_NAAM -> if (isHindi) "राधा नाम ध्वनि" else "Radha Naam Audio"
        MediaCategory.FAVORITES -> if (isHindi) "पसंदीदा भजन" else "Favorites"
        MediaCategory.BHAJAN -> stringResource(id = R.string.shortcut_bhajan)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = contentPadding.calculateBottomPadding() + 24.dp)
    ) {
        DevotionalTopBar(
            title = title,
            subtitle = if (isHindi) "भक्ति श्रवण एवं पठन" else "Devotional Audio Library",
            onBackClick = onBackClick,
            rightIcon = Icons.Rounded.Add,
            rightIconDescription = if (isHindi) "ऑडियो जोड़ें" else "Add Audio",
            onRightClick = { audioPicker.launch(arrayOf("audio/*")) }
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Category chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MediaCategory.entries.forEach { cat ->
                    val selected = cat == uiState.selectedCategory
                    val label = when (cat) {
                        MediaCategory.RADHA_NAAM -> if (isHindi) "राधा नाम" else "Radha Naam"
                        MediaCategory.BHAJAN -> if (isHindi) "भजन" else "Bhajans"
                        MediaCategory.PRAVACHAN -> if (isHindi) "प्रवचन" else "Pravachan"
                        MediaCategory.FAVORITES -> if (isHindi) "पसंदीदा" else "Favorites"
                    }
                    Surface(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .clickable(role = Role.Tab) { onSelectCategory(cat) },
                        shape = RoundedCornerShape(24.dp),
                        color = if (selected) colors.accentRose else colors.cardSurface,
                        border = BorderStroke(
                            1.dp,
                            if (selected) DevotionalPalette.DivineGold else colors.cardBorder
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = if (selected) Color.White else colors.textPrimary,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            )
                        }
                    }
                }
            }

            // Active Mini Player
            if (uiState.playbackState.activeItemId != null) {
                ActiveAudioPlayerCard(
                    playbackState = uiState.playbackState,
                    onTogglePlayPause = onTogglePlayPause,
                    onSeekTo = onSeekTo,
                    onStop = onStop
                )
            }

            // Honest notice & import CTA for authorized user audio
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = colors.cardSurface,
                border = BorderStroke(1.dp, colors.cardBorder),
                shadowElevation = 3.dp
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = if (isHindi) {
                            "आपके डिवाइस से अधिकृत भक्ति ऑडियो"
                        } else {
                            "Your Authorized Devotional Audio"
                        },
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = colors.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isHindi) {
                            "कॉपीराइट सम्मान हेतु ऐप में बाहरी ऑडियो स्वतः डाउनलोड नहीं किया जाता। आप अपने फोन में सुरक्षित राधा नाम, भजन या प्रवचन फ़ाइलें चुनकर ऑफ़लाइन सुन सकते हैं।"
                        } else {
                            "To respect copyright, no third-party audio is scraped or bundled. Select your own authorized Radha Naam, Bhajan, or Pravachan audio files from your device for offline Media3 playback."
                        },
                        style = MaterialTheme.typography.bodySmall.copy(color = colors.textSecondary)
                    )
                }
            }

            if (uiState.selectedCategory != MediaCategory.FAVORITES) {
                GoldenGradientButton(
                    text = if (isHindi) "डिवाइस से ऑडियो चुनें" else "Choose Audio From Device",
                    onClick = { audioPicker.launch(arrayOf("audio/*")) },
                    showTrailingChevron = false
                )
            }

            if (uiState.tracks.isEmpty()) {
                val emptyTitle = if (uiState.selectedCategory == MediaCategory.FAVORITES) {
                    if (isHindi) "कोई पसंदीदा ऑडियो नहीं" else "No Favorites Yet"
                } else {
                    if (isHindi) "अभी कोई ऑडियो नहीं जोड़ा गया" else "No Audio Added Yet"
                }
                val emptyMsg = if (uiState.selectedCategory == MediaCategory.FAVORITES) {
                    if (isHindi) "किसी भी भजन या प्रवचन पर हृदय आइकन दबाकर पसंदीदा में जोड़ें।" else "Tap the heart icon on any track to save it to Favorites."
                } else {
                    if (isHindi) "ऊपर दिए बटन से अपने डिवाइस से अधिकृत MP3/M4A भक्ति ऑडियो जोड़ें।" else "Use the button above to add authorized audio files from your device."
                }
                EmptyState(title = emptyTitle, message = emptyMsg)
            } else {
                uiState.tracks.forEach { track ->
                    val isActive = uiState.playbackState.activeItemId == track.id
                    val isPlaying = isActive && uiState.playbackState.isPlaying
                    TrackCard(
                        track = track,
                        isPlaying = isPlaying,
                        onPlay = { onPlayTrack(track) },
                        onToggleFavorite = { onToggleFavorite(track) },
                        onDelete = { onRemoveTrack(track) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ActiveAudioPlayerCard(
    playbackState: PlaybackState,
    onTogglePlayPause: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onStop: () -> Unit
) {
    val colors = RadheTheme.colors
    val duration = playbackState.durationMs.coerceAtLeast(1L)
    val progress = (playbackState.positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = colors.cardSurface,
        border = BorderStroke(1.4.dp, DevotionalPalette.DivineGold),
        shadowElevation = 6.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = null,
                        tint = colors.accentRose,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = playbackState.activeTitle,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = colors.textPrimary,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row {
                    IconButton(onClick = onTogglePlayPause, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = if (playbackState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = "Play/Pause",
                            tint = colors.accentRose
                        )
                    }
                    IconButton(onClick = onStop, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Stop,
                            contentDescription = "Stop",
                            tint = colors.textSecondary
                        )
                    }
                }
            }

            if (playbackState.errorMessage != null) {
                Text(
                    text = playbackState.errorMessage,
                    style = MaterialTheme.typography.bodySmall.copy(color = DevotionalPalette.ErrorRed)
                )
            }

            Slider(
                value = progress,
                onValueChange = { frac -> onSeekTo((frac * duration).toLong()) },
                colors = SliderDefaults.colors(
                    thumbColor = DevotionalPalette.DivineGold,
                    activeTrackColor = colors.accentRose
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = formatMillis(playbackState.positionMs),
                    style = MaterialTheme.typography.labelSmall.copy(color = colors.textSecondary)
                )
                Text(
                    text = formatMillis(playbackState.durationMs),
                    style = MaterialTheme.typography.labelSmall.copy(color = colors.textSecondary)
                )
            }
        }
    }
}

@Composable
private fun TrackCard(
    track: DevotionalTrack,
    isPlaying: Boolean,
    onPlay: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDelete: () -> Unit
) {
    val colors = RadheTheme.colors
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onPlay),
        shape = RoundedCornerShape(18.dp),
        color = colors.cardSurface,
        border = BorderStroke(
            1.dp,
            if (isPlaying) DevotionalPalette.DivineGold else colors.cardBorder
        ),
        shadowElevation = 3.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = CircleShape,
                color = colors.accentRose.copy(alpha = 0.14f)
            ) {
                IconButton(onClick = onPlay) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = "Play",
                        tint = colors.accentRose
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = colors.textPrimary,
                        fontWeight = FontWeight.SemiBold
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = track.category.name.replace('_', ' '),
                    style = MaterialTheme.typography.labelSmall.copy(color = colors.textSecondary)
                )
            }

            IconButton(onClick = onToggleFavorite, modifier = Modifier.size(48.dp)) {
                Icon(
                    imageVector = if (track.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = "Favorite",
                    tint = if (track.isFavorite) colors.accentRose else colors.textSecondary
                )
            }

            IconButton(onClick = onDelete, modifier = Modifier.size(48.dp)) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = stringResource(id = R.string.delete),
                    tint = colors.textSecondary
                )
            }
        }
    }
}

private fun formatMillis(ms: Long): String {
    val totalSeconds = (ms / 1000L).coerceAtLeast(0L)
    val mins = totalSeconds / 60L
    val secs = totalSeconds % 60L
    return String.format(Locale.getDefault(), "%02d:%02d", mins, secs)
}
