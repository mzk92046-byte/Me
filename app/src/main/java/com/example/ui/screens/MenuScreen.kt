package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.FoodItem
import com.example.ui.components.FoodCard
import com.example.ui.theme.BorderLight
import com.example.ui.theme.KupaGreenPrimary
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary

@Composable
fun MenuScreen(
  foodItems: List<FoodItem>,
  favoriteIds: Set<String>,
  language: AppLanguage,
  onToggleFavorite: (String) -> Unit,
  onSelectFood: (FoodItem) -> Unit,
  onQuickAdd: (FoodItem) -> Unit
) {
  var searchQuery by remember { mutableStateOf("") }
  var selectedTab by remember { mutableStateOf("Featured") }

  val tabs = if (language == AppLanguage.ARABIC) {
    listOf(
      "Featured" to "المميزة",
      "Top of Week" to "أطباق الأسبوع",
      "Meals" to "وجبات رئيسية",
      "Breakfast" to "إفطار",
      "Lunch" to "غداء صحي"
    )
  } else {
    listOf(
      "Featured" to "Featured",
      "Top of Week" to "Top of Week",
      "Meals" to "Meals",
      "Breakfast" to "Breakfast",
      "Lunch" to "Lunch"
    )
  }

  val filteredList = remember(foodItems, searchQuery, selectedTab) {
    foodItems.filter { item ->
      val matchesSearch = searchQuery.isBlank() ||
          item.nameEn.contains(searchQuery, ignoreCase = true) ||
          item.nameAr.contains(searchQuery, ignoreCase = true)
      val matchesTab = when (selectedTab) {
        "Featured" -> item.isFeatured || item.isTopOfWeek
        "Top of Week" -> item.isTopOfWeek
        else -> item.categoryEn == selectedTab
      }
      matchesSearch && matchesTab
    }
  }

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .padding(horizontal = 16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    item { Spacer(modifier = Modifier.height(10.dp)) }

    // Header matching 9th screen in reference
    item {
      Column {
        Text(
          text = if (language == AppLanguage.ARABIC) "أطباق مخصصة لأجلك" else "Special For You",
          fontSize = 12.sp,
          color = TextSecondary,
          fontWeight = FontWeight.Medium
        )
        Text(
          text = if (language == AppLanguage.ARABIC) "قائمة طعام KUPA الشهية" else "Menu",
          fontSize = 24.sp,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface
        )
      }
    }

    // Search bar
    item {
      OutlinedTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        placeholder = {
          Text(
            text = if (language == AppLanguage.ARABIC) "ابحث في قائمة الطعام..." else "Search your menu...",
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
          .testTag("menu_search_bar"),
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

    // Category Tabs (Featured, Top of Week, Meals, Breakfast, Lunch)
    item {
      LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        items(tabs) { (key, label) ->
          val isSelected = selectedTab == key
          FilterChip(
            selected = isSelected,
            onClick = { selectedTab = key },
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

    // 2-column Grid of food cards matching 9th screen
    items(filteredList.chunked(2)) { pair ->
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
