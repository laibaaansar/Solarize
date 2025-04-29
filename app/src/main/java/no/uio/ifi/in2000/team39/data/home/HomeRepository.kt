package no.uio.ifi.in2000.team39.data.home
import no.uio.ifi.in2000.team39.model.room.Home
import no.uio.ifi.in2000.team39.model.room.FrostDataEntity
import no.uio.ifi.in2000.team39.model.room.PVGISDataEntity
import no.uio.ifi.in2000.team39.data.HomeDao
import no.uio.ifi.in2000.team39.data.frost.FrostRepository
import no.uio.ifi.in2000.team39.data.pvgis.PVGISRepository
import javax.inject.Inject

// HomeRepository for lokaldata.
// Håndterer alle spørringer mot databasen på en ryddig måte

//En mellomting mellom ViewModel og DAO – gjør det lettere å bruke Room i ViewModels.

// I stedet for at ViewModelene kaller API-ene direkte hver gang,
// kan de først spørre HomeRepository om vi allerede har lagret data for den adressen!

class HomeRepository @Inject constructor(
    private val dao: HomeDao,
    private val frostRepository: FrostRepository,
    private val pvgisRepository: PVGISRepository
) {

    // Lagrer en ny bolig
    suspend fun saveHome(home: Home) {
        dao.insertHome(home)
    }

    // Lagrer frost-data knyttet til en bolig
    suspend fun saveFrostData(frostData: FrostDataEntity) {
        dao.insertFrostData(frostData)
    }

    // Lagrer PVGIS-produksjon knyttet til en bolig
    suspend fun savePVGISData(pvgisData: PVGISDataEntity) {
        dao.insertPVGISData(pvgisData)
    }

    // Henter alle boliger
    suspend fun getAllHomes(): List<Home> {
        return dao.getAllHomes()
    }

    // Henter spesifikk bolig basert på koordinater
    suspend fun getHome(lat: Double, lon: Double): Home? {
        return dao.getHome(lat, lon)
    }

    // Henter frostdata for en bolig
    suspend fun getFrostData(lat: Double, lon: Double): FrostDataEntity? {
        return dao.getFrostData(lat, lon)
    }

    // Henter PVGIS-data for en bolig
    suspend fun getPVGISData(lat: Double, lon: Double): PVGISDataEntity? {
        return dao.getPVGISData(lat, lon)
    }
}
