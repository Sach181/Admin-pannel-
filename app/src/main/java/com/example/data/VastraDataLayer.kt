package com.example.data

import com.example.R
import com.example.model.CartItem
import com.example.model.Coupon
import com.example.model.Customer
import com.example.model.DailySalesPoint
import com.example.model.DashboardSummary
import com.example.model.DiscountType
import com.example.model.Order
import com.example.model.OrderItem
import com.example.model.OrderStatus
import com.example.model.PlaceOrderResult
import com.example.model.Product
import com.example.model.ShirtCategory
import com.example.model.ShirtSize
import com.example.model.StoreSettings
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine

/**
 * Separated Data Layer abstraction. Replace [SampleVastraDataLayer] with a Retrofit/Firestore
 * implementation when connecting to a live backend.
 */
interface VastraDataSource {
  val productsFlow: Flow<List<Product>>
  val ordersFlow: Flow<List<Order>>
  val couponsFlow: Flow<List<Coupon>>
  val customersFlow: Flow<List<Customer>>
  val settingsFlow: Flow<StoreSettings>
  val dashboardSummaryFlow: Flow<DashboardSummary>

  fun addProduct(product: Product)

  fun updateProduct(product: Product)

  fun deleteProduct(productId: String)

  fun updateOrderStatus(orderId: String, newStatus: OrderStatus)

  fun addCoupon(coupon: Coupon)

  fun updateCoupon(coupon: Coupon)

  fun toggleCouponActive(couponId: String)

  fun deleteCoupon(couponId: String)

  fun updateSettings(settings: StoreSettings)

  fun calculateCouponDiscount(code: String?, subtotalInr: Int): Int

  fun placeOrder(
    cartItems: List<CartItem>,
    customerName: String,
    customerPhone: String,
    customerEmail: String,
    customerCity: String,
    shippingAddress: String,
    couponCode: String?,
  ): PlaceOrderResult
}

class SampleVastraDataLayer : VastraDataSource {

  private val _products = MutableStateFlow(initialProducts())
  private val _orders = MutableStateFlow(initialOrders())
  private val _coupons = MutableStateFlow(initialCoupons())
  private val _customers = MutableStateFlow(initialCustomers())
  private val _settings =
    MutableStateFlow(
      StoreSettings(
        storeNameHi = "वस्त्र",
        storeNameEn = "Vastra",
        deliveryChargeInr = 79,
        freeDeliveryThresholdInr = 999,
      )
    )

  private val historicalSixDaysSales =
    listOf(
      DailySalesPoint("सोम", "Mon", 14200, 7),
      DailySalesPoint("मंगल", "Tue", 18950, 9),
      DailySalesPoint("बुध", "Wed", 12400, 6),
      DailySalesPoint("गुरु", "Thu", 22600, 11),
      DailySalesPoint("शुक्र", "Fri", 26800, 13),
      DailySalesPoint("शनि", "Sat", 31450, 15),
    )

  override val productsFlow: Flow<List<Product>> = _products
  override val ordersFlow: Flow<List<Order>> = _orders
  override val couponsFlow: Flow<List<Coupon>> = _coupons
  override val customersFlow: Flow<List<Customer>> = _customers
  override val settingsFlow: Flow<StoreSettings> = _settings

  override val dashboardSummaryFlow: Flow<DashboardSummary> =
    combine(_products, _orders, _customers) { products, orders, customers ->
      val todayOrders = orders.filter { it.isToday && it.status != OrderStatus.CANCELLED }
      val todaySales = todayOrders.sumOf { it.totalInr }
      val lowStockCount = products.count { it.isLowStock }
      val newCustomersCount = customers.count { it.isNewThisWeek }
      val todayPoint = DailySalesPoint("आज", "Today", todaySales, todayOrders.size)

      DashboardSummary(
        todaySalesInr = todaySales,
        totalOrders = orders.size,
        newCustomers = newCustomersCount,
        lowStockCount = lowStockCount,
        sevenDaySales = historicalSixDaysSales + todayPoint,
      )
    }

  override fun addProduct(product: Product) {
    val withId =
      if (product.id.isBlank()) product.copy(id = "P-${UUID.randomUUID().toString().take(6)}")
      else product
    _products.value = listOf(withId) + _products.value
  }

