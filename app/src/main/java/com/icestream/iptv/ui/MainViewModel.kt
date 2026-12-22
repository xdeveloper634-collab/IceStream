package com.icestream.iptv.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.icestream.iptv.data.Channel
import com.icestream.iptv.data.FavoritesStore
import com.icestream.iptv.data.PlaylistRepository
import com.icestream.iptv.data.PlaylistSource
import com.icestream.iptv.data.PlaylistSources
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class ChannelUiState(
    val isLoading: Boolean = true,
    val channels: List<Channel> = emptyList(),
    val error: String? = null,
    val source: PlaylistSource? = null
)

class MainViewModel(private val favoritesStore: FavoritesStore) : ViewModel() {

    private val _state = MutableStateFlow(ChannelUiState(source = PlaylistSources.global))
    val state: StateFlow<ChannelUiState> = _state

    private val _favorites = MutableStateFlow(favoritesStore.load())
    val favorites: StateFlow<List<Channel>> = _favorites

    init {
        load(PlaylistSources.global)
    }

    fun load(source: PlaylistSource) {
        _state.value = _state.value.copy(isLoading = true, error = null, source = source)
        viewModelScope.launch {
            try {
                val channels = PlaylistRepository.load(source)
                _state.value = ChannelUiState(isLoading = false, channels = channels, source = source)
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: "خطا در دریافت لیست شبکه‌ها"
                )
            }
        }
    }

    fun retry() {
        _state.value.source?.let { load(it) }
    }

    fun isFavorite(url: String): Boolean = _favorites.value.any { it.url == url }

    fun toggleFavorite(channel: Channel) {
        val current = _favorites.value
        val next = if (current.any { it.url == channel.url }) {
            current.filterNot { it.url == channel.url }
        } else {
            current + channel
        }
        _favorites.value = next
        favoritesStore.save(next)
    }
}
