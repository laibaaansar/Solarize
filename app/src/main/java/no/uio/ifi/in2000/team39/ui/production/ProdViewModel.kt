package no.uio.ifi.in2000.team39.ui.production

import android.app.Application
import android.util.Log
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team39.ui.production.funfactcards.FunFact
import javax.inject.Inject
import androidx.lifecycle.AndroidViewModel
import androidx.navigation.NavController
import kotlinx.coroutines.flow.asStateFlow
import no.uio.ifi.in2000.team39.data.settingsForDatabase.DatabaseRepository
import no.uio.ifi.in2000.team39.model.databaseEntities.Home
import no.uio.ifi.in2000.team39.ui.production.model.MonthlyData
import no.uio.ifi.in2000.team39.ui.production.model.MonthlyFrostData
import no.uio.ifi.in2000.team39.ui.production.model.MonthlyPvgisData
import no.uio.ifi.in2000.team39.ui.production.model.Season
import no.uio.ifi.in2000.team39.ui.production.model.SeasonalData
import no.uio.ifi.in2000.team39.ui.production.model.getSeasonForMonth

@HiltViewModel
class ProdscreenViewModel @Inject constructor(
    application: Application,
    private val databaseRepository: DatabaseRepository,
) : AndroidViewModel(application) {


    private val _funFacts = MutableStateFlow<List<FunFact>>(emptyList())
    val funFacts: StateFlow<List<FunFact>> = _funFacts

    private val _monthlyProductionData = MutableStateFlow<List<MonthlyData>>(emptyList())
    val monthlyProductionData: StateFlow<List<MonthlyData>> = _monthlyProductionData

    private val _seasonalData = MutableStateFlow<List<SeasonalData>>(emptyList())
    val seasonalData: StateFlow<List<SeasonalData>> = _seasonalData

    private val _selectedDataSource = MutableStateFlow(DataSource.PVGIS) // Default til PVGIS
    val selectedDataSource: StateFlow<DataSource> = _selectedDataSource.asStateFlow()

    private var cachedPvgisSeasonalData: List<SeasonalData> = emptyList()
    private var cachedFrostSeasonalData: List<SeasonalData> = emptyList()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    val sendsBack = MutableStateFlow(false)


    private val _selectedGraphType = MutableStateFlow(GraphType.COLUMN)
    val selectedGraphType: StateFlow<GraphType> = _selectedGraphType.asStateFlow()

    fun setSelectedGraphType(type: GraphType) {
        _selectedGraphType.value = type
    }

    fun onGraphPreviewClicked(graphType: GraphType, navController: NavController) {
        setSelectedGraphType(graphType)
        navController.navigate("savingGraphDetails")
    }

    fun toggleSendBack(value: Boolean) {
        sendsBack.value = value
    }
    fun setSelectedDataSource(dataSource: DataSource) {
        _selectedDataSource.value = dataSource
        _seasonalData.value = when (dataSource) {
            DataSource.PVGIS -> cachedPvgisSeasonalData
            DataSource.FROST -> cachedFrostSeasonalData
        }
        _monthlyProductionData.value = when (dataSource) {
            DataSource.PVGIS -> cachedPvgisSeasonalData.flatMap { it.monthlyData }
            DataSource.FROST -> cachedFrostSeasonalData.flatMap { it.monthlyData }
        }
    }

    fun loadDataForHome(home: Home) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val pvgisMonthlyDataEntities = databaseRepository.getAllMonthlyPVGISDataFromHomeID(home.id)
                val frostMonthlyDataEntities = databaseRepository.getAllMonthlyFrostDataFromHomeID(home.id)
                val hksMonthlyDataEntities = databaseRepository.getAllMonthlyHKSData(home.priceArea, 2023)
                val frostYealyEntity = databaseRepository.getFrostData(home.id)

                val pvgisData = pvgisMonthlyDataEntities.map { pvgisData ->
                    val avgPriceEntity = hksMonthlyDataEntities.find { it.month == pvgisData.month }
                    MonthlyPvgisData(
                        month = pvgisData.month,
                        energyProduced = pvgisData.monthlyProduction,
                        costEquivalent = (pvgisData.monthlyProduction * (avgPriceEntity?.averagePrice ?: 0.0))
                    )
                }

                val frostData = frostMonthlyDataEntities.map { frostData ->
                    val avgPriceEntity = hksMonthlyDataEntities.find { it.month == frostData.month}
                    MonthlyFrostData(
                        month = frostData.month,
                        energyProduced = frostData.monthlyProduction,
                        costEquivalent = (frostData.monthlyProduction * (avgPriceEntity?.averagePrice ?: 0.0)),
                        avgTemperature = frostYealyEntity?.avgTemperature,
                        avgSnowCoverage = frostYealyEntity?.avgSnowCoverage,
                        avgCloudCoverage = frostYealyEntity?.avgCloudCoverage

                    )
                }

                _monthlyProductionData.value = when (_selectedDataSource.value) {
                    DataSource.PVGIS -> pvgisData
                    DataSource.FROST -> frostData
                }

                calculateSeasonalProduction(pvgisData) { cachedPvgisSeasonalData = it }
                calculateSeasonalProduction(frostData) { cachedFrostSeasonalData = it }


                _seasonalData.value = when (_selectedDataSource.value) {
                    DataSource.PVGIS -> cachedPvgisSeasonalData
                    DataSource.FROST -> cachedFrostSeasonalData
                }

            } catch (e: Exception) {
                Log.e("ProdscreenViewModel", "Feil ved henting av data fra database: ${e.message}")
                _monthlyProductionData.value = emptyList()
                cachedFrostSeasonalData = emptyList()
                cachedPvgisSeasonalData = emptyList()
                _seasonalData.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun calculateSeasonalProduction(
        monthlyData: List<MonthlyData>,
        onSeasonalDataCalculated: (List<SeasonalData>) -> Unit
    ) {
        val groupedData = monthlyData.groupBy { getSeasonForMonth(it.month) }
        val totalYearlyProduction = monthlyData.sumOf { it.energyProduced }
        val totalYearlySavings = monthlyData.sumOf { it.costEquivalent ?: 0.0 }

       val calculatedSeasonalData = groupedData.map { (season, monthlyList) ->
            val seasonTotalEnergy = monthlyList.sumOf { it.energyProduced }
            val seasonTotalSavings = monthlyList.sumOf { it.costEquivalent ?: 0.0 }
            val percentageProduction = if (totalYearlyProduction > 0) (seasonTotalEnergy / totalYearlyProduction) * 100 else 0.0
            val percentageSavings = if (totalYearlySavings > 0) (seasonTotalSavings / totalYearlySavings) * 100 else 0.0

            SeasonalData(
                season = season,
                totalProduction = seasonTotalEnergy,
                totalSavings = seasonTotalSavings,
                monthlyData = monthlyList,
                percentageOfYearlyProduction = percentageProduction,
                percentageOfYearlySavings = percentageSavings
            )
        }.sortedBy {
            when (it.season) {
                Season.WINTER -> 0
                Season.SPRING -> 1
                Season.SUMMER -> 2
                Season.AUTUMN -> 3
            }
        }
        onSeasonalDataCalculated(calculatedSeasonalData)
    }

    fun resetData() {
        _monthlyProductionData.value = emptyList()
        cachedFrostSeasonalData = emptyList()
        cachedPvgisSeasonalData = emptyList()
        _seasonalData.value = emptyList()
    }

    init {
        loadFunFactFromAssets()
    }

    private fun loadFunFactFromAssets(): List<FunFact> {
        val context = getApplication<Application>().applicationContext
        val json = context.assets.open("funfacts.json")
            .bufferedReader()
            .use { it.readText() }
        val gson = Gson()
        val type = object : TypeToken<List<FunFact>>() {}.type
        val funFactsList = gson.fromJson<List<FunFact>>(json, type)
        _funFacts.value = funFactsList
        return funFactsList
    }
}
enum class GraphType {
    COLUMN,
    LINE
}

enum class DataSource {
    PVGIS,
    FROST
}