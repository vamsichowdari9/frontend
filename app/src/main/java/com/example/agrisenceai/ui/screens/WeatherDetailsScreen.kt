package com.example.agrisenceai.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import com.example.agrisenceai.ui.theme.AgriIcons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.agrisenceai.R

import androidx.hilt.navigation.compose.hiltViewModel
import com.example.agrisenceai.ui.viewmodels.WeatherViewModel
import com.example.agrisenceai.ui.viewmodels.WeatherState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.agrisenceai.data.model.Weather

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherDetailsScreen(
    navController: NavController,
    viewModel: WeatherViewModel = hiltViewModel()
) {
    val weatherState by viewModel.weatherState.collectAsState()
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "weather details",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                        modifier = Modifier.fillMaxWidth().padding(end = 48.dp), // Balance back button
                        textAlign = TextAlign.Center
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.Black)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color(0xFFF9FAFB)
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
            when (val state = weatherState) {
                is WeatherState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                is WeatherState.Error -> {
                    Text(
                        text = state.message,
                        color = Color.Red,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                is WeatherState.Success -> {
                    val weather = state.weather
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Main Weather Card
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(260.dp),
                                shape = RoundedCornerShape(24.dp),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            brush = Brush.verticalGradient(
                                                colors = listOf(
                                                    Color(0xFF4FC3F7), // Light blue
                                                    Color(0xFF2979FF)  // Darker blue
                                                )
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        val icon = com.example.agrisenceai.ui.theme.WeatherIconMapper.getIconForCode(weather.weatherCode)
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(100.dp)
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = weather.temperature,
                                            color = Color.White,
                                            fontSize = 56.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        // Status below card
                        item {
                            Text(
                                text = weather.condition,
                                color = Color.Gray,
                                fontSize = 18.sp,
                                modifier = Modifier.padding(vertical = 12.dp)
                            )
                        }

                        // Hourly Forecast
                        item {
                            HourlyForecastCard(weather.hourly)
                            Spacer(modifier = Modifier.height(16.dp))
                        }

                        // Current Conditions
                        item {
                            CurrentConditionsCard(weather)
                            Spacer(modifier = Modifier.height(16.dp))
                        }

                        // Crop Advice
                        item {
                            CropAdviceCard(weather.advice)
                            Spacer(modifier = Modifier.height(16.dp))
                        }

                        // 5-Day Forecast
                        item {
                            ForecastCard(weather.forecast)
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CurrentConditionsCard(weather: Weather) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "Current Conditions",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(20.dp))
            
            Row(modifier = Modifier.fillMaxWidth()) {
                ConditionItem(
                    icon = AgriIcons.Thermostat,
                    label = "Temperature",
                    value = weather.temperature,
                    iconColor = Color(0xFFF44336),
                    modifier = Modifier.weight(1f)
                )
                ConditionItem(
                    icon = AgriIcons.WaterDrop,
                    label = "Humidity",
                    value = weather.humidity,
                    iconColor = Color(0xFF2196F3),
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                ConditionItem(
                    icon = AgriIcons.CloudQueue,
                    label = "Rainfall",
                    value = weather.rain,
                    iconColor = Color(0xFF00BCD4),
                    modifier = Modifier.weight(1f)
                )
                ConditionItem(
                    icon = AgriIcons.Air,
                    label = "Wind Speed",
                    value = weather.windSpeed,
                    iconColor = Color(0xFF9E9E9E),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun ConditionItem(
    icon: ImageVector,
    label: String,
    value: String,
    iconColor: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(iconColor.copy(alpha = 0.05f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(text = label, fontSize = 11.sp, color = Color.Gray)
            Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Black)
        }
    }
}

@Composable
fun CropAdviceCard(advice: List<com.example.agrisenceai.data.model.AdviceItem>) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "Crop Advice",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(16.dp))
            
            if (advice.isEmpty()) {
                AdviceItem(icon = com.example.agrisenceai.ui.theme.AgriIcons.CheckCircle, text = "No priority alerts for your crops today", statusColor = Color(0xFF4CAF50))
            } else {
                advice.forEach { item ->
                    AdviceItem(
                        icon = if (item.isWarning) com.example.agrisenceai.ui.theme.AgriIcons.Warning else com.example.agrisenceai.ui.theme.AgriIcons.CheckCircle, 
                        text = item.text, 
                        statusColor = if (item.isWarning) Color(0xFFFFC107) else Color(0xFF4CAF50)
                    )
                }
            }
        }
    }
}

@Composable
fun AdviceItem(icon: ImageVector, text: String, statusColor: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = statusColor, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Text(text = text, fontSize = 13.sp, color = Color(0xFF455A64))
    }
}

@Composable
fun ForecastCard(forecast: List<com.example.agrisenceai.data.model.ForecastDay>) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "5-Day Forecast",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(16.dp))
            
            if (forecast.isEmpty()) {
                Text("No forecast data available", color = Color.Gray)
            } else {
                forecast.forEachIndexed { index, day ->
                    ForecastRow(
                        day = day.day, 
                        icon = com.example.agrisenceai.ui.theme.WeatherIconMapper.getIconForCode(day.weatherCode), 
                        condition = day.condition, 
                        temp = "${day.maxTemp} / ${day.minTemp}"
                    )
                    if (index < forecast.size - 1) {
                         HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Color(0xFFF1F1F1))
                    }
                }
            }
        }
    }
}

@Composable
fun ForecastRow(day: String, icon: ImageVector, condition: String, temp: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = day, fontSize = 14.sp, color = Color.Gray, modifier = Modifier.width(40.dp))
        
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(imageVector = icon, contentDescription = null, tint = Color(0xFFFFC107), modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text(text = condition, fontSize = 13.sp, color = Color.Black)
        }
        
        Text(text = temp, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Black)
    }
}

@Composable
fun HourlyForecastCard(hourly: List<com.example.agrisenceai.data.model.HourlyForecast>) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "Hourly Forecast",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(16.dp))
            
            if (hourly.isEmpty()) {
                Text("No hourly data available", color = Color.Gray, fontSize = 14.sp)
            } else {
                androidx.compose.foundation.lazy.LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(hourly.size) { index ->
                        val hour = hourly[index]
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            Text(text = hour.time, fontSize = 12.sp, color = Color.Gray)
                            Spacer(modifier = Modifier.height(8.dp))
                            Icon(
                                imageVector = com.example.agrisenceai.ui.theme.WeatherIconMapper.getIconForCode(hour.weatherCode),
                                contentDescription = null,
                                tint = Color(0xFFFFC107),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = hour.temperature, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                        }
                    }
                }
            }
        }
    }
}
