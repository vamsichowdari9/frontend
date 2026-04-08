package com.example.agrisenceai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import com.example.agrisenceai.ui.theme.AgriIcons
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@Composable
fun NotificationsScreen(navController: NavController) {
    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    modifier = Modifier
                        .clickable { navController.popBackStack() }
                        .padding(8.dp),
                    tint = Color(0xFF0E1F2C)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = "Notifications",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0E1F2C)
                )
            }
        },
        containerColor = Color(0xFFF9FAFB)
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 24.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(24.dp))
                SectionHeader("App Updates")
                Spacer(modifier = Modifier.height(16.dp))
                NotificationItem(
                    title = "New Feature: Disease Tracking",
                    time = "1d",
                    icon = AgriIcons.Info, 
                    iconBgColor = Color(0xFFE8F5E9),
                    iconColor = Color(0xFF2E7D32)
                )
                Spacer(modifier = Modifier.height(12.dp))
                NotificationItem(
                    title = "App Update v2.1.0",
                    time = "2d",
                    icon = AgriIcons.Info, 
                    iconBgColor = Color(0xFFE8F5E9),
                    iconColor = Color(0xFF2E7D32)
                )
                Spacer(modifier = Modifier.height(32.dp))
            }

            item {
                SectionHeader("System Messages")
                Spacer(modifier = Modifier.height(16.dp))
                NotificationItem(
                    title = "Disease Detected: Early Blight",
                    time = "1h",
                    icon = AgriIcons.Notifications,
                    iconBgColor = Color(0xFFE8F5E9),
                    iconColor = Color(0xFF2E7D32)
                )
                Spacer(modifier = Modifier.height(12.dp))
                NotificationItem(
                    title = "Disease Detected: Powdery Mildew",
                    time = "3h",
                    icon = AgriIcons.Notifications,
                    iconBgColor = Color(0xFFE8F5E9),
                    iconColor = Color(0xFF2E7D32)
                )
                Spacer(modifier = Modifier.height(12.dp))
                NotificationItem(
                    title = "Disease Detected: Black Spot",
                    time = "1d",
                    icon = AgriIcons.Notifications,
                    iconBgColor = Color(0xFFE8F5E9),
                    iconColor = Color(0xFF2E7D32)
                )
            }
        }
    }
}

@Composable
fun SectionHeader(text: String) {
    Text(
        text = text,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF0E1F2C)
    )
}

@Composable
fun NotificationItem(
    title: String,
    time: String,
    icon: ImageVector,
    iconBgColor: Color,
    iconColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(12.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(iconBgColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF0E1F2C)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = time,
                fontSize = 12.sp,
                color = Color(0xFF546E7A)
            )
        }
    }
}
