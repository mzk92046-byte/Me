package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.Order
import com.example.model.OrderStatus
import com.example.ui.theme.*

@Composable
fun LiveTrackingScreen(
  order: Order?,
  language: AppLanguage,
  onOpenSupportChat: () -> Unit,
  onOpenRatingDialog: () -> Unit,
  onBack: () -> Unit
) {
  val context = LocalContext.current

  if (order == null) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(MaterialTheme.colorScheme.background),
      contentAlignment = Alignment.Center
    ) {
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
          imageVector = Icons.Default.DeliveryDining,
          contentDescription = null,
          tint = TextMuted,
          modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
          text = if (language == AppLanguage.ARABIC) "لا توجد طلبات جارية للتتبع" else "No active orders to track",
          fontSize = 16.sp,
          fontWeight = FontWeight.Bold,
          color = TextSecondary
        )
      }
    }
    return
  }

  // Pulsing animation for courier marker
  val infiniteTransition = rememberInfiniteTransition(label = "pulse")
  val pulseScale by infiniteTransition.animateFloat(
    initialValue = 1f,
    targetValue = 1.35f,
    animationSpec = infiniteRepeatable(
      animation = tween(1000, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "pulseScale"
  )

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    // Top Bar
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      IconButton(onClick = onBack) {
        Icon(
          imageVector = Icons.Default.ArrowBack,
          contentDescription = "Back",
          tint = MaterialTheme.colorScheme.onSurface
        )
      }

      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
          text = if (language == AppLanguage.ARABIC) "التتبع المباشر للطلب" else "Live Order Tracking",
          fontSize = 16.sp,
          fontWeight = FontWeight.Bold
        )
        Text(
          text = "#${order.id}",
          fontSize = 12.sp,
          color = KupaGreenPrimary,
          fontWeight = FontWeight.SemiBold
        )
      }

      IconButton(onClick = onOpenSupportChat) {
        Icon(
          imageVector = Icons.Default.HeadsetMic,
          contentDescription = "24/7 Support",
          tint = KupaGreenPrimary
        )
      }
    }

    Column(
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp)
    ) {
      // Interactive Live Canvas Route Map
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .height(230.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE9F5ED))
      ) {
        Box(modifier = Modifier.fillMaxSize()) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // Background map grid lines / roads
            val roadColor = Color(0xFFD0E7D6)
            drawLine(
              color = roadColor,
              start = Offset(0f, height * 0.35f),
              end = Offset(width, height * 0.35f),
              strokeWidth = 14f
            )
            drawLine(
              color = roadColor,
              start = Offset(0f, height * 0.75f),
              end = Offset(width, height * 0.75f),
              strokeWidth = 12f
            )
            drawLine(
              color = roadColor,
              start = Offset(width * 0.3f, 0f),
              end = Offset(width * 0.3f, height),
              strokeWidth = 10f
            )
            drawLine(
              color = roadColor,
              start = Offset(width * 0.7f, 0f),
              end = Offset(width * 0.7f, height),
              strokeWidth = 10f
            )

            // Delivery Route Path (Restaurant to Customer Home)
            val p1 = Offset(width * 0.15f, height * 0.75f)
            val p2 = Offset(width * 0.35f, height * 0.35f)
            val p3 = Offset(width * 0.65f, height * 0.60f)
            val p4 = Offset(width * 0.85f, height * 0.25f)

            val path = Path().apply {
              moveTo(p1.x, p1.y)
              cubicTo(p2.x, p2.y, p3.x, p3.y, p4.x, p4.y)
            }

            // Draw route shadow and active line
            drawPath(
              path = path,
              color = Color.White,
              style = Stroke(width = 16f, cap = StrokeCap.Round)
            )
            drawPath(
              path = path,
              color = Color(0xFF0E8345),
              style = Stroke(width = 8f, cap = StrokeCap.Round)
            )

            // Draw Restaurant marker (start)
            drawCircle(color = Color(0xFFFF9800), radius = 14f, center = p1)
            drawCircle(color = Color.White, radius = 6f, center = p1)

            // Draw Customer Home marker (destination)
            drawCircle(color = Color(0xFFE53935), radius = 16f, center = p4)
            drawCircle(color = Color.White, radius = 8f, center = p4)

            // Calculate current animated courier position along the bezier curve
            val t = order.courierProgress.coerceIn(0.05f, 0.95f)
            val inv = 1 - t
            val courierX = inv * inv * inv * p1.x + 3 * inv * inv * t * p2.x + 3 * inv * t * t * p3.x + t * t * t * p4.x
            val courierY = inv * inv * inv * p1.y + 3 * inv * inv * t * p2.y + 3 * inv * t * t * p3.y + t * t * t * p4.y

            // Pulsing aura around rider
            drawCircle(
              color = Color(0xFF0E8345).copy(alpha = 0.25f),
              radius = 24f * pulseScale,
              center = Offset(courierX, courierY)
            )

            // Rider circle
            drawCircle(
              color = Color(0xFF0E8345),
              radius = 18f,
              center = Offset(courierX, courierY)
            )
            drawCircle(
              color = Color.White,
              radius = 8f,
              center = Offset(courierX, courierY)
            )
          }

          // ETA Pill floating badge
          Row(
            modifier = Modifier
              .align(Alignment.TopEnd)
              .padding(12.dp)
              .background(Color.White, RoundedCornerShape(14.dp))
              .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              imageVector = Icons.Default.AccessTime,
              contentDescription = null,
              tint = KupaGreenPrimary,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Column {
              Text(
                text = if (language == AppLanguage.ARABIC) "وقت الوصول المتوقع" else "Estimated Arrival",
                fontSize = 10.sp,
                color = TextSecondary
              )
              Text(
                text = if (order.status == OrderStatus.DELIVERED)
                  (if (language == AppLanguage.ARABIC) "تم التوصيل" else "Delivered")
                else
                  "${order.estimatedMinutes} min",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = KupaGreenPrimary
              )
            }
          }

          // Live GPS badge
          Row(
            modifier = Modifier
              .align(Alignment.BottomStart)
              .padding(12.dp)
              .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
              .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(
              modifier = Modifier
                .size(8.dp)
                .background(Color(0xFF00E676), CircleShape)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = if (language == AppLanguage.ARABIC) "تتبع GPS المباشر نشط" else "Live GPS Active",
              color = Color.White,
              fontSize = 10.sp,
              fontWeight = FontWeight.Medium
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Status Step Timeline
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Text(
            text = if (language == AppLanguage.ARABIC) "مراحل تجهيز وتوصيل طلبك" else "Order Progress",
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp
          )
          Spacer(modifier = Modifier.height(14.dp))

          val currentStep = order.status.stepIndex
          val steps = listOf(
            Triple(OrderStatus.CONFIRMED, Icons.Default.ReceiptLong, if (language == AppLanguage.ARABIC) "تم تأكيد واستلام الطلب" else "Order Confirmed"),
            Triple(OrderStatus.PREPARING, Icons.Default.OutdoorGrill, if (language == AppLanguage.ARABIC) "الشيف يحضر وجبتك في المطبخ" else "In the Kitchen"),
            Triple(OrderStatus.ON_THE_WAY, Icons.Default.DeliveryDining, if (language == AppLanguage.ARABIC) "المندوب استلم الوجبة وفي الطريق" else "Courier on the Way"),
            Triple(OrderStatus.DELIVERED, Icons.Default.CheckCircle, if (language == AppLanguage.ARABIC) "تم تسليم الطلب إلى بابك" else "Delivered to Doorstep")
          )

          steps.forEachIndexed { index, (status, icon, label) ->
            val isDone = index <= currentStep
            val isCurrent = index == currentStep

            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically
            ) {
              // Icon Circle
              Box(
                modifier = Modifier
                  .size(36.dp)
                  .background(
                    color = when {
                      isCurrent -> KupaGreenPrimary
                      isDone -> KupaGreenLight
                      else -> MaterialTheme.colorScheme.surfaceVariant
                    },
                    shape = CircleShape
                  ),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = icon,
                  contentDescription = null,
                  tint = when {
                    isCurrent -> Color.White
                    isDone -> KupaGreenPrimary
                    else -> TextMuted
                  },
                  modifier = Modifier.size(18.dp)
                )
              }

              Spacer(modifier = Modifier.width(12.dp))

              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = label,
                  fontWeight = if (isDone) FontWeight.Bold else FontWeight.Normal,
                  fontSize = 13.sp,
                  color = if (isDone) MaterialTheme.colorScheme.onSurface else TextSecondary
                )
                if (isCurrent) {
                  Text(
                    text = if (language == AppLanguage.ARABIC) "الحالة الحالية الآن" else "In Progress Now",
                    fontSize = 11.sp,
                    color = KupaGreenPrimary,
                    fontWeight = FontWeight.SemiBold
                  )
                }
              }
            }

            if (index < steps.size - 1) {
              Box(
                modifier = Modifier
                  .padding(start = 17.dp)
                  .width(2.dp)
                  .height(20.dp)
                  .background(if (index < currentStep) KupaGreenPrimary else BorderLight)
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Courier Profile Card (Call & Chat buttons)
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(14.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          // Courier Avatar
          Box(
            modifier = Modifier
              .size(52.dp)
              .background(KupaGreenLight, CircleShape),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.Person,
              contentDescription = "Courier",
              tint = KupaGreenPrimary,
              modifier = Modifier.size(30.dp)
            )
          }

          Spacer(modifier = Modifier.width(12.dp))

          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = order.courierName,
              fontWeight = FontWeight.Bold,
              fontSize = 14.sp
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Default.Star,
                contentDescription = null,
                tint = KupaYellowStar,
                modifier = Modifier.size(13.dp)
              )
              Spacer(modifier = Modifier.width(2.dp))
              Text(
                text = "${order.courierRating}",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "• ${order.courierVehicle}",
                fontSize = 11.sp,
                color = TextSecondary
              )
            }
          }

          // Direct Call button
          IconButton(
            onClick = {
              val intent = Intent(Intent.ACTION_DIAL).apply {
                data = Uri.parse("tel:${order.courierPhone}")
              }
              try {
                context.startActivity(intent)
              } catch (e: Exception) {
                // Ignore if dialer is absent
              }
            },
            modifier = Modifier
              .size(40.dp)
              .background(KupaGreenLight, CircleShape)
              .testTag("call_courier_btn")
          ) {
            Icon(
              imageVector = Icons.Default.Call,
              contentDescription = "Call Courier",
              tint = KupaGreenPrimary,
              modifier = Modifier.size(20.dp)
            )
          }

          Spacer(modifier = Modifier.width(8.dp))

          // Support Chat button
          IconButton(
            onClick = onOpenSupportChat,
            modifier = Modifier
              .size(40.dp)
              .background(KupaGreenPrimary, CircleShape)
              .testTag("chat_courier_btn")
          ) {
            Icon(
              imageVector = Icons.Default.Chat,
              contentDescription = "Chat",
              tint = Color.White,
              modifier = Modifier.size(20.dp)
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Rate Restaurant & Courier Button
      Button(
        onClick = onOpenRatingDialog,
        modifier = Modifier
          .fillMaxWidth()
          .height(48.dp)
          .testTag("rate_order_button"),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = if (order.isRated) MaterialTheme.colorScheme.surfaceVariant else KupaOrangeAccent
        )
      ) {
        Icon(
          imageVector = Icons.Default.Star,
          contentDescription = null,
          tint = if (order.isRated) TextSecondary else Color.White
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = if (order.isRated)
            (if (language == AppLanguage.ARABIC) "تم إرسال تقييمك بنجاح ✓" else "Review Submitted ✓")
          else
            (if (language == AppLanguage.ARABIC) "تقييم المطعم والمندوب (Rate Order)" else "Rate Restaurant & Courier"),
          color = if (order.isRated) TextSecondary else Color.White,
          fontWeight = FontWeight.Bold
        )
      }

      Spacer(modifier = Modifier.height(24.dp))
    }
  }
}