  override fun updateProduct(product: Product) {
    _products.value = _products.value.map { if (it.id == product.id) product else it }
  }

  override fun deleteProduct(productId: String) {
    _products.value = _products.value.filterNot { it.id == productId }
  }

  override fun updateOrderStatus(orderId: String, newStatus: OrderStatus) {
    _orders.value = _orders.value.map { if (it.id == orderId) it.copy(status = newStatus) else it }
  }

  override fun addCoupon(coupon: Coupon) {
    val withId =
      if (coupon.id.isBlank()) coupon.copy(id = "C-${UUID.randomUUID().toString().take(6)}")
      else coupon
    _coupons.value = listOf(withId) + _coupons.value
  }

  override fun updateCoupon(coupon: Coupon) {
    _coupons.value = _coupons.value.map { if (it.id == coupon.id) coupon else it }
  }

  override fun toggleCouponActive(couponId: String) {
    _coupons.value =
      _coupons.value.map { if (it.id == couponId) it.copy(isActive = !it.isActive) else it }
  }

  override fun deleteCoupon(couponId: String) {
    _coupons.value = _coupons.value.filterNot { it.id == couponId }
  }

  override fun updateSettings(settings: StoreSettings) {
    _settings.value = settings
  }

  override fun calculateCouponDiscount(code: String?, subtotalInr: Int): Int {
    if (code.isNullOrBlank() || subtotalInr <= 0) return 0
    val normalized = code.trim().uppercase()
    val coupon = _coupons.value.find { it.code.uppercase() == normalized && it.isActive } ?: return 0
    if (subtotalInr < coupon.minOrderValueInr) return 0
    return when (coupon.discountType) {
      DiscountType.PERCENTAGE -> ((subtotalInr * coupon.discountValue) / 100).coerceAtMost(subtotalInr)
      DiscountType.FIXED -> coupon.discountValue.coerceAtMost(subtotalInr)
    }
  }

