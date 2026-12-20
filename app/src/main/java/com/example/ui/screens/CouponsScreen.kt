package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.i18n.VastraStrings
import com.example.model.AppLanguage
import com.example.model.Coupon
import com.example.model.DiscountType
import com.example.ui.VastraUiState
import com.example.ui.components.SectionFilterChip
import com.example.ui.components.VastraSearchBar
import com.example.ui.components.formatInr
import com.example.ui.components.parsePositiveInt
import com.example.ui.theme.CrimsonDanger
import com.example.ui.theme.ForestContainer
import com.example.ui.theme.ForestSuccess

@Composable
fun CouponsScreen(
  state: VastraUiState,
  strings: VastraStrings,
  onSearchChange: (String) -> Unit,
  onSaveCoupon: (Coupon, Boolean) -> Unit,
  onToggleActive: (String) -> Unit,
  onDeleteCoupon: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var editingCoupon by remember { mutableStateOf<Coupon?>(null) }
  var isCreatingNew by remember { mutableStateOf(false) }

  val filteredCoupons =
    remember(state.coupons, state.couponSearch) {
      val q = state.couponSearch.trim().lowercase()
      if (q.isEmpty()) state.coupons
      else state.coupons.filter { it.code.lowercase().contains(q) }
    }

  Box(modifier = modifier.fillMaxSize().testTag("coupons_screen")) {
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 92.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Text(
          text = strings.navCoupons,
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
      }

      item {
        VastraSearchBar(
          query = state.couponSearch,
          onQueryChange = onSearchChange,
          placeholder = strings.searchHintCoupons,
          testTag = "coupon_search_input",
        )
      }

      if (filteredCoupons.isEmpty()) {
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
                imageVector = Icons.Outlined.ConfirmationNumber,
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
        items(filteredCoupons, key = { it.id }) { coupon ->
          CouponCard(
            coupon = coupon,
            strings = strings,
            language = state.language,
            onToggleActive = { onToggleActive(coupon.id) },
            onEdit = {
              isCreatingNew = false
              editingCoupon = coupon
            },
            onDelete = { onDeleteCoupon(coupon.id) },
          )
        }
      }
    }

    FloatingActionButton(
      onClick = {
        isCreatingNew = true
        editingCoupon =
          Coupon(
            id = "",
            code = "",
            discountType = DiscountType.PERCENTAGE,
            discountValue = 10,
            minOrderValueInr = 999,
            expiryDate = "2027-06-30",
            isActive = true,
            usageCount = 0,
          )
      },
      containerColor = MaterialTheme.colorScheme.primary,
      contentColor = MaterialTheme.colorScheme.onPrimary,
      modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp).testTag("add_coupon_fab"),
    ) {
      Icon(imageVector = Icons.Outlined.Add, contentDescription = strings.addCoupon)
    }
  }

  val activeEditor = editingCoupon
  if (activeEditor != null) {
    BackHandler { editingCoupon = null }
    CouponEditorDialog(
      initialCoupon = activeEditor,
      isNew = isCreatingNew,
      strings = strings,
      onDismiss = { editingCoupon = null },
      onSave = { saved ->
        onSaveCoupon(saved, isCreatingNew)
        editingCoupon = null
      },
    )
  }
}

