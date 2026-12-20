package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.LocalMall
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.i18n.VastraStrings
import com.example.model.AppLanguage
import com.example.model.DiscountType
import com.example.model.Order
import com.example.model.PlaceOrderResult
import com.example.model.Product
import com.example.model.ShirtCategory
import com.example.model.ShirtSize
import com.example.ui.VastraUiState
import com.example.ui.components.OrderStatusBadge
import com.example.ui.components.ProductThumbnail
import com.example.ui.components.SectionFilterChip
import com.example.ui.components.VastraSearchBar
import com.example.ui.components.formatInr
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonDanger
import com.example.ui.theme.ForestContainer
import com.example.ui.theme.ForestSuccess

@Composable
fun StorefrontScreen(
  state: VastraUiState,
  strings: VastraStrings,
  onSearchChange: (String) -> Unit,
  onCategoryChange: (ShirtCategory?) -> Unit,
  onAddToCart: (Product, ShirtSize, Int) -> Boolean,
  onUpdateCartQuantity: (String, ShirtSize, Int) -> Unit,
  onApplyCoupon: (String, Int) -> Boolean,
  onClearCoupon: () -> Unit,
  calculateDiscount: (String?, Int) -> Int,
  onPlaceOrder: (String, String, String, String, String) -> PlaceOrderResult,
  onShowMessage: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var detailProduct by remember { mutableStateOf<Product?>(null) }
  var showBagDialog by remember { mutableStateOf(false) }
  var showMyOrdersDialog by remember { mutableStateOf(false) }
  var confirmedOrder by remember { mutableStateOf<Order?>(null) }

  val filteredProducts =
    remember(state.products, state.storeSearch, state.storeCategoryFilter) {
      val q = state.storeSearch.trim().lowercase()
      state.products.filter { p ->
        val matchesQ =
          q.isEmpty() ||
            p.nameHi.lowercase().contains(q) ||
            p.nameEn.lowercase().contains(q) ||
            p.descriptionHi.lowercase().contains(q) ||
            p.descriptionEn.lowercase().contains(q)
        val matchesCat = state.storeCategoryFilter == null || p.category == state.storeCategoryFilter
        matchesQ && matchesCat
      }
    }

  Box(modifier = modifier.fillMaxSize().testTag("storefront_screen")) {
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        StoreHeroBanner(
          storeName = state.settings.localizedStoreName(state.language),
          freeThreshold = state.settings.freeDeliveryThresholdInr,
          strings = strings,
        )
      }

      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          VastraSearchBar(
            query = state.storeSearch,
            onQueryChange = onSearchChange,
            placeholder = strings.searchHintProducts,
            testTag = "store_search_input",
            modifier = Modifier.weight(1f),
          )
          OutlinedButton(
            onClick = { showMyOrdersDialog = true },
            shape = RoundedCornerShape(14.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
            modifier = Modifier.testTag("store_my_orders_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.ReceiptLong,
              contentDescription = strings.trackOrdersButton,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(strings.trackOrdersButton)
          }
        }
      }

      item {
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          SectionFilterChip(
            label = strings.all,
            selected = state.storeCategoryFilter == null,
            onClick = { onCategoryChange(null) },
          )
          ShirtCategory.entries.forEach { cat ->
            SectionFilterChip(
              label = strings.categoryLabel(cat, state.language),
              selected = state.storeCategoryFilter == cat,
              onClick = { onCategoryChange(if (state.storeCategoryFilter == cat) null else cat) },
            )
          }
        }
      }

      item {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
          val columns = if (maxWidth >= 680.dp) 2 else 1
          if (columns == 2) {
            val rows = filteredProducts.chunked(2)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
              rows.forEach { pair ->
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  pair.forEach { product ->
                    StoreShirtCard(
                      product = product,
                      strings = strings,
                      language = state.language,
                      onOpenDetails = { detailProduct = product },
                      onQuickAdd = { size ->
                        val ok = onAddToCart(product, size, 1)
                        onShowMessage(if (ok) strings.addedToBagMsg else strings.outOfStockLabel)
                      },
                      modifier = Modifier.weight(1f),
                    )
                  }
                  if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
              }
            }
          } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
              filteredProducts.forEach { product ->
                StoreShirtCard(
                  product = product,
                  strings = strings,
                  language = state.language,
                  onOpenDetails = { detailProduct = product },
                  onQuickAdd = { size ->
                    val ok = onAddToCart(product, size, 1)
                    onShowMessage(if (ok) strings.addedToBagMsg else strings.outOfStockLabel)
                  },
                )
              }
            }
          }
        }
      }
    }

    // Floating Bag Bar / Button
    Surface(
      onClick = { showBagDialog = true },
      shape = RoundedCornerShape(999.dp),
      color = MaterialTheme.colorScheme.primary,
      shadowElevation = 6.dp,
      modifier =
        Modifier.align(Alignment.BottomEnd)
          .padding(16.dp)
          .testTag("store_bag_button"),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Outlined.ShoppingBag,
          contentDescription = strings.bagTitle,
          tint = MaterialTheme.colorScheme.onPrimary,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "${strings.bagTitle.substringBefore(" &").substringBefore(" और")} (${state.cartCount})",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onPrimary,
        )
      }
    }
  }

  val activeProduct = detailProduct
  if (activeProduct != null) {
    BackHandler { detailProduct = null }
    ShirtDetailDialog(
      product = activeProduct,
      strings = strings,
      language = state.language,
      onDismiss = { detailProduct = null },
      onAdd = { size, qty ->
        val ok = onAddToCart(activeProduct, size, qty)
        onShowMessage(if (ok) strings.addedToBagMsg else strings.outOfStockLabel)
        if (ok) detailProduct = null
      },
    )
  }

  if (showBagDialog) {
    BackHandler { showBagDialog = false }
    BagCheckoutDialog(
      state = state,
      strings = strings,
      onUpdateQty = onUpdateCartQuantity,
      onApplyCoupon = onApplyCoupon,
      onClearCoupon = onClearCoupon,
      calculateDiscount = calculateDiscount,
      onPlaceOrder = { name, phone, email, city, address ->
        val res = onPlaceOrder(name, phone, email, city, address)
        when (res) {
          is PlaceOrderResult.Success -> {
            showBagDialog = false
            confirmedOrder = res.order
          }
          is PlaceOrderResult.Error -> {
            onShowMessage(
              if (state.language == AppLanguage.HINDI) res.reasonHi else res.reasonEn
            )
          }
        }
      },
      onDismiss = { showBagDialog = false },
    )
  }

  if (showMyOrdersDialog) {
    BackHandler { showMyOrdersDialog = false }
    MyOrdersDialog(
      orders = state.orders,
      strings = strings,
      language = state.language,
      onDismiss = { showMyOrdersDialog = false },
    )
  }

  val placed = confirmedOrder
  if (placed != null) {
    BackHandler { confirmedOrder = null }
    AlertDialog(
      onDismissRequest = { confirmedOrder = null },
      icon = {
        Icon(
          imageVector = Icons.Outlined.CheckCircle,
          contentDescription = null,
          tint = ForestSuccess,
          modifier = Modifier.size(40.dp),
        )
      },
      title = { Text(strings.orderPlacedTitle, style = MaterialTheme.typography.headlineSmall) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = "${placed.orderNumber} · ${formatInr(placed.totalInr)}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = "${placed.customerName} (${placed.customerPhone})",
            style = MaterialTheme.typography.bodyMedium,
          )
          OrderStatusBadge(status = placed.status, strings = strings, language = state.language)
        }
      },
      confirmButton = {
        Button(
          onClick = {
            confirmedOrder = null
            showMyOrdersDialog = true
          }
        ) {
          Text(strings.trackOrdersButton)
        }
      },
      dismissButton = {
        TextButton(onClick = { confirmedOrder = null }) { Text(strings.close) }
      },
    )
  }
}

