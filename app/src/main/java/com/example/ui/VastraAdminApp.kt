package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.LocalMall
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.LocalMall
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.i18n.getStrings
import com.example.model.AdminDestination
import com.example.model.AppMode
import com.example.ui.components.VastraTopBar
import com.example.ui.screens.CouponsScreen
import com.example.ui.screens.CustomersScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.OrderDetailsDialog
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.ProductsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StorefrontScreen
import kotlinx.coroutines.launch

@Composable
fun VastraAdminApp(
  viewModel: VastraViewModel = viewModel(),
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val strings = remember(state.language) { getStrings(state.language) }
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  var selectedOrderIdForDetails by remember { mutableStateOf<String?>(null) }

  if (state.appMode == AppMode.STOREFRONT) {
    BackHandler { viewModel.setAppMode(AppMode.ADMIN) }
  } else if (state.destination != AdminDestination.DASHBOARD && selectedOrderIdForDetails == null) {
    BackHandler { viewModel.selectDestination(AdminDestination.DASHBOARD) }
  }

  val navItems =
    remember(strings) {
      listOf(
        NavItem(
          dest = AdminDestination.DASHBOARD,
          label = strings.navDashboard,
          selectedIcon = Icons.Filled.Dashboard,
          unselectedIcon = Icons.Outlined.Dashboard,
        ),
        NavItem(
          dest = AdminDestination.PRODUCTS,
          label = strings.navProducts,
          selectedIcon = Icons.Filled.Checkroom,
          unselectedIcon = Icons.Outlined.Checkroom,
        ),
        NavItem(
          dest = AdminDestination.ORDERS,
          label = strings.navOrders,
          selectedIcon = Icons.Filled.LocalMall,
          unselectedIcon = Icons.Outlined.LocalMall,
        ),
        NavItem(
          dest = AdminDestination.COUPONS,
          label = strings.navCoupons,
          selectedIcon = Icons.Filled.ConfirmationNumber,
          unselectedIcon = Icons.Outlined.ConfirmationNumber,
        ),
        NavItem(
          dest = AdminDestination.CUSTOMERS,
          label = strings.navCustomers,
          selectedIcon = Icons.Filled.People,
          unselectedIcon = Icons.Outlined.People,
        ),
        NavItem(
          dest = AdminDestination.SETTINGS,
          label = strings.navSettings,
          selectedIcon = Icons.Filled.Settings,
          unselectedIcon = Icons.Outlined.Settings,
        ),
      )
    }

  BoxWithConstraints(
    modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
  ) {
    val useRail = maxWidth >= 600.dp && state.appMode == AppMode.ADMIN

    Scaffold(
      containerColor = MaterialTheme.colorScheme.background,
      snackbarHost = { SnackbarHost(snackbarHostState) },
      topBar = {
        VastraTopBar(
          storeName = state.settings.localizedStoreName(state.language),
          badgeText =
            if (state.appMode == AppMode.STOREFRONT) strings.storeBadge else strings.adminBadge,
          language = state.language,
          appMode = state.appMode,
          modeStoreLabel = strings.modeStoreLabel,
          modeAdminLabel = strings.modeAdminLabel,
          onToggleLanguage = viewModel::toggleLanguage,
          onToggleMode = {
            viewModel.setAppMode(
              if (state.appMode == AppMode.ADMIN) AppMode.STOREFRONT else AppMode.ADMIN
            )
          },
          modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars),
        )
      },
      bottomBar = {
        if (state.appMode == AppMode.ADMIN && !useRail) {
          NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            windowInsets = WindowInsets.navigationBars,
          ) {
            navItems.forEach { item ->
              val selected = state.destination == item.dest
              NavigationBarItem(
                selected = selected,
                onClick = { viewModel.selectDestination(item.dest) },
                icon = {
                  Icon(
                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                    contentDescription = item.label,
                  )
                },
                label = {
                  Text(
                    text = item.label,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.labelSmall,
                  )
                },
                colors =
                  NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                  ),
                modifier = Modifier.testTag("nav_${item.dest.name.lowercase()}"),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        if (useRail) {
          NavigationRail(
            containerColor = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxHeight(),
          ) {
            navItems.forEach { item ->
              val selected = state.destination == item.dest
              NavigationRailItem(
                selected = selected,
                onClick = { viewModel.selectDestination(item.dest) },
                icon = {
                  Icon(
                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                    contentDescription = item.label,
                  )
                },
                label = {
                  Text(
                    text = item.label,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                },
                colors =
                  NavigationRailItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                  ),
                modifier = Modifier.testTag("nav_${item.dest.name.lowercase()}"),
              )
            }
          }
        }

        Box(
          modifier = Modifier.fillMaxSize(),
          contentAlignment = Alignment.TopCenter,
        ) {
          Column(
            modifier =
              Modifier.widthIn(max = 980.dp)
                .fillMaxSize()
                .then(
                  if (state.appMode == AppMode.STOREFRONT) {
                    Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                  } else {
                    Modifier
                  }
                )
          ) {
            if (state.appMode == AppMode.STOREFRONT) {
              StorefrontScreen(
                state = state,
                strings = strings,
                onSearchChange = viewModel::setStoreSearch,
                onCategoryChange = viewModel::setStoreCategoryFilter,
                onAddToCart = viewModel::addToCart,
                onUpdateCartQuantity = viewModel::updateCartQuantity,
                onApplyCoupon = viewModel::applyCouponCode,
                onClearCoupon = viewModel::clearAppliedCoupon,
                calculateDiscount = viewModel::calculateDiscount,
                onPlaceOrder = viewModel::placeCustomerOrder,
                onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
              )
            } else {
              when (state.destination) {
                AdminDestination.DASHBOARD ->
                  DashboardScreen(
                    state = state,
                    strings = strings,
                    onNavigateOrders = { viewModel.selectDestination(AdminDestination.ORDERS) },
                    onNavigateCustomers = {
                      viewModel.selectDestination(AdminDestination.CUSTOMERS)
                    },
                    onOpenLowStockProducts = viewModel::openLowStockProducts,
                    onSelectOrder = { selectedOrderIdForDetails = it.id },
                  )
                AdminDestination.PRODUCTS ->
                  ProductsScreen(
                    state = state,
                    strings = strings,
                    onSearchChange = viewModel::setProductSearch,
                    onCategoryFilterChange = viewModel::setCategoryFilter,
                    onLowStockFilterChange = viewModel::toggleLowStockOnly,
                    onSaveProduct = { product, isNew ->
                      viewModel.saveProduct(product, isNew)
                      scope.launch { snackbarHostState.showSnackbar(strings.productSavedMsg) }
                    },
                    onDeleteProduct = { id ->
                      viewModel.deleteProduct(id)
                      scope.launch { snackbarHostState.showSnackbar(strings.productDeletedMsg) }
                    },
                  )
                AdminDestination.ORDERS ->
                  OrdersScreen(
                    state = state,
                    strings = strings,
                    onSearchChange = viewModel::setOrderSearch,
                    onStatusFilterChange = viewModel::setOrderStatusFilter,
                    onUpdateStatus = { id, status ->
                      viewModel.updateOrderStatus(id, status)
                      scope.launch { snackbarHostState.showSnackbar(strings.orderStatusUpdatedMsg) }
                    },
                    onOpenOrderDetails = { selectedOrderIdForDetails = it.id },
                  )
                AdminDestination.COUPONS ->
                  CouponsScreen(
                    state = state,
                    strings = strings,
                    onSearchChange = viewModel::setCouponSearch,
                    onSaveCoupon = { coupon, isNew ->
                      viewModel.saveCoupon(coupon, isNew)
                      scope.launch { snackbarHostState.showSnackbar(strings.couponSavedMsg) }
                    },
                    onToggleActive = viewModel::toggleCouponActive,
                    onDeleteCoupon = { id ->
                      viewModel.deleteCoupon(id)
                      scope.launch { snackbarHostState.showSnackbar(strings.couponDeletedMsg) }
                    },
                  )
                AdminDestination.CUSTOMERS ->
                  CustomersScreen(
                    state = state,
                    strings = strings,
                    onSearchChange = viewModel::setCustomerSearch,
                    onSortChange = viewModel::setCustomerSort,
                  )
                AdminDestination.SETTINGS ->
                  SettingsScreen(
                    state = state,
                    strings = strings,
                    onSaveSettings = { settings ->
                      viewModel.updateSettings(settings)
                      scope.launch { snackbarHostState.showSnackbar(strings.settingsSavedMsg) }
                    },
                  )
              }
            }
          }
        }
      }
    }
  }

  val activeOrder =
    selectedOrderIdForDetails?.let { id -> state.orders.find { it.id == id } }
  if (activeOrder != null) {
    OrderDetailsDialog(
      order = activeOrder,
      strings = strings,
      language = state.language,
      onStatusChange = { newStatus ->
        viewModel.updateOrderStatus(activeOrder.id, newStatus)
        scope.launch { snackbarHostState.showSnackbar(strings.orderStatusUpdatedMsg) }
      },
      onDismiss = { selectedOrderIdForDetails = null },
    )
  }
}

private data class NavItem(
  val dest: AdminDestination,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
)
