package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.BoutiqueCatalogOptions
import com.example.data.model.Product
import com.example.ui.components.AvailabilityBadge
import com.example.ui.components.BoutiqueProductImage
import com.example.ui.components.BrandFooterBlock
import com.example.ui.components.ColorSwatchDot
import com.example.ui.components.formatPrice
import com.example.ui.viewmodel.CatalogUiState
import kotlinx.coroutines.launch

@Composable
fun StorefrontScreen(
  uiState: CatalogUiState,
  onSearchQueryChange: (String) -> Unit,
  onCategorySelect: (String) -> Unit,
  onToggleOnlyAvailable: () -> Unit,
  onProductClick: (Product) -> Unit,
  modifier: Modifier = Modifier,
) {
  val listState = androidx.compose.foundation.lazy.rememberLazyListState()
  val scope = rememberCoroutineScope()

  when (uiState) {
    is CatalogUiState.Loading -> {
      Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
      }
    }
    is CatalogUiState.Ready -> {
      val categories = remember { listOf("All") + BoutiqueCatalogOptions.categories }

      BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val columns = if (maxWidth >= 700.dp) 3 else 2
        val productRows = remember(uiState.filteredProducts, columns) {
          uiState.filteredProducts.chunked(columns)
        }

        LazyColumn(
          state = listState,
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(bottom = 24.dp),
        ) {
          item(key = "hero_banner") {
            LuxuryHeroBanner(
              onExploreClick = {
                scope.launch { listState.animateScrollToItem(2) }
              }
            )
          }

          item(key = "search_and_filters") {
            Column(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchQueryChange,
                modifier = Modifier.fillMaxWidth().testTag("store_search_input"),
                placeholder = {
                  Text(
                    text = stringResource(R.string.search_placeholder),
                    style = MaterialTheme.typography.bodyMedium,
                  )
                },
                leadingIcon = {
                  Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = "Search garments",
                  )
                },
                trailingIcon = {
                  if (uiState.searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                      Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Clear search",
                      )
                    }
                  }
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

              LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                item {
                  FilterChip(
                    selected = uiState.onlyAvailable,
                    onClick = onToggleOnlyAvailable,
                    label = { Text("In Stock Only", style = MaterialTheme.typography.labelLarge) },
                    leadingIcon = {
                      Icon(
                        imageVector = Icons.Outlined.Tune,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                      )
                    },
                    modifier = Modifier.testTag("filter_in_stock"),
                    colors =
                      FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
                      ),
                  )
                }
                items(categories) { category ->
                  val selected = uiState.selectedCategory == category
                  FilterChip(
                    selected = selected,
                    onClick = { onCategorySelect(category) },
                    label = { Text(category, style = MaterialTheme.typography.labelLarge) },
                    modifier = Modifier.testTag("category_chip_${category.lowercase()}"),
                    colors =
                      FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                      ),
                  )
                }
              }
            }
          }

          item(key = "catalog_header") {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text =
                  if (uiState.selectedCategory == "All") "CURATED COLLECTION"
                  else uiState.selectedCategory.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(
                text = "${uiState.filteredProducts.size} pieces",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Spacer(modifier = Modifier.height(8.dp))
          }

          if (uiState.filteredProducts.isEmpty()) {
            item(key = "empty_catalog") {
              Column(
                modifier =
                  Modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 48.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                Icon(
                  imageVector = Icons.Outlined.Checkroom,
                  contentDescription = null,
                  modifier = Modifier.size(48.dp),
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                  text = stringResource(R.string.empty_store_title),
                  style = MaterialTheme.typography.headlineSmall,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = stringResource(R.string.empty_store_subtitle),
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          } else {
            items(productRows, key = { row -> row.joinToString("-") { it.id.toString() } }) { row ->
              Row(
                modifier =
                  Modifier.fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
              ) {
                row.forEach { product ->
                  StoreProductCard(
                    product = product,
                    onClick = { onProductClick(product) },
                    modifier = Modifier.weight(1f),
                  )
                }
                repeat(columns - row.size) {
                  Spacer(modifier = Modifier.weight(1f))
                }
              }
            }
          }

          item(key = "brand_footer") {
            Spacer(modifier = Modifier.height(24.dp))
            BrandFooterBlock()
          }
        }
      }
    }
  }
}

