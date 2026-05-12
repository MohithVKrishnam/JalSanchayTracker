package com.example.jalsanchaytracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.jalsanchaytracker.data.model.RainfallEntry
import com.example.jalsanchaytracker.ui.theme.*
import com.patrykandpatrick.vico.compose.axis.axisGuidelineComponent
import com.patrykandpatrick.vico.compose.axis.axisLabelComponent
import com.patrykandpatrick.vico.compose.axis.axisLineComponent
import com.patrykandpatrick.vico.compose.axis.axisTickComponent
import com.patrykandpatrick.vico.compose.axis.horizontal.rememberBottomAxis
import com.patrykandpatrick.vico.compose.axis.vertical.rememberStartAxis
import com.patrykandpatrick.vico.compose.chart.Chart
import com.patrykandpatrick.vico.compose.chart.column.columnChart
import com.patrykandpatrick.vico.compose.chart.line.lineChart
import com.patrykandpatrick.vico.core.entry.entryModelOf
import com.patrykandpatrick.vico.core.axis.AxisPosition
import com.patrykandpatrick.vico.core.axis.formatter.AxisValueFormatter
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    entries: List<RainfallEntry>,
    onBack: () -> Unit
) {
    val scrollState = rememberScrollState()
    
    // Daily Data Grouping
    val groupedEntries = entries.groupBy { 
        SimpleDateFormat("dd/MM", Locale.getDefault()).format(Date(it.date)) 
    }.toList().takeLast(7).reversed()
    
    val harvestedData = groupedEntries.map { it.second.sumOf { entry -> entry.harvestedLiters }.toFloat() }
    val rainfallData = groupedEntries.map { it.second.sumOf { entry -> entry.rainfallMm }.toFloat() }
    
    val harvestedModel = if (harvestedData.isNotEmpty()) entryModelOf(*harvestedData.toTypedArray()) else entryModelOf(0f)
    val rainfallModel = if (rainfallData.isNotEmpty()) entryModelOf(*rainfallData.toTypedArray()) else entryModelOf(0f)

    val horizontalAxisValueFormatter = AxisValueFormatter<AxisPosition.Horizontal.Bottom> { value, _ ->
        groupedEntries.getOrNull(value.toInt())?.first ?: ""
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Monthly Report", color = TextWhite) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextWhite)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BackgroundDark)
            )
        },
        containerColor = BackgroundDark
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(20.dp)
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            Text(
                text = "Water Saved (Liters)",
                style = MaterialTheme.typography.titleMedium,
                color = WaterCyan,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Card(
                modifier = Modifier.fillMaxWidth().height(250.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardBackground)
            ) {
                Box(modifier = Modifier.padding(16.dp)) {
                    Chart(
                        chart = columnChart(),
                        model = harvestedModel,
                        startAxis = rememberStartAxis(
                            label = axisLabelComponent(color = TextWhite, lineCount = 1),
                            valueFormatter = { value, _ -> "${value.toInt()}L" }
                        ),
                        bottomAxis = rememberBottomAxis(
                            label = axisLabelComponent(color = TextWhite, lineCount = 1),
                            valueFormatter = horizontalAxisValueFormatter
                        ),
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Rainfall Trends (Millimeters)",
                style = MaterialTheme.typography.titleMedium,
                color = PrimaryBlue,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Card(
                modifier = Modifier.fillMaxWidth().height(250.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardBackground)
            ) {
                Box(modifier = Modifier.padding(16.dp)) {
                    Chart(
                        chart = lineChart(),
                        model = rainfallModel,
                        startAxis = rememberStartAxis(
                            label = axisLabelComponent(color = TextWhite, lineCount = 1),
                            valueFormatter = { value, _ -> "${value.toInt()}mm" }
                        ),
                        bottomAxis = rememberBottomAxis(
                            label = axisLabelComponent(color = TextWhite, lineCount = 1),
                            valueFormatter = horizontalAxisValueFormatter
                        ),
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Monthly Summary",
                style = MaterialTheme.typography.titleMedium,
                color = TextWhite,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Summary Cards
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                SummaryCard(
                    modifier = Modifier.weight(1f),
                    title = "Total Rainfall",
                    value = "${entries.sumOf { it.rainfallMm }.toInt()} mm",
                    color = GreenAccent
                )
                SummaryCard(
                    modifier = Modifier.weight(1f),
                    title = "Total Water Wealth",
                    value = "${entries.sumOf { it.harvestedLiters }.toInt()} L",
                    color = WaterCyan
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                SummaryCard(
                    modifier = Modifier.weight(1f),
                    title = "Rain Events",
                    value = "${entries.size}",
                    color = PrimaryBlue
                )
                SummaryCard(
                    modifier = Modifier.weight(1f),
                    title = "Avg. Saved",
                    value = "${if (entries.isNotEmpty()) entries.map { it.harvestedLiters }.average().toInt() else 0} L",
                    color = WaterCyan
                )
            }
            
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun SummaryCard(modifier: Modifier, title: String, value: String, color: Color) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, style = MaterialTheme.typography.bodySmall, color = SecondaryText)
            Text(text = value, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = color)
        }
    }
}

