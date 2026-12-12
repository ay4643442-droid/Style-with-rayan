package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.BoutiqueCatalogOptions
import com.example.data.model.Product
import com.example.ui.components.BoutiqueProductImage
import com.example.ui.components.ColorSwatchDot
import com.example.ui.theme.AtelierEmerald

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProductEditorScreen(
  initialProduct: Product?,
  isImportingImages: Boolean,
  onImportGalleryUris: (List<Uri>, (List<String>) -> Unit) -> Unit,
  onSaveProduct: (Product) -> Unit,
  onClose: () -> Unit,
) {
  BackHandler(onBack = onClose)

  val isEditMode = initialProduct != null
  var name by remember(initialProduct) { mutableStateOf(initialProduct?.name ?: "") }
  var description by remember(initialProduct) { mutableStateOf(initialProduct?.description ?: "") }
  var priceText by remember(initialProduct) {
    mutableStateOf(
      initialProduct?.price?.let {
        if (it % 1.0 == 0.0) it.toInt().toString() else it.toString()
      } ?: ""
    )
  }
  var category by remember(initialProduct) {
    mutableStateOf(initialProduct?.category ?: BoutiqueCatalogOptions.categories.first())
  }
  var images by remember(initialProduct) { mutableStateOf(initialProduct?.images ?: emptyList()) }
  var selectedColors by remember(initialProduct) {
    mutableStateOf(initialProduct?.colors ?: listOf("Obsidian Black", "Soft Beige"))
  }
  var selectedSizes by remember(initialProduct) {
    mutableStateOf(initialProduct?.sizes ?: listOf("S", "M", "L"))
  }
  var isAvailable by remember(initialProduct) {
    mutableStateOf(initialProduct?.isAvailable ?: true)
  }

  var customColorInput by remember { mutableStateOf("") }
  var customSizeInput by remember { mutableStateOf("") }
  var validationError by remember { mutableStateOf<String?>(null) }

  val multiPhotoPicker =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 8)
    ) { uris ->
      if (uris.isNotEmpty()) {
        onImportGalleryUris(uris) { savedPaths ->
          images = images + savedPaths
        }
      }
    }

  Surface(
    modifier = Modifier.fillMaxSize(),
    color = MaterialTheme.colorScheme.background,
  ) {
    Column(modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
      // Sticky Top Bar
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = onClose,
            modifier = Modifier.size(48.dp).testTag("editor_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
              contentDescription = "Back to Admin Dashboard",
            )
          }
          Column {
            Text(
              text =
                if (isEditMode) stringResource(R.string.edit_product)
                else stringResource(R.string.add_product),
              style = MaterialTheme.typography.titleLarge,
            )
            Text(
              text = stringResource(R.string.brand_name),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outline)

      Box(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        contentAlignment = Alignment.TopCenter,
      ) {
        Column(
          modifier =
            Modifier.widthIn(max = 680.dp)
              .fillMaxSize()
              .verticalScroll(rememberScrollState())
              .imePadding()
              .padding(horizontal = 20.dp, vertical = 18.dp),
          verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
          // 1. Product Images Section (Phone Gallery Upload + Multiple Photos)
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column {
                Text(
                  text = "Product Photos (${images.size})",
                  style = MaterialTheme.typography.titleMedium,
                )
                Text(
                  text = "Upload multiple photos directly from your phone gallery",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              if (isImportingImages) {
                CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
              }
            }

            if (images.isNotEmpty()) {
              LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 4.dp),
              ) {
                itemsIndexed(images) { index, path ->
                  Box(
                    modifier =
                      Modifier.width(124.dp)
                        .height(156.dp)
                        .clip(RoundedCornerShape(10.dp))
                  ) {
                    BoutiqueProductImage(
                      imageSource = path,
                      contentDescription = "Product image ${index + 1}",
                      modifier = Modifier.fillMaxSize(),
                    )
                    // Remove button
                    IconButton(
                      onClick = { images = images.filterIndexed { i, _ -> i != index } },
                      modifier =
                        Modifier.align(Alignment.TopEnd)
                          .padding(4.dp)
                          .size(32.dp)
                          .clip(CircleShape)
                          .background(Color.Black.copy(alpha = 0.65f)),
                    ) {
                      Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Remove photo",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp),
                      )
                    }
                    // Cover badge or Set Cover tap
                    Surface(
                      modifier =
                        Modifier.align(Alignment.BottomStart)
                          .padding(6.dp)
                          .clickable {
                            if (index > 0) {
                              val mutable = images.toMutableList()
                              val picked = mutable.removeAt(index)
                              mutable.add(0, picked)
                              images = mutable
                            }
                          },
                      shape = RoundedCornerShape(4.dp),
                      color =
                        if (index == 0) MaterialTheme.colorScheme.primary
                        else Color.Black.copy(alpha = 0.6f),
                    ) {
                      Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                      ) {
                        if (index == 0) {
                          Icon(
                            imageVector = Icons.Outlined.Star,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(11.dp),
                          )
                        }
                        Text(
                          text = if (index == 0) "COVER" else "SET COVER",
                          style = MaterialTheme.typography.labelSmall,
                          color = Color.White,
                        )
                      }
                    }
                  }
                }
              }
            }

            OutlinedButton(
              onClick = {
                multiPhotoPicker.launch(
                  PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
              },
              modifier = Modifier.fillMaxWidth().height(50.dp).testTag("editor_upload_photos_button"),
              shape = RoundedCornerShape(10.dp),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
            ) {
              Icon(
                imageVector = Icons.Outlined.AddPhotoAlternate,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text =
                  if (images.isEmpty()) stringResource(R.string.upload_photos)
                  else stringResource(R.string.add_more_photos),
                style = MaterialTheme.typography.labelLarge,
              )
            }
          }

          // 2. Name, Price & Description
          OutlinedTextField(
            value = name,
            onValueChange = {
              name = it
              validationError = null
            },
            label = { Text("Product Name *") },
            placeholder = { Text("e.g. Tailored Linen Trench") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("editor_name_input"),
            shape = RoundedCornerShape(10.dp),
          )

          OutlinedTextField(
            value = priceText,
            onValueChange = { input ->
              val cleaned = input.filter { it.isDigit() || it == '.' }
              if (cleaned.count { it == '.' } <= 1) {
                priceText = cleaned
                validationError = null
              }
            },
            label = { Text("Price (USD) *") },
            placeholder = { Text("e.g. 420") },
            prefix = { Text("$") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth().testTag("editor_price_input"),
            shape = RoundedCornerShape(10.dp),
          )

          OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Description & Fabric Details") },
            placeholder = { Text("Describe silhouette, craftsmanship, and fabric…") },
            minLines = 3,
            maxLines = 6,
            modifier = Modifier.fillMaxWidth().testTag("editor_description_input"),
            shape = RoundedCornerShape(10.dp),
          )

          // 3. Category Selection
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = "Category", style = MaterialTheme.typography.titleMedium)
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              BoutiqueCatalogOptions.categories.forEach { cat ->
                FilterChip(
                  selected = category == cat,
                  onClick = { category = cat },
                  label = { Text(cat) },
                  colors =
                    FilterChipDefaults.filterChipColors(
                      selectedContainerColor = MaterialTheme.colorScheme.primary,
                      selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                )
              }
            }
          }

          // 4. Available Colors
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
              text = "Available Colors (${selectedColors.size})",
              style = MaterialTheme.typography.titleMedium,
            )
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              val allDisplayColors =
                (BoutiqueCatalogOptions.presetColors.map { it.first } + selectedColors).distinct()
              allDisplayColors.forEach { colorName ->
                val isSelected = selectedColors.any { it.equals(colorName, ignoreCase = true) }
                FilterChip(
                  selected = isSelected,
                  onClick = {
                    selectedColors =
                      if (isSelected) selectedColors.filterNot { it.equals(colorName, ignoreCase = true) }
                      else selectedColors + colorName
                  },
                  leadingIcon = { ColorSwatchDot(colorName = colorName, size = 12.dp) },
                  trailingIcon =
                    if (isSelected) {
                      {
                        Icon(
                          imageVector = Icons.Outlined.Check,
                          contentDescription = null,
                          modifier = Modifier.size(14.dp),
                        )
                      }
                    } else null,
                  label = { Text(colorName) },
                  colors =
                    FilterChipDefaults.filterChipColors(
                      selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                      selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                )
              }
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              OutlinedTextField(
                value = customColorInput,
                onValueChange = { customColorInput = it },
                label = { Text("Add custom color") },
                placeholder = { Text("e.g. Pearl White") },
                singleLine = true,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
              )
              OutlinedButton(
                onClick = {
                  val trimmed = customColorInput.trim()
                  if (trimmed.isNotEmpty() && selectedColors.none { it.equals(trimmed, true) }) {
                    selectedColors = selectedColors + trimmed
                    customColorInput = ""
                  }
                },
                modifier = Modifier.height(52.dp),
                shape = RoundedCornerShape(10.dp),
              ) {
                Icon(imageVector = Icons.Outlined.Add, contentDescription = "Add color")
              }
            }
          }

          // 5. Available Sizes
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
              text = "Available Sizes (${selectedSizes.size})",
              style = MaterialTheme.typography.titleMedium,
            )
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              val allDisplaySizes = (BoutiqueCatalogOptions.standardSizes + selectedSizes).distinct()
              allDisplaySizes.forEach { size ->
                val isSelected = selectedSizes.any { it.equals(size, ignoreCase = true) }
                FilterChip(
                  selected = isSelected,
                  onClick = {
                    selectedSizes =
                      if (isSelected) selectedSizes.filterNot { it.equals(size, ignoreCase = true) }
                      else selectedSizes + size
                  },
                  label = { Text(size, fontWeight = FontWeight.SemiBold) },
                  colors =
                    FilterChipDefaults.filterChipColors(
                      selectedContainerColor = MaterialTheme.colorScheme.primary,
                      selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                )
              }
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              OutlinedTextField(
                value = customSizeInput,
                onValueChange = { customSizeInput = it },
                label = { Text("Add custom size") },
                placeholder = { Text("e.g. EU 38") },
                singleLine = true,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
              )
              OutlinedButton(
                onClick = {
                  val trimmed = customSizeInput.trim()
                  if (trimmed.isNotEmpty() && selectedSizes.none { it.equals(trimmed, true) }) {
                    selectedSizes = selectedSizes + trimmed
                    customSizeInput = ""
                  }
                },
                modifier = Modifier.height(52.dp),
                shape = RoundedCornerShape(10.dp),
              ) {
                Icon(imageVector = Icons.Outlined.Add, contentDescription = "Add size")
              }
            }
          }

          // 6. Availability Status (Available vs Sold Out)
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text =
                    if (isAvailable) "Status: Available in Store"
                    else "Status: Marked Sold Out",
                  style = MaterialTheme.typography.titleMedium,
                )
                Text(
                  text =
                    if (isAvailable) "Customers can view and add this piece to their bag"
                    else "Displayed as Sold Out in the public store",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Switch(
                checked = isAvailable,
                onCheckedChange = { isAvailable = it },
                modifier = Modifier.testTag("editor_availability_switch"),
                colors =
                  SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = AtelierEmerald,
                  ),
              )
            }
          }

          if (validationError != null) {
            Text(
              text = validationError!!,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.error,
            )
          }

          Spacer(modifier = Modifier.height(8.dp))
        }
      }

      // Sticky Bottom Save Bar (Mobile-Friendly)
      HorizontalDivider(color = MaterialTheme.colorScheme.outline)
      Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          OutlinedButton(
            onClick = onClose,
            modifier = Modifier.height(52.dp).weight(0.35f),
            shape = RoundedCornerShape(10.dp),
          ) {
            Text(stringResource(R.string.cancel), style = MaterialTheme.typography.labelLarge)
          }
          Button(
            onClick = {
              val parsedPrice = priceText.toDoubleOrNull()
              when {
                name.isBlank() -> validationError = "Please enter a product name."
                parsedPrice == null || parsedPrice <= 0.0 ->
                  validationError = "Please enter a valid price greater than 0."
                else -> {
                  val finalColors =
                    selectedColors.ifEmpty { listOf("Obsidian Black") }
                  val finalSizes =
                    selectedSizes.ifEmpty { listOf("One Size") }
                  onSaveProduct(
                    Product(
                      id = initialProduct?.id ?: 0L,
                      name = name.trim(),
                      description = description.trim(),
                      price = parsedPrice,
                      category = category,
                      images = images,
                      colors = finalColors,
                      sizes = finalSizes,
                      isAvailable = isAvailable,
                      createdAt = initialProduct?.createdAt ?: System.currentTimeMillis(),
                      updatedAt = System.currentTimeMillis(),
                    )
                  )
                }
              }
            },
            modifier = Modifier.height(52.dp).weight(0.65f).testTag("editor_save_button"),
            shape = RoundedCornerShape(10.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
              ),
          ) {
            Text(
              text =
                if (isEditMode) stringResource(R.string.update_product)
                else stringResource(R.string.save_product),
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }
      }
    }
  }
}
