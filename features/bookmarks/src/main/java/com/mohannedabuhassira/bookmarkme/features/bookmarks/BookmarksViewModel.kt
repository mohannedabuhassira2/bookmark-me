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
import com.mohannedabuhassira.bookmarkme.core.model.Site
import com.mohannedabuhassira.bookmarkme.core.storage.entity.BookmarkEntity
import com.mohannedabuhassira.bookmarkme.core.storage.entity.SiteEntity
import com.mohannedabuhassira.bookmarkme.core.storage.repository.BookmarkRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import javax.inject.Inject

@HiltViewModel
class BookmarksViewModel @Inject constructor(
    private val repository: BookmarkRepository,
    private val bookmarkSaver: BookmarkSaver
) : ViewModel() {
    /**
     * The search field's text. It's Compose state rather than part of [uiState] so the field shows
     * each keystroke at once: going through [uiState] lags behind fast typing and moves the cursor back.
     */
    var searchQuery by mutableStateOf("")
        private set

    private val selectedDomain = MutableStateFlow<String?>(null)
    private val addLink = MutableStateFlow(AddLinkState())

    private val messageChannel = Channel<String>(Channel.BUFFERED)

    /** One-off messages for a snackbar, e.g. after saving a link. */
    val messages: Flow<String> = messageChannel.receiveAsFlow()

    val uiState: StateFlow<BookmarksUiState> = combine(
        repository.getAllBookmarks(),
        repository.getAllSites(),
        snapshotFlow { searchQuery },
        selectedDomain,
        addLink,
        ::buildState
    )
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BookmarksUiState())

    /** Selects a site's tab, or all bookmarks for null. Selecting the selected tab again clears it. */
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
        addLink.update { AddLinkState(isOpen = open, testLinksProgress = it.testLinksProgress) }
    }

    /** Saves every test link that isn't saved yet, a few at a time. */
    fun addAllTestLinks() {
        if (addLink.value.testLinksProgress != null) {
            return
        }

        viewModelScope.launch {
            val savedUrls = repository.getAllBookmarks()
                .first()
                .map { it.url }
                .toSet()
            val urls = TEST_LINK_URLS.filter { it !in savedUrls }
            addLink.update { it.copy(testLinksProgress = Progress(0, urls.size)) }

            val semaphore = Semaphore(TEST_LINKS_AT_ONCE)
            val saved = urls
                .map { url ->
                    async {
                        semaphore.withPermit {
                            val result = bookmarkSaver.save(url)
                            addLink.update { state ->
                                state.copy(testLinksProgress = state.testLinksProgress?.let { it.copy(done = it.done + 1) })
                            }
                            result is SaveResult.Saved
                        }
                    }
                }
                .awaitAll()
                .count { it }

            addLink.update { it.copy(testLinksProgress = null) }
            messageChannel.send("Added $saved of ${urls.size} test links")
        }
    }

    fun removeAllTestLinks() {
        viewModelScope.launch {
            val removed = repository.deleteBookmarks(TEST_LINK_URLS)
            messageChannel.send(if (removed == 1) "Removed 1 test link" else "Removed $removed test links")
        }
    }

    fun addLink(text: String) {
        if (text.isBlank()) {
            return
        }

        viewModelScope.launch {
            addLink.update { it.copy(isSaving = true, error = null) }
            when (val result = bookmarkSaver.save(text)) {
                is SaveResult.Saved -> {
                    addLink.value = AddLinkState()
                    messageChannel.send(result.message)
                }
                SaveResult.NoLink -> addLink.update { it.copy(isSaving = false, error = result.message) }
            }
        }
    }

    private fun buildState(
        bookmarks: List<BookmarkEntity>,
        sites: List<SiteEntity>,
        query: String,
        domain: String?,
        addLink: AddLinkState
    ): BookmarksUiState {
        val sitesByDomain = sites.associate { it.domain to it.toSite() }
        val tabs = bookmarks
            .groupingBy { it.domain }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .map { (tabDomain, count) -> SiteTab(sitesByDomain.siteOf(tabDomain), count) }
        val selected = domain?.takeIf { selectedDomain -> tabs.any { it.site.domain == selectedDomain } }
        val items = bookmarks
            .filter { selected == null || it.domain == selected }
            .map { BookmarkItem(it, sitesByDomain.siteOf(it.domain)) }
            .filter { it.matches(query) }

        return BookmarksUiState(
            isLoading = false,
            totalCount = bookmarks.size,
            tabs = tabs,
            selectedDomain = selected,
            searchQuery = query,
            bookmarks = items,
            addLink = addLink
        )
    }

    private fun Map<String, Site>.siteOf(domain: String): Site =
        this[domain] ?: Site(domain, domain, Site.DEFAULT_BRAND_COLOR_HEX)

    private companion object {
        const val TEST_LINKS_AT_ONCE = 4
    }
}
