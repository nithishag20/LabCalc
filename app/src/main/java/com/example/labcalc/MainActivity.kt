package com.example.labcalc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.labcalc.ui.theme.CrystalTeal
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
    ZIF_8_MIX("ZIF Maker")
}

@Composable
private fun CalculatorTabs(modifier: Modifier = Modifier) {
    var selectedTab by rememberSaveable { mutableStateOf(CalculatorTab.STOCK_PREP) }
    val screenState = rememberSaveableStateHolder()

    Column(modifier = modifier) {
        CrystalHeader()
        PrimaryTabRow(
            selectedTabIndex = selectedTab.ordinal,
            containerColor = MaterialTheme.colorScheme.surface,
            divider = {}
        ) {
            CalculatorTab.entries.forEach { tab ->
                Tab(
                    selected = selectedTab == tab,
                    onClick = { selectedTab = tab },
                    selectedContentColor = MaterialTheme.colorScheme.primary,
                    unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    text = {
                        Text(
                            tab.label,
                            fontWeight = if (selectedTab == tab) FontWeight.Bold else FontWeight.Normal
                        )
                    }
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

@Composable
private fun CrystalHeader() {
    Row(
        modifier = Modifier.padding(start = 16.dp, top = 8.dp, end = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(R.drawable.ic_crystal_mark),
            contentDescription = null,
            modifier = Modifier
                .size(36.dp)
                .background(CrystalTeal, RoundedCornerShape(9.dp))
        )
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun StockPrepPreview() {
    LabCalcTheme {
        StockPrepScreen()
    }
}