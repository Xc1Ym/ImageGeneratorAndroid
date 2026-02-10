package com.imagegenerator.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * 应用数据库
 */
@Database(
    entities = [TaskEntity::class, SettingsEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun taskDao(): TaskDao
    abstract fun settingsDao(): SettingsDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(
            context: Context,
            scope: CoroutineScope
        ): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "image_generator_database"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(DatabaseCallback(scope))
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch {
                        // 预填充默认设置
                        val settingsDao = database.settingsDao()
                        settingsDao.saveSetting(
                            SettingsEntity.KEY_TASK_INTERVAL,
                            SettingsEntity.DEFAULT_TASK_INTERVAL.toString()
                        )
                        settingsDao.saveSetting(
                            SettingsEntity.KEY_RETRY_DELAY,
                            SettingsEntity.DEFAULT_RETRY_DELAY.toString()
                        )
                        settingsDao.saveSetting(
                            SettingsEntity.KEY_POLL_INTERVAL,
                            SettingsEntity.DEFAULT_POLL_INTERVAL.toString()
                        )
                    }
                }
            }
        }
    }
}
