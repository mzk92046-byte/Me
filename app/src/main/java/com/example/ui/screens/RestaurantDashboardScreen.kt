package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.AppLanguage
import com.example.model.FoodItem
import com.example.model.RestaurantReview
import com.example.model.RestaurantStats
import com.example.ui.theme.*
import java.util.UUID

@Composable
fun RestaurantDashboardScreen(
  stats: RestaurantStats,
  menuItems: List<FoodItem>,
  reviews: List<RestaurantReview>,
  language: AppLanguage,
  onToggleAvailability: (String) -> Unit,
  onAddNewDish: (FoodItem) -> Unit,
  onBack: () -> Unit
) {
  var showAddDishDialog by remember { mutableStateOf(false) }
  val currency = if (language == AppLanguage.ARABIC) "ر.س" else "SAR"

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    // Header
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .background(MaterialTheme.colorScheme.surface)
        .padding(horizontal = 16.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) {
          Icon(
            imageVector = Icons.Default.ArrowBack,
            contentDescription = "Back",
            tint = MaterialTheme.colorScheme.onSurface
          )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Column {
          Text(
            text = if (language == AppLanguage.ARABIC) "لوحة تحكم شريك KUPA" else "KUPA Partner Dashboard",
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
          )
          Text(
            text = if (language == AppLanguage.ARABIC) "إدارة المطعم، الأرباح، وتوفر الأطباق" else "Manage restaurant, earnings & menu",
            fontSize = 11.sp,
            color = TextSecondary
          )
        }
      }

      FloatingActionButton(
        onClick = { showAddDishDialog = true },
        modifier = Modifier
          .size(40.dp)
          .testTag("add_dish_fab"),
        containerColor = KupaGreenPrimary,
        contentColor = Color.White
      ) {
        Icon(imageVector = Icons.Default.Add, contentDescription = "Add Dish", modifier = Modifier.size(20.dp))
      }
    }

    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      // 4 Metric KPI Cards
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            // Today Sales
            Card(
              modifier = Modifier.weight(1f),
              shape = RoundedCornerShape(16.dp),
              colors = CardDefaults.cardColors(containerColor = KupaGreenLight)
            ) {
              Column(modifier = Modifier.padding(14.dp)) {
                Icon(
                  imageVector = Icons.Default.TrendingUp,
                  contentDescription = null,
                  tint = KupaGreenPrimary,
                  modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                  text = if (language == AppLanguage.ARABIC) "مبيعات اليوم" else "Today's Sales",
                  fontSize = 11.sp,
                  color = KupaGreenDark
                )
                Text(
                  text = "%.2f %s".format(stats.todaySales, currency),
                  fontSize = 16.sp,
                  fontWeight = FontWeight.Black,
                  color = KupaGreenPrimary
                )
              }
            }

            // Total Orders
            Card(
              modifier = Modifier.weight(1f),
              shape = RoundedCornerShape(16.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              elevation = CardDefaults.cardElevation(2.dp)
            ) {
              Column(modifier = Modifier.padding(14.dp)) {
                Icon(
                  imageVector = Icons.Default.Receipt,
                  contentDescription = null,
                  tint = KupaOrangeAccent,
                  modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                  text = if (language == AppLanguage.ARABIC) "إجمالي الطلبات" else "Total Orders",
                  fontSize = 11.sp,
                  color = TextSecondary
                )
                Text(
                  text = "${stats.totalOrders}",
                  fontSize = 16.sp,
                  fontWeight = FontWeight.Black,
                  color = MaterialTheme.colorScheme.onSurface
                )
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            // Rating
            Card(
              modifier = Modifier.weight(1f),
              shape = RoundedCornerShape(16.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              elevation = CardDefaults.cardElevation(2.dp)
            ) {
              Column(modifier = Modifier.padding(14.dp)) {
                Icon(
                  imageVector = Icons.Default.Star,
                  contentDescription = null,
                  tint = KupaYellowStar,
                  modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                  text = if (language == AppLanguage.ARABIC) "متوسط التقييم" else "Avg Rating",
                  fontSize = 11.sp,
                  color = TextSecondary
                )
                Text(
                  text = "${stats.averageRating} ★",
                  fontSize = 16.sp,
                  fontWeight = FontWeight.Black,
                  color = MaterialTheme.colorScheme.onSurface
                )
              }
            }

            // Active Deliveries
            Card(
              modifier = Modifier.weight(1f),
              shape = RoundedCornerShape(16.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              elevation = CardDefaults.cardElevation(2.dp)
            ) {
              Column(modifier = Modifier.padding(14.dp)) {
                Icon(
                  imageVector = Icons.Default.DeliveryDining,
                  contentDescription = null,
                  tint = KupaGreenSecondary,
                  modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                  text = if (language == AppLanguage.ARABIC) "توصيلات جارية" else "Active Deliveries",
                  fontSize = 11.sp,
                  color = TextSecondary
                )
                Text(
                  text = "${stats.activeDeliveries}",
                  fontSize = 16.sp,
                  fontWeight = FontWeight.Black,
                  color = KupaGreenSecondary
                )
              }
            }
          }
        }
      }

      // Menu Management Section
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = if (language == AppLanguage.ARABIC) "إدارة قائمة الأطباق وتوفرها" else "Menu Item Availability",
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp
          )
          Text(
            text = "${menuItems.size} ${if (language == AppLanguage.ARABIC) "أطباق" else "dishes"}",
            fontSize = 12.sp,
            color = TextSecondary
          )
        }
      }

      items(menuItems) { dish ->
        val title = if (language == AppLanguage.ARABIC) dish.nameAr else dish.nameEn
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(
            containerColor = if (dish.isAvailable) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant
          ),
          elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            AsyncImage(
              model = dish.imageUrl,
              contentDescription = title,
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(10.dp))
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                maxLines = 1
              )
              Text(
                text = "${dish.price} $currency • ${dish.calories} kcal",
                fontSize = 11.sp,
                color = KupaGreenPrimary,
                fontWeight = FontWeight.SemiBold
              )
              Text(
                text = if (dish.isAvailable)
                  (if (language == AppLanguage.ARABIC) "متاح للطلب الآن" else "Available")
                else
                  (if (language == AppLanguage.ARABIC) "غير متاح (نفد)" else "Sold Out"),
                fontSize = 10.sp,
                color = if (dish.isAvailable) KupaGreenPrimary else KupaRedAlert,
                fontWeight = FontWeight.Bold
              )
            }

            // Switch to toggle availability
            Switch(
              checked = dish.isAvailable,
              onCheckedChange = { onToggleAvailability(dish.id) },
              colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = KupaGreenPrimary
              ),
              modifier = Modifier.testTag("toggle_dish_${dish.id}")
            )
          }
        }
      }

      // Recent Customer Reviews
      if (reviews.isNotEmpty()) {
        item {
          Text(
            text = if (language == AppLanguage.ARABIC) "أحدث تقييمات العملاء" else "Recent Customer Reviews",
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            modifier = Modifier.padding(top = 10.dp)
          )
        }

        items(reviews) { rev ->
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
          ) {
            Column(modifier = Modifier.padding(12.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Row {
                  repeat(rev.restaurantRating) {
                    Icon(
                      imageVector = Icons.Default.Star,
                      contentDescription = null,
                      tint = KupaYellowStar,
                      modifier = Modifier.size(14.dp)
                    )
                  }
                }
                Text(text = rev.date, fontSize = 10.sp, color = TextMuted)
              }
              if (rev.tags.isNotEmpty()) {
                Text(
                  text = rev.tags.joinToString(" • "),
                  fontSize = 11.sp,
                  color = KupaGreenPrimary,
                  fontWeight = FontWeight.SemiBold,
                  modifier = Modifier.padding(vertical = 4.dp)
                )
              }
              if (rev.comment.isNotBlank()) {
                Text(
                  text = "\"${rev.comment}\"",
                  fontSize = 12.sp,
                  color = TextSecondary
                )
              }
            }
          }
        }
      }
    }
  }

  // Dialog to Add New Dish
  if (showAddDishDialog) {
    var newNameEn by remember { mutableStateOf("") }
    var newNameAr by remember { mutableStateOf("") }
    var newPrice by remember { mutableStateOf("30.00") }
    var newCategory by remember { mutableStateOf("Meals") }
    var newCalories by remember { mutableStateOf("550") }

    AlertDialog(
      onDismissRequest = { showAddDishDialog = false },
      title = {
        Text(
          text = if (language == AppLanguage.ARABIC) "إضافة طبق جديد للمطعم" else "Add New Dish",
          fontWeight = FontWeight.Bold
        )
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = newNameAr,
            onValueChange = { newNameAr = it },
            label = { Text("اسم الطبق (بالعربية)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
          )
          OutlinedTextField(
            value = newNameEn,
            onValueChange = { newNameEn = it },
            label = { Text("Name in English") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
          )
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
              value = newPrice,
              onValueChange = { newPrice = it },
              label = { Text("السعر ($currency)") },
              modifier = Modifier.weight(1f),
              singleLine = true
            )
            OutlinedTextField(
              value = newCalories,
              onValueChange = { newCalories = it },
              label = { Text("سعرات (kcal)") },
              modifier = Modifier.weight(1f),
              singleLine = true
            )
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            if (newNameAr.isNotBlank() || newNameEn.isNotBlank()) {
              val p = newPrice.toDoubleOrNull() ?: 25.0
              val cal = newCalories.toIntOrNull() ?: 500
              val newDish = FoodItem(
                id = UUID.randomUUID().toString(),
                nameEn = if (newNameEn.isNotBlank()) newNameEn else newNameAr,
                nameAr = if (newNameAr.isNotBlank()) newNameAr else newNameEn,
                categoryEn = newCategory,
                categoryAr = "وجبات خاصة",
                price = p,
                rating = 5.0,
                reviewsCount = 1,
                prepTime = "15-20 min",
                calories = cal,
                imageUrl = "https://images.unsplash.com/photo-1555939594-58d7cb561ad1?auto=format&fit=crop&w=600&q=80",
                descriptionEn = "Chef signature creation freshly prepared with premium local ingredients.",
                descriptionAr = "طبق خاص من إعداد الشيف محضر من أفضل المكونات الطازجة والتوابل الشهية.",
                isAvailable = true
              )
              onAddNewDish(newDish)
              showAddDishDialog = false
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = KupaGreenPrimary)
        ) {
          Text(if (language == AppLanguage.ARABIC) "إضافة الطبق" else "Add Dish", color = Color.White)
        }
      },
      dismissButton = {
        TextButton(onClick = { showAddDishDialog = false }) {
          Text(if (language == AppLanguage.ARABIC) "إلغاء" else "Cancel")
        }
      }
    )
  }
}
