package com.orgoneet.app.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.orgoneet.app.data.local.ChapterEntity
import com.orgoneet.app.data.local.ReactionCardEntity
import com.orgoneet.app.data.local.ReactionCategories
import com.orgoneet.app.ui.components.ConfirmDeleteDialog
import com.orgoneet.app.ui.components.EmptyStateView
import com.orgoneet.app.ui.components.StatusPill

@Composable
fun AdminReactionsScreen(
    reactions: List<ReactionCardEntity>,
    chapters: List<ChapterEntity>,
    onSaveReaction: (ReactionCardEntity) -> Unit,
    onDeleteReaction: (ReactionCardEntity) -> Unit
) {
    var categoryFilter by remember { mutableStateOf("All") }
    var search by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf<ReactionCardEntity?>(null) }
    var showCreate by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<ReactionCardEntity?>(null) }

    val filtered = remember(reactions, categoryFilter, search) {
        reactions.filter { r ->
            val okCat = categoryFilter == "All" || r.category == categoryFilter
            val okQ = search.isBlank() ||
                r.name.contains(search, true) ||
                r.reagent.contains(search, true)
            okCat && okQ
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showCreate = true },
                icon = { Icon(Icons.Rounded.Add, null) },
                text = { Text("Add Reaction") }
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
                Text("Reactions & Flashcards CMS", style = MaterialTheme.typography.headlineMedium)
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("Search reactions or reagents...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf("All") + ReactionCategories.ALL) { cat ->
                        FilterChip(
                            selected = categoryFilter == cat,
                            onClick = { categoryFilter = cat },
                            label = { Text(cat) }
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Rounded.Science,
                    title = "No reaction cards match",
                    message = "Tap Add Reaction to add a named reaction, reagent, or distinction test."
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.id }) { card ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        StatusPill(
                                            text = card.category,
                                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        StatusPill(
                                            text = if (card.isPublished) card.difficulty else "Draft",
                                            containerColor = if (card.isPublished) MaterialTheme.colorScheme.surfaceVariant
                                            else MaterialTheme.colorScheme.secondaryContainer,
                                            contentColor = if (card.isPublished) MaterialTheme.colorScheme.onSurfaceVariant
                                            else MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                    Row {
                                        IconButton(onClick = { editing = card }, modifier = Modifier.size(34.dp)) {
                                            Icon(Icons.Rounded.Edit, "Edit", modifier = Modifier.size(18.dp))
                                        }
                                        IconButton(onClick = { deleting = card }, modifier = Modifier.size(34.dp)) {
                                            Icon(
                                                Icons.Rounded.DeleteOutline,
                                                "Delete",
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                                Text(card.name, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Reagent: ${card.reagent}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "Product: ${card.product}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreate || editing != null) {
        ReactionEditorDialog(
            initial = editing,
            chapters = chapters,
            onDismiss = {
                showCreate = false
                editing = null
            },
            onSave = {
                onSaveReaction(it)
                showCreate = false
                editing = null
            }
        )
    }

    deleting?.let { card ->
        ConfirmDeleteDialog(
            title = "Delete reaction card?",
            message = "Remove \"${card.name}\" from the flashcards and cheat sheet deck?",
            onConfirm = {
                onDeleteReaction(card)
                deleting = null
            },
            onDismiss = { deleting = null }
        )
    }
}

@Composable
private fun ReactionEditorDialog(
    initial: ReactionCardEntity?,
    chapters: List<ChapterEntity>,
    onDismiss: () -> Unit,
    onSave: (ReactionCardEntity) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: ReactionCategories.ALL.first()) }
    var chapterId by remember { mutableStateOf(initial?.chapterId ?: chapters.firstOrNull()?.id) }
    var equation by remember { mutableStateOf(initial?.equation ?: "") }
    var reagent by remember { mutableStateOf(initial?.reagent ?: "") }
    var conditions by remember { mutableStateOf(initial?.conditions ?: "") }
    var product by remember { mutableStateOf(initial?.product ?: "") }
    var mechanismHint by remember { mutableStateOf(initial?.mechanismHint ?: "") }
    var examTrap by remember { mutableStateOf(initial?.examTrap ?: "") }
    var difficulty by remember { mutableStateOf(initial?.difficulty ?: "Medium") }
    var isPublished by remember { mutableStateOf(initial?.isPublished ?: true) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Reaction Card" else "Edit Reaction Card") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Reaction / Reagent Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ReactionCategories.ALL) { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) }
                        )
                    }
                }
                OutlinedTextField(
                    value = equation,
                    onValueChange = { equation = it },
                    label = { Text("Reaction Equation") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = reagent,
                    onValueChange = { reagent = it },
                    label = { Text("Reagent") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = conditions,
                    onValueChange = { conditions = it },
                    label = { Text("Conditions (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = product,
                    onValueChange = { product = it },
                    label = { Text("Major Product") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = mechanismHint,
                    onValueChange = { mechanismHint = it },
                    label = { Text("Mechanism Hint") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = examTrap,
                    onValueChange = { examTrap = it },
                    label = { Text("NEET Exam Trap") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Easy", "Medium", "Tricky").forEach { d ->
                        FilterChip(
                            selected = difficulty == d,
                            onClick = { difficulty = d },
                            label = { Text(d) }
                        )
                    }
                }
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
                if (name.isBlank() || reagent.isBlank() || product.isBlank()) {
                    error = "Name, reagent, and product are required."
                } else {
                    onSave(
                        ReactionCardEntity(
                            id = initial?.id ?: 0,
                            chapterId = chapterId,
                            name = name.trim(),
                            category = category,
                            equation = equation.trim().ifBlank { "$reagent → $product" },
                            reagent = reagent.trim(),
                            conditions = conditions.trim(),
                            product = product.trim(),
                            mechanismHint = mechanismHint.trim(),
                            examTrap = examTrap.trim(),
                            difficulty = difficulty,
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
