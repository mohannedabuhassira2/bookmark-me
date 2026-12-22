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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetValue
import androidx.compose.material3.SuggestionChip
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.mohannedabuhassira.bookmarkme.core.model.Site
import com.mohannedabuhassira.bookmarkme.features.share.Links
import com.mohannedabuhassira.bookmarkme.core.designsystem.AppIcons
import com.mohannedabuhassira.bookmarkme.features.bookmarks.AddLinkState
import com.mohannedabuhassira.bookmarkme.features.bookmarks.Progress
import com.mohannedabuhassira.bookmarkme.features.bookmarks.TEST_LINKS
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddLinkSheet(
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
    var text by rememberSaveable { mutableStateOf("") }
    // The error belongs to the text that was saved; editing it hides the error.
    var savedText by rememberSaveable { mutableStateOf<String?>(null) }
    val save = {
        savedText = text
        onSave(text)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Save a link",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Paste a link, or any text with one in it.",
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
                    Text("Paste")
                }
            } else {
                IconButton(onClick = { onTextChange("") }, enabled = enabled) {
                    Icon(
                        painter = painterResource(AppIcons.Clear),
                        contentDescription = "Clear"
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

/** The favicon and domain of the link in [text], once there is one. */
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
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(horizontal = 4.dp)
        ) {
            SiteFavicon(site = site, modifier = Modifier.size(24.dp))
            Text(
                text = site.domain,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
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
            Text(if (isExpanded) "Hide test links" else "Show test links")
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
                        Text("Add all")
                    }
                    OutlinedButton(
                        onClick = onRemoveAll,
                        enabled = enabled && progress == null
                    ) {
                        Text("Remove all")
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
            text = "Adding test links: ${progress.done} of ${progress.total}",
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
            Text("Reading the page…")
        } else {
            Text("Save")
        }
    }
}
