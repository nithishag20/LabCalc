package com.example.labcalc

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import java.math.BigDecimal
import java.math.MathContext

@Composable
internal fun Zif8MixScreen(modifier: Modifier = Modifier) {
    var finalVolume by rememberSaveable { mutableStateOf("") }
    var volumeUnit by rememberSaveable { mutableStateOf(VolumeUnit.MILLILITER) }
    val zinc = rememberMixConcentrations()
    val ligand = rememberMixConcentrations()
    var includePayload by rememberSaveable { mutableStateOf(true) }
    val payload = rememberMixConcentrations()
    var submitted by rememberSaveable { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val finalVolumeInput = parsePositiveDecimal(finalVolume)

    Column(
        modifier = modifier
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("ZIF Maker", style = MaterialTheme.typography.headlineMedium)
        StockSolutionInput(
            label = "Final reaction volume",
            value = finalVolume,
            onValueChange = { finalVolume = it },
            error = finalVolumeInput.error.takeIf { submitted },
            unit = volumeUnit,
            units = VolumeUnit.entries,
            unitLabel = { it.label },
            onUnitChange = { volumeUnit = it }
        )

        MixConcentrationFields("Zinc acetate", zinc, submitted)
        MixConcentrationFields("2-Methylimidazole (Hmim)", ligand, submitted)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Use payload?", style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                for (option in listOf(true, false)) {
                    Row(
                        modifier = Modifier
                            .selectable(
                                selected = includePayload == option,
                                onClick = { includePayload = option },
                                role = Role.RadioButton
                            )
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = includePayload == option, onClick = null)
                        Text(if (option) "Yes" else "No")
                    }
                }
            }
            if (includePayload) {
                MixConcentrationFields(null, payload, submitted, units = ConcentrationUnit.entries)
            }
        }

        Button(
            onClick = {
                focusManager.clearFocus()
                submitted = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Calculate")
        }

        val reactionVolume = finalVolumeInput.value
        val zincStock = zinc.stockBase
        val ligandStock = ligand.stockBase
        val payloadStock = if (includePayload) payload.stockBase else BigDecimal.ONE
        val zincTarget = zinc.targetBase
        val ligandTarget = ligand.targetBase
        val payloadTarget = if (includePayload) payload.targetBase else BigDecimal.ZERO
        if (submitted && reactionVolume != null &&
            zincStock != null && ligandStock != null && payloadStock != null &&
            zincTarget != null && ligandTarget != null && payloadTarget != null &&
            zinc.targetError == null && ligand.targetError == null &&
            (!includePayload || payload.targetError == null)
        ) {
            // Use a common denominator to check the remaining volume before rounding.
            val denominator = zincStock * ligandStock * payloadStock
            val zincShare = zincTarget * ligandStock * payloadStock
            val ligandShare = ligandTarget * zincStock * payloadStock
            val payloadShare = payloadTarget * zincStock * ligandStock
            val bufferShare = denominator - zincShare - ligandShare - payloadShare

            if (bufferShare.signum() < 0) {
                Text(
                    "The required stock volumes exceed the final reaction volume. " +
                        "Use more concentrated stocks or lower the desired concentrations.",
                    color = MaterialTheme.colorScheme.error
                )
            } else {
                CalculatorResultCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        fun formatVolume(share: BigDecimal): String {
                            val volume = (reactionVolume * share).divide(denominator, MathContext.DECIMAL128)
                            return formatDilutionVolume(volume, volumeUnit)
                        }

                        Text("Volumes to add", style = MaterialTheme.typography.titleMedium)
<<<<<<< HEAD
                        CalculatorResultValue("Zinc acetate stock", formatVolume(zincShare))
                        CalculatorResultValue("2-Methylimidazole stock", formatVolume(ligandShare))
                        CalculatorResultValue("Payload stock", formatVolume(payloadShare))
                        CalculatorResultValue("Buffer", formatVolume(bufferShare))
=======
                        Text("Zinc acetate stock: ${formatVolume(zincShare)}")
                        Text("2-Methylimidazole stock: ${formatVolume(ligandShare)}")
                        if (includePayload) {
                            Text("Payload stock: ${formatVolume(payloadShare)}")
                        }
                        Text("Buffer: ${formatVolume(bufferShare)}")
>>>>>>> 7d2bec02202aa6fa07f8a0be9b7fdc1a75d6d919
                    }
                }
            }
        }
    }
}

private class MixConcentrations(
    stockText: MutableState<String>,
    stockUnitState: MutableState<ConcentrationUnit>,
    targetText: MutableState<String>,
    targetUnitState: MutableState<ConcentrationUnit>
) {
    var stock by stockText
    var stockUnit by stockUnitState
    var target by targetText
    var targetUnit by targetUnitState

    private val stockInput = parsePositiveDecimal(stock)
    private val targetInput = parsePositiveDecimal(target)
    val stockBase = stockInput.value?.let(stockUnit::toBaseConcentration)
    val targetBase = targetInput.value?.let(targetUnit::toBaseConcentration)
    val stockError = stockInput.error
    val targetError = when {
        stockUnit.isMassBased != targetUnit.isMassBased ->
            "Select two molar units or two mass-per-volume units."
        stockBase != null && targetBase != null && targetBase > stockBase ->
            "Desired concentration must not exceed stock concentration."
        else -> targetInput.error
    }
}

@Composable
private fun rememberMixConcentrations(): MixConcentrations = MixConcentrations(
    stockText = rememberSaveable { mutableStateOf("") },
    stockUnitState = rememberSaveable { mutableStateOf(ConcentrationUnit.MILLIMOLAR) },
    targetText = rememberSaveable { mutableStateOf("") },
    targetUnitState = rememberSaveable { mutableStateOf(ConcentrationUnit.MILLIMOLAR) }
)

@Composable
private fun MixConcentrationFields(
    label: String?,
    concentrations: MixConcentrations,
    submitted: Boolean,
    units: List<ConcentrationUnit> = ConcentrationUnit.molarUnits
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (label != null) {
            Text(label, style = MaterialTheme.typography.titleMedium)
        }
        StockSolutionInput(
            label = "Stock concentration",
            value = concentrations.stock,
            onValueChange = { concentrations.stock = it },
            error = concentrations.stockError.takeIf { submitted },
            unit = concentrations.stockUnit,
            units = units,
            unitLabel = { it.label },
            onUnitChange = { concentrations.stockUnit = it }
        )
        StockSolutionInput(
            label = "Desired concentration",
            value = concentrations.target,
            onValueChange = { concentrations.target = it },
            error = concentrations.targetError.takeIf { submitted },
            unit = concentrations.targetUnit,
            units = units,
            unitLabel = { it.label },
            onUnitChange = { concentrations.targetUnit = it }
        )
    }
}
