package cz.banger.fit.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface JournalDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(row: JournalRow): Long

    @Query(
        "SELECT * FROM activity_journal WHERE day_epoch BETWEEN :from AND :through " +
            "ORDER BY day_epoch DESC, entry_id ASC",
    )
    suspend fun listBetween(from: Long, through: Long): List<JournalRow>

    @Query("DELETE FROM activity_journal WHERE entry_id = :id")
    suspend fun delete(id: String): Int
}
