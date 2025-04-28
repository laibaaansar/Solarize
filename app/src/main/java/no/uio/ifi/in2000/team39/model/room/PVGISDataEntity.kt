package no.uio.ifi.in2000.team39.model.room

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pvgis_data_table")
data class PVGISDataEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val latitude: Double, // Koblet via koordinater
    val longitude: Double,
    val yearlyProduction: Double
)