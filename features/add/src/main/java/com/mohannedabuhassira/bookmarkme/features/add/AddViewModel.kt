package com.mohannedabuhassira.bookmarkme.features.add

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mohannedabuhassira.bookmarkme.core.data.Links
import com.mohannedabuhassira.bookmarkme.core.data.preview.BookmarkPreviewer
import com.mohannedabuhassira.bookmarkme.core.data.save.BookmarkHighlight
import com.mohannedabuhassira.bookmarkme.core.data.save.BookmarkSaver
import com.mohannedabuhassira.bookmarkme.core.data.save.SaveResult
import com.mohannedabuhassira.bookmarkme.core.model.Site
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.transformLatest
import kotlinx.coroutines.launch
import okhttp3.HttpUrl
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
internal class AddViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val previewer: BookmarkPreviewer,
    private val bookmarkSaver: BookmarkSaver,
    private val bookmarkHighlight: BookmarkHighlight
) : ViewModel() {
    var text by mutableStateOf(savedStateHandle.get<String>("url").orEmpty())
        private set

    private val isSaving = MutableStateFlow(false)
    private val closedChannel = Channel<Unit>(Channel.CONFLATED)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val preview: Flow<PreviewState> = snapshotFlow { text }
        .map { Input(isBlank = it.isBlank(), link = Links.firstIn(it)) }
        .distinctUntilChanged()
        .transformLatest { input ->
            val link = input.link
            when {
                link != null -> {
                    emit(PreviewState.Loading(Site.unknown(link)))
                    delay(TYPING_PAUSE_MILLIS.milliseconds)
                    val preview = previewer.preview(link)
                    emit(if (preview.isLoaded) PreviewState.Loaded(preview) else PreviewState.NotLoaded(preview.site))
                }
                input.isBlank -> emit(PreviewState.Empty)
                else -> emit(PreviewState.NoLink)
            }
        }

    val closed: Flow<Unit> = closedChannel.receiveAsFlow()

    val uiState: StateFlow<AddUiState> = combine(preview, isSaving, ::AddUiState)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AddUiState())

    fun updateText(text: String) {
        this.text = text
    }

    fun save() {
        val link = Links.firstIn(text) ?: return
        if (isSaving.value) {
            return
        }

        isSaving.value = true
        viewModelScope.launch {
            val result = bookmarkSaver.save(link.toString())
            if (result is SaveResult.Saved) {
                bookmarkHighlight.request(result.bookmark.id)
            }
            closedChannel.send(Unit)
        }
    }

    fun close() {
        closedChannel.trySend(Unit)
    }

    private data class Input(val isBlank: Boolean, val link: HttpUrl?)

    private companion object {
        const val TYPING_PAUSE_MILLIS = 400L
    }
}
