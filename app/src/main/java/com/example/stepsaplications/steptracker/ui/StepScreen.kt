package com.example.stepsaplications.steptracker.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.stepsaplications.steptracker.data.StepRecord
import com.example.stepsaplications.steptracker.viewmodel.StepViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun StepScreen(
    modifier: Modifier = Modifier,
    viewModel: StepViewModel = viewModel()
) {
    val currentSteps by viewModel.currentSteps.collectAsState()
    val history by viewModel.history.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(48.dp))
        
        Text(
            text = "Mis Pasos Hoy",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        StepCounterCard(steps = currentSteps)
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Text(
            text = "Historial Semanal",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.align(Alignment.Start)
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        HistoryChart(history = history)
        
        Spacer(modifier = Modifier.height(16.dp))
        
        HistoryList(history = history)
    }
}

@Composable
fun StepCounterCard(steps: Int) {
    Card(
        modifier = Modifier
            .size(200.dp),
        shape = RoundedCornerShape(100.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = steps.toString(),
                    fontSize = 48.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "pasos",
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@Composable
fun HistoryChart(history: List<StepRecord>) {
    val maxSteps = history.maxOfOrNull { it.steps }?.takeIf { it > 0 } ?: 1000
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
            .background(Color.LightGray.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
            .padding(8.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        val last7Days = history.take(7).reversed()
        last7Days.forEach { record ->
            val barHeight = (record.steps.toFloat() / maxSteps) * 120
            Box(
                modifier = Modifier
                    .width(20.dp)
                    .height(barHeight.coerceAtLeast(1f).dp)
                    .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
            )
        }
    }
}

@Composable
fun HistoryList(history: List<StepRecord>) {
    val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    
    LazyColumn(modifier = Modifier.fillMaxWidth()) {
        items(history) { record ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = dateFormat.format(Date(record.date)))
                Text(text = "${record.steps} pasos", fontWeight = FontWeight.Bold)
            }
            HorizontalDivider(color = Color.LightGray)
        }
    }
}
