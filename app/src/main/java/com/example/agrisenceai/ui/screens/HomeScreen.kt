package com.example.agrisenceai.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.agrisenceai.R
import androidx.navigation.NavController
import com.example.agrisenceai.ui.navigation.Screen
import com.example.agrisenceai.ui.theme.AgriIcons

import androidx.hilt.navigation.compose.hiltViewModel
import com.example.agrisenceai.ui.viewmodels.WeatherViewModel
import com.example.agrisenceai.ui.viewmodels.WeatherState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.runtime.*

@Composable
fun HomeScreen(
    navController: NavController,
    weatherViewModel: WeatherViewModel = hiltViewModel()
) {
    val weatherState by weatherViewModel.weatherState.collectAsState()
    var visible by remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        visible = true
    }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "AgriSenceAI",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0E1F2C)
                )
            }
        },
        bottomBar = {
             BottomNavigationBar(navController = navController)
        },
        containerColor = Color(0xFFF9FAFB) // Very light grey background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            // Weather Widget
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(animationSpec = tween(500)) + 
                        slideInVertically(initialOffsetY = { 50 }, animationSpec = tween(500))
            ) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE0F2F1)), // Mint Green
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { navController.navigate(Screen.WeatherDetails.route) },
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Current Weather",
                                fontSize = 14.sp,
                                color = Color(0xFF008955)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            
                            // Dynamic Weather Text
                            when(val state = weatherState) {
                                 is WeatherState.Success -> {
                                     Text(
                                        text = "${state.weather.condition}, ${state.weather.temperature}",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Black
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Wind: ${state.weather.windSpeed}, Humidity: ${state.weather.humidity}",
                                        fontSize = 12.sp,
                                        color = Color(0xFF4CAF50)
                                    )
                                 }
                                 is WeatherState.Loading -> {
                                     Text(
                                        text = "Loading...",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Black
                                    )
                                 }
                                 is WeatherState.Error -> {
                                     Text(
                                        text = "Unavailable",
                                        fontSize = 18.sp,
                                        color = Color.Red
                                    )
                                 }
                            }
                        }
                        
                        // Sun Icon Card
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            modifier = Modifier.size(130.dp, 70.dp),
                             elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                val weather = (weatherState as? WeatherState.Success)?.weather
                                if (weather != null && weather.temperature != "--") {
                                    val icon = com.example.agrisenceai.ui.theme.WeatherIconMapper.getIconForCode(weather.weatherCode)
                                    
                                     Icon(
                                        imageVector = icon,
                                        contentDescription = "Weather condition",
                                        tint = Color(0xFF008955),
                                        modifier = Modifier.size(48.dp)
                                    )
                                } else {
                                    Image(
                                        painter = painterResource(id = R.drawable.weather_sun_cloud),
                                        contentDescription = "Weather Icon",
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Grid Layout (2 Rows of 2)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Card 1: Scan Plant
                AnimatedVisibility(
                    visible = visible,
                    modifier = Modifier.weight(1f),
                    enter = fadeIn(animationSpec = tween(500, delayMillis = 150)) + 
                            slideInVertically(initialOffsetY = { 50 }, animationSpec = tween(500, delayMillis = 150))
                ) {
                    DashboardCard(
                        title = "Scan Plant",
                        subtitle = "Detect diseases instantly",
                        icon = AgriIcons.Scan, // Using custom Scan icon
                        iconBgColor = Color(0xFF00C853), // Green
                        onClick = { navController.navigate(Screen.Scan.createRoute("diagnosis")) }
                    )
                }
                
                // Card 2: Disease History
                AnimatedVisibility(
                    visible = visible,
                    modifier = Modifier.weight(1f),
                    enter = fadeIn(animationSpec = tween(500, delayMillis = 300)) + 
                            slideInVertically(initialOffsetY = { 50 }, animationSpec = tween(500, delayMillis = 300))
                ) {
                    DashboardCard(
                        title = "Disease History",
                        subtitle = "View past scans",
                        icon = Icons.Default.Refresh, // Refresh as History placeholder
                        iconBgColor = Color(0xFF2979FF), // Blue
                        onClick = { navController.navigate(Screen.History.route) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Card 3: Nearby Shops
                AnimatedVisibility(
                    visible = visible,
                    modifier = Modifier.weight(1f),
                    enter = fadeIn(animationSpec = tween(500, delayMillis = 450)) + 
                            slideInVertically(initialOffsetY = { 50 }, animationSpec = tween(500, delayMillis = 450))
                ) {
                    DashboardCard(
                        title = "Nearby Shops",
                        subtitle = "Find medicines & fertilizers",
                        icon = Icons.Default.LocationOn,
                        iconBgColor = Color(0xFFFF6D00), // Orange
                        onClick = { navController.navigate(Screen.NearbyShops.route) }
                    )
                }
                
                // Card 4: My Profile
                AnimatedVisibility(
                    visible = visible,
                    modifier = Modifier.weight(1f),
                    enter = fadeIn(animationSpec = tween(500, delayMillis = 600)) + 
                            slideInVertically(initialOffsetY = { 50 }, animationSpec = tween(500, delayMillis = 600))
                ) {
                    DashboardCard(
                        title = "My Profile",
                        subtitle = "Manage your account",
                        icon = Icons.Default.Person,
                        iconBgColor = Color(0xFFAA00FF), // Purple
                        onClick = { navController.navigate(Screen.Profile.route) }
                    )
                }
            }
        }
    }
}

@Composable
fun DashboardCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconBgColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(24.dp), // Large rounded corners similar to image
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .height(200.dp) // Taller vertical cards
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Circular Icon Background
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(iconBgColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Color(0xFF0E1F2C),
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = Color(0xFF546E7A),
                textAlign = TextAlign.Center,
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
fun BottomNavigationBar(navController: NavController) {
    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 8.dp
    ) {
        // 1. Home
        NavigationBarItem(
            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
            label = { Text("Home") },
            selected = true, // Currently on Home
            onClick = { /* Already Home */ },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF388E3C), // Dark Green
                selectedTextColor = Color(0xFF388E3C),
                indicatorColor = Color.Transparent, // No pill indicator
                unselectedIconColor = Color(0xFF757575),
                unselectedTextColor = Color(0xFF757575)
            )
        )

        // 2. Scan
        NavigationBarItem(
            icon = { Icon(AgriIcons.Scan, contentDescription = "Scan") }, // Using custom Scan icon
            label = { Text("Scan") },
            selected = false,
            onClick = { navController.navigate(Screen.Scan.createRoute("diagnosis")) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF388E3C),
                selectedTextColor = Color(0xFF388E3C),
                indicatorColor = Color.Transparent,
                unselectedIconColor = Color(0xFF757575),
                unselectedTextColor = Color(0xFF757575)
            )
        )

        // 3. Shops
        NavigationBarItem(
            icon = { Icon(Icons.Default.LocationOn, contentDescription = "Shops") },
            label = { Text("Shops") },
            selected = false,
            onClick = { navController.navigate(Screen.NearbyShops.route) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF388E3C),
                selectedTextColor = Color(0xFF388E3C),
                indicatorColor = Color.Transparent,
                unselectedIconColor = Color(0xFF757575),
                unselectedTextColor = Color(0xFF757575)
            )
        )

        // 4. Profile
        NavigationBarItem(
            icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
            label = { Text("Profile") },
            selected = false,
            onClick = { navController.navigate(Screen.Profile.route) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF388E3C),
                selectedTextColor = Color(0xFF388E3C),
                indicatorColor = Color.Transparent,
                unselectedIconColor = Color(0xFF757575),
                unselectedTextColor = Color(0xFF757575)
            )
        )
    }
}
