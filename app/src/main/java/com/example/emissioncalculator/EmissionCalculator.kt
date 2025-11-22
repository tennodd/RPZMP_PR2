package com.example.emissioncalculator

object EmissionCalculator {

    // data model
    data class Fuel(
        val name: String,
        val lowerHeatingValue: Double, // Qri
        val ash: Double // Ar
    )

    // preset fuel
    val donetskGasCoal = Fuel(
        name = "Donetsk gas coal brand GR",
        lowerHeatingValue = 20.47,
        ash = 25.20
    )

    val highSulfurFuelOil = Fuel(
        name = "High sulfur fuel oil brand 40",
        lowerHeatingValue = 39.48,
        ash = 0.15
    )

    val naturalGas = Fuel(
        name = "Natural gas pipeline",
        lowerHeatingValue = 33.08,
        ash = 0.0
    )

    // calc logic

    data class EmissionResult(
        val emissionIndex: Double, // k_tv
        val totalEmission: Double  // E_j
    )

    fun calculateEmission(
        fuelAmount: Double,
        fuel: Fuel,
        flyAshShare: Double, // avin (0.8 for coal, 1.0 for oil)
        flyAshCombustible: Double, // Gvin (1.5 for coal, 0 for oil)
        captureEfficiency: Double // nzu (0.985)
    ): EmissionResult {

        // k_tv = (10^6 / Qri) * avin * (Ar / (100 - Gvin)) * (1 - nzu)
        val kTv = (1000000.0 / fuel.lowerHeatingValue) *
                flyAshShare *
                (fuel.ash / (100.0 - flyAshCombustible)) *
                (1.0 - captureEfficiency)

        // Ej = 10^-6 * k_tv * Qri * B
        val totalEmission = 0.000001 * kTv * fuel.lowerHeatingValue * fuelAmount

        return EmissionResult(kTv, totalEmission)
    }
}