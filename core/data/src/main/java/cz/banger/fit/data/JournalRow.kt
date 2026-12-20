package cz.banger.fit.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "activity_journal",
    indices = [
        Index(
            value = ["day_epoch", "entry_id"],
            name = "activity_journal_day_id",
            orders = [Index.Order.DESC, Index.Order.ASC],
        ),
    ],
)
data class JournalRow(
    @PrimaryKey @ColumnInfo(name = "entry_id") val id: String,
    @ColumnInfo(name = "kind") val kind: String,
    @ColumnInfo(name = "day_epoch") val dayEpoch: Long,
)