@Composable
private fun LuxuryHeroBanner(onExploreClick: () -> Unit) {
  Box(
    modifier =
      Modifier.fillMaxWidth()
        .height(260.dp)
        .clickable(onClick = onExploreClick)
        .testTag("hero_banner")
  ) {
    Image(
      painter = painterResource(id = R.drawable.img_hero_atelier_1797085509645),
      contentDescription = "STYLE WITH RAYAN Autumn Winter Lookbook",
      modifier = Modifier.fillMaxSize(),
      contentScale = ContentScale.Crop,
    )
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(
            Brush.verticalGradient(
              colors =
                listOf(
                  Color.Black.copy(alpha = 0.15f),
                  Color.Black.copy(alpha = 0.72f),
                )
            )
          )
    )
    Column(
      modifier =
        Modifier.align(Alignment.BottomStart)
          .padding(horizontal = 24.dp, vertical = 22.dp)
          .widthIn(max = 520.dp)
    ) {
      Text(
        text = stringResource(R.string.hero_eyebrow),
        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.8.sp),
        color = Color(0xFFEBE3D7),
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = stringResource(R.string.hero_title),
        style = MaterialTheme.typography.displaySmall,
        color = Color.White,
      )
      Spacer(modifier = Modifier.height(12.dp))
      Surface(
        shape = RoundedCornerShape(6.dp),
        color = Color(0xFFEBE3D7),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = stringResource(R.string.hero_cta).uppercase(),
            style = MaterialTheme.typography.labelLarge,
            color = Color(0xFF0E0E0E),
          )
          Icon(
            imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
            contentDescription = null,
            tint = Color(0xFF0E0E0E),
            modifier = Modifier.size(16.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun StoreProductCard(
  product: Product,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier.testTag("store_product_card_${product.id}"),
    onClick = onClick,
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
  ) {
    Column {
      Box(modifier = Modifier.fillMaxWidth().aspectRatio(0.78f)) {
        BoutiqueProductImage(
          imageSource = product.images.firstOrNull(),
          contentDescription = product.name,
          modifier = Modifier.fillMaxSize(),
        )
        AvailabilityBadge(
          isAvailable = product.isAvailable,
          modifier = Modifier.align(Alignment.TopStart).padding(10.dp),
        )
        if (product.images.size > 1) {
          Surface(
            modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp),
            shape = RoundedCornerShape(4.dp),
            color = Color.Black.copy(alpha = 0.65f),
          ) {
            Text(
              text = "1/${product.images.size}",
              style = MaterialTheme.typography.labelSmall,
              color = Color.White,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            )
          }
        }
      }

      Column(modifier = Modifier.padding(12.dp)) {
        Text(
          text = product.category.uppercase(),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = product.name,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = formatPrice(product.price),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
          )
          Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            product.colors.take(3).forEach { colorName ->
              ColorSwatchDot(colorName = colorName, size = 11.dp)
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailBottomSheet(
  product: Product,
  onDismiss: () -> Unit,
  onAddToBag: (Product, String, String) -> Unit,
) {
  BackHandler(onBack = onDismiss)
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  var selectedColor by remember(product.id, product.colors) {
    mutableStateOf(product.colors.firstOrNull() ?: "Obsidian Black")
  }
  var selectedSize by remember(product.id, product.sizes) {
    mutableStateOf(product.sizes.firstOrNull() ?: "One Size")
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
    contentColor = MaterialTheme.colorScheme.onSurface,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(bottom = 28.dp)
    ) {
      // Multi-image swipeable gallery
      val images = product.images.ifEmpty { listOf("") }
      val pagerState = rememberPagerState(pageCount = { images.size })
      Box(modifier = Modifier.fillMaxWidth().height(360.dp)) {
        HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
          BoutiqueProductImage(
            imageSource = images[page],
            contentDescription = "${product.name} photo ${page + 1}",
            modifier = Modifier.fillMaxSize(),
          )
        }
        AvailabilityBadge(
          isAvailable = product.isAvailable,
          modifier = Modifier.align(Alignment.TopStart).padding(16.dp),
        )
        if (images.size > 1) {
          Row(
            modifier =
              Modifier.align(Alignment.BottomCenter)
                .padding(bottom = 12.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.Black.copy(alpha = 0.45f))
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            repeat(images.size) { index ->
              Box(
                modifier =
                  Modifier.size(if (pagerState.currentPage == index) 8.dp else 6.dp)
                    .clip(CircleShape)
                    .background(
                      if (pagerState.currentPage == index) Color.White
                      else Color.White.copy(alpha = 0.45f)
                    )
              )
            }
          }
        }
      }

      Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Top,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "${stringResource(R.string.brand_name)} • ${product.category.uppercase()}",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = product.name,
              style = MaterialTheme.typography.headlineMedium,
            )
          }
          Spacer(modifier = Modifier.width(12.dp))
          Text(
            text = formatPrice(product.price),
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
          )
        }

        Spacer(modifier = Modifier.height(14.dp))
        Text(
          text = product.description.ifBlank { "Curated luxury garment from STYLE WITH RAYAN." },
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        if (product.colors.isNotEmpty()) {
          Spacer(modifier = Modifier.height(20.dp))
          Text(
            text = "${stringResource(R.string.select_color)}: $selectedColor",
            style = MaterialTheme.typography.titleSmall,
          )
          Spacer(modifier = Modifier.height(10.dp))
          LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(product.colors) { color ->
              val isSelected = color == selectedColor
              Surface(
                onClick = { selectedColor = color },
                shape = RoundedCornerShape(8.dp),
                color =
                  if (isSelected) MaterialTheme.colorScheme.primaryContainer
                  else MaterialTheme.colorScheme.surface,
                border =
                  BorderStroke(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color =
                      if (isSelected) MaterialTheme.colorScheme.primary
                      else MaterialTheme.colorScheme.outline,
                  ),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  ColorSwatchDot(colorName = color, size = 14.dp)
                  Text(text = color, style = MaterialTheme.typography.bodyMedium)
                }
              }
            }
          }
        }

        if (product.sizes.isNotEmpty()) {
          Spacer(modifier = Modifier.height(18.dp))
          Text(
            text = "${stringResource(R.string.select_size)}: $selectedSize",
            style = MaterialTheme.typography.titleSmall,
          )
          Spacer(modifier = Modifier.height(10.dp))
          LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(product.sizes) { size ->
              val isSelected = size == selectedSize
              Surface(
                onClick = { selectedSize = size },
                shape = RoundedCornerShape(8.dp),
                color =
                  if (isSelected) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.surface,
                border =
                  BorderStroke(
                    1.dp,
                    if (isSelected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.outline,
                  ),
              ) {
                Text(
                  text = size,
                  style = MaterialTheme.typography.labelLarge,
                  color =
                    if (isSelected) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
                )
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(24.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
        Spacer(modifier = Modifier.height(18.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          OutlinedButton(
            onClick = onDismiss,
            modifier = Modifier.height(52.dp).weight(0.35f),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            Text("Close", style = MaterialTheme.typography.labelLarge)
          }

          Button(
            onClick = {
              onAddToBag(product, selectedColor, selectedSize)
              onDismiss()
            },
            enabled = product.isAvailable,
            modifier = Modifier.height(52.dp).weight(0.65f).testTag("detail_add_to_bag_button"),
            shape = RoundedCornerShape(10.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
              ),
          ) {
            Text(
              text =
                if (product.isAvailable)
                  "${stringResource(R.string.add_to_bag)} • ${formatPrice(product.price)}"
                else stringResource(R.string.sold_out_label).uppercase(),
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }
      }
    }
  }
}
