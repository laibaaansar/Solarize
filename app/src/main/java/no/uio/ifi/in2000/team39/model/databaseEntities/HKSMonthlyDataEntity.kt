package no.uio.ifi.in2000.team39.model.databaseEntities

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index

@Entity(
    tableName = "monthly_power_price_estimate",
    indices = [
        Index(value = ["area", "year", "month"], unique = true)
    ]
)
data class HKSMonthlyDataEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val area: String, // Strømprisområde (NO1, NO2 osv.)
    val year: Int,
    val month: Int,
    val averagePrice: Double // Estimert gjennomsnittspris for måneden
)