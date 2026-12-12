package com.example.data.repository

import android.content.Context
import android.net.Uri
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.local.BoutiqueDao
import com.example.data.local.BoutiqueDatabase
import com.example.data.local.CartItemEntity
import com.example.data.local.ImageStorageHelper
import com.example.data.local.OrderEntity
import com.example.data.local.ProductEntity
import com.example.data.model.BoutiqueOrder
import com.example.data.model.CartItemWithProduct
import com.example.data.model.Product
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.boutiqueDataStore by preferencesDataStore(name = "style_with_rayan_prefs")

class BoutiqueRepository(private val appContext: Context, private val dao: BoutiqueDao) {
  companion object {
    private val KEY_CATALOG_SEEDED = booleanPreferencesKey("catalog_seeded_v1")

    fun create(context: Context): BoutiqueRepository {
      val appCtx = context.applicationContext
      val db = BoutiqueDatabase.getInstance(appCtx)
      return BoutiqueRepository(appCtx, db.boutiqueDao())
    }
  }

  val products: Flow<List<Product>> =
    dao.observeAllProducts().map { entities -> entities.map { it.toModel() } }

  val cartItems: Flow<List<CartItemWithProduct>> =
    dao.observeCartItems().map { relations ->
      relations.map { relation ->
        CartItemWithProduct(
          cartItemId = relation.cartItem.id,
          product = relation.product.toModel(),
          selectedColor = relation.cartItem.selectedColor,
          selectedSize = relation.cartItem.selectedSize,
          quantity = relation.cartItem.quantity,
        )
      }
    }

  val orders: Flow<List<BoutiqueOrder>> =
    dao.observeOrders().map { entities -> entities.map { it.toModel() } }

  suspend fun ensureInitialCatalogSeeded() {
    val prefs = appContext.boutiqueDataStore.data.first()
    val alreadySeeded = prefs[KEY_CATALOG_SEEDED] ?: false
    if (!alreadySeeded) {
      if (dao.getAllProductsOnce().isEmpty()) {
        val now = System.currentTimeMillis()
        dao.insertProducts(
          listOf(
            ProductEntity(
              name = "Cashmere Trench Coat",
              description =
                "Double-breasted structured cashmere-wool trench in warm sand with horn buttons, storm lapel, and tailored waist belt. Crafted for effortless layering.",
              price = 680.0,
              category = "Outerwear",
              images =
                listOf(
                  ImageStorageHelper.DRAWABLE_TRENCH,
                  ImageStorageHelper.DRAWABLE_HERO,
                ),
              colors = listOf("Soft Beige", "Warm Camel", "Obsidian Black"),
              sizes = listOf("XS", "S", "M", "L"),
              isAvailable = true,
              createdAt = now - 4000,
              updatedAt = now - 4000,
            ),
            ProductEntity(
              name = "Atelier Satin-Lapel Blazer",
              description =
                "Sharp architectural silhouette cut from virgin Italian wool with matte duchesse satin peak lapels and covered buttons.",
              price = 520.0,
              category = "Tailoring",
              images = listOf(ImageStorageHelper.DRAWABLE_BLAZER),
              colors = listOf("Obsidian Black", "Charcoal"),
              sizes = listOf("XS", "S", "M", "L", "XL"),
              isAvailable = true,
              createdAt = now - 3000,
              updatedAt = now - 3000,
            ),
            ProductEntity(
              name = "Champagne Bias Silk Midi Dress",
              description =
                "Fluid bias-cut 100% mulberry silk evening dress with softly draped cowl neckline and delicate adjustable straps.",
              price = 440.0,
              category = "Dresses",
              images = listOf(ImageStorageHelper.DRAWABLE_SILK_DRESS),
              colors = listOf("Ivory", "Champagne", "Obsidian Black"),
              sizes = listOf("XS", "S", "M", "L"),
              isAvailable = true,
              createdAt = now - 2000,
              updatedAt = now - 2000,
            ),
            ProductEntity(
              name = "Architectural Wool Overcoat",
              description =
                "Relaxed drop-shoulder atelier coat woven in brushed merino blend. Styled for elevated monochrome and neutral wardrobes.",
              price = 590.0,
              category = "Outerwear",
              images =
                listOf(
                  ImageStorageHelper.DRAWABLE_HERO,
                  ImageStorageHelper.DRAWABLE_TRENCH,
                ),
              colors = listOf("Soft Beige", "Obsidian Black", "Espresso"),
              sizes = listOf("S", "M", "L", "XL"),
              isAvailable = true,
              createdAt = now - 1000,
              updatedAt = now - 1000,
            ),
          )
        )
      }
      appContext.boutiqueDataStore.edit { it[KEY_CATALOG_SEEDED] = true }
    }
  }