  override fun placeOrder(
    cartItems: List<CartItem>,
    customerName: String,
    customerPhone: String,
    customerEmail: String,
    customerCity: String,
    shippingAddress: String,
    couponCode: String?,
  ): PlaceOrderResult {
    if (cartItems.isEmpty()) {
      return PlaceOrderResult.Error("बैग खाली है।", "Your bag is empty.")
    }
    if (customerName.isBlank() || customerPhone.isBlank() || shippingAddress.isBlank()) {
      return PlaceOrderResult.Error(
        "कृपया नाम, फ़ोन और डिलीवरी पता भरें।",
        "Please enter name, phone, and shipping address.",
      )
    }

    val currentProducts = _products.value
    val orderItems = mutableListOf<OrderItem>()
    val updatedStockMap = currentProducts.associate { it.id to it.stockBySize.toMutableMap() }

    for (cartItem in cartItems) {
      val product = currentProducts.find { it.id == cartItem.productId }
        ?: return PlaceOrderResult.Error("प्रोडक्ट उपलब्ध नहीं है।", "Product is no longer available.")
      val sizeMap = updatedStockMap[product.id]!!
      val available = sizeMap[cartItem.size] ?: 0
      if (available < cartItem.quantity) {
        return PlaceOrderResult.Error(
          "${product.nameHi} (${cartItem.size.label}) का स्टॉक कम है।",
          "Insufficient stock for ${product.nameEn} (${cartItem.size.label}).",
        )
      }
      sizeMap[cartItem.size] = available - cartItem.quantity
      orderItems.add(
        OrderItem(
          productId = product.id,
          productNameHi = product.nameHi,
          productNameEn = product.nameEn,
          size = cartItem.size,
          quantity = cartItem.quantity,
          unitPriceInr = product.effectivePriceInr,
        )
      )
    }

    val subtotal = orderItems.sumOf { it.unitPriceInr * it.quantity }
    val cleanCoupon = couponCode?.trim()?.uppercase()?.takeIf { it.isNotEmpty() }
    val discount = calculateCouponDiscount(cleanCoupon, subtotal)
    val appliedCoupon = if (discount > 0) cleanCoupon else null
    val currentSettings = _settings.value
    val afterDiscount = (subtotal - discount).coerceAtLeast(0)
    val deliveryFee =
      if (afterDiscount >= currentSettings.freeDeliveryThresholdInr) 0
      else currentSettings.deliveryChargeInr
    val grandTotal = afterDiscount + deliveryFee

    val nextNum = 1049 + _orders.value.size
    val newOrder =
      Order(
        id = "O-${UUID.randomUUID().toString().take(6)}",
        orderNumber = "VST-$nextNum",
        customerName = customerName.trim(),
        customerPhone = customerPhone.trim(),
        shippingAddress = shippingAddress.trim(),
        items = orderItems,
        subtotalInr = subtotal,
        discountInr = discount,
        deliveryFeeInr = deliveryFee,
        totalInr = grandTotal,
        couponCode = appliedCoupon,
        status = OrderStatus.PENDING,
        dateLabelHi = "अभी",
        dateLabelEn = "Just now",
        isToday = true,
      )

    // Sync products stock
    _products.value =
      currentProducts.map { p ->
        p.copy(stockBySize = updatedStockMap[p.id]?.toMap() ?: p.stockBySize)
      }

    // Sync coupon usage
    if (appliedCoupon != null) {
      _coupons.value =
        _coupons.value.map { c ->
          if (c.code.uppercase() == appliedCoupon) c.copy(usageCount = c.usageCount + 1) else c
        }
    }

    // Sync customer record
    val cleanPhone = customerPhone.trim()
    val existingCustomer = _customers.value.find { it.phone == cleanPhone }
    _customers.value =
      if (existingCustomer != null) {
        _customers.value.map { c ->
          if (c.id == existingCustomer.id) {
            c.copy(
              totalOrders = c.totalOrders + 1,
              totalSpentInr = c.totalSpentInr + grandTotal,
            )
          } else {
            c
          }
        }
      } else {
        listOf(
          Customer(
            id = "CU-${UUID.randomUUID().toString().take(6)}",
            name = customerName.trim(),
            phone = cleanPhone,
            email = customerEmail.trim().ifBlank { "customer@vastra.in" },
            city = customerCity.trim().ifBlank { "India" },
            totalOrders = 1,
            totalSpentInr = grandTotal,
            isNewThisWeek = true,
          )
        ) + _customers.value
      }

    // Prepend live order
    _orders.value = listOf(newOrder) + _orders.value
    return PlaceOrderResult.Success(newOrder)
  }

