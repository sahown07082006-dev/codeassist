package dev.minimalide.app.ui.workspace.build

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.minimalide.app.ui.design.components.Eyebrow
import dev.minimalide.app.ui.design.components.IdeIcons
import dev.minimalide.app.ui.design.components.MonoChip
import dev.minimalide.app.ui.design.theme.IdeCodeFontFamily
import dev.minimalide.app.ui.design.theme.LocalSyntaxColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BuildConsoleSheet(
    logs: List<String>,
    isBuilding: Boolean,
    onClearLogs: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val listState = rememberLazyListState()
    val colors = MaterialTheme.colorScheme
    val syntax = LocalSyntaxColors.current

    LaunchedEffect(logs.size) {
        if (logs.isNotEmpty()) {
            listState.animateScrollToItem(logs.lastIndex)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 20.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = IdeIcons.Terminal,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(20.dp),
                )
                Column(Modifier.weight(1f)) {
                    Eyebrow(text = "Build Output")
                    Text(
                        text = if (isBuilding) "Building APK..." else "Build Console",
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
                MonoChip(
                    text = if (isBuilding) "RUNNING" else "READY",
                    container = if (isBuilding) colors.primaryContainer else colors.surfaceContainerHigh,
                    content = if (isBuilding) colors.onPrimaryContainer else colors.onSurfaceVariant,
                )
                if (logs.isNotEmpty() && !isBuilding) {
                    IconButton(onClick = onClearLogs, modifier = Modifier.size(34.dp)) {
                        Icon(
                            imageVector = IdeIcons.Delete,
                            contentDescription = "Clear logs",
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(34.dp)) {
                    Icon(
                        imageVector = IdeIcons.Close,
                        contentDescription = "Close console",
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            if (isBuilding) {
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.5f))
            Spacer(Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 180.dp, max = 360.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(syntax.editorBackground)
                    .padding(12.dp),
            ) {
                if (logs.isEmpty()) {
                    Text(
                        text = "No build output yet. Tap Build / Run in the toolbar to start.",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = IdeCodeFontFamily),
                        color = syntax.comment,
                        modifier = Modifier.align(Alignment.CenterStart),
                    )
                } else {
                    LazyColumn(
                        state = listState,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        contentPadding = PaddingValues(vertical = 2.dp),
                    ) {
                        items(logs) { line ->
                            val lineColor = when {
                                line.contains("error", ignoreCase = true) ||
                                    line.contains("failed", ignoreCase = true) -> syntax.errorUnderline
                                line.contains("warn", ignoreCase = true) -> syntax.warningUnderline
                                line.startsWith("[") -> syntax.type
                                else -> syntax.plainText
                            }
                            Text(
                                text = line,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = IdeCodeFontFamily,
                                    fontSize = 12.sp,
                                    lineHeight = 17.sp,
                                ),
                                color = lineColor,
                            )
                        }
                    }
                }
            }
        }
    }
}