package com.mohannedabuhassira.bookmarkme.features.bookmark

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mohannedabuhassira.bookmarkme.core.storage.repository.BookmarkRepository
import com.mohannedabuhassira.bookmarkme.features.bookmark.share.BookmarkHighlight
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
internal class BookmarksViewModel @Inject constructor(
    private val repository: BookmarkRepository,
    bookmarkHighlight: BookmarkHighlight
) : ViewModel() {
    var searchQuery by mutableStateOf("")
        private set

    private val selectedDomain = MutableStateFlow<String?>(null)
    private val highlightedId = MutableStateFlow<Long?>(null)
    private val addRequestsChannel = Channel<Unit>(Channel.CONFLATED)

    val addRequests: Flow<Unit> = addRequestsChannel.receiveAsFlow()

    val uiState: StateFlow<BookmarksUiState> = combine(
        repository.getAllBookmarks(),
        repository.getAllSites(),
        snapshotFlow { searchQuery },
        selectedDomain,
        highlightedId,
        ::buildBookmarksUiState
    )
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BookmarksUiState())

    init {
        viewModelScope.launch {
            bookmarkHighlight.requests.collect { id -> highlight(id) }
        }
    }

    private fun highlight(id: Long) {
        selectedDomain.value = null
        searchQuery = ""
        highlightedId.value = id
    }

    fun endHighlight() {
        highlightedId.value = null
    }

    fun selectSite(domain: String?) {
        selectedDomain.update { if (it == domain) null else domain }
    }

    fun updateSearchQuery(query: String) {
        searchQuery = query
    }

    fun deleteBookmark(id: Long) {
        viewModelScope.launch {
            repository.deleteBookmark(id)
            Timber.d("Deleted bookmark %d", id)
        }
    }

    fun requestAdd() {
        addRequestsChannel.trySend(Unit)
    }
}
