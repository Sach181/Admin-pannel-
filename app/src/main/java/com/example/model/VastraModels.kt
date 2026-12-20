package com.example.model

import androidx.annotation.DrawableRes

enum class AppLanguage {
  HINDI,
  ENGLISH,
}

enum class AppMode {
  ADMIN,
  STOREFRONT,
}

enum class AdminDestination {
  DASHBOARD,
  PRODUCTS,
  ORDERS,
  COUPONS,
  CUSTOMERS,
  SETTINGS,
}

enum class ShirtCategory {
  PURE_LINEN,
  OXFORD_COTTON,
  FESTIVE,
  OFFICE,
}

enum class ShirtSize(val label: String) {
  S("S"),
  M("M"),
  L("L"),
  XL("XL"),
  XXL("XXL"),
}

data class Product(
  val id: String,
  val nameHi: String,
  val nameEn: String,
  val descriptionHi: String,
  val descriptionEn: String,
  val priceInr: Int,
  val discountPercent: Int,
  val category: ShirtCategory,
  val stockBySize: Map<ShirtSize, Int>,
  @DrawableRes val defaultImageRes: Int? = null,
  val customImageUri: String? = null,
) {
  val totalStock: Int
    get() = stockBySize.values.sum()

  val isLowStock: Boolean
    get() = totalStock <= 12 || stockBySize.values.any { it <= 2 }

  val effectivePriceInr: Int
    get() = (priceInr * (100 - discountPercent.coerceIn(0, 90))) / 100

  fun stockFor(size: ShirtSize): Int = stockBySize[size] ?: 0

  fun localizedName(lang: AppLanguage): String =
    if (lang == AppLanguage.HINDI) nameHi.ifBlank { nameEn } else nameEn.ifBlank { nameHi }

  fun localizedDescription(lang: AppLanguage): String =
    if (lang == AppLanguage.HINDI) descriptionHi.ifBlank { descriptionEn }
    else descriptionEn.ifBlank { descriptionHi }
}

data class CartItem(
  val productId: String,
  val size: ShirtSize,
  val quantity: Int,
)

enum class OrderStatus {
  PENDING,
  PACKED,
  SHIPPED,
  DELIVERED,
  CANCELLED,
}

data class OrderItem(
  val productId: String,
  val productNameHi: String,
  val productNameEn: String,
  val size: ShirtSize,
  val quantity: Int,
  val unitPriceInr: Int,
) {
  fun localizedName(lang: AppLanguage): String =
    if (lang == AppLanguage.HINDI) productNameHi else productNameEn
}

data class Order(
  val id: String,
  val orderNumber: String,
  val customerName: String,
  val customerPhone: String,
  val shippingAddress: String,
  val items: List<OrderItem>,
  val subtotalInr: Int,
  val discountInr: Int,
  val deliveryFeeInr: Int,
  val totalInr: Int,
  val couponCode: String?,
  val status: OrderStatus,
  val dateLabelHi: String,
  val dateLabelEn: String,
  val isToday: Boolean = false,
) {
  fun localizedDate(lang: AppLanguage): String =
    if (lang == AppLanguage.HINDI) dateLabelHi else dateLabelEn
}

enum class DiscountType {
  PERCENTAGE,
  FIXED,
}

data class Coupon(
  val id: String,
  val code: String,
  val discountType: DiscountType,
  val discountValue: Int,
  val minOrderValueInr: Int,
  val expiryDate: String,
  val isActive: Boolean,
  val usageCount: Int = 0,
)

data class Customer(
  val id: String,
  val name: String,
  val phone: String,
  val email: String,
  val city: String,
  val totalOrders: Int,
  val totalSpentInr: Int,
  val isNewThisWeek: Boolean = false,
)

data class StoreSettings(
  val storeNameHi: String,
  val storeNameEn: String,
  val deliveryChargeInr: Int,
  val freeDeliveryThresholdInr: Int,
) {
  fun localizedStoreName(lang: AppLanguage): String =
    if (lang == AppLanguage.HINDI) storeNameHi else storeNameEn
}

data class DailySalesPoint(
  val dayHi: String,
  val dayEn: String,
  val salesInr: Int,
  val ordersCount: Int,
) {
  fun localizedDay(lang: AppLanguage): String = if (lang == AppLanguage.HINDI) dayHi else dayEn
}

data class DashboardSummary(
  val todaySalesInr: Int,
  val totalOrders: Int,
  val newCustomers: Int,
  val lowStockCount: Int,
  val sevenDaySales: List<DailySalesPoint>,
)

sealed interface PlaceOrderResult {
  data class Success(val order: Order) : PlaceOrderResult

  data class Error(val reasonHi: String, val reasonEn: String) : PlaceOrderResult
}
