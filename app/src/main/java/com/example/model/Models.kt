package com.example.model

enum class AppLanguage(val code: String, val displayName: String) {
  ARABIC("ar", "العربية"),
  ENGLISH("en", "English")
}

data class CustomOption(
  val id: String,
  val nameEn: String,
  val nameAr: String,
  val price: Double
)

data class FoodItem(
  val id: String,
  val nameEn: String,
  val nameAr: String,
  val categoryEn: String,
  val categoryAr: String,
  val price: Double,
  val originalPrice: Double? = null,
  val rating: Double,
  val reviewsCount: Int,
  val prepTime: String,
  val calories: Int,
  val imageUrl: String,
  val descriptionEn: String,
  val descriptionAr: String,
  val isTopOfWeek: Boolean = false,
  val isFeatured: Boolean = false,
  val availableSauces: List<CustomOption> = emptyList(),
  val availableToppings: List<CustomOption> = emptyList(),
  val isAvailable: Boolean = true
)

data class CartItem(
  val id: String,
  val foodItem: FoodItem,
  var quantity: Int,
  val selectedSauces: List<CustomOption> = emptyList(),
  val selectedToppings: List<CustomOption> = emptyList(),
  val specialInstructions: String = ""
) {
  val unitPrice: Double
    get() {
      val saucesPrice = selectedSauces.sumOf { it.price }
      val toppingsPrice = selectedToppings.sumOf { it.price }
      return foodItem.price + saucesPrice + toppingsPrice
    }

  val totalPrice: Double
    get() = unitPrice * quantity
}

enum class OrderStatus(val titleEn: String, val titleAr: String, val stepIndex: Int) {
  CONFIRMED("Order Placed", "تم تأكيد الطلب", 0),
  PREPARING("Preparing Food", "جاري تحضير الوجبة بالمطبخ", 1),
  ON_THE_WAY("On the Way", "المندوب في الطريق إليك", 2),
  DELIVERED("Delivered", "تم التوصيل بنجاح", 3)
}

enum class PaymentMethodType(val titleEn: String, val titleAr: String) {
  APPLE_GOOGLE_PAY("Google / Apple Pay", "جوجل / آبل باي"),
  CREDIT_CARD("Credit / Debit Card", "بطاقة ائتمانية / مدى"),
  MADA_STC_PAY("Mada / STC Pay", "مدى / STC Pay"),
  CASH_ON_DELIVERY("Cash on Delivery", "الدفع عند الاستلام")
}

data class Order(
  val id: String,
  val items: List<CartItem>,
  val subtotal: Double,
  val deliveryFee: Double,
  val discount: Double,
  val total: Double,
  val address: String,
  val paymentMethod: PaymentMethodType,
  var status: OrderStatus = OrderStatus.CONFIRMED,
  val timestamp: Long = System.currentTimeMillis(),
  val courierName: String = "Tariq Al-Ghamdi (طارق الغامدي)",
  val courierPhone: String = "+966 55 123 4567",
  val courierRating: Double = 4.9,
  val courierVehicle: String = "Honda Super Cub 125 • 4281-KSA",
  var courierProgress: Float = 0.2f, // 0.0 to 1.0 along route
  val estimatedMinutes: Int = 18,
  val isRated: Boolean = false
)

data class Coupon(
  val code: String,
  val discountPercent: Int,
  val descriptionEn: String,
  val descriptionAr: String,
  val maxDiscount: Double = 30.0,
  val minSpend: Double = 0.0
)

data class SupportChatMessage(
  val id: String,
  val isUser: Boolean,
  val message: String,
  val time: String
)

data class RestaurantReview(
  val id: String,
  val restaurantRating: Int,
  val courierRating: Int,
  val tags: List<String>,
  val comment: String,
  val date: String
)

data class NotificationItem(
  val id: String,
  val titleEn: String,
  val titleAr: String,
  val bodyEn: String,
  val bodyAr: String,
  val timeAgo: String,
  val type: String, // "order", "promo", "system"
  var isRead: Boolean = false
)

data class RestaurantStats(
  val todaySales: Double,
  val totalOrders: Int,
  val averageRating: Double,
  val activeDeliveries: Int,
  val completedOrders: Int
)
