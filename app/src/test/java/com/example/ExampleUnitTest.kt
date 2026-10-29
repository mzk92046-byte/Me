package com.example

import org.junit.Assert.*
import org.junit.Test

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun testCartCalculationsAndCoupons() {
    val foods = com.example.data.FoodRepository.foodItems.value
    assertTrue(foods.isNotEmpty())

    val firstFood = foods.first()
    com.example.data.FoodRepository.clearCart()
    com.example.data.FoodRepository.addToCart(firstFood, quantity = 2)

    val cart = com.example.data.FoodRepository.cartItems.value
    assertEquals(1, cart.size)
    assertEquals(2, cart.first().quantity)
    assertEquals(firstFood.price * 2, cart.first().totalPrice, 0.01)

    // Test coupon
    val applied = com.example.data.FoodRepository.applyCoupon("KUPA25")
    assertTrue(applied)
    assertEquals(25, com.example.data.FoodRepository.appliedCoupon.value?.discountPercent)
  }
}
