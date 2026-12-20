package cz.banger.fit.data

import androidx.room.Database
import androidx.room.RoomDatabase

/** Not opened by the application; only synthetic instrumentation tests create a database. */
@Database(entities = [JournalRow::class], version = 1, exportSchema = true)
abstract class JournalDatabase : RoomDatabase() {
    abstract fun journalDao(): JournalDao
}
