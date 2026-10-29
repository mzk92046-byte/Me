package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.AppLanguage
import com.example.model.FoodItem
import com.example.model.Order
import com.example.model.OrderStatus
import com.example.ui.components.FoodCard
import com.example.ui.components.KupaBrandLogo
import com.example.ui.theme.*

@Composable
fun HomeScreen(
  foodItems: List<FoodItem>,
  favoriteIds: Set<String>,
  language: AppLanguage,
  activeOrder: Order?,
  unreadNotificationCount: Int,
  onToggleFavorite: (String) -> Unit,
  onSelectFood: (FoodItem) -> Unit,
  onQuickAdd: (FoodItem) -> Unit,
  onOpenNotifications: () -> Unit,
  onOpenLiveTracking: () -> Unit,
  onSwitchLanguage: () -> Unit,
  onBannerOrderNow: () -> Unit
) {
  var searchQuery by remember { mutableStateOf("") }
  var selectedCategory by remember { mutableStateOf("All") }

  val categories = if (language == AppLanguage.ARABIC) {
    listOf("All" to "الكل", "Top of Week" to "أطباق الأسبوع", "Meals" to "وجبات رئيسية", "Breakfast" to "إفطار", "Lunch" to "غداء صحي")
  } else {
    listOf("All" to "All", "Top of Week" to "Top of Week", "Meals" to "Meals", "Breakfast" to "Breakfast", "Lunch" to "Lunch")
  }

  val filteredFoods = remember(foodItems, searchQuery, selectedCategory) {
    foodItems.filter { item ->
      val matchesSearch = searchQuery.isBlank() ||
          item.nameEn.contains(searchQuery, ignoreCase = true) ||
          item.nameAr.contains(searchQuery, ignoreCase = true)
      val matchesCategory = selectedCategory == "All" || item.categoryEn == selectedCategory
      matchesSearch && matchesCategory
    }
  }

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .padding(horizontal = 16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    item { Spacer(modifier = Modifier.height(6.dp)) }

    // Top Header: Address & Notification & Language Switcher
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        // Delivery Address Info matching reference screenshot
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = if (language == AppLanguage.ARABIC) "التوصيل إلى المنزل" else "Delivery to Home",
            fontSize = 12.sp,
            color = TextSecondary,
            fontWeight = FontWeight.Medium
          )
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = 2.dp)
          ) {
            Icon(
              imageVector = Icons.Default.LocationOn,
              contentDescription = null,
              tint = KupaGreenPrimary,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = if (language == AppLanguage.ARABIC) "حي العليا، شارع التحلية • 2.5 كم" else "Al-Olaya St, Riyadh • 2.5km",
              fontSize = 13.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface
            )
          }
        }

        // Language toggle pill
        Surface(
          modifier = Modifier
            .clickable { onSwitchLanguage() }
            .clip(RoundedCornerShape(12.dp))
            .testTag("language_toggle_btn"),
          color = MaterialTheme.colorScheme.surfaceVariant,
          shape = RoundedCornerShape(12.dp)
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              imageVector = Icons.Default.Language,
              contentDescription = "Language",
              tint = KupaGreenPrimary,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = if (language == AppLanguage.ARABIC) "EN" else "عربي",
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = KupaGreenPrimary
            )
          }
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Notification Bell with badge
        IconButton(
          onClick = onOpenNotifications,
          modifier = Modifier
            .size(42.dp)
            .background(MaterialTheme.colorScheme.surface, CircleShape)
            .testTag("notification_bell_btn")
        ) {
          BadgedBox(
            badge = {
              if (unreadNotificationCount > 0) {
                Badge(containerColor = KupaRedAlert) {
                  Text(text = "$unreadNotificationCount", color = Color.White, fontSize = 10.sp)
                }
              }
            }
          ) {
            Icon(
              imageVector = Icons.Default.NotificationsNone,
              contentDescription = "Notifications",
              tint = MaterialTheme.colorScheme.onSurface
            )
          }
        }
      }
    }

    // Active Order Live Tracking Banner if order placed
    if (activeOrder != null && activeOrder.status != OrderStatus.DELIVERED) {
      item {
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpenLiveTracking() }
            .testTag("active_order_tracking_banner"),
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = Color(0xFF1B5E20))
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(
              modifier = Modifier
                .size(42.dp)
                .background(Color.White.copy(alpha = 0.2f), CircleShape),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Default.DeliveryDining,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(26.dp)
              )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = if (language == AppLanguage.ARABIC) "طلبك #${activeOrder.id} في الطريق!" else "Order #${activeOrder.id} is On The Way!",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
              )
              Text(
                text = if (language == AppLanguage.ARABIC) "المندوب طارق يقترب • اضغط لمشاهدة الخريطة 🛵" else "Courier is approaching • Tap to track live 🛵",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 11.sp
              )
            }

            Icon(
              imageVector = Icons.Default.ChevronRight,
              contentDescription = "Open",
              tint = Color.White
            )
          }
        }
      }
    }

    // Search bar
    item {
      OutlinedTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        placeholder = {
          Text(
            text = if (language == AppLanguage.ARABIC) "ابحث عن طبقك المفضل أو الوجبات..." else "Search your favorite meals...",
            fontSize = 13.sp,
            color = TextMuted
          )
        },
        leadingIcon = {
          Icon(
            imageVector = Icons.Default.Search,
            contentDescription = "Search",
            tint = KupaGreenPrimary
          )
        },
        trailingIcon = {
          if (searchQuery.isNotBlank()) {
            IconButton(onClick = { searchQuery = "" }) {
              Icon(imageVector = Icons.Default.Close, contentDescription = "Clear")
            }
          }
        },
        modifier = Modifier
          .fillMaxWidth()
          .testTag("home_search_bar"),
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
          focusedContainerColor = MaterialTheme.colorScheme.surface,
          unfocusedContainerColor = MaterialTheme.colorScheme.surface,
          focusedBorderColor = KupaGreenPrimary,
          unfocusedBorderColor = BorderLight
        ),
        singleLine = true
      )
    }

    // Promotional Hero Banner matching reference screenshot ("Chicken Fried Rice - Discount 25% - Order Now")
    item {
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .height(145.dp)
          .clip(RoundedCornerShape(20.dp))
          .clickable { onBannerOrderNow() }
          .testTag("promo_hero_banner"),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(4.dp)
      ) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.horizontalGradient(
                colors = listOf(Color(0xFF0E8345), Color(0xFF159952), Color(0xFF2E7D32))
              )
            )
        ) {
          Row(
            modifier = Modifier
              .fillMaxSize()
              .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.Center
            ) {
              Text(
                text = if (language == AppLanguage.ARABIC) "أرز الدجاج المقلي المقرمش" else "Chicken Fried Rice",
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                color = Color.White
              )

              Spacer(modifier = Modifier.height(4.dp))

              Text(
                text = if (language == AppLanguage.ARABIC) "خصم حصري 25% اليوم" else "Discount 25% Off Today",
                fontSize = 12.sp,
                color = Color(0xFFFFD54F),
                fontWeight = FontWeight.Bold
              )

              Spacer(modifier = Modifier.height(10.dp))

              Button(
                onClick = onBannerOrderNow,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                modifier = Modifier.height(34.dp)
              ) {
                Text(
                  text = if (language == AppLanguage.ARABIC) "اطلب الآن" else "Order Now",
                  color = KupaGreenPrimary,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold
                )
              }
            }

            // Food circular plate image
            Box(
              modifier = Modifier
                .size(110.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.2f)),
              contentAlignment = Alignment.Center
            ) {
              AsyncImage(
                model = "https://images.unsplash.com/photo-1603133872878-684f208fb84b?auto=format&fit=crop&w=400&q=80",
                contentDescription = "Chicken Fried Rice",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                  .size(98.dp)
                  .clip(CircleShape)
              )
            }
          }
        }
      }
    }

    // Category Tabs
    item {
      LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        items(categories) { (key, label) ->
          val isSelected = selectedCategory == key
          FilterChip(
            selected = isSelected,
            onClick = { selectedCategory = key },
            label = {
              Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
              )
            },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = KupaGreenPrimary,
              selectedLabelColor = Color.White,
              containerColor = MaterialTheme.colorScheme.surface
            ),
            shape = RoundedCornerShape(20.dp)
          )
        }
      }
    }

    // "Top of Week" Header
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = if (language == AppLanguage.ARABIC) "أطباق الأسبوع الأكثر طلباً (Top of Week)" else "Top of Week",
          fontSize = 16.sp,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface
        )
        Text(
          text = if (language == AppLanguage.ARABIC) "عرض الكل" else "View All",
          fontSize = 12.sp,
          color = KupaGreenPrimary,
          fontWeight = FontWeight.SemiBold
        )
      }
    }

    // Grid / List of Food Items (2 cards per row)
    items(filteredFoods.chunked(2)) { pair ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        pair.forEach { food ->
          FoodCard(
            food = food,
            language = language,
            isFavorite = favoriteIds.contains(food.id),
            onToggleFavorite = { onToggleFavorite(food.id) },
            onClick = { onSelectFood(food) },
            onQuickAdd = { onQuickAdd(food) },
            modifier = Modifier.weight(1f)
          )
        }
        if (pair.size == 1) {
          Spacer(modifier = Modifier.weight(1f))
        }
      }
    }

    item { Spacer(modifier = Modifier.height(80.dp)) }
  }
}
