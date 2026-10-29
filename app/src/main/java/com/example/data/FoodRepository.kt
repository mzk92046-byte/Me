package com.example.data

import com.example.model.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

object FoodRepository {
  private val scope = CoroutineScope(Dispatchers.Default)

  // Language state
  private val _currentLanguage = MutableStateFlow(AppLanguage.ARABIC)
  val currentLanguage: StateFlow<AppLanguage> = _currentLanguage.asStateFlow()

  fun setLanguage(language: AppLanguage) {
    _currentLanguage.value = language
  }

  // Pre-configured Sauces & Toppings
  val sampleSauces = listOf(
    CustomOption("s1", "Tomato Sauce", "صلصة الطماطم الكلاسيكية", 1.50),
    CustomOption("s2", "Mayonnaise Sauce", "صلصة المايونيز الكريمية", 1.50),
    CustomOption("s3", "KUPA Secret Garlic Sauce", "صلصة كوبا الخاصة بالثوم والأعشاب", 2.00),
    CustomOption("s4", "Spicy Dynamite Sauce", "صلصة الديناميت الحارة", 2.50)
  )

  val sampleToppings = listOf(
    CustomOption("t1", "Crispy Onions", "بصل مقرمش محمص", 1.50),
    CustomOption("t2", "Smoked Sausages", "شرائح سجق مدخن", 3.00),
    CustomOption("t3", "Extra Mozzarella & Cheddar", "جبنة موزاريلا وشيدر إضافية", 3.50),
    CustomOption("t4", "Pickled Jalapeños", "هالبينو حار مخلل", 1.50),
    CustomOption("t5", "Sweet Corn", "ذرة حلوة طازجة", 1.50)
  )

