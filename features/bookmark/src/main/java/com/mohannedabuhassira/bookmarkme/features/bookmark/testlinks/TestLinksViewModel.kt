package com.mohannedabuhassira.bookmarkme.features.bookmark.testlinks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

internal data class Progress(
    val done: Int,
    val total: Int
)

@HiltViewModel
internal class TestLinksViewModel @Inject constructor(
    private val testLinks: TestLinksImporter
) : ViewModel() {
    private val _progress = MutableStateFlow<Progress?>(null)
    private var addJob: Job? = null
    private val messageChannel = Channel<String>(Channel.BUFFERED)

    val progress: StateFlow<Progress?> = _progress.asStateFlow()
    val messages: Flow<String> = messageChannel.receiveAsFlow()

    fun addAll() {
        if (addJob?.isActive == true) {
            return
        }

        addJob = viewModelScope.launch {
            val urls = testLinks.unsaved()
            _progress.value = Progress(0, urls.size)
            val saved = testLinks.save(urls) {
                _progress.update { it?.copy(done = it.done + 1) }
            }
            _progress.value = null
            messageChannel.send("Added $saved of ${urls.size} test links")
        }
    }

    fun removeAll() {
        viewModelScope.launch {
            val removed = testLinks.removeAll()
            messageChannel.send(if (removed == 1) "Removed 1 test link" else "Removed $removed test links")
        }
    }
}
