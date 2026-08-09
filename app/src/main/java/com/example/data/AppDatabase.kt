package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserEntity::class,
        AddressEntity::class,
        RestaurantEntity::class,
        MenuItemEntity::class,
        CartItemEntity::class,
        OrderEntity::class,
        CouponEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun addressDao(): AddressDao
    abstract fun restaurantDao(): RestaurantDao
    abstract fun menuItemDao(): MenuItemDao
    abstract fun cartDao(): CartDao
    abstract fun orderDao(): OrderDao
    abstract fun couponDao(): CouponDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "nexgo_database"
                )
                .addCallback(DatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateInitialData(database)
                }
            }
        }

        suspend fun populateInitialData(db: AppDatabase) {
            // 1. Initial User
            db.userDao().insertUser(UserEntity(id = 1, isLoggedIn = false))

            // 2. Initial Restaurants
            val restaurants = listOf(
                RestaurantEntity(
                    id = 101,
                    name = "Hotel Konkan Swad",
                    rating = 4.6,
                    cuisine = "Malvani • Seafood • Thalis",
                    deliveryTime = "20-30 min",
                    distance = "1.2 km",
                    deliveryFee = 30.0,
                    offerBadge = "₹50 OFF with WELCOME50",
                    coverEmoji = "🐟",
                    themeColorHex = "#0288D1"
                ),
                RestaurantEntity(
                    id = 102,
                    name = "Sindhudurg Darbar",
                    rating = 4.4,
                    cuisine = "Biryani • North Indian • Mughlai",
                    deliveryTime = "25-35 min",
                    distance = "1.8 km",
                    deliveryFee = 40.0,
                    offerBadge = "FREE Delivery above ₹300",
                    coverEmoji = "🍗",
                    themeColorHex = "#D84315"
                ),
                RestaurantEntity(
                    id = 103,
                    name = "Durvankur Bakery & Cafe",
                    rating = 4.5,
                    cuisine = "Bakery • Burgers • Desserts",
                    deliveryTime = "15-25 min",
                    distance = "0.8 km",
                    deliveryFee = 20.0,
                    offerBadge = "Flat 10% OFF on Pastries",
                    coverEmoji = "🍰",
                    themeColorHex = "#EC407A"
                ),
                RestaurantEntity(
                    id = 104,
                    name = "Hotel Sai Krupa",
                    rating = 4.2,
                    cuisine = "Maharashtrian • South Indian",
                    deliveryTime = "15-20 min",
                    distance = "0.5 km",
                    deliveryFee = 15.0,
                    offerBadge = "Everyday Budget Meals",
                    coverEmoji = "🥞",
                    themeColorHex = "#FBC02D"
                )
            )
            db.restaurantDao().insertRestaurants(restaurants)

            // 3. Initial Menu Items
            val menuItems = listOf(
                // Hotel Konkan Swad
                MenuItemEntity(
                    id = 1001,
                    restaurantId = 101,
                    name = "Chicken Malvani Thali",
                    price = 220.0,
                    description = "Traditional authentic Malvani style chicken thali with 2 kombdi vade/bhakri, rich chicken rassa, sukha chicken & fresh Solkadhi.",
                    category = "Main Course",
                    isVeg = false,
                    hasCustomization = false
                ),
                MenuItemEntity(
                    id = 1002,
                    restaurantId = 101,
                    name = "Surmai Thali",
                    price = 320.0,
                    description = "Premium fresh catch Surmai rawa fried, authentic thick Malvani fish gravy, 2 chapatis/bhakris, steamed rice, salad & refreshing Solkadhi.",
                    category = "Main Course",
                    isVeg = false,
                    hasCustomization = false
                ),
                MenuItemEntity(
                    id = 1003,
                    restaurantId = 101,
                    name = "Kaju Masala Thali",
                    price = 180.0,
                    description = "Rich local cashew nuts cooked in spicy Malvani coconut gravy, served with 2 bhakris, rice, yellow dal and Solkadhi.",
                    category = "Main Course",
                    isVeg = true,
                    hasCustomization = false
                ),
                MenuItemEntity(
                    id = 1004,
                    restaurantId = 101,
                    name = "Solkadhi",
                    price = 50.0,
                    description = "Traditional Konkani digestive cooling drink prepared with fresh coconut milk, kokum extract, garlic, and green chilies.",
                    category = "Beverages",
                    isVeg = true,
                    hasCustomization = false
                ),
                MenuItemEntity(
                    id = 1005,
                    restaurantId = 101,
                    name = "Single Kombdi Vade",
                    price = 15.0,
                    description = "Single fluffy hot traditional multigrain puri flavored with custom spices.",
                    category = "Starters",
                    isVeg = true,
                    hasCustomization = false
                ),

                // Sindhudurg Darbar
                MenuItemEntity(
                    id = 2001,
                    restaurantId = 102,
                    name = "Chicken Dum Biryani",
                    price = 180.0,
                    description = "Aromatic long-grain basmati rice layered with spiced tender chicken marinated in custom herbs, slow-cooked in dum style.",
                    category = "Main Course",
                    isVeg = false,
                    hasCustomization = true,
                    customizationOptions = "Half:₹0,Full:₹80"
                ),
                MenuItemEntity(
                    id = 2002,
                    restaurantId = 102,
                    name = "Paneer Tikka Masala",
                    price = 200.0,
                    description = "Charcoal grilled paneer chunks cooked in a rich, spiced, and creamy tomato onion butter gravy.",
                    category = "Main Course",
                    isVeg = true,
                    hasCustomization = false
                ),
                MenuItemEntity(
                    id = 2003,
                    restaurantId = 102,
                    name = "Butter Chicken",
                    price = 240.0,
                    description = "Creamy, mildly sweet tomato butter gravy with shredded tandoori chicken cooked to perfection.",
                    category = "Main Course",
                    isVeg = false,
                    hasCustomization = false
                ),
                MenuItemEntity(
                    id = 2004,
                    restaurantId = 102,
                    name = "Butter Naan",
                    price = 40.0,
                    description = "Soft fluffy tandoori refined-flour bread topped with generous butter.",
                    category = "Starters",
                    isVeg = true,
                    hasCustomization = false
                ),

                // Durvankur Bakery
                MenuItemEntity(
                    id = 3001,
                    restaurantId = 103,
                    name = "Veg Cheese Burger",
                    price = 90.0,
                    description = "Crispy mixed veg patty, cheese slice, fresh lettuce, tomato slice, and house special burger mayonnaise in a toasted soft bun.",
                    category = "Fast Food",
                    isVeg = true,
                    hasCustomization = false
                ),
                MenuItemEntity(
                    id = 3002,
                    restaurantId = 103,
                    name = "Pineapple Pastry",
                    price = 60.0,
                    description = "Light vanilla sponge cake layered with sweet whipped cream and tropical crushed pineapple tidbits.",
                    category = "Desserts",
                    isVeg = true,
                    hasCustomization = false
                ),
                MenuItemEntity(
                    id = 3003,
                    restaurantId = 103,
                    name = "Chocolate Lava Cake",
                    price = 80.0,
                    description = "Decadent single-serving warm chocolate cake with a rich liquid chocolate center that oozes out on cutting.",
                    category = "Desserts",
                    isVeg = true,
                    hasCustomization = false
                ),
                MenuItemEntity(
                    id = 3004,
                    restaurantId = 103,
                    name = "Creamy Cold Coffee",
                    price = 70.0,
                    description = "Thick blended cold coffee made with rich milk and a generous scoop of vanilla ice cream.",
                    category = "Beverages",
                    isVeg = true,
                    hasCustomization = false
                ),

                // Hotel Sai Krupa
                MenuItemEntity(
                    id = 4001,
                    restaurantId = 104,
                    name = "Kat Kirr Misal Pav",
                    price = 80.0,
                    description = "Fiery, spicy moth bean sprouts curry (kat) topped with crispy local Sindhudurg farsan, onions, coriander, served with 2 fresh pavs.",
                    category = "Popular",
                    isVeg = true,
                    hasCustomization = false
                ),
                MenuItemEntity(
                    id = 4002,
                    restaurantId = 104,
                    name = "Butter Masala Dosa",
                    price = 90.0,
                    description = "Crispy golden fermented rice-lentil crepe layered with potato dry-masala, rolled with butter, served with sambar and fresh coconut chutney.",
                    category = "Popular",
                    isVeg = true,
                    hasCustomization = false
                ),
                MenuItemEntity(
                    id = 4003,
                    restaurantId = 104,
                    name = "Special Kanda Bhaji",
                    price = 50.0,
                    description = "Deep fried thin onion slices coated with seasoned gram flour batter - extremely crispy snack.",
                    category = "Starters",
                    isVeg = true,
                    hasCustomization = false
                ),
                MenuItemEntity(
                    id = 4004,
                    restaurantId = 104,
                    name = "Ginger Cutting Chai",
                    price = 20.0,
                    description = "Hot and strong milk tea brewed with crushed ginger root and fresh green cardamom pods.",
                    category = "Beverages",
                    isVeg = true,
                    hasCustomization = false
                )
            )
            db.menuItemDao().insertMenuItems(menuItems)

            // 4. Initial Coupons
            val coupons = listOf(
                CouponEntity(
                    code = "WELCOME50",
                    description = "₹50 flat discount on orders above ₹249",
                    discountType = "FIXED",
                    discountValue = 50.0,
                    minOrderValue = 249.0
                ),
                CouponEntity(
                    code = "NEXGOMAX",
                    description = "20% off up to ₹100 on orders above ₹399",
                    discountType = "PERCENT",
                    discountValue = 0.20,
                    minOrderValue = 399.0,
                    maxDiscount = 100.0
                ),
                CouponEntity(
                    code = "FREEDEL",
                    description = "₹20 discount on delivery for orders above ₹149",
                    discountType = "FIXED",
                    discountValue = 20.0,
                    minOrderValue = 149.0
                )
            )
            db.couponDao().insertCoupons(coupons)
        }
    }
}
