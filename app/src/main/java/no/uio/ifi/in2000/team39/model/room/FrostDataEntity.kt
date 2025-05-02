package no.uio.ifi.in2000.team39.model.room

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "frost_data_table",
    indices = [Index(value = ["latitude", "longitude"], unique = true)]
)
data class FrostDataEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val latitude: Double, // Koblet via koordinater
    val longitude: Double,
    val avgTemperature: Double,
    val avgSnowCoverage: Double,
    val avgCloudCoverage: Double,
    val yearlyProduction: Double
)