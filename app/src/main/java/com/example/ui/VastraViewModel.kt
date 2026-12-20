package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.SampleVastraDataLayer
import com.example.data.VastraDataSource
import com.example.model.AdminDestination
import com.example.model.AppLanguage
import com.example.model.Coupon
import com.example.model.Customer
import com.example.model.DashboardSummary
import com.example.model.Order
import com.example.model.OrderStatus
import com.example.model.Product
import com.example.model.ShirtCategory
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
)

class VastraViewModel(
  private val dataLayer: VastraDataSource = SampleVastraDataLayer(),
) : ViewModel() {

  private val _language = MutableStateFlow(AppLanguage.HINDI)
  private val _destination = MutableStateFlow(AdminDestination.DASHBOARD)
  private val _productSearch = MutableStateFlow("")
  private val _selectedCategoryFilter = MutableStateFlow<ShirtCategory?>(null)
  private val _lowStockOnlyFilter = MutableStateFlow(false)
  private val _orderSearch = MutableStateFlow("")
  private val _selectedOrderStatusFilter = MutableStateFlow<OrderStatus?>(null)
  private val _couponSearch = MutableStateFlow("")
  private val _customerSearch = MutableStateFlow("")
  private val _customerSort = MutableStateFlow(CustomerSortOption.SPENT_DESC)

  private val navAndFilters =
    combine(
      _language,
      _destination,
      _productSearch,
      _selectedCategoryFilter,
      _lowStockOnlyFilter,
    ) { lang, dest, pSearch, catFilter, lowStock ->
      FilterSlice1(lang, dest, pSearch, catFilter, lowStock)
    }

  private val otherFilters =
    combine(
      _orderSearch,
      _selectedOrderStatusFilter,
      _couponSearch,
      _customerSearch,
      _customerSort,
    ) { oSearch, oStatus, cpSearch, cuSearch, cuSort ->
      FilterSlice2(oSearch, oStatus, cpSearch, cuSearch, cuSort)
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
    combine(navAndFilters, otherFilters, domainData, dataLayer.dashboardSummaryFlow) {
        f1,
        f2,
        domain,
        summary ->
        VastraUiState(
          language = f1.lang,
          destination = f1.dest,
          products = domain.products,
          orders = domain.orders,
          coupons = domain.coupons,
          customers = domain.customers,
          settings = domain.settings,
          dashboardSummary = summary,
          productSearch = f1.productSearch,
          selectedCategoryFilter = f1.categoryFilter,
          lowStockOnlyFilter = f1.lowStockOnly,
          orderSearch = f2.orderSearch,
          selectedOrderStatusFilter = f2.orderStatusFilter,
          couponSearch = f2.couponSearch,
          customerSearch = f2.customerSearch,
          customerSort = f2.customerSort,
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

  fun selectDestination(destination: AdminDestination) {
    _destination.value = destination
  }

  fun openLowStockProducts() {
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

  private fun defaultDrawableForCategory(category: ShirtCategory): Int =
    when (category) {
      ShirtCategory.PURE_LINEN -> R.drawable.img_shirt_linen
      ShirtCategory.OXFORD_COTTON -> R.drawable.img_shirt_oxford
      ShirtCategory.FESTIVE -> R.drawable.img_shirt_festive
      ShirtCategory.OFFICE -> R.drawable.img_shirt_office
    }

  private data class FilterSlice1(
    val lang: AppLanguage,
    val dest: AdminDestination,
    val productSearch: String,
    val categoryFilter: ShirtCategory?,
    val lowStockOnly: Boolean,
  )

  private data class FilterSlice2(
    val orderSearch: String,
    val orderStatusFilter: OrderStatus?,
    val couponSearch: String,
    val customerSearch: String,
    val customerSort: CustomerSortOption,
  )

  private data class DomainSlice(
    val products: List<Product>,
    val orders: List<Order>,
    val coupons: List<Coupon>,
    val customers: List<Customer>,
    val settings: StoreSettings,
  )
}
