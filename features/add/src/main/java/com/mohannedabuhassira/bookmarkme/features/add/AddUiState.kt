package com.mohannedabuhassira.bookmarkme.features.add

import com.mohannedabuhassira.bookmarkme.core.data.preview.BookmarkPreview
import com.mohannedabuhassira.bookmarkme.core.model.Site

internal data class AddUiState(
    val preview: PreviewState = PreviewState.Empty,
    val isSaving: Boolean = false
) {
    val canSave: Boolean
        get() = !isSaving && preview.hasLink
}

internal sealed interface PreviewState {
    val hasLink: Boolean
        get() = this !is Empty && this !is NoLink

    data object Empty : PreviewState

    data object NoLink : PreviewState

    data class Loading(val site: Site) : PreviewState

    data class Loaded(val preview: BookmarkPreview) : PreviewState

    data class NotLoaded(val site: Site) : PreviewState
}
