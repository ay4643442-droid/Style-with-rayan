package com.example.data.model

import androidx.compose.ui.graphics.Color

data class Product(
  val id: Long = 0L,
  val name: String,
  val description: String,
  val price: Double,
  val category: String,
  val images: List<String>,
  val colors: List<String>,
  val sizes: List<String>,
  val isAvailable: Boolean = true,
  val createdAt: Long = System.currentTimeMillis(),
  val updatedAt: Long = System.currentTimeMillis(),
)

data class CartItemWithProduct(
  val cartItemId: Long,
  val product: Product,
  val selectedColor: String,
  val selectedSize: String,
  val quantity: Int,
) {
  val lineTotal: Double
    get() = product.price * quantity
}

data class BoutiqueOrder(
  val id: Long = 0L,
  val orderNumber: String,
  val customerName: String,
  val deliveryAddress: String,
  val itemsSummary: String,
  val itemCount: Int,
  val totalAmount: Double,
  val createdAt: Long = System.currentTimeMillis(),
)

object BoutiqueCatalogOptions {
  val categories = listOf("Outerwear", "Tailoring", "Dresses", "Knitwear", "Accessories")

  val standardSizes = listOf("XS", "S", "M", "L", "XL", "XXL", "One Size")

  val presetColors =
    listOf(
      "Obsidian Black" to Color(0xFF121212),
      "Ivory" to Color(0xFFF6F2EA),
      "Soft Beige" to Color(0xFFE5D7C3),
      "Warm Camel" to Color(0xFFC2A382),
      "Champagne" to Color(0xFFD9C7AE),
      "Espresso" to Color(0xFF42362E),
      "Charcoal" to Color(0xFF3E3F42),
      "Olive Taupe" to Color(0xFF6B6A58),
      "Burgundy" to Color(0xFF6E262A),
    )

  fun colorSwatchForName(name: String): Color {
    val match = presetColors.firstOrNull { it.first.equals(name.trim(), ignoreCase = true) }
    if (match != null) return match.second
    val lower = name.lowercase()
    return when {
      "black" in lower || "noir" in lower -> Color(0xFF141414)
      "white" in lower || "ivory" in lower || "cream" in lower -> Color(0xFFF5F1E9)
      "beige" in lower || "sand" in lower || "oat" in lower -> Color(0xFFE2D3BE)
      "camel" in lower || "tan" in lower || "gold" in lower -> Color(0xFFC4A17A)
      "brown" in lower || "espresso" in lower || "choc" in lower -> Color(0xFF4A3B31)
      "grey" in lower || "gray" in lower || "charcoal" in lower -> Color(0xFF5A5B5E)
      "navy" in lower || "blue" in lower -> Color(0xFF243347)
      "green" in lower || "olive" in lower -> Color(0xFF59604C)
      "red" in lower || "burgundy" in lower || "wine" in lower -> Color(0xFF70282C)
      else -> Color(0xFFB59F84)
    }
  }
}
