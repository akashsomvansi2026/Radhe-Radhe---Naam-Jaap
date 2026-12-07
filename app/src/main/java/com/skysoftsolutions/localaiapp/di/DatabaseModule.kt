package com.skysoftsolutions.localaiapp.di

import android.content.Context
import androidx.room.Room
import com.skysoftsolutions.localaiapp.core.database.RadheRadheDatabase
import com.skysoftsolutions.localaiapp.core.database.dao.ChantDao
import com.skysoftsolutions.localaiapp.core.database.dao.FavoriteDao
import com.skysoftsolutions.localaiapp.core.database.dao.ReminderDao
import com.skysoftsolutions.localaiapp.core.database.dao.SankalpDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): RadheRadheDatabase {
        return Room.databaseBuilder(
            context,
            RadheRadheDatabase::class.java,
            RadheRadheDatabase.DATABASE_NAME
        ).build()
    }

    @Provides
    fun provideChantDao(db: RadheRadheDatabase): ChantDao = db.chantDao()

    @Provides
    fun provideSankalpDao(db: RadheRadheDatabase): SankalpDao = db.sankalpDao()

    @Provides
    fun provideReminderDao(db: RadheRadheDatabase): ReminderDao = db.reminderDao()

    @Provides
    fun provideFavoriteDao(db: RadheRadheDatabase): FavoriteDao = db.favoriteDao()
}
