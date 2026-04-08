package com.example.agrisenceai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.agrisenceai.ui.viewmodels.ScanViewModel
import com.example.agrisenceai.ui.theme.AgriIcons

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecommendationsScreen(
    navController: NavController,
    diseaseId: String?,
    viewModel: ScanViewModel = hiltViewModel()
) {
    val scanResult by viewModel.scanResult.collectAsState()
    
    LaunchedEffect(diseaseId) {
        diseaseId?.let { viewModel.loadHistoryResult(it) }
    }

    val disease = (scanResult as? com.example.agrisenceai.data.model.ScanResult.Success)?.disease
    
    var selectedTab by remember { mutableStateOf(0) } // 0 for Pesticides, 1 for Fertilizers

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Recommendations",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = Color(0xFF0E1F2C)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Color(0xFF0E1F2C)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color.White,
                shadowElevation = 8.dp
            ) {
                Padding(paddingValues = PaddingValues(16.dp)) {
                    Button(
                        onClick = { navController.navigate(com.example.agrisenceai.ui.navigation.Screen.NearbyShops.route) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF008955))
                    ) {
                        Icon(
                            imageVector = AgriIcons.ShoppingBag,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Find in Nearby Shops",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        },
        containerColor = Color(0xFFF9FAFB)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            
            // Custom Segmented Control / Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFE0E0E0)) // Light grey background
                    .padding(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Pesticides Tab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (selectedTab == 0) Color.White else Color.Transparent)
                        .clickable { selectedTab = 0 },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Pesticides",
                        color = if (selectedTab == 0) Color(0xFF2196F3) else Color(0xFF757575),
                        fontWeight = if (selectedTab == 0) FontWeight.SemiBold else FontWeight.Normal,
                        fontSize = 14.sp
                    )
                }
                
                // Fertilizers Tab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (selectedTab == 1) Color.White else Color.Transparent)
                        .clickable { selectedTab = 1 },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Fertilizers",
                        color = if (selectedTab == 1) Color(0xFF2196F3) else Color(0xFF757575),
                        fontWeight = if (selectedTab == 1) FontWeight.SemiBold else FontWeight.Normal,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // List Implementation
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                if (disease != null) {
                    if (selectedTab == 0) {
                        // Pesticides
                        if (disease.pesticides.isEmpty()) {
                            item {
                                Text("No specific pesticides recommended for this condition.", color = Color(0xFF757575))
                            }
                        } else {
                            items(disease.pesticides.size) { index ->
                                RecommendationCard(
                                    name = disease.pesticides[index],
                                    type = "Recommended Pesticide",
                                    usage = "Refer to manufacturer guidelines",
                                    iconTint = Color(0xFF2196F3),
                                    icon = AgriIcons.WaterDrop
                                )
                            }
                        }
                    } else {
                        // Fertilizers
                        items(disease.fertilizers.size) { index ->
                            RecommendationCard(
                                name = disease.fertilizers[index],
                                type = "Recommended Fertilizer",
                                usage = "Refer to manufacturer guidelines",
                                iconTint = Color(0xFF43A047),
                                icon = AgriIcons.Leaf
                            )
                        }
                    }
                } else {
                    item {
                        Box(modifier = Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = Color(0xFF008955))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RecommendationCard(
    name: String,
    type: String,
    usage: String,
    iconTint: Color,
    icon: ImageVector
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp) // Flat look with shadow handled by surrounding if typically, but here mostly flat
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Icon Box
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(iconTint.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon, 
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(20.dp)
                    )
                }
                
                Spacer(modifier = Modifier.width(12.dp))
                
                Text(
                    text = name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color(0xFF0E1F2C)
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = type,
                color = Color(0xFF757575),
                fontSize = 14.sp
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Usage Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF5F5F5), RoundedCornerShape(8.dp))
                    .padding(12.dp)
            ) {
                Row {
                    Text(
                        text = "Usage: ",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = Color(0xFF0E1F2C)
                    )
                    Text(
                        text = usage,
                        fontSize = 14.sp,
                        color = Color(0xFF616161)
                    )
                }
            }
        }
    }
}

// Simple wrapper for padding
@Composable
fun Padding(
    paddingValues: PaddingValues,
    content: @Composable () -> Unit
) {
    Box(modifier = Modifier.padding(paddingValues)) {
        content()
    }
}
