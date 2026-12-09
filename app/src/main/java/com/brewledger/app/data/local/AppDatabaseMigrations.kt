package com.brewledger.app.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Explicit non-destructive Room migrations so Play Store updates never wipe user brew history.
 */
object AppDatabaseMigrations {

    val MIGRATION_5_6_STATEMENTS: List<String> = listOf(
        // coffee_beans
        "ALTER TABLE coffee_beans ADD COLUMN syncId TEXT NOT NULL DEFAULT ''",
        "ALTER TABLE coffee_beans ADD COLUMN updatedAtEpochMs INTEGER NOT NULL DEFAULT 0",
        "ALTER TABLE coffee_beans ADD COLUMN syncState TEXT NOT NULL DEFAULT 'LOCAL_ONLY'",
        "ALTER TABLE coffee_beans ADD COLUMN isDeleted INTEGER NOT NULL DEFAULT 0",
        "UPDATE coffee_beans SET syncId = 'local-bean-' || id || '-' || lower(hex(randomblob(8))), updatedAtEpochMs = strftime('%s','now') * 1000 WHERE syncId = ''",
        "CREATE INDEX IF NOT EXISTS index_coffee_beans_syncId ON coffee_beans(syncId)",

        // brew_recipes
        "ALTER TABLE brew_recipes ADD COLUMN syncId TEXT NOT NULL DEFAULT ''",
        "ALTER TABLE brew_recipes ADD COLUMN updatedAtEpochMs INTEGER NOT NULL DEFAULT 0",
        "ALTER TABLE brew_recipes ADD COLUMN syncState TEXT NOT NULL DEFAULT 'LOCAL_ONLY'",
        "ALTER TABLE brew_recipes ADD COLUMN isDeleted INTEGER NOT NULL DEFAULT 0",
        "UPDATE brew_recipes SET syncId = 'local-recipe-' || id || '-' || lower(hex(randomblob(8))), updatedAtEpochMs = strftime('%s','now') * 1000 WHERE syncId = ''",
        "CREATE INDEX IF NOT EXISTS index_brew_recipes_syncId ON brew_recipes(syncId)",

        // brew_logs
        "ALTER TABLE brew_logs ADD COLUMN syncId TEXT NOT NULL DEFAULT ''",
        "ALTER TABLE brew_logs ADD COLUMN updatedAtEpochMs INTEGER NOT NULL DEFAULT 0",
        "ALTER TABLE brew_logs ADD COLUMN syncState TEXT NOT NULL DEFAULT 'LOCAL_ONLY'",
        "ALTER TABLE brew_logs ADD COLUMN isDeleted INTEGER NOT NULL DEFAULT 0",
        "UPDATE brew_logs SET syncId = 'local-log-' || id || '-' || lower(hex(randomblob(8))), updatedAtEpochMs = strftime('%s','now') * 1000 WHERE syncId = ''",
        "CREATE INDEX IF NOT EXISTS index_brew_logs_syncId ON brew_logs(syncId)",

        // grinder_profiles
        "ALTER TABLE grinder_profiles ADD COLUMN syncId TEXT NOT NULL DEFAULT ''",
        "ALTER TABLE grinder_profiles ADD COLUMN updatedAtEpochMs INTEGER NOT NULL DEFAULT 0",
        "ALTER TABLE grinder_profiles ADD COLUMN syncState TEXT NOT NULL DEFAULT 'LOCAL_ONLY'",
        "ALTER TABLE grinder_profiles ADD COLUMN isDeleted INTEGER NOT NULL DEFAULT 0",
        "UPDATE grinder_profiles SET syncId = 'local-grinder-' || id || '-' || lower(hex(randomblob(8))), updatedAtEpochMs = strftime('%s','now') * 1000 WHERE syncId = ''",
        "CREATE INDEX IF NOT EXISTS index_grinder_profiles_syncId ON grinder_profiles(syncId)"
    )

    val MIGRATION_5_6 = object : Migration(5, 6) {
        override fun migrate(db: SupportSQLiteDatabase) {
            MIGRATION_5_6_STATEMENTS.forEach { sql ->
                db.execSQL(sql)
            }
        }
    }

    val ALL_MIGRATIONS: Array<Migration> = arrayOf(
        MIGRATION_5_6
    )
}