@Composable
private fun CouponCard(
  coupon: Coupon,
  strings: VastraStrings,
  language: AppLanguage,
  onToggleActive: () -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
) {
  val discountBadgeText =
    if (coupon.discountType == DiscountType.PERCENTAGE) {
      "${coupon.discountValue}% OFF"
    } else {
      "${formatInr(coupon.discountValue)} OFF"
    }

  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(18.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth().testTag("coupon_card_${coupon.id}"),
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
          Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
          ) {
            Text(
              text = coupon.code,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
          }
          Spacer(modifier = Modifier.width(10.dp))
          Surface(
            color =
              if (coupon.isActive) ForestContainer
              else MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(999.dp),
          ) {
            Text(
              text = if (coupon.isActive) strings.active else strings.inactive,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.SemiBold,
              color =
                if (coupon.isActive) ForestSuccess
                else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
        }

        Switch(
          checked = coupon.isActive,
          onCheckedChange = { onToggleActive() },
          modifier = Modifier.testTag("coupon_switch_${coupon.id}"),
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = discountBadgeText,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text =
              if (language == AppLanguage.HINDI) {
                "न्यूनतम ऑर्डर: ${formatInr(coupon.minOrderValueInr)} · समाप्ति: ${coupon.expiryDate}"
              } else {
                "Min order: ${formatInr(coupon.minOrderValueInr)} · Exp: ${coupon.expiryDate}"
              },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = "${strings.couponUsedLabel}: ${coupon.usageCount}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        Row {
          IconButton(onClick = onEdit) {
            Icon(
              imageVector = Icons.Outlined.Edit,
              contentDescription = strings.edit,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(20.dp),
            )
          }
          IconButton(onClick = onDelete) {
            Icon(
              imageVector = Icons.Outlined.DeleteOutline,
              contentDescription = strings.delete,
              tint = CrimsonDanger,
              modifier = Modifier.size(20.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun CouponEditorDialog(
  initialCoupon: Coupon,
  isNew: Boolean,
  strings: VastraStrings,
  onDismiss: () -> Unit,
  onSave: (Coupon) -> Unit,
) {
  var code by remember(initialCoupon) { mutableStateOf(initialCoupon.code) }
  var discountType by remember(initialCoupon) { mutableStateOf(initialCoupon.discountType) }
  var discountValueText by
    remember(initialCoupon) { mutableStateOf(initialCoupon.discountValue.toString()) }
  var minOrderText by
    remember(initialCoupon) { mutableStateOf(initialCoupon.minOrderValueInr.toString()) }
  var expiryDate by remember(initialCoupon) { mutableStateOf(initialCoupon.expiryDate) }
  var isActive by remember(initialCoupon) { mutableStateOf(initialCoupon.isActive) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = if (isNew) strings.addCoupon else strings.editCoupon,
        style = MaterialTheme.typography.headlineSmall,
      )
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = code,
          onValueChange = { code = it.uppercase().replace(" ", "") },
          label = { Text(strings.couponCodeLabel) },
          keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("coupon_code_input"),
        )

        Text(text = strings.discountTypeLabel, style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          SectionFilterChip(
            label = strings.percentOption,
            selected = discountType == DiscountType.PERCENTAGE,
            onClick = { discountType = DiscountType.PERCENTAGE },
          )
          SectionFilterChip(
            label = strings.fixedAmountOption,
            selected = discountType == DiscountType.FIXED,
            onClick = { discountType = DiscountType.FIXED },
          )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = discountValueText,
            onValueChange = { discountValueText = it.filter { ch -> ch.isDigit() } },
            label = { Text(strings.discountValueLabel) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
          OutlinedTextField(
            value = minOrderText,
            onValueChange = { minOrderText = it.filter { ch -> ch.isDigit() } },
            label = { Text(strings.minOrderLabel) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
        }

        OutlinedTextField(
          value = expiryDate,
          onValueChange = { expiryDate = it },
          label = { Text(strings.expiryDateLabel) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(text = strings.couponActiveLabel, style = MaterialTheme.typography.bodyMedium)
          Switch(checked = isActive, onCheckedChange = { isActive = it })
        }
      }
    },
    confirmButton = {
      Button(
        enabled = code.isNotBlank(),
        onClick = {
          val rawDiscount = parsePositiveInt(discountValueText, 10).coerceAtLeast(1)
          val boundedDiscount =
            if (discountType == DiscountType.PERCENTAGE) rawDiscount.coerceIn(1, 90)
            else rawDiscount
          onSave(
            initialCoupon.copy(
              code = code.trim(),
              discountType = discountType,
              discountValue = boundedDiscount,
              minOrderValueInr = parsePositiveInt(minOrderText, 0),
              expiryDate = expiryDate.ifBlank { "2027-06-30" },
              isActive = isActive,
            )
          )
        },
        modifier = Modifier.testTag("save_coupon_button"),
      ) {
        Text(strings.save)
      }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel) } },
  )
}
