package com.example.labcalc

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.math.BigDecimal
import java.math.MathContext
import java.text.DecimalFormatSymbols
import java.util.Locale

@Composable
internal fun StockPrepScreen(modifier: Modifier = Modifier) {
    var reagent by rememberSaveable { mutableStateOf(Reagent.ZINC_ACETATE_DIHYDRATE) }
    var compoundName by rememberSaveable { mutableStateOf("") }
    var customMolarMass by rememberSaveable { mutableStateOf("") }
    var concentration by rememberSaveable { mutableStateOf("") }
    var concentrationUnit by rememberSaveable { mutableStateOf(ConcentrationUnit.MILLIMOLAR) }
    var volume by rememberSaveable { mutableStateOf("") }
    var volumeUnit by rememberSaveable { mutableStateOf(VolumeUnit.MILLILITER) }
    var submitted by rememberSaveable { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    val concentrationInput = parsePositiveDecimal(concentration)
    val volumeInput = parsePositiveDecimal(volume)
    val customMassInput = parsePositiveDecimal(customMolarMass)
    val molarMass = reagent.molarMass ?: customMassInput.value

    Column(
        modifier = modifier
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Stock Prep", style = MaterialTheme.typography.headlineMedium)
        StockPrepSelector(
            label = "Reagent",
            selected = reagent,
            options = Reagent.entries,
            optionLabel = { it.label },
            onSelected = {
                reagent = it
                submitted = false
            },
            modifier = Modifier.fillMaxWidth()
        )

        if (reagent == Reagent.CUSTOM) {
            OutlinedTextField(
                value = compoundName,
                onValueChange = {
                    compoundName = it
                    submitted = false
                },
                label = { Text("Compound name (optional)") },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                colors = calculatorFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            StockPrepNumberField(
                label = "Molar mass (g/mol)",
                value = customMolarMass,
                onValueChange = {
                    customMolarMass = it
                    submitted = false
                },
                error = customMassInput.error.takeIf { submitted },
                modifier = Modifier.fillMaxWidth()
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StockPrepNumberField(
                label = "Target concentration",
                value = concentration,
                onValueChange = {
                    concentration = it
                    submitted = false
                },
                error = concentrationInput.error.takeIf { submitted },
                modifier = Modifier.weight(1f)
            )
            StockPrepSelector(
                label = "Unit",
                selected = concentrationUnit,
                options = ConcentrationUnit.molarUnits,
                optionLabel = { it.label },
                onSelected = {
                    concentrationUnit = it
                    submitted = false
                },
                modifier = Modifier.width(96.dp)
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StockPrepNumberField(
                label = "Final stock volume",
                value = volume,
                onValueChange = {
                    volume = it
                    submitted = false
                },
                error = volumeInput.error.takeIf { submitted },
                modifier = Modifier.weight(1f)
            )
            StockPrepSelector(
                label = "Unit",
                selected = volumeUnit,
                options = VolumeUnit.entries,
                optionLabel = { it.label },
                onSelected = {
                    volumeUnit = it
                    submitted = false
                },
                modifier = Modifier.width(96.dp)
            )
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

        if (submitted && concentrationInput.value != null &&
            volumeInput.value != null && molarMass != null
        ) {
            val massGrams = calculateStockMassGrams(
                concentrationInput.value, concentrationUnit, volumeInput.value, volumeUnit, molarMass
            )
            val name = if (reagent == Reagent.CUSTOM) {
                compoundName.trim().ifEmpty { reagent.label }
            } else {
                reagent.label
            }
            StockPrepResult(name, massGrams, molarMass, volumeUnit.toLiters(volumeInput.value))
        }
    }
}

@Composable
private fun calculatorFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    errorContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    unfocusedBorderColor = Color.Transparent
)

@Composable
internal fun StockPrepNumberField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    error: String?,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        shape = MaterialTheme.shapes.medium,
        colors = calculatorFieldColors(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        isError = error != null,
        supportingText = if (error == null) null else {
            { Text(error) }
        },
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun <T> StockPrepSelector(
    label: String,
    selected: T,
    options: List<T>,
    optionLabel: (T) -> String,
    onSelected: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = optionLabel(selected),
            onValueChange = {},
            label = { Text(label) },
            readOnly = true,
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
            colors = calculatorFieldColors(),
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(optionLabel(option)) },
                    onClick = {
                        onSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun StockPrepResult(
    name: String,
    massGrams: BigDecimal,
    molarMass: BigDecimal,
    volumeLiters: BigDecimal
) {
    val useGrams = massGrams >= BigDecimal.ONE
    val mass = if (useGrams) massGrams else massGrams.movePointRight(3)
    val massUnit = if (useGrams) "g" else "mg"

    val volumeMilliliters = volumeLiters.movePointRight(3)
    val volumeUnit = if (volumeMilliliters < BigDecimal.ONE) {
        VolumeUnit.MICROLITER
    } else {
        VolumeUnit.MILLILITER
    }
    val volume = if (volumeUnit == VolumeUnit.MICROLITER) {
        volumeMilliliters.movePointRight(3)
    } else {
        volumeMilliliters
    }

    CalculatorResultCard {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text("Mass to weigh", style = MaterialTheme.typography.titleMedium)
            Text("${formatResultAmount(mass)} $massUnit", style = MaterialTheme.typography.headlineSmall)
            Text(name)
            Text("Volume: ${formatResultAmount(volume)} ${volumeUnit.label}")
            Text("Molar mass used: ${molarMass.toString()} g/mol")
        }
    }
}

private fun formatResultAmount(amount: BigDecimal): String {
    val rounded = amount.round(MathContext(6)).stripTrailingZeros()
    return if (rounded >= BigDecimal("0.0001") && rounded < BigDecimal("1000000")) {
        rounded.toPlainString()
    } else {
        rounded.toString()
    }
}

internal data class PositiveDecimalInput(val value: BigDecimal? = null, val error: String? = null)

private val groupedNumberPattern = Regex("""\+?[1-9][0-9]{0,2}([,.])[0-9]{3}""")

internal fun parsePositiveDecimal(
    input: String,
    locale: Locale = Locale.getDefault(Locale.Category.FORMAT)
): PositiveDecimalInput {
    val text = input.trim()
    if (text.isEmpty()) return PositiveDecimalInput(error = "Enter a value.")

    val groupingMark = groupedNumberPattern.matchEntire(text)?.groupValues?.get(1)?.single()
    if (groupingMark == DecimalFormatSymbols.getInstance(locale).groupingSeparator) {
        return PositiveDecimalInput(error = "Enter a number without thousands separators.")
    }

    val value = text.replace(',', '.').toBigDecimalOrNull()
        ?: return PositiveDecimalInput(error = "Enter a valid number.")
    if (value.signum() <= 0) {
        return PositiveDecimalInput(error = "Enter a value greater than zero.")
    }
    val magnitude = value.toDouble()
    if (!magnitude.isFinite() || magnitude == 0.0) {
        return PositiveDecimalInput(error = "Enter a value within the supported range.")
    }
    return PositiveDecimalInput(value = value)
}
