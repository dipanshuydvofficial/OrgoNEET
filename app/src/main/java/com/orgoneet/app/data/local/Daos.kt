package com.orgoneet.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users ORDER BY createdAt DESC")
    fun observeAllUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE role = 'STUDENT' ORDER BY name ASC")
    fun observeStudents(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun findByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun findById(id: Long): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<UserEntity?>

    @Query("SELECT COUNT(*) FROM users")
    suspend fun countUsers(): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(user: UserEntity): Long

    @Update
    suspend fun update(user: UserEntity)

    @Delete
    suspend fun delete(user: UserEntity)
}

@Dao
interface ChapterDao {
    @Query("SELECT * FROM chapters ORDER BY sortOrder ASC, id ASC")
    fun observeAllChapters(): Flow<List<ChapterEntity>>

    @Query("SELECT * FROM chapters WHERE isPublished = 1 ORDER BY sortOrder ASC, id ASC")
    fun observePublishedChapters(): Flow<List<ChapterEntity>>

    @Query("SELECT * FROM chapters WHERE id = :chapterId LIMIT 1")
    fun observeChapter(chapterId: Long): Flow<ChapterEntity?>

    @Query("SELECT * FROM chapters WHERE id = :chapterId LIMIT 1")
    suspend fun getChapter(chapterId: Long): ChapterEntity?

    @Query("SELECT COUNT(*) FROM chapters")
    suspend fun countChapters(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(chapter: ChapterEntity): Long

    @Update
    suspend fun update(chapter: ChapterEntity)

    @Delete
    suspend fun delete(chapter: ChapterEntity)
}

@Dao
interface LectureDao {
    @Query("SELECT * FROM lectures ORDER BY chapterId ASC, sortOrder ASC, id ASC")
    fun observeAllLectures(): Flow<List<LectureEntity>>

    @Query("SELECT * FROM lectures WHERE isPublished = 1 ORDER BY chapterId ASC, sortOrder ASC, id ASC")
    fun observePublishedLectures(): Flow<List<LectureEntity>>

    @Query("SELECT * FROM lectures WHERE chapterId = :chapterId ORDER BY sortOrder ASC, id ASC")
    fun observeLecturesForChapter(chapterId: Long): Flow<List<LectureEntity>>

    @Query("SELECT * FROM lectures WHERE chapterId = :chapterId AND isPublished = 1 ORDER BY sortOrder ASC, id ASC")
    fun observePublishedLecturesForChapter(chapterId: Long): Flow<List<LectureEntity>>

    @Query("SELECT * FROM lectures WHERE id = :lectureId LIMIT 1")
    fun observeLecture(lectureId: Long): Flow<LectureEntity?>

    @Query("SELECT * FROM lectures WHERE id = :lectureId LIMIT 1")
    suspend fun getLecture(lectureId: Long): LectureEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(lecture: LectureEntity): Long

    @Update
    suspend fun update(lecture: LectureEntity)

    @Delete
    suspend fun delete(lecture: LectureEntity)
}

@Dao
interface ReactionCardDao {
    @Query("SELECT * FROM reaction_cards ORDER BY name ASC")
    fun observeAllCards(): Flow<List<ReactionCardEntity>>

    @Query("SELECT * FROM reaction_cards WHERE isPublished = 1 ORDER BY name ASC")
    fun observePublishedCards(): Flow<List<ReactionCardEntity>>

    @Query("SELECT * FROM reaction_cards WHERE id = :cardId LIMIT 1")
    suspend fun getCard(cardId: Long): ReactionCardEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(card: ReactionCardEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(cards: List<ReactionCardEntity>)

    @Update
    suspend fun update(card: ReactionCardEntity)

    @Delete
    suspend fun delete(card: ReactionCardEntity)
}

@Dao
interface AnnouncementDao {
    @Query("SELECT * FROM announcements ORDER BY isPinned DESC, createdAt DESC")
    fun observeAnnouncements(): Flow<List<AnnouncementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(announcement: AnnouncementEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(announcements: List<AnnouncementEntity>)

    @Update
    suspend fun update(announcement: AnnouncementEntity)

    @Delete
    suspend fun delete(announcement: AnnouncementEntity)
}

@Dao
interface ProgressDao {
    @Query("SELECT * FROM lesson_progress WHERE userId = :userId")
    fun observeLessonProgress(userId: Long): Flow<List<LessonProgressEntity>>

    @Query("SELECT * FROM lesson_progress")
    fun observeAllLessonProgress(): Flow<List<LessonProgressEntity>>

    @Query("SELECT * FROM lesson_progress WHERE userId = :userId AND lectureId = :lectureId LIMIT 1")
    suspend fun getLessonProgress(userId: Long, lectureId: Long): LessonProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLessonProgress(progress: LessonProgressEntity)

    @Query("DELETE FROM lesson_progress WHERE userId = :userId")
    suspend fun clearLessonProgressForUser(userId: Long)

    @Query("SELECT * FROM bookmarks WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeBookmarks(userId: Long): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE userId = :userId AND itemType = :itemType AND itemId = :itemId")
    suspend fun deleteBookmark(userId: Long, itemType: String, itemId: Long)

    @Query("SELECT * FROM flashcard_progress WHERE userId = :userId")
    fun observeFlashcardProgress(userId: Long): Flow<List<FlashcardProgressEntity>>

    @Query("SELECT * FROM flashcard_progress")
    fun observeAllFlashcardProgress(): Flow<List<FlashcardProgressEntity>>

    @Query("SELECT * FROM flashcard_progress WHERE userId = :userId AND cardId = :cardId LIMIT 1")
    suspend fun getFlashcardProgress(userId: Long, cardId: Long): FlashcardProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFlashcardProgress(progress: FlashcardProgressEntity)

    @Query("DELETE FROM flashcard_progress WHERE userId = :userId")
    suspend fun clearFlashcardProgressForUser(userId: Long)

    @Query("SELECT * FROM announcement_reads WHERE userId = :userId")
    fun observeAnnouncementReads(userId: Long): Flow<List<AnnouncementReadEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun markAnnouncementRead(read: AnnouncementReadEntity)
}
