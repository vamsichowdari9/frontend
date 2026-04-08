package com.example.agrisenceai.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.agrisenceai.data.model.Shop
import com.example.agrisenceai.ui.navigation.Screen
import com.example.agrisenceai.ui.theme.AgriIcons
import com.example.agrisenceai.ui.viewmodels.NearbyShopsUiState
import com.example.agrisenceai.ui.viewmodels.NearbyShopsViewModel
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polygon
import kotlin.math.cos

// ─── Screen ──────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NearbyShopsScreen(
    navController: NavController,
    viewModel: NearbyShopsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val shops by viewModel.filteredShops.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val userLocation by viewModel.userLocation.collectAsState()
    val context = LocalContext.current

    // Tab state: 0 = Map, 1 = List
    var selectedTab by remember { mutableIntStateOf(0) }

    // ── Runtime permissions ──────────────────────────────────────────────────
    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        hasLocationPermission = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (hasLocationPermission) viewModel.refreshShops()
    }

    LaunchedEffect(Unit) {
        if (!hasLocationPermission) {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Nearby Agri Shops",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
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
                actions = {
                    IconButton(onClick = { viewModel.refreshShops() }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF2E7D32)
                )
            )
        },
        containerColor = Color(0xFFF9FAFB)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // ── Tab Row ─────────────────────────────────────────────────────
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.White,
                contentColor = Color(0xFF2E7D32),
                indicator = { tabPositions ->
                    if (selectedTab < tabPositions.size) {
                        with(TabRowDefaults) {
                            Indicator(
                                Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                                color = Color(0xFF2E7D32)
                            )
                        }
                    }
                }
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = "Map",
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    text = { Text("Map View", fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.List,
                            contentDescription = "List",
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    text = { Text("List View", fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
                )
            }

            // ── Content ──────────────────────────────────────────────────────
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "tab_content"
            ) { tab ->
                when (tab) {
                    0 -> {
                        // MAP VIEW
                        when (uiState) {
                            is NearbyShopsUiState.Loading -> {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        CircularProgressIndicator(color = Color(0xFF2E7D32))
                                        Spacer(modifier = Modifier.height(16.dp))
                                        Text(
                                            "Finding shops near you...",
                                            color = Color(0xFF388E3C),
                                            fontSize = 14.sp
                                        )
                                    }
                                }
                            }
                            is NearbyShopsUiState.Error -> {
                                val message = (uiState as NearbyShopsUiState.Error).message
                                ErrorState(message = message, onRetry = { viewModel.refreshShops() })
                            }
                            is NearbyShopsUiState.Success -> {
                                if (userLocation != null) {
                                    NearbyShopsMapView(
                                        userLat = userLocation!!.first,
                                        userLon = userLocation!!.second,
                                        shops = shops,
                                        onShopClick = { shop ->
                                            navController.navigate(Screen.ShopDetails.createRoute(shop.id))
                                        }
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Icon(
                                                imageVector = Icons.Default.LocationOn,
                                                contentDescription = null,
                                                tint = Color.LightGray,
                                                modifier = Modifier.size(64.dp)
                                            )
                                            Spacer(modifier = Modifier.height(12.dp))
                                            Text(
                                                "Waiting for location...",
                                                color = Color.Gray,
                                                fontSize = 15.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    else -> {
                        // LIST VIEW
                        Column(modifier = Modifier.fillMaxSize()) {
                            // Search bar
                            Surface(
                                color = Color.White,
                                shadowElevation = 2.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedTextField(
                                    value = searchQuery,
                                    onValueChange = { viewModel.updateSearchQuery(it) },
                                    placeholder = { Text("Search shops...", color = Color(0xFFB0BEC5)) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                        .height(56.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        unfocusedBorderColor = Color(0xFFEEEEEE),
                                        focusedBorderColor = Color(0xFF4CAF50),
                                        focusedContainerColor = Color.White,
                                        unfocusedContainerColor = Color.White,
                                        focusedTextColor = Color.Black,
                                        unfocusedTextColor = Color.Black,
                                        cursorColor = Color.Black
                                    ),
                                    singleLine = true,
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Search,
                                            contentDescription = "Search",
                                            tint = Color(0xFFB0BEC5)
                                        )
                                    }
                                )
                            }

                            when (uiState) {
                                is NearbyShopsUiState.Loading -> {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(color = Color(0xFF4CAF50))
                                    }
                                }
                                is NearbyShopsUiState.Error -> {
                                    val message = (uiState as NearbyShopsUiState.Error).message
                                    ErrorState(message = message, onRetry = { viewModel.refreshShops() })
                                }
                                is NearbyShopsUiState.Success -> {
                                    if (shops.isEmpty()) {
                                        EmptyState(query = searchQuery)
                                    } else {
                                        LazyColumn(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(horizontal = 16.dp),
                                            verticalArrangement = Arrangement.spacedBy(16.dp),
                                            contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp)
                                        ) {
                                            items(shops, key = { it.id }) { shop ->
                                                ShopCard(shop = shop, onShopClick = {
                                                    navController.navigate(Screen.ShopDetails.createRoute(shop.id))
                                                })
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ─── OSMDroid Map View ────────────────────────────────────────────────────────

@Composable
fun NearbyShopsMapView(
    userLat: Double,
    userLon: Double,
    shops: List<Shop>,
    onShopClick: (Shop) -> Unit
) {
    val context = LocalContext.current

    // Configure osmdroid user-agent
    LaunchedEffect(Unit) {
        Configuration.getInstance().userAgentValue = context.packageName
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            factory = { ctx ->
                Configuration.getInstance().userAgentValue = ctx.packageName
                MapView(ctx).apply {
                    setTileSource(TileSourceFactory.MAPNIK)
                    setMultiTouchControls(true)
                    controller.setZoom(14.0)
                    controller.setCenter(GeoPoint(userLat, userLon))

                    // ── 5 km radius circle ────────────────────────────────
                    val radiusCircle = Polygon(this).apply {
                        val pts = mutableListOf<GeoPoint>()
                        val radiusMeters = 5000.0
                        val latRadius = Math.toDegrees(radiusMeters / 6371000.0)
                        val lonRadius = Math.toDegrees(
                            radiusMeters / (6371000.0 * cos(Math.toRadians(userLat)))
                        )
                        for (i in 0..360 step 3) {
                            val angle = Math.toRadians(i.toDouble())
                            pts.add(
                                GeoPoint(
                                    userLat + latRadius * Math.sin(angle),
                                    userLon + lonRadius * Math.cos(angle)
                                )
                            )
                        }
                        points = pts
                        fillPaint.color = android.graphics.Color.argb(30, 46, 125, 50)
                        outlinePaint.color = android.graphics.Color.argb(180, 46, 125, 50)
                        outlinePaint.strokeWidth = 3f
                    }
                    overlays.add(radiusCircle)

                    // ── User live location overlay (Blue Dot & compass) ──
                    val locationOverlay = org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay(
                        org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider(ctx),
                        this
                    )
                    locationOverlay.enableMyLocation()
                    overlays.add(locationOverlay)

                    // ── Shop markers ──────────────────────────────────────
                    shops.forEach { shop ->
                        // Parse the distance string "X.X km away" to get coords
                        // OSM shops carry their coords encoded; we use location text fallback
                        // We re-derive from what Overpass provided
                        val shopGeoPoint = parseShopGeoPoint(shop, userLat, userLon)
                        if (shopGeoPoint != null) {
                            val shopMarker = Marker(this).apply {
                                position = shopGeoPoint
                                title = shop.name
                                subDescription = shop.location + "\n" + shop.address.take(40)
                                icon = ContextCompat.getDrawable(ctx, android.R.drawable.ic_menu_mapmode)
                                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                                setOnMarkerClickListener { _, _ ->
                                    showInfoWindow()
                                    true
                                }
                            }
                            overlays.add(shopMarker)
                        }
                    }

                    invalidate()
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // ── Info card overlay ─────────────────────────────────────────────
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = Color.White,
            shadowElevation = 6.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF2E7D32).copy(alpha = 0.25f))
                )
                Text(
                    text = "Showing ${shops.size} agri shops within 5 km",
                    fontSize = 13.sp,
                    color = Color(0xFF424242),
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

/**
 * OSM shops have coords in their address field fallback as "lat, lon".
 * Vendor shops don't have coords — we skip them on the map.
 */
private fun parseShopGeoPoint(shop: Shop, fallbackLat: Double, fallbackLon: Double): GeoPoint? {
    // Try to parse address fallback "XX.XXXX, YY.YYYY"
    val coordRegex = Regex("""(-?\d+\.\d+),\s*(-?\d+\.\d+)""")
    val match = coordRegex.find(shop.address)
    if (match != null) {
        val lat = match.groupValues[1].toDoubleOrNull() ?: return null
        val lon = match.groupValues[2].toDoubleOrNull() ?: return null
        return GeoPoint(lat, lon)
    }
    // Vendor shops (vendor_xxx) don't have coords, skip the marker
    return null
}

// ─── Reused Composables ───────────────────────────────────────────────────────

@Composable
fun ErrorState(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = AgriIcons.Warning,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = Color.LightGray
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Oops!",
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = Color(0xFF0E1F2C)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = message,
            textAlign = TextAlign.Center,
            color = Color.Gray,
            fontSize = 14.sp
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("Try Again")
        }
    }
}

@Composable
fun EmptyState(query: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Search,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = Color.LightGray
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = if (query.isEmpty()) "No agri shops found nearby" else "No shops match \"$query\"",
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = Color(0xFF0E1F2C),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Try refreshing or check your internet connection.",
            textAlign = TextAlign.Center,
            color = Color.Gray,
            fontSize = 14.sp
        )
    }
}

@Composable
fun ShopCard(shop: Shop, onShopClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onShopClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Card(
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.size(64.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
                ) {
                    if (shop.imageUri != null) {
                        AsyncImage(
                            model = shop.imageUri,
                            contentDescription = "Shop Profile",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                            placeholder = painterResource(id = android.R.drawable.ic_menu_gallery),
                            error = painterResource(id = android.R.drawable.ic_menu_gallery)
                        )
                    } else {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = AgriIcons.Storefront,
                                contentDescription = null,
                                tint = Color(0xFFBDBDBD),
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = shop.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = Color(0xFF0E1F2C),
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE8F5E9)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = AgriIcons.ChevronRight,
                                contentDescription = null,
                                tint = Color(0xFF4CAF50),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    IconTextRow(icon = AgriIcons.LocationPin, text = shop.location)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = Color(0xFFF5F5F5))
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    if (shop.phone.isNotBlank()) {
                        IconTextRow(icon = AgriIcons.Phone, text = shop.phone)
                    } else {
                        Text(
                            text = shop.address.take(35) + if (shop.address.length > 35) "..." else "",
                            color = Color(0xFF757575),
                            fontSize = 13.sp
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = Color(0xFFE8F5E9)
                ) {
                    Text(
                        text = shop.productsAvailable,
                        color = Color(0xFF2E7D32),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun IconTextRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color(0xFF757575),
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = text, color = Color(0xFF757575), fontSize = 14.sp)
    }
}
