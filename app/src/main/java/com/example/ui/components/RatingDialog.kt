package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.AppLanguage
import com.example.ui.theme.KupaGreenPrimary
import com.example.ui.theme.KupaYellowStar
import com.example.ui.theme.TextSecondary

@Composable
fun RatingDialog(
  language: AppLanguage,
  onDismiss: () -> Unit,
  onSubmit: (restaurantRating: Int, courierRating: Int, tags: List<String>, comment: String) -> Unit
) {
  var restaurantRating by remember { mutableIntStateOf(5) }
  var courierRating by remember { mutableIntStateOf(5) }
  var selectedTags by remember { mutableStateOf<Set<String>>(emptySet()) }
  var comment by remember { mutableStateOf("") }

  val feedbackTags = if (language == AppLanguage.ARABIC) {
    listOf("توصيل سريع جداً ⚡", "طعام ساخن وطازج 🍲", "مندوب خلوق ومحترم 🛵", "تغليف ممتاز ومحكم 📦", "طعم رائع ولذيذ 😋")
  } else {
    listOf("Lightning Fast ⚡", "Hot & Fresh 🍲", "Polite Driver 🛵", "Great Packaging 📦", "Delicious Taste 😋")
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false)
  ) {
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp)
        .clip(RoundedCornerShape(24.dp))
        .testTag("rating_dialog"),
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 6.dp
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(20.dp)
      ) {
        // Header
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = if (language == AppLanguage.ARABIC) "تقييم الطلب والخدمة" else "Rate Order & Courier",
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
          )
          IconButton(onClick = onDismiss) {
            Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Restaurant Rating
        Text(
          text = if (language == AppLanguage.ARABIC) "تقييم جودة الطعام والمطعم" else "Restaurant & Food Quality",
          fontWeight = FontWeight.SemiBold,
          fontSize = 14.sp
        )
        Row(
          modifier = Modifier.padding(vertical = 6.dp),
          horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          (1..5).forEach { star ->
            Icon(
              imageVector = if (star <= restaurantRating) Icons.Default.Star else Icons.Default.StarBorder,
              contentDescription = null,
              tint = KupaYellowStar,
              modifier = Modifier
                .size(32.dp)
                .clickable { restaurantRating = star }
            )
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Courier Rating
        Text(
          text = if (language == AppLanguage.ARABIC) "تقييم سرعة وتعامل المندوب" else "Courier Delivery & Courtesy",
          fontWeight = FontWeight.SemiBold,
          fontSize = 14.sp
        )
        Row(
          modifier = Modifier.padding(vertical = 6.dp),
          horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          (1..5).forEach { star ->
            Icon(
              imageVector = if (star <= courierRating) Icons.Default.Star else Icons.Default.StarBorder,
              contentDescription = null,
              tint = KupaYellowStar,
              modifier = Modifier
                .size(32.dp)
                .clickable { courierRating = star }
            )
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Feedback Tags
        Text(
          text = if (language == AppLanguage.ARABIC) "ما الذي نال إعجابك؟" else "What did you like most?",
          fontWeight = FontWeight.SemiBold,
          fontSize = 13.sp
        )
        Spacer(modifier = Modifier.height(6.dp))

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          feedbackTags.chunked(2).forEach { rowTags ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              rowTags.forEach { tag ->
                val isSelected = selectedTags.contains(tag)
                FilterChip(
                  selected = isSelected,
                  onClick = {
                    selectedTags = if (isSelected) selectedTags - tag else selectedTags + tag
                  },
                  label = { Text(tag, fontSize = 11.sp) },
                  colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = KupaGreenPrimary,
                    selectedLabelColor = Color.White
                  )
                )
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Comment field
        OutlinedTextField(
          value = comment,
          onValueChange = { comment = it },
          placeholder = {
            Text(
              text = if (language == AppLanguage.ARABIC) "أضف ملاحظاتك أو كلمة شكر للمندوب..." else "Add your notes or thank the driver...",
              fontSize = 12.sp
            )
          },
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp),
          maxLines = 3
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Submit Button
        Button(
          onClick = {
            onSubmit(restaurantRating, courierRating, selectedTags.toList(), comment)
            onDismiss()
          },
          modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("submit_review_btn"),
          shape = RoundedCornerShape(25.dp),
          colors = ButtonDefaults.buttonColors(containerColor = KupaGreenPrimary)
        ) {
          Text(
            text = if (language == AppLanguage.ARABIC) "إرسال التقييم" else "Submit Feedback",
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = Color.White
          )
        }
      }
    }
  }
}
