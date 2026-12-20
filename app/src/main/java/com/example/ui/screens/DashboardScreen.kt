package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.CurrencyRupee
import androidx.compose.material.icons.outlined.GroupAdd
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocalMall
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.i18n.VastraStrings
import com.example.model.AppLanguage
import com.example.model.Order
import com.example.model.Product
import com.example.ui.VastraUiState
import com.example.ui.components.OrderStatusBadge
import com.example.ui.components.ProductThumbnail
import com.example.ui.components.SevenDaySalesChart
import com.example.ui.components.formatInr
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CobaltContainer
import com.example.ui.theme.CobaltInfo
import com.example.ui.theme.ForestContainer
import com.example.ui.theme.ForestSuccess

@Composable
fun DashboardScreen(
  state: VastraUiState,
  strings: VastraStrings,
  onNavigateOrders: () -> Unit,
  onNavigateCustomers: () -> Unit,
  onOpenLowStockProducts: () -> Unit,
  onSelectOrder: (Order) -> Unit,
  modifier: Modifier = Modifier,
) {
  val summary = state.dashboardSummary
  val lowStockProducts = state.products.filter { it.isLowStock }.take(4)
  val recentOrders = state.orders.take(4)

  LazyColumn(
    modifier = modifier.fillMaxSize().testTag("dashboard_screen"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    item {
      Column {
        Text(
          text = strings.navDashboard,
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = strings.dashboardSubtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    item {
      BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val isWide = maxWidth >= 680.dp
        if (isWide) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            KpiCard(
              title = strings.kpiTodaySales,
              value = formatInr(summary.todaySalesInr),
              icon = Icons.Outlined.CurrencyRupee,
              accent = MaterialTheme.colorScheme.primary,
              container = MaterialTheme.colorScheme.primaryContainer,
              onClick = onNavigateOrders,
              modifier = Modifier.weight(1f).testTag("kpi_today_sales"),
            )
            KpiCard(
              title = strings.kpiTotalOrders,
              value = summary.totalOrders.toString(),
              icon = Icons.Outlined.LocalMall,
              accent = CobaltInfo,
              container = CobaltContainer,
              onClick = onNavigateOrders,
              modifier = Modifier.weight(1f).testTag("kpi_total_orders"),
            )
            KpiCard(
              title = strings.kpiNewCustomers,
              value = "+${summary.newCustomers}",
              icon = Icons.Outlined.GroupAdd,
              accent = ForestSuccess,
              container = ForestContainer,
              onClick = onNavigateCustomers,
              modifier = Modifier.weight(1f).testTag("kpi_new_customers"),
            )
            KpiCard(
              title = strings.kpiLowStock,
              value = summary.lowStockCount.toString(),
              subtitle = strings.kpiLowStockHint,
              icon = Icons.Outlined.WarningAmber,
              accent = AmberWarning,
              container = AmberContainer,
              onClick = onOpenLowStockProducts,
              modifier = Modifier.weight(1f).testTag("kpi_low_stock"),
            )
          }
        } else {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              KpiCard(
                title = strings.kpiTodaySales,
                value = formatInr(summary.todaySalesInr),
                icon = Icons.Outlined.CurrencyRupee,
                accent = MaterialTheme.colorScheme.primary,
                container = MaterialTheme.colorScheme.primaryContainer,
                onClick = onNavigateOrders,
                modifier = Modifier.weight(1f).testTag("kpi_today_sales"),
              )
              KpiCard(
                title = strings.kpiTotalOrders,
                value = summary.totalOrders.toString(),
                icon = Icons.Outlined.LocalMall,
                accent = CobaltInfo,
                container = CobaltContainer,
                onClick = onNavigateOrders,
                modifier = Modifier.weight(1f).testTag("kpi_total_orders"),
              )
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              KpiCard(
                title = strings.kpiNewCustomers,
                value = "+${summary.newCustomers}",
                icon = Icons.Outlined.GroupAdd,
                accent = ForestSuccess,
                container = ForestContainer,
                onClick = onNavigateCustomers,
                modifier = Modifier.weight(1f).testTag("kpi_new_customers"),
              )
              KpiCard(
                title = strings.kpiLowStock,
                value = summary.lowStockCount.toString(),
                subtitle = strings.kpiLowStockHint,
                icon = Icons.Outlined.WarningAmber,
                accent = AmberWarning,
                container = AmberContainer,
                onClick = onOpenLowStockProducts,
                modifier = Modifier.weight(1f).testTag("kpi_low_stock"),
              )
            }
          }
        }
      }
    }

    item {
      SevenDaySalesChart(
        points = summary.sevenDaySales,
        strings = strings,
        language = state.language,
      )
    }

    item {
      BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val isWide = maxWidth >= 720.dp
        if (isWide) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.Top,
          ) {
            RecentOrdersCard(
              orders = recentOrders,
              strings = strings,
              language = state.language,
              onViewAll = onNavigateOrders,
              onSelectOrder = onSelectOrder,
              modifier = Modifier.weight(1f),
            )
            LowStockProductsCard(
              products = lowStockProducts,
              strings = strings,
              language = state.language,
              onViewAll = onOpenLowStockProducts,
              modifier = Modifier.weight(1f),
            )
          }
        } else {
          Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            RecentOrdersCard(
              orders = recentOrders,
              strings = strings,
              language = state.language,
              onViewAll = onNavigateOrders,
              onSelectOrder = onSelectOrder,
            )
            LowStockProductsCard(
              products = lowStockProducts,
              strings = strings,
              language = state.language,
              onViewAll = onOpenLowStockProducts,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun KpiCard(
  title: String,
  value: String,
  icon: ImageVector,
  accent: Color,
  container: Color,
  modifier: Modifier = Modifier,
  subtitle: String? = null,
  onClick: (() -> Unit)? = null,
) {
  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(18.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier =
      modifier.then(
        if (onClick != null) Modifier.clip(RoundedCornerShape(18.dp)).clickable(onClick = onClick)
        else Modifier
      ),
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier = Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(container),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(20.dp),
          )
        }
        if (onClick != null) {
          Icon(
            imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp),
          )
        }
      }
      Spacer(modifier = Modifier.height(12.dp))
      Text(
        text = value,
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      if (subtitle != null) {
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = subtitle,
          style = MaterialTheme.typography.labelSmall,
          color = accent,
          maxLines = 1,
        )
      }
    }
  }
}