  // Food Menu Items
  private val initialFoods = listOf(
    FoodItem(
      id = "f1",
      nameEn = "Mongolian Chicken Rice with fried fishes",
      nameAr = "أرز الدجاج المنغولي مع السمك المقلي",
      categoryEn = "Top of Week",
      categoryAr = "أطباق الأسبوع",
      price = 32.00,
      originalPrice = 42.00,
      rating = 4.9,
      reviewsCount = 420,
      prepTime = "20-25 min",
      calories = 680,
      imageUrl = "https://images.unsplash.com/photo-1546069901-ba9599a7e63c?auto=format&fit=crop&w=600&q=80",
      descriptionEn = "Fragrant steamed rice paired with tender Mongolian spiced chicken, crispy golden fish bites, fresh herbs, and wok veggies.",
      descriptionAr = "أرز عطري شهي محضر على الطريقة المنغولية مع دجاج متبل طري، قطع سمك مقلية مقرمشة، خضروات طازجة وصلصة خاصة.",
      isTopOfWeek = true,
      isFeatured = true,
      availableSauces = sampleSauces,
      availableToppings = sampleToppings
    ),
    FoodItem(
      id = "f2",
      nameEn = "Authentic Chicken Biryani",
      nameAr = "برياني الدجاج الملكي الفاخر",
      categoryEn = "Top of Week",
      categoryAr = "أطباق الأسبوع",
      price = 28.00,
      originalPrice = 36.00,
      rating = 4.8,
      reviewsCount = 580,
      prepTime = "25-30 min",
      calories = 720,
      imageUrl = "https://images.unsplash.com/photo-1563379091339-03b21ab4a4f8?auto=format&fit=crop&w=600&q=80",
      descriptionEn = "Layered basmati rice infused with saffron, traditional Indian aromatics, and succulent slow-cooked chicken drumsticks.",
      descriptionAr = "أرز بسمتي فاخر منقوع بالزعفران والبهارات الهندية الأصيلة مع قطع دجاج طرية مطهوة على نار هادئة.",
      isTopOfWeek = true,
      isFeatured = true,
      availableSauces = sampleSauces,
      availableToppings = sampleToppings
    ),
    FoodItem(
      id = "f3",
      nameEn = "Italian Mozzarella Pizza",
      nameAr = "بيتزا الموتزاريلا الإيطالية",
      categoryEn = "Top of Week",
      categoryAr = "أطباق الأسبوع",
      price = 34.00,
      originalPrice = null,
      rating = 4.7,
      reviewsCount = 310,
      prepTime = "15-20 min",
      calories = 850,
      imageUrl = "https://images.unsplash.com/photo-1513104890138-7c749659a591?auto=format&fit=crop&w=600&q=80",
      descriptionEn = "Stone-baked artisan pizza dough topped with rich San Marzano tomato puree, fresh mozzarella buffalo, basil, and extra virgin olive oil.",
      descriptionAr = "عجينة إيطالية مخبوزة على الحجر مع صلصة طماطم سان مارزانو، جبنة موزاريلا طازجة، أوراق ريحان وزيت زيتون بكر.",
      isTopOfWeek = true,
      availableSauces = sampleSauces,
      availableToppings = sampleToppings
    ),
    FoodItem(
      id = "f4",
      nameEn = "Creamy Chicken Alfredo Pasta",
      nameAr = "باستا ألفريدو بالدجاج والكريمة",
      categoryEn = "Top of Week",
      categoryAr = "أطباق الأسبوع",
      price = 29.00,
      originalPrice = 35.00,
      rating = 4.8,
      reviewsCount = 260,
      prepTime = "18-22 min",
      calories = 740,
      imageUrl = "https://images.unsplash.com/photo-1621996346565-e3d5d6281691?auto=format&fit=crop&w=600&q=80",
      descriptionEn = "Penne rigate enveloped in velvety garlic-parmesan cream sauce, topped with flame-grilled herb chicken breast.",
      descriptionAr = "باستا بيني غنية بصلصة كريمة الثوم وجبنة البارميزان الإيطالية، تعلوها صدور دجاج مشوية بالأعشاب.",
      isTopOfWeek = true,
      availableSauces = sampleSauces,
      availableToppings = sampleToppings
    ),
    FoodItem(
      id = "f5",
      nameEn = "Golden Chicken Fried Rice",
      nameAr = "أرز الدجاج المقلي المقرمش",
      categoryEn = "Meals",
      categoryAr = "وجبات رئيسية",
      price = 24.00,
      originalPrice = 30.00,
      rating = 4.6,
      reviewsCount = 195,
      prepTime = "15-18 min",
      calories = 590,
      imageUrl = "https://images.unsplash.com/photo-1603133872878-684f208fb84b?auto=format&fit=crop&w=600&q=80",
      descriptionEn = "Wok-tossed jasmine rice with scrambled eggs, scallions, tender chicken slices, and signature Asian sesame glaze.",
      descriptionAr = "أرز ياسمين مقلي في الووك مع البيض المخفوق، البصل الأخضر، شرائح الدجاج الطرية ولمسة السمسم الآسيوية.",
      isFeatured = true,
      availableSauces = sampleSauces,
      availableToppings = sampleToppings
    ),
    FoodItem(
      id = "f6",
      nameEn = "Hearty Chicken Corn Soup",
      nameAr = "شوربة دجاج بالذرة الدافئة",
      categoryEn = "Breakfast",
      categoryAr = "إفطار ومقبلات",
      price = 16.00,
      originalPrice = null,
      rating = 4.7,
      reviewsCount = 140,
      prepTime = "10-15 min",
      calories = 280,
      imageUrl = "https://images.unsplash.com/photo-1547592166-23ac45744acd?auto=format&fit=crop&w=600&q=80",
      descriptionEn = "Warm and comforting slow-simmered chicken broth loaded with shredded chicken breast, sweet corn, and egg ribbons.",
      descriptionAr = "شوربة دافئة ومغذية من مرق الدجاج الغني مع قطع الدجاج المسحوب، الذرة الحلوة ولمسة فلفل أبيض ناعم.",
      availableSauces = sampleSauces,
      availableToppings = sampleToppings
    ),
    FoodItem(
      id = "f7",
      nameEn = "Garden Fresh Wok Vegetables",
      nameAr = "خضار مشكلة طازجة على الصاج",
      categoryEn = "Lunch",
      categoryAr = "غداء صحي",
      price = 18.00,
      originalPrice = 22.00,
      rating = 4.5,
      reviewsCount = 88,
      prepTime = "12-15 min",
      calories = 210,
      imageUrl = "https://images.unsplash.com/photo-1540420773420-3366772f4999?auto=format&fit=crop&w=600&q=80",
      descriptionEn = "Crisp broccoli, bell peppers, snow peas, and carrots flash-fried with roasted garlic and light soy reduction.",
      descriptionAr = "بروكلي طازج، فلفل ألوان، بازلاء وجزر مقلية سريعاً مع ثوم محمص وصلصة صويا خفيفة وصحية.",
      availableSauces = sampleSauces,
      availableToppings = sampleToppings
    ),
    FoodItem(
      id = "f8",
      nameEn = "KUPA Double Smash Burger",
      nameAr = "دبل سماش برجر كوبا الفاخر",
      categoryEn = "Meals",
      categoryAr = "وجبات رئيسية",
      price = 33.00,
      originalPrice = 38.00,
      rating = 4.9,
      reviewsCount = 490,
      prepTime = "15-20 min",
      calories = 890,
      imageUrl = "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?auto=format&fit=crop&w=600&q=80",
      descriptionEn = "Two crispy-edged Angus beef patties, double melted American cheese, caramelized onions, pickles, and brioche bun.",
      descriptionAr = "شريحتا لحم أنجوس بقري مقرمش الحواف مع طبقتين من الجبن الأمريكي الذائب، بصل مكرمل وصوص كوبا في خبز بريوش طري.",
      isFeatured = true,
      availableSauces = sampleSauces,
      availableToppings = sampleToppings
    )
  )

