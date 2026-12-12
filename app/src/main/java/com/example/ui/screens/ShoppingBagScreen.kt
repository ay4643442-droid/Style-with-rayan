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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.BoutiqueOrder
import com.example.data.model.CartItemWithProduct
import com.example.ui.components.BoutiqueProductImage
import com.example.ui.components.ColorSwatchDot
import com.example.ui.components.formatPrice
import com.example.ui.theme.AtelierEmerald
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShoppingBagScreen(
  cartItems: List<CartItemWithProduct>,
  orders: List<BoutiqueOrder>,
  latestConfirmedOrder: BoutiqueOrder?,
  onBrowseBoutique: () -> Unit,
  onUpdateQuantity: (Long, Int) -> Unit,
  onRemoveItem: (Long) -> Unit,
  onPlaceOrder: (String, String) -> Unit,
  onDismissConfirmation: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var showCheckoutSheet by remember { mutableStateOf(false) }

  val subtotal = remember(cartItems) { cartItems.sumOf { it.lineTotal } }
  val totalUnits = remember(cartItems) { cartItems.sumOf { it.quantity } }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Bottom,
        ) {
          Column {
            Text(
              text = stringResource(R.string.bag_title),
              style = MaterialTheme.typography.headlineMedium,
            )
            Text(
              text = "$totalUnits item${if (totalUnits == 1) "" else "s"} reserved",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Text(
            text = stringResource(R.string.brand_name),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      if (cartItems.isEmpty()) {
        item {
          Card(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 36.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Icon(
                imageVector = Icons.Outlined.ShoppingBag,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Spacer(modifier = Modifier.height(14.dp))
              Text(
                text = stringResource(R.string.bag_empty_title),
                style = MaterialTheme.typography.headlineSmall,
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = stringResource(R.string.bag_empty_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
              )
              Spacer(modifier = Modifier.height(20.dp))
              Button(
                onClick = onBrowseBoutique,
                modifier = Modifier.height(48.dp).testTag("bag_browse_button"),
                shape = RoundedCornerShape(10.dp),
              ) {
                Text(
                  text = stringResource(R.string.browse_boutique),
                  style = MaterialTheme.typography.labelLarge,
                )
              }
            }
          }
        }
      } else {
        items(cartItems, key = { it.cartItemId }) { item ->
          CartItemCard(
            item = item,
            onDecrease = { onUpdateQuantity(item.cartItemId, item.quantity - 1) },
            onIncrease = { onUpdateQuantity(item.cartItemId, item.quantity + 1) },
            onRemove = { onRemoveItem(item.cartItemId) },
          )
        }

        item {
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors =
              CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
              ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          ) {
            Column(
              modifier = Modifier.padding(20.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(
                  text = stringResource(R.string.subtotal_label),
                  style = MaterialTheme.typography.bodyLarge,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                  text = formatPrice(subtotal),
                  style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                )
              }
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(
                  text = stringResource(R.string.complimentary_shipping),
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                  text = stringResource(R.string.complimentary_value),
                  style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                  color = AtelierEmerald,
                )
              }
              HorizontalDivider(color = MaterialTheme.colorScheme.outline)
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = stringResource(R.string.total_label),
                  style = MaterialTheme.typography.titleLarge,
                )
                Text(
                  text = formatPrice(subtotal),
                  style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                )
              }
              Spacer(modifier = Modifier.height(6.dp))
              Button(
                onClick = { showCheckoutSheet = true },
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("bag_checkout_button"),
                shape = RoundedCornerShape(10.dp),
                colors =
                  ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                  ),
              ) {
                Text(
                  text = stringResource(R.string.proceed_checkout),
                  style = MaterialTheme.typography.labelLarge,
                )
              }
            }
          }
        }
      }

      if (orders.isNotEmpty()) {
        item {
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = stringResource(R.string.recent_orders_title).uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        items(orders, key = { it.id }) { order -> OrderHistoryCard(order = order) }
      }
    }
  }

  if (showCheckoutSheet) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var customerName by remember { mutableStateOf("") }
    var deliveryAddress by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
      onDismissRequest = { showCheckoutSheet = false },
      sheetState = sheetState,
      containerColor = MaterialTheme.colorScheme.surface,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Text(
          text = stringResource(R.string.checkout_title),
          style = MaterialTheme.typography.headlineSmall,
        )
        Text(
          text = "${stringResource(R.string.brand_name)} • Total ${formatPrice(subtotal)}",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        OutlinedTextField(
          value = customerName,
          onValueChange = {
            customerName = it
            validationError = null
          },
          label = { Text(stringResource(R.string.customer_name_label)) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("checkout_name_input"),
          shape = RoundedCornerShape(10.dp),
        )

        OutlinedTextField(
          value = deliveryAddress,
          onValueChange = {
            deliveryAddress = it
            validationError = null
          },
          label = { Text(stringResource(R.string.delivery_address_label)) },
          minLines = 2,
          maxLines = 4,
          modifier = Modifier.fillMaxWidth().testTag("checkout_address_input"),
          shape = RoundedCornerShape(10.dp),
        )

        if (validationError != null) {
          Text(
            text = validationError!!,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
          )
        }

        Button(
          onClick = {
            if (customerName.isBlank() || deliveryAddress.isBlank()) {
              validationError = "Please enter your name and delivery address."
            } else {
              onPlaceOrder(customerName, deliveryAddress)
              showCheckoutSheet = false
            }
          },
          modifier =
            Modifier.fillMaxWidth()
              .padding(bottom = 24.dp)
              .height(52.dp)
              .testTag("checkout_place_order_button"),
          shape = RoundedCornerShape(10.dp),
        ) {
          Text(
            text = "${stringResource(R.string.place_order)} • ${formatPrice(subtotal)}",
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }
    }
  }

  if (latestConfirmedOrder != null) {
    AlertDialog(
      onDismissRequest = onDismissConfirmation,
      icon = {
        Icon(
          imageVector = Icons.Outlined.CheckCircle,
          contentDescription = null,
          tint = AtelierEmerald,
          modifier = Modifier.size(36.dp),
        )
      },
      title = {
        Text(
          text = stringResource(R.string.order_confirmed_title),
          style = MaterialTheme.typography.headlineSmall,
        )
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "Thank you, ${latestConfirmedOrder.customerName}. Your STYLE WITH RAYAN selection is confirmed.",
            style = MaterialTheme.typography.bodyLarge,
          )
          Text(
            text = "Order Ref: ${latestConfirmedOrder.orderNumber}",
            style = MaterialTheme.typography.titleSmall,
          )
          Text(
            text = latestConfirmedOrder.itemsSummary,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      },
      confirmButton = {
        TextButton(onClick = onDismissConfirmation) {
          Text("Done", style = MaterialTheme.typography.labelLarge)
        }
      },
    )
  }
}

