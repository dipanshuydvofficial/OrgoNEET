package com.orgoneet.app.data.repository

import com.orgoneet.app.data.local.*
import com.orgoneet.app.util.SecurityUtils
import kotlinx.coroutines.flow.Flow

sealed class AuthResult {
    data class Success(val user: UserEntity) : AuthResult()
    data class Error(val message: String) : AuthResult()
}

class OrgoRepository(private val db: AppDatabase) {

    // Seed check
    suspend fun ensureSeeded() {
        SeedData.populateIfEmpty(db)
    }

    // Auth & Users
    suspend fun login(email: String, password: String): AuthResult {
        val cleanEmail = email.trim().lowercase()
        if (cleanEmail.isBlank() || password.isBlank()) {
            return AuthResult.Error("Please enter both email and password.")
        }
        val user = db.userDao().findByEmail(cleanEmail)
            ?: return AuthResult.Error("No account found with that email.")
        if (!user.isActive) {
            return AuthResult.Error("This account has been deactivated by an administrator.")
        }
        val valid = SecurityUtils.verifyPassword(password, user.salt, user.passwordHash)
        return if (valid) {
            AuthResult.Success(user)
        } else {
            AuthResult.Error("Incorrect password. Please try again.")
        }
    }

    suspend fun register(
        name: String,
        email: String,
        password: String,
        targetYear: String = "NEET 2027",
        role: String = UserRoles.STUDENT
    ): AuthResult {
        val cleanName = name.trim()
        val cleanEmail = email.trim().lowercase()
        if (cleanName.length < 2) return AuthResult.Error("Please enter your full name.")
        if (!SecurityUtils.isValidEmail(cleanEmail)) return AuthResult.Error("Please enter a valid email address.")
        if (password.length < 6) return AuthResult.Error("Password must be at least 6 characters.")
        if (db.userDao().findByEmail(cleanEmail) != null) {
            return AuthResult.Error("An account with this email already exists.")
        }
        val salt = SecurityUtils.generateSalt()
        val entity = UserEntity(
            name = cleanName,
            email = cleanEmail,
            passwordHash = SecurityUtils.hashPassword(password, salt),
            salt = salt,
            role = role,
            targetYear = targetYear.ifBlank { "NEET 2027" }
        )
        val id = db.userDao().insert(entity)
        return AuthResult.Success(entity.copy(id = id))
    }

    fun observeUser(userId: Long): Flow<UserEntity?> = db.userDao().observeById(userId)
    fun observeAllUsers(): Flow<List<UserEntity>> = db.userDao().observeAllUsers()

    suspend fun updateUser(user: UserEntity) = db.userDao().update(user)
    suspend fun deleteUser(user: UserEntity) = db.userDao().delete(user)

    suspend fun resetUserProgress(userId: Long) {
        db.progressDao().clearLessonProgressForUser(userId)
        db.progressDao().clearFlashcardProgressForUser(userId)
    }

    // Chapters
    fun observePublishedChapters(): Flow<List<ChapterEntity>> = db.chapterDao().observePublishedChapters()
    fun observeAllChapters(): Flow<List<ChapterEntity>> = db.chapterDao().observeAllChapters()
    fun observeChapter(chapterId: Long): Flow<ChapterEntity?> = db.chapterDao().observeChapter(chapterId)
    suspend fun saveChapter(chapter: ChapterEntity): Long = db.chapterDao().insert(chapter)
    suspend fun updateChapter(chapter: ChapterEntity) = db.chapterDao().update(chapter)
    suspend fun deleteChapter(chapter: ChapterEntity) = db.chapterDao().delete(chapter)

    // Lectures & PDF Notes
    fun observePublishedLectures(): Flow<List<LectureEntity>> = db.lectureDao().observePublishedLectures()
    fun observeAllLectures(): Flow<List<LectureEntity>> = db.lectureDao().observeAllLectures()
    fun observeLecturesForChapter(chapterId: Long): Flow<List<LectureEntity>> =
        db.lectureDao().observeLecturesForChapter(chapterId)
    fun observePublishedLecturesForChapter(chapterId: Long): Flow<List<LectureEntity>> =
        db.lectureDao().observePublishedLecturesForChapter(chapterId)
    fun observeLecture(lectureId: Long): Flow<LectureEntity?> = db.lectureDao().observeLecture(lectureId)
    suspend fun saveLecture(lecture: LectureEntity): Long = db.lectureDao().insert(lecture)
    suspend fun updateLecture(lecture: LectureEntity) = db.lectureDao().update(lecture)
    suspend fun deleteLecture(lecture: LectureEntity) = db.lectureDao().delete(lecture)

