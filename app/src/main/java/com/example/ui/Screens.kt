package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AddressEntity
import com.example.data.CartItemEntity
import com.example.data.MenuItemEntity
import com.example.data.OrderEntity
import com.example.data.RestaurantEntity
import com.example.data.SearchResult
import com.example.ui.theme.EspressoText
import com.example.ui.theme.NexGoPrimary
import com.example.ui.theme.NexGoSecondary
import com.example.ui.theme.NexGoTertiary
import com.example.ui.theme.CleanMinimalNavBg
import com.example.ui.theme.CleanMinimalBorder
import kotlinx.coroutines.delay

@Composable
fun AppNavigation(viewModel: MainViewModel) {
    val currentRoute by viewModel.currentRoute.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()

    // Conflict Dialog
    val showConflict by viewModel.cartConflictDialogVisible.collectAsStateWithLifecycle()
    val cartRestaurant by viewModel.cartRestaurant.collectAsStateWithLifecycle()

    if (showConflict) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissCartConflict() },
            title = { Text("Replace cart?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Your cart contains items from '${cartRestaurant?.restaurantName}'. " +
                    "Would you like to discard those items and start a new order from this restaurant instead?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { viewModel.confirmClearCartAndAdd() },
                    colors = ButtonDefaults.textButtonColors(contentColor = NexGoPrimary)
                ) {
                    Text("Discard & Add", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissCartConflict() }) {
                    Text("Cancel", color = Color.Gray)
                }
            }
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (shouldShowBottomBar(currentRoute)) {
                BottomNavigationBar(
                    currentRoute = currentRoute,
                    onNavigate = { viewModel.navigateTo(it) },
                    cartItemsCount = viewModel.cartItems.collectAsStateWithLifecycle().value.sumOf { it.quantity }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (currentRoute) {
                "splash" -> SplashScreen(viewModel)
                "location_permission" -> LocationPermissionScreen(viewModel)
                "login" -> LoginScreen(viewModel)
                "otp_verification" -> OtpVerificationScreen(viewModel)
                "home" -> HomeScreen(viewModel)
                "search" -> SearchScreen(viewModel)
                "restaurant_details" -> RestaurantDetailsScreen(viewModel)
                "cart" -> CartScreen(viewModel)
                "address_selection" -> AddressSelectionScreen(viewModel)
                "add_address" -> AddAddressScreen(viewModel)
                "checkout" -> CheckoutScreen(viewModel)
                "payment" -> PaymentScreen(viewModel)
                "order_confirmation" -> OrderConfirmationScreen(viewModel)
                "order_tracking" -> OrderTrackingScreen(viewModel)
                "order_history" -> OrderHistoryScreen(viewModel)
                "rating_review" -> RatingReviewScreen(viewModel)
                "profile" -> ProfileScreen(viewModel)
                "help_support" -> HelpSupportScreen(viewModel)
                "coupon_selection" -> CouponSelectionScreen(viewModel)
                else -> HomeScreen(viewModel)
            }
        }
    }
}

private fun shouldShowBottomBar(route: String): Boolean {
    return route in listOf("home", "search", "order_history", "profile")
}

// 4. BOTTOM NAVIGATION
@Composable
fun BottomNavigationBar(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    cartItemsCount: Int
) {
    NavigationBar(
        tonalElevation = 0.dp,
        containerColor = CleanMinimalNavBg,
        windowInsets = WindowInsets.navigationBars
    ) {
        NavigationBarItem(
            selected = currentRoute == "home",
            onClick = { onNavigate("home") },
            label = { Text("Home", fontSize = 11.sp, fontWeight = if (currentRoute == "home") FontWeight.Bold else FontWeight.Medium) },
            icon = {
                Icon(
                    imageVector = if (currentRoute == "home") Icons.Filled.Home else Icons.Outlined.Home,
                    contentDescription = "Home"
                )
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = NexGoPrimary,
                selectedTextColor = NexGoPrimary,
                unselectedIconColor = Color(0xFF49454F),
                unselectedTextColor = Color(0xFF49454F),
                indicatorColor = NexGoTertiary
            ),
            modifier = Modifier.testTag("nav_home")
        )

        NavigationBarItem(
            selected = currentRoute == "search",
            onClick = { onNavigate("search") },
            label = { Text("Search", fontSize = 11.sp, fontWeight = if (currentRoute == "search") FontWeight.Bold else FontWeight.Medium) },
            icon = {
                Icon(
                    imageVector = if (currentRoute == "search") Icons.Filled.Search else Icons.Outlined.Search,
                    contentDescription = "Search"
                )
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = NexGoPrimary,
                selectedTextColor = NexGoPrimary,
                unselectedIconColor = Color(0xFF49454F),
                unselectedTextColor = Color(0xFF49454F),
                indicatorColor = NexGoTertiary
            ),
            modifier = Modifier.testTag("nav_search")
        )

        NavigationBarItem(
            selected = currentRoute == "order_history" || currentRoute == "order_tracking",
            onClick = { onNavigate("order_history") },
            label = { Text("Orders", fontSize = 11.sp, fontWeight = if (currentRoute == "order_history") FontWeight.Bold else FontWeight.Medium) },
            icon = {
                BadgedBox(
                    badge = {
                        if (cartItemsCount > 0) {
                            Badge(containerColor = NexGoPrimary) {
                                Text("$cartItemsCount", color = Color.White)
                            }
                        }
                    }
                ) {
                    Icon(
                        imageVector = if (currentRoute == "order_history") Icons.AutoMirrored.Filled.List else Icons.AutoMirrored.Filled.List,
                        contentDescription = "Orders"
                    )
                }
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = NexGoPrimary,
                selectedTextColor = NexGoPrimary,
                unselectedIconColor = Color(0xFF49454F),
                unselectedTextColor = Color(0xFF49454F),
                indicatorColor = NexGoTertiary
            ),
            modifier = Modifier.testTag("nav_orders")
        )

        NavigationBarItem(
            selected = currentRoute == "profile",
            onClick = { onNavigate("profile") },
            label = { Text("Profile", fontSize = 11.sp, fontWeight = if (currentRoute == "profile") FontWeight.Bold else FontWeight.Medium) },
            icon = {
                Icon(
                    imageVector = if (currentRoute == "profile") Icons.Filled.Person else Icons.Outlined.Person,
                    contentDescription = "Profile"
                )
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = NexGoPrimary,
                selectedTextColor = NexGoPrimary,
                unselectedIconColor = Color(0xFF49454F),
                unselectedTextColor = Color(0xFF49454F),
                indicatorColor = NexGoTertiary
            ),
            modifier = Modifier.testTag("nav_profile")
        )
    }
}

