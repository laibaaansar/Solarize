package no.uio.ifi.in2000.team39.model.databaseEntities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "home_table",
    indices = [Index(value = ["address"], unique = true)]
)
data class Home(

    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val roofAreal: Double,
    val roofAngle: Double,
    val roofDirection: String,
    val priceArea: String
)

// eks opprettng av et nytt home objekt
//val newHome = Home(
//    address = "gaustadalleen 23b, Oslo",
//    latitude = 59.9139,
//    longitude = 10.7522,
//    roofAreal = 35.0,
//    roofAngle = 30.0,
//    roofDirection = "SØ"
//)

