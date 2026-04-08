package com.example.agrisenceai.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.agrisenceai.R
import com.example.agrisenceai.ui.navigation.Screen
import com.example.agrisenceai.ui.theme.AgriIcons
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.runtime.*
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource

@Composable
fun WelcomeScreen(navController: NavController) {
    var visible by remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        visible = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF1FDF7)) // Light Mint Background matching PlantGuard
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.weight(0.8f))

        // Logo Container
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(animationSpec = tween(500)) + 
                    slideInVertically(initialOffsetY = { -40 }, animationSpec = tween(500))
        ) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .background(Color(0xFFD3F8E2), shape = RoundedCornerShape(24.dp)), // Lighter Green container
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_welcome_logo),
                    contentDescription = "Logo",
                    modifier = Modifier.size(60.dp) // Adjusted size for the PNG logo
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Title
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(animationSpec = tween(500, delayMillis = 200)) + 
                    slideInVertically(initialOffsetY = { 40 }, animationSpec = tween(500, delayMillis = 200))
        ) {
            Text(
                text = "Welcome to AgriSenceAI", // Adapted title
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0E1F2C), // Dark Navy/Black
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Subtitle
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(animationSpec = tween(500, delayMillis = 400)) + 
                    slideInVertically(initialOffsetY = { 40 }, animationSpec = tween(500, delayMillis = 400))
        ) {
            Text(
                text = "Detect plant diseases instantly and get expert recommendations for treatment.",
                fontSize = 16.sp,
                color = Color(0xFF546E7A), // Blue Grey
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp),
                lineHeight = 24.sp
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        // Login as Farmer Button
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(animationSpec = tween(500, delayMillis = 600)) + 
                    slideInVertically(initialOffsetY = { 40 }, animationSpec = tween(500, delayMillis = 600))
        ) {
            Button(
                onClick = { navController.navigate(Screen.Login.route) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF008955)), // Dark Green
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Login as Farmer",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Create Account Button
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(animationSpec = tween(500, delayMillis = 700)) + 
                    slideInVertically(initialOffsetY = { 40 }, animationSpec = tween(500, delayMillis = 700))
        ) {
            OutlinedButton(
                onClick = { navController.navigate(Screen.Signup.route) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                border = BorderStroke(1.dp, Color(0xFF008955)),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF008955))
            ) {
                Text(
                    text = "Create Account",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Guest text
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(animationSpec = tween(500, delayMillis = 800))
        ) {
            TextButton(onClick = { navController.navigate(Screen.Home.route) }) {
                Text(
                    text = "Continue as Guest",
                    color = Color(0xFF546E7A),
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Shop Owner / Vendor Login
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(animationSpec = tween(500, delayMillis = 900)) + 
                    slideInVertically(initialOffsetY = { 100 }, animationSpec = tween(500, delayMillis = 900))
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Are you a shop owner?",
                    fontSize = 14.sp,
                    color = Color(0xFF90A4AE)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { navController.navigate(Screen.VendorLogin.route) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF5F5F5)), // Light Grey
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_vendor_store),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Vendor Login",
                        color = Color(0xFF37474F),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
    }
}
