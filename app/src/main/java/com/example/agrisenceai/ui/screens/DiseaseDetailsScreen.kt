package com.example.agrisenceai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
fun DiseaseDetailsScreen(
    navController: NavController,
    diseaseId: String?,
    viewModel: ScanViewModel = hiltViewModel()
) {
    val scanResult by viewModel.scanResult.collectAsState()
    
    LaunchedEffect(diseaseId) {
        diseaseId?.let { viewModel.loadHistoryResult(it) }
    }

    val disease = (scanResult as? com.example.agrisenceai.data.model.ScanResult.Success)?.disease
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Disease Details",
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
        containerColor = Color.White
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 24.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                
                if (disease != null) {
                    // Title Section
                    Text(
                        text = disease.name,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0E1F2C)
                    )
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    Text(
                        text = disease.plantName,
                        fontSize = 16.sp,
                        color = Color(0xFF90A4AE)
                    )
                    
                    Spacer(modifier = Modifier.height(32.dp))
                    
                    // Symptoms Section
                    SectionHeader(
                        title = "Symptoms",
                        icon = AgriIcons.Warning,
                        iconTint = Color(0xFFEF5350)
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    InfoCard {
                        disease.symptoms.split(".").filter { it.isNotBlank() }.forEach { symptom ->
                            BulletPoint(text = symptom.trim(), color = Color(0xFFEF5350))
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(32.dp))
                    
                    // Causes Section
                    SectionHeader(
                        title = "Causes",
                        icon = AgriIcons.Info,
                        iconTint = Color(0xFF2196F3)
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    InfoCard {
                        disease.causes.split(".").filter { it.isNotBlank() }.forEach { cause ->
                            BulletPoint(text = cause.trim(), color = Color(0xFF42A5F5))
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    // Suggested Pesticides
                    SectionHeader(
                        title = "Suggested Pesticides",
                        icon = AgriIcons.WaterDrop,
                        iconTint = Color(0xFF008955)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    InfoCard {
                        if (disease.pesticides.isEmpty()) {
                            Text("No specific pesticides needed.", color = Color(0xFF455A64))
                        } else {
                            disease.pesticides.forEach { pesticide ->
                                BulletPoint(text = pesticide, color = Color(0xFF008955))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    // Suggested Fertilizers
                    SectionHeader(
                        title = "Suggested Fertilizers",
                        icon = AgriIcons.Leaf,
                        iconTint = Color(0xFF4CAF50)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    InfoCard {
                        disease.fertilizers.forEach { fertilizer ->
                            BulletPoint(text = fertilizer, color = Color(0xFF4CAF50))
                        }
                    }
                } else {
                    Box(modifier = Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color(0xFF008955))
                    }
                }
                
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    icon: ImageVector,
    iconTint: Color
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = title,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0E1F2C)
        )
    }
}

@Composable
fun InfoCard(
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFFFAFAFA), // Very light grey background
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            content = content
        )
    }
}

@Composable
fun BulletPoint(
    text: String,
    color: Color
) {
    Row(
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .padding(top = 8.dp) // Align slightly down from top to match text center roughly
                .size(6.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = text,
            fontSize = 16.sp,
            color = Color(0xFF455A64),
            lineHeight = 24.sp
        )
    }
}