    // Reaction Cards / Cheat Sheets
    fun observePublishedReactions(): Flow<List<ReactionCardEntity>> = db.reactionCardDao().observePublishedCards()
    fun observeAllReactions(): Flow<List<ReactionCardEntity>> = db.reactionCardDao().observeAllCards()
    suspend fun saveReaction(card: ReactionCardEntity): Long = db.reactionCardDao().insert(card)
    suspend fun updateReaction(card: ReactionCardEntity) = db.reactionCardDao().update(card)
    suspend fun deleteReaction(card: ReactionCardEntity) = db.reactionCardDao().delete(card)

    // Announcements
    fun observeAnnouncements(): Flow<List<AnnouncementEntity>> = db.announcementDao().observeAnnouncements()
    suspend fun saveAnnouncement(announcement: AnnouncementEntity): Long = db.announcementDao().insert(announcement)
    suspend fun updateAnnouncement(announcement: AnnouncementEntity) = db.announcementDao().update(announcement)
    suspend fun deleteAnnouncement(announcement: AnnouncementEntity) = db.announcementDao().delete(announcement)

    // Progress, Bookmarks, Flashcard Mastery, Announcement Reads
    fun observeLessonProgress(userId: Long): Flow<List<LessonProgressEntity>> =
        db.progressDao().observeLessonProgress(userId)

    fun observeAllLessonProgress(): Flow<List<LessonProgressEntity>> =
        db.progressDao().observeAllLessonProgress()

    suspend fun toggleLectureCompleted(userId: Long, lectureId: Long) {
        val current = db.progressDao().getLessonProgress(userId, lectureId)
        val newCompleted = !(current?.isCompleted ?: false)
        db.progressDao().upsertLessonProgress(
            LessonProgressEntity(
                userId = userId,
                lectureId = lectureId,
                isCompleted = newCompleted,
                lastPositionSec = current?.lastPositionSec ?: 0,
                completedAt = if (newCompleted) System.currentTimeMillis() else null
            )
        )
    }

    suspend fun saveVideoPosition(userId: Long, lectureId: Long, positionSec: Int) {
        val current = db.progressDao().getLessonProgress(userId, lectureId)
        db.progressDao().upsertLessonProgress(
            LessonProgressEntity(
                userId = userId,
                lectureId = lectureId,
                isCompleted = current?.isCompleted ?: false,
                lastPositionSec = positionSec,
                completedAt = current?.completedAt
            )
        )
    }

    fun observeBookmarks(userId: Long): Flow<List<BookmarkEntity>> = db.progressDao().observeBookmarks(userId)

    suspend fun toggleBookmark(userId: Long, itemType: String, itemId: Long, currentlyBookmarked: Boolean) {
        if (currentlyBookmarked) {
            db.progressDao().deleteBookmark(userId, itemType, itemId)
        } else {
            db.progressDao().insertBookmark(BookmarkEntity(userId, itemType, itemId))
        }
    }

    fun observeFlashcardProgress(userId: Long): Flow<List<FlashcardProgressEntity>> =
        db.progressDao().observeFlashcardProgress(userId)

    fun observeAllFlashcardProgress(): Flow<List<FlashcardProgressEntity>> =
        db.progressDao().observeAllFlashcardProgress()

    suspend fun markFlashcard(userId: Long, cardId: Long, status: String) {
        val current = db.progressDao().getFlashcardProgress(userId, cardId)
        db.progressDao().upsertFlashcardProgress(
            FlashcardProgressEntity(
                userId = userId,
                cardId = cardId,
                status = status,
                reviewCount = (current?.reviewCount ?: 0) + 1,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    fun observeAnnouncementReads(userId: Long): Flow<List<AnnouncementReadEntity>> =
        db.progressDao().observeAnnouncementReads(userId)

    suspend fun markAnnouncementRead(userId: Long, announcementId: Long) {
        db.progressDao().markAnnouncementRead(AnnouncementReadEntity(userId, announcementId))
    }
}
