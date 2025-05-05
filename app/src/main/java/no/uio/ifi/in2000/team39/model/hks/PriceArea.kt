package no.uio.ifi.in2000.team39.model.hks

enum class PowerPriceArea(val displayName: String, val counties: List<String>) {
    NO1("Østlandet", listOf("Oslo", "Østfold","Innlandet", "Akershus")),
    NO2("Sørlandet", listOf("Buskerud", "Telemark", "Agder", "Vestfold", "Rogaland")),
    NO3("Midt-Norge", listOf("Trøndelag", "Møre og Romsdal")),
    NO4("Nord-Norge", listOf("Finnmark", "Troms", "Nordland")),
    NO5("Vestlandet", listOf("Vestland"))
}