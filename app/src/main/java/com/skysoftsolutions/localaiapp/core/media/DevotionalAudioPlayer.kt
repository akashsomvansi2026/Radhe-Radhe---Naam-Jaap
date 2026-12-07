package com.skysoftsolutions.localaiapp.core.media

import android.content.Context
import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

data class PlaybackState(
    val activeItemId: String? = null,
    val activeTitle: String = "",
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val errorMessage: String? = null
)

@Singleton
class DevotionalAudioPlayer @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var player: ExoPlayer? = null

    private val _playbackState = MutableStateFlow(PlaybackState())
    val playbackState: StateFlow<PlaybackState> = _playbackState.asStateFlow()

    private val listener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _playbackState.value = _playbackState.value.copy(
                isPlaying = isPlaying,
                durationMs = player?.duration?.coerceAtLeast(0L) ?: 0L,
                positionMs = player?.currentPosition?.coerceAtLeast(0L) ?: 0L
            )
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            if (playbackState == Player.STATE_ENDED) {
                _playbackState.value = _playbackState.value.copy(
                    isPlaying = false,
                    positionMs = 0L
                )
            } else if (playbackState == Player.STATE_READY) {
                _playbackState.value = _playbackState.value.copy(
                    durationMs = player?.duration?.coerceAtLeast(0L) ?: 0L,
                    errorMessage = null
                )
            }
        }

        override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
            _playbackState.value = _playbackState.value.copy(
                isPlaying = false,
                errorMessage = error.localizedMessage ?: "Unable to play audio"
            )
        }
    }

    private fun getOrCreatePlayer(): ExoPlayer {
        return player ?: ExoPlayer.Builder(context).build().also { exo ->
            exo.addListener(listener)
            player = exo
        }
    }

    fun playUri(id: String, title: String, uri: Uri) {
        val exo = getOrCreatePlayer()
        if (_playbackState.value.activeItemId == id && exo.playbackState != Player.STATE_IDLE) {
            if (exo.isPlaying) exo.pause() else exo.play()
            return
        }
        val mediaItem = MediaItem.Builder()
            .setUri(uri)
            .setMediaMetadata(MediaMetadata.Builder().setTitle(title).build())
            .build()
        exo.setMediaItem(mediaItem)
        exo.prepare()
        exo.play()
        _playbackState.value = PlaybackState(
            activeItemId = id,
            activeTitle = title,
            isPlaying = true
        )
    }

    fun togglePlayPause() {
        val exo = player ?: return
        if (exo.isPlaying) exo.pause() else exo.play()
    }

    fun seekTo(positionMs: Long) {
        player?.seekTo(positionMs.coerceAtLeast(0L))
        _playbackState.value = _playbackState.value.copy(positionMs = positionMs.coerceAtLeast(0L))
    }

    fun stop() {
        player?.stop()
        _playbackState.value = PlaybackState()
    }

    fun refreshProgress() {
        val exo = player ?: return
        _playbackState.value = _playbackState.value.copy(
            positionMs = exo.currentPosition.coerceAtLeast(0L),
            durationMs = exo.duration.coerceAtLeast(0L),
            isPlaying = exo.isPlaying
        )
    }

    fun release() {
        player?.removeListener(listener)
        player?.release()
        player = null
        _playbackState.value = PlaybackState()
    }
}
