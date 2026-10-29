package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.AppLanguage
import com.example.model.FoodItem
import com.example.ui.theme.*

@Composable
fun FoodCard(
  food: FoodItem,
  language: AppLanguage,
  isFavorite: Boolean,
  onToggleFavorite: () -> Unit,
  onClick: () -> Unit,
  onQuickAdd: () -> Unit,
  modifier: Modifier = Modifier
) {
  val title = if (language == AppLanguage.ARABIC) food.nameAr else food.nameEn
  val currency = if (language == AppLanguage.ARABIC) "ر.س" else "SAR"

  Card(
    modifier = modifier
      .width(175.dp)
      .clip(RoundedCornerShape(18.dp))
      .clickable { onClick() }
      .testTag("food_card_${food.id}"),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      // Image box with Favorite and Rating badge
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(125.dp)
      ) {
        AsyncImage(
          model = food.imageUrl,
          contentDescription = title,
          contentScale = ContentScale.Crop,
          modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
        )

        // Rating badge
        Row(
          modifier = Modifier
            .padding(8.dp)
            .align(Alignment.TopStart)
            .background(Color.Black.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
            .padding(horizontal = 7.dp, vertical = 3.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(
            imageVector = Icons.Default.Star,
            contentDescription = "Rating",
            tint = KupaYellowStar,
            modifier = Modifier.size(13.dp)
          )
          Spacer(modifier = Modifier.width(3.dp))
          Text(
            text = "${food.rating}",
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
          )
        }

        // Favorite Heart Button
        IconButton(
          onClick = onToggleFavorite,
          modifier = Modifier
            .padding(6.dp)
            .size(34.dp)
            .align(Alignment.TopEnd)
            .background(Color.White.copy(alpha = 0.85f), CircleShape)
            .testTag("favorite_btn_${food.id}")
        ) {
          Icon(
            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
            contentDescription = "Favorite",
            tint = if (isFavorite) KupaRedAlert else Color.Gray,
            modifier = Modifier.size(18.dp)
          )
        }

        // Unavailable Overlay
        if (!food.isAvailable) {
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(Color.Black.copy(alpha = 0.6f)),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = if (language == AppLanguage.ARABIC) "نفد من المخزون" else "Sold Out",
              color = Color.White,
              fontWeight = FontWeight.Bold,
              fontSize = 12.sp
            )
          }
        }
      }

      // Content info
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(10.dp)
      ) {
        Text(
          text = title,
          fontWeight = FontWeight.Bold,
          fontSize = 13.sp,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Prep time and calories
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.fillMaxWidth()
        ) {
          Icon(
            imageVector = Icons.Default.Schedule,
            contentDescription = null,
            tint = TextMuted,
            modifier = Modifier.size(12.dp)
          )
          Spacer(modifier = Modifier.width(3.dp))
          Text(
            text = food.prepTime,
            fontSize = 11.sp,
            color = TextSecondary
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "• ${food.calories} kcal",
            fontSize = 10.sp,
            color = TextMuted
          )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Price and Quick Add button
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Column {
            Text(
              text = "${food.price} $currency",
              fontWeight = FontWeight.Black,
              fontSize = 13.sp,
              color = KupaGreenPrimary
            )
            if (food.originalPrice != null) {
              Text(
                text = "${food.originalPrice} $currency",
                fontSize = 10.sp,
                color = TextMuted,
                textDecoration = TextDecoration.LineThrough
              )
            }
          }

          // Add button (+)
          IconButton(
            onClick = onQuickAdd,
            enabled = food.isAvailable,
            modifier = Modifier
              .size(32.dp)
              .background(
                if (food.isAvailable) KupaGreenPrimary else Color.LightGray,
                CircleShape
              )
              .testTag("quick_add_${food.id}")
          ) {
            Icon(
              imageVector = Icons.Default.Add,
              contentDescription = "Add to Cart",
              tint = Color.White,
              modifier = Modifier.size(18.dp)
            )
          }
        }
      }
    }
  }
}
