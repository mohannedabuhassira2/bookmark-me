package com.mohannedabuhassira.bookmarkme.features.add

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mohannedabuhassira.bookmarkme.core.data.preview.BookmarkPreview
import com.mohannedabuhassira.bookmarkme.core.designsystem.AppIcons
import com.mohannedabuhassira.bookmarkme.core.designsystem.theme.BookmarkMeTheme
import com.mohannedabuhassira.bookmarkme.core.model.Site
import com.mohannedabuhassira.bookmarkme.features.add.components.PostPreview
import kotlinx.coroutines.launch

@Composable
internal fun AddScreen(viewModel: AddViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    AddContent(
        state = state,
        text = viewModel.text,
        onTextChange = viewModel::updateText,
        onSave = viewModel::save,
        onClose = viewModel::close
    )
}

@Composable
private fun AddContent(
    state: AddUiState,
    text: String,
    onTextChange: (String) -> Unit,
    onSave: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.add_bookmark),
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(
                            painter = painterResource(AppIcons.Clear),
                            contentDescription = stringResource(R.string.close)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        bottomBar = {
            SaveButton(
                isSaving = state.isSaving,
                enabled = state.canSave,
                onClick = onSave
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LinkField(
                text = text,
                onTextChange = onTextChange,
                enabled = !state.isSaving,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            PostPreview(
                state = state.preview,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun LinkField(
    text: String,
    onTextChange: (String) -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        if (text.isEmpty()) {
            focusRequester.requestFocus()
        }
    }

    OutlinedTextField(
        value = text,
        onValueChange = onTextChange,
        modifier = modifier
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
                                ?.let {
                                    onTextChange(it.toString())
                                    focusManager.clearFocus()
                                }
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
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() })
    )
}

@Composable
private fun SaveButton(
    isSaving: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .height(56.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        if (isSaving) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.size(12.dp))
            Text(stringResource(R.string.saving))
        } else {
            Text(
                text = stringResource(R.string.save),
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AddContentPreview() {
    val site = Site("theverge.com", "The Verge", 0xFF5000F8L)
    BookmarkMeTheme {
        AddContent(
            state = AddUiState(
                preview = PreviewState.Loaded(
                    BookmarkPreview(
                        site = site,
                        title = "The humanoid robots are coming",
                        description = "A look at the companies building robots that walk and work like people.",
                        imageUrl = null
                    )
                )
            ),
            text = "https://www.theverge.com/robots",
            onTextChange = {},
            onSave = {},
            onClose = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AddContentEmptyPreview() {
    BookmarkMeTheme {
        AddContent(
            state = AddUiState(),
            text = "",
            onTextChange = {},
            onSave = {},
            onClose = {}
        )
    }
}
