package com.example.ui.screens

import android.content.Intent
import android.webkit.WebView
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.i18n.VastraStrings
import com.example.model.StoreSettings
import com.example.ui.VastraUiState
import com.example.ui.components.parsePositiveInt

@Composable
fun SettingsScreen(
  state: VastraUiState,
  strings: VastraStrings,
  onSaveSettings: (StoreSettings) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var storeNameHi by remember(state.settings) { mutableStateOf(state.settings.storeNameHi) }
  var storeNameEn by remember(state.settings) { mutableStateOf(state.settings.storeNameEn) }
  var deliveryChargeText by
    remember(state.settings) { mutableStateOf(state.settings.deliveryChargeInr.toString()) }
  var freeThresholdText by
    remember(state.settings) { mutableStateOf(state.settings.freeDeliveryThresholdInr.toString()) }
  var showHtmlPreview by remember { mutableStateOf(false) }

  LazyColumn(
    modifier = modifier.fillMaxSize().testTag("settings_screen"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    item {
      Text(
        text = strings.navSettings,
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground,
      )
    }

    item {
      Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Outlined.Storefront,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = strings.storeSettingsTitle,
              style = MaterialTheme.typography.titleMedium,
            )
          }
          Text(
            text = strings.storeSettingsDesc,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          OutlinedTextField(
            value = storeNameHi,
            onValueChange = { storeNameHi = it },
            label = { Text(strings.storeNameHiLabel) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("settings_store_name_hi"),
          )

          OutlinedTextField(
            value = storeNameEn,
            onValueChange = { storeNameEn = it },
            label = { Text(strings.storeNameEnLabel) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("settings_store_name_en"),
          )

          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
              value = deliveryChargeText,
              onValueChange = { deliveryChargeText = it.filter { ch -> ch.isDigit() } },
              label = { Text(strings.deliveryChargeLabel) },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              singleLine = true,
              modifier = Modifier.weight(1f).testTag("settings_delivery_charge"),
            )
            OutlinedTextField(
              value = freeThresholdText,
              onValueChange = { freeThresholdText = it.filter { ch -> ch.isDigit() } },
              label = { Text(strings.freeDeliveryThresholdLabel) },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              singleLine = true,
              modifier = Modifier.weight(1f).testTag("settings_free_threshold"),
            )
          }

          Text(
            text = strings.freeDeliveryHint,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          Button(
            onClick = {
              onSaveSettings(
                StoreSettings(
                  storeNameHi = storeNameHi.ifBlank { "वस्त्र" },
                  storeNameEn = storeNameEn.ifBlank { "Vastra" },
                  deliveryChargeInr = parsePositiveInt(deliveryChargeText, 79),
                  freeDeliveryThresholdInr = parsePositiveInt(freeThresholdText, 999),
                )
              )
            },
            modifier = Modifier.fillMaxWidth().testTag("save_settings_button"),
          ) {
            Text(strings.saveSettingsButton)
          }
        }
      }
    }

    item {
      Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Outlined.Code,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = strings.htmlExportTitle,
              style = MaterialTheme.typography.titleMedium,
            )
          }
          Text(
            text = strings.htmlExportDesc,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            OutlinedButton(
              onClick = { showHtmlPreview = true },
              modifier = Modifier.weight(1f).testTag("preview_html_button"),
            ) {
              Text(strings.previewHtmlButton)
            }
            Button(
              onClick = {
                val htmlContent =
                  runCatching {
                      context.assets.open("vastra-admin.html").bufferedReader().use { it.readText() }
                    }
                    .getOrDefault("")
                if (htmlContent.isNotEmpty()) {
                  val sendIntent =
                    Intent(Intent.ACTION_SEND).apply {
                      type = "text/html"
                      putExtra(Intent.EXTRA_SUBJECT, "vastra-admin.html")
                      putExtra(Intent.EXTRA_TEXT, htmlContent)
                    }
                  context.startActivity(Intent.createChooser(sendIntent, strings.shareHtmlButton))
                }
              },
              modifier = Modifier.weight(1f).testTag("share_html_button"),
            ) {
              Icon(
                imageVector = Icons.Outlined.Share,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(strings.shareHtmlButton)
            }
          }
        }
      }
    }

    item {
      Surface(
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(16.dp),
          verticalAlignment = Alignment.Top,
        ) {
          Icon(
            imageVector = Icons.Outlined.Layers,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
          )
          Spacer(modifier = Modifier.width(10.dp))
          Column {
            Text(
              text = strings.dataLayerNoteTitle,
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = strings.dataLayerNoteDesc,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }

  if (showHtmlPreview) {
    BackHandler { showHtmlPreview = false }
    AlertDialog(
      onDismissRequest = { showHtmlPreview = false },
      title = { Text("vastra-admin.html") },
      text = {
        AndroidView(
          factory = { ctx ->
            WebView(ctx).apply {
              settings.javaScriptEnabled = true
              settings.domStorageEnabled = true
              loadUrl("file:///android_asset/vastra-admin.html")
            }
          },
          modifier = Modifier.fillMaxWidth().height(420.dp),
        )
      },
      confirmButton = { TextButton(onClick = { showHtmlPreview = false }) { Text(strings.close) } },
    )
  }
}
