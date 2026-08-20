package ru.konovaloooov.fra.data.local.database

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "ALTER TABLE diary_entries " +
                "ADD COLUMN consumedAt INTEGER NOT NULL DEFAULT 0",
        )
        db.execSQL(
            "UPDATE diary_entries SET consumedAt = ? WHERE consumedAt = 0",
            arrayOf(System.currentTimeMillis()),
        )
    }
}