@Composable
private fun RecentOrdersCard(
  orders: List<Order>,
  strings: VastraStrings,
  language: AppLanguage,
  onViewAll: () -> Unit,
  onSelectOrder: (Order) -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(18.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = strings.recentOrdersTitle,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        TextButton(onClick = onViewAll) { Text(strings.viewAll) }
      }
      Spacer(modifier = Modifier.height(8.dp))
      orders.forEachIndexed { idx, order ->
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .clickable { onSelectOrder(order) }
              .padding(vertical = 10.dp, horizontal = 6.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "${order.orderNumber} · ${order.customerName.substringBefore(" /")}",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "${order.localizedDate(language)} · ${formatInr(order.totalInr)}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Spacer(modifier = Modifier.width(8.dp))
          OrderStatusBadge(status = order.status, strings = strings, language = language)
        }
        if (idx < orders.lastIndex) {
          Box(
            modifier =
              Modifier.fillMaxWidth()
                .height(1.dp)
                .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
          )
        }
      }
    }
  }
}

@Composable
private fun LowStockProductsCard(
  products: List<Product>,
  strings: VastraStrings,
  language: AppLanguage,
  onViewAll: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(18.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = strings.lowStockProductsTitle,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        TextButton(onClick = onViewAll) { Text(strings.viewAll) }
      }
      Spacer(modifier = Modifier.height(8.dp))
      if (products.isEmpty()) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Center,
        ) {
          Icon(
            imageVector = Icons.Outlined.Inventory2,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = strings.noResults,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      } else {
        products.forEachIndexed { idx, product ->
          Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            ProductThumbnail(
              product = product,
              contentDescription = product.localizedName(language),
              modifier = Modifier.size(48.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = product.localizedName(language),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = strings.categoryLabel(product.category, language),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(color = AmberContainer, shape = RoundedCornerShape(999.dp)) {
              Text(
                text = "${product.totalStock} ${strings.unitsLeft}",
                style = MaterialTheme.typography.labelSmall,
                color = AmberWarning,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              )
            }
          }
          if (idx < products.lastIndex) {
            Box(
              modifier =
                Modifier.fillMaxWidth()
                  .height(1.dp)
                  .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            )
          }
        }
      }
    }
  }
}
