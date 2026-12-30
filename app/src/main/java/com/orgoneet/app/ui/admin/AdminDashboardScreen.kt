package com.orgoneet.app.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.orgoneet.app.data.local.*
import com.orgoneet.app.ui.components.KpiCard
import com.orgoneet.app.ui.components.SectionHeader
import com.orgoneet.app.ui.components.StatusPill
import com.orgoneet.app.ui.theme.AdminSlate

@Composable
fun AdminDashboardScreen(
    adminUser: UserEntity,
    chapters: List<ChapterEntity>,
    lectures: List<LectureEntity>,
    reactions: List<ReactionCardEntity>,
    announcements: List<AnnouncementEntity>,
    users: List<UserEntity>,
    allLessonProgress: List<LessonProgressEntity>,
    onGoCurriculum: () -> Unit,
    onGoReactions: () -> Unit,
    onGoAnnouncements: () -> Unit,
    onGoStudents: () -> Unit,
    onPreviewStudentView: () -> Unit
) {
    val students = users.filter { it.role == UserRoles.STUDENT }
    val publishedLectures = lectures.count { it.isPublished }
    val pdfCount = lectures.count { it.type == LectureTypes.PDF_NOTES || it.pdfUri.isNotBlank() }
    val totalPossible = (students.size * lectures.size).coerceAtLeast(1)
    val completedTotal = allLessonProgress.count { p ->
        p.isCompleted && students.any { it.id == p.userId }
    }
    val cohortAvgFraction = if (students.isEmpty() || lectures.isEmpty()) 0f
    else (completedTotal.toFloat() / totalPossible).coerceIn(0f, 1f)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Admin Console Header Banner
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = AdminSlate,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(
                            text = "ADMIN CONSOLE · LIVE DB",
                            containerColor = Color(0xFF38BDF8).copy(alpha = 0.2f),
                            contentColor = Color(0xFF7DD3FC),
                            icon = Icons.Rounded.AdminPanelSettings
                        )
                        FilledTonalButton(
                            onClick = onPreviewStudentView,
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = Color.White.copy(alpha = 0.14f),
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Rounded.Visibility, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Student View", style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Welcome, ${adminUser.name}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White
                        )
                        Text(
                            text = "Manage NEET Organic syllabus, PDFs, reaction flashcards & notices. Payments are out of scope.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "Cohort Avg. Completion",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                            Text(
                                "${(cohortAvgFraction * 100).toInt()}%",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFF34D399),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        LinearProgressIndicator(
                            progress = { cohortAvgFraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(50)),
                            color = Color(0xFF34D399),
                            trackColor = Color.White.copy(alpha = 0.18f)
                        )
                    }
                }
            }
        }

        // KPI Grid Row 1
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KpiCard(
                    label = "Chapters",
                    value = "${chapters.size}",
                    subtitle = "${chapters.count { it.isPublished }} published",
                    icon = Icons.Rounded.MenuBook,
                    tint = MaterialTheme.colorScheme.primary,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.weight(1f).clickable { onGoCurriculum() }
                )
                KpiCard(
                    label = "Lectures & PDFs",
                    value = "${lectures.size}",
                    subtitle = "$publishedLectures live · $pdfCount notes",
                    icon = Icons.Rounded.OndemandVideo,
                    tint = MaterialTheme.colorScheme.tertiary,
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    modifier = Modifier.weight(1f).clickable { onGoCurriculum() }
                )
            }
        }

        // KPI Grid Row 2
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KpiCard(
                    label = "Reaction Cards",
                    value = "${reactions.size}",
                    subtitle = "${reactions.count { it.isPublished }} published",
                    icon = Icons.Rounded.Science,
                    tint = MaterialTheme.colorScheme.secondary,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.weight(1f).clickable { onGoReactions() }
                )
                KpiCard(
                    label = "Students",
                    value = "${students.size}",
                    subtitle = "${students.count { it.isActive }} active",
                    icon = Icons.Rounded.Groups,
                    tint = MaterialTheme.colorScheme.primary,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.weight(1f).clickable { onGoStudents() }
                )
            }
        }

        // Quick Admin Actions
        item {
            SectionHeader(
                title = "Management Modules",
                subtitle = "Changes reflect immediately in Student View"
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                AdminActionRow(
                    title = "Curriculum & PDF Manager",
                    subtitle = "${chapters.size} chapters · ${lectures.size} modules (add videos or local PDFs)",
                    icon = Icons.Rounded.LibraryBooks,
                    onClick = onGoCurriculum
                )
                AdminActionRow(
                    title = "Reactions & Flashcards CMS",
                    subtitle = "${reactions.size} named reactions, reagents & NEET traps",
                    icon = Icons.Rounded.Science,
                    onClick = onGoReactions
                )
                AdminActionRow(
                    title = "Announcements & Alerts",
                    subtitle = "${announcements.size} notices · ${announcements.count { it.isPinned }} pinned",
                    icon = Icons.Rounded.Campaign,
                    onClick = onGoAnnouncements
                )
                AdminActionRow(
                    title = "Students & Access Control",
                    subtitle = "Track progress, toggle account access, or add users",
                    icon = Icons.Rounded.ManageAccounts,
                    onClick = onGoStudents
                )
            }
        }
    }
}

@Composable
private fun AdminActionRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(Icons.Rounded.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
