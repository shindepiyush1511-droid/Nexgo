package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "",
    val phone: String = "",
    val isLoggedIn: Boolean = false,
    val selectedAddressId: Int? = null
)

@Entity(tableName = "addresses")
data class AddressEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val label: String, // "Home", "Work", "Other"
    val addressLine: String,
    val landmark: String = "",
    val phone: String,
    val isDefault: Boolean = false
)

@Entity(tableName = "restaurants")
data class RestaurantEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val rating: Double,
    val cuisine: String,
    val deliveryTime: String,
    val distance: String,
    val deliveryFee: Double,
    val offerBadge: String = "",
    val coverEmoji: String = "🍲", // Beautiful emoji for local feel
    val themeColorHex: String = "#FF7043" // Custom color per restaurant
)

@Entity(tableName = "menu_items")
data class MenuItemEntity(
    @PrimaryKey val id: Int,
    val restaurantId: Int,
    val name: String,
    val price: Double,
    val description: String,
    val category: String, // "Popular", "Starters", "Main Course", "Beverages", etc.
    val isVeg: Boolean,
    val hasCustomization: Boolean = false,
    val customizationOptions: String = "" // "Half:₹0,Full:₹60"
)

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val menuItemId: Int,
    val restaurantId: Int,
    val restaurantName: String,
    val name: String,
    val price: Double,
    val quantity: Int,
    val customizations: String = "" // "Full, Extra Gravy"
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val orderId: String, // NX1024
    val restaurantId: Int,
    val restaurantName: String,
    val itemsSummary: String, // "Chicken Biryani x1, Solkadhi x1"
    val itemTotal: Double,
    val deliveryFee: Double,
    val discount: Double,
    val totalAmount: Double,
    val status: String, // "Placed", "Accepted", "Preparing", "Picked Up", "Out for Delivery", "Delivered"
    val dateMillis: Long = System.currentTimeMillis(),
    val addressText: String,
    val rating: Int = 0,
    val deliveryRating: Int = 0,
    val reviewComment: String = ""
)

@Entity(tableName = "coupons")
data class CouponEntity(
    @PrimaryKey val code: String,
    val description: String,
    val discountType: String, // "FIXED", "PERCENT"
    val discountValue: Double,
    val minOrderValue: Double,
    val maxDiscount: Double = 9999.0
)
