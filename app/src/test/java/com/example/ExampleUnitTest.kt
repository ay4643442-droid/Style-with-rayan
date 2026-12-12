package com.example

import com.example.data.model.BoutiqueCatalogOptions
import com.example.data.model.CartItemWithProduct
import com.example.data.model.Product
import com.example.ui.components.formatPrice
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun cart_item_line_total_calculates_accurately() {
    val product =
      Product(
        id = 1L,
        name = "Cashmere Trench Coat",
        description = "Luxury coat",
        price = 680.0,
        category = "Outerwear",
        images = listOf("img1", "img2"),
        colors = listOf("Soft Beige", "Obsidian Black"),
        sizes = listOf("S", "M", "L"),
        isAvailable = true,
      )
    val cartItem =
      CartItemWithProduct(
        cartItemId = 10L,
        product = product,
        selectedColor = "Soft Beige",
        selectedSize = "M",
        quantity = 3,
      )
    assertEquals(2040.0, cartItem.lineTotal, 0.01)
  }

  @Test
  fun format_price_formats_whole_and_decimal_usd_cleanly() {
    assertEquals("$680", formatPrice(680.0))
    assertEquals("$425.50", formatPrice(425.5))
  }

  @Test
  fun catalog_options_include_luxury_categories_and_sizes() {
    assertTrue(BoutiqueCatalogOptions.categories.contains("Outerwear"))
    assertTrue(BoutiqueCatalogOptions.standardSizes.containsAll(listOf("XS", "S", "M", "L", "XL")))
    assertTrue(BoutiqueCatalogOptions.presetColors.any { it.first == "Soft Beige" })
    assertTrue(BoutiqueCatalogOptions.presetColors.any { it.first == "Obsidian Black" })
  }
}