  suspend fun persistPickedGalleryPhotos(uris: List<Uri>): List<String> {
    return ImageStorageHelper.persistPickedImages(appContext, uris)
  }

  suspend fun saveProduct(product: Product) {
    val now = System.currentTimeMillis()
    if (product.id == 0L) {
      dao.insertProduct(product.copy(createdAt = now, updatedAt = now).toEntity())
    } else {
      val existing = dao.getProductById(product.id)
      dao.updateProduct(
        product.copy(createdAt = existing?.createdAt ?: product.createdAt, updatedAt = now).toEntity()
      )
      if (!product.isAvailable) {
        dao.deleteCartItemsForProduct(product.id)
      }
      val allReferenced = dao.getAllProductsOnce().flatMap { it.images }.toSet()
      existing?.images?.forEach { oldImg ->
        ImageStorageHelper.deleteLocalFileIfUnused(oldImg, allReferenced)
      }
    }
  }

  suspend fun setProductAvailability(productId: Long, isAvailable: Boolean) {
    dao.updateAvailability(productId, isAvailable, System.currentTimeMillis())
    if (!isAvailable) {
      dao.deleteCartItemsForProduct(productId)
    }
  }

  suspend fun deleteProduct(product: Product) {
    dao.deleteCartItemsForProduct(product.id)
    dao.deleteProductById(product.id)
    val allReferenced = dao.getAllProductsOnce().flatMap { it.images }.toSet()
    product.images.forEach { oldImg ->
      ImageStorageHelper.deleteLocalFileIfUnused(oldImg, allReferenced)
    }
  }

  suspend fun addToCart(product: Product, color: String, size: String) {
    if (!product.isAvailable) return
    val existing = dao.findCartItem(product.id, color, size)
    if (existing != null) {
      dao.updateCartItemQuantity(existing.id, existing.quantity + 1)
    } else {
      dao.insertCartItem(
        CartItemEntity(
          productId = product.id,
          selectedColor = color,
          selectedSize = size,
          quantity = 1,
        )
      )
    }
  }

  suspend fun updateCartQuantity(cartItemId: Long, newQuantity: Int) {
    if (newQuantity <= 0) {
      dao.deleteCartItem(cartItemId)
    } else {
      dao.updateCartItemQuantity(cartItemId, newQuantity)
    }
  }

  suspend fun removeCartItem(cartItemId: Long) {
    dao.deleteCartItem(cartItemId)
  }

  suspend fun placeOrder(
    customerName: String,
    deliveryAddress: String,
    items: List<CartItemWithProduct>,
  ): BoutiqueOrder {
    val total = items.sumOf { it.lineTotal }
    val count = items.sumOf { it.quantity }
    val summary =
      items.joinToString(separator = " • ") {
        "${it.quantity}× ${it.product.name} (${it.selectedColor}, ${it.selectedSize})"
      }
    val orderNumber = "SWR-${(1000..9999).random()}"
    val entity =
      OrderEntity(
        orderNumber = orderNumber,
        customerName = customerName.trim(),
        deliveryAddress = deliveryAddress.trim(),
        itemsSummary = summary,
        itemCount = count,
        totalAmount = total,
        createdAt = System.currentTimeMillis(),
      )
    val insertedId = dao.insertOrder(entity)
    dao.clearCart()
    return entity.copy(id = insertedId).toModel()
  }

  private fun ProductEntity.toModel() =
    Product(
      id = id,
      name = name,
      description = description,
      price = price,
      category = category,
      images = images,
      colors = colors,
      sizes = sizes,
      isAvailable = isAvailable,
      createdAt = createdAt,
      updatedAt = updatedAt,
    )

  private fun Product.toEntity() =
    ProductEntity(
      id = id,
      name = name,
      description = description,
      price = price,
      category = category,
      images = images,
      colors = colors,
      sizes = sizes,
      isAvailable = isAvailable,
      createdAt = createdAt,
      updatedAt = updatedAt,
    )

  private fun OrderEntity.toModel() =
    BoutiqueOrder(
      id = id,
      orderNumber = orderNumber,
      customerName = customerName,
      deliveryAddress = deliveryAddress,
      itemsSummary = itemsSummary,
      itemCount = itemCount,
      totalAmount = totalAmount,
      createdAt = createdAt,
    )
}
