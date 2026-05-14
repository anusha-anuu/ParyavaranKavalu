package com.example.paryavarankavalu

import android.annotation.SuppressLint
import android.location.Geocoder
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun HomeScreen(navController: NavController) {

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    var reportCount by remember { mutableStateOf(0) }
    var resolvedCount by remember { mutableStateOf(0) }
    var pointsCount by remember { mutableStateOf(0) }

    val greeting = getGreeting()
    val cityName = remember { mutableStateOf("Fetching location...") }
    val context = LocalContext.current

    LaunchedEffect(Unit) {

        fetchCurrentCity(context, cityName)

        val userId = FirebaseAuthManager.currentUserId()

        if (userId != null) {
            com.google.firebase.firestore.FirebaseFirestore
                .getInstance()
                .collection("reports")
                .whereEqualTo("userId", userId)
                .addSnapshotListener { result, _ ->

                    if (result != null) {
                        reportCount = result.size()

                        resolvedCount = result.documents.count {
                            it.getString("status") == "resolved"
                        }

                        pointsCount = result.documents.sumOf {
                            it.getLong("points")?.toInt() ?: 0
                        }
                    }
                }
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "🌿 ParyavaranKavalu",
                    modifier = Modifier.padding(16.dp),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                NavigationDrawerItem(
                    label = { Text("Home") },
                    selected = false,
                    onClick = { navController.navigate("home") },
                    icon = { Icon(Icons.Default.Home, null) }
                )

                NavigationDrawerItem(
                    label = { Text("My Reports") },
                    selected = false,
                    onClick = { navController.navigate("reports") },
                    icon = { Icon(Icons.Default.List, null) }
                )

                NavigationDrawerItem(
                    label = { Text("Rewards") },
                    selected = false,
                    onClick = { navController.navigate("rewards") },
                    icon = { Icon(Icons.Default.Star, null) }
                )

                NavigationDrawerItem(
                    label = { Text("Community") },
                    selected = false,
                    onClick = { navController.navigate("community") },
                    icon = { Icon(Icons.Default.Groups, null) }
                )

                NavigationDrawerItem(
                    label = { Text("Profile") },
                    selected = false,
                    onClick = { navController.navigate("profile") },
                    icon = { Icon(Icons.Default.Person, null) }
                )

                NavigationDrawerItem(
                    label = { Text("Logout") },
                    selected = false,
                    onClick = {
                        FirebaseAuthManager.logout()
                        navController.navigate("login") {
                            popUpTo(0)
                        }
                    },
                    icon = { Icon(Icons.Default.ExitToApp, null) }
                )
            }
        }
    ) {

        Scaffold(
            bottomBar = { BottomNavigationBar(navController) },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { navController.navigate("report") },
                    containerColor = Color(0xFF0F766E)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                }
            }
        ) { padding ->

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(Color(0xFFF8FAFC))
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Icon(
                        Icons.Default.Menu,
                        contentDescription = null,
                        modifier = Modifier.clickable {
                            scope.launch { drawerState.open() }
                        }
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Icon(
                        Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = Color(0xFF2563EB)
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    Text(
                        text = cityName.value,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        maxLines = 2,
                        modifier = Modifier.weight(1f)
                    )

                    Icon(Icons.Default.Notifications, contentDescription = null)
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(145.dp),
                    shape = RoundedCornerShape(28.dp),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xFF064E3B),
                                        Color(0xFF0F766E),
                                        Color(0xFF14B8A6)


                                    )
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Column(
                            modifier = Modifier.align(Alignment.CenterStart)
                        ) {
                            Text(
                                text = greeting,
                                color = Color.White,
                                fontSize = 14.sp
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "Small actions create\nA cleaner future 🌱",
                                color = Color.White,
                                fontSize = 23.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 28.sp
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard(reportCount.toString(), "Reports", Modifier.weight(1f))
                    StatCard(resolvedCount.toString(), "Resolved", Modifier.weight(1f))
                    StatCard(pointsCount.toString(), "Points", Modifier.weight(1f))
                }

                Text(
                    text = "Quick Actions",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF111827)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ActionCard(
                        "New Report",
                        Icons.Default.CameraAlt,
                        Color(0xFF0F766E),
                        Modifier.weight(1f)
                    ) {
                        navController.navigate("report")
                    }

                    ActionCard(
                        "View Map",
                        Icons.Default.Map,
                        Color(0xFF3B82F6),
                        Modifier.weight(1f)
                    ) {
                        navController.navigate("map")
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ActionCard(
                        "My Reports",
                        Icons.Default.List,
                        Color(0xFF8B5CF6),
                        Modifier.weight(1f)
                    ) {
                        navController.navigate("reports")
                    }

                    ActionCard(
                        "Eco Karma",
                        Icons.Default.Star,
                        Color(0xFFF59E0B),
                        Modifier.weight(1f)
                    ) {
                        navController.navigate("rewards")
                    }
                }

                Text(
                    text = "Recent Activity",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF111827)
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(3.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFFDBEAFE)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Delete,
                                null,
                                tint = Color(0xFF2563EB),
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (reportCount == 0)
                                    "No reports submitted yet"
                                else
                                    "$reportCount reports submitted",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = if (resolvedCount > 0)
                                    "$resolvedCount cleaned successfully"
                                else
                                    "Waiting for cleanup verification",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }

                        AssistChip(
                            onClick = {},
                            label = {
                                Text(
                                    if (resolvedCount > 0) "Active" else "Pending"
                                )
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }
}

@Composable
fun StatCard(number: String, title: String, modifier: Modifier = Modifier) {

    Card(
        modifier = modifier.height(88.dp),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Text(
                text = number,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2563EB)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = title,
                fontSize = 12.sp,
                color = Color.Gray
            )
        }
    }
}

