package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.BoutiqueBrandHeader
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.ProductDetailBottomSheet
import com.example.ui.screens.ProductEditorScreen
import com.example.ui.screens.ShoppingBagScreen
import com.example.ui.screens.StorefrontScreen
import com.example.ui.theme.StyleWithRayanTheme
import com.example.ui.viewmodel.BoutiqueTab
import com.example.ui.viewmodel.BoutiqueViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      StyleWithRayanTheme {
        StyleWithRayanApp()
      }
    }
  }
}

@Composable
fun StyleWithRayanApp(viewModel: BoutiqueViewModel = viewModel()) {
  val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
  val catalogUiState by viewModel.catalogUiState.collectAsStateWithLifecycle()
  val allProducts by viewModel.allProducts.collectAsStateWithLifecycle()
  val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
  val orders by viewModel.orders.collectAsStateWithLifecycle()
  val selectedProductForDetail by viewModel.selectedProductForDetail.collectAsStateWithLifecycle()
  val editingProduct by viewModel.editingProduct.collectAsStateWithLifecycle()
  val isEditorOpen by viewModel.isEditorOpen.collectAsStateWithLifecycle()
  val isSavingImages by viewModel.isSavingImages.collectAsStateWithLifecycle()
  val latestConfirmedOrder by viewModel.latestConfirmedOrder.collectAsStateWithLifecycle()

  val snackbarHostState = remember { SnackbarHostState() }
  val totalCartUnits = remember(cartItems) { cartItems.sumOf { it.quantity } }

  LaunchedEffect(Unit) {
    viewModel.snackbarMessages.collect { message ->
      snackbarHostState.currentSnackbarData?.dismiss()
      snackbarHostState.showSnackbar(message)
    }
  }

  if (currentTab != BoutiqueTab.STORE && !isEditorOpen && selectedProductForDetail == null) {
    BackHandler { viewModel.selectTab(BoutiqueTab.STORE) }
  }

  Box(modifier = Modifier.fillMaxSize()) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
      val useNavigationRail = maxWidth >= 700.dp

      Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
          BoutiqueBrandHeader(
            cartItemCount = totalCartUnits,
            onBagClick = { viewModel.selectTab(BoutiqueTab.BAG) },
            subtitleOverride =
              when (currentTab) {
                BoutiqueTab.ADMIN -> "Atelier Owner Studio • ${stringResource(R.string.brand_tagline)}"
                else -> null
              },
          )
        },
        bottomBar = {
          if (!useNavigationRail) {
            NavigationBar(
              containerColor = MaterialTheme.colorScheme.surface,
              tonalElevation = 0.dp,
            ) {
              BoutiqueNavItem(
                selected = currentTab == BoutiqueTab.STORE,
                onClick = { viewModel.selectTab(BoutiqueTab.STORE) },
                icon = {
                  Icon(
                    imageVector =
                      if (currentTab == BoutiqueTab.STORE) Icons.Filled.Storefront
                      else Icons.Outlined.Storefront,
                    contentDescription = stringResource(R.string.nav_store),
                  )
                },
                label = stringResource(R.string.nav_store),
                tag = "nav_store",
              )
              BoutiqueNavItem(
                selected = currentTab == BoutiqueTab.BAG,
                onClick = { viewModel.selectTab(BoutiqueTab.BAG) },
                icon = {
                  BadgedBox(
                    badge = {
                      if (totalCartUnits > 0) {
                        Badge(
                          containerColor = MaterialTheme.colorScheme.primary,
                          contentColor = MaterialTheme.colorScheme.onPrimary,
                        ) {
                          Text(totalCartUnits.toString())
                        }
                      }
                    }
                  ) {
                    Icon(
                      imageVector =
                        if (currentTab == BoutiqueTab.BAG) Icons.Filled.ShoppingBag
                        else Icons.Outlined.ShoppingBag,
                      contentDescription = stringResource(R.string.nav_bag),
                    )
                  }
                },
                label = stringResource(R.string.nav_bag),
                tag = "nav_bag",
              )
              BoutiqueNavItem(
                selected = currentTab == BoutiqueTab.ADMIN,
                onClick = { viewModel.selectTab(BoutiqueTab.ADMIN) },
                icon = {
                  Icon(
                    imageVector =
                      if (currentTab == BoutiqueTab.ADMIN) Icons.Filled.AdminPanelSettings
                      else Icons.Outlined.AdminPanelSettings,
                    contentDescription = stringResource(R.string.nav_admin),
                  )
                },
                label = stringResource(R.string.nav_admin),
                tag = "nav_admin",
              )
            }
          }
        },
      ) { innerPadding ->
        Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
          if (useNavigationRail) {
            NavigationRail(
              containerColor = MaterialTheme.colorScheme.surface,
              modifier = Modifier.fillMaxHeight(),
            ) {
              NavigationRailItem(
                selected = currentTab == BoutiqueTab.STORE,
                onClick = { viewModel.selectTab(BoutiqueTab.STORE) },
                icon = {
                  Icon(
                    imageVector =
                      if (currentTab == BoutiqueTab.STORE) Icons.Filled.Storefront
                      else Icons.Outlined.Storefront,
                    contentDescription = stringResource(R.string.nav_store),
                  )
                },
                label = { Text(stringResource(R.string.nav_store)) },
                modifier = Modifier.testTag("rail_store"),
              )
              NavigationRailItem(
                selected = currentTab == BoutiqueTab.BAG,
                onClick = { viewModel.selectTab(BoutiqueTab.BAG) },
                icon = {
                  BadgedBox(
                    badge = {
                      if (totalCartUnits > 0) {
                        Badge { Text(totalCartUnits.toString()) }
                      }
                    }
                  ) {
                    Icon(
                      imageVector =
                        if (currentTab == BoutiqueTab.BAG) Icons.Filled.ShoppingBag
                        else Icons.Outlined.ShoppingBag,
                      contentDescription = stringResource(R.string.nav_bag),
                    )
                  }
                },
                label = { Text(stringResource(R.string.nav_bag)) },
                modifier = Modifier.testTag("rail_bag"),
              )
              NavigationRailItem(
                selected = currentTab == BoutiqueTab.ADMIN,
                onClick = { viewModel.selectTab(BoutiqueTab.ADMIN) },
                icon = {
                  Icon(
                    imageVector =
                      if (currentTab == BoutiqueTab.ADMIN) Icons.Filled.AdminPanelSettings
                      else Icons.Outlined.AdminPanelSettings,
                    contentDescription = stringResource(R.string.nav_admin),
                  )
                },
                label = { Text(stringResource(R.string.nav_admin)) },
                modifier = Modifier.testTag("rail_admin"),
              )
            }
            VerticalDivider(color = MaterialTheme.colorScheme.outline)
          }

          AnimatedContent(
            targetState = currentTab,
            label = "boutique_tab_transition",
            modifier = Modifier.weight(1f).fillMaxSize(),
          ) { tab ->
            when (tab) {
              BoutiqueTab.STORE ->
                StorefrontScreen(
                  uiState = catalogUiState,
                  onSearchQueryChange = viewModel::updateSearchQuery,
                  onCategorySelect = viewModel::selectCategory,
                  onToggleOnlyAvailable = viewModel::toggleOnlyAvailable,
                  onProductClick = viewModel::openProductDetail,
                )
              BoutiqueTab.BAG ->
                ShoppingBagScreen(
                  cartItems = cartItems,
                  orders = orders,
                  latestConfirmedOrder = latestConfirmedOrder,
                  onBrowseBoutique = { viewModel.selectTab(BoutiqueTab.STORE) },
                  onUpdateQuantity = viewModel::updateCartQuantity,
                  onRemoveItem = viewModel::removeCartItem,
                  onPlaceOrder = viewModel::placeOrder,
                  onDismissConfirmation = viewModel::dismissOrderConfirmation,
                )
              BoutiqueTab.ADMIN ->
                AdminDashboardScreen(
                  products = allProducts,
                  onAddProductClick = viewModel::openCreateProductEditor,
                  onEditProductClick = viewModel::openEditProductEditor,
                  onToggleAvailability = viewModel::toggleProductAvailability,
                  onDeleteProduct = viewModel::deleteProduct,
                )
            }
          }
        }
      }
    }

    val detailProduct = selectedProductForDetail
    if (detailProduct != null) {
      ProductDetailBottomSheet(
        product = detailProduct,
        onDismiss = viewModel::closeProductDetail,
        onAddToBag = viewModel::addToCart,
      )
    }

    if (isEditorOpen) {
      ProductEditorScreen(
        initialProduct = editingProduct,
        isImportingImages = isSavingImages,
        onImportGalleryUris = viewModel::importGalleryImages,
        onSaveProduct = viewModel::saveProduct,
        onClose = viewModel::closeProductEditor,
      )
    }
  }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.BoutiqueNavItem(
  selected: Boolean,
  onClick: () -> Unit,
  icon: @Composable () -> Unit,
  label: String,
  tag: String,
) {
  NavigationBarItem(
    selected = selected,
    onClick = onClick,
    icon = icon,
    label = { Text(text = label, style = MaterialTheme.typography.labelMedium) },
    modifier = Modifier.testTag(tag),
    colors =
      NavigationBarItemDefaults.colors(
        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
        selectedTextColor = MaterialTheme.colorScheme.onSurface,
        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
      ),
  )
}
