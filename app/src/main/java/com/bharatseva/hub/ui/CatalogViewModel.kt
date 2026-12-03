package com.bharatseva.hub.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bharatseva.hub.BuildConfig
import com.bharatseva.hub.data.CatalogEntity
import com.bharatseva.hub.data.CatalogRepository
import com.bharatseva.hub.data.InteractionEntity
import com.bharatseva.hub.data.UserPreferences
import com.bharatseva.hub.data.UserSettings
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException

sealed interface DirectoryMessage {
    data object BootstrapFailed : DirectoryMessage
    data object RefreshNotConfigured : DirectoryMessage
    data object RefreshFailed : DirectoryMessage
    data class RefreshSucceeded(val count: Int) : DirectoryMessage
}

@HiltViewModel
class CatalogViewModel @Inject constructor(
    private val repository: CatalogRepository,
    private val preferences: UserPreferences
) : ViewModel() {
    val search = MutableStateFlow("")
    val remoteMessage = MutableStateFlow<DirectoryMessage?>(null)
    val refreshing = MutableStateFlow(false)
    val settings: StateFlow<UserSettings?> = preferences.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    val items: StateFlow<List<CatalogEntity>> = repository.all
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val interactions: StateFlow<Map<String, InteractionEntity>> = repository.interactions
        .map { entries -> entries.associateBy { it.id } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    init {
        viewModelScope.launch {
            try {
                repository.bootstrap()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                remoteMessage.value = DirectoryMessage.BootstrapFailed
            }
        }
    }

    fun toggleFavorite(id: String) = viewModelScope.launch { repository.toggleFavorite(id) }
    fun markOpened(id: String) = viewModelScope.launch { repository.markOpened(id) }
    fun acceptDisclaimer() = viewModelScope.launch { preferences.acceptDisclaimer() }
    fun setLanguage(v: String) = viewModelScope.launch { preferences.setLanguage(v) }
    fun setTheme(v: String) = viewModelScope.launch { preferences.setTheme(v) }
    fun setState(v: String) = viewModelScope.launch { preferences.setState(v) }
    fun refresh() {
        if (refreshing.value) return
        refreshing.value = true
        viewModelScope.launch {
            try {
                remoteMessage.value = if (BuildConfig.CATALOG_URL.isBlank()) DirectoryMessage.RefreshNotConfigured
                else repository.refresh().fold(
                    onSuccess = { DirectoryMessage.RefreshSucceeded(it) },
                    onFailure = { if (it is CancellationException) throw it else DirectoryMessage.RefreshFailed }
                )
            } finally {
                refreshing.value = false
            }
        }
    }
    fun clearRemoteMessage() { remoteMessage.value = null }
}
