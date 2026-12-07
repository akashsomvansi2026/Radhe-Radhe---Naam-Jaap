package com.skysoftsolutions.localaiapp.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.skysoftsolutions.localaiapp.core.database.dao.ChantDao
import com.skysoftsolutions.localaiapp.core.database.dao.FavoriteDao
import com.skysoftsolutions.localaiapp.core.database.dao.ReminderDao
import com.skysoftsolutions.localaiapp.core.database.dao.SankalpDao
import com.skysoftsolutions.localaiapp.core.database.entity.ActiveJaapStateEntity
import com.skysoftsolutions.localaiapp.core.database.entity.ChantSessionEntity
import com.skysoftsolutions.localaiapp.core.database.entity.DailyChantSummaryEntity
import com.skysoftsolutions.localaiapp.core.database.entity.FavoriteEntity
import com.skysoftsolutions.localaiapp.core.database.entity.ReminderEntity
import com.skysoftsolutions.localaiapp.core.database.entity.SankalpEntity

@Database(
    entities = [
        ChantSessionEntity::class,
        DailyChantSummaryEntity::class,
        SankalpEntity::class,
        ReminderEntity::class,
        FavoriteEntity::class,
        ActiveJaapStateEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class RadheRadheDatabase : RoomDatabase() {
    abstract fun chantDao(): ChantDao
    abstract fun sankalpDao(): SankalpDao
    abstract fun reminderDao(): ReminderDao
    abstract fun favoriteDao(): FavoriteDao

    companion object {
        const val DATABASE_NAME = "radhe_radhe_jaap.db"
    }
}
