package com.mohannedabuhassira.bookmarkme.features.bookmarks.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetValue
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mohannedabuhassira.bookmarkme.core.data.Links
import com.mohannedabuhassira.bookmarkme.core.designsystem.AppIcons
import com.mohannedabuhassira.bookmarkme.core.designsystem.theme.BookmarkMeTheme
import com.mohannedabuhassira.bookmarkme.core.model.Site
import com.mohannedabuhassira.bookmarkme.features.bookmarks.AddLinkState
import com.mohannedabuhassira.bookmarkme.features.bookmarks.Progress
import com.mohannedabuhassira.bookmarkme.features.bookmarks.R
import com.mohannedabuhassira.bookmarkme.features.bookmarks.TEST_LINKS
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AddLinkSheet(
    state: AddLinkState,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
    onAddAllTestLinks: () -> Unit,
    onRemoveAllTestLinks: () -> Unit
) {
    val isSaving by rememberUpdatedState(state.isSaving)
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { it != SheetValue.Hidden || !isSaving }
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        AddLinkForm(
            state = state,
            onSave = onSave,
            onAddAllTestLinks = onAddAllTestLinks,
            onRemoveAllTestLinks = onRemoveAllTestLinks
        )
    }
}

@Composable
private fun AddLinkForm(
    state: AddLinkState,
    onSave: (String) -> Unit,
    onAddAllTestLinks: () -> Unit,
    onRemoveAllTestLinks: () -> Unit
) {
    var text by rememberSaveable { mutableStateOf("") }
    var savedText by rememberSaveable { mutableStateOf<String?>(null) }
    val save = {
        savedText = text
        onSave(text)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = stringResource(R.string.save_link_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = stringResource(R.string.save_link_message),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        LinkField(
            text = text,
            onTextChange = { text = it },
            error = state.error?.takeIf { savedText == text },
            enabled = !state.isSaving,
            onDone = save
        )
        SitePreview(text = text)
        TestLinks(
            enabled = !state.isSaving,
            progress = state.testLinksProgress,
            onPick = { text = it },
            onAddAll = onAddAllTestLinks,
            onRemoveAll = onRemoveAllTestLinks
        )
        SaveButton(
            isSaving = state.isSaving,
            enabled = text.isNotBlank(),
            onClick = save
        )
    }
}

@Composable
private fun LinkField(
    text: String,
    onTextChange: (String) -> Unit,
    error: String?,
    enabled: Boolean,
    onDone: () -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    OutlinedTextField(
        value = text,
        onValueChange = onTextChange,
        modifier = Modifier
            .fillMaxWidth()
            .focusRequester(focusRequester),
        enabled = enabled,
        placeholder = { Text("https://") },
        leadingIcon = {
            Icon(
                painter = painterResource(AppIcons.Link),
                contentDescription = null
            )
        },
        trailingIcon = {
            if (text.isEmpty()) {
                TextButton(
                    onClick = {
                        scope.launch {
                            clipboard.getClipEntry()
                                ?.clipData
                                ?.takeIf { it.itemCount > 0 }
                                ?.getItemAt(0)
                                ?.text
                                ?.let { onTextChange(it.toString()) }
                        }
                    },
                    enabled = enabled,
                    modifier = Modifier.padding(end = 4.dp)
                ) {
                    Text(stringResource(R.string.paste))
                }
            } else {
                IconButton(onClick = { onTextChange("") }, enabled = enabled) {
                    Icon(
                        painter = painterResource(AppIcons.Clear),
                        contentDescription = stringResource(R.string.clear)
                    )
                }
            }
        },
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        maxLines = 3,
        shape = RoundedCornerShape(16.dp),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(
            onDone = {
                if (text.isNotBlank()) {
                    onDone()
                }
            }
        )
    )
}

@Composable
private fun SitePreview(text: String) {
    val site = remember(text) {
        Links.firstIn(text)?.let(Site::unknown)
    }
    var shownSite by remember { mutableStateOf(site) }
    if (site != null) {
        shownSite = site
    }

    AnimatedVisibility(
        visible = site != null,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut()
    ) {
        val site = shownSite ?: return@AnimatedVisibility
        SiteLabel(
            site = site,
            text = site.domain,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
    }
}

@Composable
private fun TestLinks(
    enabled: Boolean,
    progress: Progress?,
    onPick: (String) -> Unit,
    onAddAll: () -> Unit,
    onRemoveAll: () -> Unit
) {
    var isExpanded by rememberSaveable { mutableStateOf(false) }

    Column {
        TextButton(onClick = { isExpanded = !isExpanded }) {
            Text(stringResource(if (isExpanded) R.string.hide_test_links else R.string.show_test_links))
        }
        AnimatedVisibility(visible = isExpanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 240.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onAddAll,
                        enabled = enabled && progress == null
                    ) {
                        Text(stringResource(R.string.add_all))
                    }
                    OutlinedButton(
                        onClick = onRemoveAll,
                        enabled = enabled && progress == null
                    ) {
                        Text(stringResource(R.string.remove_all))
                    }
                }
                progress?.let { TestLinksProgress(it) }
                TEST_LINKS.forEach { (siteName, links) ->
                    Text(
                        text = siteName,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        links.forEach { (label, url) ->
                            SuggestionChip(
                                onClick = { onPick(url) },
                                label = { Text(label) },
                                enabled = enabled
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TestLinksProgress(progress: Progress) {
    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.padding(vertical = 4.dp)
    ) {
        Text(
            text = stringResource(R.string.adding_test_links, progress.done, progress.total),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        LinearProgressIndicator(
            progress = { if (progress.total == 0) 1f else progress.done.toFloat() / progress.total },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun SaveButton(
    isSaving: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled && !isSaving,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        if (isSaving) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.size(12.dp))
            Text(stringResource(R.string.reading_page))
        } else {
            Text(stringResource(R.string.save))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AddLinkFormPreview() {
    BookmarkMeTheme {
        Surface {
            AddLinkForm(
                state = AddLinkState(isOpen = true),
                onSave = {},
                onAddAllTestLinks = {},
                onRemoveAllTestLinks = {}
            )
        }
    }
}
