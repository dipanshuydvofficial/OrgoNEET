package com.orgoneet.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserEntity::class,
        ChapterEntity::class,
        LectureEntity::class,
        ReactionCardEntity::class,
        AnnouncementEntity::class,
        LessonProgressEntity::class,
        BookmarkEntity::class,
        FlashcardProgressEntity::class,
        AnnouncementReadEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun chapterDao(): ChapterDao
    abstract fun lectureDao(): LectureDao
    abstract fun reactionCardDao(): ReactionCardDao
    abstract fun announcementDao(): AnnouncementDao
    abstract fun progressDao(): ProgressDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "orgoneet.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
