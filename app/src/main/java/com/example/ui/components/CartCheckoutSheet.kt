package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.FoodRepository
import com.example.model.AppLanguage
import com.example.model.CartItem
import com.example.model.Coupon
import com.example.model.PaymentMethodType
import com.example.ui.theme.*

@Composable
fun CartCheckoutSheet(
  cartItems: List<CartItem>,
  language: AppLanguage,
  appliedCoupon: Coupon?,
  onDismiss: () -> Unit,
  onUpdateQuantity: (String, Int) -> Unit,
  onRemoveItem: (String) -> Unit,
  onApplyCoupon: (String) -> Boolean,
  onRemoveCoupon: () -> Unit,
  onPlaceOrder: (address: String, paymentMethod: PaymentMethodType) -> Unit
) {
  var selectedAddressType by remember { mutableStateOf("Home") }
  var customAddress by remember { mutableStateOf("Al-Olaya District, Building 44, Riyadh") }
  var selectedPayment by remember { mutableStateOf(PaymentMethodType.CREDIT_CARD) }
  var couponCodeInput by remember { mutableStateOf("") }
  var couponError by remember { mutableStateOf<String?>(null) }

  // Credit card fields
  var cardNumber by remember { mutableStateOf("•••• •••• •••• 4281") }
  var cardHolder by remember { mutableStateOf("MOHAMMED AL-OTAIBI") }
  var expiryDate by remember { mutableStateOf("09/28") }
  var cvv by remember { mutableStateOf("842") }

  val currency = if (language == AppLanguage.ARABIC) "ر.س" else "SAR"

  val subtotal = cartItems.sumOf { it.totalPrice }
  val discount = if (appliedCoupon != null) {
    if (appliedCoupon.code == "FREE") 0.0 else (subtotal * (appliedCoupon.discountPercent / 100.0))
  } else 0.0
  val deliveryFee = if (appliedCoupon?.code == "FREE") 0.0 else 7.00
  val finalTotal = (subtotal - discount + deliveryFee).coerceAtLeast(0.0)

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false)
  ) {
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .fillMaxHeight(0.95f)
        .padding(horizontal = 8.dp, vertical = 6.dp)
        .clip(RoundedCornerShape(24.dp))
        .testTag("cart_checkout_sheet"),
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 8.dp
    ) {
      Column(modifier = Modifier.fillMaxSize()) {
        // Header
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.ShoppingBag,
              contentDescription = null,
              tint = KupaGreenPrimary,
              modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = if (language == AppLanguage.ARABIC) "سلة الطلبات والدفع" else "Cart & Checkout",
              fontSize = 18.sp,
              fontWeight = FontWeight.Bold
            )
          }

          IconButton(onClick = onDismiss) {
            Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
          }
        }

        Divider(color = BorderLight)

        if (cartItems.isEmpty()) {
          Box(
            modifier = Modifier
              .weight(1f)
              .fillMaxWidth(),
            contentAlignment = Alignment.Center
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Icon(
                imageVector = Icons.Default.RemoveShoppingCart,
                contentDescription = null,
                tint = TextMuted,
                modifier = Modifier.size(64.dp)
              )
              Spacer(modifier = Modifier.height(12.dp))
              Text(
                text = if (language == AppLanguage.ARABIC) "سلتك فارغة حالياً" else "Your cart is empty",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary
              )
            }
          }
        } else {
          // Scrollable content
          Column(
            modifier = Modifier
              .weight(1f)
              .verticalScroll(rememberScrollState())
              .padding(16.dp)
          ) {
            // Cart Items List
            Text(
              text = if (language == AppLanguage.ARABIC) "الأطباق المختارة (${cartItems.size})" else "Your Items (${cartItems.size})",
              fontWeight = FontWeight.Bold,
              fontSize = 15.sp
            )
            Spacer(modifier = Modifier.height(8.dp))

            cartItems.forEach { item ->
              val itemTitle = if (language == AppLanguage.ARABIC) item.foodItem.nameAr else item.foodItem.nameEn
              Card(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(vertical = 4.dp),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
              ) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  AsyncImage(
                    model = item.foodItem.imageUrl,
                    contentDescription = itemTitle,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                      .size(56.dp)
                      .clip(RoundedCornerShape(10.dp))
                  )

                  Spacer(modifier = Modifier.width(10.dp))

                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = itemTitle,
                      fontSize = 13.sp,
                      fontWeight = FontWeight.Bold,
                      maxLines = 1
                    )
                    if (item.selectedSauces.isNotEmpty() || item.selectedToppings.isNotEmpty()) {
                      val extras = (item.selectedSauces.map { if (language == AppLanguage.ARABIC) it.nameAr else it.nameEn } +
                          item.selectedToppings.map { if (language == AppLanguage.ARABIC) it.nameAr else it.nameEn })
                        .joinToString(", ")
                      Text(
                        text = "+ $extras",
                        fontSize = 10.sp,
                        color = TextSecondary,
                        maxLines = 1
                      )
                    }
                    Text(
                      text = "%.2f %s".format(item.totalPrice, currency),
                      fontSize = 12.sp,
                      fontWeight = FontWeight.Black,
                      color = KupaGreenPrimary
                    )
                  }

                  // Quantity Stepper
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                  ) {
                    IconButton(
                      onClick = { onUpdateQuantity(item.id, -1) },
                      modifier = Modifier
                        .size(28.dp)
                        .background(Color.White, CircleShape)
                    ) {
                      Icon(
                        imageVector = if (item.quantity == 1) Icons.Default.Delete else Icons.Default.Remove,
                        contentDescription = "Minus",
                        tint = if (item.quantity == 1) KupaRedAlert else KupaGreenPrimary,
                        modifier = Modifier.size(14.dp)
                      )
                    }

                    Text(
                      text = "${item.quantity}",
                      fontWeight = FontWeight.Bold,
                      fontSize = 13.sp,
                      modifier = Modifier.padding(horizontal = 4.dp)
                    )

                    IconButton(
                      onClick = { onUpdateQuantity(item.id, 1) },
                      modifier = Modifier
                        .size(28.dp)
                        .background(KupaGreenPrimary, CircleShape)
                    ) {
                      Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Plus",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                      )
                    }
                  }
                }
              }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Delivery Address Selection (matching 11th screen in reference)
            Text(
              text = if (language == AppLanguage.ARABIC) "عنوان التوصيل (Delivery Address)" else "Delivery Address",
              fontWeight = FontWeight.Bold,
              fontSize = 15.sp
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Address Category Chips (Home, Office, Others)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              listOf("Home", "Office", "Others").forEach { type ->
                val isSelected = selectedAddressType == type
                FilterChip(
                  selected = isSelected,
                  onClick = { selectedAddressType = type },
                  label = {
                    Text(
                      when (type) {
                        "Home" -> if (language == AppLanguage.ARABIC) "المنزل" else "Home"
                        "Office" -> if (language == AppLanguage.ARABIC) "العمل" else "Office"
                        else -> if (language == AppLanguage.ARABIC) "أخرى" else "Others"
                      }
                    )
                  },
                  colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = KupaGreenPrimary,
                    selectedLabelColor = Color.White
                  )
                )
              }
            }

            Spacer(modifier = Modifier.height(6.dp))

            OutlinedTextField(
              value = customAddress,
              onValueChange = { customAddress = it },
              modifier = Modifier.fillMaxWidth(),
              leadingIcon = {
                Icon(
                  imageVector = Icons.Default.LocationOn,
                  contentDescription = null,
                  tint = KupaGreenPrimary
                )
              },
              shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Promo Code Section
            Text(
              text = if (language == AppLanguage.ARABIC) "كوبون الخصم الترويجي" else "Promotional Coupon",
              fontWeight = FontWeight.Bold,
              fontSize = 15.sp
            )
            Spacer(modifier = Modifier.height(6.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically
            ) {
              OutlinedTextField(
                value = couponCodeInput,
                onValueChange = {
                  couponCodeInput = it
                  couponError = null
                },
                placeholder = {
                  Text(
                    text = if (language == AppLanguage.ARABIC) "أدخل الكود (مثال: KUPA25)" else "Code (e.g. KUPA25)",
                    fontSize = 12.sp
                  )
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
              )

              Spacer(modifier = Modifier.width(8.dp))

              Button(
                onClick = {
                  if (couponCodeInput.isNotBlank()) {
                    val success = onApplyCoupon(couponCodeInput)
                    if (!success) {
                      couponError = if (language == AppLanguage.ARABIC) "الكود غير صالح" else "Invalid code"
                    } else {
                      couponCodeInput = ""
                      couponError = null
                    }
                  }
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = KupaGreenPrimary)
              ) {
                Text(if (language == AppLanguage.ARABIC) "تطبيق" else "Apply")
              }
            }

            if (couponError != null) {
              Text(
                text = couponError ?: "",
                color = KupaRedAlert,
                fontSize = 11.sp,
                modifier = Modifier.padding(top = 4.dp)
              )
            }

            if (appliedCoupon != null) {
              Row(
                modifier = Modifier
                  .padding(top = 8.dp)
                  .background(KupaGreenLight, RoundedCornerShape(8.dp))
                  .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Icon(
                  imageVector = Icons.Default.CheckCircle,
                  contentDescription = null,
                  tint = KupaGreenPrimary,
                  modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "${appliedCoupon.code} - ${if (language == AppLanguage.ARABIC) appliedCoupon.descriptionAr else appliedCoupon.descriptionEn}",
                  fontSize = 12.sp,
                  color = KupaGreenDark,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onRemoveCoupon, modifier = Modifier.size(20.dp)) {
                  Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Remove",
                    tint = TextMuted,
                    modifier = Modifier.size(14.dp)
                  )
                }
              }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Payment Methods
            Text(
              text = if (language == AppLanguage.ARABIC) "خيارات الدفع الإلكتروني المتعددة" else "Payment Methods",
              fontWeight = FontWeight.Bold,
              fontSize = 15.sp
            )
            Spacer(modifier = Modifier.height(8.dp))

            PaymentMethodType.values().forEach { method ->
              val isSelected = selectedPayment == method
              Card(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(vertical = 4.dp)
                  .clickable { selectedPayment = method }
                  .border(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = if (isSelected) KupaGreenPrimary else BorderLight,
                    shape = RoundedCornerShape(14.dp)
                  ),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                  containerColor = if (isSelected) KupaGreenLight.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surface
                )
              ) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  RadioButton(
                    selected = isSelected,
                    onClick = { selectedPayment = method },
                    colors = RadioButtonDefaults.colors(selectedColor = KupaGreenPrimary)
                  )
                  Spacer(modifier = Modifier.width(8.dp))

                  Icon(
                    imageVector = when (method) {
                      PaymentMethodType.APPLE_GOOGLE_PAY -> Icons.Default.PhoneAndroid
                      PaymentMethodType.CREDIT_CARD -> Icons.Default.CreditCard
                      PaymentMethodType.MADA_STC_PAY -> Icons.Default.AccountBalanceWallet
                      PaymentMethodType.CASH_ON_DELIVERY -> Icons.Default.LocalAtm
                    },
                    contentDescription = null,
                    tint = KupaGreenPrimary,
                    modifier = Modifier.size(22.dp)
                  )

                  Spacer(modifier = Modifier.width(10.dp))

                  Column {
                    Text(
                      text = if (language == AppLanguage.ARABIC) method.titleAr else method.titleEn,
                      fontWeight = FontWeight.Bold,
                      fontSize = 13.sp
                    )
                    Text(
                      text = when (method) {
                        PaymentMethodType.APPLE_GOOGLE_PAY -> if (language == AppLanguage.ARABIC) "دفع سريع بلمسة واحدة" else "Fast 1-touch biometric pay"
                        PaymentMethodType.CREDIT_CARD -> if (language == AppLanguage.ARABIC) "فيزا، ماستركارد، مدى (تشفير 256-bit)" else "Visa, Mastercard (256-bit SSL)"
                        PaymentMethodType.MADA_STC_PAY -> if (language == AppLanguage.ARABIC) "الدفع عبر المحفظة الرقمية" else "Digital Wallet transfer"
                        PaymentMethodType.CASH_ON_DELIVERY -> if (language == AppLanguage.ARABIC) "ادفع نقداً عند استلام الوجبة" else "Pay cash upon delivery"
                      },
                      fontSize = 11.sp,
                      color = TextSecondary
                    )
                  }
                }
              }
            }

            // Security badge
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.Center
            ) {
              Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = null,
                tint = KupaGreenPrimary,
                modifier = Modifier.size(14.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = if (language == AppLanguage.ARABIC) "جميع المعاملات والبيانات الشخصية مشفرة ومحمية 100%" else "All payments & personal data 100% encrypted",
                fontSize = 11.sp,
                color = TextSecondary
              )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Order Price Breakdown
            Card(
              modifier = Modifier.fillMaxWidth(),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
              shape = RoundedCornerShape(14.dp)
            ) {
              Column(modifier = Modifier.padding(14.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween
                ) {
                  Text(text = if (language == AppLanguage.ARABIC) "المجموع الفرعي" else "Subtotal", fontSize = 13.sp, color = TextSecondary)
                  Text(text = "%.2f %s".format(subtotal, currency), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween
                ) {
                  Text(text = if (language == AppLanguage.ARABIC) "رسوم التوصيل" else "Delivery Fee", fontSize = 13.sp, color = TextSecondary)
                  Text(
                    text = if (deliveryFee == 0.0)
                      (if (language == AppLanguage.ARABIC) "مجاني" else "FREE")
                    else
                      "%.2f %s".format(deliveryFee, currency),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (deliveryFee == 0.0) KupaGreenPrimary else MaterialTheme.colorScheme.onSurface
                  )
                }

                if (discount > 0.0) {
                  Spacer(modifier = Modifier.height(6.dp))
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                  ) {
                    Text(text = if (language == AppLanguage.ARABIC) "خصم الكوبون" else "Coupon Discount", fontSize = 13.sp, color = KupaGreenPrimary)
                    Text(text = "-%.2f %s".format(discount, currency), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = KupaGreenPrimary)
                  }
                }

                Divider(modifier = Modifier.padding(vertical = 10.dp), color = BorderLight)

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = if (language == AppLanguage.ARABIC) "المجموع الكلي" else "Total Amount",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black
                  )
                  Text(
                    text = "%.2f %s".format(finalTotal, currency),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = KupaGreenPrimary
                  )
                }
              }
            }
          }

          // Place Order Button (Matching reference green button)
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shadowElevation = 8.dp,
            color = MaterialTheme.colorScheme.surface
          ) {
            Box(modifier = Modifier.padding(16.dp)) {
              Button(
                onClick = {
                  val finalAddress = "$selectedAddressType: $customAddress"
                  onPlaceOrder(finalAddress, selectedPayment)
                  onDismiss()
                },
                modifier = Modifier
                  .fillMaxWidth()
                  .height(52.dp)
                  .testTag("place_order_button"),
                shape = RoundedCornerShape(26.dp),
                colors = ButtonDefaults.buttonColors(containerColor = KupaGreenPrimary)
              ) {
                Text(
                  text = if (language == AppLanguage.ARABIC)
                    "تأكيد الطلب والدفع (%.2f %s)".format(finalTotal, currency)
                  else
                    "Place Order (%.2f %s)".format(finalTotal, currency),
                  fontSize = 16.sp,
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
}
