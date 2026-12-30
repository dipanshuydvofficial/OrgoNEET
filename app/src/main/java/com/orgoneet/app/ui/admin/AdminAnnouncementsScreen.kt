package com.orgoneet.app.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.orgoneet.app.data.local.AnnouncementEntity
import com.orgoneet.app.data.local.AnnouncementPriority
import com.orgoneet.app.ui.components.ConfirmDeleteDialog
import com.orgoneet.app.ui.components.EmptyStateView
import com.orgoneet.app.ui.components.StatusPill
import com.orgoneet.app.util.FormatUtils

@Composable
fun AdminAnnouncementsScreen(
    adminName: String,
    announcements: List<AnnouncementEntity>,
    onSaveAnnouncement: (AnnouncementEntity) -> Unit,
    onDeleteAnnouncement: (AnnouncementEntity) -> Unit
) {
    var editing by remember { mutableStateOf<AnnouncementEntity?>(null) }
    var showCreate by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<AnnouncementEntity?>(null) }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showCreate = true },
                icon = { Icon(Icons.Rounded.Add, null) },
                text = { Text("Post Notice") }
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
                    .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp)
            ) {
                Text("Announcements Manager", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Pin key updates & NEET alerts directly to every student's Home feed.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (announcements.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Rounded.Campaign,
                    title = "No notices posted",
                    message = "Tap Post Notice to send an update to your students."
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(announcements, key = { it.id }) { item ->
                        val (bg, fg) = when (item.priority) {
                            AnnouncementPriority.EXAM_ALERT -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
                            AnnouncementPriority.IMPORTANT -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
                            else -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
                        }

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
                                            text = item.priority.replace("_", " "),
                                            containerColor = bg,
                                            contentColor = fg
                                        )
                                        if (item.isPinned) {
                                            StatusPill(
                                                text = "Pinned",
                                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                icon = Icons.Rounded.PushPin
                                            )
                                        }
                                    }
                                    Text(
                                        FormatUtils.formatRelativeTime(item.createdAt),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(item.title, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    item.body,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    TextButton(onClick = { onSaveAnnouncement(item.copy(isPinned = !item.isPinned)) }) {
                                        Icon(Icons.Rounded.PushPin, null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(if (item.isPinned) "Unpin" else "Pin")
                                    }
                                    IconButton(onClick = { editing = item }) {
                                        Icon(Icons.Rounded.Edit, "Edit")
                                    }
                                    IconButton(onClick = { deleting = item }) {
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

    if (showCreate || editing != null) {
        AnnouncementEditorDialog(
            initial = editing,
            authorName = adminName,
            onDismiss = {
                showCreate = false
                editing = null
            },
            onSave = {
                onSaveAnnouncement(it)
                showCreate = false
                editing = null
            }
        )
    }

    deleting?.let { item ->
        ConfirmDeleteDialog(
            title = "Delete announcement?",
            message = "Remove \"${item.title}\" from all student feeds?",
            onConfirm = {
                onDeleteAnnouncement(item)
                deleting = null
            },
            onDismiss = { deleting = null }
        )
    }
}

@Composable
private fun AnnouncementEditorDialog(
    initial: AnnouncementEntity?,
    authorName: String,
    onDismiss: () -> Unit,
    onSave: (AnnouncementEntity) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var body by remember { mutableStateOf(initial?.body ?: "") }
    var priority by remember { mutableStateOf(initial?.priority ?: AnnouncementPriority.INFO) }
    var isPinned by remember { mutableStateOf(initial?.isPinned ?: false) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Post Announcement" else "Edit Announcement") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Headline") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    label = { Text("Message Body") },
                    minLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        AnnouncementPriority.INFO to "Info",
                        AnnouncementPriority.IMPORTANT to "Important",
                        AnnouncementPriority.EXAM_ALERT to "Exam Alert"
                    ).forEach { (value, label) ->
                        FilterChip(
                            selected = priority == value,
                            onClick = { priority = value },
                            label = { Text(label) }
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Pin to top of Student Home")
                    Switch(checked = isPinned, onCheckedChange = { isPinned = it })
                }
                if (error != null) {
                    Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (title.isBlank() || body.isBlank()) {
                    error = "Headline and message are required."
                } else {
                    onSave(
                        AnnouncementEntity(
                            id = initial?.id ?: 0,
                            title = title.trim(),
                            body = body.trim(),
                            priority = priority,
                            authorName = initial?.authorName ?: authorName,
                            isPinned = isPinned,
                            createdAt = initial?.createdAt ?: System.currentTimeMillis()
                        )
                    )
                }
            }) {
                Text(if (initial == null) "Publish" else "Update")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
