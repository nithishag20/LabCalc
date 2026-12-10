package com.example.labcalc

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import java.math.BigDecimal
import java.math.MathContext

@Composable
internal fun DilutionScreen(modifier: Modifier = Modifier) {
    var stockConcentration by rememberSaveable { mutableStateOf("") }
    var stockUnit by rememberSaveable { mutableStateOf(ConcentrationUnit.MILLIMOLAR) }
    var targetConcentration by rememberSaveable { mutableStateOf("") }
    var targetUnit by rememberSaveable { mutableStateOf(ConcentrationUnit.MILLIMOLAR) }
    var finalVolume by rememberSaveable { mutableStateOf("") }
    var volumeUnit by rememberSaveable { mutableStateOf(VolumeUnit.MILLILITER) }
    var submitted by rememberSaveable { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    val stockInput = parsePositiveDecimal(stockConcentration)
    val targetInput = parsePositiveDecimal(targetConcentration)
    val volumeInput = parsePositiveDecimal(finalVolume)
    val stockBase = stockInput.value?.let(stockUnit::toBaseConcentration)
    val targetBase = targetInput.value?.let(targetUnit::toBaseConcentration)
    val volume = volumeInput.value
    val targetError = when {
        stockUnit.isMassBased != targetUnit.isMassBased ->
            "Select two molar units or two mass-per-volume units."
        stockBase != null && targetBase != null && targetBase > stockBase ->
            "Target concentration must not exceed stock concentration."
        else -> targetInput.error
    }

    Column(
        modifier = modifier
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Dilution", style = MaterialTheme.typography.headlineMedium)
        StockSolutionInput(
            label = "Stock concentration",
            value = stockConcentration,
            onValueChange = {
                stockConcentration = it
                submitted = false
            },
            error = stockInput.error.takeIf { submitted },
            unit = stockUnit,
            units = ConcentrationUnit.entries,
            unitLabel = { it.label },
            onUnitChange = {
                stockUnit = it
                submitted = false
            }
        )
        StockSolutionInput(
            label = "Target concentration",
            value = targetConcentration,
            onValueChange = {
                targetConcentration = it
                submitted = false
            },
            error = targetError.takeIf { submitted },
            unit = targetUnit,
            units = ConcentrationUnit.entries,
            unitLabel = { it.label },
            onUnitChange = {
                targetUnit = it
                submitted = false
            }
        )
        StockSolutionInput(
            label = "Final volume",
            value = finalVolume,
            onValueChange = {
                finalVolume = it
                submitted = false
            },
            error = volumeInput.error.takeIf { submitted },
            unit = volumeUnit,
            units = VolumeUnit.entries,
            unitLabel = { it.label },
            onUnitChange = {
                volumeUnit = it
                submitted = false
            }
        )
        Button(
            onClick = {
                focusManager.clearFocus()
                submitted = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Calculate")
        }

        if (submitted && stockBase != null && targetBase != null && volume != null &&
            targetError == null
        ) {
            // The concentration ratio is unitless, so both volumes stay in the selected unit.
            val stockVolumeNumerator = targetBase.multiply(volume)
            val stockVolume = stockVolumeNumerator.divide(stockBase, MathContext.DECIMAL128)
            // Subtract before dividing to retain precision for a small diluent volume.
            val diluentVolume = volume.multiply(stockBase).subtract(stockVolumeNumerator)
                .divide(stockBase, MathContext.DECIMAL128)
            CalculatorResultCard {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("Stock volume", style = MaterialTheme.typography.titleMedium)
                    Text(
                        formatDilutionVolume(stockVolume, volumeUnit),
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text("Diluent volume: ${formatDilutionVolume(diluentVolume, volumeUnit)}")
                }
            }
        }
    }
}

@Composable
internal fun <T> StockSolutionInput(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    error: String?,
    unit: T,
    units: List<T>,
    unitLabel: (T) -> String,
    onUnitChange: (T) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StockPrepNumberField(
            label = label,
            value = value,
            onValueChange = onValueChange,
            error = error,
            modifier = Modifier.weight(1f)
        )
        StockPrepSelector(
            label = "Unit",
            selected = unit,
            options = units,
            optionLabel = unitLabel,
            onSelected = onUnitChange,
            modifier = Modifier.width(if (units.any { it is ConcentrationUnit && it.isMassBased }) 136.dp else 96.dp)
        )
    }
}

internal fun formatDilutionVolume(volume: BigDecimal, inputUnit: VolumeUnit): String {
    val milliliters = inputUnit.toLiters(volume).movePointRight(3)
    val useMicroliters = milliliters < BigDecimal.ONE
    val amount = if (useMicroliters) milliliters.movePointRight(3) else milliliters
    val unit = if (useMicroliters) VolumeUnit.MICROLITER else VolumeUnit.MILLILITER
    val rounded = amount.round(MathContext(6)).stripTrailingZeros()
    val displayAmount = if (rounded.signum() == 0 ||
        (rounded >= BigDecimal("0.0001") && rounded < BigDecimal("1000000"))
    ) {
        rounded.toPlainString()
    } else {
        rounded.toString()
    }
    return "$displayAmount ${unit.label}"
}
