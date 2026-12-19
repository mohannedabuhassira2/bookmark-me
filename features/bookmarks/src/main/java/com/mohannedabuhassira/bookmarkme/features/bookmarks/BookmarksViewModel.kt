package com.mohannedabuhassira.bookmarkme.features.bookmarks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mohannedabuhassira.bookmarkme.core.common.Site
import com.mohannedabuhassira.bookmarkme.core.storage.BookmarkEntity
import com.mohannedabuhassira.bookmarkme.core.storage.BookmarkRepository
import com.mohannedabuhassira.bookmarkme.features.share.ShareIntentHandler
import com.mohannedabuhassira.bookmarkme.features.share.ShareResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BookmarksUiState(
    val bookmarks: List<BookmarkEntity> = emptyList(),
    /** Saved sites by domain. */
    val sites: Map<String, Site> = emptyMap(),
    val selectedAppKey: String? = null,
    val searchQuery: String = "",
    val isSearchExpanded: Boolean = false,
    val isLoading: Boolean = true,
    val isAddDialogOpen: Boolean = false,
    val isAddingLink: Boolean = false
)

@HiltViewModel
class BookmarksViewModel @Inject constructor(
    private val repository: BookmarkRepository,
    private val shareIntentHandler: ShareIntentHandler
) : ViewModel() {
    private val _uiState = MutableStateFlow(BookmarksUiState())
    val uiState: StateFlow<BookmarksUiState> = _uiState.asStateFlow()

    init {
        loadBookmarks()
        loadSites()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun loadBookmarks() {
        _uiState
            .map { it.searchQuery }
            .distinctUntilChanged()
            .flatMapLatest { searchQuery ->
                if (searchQuery.isNotBlank()) {
                    repository.searchBookmarks(searchQuery)
                } else {
                    repository.getAllBookmarks()
                }
            }
            .onEach { list ->
                _uiState.value = _uiState.value.copy(bookmarks = list, isLoading = false)
            }
            .launchIn(viewModelScope)
    }

    private fun loadSites() {
        repository.getAllSites()
            .onEach { sites ->
                _uiState.value = _uiState.value.copy(sites = sites.associate { it.domain to it.toSite() })
            }
            .launchIn(viewModelScope)
    }

    fun selectAppFilter(appKey: String?) {
        val nextKey = if (_uiState.value.selectedAppKey == appKey) null else appKey
        _uiState.value = _uiState.value.copy(selectedAppKey = nextKey)
    }

    fun toggleSearchExpanded() {
        val nextExpanded = !_uiState.value.isSearchExpanded
        val nextQuery = if (!nextExpanded) "" else _uiState.value.searchQuery
        _uiState.value = _uiState.value.copy(isSearchExpanded = nextExpanded, searchQuery = nextQuery)
    }

    fun updateSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }

    fun deleteBookmark(id: Long) {
        viewModelScope.launch {
            repository.deleteBookmark(id)
        }
    }

    fun setAddDialogOpen(open: Boolean) {
        _uiState.value = _uiState.value.copy(isAddDialogOpen = open)
    }

    fun addBookmarkFromText(text: String, onResult: (Boolean, String?) -> Unit) {
        if (text.isBlank()) return
        _uiState.value = _uiState.value.copy(isAddingLink = true)

        shareIntentHandler.handleUrlText(
            text = text,
            scope = viewModelScope
        ) { result ->
            _uiState.value = _uiState.value.copy(isAddingLink = false)
            when (result) {
                is ShareResult.Success -> {
                    _uiState.value = _uiState.value.copy(isAddDialogOpen = false)
                    onResult(true, "Saved bookmark from ${result.bookmark.domain}")
                }
                is ShareResult.NoUrlFound -> {
                    onResult(false, "No valid link found in text")
                }
                is ShareResult.InvalidIntent -> {
                    onResult(false, "Invalid link input")
                }
            }
        }
    }
}
