package com.example.agrisenceai.ui.screens

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.agrisenceai.R
import com.example.agrisenceai.ui.navigation.Screen
import com.example.agrisenceai.ui.theme.AgriIcons
import com.example.agrisenceai.ui.viewmodels.ScanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalysePlantScreen(
    navController: NavController,
    imageUri: String?,
    diseaseId: String? = null,
    viewModel: ScanViewModel = hiltViewModel()
) {
    val scanResult by viewModel.scanResult.collectAsState()
    val isScanning by viewModel.isScanning.collectAsState()

    // Trigger scan when screen opens or load from history
    androidx.compose.runtime.LaunchedEffect(imageUri, diseaseId) {
        if (diseaseId != null) {
            viewModel.loadHistoryResult(diseaseId)
        } else if (imageUri != null && scanResult == null) {
            viewModel.scanAndSave(imageUri)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "Diagnosis Result", 
                        fontWeight = FontWeight.Bold, 
                        fontSize = 20.sp,
                        color = Color(0xFF0E1F2C)
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.Default.ArrowBack, 
                            contentDescription = "Back",
                            tint = Color(0xFF0E1F2C)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color(0xFFF9FAFB)
    ) { paddingValues ->
        if (isScanning) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFF008955))
            }
        } else {
            when (val result = scanResult) {
                is com.example.agrisenceai.data.model.ScanResult.NotAPlant -> {
                    // Show Not a Plant Error Screen
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues)
                            .padding(horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        // Error Icon
                        Box(
                            modifier = Modifier
                                .size(120.dp)
                                .clip(androidx.compose.foundation.shape.CircleShape)
                                .background(Color(0xFFFFEBEE)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = AgriIcons.Warning,
                                contentDescription = "Not a plant",
                                tint = Color(0xFFEF5350),
                                modifier = Modifier.size(60.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(32.dp))

                        Text(
                            text = "Not a Plant Image",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0E1F2C)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = result.message,
                            fontSize = 16.sp,
                            color = Color(0xFF90A4AE),
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(48.dp))

                        // Scan Another Button
                        Button(
                            onClick = { 
                                viewModel.clearResult()
                                navController.navigate(Screen.Scan.createRoute("diagnosis")) {
                                    popUpTo(Screen.Home.route)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF008955))
                        ) {
                            Text(
                                text = "Scan Another",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
                is com.example.agrisenceai.data.model.ScanResult.Error -> {
                    // Show Error Screen
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues)
                            .padding(horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Error",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFEF5350)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = result.message,
                            fontSize = 16.sp,
                            color = Color(0xFF90A4AE),
                            textAlign = TextAlign.Center
                        )
                    }
                }
                is com.example.agrisenceai.data.model.ScanResult.Success -> {
                    // Show Disease Analysis Results
                    val disease = result.disease
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 24.dp)
                    ) {
                        // Main Content Card
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 16.dp),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                // Image Result
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(220.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                ) {
                                    imageUri?.let { uriString ->
                                        Image(
                                            painter = rememberAsyncImagePainter(model = Uri.parse(uriString)),
                                            contentDescription = "Scanned Plant",
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    }
                                    
                                    // Overlay Text
                                    Column(
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(16.dp)
                                    ) {
                                        Text(
                                            text = disease.name,
                                            color = Color.White,
                                            fontSize = 22.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = disease.plantName,
                                            color = Color.White.copy(alpha = 0.8f),
                                            fontSize = 14.sp
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(20.dp))

                                // Confidence Score Header
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Confidence Score",
                                        fontSize = 14.sp,
                                        color = Color(0xFF546E7A),
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "${(disease.confidence * 100).toInt()}%",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF0E1F2C)
                                    )
                                }
                                
                                Spacer(modifier = Modifier.height(8.dp))
                                
                                LinearProgressIndicator(
                                    progress = { disease.confidence },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(5.dp)),
                                    color = Color(0xFF008955),
                                    trackColor = Color(0xFFE0E0E0)
                                )
                            }
                        }

                Spacer(modifier = Modifier.height(16.dp))

                // Severity Level Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Severity Level", fontSize = 14.sp, color = Color(0xFFB0BEC5))
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(androidx.compose.foundation.shape.CircleShape)
                                        .background(Color(0xFFFFB300))
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = disease.severity,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0E1F2C)
                                )
                            }
                        }
                        
                        // Warning Icon in Circular Background
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(androidx.compose.foundation.shape.CircleShape)
                                .background(Color(0xFFFFFDE7)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = AgriIcons.Warning,
                                contentDescription = null,
                                tint = if (disease.severity == "High") Color.Red else if (disease.severity == "Medium") Color(0xFFFFB300) else Color(0xFF008955),
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Action Buttons Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Symptoms & Causes
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(120.dp)
                            .clickable { navController.navigate(Screen.DiseaseDetails.createRoute(disease.id)) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF008955))
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = AgriIcons.DoubleCheck,
                                contentDescription = null,
                                tint = Color(0xFF008955),
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                "Symptoms & Causes",
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center,
                                color = Color(0xFF008955),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                    
                    // Treatments
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(120.dp)
                            .clickable { navController.navigate(Screen.Recommendations.createRoute(disease.id)) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2196F3))
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = AgriIcons.WaterDrop,
                                contentDescription = null,
                                tint = Color(0xFF2196F3),
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                "Treatments",
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center,
                                color = Color(0xFF2196F3),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Recommended Treatment Section
                Text(
                    text = "Recommended Treatment",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0E1F2C)
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { navController.navigate(Screen.Recommendations.createRoute(disease.id)) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Water Drop Icon in Light Blue Square
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFE3F2FD)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = AgriIcons.WaterDrop,
                                contentDescription = null,
                                tint = Color(0xFF2196F3),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        
                        Spacer(modifier = Modifier.width(16.dp))
                        
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = disease.pesticides.firstOrNull() ?: "Natural Remedy",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0E1F2C)
                            )
                            Text(
                                text = disease.cure.firstOrNull() ?: "Best practice for recovery",
                                fontSize = 13.sp,
                                color = Color(0xFFB0BEC5)
                            )
                        }
                        
                        Icon(
                            imageVector = AgriIcons.ChevronRight,
                            contentDescription = null,
                            tint = Color(0xFFB0BEC5)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(40.dp))

                // Bottom Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OutlinedButton(
                        onClick = { 
                            navController.navigate(Screen.Scan.route) {
                                popUpTo(Screen.Home.route)
                            } 
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF008955))
                    ) {
                        Text("Scan Another", color = Color(0xFF008955), fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                    }
                    Button(
                        onClick = { navController.navigate(Screen.NearbyShops.route) },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF008955))
                    ) {
                        Text("Find Medicine", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                    }
                }
                null -> {
                    // No result yet, show nothing or placeholder
                }
            }
        }
    }
}
