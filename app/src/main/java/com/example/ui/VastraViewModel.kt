package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.SampleVastraDataLayer
import com.example.data.VastraDataSource
import com.example.model.AdminDestination
import com.example.model.AppLanguage
import com.example.model.AppMode
import com.example.model.CartItem
import com.example.model.Coupon
import com.example.model.Customer
import com.example.model.DashboardSummary
import com.example.model.Order
import com.example.model.OrderStatus
import com.example.model.PlaceOrderResult
import com.example.model.Product
import com.example.model.ShirtCategory
import com.example.model.ShirtSize
import com.example.model.StoreSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

enum class CustomerSortOption {
  SPENT_DESC,
  ORDERS_DESC,
  NAME_ASC,
}

data class VastraUiState(
  val language: AppLanguage = AppLanguage.HINDI,
  val appMode: AppMode = AppMode.ADMIN,
  val destination: AdminDestination = AdminDestination.DASHBOARD,
  val products: List<Product> = emptyList(),
  val orders: List<Order> = emptyList(),
  val coupons: List<Coupon> = emptyList(),
  val customers: List<Customer> = emptyList(),
  val settings: StoreSettings =
    StoreSettings(
      storeNameHi = "वस्त्र",
      storeNameEn = "Vastra",
      deliveryChargeInr = 79,
      freeDeliveryThresholdInr = 999,
    ),
  val dashboardSummary: DashboardSummary = DashboardSummary(0, 0, 0, 0, emptyList()),
  val productSearch: String = "",
  val selectedCategoryFilter: ShirtCategory? = null,
  val lowStockOnlyFilter: Boolean = false,
  val orderSearch: String = "",
  val selectedOrderStatusFilter: OrderStatus? = null,
  val couponSearch: String = "",
  val customerSearch: String = "",
  val customerSort: CustomerSortOption = CustomerSortOption.SPENT_DESC,
  // Storefront / Order App state
  val storeSearch: String = "",
  val storeCategoryFilter: ShirtCategory? = null,
  val cartItems: List<CartItem> = emptyList(),
  val appliedCouponCode: String? = null,
) {
  val cartCount: Int
    get() = cartItems.sumOf { it.quantity }
}

