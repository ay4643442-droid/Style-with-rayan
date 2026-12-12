package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Product
import com.example.ui.components.AvailabilityBadge
import com.example.ui.components.BoutiqueProductImage
import com.example.ui.components.ColorSwatchDot
import com.example.ui.components.formatPrice
import com.example.ui.theme.AtelierBurgundy
import com.example.ui.theme.AtelierEmerald

@Composable
fun AdminDashboardScreen(
  products: List<Product>,
  onAddProductClick: () -> Unit,
  onEditProductClick: (Product) -> Unit,
  onToggleAvailability: (Product) -> Unit,
  onDeleteProduct: (Product) -> Unit,
  modifier: Modifier = Modifier,
) {
  var adminSearch by remember { mutableStateOf("") }
  var productPendingDelete by remember { mutableStateOf<Product?>(null) }

  val filteredProducts =
    remember(products, adminSearch) {
      val q = adminSearch.trim().lowercase()
      if (q.isEmpty()) products
      else
        products.filter {
          it.name.lowercase().contains(q) || it.category.lowercase().contains(q)
        }
    }

  val availableCount = remember(products) { products.count { it.isAvailable } }
  val soldOutCount = remember(products) { products.count { !it.isAvailable } }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 760.dp).fillMaxSize(),
      contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 96.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item(key = "admin_header") {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = stringResource(R.string.admin_title),
              style = MaterialTheme.typography.headlineMedium,
            )
            Text(
              text = "${stringResource(R.string.admin_subtitle)} • ${stringResource(R.string.brand_name)}",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Button(
            onClick = onAddProductClick,
            modifier = Modifier.height(48.dp).testTag("admin_add_product_top_button"),
            shape = RoundedCornerShape(10.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
              ),
          ) {
            Icon(
              imageVector = Icons.Outlined.Add,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = stringResource(R.string.add_product),
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }
      }

      item(key = "admin_stats") {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          AdminMetricCard(
            label = "Total Pieces",
            value = products.size.toString(),
            modifier = Modifier.weight(1f),
          )
          AdminMetricCard(
            label = "Available",
            value = availableCount.toString(),
            accentColor = AtelierEmerald,
            modifier = Modifier.weight(1f),
          )
          AdminMetricCard(
            label = "Sold Out",
            value = soldOutCount.toString(),
            accentColor = AtelierBurgundy,
            modifier = Modifier.weight(1f),
          )
        }
      }

      item(key = "admin_search") {
        OutlinedTextField(
          value = adminSearch,
          onValueChange = { adminSearch = it },
          modifier = Modifier.fillMaxWidth().testTag("admin_search_input"),
          placeholder = { Text("Filter inventory by name or category…") },
          leadingIcon = {
            Icon(imageVector = Icons.Outlined.Search, contentDescription = "Filter inventory")
          },
          singleLine = true,
          shape = RoundedCornerShape(10.dp),
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedContainerColor = MaterialTheme.colorScheme.surface,
              unfocusedContainerColor = MaterialTheme.colorScheme.surface,
              focusedBorderColor = MaterialTheme.colorScheme.primary,
              unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            ),
        )
      }

      if (filteredProducts.isEmpty()) {
        item(key = "admin_empty") {
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(28.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Icon(
                imageVector = Icons.Outlined.Checkroom,
                contentDescription = null,
                modifier = Modifier.size(44.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Spacer(modifier = Modifier.height(10.dp))
              Text(
                text = "No Garments Yet",
                style = MaterialTheme.typography.titleLarge,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = "Tap Add Product to publish new pieces directly to STYLE WITH RAYAN.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      } else {
        items(filteredProducts, key = { it.id }) { product ->
          AdminProductCard(
            product = product,
            onToggleAvailability = { onToggleAvailability(product) },
            onEdit = { onEditProductClick(product) },
            onDelete = { productPendingDelete = product },
          )
        }
      }
    }

    FloatingActionButton(
      onClick = onAddProductClick,
      modifier =
        Modifier.align(Alignment.BottomEnd)
          .padding(20.dp)
          .testTag("admin_fab_add_product"),
      containerColor = MaterialTheme.colorScheme.primary,
      contentColor = MaterialTheme.colorScheme.onPrimary,
    ) {
      Icon(
        imageVector = Icons.Outlined.Add,
        contentDescription = stringResource(R.string.add_product),
      )
    }
  }

  val pending = productPendingDelete
  if (pending != null) {
    AlertDialog(
      onDismissRequest = { productPendingDelete = null },
      title = {
        Text(
          text = stringResource(R.string.confirm_delete_title),
          style = MaterialTheme.typography.headlineSmall,
        )
      },
      text = {
        Text(
          text = "\"${pending.name}\" — ${stringResource(R.string.confirm_delete_body)}",
          style = MaterialTheme.typography.bodyLarge,
        )
      },
      confirmButton = {
        TextButton(
          onClick = {
            onDeleteProduct(pending)
            productPendingDelete = null
          },
          modifier = Modifier.testTag("confirm_delete_button"),
        ) {
          Text(
            text = stringResource(R.string.delete),
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.labelLarge,
          )
        }
      },
      dismissButton = {
        TextButton(onClick = { productPendingDelete = null }) {
          Text(stringResource(R.string.cancel), style = MaterialTheme.typography.labelLarge)
        }
      },
    )
  }
}

@Composable
private fun AdminMetricCard(
  label: String,
  value: String,
  modifier: Modifier = Modifier,
  accentColor: Color = MaterialTheme.colorScheme.onSurface,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(12.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
  ) {
    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp)) {
      Text(
        text = value,
        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
        color = accentColor,
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun AdminProductCard(
  product: Product,
  onToggleAvailability: () -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
) {
  Card(
    modifier = Modifier.fillMaxWidth().testTag("admin_product_card_${product.id}"),
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
      ) {
        BoutiqueProductImage(
          imageSource = product.images.firstOrNull(),
          contentDescription = product.name,
          modifier = Modifier.width(82.dp).height(104.dp).clip(RoundedCornerShape(8.dp)),
        )

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = product.category.uppercase(),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            AvailabilityBadge(isAvailable = product.isAvailable)
          }

          Text(
            text = product.name,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )

          Text(
            text = formatPrice(product.price),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          )

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            product.colors.take(4).forEach { colorName ->
              ColorSwatchDot(colorName = colorName, size = 11.dp)
            }
            if (product.sizes.isNotEmpty()) {
              Text(
                text = "• ${product.sizes.joinToString("/")}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }

          Text(
            text = "${product.images.size} photo${if (product.images.size == 1) "" else "s"}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outline)

      // Quick Availability Toggle + Edit & Delete Controls (all >= 48dp touch targets)
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Switch(
            checked = product.isAvailable,
            onCheckedChange = { onToggleAvailability() },
            modifier = Modifier.testTag("admin_toggle_avail_${product.id}"),
            colors =
              SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = AtelierEmerald,
              ),
          )
          Text(
            text =
              if (product.isAvailable) stringResource(R.string.available_label)
              else stringResource(R.string.sold_out_label),
            style = MaterialTheme.typography.labelLarge,
          )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedButton(
            onClick = onEdit,
            modifier = Modifier.height(48.dp).testTag("admin_edit_${product.id}"),
            shape = RoundedCornerShape(8.dp),
            contentPadding = PaddingValues(horizontal = 12.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.Edit,
              contentDescription = "Edit ${product.name}",
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text("Edit", style = MaterialTheme.typography.labelLarge)
          }
          OutlinedButton(
            onClick = onDelete,
            modifier = Modifier.height(48.dp).testTag("admin_delete_${product.id}"),
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
            contentPadding = PaddingValues(horizontal = 12.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.DeleteOutline,
              contentDescription = "Delete ${product.name}",
              tint = MaterialTheme.colorScheme.error,
              modifier = Modifier.size(16.dp),
            )
          }
        }
      }
    }
  }
}
