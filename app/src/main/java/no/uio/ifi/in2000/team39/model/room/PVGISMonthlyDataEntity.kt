package no.uio.ifi.in2000.team39.model.room

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "pvgis_monthly_data_table",
    foreignKeys = [ForeignKey(
        entity = PVGISDataWithMonthlyEntity::class,
        parentColumns = ["latitude", "longitude"], // Bruker lat/lon som nøkkel her
        childColumns = ["parentLatitude", "parentLongitude"],
        onDelete = ForeignKey.CASCADE // Slett månedlige data hvis hoveddata slettes
    )],
    indices = [
        Index(value = ["parentLatitude", "parentLongitude"]),
        Index(value = ["parentLatitude", "parentLongitude", "month"], unique = true)
    ]
)
data class PVGISMonthlyDataEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val parentLatitude: Double,
    val parentLongitude: Double,
    val month: Int,
    val monthlyProduction: Double
)