  private val _foodItems = MutableStateFlow(initialFoods)
  val foodItems: StateFlow<List<FoodItem>> = _foodItems.asStateFlow()

  // Favorites state
  private val _favoriteIds = MutableStateFlow<Set<String>>(setOf("f1", "f2", "f8"))
  val favoriteIds: StateFlow<Set<String>> = _favoriteIds.asStateFlow()

  fun toggleFavorite(foodId: String) {
    _favoriteIds.update { set ->
      if (set.contains(foodId)) set - foodId else set + foodId
    }
  }

  // Cart state
  private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
  val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

  fun addToCart(
    food: FoodItem,
    quantity: Int = 1,
    sauces: List<CustomOption> = emptyList(),
    toppings: List<CustomOption> = emptyList(),
    instructions: String = ""
  ) {
    _cartItems.update { current ->
      val existingIndex = current.indexOfFirst {
        it.foodItem.id == food.id &&
            it.selectedSauces == sauces &&
            it.selectedToppings == toppings
      }
      if (existingIndex >= 0) {
        val updated = current.toMutableList()
        val old = updated[existingIndex]
        updated[existingIndex] = old.copy(quantity = old.quantity + quantity)
        updated
      } else {
        current + CartItem(
          id = UUID.randomUUID().toString(),
          foodItem = food,
          quantity = quantity,
          selectedSauces = sauces,
          selectedToppings = toppings,
          specialInstructions = instructions
        )
      }
    }
  }

  fun updateCartQuantity(cartItemId: String, delta: Int) {
    _cartItems.update { current ->
      current.mapNotNull { item ->
        if (item.id == cartItemId) {
          val newQty = item.quantity + delta
          if (newQty > 0) item.copy(quantity = newQty) else null
        } else {
          item
        }
      }
    }
  }

  fun removeFromCart(cartItemId: String) {
    _cartItems.update { it.filterNot { item -> item.id == cartItemId } }
  }

  fun clearCart() {
    _cartItems.value = emptyList()
  }

  // Coupons
  val availableCoupons = listOf(
    Coupon("KUPA50", 50, "50% Discount on First Order (Up to 20 SAR)", "خصم 50% على طلبك الأول (بحد أقصى 20 ر.س)", 30.0),
    Coupon("KUPA25", 25, "25% Discount on Week Specials", "خصم 25% على أطباق الأسبوع المختارة", 40.0),
    Coupon("FREE", 100, "100% Free Delivery Offer", "توصيل مجاني بالكامل لطلبك", 25.0)
  )

