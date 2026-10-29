package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.Order
import com.example.ui.theme.KupaGreenPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun OrderConfirmationScreen(
  order: Order?,
  language: AppLanguage,
  onTrackOrder: () -> Unit,
  onGoToMenu: () -> Unit
) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(Color.White)
      .padding(24.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.SpaceBetween
  ) {
    Spacer(modifier = Modifier.height(40.dp))

    // Celebration fireworks illustration matching screenshot 12
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.Center
    ) {
      Box(
        modifier = Modifier
          .size(180.dp),
        contentAlignment = Alignment.Center
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val cx = size.width / 2
          val cy = size.height * 0.7f

          // Colorful celebratory burst ribbons
          val colors = listOf(
            Color(0xFFE91E63), Color(0xFF9C27B0), Color(0xFF2196F3),
            Color(0xFF00BCD4), Color(0xFF4CAF50), Color(0xFFFFEB3B),
            Color(0xFFFF9800), Color(0xFFFF5722)
          )

          colors.forEachIndexed { i, c ->
            val angle = Math.toRadians((i * 45.0) - 90.0)
            val len = size.width * 0.42f
            val endX = cx + (len * Math.cos(angle)).toFloat()
            val endY = cy + (len * Math.sin(angle)).toFloat()

            drawLine(
              color = c,
              start = Offset(cx, cy),
              end = Offset(endX, endY),
              strokeWidth = 8f
            )

            // Star / dot at end
            drawCircle(
              color = c,
              radius = 8f,
              center = Offset(endX, endY)
            )
          }

          // Center base stand
          val baseRect = Path().apply {
            moveTo(cx - 24f, cy)
            lineTo(cx + 24f, cy)
            lineTo(cx + 36f, size.height)
            lineTo(cx - 36f, size.height)
            close()
          }
          drawPath(path = baseRect, color = Color(0xFFFFC107), style = Fill)
        }
      }

      Spacer(modifier = Modifier.height(28.dp))

      Text(
        text = if (language == AppLanguage.ARABIC) "تهانينا! تم تأكيد طلبك 🎉" else "Congratulation!",
        fontSize = 24.sp,
        fontWeight = FontWeight.Black,
        color = Color(0xFF1F2937),
        textAlign = TextAlign.Center
      )

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = if (language == AppLanguage.ARABIC)
          "تم إرسال طلبك #${order?.id ?: ""} بنجاح إلى المطبخ وسيتسلمه المندوب قريباً. استمتع بأشهى المأكولات!"
        else
          "Your order #${order?.id ?: ""} is complete. Please enjoy the delicious meals.",
        fontSize = 14.sp,
        color = TextSecondary,
        textAlign = TextAlign.Center,
        lineHeight = 20.sp,
        modifier = Modifier.padding(horizontal = 24.dp)
      )
    }

    // Action buttons
    Column(
      modifier = Modifier.fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Button(
        onClick = onTrackOrder,
        modifier = Modifier
          .fillMaxWidth()
          .height(52.dp)
          .testTag("track_order_btn"),
        shape = RoundedCornerShape(26.dp),
        colors = ButtonDefaults.buttonColors(containerColor = KupaGreenPrimary)
      ) {
        Text(
          text = if (language == AppLanguage.ARABIC) "تتبع موقع المندوب الآن 🛵" else "Track Order Live 🛵",
          fontSize = 15.sp,
          fontWeight = FontWeight.Bold,
          color = Color.White
        )
      }

      OutlinedButton(
        onClick = onGoToMenu,
        modifier = Modifier
          .fillMaxWidth()
          .height(52.dp),
        shape = RoundedCornerShape(26.dp)
      ) {
        Text(
          text = if (language == AppLanguage.ARABIC) "العودة لقائمة الطعام" else "Menu",
          fontSize = 15.sp,
          fontWeight = FontWeight.SemiBold,
          color = KupaGreenPrimary
        )
      }

      Spacer(modifier = Modifier.height(12.dp))
    }
  }
}
