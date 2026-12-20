package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import com.example.model.Customer
import com.example.model.Order
import com.example.ui.CustomerSortOption
import com.example.ui.VastraUiState
import com.example.ui.components.OrderStatusBadge
import com.example.ui.components.SectionFilterChip
import com.example.ui.components.VastraSearchBar
import com.example.ui.components.formatInr
import com.example.ui.theme.ForestContainer
import com.example.ui.theme.ForestSuccess

@Composable
fun CustomersScreen(
  state: VastraUiState,
  strings: VastraStrings,
  onSearchChange: (String) -> Unit,
  onSortChange: (CustomerSortOption) -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedCustomer by remember { mutableStateOf<Customer?>(null) }

  val filteredCustomers =
    remember(state.customers, state.customerSearch, state.customerSort) {
      val q = state.customerSearch.trim().lowercase()
      val matched =
        state.customers.filter { c ->
          q.isEmpty() ||
            c.name.lowercase().contains(q) ||
            c.phone.lowercase().contains(q) ||
            c.email.lowercase().contains(q) ||
            c.city.lowercase().contains(q)
        }
      when (state.customerSort) {
        CustomerSortOption.SPENT_DESC -> matched.sortedByDescending { it.totalSpentInr }
        CustomerSortOption.ORDERS_DESC -> matched.sortedByDescending { it.totalOrders }
        CustomerSortOption.NAME_ASC -> matched.sortedBy { it.name.lowercase() }
      }
    }

  LazyColumn(
    modifier = modifier.fillMaxSize().testTag("customers_screen"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Text(
        text = strings.navCustomers,
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground,
      )
    }

    item {
      VastraSearchBar(
        query = state.customerSearch,
        onQueryChange = onSearchChange,
        placeholder = strings.searchHintCustomers,
        testTag = "customer_search_input",
      )
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        SectionFilterChip(
          label = strings.sortBySpent,
          selected = state.customerSort == CustomerSortOption.SPENT_DESC,
          onClick = { onSortChange(CustomerSortOption.SPENT_DESC) },
        )
        SectionFilterChip(
          label = strings.sortByOrders,
          selected = state.customerSort == CustomerSortOption.ORDERS_DESC,
          onClick = { onSortChange(CustomerSortOption.ORDERS_DESC) },
        )
        SectionFilterChip(
          label = strings.sortByName,
          selected = state.customerSort == CustomerSortOption.NAME_ASC,
          onClick = { onSortChange(CustomerSortOption.NAME_ASC) },
        )
      }
    }

    if (filteredCustomers.isEmpty()) {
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
              imageVector = Icons.Outlined.PeopleOutline,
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
      items(filteredCustomers, key = { it.id }) { customer ->
        CustomerCard(
          customer = customer,
          strings = strings,
          onClick = { selectedCustomer = customer },
        )
      }
    }
  }

  val activeCustomer = selectedCustomer
  if (activeCustomer != null) {
    BackHandler { selectedCustomer = null }
    val customerOrders =
      remember(activeCustomer, state.orders) {
        state.orders.filter { it.customerPhone == activeCustomer.phone }
      }
    CustomerDetailDialog(
      customer = activeCustomer,
      orders = customerOrders,
      strings = strings,
      language = state.language,
      onDismiss = { selectedCustomer = null },
    )
  }
}

@Composable
private fun CustomerCard(
  customer: Customer,
  strings: VastraStrings,
  onClick: () -> Unit,
) {
  val initials =
    customer.name
      .substringAfter("(")
      .substringBefore(")")
      .split(" ")
      .filter { it.isNotBlank() }
      .take(2)
      .joinToString("") { it.first().uppercaseChar().toString() }
      .ifBlank { customer.name.take(2) }

  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(18.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(18.dp))
        .clickable(onClick = onClick)
        .testTag("customer_card_${customer.id}"),
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier =
            Modifier.size(44.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.primaryContainer),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = initials,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
          )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = customer.name,
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f, fill = false),
            )
            if (customer.isNewThisWeek) {
              Spacer(modifier = Modifier.width(6.dp))
              Surface(color = ForestContainer, shape = RoundedCornerShape(999.dp)) {
                Text(
                  text = strings.newBadge,
                  style = MaterialTheme.typography.labelSmall,
                  color = ForestSuccess,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                )
              }
            }
          }
          Text(
            text = customer.city,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Outlined.Phone,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(15.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = customer.phone,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
      Spacer(modifier = Modifier.height(4.dp))
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Outlined.Email,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(15.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = customer.email,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Surface(
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.weight(1f),
        ) {
          Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Text(
              text = strings.customerOrdersCount,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = customer.totalOrders.toString(),
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
        Surface(
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.weight(1f),
        ) {
          Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Text(
              text = strings.customerTotalSpent,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = formatInr(customer.totalSpentInr),
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun CustomerDetailDialog(
  customer: Customer,
  orders: List<Order>,
  strings: VastraStrings,
  language: AppLanguage,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(customer.name, style = MaterialTheme.typography.titleLarge) },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(text = "${customer.phone} · ${customer.city}", style = MaterialTheme.typography.bodySmall)
        Text(text = customer.email, style = MaterialTheme.typography.bodySmall)
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Text(text = strings.recentOrdersTitle, style = MaterialTheme.typography.titleSmall)
        if (orders.isEmpty()) {
          Text(
            text = strings.noResults,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        } else {
          orders.forEach { order ->
            Row(
              modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column {
                Text(order.orderNumber, style = MaterialTheme.typography.titleSmall)
                Text(
                  text = "${order.localizedDate(language)} · ${formatInr(order.totalInr)}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              OrderStatusBadge(status = order.status, strings = strings, language = language)
            }
          }
        }
      }
    },
    confirmButton = { TextButton(onClick = onDismiss) { Text(strings.close) } },
  )
}
