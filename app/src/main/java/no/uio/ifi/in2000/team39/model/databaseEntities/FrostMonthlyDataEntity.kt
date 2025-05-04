package no.uio.ifi.in2000.team39.model.databaseEntities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "frost_monthly_data_table",
    foreignKeys = [
        ForeignKey(
            entity = FrostDataEntity::class,
            parentColumns = ["id"],
            childColumns = ["frostDataId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Home::class,
            parentColumns = ["id"],
            childColumns = ["homeId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["frostDataId"]),
        Index(value = ["homeId"]),
        Index(value = ["frostDataId", "month"], unique = true)
    ]
)
data class FrostMonthlyDataEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val homeId: Long,
    val frostDataId: Int,
    val parentLatitude: Double,
    val parentLongitude: Double,
    val month: Int,
    val monthlyProduction: Double
)