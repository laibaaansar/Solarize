package no.uio.ifi.in2000.team39

import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import no.uio.ifi.in2000.team39.data.pvgis.PVGISDataSource
import no.uio.ifi.in2000.team39.data.pvgis.PVGISRepository
import no.uio.ifi.in2000.team39.model.pvgis.*
import org.junit.Assert.assertEquals
import org.junit.Test

class PVGISRepositoryTest {

    private val mockDataSource: PVGISDataSource = mockk()
    private val repository = PVGISRepository(mockDataSource)
    private val testParams = SolarParams(lat = 60.0, lon = 10.0, startyear = 2023, endyear = 2024)

    @Test
    fun getSolarData_shouldReturnCorrectPVGISResponse() = runBlocking {
        // Arrange
        val expectedResponse = PVGISResponse(
            Outputs(
                TotalsWrapper(FixedData(1000.0, 3.0, 100.0, 5.0, 150.0, 1800.0, 2.0, 25.0, 30.0, "test", 15.0, 2000.0)),
                MonthlyWrapper(listOf(MonthlyData(1, 0.1, 3.0, 0.2, 5.0, 0.5)))
            )
        )
        coEvery { mockDataSource.fetchSolarData(testParams) } returns expectedResponse

        // Act
        val actualResponse = repository.getSolarData(testParams)

        // Assert
        assertEquals(expectedResponse, actualResponse)
    }

    @Test
    fun getMonthlyRadiationData_shouldProcessDRCalcHourlyData() = runBlocking {
        // Arrange
        val mockRadiationResponse = RadiationResponse(
            RadiationOutputs(
                listOf(
                    DRCalcHourly("20230101T00:00+01:00", 100.0),
                    DRCalcHourly("20230215T12:00+01:00", 300.0),
                    DRCalcHourly("20230310T18:00+01:00", 250.0),
                    DRCalcHourly("20240110T05:00+01:00", 150.0),
                    DRCalcHourly("20240210T05:00+01:00", 150.0),
                    DRCalcHourly("20240320T18:00+01:00", 250.0)
                )
            )
        )
        coEvery { mockDataSource.fetchMonthlyRadiationData(testParams) } returns mockRadiationResponse
        val expectedRadiation = listOf(
            (100.0 + 150.0) / 2.0 / 1000.0, // Januar
            (300.0 + 150.0) / 2.0 / 1000.0, // Februar
            (250.0 + 250.0) / 2.0 / 1000.0, // Mars
            0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0
        )

        // Act
        val monthlyRadiation = repository.getMonthlyRadiationData(testParams)

        // Assert
        assertEquals(expectedRadiation, monthlyRadiation)
    }

    @Test
    fun getMonthlyRadiationData_withEmptyDRCalcHourlyList_shouldReturnListOfZeroes() = runBlocking {
        // Arrange
        coEvery { mockDataSource.fetchMonthlyRadiationData(testParams) } returns
                RadiationResponse(RadiationOutputs(emptyList()))
        val expectedRadiation = List(12) { 0.0 }

        // Act
        val monthlyRadiation = repository.getMonthlyRadiationData(testParams)

        // Assert
        assertEquals(expectedRadiation, monthlyRadiation)
    }

}