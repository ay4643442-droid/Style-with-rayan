package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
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

@Entity(
  tableName = "cart_items",
  foreignKeys =
    [
      ForeignKey(
        entity = ProductEntity::class,
        parentColumns = ["id"],
        childColumns = ["productId"],
        onDelete = ForeignKey.CASCADE,
      )
    ],
  indices = [Index(value = ["productId"])],
)
data class CartItemEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val productId: Long,
  val selectedColor: String,
  val selectedSize: String,
  val quantity: Int,
)

@Entity(tableName = "orders")
data class OrderEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val orderNumber: String,
  val customerName: String,
  val deliveryAddress: String,
  val itemsSummary: String,
  val itemCount: Int,
  val totalAmount: Double,
  val createdAt: Long = System.currentTimeMillis(),
)
