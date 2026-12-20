package com.example

import com.example.data.SampleVastraDataLayer
import com.example.model.CartItem
import com.example.model.Coupon
import com.example.model.DiscountType
import com.example.model.OrderStatus
import com.example.model.PlaceOrderResult
import com.example.model.Product
import com.example.model.ShirtCategory
import com.example.model.ShirtSize
import com.example.model.StoreSettings
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VastraDataLayerTest {

  @Test
  fun `product crud updates products and low stock summary`() = runTest {
    val data = SampleVastraDataLayer()
    val initialCount = data.productsFlow.first().size

    val newShirt =
      Product(
        id = "P-TEST",
        nameHi = "टेस्ट शर्ट",
        nameEn = "Test Shirt",
        descriptionHi = "विवरण",
        descriptionEn = "Description",
        priceInr = 2000,
        discountPercent = 10,
        category = ShirtCategory.PURE_LINEN,
        stockBySize = ShirtSize.entries.associateWith { 1 },
      )
    data.addProduct(newShirt)
    assertEquals(initialCount + 1, data.productsFlow.first().size)
    assertEquals(1800, newShirt.effectivePriceInr)
    assertTrue(newShirt.isLowStock)

    data.deleteProduct("P-TEST")
    assertEquals(initialCount, data.productsFlow.first().size)
  }

  @Test
  fun `order status and coupon active toggle work cleanly`() = runTest {
    val data = SampleVastraDataLayer()
    val firstOrder = data.ordersFlow.first().first()
    data.updateOrderStatus(firstOrder.id, OrderStatus.DELIVERED)
    assertEquals(OrderStatus.DELIVERED, data.ordersFlow.first().first().status)

    val coupon =
      Coupon(
        id = "C-TEST",
        code = "VASTRA20",
        discountType = DiscountType.PERCENTAGE,
        discountValue = 20,
        minOrderValueInr = 1500,
        expiryDate = "2027-12-31",
        isActive = true,
      )
    data.addCoupon(coupon)
    data.toggleCouponActive("C-TEST")
    val toggled = data.couponsFlow.first().first { it.id == "C-TEST" }
    assertFalse(toggled.isActive)
  }

  @Test
  fun `settings update persists in settingsFlow`() = runTest {
    val data = SampleVastraDataLayer()
    data.updateSettings(
      StoreSettings(
        storeNameHi = "वस्त्र बुटीक",
        storeNameEn = "Vastra Boutique",
        deliveryChargeInr = 99,
        freeDeliveryThresholdInr = 1499,
      )
    )
    val updated = data.settingsFlow.first()
    assertEquals("वस्त्र बुटीक", updated.storeNameHi)
    assertEquals(99, updated.deliveryChargeInr)
    assertEquals(1499, updated.freeDeliveryThresholdInr)
  }

  @Test
  fun `placeOrder syncs stock, coupons, customer, and today sales live`() = runTest {
    val data = SampleVastraDataLayer()
    val shirt = data.productsFlow.first().first { it.id == "P101" }
    val initialStockL = shirt.stockFor(ShirtSize.L)
    val initialOrdersCount = data.ordersFlow.first().size
    val initialCustomersCount = data.customersFlow.first().size

    val result =
      data.placeOrder(
        cartItems = listOf(CartItem(productId = "P101", size = ShirtSize.L, quantity = 2)),
        customerName = "राहुल गुप्ता",
        customerPhone = "+91 99999 11111",
        customerEmail = "rahul@example.com",
        customerCity = "Indore",
        shippingAddress = "10, MG Road, Indore",
        couponCode = "FIRST10",
      )

    assertTrue(result is PlaceOrderResult.Success)
    val order = (result as PlaceOrderResult.Success).order
    assertEquals(initialOrdersCount + 1, data.ordersFlow.first().size)
    assertEquals(initialCustomersCount + 1, data.customersFlow.first().size)
    assertEquals(
      initialStockL - 2,
      data.productsFlow.first().first { it.id == "P101" }.stockFor(ShirtSize.L),
    )
    assertTrue(order.discountInr > 0)
    assertEquals(0, order.deliveryFeeInr) // Above ₹999 threshold
  }
}
