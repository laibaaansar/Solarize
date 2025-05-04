package no.uio.ifi.in2000.team39.model.databaseEntities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "pvgis_data_table",
    foreignKeys = [
        ForeignKey(
            entity = Home::class,
            parentColumns = ["id"],
            childColumns = ["homeId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["homeId"], unique = true)]
)
data class PVGISDataEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val homeId: Long, // Trenger ikke long, men bare best praksis
    val latitude: Double,
    val longitude: Double,
    val yearlyProduction: Double
)