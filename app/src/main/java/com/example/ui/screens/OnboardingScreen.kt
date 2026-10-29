package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.AppLanguage
import com.example.ui.components.KupaBrandLogo
import com.example.ui.theme.KupaGreenPrimary
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary

@Composable
fun OnboardingScreen(
  language: AppLanguage,
  onFinishOnboarding: () -> Unit,
  onGoToSignIn: () -> Unit
) {
  var currentStep by remember { mutableIntStateOf(0) }

  val slides = listOf(
    Triple(
      "https://images.unsplash.com/photo-1546069901-ba9599a7e63c?auto=format&fit=crop&w=600&q=80",
      if (language == AppLanguage.ARABIC) "أشهى أطباقك المفضلة" else "All your favorites foods",
      if (language == AppLanguage.ARABIC) "اطلب طعامك المفضل مع خدمة توصيل فائقة السرعة وعالية الجودة" else "Order your favorite foods with quick delivery by our fleet"
    ),
    Triple(
      "https://images.unsplash.com/photo-1540420773420-3366772f4999?auto=format&fit=crop&w=600&q=80",
      if (language == AppLanguage.ARABIC) "توصيل سريع إلى باب منزلك" else "Get delivery at your doorstep",
      if (language == AppLanguage.ARABIC) "طلبك سيصل ساخناً وطازجاً في دقائق معدودة أينما كنت" else "Your order will be delivered quickly by our dedicated rider"
    )
  )

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(Color.White)
      .padding(24.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.SpaceBetween
  ) {
    // Top logo
    KupaBrandLogo(
      modifier = Modifier.padding(top = 16.dp),
      showTagline = false
    )

    // Center image and texts
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.Center
    ) {
      val (imageUrl, title, subtitle) = slides[currentStep]

      // Plate circle with soft shadow
      Box(
        modifier = Modifier
          .size(240.dp)
          .clip(CircleShape)
          .background(Color(0xFFF3F4F6)),
        contentAlignment = Alignment.Center
      ) {
        AsyncImage(
          model = imageUrl,
          contentDescription = title,
          contentScale = ContentScale.Crop,
          modifier = Modifier
            .size(220.dp)
            .clip(CircleShape)
        )
      }

      Spacer(modifier = Modifier.height(36.dp))

      Text(
        text = title,
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        color = Color(0xFF1F2937)
      )

      Spacer(modifier = Modifier.height(12.dp))

      Text(
        text = subtitle,
        fontSize = 14.sp,
        textAlign = TextAlign.Center,
        color = TextSecondary,
        modifier = Modifier.padding(horizontal = 20.dp),
        lineHeight = 20.sp
      )

      Spacer(modifier = Modifier.height(28.dp))

      // Dots Indicator
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        slides.indices.forEach { index ->
          Box(
            modifier = Modifier
              .size(if (index == currentStep) 10.dp else 8.dp)
              .clip(CircleShape)
              .background(if (index == currentStep) KupaGreenPrimary else Color(0xFFD1D5DB))
          )
        }
      }
    }

    // Bottom Action Buttons
    Column(
      modifier = Modifier.fillMaxWidth(),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Button(
        onClick = {
          if (currentStep < slides.size - 1) {
            currentStep++
          } else {
            onFinishOnboarding()
          }
        },
        modifier = Modifier
          .fillMaxWidth()
          .height(52.dp)
          .testTag("onboarding_continue_btn"),
        shape = RoundedCornerShape(26.dp),
        colors = ButtonDefaults.buttonColors(containerColor = KupaGreenPrimary)
      ) {
        Text(
          text = if (currentStep == 0)
            (if (language == AppLanguage.ARABIC) "متابعة" else "Continue")
          else
            (if (language == AppLanguage.ARABIC) "ابدأ الآن" else "Get Started"),
          fontSize = 16.sp,
          fontWeight = FontWeight.Bold,
          color = Color.White
        )
      }

      Text(
        text = if (language == AppLanguage.ARABIC) "تسجيل الدخول" else "Sign In",
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        color = KupaGreenPrimary,
        modifier = Modifier
          .clickable { onGoToSignIn() }
          .padding(8.dp)
          .testTag("onboarding_sign_in_link")
      )
    }
  }
}
