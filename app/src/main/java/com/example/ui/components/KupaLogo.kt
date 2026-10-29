package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.KupaGreenPrimary

@Composable
fun KupaBrandLogo(
  modifier: Modifier = Modifier,
  isWhite: Boolean = false,
  showTagline: Boolean = true
) {
  val primaryColor = if (isWhite) Color.White else KupaGreenPrimary
  val textColor = if (isWhite) Color.White else KupaGreenPrimary

  Row(
    modifier = modifier,
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.Center
  ) {
    // Rider box emblem
    Box(
      modifier = Modifier
        .size(46.dp)
        .background(
          color = if (isWhite) Color.White.copy(alpha = 0.2f) else KupaGreenPrimary.copy(alpha = 0.12f),
          shape = RoundedCornerShape(12.dp)
        ),
      contentAlignment = Alignment.Center
    ) {
      Icon(
        imageVector = Icons.Default.DeliveryDining,
        contentDescription = "KUPA Rider",
        tint = primaryColor,
        modifier = Modifier.size(32.dp)
      )
    }

    Spacer(modifier = Modifier.width(10.dp))

    Column {
      Text(
        text = "KUPA",
        fontSize = 24.sp,
        fontWeight = FontWeight.Black,
        color = textColor,
        letterSpacing = 1.2.sp,
        fontFamily = FontFamily.SansSerif
      )
      if (showTagline) {
        Text(
          text = "food delivery",
          fontSize = 12.sp,
          fontWeight = FontWeight.SemiBold,
          color = textColor.copy(alpha = 0.9f)
        )
      }
    }
  }
}
