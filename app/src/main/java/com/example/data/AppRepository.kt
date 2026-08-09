package com.example.data

import android.content.Context
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlin.random.Random

class AppRepository(context: Context, private val externalScope: CoroutineScope) {
    private val database = AppDatabase.getDatabase(context, externalScope)
    private val userDao = database.userDao()
    private val addressDao = database.addressDao()
    private val restaurantDao = database.restaurantDao()
    private val menuItemDao = database.menuItemDao()
    private val cartDao = database.cartDao()
    private val orderDao = database.orderDao()
    private val couponDao = database.couponDao()

    // User Flows
    val currentUser: Flow<UserEntity?> = userDao.getUserFlow()

    suspend fun saveUser(name: String, phone: String) {
        val current = userDao.getUserSync() ?: UserEntity(id = 1)
        userDao.insertUser(current.copy(name = name, phone = phone, isLoggedIn = true))
    }

    suspend fun logout() {
        val current = userDao.getUserSync() ?: UserEntity(id = 1)
        userDao.insertUser(UserEntity(id = 1, isLoggedIn = false, name = "", phone = ""))
        cartDao.clearCart()
    }

    suspend fun updateSelectedAddressId(addressId: Int?) {
        userDao.updateSelectedAddress(addressId)
    }

    // Address Flows
    val savedAddresses: Flow<List<AddressEntity>> = addressDao.getAddressesFlow()

    suspend fun getAddressById(id: Int): AddressEntity? = addressDao.getAddressById(id)

    suspend fun addAddress(label: String, addressLine: String, landmark: String, phone: String): Int {
        val address = AddressEntity(
            label = label,
            addressLine = addressLine,
            landmark = landmark,
            phone = phone
        )
        val newId = addressDao.insertAddress(address).toInt()
        val addresses = savedAddresses.firstOrNull() ?: emptyList()
        // If it's the first address, set as default and select it
        if (addresses.isEmpty() || addresses.size == 1) {
            addressDao.setDefaultAddress(newId)
            updateSelectedAddressId(newId)
        }
        return newId
    }

    suspend fun deleteAddress(id: Int) {
        addressDao.deleteAddress(id)
        val current = userDao.getUserSync()
        if (current?.selectedAddressId == id) {
            val addresses = savedAddresses.firstOrNull() ?: emptyList()
            val nextDefault = addresses.firstOrNull { it.id != id }?.id
            updateSelectedAddressId(nextDefault)
        }
    }

    suspend fun setDefaultAddress(id: Int) {
        addressDao.setDefaultAddress(id)
        updateSelectedAddressId(id)
    }

    // Restaurants & Menu
    val restaurants: Flow<List<RestaurantEntity>> = restaurantDao.getRestaurantsFlow()

    suspend fun getRestaurantById(id: Int): RestaurantEntity? = restaurantDao.getRestaurantById(id)

    fun getMenuItemsByRestaurant(restaurantId: Int): Flow<List<MenuItemEntity>> =
        menuItemDao.getMenuItemsByRestaurantFlow(restaurantId)

    suspend fun searchDishesAndRestaurants(query: String): List<SearchResult> {
        val resultList = mutableListOf<SearchResult>()
        if (query.trim().isEmpty()) return resultList

        // Search menu items
        val menuMatches = menuItemDao.searchMenuItems(query)
        for (item in menuMatches) {
            val restaurant = restaurantDao.getRestaurantById(item.restaurantId)
            if (restaurant != null) {
                resultList.add(SearchResult.MenuItemMatch(item, restaurant))
            }
        }

        // Search restaurants
        val allRestaurants = restaurantDao.getRestaurantsFlow().firstOrNull() ?: emptyList()
        val matchedRestaurants = allRestaurants.filter {
            it.name.contains(query, ignoreCase = true) || it.cuisine.contains(query, ignoreCase = true)
        }
        for (r in matchedRestaurants) {
            resultList.add(SearchResult.RestaurantMatch(r))
        }

        return resultList
    }

    // Cart Flows
    val cartItems: Flow<List<CartItemEntity>> = cartDao.getCartItemsFlow()

