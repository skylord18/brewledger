package com.brewledger.app.di

import android.content.Context
import androidx.room.Room
import com.brewledger.app.data.local.AppDatabaseMigrations
import com.brewledger.app.data.local.BrewLedgerDatabase
import com.brewledger.app.data.local.dao.BrewLogDao
import com.brewledger.app.data.local.dao.BrewRecipeDao
import com.brewledger.app.data.local.dao.BrewTrackDao
import com.brewledger.app.data.local.dao.CoffeeBeanDao
import com.brewledger.app.data.local.dao.GrinderProfileDao
import com.brewledger.app.data.sync.CloudSyncPort
import com.brewledger.app.data.sync.OfflineNoOpCloudSyncPort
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
    fun provideDatabase(@ApplicationContext context: Context): BrewLedgerDatabase {
        return Room.databaseBuilder(
            context,
            BrewLedgerDatabase::class.java,
            "brewledger.db"
        )
            .addMigrations(*AppDatabaseMigrations.ALL_MIGRATIONS)
            .build()
    }

    @Provides
    @Singleton
    fun provideCloudSyncPort(offlinePort: OfflineNoOpCloudSyncPort): CloudSyncPort = offlinePort

    @Provides
    fun provideCoffeeBeanDao(db: BrewLedgerDatabase): CoffeeBeanDao = db.coffeeBeanDao()

    @Provides
    fun provideBrewRecipeDao(db: BrewLedgerDatabase): BrewRecipeDao = db.brewRecipeDao()

    @Provides
    fun provideBrewLogDao(db: BrewLedgerDatabase): BrewLogDao = db.brewLogDao()

    @Provides
    fun provideBrewTrackDao(db: BrewLedgerDatabase): BrewTrackDao = db.brewTrackDao()

    @Provides
    fun provideGrinderProfileDao(db: BrewLedgerDatabase): GrinderProfileDao = db.grinderProfileDao()
}