  private val _appliedCoupon = MutableStateFlow<Coupon?>(availableCoupons[1]) // Default 25% as shown in screenshot banner
  val appliedCoupon: StateFlow<Coupon?> = _appliedCoupon.asStateFlow()

  fun applyCoupon(code: String): Boolean {
    val found = availableCoupons.find { it.code.equals(code.trim(), ignoreCase = true) }
    if (found != null) {
      _appliedCoupon.value = found
      return true
    }
    return false
  }

  fun removeCoupon() {
    _appliedCoupon.value = null
  }

  // Orders and Live Tracking
  private val _activeOrder = MutableStateFlow<Order?>(null)
  val activeOrder: StateFlow<Order?> = _activeOrder.asStateFlow()

  private val _orderHistory = MutableStateFlow<List<Order>>(
    listOf(
      Order(
        id = "ORD-8941",
        items = listOf(
          CartItem(
            id = "c_hist1",
            foodItem = initialFoods[0],
            quantity = 1,
            selectedSauces = listOf(sampleSauces[0]),
            selectedToppings = listOf(sampleToppings[1], sampleToppings[2])
          )
        ),
        subtotal = 38.50,
        deliveryFee = 5.00,
        discount = 9.60,
        total = 33.90,
        address = "742 Evergreen Terrace, Riyadh, KSA",
        paymentMethod = PaymentMethodType.CREDIT_CARD,
        status = OrderStatus.DELIVERED,
        timestamp = System.currentTimeMillis() - 86400000L * 2,
        isRated = true
      )
    )
  )
  val orderHistory: StateFlow<List<Order>> = _orderHistory.asStateFlow()

  fun placeOrder(
    address: String,
    paymentMethod: PaymentMethodType
  ): Order {
    val items = _cartItems.value
    val subtotal = items.sumOf { it.totalPrice }
    val coupon = _appliedCoupon.value
    val discount = if (coupon != null) {
      if (coupon.code == "FREE") 0.0 else (subtotal * (coupon.discountPercent / 100.0)).coerceAtMost(coupon.maxDiscount.toDouble())
    } else 0.0
    val deliveryFee = if (coupon?.code == "FREE") 0.0 else 7.00
    val total = (subtotal - discount + deliveryFee).coerceAtLeast(0.0)

    val newOrder = Order(
      id = "ORD-" + (1000..9999).random(),
      items = items,
      subtotal = subtotal,
      deliveryFee = deliveryFee,
      discount = discount,
      total = total,
      address = address,
      paymentMethod = paymentMethod,
      status = OrderStatus.CONFIRMED,
      courierProgress = 0.05f
    )

    _activeOrder.value = newOrder
    _orderHistory.update { listOf(newOrder) + it }
    clearCart()

    // Add notification
    addNotification(
      titleEn = "Order #${newOrder.id} Placed!",
      titleAr = "تم تأكيد طلبك #${newOrder.id}!",
      bodyEn = "Your culinary feast is being prepared with love.",
      bodyAr = "وجبتك اللذيذة قيد التحضير بعناية فائقة.",
      type = "order"
    )

    // Start live order tracking simulation
    startTrackingSimulation(newOrder.id)
    return newOrder
  }

