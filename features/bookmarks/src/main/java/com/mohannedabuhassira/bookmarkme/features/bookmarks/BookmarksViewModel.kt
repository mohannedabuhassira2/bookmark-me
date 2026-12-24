package com.mohannedabuhassira.bookmarkme.features.bookmarks

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mohannedabuhassira.bookmarkme.core.data.save.BookmarkSaver
import com.mohannedabuhassira.bookmarkme.core.data.save.SaveResult
import com.mohannedabuhassira.bookmarkme.core.data.save.message
import com.mohannedabuhassira.bookmarkme.core.storage.repository.BookmarkRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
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
import javax.inject.Inject

@HiltViewModel
internal class BookmarksViewModel @Inject constructor(
    private val repository: BookmarkRepository,
    private val bookmarkSaver: BookmarkSaver,
    private val testLinks: TestLinksImporter
) : ViewModel() {
    var searchQuery by mutableStateOf("")
        private set

    private val selectedDomain = MutableStateFlow<String?>(null)
    private val addLinkState = MutableStateFlow(AddLinkState())
    private var testLinksJob: Job? = null

    private val messageChannel = Channel<String>(Channel.BUFFERED)

    val messages: Flow<String> = messageChannel.receiveAsFlow()

    val uiState: StateFlow<BookmarksUiState> = combine(
        repository.getAllBookmarks(),
        repository.getAllSites(),
        snapshotFlow { searchQuery },
        selectedDomain,
        addLinkState,
        ::buildBookmarksUiState
    )
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BookmarksUiState())

    fun selectSite(domain: String?) {
        selectedDomain.update { if (it == domain) null else domain }
    }

    fun updateSearchQuery(query: String) {
        searchQuery = query
    }

    fun deleteBookmark(id: Long) {
        viewModelScope.launch {
            repository.deleteBookmark(id)
        }
    }

    fun setAddLinkOpen(open: Boolean) {
        addLinkState.update { AddLinkState(isOpen = open, testLinksProgress = it.testLinksProgress) }
    }

    fun addLink(text: String) {
        if (text.isBlank()) {
            return
        }

        viewModelScope.launch {
            addLinkState.update { it.copy(isSaving = true, error = null) }
            when (val result = bookmarkSaver.save(text)) {
                is SaveResult.Saved -> {
                    setAddLinkOpen(false)
                    messageChannel.send(result.message)
                }
                SaveResult.NoLink -> addLinkState.update { it.copy(isSaving = false, error = result.message) }
            }
        }
    }

    fun addAllTestLinks() {
        if (testLinksJob?.isActive == true) {
            return
        }

        testLinksJob = viewModelScope.launch {
            val urls = testLinks.unsaved()
            setTestLinksProgress(Progress(0, urls.size))
            val saved = testLinks.save(urls, onSaved = ::advanceTestLinksProgress)
            setTestLinksProgress(null)
            messageChannel.send("Added $saved of ${urls.size} test links")
        }
    }

    fun removeAllTestLinks() {
        viewModelScope.launch {
            val removed = testLinks.removeAll()
            messageChannel.send(if (removed == 1) "Removed 1 test link" else "Removed $removed test links")
        }
    }

    private fun setTestLinksProgress(progress: Progress?) {
        addLinkState.update { it.copy(testLinksProgress = progress) }
    }

    private fun advanceTestLinksProgress() {
        addLinkState.update { state ->
            state.copy(testLinksProgress = state.testLinksProgress?.let { it.copy(done = it.done + 1) })
        }
    }
}