  private fun initialProducts(): List<Product> =
    listOf(
      Product(
        id = "P101",
        nameHi = "जयपुर हैंडलूम शुद्ध लिनेन शर्ट",
        nameEn = "Jaipur Handloom Pure Linen Shirt",
        descriptionHi = "100% यूरोपियन फ़्लैक्स लिनेन, नारियल शेल बटन और आरामदायक रेगुलर फ़िट।",
        descriptionEn = "100% breathable flax linen with coconut shell buttons and relaxed fit.",
        priceInr = 2499,
        discountPercent = 15,
        category = ShirtCategory.PURE_LINEN,
        stockBySize =
          mapOf(
            ShirtSize.S to 6,
            ShirtSize.M to 11,
            ShirtSize.L to 9,
            ShirtSize.XL to 4,
            ShirtSize.XXL to 3,
          ),
        defaultImageRes = R.drawable.img_shirt_linen,
      ),
      Product(
        id = "P102",
        nameHi = "इंडिगो स्लेट ऑक्सफ़ोर्ड कॉटन शर्ट",
        nameEn = "Indigo Slate Oxford Cotton Shirt",
        descriptionHi = "प्रीमियम कॉम्बेड कॉटन ऑक्सफ़ोर्ड बुनाई, बटन-डाउन कॉलर के साथ।",
        descriptionEn = "Signature combed Oxford weave with structured button-down collar.",
        priceInr = 1899,
        discountPercent = 10,
        category = ShirtCategory.OXFORD_COTTON,
        stockBySize =
          mapOf(
            ShirtSize.S to 8,
            ShirtSize.M to 14,
            ShirtSize.L to 12,
            ShirtSize.XL to 7,
            ShirtSize.XXL to 5,
          ),
        defaultImageRes = R.drawable.img_shirt_oxford,
      ),
      Product(
        id = "P103",
        nameHi = "बनारसी जरी बॉर्डर फ़ेस्टिव कुर्ता-शर्ट",
        nameEn = "Banarasi Zari Trim Festive Shirt",
        descriptionHi = "गहरे गेरुआ सिल्क-कॉटन में बुना हुआ जकॉर्ड कॉलर और कफ़ बॉर्डर।",
        descriptionEn = "Rich sienna silk-cotton blend finished with woven jacquard placket trim.",
        priceInr = 2899,
        discountPercent = 12,
        category = ShirtCategory.FESTIVE,
        stockBySize =
          mapOf(
            ShirtSize.S to 2,
            ShirtSize.M to 3,
            ShirtSize.L to 2,
            ShirtSize.XL to 1,
            ShirtSize.XXL to 1,
          ),
        defaultImageRes = R.drawable.img_shirt_festive,
      ),
      Product(
        id = "P104",
        nameHi = "एग्ज़िक्यूटिव पिनस्ट्राइप ऑफ़िस शर्ट",
        nameEn = "Executive Pinstripe Office Shirt",
        descriptionHi = "रिंकल-रेज़िस्टेंट एजिप्शियन कॉटन, पूरे दिन ऑफ़िस के लिए उत्तम।",
        descriptionEn = "Wrinkle-resistant Giza cotton tailored for crisp all-day formal wear.",
        priceInr = 2199,
        discountPercent = 0,
        category = ShirtCategory.OFFICE,
        stockBySize =
          mapOf(
            ShirtSize.S to 5,
            ShirtSize.M to 9,
            ShirtSize.L to 10,
            ShirtSize.XL to 6,
            ShirtSize.XXL to 4,
          ),
        defaultImageRes = R.drawable.img_shirt_office,
      ),
      Product(
        id = "P105",
        nameHi = "सैंडस्टोन मैंडरिन कॉलर लिनेन शर्ट",
        nameEn = "Sandstone Mandarin Collar Linen",
        descriptionHi = "हल्की और हवादार नेचुरल डाइड लिनेन शर्ट, कैज़ुअल व ट्रैवल के लिए।",
        descriptionEn = "Airy natural-dyed linen mandarin shirt crafted for warm afternoons.",
        priceInr = 2299,
        discountPercent = 20,
        category = ShirtCategory.PURE_LINEN,
        stockBySize =
          mapOf(
            ShirtSize.S to 1,
            ShirtSize.M to 2,
            ShirtSize.L to 3,
            ShirtSize.XL to 2,
            ShirtSize.XXL to 0,
          ),
        defaultImageRes = R.drawable.img_shirt_linen,
      ),
      Product(
        id = "P106",
        nameHi = "क्लासिक आइवरी ऑफ़िस शर्ट",
        nameEn = "Classic Ivory Tailored Office Shirt",
        descriptionHi = "डबल-प्लाई कॉटन ट्विस्ट, फ्रेंच प्लैकेट और मदर-ऑफ़-पर्ल बटन।",
        descriptionEn = "2-ply cotton twill with crisp spread collar and pearl buttons.",
        priceInr = 1999,
        discountPercent = 5,
        category = ShirtCategory.OFFICE,
        stockBySize =
          mapOf(
            ShirtSize.S to 3,
            ShirtSize.M to 2,
            ShirtSize.L to 1,
            ShirtSize.XL to 2,
            ShirtSize.XXL to 2,
          ),
        defaultImageRes = R.drawable.img_shirt_office,
      ),
    )

