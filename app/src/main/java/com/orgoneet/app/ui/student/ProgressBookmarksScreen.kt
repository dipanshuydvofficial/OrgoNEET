package com.orgoneet.app.ui.student

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.orgoneet.app.data.local.*
import com.orgoneet.app.ui.components.EmptyStateView
import com.orgoneet.app.ui.components.KpiCard
import com.orgoneet.app.ui.components.StatusPill

@Composable
fun ProgressBookmarksScreen(
    chapters: List<ChapterEntity>,
    lectures: List<LectureEntity>,
    reactions: List<ReactionCardEntity>,
    lessonProgress: List<LessonProgressEntity>,
    flashcardProgress: List<FlashcardProgressEntity>,
    bookmarks: List<BookmarkEntity>,
    onOpenLecture: (Long) -> Unit,
    onOpenReactions: () -> Unit,
    onRemoveBookmark: (String, Long) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Progress, 1 = Bookmarks
    val completedIds = lessonProgress.filter { it.isCompleted }.map { it.lectureId }.toSet()
    val masteredCount = flashcardProgress.count { it.status == FlashcardStatus.MASTERED }
    val learningCount = flashcardProgress.count { it.status == FlashcardStatus.LEARNING }
    val unseenCount = (reactions.size - masteredCount - learningCount).coerceAtLeast(0)

    val bookmarkedLectures = remember(bookmarks, lectures) {
        val ids = bookmarks.filter { it.itemType == BookmarkTypes.LECTURE }.map { it.itemId }.toSet()
        lectures.filter { it.id in ids }
    }
    val bookmarkedReactions = remember(bookmarks, reactions) {
        val ids = bookmarks.filter { it.itemType == BookmarkTypes.REACTION }.map { it.itemId }.toSet()
        reactions.filter { it.id in ids }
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
                text = "Progress & Bookmarks",
                style = MaterialTheme.typography.headlineMedium
            )
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.clip(RoundedCornerShape(12.dp)),
                indicator = {}
            ) {
                listOf("Progress", "Bookmarks (${bookmarks.size})").forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = {
                            Text(
                                label,
                                fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        modifier = Modifier
                            .padding(4.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(
                                if (selectedTab == idx) MaterialTheme.colorScheme.surface
                                else androidx.compose.ui.graphics.Color.Transparent
                            )
                    )
                }
            }
        }

        if (selectedTab == 0) {
            val doneLectures = lectures.count { it.id in completedIds }
            val overallPct = if (lectures.isEmpty()) 0 else (doneLectures * 100 / lectures.size)

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        KpiCard(
                            label = "Course Done",
                            value = "$overallPct%",
                            subtitle = "$doneLectures/${lectures.size} modules",
                            icon = Icons.Rounded.TrendingUp,
                            tint = MaterialTheme.colorScheme.primary,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.weight(1f)
                        )
                        KpiCard(
                            label = "Cards Mastered",
                            value = "$masteredCount",
                            subtitle = "of ${reactions.size} reactions",
                            icon = Icons.Rounded.Science,
                            tint = MaterialTheme.colorScheme.secondary,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Flashcard Breakdown
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("Flashcard Mastery Breakdown", style = MaterialTheme.typography.titleSmall)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                StatusPill(
                                    text = "Mastered: $masteredCount",
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                StatusPill(
                                    text = "Reviewing: $learningCount",
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                StatusPill(
                                    text = "Unseen: $unseenCount",
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                item {
                    Text(
                        "Chapter-wise Completion",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                items(chapters, key = { it.id }) { chapter ->
                    val chLectures = lectures.filter { it.chapterId == chapter.id }
                    val done = chLectures.count { it.id in completedIds }
                    val ratio = if (chLectures.isEmpty()) 0f else done.toFloat() / chLectures.size
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    "${chapter.code} · ${chapter.title}",
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    "$done/${chLectures.size}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            LinearProgressIndicator(
                                progress = { ratio },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                        }
                    }
                }
            }
        } else {
            if (bookmarkedLectures.isEmpty() && bookmarkedReactions.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Rounded.BookmarkBorder,
                    title = "No bookmarks saved yet",
                    message = "Bookmark any lecture, PDF note, or reaction card for quick last-minute NEET revision."
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (bookmarkedLectures.isNotEmpty()) {
                        item {
                            Text("Saved Lectures & Notes", style = MaterialTheme.typography.titleMedium)
                        }
                        items(bookmarkedLectures, key = { "L_${it.id}" }) { lecture ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenLecture(lecture.id) },
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        if (lecture.type == LectureTypes.VIDEO) Icons.Rounded.OndemandVideo else Icons.Rounded.Description,
                                        null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(lecture.title, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            if (lecture.type == LectureTypes.VIDEO) "Video Lecture" else "Notes / PDF",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { onRemoveBookmark(BookmarkTypes.LECTURE, lecture.id) }) {
                                        Icon(Icons.Rounded.BookmarkRemove, "Remove bookmark")
                                    }
                                }
                            }
                        }
                    }

                    if (bookmarkedReactions.isNotEmpty()) {
                        item {
                            Text(
                                "Saved Reactions & Reagents",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }
                        items(bookmarkedReactions, key = { "R_${it.id}" }) { card ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenReactions() },
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(Icons.Rounded.Science, null, tint = MaterialTheme.colorScheme.secondary)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(card.name, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            card.reagent,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    IconButton(onClick = { onRemoveBookmark(BookmarkTypes.REACTION, card.id) }) {
                                        Icon(Icons.Rounded.BookmarkRemove, "Remove bookmark")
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
