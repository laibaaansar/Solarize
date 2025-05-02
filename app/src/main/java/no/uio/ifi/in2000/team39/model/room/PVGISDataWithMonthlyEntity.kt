package no.uio.ifi.in2000.team39.model.room

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "pvgis_data_table",
    // Gjør lat/lon unikt for å unngå duplikater for samme sted
    indices = [Index(value = ["latitude", "longitude"], unique = true)],
    primaryKeys = ["latitude", "longitude"]
)
data class PVGISDataWithMonthlyEntity(
    val latitude: Double,
    val longitude: Double,
    val yearlyProduction: Double
)