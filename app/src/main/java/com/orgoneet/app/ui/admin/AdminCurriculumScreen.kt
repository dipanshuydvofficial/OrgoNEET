package com.orgoneet.app.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.orgoneet.app.data.local.ChapterEntity
import com.orgoneet.app.data.local.LectureEntity
import com.orgoneet.app.ui.components.ConfirmDeleteDialog
import com.orgoneet.app.ui.components.EmptyStateView
import com.orgoneet.app.ui.components.StatusPill

@Composable
fun AdminCurriculumScreen(
    chapters: List<ChapterEntity>,
    lectures: List<LectureEntity>,
    onOpenChapterEditor: (Long) -> Unit,
    onSaveChapter: (ChapterEntity) -> Unit,
    onDeleteChapter: (ChapterEntity) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var editingChapter by remember { mutableStateOf<ChapterEntity?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var deletingChapter by remember { mutableStateOf<ChapterEntity?>(null) }

    val filtered = remember(chapters, search) {
        if (search.isBlank()) chapters
        else chapters.filter {
            it.title.contains(search, true) || it.code.contains(search, true)
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showCreateDialog = true },
                icon = { Icon(Icons.Rounded.Add, null) },
                text = { Text("Add Chapter") }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Curriculum Manager", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Tap any chapter to add video lectures, attach PDFs & edit notes.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("Search chapters...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (filtered.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Rounded.MenuBook,
                    title = "No chapters found",
                    message = "Tap Add Chapter to create your first organic chemistry module."
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.id }) { chapter ->
                        val lecCount = lectures.count { it.chapterId == chapter.id }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenChapterEditor(chapter.id) },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        StatusPill(
                                            text = "${chapter.code} · Cl ${chapter.classLevel}",
                                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        StatusPill(
                                            text = if (chapter.isPublished) "Published" else "Draft",
                                            containerColor = if (chapter.isPublished) MaterialTheme.colorScheme.primaryContainer
                                            else MaterialTheme.colorScheme.secondaryContainer,
                                            contentColor = if (chapter.isPublished) MaterialTheme.colorScheme.onPrimaryContainer
                                            else MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                    Text(
                                        "$lecCount modules",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Text(
                                    chapter.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "${chapter.weightagePercent}% NEET weight · ${chapter.difficulty} · ${chapter.estimatedMinutes} min",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TextButton(onClick = { onOpenChapterEditor(chapter.id) }) {
                                        Icon(Icons.Rounded.VideoLibrary, null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Manage Lessons")
                                    }
                                    Row {
                                        IconButton(onClick = {
                                            onSaveChapter(chapter.copy(isPublished = !chapter.isPublished))
                                        }) {
                                            Icon(
                                                if (chapter.isPublished) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                                "Toggle publish"
                                            )
                                        }
                                        IconButton(onClick = { editingChapter = chapter }) {
                                            Icon(Icons.Rounded.Edit, "Edit chapter")
                                        }
                                        IconButton(onClick = { deletingChapter = chapter }) {
                                            Icon(
                                                Icons.Rounded.DeleteOutline,
                                                "Delete chapter",
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog || editingChapter != null) {
        ChapterEditorDialog(
            initial = editingChapter,
            nextSortOrder = (chapters.maxOfOrNull { it.sortOrder } ?: 0) + 1,
            onDismiss = {
                showCreateDialog = false
                editingChapter = null
            },
            onSave = { chapter ->
                onSaveChapter(chapter)
                showCreateDialog = false
                editingChapter = null
            }
        )
    }

    deletingChapter?.let { ch ->
        ConfirmDeleteDialog(
            title = "Delete ${ch.code}?",
            message = "Deleting \"${ch.title}\" will permanently remove all its lectures and progress records.",
            onConfirm = {
                onDeleteChapter(ch)
                deletingChapter = null
            },
            onDismiss = { deletingChapter = null }
        )
    }
}

@Composable
private fun ChapterEditorDialog(
    initial: ChapterEntity?,
    nextSortOrder: Int,
    onDismiss: () -> Unit,
    onSave: (ChapterEntity) -> Unit
) {
    var code by remember { mutableStateOf(initial?.code ?: "ORG-%02d".format(nextSortOrder)) }
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var classLevel by remember { mutableIntStateOf(initial?.classLevel ?: 12) }
    var weightage by remember { mutableStateOf((initial?.weightagePercent ?: 8).toString()) }
    var difficulty by remember { mutableStateOf(initial?.difficulty ?: "Core") }
    var estMinutes by remember { mutableStateOf((initial?.estimatedMinutes ?: 120).toString()) }
    var summary by remember { mutableStateOf(initial?.summary ?: "") }
    var sortOrder by remember { mutableStateOf((initial?.sortOrder ?: nextSortOrder).toString()) }
    var isPublished by remember { mutableStateOf(initial?.isPublished ?: true) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "New Chapter" else "Edit Chapter") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = code,
                        onValueChange = { code = it },
                        label = { Text("Code") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = sortOrder,
                        onValueChange = { sortOrder = it.filter(Char::isDigit) },
                        label = { Text("Order") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.width(84.dp)
                    )
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Chapter Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(11, 12).forEach { lvl ->
                        FilterChip(
                            selected = classLevel == lvl,
                            onClick = { classLevel = lvl },
                            label = { Text("Class $lvl") }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Foundation", "Core", "High-Yield").forEach { diff ->
                        FilterChip(
                            selected = difficulty == diff,
                            onClick = { difficulty = diff },
                            label = { Text(diff) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = weightage,
                        onValueChange = { weightage = it.filter(Char::isDigit) },
                        label = { Text("Weight %") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = estMinutes,
                        onValueChange = { estMinutes = it.filter(Char::isDigit) },
                        label = { Text("Minutes") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = summary,
                    onValueChange = { summary = it },
                    label = { Text("Chapter Summary") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Published to students")
                    Switch(checked = isPublished, onCheckedChange = { isPublished = it })
                }
                if (error != null) {
                    Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (title.isBlank() || code.isBlank()) {
                    error = "Code and title are required."
                } else {
                    onSave(
                        ChapterEntity(
                            id = initial?.id ?: 0,
                            code = code.trim().uppercase(),
                            title = title.trim(),
                            classLevel = classLevel,
                            weightagePercent = (weightage.toIntOrNull() ?: 5).coerceIn(1, 100),
                            difficulty = difficulty,
                            summary = summary.trim().ifBlank { "NEET Organic Chemistry chapter." },
                            estimatedMinutes = (estMinutes.toIntOrNull() ?: 90).coerceAtLeast(10),
                            sortOrder = sortOrder.toIntOrNull() ?: nextSortOrder,
                            isPublished = isPublished,
                            createdAt = initial?.createdAt ?: System.currentTimeMillis()
                        )
                    )
                }
            }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
