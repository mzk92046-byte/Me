package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import com.example.model.Order
import com.example.ui.theme.*

@Composable
fun ProfileScreen(
  favoriteFoods: List<FoodItem>,
  orderHistory: List<Order>,
  language: AppLanguage,
  onReorder: (Order) -> Unit,
  onQuickAddFood: (FoodItem) -> Unit,
  onOpenDashboard: () -> Unit,
  onOpenSupportChat: () -> Unit,
  onOpenLiveTracking: (Order) -> Unit,
  onSwitchLanguage: () -> Unit,
  onSignOut: () -> Unit
) {
  var selectedTab by remember { mutableIntStateOf(0) } // 0: Favorites & Orders, 1: Settings & Portal
  val currency = if (language == AppLanguage.ARABIC) "ر.س" else "SAR"

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .padding(horizontal = 16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    item { Spacer(modifier = Modifier.height(10.dp)) }

    // User Profile Card
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box(
            modifier = Modifier
              .size(60.dp)
              .background(KupaGreenLight, CircleShape),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.Person,
              contentDescription = "Avatar",
              tint = KupaGreenPrimary,
              modifier = Modifier.size(34.dp)
            )
          }

          Spacer(modifier = Modifier.width(14.dp))

          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = if (language == AppLanguage.ARABIC) "محمد العتيبي" else "Mohammed Al-Otaibi",
              fontSize = 17.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface
            )
            Text(
              text = "customer@kupa.com • +966 50 987 6543",
              fontSize = 11.sp,
              color = TextSecondary
            )
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(top = 4.dp)
            ) {
              Box(
                modifier = Modifier
                  .background(Color(0xFFFFF8E1), RoundedCornerShape(8.dp))
                  .padding(horizontal = 8.dp, vertical = 2.dp)
              ) {
                Text(
                  text = if (language == AppLanguage.ARABIC) "عضو ذهبي VIP (450 نقطة)" else "Gold VIP (450 pts)",
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFFF57F17)
                )
              }
            }
          }
        }
      }
    }

    // Quick Portal Actions: Restaurant Dashboard & 24/7 Live Support
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        // Restaurant Dashboard Button
        Card(
          modifier = Modifier
            .weight(1f)
            .clickable { onOpenDashboard() }
            .testTag("open_restaurant_dashboard_card"),
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = KupaGreenLight)
        ) {
          Column(modifier = Modifier.padding(14.dp)) {
            Icon(
              imageVector = Icons.Default.Storefront,
              contentDescription = null,
              tint = KupaGreenPrimary,
              modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = if (language == AppLanguage.ARABIC) "لوحة تحكم المطعم" else "Restaurant Dashboard",
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              color = KupaGreenDark
            )
            Text(
              text = if (language == AppLanguage.ARABIC) "الأرباح وإدارة الأطباق" else "Manage menu & sales",
              fontSize = 10.sp,
              color = KupaGreenPrimary
            )
          }
        }

        // 24/7 Live Chat Support Button
        Card(
          modifier = Modifier
            .weight(1f)
            .clickable { onOpenSupportChat() }
            .testTag("open_support_chat_card"),
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0))
        ) {
          Column(modifier = Modifier.padding(14.dp)) {
            Icon(
              imageVector = Icons.Default.SupportAgent,
              contentDescription = null,
              tint = KupaOrangeAccent,
              modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = if (language == AppLanguage.ARABIC) "دعم فني فوري 24/7" else "24/7 Live Support",
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              color = Color(0xFFE65100)
            )
            Text(
              text = if (language == AppLanguage.ARABIC) "متاح دائماً لحل المشاكل" else "Instant Chat Help",
              fontSize = 10.sp,
              color = Color(0xFFEF6C00)
            )
          }
        }
      }
    }

    // Saved Favorites Section ("حفظ الطلبات المفضلة للعملاء لسهولة إعادة الطلب")
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = if (language == AppLanguage.ARABIC) "أطباقك المفضلة (Favorites)" else "Your Favorite Meals",
          fontWeight = FontWeight.Bold,
          fontSize = 16.sp
        )
        Text(
          text = "${favoriteFoods.size} ${if (language == AppLanguage.ARABIC) "أطباق" else "meals"}",
          fontSize = 12.sp,
          color = TextSecondary
        )
      }
    }

    if (favoriteFoods.isEmpty()) {
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
          Text(
            text = if (language == AppLanguage.ARABIC) "لم تضف أطباقاً إلى المفضلة بعد. اضغط على أيقونة القلب في أي وجبة لحفظها هنا لسهولة إعادة الطلب!" else "No favorites added yet. Tap the heart on any food card to save it for 1-tap reordering!",
            fontSize = 12.sp,
            color = TextSecondary,
            modifier = Modifier.padding(16.dp)
          )
        }
      }
    } else {
      items(favoriteFoods) { food ->
        val title = if (language == AppLanguage.ARABIC) food.nameAr else food.nameEn
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            AsyncImage(
              model = food.imageUrl,
              contentDescription = title,
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(12.dp))
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
              )
              Text(
                text = "${food.price} $currency",
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                color = KupaGreenPrimary
              )
            }

            // 1-Tap Quick Order Button
            Button(
              onClick = { onQuickAddFood(food) },
              modifier = Modifier
                .height(34.dp)
                .testTag("quick_order_fav_${food.id}"),
              shape = RoundedCornerShape(17.dp),
              colors = ButtonDefaults.buttonColors(containerColor = KupaGreenPrimary),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
            ) {
              Icon(
                imageVector = Icons.Default.AddShoppingCart,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(14.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = if (language == AppLanguage.ARABIC) "إعادة الطلب" else "Re-order",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
              )
            }
          }
        }
      }
    }

    // Past Orders History
    item {
      Text(
        text = if (language == AppLanguage.ARABIC) "سجل الطلبات السابقة" else "Past Orders History",
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        modifier = Modifier.padding(top = 10.dp)
      )
    }

    items(orderHistory) { ord ->
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(1.dp)
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column {
              Text(
                text = "#${ord.id}",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
              )
              Text(
                text = ord.address,
                fontSize = 11.sp,
                color = TextSecondary,
                maxLines = 1
              )
            }

            Text(
              text = "%.2f %s".format(ord.total, currency),
              fontSize = 14.sp,
              fontWeight = FontWeight.Black,
              color = KupaGreenPrimary
            )
          }

          Spacer(modifier = Modifier.height(10.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
          ) {
            OutlinedButton(
              onClick = { onOpenLiveTracking(ord) },
              modifier = Modifier.height(32.dp),
              shape = RoundedCornerShape(16.dp),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
            ) {
              Text(
                text = if (language == AppLanguage.ARABIC) "تتبع الحالة" else "Track Status",
                fontSize = 11.sp,
                color = KupaGreenPrimary
              )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(
              onClick = { onReorder(ord) },
              modifier = Modifier
                .height(32.dp)
                .testTag("reorder_history_btn_${ord.id}"),
              shape = RoundedCornerShape(16.dp),
              colors = ButtonDefaults.buttonColors(containerColor = KupaGreenPrimary),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
            ) {
              Icon(imageVector = Icons.Default.Replay, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = if (language == AppLanguage.ARABIC) "إعادة طلب الوجبة" else "Re-order",
                fontSize = 11.sp,
                color = Color.White,
                fontWeight = FontWeight.Bold
              )
            }
          }
        }
      }
    }

    // Language & Sign Out Actions
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          // Language Switch
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clickable { onSwitchLanguage() }
              .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(imageVector = Icons.Default.Language, contentDescription = null, tint = KupaGreenPrimary)
              Spacer(modifier = Modifier.width(12.dp))
              Text(text = if (language == AppLanguage.ARABIC) "تغيير لغة التطبيق" else "Change Language", fontSize = 13.sp)
            }
            Text(text = language.displayName, fontSize = 12.sp, color = KupaGreenPrimary, fontWeight = FontWeight.Bold)
          }

          Divider(modifier = Modifier.padding(vertical = 4.dp), color = BorderLight)

          // Sign out
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clickable { onSignOut() }
              .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(imageVector = Icons.Default.ExitToApp, contentDescription = null, tint = KupaRedAlert)
            Spacer(modifier = Modifier.width(12.dp))
            Text(
              text = if (language == AppLanguage.ARABIC) "تسجيل الخروج" else "Sign Out",
              fontSize = 13.sp,
              color = KupaRedAlert,
              fontWeight = FontWeight.SemiBold
            )
          }
        }
      }
    }

    item { Spacer(modifier = Modifier.height(80.dp)) }
  }
}
