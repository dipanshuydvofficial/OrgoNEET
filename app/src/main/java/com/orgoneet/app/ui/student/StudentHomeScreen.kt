package com.orgoneet.app.ui.student

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.orgoneet.app.data.local.*
import com.orgoneet.app.ui.components.SectionHeader
import com.orgoneet.app.ui.components.StatusPill
import com.orgoneet.app.ui.theme.OrgoAmber
import com.orgoneet.app.ui.theme.OrgoTeal
import com.orgoneet.app.ui.theme.OrgoTealDark
import com.orgoneet.app.util.FormatUtils

@Composable
fun StudentHomeScreen(
    user: UserEntity,
    chapters: List<ChapterEntity>,
    lectures: List<LectureEntity>,
    reactions: List<ReactionCardEntity>,
    announcements: List<AnnouncementEntity>,
    lessonProgress: List<LessonProgressEntity>,
    flashcardProgress: List<FlashcardProgressEntity>,
    bookmarks: List<BookmarkEntity>,
    readAnnouncementIds: Set<Long>,
    onOpenChapter: (Long) -> Unit,
    onOpenLecture: (Long) -> Unit,
    onOpenReactions: () -> Unit,
    onOpenAnnouncements: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenAllChapters: () -> Unit
) {
    val completedIds = lessonProgress.filter { it.isCompleted }.map { it.lectureId }.toSet()
    val totalLectures = lectures.size
    val completedCount = lectures.count { it.id in completedIds }
    val completionFraction = if (totalLectures == 0) 0f else completedCount.toFloat() / totalLectures
    val animatedProgress by animateFloatAsState(targetValue = completionFraction, label = "courseProgress")

    val masteredCards = flashcardProgress.count { it.status == FlashcardStatus.MASTERED }
    val unreadNotices = announcements.count { it.id !in readAnnouncementIds }

    val nextLecture = lectures.firstOrNull { it.id !in completedIds } ?: lectures.firstOrNull()
    val nextLectureChapter = nextLecture?.let { l -> chapters.firstOrNull { it.id == l.chapterId } }
    val pinnedNotice = announcements.firstOrNull { it.isPinned } ?: announcements.firstOrNull()
    val highYieldChapters = chapters.sortedByDescending { it.weightagePercent }.take(4)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Header Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Hi, ${user.name.substringBefore(" ")} 👋",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${user.targetYear} · Organic Chemistry Track",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                BadgedBox(
                    badge = {
                        if (unreadNotices > 0) {
                            Badge { Text(unreadNotices.toString()) }
                        }
                    }
                ) {
                    FilledTonalIconButton(onClick = onOpenAnnouncements) {
                        Icon(Icons.Rounded.Notifications, contentDescription = "Announcements")
                    }
                }
            }
        }

        // Hero Progress Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(OrgoTealDark, OrgoTeal)
                        )
                    )
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Course Mastery",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            Text(
                                text = "${(completionFraction * 100).toInt()}% Complete",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White
                            )
                        }
                        Surface(
                            color = Color.White.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "$completedCount / $totalLectures lessons",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50)),
                        color = Color(0xFFFCD34D),
                        trackColor = Color.White.copy(alpha = 0.22f)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HeroStatChip(
                            label = "Cards Mastered",
                            value = "$masteredCards/${reactions.size}",
                            modifier = Modifier.weight(1f)
                        )
                        HeroStatChip(
                            label = "Bookmarks",
                            value = "${bookmarks.size}",
                            modifier = Modifier.weight(1f)
                        )
                        HeroStatChip(
                            label = "Chapters",
                            value = "${chapters.size}",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Continue Learning Card
        if (nextLecture != null) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenLecture(nextLecture.id) },
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (nextLecture.type == LectureTypes.VIDEO) {
                                    Icons.Rounded.PlayArrow
                                } else {
                                    Icons.Rounded.Description
                                },
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "CONTINUE LEARNING · ${nextLectureChapter?.code ?: "ORG"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = nextLecture.title,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${if (nextLecture.type == LectureTypes.VIDEO) "Video Lecture" else "Notes & PDF"} · ${FormatUtils.formatMinutes(nextLecture.durationMinutes)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Quick Actions Grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionTile(
                    title = "Reactions",
                    subtitle = "${reactions.size} Cards",
                    icon = Icons.Rounded.Science,
                    tint = MaterialTheme.colorScheme.primary,
                    container = MaterialTheme.colorScheme.primaryContainer,
                    onClick = onOpenReactions,
                    modifier = Modifier.weight(1f)
                )
                QuickActionTile(
                    title = "Bookmarks",
                    subtitle = "${bookmarks.size} Saved",
                    icon = Icons.Rounded.Bookmark,
                    tint = OrgoAmber,
                    container = MaterialTheme.colorScheme.secondaryContainer,
                    onClick = onOpenProgress,
                    modifier = Modifier.weight(1f)
                )
                QuickActionTile(
                    title = "Notices",
                    subtitle = if (unreadNotices > 0) "$unreadNotices New" else "Up to date",
                    icon = Icons.Rounded.Campaign,
                    tint = MaterialTheme.colorScheme.tertiary,
                    container = MaterialTheme.colorScheme.tertiaryContainer,
                    onClick = onOpenAnnouncements,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Pinned Announcement Highlight
        if (pinnedNotice != null) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenAnnouncements() },
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            Icons.Rounded.PushPin,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(18.dp)
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = pinnedNotice.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = FormatUtils.formatRelativeTime(pinnedNotice.createdAt),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                                )
                            }
                            Text(
                                text = pinnedNotice.body,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.9f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // High-Yield Chapters Section
        item {
            SectionHeader(
                title = "High-Yield NEET Chapters",
                subtitle = "Sorted by historical exam weightage",
                actionText = "View all",
                onActionClick = onOpenAllChapters
            )
        }

        items(highYieldChapters, key = { it.id }) { chapter ->
            val chapterLectures = lectures.filter { it.chapterId == chapter.id }
            val chapterDone = chapterLectures.count { it.id in completedIds }
            ChapterSummaryCard(
                chapter = chapter,
                completedCount = chapterDone,
                totalCount = chapterLectures.size,
                onClick = { onOpenChapter(chapter.id) }
            )
        }
    }
}

