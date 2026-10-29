package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.model.AppLanguage
import com.example.model.CustomOption
import com.example.model.FoodItem
import com.example.ui.theme.KupaGreenPrimary
import com.example.ui.theme.KupaYellowStar
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary

@Composable
fun ItemDetailDialog(
  food: FoodItem,
  language: AppLanguage,
  onDismiss: () -> Unit,
  onAddToCart: (quantity: Int, sauces: List<CustomOption>, toppings: List<CustomOption>, notes: String) -> Unit
) {
  var quantity by remember { mutableIntStateOf(1) }
  var selectedSauces by remember { mutableStateOf<Set<CustomOption>>(emptySet()) }
  var selectedToppings by remember { mutableStateOf<Set<CustomOption>>(emptySet()) }
  var specialInstructions by remember { mutableStateOf("") }

  val title = if (language == AppLanguage.ARABIC) food.nameAr else food.nameEn
  val desc = if (language == AppLanguage.ARABIC) food.descriptionAr else food.descriptionEn
  val currency = if (language == AppLanguage.ARABIC) "ر.س" else "SAR"

  val basePrice = food.price
  val saucesTotal = selectedSauces.sumOf { it.price }
  val toppingsTotal = selectedToppings.sumOf { it.price }
  val total = (basePrice + saucesTotal + toppingsTotal) * quantity

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false)
  ) {
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .fillMaxHeight(0.92f)
        .padding(horizontal = 12.dp, vertical = 8.dp)
        .clip(RoundedCornerShape(24.dp))
        .testTag("item_detail_dialog"),
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 6.dp
    ) {
      Column(modifier = Modifier.fillMaxSize()) {
        // Scrollable content
        Column(
          modifier = Modifier
            .weight(1f)
            .verticalScroll(rememberScrollState())
        ) {
          // Food Image with close button
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(200.dp)
          ) {
            AsyncImage(
              model = food.imageUrl,
              contentDescription = title,
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize()
            )

            // Close button
            IconButton(
              onClick = onDismiss,
              modifier = Modifier
                .padding(12.dp)
                .align(Alignment.TopEnd)
                .background(Color.Black.copy(alpha = 0.5f), CircleShape)
            ) {
              Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Close",
                tint = Color.White
              )
            }

            // Rating
            Row(
              modifier = Modifier
                .padding(12.dp)
                .align(Alignment.BottomStart)
                .background(Color.Black.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = Icons.Default.Star,
                contentDescription = null,
                tint = KupaYellowStar,
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "${food.rating} (${food.reviewsCount} reviews)",
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
              )
            }
          }

          Column(modifier = Modifier.padding(16.dp)) {
            // Food title & category
            Text(
              text = title,
              fontSize = 18.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
              text = desc,
              fontSize = 13.sp,
              color = TextSecondary,
              lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Price & Quantity Row
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(14.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Text(
                text = "${food.price} $currency",
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                color = KupaGreenPrimary
              )

              // Quantity Stepper (- 1 +)
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                IconButton(
                  onClick = { if (quantity > 1) quantity-- },
                  modifier = Modifier
                    .size(32.dp)
                    .background(Color.White, CircleShape)
                ) {
                  Icon(
                    imageVector = Icons.Default.Remove,
                    contentDescription = "Decrease",
                    tint = KupaGreenPrimary,
                    modifier = Modifier.size(16.dp)
                  )
                }

                Text(
                  text = "$quantity",
                  fontSize = 16.sp,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(horizontal = 6.dp)
                )

                IconButton(
                  onClick = { quantity++ },
                  modifier = Modifier
                    .size(32.dp)
                    .background(KupaGreenPrimary, CircleShape)
                ) {
                  Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Increase",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                  )
                }
              }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Sauces Section
            if (food.availableSauces.isNotEmpty()) {
              Text(
                text = if (language == AppLanguage.ARABIC) "اختر الصلصة المفضلة (Sauce)" else "Sauce Options",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
              )
              Spacer(modifier = Modifier.height(6.dp))

              food.availableSauces.forEach { sauce ->
                val isChecked = selectedSauces.contains(sauce)
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                      selectedSauces = if (isChecked) selectedSauces - sauce else selectedSauces + sauce
                    }
                    .padding(vertical = 6.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                      checked = isChecked,
                      onCheckedChange = {
                        selectedSauces = if (it) selectedSauces + sauce else selectedSauces - sauce
                      },
                      colors = CheckboxDefaults.colors(checkedColor = KupaGreenPrimary)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                      text = if (language == AppLanguage.ARABIC) sauce.nameAr else sauce.nameEn,
                      fontSize = 13.sp,
                      fontWeight = FontWeight.Medium
                    )
                  }
                  Text(
                    text = "+${sauce.price} $currency",
                    fontSize = 12.sp,
                    color = TextSecondary
                  )
                }
              }

              Spacer(modifier = Modifier.height(14.dp))
            }

            // Toppings Section
            if (food.availableToppings.isNotEmpty()) {
              Text(
                text = if (language == AppLanguage.ARABIC) "إضافات مخصصة (Add a topping!)" else "Add a topping!",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
              )
              Spacer(modifier = Modifier.height(6.dp))

              food.availableToppings.forEach { topping ->
                val isChecked = selectedToppings.contains(topping)
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                      selectedToppings = if (isChecked) selectedToppings - topping else selectedToppings + topping
                    }
                    .padding(vertical = 6.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                      checked = isChecked,
                      onCheckedChange = {
                        selectedToppings = if (it) selectedToppings + topping else selectedToppings - topping
                      },
                      colors = CheckboxDefaults.colors(checkedColor = KupaGreenPrimary)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                      text = if (language == AppLanguage.ARABIC) topping.nameAr else topping.nameEn,
                      fontSize = 13.sp,
                      fontWeight = FontWeight.Medium
                    )
                  }
                  Text(
                    text = "+${topping.price} $currency",
                    fontSize = 12.sp,
                    color = TextSecondary
                  )
                }
              }

              Spacer(modifier = Modifier.height(14.dp))
            }

            // Special notes input
            OutlinedTextField(
              value = specialInstructions,
              onValueChange = { specialInstructions = it },
              label = {
                Text(
                  text = if (language == AppLanguage.ARABIC) "ملاحظات إضافية للمطبخ..." else "Special instructions...",
                  fontSize = 12.sp
                )
              },
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(12.dp),
              maxLines = 2
            )
          }
        }

        // Bottom Add to Cart Button (styled green full-width button matching reference)
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shadowElevation = 8.dp,
          color = MaterialTheme.colorScheme.surface
        ) {
          Box(modifier = Modifier.padding(16.dp)) {
            Button(
              onClick = {
                onAddToCart(
                  quantity,
                  selectedSauces.toList(),
                  selectedToppings.toList(),
                  specialInstructions
                )
                onDismiss()
              },
              modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("add_to_cart_confirm_btn"),
              shape = RoundedCornerShape(26.dp),
              colors = ButtonDefaults.buttonColors(containerColor = KupaGreenPrimary)
            ) {
              Text(
                text = if (language == AppLanguage.ARABIC)
                  "أضف إلى السلة (%.2f %s)".format(total, currency)
                else
                  "Add to Cart (%.2f %s)".format(total, currency),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
              )
            }
          }
        }
      }
    }
  }
}
