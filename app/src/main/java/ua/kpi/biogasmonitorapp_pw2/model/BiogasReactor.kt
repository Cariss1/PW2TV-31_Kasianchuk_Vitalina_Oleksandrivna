package ua.kpi.biogasmonitorapp_pw2.model

data class BiogasReactor(
    val id: String,
    val name: String,
    val temperature: Double,      // °C
    val substrateVolume: Double,  // м³
    val methaneShare: Double,     // %
    val operatorEmail: String = "operator@kpi.ua"
) {
    // Розрахунок добового виходу біогазу (м³/добу) та чистого метану
    val dailyBiogasYield: Double
        get() = substrateVolume * 0.42 * (temperature / 37.0)

    val pureMethaneYield: Double
        get() = dailyBiogasYield * (methaneShare / 100.0)

    val fermentationMode: String
        get() = when {
            temperature < 20.0 -> "Психрофільний (низька активність)"
            temperature in 20.0..42.0 -> "Мезофільний (оптимальний)"
            temperature in 42.1..58.0 -> "Термофільний (інтенсивний)"
            else -> "Критичний перегрів"
        }
}

object SampleBiogasData {
    val defaultReactors = listOf(
        BiogasReactor(
            id = "R-101",
            name = "Метантенк №1 (Основний)",
            temperature = 37.5,
            substrateVolume = 120.0,
            methaneShare = 62.0
        ),
        BiogasReactor(
            id = "R-102",
            name = "Метантенк №2 (Термофільний)",
            temperature = 52.0,
            substrateVolume = 85.0,
            methaneShare = 68.5
        ),
        BiogasReactor(
            id = "R-103",
            name = "Пілотний реактор №3",
            temperature = 18.5,
            substrateVolume = 30.0,
            methaneShare = 54.0
        )
    )

    fun findById(id: String): BiogasReactor {
        return defaultReactors.find { it.id == id } ?: defaultReactors.first()
    }
}