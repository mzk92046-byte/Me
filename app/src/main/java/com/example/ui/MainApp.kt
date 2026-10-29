package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FoodRepository
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.screens.*
import com.example.ui.theme.KupaGreenPrimary
import com.example.ui.theme.KupaRedAlert
import kotlinx.coroutines.delay

enum class AppDestination {
  SPLASH,
  ONBOARDING,
  AUTH,
  MAIN,
  LIVE_TRACKING,
  RESTAURANT_DASHBOARD,
  ORDER_CONFIRMATION
}

enum class BottomTab(val titleEn: String, val titleAr: String) {
  HOME("Home", "الرئيسية"),
  MENU("Menu", "القائمة"),
  CART("Cart", "السلة"),
  PROFILE("Profile", "حسابي")
}

@Composable
fun MainApp() {
  val language by FoodRepository.currentLanguage.collectAsState()
  val foodItems by FoodRepository.foodItems.collectAsState()
  val favoriteIds by FoodRepository.favoriteIds.collectAsState()
  val cartItems by FoodRepository.cartItems.collectAsState()
  val appliedCoupon by FoodRepository.appliedCoupon.collectAsState()
  val activeOrder by FoodRepository.activeOrder.collectAsState()
  val orderHistory by FoodRepository.orderHistory.collectAsState()
  val chatMessages by FoodRepository.chatMessages.collectAsState()
  val notifications by FoodRepository.notifications.collectAsState()
  val restaurantStats by FoodRepository.restaurantStats.collectAsState()
  val reviews by FoodRepository.reviews.collectAsState()

  var currentDestination by remember { mutableStateOf(AppDestination.SPLASH) }
  var selectedTab by remember { mutableStateOf(BottomTab.HOME) }

  // Dialog & Sheet States
  var selectedFoodForCustomization by remember { mutableStateOf<FoodItem?>(null) }
  var showCartSheet by remember { mutableStateOf(false) }
  var showSupportChat by remember { mutableStateOf(false) }
  var showRatingDialog by remember { mutableStateOf(false) }
  var showNotifications by remember { mutableStateOf(false) }
  var lastCompletedOrder by remember { mutableStateOf<Order?>(null) }

  val unreadNotifications = notifications.count { !it.isRead }
  val totalCartCount = cartItems.sumOf { it.quantity }

  // Auto transition from Splash screen after 1.8 seconds
  LaunchedEffect(Unit) {
    delay(1800)
    if (currentDestination == AppDestination.SPLASH) {
      currentDestination = AppDestination.ONBOARDING
    }
  }

  // Handle system back button gracefully
  BackHandler(enabled = currentDestination != AppDestination.MAIN || selectedTab != BottomTab.HOME) {
    when (currentDestination) {
      AppDestination.SPLASH -> {}
      AppDestination.ONBOARDING -> {}
      AppDestination.AUTH -> { currentDestination = AppDestination.ONBOARDING }
      AppDestination.LIVE_TRACKING -> { currentDestination = AppDestination.MAIN }
      AppDestination.RESTAURANT_DASHBOARD -> { currentDestination = AppDestination.MAIN }
      AppDestination.ORDER_CONFIRMATION -> { currentDestination = AppDestination.MAIN }
      AppDestination.MAIN -> {
        if (selectedTab != BottomTab.HOME) {
          selectedTab = BottomTab.HOME
        }
      }
    }
  }

  // Set RTL for Arabic, LTR for English
  val layoutDirection = if (language == AppLanguage.ARABIC) LayoutDirection.Rtl else LayoutDirection.Ltr

  CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
    Scaffold(
      modifier = Modifier.fillMaxSize(),
      bottomBar = {
        if (currentDestination == AppDestination.MAIN) {
          NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            windowInsets = WindowInsets.navigationBars
          ) {
            // Home Tab
            NavigationBarItem(
              selected = selectedTab == BottomTab.HOME,
              onClick = { selectedTab = BottomTab.HOME },
              icon = {
                Icon(
                  imageVector = if (selectedTab == BottomTab.HOME) Icons.Filled.Home else Icons.Outlined.Home,
                  contentDescription = "Home"
                )
              },
              label = {
                Text(
                  text = if (language == AppLanguage.ARABIC) BottomTab.HOME.titleAr else BottomTab.HOME.titleEn,
                  fontSize = 11.sp
                )
              },
              colors = NavigationBarItemDefaults.colors(
                selectedIconColor = KupaGreenPrimary,
                selectedTextColor = KupaGreenPrimary,
                indicatorColor = KupaGreenPrimary.copy(alpha = 0.15f)
              ),
              modifier = Modifier.testTag("nav_home")
            )

            // Menu Tab
            NavigationBarItem(
              selected = selectedTab == BottomTab.MENU,
              onClick = { selectedTab = BottomTab.MENU },
              icon = {
                Icon(
                  imageVector = if (selectedTab == BottomTab.MENU) Icons.Filled.RestaurantMenu else Icons.Outlined.RestaurantMenu,
                  contentDescription = "Menu"
                )
              },
              label = {
                Text(
                  text = if (language == AppLanguage.ARABIC) BottomTab.MENU.titleAr else BottomTab.MENU.titleEn,
                  fontSize = 11.sp
                )
              },
              colors = NavigationBarItemDefaults.colors(
                selectedIconColor = KupaGreenPrimary,
                selectedTextColor = KupaGreenPrimary,
                indicatorColor = KupaGreenPrimary.copy(alpha = 0.15f)
              ),
              modifier = Modifier.testTag("nav_menu")
            )

            // Cart Tab (with badge)
            NavigationBarItem(
              selected = selectedTab == BottomTab.CART,
              onClick = { showCartSheet = true },
              icon = {
                BadgedBox(
                  badge = {
                    if (totalCartCount > 0) {
                      Badge(containerColor = KupaRedAlert) {
                        Text(text = "$totalCartCount", color = Color.White, fontSize = 10.sp)
                      }
                    }
                  }
                ) {
                  Icon(
                    imageVector = Icons.Filled.ShoppingCart,
                    contentDescription = "Cart"
                  )
                }
              },
              label = {
                Text(
                  text = if (language == AppLanguage.ARABIC) BottomTab.CART.titleAr else BottomTab.CART.titleEn,
                  fontSize = 11.sp
                )
              },
              colors = NavigationBarItemDefaults.colors(
                selectedIconColor = KupaGreenPrimary,
                selectedTextColor = KupaGreenPrimary,
                indicatorColor = KupaGreenPrimary.copy(alpha = 0.15f)
              ),
              modifier = Modifier.testTag("nav_cart")
            )

            // Profile / More Tab
            NavigationBarItem(
              selected = selectedTab == BottomTab.PROFILE,
              onClick = { selectedTab = BottomTab.PROFILE },
              icon = {
                Icon(
                  imageVector = if (selectedTab == BottomTab.PROFILE) Icons.Filled.Person else Icons.Outlined.Person,
                  contentDescription = "Profile"
                )
              },
              label = {
                Text(
                  text = if (language == AppLanguage.ARABIC) BottomTab.PROFILE.titleAr else BottomTab.PROFILE.titleEn,
                  fontSize = 11.sp
                )
              },
              colors = NavigationBarItemDefaults.colors(
                selectedIconColor = KupaGreenPrimary,
                selectedTextColor = KupaGreenPrimary,
                indicatorColor = KupaGreenPrimary.copy(alpha = 0.15f)
              ),
              modifier = Modifier.testTag("nav_profile")
            )
          }
        }
      }
    ) { innerPadding ->
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
      ) {
        Crossfade(targetState = currentDestination, label = "screen_crossfade") { dest ->
          when (dest) {
            AppDestination.SPLASH -> {
              // Splash Screen matching 1st screen in reference
              Box(
                modifier = Modifier
                  .fillMaxSize()
                  .background(KupaGreenPrimary),
                contentAlignment = Alignment.Center
              ) {
                Column(
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.Center
                ) {
                  KupaBrandLogo(isWhite = true, showTagline = true)
                }
              }
            }

            AppDestination.ONBOARDING -> {
              OnboardingScreen(
                language = language,
                onFinishOnboarding = { currentDestination = AppDestination.MAIN },
                onGoToSignIn = { currentDestination = AppDestination.AUTH }
              )
            }

            AppDestination.AUTH -> {
              AuthScreen(
                language = language,
                onAuthSuccess = { currentDestination = AppDestination.MAIN }
              )
            }

            AppDestination.MAIN -> {
              when (selectedTab) {
                BottomTab.HOME -> {
                  HomeScreen(
                    foodItems = foodItems,
                    favoriteIds = favoriteIds,
                    language = language,
                    activeOrder = activeOrder,
                    unreadNotificationCount = unreadNotifications,
                    onToggleFavorite = { FoodRepository.toggleFavorite(it) },
                    onSelectFood = { selectedFoodForCustomization = it },
                    onQuickAdd = { food ->
                      FoodRepository.addToCart(food, quantity = 1)
                    },
                    onOpenNotifications = { showNotifications = true },
                    onOpenLiveTracking = { currentDestination = AppDestination.LIVE_TRACKING },
                    onSwitchLanguage = {
                      val newLang = if (language == AppLanguage.ARABIC) AppLanguage.ENGLISH else AppLanguage.ARABIC
                      FoodRepository.setLanguage(newLang)
                    },
                    onBannerOrderNow = {
                      val bannerFood = foodItems.find { it.id == "f5" } ?: foodItems.first()
                      selectedFoodForCustomization = bannerFood
                    }
                  )
                }

                BottomTab.MENU -> {
                  MenuScreen(
                    foodItems = foodItems,
                    favoriteIds = favoriteIds,
                    language = language,
                    onToggleFavorite = { FoodRepository.toggleFavorite(it) },
                    onSelectFood = { selectedFoodForCustomization = it },
                    onQuickAdd = { food ->
                      FoodRepository.addToCart(food, quantity = 1)
                    }
                  )
                }

                BottomTab.CART -> {
                  // Fallback if rendered directly
                  HomeScreen(
                    foodItems = foodItems,
                    favoriteIds = favoriteIds,
                    language = language,
                    activeOrder = activeOrder,
                    unreadNotificationCount = unreadNotifications,
                    onToggleFavorite = { FoodRepository.toggleFavorite(it) },
                    onSelectFood = { selectedFoodForCustomization = it },
                    onQuickAdd = { food ->
                      FoodRepository.addToCart(food, quantity = 1)
                    },
                    onOpenNotifications = { showNotifications = true },
                    onOpenLiveTracking = { currentDestination = AppDestination.LIVE_TRACKING },
                    onSwitchLanguage = {
                      val newLang = if (language == AppLanguage.ARABIC) AppLanguage.ENGLISH else AppLanguage.ARABIC
                      FoodRepository.setLanguage(newLang)
                    },
                    onBannerOrderNow = {
                      val bannerFood = foodItems.find { it.id == "f5" } ?: foodItems.first()
                      selectedFoodForCustomization = bannerFood
                    }
                  )
                }

                BottomTab.PROFILE -> {
                  val favFoods = foodItems.filter { favoriteIds.contains(it.id) }
                  ProfileScreen(
                    favoriteFoods = favFoods,
                    orderHistory = orderHistory,
                    language = language,
                    onReorder = { order ->
                      FoodRepository.reorderPastOrder(order)
                      showCartSheet = true
                    },
                    onQuickAddFood = { food ->
                      FoodRepository.addToCart(food, quantity = 1)
                      showCartSheet = true
                    },
                    onOpenDashboard = { currentDestination = AppDestination.RESTAURANT_DASHBOARD },
                    onOpenSupportChat = { showSupportChat = true },
                    onOpenLiveTracking = { ord ->
                      currentDestination = AppDestination.LIVE_TRACKING
                    },
                    onSwitchLanguage = {
                      val newLang = if (language == AppLanguage.ARABIC) AppLanguage.ENGLISH else AppLanguage.ARABIC
                      FoodRepository.setLanguage(newLang)
                    },
                    onSignOut = { currentDestination = AppDestination.AUTH }
                  )
                }
              }
            }

            AppDestination.LIVE_TRACKING -> {
              LiveTrackingScreen(
                order = activeOrder ?: orderHistory.firstOrNull(),
                language = language,
                onOpenSupportChat = { showSupportChat = true },
                onOpenRatingDialog = { showRatingDialog = true },
                onBack = { currentDestination = AppDestination.MAIN }
              )
            }

            AppDestination.RESTAURANT_DASHBOARD -> {
              RestaurantDashboardScreen(
                stats = restaurantStats,
                menuItems = foodItems,
                reviews = reviews,
                language = language,
                onToggleAvailability = { FoodRepository.toggleItemAvailability(it) },
                onAddNewDish = { FoodRepository.addNewDish(it) },
                onBack = { currentDestination = AppDestination.MAIN }
              )
            }

            AppDestination.ORDER_CONFIRMATION -> {
              OrderConfirmationScreen(
                order = lastCompletedOrder,
                language = language,
                onTrackOrder = { currentDestination = AppDestination.LIVE_TRACKING },
                onGoToMenu = {
                  selectedTab = BottomTab.MENU
                  currentDestination = AppDestination.MAIN
                }
              )
            }
          }
        }
      }
    }

    // Item Detail / Customization Dialog (Matching 10th screen in screenshot)
    selectedFoodForCustomization?.let { food ->
      ItemDetailDialog(
        food = food,
        language = language,
        onDismiss = { selectedFoodForCustomization = null },
        onAddToCart = { quantity, sauces, toppings, notes ->
          FoodRepository.addToCart(food, quantity, sauces, toppings, notes)
          selectedFoodForCustomization = null
        }
      )
    }

    // Cart & Checkout Sheet (Multi payment, addresses, coupons)
    if (showCartSheet) {
      CartCheckoutSheet(
        cartItems = cartItems,
        language = language,
        appliedCoupon = appliedCoupon,
        onDismiss = { showCartSheet = false },
        onUpdateQuantity = { id, delta -> FoodRepository.updateCartQuantity(id, delta) },
        onRemoveItem = { id -> FoodRepository.removeFromCart(id) },
        onApplyCoupon = { code -> FoodRepository.applyCoupon(code) },
        onRemoveCoupon = { FoodRepository.removeCoupon() },
        onPlaceOrder = { address, paymentMethod ->
          val newOrder = FoodRepository.placeOrder(address, paymentMethod)
          lastCompletedOrder = newOrder
          showCartSheet = false
          currentDestination = AppDestination.ORDER_CONFIRMATION
        }
      )
    }

    // 24/7 Live Support Chat Dialog
    if (showSupportChat) {
      SupportChatDialog(
        messages = chatMessages,
        language = language,
        onDismiss = { showSupportChat = false },
        onSendMessage = { FoodRepository.sendSupportMessage(it) }
      )
    }

    // Rating Dialog for Restaurant and Courier
    if (showRatingDialog) {
      RatingDialog(
        language = language,
        onDismiss = { showRatingDialog = false },
        onSubmit = { resRating, courierRating, tags, comment ->
          FoodRepository.submitReview(resRating, courierRating, tags, comment)
          showRatingDialog = false
        }
      )
    }

    // Notifications Center Sheet
    if (showNotifications) {
      NotificationSheet(
        notifications = notifications,
        language = language,
        onDismiss = { showNotifications = false },
        onMarkAllRead = { FoodRepository.markAllNotificationsRead() }
      )
    }
  }
}
