package no.uio.ifi.in2000.team39.model.room
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "home_table")
data class Home(
    val address: String,
    @PrimaryKey val latitude: Double, // Primærnøkkel kombinert med longituden (kan også vurdere Composite Key)
    val longitude: Double,
    val roofAreal: Double,
    val roofAngle: Double,
    val roofDirection: String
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

