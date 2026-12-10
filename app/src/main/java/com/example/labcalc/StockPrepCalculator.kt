package com.example.labcalc

import java.math.BigDecimal

internal enum class Reagent(val label: String, val molarMass: BigDecimal?) {
    ZINC_ACETATE_DIHYDRATE("Zinc acetate dihydrate", BigDecimal("219.51")),
    METHYLIMIDAZOLE("2-Methylimidazole (Hmim)", BigDecimal("82.11")),
    CUSTOM("Custom compound", null)
}

internal enum class ConcentrationUnit(
    val label: String,
    private val decimalPlaces: Int,
    val isMassBased: Boolean = false
) {
    MOLAR("M", 0),
    MILLIMOLAR("mM", 3),
    MICROMOLAR("µM", 6),
    NANOMOLAR("nM", 9),
    GRAMS_PER_MILLILITER("g/mL", -3, isMassBased = true),
    MILLIGRAMS_PER_MILLILITER("mg/mL", 0, isMassBased = true),
    MICROGRAMS_PER_MILLILITER("\u00B5g/mL", 3, isMassBased = true);

    // Normalize to mol/L for molar units and g/L for mass-based units.
    fun toBaseConcentration(value: BigDecimal): BigDecimal = value.movePointLeft(decimalPlaces)

    companion object {
        val molarUnits = entries.filterNot { it.isMassBased }
    }

    fun toMolesPerLiter(value: BigDecimal): BigDecimal {
        require(!isMassBased)
        return toBaseConcentration(value)
    }
}

internal enum class VolumeUnit(val label: String, private val decimalPlaces: Int) {
    LITER("L", 0),
    MILLILITER("mL", 3),
    MICROLITER("µL", 6);

    fun toLiters(value: BigDecimal): BigDecimal = value.movePointLeft(decimalPlaces)
}

internal fun calculateStockMassGrams(
    concentration: BigDecimal,
    concentrationUnit: ConcentrationUnit,
    volume: BigDecimal,
    volumeUnit: VolumeUnit,
    molarMass: BigDecimal
): BigDecimal {
    require(concentration.signum() > 0)
    require(volume.signum() > 0)
    require(molarMass.signum() > 0)

    return concentrationUnit.toMolesPerLiter(concentration)
        .multiply(volumeUnit.toLiters(volume))
        .multiply(molarMass)
}
