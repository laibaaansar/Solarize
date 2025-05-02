package no.uio.ifi.in2000.team39.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.UninstallModules
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
import no.uio.ifi.in2000.team39.AppDatabase
import no.uio.ifi.in2000.team39.dependencyInjection.DatabaseModule
import no.uio.ifi.in2000.team39.model.room.Home
import no.uio.ifi.in2000.team39.model.room.PVGISDataWithMonthlyEntity
import no.uio.ifi.in2000.team39.model.room.PVGISMonthlyDataEntity
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import javax.inject.Inject

@ExperimentalCoroutinesApi
@RunWith(AndroidJUnit4::class)
@HiltAndroidTest
class HomeDaoHiltTest {

    @get:Rule
    var hiltRule = HiltAndroidRule(this)

    @Inject
    lateinit var database: AppDatabase
    private lateinit var homeDao: HomeDao

    @Before
    fun setUp() {
        hiltRule.inject()
        homeDao = database.homeDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun insertAndGetHome() = runBlocking {
        val home = Home(
            address = "Hilt Testadresse 1",
            latitude = 60.1,
            longitude = 10.9,
            roofAreal = 45.0,
            roofAngle = 35.0,
            roofDirection = "NV"
        )
        homeDao.insertHome(home)

        val fetchedHome = homeDao.getHome(60.1, 10.9)
        assertEquals(home, fetchedHome)
    }

    @Test
    fun insertAndGetPVGISData() = runBlocking {
        val pvgisData = PVGISDataWithMonthlyEntity(
            latitude = 60.2,
            longitude = 11.0,
            yearlyProduction = 1100.0
        )
        homeDao.insertPVGISData(pvgisData)

        val fetchedData = homeDao.getPVGISData(60.2, 11.0)
        assertEquals(pvgisData, fetchedData)
    }

    @Test
    fun insertAndGetMonthlyPVGISData() = runBlocking {
        val pvgisYearlyData = PVGISDataWithMonthlyEntity(
            latitude = 60.3,
            longitude = 11.1,
            yearlyProduction = 1300.0
        )
        homeDao.insertPVGISData(pvgisYearlyData)

        val monthlyDataList = listOf(
            PVGISMonthlyDataEntity(parentLatitude = 60.3, parentLongitude = 11.1, month = 3, monthlyProduction = 55.0),
            PVGISMonthlyDataEntity(parentLatitude = 60.3, parentLongitude = 11.1, month = 4, monthlyProduction = 65.0)
        )
        homeDao.insertAllPVGISMonthlyData(monthlyDataList)

        val fetchedMonthlyData = homeDao.getMonthlyPVGISDataForCoordinates(60.3, 11.1)
        assertEquals(monthlyDataList.size, fetchedMonthlyData.size)
        assertEquals(monthlyDataList[0], fetchedMonthlyData[0])
        assertEquals(monthlyDataList[1], fetchedMonthlyData[1])
    }

    @Test
    fun getNonExistingHome() = runBlocking {
        val fetchedHome = homeDao.getHome(2.0, 3.0)
        assertNull(fetchedHome)
    }
}