package no.uio.ifi.in2000.team39

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import no.uio.ifi.in2000.team39.data.settingsForDatabase.AppDatabase
import no.uio.ifi.in2000.team39.data.settingsForDatabase.dao.HomeDao
import no.uio.ifi.in2000.team39.data.settingsForDatabase.dao.PVGISDao
import no.uio.ifi.in2000.team39.model.databaseEntities.Home
import no.uio.ifi.in2000.team39.model.databaseEntities.PVGISDataEntity
import no.uio.ifi.in2000.team39.model.databaseEntities.PVGISMonthlyDataEntity

@RunWith(AndroidJUnit4::class)
class PVGISDatabaseTest {

    private lateinit var pvgisDao: PVGISDao
    private lateinit var homeDao: HomeDao
    private lateinit var db: AppDatabase
    private var testHomeId: Long = 0

    @Before
    fun createDbAndInsertHome() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(
            context, AppDatabase::class.java
        ).build()
        pvgisDao = db.pvgisDao()
        homeDao = db.homeDao()

        val testHome = Home(
            address = "Fellesveien 1",
            latitude = 64.0,
            longitude = 14.0,
            roofAreal = 80.0,
            roofAngle = 50.0,
            roofDirection = "Ø",
            priceArea = "Trøndelag"
        )
        testHomeId = homeDao.insertHome(testHome)
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun insertAndGetPVGISData() = runBlocking {
        // Arrange
        val expectedPVGISData = PVGISDataEntity(
            homeId = testHomeId,
            latitude = 64.0,
            longitude = 14.0,
            yearlyProduction = 1700.0
        )

        // Act
        val id = pvgisDao.insertPVGISData(expectedPVGISData)
        val actualPVGISData = pvgisDao.getPVGISData(expectedPVGISData.latitude, expectedPVGISData.longitude)

        // Assert
        assertEquals(expectedPVGISData.copy(id = id.toInt()), actualPVGISData)
    }

    @Test
    fun insertAndGetMonthlyPVGISData() = runBlocking {
        // Arrange
        val yearlyPVGISData = PVGISDataEntity(
            homeId = testHomeId,
            latitude = 64.0,
            longitude = 14.0,
            yearlyProduction = 1800.0
        )
        val parentId = pvgisDao.insertPVGISData(yearlyPVGISData)

        val expectedMonthlyData = listOf(
            PVGISMonthlyDataEntity(
                homeId = testHomeId,
                pvgisDataId = parentId.toInt(),
                parentLatitude = 64.0,
                parentLongitude = 14.0,
                month = 7,
                monthlyProduction = 160.0
            ),
            PVGISMonthlyDataEntity(
                homeId = testHomeId,
                pvgisDataId = parentId.toInt(),
                parentLatitude = 64.0,
                parentLongitude = 14.0,
                month = 8,
                monthlyProduction = 180.0
            )
        )

        // Act
        pvgisDao.insertAllPVGISMonthlyData(expectedMonthlyData)
        val actualMonthlyData = pvgisDao.getMonthlyPVGISDataForCoordinates(64.0, 14.0)

        // Assert
        assertEquals(expectedMonthlyData.size, actualMonthlyData.size)
        assert(actualMonthlyData.containsAll(expectedMonthlyData.map { it.copy(id = actualMonthlyData.find { actual -> actual.month == it.month }!!.id) }))
    }

    @Test
    fun getMonthlyPVGISDataFromHomeId() = runBlocking {
        // Arrange
        val yearlyPVGISData = PVGISDataEntity(
            homeId = testHomeId,
            latitude = 64.0,
            longitude = 14.0,
            yearlyProduction = 1900.0
        )
        val parentId = pvgisDao.insertPVGISData(yearlyPVGISData)

        val expectedMonthlyData = listOf(
            PVGISMonthlyDataEntity(
                homeId = testHomeId,
                pvgisDataId = parentId.toInt(),
                parentLatitude = 64.0,
                parentLongitude = 14.0,
                month = 11,
                monthlyProduction = 190.0
            ),
            PVGISMonthlyDataEntity(
                homeId = testHomeId,
                pvgisDataId = parentId.toInt(),
                parentLatitude = 64.0,
                parentLongitude = 14.0,
                month = 12,
                monthlyProduction = 210.0
            )
        )
        pvgisDao.insertAllPVGISMonthlyData(expectedMonthlyData)

        // Act
        val actualMonthlyData = pvgisDao.getMonthlyPVGISDataFromHomeId(testHomeId.toInt())

        // Assert
        assertEquals(expectedMonthlyData.size, actualMonthlyData.size)
        assert(actualMonthlyData.containsAll(expectedMonthlyData.map { it.copy(id = actualMonthlyData.find { actual -> actual.month == it.month }!!.id) }))
    }

    @Test
    fun deleteHomeCascadesPVGISData() = runBlocking {
        // Arrange
        val pvgisDataToLink = PVGISDataEntity(
            homeId = testHomeId,
            latitude = 64.0,
            longitude = 14.0,
            yearlyProduction = 2000.0
        )
        pvgisDao.insertPVGISData(pvgisDataToLink)

        val monthlyDataToLink = listOf(
            PVGISMonthlyDataEntity(
                homeId = testHomeId,
                pvgisDataId = 1, // Denne ID-en vil autogenereres
                parentLatitude = 64.0,
                parentLongitude = 14.0,
                month = 3,
                monthlyProduction = 200.0
            ),
            PVGISMonthlyDataEntity(
                homeId = testHomeId,
                pvgisDataId = 1, // Samme referanse
                parentLatitude = 64.0,
                parentLongitude = 14.0,
                month = 4,
                monthlyProduction = 220.0
            )
        )
        pvgisDao.insertAllPVGISMonthlyData(monthlyDataToLink)

        // Act
        homeDao.deleteHomeById(testHomeId.toInt())

        // Assert
        val fetchedHome = homeDao.getHome(64.0, 14.0)
        val fetchedPVGISData = pvgisDao.getPVGISData(64.0, 14.0)
        val fetchedMonthlyData = pvgisDao.getMonthlyPVGISDataForCoordinates(64.0, 14.0)

        assertNull(fetchedHome)
        assertNull(fetchedPVGISData)
        assertEquals(0, fetchedMonthlyData.size)
    }
}