// 5. SCREEN 1 - SPLASH SCREEN
@Composable
fun SplashScreen(viewModel: MainViewModel) {
    val scale = remember { Animatable(0.5f) }
    val user by viewModel.currentUser.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        scale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
        // Automatic navigation delay
        delay(2000L)
        if (user?.isLoggedIn == true) {
            viewModel.navigateTo("home")
        } else {
            viewModel.navigateTo("login")
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFE64A19),
                        Color(0xFFFF7043),
                        Color(0xFFFFAB91)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            // Styled Premium NexGo Brand Emblem
            Card(
                shape = CircleShape,
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
                modifier = Modifier
                    .size(130.dp)
                    .clip(CircleShape)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Text(
                        text = "NG",
                        fontSize = 52.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFE64A19),
                        modifier = Modifier.testTag("splash_logo")
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "NexGo",
                fontSize = 44.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Your local food, delivered.",
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White.copy(alpha = 0.9f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(48.dp))

            CircularProgressIndicator(
                color = Color.White,
                strokeWidth = 3.dp,
                modifier = Modifier.size(32.dp)
            )

            Spacer(modifier = Modifier.height(40.dp))

            // Skip/Proceed Button to prevent any emulator locking
            Button(
                onClick = {
                    if (user?.isLoggedIn == true) viewModel.navigateTo("home")
                    else viewModel.navigateTo("login")
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.25f)),
                shape = RoundedCornerShape(24.dp)
            ) {
                Text("Get Started", color = Color.White, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

// 6. SCREEN 2 - LOCATION PERMISSION
@Composable
fun LocationPermissionScreen(viewModel: MainViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Card(
            shape = CircleShape,
            colors = CardDefaults.cardColors(containerColor = NexGoPrimary.copy(alpha = 0.08f)),
            modifier = Modifier.size(110.dp)
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = "Location Pin",
                    tint = NexGoPrimary,
                    modifier = Modifier.size(56.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Where should we deliver your food?",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "NexGo delivers authentic cuisine in Kankavli within 2-3 km range. Share your location to browse local thalis, desserts, and fast food.",
            fontSize = 14.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp
        )

        Spacer(modifier = Modifier.height(40.dp))

        Button(
            onClick = { viewModel.useCurrentLocationMock() },
            colors = ButtonDefaults.buttonColors(containerColor = NexGoPrimary),
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("btn_current_location")
        ) {
            Icon(Icons.Filled.MyLocation, contentDescription = "Current location")
            Spacer(modifier = Modifier.width(10.dp))
            Text("Use current location", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = { viewModel.navigateTo("add_address") },
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = NexGoPrimary),
            border = BorderStroke(1.5.dp, NexGoPrimary),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("btn_manual_location")
        ) {
            Text("Enter location manually", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

// 7. SCREEN 3 - LOGIN SCREEN
@Composable
fun LoginScreen(viewModel: MainViewModel) {
    var phoneInput by remember { mutableStateOf("") }
    var nameInput by remember { mutableStateOf("") }
    var inputError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Welcome to NexGo",
            fontSize = 32.sp,
            fontWeight = FontWeight.ExtraBold,
            color = NexGoPrimary
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Delicious food from Kankavli, delivered fresh.",
            fontSize = 16.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(36.dp))

        Text("Full Name", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = nameInput,
            onValueChange = { nameInput = it },
            placeholder = { Text("e.g. Piyush Shinde") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_name"),
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null, tint = NexGoPrimary) }
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text("Mobile Number", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = phoneInput,
            onValueChange = {
                if (it.all { char -> char.isDigit() } && it.length <= 10) {
                    phoneInput = it
                    inputError = null
                }
            },
            placeholder = { Text("98765 43210") },
            prefix = { Text("+91 ", fontWeight = FontWeight.Bold) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_phone"),
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null, tint = NexGoPrimary) }
        )

        if (inputError != null) {
            Text(
                text = inputError!!,
                color = MaterialTheme.colorScheme.error,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 6.dp)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                if (nameInput.trim().isEmpty()) {
                    inputError = "Please enter your name"
                } else if (phoneInput.length < 10) {
                    inputError = "Please enter a valid 10-digit mobile number"
                } else {
                    viewModel.requestOtp(phoneInput)
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = NexGoPrimary),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("btn_login_continue")
        ) {
            Text("Continue", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

// 8. SCREEN 4 - OTP VERIFICATION
@Composable
fun OtpVerificationScreen(viewModel: MainViewModel) {
    var otpInput by remember { mutableStateOf("") }
    val otpError by viewModel.otpError.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center
    ) {
        IconButton(
            onClick = { viewModel.navigateTo("login") },
            modifier = Modifier.padding(bottom = 24.dp)
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NexGoPrimary)
        }

        Text(
            text = "Verify Mobile Number",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "We have sent a 6-digit OTP code to +91 ${viewModel.tempPhone}",
            fontSize = 15.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(36.dp))

        Text("Enter OTP Code", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = otpInput,
            onValueChange = {
                if (it.all { char -> char.isDigit() } && it.length <= 6) {
                    otpInput = it
                }
            },
            placeholder = { Text("123456") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_otp"),
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = NexGoPrimary) }
        )

        if (otpError != null) {
            Text(
                text = otpError!!,
                color = MaterialTheme.colorScheme.error,
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 6.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.cardColors(containerColor = NexGoTertiary.copy(alpha = 0.08f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Info, contentDescription = null, tint = NexGoTertiary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Demo Key: Enter 123456 or any 6 digits to verify instantly.",
                    fontSize = 12.sp,
                    color = NexGoTertiary,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = { viewModel.verifyOtp(otpInput) },
            colors = ButtonDefaults.buttonColors(containerColor = NexGoPrimary),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("btn_verify_otp")
        ) {
            Text("Verify & Proceed", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = { viewModel.navigateTo("login") }) {
                Text("Change Number", color = Color.Gray, fontSize = 14.sp)
            }
            TextButton(onClick = {
                otpInput = "123456"
                ToastHelper.show(context, "OTP Sent Again! Enter 123456.")
            }) {
                Text("Resend OTP", color = NexGoPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// 9. SCREEN 5 - HOME SCREEN
@Composable
fun HomeScreen(viewModel: MainViewModel) {
    val activeAddress by viewModel.activeAddress.collectAsStateWithLifecycle()
    val restaurants by viewModel.restaurants.collectAsStateWithLifecycle()
    val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
    
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
    ) {
        // Location & Profile Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { viewModel.navigateTo("address_selection") }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.LocationOn, contentDescription = null, tint = NexGoPrimary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Deliver to", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
                    Icon(Icons.Filled.ArrowDropDown, contentDescription = null, tint = Color.Gray)
                }
                Text(
                    text = activeAddress?.addressLine ?: "Select Delivery Location",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = { viewModel.navigateTo("profile") },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(NexGoPrimary.copy(alpha = 0.12f))
                    .testTag("btn_home_profile")
            ) {
                Icon(Icons.Filled.Person, contentDescription = "Profile", tint = NexGoPrimary)
            }
        }

        // Search Bar Hero Clickable
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f)), RoundedCornerShape(16.dp))
                .clickable { viewModel.navigateTo("search") }
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Search, contentDescription = null, tint = Color.Gray)
                Spacer(modifier = Modifier.width(10.dp))
                Text("Search for thalis, biryani, or restaurants", color = Color.Gray, fontSize = 14.sp)
            }
        }

        // Offers Promo Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = NexGoPrimary),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "WELCOME50 Applied!",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Get flat ₹50 OFF on thalis, burgers & meals from local Kankavli outlets.",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                }
                Text(
                    text = "50%\nOFF",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Categories Grid Heading
        SectionHeader(title = "Categories", onAction = {})

        // Categories list
        val categories = listOf(
            CategoryItem("Malvani", "🐟"),
            CategoryItem("Biryani", "🍗"),
            CategoryItem("Bakery", "🍰"),
            CategoryItem("Desserts", "🍦"),
            CategoryItem("Fast Food", "🍔"),
            CategoryItem("Beverages", "🍹"),
            CategoryItem("South Indian", "🥞")
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(bottom = 16.dp)
        ) {
            items(categories) { cat ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable {
                        viewModel.navigateTo("search")
                        viewModel.updateSearchQuery(cat.name)
                    }
                ) {
                    Card(
                        shape = CircleShape,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f)),
                        modifier = Modifier.size(64.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                            Text(cat.emoji, fontSize = 28.sp)
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(cat.name, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = EspressoText)
                }
            }
        }

        // Restaurant Section - Popular Near You
        SectionHeader(title = "Popular Near You in Kankavli", onAction = {})

        if (restaurants.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = NexGoPrimary)
            }
        } else {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                restaurants.forEach { rest ->
                    RestaurantCard(restaurant = rest, onClick = { viewModel.selectRestaurant(rest.id) })
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

data class CategoryItem(val name: String, val emoji: String)

@Composable
fun SectionHeader(title: String, onAction: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            color = EspressoText
        )
    }
}

@Composable
fun RestaurantCard(restaurant: RestaurantEntity, onClick: () -> Unit) {
    val parsedColor = remember(restaurant.themeColorHex) {
        try {
            Color(android.graphics.Color.parseColor(restaurant.themeColorHex))
        } catch (e: Exception) {
            NexGoPrimary
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("restaurant_card_${restaurant.id}"),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            // Visual Banner Area with Theme Accent & Large Emoji
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(parsedColor, parsedColor.copy(alpha = 0.6f))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(restaurant.coverEmoji, fontSize = 64.sp)
                if (restaurant.offerBadge.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp)
                            .background(NexGoSecondary, RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = restaurant.offerBadge,
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = restaurant.name,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = EspressoText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .background(Color(0xFFE8F5E9), RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Icon(Icons.Filled.Star, contentDescription = null, tint = Color(0xFF4CAF50), modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "${restaurant.rating}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2E7D32)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = restaurant.cuisine,
                    fontSize = 13.sp,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(10.dp))

                HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f))

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.AccessTime, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(restaurant.deliveryTime, fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.DirectionsBike, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(restaurant.distance, fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.AccountBalanceWallet, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (restaurant.deliveryFee == 0.0) "Free Delivery" else "₹${restaurant.deliveryFee.toInt()} Del. Fee",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

// 10. SCREEN 6 - SEARCH SCREEN
@Composable
fun SearchScreen(viewModel: MainViewModel) {
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val isSearching by viewModel.isSearching.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 12.dp)
    ) {
        // Search bar input
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.updateSearchQuery(it) },
            placeholder = { Text("Search thalis, Biryani, burgers, restaurants...") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .testTag("search_input"),
            shape = RoundedCornerShape(16.dp),
            singleLine = true,
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                        Icon(Icons.Filled.Clear, contentDescription = "Clear")
                    }
                } else {
                    Icon(Icons.Filled.Search, contentDescription = null)
                }
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (isSearching) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = NexGoPrimary)
            }
        } else if (searchQuery.trim().isEmpty()) {
            // Recommendation chips
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text("Popular Searches", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf("Thali", "Biryani", "Burger", "Sai Krupa").forEach { term ->
                        SuggestionChip(
                            onClick = { viewModel.updateSearchQuery(term) },
                            label = { Text(term) }
                        )
                    }
                }
            }
        } else if (searchResults.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(40.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Filled.SearchOff, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color.LightGray)
                Spacer(modifier = Modifier.height(12.dp))
                Text("No matching food or restaurants found.", fontWeight = FontWeight.Bold, color = Color.Gray, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Try searching for Malvani, Thali, Biryani, or Pastry.", color = Color.Gray, textAlign = TextAlign.Center, fontSize = 13.sp)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(searchResults) { result ->
                    when (result) {
                        is SearchResult.RestaurantMatch -> {
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f)),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.selectRestaurant(result.restaurant.id) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(result.restaurant.coverEmoji, fontSize = 28.sp)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(result.restaurant.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        Text(result.restaurant.cuisine, fontSize = 12.sp, color = Color.Gray)
                                    }
                                }
                            }
                        }
                        is SearchResult.MenuItemMatch -> {
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f)),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(54.dp)
                                            .background(NexGoPrimary.copy(alpha = 0.08f), RoundedCornerShape(8.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(if (result.menuItem.isVeg) "🟢" else "🔴", fontSize = 14.sp)
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(result.menuItem.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Text("from ${result.restaurant.name}", fontSize = 11.sp, color = NexGoPrimary)
                                        Text("₹${result.menuItem.price.toInt()}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = EspressoText)
                                    }
                                    Button(
                                        onClick = {
                                            viewModel.selectRestaurant(result.restaurant.id)
                                            viewModel.addToCart(result.menuItem)
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = NexGoPrimary),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text("Add", fontSize = 12.sp)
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

// 11. SCREEN 7 - RESTAURANT DETAILS / MENU
@Composable
fun RestaurantDetailsScreen(viewModel: MainViewModel) {
    val restaurant by viewModel.selectedRestaurant.collectAsStateWithLifecycle()
    val menuItems by viewModel.selectedRestaurantMenu.collectAsStateWithLifecycle()
    val context = LocalContext.current

    if (restaurant == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = NexGoPrimary)
        }
        return
    }

    val themeColor = remember(restaurant?.themeColorHex) {
        try {
            Color(android.graphics.Color.parseColor(restaurant?.themeColorHex))
        } catch (e: Exception) {
            NexGoPrimary
        }
    }

    // Customization Sheet State
    var selectedItemForCustomization by remember { mutableStateOf<MenuItemEntity?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        // Simple Sticky Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.navigateTo("home") }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = EspressoText)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(restaurant!!.name, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = EspressoText)
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // Restaurant visual profile hero
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(restaurant!!.coverEmoji, fontSize = 44.sp)
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text(restaurant!!.name, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = EspressoText)
                                Text(restaurant!!.cuisine, fontSize = 13.sp, color = Color.Gray)
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f))
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Del. Time", fontSize = 11.sp, color = Color.Gray)
                                Text(restaurant!!.deliveryTime, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                            Column {
                                Text("Distance", fontSize = 11.sp, color = Color.Gray)
                                Text(restaurant!!.distance, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                            Column {
                                Text("Rating", fontSize = 11.sp, color = Color.Gray)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Star, contentDescription = null, tint = NexGoPrimary, modifier = Modifier.size(13.dp))
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text("${restaurant!!.rating}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Menu Items",
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp,
                    color = EspressoText,
                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 12.dp)
                )
            }

            if (menuItems.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().height(140.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = NexGoPrimary)
                    }
                }
            } else {
                items(menuItems) { dish ->
                    FoodItemCard(
                        dish = dish,
                        onAddClick = {
                            if (dish.hasCustomization) {
                                selectedItemForCustomization = dish
                            } else {
                                viewModel.addToCart(dish)
                                ToastHelper.show(context, "'${dish.name}' added to cart!")
                            }
                        }
                    )
                }
            }
        }
    }

    // Customization Dialog Sheet
    if (selectedItemForCustomization != null) {
        CustomizationDialog(
            dish = selectedItemForCustomization!!,
            onDismiss = { selectedItemForCustomization = null },
            onConfirmAdd = { extraOption, extraPrice ->
                viewModel.addToCart(
                    item = selectedItemForCustomization!!,
                    customizations = extraOption
                )
                selectedItemForCustomization = null
                ToastHelper.show(context, "Added Customized Item!")
            }
        )
    }
}