@Composable
private fun HeroStatChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = Color.White.copy(alpha = 0.13f),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.8f),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    container: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(container),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = tint, modifier = Modifier.size(18.dp))
            }
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun ChapterSummaryCard(
    chapter: ChapterEntity,
    completedCount: Int,
    totalCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ratio = if (totalCount == 0) 0f else completedCount.toFloat() / totalCount
    val diffContainer = when (chapter.difficulty) {
        "High-Yield" -> MaterialTheme.colorScheme.secondaryContainer
        "Core" -> MaterialTheme.colorScheme.tertiaryContainer
        else -> MaterialTheme.colorScheme.primaryContainer
    }
    val diffContent = when (chapter.difficulty) {
        "High-Yield" -> MaterialTheme.colorScheme.onSecondaryContainer
        "Core" -> MaterialTheme.colorScheme.onTertiaryContainer
        else -> MaterialTheme.colorScheme.onPrimaryContainer
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
    ) {
        Column(
            modifier = Modifier.padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusPill(
                        text = "${chapter.code} · Class ${chapter.classLevel}",
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    StatusPill(
                        text = "${chapter.weightagePercent}% weight",
                        containerColor = diffContainer,
                        contentColor = diffContent
                    )
                }
                Text(
                    text = FormatUtils.formatMinutes(chapter.estimatedMinutes),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = chapter.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = chapter.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LinearProgressIndicator(
                    progress = { ratio },
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(50)),
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Text(
                    text = "$completedCount/$totalCount",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
