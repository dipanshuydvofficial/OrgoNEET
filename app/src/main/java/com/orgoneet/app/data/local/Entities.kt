package com.orgoneet.app.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

object UserRoles {
    const val STUDENT = "STUDENT"
    const val ADMIN = "ADMIN"
}

object LectureTypes {
    const val VIDEO = "VIDEO"
    const val PDF_NOTES = "PDF_NOTES"
}

object BookmarkTypes {
    const val LECTURE = "LECTURE"
    const val REACTION = "REACTION"
}

object FlashcardStatus {
    const val LEARNING = "LEARNING"
    const val MASTERED = "MASTERED"
}

object AnnouncementPriority {
    const val INFO = "INFO"
    const val IMPORTANT = "IMPORTANT"
    const val EXAM_ALERT = "EXAM_ALERT"
}

object ReactionCategories {
    val ALL = listOf(
        "Name Reaction",
        "Reagent",
        "Oxidation",
        "Reduction",
        "Distinction Test",
        "Mechanism"
    )
}

@Entity(
    tableName = "users",
    indices = [Index(value = ["email"], unique = true)]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val email: String,
    val passwordHash: String,
    val salt: String,
    val role: String = UserRoles.STUDENT,
    val targetYear: String = "NEET 2027",
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "chapters")
data class ChapterEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val code: String,
    val title: String,
    val classLevel: Int, // 11 or 12
    val weightagePercent: Int,
    val difficulty: String, // Foundation, Core, High-Yield
    val summary: String,
    val estimatedMinutes: Int,
    val sortOrder: Int,
    val isPublished: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "lectures",
    foreignKeys = [
        ForeignKey(
            entity = ChapterEntity::class,
            parentColumns = ["id"],
            childColumns = ["chapterId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("chapterId")]
)
data class LectureEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val chapterId: Long,
    val title: String,
    val type: String = LectureTypes.VIDEO, // VIDEO or PDF_NOTES
    val durationMinutes: Int,
    val videoUrl: String = "",
    val pdfUri: String = "",
    val notesContent: String = "",
    val keyTakeaways: String = "",
    val sortOrder: Int = 1,
    val isPublished: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "reaction_cards",
    foreignKeys = [
        ForeignKey(
            entity = ChapterEntity::class,
            parentColumns = ["id"],
            childColumns = ["chapterId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("chapterId")]
)
data class ReactionCardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val chapterId: Long? = null,
    val name: String,
    val category: String,
    val equation: String,
    val reagent: String,
    val conditions: String = "",
    val product: String,
    val mechanismHint: String,
    val examTrap: String,
    val difficulty: String = "Medium", // Easy, Medium, Tricky
    val isPublished: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "announcements")
data class AnnouncementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val body: String,
    val priority: String = AnnouncementPriority.INFO,
    val authorName: String = "OrgoNEET Academic Team",
    val isPinned: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "lesson_progress",
    primaryKeys = ["userId", "lectureId"],
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = LectureEntity::class,
            parentColumns = ["id"],
            childColumns = ["lectureId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("userId"), Index("lectureId")]
)
data class LessonProgressEntity(
    val userId: Long,
    val lectureId: Long,
    val isCompleted: Boolean = false,
    val lastPositionSec: Int = 0,
    val completedAt: Long? = null
)

@Entity(
    tableName = "bookmarks",
    primaryKeys = ["userId", "itemType", "itemId"],
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("userId")]
)
data class BookmarkEntity(
    val userId: Long,
    val itemType: String,
    val itemId: Long,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "flashcard_progress",
    primaryKeys = ["userId", "cardId"],
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ReactionCardEntity::class,
            parentColumns = ["id"],
            childColumns = ["cardId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("userId"), Index("cardId")]
)
data class FlashcardProgressEntity(
    val userId: Long,
    val cardId: Long,
    val status: String, // LEARNING or MASTERED
    val reviewCount: Int = 1,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "announcement_reads",
    primaryKeys = ["userId", "announcementId"],
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = AnnouncementEntity::class,
            parentColumns = ["id"],
            childColumns = ["announcementId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("userId"), Index("announcementId")]
)
data class AnnouncementReadEntity(
    val userId: Long,
    val announcementId: Long,
    val readAt: Long = System.currentTimeMillis()
)
