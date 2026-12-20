package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.i18n.VastraStrings
import com.example.model.AppLanguage
import com.example.model.Product
import com.example.model.ShirtCategory
import com.example.model.ShirtSize
import com.example.ui.VastraUiState
import com.example.ui.components.ProductThumbnail
import com.example.ui.components.SectionFilterChip
import com.example.ui.components.VastraSearchBar
import com.example.ui.components.formatInr
import com.example.ui.components.parsePositiveInt
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonDanger
import com.example.ui.theme.ForestContainer
import com.example.ui.theme.ForestSuccess

@Composable
fun ProductsScreen(
  state: VastraUiState,
  strings: VastraStrings,
  onSearchChange: (String) -> Unit,
  onCategoryFilterChange: (ShirtCategory?) -> Unit,
  onLowStockFilterChange: (Boolean) -> Unit,
  onSaveProduct: (Product, Boolean) -> Unit,
  onDeleteProduct: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var editingProduct by remember { mutableStateOf<Product?>(null) }
  var isCreatingNew by remember { mutableStateOf(false) }
  var pendingDeleteProduct by remember { mutableStateOf<Product?>(null) }

  val filteredProducts =
    remember(
      state.products,
      state.productSearch,
      state.selectedCategoryFilter,
      state.lowStockOnlyFilter,
    ) {
      val q = state.productSearch.trim().lowercase()
      state.products.filter { product ->
        val matchesQuery =
          q.isEmpty() ||
            product.nameHi.lowercase().contains(q) ||
            product.nameEn.lowercase().contains(q) ||
            product.descriptionHi.lowercase().contains(q) ||
            product.descriptionEn.lowercase().contains(q)
        val matchesCat =
          state.selectedCategoryFilter == null || product.category == state.selectedCategoryFilter
        val matchesLow = !state.lowStockOnlyFilter || product.isLowStock
        matchesQuery && matchesCat && matchesLow
      }
    }

  Box(modifier = modifier.fillMaxSize().testTag("products_screen")) {
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 92.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Text(
          text = strings.navProducts,
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
      }

      item {
        VastraSearchBar(
          query = state.productSearch,
          onQueryChange = onSearchChange,
          placeholder = strings.searchHintProducts,
          testTag = "product_search_input",
        )
      }

      item {
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          SectionFilterChip(
            label = strings.all,
            selected = state.selectedCategoryFilter == null && !state.lowStockOnlyFilter,
            onClick = {
              onCategoryFilterChange(null)
              onLowStockFilterChange(false)
            },
          )
          SectionFilterChip(
            label = strings.lowStockOnly,
            selected = state.lowStockOnlyFilter,
            onClick = {
              onCategoryFilterChange(null)
              onLowStockFilterChange(!state.lowStockOnlyFilter)
            },
          )
          ShirtCategory.entries.forEach { cat ->
            SectionFilterChip(
              label = strings.categoryLabel(cat, state.language),
              selected = state.selectedCategoryFilter == cat,
              onClick = {
                onLowStockFilterChange(false)
                onCategoryFilterChange(if (state.selectedCategoryFilter == cat) null else cat)
              },
            )
          }
        }
      }

      if (filteredProducts.isEmpty()) {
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
                imageVector = Icons.Outlined.Inventory2,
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
        items(filteredProducts, key = { it.id }) { product ->
          ProductRowCard(
            product = product,
            strings = strings,
            language = state.language,
            onEdit = {
              isCreatingNew = false
              editingProduct = product
            },
            onDelete = { pendingDeleteProduct = product },
          )
        }
      }
    }

    FloatingActionButton(
      onClick = {
        isCreatingNew = true
        editingProduct =
          Product(
            id = "",
            nameHi = "",
            nameEn = "",
            descriptionHi = "",
            descriptionEn = "",
            priceInr = 1999,
            discountPercent = 0,
            category = ShirtCategory.PURE_LINEN,
            stockBySize = ShirtSize.entries.associateWith { 5 },
          )
      },
      containerColor = MaterialTheme.colorScheme.primary,
      contentColor = MaterialTheme.colorScheme.onPrimary,
      modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp).testTag("add_product_fab"),
    ) {
      Icon(imageVector = Icons.Outlined.Add, contentDescription = strings.addProduct)
    }
  }

  val activeEditorProduct = editingProduct
  if (activeEditorProduct != null) {
    BackHandler { editingProduct = null }
    ProductEditorDialog(
      initialProduct = activeEditorProduct,
      isNew = isCreatingNew,
      strings = strings,
      language = state.language,
      onDismiss = { editingProduct = null },
      onSave = { saved ->
        onSaveProduct(saved, isCreatingNew)
        editingProduct = null
      },
    )
  }

  val toDelete = pendingDeleteProduct
  if (toDelete != null) {
    BackHandler { pendingDeleteProduct = null }
    AlertDialog(
      onDismissRequest = { pendingDeleteProduct = null },
      title = { Text(toDelete.localizedName(state.language)) },
      text = { Text(strings.deleteProductConfirm) },
      confirmButton = {
        Button(
          onClick = {
            onDeleteProduct(toDelete.id)
            pendingDeleteProduct = null
          }
        ) {
          Text(strings.delete)
        }
      },
      dismissButton = {
        TextButton(onClick = { pendingDeleteProduct = null }) { Text(strings.cancel) }
      },
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProductRowCard(
  product: Product,
  strings: VastraStrings,
  language: AppLanguage,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
) {
  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(18.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth().testTag("product_card_${product.id}"),
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
      ) {
        ProductThumbnail(
          product = product,
          contentDescription = product.localizedName(language),
          modifier = Modifier.size(78.dp),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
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
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = product.localizedDescription(language),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
          Spacer(modifier = Modifier.height(8.dp))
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

      Spacer(modifier = Modifier.height(12.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        FlowRow(
          modifier = Modifier.weight(1f),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          ShirtSize.entries.forEach { size ->
            val qty = product.stockBySize[size] ?: 0
            val (bg, fg) =
              when {
                qty == 0 -> CrimsonContainer to CrimsonDanger
                qty <= 2 -> AmberContainer to AmberWarning
                else -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurface
              }
            Surface(color = bg, shape = RoundedCornerShape(8.dp)) {
              Text(
                text = "${size.label}:$qty",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = fg,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              )
            }
          }
        }

        Row {
          IconButton(onClick = onEdit, modifier = Modifier.testTag("edit_product_${product.id}")) {
            Icon(
              imageVector = Icons.Outlined.Edit,
              contentDescription = strings.edit,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(20.dp),
            )
          }
          IconButton(
            onClick = onDelete,
            modifier = Modifier.testTag("delete_product_${product.id}"),
          ) {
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProductEditorDialog(
  initialProduct: Product,
  isNew: Boolean,
  strings: VastraStrings,
  language: AppLanguage,
  onDismiss: () -> Unit,
  onSave: (Product) -> Unit,
) {
  var nameHi by remember(initialProduct) { mutableStateOf(initialProduct.nameHi) }
  var nameEn by remember(initialProduct) { mutableStateOf(initialProduct.nameEn) }
  var descHi by remember(initialProduct) { mutableStateOf(initialProduct.descriptionHi) }
  var descEn by remember(initialProduct) { mutableStateOf(initialProduct.descriptionEn) }
  var priceText by remember(initialProduct) { mutableStateOf(initialProduct.priceInr.toString()) }
  var discountText by
    remember(initialProduct) { mutableStateOf(initialProduct.discountPercent.toString()) }
  var category by remember(initialProduct) { mutableStateOf(initialProduct.category) }
  var customImageUri by remember(initialProduct) { mutableStateOf(initialProduct.customImageUri) }
  val stockTexts = remember(initialProduct) {
    mutableStateMapOf<ShirtSize, String>().apply {
      ShirtSize.entries.forEach { size -> put(size, (initialProduct.stockBySize[size] ?: 0).toString()) }
    }
  }

  val photoPickerLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
      if (uri != null) {
        customImageUri = uri.toString()
      }
    }

  val canSave = nameHi.isNotBlank() || nameEn.isNotBlank()

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = if (isNew) strings.addProduct else strings.editProduct,
        style = MaterialTheme.typography.headlineSmall,
      )
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(text = strings.productImageLabel, style = MaterialTheme.typography.labelLarge)
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Box(
            modifier =
              Modifier.size(72.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
          ) {
            if (!customImageUri.isNullOrBlank()) {
              AsyncImage(
                model = Uri.parse(customImageUri),
                contentDescription = strings.productImageLabel,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
              )
            } else {
              val fallbackRes =
                initialProduct.defaultImageRes
                  ?: when (category) {
                    ShirtCategory.PURE_LINEN -> R.drawable.img_shirt_linen
                    ShirtCategory.OXFORD_COTTON -> R.drawable.img_shirt_oxford
                    ShirtCategory.FESTIVE -> R.drawable.img_shirt_festive
                    ShirtCategory.OFFICE -> R.drawable.img_shirt_office
                  }
              Image(
                painter = painterResource(id = fallbackRes),
                contentDescription = strings.productImageLabel,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
              )
            }
          }
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedButton(
              onClick = {
                photoPickerLauncher.launch(
                  PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
              },
              modifier = Modifier.testTag("pick_product_image_button"),
            ) {
              Icon(
                imageVector = Icons.Outlined.AddPhotoAlternate,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(strings.pickImageButton)
            }
            if (!customImageUri.isNullOrBlank()) {
              TextButton(onClick = { customImageUri = null }) { Text(strings.resetImageButton) }
            }
          }
        }

        OutlinedTextField(
          value = nameHi,
          onValueChange = { nameHi = it },
          label = { Text(strings.productNameHiLabel) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("product_name_hi_input"),
        )
        OutlinedTextField(
          value = nameEn,
          onValueChange = { nameEn = it },
          label = { Text(strings.productNameEnLabel) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("product_name_en_input"),
        )
        OutlinedTextField(
          value = descHi,
          onValueChange = { descHi = it },
          label = { Text(strings.productDescHiLabel) },
          maxLines = 2,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = descEn,
          onValueChange = { descEn = it },
          label = { Text(strings.productDescEnLabel) },
          maxLines = 2,
          modifier = Modifier.fillMaxWidth(),
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = priceText,
            onValueChange = { priceText = it.filter { ch -> ch.isDigit() } },
            label = { Text(strings.priceInrLabel) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f).testTag("product_price_input"),
          )
          OutlinedTextField(
            value = discountText,
            onValueChange = { discountText = it.filter { ch -> ch.isDigit() } },
            label = { Text(strings.discountPercentLabel) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
        }

        Text(text = strings.categoryLabel, style = MaterialTheme.typography.labelLarge)
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          ShirtCategory.entries.forEach { cat ->
            SectionFilterChip(
              label = strings.categoryLabel(cat, language),
              selected = category == cat,
              onClick = { category = cat },
            )
          }
        }

        Text(text = strings.stockBySizeLabel, style = MaterialTheme.typography.labelLarge)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          ShirtSize.entries.forEach { size ->
            OutlinedTextField(
              value = stockTexts[size] ?: "0",
              onValueChange = { stockTexts[size] = it.filter { ch -> ch.isDigit() } },
              label = { Text(size.label) },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              singleLine = true,
              modifier = Modifier.weight(1f),
            )
          }
        }
      }
    },
    confirmButton = {
      Button(
        enabled = canSave,
        onClick = {
          val updatedStock =
            ShirtSize.entries.associateWith { size ->
              parsePositiveInt(stockTexts[size] ?: "0", 0)
            }
          onSave(
            initialProduct.copy(
              nameHi = nameHi.ifBlank { nameEn },
              nameEn = nameEn.ifBlank { nameHi },
              descriptionHi = descHi.ifBlank { descEn },
              descriptionEn = descEn.ifBlank { descHi },
              priceInr = parsePositiveInt(priceText, 1999).coerceAtLeast(1),
              discountPercent = parsePositiveInt(discountText, 0).coerceIn(0, 90),
              category = category,
              stockBySize = updatedStock,
              customImageUri = customImageUri,
            )
          )
        },
        modifier = Modifier.testTag("save_product_button"),
      ) {
        Text(strings.save)
      }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel) } },
  )
}
