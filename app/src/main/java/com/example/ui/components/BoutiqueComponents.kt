package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.ImageStorageHelper
import com.example.data.model.BoutiqueCatalogOptions
import com.example.ui.theme.AtelierBurgundy
import com.example.ui.theme.AtelierEmerald
import java.io.File
import java.text.NumberFormat
import java.util.Locale

fun formatPrice(amount: Double): String {
  val format = NumberFormat.getCurrencyInstance(Locale.US)
  format.maximumFractionDigits = if (amount % 1.0 == 0.0) 0 else 2
  return format.format(amount)
}

@Composable
fun BoutiqueBrandHeader(
  cartItemCount: Int,
  onBagClick: () -> Unit,
  modifier: Modifier = Modifier,
  subtitleOverride: String? = null,
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    color = MaterialTheme.colorScheme.background,
  ) {
    Column(modifier = Modifier.statusBarsPadding().fillMaxWidth()) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = stringResource(R.string.brand_name),
            style = MaterialTheme.typography.headlineSmall.copy(letterSpacing = 2.4.sp),
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = subtitleOverride ?: stringResource(R.string.brand_tagline),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        IconButton(
          onClick = onBagClick,
          modifier = Modifier.size(48.dp).testTag("header_bag_button"),
        ) {
          BadgedBox(
            badge = {
              if (cartItemCount > 0) {
                Badge(
                  containerColor = MaterialTheme.colorScheme.primary,
                  contentColor = MaterialTheme.colorScheme.onPrimary,
                ) {
                  Text(text = cartItemCount.toString())
                }
              }
            }
          ) {
            Icon(
              imageVector = Icons.Outlined.ShoppingBag,
              contentDescription = stringResource(R.string.nav_bag),
              tint = MaterialTheme.colorScheme.onBackground,
            )
          }
        }
      }
      HorizontalDivider(color = MaterialTheme.colorScheme.outline, thickness = 1.dp)
    }
  }
}

@Composable
fun BoutiqueProductImage(
  imageSource: String?,
  contentDescription: String?,
  modifier: Modifier = Modifier,
  contentScale: ContentScale = ContentScale.Crop,
) {
  val drawableRes = imageSource?.let { ImageStorageHelper.resolveDrawableRes(it) }
  Box(
    modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant),
    contentAlignment = Alignment.Center,
  ) {
    when {
      drawableRes != null -> {
        Image(
          painter = painterResource(id = drawableRes),
          contentDescription = contentDescription,
          modifier = Modifier.fillMaxSize(),
          contentScale = contentScale,
        )
      }
      !imageSource.isNullOrBlank() -> {
        val model: Any =
          if (imageSource.startsWith("/")) File(imageSource) else imageSource
        AsyncImage(
          model = model,
          contentDescription = contentDescription,
          modifier = Modifier.fillMaxSize(),
          contentScale = contentScale,
        )
      }
      else -> {
        Icon(
          imageVector = Icons.Outlined.Checkroom,
          contentDescription = contentDescription,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(36.dp),
        )
      }
    }
  }
}

@Composable
fun AvailabilityBadge(
  isAvailable: Boolean,
  modifier: Modifier = Modifier,
) {
  val bgColor =
    if (isAvailable) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.94f)
    else MaterialTheme.colorScheme.primary.copy(alpha = 0.90f)
  val textColor =
    if (isAvailable) AtelierEmerald else MaterialTheme.colorScheme.onPrimary
  val label =
    if (isAvailable) stringResource(R.string.available_label).uppercase()
    else stringResource(R.string.sold_out_label).uppercase()

  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(4.dp),
    color = bgColor,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      Box(
        modifier =
          Modifier.size(6.dp)
            .clip(CircleShape)
            .background(if (isAvailable) AtelierEmerald else AtelierBurgundy)
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
        color = textColor,
      )
    }
  }
}

@Composable
fun ColorSwatchDot(
  colorName: String,
  size: Dp = 14.dp,
  selected: Boolean = false,
  onClick: (() -> Unit)? = null,
) {
  val swatchColor = BoutiqueCatalogOptions.colorSwatchForName(colorName)
  val borderColor =
    if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline

  Box(
    modifier =
      Modifier.size(if (selected) size + 6.dp else size)
        .clip(CircleShape)
        .border(if (selected) 2.dp else 1.dp, borderColor, CircleShape)
        .padding(if (selected) 3.dp else 0.dp)
        .clip(CircleShape)
        .background(swatchColor)
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
  )
}

@Composable
fun BrandFooterBlock(modifier: Modifier = Modifier) {
  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .background(MaterialTheme.colorScheme.primary)
        .padding(horizontal = 24.dp, vertical = 28.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      text = stringResource(R.string.brand_name),
      style = MaterialTheme.typography.titleLarge.copy(letterSpacing = 3.sp),
      color = MaterialTheme.colorScheme.onPrimary,
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = stringResource(R.string.brand_tagline),
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f),
    )
    Spacer(modifier = Modifier.height(14.dp))
    HorizontalDivider(
      color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.16f),
      modifier = Modifier.width(120.dp),
    )
    Spacer(modifier = Modifier.height(12.dp))
    Text(
      text = stringResource(R.string.brand_atelier_subtitle),
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.62f),
    )
  }
}
