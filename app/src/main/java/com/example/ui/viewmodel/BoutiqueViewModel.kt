package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.BoutiqueOrder
import com.example.data.model.CartItemWithProduct
import com.example.data.model.Product
import com.example.data.repository.BoutiqueRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class BoutiqueTab {
  STORE,
  BAG,
  ADMIN,
}

sealed interface CatalogUiState {
  data object Loading : CatalogUiState

  data class Ready(
    val allProducts: List<Product>,
    val filteredProducts: List<Product>,
    val searchQuery: String,
    val selectedCategory: String,
    val onlyAvailable: Boolean,
  ) : CatalogUiState
}

class BoutiqueViewModel(application: Application) : AndroidViewModel(application) {
  private val repository = BoutiqueRepository.create(application)

  private val _currentTab = MutableStateFlow(BoutiqueTab.STORE)
  val currentTab: StateFlow<BoutiqueTab> = _currentTab.asStateFlow()

  private val _searchQuery = MutableStateFlow("")
  private val _selectedCategory = MutableStateFlow("All")
  private val _onlyAvailable = MutableStateFlow(false)
  private val _isCatalogInitialized = MutableStateFlow(false)

  private val _selectedProductForDetail = MutableStateFlow<Product?>(null)
  val selectedProductForDetail: StateFlow<Product?> = _selectedProductForDetail.asStateFlow()

  private val _editingProduct = MutableStateFlow<Product?>(null)
  val editingProduct: StateFlow<Product?> = _editingProduct.asStateFlow()

  private val _isEditorOpen = MutableStateFlow(false)
  val isEditorOpen: StateFlow<Boolean> = _isEditorOpen.asStateFlow()

  private val _latestConfirmedOrder = MutableStateFlow<BoutiqueOrder?>(null)
  val latestConfirmedOrder: StateFlow<BoutiqueOrder?> = _latestConfirmedOrder.asStateFlow()

  private val _isSavingImages = MutableStateFlow(false)
  val isSavingImages: StateFlow<Boolean> = _isSavingImages.asStateFlow()

  private val _snackbarMessages = MutableSharedFlow<String>(extraBufferCapacity = 8)
  val snackbarMessages = _snackbarMessages.asSharedFlow()

  val allProducts: StateFlow<List<Product>> =
    repository.products.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  val catalogUiState: StateFlow<CatalogUiState> =
    combine(
        repository.products,
        _searchQuery,
        _selectedCategory,
        _onlyAvailable,
        _isCatalogInitialized,
      ) { products, query, category, onlyAvailable, initialized ->
        if (!initialized && products.isEmpty()) {
          CatalogUiState.Loading
        } else {
          val trimmedQuery = query.trim().lowercase()
          val filtered =
            products.filter { product ->
              val matchesCategory =
                category == "All" || product.category.equals(category, ignoreCase = true)
              val matchesAvailability = !onlyAvailable || product.isAvailable
              val matchesQuery =
                trimmedQuery.isEmpty() ||
                  product.name.lowercase().contains(trimmedQuery) ||
                  product.description.lowercase().contains(trimmedQuery) ||
                  product.category.lowercase().contains(trimmedQuery) ||
                  product.colors.any { it.lowercase().contains(trimmedQuery) }
              matchesCategory && matchesAvailability && matchesQuery
            }
          CatalogUiState.Ready(
            allProducts = products,
            filteredProducts = filtered,
            searchQuery = query,
            selectedCategory = category,
            onlyAvailable = onlyAvailable,
          )
        }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CatalogUiState.Loading,
      )

  val cartItems: StateFlow<List<CartItemWithProduct>> =
    repository.cartItems.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  val orders: StateFlow<List<BoutiqueOrder>> =
    repository.orders.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  init {
    viewModelScope.launch {
      repository.ensureInitialCatalogSeeded()
      _isCatalogInitialized.value = true
    }
  }

  fun selectTab(tab: BoutiqueTab) {
    _currentTab.value = tab
  }

  fun updateSearchQuery(query: String) {
    _searchQuery.value = query
  }

  fun selectCategory(category: String) {
    _selectedCategory.value = category
  }

  fun toggleOnlyAvailable() {
    _onlyAvailable.value = !_onlyAvailable.value
  }

  fun openProductDetail(product: Product) {
    _selectedProductForDetail.value = product
  }

  fun closeProductDetail() {
    _selectedProductForDetail.value = null
  }

  fun openCreateProductEditor() {
    _editingProduct.value = null
    _isEditorOpen.value = true
  }

  fun openEditProductEditor(product: Product) {
    _editingProduct.value = product
    _isEditorOpen.value = true
  }

  fun closeProductEditor() {
    _isEditorOpen.value = false
    _editingProduct.value = null
  }

  fun importGalleryImages(uris: List<Uri>, onImported: (List<String>) -> Unit) {
    if (uris.isEmpty()) return
    viewModelScope.launch {
      _isSavingImages.value = true
      val savedPaths = repository.persistPickedGalleryPhotos(uris)
      _isSavingImages.value = false
      if (savedPaths.isNotEmpty()) {
        onImported(savedPaths)
      } else {
        _snackbarMessages.tryEmit("Unable to load selected photo(s).")
      }
    }
  }

  fun saveProduct(product: Product) {
    viewModelScope.launch {
      val isEdit = product.id != 0L
      repository.saveProduct(product)
      _isEditorOpen.value = false
      _editingProduct.value = null
      _snackbarMessages.tryEmit(
        if (isEdit) "Updated \"${product.name}\" in STYLE WITH RAYAN"
        else "Published \"${product.name}\" to STYLE WITH RAYAN"
      )
    }
  }

  fun toggleProductAvailability(product: Product) {
    viewModelScope.launch {
      val newStatus = !product.isAvailable
      repository.setProductAvailability(product.id, newStatus)
      _snackbarMessages.tryEmit(
        if (newStatus) "\"${product.name}\" marked Available"
        else "\"${product.name}\" marked Sold Out"
      )
    }
  }

  fun deleteProduct(product: Product) {
    viewModelScope.launch {
      repository.deleteProduct(product)
      if (_selectedProductForDetail.value?.id == product.id) {
        _selectedProductForDetail.value = null
      }
      _snackbarMessages.tryEmit("Removed \"${product.name}\" from store")
    }
  }

  fun addToCart(product: Product, color: String, size: String) {
    if (!product.isAvailable) {
      _snackbarMessages.tryEmit("This piece is currently sold out.")
      return
    }
    viewModelScope.launch {
      repository.addToCart(product, color, size)
      _snackbarMessages.tryEmit("Added ${product.name} ($size) to your bag")
    }
  }

  fun updateCartQuantity(cartItemId: Long, quantity: Int) {
    viewModelScope.launch { repository.updateCartQuantity(cartItemId, quantity) }
  }

  fun removeCartItem(cartItemId: Long) {
    viewModelScope.launch { repository.removeCartItem(cartItemId) }
  }

  fun placeOrder(customerName: String, deliveryAddress: String) {
    val currentCart = cartItems.value
    if (currentCart.isEmpty()) return
    viewModelScope.launch {
      val order = repository.placeOrder(customerName, deliveryAddress, currentCart)
      _latestConfirmedOrder.value = order
    }
  }

  fun dismissOrderConfirmation() {
    _latestConfirmedOrder.value = null
  }
}
