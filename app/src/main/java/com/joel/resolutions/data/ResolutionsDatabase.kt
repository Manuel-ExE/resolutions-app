package com.joel.resolutions.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [Resolution::class, CheckIn::class, LifeAreaRating::class, ReviewNote::class, TodoItem::class], version = 8, exportSchema = false)
abstract class ResolutionsDatabase : RoomDatabase() {
    abstract fun resolutionDao(): ResolutionDao
    abstract fun lifeReviewDao(): LifeReviewDao
    abstract fun todoDao(): TodoDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "ALTER TABLE resolutions ADD COLUMN deadlineType TEXT NOT NULL DEFAULT 'BEFORE_DEADLINE'"
                )
                database.execSQL("ALTER TABLE resolutions ADD COLUMN birthdayMonth INTEGER")
                database.execSQL("ALTER TABLE resolutions ADD COLUMN birthdayDay INTEGER")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE resolutions ADD COLUMN reminderEnabled INTEGER NOT NULL DEFAULT 0")
                database.execSQL("ALTER TABLE resolutions ADD COLUMN reminderHour INTEGER NOT NULL DEFAULT 9")
                database.execSQL("ALTER TABLE resolutions ADD COLUMN reminderMinute INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE resolutions ADD COLUMN deviceCalendarEventId INTEGER")
                database.execSQL("ALTER TABLE resolutions ADD COLUMN deviceCalendarId INTEGER")
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE resolutions ADD COLUMN archived INTEGER NOT NULL DEFAULT 0")
                database.execSQL("ALTER TABLE resolutions ADD COLUMN completedAt INTEGER")
                database.execSQL("ALTER TABLE resolutions ADD COLUMN pinned INTEGER NOT NULL DEFAULT 0")
                database.execSQL("ALTER TABLE resolutions ADD COLUMN priority INTEGER NOT NULL DEFAULT 2")
                database.execSQL("ALTER TABLE check_ins ADD COLUMN note TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE resolutions ADD COLUMN repeatType TEXT NOT NULL DEFAULT 'NONE'")
                database.execSQL("ALTER TABLE resolutions ADD COLUMN repeatInterval INTEGER NOT NULL DEFAULT 1")
                database.execSQL("ALTER TABLE resolutions ADD COLUMN repeatDays TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "CREATE TABLE IF NOT EXISTS life_area_ratings (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "areaKey TEXT NOT NULL, " +
                        "score INTEGER NOT NULL, " +
                        "ratedAt TEXT NOT NULL)"
                )
                database.execSQL(
                    "CREATE TABLE IF NOT EXISTS review_notes (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "kind TEXT NOT NULL, " +
                        "text TEXT NOT NULL, " +
                        "done INTEGER NOT NULL, " +
                        "createdAt TEXT NOT NULL)"
                )
            }
        }

        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "CREATE TABLE IF NOT EXISTS todo_items (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "text TEXT NOT NULL, " +
                        "done INTEGER NOT NULL, " +
                        "createdAt TEXT NOT NULL, " +
                        "doneAt TEXT)"
                )
            }
        }

        @Volatile private var INSTANCE: ResolutionsDatabase? = null

        fun get(context: Context): ResolutionsDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext,
                ResolutionsDatabase::class.java,
                "resolutions.db"
            ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8).build().also { INSTANCE = it }
        }
    }
}
