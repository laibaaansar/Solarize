package no.uio.ifi.in2000.team39.model.hks

enum class PowerPriceArea(
    val displayName: String,
    val counties: List<String>,
    val mvaRate: Double = 1.25
) {
    NO1("Østlandet", listOf("Oslo", "Østfold","Innlandet", "Akershus")),
    NO2("Sørlandet", listOf("Buskerud", "Telemark", "Agder", "Vestfold", "Rogaland")),
    NO3("Midt-Norge", listOf("Trøndelag", "Møre og Romsdal")),
    NO4("Nord-Norge", listOf("Finnmark", "Troms", "Nordland"), mvaRate = 1.00),
    NO5("Vestlandet", listOf("Vestland"))
}