package com.example.agrisenceai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import com.example.agrisenceai.ui.theme.AgriIcons
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VendorNotificationsScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Notifications",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF374936)
                )
            )
        },
        containerColor = Color(0xFFF9FAFB)
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(top = 20.dp, bottom = 20.dp)
        ) {
            // Summary Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(Color(0xFF10B981), shape = CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = AgriIcons.Notifications,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = "4 Unread Notification s",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1B1B1B)
                            )
                            Text(
                                text = "Tap to mark as read",
                                fontSize = 13.sp,
                                color = Color(0xFF757575)
                            )
                        }
                    }
                }
            }

            // Customer Messages Section
            item {
                SectionHeader(title = "Customer Messages", badgeText = "2 new", icon = AgriIcons.Info)
            }

            item {
                NotificationItem(
                    title = "Message from Rajesh Kumar",
                    description = "Is the Neem Oil available in 5L packs? I need it for my orchard.",
                    time = "10 mins ago",
                    isUnread = true,
                    icon = AgriIcons.Info,
                    iconBgColor = Color(0xFFFFF3E0),
                    iconTint = Color(0xFFFF9800)
                )
            }

            item {
                NotificationItem(
                    title = "Message from Amit Singh",
                    description = "I've placed an order for the organic fertilizer. Please confirm.",
                    time = "45 mins ago",
                    isUnread = true,
                    icon = AgriIcons.Info,
                    iconBgColor = Color(0xFFFFF3E0),
                    iconTint = Color(0xFFFF9800)
                )
            }

            // App Updates Section
            item {
                SectionHeader(title = "App Updates", badgeText = "1 new", icon = AgriIcons.Inventory)
            }

            item {
                NotificationItem(
                    title = "New Feature: Bulk Product Upload",
                    description = "You can now upload multiple products at once using CSV import. Check the Manage",
                    time = "2 hours ago",
                    isUnread = true,
                    icon = AgriIcons.Inventory,
                    iconBgColor = Color(0xFFE3F2FD),
                    iconTint = Color(0xFF2196F3)
                )
            }

            item {
                NotificationItem(
                    title = "App Update Available",
                    description = "Version 2.1.0 is now available with improved performance and bug fixes.",
                    time = "2 days ago",
                    isUnread = false,
                    icon = AgriIcons.Inventory,
                    iconBgColor = Color(0xFFE3F2FD),
                    iconTint = Color(0xFF2196F3)
                )
            }

            // System Messages Section
            item {
                SectionHeader(title = "System Messages", badgeText = "1 new", icon = AgriIcons.ErrorCircle)
            }

            item {
                NotificationItem(
                    title = "Shop Verification Approved",
                    description = "Congratulations! Your shop has been verified. Your products are now visible to all farmers",
                    time = "1 day ago",
                    isUnread = true,
                    icon = AgriIcons.ErrorCircle,
                    iconBgColor = Color(0xFFE8F5E9),
                    iconTint = Color(0xFF4CAF50)
                )
            }

            item {
                NotificationItem(
                    title = "Monthly Sales Report Ready",
                    description = "Your sales report for October is now available for download in the Dashboard.",
                    time = "3 days ago",
                    isUnread = false,
                    icon = AgriIcons.ErrorCircle,
                    iconBgColor = Color(0xFFE8F5E9),
                    iconTint = Color(0xFF4CAF50)
                )
            }

            item {
                NotificationItem(
                    title = "New Product Inquiry",
                    description = "A farmer from Rampur has inquired about your Neem Oil product. Check your",
                    time = "5 days ago",
                    isUnread = false,
                    icon = AgriIcons.ErrorCircle,
                    iconBgColor = Color(0xFFE8F5E9),
                    iconTint = Color(0xFF4CAF50)
                )
            }
        }
    }
}

@Composable
fun SectionHeader(title: String, badgeText: String, icon: ImageVector) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color(0xFF2196F3),
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1B1B1B)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Surface(
            color = if (badgeText.contains("new")) Color(0xFFE3F2FD) else Color(0xFFF5F5F5),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = badgeText,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = if (badgeText.contains("new")) Color(0xFF2196F3) else Color(0xFF757575)
            )
        }
    }
}

@Composable
fun NotificationItem(
    title: String,
    description: String,
    time: String,
    isUnread: Boolean,
    icon: ImageVector,
    iconBgColor: Color,
    iconTint: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(iconBgColor, shape = RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1B1B1B)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = description,
                        fontSize = 13.sp,
                        color = Color(0xFF424242),
                        lineHeight = 18.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = AgriIcons.Clock,
                            contentDescription = null,
                            tint = Color(0xFF9E9E9E),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = time,
                            fontSize = 12.sp,
                            color = Color(0xFF9E9E9E)
                        )
                    }
                }
            }
            if (isUnread) {
                Box(
                    modifier = Modifier
                        .padding(top = 16.dp, end = 16.dp)
                        .size(8.dp)
                        .background(Color(0xFF00C853), shape = CircleShape)
                        .align(Alignment.TopEnd)
                )
            }
        }
    }
}