@Composable
fun FoodItemCard(dish: MenuItemEntity, onAddClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .testTag("food_card_${dish.id}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (dish.isVeg) "🟢 Veg" else "🔴 Non-Veg", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (dish.isVeg) Color(0xFF2E7D32) else Color(0xFFC62828))
                    if (dish.hasCustomization) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .background(Color(0xFFE0F7FA), RoundedCornerShape(4.dp))
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        ) {
                            Text("Customizable", fontSize = 8.sp, color = Color(0xFF006064), fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(dish.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = EspressoText)
                Spacer(modifier = Modifier.height(2.dp))
                Text("₹${dish.price.toInt()}", fontWeight = FontWeight.Black, fontSize = 14.sp, color = NexGoPrimary)
                Spacer(modifier = Modifier.height(6.dp))
                Text(dish.description, fontSize = 12.sp, color = Color.Gray, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }

            Spacer(modifier = Modifier.width(16.dp))

            Button(
                onClick = onAddClick,
                colors = ButtonDefaults.buttonColors(containerColor = NexGoPrimary),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                modifier = Modifier.testTag("btn_add_food_${dish.id}")
            ) {
                Text("+ Add", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
    }
}

@Composable
fun CustomizationDialog(
    dish: MenuItemEntity,
    onDismiss: () -> Unit,
    onConfirmAdd: (String, Double) -> Unit
) {
    var selectedOptionIndex by remember { mutableStateOf(0) }
    // Parse customization options "Half:₹0,Full:₹80"
    val optionsList = remember(dish.customizationOptions) {
        dish.customizationOptions.split(",").map {
            val parts = it.split(":")
            val name = parts[0]
            val price = parts[1].replace("₹", "").toDoubleOrNull() ?: 0.0
            CustomOption(name, price)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Customize '${dish.name}'", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
        text = {
            Column {
                Text("Select portion size:", fontWeight = FontWeight.Medium, fontSize = 13.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(10.dp))
                optionsList.forEachIndexed { index, option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedOptionIndex = index }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedOptionIndex == index,
                            onClick = { selectedOptionIndex = index },
                            colors = RadioButtonDefaults.colors(selectedColor = NexGoPrimary)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(option.name, modifier = Modifier.weight(1f))
                        Text("+ ₹${option.price.toInt()}", fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val option = optionsList[selectedOptionIndex]
                    onConfirmAdd(option.name, option.price)
                },
                colors = ButtonDefaults.buttonColors(containerColor = NexGoPrimary)
            ) {
                Text("Add to Cart")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color.Gray)
            }
        }
    )
}

data class CustomOption(val name: String, val price: Double)

// 12. SCREEN 8 - CART SCREEN
@Composable
fun CartScreen(viewModel: MainViewModel) {
    val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
    val subtotal by viewModel.cartSubtotal.collectAsStateWithLifecycle()
    val deliveryFee by viewModel.deliveryFee.collectAsStateWithLifecycle()
    val discount by viewModel.discountAmount.collectAsStateWithLifecycle()
    val grandTotal by viewModel.grandTotal.collectAsStateWithLifecycle()
    val appliedCoupon by viewModel.appliedCoupon.collectAsStateWithLifecycle()
    val activeAddress by viewModel.activeAddress.collectAsStateWithLifecycle()

    var instructionsInput by remember { mutableStateOf("") }

    if (cartItems.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Outlined.ShoppingCart, contentDescription = null, modifier = Modifier.size(80.dp), tint = Color.LightGray)
            Spacer(modifier = Modifier.height(16.dp))
            Text("Your cart is empty!", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(modifier = Modifier.height(6.dp))
            Text("Browse Kankavli's best restaurants and add hot food.", color = Color.Gray, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = { viewModel.navigateTo("home") },
                colors = ButtonDefaults.buttonColors(containerColor = NexGoPrimary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Browse Restaurants")
            }
        }
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.navigateTo("home") }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("My Cart", fontWeight = FontWeight.Bold, fontSize = 20.sp)
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Active restaurant indicator
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = NexGoPrimary.copy(alpha = 0.05f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Store, contentDescription = null, tint = NexGoPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Ordering from: ${cartItems.first().restaurantName}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = EspressoText
                        )
                    }
                }
            }

            // List of cart items
            items(cartItems) { item ->
                CartRow(item = item, onAdd = { viewModel.updateCartQuantity(item.id, 1) }, onRemove = { viewModel.updateCartQuantity(item.id, -1) })
            }

            // Coupon trigger
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.4f)),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(
                        modifier = Modifier
                            .clickable { viewModel.navigateTo("coupon_selection") }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Discount, contentDescription = null, tint = NexGoTertiary)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (appliedCoupon != null) "Coupon '${appliedCoupon!!.code}' Applied!" else "Apply Coupon / Offers",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = if (appliedCoupon != null) NexGoTertiary else EspressoText
                            )
                            Text(
                                text = if (appliedCoupon != null) appliedCoupon!!.description else "Unlock extra savings on thalis & thali combos.",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                        if (appliedCoupon != null) {
                            TextButton(onClick = { viewModel.removeCoupon() }) {
                                Text("Remove", color = Color.Red, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = null, tint = Color.Gray)
                        }
                    }
                }
            }

            // Delivery instructions
            item {
                Text("Delivery Instructions", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = instructionsInput,
                    onValueChange = { instructionsInput = it },
                    placeholder = { Text("e.g. Leave at gate, ring doorbell, etc.") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            // Delivery address selected
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Deliver to", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    TextButton(onClick = { viewModel.navigateTo("address_selection") }) {
                        Text("Change", color = NexGoPrimary, fontWeight = FontWeight.Bold)
                    }
                }
                Card(
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Home, contentDescription = null, tint = NexGoPrimary)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(activeAddress?.label ?: "No Address Selected", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(activeAddress?.addressLine ?: "Please add/select a delivery address", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                }
            }

            // Detailed Bill Receipt
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Bill Summary", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = EspressoText)
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Item Subtotal", fontSize = 13.sp, color = Color.Gray)
                            Text("₹${subtotal.toInt()}", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Delivery Fee", fontSize = 13.sp, color = Color.Gray)
                            Text("₹${deliveryFee.toInt()}", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                        if (discount > 0.0) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Coupon Discount", fontSize = 13.sp, color = NexGoTertiary)
                                Text("- ₹${discount.toInt()}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = NexGoTertiary)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f))
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Grand Total", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = EspressoText)
                            Text("₹${grandTotal.toInt()}", fontSize = 18.sp, fontWeight = FontWeight.Black, color = NexGoPrimary)
                        }
                    }
                }
            }

            // Place Order Button
            item {
                Button(
                    onClick = {
                        if (activeAddress == null) {
                            viewModel.navigateTo("address_selection")
                        } else {
                            viewModel.navigateTo("checkout")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NexGoPrimary),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("btn_cart_checkout")
                ) {
                    Text(
                        text = "Place Order • ₹${grandTotal.toInt()}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun CartRow(item: CartItemEntity, onAdd: () -> Unit, onRemove: () -> Unit) {
    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(item.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                if (item.customizations.isNotEmpty()) {
                    Text("(${item.customizations})", fontSize = 11.sp, color = Color.Gray)
                }
                Text("₹${item.price.toInt()}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = NexGoPrimary)
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .background(NexGoPrimary.copy(alpha = 0.08f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                IconButton(onClick = onRemove, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Filled.Remove, contentDescription = "Decrease", tint = NexGoPrimary, modifier = Modifier.size(16.dp))
                }
                Text("${item.quantity}", fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.padding(horizontal = 8.dp))
                IconButton(onClick = onAdd, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Filled.Add, contentDescription = "Increase", tint = NexGoPrimary, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

// 13. SCREEN 9 - ADDRESS SELECTION
@Composable
fun AddressSelectionScreen(viewModel: MainViewModel) {
    val addresses by viewModel.savedAddresses.collectAsStateWithLifecycle()
    val activeAddressId by viewModel.selectedAddressId.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.navigateTo("cart") }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("Select Address", fontWeight = FontWeight.Bold, fontSize = 20.sp)
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (addresses.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Filled.Map, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color.LightGray)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("No saved addresses", fontWeight = FontWeight.Bold)
                        Text("Add an address below to place order.", color = Color.Gray, fontSize = 12.sp)
                    }
                }
            } else {
                items(addresses) { address ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.selectAddress(address.id) }
                            .testTag("address_card_${address.id}"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            1.5.dp,
                            if (activeAddressId == address.id) NexGoPrimary else Color.LightGray.copy(alpha = 0.25f)
                        ),
                        colors = CardDefaults.cardColors(
                            containerColor = if (activeAddressId == address.id) NexGoPrimary.copy(alpha = 0.03f) else MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = when (address.label.lowercase()) {
                                    "home" -> Icons.Filled.Home
                                    "work" -> Icons.Filled.Work
                                    else -> Icons.Filled.Place
                                },
                                contentDescription = null,
                                tint = if (activeAddressId == address.id) NexGoPrimary else Color.Gray
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(address.label, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(address.addressLine, fontSize = 12.sp, color = Color.Gray)
                                Text("Ph: ${address.phone}", fontSize = 11.sp, color = Color.Gray)
                            }
                            IconButton(onClick = { viewModel.deleteAddress(address.id) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = Color.LightGray)
                            }
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = { viewModel.navigateTo("add_address") },
                    colors = ButtonDefaults.buttonColors(containerColor = NexGoTertiary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("btn_add_address")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Add New Address")
                }
            }
        }
    }
}

// 14. SCREEN 10 - ADD ADDRESS
@Composable
fun AddAddressScreen(viewModel: MainViewModel) {
    var labelInput by remember { mutableStateOf("Home") }
    var addressLineInput by remember { mutableStateOf("") }
    var landmarkInput by remember { mutableStateOf("") }
    var phoneInput by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.navigateTo("address_selection") }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("Add Delivery Address", fontWeight = FontWeight.Bold, fontSize = 20.sp)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Select Address Label", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                listOf("Home", "Work", "Other").forEach { label ->
                    FilterChip(
                        selected = labelInput == label,
                        onClick = { labelInput = label },
                        label = { Text(label) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Text("Address Details", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            OutlinedTextField(
                value = addressLineInput,
                onValueChange = { addressLineInput = it },
                placeholder = { Text("e.g. Row House 4, Sai Garden, Kankavli") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_address_line"),
                shape = RoundedCornerShape(10.dp)
            )

            Text("Landmark (Optional)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            OutlinedTextField(
                value = landmarkInput,
                onValueChange = { landmarkInput = it },
                placeholder = { Text("e.g. Opposite Sai Baba Mandir") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            )

            Text("Contact Phone for Delivery", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            OutlinedTextField(
                value = phoneInput,
                onValueChange = { phoneInput = it },
                placeholder = { Text("e.g. 9876543210") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_address_phone"),
                shape = RoundedCornerShape(10.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
            )

            if (errorMsg != null) {
                Text(errorMsg!!, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (addressLineInput.trim().isEmpty()) {
                        errorMsg = "Please enter an address line"
                    } else if (phoneInput.trim().isEmpty()) {
                        errorMsg = "Please enter a valid phone number"
                    } else {
                        viewModel.addAddress(labelInput, addressLineInput, landmarkInput, phoneInput)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = NexGoPrimary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("btn_save_address")
            ) {
                Text("Save Address", fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

// 15. SCREEN 11 - CHECKOUT SCREEN
@Composable
fun CheckoutScreen(viewModel: MainViewModel) {
    val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
    val activeAddress by viewModel.activeAddress.collectAsStateWithLifecycle()
    val grandTotal by viewModel.grandTotal.collectAsStateWithLifecycle()

    var selectedPaymentIndex by remember { mutableStateOf(0) }
    val paymentOptions = listOf("UPI (PhonePe, GPay)", "Cash on Delivery (COD)", "Credit/Debit Card")

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.navigateTo("cart") }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("Checkout", fontWeight = FontWeight.Bold, fontSize = 20.sp)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text("1. Confirm Address", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Card(
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.LocationOn, contentDescription = null, tint = NexGoPrimary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(activeAddress?.label ?: "No Address Selected", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(activeAddress?.addressLine ?: "Kankavli, Maharashtra", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }

            Text("2. Payment Method", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Card(
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    paymentOptions.forEachIndexed { index, option ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedPaymentIndex = index }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedPaymentIndex == index,
                                onClick = { selectedPaymentIndex = index },
                                colors = RadioButtonDefaults.colors(selectedColor = NexGoPrimary)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(option, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { viewModel.navigateTo("payment") },
                colors = ButtonDefaults.buttonColors(containerColor = NexGoPrimary),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("btn_pay")
            ) {
                Text("Confirm & Pay • ₹${grandTotal.toInt()}", fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

// 16. SCREEN 12 - SIMULATED PAYMENT SCREEN
@Composable
fun PaymentScreen(viewModel: MainViewModel) {
    val grandTotal by viewModel.grandTotal.collectAsStateWithLifecycle()
    var paymentStage by remember { mutableStateOf("Contacting payment gateway...") }

    LaunchedEffect(Unit) {
        delay(1500)
        paymentStage = "Securing transaction with bank..."
        delay(1500)
        paymentStage = "Verifying payment confirmation..."
        delay(1000)
        viewModel.placeOrder()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(
            color = NexGoPrimary,
            strokeWidth = 4.dp,
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text("Processing Payment", fontWeight = FontWeight.Black, fontSize = 22.sp, color = EspressoText)
        Spacer(modifier = Modifier.height(6.dp))
        Text("₹${grandTotal.toInt()}", fontWeight = FontWeight.Bold, fontSize = 28.sp, color = NexGoPrimary)
        Spacer(modifier = Modifier.height(24.dp))
        Text(paymentStage, color = Color.Gray, fontSize = 14.sp, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(12.dp))
        Text("Please do not close the application or press back.", color = Color.LightGray, fontSize = 11.sp, textAlign = TextAlign.Center)
    }
}

// 17. SCREEN 13 - ORDER CONFIRMATION
@Composable
fun OrderConfirmationScreen(viewModel: MainViewModel) {
    val orderId by viewModel.activeTrackingOrderId.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Card(
            shape = CircleShape,
            colors = CardDefaults.cardColors(containerColor = NexGoTertiary.copy(alpha = 0.08f)),
            modifier = Modifier.size(120.dp)
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = NexGoTertiary, modifier = Modifier.size(72.dp))
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text("Order Confirmed!", fontWeight = FontWeight.Black, fontSize = 28.sp, color = EspressoText)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Your food order is successfully placed at the restaurant.", color = Color.Gray, fontSize = 14.sp, textAlign = TextAlign.Center)

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = Color.LightGray.copy(alpha = 0.15f)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("ORDER ID", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                Text(orderId ?: "NX1024", fontSize = 22.sp, fontWeight = FontWeight.Black, color = EspressoText)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Estimated Delivery Time", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                Text("25 - 35 min", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = NexGoPrimary)
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        Button(
            onClick = { viewModel.navigateTo("order_tracking") },
            colors = ButtonDefaults.buttonColors(containerColor = NexGoPrimary),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("btn_track_order")
        ) {
            Text("Track Live Order", fontWeight = FontWeight.Bold, color = Color.White)
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = { viewModel.navigateTo("home") },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = NexGoPrimary),
            border = BorderStroke(1.5.dp, NexGoPrimary),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            Text("Back to Home", fontWeight = FontWeight.Bold)
        }
    }
}

// 18. SCREEN 14 - LIVE ORDER TRACKING
@Composable
fun OrderTrackingScreen(viewModel: MainViewModel) {
    val order by viewModel.activeTrackingOrder.collectAsStateWithLifecycle()
    val context = LocalContext.current

    if (order == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = NexGoPrimary)
        }
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.navigateTo("order_history") }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("Live Tracking", fontWeight = FontWeight.Bold, fontSize = 20.sp)
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(start = 24.dp, end = 24.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Summary Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(order!!.restaurantName, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                Text("Order ID: ${order!!.orderId}", fontSize = 12.sp, color = Color.Gray)
                            }
                            Text(
                                text = "₹${order!!.totalAmount.toInt()}",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = NexGoPrimary
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f))
                        Spacer(modifier = Modifier.height(10.dp))

                        Text("Items: ${order!!.itemsSummary}", fontSize = 13.sp, color = Color.DarkGray)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Address: ${order!!.addressText}", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }

            // Timeline Steps
            item {
                Text("Order Status", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Spacer(modifier = Modifier.height(12.dp))
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        val stages = listOf(
                            "Placed" to "Your order has been placed with the restaurant.",
                            "Accepted" to "The restaurant has accepted your order.",
                            "Preparing" to "Chef is preparing your fresh, local meal.",
                            "Picked Up" to "Delivery partner picked up your order.",
                            "Out for Delivery" to "Delivery partner is on the way to your address.",
                            "Delivered" to "Order successfully delivered! Bon appetite!"
                        )

                        val currentStatus = order!!.status

                        stages.forEachIndexed { index, (stage, desc) ->
                            val isCompletedOrActive = isStageActiveOrDone(currentStatus, stage)
                            val isActive = currentStatus == stage

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = if (isCompletedOrActive) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                                        contentDescription = null,
                                        tint = if (isCompletedOrActive) NexGoTertiary else Color.LightGray,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    if (index < stages.size - 1) {
                                        Box(
                                            modifier = Modifier
                                                .width(2.dp)
                                                .height(32.dp)
                                                .background(if (isCompletedOrActive) NexGoTertiary else Color.LightGray)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = stage,
                                        fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.Bold,
                                        color = if (isActive) NexGoPrimary else if (isCompletedOrActive) EspressoText else Color.LightGray,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = desc,
                                        fontSize = 11.sp,
                                        color = if (isCompletedOrActive) Color.Gray else Color.LightGray
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Delivery Driver assigned Card
            if (isStageActiveOrDone(order!!.status, "Picked Up")) {
                item {
                    Text("Delivery Partner Assigned", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f))
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(NexGoPrimary.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.DirectionsBike, contentDescription = null, tint = NexGoPrimary)
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Ramesh Sawant", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text("Delivery Executive • Kankavli Hub", fontSize = 12.sp, color = Color.Gray)
                            }
                            IconButton(onClick = {
                                ToastHelper.show(context, "Calling Ramesh (+91 91234 56789)...")
                            }) {
                                Icon(Icons.Filled.Call, contentDescription = "Call partner", tint = NexGoTertiary)
                            }
                        }
                    }
                }
            }

            // Cancellation Actions
            if (order!!.status == "Placed" || order!!.status == "Accepted") {
                item {
                    Button(
                        onClick = {
                            viewModel.cancelOrder(order!!.orderId)
                            ToastHelper.show(context, "Order Cancelled successfully.")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("btn_cancel_order")
                    ) {
                        Text("Cancel Order", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }

            // Rate experience if delivered
            if (order!!.status == "Delivered") {
                item {
                    Button(
                        onClick = { viewModel.selectOrderForRating(order!!.orderId) },
                        colors = ButtonDefaults.buttonColors(containerColor = NexGoTertiary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("btn_go_rate")
                    ) {
                        Text("Rate Experience", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}

private fun isStageActiveOrDone(currentStatus: String, stageToCheck: String): Boolean {
    val orderMap = listOf("Placed", "Accepted", "Preparing", "Picked Up", "Out for Delivery", "Delivered")
    val currentIndex = orderMap.indexOf(currentStatus)
    val checkIndex = orderMap.indexOf(stageToCheck)
    if (currentIndex == -1 || checkIndex == -1) {
        if (currentStatus == "Cancelled") {
            return stageToCheck == "Placed"
        }
        return false
    }
    return currentIndex >= checkIndex
}

// 19. SCREEN 15 - ORDER HISTORY
@Composable
fun OrderHistoryScreen(viewModel: MainViewModel) {
    val orders by viewModel.orders.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "My Orders",
            fontWeight = FontWeight.Black,
            fontSize = 24.sp,
            color = EspressoText,
            modifier = Modifier.padding(start = 24.dp, top = 20.dp, bottom = 12.dp)
        )

        if (orders.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Filled.History, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color.LightGray)
                Spacer(modifier = Modifier.height(12.dp))
                Text("No previous orders found.", fontWeight = FontWeight.Bold, color = Color.Gray)
                Text("Place your first order from home thali options!", color = Color.Gray, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(20.dp))
                Button(onClick = { viewModel.navigateTo("home") }, colors = ButtonDefaults.buttonColors(containerColor = NexGoPrimary)) {
                    Text("Order Food")
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(orders) { order ->
                    OrderHistoryCard(
                        order = order,
                        onTrackClick = { viewModel.selectTrackingOrder(order.orderId) },
                        onReorderClick = { viewModel.reorder(order) },
                        onRateClick = { viewModel.selectOrderForRating(order.orderId) }
                    )
                }
            }
        }
    }
}

@Composable
fun OrderHistoryCard(
    order: OrderEntity,
    onTrackClick: () -> Unit,
    onReorderClick: () -> Unit,
    onRateClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().testTag("order_history_card_${order.orderId}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.25f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(order.restaurantName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("ID: ${order.orderId}", fontSize = 11.sp, color = Color.Gray)
                }

                Box(
                    modifier = Modifier
                        .background(
                            when (order.status) {
                                "Delivered" -> Color(0xFFE8F5E9)
                                "Cancelled" -> Color(0xFFFFEBEE)
                                else -> NexGoPrimary.copy(alpha = 0.08f)
                            },
                            RoundedCornerShape(6.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = order.status,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = when (order.status) {
                            "Delivered" -> Color(0xFF2E7D32)
                            "Cancelled" -> Color(0xFFC62828)
                            else -> NexGoPrimary
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = Color.LightGray.copy(alpha = 0.2f))
            Spacer(modifier = Modifier.height(10.dp))

            Text(order.itemsSummary, fontSize = 13.sp, color = Color.DarkGray)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Total: ₹${order.totalAmount.toInt()}", fontWeight = FontWeight.Bold, fontSize = 14.sp)

            if (order.rating > 0) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Star, contentDescription = null, tint = NexGoPrimary, modifier = Modifier.size(13.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Rated: ${order.rating}/5", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color.Gray)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (order.status != "Delivered" && order.status != "Cancelled") {
                    Button(
                        onClick = onTrackClick,
                        colors = ButtonDefaults.buttonColors(containerColor = NexGoPrimary),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Track Order", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                } else {
                    OutlinedButton(
                        onClick = onReorderClick,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = NexGoPrimary),
                        border = BorderStroke(1.dp, NexGoPrimary),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Reorder", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    if (order.status == "Delivered" && order.rating == 0) {
                        Button(
                            onClick = onRateClick,
                            colors = ButtonDefaults.buttonColors(containerColor = NexGoTertiary),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Rate Experience", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// 20. SCREEN 16 - RATING SCREEN
@Composable
fun RatingReviewScreen(viewModel: MainViewModel) {
    val orderId by viewModel.ratingOrderId.collectAsStateWithLifecycle()
    var foodStars by remember { mutableStateOf(5) }
    var deliveryStars by remember { mutableStateOf(5) }
    var commentInput by remember { mutableStateOf("") }
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.navigateTo("order_history") }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("Rate Order", fontWeight = FontWeight.Bold, fontSize = 20.sp)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text(
                "Order ID: ${orderId ?: "NX1024"}",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = Color.Gray
            )

            Text("How was the food?", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            StarRatingRow(rating = foodStars, onRatingChange = { foodStars = it })

            Spacer(modifier = Modifier.height(10.dp))

            Text("How was the delivery partner?", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            StarRatingRow(rating = deliveryStars, onRatingChange = { deliveryStars = it })

            Spacer(modifier = Modifier.height(10.dp))

            Text("Add comment or review (Optional)", fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.align(Alignment.Start))
            OutlinedTextField(
                value = commentInput,
                onValueChange = { commentInput = it },
                placeholder = { Text("e.g. Loved the taste, fast delivery!") },
                modifier = Modifier.fillMaxWidth().height(120.dp),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    viewModel.submitRating(foodStars, deliveryStars, commentInput)
                    ToastHelper.show(context, "Review submitted! Thank you.")
                },
                colors = ButtonDefaults.buttonColors(containerColor = NexGoPrimary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("btn_submit_rating")
            ) {
                Text("Submit Review", fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

@Composable
fun StarRatingRow(rating: Int, onRatingChange: (Int) -> Unit) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        (1..5).forEach { star ->
            IconButton(
                onClick = { onRatingChange(star) },
                modifier = Modifier.size(44.dp)
            ) {
                Icon(
                    imageVector = if (star <= rating) Icons.Filled.Star else Icons.Outlined.Star,
                    contentDescription = "$star Stars",
                    tint = if (star <= rating) NexGoPrimary else Color.LightGray,
                    modifier = Modifier.size(36.dp)
                )
            }
        }
    }
}

// 21. SCREEN 17 - PROFILE SCREEN
@Composable
fun ProfileScreen(viewModel: MainViewModel) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "My Profile",
            fontWeight = FontWeight.Black,
            fontSize = 24.sp,
            color = EspressoText,
            modifier = Modifier.padding(start = 24.dp, top = 20.dp, bottom = 12.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Profile Card Info
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = NexGoPrimary.copy(alpha = 0.05f)),
                border = BorderStroke(1.dp, NexGoPrimary.copy(alpha = 0.15f))
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(NexGoPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = (currentUser?.name ?: "P").take(1).uppercase(),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(currentUser?.name ?: "Guest User", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = EspressoText)
                        Text("+91 ${currentUser?.phone ?: "9876543210"}", fontSize = 13.sp, color = Color.Gray)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Profile Links
            ProfileLinkItem(title = "My Addresses", icon = Icons.Filled.Home, onClick = { viewModel.navigateTo("address_selection") })
            ProfileLinkItem(title = "My Saved Payments", icon = Icons.Filled.CreditCard, onClick = {})
            ProfileLinkItem(title = "Help & Support", icon = Icons.Filled.SupportAgent, onClick = { viewModel.navigateTo("help_support") })
            ProfileLinkItem(title = "About NexGo", icon = Icons.Filled.Info, onClick = {})

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { viewModel.logout() },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("btn_logout")
            ) {
                Text("Logout Account", fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

@Composable
fun ProfileLinkItem(title: String, icon: ImageVector, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = NexGoPrimary)
                Spacer(modifier = Modifier.width(12.dp))
                Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = null, tint = Color.Gray)
        }
    }
}

// 22. SCREEN 18 - HELP & SUPPORT
@Composable
fun HelpSupportScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val helpCategories = listOf(
        "Order not received" to "Track status or verify with delivery executive.",
        "Missing or wrong item" to "Report issues with the restaurant thali.",
        "Food quality problem" to "Food is cold or tastes poor.",
        "Payment issue" to "Double charge or pending status.",
        "Refund inquiry" to "Check refund timeline.",
        "Cancellation request" to "Rules on cancellation."
    )

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.navigateTo("profile") }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("Help & Support", fontWeight = FontWeight.Bold, fontSize = 20.sp)
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(start = 24.dp, end = 24.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    "We are here to assist you instantly. Select your issue category below to connect with our support team.",
                    fontSize = 13.sp,
                    color = Color.Gray
                )
            }

            items(helpCategories) { (title, desc) ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            ToastHelper.show(context, "Initiating Support Call to NexGo Hub for: '$title'...")
                        },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.25f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = EspressoText)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(desc, fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = NexGoTertiary.copy(alpha = 0.05f)),
                    border = BorderStroke(1.dp, NexGoTertiary.copy(alpha = 0.15f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Connect directly with Support Center", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { ToastHelper.show(context, "Calling Support: +91 2367 112233...") },
                            colors = ButtonDefaults.buttonColors(containerColor = NexGoTertiary),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Filled.Phone, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Call Support Hotline")
                        }
                    }
                }
            }
        }
    }
}

// 23. SCREEN 19 - COUPON SELECTION
@Composable
fun CouponSelectionScreen(viewModel: MainViewModel) {
    val coupons by viewModel.coupons.collectAsStateWithLifecycle()
    val subtotal by viewModel.cartSubtotal.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.navigateTo("cart") }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("Select Coupon", fontWeight = FontWeight.Bold, fontSize = 20.sp)
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(start = 24.dp, end = 24.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (coupons.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().height(140.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = NexGoPrimary)
                    }
                }
            } else {
                items(coupons) { coupon ->
                    val isEligible = subtotal >= coupon.minOrderValue

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (isEligible) NexGoTertiary.copy(alpha = 0.5f) else Color.LightGray.copy(alpha = 0.25f)),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .background(NexGoTertiary.copy(alpha = 0.08f), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        coupon.code,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp,
                                        color = NexGoTertiary
                                    )
                                }

                                Button(
                                    onClick = {
                                        if (isEligible) {
                                            viewModel.applyCoupon(coupon.code, subtotal)
                                            ToastHelper.show(context, "Coupon applied!")
                                            viewModel.navigateTo("cart")
                                        } else {
                                            ToastHelper.show(context, "Add ₹${(coupon.minOrderValue - subtotal).toInt()} more to apply.")
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isEligible) NexGoTertiary else Color.LightGray
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                                ) {
                                    Text("Apply", fontSize = 12.sp)
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Text(coupon.description, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Minimum order required: ₹${coupon.minOrderValue.toInt()}",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }
        }
    }
}

// Global Toast helper
object ToastHelper {
    fun show(context: android.content.Context, msg: String) {
        android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show()
    }
}