  private fun startTrackingSimulation(orderId: String) {
    scope.launch {
      // Step 0 -> 1: Preparing in Kitchen
      delay(3000)
      _activeOrder.update { ord ->
        if (ord?.id == orderId) ord.copy(status = OrderStatus.PREPARING, courierProgress = 0.25f) else ord
      }
      addNotification(
        titleEn = "In the Kitchen!",
        titleAr = "في المطبخ!",
        bodyEn = "Chef is preparing your order #${orderId}.",
        bodyAr = "الشيف يحضر وجبتك الآن بأعلى معايير الجودة.",
        type = "order"
      )

      // Step 1 -> 2: Courier picked up & on the way
      delay(4000)
      _activeOrder.update { ord ->
        if (ord?.id == orderId) ord.copy(status = OrderStatus.ON_THE_WAY, courierProgress = 0.55f) else ord
      }
      addNotification(
        titleEn = "Courier is on the way!",
        titleAr = "المندوب في الطريق إليك!",
        bodyEn = "Tariq picked up your food and is rushing towards you.",
        bodyAr = "استلم طارق الوجبة وهو يقود الدراجة باتجاهك الآن.",
        type = "order"
      )

      // Animate courier moving
      for (progress in listOf(0.70f, 0.85f, 0.95f)) {
        delay(2500)
        _activeOrder.update { ord ->
          if (ord?.id == orderId) ord.copy(courierProgress = progress) else ord
        }
      }

      // Delivered!
      delay(3000)
      _activeOrder.update { ord ->
        if (ord?.id == orderId) ord.copy(status = OrderStatus.DELIVERED, courierProgress = 1.0f) else ord
      }
      addNotification(
        titleEn = "Order Delivered! Bon Appétit!",
        titleAr = "وصل طلبك! بالعافية والهنـاء!",
        bodyEn = "Your food has arrived at your doorstep. Please rate our service.",
        bodyAr = "وصل المندوب إلى بابك وسلمك الوجبة ساخنة. شاركنا تقييمك!",
        type = "order"
      )
    }
  }

  fun reorderPastOrder(order: Order) {
    _cartItems.value = order.items.map { it.copy(id = UUID.randomUUID().toString()) }
  }

  // 24/7 Live Support Chat
  private val _chatMessages = MutableStateFlow<List<SupportChatMessage>>(
    listOf(
      SupportChatMessage(
        id = "m1",
        isUser = false,
        message = "مرحباً بك في خدمة عملاء KUPA! 🛵 نتشرف بخدمتك على مدار الساعة، كيف يمكننا مساعدتك اليوم؟\n\nWelcome to KUPA 24/7 Live Support! How can we assist you today?",
        time = "Now"
      )
    )
  )
  val chatMessages: StateFlow<List<SupportChatMessage>> = _chatMessages.asStateFlow()

  fun sendSupportMessage(text: String) {
    if (text.isBlank()) return
    val userMsg = SupportChatMessage(
      id = UUID.randomUUID().toString(),
      isUser = true,
      message = text,
      time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
    )
    _chatMessages.update { it + userMsg }

    // Instant realistic intelligent response
    scope.launch {
      delay(1000)
      val reply = generateSupportAnswer(text)
      val botMsg = SupportChatMessage(
        id = UUID.randomUUID().toString(),
        isUser = false,
        message = reply,
        time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
      )
      _chatMessages.update { it + botMsg }
    }
  }

  private fun generateSupportAnswer(prompt: String): String {
    val p = prompt.lowercase()
    return when {
      p.contains("order") || p.contains("طلب") || p.contains("وين") || p.contains("تأخر") ->
        "يمكنك متابعة موقع المندوب بدقة عبر شاشة 'تتبع الطلب المباشر'. مندوبنا طارق يقترب من موقعك وتصلك الوجبة ساخنة خلال دقائق معدودة! ⏱️"
      p.contains("refund") || p.contains("استرجاع") || p.contains("فلوس") || p.contains("إلغاء") ->
        "نضمن لك استرجاع المبلغ بالكامل فوراً إلى محفظتك أو بطاقتك الائتمانية في حال وجود أي مشكلة في الجودة أو الطلب. يسعدنا تقديم كود خصم إضافي لك: KUPA50 💳"
      p.contains("driver") || p.contains("مندوب") || p.contains("اتصال") ->
        "يمكنك الاتصال مباشرة بالمندوب أو مراسلته عبر زر الهاتف الأخضر في شاشة التتبع المباشر. رقم المندوب: +966 55 123 4567 📞"
      p.contains("discount") || p.contains("خصم") || p.contains("كود") || p.contains("promo") ->
        "استخدم كود الخصم الحصري KUPA25 للحصول على خصم 25% أو كود FREE لتوصيل مجاني بالكامل! 🎁"
      p.contains("payment") || p.contains("دفع") || p.contains("مدى") || p.contains("بطاقة") ->
        "نوفر خيارات دفع إلكترونية متعددة وآمنة تشمل: Apple Pay، مدى، فيزا/ماستركارد، STC Pay، بالإضافة إلى الدفع عند الاستلام. جميع بياناتك مشفرة بالكامل 🔒"
      else ->
        "شكراً لتواصلك معنا! فريق دعم KUPA يعمل على مدار الساعة لخدمتك. هل ترغب في تعديل تفاصيل طلبك أو التحدث مع مدير الفرع مباشرة؟ نحن هنا دائماً لخدمتك بأفضل معايير الراحة والسرعة 🌟"
    }
  }

