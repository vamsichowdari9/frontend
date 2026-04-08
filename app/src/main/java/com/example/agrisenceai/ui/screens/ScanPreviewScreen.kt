package com.example.agrisenceai.ui.screens

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.agrisenceai.ui.navigation.Screen
import com.example.agrisenceai.ui.viewmodels.ProfileViewModel
import com.example.agrisenceai.ui.viewmodels.ScanViewModel
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import com.example.agrisenceai.ui.theme.AgriIcons

@Composable
fun ScanPreviewScreen(
    navController: NavController, 
    imageUri: String?, 
    flow: String,
    profileViewModel: ProfileViewModel = hiltViewModel(),
    scanViewModel: ScanViewModel = hiltViewModel()
) {
    var showNotPlantDialog by remember { mutableStateOf(false) }
    var showErrorDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var isCheckingPlant by remember { mutableStateOf(false) }
    val scanResult by scanViewModel.scanResult.collectAsState()
    
    // Handle scan result
    LaunchedEffect(scanResult) {
        if (scanResult is com.example.agrisenceai.data.model.ScanResult.NotAPlant) {
            showNotPlantDialog = true
            isCheckingPlant = false
        } else if (scanResult is com.example.agrisenceai.data.model.ScanResult.Success) {
            // Plant detected, proceed to analysis
            isCheckingPlant = false
            val disease = (scanResult as com.example.agrisenceai.data.model.ScanResult.Success).disease
            navController.navigate(Screen.Analyzing.createRoute(imageUri ?: "", disease.id)) {
                popUpTo(Screen.Scan.createRoute("diagnosis")) { inclusive = true }
            }
        } else if (scanResult is com.example.agrisenceai.data.model.ScanResult.Error) {
            isCheckingPlant = false
            errorMessage = (scanResult as com.example.agrisenceai.data.model.ScanResult.Error).message
            showErrorDialog = true
        }
    }
    
    // Not a Plant Dialog
    if (showNotPlantDialog) {
        AlertDialog(
            onDismissRequest = { 
                showNotPlantDialog = false
                scanViewModel.clearResult()
            },
            icon = {
                Icon(
                    imageVector = AgriIcons.Warning,
                    contentDescription = "Warning",
                    tint = Color(0xFFEF5350),
                    modifier = Modifier.size(48.dp)
                )
            },
            title = {
                Text(
                    text = "Not a Plant Image",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
            },
            text = {
                Text(
                    text = "The image you captured doesn't appear to be a plant. Please retake the photo with a clear view of the plant.",
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center
                )
            },
            confirmButton = {
                Button(
                    onClick = { 
                        showNotPlantDialog = false
                        scanViewModel.clearResult()
                        navController.popBackStack()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF008955))
                ) {
                    Text("Retake Photo")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { 
                        showNotPlantDialog = false
                        scanViewModel.clearResult()
                        navController.popBackStack(Screen.Home.route, inclusive = false)
                    }
                ) {
                    Text("Cancel", color = Color(0xFF90A4AE))
                }
            }
        )
    }

    // Error Dialog
    if (showErrorDialog) {
        AlertDialog(
            onDismissRequest = { 
                showErrorDialog = false
                scanViewModel.clearResult()
            },
            icon = {
                Icon(
                    imageVector = AgriIcons.Warning,
                    contentDescription = "Error",
                    tint = Color(0xFFEF5350),
                    modifier = Modifier.size(48.dp)
                )
            },
            title = {
                Text(
                    text = "Analysis Failed",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
            },
            text = {
                Text(
                    text = errorMessage,
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center
                )
            },
            confirmButton = {
                Button(
                    onClick = { 
                        showErrorDialog = false
                        scanViewModel.clearResult()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF008955))
                ) {
                    Text("OK")
                }
            }
        )
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E1F2C)) // Dark background matching user design
    ) {
        // Image in the center
        imageUri?.let { uriString ->
            Image(
                painter = rememberAsyncImagePainter(model = Uri.parse(uriString)),
                contentDescription = "Scanned Image",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 80.dp, bottom = 180.dp), // Space for top button and bottom card
                contentScale = ContentScale.Fit
            )
        }

        // Top right "X" button
        IconButton(
            onClick = { navController.popBackStack() },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(24.dp)
        ) {
            Surface(
                shape = androidx.compose.foundation.shape.CircleShape,
                color = Color.Black.copy(alpha = 0.4f),
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close",
                    tint = Color.White,
                    modifier = Modifier.padding(8.dp)
                )
            }
        }

        // Bottom white card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter),
            color = Color.White,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (flow == "profile") "Is this a good profile picture?" else "Is the image clear?",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0E1F2C),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Retake Button
                    OutlinedButton(
                        onClick = { navController.popBackStack() },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFF008955)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF008955))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Retake",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    // Confirm/Save Button
                    Button(
                        onClick = { 
                            if (flow == "profile") {
                                // Save the URI to the persistent flow
                                imageUri?.let { profileViewModel.updateProfilePicture(it) }
                                navController.popBackStack(Screen.Profile.route, inclusive = false)
                            } else {
                                // For diagnosis flow, check if it's a plant first
                                isCheckingPlant = true
                                imageUri?.let { scanViewModel.scanAndSave(it) }
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF008955)),
                        enabled = !isCheckingPlant
                    ) {
                        if (isCheckingPlant) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (flow == "profile") "Save" else "Confirm",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp)) // Extra padding for system bars
            }
        }
    }
}