    suspend fun addToCart(item: MenuItemEntity, restaurant: RestaurantEntity, quantity: Int = 1, customizations: String = ""): CartAddResult {
        val activeCart = cartDao.getCartItemsSync()
        if (activeCart.isNotEmpty() && activeCart.first().restaurantId != restaurant.id) {
            return CartAddResult.Conflict(activeCart.first().restaurantName)
        }

        // Check if item already exists
        val existing = activeCart.find { it.menuItemId == item.id && it.customizations == customizations }
        if (existing != null) {
            cartDao.updateCartItem(existing.copy(quantity = existing.quantity + quantity))
        } else {
            cartDao.insertCartItem(
                CartItemEntity(
                    menuItemId = item.id,
                    restaurantId = restaurant.id,
                    restaurantName = restaurant.name,
                    name = item.name,
                    price = item.price,
                    quantity = quantity,
                    customizations = customizations
                )
            )
        }
        return CartAddResult.Success
    }

    suspend fun updateCartQuantity(cartItemId: Int, delta: Int) {
        val activeCart = cartDao.getCartItemsSync()
        val item = activeCart.find { it.id == cartItemId } ?: return
        val newQty = item.quantity + delta
        if (newQty <= 0) {
            cartDao.deleteCartItem(item)
        } else {
            cartDao.updateCartItem(item.copy(quantity = newQty))
        }
    }

    suspend fun clearCart() {
        cartDao.clearCart()
    }

    // Coupons
    val coupons: Flow<List<CouponEntity>> = couponDao.getCouponsFlow()

    suspend fun getCouponByCode(code: String): CouponEntity? = couponDao.getCouponByCode(code)

    // Orders Flows
    val orders: Flow<List<OrderEntity>> = orderDao.getOrdersFlow()

    fun getOrderFlowById(orderId: String): Flow<OrderEntity?> = orderDao.getOrderFlowById(orderId)

    suspend fun placeOrder(
        restaurantId: Int,
        restaurantName: String,
        items: List<CartItemEntity>,
        itemTotal: Double,
        deliveryFee: Double,
        discount: Double,
        totalAmount: Double,
        addressText: String
    ): String {
        val orderId = "NX${1000 + Random.nextInt(9000)}"
        val itemsSummary = items.joinToString { "${it.name} x${it.quantity}" }

        val newOrder = OrderEntity(
            orderId = orderId,
            restaurantId = restaurantId,
            restaurantName = restaurantName,
            itemsSummary = itemsSummary,
            itemTotal = itemTotal,
            deliveryFee = deliveryFee,
            discount = discount,
            totalAmount = totalAmount,
            status = "Placed",
            addressText = addressText
        )

        orderDao.insertOrder(newOrder)
        cartDao.clearCart()

        // Start Order Simulator scope in background
        externalScope.launch {
            simulateOrderLifeCycle(orderId)
        }

        return orderId
    }

    private suspend fun simulateOrderLifeCycle(orderId: String) {
        // Timeline: Placed -> Accepted -> Preparing -> Picked Up -> Out for Delivery -> Delivered
        val stages = listOf(
            "Accepted" to 4000L,       // 4 seconds
            "Preparing" to 8000L,      // 8 seconds
            "Picked Up" to 8000L,      // 8 seconds
            "Out for Delivery" to 8000L, // 8 seconds
            "Delivered" to 10000L       // 10 seconds
        )

        for ((stage, delayMs) in stages) {
            delay(delayMs)
            val current = orderDao.getOrderById(orderId) ?: break
            // If order was cancelled, stop simulator
            if (current.status == "Cancelled") break
            orderDao.updateOrderStatus(orderId, stage)
        }
    }

    suspend fun cancelOrder(orderId: String): Boolean {
        val order = orderDao.getOrderById(orderId) ?: return false
        return if (order.status == "Placed" || order.status == "Accepted") {
            orderDao.updateOrderStatus(orderId, "Cancelled")
            true
        } else {
            false
        }
    }

    suspend fun submitRating(orderId: String, rating: Int, deliveryRating: Int, comment: String) {
        orderDao.rateOrder(orderId, rating, deliveryRating, comment)
    }
}

sealed class SearchResult {
    data class RestaurantMatch(val restaurant: RestaurantEntity) : SearchResult()
    data class MenuItemMatch(val menuItem: MenuItemEntity, val restaurant: RestaurantEntity) : SearchResult()
}

sealed class CartAddResult {
    object Success : CartAddResult()
    data class Conflict(val otherRestaurantName: String) : CartAddResult()
}
