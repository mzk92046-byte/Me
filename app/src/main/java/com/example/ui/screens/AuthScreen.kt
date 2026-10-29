package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.ui.theme.BorderLight
import com.example.ui.theme.KupaGreenPrimary
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary

enum class AuthMode {
  LOGIN,
  SIGNUP,
  FORGOT_PASSWORD
}

@Composable
fun AuthScreen(
  language: AppLanguage,
  onAuthSuccess: () -> Unit
) {
  var mode by remember { mutableStateOf(AuthMode.LOGIN) }
  var name by remember { mutableStateOf("") }
  var email by remember { mutableStateOf("customer@kupa.com") }
  var password by remember { mutableStateOf("••••••••") }
  var passwordVisible by remember { mutableStateOf(false) }
  var resetOption by remember { mutableStateOf("email") } // "email" or "phone"

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(Color.White)
      .verticalScroll(rememberScrollState())
      .padding(24.dp)
  ) {
    // Back button if in SignUp or ForgotPassword
    if (mode != AuthMode.LOGIN) {
      IconButton(
        onClick = { mode = AuthMode.LOGIN },
        modifier = Modifier.padding(bottom = 12.dp)
      ) {
        Icon(
          imageVector = Icons.Default.ArrowBack,
          contentDescription = "Back",
          tint = Color(0xFF1F2937)
        )
      }
    } else {
      Spacer(modifier = Modifier.height(30.dp))
    }

    // Title & subtitle
    when (mode) {
      AuthMode.LOGIN -> {
        Text(
          text = if (language == AppLanguage.ARABIC) "مرحباً بعودتك 👋" else "Welcome Back 👋",
          fontSize = 24.sp,
          fontWeight = FontWeight.Bold,
          color = Color(0xFF1F2937)
        )
        Text(
          text = if (language == AppLanguage.ARABIC) "سجل الدخول للمتابعة إلى حسابك" else "Sign in to your account",
          fontSize = 13.sp,
          color = TextSecondary,
          modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
        )
      }
      AuthMode.SIGNUP -> {
        Text(
          text = if (language == AppLanguage.ARABIC) "إنشاء حساب جديد" else "Sign Up",
          fontSize = 24.sp,
          fontWeight = FontWeight.Bold,
          color = Color(0xFF1F2937)
        )
        Text(
          text = if (language == AppLanguage.ARABIC) "انضم إلى KUPA واستمتع بأشهى العروض" else "Create account and choose favorite meal",
          fontSize = 13.sp,
          color = TextSecondary,
          modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
        )
      }
      AuthMode.FORGOT_PASSWORD -> {
        Text(
          text = if (language == AppLanguage.ARABIC) "استعادة كلمة المرور" else "Forgot Password",
          fontSize = 24.sp,
          fontWeight = FontWeight.Bold,
          color = Color(0xFF1F2937)
        )
        Text(
          text = if (language == AppLanguage.ARABIC) "اختر طريقة استلام رمز التحقق" else "Select which contact details should we use to reset your password",
          fontSize = 13.sp,
          color = TextSecondary,
          modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
        )
      }
    }

    if (mode == AuthMode.FORGOT_PASSWORD) {
      // Option cards matching 4th screen in reference
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .clickable { resetOption = "email" }
          .padding(vertical = 6.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
          containerColor = if (resetOption == "email") Color(0xFFE8F5E9) else Color(0xFFF9FAFB)
        )
      ) {
        Row(
          modifier = Modifier.padding(16.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(imageVector = Icons.Default.Email, contentDescription = null, tint = KupaGreenPrimary)
          Spacer(modifier = Modifier.width(14.dp))
          Column {
            Text(text = "Email", fontSize = 12.sp, color = TextSecondary)
            Text(text = "Send to your email", fontSize = 14.sp, fontWeight = FontWeight.Bold)
          }
        }
      }

      Card(
        modifier = Modifier
          .fillMaxWidth()
          .clickable { resetOption = "phone" }
          .padding(vertical = 6.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
          containerColor = if (resetOption == "phone") Color(0xFFE8F5E9) else Color(0xFFF9FAFB)
        )
      ) {
        Row(
          modifier = Modifier.padding(16.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(imageVector = Icons.Default.Phone, contentDescription = null, tint = KupaGreenPrimary)
          Spacer(modifier = Modifier.width(14.dp))
          Column {
            Text(text = "Phone Number", fontSize = 12.sp, color = TextSecondary)
            Text(text = "Send to your phone number", fontSize = 14.sp, fontWeight = FontWeight.Bold)
          }
        }
      }

      Spacer(modifier = Modifier.height(24.dp))

      Button(
        onClick = { mode = AuthMode.LOGIN },
        modifier = Modifier
          .fillMaxWidth()
          .height(52.dp),
        shape = RoundedCornerShape(26.dp),
        colors = ButtonDefaults.buttonColors(containerColor = KupaGreenPrimary)
      ) {
        Text(text = if (language == AppLanguage.ARABIC) "متابعة وإرسال الرمز" else "Continue", color = Color.White, fontWeight = FontWeight.Bold)
      }
      return
    }

    // Name field in SignUp
    if (mode == AuthMode.SIGNUP) {
      Text(text = if (language == AppLanguage.ARABIC) "الاسم الكامل" else "Name", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
      Spacer(modifier = Modifier.height(4.dp))
      OutlinedTextField(
        value = name,
        onValueChange = { name = it },
        placeholder = { Text(if (language == AppLanguage.ARABIC) "أدخل اسمك" else "Your name") },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
      )
      Spacer(modifier = Modifier.height(14.dp))
    }

    // Email field
    Text(text = if (language == AppLanguage.ARABIC) "البريد الإلكتروني" else "Email", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    Spacer(modifier = Modifier.height(4.dp))
    OutlinedTextField(
      value = email,
      onValueChange = { email = it },
      placeholder = { Text("customer@kupa.com") },
      modifier = Modifier
        .fillMaxWidth()
        .testTag("auth_email_input"),
      shape = RoundedCornerShape(12.dp),
      leadingIcon = {
        Icon(imageVector = Icons.Default.Email, contentDescription = null, tint = TextMuted)
      }
    )

    Spacer(modifier = Modifier.height(14.dp))

    // Password field
    Text(text = if (language == AppLanguage.ARABIC) "كلمة المرور" else "Password", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    Spacer(modifier = Modifier.height(4.dp))
    OutlinedTextField(
      value = password,
      onValueChange = { password = it },
      modifier = Modifier
        .fillMaxWidth()
        .testTag("auth_password_input"),
      shape = RoundedCornerShape(12.dp),
      visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
      leadingIcon = {
        Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = TextMuted)
      },
      trailingIcon = {
        IconButton(onClick = { passwordVisible = !passwordVisible }) {
          Icon(
            imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
            contentDescription = "Toggle password",
            tint = TextMuted
          )
        }
      }
    )

    // Forgot password link in Login mode
    if (mode == AuthMode.LOGIN) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 8.dp),
        contentAlignment = Alignment.CenterEnd
      ) {
        Text(
          text = if (language == AppLanguage.ARABIC) "نسيت كلمة المرور؟" else "Forgot Password?",
          fontSize = 12.sp,
          color = KupaGreenPrimary,
          fontWeight = FontWeight.SemiBold,
          modifier = Modifier.clickable { mode = AuthMode.FORGOT_PASSWORD }
        )
      }
    }

    Spacer(modifier = Modifier.height(24.dp))

    // Main action button (Green)
    Button(
      onClick = onAuthSuccess,
      modifier = Modifier
        .fillMaxWidth()
        .height(52.dp)
        .testTag("auth_submit_button"),
      shape = RoundedCornerShape(26.dp),
      colors = ButtonDefaults.buttonColors(containerColor = KupaGreenPrimary)
    ) {
      Text(
        text = if (mode == AuthMode.LOGIN)
          (if (language == AppLanguage.ARABIC) "تسجيل الدخول" else "Login")
        else
          (if (language == AppLanguage.ARABIC) "تسجيل حساب جديد" else "Register"),
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
        color = Color.White
      )
    }

    Spacer(modifier = Modifier.height(14.dp))

    // Switch between Login and Signup
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = if (mode == AuthMode.LOGIN)
          (if (language == AppLanguage.ARABIC) "ليس لديك حساب؟ " else "Don't have an account? ")
        else
          (if (language == AppLanguage.ARABIC) "لديك حساب بالفعل؟ " else "Have an account? "),
        fontSize = 13.sp,
        color = TextSecondary
      )
      Text(
        text = if (mode == AuthMode.LOGIN)
          (if (language == AppLanguage.ARABIC) "سجل الآن" else "Sign Up")
        else
          (if (language == AppLanguage.ARABIC) "سجل الدخول" else "Sign In"),
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        color = KupaGreenPrimary,
        modifier = Modifier.clickable {
          mode = if (mode == AuthMode.LOGIN) AuthMode.SIGNUP else AuthMode.LOGIN
        }
      )
    }

    Spacer(modifier = Modifier.height(22.dp))

    // Or divider
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Divider(modifier = Modifier.weight(1f), color = BorderLight)
      Text(
        text = if (language == AppLanguage.ARABIC) " أو من خلال " else " Or with ",
        fontSize = 12.sp,
        color = TextMuted,
        modifier = Modifier.padding(horizontal = 8.dp)
      )
      Divider(modifier = Modifier.weight(1f), color = BorderLight)
    }

    Spacer(modifier = Modifier.height(20.dp))

    // Social Logins (Google & Facebook) matching reference
    OutlinedButton(
      onClick = onAuthSuccess,
      modifier = Modifier
        .fillMaxWidth()
        .height(48.dp)
        .testTag("google_login_btn"),
      shape = RoundedCornerShape(24.dp),
      colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF1F2937))
    ) {
      Icon(
        imageVector = Icons.Default.AccountCircle,
        contentDescription = "Google",
        tint = Color(0xFFEA4335),
        modifier = Modifier.size(20.dp)
      )
      Spacer(modifier = Modifier.width(10.dp))
      Text(
        text = if (language == AppLanguage.ARABIC) "تسجيل الدخول عبر Google" else "Sign in with Google",
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold
      )
    }

    Spacer(modifier = Modifier.height(10.dp))

    OutlinedButton(
      onClick = onAuthSuccess,
      modifier = Modifier
        .fillMaxWidth()
        .height(48.dp)
        .testTag("facebook_login_btn"),
      shape = RoundedCornerShape(24.dp),
      colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF1F2937))
    ) {
      Icon(
        imageVector = Icons.Default.Share,
        contentDescription = "Facebook",
        tint = Color(0xFF1877F2),
        modifier = Modifier.size(20.dp)
      )
      Spacer(modifier = Modifier.width(10.dp))
      Text(
        text = if (language == AppLanguage.ARABIC) "تسجيل الدخول عبر Facebook" else "Sign in with Facebook",
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold
      )
    }

    Spacer(modifier = Modifier.height(12.dp))

    // Guest Mode button
    TextButton(
      onClick = onAuthSuccess,
      modifier = Modifier
        .align(Alignment.CenterHorizontally)
        .testTag("guest_mode_btn")
    ) {
      Text(
        text = if (language == AppLanguage.ARABIC) "المتابعة كزائر دون تسجيل دخول ←" else "Continue as Guest →",
        fontSize = 12.sp,
        color = TextSecondary
      )
    }
  }
}
