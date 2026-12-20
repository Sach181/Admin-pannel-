package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.LocalMall
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.i18n.VastraStrings
import com.example.model.AppLanguage
import com.example.model.Order
import com.example.model.OrderStatus
import com.example.ui.VastraUiState
import com.example.ui.components.OrderStatusBadge
import com.example.ui.components.SectionFilterChip
import com.example.ui.components.VastraSearchBar
import com.example.ui.components.formatInr
import com.example.ui.theme.ForestSuccess

@Composable
fun OrdersScreen(
  state: VastraUiState,
  strings: VastraStrings,
  onSearchChange: (String) -> Unit,
  onStatusFilterChange: (OrderStatus?) -> Unit,
  onUpdateStatus: (String, OrderStatus) -> Unit,
  onOpenOrderDetails: (Order) -> Unit,
  modifier: Modifier = Modifier,
) {
  val filteredOrders =
    remember(state.orders, state.orderSearch, state.selectedOrderStatusFilter) {
      val q = state.orderSearch.trim().lowercase()
      state.orders.filter { order ->
        val matchesQuery =
          q.isEmpty() ||
            order.orderNumber.lowercase().contains(q) ||
            order.customerName.lowercase().contains(q) ||
            order.customerPhone.lowercase().contains(q)
        val matchesStatus =
          state.selectedOrderStatusFilter == null || order.status == state.selectedOrderStatusFilter
        matchesQuery && matchesStatus
      }
    }

  LazyColumn(
    modifier = modifier.fillMaxSize().testTag("orders_screen"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Text(
        text = strings.navOrders,
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground,
      )
    }

    item {
      VastraSearchBar(
        query = state.orderSearch,
        onQueryChange = onSearchChange,
        placeholder = strings.searchHintOrders,
        testTag = "order_search_input",
      )
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        SectionFilterChip(
          label = strings.all,
          selected = state.selectedOrderStatusFilter == null,
          onClick = { onStatusFilterChange(null) },
        )
        OrderStatus.entries.forEach { status ->
          SectionFilterChip(
            label = strings.orderStatusLabel(status, state.language),
            selected = state.selectedOrderStatusFilter == status,
            onClick = {
              onStatusFilterChange(if (state.selectedOrderStatusFilter == status) null else status)
            },
          )
        }
      }
    }

    if (filteredOrders.isEmpty()) {
      item {
        Surface(
          color = MaterialTheme.colorScheme.surface,
          shape = RoundedCornerShape(18.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(32.dp),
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
              text = strings.noResults,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    } else {
      items(filteredOrders, key = { it.id }) { order ->
        OrderRowCard(
          order = order,
          strings = strings,
          language = state.language,
          onStatusChange = { newStatus -> onUpdateStatus(order.id, newStatus) },
          onViewDetails = { onOpenOrderDetails(order) },
        )
      }
    }
  }
}

@Composable
private fun OrderRowCard(
  order: Order,
  strings: VastraStrings,
  language: AppLanguage,
  onStatusChange: (OrderStatus) -> Unit,
  onViewDetails: () -> Unit,
) {
  var statusMenuExpanded by remember { mutableStateOf(false) }

  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(18.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(18.dp))
        .clickable(onClick = onViewDetails)
        .testTag("order_card_${order.id}"),
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = order.orderNumber,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = order.localizedDate(language),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        OrderStatusBadge(status = order.status, strings = strings, language = language)
      }

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = order.customerName,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text =
          "${order.items.sumOf { it.quantity }} ${if (language == AppLanguage.HINDI) "शर्ट" else "items"} · ${order.customerPhone}",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Spacer(modifier = Modifier.height(12.dp))
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = formatInr(order.totalInr),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
          if (!order.couponCode.isNullOrBlank()) {
            Text(
              text = "${order.couponCode} (-${formatInr(order.discountInr)})",
              style = MaterialTheme.typography.labelSmall,
              color = ForestSuccess,
            )
          }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Box {
            OutlinedButton(
              onClick = { statusMenuExpanded = true },
              modifier = Modifier.testTag("status_menu_${order.id}"),
            ) {
              Text(strings.orderStatusLabel(order.status, language))
              Spacer(modifier = Modifier.width(4.dp))
              Icon(
                imageVector = Icons.Outlined.ExpandMore,
                contentDescription = strings.orderStatusLabel,
                modifier = Modifier.size(18.dp),
              )
            }
            DropdownMenu(
              expanded = statusMenuExpanded,
              onDismissRequest = { statusMenuExpanded = false },
            ) {
              OrderStatus.entries.forEach { st ->
                DropdownMenuItem(
                  text = { Text(strings.orderStatusLabel(st, language)) },
                  onClick = {
                    statusMenuExpanded = false
                    onStatusChange(st)
                  },
                )
              }
            }
          }

          TextButton(onClick = onViewDetails) {
            Icon(
              imageVector = Icons.Outlined.ReceiptLong,
              contentDescription = strings.orderDetailsTitle,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OrderDetailsDialog(
  order: Order,
  strings: VastraStrings,
  language: AppLanguage,
  onStatusChange: (OrderStatus) -> Unit,
  onDismiss: () -> Unit,
) {
  BackHandler(onBack = onDismiss)
  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "${strings.orderDetailsTitle} · ${order.orderNumber}",
          style = MaterialTheme.typography.titleLarge,
        )
      }
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        OrderStatusBadge(status = order.status, strings = strings, language = language)

        Surface(
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(text = "${strings.customerLabel}: ${order.customerName}", style = MaterialTheme.typography.titleSmall)
            Text(text = "${strings.phoneLabel}: ${order.customerPhone}", style = MaterialTheme.typography.bodySmall)
            Text(text = "${strings.addressLabel}: ${order.shippingAddress}", style = MaterialTheme.typography.bodySmall)
          }
        }

        Text(text = strings.itemsLabel, style = MaterialTheme.typography.titleSmall)
        order.items.forEach { item ->
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                .padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = item.localizedName(language),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
              )
              Text(
                text = "${item.size.label} × ${item.quantity}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Text(
              text = formatInr(item.unitPriceInr * item.quantity),
              style = MaterialTheme.typography.titleSmall,
            )
          }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        SummaryLine(strings.subtotalLabel, formatInr(order.subtotalInr))
        if (order.discountInr > 0) {
          SummaryLine(
            "${strings.couponDiscountLabel} (${order.couponCode ?: ""})",
            "-${formatInr(order.discountInr)}",
          )
        }
        SummaryLine(
          strings.deliveryFeeLabel,
          if (order.deliveryFeeInr == 0) strings.freeLabel else formatInr(order.deliveryFeeInr),
        )
        SummaryLine(strings.grandTotalLabel, formatInr(order.totalInr), bold = true)

        Text(text = strings.orderStatusLabel, style = MaterialTheme.typography.labelLarge)
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          OrderStatus.entries.forEach { st ->
            SectionFilterChip(
              label = strings.orderStatusLabel(st, language),
              selected = order.status == st,
              onClick = { onStatusChange(st) },
            )
          }
        }
      }
    },
    confirmButton = { TextButton(onClick = onDismiss) { Text(strings.close) } },
  )
}

@Composable
private fun SummaryLine(label: String, value: String, bold: Boolean = false) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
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