@Composable
private fun StoreHeroBanner(
  storeName: String,
  freeThreshold: Int,
  strings: VastraStrings,
) {
  Box(
    modifier =
      Modifier.fillMaxWidth()
        .height(176.dp)
        .clip(RoundedCornerShape(22.dp))
  ) {
    Image(
      painter = painterResource(id = R.drawable.img_shirt_festive),
      contentDescription = storeName,
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(
            Brush.horizontalGradient(
              colors =
                listOf(
                  Color(0xE8231B17),
                  Color(0xBA4E2716),
                  Color(0x45A0522D),
                )
            )
          )
    )
    Column(
      modifier = Modifier.fillMaxSize().padding(18.dp),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Surface(
        color = Color(0xFFF5E3D7),
        shape = RoundedCornerShape(999.dp),
      ) {
        Text(
          text = strings.storeHeroTag,
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Bold,
          color = Color(0xFF7B3B1D),
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
      }

      Column {
        Text(
          text = strings.storeHeroTitle,
          style = MaterialTheme.typography.headlineSmall,
          color = Color(0xFFFFFDF9),
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = strings.storeHeroSubtitle,
          style = MaterialTheme.typography.bodySmall,
          color = Color(0xFFF1E9DE),
          maxLines = 2,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Outlined.LocalShipping,
            contentDescription = null,
            tint = Color(0xFFE8C58E),
            modifier = Modifier.size(15.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "${strings.deliveryBannerPrefix} ${formatInr(freeThreshold)}",
            style = MaterialTheme.typography.labelMedium,
            color = Color(0xFFE8C58E),
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StoreShirtCard(
  product: Product,
  strings: VastraStrings,
  language: AppLanguage,
  onOpenDetails: () -> Unit,
  onQuickAdd: (ShirtSize) -> Unit,
  modifier: Modifier = Modifier,
) {
  val firstInStockSize =
    ShirtSize.entries.firstOrNull { product.stockFor(it) > 0 } ?: ShirtSize.M
  var selectedSize by remember(product.id, product.stockBySize) {
    mutableStateOf(
      if (product.stockFor(firstInStockSize) > 0) firstInStockSize else ShirtSize.M
    )
  }
  val hasAnyStock = product.totalStock > 0

  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(18.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(18.dp))
        .clickable(onClick = onOpenDetails)
        .testTag("store_product_${product.id}"),
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
      ) {
        ProductThumbnail(
          product = product,
          contentDescription = product.localizedName(language),
          modifier = Modifier.size(92.dp),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Surface(
              color = MaterialTheme.colorScheme.primaryContainer,
              shape = RoundedCornerShape(8.dp),
            ) {
              Text(
                text = strings.categoryLabel(product.category, language),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              )
            }
            if (product.discountPercent > 0) {
              Surface(color = ForestContainer, shape = RoundedCornerShape(8.dp)) {
                Text(
                  text = "-${product.discountPercent}%",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = ForestSuccess,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
              }
            }
          }
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = product.localizedName(language),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = formatInr(product.effectivePriceInr),
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary,
            )
            if (product.discountPercent > 0) {
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = formatInr(product.priceInr),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textDecoration = TextDecoration.LineThrough,
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
          modifier = Modifier.weight(1f),
        ) {
          ShirtSize.entries.forEach { size ->
            val available = product.stockFor(size) > 0
            val isSelected = selectedSize == size && available
            Surface(
              onClick = { if (available) selectedSize = size },
              enabled = available,
              shape = RoundedCornerShape(8.dp),
              color =
                when {
                  isSelected -> MaterialTheme.colorScheme.primary
                  !available -> CrimsonContainer.copy(alpha = 0.5f)
                  else -> MaterialTheme.colorScheme.surfaceVariant
                },
            ) {
              Text(
                text = size.label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color =
                  when {
                    isSelected -> MaterialTheme.colorScheme.onPrimary
                    !available -> CrimsonDanger.copy(alpha = 0.6f)
                    else -> MaterialTheme.colorScheme.onSurface
                  },
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              )
            }
          }
        }

        Spacer(modifier = Modifier.width(8.dp))
        Button(
          onClick = { onQuickAdd(selectedSize) },
          enabled = hasAnyStock && product.stockFor(selectedSize) > 0,
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
          modifier = Modifier.testTag("add_to_bag_${product.id}"),
        ) {
          Text(if (hasAnyStock) strings.addToBagLabel else strings.outOfStockLabel)
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ShirtDetailDialog(
  product: Product,
  strings: VastraStrings,
  language: AppLanguage,
  onDismiss: () -> Unit,
  onAdd: (ShirtSize, Int) -> Unit,
) {
  val defaultSize = ShirtSize.entries.firstOrNull { product.stockFor(it) > 0 } ?: ShirtSize.M
  var selectedSize by remember(product.id) { mutableStateOf(defaultSize) }
  var quantity by remember(product.id) { mutableIntStateOf(1) }
  val maxStock = product.stockFor(selectedSize)

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = product.localizedName(language),
        style = MaterialTheme.typography.headlineSmall,
      )
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        ProductThumbnail(
          product = product,
          contentDescription = product.localizedName(language),
          modifier = Modifier.fillMaxWidth().height(170.dp),
        )
        Text(
          text = product.localizedDescription(language),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = formatInr(product.effectivePriceInr),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
          )
          if (product.discountPercent > 0) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = formatInr(product.priceInr),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textDecoration = TextDecoration.LineThrough,
            )
          }
        }
        Text(text = strings.selectSizeLabel, style = MaterialTheme.typography.labelLarge)
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          ShirtSize.entries.forEach { size ->
            val stock = product.stockFor(size)
            SectionFilterChip(
              label = "${size.label} ($stock)",
              selected = selectedSize == size,
              onClick = {
                if (stock > 0) {
                  selectedSize = size
                  quantity = quantity.coerceIn(1, stock)
                }
              },
            )
          }
        }
        if (maxStock > 0) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            IconButton(
              onClick = { if (quantity > 1) quantity-- },
            ) {
              Icon(Icons.Outlined.Remove, contentDescription = "Decrease quantity")
            }
            Text(
              text = quantity.toString(),
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
            IconButton(
              onClick = { if (quantity < maxStock) quantity++ },
            ) {
              Icon(Icons.Outlined.Add, contentDescription = "Increase quantity")
            }
          }
        }
      }
    },
    confirmButton = {
      Button(
        enabled = maxStock > 0,
        onClick = { onAdd(selectedSize, quantity) },
      ) {
        Text(if (maxStock > 0) strings.addToBagLabel else strings.outOfStockLabel)
      }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel) } },
  )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BagCheckoutDialog(
  state: VastraUiState,
  strings: VastraStrings,
  onUpdateQty: (String, ShirtSize, Int) -> Unit,
  onApplyCoupon: (String, Int) -> Boolean,
  onClearCoupon: () -> Unit,
  calculateDiscount: (String?, Int) -> Int,
  onPlaceOrder: (String, String, String, String, String) -> Unit,
  onDismiss: () -> Unit,
) {
  var couponInput by remember(state.appliedCouponCode) {
    mutableStateOf(state.appliedCouponCode ?: "")
  }
  var couponFeedback by remember { mutableStateOf<String?>(null) }
  var customerName by remember { mutableStateOf("") }
  var customerPhone by remember { mutableStateOf("") }
  var customerEmail by remember { mutableStateOf("") }
  var customerCity by remember { mutableStateOf("") }
  var shippingAddress by remember { mutableStateOf("") }

  val resolvedItems =
    remember(state.cartItems, state.products) {
      state.cartItems.mapNotNull { cartItem ->
        state.products.find { it.id == cartItem.productId }?.let { product ->
          cartItem to product
        }
      }
    }

  val subtotal = resolvedItems.sumOf { (cart, prod) -> prod.effectivePriceInr * cart.quantity }
  val discount = calculateDiscount(state.appliedCouponCode, subtotal)
  val afterDiscount = (subtotal - discount).coerceAtLeast(0)
  val deliveryFee =
    if (resolvedItems.isEmpty() || afterDiscount >= state.settings.freeDeliveryThresholdInr) 0
    else state.settings.deliveryChargeInr
  val grandTotal = afterDiscount + deliveryFee
  val activeCoupons = remember(state.coupons) { state.coupons.filter { it.isActive } }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(strings.bagTitle, style = MaterialTheme.typography.headlineSmall) },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        if (resolvedItems.isEmpty()) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Icon(
              imageVector = Icons.Outlined.LocalMall,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(36.dp),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = strings.emptyBagMsg,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        } else {
          resolvedItems.forEach { (cart, product) ->
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(12.dp))
                  .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                  .padding(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              ProductThumbnail(
                product = product,
                contentDescription = product.localizedName(state.language),
                modifier = Modifier.size(48.dp),
              )
              Spacer(modifier = Modifier.width(10.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = product.localizedName(state.language),
                  style = MaterialTheme.typography.titleSmall,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = "${cart.size.label} · ${formatInr(product.effectivePriceInr)}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              IconButton(onClick = { onUpdateQty(product.id, cart.size, -1) }) {
                Icon(Icons.Outlined.Remove, contentDescription = "Decrease", modifier = Modifier.size(18.dp))
              }
              Text(text = cart.quantity.toString(), fontWeight = FontWeight.Bold)
              IconButton(onClick = { onUpdateQty(product.id, cart.size, 1) }) {
                Icon(Icons.Outlined.Add, contentDescription = "Increase", modifier = Modifier.size(18.dp))
              }
            }
          }

          // Coupon section
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            OutlinedTextField(
              value = couponInput,
              onValueChange = { couponInput = it.uppercase() },
              placeholder = { Text(strings.applyCouponHint, maxLines = 1) },
              singleLine = true,
              modifier = Modifier.weight(1f).testTag("checkout_coupon_input"),
            )
            OutlinedButton(
              onClick = {
                val ok = onApplyCoupon(couponInput, subtotal)
                couponFeedback = if (ok) strings.couponAppliedMsg else strings.invalidCouponMsg
              },
              modifier = Modifier.testTag("checkout_apply_coupon_btn"),
            ) {
              Text(strings.applyButton)
            }
          }
          if (activeCoupons.isNotEmpty()) {
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              activeCoupons.forEach { cp ->
                val label =
                  if (cp.discountType == DiscountType.PERCENTAGE) "${cp.code} (${cp.discountValue}%)"
                  else "${cp.code} (${formatInr(cp.discountValue)})"
                SectionFilterChip(
                  label = label,
                  selected = state.appliedCouponCode == cp.code,
                  onClick = {
                    if (state.appliedCouponCode == cp.code) {
                      onClearCoupon()
                      couponInput = ""
                      couponFeedback = null
                    } else {
                      couponInput = cp.code
                      val ok = onApplyCoupon(cp.code, subtotal)
                      couponFeedback = if (ok) strings.couponAppliedMsg else strings.invalidCouponMsg
                    }
                  },
                )
              }
            }
          }
          if (couponFeedback != null) {
            Text(
              text = couponFeedback!!,
              style = MaterialTheme.typography.labelSmall,
              color = if (discount > 0) ForestSuccess else CrimsonDanger,
            )
          }

          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          CheckoutSummaryRow(strings.subtotalLabel, formatInr(subtotal))
          if (discount > 0) {
            CheckoutSummaryRow(
              "${strings.couponDiscountLabel} (${state.appliedCouponCode})",
              "-${formatInr(discount)}",
            )
          }
          CheckoutSummaryRow(
            strings.deliveryFeeLabel,
            if (deliveryFee == 0) strings.freeLabel else formatInr(deliveryFee),
          )
          if (deliveryFee == 0) {
            Text(
              text = strings.freeDeliveryUnlockedMsg,
              style = MaterialTheme.typography.labelSmall,
              color = ForestSuccess,
            )
          }
          CheckoutSummaryRow(strings.grandTotalLabel, formatInr(grandTotal), bold = true)

          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          OutlinedTextField(
            value = customerName,
            onValueChange = { customerName = it },
            label = { Text(strings.customerLabel) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("checkout_name_input"),
          )
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
              value = customerPhone,
              onValueChange = { customerPhone = it },
              label = { Text(strings.phoneLabel) },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
              singleLine = true,
              modifier = Modifier.weight(1f).testTag("checkout_phone_input"),
            )
            OutlinedTextField(
              value = customerCity,
              onValueChange = { customerCity = it },
              label = { Text(strings.customerCityLabel) },
              singleLine = true,
              modifier = Modifier.weight(1f),
            )
          }
          OutlinedTextField(
            value = customerEmail,
            onValueChange = { customerEmail = it },
            label = { Text(strings.customerEmailLabel) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          OutlinedTextField(
            value = shippingAddress,
            onValueChange = { shippingAddress = it },
            label = { Text(strings.addressLabel) },
            maxLines = 2,
            modifier = Modifier.fillMaxWidth().testTag("checkout_address_input"),
          )
        }
      }
    },
    confirmButton = {
      if (resolvedItems.isNotEmpty()) {
        Button(
          onClick = {
            onPlaceOrder(customerName, customerPhone, customerEmail, customerCity, shippingAddress)
          },
          modifier = Modifier.testTag("checkout_place_order_btn"),
        ) {
          Text(strings.placeOrderButton)
        }
      }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text(strings.close) } },
  )
}

@Composable
private fun CheckoutSummaryRow(label: String, value: String, bold: Boolean = false) {
  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
    Text(
      text = label,
      style = if (bold) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodySmall,
      color =
        if (bold) MaterialTheme.colorScheme.onSurface
        else MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
      text = value,
      style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
      fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
      color = if (bold) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
    )
  }
}

@Composable
private fun MyOrdersDialog(
  orders: List<Order>,
  strings: VastraStrings,
  language: AppLanguage,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(strings.myOrdersTitle, style = MaterialTheme.typography.titleLarge) },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        orders.forEach { order ->
          Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = order.orderNumber,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.primary,
                )
                OrderStatusBadge(status = order.status, strings = strings, language = language)
              }
              Text(
                text = "${order.customerName} · ${order.localizedDate(language)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(
                text =
                  "${order.items.sumOf { it.quantity }} ${if (language == AppLanguage.HINDI) "शर्ट" else "items"} · ${formatInr(order.totalInr)}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
              )
            }
          }
        }
      }
    },
    confirmButton = { TextButton(onClick = onDismiss) { Text(strings.close) } },
  )
}
