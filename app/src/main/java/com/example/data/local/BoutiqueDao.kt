package com.example.data.local

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

data class CartItemRelation(
  @Embedded val cartItem: CartItemEntity,
  @Relation(parentColumn = "productId", entityColumn = "id") val product: ProductEntity,
)

@Dao
interface BoutiqueDao {
  @Query("SELECT * FROM products ORDER BY updatedAt DESC, id DESC")
  fun observeAllProducts(): Flow<List<ProductEntity>>

  @Query("SELECT * FROM products")
  suspend fun getAllProductsOnce(): List<ProductEntity>

  @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
  suspend fun getProductById(id: Long): ProductEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertProduct(product: ProductEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertProducts(products: List<ProductEntity>)

  @Update suspend fun updateProduct(product: ProductEntity)

  @Query("UPDATE products SET isAvailable = :isAvailable, updatedAt = :updatedAt WHERE id = :productId")
  suspend fun updateAvailability(productId: Long, isAvailable: Boolean, updatedAt: Long)

  @Query("DELETE FROM products WHERE id = :productId")
  suspend fun deleteProductById(productId: Long)

  @Transaction
  @Query("SELECT * FROM cart_items ORDER BY id DESC")
  fun observeCartItems(): Flow<List<CartItemRelation>>

  @Query(
    "SELECT * FROM cart_items WHERE productId = :productId AND selectedColor = :color AND selectedSize = :size LIMIT 1"
  )
  suspend fun findCartItem(productId: Long, color: String, size: String): CartItemEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertCartItem(item: CartItemEntity): Long

  @Query("UPDATE cart_items SET quantity = :quantity WHERE id = :cartItemId")
  suspend fun updateCartItemQuantity(cartItemId: Long, quantity: Int)

  @Query("DELETE FROM cart_items WHERE id = :cartItemId")
  suspend fun deleteCartItem(cartItemId: Long)

  @Query("DELETE FROM cart_items WHERE productId = :productId")
  suspend fun deleteCartItemsForProduct(productId: Long)

  @Query("DELETE FROM cart_items") suspend fun clearCart()

  @Query("SELECT * FROM orders ORDER BY createdAt DESC")
  fun observeOrders(): Flow<List<OrderEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertOrder(order: OrderEntity): Long
}
