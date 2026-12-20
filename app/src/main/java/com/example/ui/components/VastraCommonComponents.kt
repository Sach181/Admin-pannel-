package com.example.ui.components

import android.net.Uri
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.i18n.VastraStrings
import com.example.model.AppLanguage
import com.example.model.AppMode
import com.example.model.DailySalesPoint
import com.example.model.OrderStatus
import com.example.model.Product
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CobaltContainer
import com.example.ui.theme.CobaltInfo
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonDanger
import com.example.ui.theme.ForestContainer
import com.example.ui.theme.ForestSuccess
import com.example.ui.theme.PlumContainer
import com.example.ui.theme.PlumPacked
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

fun formatInr(amount: Int): String {
  val formatter = NumberFormat.getNumberInstance(Locale("en", "IN"))
  return "₹${formatter.format(amount)}"
}

@Composable
fun VastraTopBar(
  storeName: String,
  badgeText: String,
  language: AppLanguage,
  appMode: AppMode,
  modeStoreLabel: String,
  modeAdminLabel: String,
  onToggleLanguage: () -> Unit,
  onToggleMode: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 1.dp,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.weight(1f),
      ) {
        Box(
          modifier =
            Modifier.size(38.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(MaterialTheme.colorScheme.primary),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Outlined.Checkroom,
            contentDescription = storeName,
            tint = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.size(20.dp),
          )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
          Text(
            text = storeName,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = badgeText,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          onClick = onToggleMode,
          shape = RoundedCornerShape(999.dp),
          color =
            if (appMode == AppMode.STOREFRONT) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.surfaceVariant,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
          modifier = Modifier.testTag("mode_toggle_button"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector =
                if (appMode == AppMode.STOREFRONT) Icons.Outlined.AdminPanelSettings
                else Icons.Outlined.Storefront,
              contentDescription = "Switch mode",
              tint =
                if (appMode == AppMode.STOREFRONT) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(17.dp),
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
              text = if (appMode == AppMode.STOREFRONT) modeAdminLabel else modeStoreLabel,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color =
                if (appMode == AppMode.STOREFRONT) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.onSurface,
            )
          }
        }

        Surface(
          onClick = onToggleLanguage,
          shape = RoundedCornerShape(999.dp),
          color = MaterialTheme.colorScheme.primaryContainer,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
          modifier = Modifier.testTag("lang_toggle_button"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Outlined.Translate,
              contentDescription = "Switch Language",
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(17.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = if (language == AppLanguage.HINDI) "हिं/EN" else "EN/हिं",
              style = MaterialTheme.typography.labelMedium,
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
fun VastraSearchBar(
  query: String,
  onQueryChange: (String) -> Unit,
  placeholder: String,
  modifier: Modifier = Modifier,
  testTag: String = "search_input",
) {
  OutlinedTextField(
    value = query,
    onValueChange = onQueryChange,
    placeholder = {
      Text(
        text = placeholder,
        style = MaterialTheme.typography.bodyMedium,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    },
    leadingIcon = {
      Icon(
        imageVector = Icons.Outlined.Search,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    },
    trailingIcon = {
      if (query.isNotEmpty()) {
        IconButton(onClick = { onQueryChange("") }) {
          Icon(
            imageVector = Icons.Outlined.Clear,
            contentDescription = "Clear search",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    },
    singleLine = true,
    shape = RoundedCornerShape(14.dp),
    colors =
      OutlinedTextFieldDefaults.colors(
        focusedContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
      ),
    modifier = modifier.fillMaxWidth().testTag(testTag),
  )
}

@Composable
fun OrderStatusBadge(
  status: OrderStatus,
  strings: VastraStrings,
  language: AppLanguage,
  modifier: Modifier = Modifier,
) {
  val (bg, fg) =
    when (status) {
      OrderStatus.PENDING -> AmberContainer to AmberWarning
      OrderStatus.PACKED -> PlumContainer to PlumPacked
      OrderStatus.SHIPPED -> CobaltContainer to CobaltInfo
      OrderStatus.DELIVERED -> ForestContainer to ForestSuccess
      OrderStatus.CANCELLED -> CrimsonContainer to CrimsonDanger
    }

  Surface(
    color = bg,
    shape = RoundedCornerShape(999.dp),
    modifier = modifier,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
      Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(fg))
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = strings.orderStatusLabel(status, language),
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = fg,
      )
    }
  }
}

@Composable
fun ProductThumbnail(
  product: Product,
  contentDescription: String,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .clip(RoundedCornerShape(12.dp))
        .background(MaterialTheme.colorScheme.surfaceVariant),
  ) {
    when {
      !product.customImageUri.isNullOrBlank() -> {
        AsyncImage(
          model = Uri.parse(product.customImageUri),
          contentDescription = contentDescription,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
      }
      product.defaultImageRes != null -> {
        Image(
          painter = painterResource(id = product.defaultImageRes),
          contentDescription = contentDescription,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
      }
      else -> {
        Image(
          painter = painterResource(id = R.drawable.img_shirt_linen),
          contentDescription = contentDescription,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
      }
    }
  }
}

@Composable
fun SevenDaySalesChart(
  points: List<DailySalesPoint>,
  strings: VastraStrings,
  language: AppLanguage,
  modifier: Modifier = Modifier,
) {
  if (points.isEmpty()) return

  var selectedIndex by remember(points.size) { mutableIntStateOf(points.lastIndex) }
  val maxSales = (points.maxOfOrNull { it.salesInr } ?: 1).coerceAtLeast(1000)
  val weekTotal = points.sumOf { it.salesInr }
  val animProgress by
    animateFloatAsState(
      targetValue = 1f,
      animationSpec = tween(durationMillis = 550),
      label = "chart_anim",
    )

  val primary = MaterialTheme.colorScheme.primary
  val primarySoft = MaterialTheme.colorScheme.primaryContainer
  val gridColor = MaterialTheme.colorScheme.outlineVariant
  val surfaceColor = MaterialTheme.colorScheme.surface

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
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = strings.chartTitle7Days,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "${strings.chartTotalWeek}: ${formatInr(weekTotal)}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        val selected = points.getOrNull(selectedIndex)
        if (selected != null) {
          Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(10.dp),
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              horizontalAlignment = Alignment.End,
            ) {
              Text(
                text = selected.localizedDay(language),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
              )
              Text(
                text = formatInr(selected.salesInr),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      Canvas(
        modifier =
          Modifier.fillMaxWidth()
            .height(172.dp)
            .pointerInput(points) {
              detectTapGestures { offset ->
                val slotWidth = size.width.toFloat() / points.size.coerceAtLeast(1)
                val tapped = (offset.x / slotWidth).toInt().coerceIn(0, points.lastIndex)
                selectedIndex = tapped
              }
            }
      ) {
        val chartHeight = size.height - 12.dp.toPx()
        val topPad = 8.dp.toPx()
        val usableHeight = (chartHeight - topPad).coerceAtLeast(1f)
        val count = points.size
        val slotWidth = size.width / count
        val barWidth = (slotWidth * 0.44f).coerceAtMost(36.dp.toPx())

        // Horizontal subtle dashed guidelines
        val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
        for (i in 0..3) {
          val y = topPad + (usableHeight * i / 3f)
          drawLine(
            color = gridColor,
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = 1.dp.toPx(),
            pathEffect = dash,
          )
        }

        val linePath = Path()
        val centers = mutableListOf<Offset>()

        points.forEachIndexed { index, point ->
          val ratio = (point.salesInr.toFloat() / maxSales.toFloat()).coerceIn(0f, 1f)
          val barH = usableHeight * ratio * animProgress
          val left = index * slotWidth + (slotWidth - barWidth) / 2f
          val top = topPad + usableHeight - barH
          val isSelected = index == selectedIndex

          drawRoundRect(
            brush =
              if (isSelected) {
                Brush.verticalGradient(listOf(primary, primary.copy(alpha = 0.82f)))
              } else {
                Brush.verticalGradient(listOf(primary.copy(alpha = 0.45f), primarySoft))
              },
            topLeft = Offset(left, top),
            size = Size(barWidth, barH.coerceAtLeast(4.dp.toPx())),
            cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
          )

          val centerPoint = Offset(index * slotWidth + slotWidth / 2f, top)
          centers.add(centerPoint)
          if (index == 0) linePath.moveTo(centerPoint.x, centerPoint.y)
          else linePath.lineTo(centerPoint.x, centerPoint.y)
        }

        drawPath(
          path = linePath,
          color = primary.copy(alpha = 0.85f),
          style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
        )

        centers.forEachIndexed { index, c ->
          val isSel = index == selectedIndex
          drawCircle(
            color = surfaceColor,
            radius = if (isSel) 5.5.dp.toPx() else 3.5.dp.toPx(),
            center = c,
          )
          drawCircle(
            color = primary,
            radius = if (isSel) 4.dp.toPx() else 2.5.dp.toPx(),
            center = c,
          )
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      Row(modifier = Modifier.fillMaxWidth()) {
        points.forEachIndexed { index, point ->
          val isSelected = index == selectedIndex
          Box(
            modifier =
              Modifier.weight(1f)
                .clip(RoundedCornerShape(8.dp))
                .clickable { selectedIndex = index }
                .padding(vertical = 4.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = point.localizedDay(language),
              style = MaterialTheme.typography.labelSmall,
              fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
              color =
                if (isSelected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}

@Composable
fun SectionFilterChip(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(999.dp),
    color =
      if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
    border =
      BorderStroke(
        1.dp,
        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
      ),
    modifier = modifier,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color =
        if (selected) MaterialTheme.colorScheme.onPrimary
        else MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
    )
  }
}

fun parsePositiveInt(text: String, fallback: Int = 0): Int =
  text.filter { it.isDigit() }.toIntOrNull()?.coerceAtLeast(0) ?: fallback

fun formatCompactOrders(count: Int, lang: AppLanguage): String =
  if (lang == AppLanguage.HINDI) "$count ऑर्डर" else "$count orders"

fun roundPercent(value: Float): Int = value.roundToInt()
