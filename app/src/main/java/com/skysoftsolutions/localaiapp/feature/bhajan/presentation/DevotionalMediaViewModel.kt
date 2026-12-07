package com.skysoftsolutions.localaiapp.feature.bhajan.presentation

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.core.content.edit
import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skysoftsolutions.localaiapp.core.database.dao.FavoriteDao
import com.skysoftsolutions.localaiapp.core.database.entity.FavoriteEntity
import com.skysoftsolutions.localaiapp.core.datastore.UserPreferencesDataStore
import com.skysoftsolutions.localaiapp.core.media.DevotionalAudioPlayer
import com.skysoftsolutions.localaiapp.core.media.PlaybackState
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import javax.inject.Inject

enum class MediaCategory {
    RADHA_NAAM,
    BHAJAN,
    PRAVACHAN,
    FAVORITES
}

data class DevotionalTrack(
    val id: String,
    val title: String,
    val category: MediaCategory,
    val uriString: String,
    val isFavorite: Boolean
)

data class DevotionalMediaUiState(
    val selectedCategory: MediaCategory = MediaCategory.BHAJAN,
    val tracks: List<DevotionalTrack> = emptyList(),
    val playbackState: PlaybackState = PlaybackState(),
    val languageCode: String = "hi"
)

@HiltViewModel
class DevotionalMediaViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val favoriteDao: FavoriteDao,
    private val audioPlayer: DevotionalAudioPlayer,
    preferencesDataStore: UserPreferencesDataStore
) : ViewModel() {

    private val prefs = context.getSharedPreferences("devotional_local_media", Context.MODE_PRIVATE)
    private val selectedCategory = MutableStateFlow(MediaCategory.BHAJAN)
    private val localTracks = MutableStateFlow(loadStoredTracks())

    val uiState: StateFlow<DevotionalMediaUiState> = combine(
        selectedCategory,
        localTracks,
        favoriteDao.observeFavorites(),
        audioPlayer.playbackState,
        preferencesDataStore.preferencesFlow
    ) { category, tracks, favorites, playback, userPrefs ->
        val favIds = favorites.map { it.id }.toSet()
        val mapped = tracks.map { it.copy(isFavorite = it.id in favIds) }
        val filtered = when (category) {
            MediaCategory.FAVORITES -> mapped.filter { it.isFavorite }
            else -> mapped.filter { it.category == category }
        }
        DevotionalMediaUiState(
            selectedCategory = category,
            tracks = filtered,
            playbackState = playback,
            languageCode = userPrefs.languageCode
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DevotionalMediaUiState()
    )

    init {
        viewModelScope.launch {
            while (true) {
                if (audioPlayer.playbackState.value.isPlaying) {
                    audioPlayer.refreshProgress()
                }
                delay(500L)
            }
        }
    }

    fun selectCategory(category: MediaCategory) {
        selectedCategory.value = category
    }

    fun addLocalAudio(uri: Uri, category: MediaCategory) {
        val targetCategory = if (category == MediaCategory.FAVORITES) MediaCategory.BHAJAN else category
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }
        val displayName = resolveFileName(uri)
        val uriStr = uri.toString()
        val updated = (localTracks.value.filterNot { it.id == uriStr } + DevotionalTrack(
            id = uriStr,
            title = displayName,
            category = targetCategory,
            uriString = uriStr,
            isFavorite = false
        ))
        localTracks.value = updated
        saveStoredTracks(updated)
    }

    fun removeLocalAudio(track: DevotionalTrack) {
        if (audioPlayer.playbackState.value.activeItemId == track.id) {
            audioPlayer.stop()
        }
        val updated = localTracks.value.filterNot { it.id == track.id }
        localTracks.value = updated
        saveStoredTracks(updated)
        viewModelScope.launch {
            favoriteDao.deleteFavorite(track.id)
        }
    }

    fun toggleFavorite(track: DevotionalTrack) {
        viewModelScope.launch {
            if (track.isFavorite) {
                favoriteDao.deleteFavorite(track.id)
            } else {
                favoriteDao.insertFavorite(
                    FavoriteEntity(
                        id = track.id,
                        title = track.title,
                        category = track.category.name
                    )
                )
            }
        }
    }

    fun playOrToggleTrack(track: DevotionalTrack) {
        audioPlayer.playUri(
            id = track.id,
            title = track.title,
            uri = track.uriString.toUri()
        )
    }

    fun togglePlayPause() {
        audioPlayer.togglePlayPause()
    }

    fun seekTo(positionMs: Long) {
        audioPlayer.seekTo(positionMs)
    }

    fun stopPlayback() {
        audioPlayer.stop()
    }

    private fun resolveFileName(uri: Uri): String {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) {
                        val name = cursor.getString(idx)
                        if (!name.isNullOrBlank()) {
                            return name.substringBeforeLast('.')
                        }
                    }
                }
            }
        return uri.lastPathSegment?.substringAfterLast('/')?.substringBeforeLast('.')
            ?: "Devotional Audio"
    }

    private fun loadStoredTracks(): List<DevotionalTrack> {
        val raw = prefs.getString("tracks_json", null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val category = runCatching {
                        MediaCategory.valueOf(o.getString("category"))
                    }.getOrDefault(MediaCategory.BHAJAN)
                    add(
                        DevotionalTrack(
                            id = o.getString("id"),
                            title = o.getString("title"),
                            category = category,
                            uriString = o.getString("uri"),
                            isFavorite = false
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun saveStoredTracks(tracks: List<DevotionalTrack>) {
        val arr = JSONArray().apply {
            tracks.forEach { t ->
                put(JSONObject().apply {
                    put("id", t.id)
                    put("title", t.title)
                    put("category", t.category.name)
                    put("uri", t.uriString)
                })
            }
        }
        prefs.edit { putString("tracks_json", arr.toString()) }
    }
}
