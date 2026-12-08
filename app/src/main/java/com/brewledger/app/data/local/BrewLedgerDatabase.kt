package com.brewledger.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.brewledger.app.data.local.dao.BrewLogDao
import com.brewledger.app.data.local.dao.BrewRecipeDao
import com.brewledger.app.data.local.dao.BrewTrackDao
import com.brewledger.app.data.local.dao.CoffeeBeanDao
import com.brewledger.app.data.local.dao.GrinderProfileDao
import com.brewledger.app.data.local.entity.BrewLog
import com.brewledger.app.data.local.entity.BrewRecipe
import com.brewledger.app.data.local.entity.BrewTrack
import com.brewledger.app.data.local.entity.CoffeeBean
import com.brewledger.app.data.local.entity.GrinderProfile

@Database(
    entities = [CoffeeBean::class, BrewRecipe::class, BrewLog::class, BrewTrack::class, GrinderProfile::class],
    version = 5,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class BrewLedgerDatabase : RoomDatabase() {
    abstract fun coffeeBeanDao(): CoffeeBeanDao
    abstract fun brewRecipeDao(): BrewRecipeDao
    abstract fun brewLogDao(): BrewLogDao
    abstract fun brewTrackDao(): BrewTrackDao
    abstract fun grinderProfileDao(): GrinderProfileDao
}
