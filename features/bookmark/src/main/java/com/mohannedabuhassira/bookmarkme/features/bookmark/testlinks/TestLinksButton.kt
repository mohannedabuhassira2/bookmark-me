package com.mohannedabuhassira.bookmarkme.features.bookmark.testlinks

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mohannedabuhassira.bookmarkme.core.designsystem.AppIcons
import com.mohannedabuhassira.bookmarkme.core.designsystem.theme.BookmarkMeTheme
import com.mohannedabuhassira.bookmarkme.features.bookmark.R

@Composable
internal fun TestLinksButton(
    viewModel: TestLinksViewModel,
    onPick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val progress by viewModel.progress.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }
    }

    TestLinksButton(
        progress = progress,
        onPick = onPick,
        onAddAll = viewModel::addAll,
        onRemoveAll = viewModel::removeAll,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TestLinksButton(
    progress: Progress?,
    onPick: (String) -> Unit,
    onAddAll: () -> Unit,
    onRemoveAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isOpen by rememberSaveable { mutableStateOf(false) }

    ExtendedFloatingActionButton(
        onClick = { isOpen = true },
        modifier = modifier,
        icon = {
            if (progress == null) {
                Icon(painter = painterResource(AppIcons.Link), contentDescription = null)
            } else {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            }
        },
        text = {
            Text(
                if (progress == null) {
                    stringResource(R.string.test_links)
                } else {
                    stringResource(R.string.adding_test_links, progress.done, progress.total)
                }
            )
        }
    )

    if (isOpen) {
        ModalBottomSheet(onDismissRequest = { isOpen = false }) {
            TestLinksPanel(
                progress = progress,
                onPick = {
                    isOpen = false
                    onPick(it)
                },
                onAddAll = onAddAll,
                onRemoveAll = onRemoveAll
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TestLinksPanel(
    progress: Progress?,
    onPick: (String) -> Unit,
    onAddAll: () -> Unit,
    onRemoveAll: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(R.string.test_links),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onAddAll, enabled = progress == null) {
                Text(stringResource(R.string.add_all))
            }
            OutlinedButton(onClick = onRemoveAll, enabled = progress == null) {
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
                    SuggestionChip(onClick = { onPick(url) }, label = { Text(label) })
                }
            }
        }
    }
}

@Composable
private fun TestLinksProgress(progress: Progress) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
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

@Preview(showBackground = true)
@Composable
private fun TestLinksPanelPreview() {
    BookmarkMeTheme {
        Surface {
            TestLinksPanel(progress = Progress(12, 55), onPick = {}, onAddAll = {}, onRemoveAll = {})
        }
    }
}
