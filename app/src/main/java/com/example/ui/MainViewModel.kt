package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.random.Random

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = AppRepository(application, viewModelScope)

    // Screen / Routing States
    private val _currentRoute = MutableStateFlow<String>("splash")
    val currentRoute: StateFlow<String> = _currentRoute.asStateFlow()

    fun navigateTo(route: String) {
        _currentRoute.value = route
    }

    // Auth Flows & States
    val currentUser = repository.currentUser.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), null
    )
    
    var tempPhone = ""
    private val _otpCode = MutableStateFlow("")
    val otpCode = _otpCode.asStateFlow()

    private val _otpError = MutableStateFlow<String?>(null)
    val otpError = _otpError.asStateFlow()

    fun setOtp(code: String) {
        _otpCode.value = code
        _otpError.value = null
    }

    fun requestOtp(phone: String): Boolean {
        if (phone.length < 10) return false
        tempPhone = phone
        _otpCode.value = ""
        _otpError.value = null
        navigateTo("otp_verification")
        return true
    }

    fun verifyOtp(enteredCode: String, name: String = "Piyush Shinde") {
        if (enteredCode == "123456" || enteredCode.length == 6) {
            viewModelScope.launch {
                repository.saveUser(name, tempPhone)
                // Post-login redirect: if default address is available, home, else location permission
                val addresses = repository.savedAddresses.first()
                if (addresses.isEmpty()) {
                    navigateTo("location_permission")
                } else {
                    navigateTo("home")
                }
            }
        } else {
            _otpError.value = "Invalid OTP code. Please enter the 6-digit code or try 123456."
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            navigateTo("login")
        }
    }

    // Address Flows & States
    val savedAddresses = repository.savedAddresses.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    private val _selectedAddressId = currentUser.map { it?.selectedAddressId }.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), null
    )
    val selectedAddressId = _selectedAddressId

    val activeAddress = combine(savedAddresses, selectedAddressId) { addresses, id ->
        addresses.find { it.id == id } ?: addresses.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun addAddress(label: String, addressLine: String, landmark: String, phone: String) {
        viewModelScope.launch {
            val newId = repository.addAddress(label, addressLine, landmark, phone)
            navigateTo("address_selection")
        }
    }

    fun selectAddress(addressId: Int) {
        viewModelScope.launch {
            repository.setDefaultAddress(addressId)
        }
    }

    fun deleteAddress(addressId: Int) {
        viewModelScope.launch {
            repository.deleteAddress(addressId)
        }
    }

    fun useCurrentLocationMock() {
        viewModelScope.launch {
            // Mock Location inside Kankavli
            val newId = repository.addAddress(
                label = "Current Location",
                addressLine = "Near Kankavli Railway Station, Sindhudurg, Maharashtra",
                landmark = "Railway Station Road",
                phone = currentUser.value?.phone ?: "9876543210"
            )
            repository.setDefaultAddress(newId)
            navigateTo("home")
        }
    }

    // Restaurants & Menu
    val restaurants = repository.restaurants.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    private val _selectedRestaurantId = MutableStateFlow<Int?>(null)
    val selectedRestaurantId = _selectedRestaurantId.asStateFlow()

    val selectedRestaurant: StateFlow<RestaurantEntity?> = _selectedRestaurantId.flatMapLatest { id ->
        if (id != null) {
            flow { emit(repository.getRestaurantById(id)) }
        } else {
            flowOf<RestaurantEntity?>(null)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val selectedRestaurantMenu = _selectedRestaurantId.flatMapLatest { id ->
        if (id != null) {
            repository.getMenuItemsByRestaurant(id)
        } else {
            flowOf(emptyList())
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectRestaurant(restaurantId: Int) {
        _selectedRestaurantId.value = restaurantId
        navigateTo("restaurant_details")
    }

    // Search Flows & States
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<SearchResult>>(emptyList())
    val searchResults = _searchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching = _isSearching.asStateFlow()

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        if (query.trim().isEmpty()) {
            _searchResults.value = emptyList()
            return
        }
        _isSearching.value = true
        viewModelScope.launch {
            val results = repository.searchDishesAndRestaurants(query)
            _searchResults.value = results
            _isSearching.value = false
        }
    }

    // Cart flows & Coupon management
    val cartItems = repository.cartItems.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    private val _cartConflictDialogVisible = MutableStateFlow(false)
    val cartConflictDialogVisible = _cartConflictDialogVisible.asStateFlow()

    private var pendingItemToAdd: MenuItemEntity? = null
    private var pendingRestaurantToAdd: RestaurantEntity? = null
    private var pendingCustomizationsToAdd: String = ""

    val cartRestaurant = cartItems.map { items ->
        if (items.isNotEmpty()) {
            val item = items.first()
            RestaurantHeaderSummary(item.restaurantId, item.restaurantName)
        } else null
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _appliedCoupon = MutableStateFlow<CouponEntity?>(null)
    val appliedCoupon = _appliedCoupon.asStateFlow()

    private val _couponError = MutableStateFlow<String?>(null)
    val couponError = _couponError.asStateFlow()

    val coupons = repository.coupons.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    fun applyCoupon(code: String, subtotal: Double) {
        viewModelScope.launch {
            val coupon = repository.getCouponByCode(code)
            if (coupon == null) {
                _couponError.value = "Invalid coupon code."
                _appliedCoupon.value = null
            } else if (subtotal < coupon.minOrderValue) {
                _couponError.value = "Minimum order value of ₹${coupon.minOrderValue.toInt()} required for this coupon."
                _appliedCoupon.value = null
            } else {
                _appliedCoupon.value = coupon
                _couponError.value = null
            }
        }
    }

    fun removeCoupon() {
        _appliedCoupon.value = null
        _couponError.value = null
    }

    fun addToCart(item: MenuItemEntity, customizations: String = "") {
        viewModelScope.launch {
            val currentRestaurant = selectedRestaurant.value ?: return@launch
            val result = repository.addToCart(item, currentRestaurant, 1, customizations)
            if (result is CartAddResult.Conflict) {
                pendingItemToAdd = item
                pendingRestaurantToAdd = currentRestaurant
                pendingCustomizationsToAdd = customizations
                _cartConflictDialogVisible.value = true
            }
        }
    }

    fun confirmClearCartAndAdd() {
        viewModelScope.launch {
            val item = pendingItemToAdd
            val r = pendingRestaurantToAdd
            val cust = pendingCustomizationsToAdd
            if (item != null && r != null) {
                repository.clearCart()
                repository.addToCart(item, r, 1, cust)
            }
            _cartConflictDialogVisible.value = false
            pendingItemToAdd = null
            pendingRestaurantToAdd = null
            pendingCustomizationsToAdd = ""
        }
    }

    fun dismissCartConflict() {
        _cartConflictDialogVisible.value = false
        pendingItemToAdd = null
        pendingRestaurantToAdd = null
        pendingCustomizationsToAdd = ""
    }

    fun updateCartQuantity(cartItemId: Int, delta: Int) {
        viewModelScope.launch {
            repository.updateCartQuantity(cartItemId, delta)
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            repository.clearCart()
        }
    }

    // Bills Calculation Flow
    val cartSubtotal = cartItems.map { items ->
        items.sumOf { it.price * it.quantity }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val deliveryFee = combine(cartItems, restaurants) { items, restaurantList ->
        if (items.isEmpty()) 0.0
        else {
            val restId = items.first().restaurantId
            restaurantList.find { it.id == restId }?.deliveryFee ?: 30.0
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val discountAmount = combine(cartSubtotal, _appliedCoupon) { subtotal, coupon ->
        if (coupon == null) 0.0
        else {
            val discount = when (coupon.discountType) {
                "FIXED" -> coupon.discountValue
                "PERCENT" -> subtotal * coupon.discountValue
                else -> 0.0
            }
            val deliveryDiscountOffset = if (coupon.code == "FREEDEL") deliveryFee.value else 0.0
            
            val finalDiscount = if (coupon.code == "FREEDEL") deliveryDiscountOffset else discount
            kotlin.math.min(finalDiscount, coupon.maxDiscount)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val grandTotal = combine(cartSubtotal, deliveryFee, discountAmount) { subtotal, fee, discount ->
        kotlin.math.max(0.0, subtotal + fee - discount)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Orders Flows & Live Tracking
    val orders = repository.orders.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    private val _activeTrackingOrderId = MutableStateFlow<String?>(null)
    val activeTrackingOrderId = _activeTrackingOrderId.asStateFlow()

    val activeTrackingOrder = _activeTrackingOrderId.flatMapLatest { id ->
        if (id != null) {
            repository.getOrderFlowById(id)
        } else {
            flowOf(null)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun selectTrackingOrder(orderId: String) {
        _activeTrackingOrderId.value = orderId
        navigateTo("order_tracking")
    }

    fun placeOrder() {
        val rHeader = cartRestaurant.value ?: return
        val items = cartItems.value
        val sub = cartSubtotal.value
        val del = deliveryFee.value
        val disc = discountAmount.value
        val gTotal = grandTotal.value
        val addr = activeAddress.value?.addressLine ?: "Kankavli, Maharashtra"

        viewModelScope.launch {
            val orderId = repository.placeOrder(
                restaurantId = rHeader.restaurantId,
                restaurantName = rHeader.restaurantName,
                items = items,
                itemTotal = sub,
                deliveryFee = del,
                discount = disc,
                totalAmount = gTotal,
                addressText = addr
            )
            _appliedCoupon.value = null // reset coupon
            _activeTrackingOrderId.value = orderId
            navigateTo("order_confirmation")
        }
    }

    fun cancelOrder(orderId: String) {
        viewModelScope.launch {
            repository.cancelOrder(orderId)
        }
    }

    fun reorder(order: OrderEntity) {
        viewModelScope.launch {
            // Check if there is some items. Re-adding items
            // First we need to search menu items by restaurant and match names
            // Or parse summary text
            // To keep it simple, we search restaurants and populate cart with matches
            val r = repository.getRestaurantById(order.restaurantId) ?: return@launch
            val items = repository.getMenuItemsByRestaurant(order.restaurantId).first()
            
            repository.clearCart()
            
            // Re-add items that are found
            // "Chicken Biryani x1, Solkadhi x1"
            val itemParts = order.itemsSummary.split(", ")
            for (part in itemParts) {
                val matches = Regex("(.+?) x(\\d+)").find(part)
                if (matches != null) {
                    val name = matches.groupValues[1]
                    val qty = matches.groupValues[2].toIntOrNull() ?: 1
                    val matchedItem = items.find { it.name.equals(name, ignoreCase = true) }
                    if (matchedItem != null) {
                        repository.addToCart(matchedItem, r, qty)
                    }
                }
            }
            navigateTo("cart")
        }
    }

    // Rating / Review Flow
    private val _ratingOrderId = MutableStateFlow<String?>(null)
    val ratingOrderId = _ratingOrderId.asStateFlow()

    fun selectOrderForRating(orderId: String) {
        _ratingOrderId.value = orderId
        navigateTo("rating_review")
    }

    fun submitRating(restaurantRating: Int, deliveryRating: Int, comment: String) {
        val orderId = _ratingOrderId.value ?: return
        viewModelScope.launch {
            repository.submitRating(orderId, restaurantRating, deliveryRating, comment)
            _ratingOrderId.value = null
            navigateTo("order_history")
        }
    }
}

data class RestaurantHeaderSummary(
    val restaurantId: Int,
    val restaurantName: String
)

class MainViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