  // Reviews & Ratings
  private val _reviews = MutableStateFlow<List<RestaurantReview>>(emptyList())
  val reviews: StateFlow<List<RestaurantReview>> = _reviews.asStateFlow()

  fun submitReview(
    restaurantRating: Int,
    courierRating: Int,
    tags: List<String>,
    comment: String
  ) {
    val review = RestaurantReview(
      id = UUID.randomUUID().toString(),
      restaurantRating = restaurantRating,
      courierRating = courierRating,
      tags = tags,
      comment = comment,
      date = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
    )
    _reviews.update { listOf(review) + it }
    _activeOrder.update { it?.copy(isRated = true) }
    addNotification(
      titleEn = "Thank you for rating!",
      titleAr = "شكراً لتقييمك الرائع!",
      bodyEn = "Your feedback helps us continuously improve KUPA service.",
      bodyAr = "رأيك يهمنا ويساعدنا على تطوير خدمات التوصيل وجودة الأطباق.",
      type = "system"
    )
  }

  // Notifications
  private val _notifications = MutableStateFlow<List<NotificationItem>>(
    listOf(
      NotificationItem(
        id = "n1",
        titleEn = "25% Weekend Flash Offer! 🔥",
        titleAr = "عرض نهاية الأسبوع: خصم 25%! 🔥",
        bodyEn = "Get 25% off all Top of Week meals with code KUPA25.",
        bodyAr = "استمتع بخصم 25% على أشهى وجبات الأسبوع باستخدام كود KUPA25.",
        timeAgo = "1h ago",
        type = "promo"
      ),
      NotificationItem(
        id = "n2",
        titleEn = "Welcome to KUPA Food Delivery! 🛵",
        titleAr = "أهلاً بك في عائلة KUPA! 🛵",
        bodyEn = "Enjoy lightning fast delivery and delicious meals at your doorstep.",
        bodyAr = "نتمنى لك تجربة ممتعة مع أسرع خدمة توصيل وألذ الأطباق المختارة.",
        timeAgo = "2h ago",
        type = "system"
      )
    )
  )
  val notifications: StateFlow<List<NotificationItem>> = _notifications.asStateFlow()

  fun addNotification(titleEn: String, titleAr: String, bodyEn: String, bodyAr: String, type: String) {
    val item = NotificationItem(
      id = UUID.randomUUID().toString(),
      titleEn = titleEn,
      titleAr = titleAr,
      bodyEn = bodyEn,
      bodyAr = bodyAr,
      timeAgo = "Just now",
      type = type
    )
    _notifications.update { listOf(item) + it }
  }

  fun markAllNotificationsRead() {
    _notifications.update { list -> list.map { it.copy(isRead = true) } }
  }

  // Restaurant Management Dashboard (Owner mode)
  private val _restaurantStats = MutableStateFlow(
    RestaurantStats(
      todaySales = 4850.00,
      totalOrders = 138,
      averageRating = 4.86,
      activeDeliveries = 14,
      completedOrders = 124
    )
  )
  val restaurantStats: StateFlow<RestaurantStats> = _restaurantStats.asStateFlow()

  fun toggleItemAvailability(foodId: String) {
    _foodItems.update { list ->
      list.map { if (it.id == foodId) it.copy(isAvailable = !it.isAvailable) else it }
    }
  }

  fun addNewDish(dish: FoodItem) {
    _foodItems.update { listOf(dish) + it }
    addNotification(
      titleEn = "New Menu Item Added!",
      titleAr = "تمت إضافة طبق جديد للقائمة!",
      bodyEn = "${dish.nameEn} is now live on KUPA.",
      bodyAr = "أصبح طبق ${dish.nameAr} متاحاً للطلب الآن.",
      type = "system"
    )
  }
}
