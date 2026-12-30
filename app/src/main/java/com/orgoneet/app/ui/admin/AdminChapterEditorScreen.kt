package com.orgoneet.app.ui.admin

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.orgoneet.app.data.local.ChapterEntity
import com.orgoneet.app.data.local.LectureEntity
import com.orgoneet.app.data.local.LectureTypes
import com.orgoneet.app.ui.components.ConfirmDeleteDialog
import com.orgoneet.app.ui.components.EmptyStateView
import com.orgoneet.app.ui.components.StatusPill
import com.orgoneet.app.util.FormatUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminChapterEditorScreen(
    chapter: ChapterEntity?,
    lectures: List<LectureEntity>,
    onBack: () -> Unit,
    onSaveLecture: (LectureEntity) -> Unit,
    onDeleteLecture: (LectureEntity) -> Unit,
    onPreviewLecture: (Long) -> Unit
) {
    var editingLecture by remember { mutableStateOf<LectureEntity?>(null) }
    var showCreate by remember { mutableStateOf(false) }
    var deletingLecture by remember { mutableStateOf<LectureEntity?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(chapter?.code ?: "Chapter", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        Text(chapter?.title ?: "Lessons", style = MaterialTheme.typography.titleMedium, maxLines = 1)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            if (chapter != null) {
                ExtendedFloatingActionButton(
                    onClick = { showCreate = true },
                    icon = { Icon(Icons.Rounded.Add, null) },
                    text = { Text("Add Module") }
                )
            }
        }
    ) { padding ->
        if (lectures.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                EmptyStateView(
                    icon = Icons.Rounded.VideoLibrary,
                    title = "No lectures or notes yet",
                    message = "Add a video lecture or attach a study PDF from your device or URL."
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(padding),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(lectures, key = { it.id }) { lec ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth()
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
                                        text = "#${lec.sortOrder} · ${if (lec.type == LectureTypes.VIDEO) "Video" else "Notes/PDF"}",
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    if (!lec.isPublished) {
                                        StatusPill(
                                            text = "Draft",
                                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                    if (lec.pdfUri.isNotBlank()) {
                                        StatusPill(
                                            text = "PDF Attached",
                                            containerColor = MaterialTheme.colorScheme.errorContainer,
                                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                                        )
                                    }
                                }
                                Text(
                                    FormatUtils.formatMinutes(lec.durationMinutes),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Text(lec.title, style = MaterialTheme.typography.titleMedium)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(onClick = { onPreviewLecture(lec.id) }) {
                                    Icon(Icons.Rounded.PlayArrow, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Preview")
                                }
                                Row {
                                    IconButton(onClick = { onSaveLecture(lec.copy(isPublished = !lec.isPublished)) }) {
                                        Icon(
                                            if (lec.isPublished) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                            "Toggle visibility"
                                        )
                                    }
                                    IconButton(onClick = { editingLecture = lec }) {
                                        Icon(Icons.Rounded.Edit, "Edit")
                                    }
                                    IconButton(onClick = { deletingLecture = lec }) {
                                        Icon(
                                            Icons.Rounded.DeleteOutline,
                                            "Delete",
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

    if ((showCreate || editingLecture != null) && chapter != null) {
        LectureEditorDialog(
            chapterId = chapter.id,
            initial = editingLecture,
            nextOrder = (lectures.maxOfOrNull { it.sortOrder } ?: 0) + 1,
            onDismiss = {
                showCreate = false
                editingLecture = null
            },
            onSave = {
                onSaveLecture(it)
                showCreate = false
                editingLecture = null
            }
        )
    }

    deletingLecture?.let { lec ->
        ConfirmDeleteDialog(
            title = "Delete module?",
            message = "Remove \"${lec.title}\" from ${chapter?.code ?: "this chapter"}?",
            onConfirm = {
                onDeleteLecture(lec)
                deletingLecture = null
            },
            onDismiss = { deletingLecture = null }
        )
    }
}

@Composable
private fun LectureEditorDialog(
    chapterId: Long,
    initial: LectureEntity?,
    nextOrder: Int,
    onDismiss: () -> Unit,
    onSave: (LectureEntity) -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var type by remember { mutableStateOf(initial?.type ?: LectureTypes.VIDEO) }
    var duration by remember { mutableStateOf((initial?.durationMinutes ?: 30).toString()) }
    var sortOrder by remember { mutableStateOf((initial?.sortOrder ?: nextOrder).toString()) }
    var videoUrl by remember { mutableStateOf(initial?.videoUrl ?: "") }
    var pdfUri by remember { mutableStateOf(initial?.pdfUri ?: "") }
    var keyTakeaways by remember { mutableStateOf(initial?.keyTakeaways ?: "") }
    var notesContent by remember { mutableStateOf(initial?.notesContent ?: "") }
    var isPublished by remember { mutableStateOf(initial?.isPublished ?: true) }
    var error by remember { mutableStateOf<String?>(null) }

    val pdfPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            pdfUri = uri.toString()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Lecture / Notes" else "Edit Module") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Module Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = type == LectureTypes.VIDEO,
                        onClick = { type = LectureTypes.VIDEO },
                        label = { Text("Video Lecture") }
                    )
                    FilterChip(
                        selected = type == LectureTypes.PDF_NOTES,
                        onClick = { type = LectureTypes.PDF_NOTES },
                        label = { Text("PDF / Notes") }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = duration,
                        onValueChange = { duration = it.filter(Char::isDigit) },
                        label = { Text("Duration (min)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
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
                if (type == LectureTypes.VIDEO) {
                    OutlinedTextField(
                        value = videoUrl,
                        onValueChange = { videoUrl = it },
                        label = { Text("Video URL (.mp4 / YouTube link)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedTextField(
                    value = pdfUri,
                    onValueChange = { pdfUri = it },
                    label = { Text("PDF URL or Device URI") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        IconButton(onClick = { pdfPicker.launch(arrayOf("application/pdf")) }) {
                            Icon(Icons.Rounded.AttachFile, "Pick local PDF")
                        }
                    }
                )
                OutlinedTextField(
                    value = keyTakeaways,
                    onValueChange = { keyTakeaways = it },
                    label = { Text("Key Takeaways (bullet summary)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notesContent,
                    onValueChange = { notesContent = it },
                    label = { Text("Offline Notes (# Heading, • bullet)") },
                    minLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Published")
                    Switch(checked = isPublished, onCheckedChange = { isPublished = it })
                }
                if (error != null) {
                    Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (title.isBlank()) {
                    error = "Module title is required."
                } else {
                    onSave(
                        LectureEntity(
                            id = initial?.id ?: 0,
                            chapterId = chapterId,
                            title = title.trim(),
                            type = type,
                            durationMinutes = (duration.toIntOrNull() ?: 20).coerceAtLeast(1),
                            videoUrl = videoUrl.trim(),
                            pdfUri = pdfUri.trim(),
                            notesContent = notesContent.trim(),
                            keyTakeaways = keyTakeaways.trim(),
                            sortOrder = sortOrder.toIntOrNull() ?: nextOrder,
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
