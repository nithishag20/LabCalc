package com.example.labcalc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.labcalc.ui.theme.LabCalcTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LabCalcTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    CalculatorTabs(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .consumeWindowInsets(innerPadding)
                    )
                }
            }
        }
    }
}

private enum class CalculatorTab(val label: String) {
    STOCK_PREP("Stock Prep"),
    DILUTION("Dilution"),
    ZIF_8_MIX("ZIF-8 Mix")
}

@Composable
private fun CalculatorTabs(modifier: Modifier = Modifier) {
    var selectedTab by rememberSaveable { mutableStateOf(CalculatorTab.STOCK_PREP) }
    val screenState = rememberSaveableStateHolder()

    Column(modifier = modifier) {
        PrimaryTabRow(selectedTabIndex = selectedTab.ordinal) {
            CalculatorTab.entries.forEach { tab ->
                Tab(
                    selected = selectedTab == tab,
                    onClick = { selectedTab = tab },
                    text = { Text(tab.label) }
                )
            }
        }

        val screenModifier = Modifier.weight(1f).fillMaxSize()
        screenState.SaveableStateProvider(selectedTab.name) {
            when (selectedTab) {
                CalculatorTab.STOCK_PREP -> StockPrepScreen(modifier = screenModifier)
                CalculatorTab.DILUTION -> DilutionScreen(modifier = screenModifier)
                CalculatorTab.ZIF_8_MIX -> Zif8MixScreen(modifier = screenModifier)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun StockPrepPreview() {
    LabCalcTheme {
        StockPrepScreen()
    }
}