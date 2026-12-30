package com.orgoneet.app.ui.student

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.orgoneet.app.data.local.ChapterEntity
import com.orgoneet.app.data.local.LectureEntity
import com.orgoneet.app.data.local.LessonProgressEntity
import com.orgoneet.app.ui.components.EmptyStateView

@Composable
fun ChaptersScreen(
    chapters: List<ChapterEntity>,
    lectures: List<LectureEntity>,
    lessonProgress: List<LessonProgressEntity>,
    onOpenChapter: (Long) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("All") }
    val filters = listOf("All", "Class 11", "Class 12", "High-Yield")

    val completedIds = remember(lessonProgress) {
        lessonProgress.filter { it.isCompleted }.map { it.lectureId }.toSet()
    }

    val filtered = remember(chapters, query, filter) {
        chapters.filter { ch ->
            val matchesFilter = when (filter) {
                "Class 11" -> ch.classLevel == 11
                "Class 12" -> ch.classLevel == 12
                "High-Yield" -> ch.difficulty == "High-Yield"
                else -> true
            }
            val matchesQuery = query.isBlank() ||
                ch.title.contains(query, ignoreCase = true) ||
                ch.code.contains(query, ignoreCase = true) ||
                ch.summary.contains(query, ignoreCase = true)
            matchesFilter && matchesQuery
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Organic Syllabus",
                style = MaterialTheme.typography.headlineMedium
            )
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search chapters, topics, e.g. GOC, SN2...") },
                leadingIcon = { Icon(Icons.Rounded.Search, null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Rounded.Close, "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                )
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filters) { f ->
                    FilterChip(
                        selected = filter == f,
                        onClick = { filter = f },
                        label = { Text(f) }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            EmptyStateView(
                icon = Icons.Rounded.MenuBook,
                title = "No matching chapters",
                message = "Try clearing your search query or switching to the All filter.",
                actionLabel = "Reset Filters",
                onAction = {
                    query = ""
                    filter = "All"
                }
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered, key = { it.id }) { chapter ->
                    val chLectures = lectures.filter { it.chapterId == chapter.id }
                    val done = chLectures.count { it.id in completedIds }
                    ChapterSummaryCard(
                        chapter = chapter,
                        completedCount = done,
                        totalCount = chLectures.size,
                        onClick = { onOpenChapter(chapter.id) }
                    )
                }
            }
        }
    }
}