@Composable
private fun CartItemCard(
  item: CartItemWithProduct,
  onDecrease: () -> Unit,
  onIncrease: () -> Unit,
  onRemove: () -> Unit,
) {
  Card(
    modifier = Modifier.fillMaxWidth().testTag("cart_item_${item.cartItemId}"),
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(12.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      BoutiqueProductImage(
        imageSource = item.product.images.firstOrNull(),
        contentDescription = item.product.name,
        modifier = Modifier.width(84.dp).height(106.dp).clip(RoundedCornerShape(8.dp)),
      )

      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Top,
        ) {
          Text(
            text = item.product.name,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          IconButton(
            onClick = onRemove,
            modifier = Modifier.size(48.dp).testTag("cart_remove_${item.cartItemId}"),
          ) {
            Icon(
              imageVector = Icons.Outlined.DeleteOutline,
              contentDescription = "Remove ${item.product.name}",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          ColorSwatchDot(colorName = item.selectedColor, size = 12.dp)
          Text(
            text = "${item.selectedColor} • Size ${item.selectedSize}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.background,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              IconButton(
                onClick = onDecrease,
                modifier = Modifier.size(48.dp).testTag("cart_dec_${item.cartItemId}"),
              ) {
                Icon(
                  imageVector = Icons.Outlined.Remove,
                  contentDescription = "Decrease quantity",
                  modifier = Modifier.size(18.dp),
                )
              }
              Text(
                text = item.quantity.toString(),
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(horizontal = 4.dp),
              )
              IconButton(
                onClick = onIncrease,
                modifier = Modifier.size(48.dp).testTag("cart_inc_${item.cartItemId}"),
              ) {
                Icon(
                  imageVector = Icons.Outlined.Add,
                  contentDescription = "Increase quantity",
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          }

          Text(
            text = formatPrice(item.lineTotal),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          )
        }
      }
    }
  }
}

@Composable
private fun OrderHistoryCard(order: BoutiqueOrder) {
  val dateStr = remember(order.createdAt) {
    SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.getDefault()).format(Date(order.createdAt))
  }
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Outlined.ReceiptLong,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = MaterialTheme.colorScheme.primary,
          )
          Text(text = order.orderNumber, style = MaterialTheme.typography.titleSmall)
        }
        Text(
          text = formatPrice(order.totalAmount),
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        )
      }
      Text(
        text = "${order.customerName} • $dateStr",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = order.itemsSummary,
        style = MaterialTheme.typography.bodyMedium,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