  private fun initialOrders(): List<Order> =
    listOf(
      Order(
        id = "O1",
        orderNumber = "VST-1048",
        customerName = "आरव शर्मा / Aarav Sharma",
        customerPhone = "+91 98201 44521",
        shippingAddress = "14B, मालवीय नगर, जयपुर, राजस्थान 302017",
        items =
          listOf(
            OrderItem(
              "P101",
              "जयपुर हैंडलूम शुद्ध लिनेन शर्ट",
              "Jaipur Handloom Pure Linen Shirt",
              ShirtSize.L,
              2,
              2124,
            ),
            OrderItem(
              "P102",
              "इंडिगो स्लेट ऑक्सफ़ोर्ड कॉटन शर्ट",
              "Indigo Slate Oxford Cotton Shirt",
              ShirtSize.M,
              1,
              1709,
            ),
          ),
        subtotalInr = 5957,
        discountInr = 596,
        deliveryFeeInr = 0,
        totalInr = 5361,
        couponCode = "FIRST10",
        status = OrderStatus.PENDING,
        dateLabelHi = "आज, 11:20 AM",
        dateLabelEn = "Today, 11:20 AM",
        isToday = true,
      ),
      Order(
        id = "O2",
        orderNumber = "VST-1047",
        customerName = "विवान पटेल / Vivaan Patel",
        customerPhone = "+91 98790 12388",
        shippingAddress = "302, नवरंगपुरा, अहमदाबाद, गुजरात 380009",
        items =
          listOf(
            OrderItem(
              "P103",
              "बनारसी जरी बॉर्डर फ़ेस्टिव कुर्ता-शर्ट",
              "Banarasi Zari Trim Festive Shirt",
              ShirtSize.XL,
              1,
              2551,
            )
          ),
        subtotalInr = 2551,
        discountInr = 250,
        deliveryFeeInr = 0,
        totalInr = 2301,
        couponCode = "FESTIVE250",
        status = OrderStatus.PACKED,
        dateLabelHi = "आज, 09:45 AM",
        dateLabelEn = "Today, 09:45 AM",
        isToday = true,
      ),
      Order(
        id = "O3",
        orderNumber = "VST-1046",
        customerName = "रोहन वर्मा / Rohan Verma",
        customerPhone = "+91 99104 77612",
        shippingAddress = "E-42, ग्रेटर कैलाश 1, नई दिल्ली 110048",
        items =
          listOf(
            OrderItem(
              "P104",
              "एग्ज़िक्यूटिव पिनस्ट्राइप ऑफ़िस शर्ट",
              "Executive Pinstripe Office Shirt",
              ShirtSize.L,
              2,
              2199,
            )
          ),
        subtotalInr = 4398,
        discountInr = 0,
        deliveryFeeInr = 0,
        totalInr = 4398,
        couponCode = null,
        status = OrderStatus.SHIPPED,
        dateLabelHi = "आज, 08:15 AM",
        dateLabelEn = "Today, 08:15 AM",
        isToday = true,
      ),
      Order(
        id = "O4",
        orderNumber = "VST-1045",
        customerName = "कबीर मेहता / Kabir Mehta",
        customerPhone = "+91 98211 90834",
        shippingAddress = "704, पाली हिल, बांद्रा वेस्ट, मुंबई 400050",
        items =
          listOf(
            OrderItem(
              "P105",
              "सैंडस्टोन मैंडरिन कॉलर लिनेन शर्ट",
              "Sandstone Mandarin Collar Linen",
              ShirtSize.M,
              1,
              1839,
            )
          ),
        subtotalInr = 1839,
        discountInr = 0,
        deliveryFeeInr = 0,
        totalInr = 1839,
        couponCode = null,
        status = OrderStatus.DELIVERED,
        dateLabelHi = "कल, 06:40 PM",
        dateLabelEn = "Yesterday, 06:40 PM",
        isToday = false,
      ),
      Order(
        id = "O5",
        orderNumber = "VST-1044",
        customerName = "अर्जुन नायर / Arjun Nair",
        customerPhone = "+91 97450 65120",
        shippingAddress = "18, इंदिरानगर 100 फीट रोड, बेंगलुरु 560038",
        items =
          listOf(
            OrderItem(
              "P102",
              "इंडिगो स्लेट ऑक्सफ़ोर्ड कॉटन शर्ट",
              "Indigo Slate Oxford Cotton Shirt",
              ShirtSize.S,
              1,
              1709,
            )
          ),
        subtotalInr = 1709,
        discountInr = 171,
        deliveryFeeInr = 0,
        totalInr = 1538,
        couponCode = "FIRST10",
        status = OrderStatus.DELIVERED,
        dateLabelHi = "कल, 02:10 PM",
        dateLabelEn = "Yesterday, 02:10 PM",
        isToday = false,
      ),
      Order(
        id = "O6",
        orderNumber = "VST-1043",
        customerName = "समीर जोशी / Sameer Joshi",
        customerPhone = "+91 98230 33190",
        shippingAddress = "22, कोरेगांव पार्क, पुणे 411001",
        items =
          listOf(
            OrderItem(
              "P106",
              "क्लासिक आइवरी ऑफ़िस शर्ट",
              "Classic Ivory Tailored Office Shirt",
              ShirtSize.M,
              1,
              1899,
            )
          ),
        subtotalInr = 1899,
        discountInr = 0,
        deliveryFeeInr = 0,
        totalInr = 1899,
        couponCode = null,
        status = OrderStatus.CANCELLED,
        dateLabelHi = "2 दिन पहले",
        dateLabelEn = "2 days ago",
        isToday = false,
      ),
    )