class VastraViewModel(
  private val dataLayer: VastraDataSource = SampleVastraDataLayer(),
) : ViewModel() {

  private val _language = MutableStateFlow(AppLanguage.HINDI)
  private val _appMode = MutableStateFlow(AppMode.ADMIN)
  private val _destination = MutableStateFlow(AdminDestination.DASHBOARD)
  private val _productSearch = MutableStateFlow("")
  private val _selectedCategoryFilter = MutableStateFlow<ShirtCategory?>(null)
  private val _lowStockOnlyFilter = MutableStateFlow(false)
  private val _orderSearch = MutableStateFlow("")
  private val _selectedOrderStatusFilter = MutableStateFlow<OrderStatus?>(null)
  private val _couponSearch = MutableStateFlow("")
  private val _customerSearch = MutableStateFlow("")
  private val _customerSort = MutableStateFlow(CustomerSortOption.SPENT_DESC)
  private val _storeSearch = MutableStateFlow("")
  private val _storeCategoryFilter = MutableStateFlow<ShirtCategory?>(null)
  private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
  private val _appliedCouponCode = MutableStateFlow<String?>(null)

  private val navAndFilters =
    combine(
      _language,
      _appMode,
      _destination,
      _productSearch,
      _selectedCategoryFilter,
    ) { lang, mode, dest, pSearch, catFilter ->
      FilterSlice1(lang, mode, dest, pSearch, catFilter)
    }

  private val otherFilters =
    combine(
      _lowStockOnlyFilter,
      _orderSearch,
      _selectedOrderStatusFilter,
      _couponSearch,
      _customerSearch,
    ) { lowStock, oSearch, oStatus, cpSearch, cuSearch ->
      FilterSlice2(lowStock, oSearch, oStatus, cpSearch, cuSearch)
    }

  private val storeSlice =
    combine(
      _customerSort,
      _storeSearch,
      _storeCategoryFilter,
      _cartItems,
      _appliedCouponCode,
    ) { cuSort, sSearch, sCat, cart, coupon ->
      StoreSlice(cuSort, sSearch, sCat, cart, coupon)
    }

  private val domainData =
    combine(
      dataLayer.productsFlow,
      dataLayer.ordersFlow,
      dataLayer.couponsFlow,
      dataLayer.customersFlow,
      dataLayer.settingsFlow,
    ) { products, orders, coupons, customers, settings ->
      DomainSlice(products, orders, coupons, customers, settings)
    }

  val uiState: StateFlow<VastraUiState> =
    combine(navAndFilters, otherFilters, storeSlice, domainData, dataLayer.dashboardSummaryFlow) {
        f1,
        f2,
        st,
        domain,
        summary ->
        VastraUiState(
          language = f1.lang,
          appMode = f1.mode,
          destination = f1.dest,
          products = domain.products,
          orders = domain.orders,
          coupons = domain.coupons,
          customers = domain.customers,
          settings = domain.settings,
          dashboardSummary = summary,
          productSearch = f1.productSearch,
          selectedCategoryFilter = f1.categoryFilter,
          lowStockOnlyFilter = f2.lowStockOnly,
          orderSearch = f2.orderSearch,
          selectedOrderStatusFilter = f2.orderStatusFilter,
          couponSearch = f2.couponSearch,
          customerSearch = f2.customerSearch,
          customerSort = st.customerSort,
          storeSearch = st.storeSearch,
          storeCategoryFilter = st.storeCategoryFilter,
          cartItems = st.cartItems,
          appliedCouponCode = st.appliedCouponCode,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = VastraUiState(),
      )

  fun toggleLanguage() {
    _language.value =
      if (_language.value == AppLanguage.HINDI) AppLanguage.ENGLISH else AppLanguage.HINDI
  }

  fun setAppMode(mode: AppMode) {
    _appMode.value = mode
  }

  fun selectDestination(destination: AdminDestination) {
    _appMode.value = AppMode.ADMIN
    _destination.value = destination
  }

  fun openLowStockProducts() {
    _appMode.value = AppMode.ADMIN
    _selectedCategoryFilter.value = null
    _lowStockOnlyFilter.value = true
    _destination.value = AdminDestination.PRODUCTS
  }

  fun setProductSearch(query: String) {
    _productSearch.value = query
  }

  fun setCategoryFilter(category: ShirtCategory?) {
    _selectedCategoryFilter.value = category
    if (category != null) _lowStockOnlyFilter.value = false
  }

  fun toggleLowStockOnly(enabled: Boolean) {
    _lowStockOnlyFilter.value = enabled
  }

  fun saveProduct(product: Product, isNew: Boolean) {
    val withDefaultRes =
      if (product.defaultImageRes == null) {
        product.copy(defaultImageRes = defaultDrawableForCategory(product.category))
      } else {
        product
      }
    if (isNew) dataLayer.addProduct(withDefaultRes) else dataLayer.updateProduct(withDefaultRes)
  }

  fun deleteProduct(productId: String) {
    dataLayer.deleteProduct(productId)
  }

  fun setOrderSearch(query: String) {
    _orderSearch.value = query
  }

  fun setOrderStatusFilter(status: OrderStatus?) {
    _selectedOrderStatusFilter.value = status
  }

  fun updateOrderStatus(orderId: String, status: OrderStatus) {
    dataLayer.updateOrderStatus(orderId, status)
  }

  fun setCouponSearch(query: String) {
    _couponSearch.value = query
  }

  fun saveCoupon(coupon: Coupon, isNew: Boolean) {
    if (isNew) dataLayer.addCoupon(coupon) else dataLayer.updateCoupon(coupon)
  }

  fun toggleCouponActive(couponId: String) {
    dataLayer.toggleCouponActive(couponId)
  }

  fun deleteCoupon(couponId: String) {
    dataLayer.deleteCoupon(couponId)
  }

  fun setCustomerSearch(query: String) {
    _customerSearch.value = query
  }

  fun setCustomerSort(sort: CustomerSortOption) {
    _customerSort.value = sort
  }

  fun updateSettings(settings: StoreSettings) {
    dataLayer.updateSettings(settings)
  }

  // Storefront / Order App actions
  fun setStoreSearch(query: String) {
    _storeSearch.value = query
  }

  fun setStoreCategoryFilter(category: ShirtCategory?) {
    _storeCategoryFilter.value = category
  }

  fun addToCart(product: Product, size: ShirtSize, quantity: Int = 1): Boolean {
    val available = product.stockFor(size)
    if (available <= 0) return false
    val current = _cartItems.value
    val existing = current.find { it.productId == product.id && it.size == size }
    val newQty = ((existing?.quantity ?: 0) + quantity).coerceAtMost(available)
    _cartItems.value =
      if (existing != null) {
        current.map {
          if (it.productId == product.id && it.size == size) it.copy(quantity = newQty) else it
        }
      } else {
        current + CartItem(product.id, size, newQty)
      }
    return true
  }

  fun updateCartQuantity(productId: String, size: ShirtSize, delta: Int) {
    val product = uiState.value.products.find { it.id == productId }
    val maxStock = product?.stockFor(size) ?: 10
    _cartItems.value =
      _cartItems.value.mapNotNull { item ->
        if (item.productId == productId && item.size == size) {
          val next = item.quantity + delta
          if (next <= 0) null else item.copy(quantity = next.coerceAtMost(maxStock.coerceAtLeast(1)))
        } else {
          item
        }
      }
  }

  fun applyCouponCode(code: String, subtotalInr: Int): Boolean {
    val discount = dataLayer.calculateCouponDiscount(code, subtotalInr)
    return if (discount > 0) {
      _appliedCouponCode.value = code.trim().uppercase()
      true
    } else {
      false
    }
  }

  fun clearAppliedCoupon() {
    _appliedCouponCode.value = null
  }

  fun calculateDiscount(code: String?, subtotalInr: Int): Int =
    dataLayer.calculateCouponDiscount(code, subtotalInr)

  fun placeCustomerOrder(
    customerName: String,
    customerPhone: String,
    customerEmail: String,
    customerCity: String,
    shippingAddress: String,
  ): PlaceOrderResult {
    val result =
      dataLayer.placeOrder(
        cartItems = _cartItems.value,
        customerName = customerName,
        customerPhone = customerPhone,
        customerEmail = customerEmail,
        customerCity = customerCity,
        shippingAddress = shippingAddress,
        couponCode = _appliedCouponCode.value,
      )
    if (result is PlaceOrderResult.Success) {
      _cartItems.value = emptyList()
      _appliedCouponCode.value = null
    }
    return result
  }

  private fun defaultDrawableForCategory(category: ShirtCategory): Int =
    when (category) {
      ShirtCategory.PURE_LINEN -> R.drawable.img_shirt_linen
      ShirtCategory.OXFORD_COTTON -> R.drawable.img_shirt_oxford
      ShirtCategory.FESTIVE -> R.drawable.img_shirt_festive
      ShirtCategory.OFFICE -> R.drawable.img_shirt_office
    }

  private data class FilterSlice1(
    val lang: AppLanguage,
    val mode: AppMode,
    val dest: AdminDestination,
    val productSearch: String,
    val categoryFilter: ShirtCategory?,
  )

  private data class FilterSlice2(
    val lowStockOnly: Boolean,
    val orderSearch: String,
    val orderStatusFilter: OrderStatus?,
    val couponSearch: String,
    val customerSearch: String,
  )

  private data class StoreSlice(
    val customerSort: CustomerSortOption,
    val storeSearch: String,
    val storeCategoryFilter: ShirtCategory?,
    val cartItems: List<CartItem>,
    val appliedCouponCode: String?,
  )

  private data class DomainSlice(
    val products: List<Product>,
    val orders: List<Order>,
    val coupons: List<Coupon>,
    val customers: List<Customer>,
    val settings: StoreSettings,
  )
}
