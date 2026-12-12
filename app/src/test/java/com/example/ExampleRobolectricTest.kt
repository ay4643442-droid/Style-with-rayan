package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.BoutiqueDatabase
import com.example.data.model.Product
import com.example.data.repository.BoutiqueRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  private lateinit var context: Context
  private lateinit var database: BoutiqueDatabase
  private lateinit var repository: BoutiqueRepository

  @Before
  fun setup() {
    context = ApplicationProvider.getApplicationContext()
    database =
      Room.inMemoryDatabaseBuilder(context, BoutiqueDatabase::class.java)
        .allowMainThreadQueries()
        .build()
    repository = BoutiqueRepository(context, database.boutiqueDao())
  }

  @After
  fun tearDown() {
    database.close()
  }

  @Test
  fun `branding strings match STYLE WITH RAYAN`() {
    assertEquals("Style With Rayan", context.getString(R.string.app_name))
    assertEquals("STYLE WITH RAYAN", context.getString(R.string.brand_name))
    assertEquals("Your Style. Your Choice.", context.getString(R.string.brand_tagline))
  }

  @Test
  fun `admin product CRUD and availability persist in repository`() = runBlocking {
    val newProduct =
      Product(
        name = "Beige Silk Atelier Shirt",
        description = "Lightweight Italian silk button-down.",
        price = 310.0,
        category = "Tailoring",
        images = listOf("/tmp/photo_1.jpg", "/tmp/photo_2.jpg"),
        colors = listOf("Soft Beige", "Obsidian Black"),
        sizes = listOf("S", "M", "L"),
        isAvailable = true,
      )

    repository.saveProduct(newProduct)
    val insertedList = repository.products.first()
    assertEquals(1, insertedList.size)
    val saved = insertedList.first()
    assertEquals("Beige Silk Atelier Shirt", saved.name)
    assertEquals(2, saved.images.size)
    assertEquals(listOf("Soft Beige", "Obsidian Black"), saved.colors)
    assertEquals(listOf("S", "M", "L"), saved.sizes)
    assertTrue(saved.isAvailable)

    // Edit price and mark Sold Out
    repository.saveProduct(saved.copy(price = 345.0, isAvailable = false))
    val updated = repository.products.first().first()
    assertEquals(345.0, updated.price, 0.01)
    assertFalse(updated.isAvailable)

    // Toggle back to Available and add to shopping cart
    repository.setProductAvailability(updated.id, true)
    val availableProduct = repository.products.first().first()
    assertTrue(availableProduct.isAvailable)

    repository.addToCart(availableProduct, "Soft Beige", "M")
    val cart = repository.cartItems.first()
    assertEquals(1, cart.size)
    assertEquals(1, cart.first().quantity)

    // Place order clears cart and stores order confirmation
    val order = repository.placeOrder("Rayan Client", "124 Mercer St", cart)
    assertEquals(345.0, order.totalAmount, 0.01)
    assertTrue(repository.cartItems.first().isEmpty())
    assertEquals(1, repository.orders.first().size)

    // Delete product
    repository.deleteProduct(availableProduct)
    assertTrue(repository.products.first().isEmpty())
  }
}