  private fun initialCoupons(): List<Coupon> =
    listOf(
      Coupon(
        id = "C1",
        code = "FIRST10",
        discountType = DiscountType.PERCENTAGE,
        discountValue = 10,
        minOrderValueInr = 999,
        expiryDate = "2027-03-31",
        isActive = true,
        usageCount = 48,
      ),
      Coupon(
        id = "C2",
        code = "FESTIVE250",
        discountType = DiscountType.FIXED,
        discountValue = 250,
        minOrderValueInr = 2000,
        expiryDate = "2027-01-15",
        isActive = true,
        usageCount = 29,
      ),
      Coupon(
        id = "C3",
        code = "LINEN15",
        discountType = DiscountType.PERCENTAGE,
        discountValue = 15,
        minOrderValueInr = 2499,
        expiryDate = "2027-02-28",
        isActive = true,
        usageCount = 17,
      ),
      Coupon(
        id = "C4",
        code = "MONSOON200",
        discountType = DiscountType.FIXED,
        discountValue = 200,
        minOrderValueInr = 1500,
        expiryDate = "2026-10-31",
        isActive = false,
        usageCount = 63,
      ),
    )

  private fun initialCustomers(): List<Customer> =
    listOf(
      Customer(
        id = "CU1",
        name = "आरव शर्मा (Aarav Sharma)",
        phone = "+91 98201 44521",
        email = "aarav.sharma@vastramail.in",
        city = "जयपुर / Jaipur",
        totalOrders = 6,
        totalSpentInr = 14820,
        isNewThisWeek = true,
      ),
      Customer(
        id = "CU2",
        name = "कबीर मेहता (Kabir Mehta)",
        phone = "+91 98211 90834",
        email = "kabir.mehta@vastramail.in",
        city = "मुंबई / Mumbai",
        totalOrders = 9,
        totalSpentInr = 22450,
        isNewThisWeek = false,
      ),
      Customer(
        id = "CU3",
        name = "विवान पटेल (Vivaan Patel)",
        phone = "+91 98790 12388",
        email = "vivaan.patel@vastramail.in",
        city = "अहमदाबाद / Ahmedabad",
        totalOrders = 3,
        totalSpentInr = 7190,
        isNewThisWeek = true,
      ),
      Customer(
        id = "CU4",
        name = "रोहन वर्मा (Rohan Verma)",
        phone = "+91 99104 77612",
        email = "rohan.verma@vastramail.in",
        city = "नई दिल्ली / New Delhi",
        totalOrders = 5,
        totalSpentInr = 12340,
        isNewThisWeek = false,
      ),
      Customer(
        id = "CU5",
        name = "अर्जुन नायर (Arjun Nair)",
        phone = "+91 97450 65120",
        email = "arjun.nair@vastramail.in",
        city = "बेंगलुरु / Bengaluru",
        totalOrders = 2,
        totalSpentInr = 3980,
        isNewThisWeek = true,
      ),
      Customer(
        id = "CU6",
        name = "सिद्धार्थ रॉय (Siddharth Roy)",
        phone = "+91 98300 51924",
        email = "siddharth.roy@vastramail.in",
        city = "कोलकाता / Kolkata",
        totalOrders = 4,
        totalSpentInr = 9640,
        isNewThisWeek = true,
      ),
    )
}