@Composable
fun ActionCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {

    Card(
        modifier = modifier
            .height(88.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(color),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    null,
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF111827)
            )
        }
    }
}

@Composable
fun BottomNavigationBar(navController: NavController) {

    NavigationBar {

        NavigationBarItem(
            selected = true,
            onClick = { navController.navigate("home") },
            icon = { Icon(Icons.Default.Home, null) },
            label = { Text("Home") }
        )

        NavigationBarItem(
            selected = false,
            onClick = { navController.navigate("map") },
            icon = { Icon(Icons.Default.Map, null) },
            label = { Text("Map") }
        )

        NavigationBarItem(
            selected = false,
            onClick = { navController.navigate("rewards") },
            icon = { Icon(Icons.Default.Star, null) },
            label = { Text("Rewards") }
        )

        NavigationBarItem(
            selected = false,
            onClick = { navController.navigate("profile") },
            icon = { Icon(Icons.Default.Person, null) },
            label = { Text("Profile") }
        )
    }
}

fun getGreeting(): String {

    val hour = java.util.Calendar
        .getInstance()
        .get(java.util.Calendar.HOUR_OF_DAY)

    return when (hour) {
        in 5..11 -> "🌅 Good Morning"
        in 12..16 -> "☀ Good Afternoon"
        in 17..20 -> "🌇 Good Evening"
        else -> "🌙 Good Night"
    }
}

@SuppressLint("MissingPermission")
fun fetchCurrentCity(
    context: android.content.Context,
    cityName: MutableState<String>
) {

    val fusedLocationClient =
        LocationServices.getFusedLocationProviderClient(context)

    fusedLocationClient.getCurrentLocation(
        com.google.android.gms.location.Priority.PRIORITY_HIGH_ACCURACY,
        null
    ).addOnSuccessListener { location ->

        if (location != null) {

            try {
                val geocoder = Geocoder(context, Locale.getDefault())

                val addresses =
                    geocoder.getFromLocation(
                        location.latitude,
                        location.longitude,
                        1
                    )

                if (!addresses.isNullOrEmpty()) {

                    val address = addresses[0]

                    val fullAddress = listOfNotNull(
                        address.featureName,
                        address.thoroughfare,
                        address.subLocality,
                        address.locality,
                        address.adminArea,
                        address.postalCode
                    )
                        .distinct()
                        .joinToString(", ")

                    cityName.value =
                        if (fullAddress.isNotBlank())
                            fullAddress
                        else
                            "Location Found"

                } else {
                    cityName.value = "Location Found"
                }

            } catch (e: Exception) {
                cityName.value = "Location Error"
            }

        } else {
            cityName.value = "Turn On GPS"
        }

    }.addOnFailureListener {
        cityName.value = "Location Failed"
    }
}