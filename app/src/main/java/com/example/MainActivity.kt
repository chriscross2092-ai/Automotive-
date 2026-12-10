package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.AutoPartRepository
import com.example.data.cloud.FirestoreRepository
import com.example.data.cloud.authStateFlow
import com.example.data.local.AutoPartDatabase
import com.example.data.local.OrderEntity
import com.example.notifications.AutoPartNotificationBridge
import com.example.ui.AutoPartEvent
import com.example.ui.AutoPartViewModel
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOutUser
import com.example.ui.components.formatCurrency
import com.example.ui.screens.CartAndOrdersScreen
import com.example.ui.screens.GarageScreen
import com.example.ui.screens.PartDetailScreen
import com.example.ui.screens.RepairBuddyScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.theme.AutoPartTheme
import com.example.ui.theme.SeasonalCarBackdrop
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

const val ROUTE_SEARCH = "search"
const val ROUTE_REPAIR_BUDDY = "repair_buddy"
const val ROUTE_GARAGE = "garage"
const val ROUTE_CART = "cart"
const val ROUTE_PART_DETAIL = "part_detail/{partId}"

private data class TopDestination(
  val route: String,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

private val TopDestinations =
  listOf(
    TopDestination(
      route = ROUTE_SEARCH,
      labelRes = R.string.nav_search,
      selectedIcon = Icons.Filled.Search,
      unselectedIcon = Icons.Outlined.Search,
      testTag = "nav_search_tab",
    ),
    TopDestination(
      route = ROUTE_REPAIR_BUDDY,
      labelRes = R.string.nav_repair_buddy,
      selectedIcon = Icons.Filled.Build,
      unselectedIcon = Icons.Outlined.Build,
      testTag = "nav_repair_buddy_tab",
    ),
    TopDestination(
      route = ROUTE_GARAGE,
      labelRes = R.string.nav_garage,
      selectedIcon = Icons.Filled.DirectionsCar,
      unselectedIcon = Icons.Outlined.DirectionsCar,
      testTag = "nav_garage_tab",
    ),
    TopDestination(
      route = ROUTE_CART,
      labelRes = R.string.nav_cart,
      selectedIcon = Icons.Filled.ShoppingCart,
      unselectedIcon = Icons.Outlined.ShoppingCart,
      testTag = "nav_cart_tab",
    ),
  )

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      AutoPartTheme {
        SeasonalCarBackdrop {
          AppNavigation()
        }
      }
    }
  }
}

@Composable
fun AppNavigation(auth: FirebaseAuth = Firebase.auth) {
  val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
  val user = currentUser
  if (user == null) {
    AuthScreen(onAuthSuccess = {})
  } else {
    val uid = user.uid
    val displayName = user.displayName ?: user.email ?: "Auto Part Partner"
    val email = user.email.orEmpty()
    key(uid) {
      AuthenticatedAutoPartShell(
        currentUserId = uid,
        userDisplayName = displayName,
        userEmail = email,
      )
    }
  }
}

@Composable
private fun AuthenticatedAutoPartShell(
  currentUserId: String,
  userDisplayName: String,
  userEmail: String,
) {
  val viewModel: AutoPartViewModel =
    viewModel(
      key = currentUserId,
      factory =
        viewModelFactory {
          initializer {
            val app =
              checkNotNull(this[APPLICATION_KEY]) {
                "APPLICATION_KEY missing from CreationExtras"
              }
            val databaseId = app.getString(R.string.firestore_database_id)
            val db = FirebaseFirestore.getInstance(databaseId)
            val catalogRepo =
              AutoPartRepository(AutoPartDatabase.getInstance(app).autoPartDao())
            val firestoreRepo = FirestoreRepository(db)
            val notificationBridge = AutoPartNotificationBridge(app)
            AutoPartViewModel(
              catalogRepository = catalogRepo,
              firestoreRepository = firestoreRepo,
              notificationBridge = notificationBridge,
              currentUserId = currentUserId,
              currentUserDisplayName = userDisplayName,
              currentUserEmail = userEmail,
            )
          }
        },
    )

  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }

  AutoPartApp(
    viewModel = viewModel,
    onSignOut = {
      signOutUser(
        credentialManager = credentialManager,
        scope = scope,
      )
    },
  )
}

@Composable
fun AutoPartApp(
  viewModel: AutoPartViewModel,
  onSignOut: () -> Unit = {},
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val navController = rememberNavController()
  val snackbarHostState = remember { SnackbarHostState() }
  var completedOrder by remember { mutableStateOf<OrderEntity?>(null) }

  LaunchedEffect(Unit) {
    viewModel.refreshNotificationPermission(false)
    viewModel.events.collect { event ->
      when (event) {
        is AutoPartEvent.ShowMessage -> snackbarHostState.showSnackbar(event.message)
        is AutoPartEvent.OrderCompleted -> completedOrder = event.order
      }
    }
  }

  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = navBackStackEntry?.destination?.route
  val showTopLevelNav =
    currentRoute == ROUTE_SEARCH ||
      currentRoute == ROUTE_REPAIR_BUDDY ||
      currentRoute == ROUTE_GARAGE ||
      currentRoute == ROUTE_CART

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavigationRail = maxWidth >= 600.dp

    Scaffold(
      containerColor = Color.Transparent,
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      bottomBar = {
        if (showTopLevelNav && !useNavigationRail) {
          NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
          ) {
            TopDestinations.forEach { dest ->
              val selected = currentRoute == dest.route
              NavigationBarItem(
                selected = selected,
                onClick = {
                  navController.navigate(dest.route) {
                    popUpTo(ROUTE_SEARCH) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                  }
                },
                icon = {
                  NavIconWithBadge(
                    dest = dest,
                    selected = selected,
                    cartCount = uiState.cartItemCount,
                  )
                },
                label = { Text(stringResource(id = dest.labelRes)) },
                modifier = Modifier.testTag(dest.testTag),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        if (showTopLevelNav && useNavigationRail) {
          NavigationRail(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
          ) {
            TopDestinations.forEach { dest ->
              val selected = currentRoute == dest.route
              NavigationRailItem(
                selected = selected,
                onClick = {
                  navController.navigate(dest.route) {
                    popUpTo(ROUTE_SEARCH) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                  }
                },
                icon = {
                  NavIconWithBadge(
                    dest = dest,
                    selected = selected,
                    cartCount = uiState.cartItemCount,
                  )
                },
                label = { Text(stringResource(id = dest.labelRes)) },
                modifier = Modifier.testTag(dest.testTag),
              )
            }
          }
        }

        NavHost(
          navController = navController,
          startDestination = ROUTE_SEARCH,
          modifier = Modifier.weight(1f).fillMaxSize(),
        ) {
          composable(ROUTE_SEARCH) {
            SearchScreen(
              uiState = uiState,
              onQueryChange = viewModel::updateSearchQuery,
              onCategorySelect = viewModel::selectCategory,
              onSortSelect = viewModel::selectSortMode,
              onPrioritySelect = viewModel::selectPriority,
              onStrictCompatibilityToggle = viewModel::toggleStrictCompatibility,
              onIncludeUniversalToggle = viewModel::toggleIncludeUniversal,
              onFreeShippingToggle = viewModel::toggleFreeShippingOnly,
              onMinRatingSelect = viewModel::setMinRating,
              onMaxPriceSelect = viewModel::setMaxPrice,
              onResetFilters = viewModel::resetFilters,
              onActivateVehicle = viewModel::activateVehicle,
              onClearVehicle = viewModel::clearActiveVehicle,
              onOpenGarage = {
                navController.navigate(ROUTE_GARAGE) {
                  popUpTo(ROUTE_SEARCH) { saveState = true }
                  launchSingleTop = true
                  restoreState = true
                }
              },
              onPartClick = { partId ->
                navController.navigate("part_detail/$partId")
              },
            )
          }

          composable(ROUTE_REPAIR_BUDDY) {
            RepairBuddyScreen(
              uiState = uiState,
              onCodeChange = viewModel::updateRepairBuddyCode,
              onDiagnoseClick = viewModel::diagnoseRepairBuddyCode,
              onOpenGarage = {
                navController.navigate(ROUTE_GARAGE) {
                  popUpTo(ROUTE_SEARCH) { saveState = true }
                  launchSingleTop = true
                  restoreState = true
                }
              },
              onPartClick = { partId ->
                navController.navigate("part_detail/$partId")
              },
            )
          }

          composable(ROUTE_GARAGE) {
            GarageScreen(
              uiState = uiState,
              onActivateVehicle = viewModel::activateVehicle,
              onClearActiveVehicle = viewModel::clearActiveVehicle,
              onAddVehicle = viewModel::addVehicle,
              onDeleteVehicle = viewModel::deleteVehicle,
              onRefreshNotificationPermission = viewModel::refreshNotificationPermission,
              onToggleShippingAlerts = viewModel::setShippingAlertsEnabled,
              onToggleGarageSpecials = viewModel::setGarageSpecialsEnabled,
              onSendGarageSpecialAlertNow = viewModel::sendGarageSpecialNotificationNow,
              onPartClick = { partId ->
                navController.navigate("part_detail/$partId")
              },
              onSearchForActiveVehicle = {
                viewModel.toggleStrictCompatibility(true)
                navController.navigate(ROUTE_SEARCH) {
                  popUpTo(ROUTE_SEARCH) { saveState = true }
                  launchSingleTop = true
                  restoreState = true
                }
              },
              onSignOut = onSignOut,
            )
          }

          composable(ROUTE_CART) {
            CartAndOrdersScreen(
              uiState = uiState,
              onUpdateQuantity = viewModel::updateCartQuantity,
              onRemoveItem = viewModel::removeCartItem,
              onCheckoutSupplierGroup = viewModel::checkoutSupplierGroup,
              onSetFairCommissionRate = viewModel::setFairCommissionRate,
              onSavePartnerPayoutProfile = viewModel::savePartnerPayoutProfile,
              onRefreshNotificationPermission = viewModel::refreshNotificationPermission,
              onToggleShippingAlerts = viewModel::setShippingAlertsEnabled,
              onSendShippingAlertNow = viewModel::sendShippingUpdateAlertNow,
              onPartClick = { partId ->
                navController.navigate("part_detail/$partId")
              },
              onBrowseParts = {
                navController.navigate(ROUTE_SEARCH) {
                  popUpTo(ROUTE_SEARCH) { saveState = true }
                  launchSingleTop = true
                  restoreState = true
                }
              },
            )
          }

          composable(
            route = ROUTE_PART_DETAIL,
            arguments = listOf(navArgument("partId") { type = NavType.StringType }),
          ) { entry ->
            val partId = entry.arguments?.getString("partId").orEmpty()
            val partDetails = uiState.allParts.firstOrNull { it.part.id == partId }
            PartDetailScreen(
              partDetails = partDetails,
              activeVehicle = uiState.activeVehicle,
              commissionRatePercent = uiState.fairCommissionRatePercent,
              partnerTag = uiState.partnerProfile.partnerTag,
              amazonAssociatesTag = uiState.partnerProfile.amazonAssociatesTag,
              onBack = { navController.popBackStack() },
              onAddToCart = viewModel::addToCart,
              onInstantBuy = viewModel::instantBuyFromSupplier,
              onSubmitReview = viewModel::submitReview,
              onMarkHelpful = viewModel::markReviewHelpful,
            )
          }
        }
      }
    }
  }

  completedOrder?.let { order ->
    AlertDialog(
      onDismissRequest = { completedOrder = null },
      title = { Text("Order Placed • ${order.id}") },
      text = {
        Column {
          Text(
            text = "Supplier: ${order.supplierName}",
            style = MaterialTheme.typography.titleSmall,
          )
          Text(
            text = order.itemsSummary,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 4.dp),
          )
          Text(
            text = "Status: ${order.status}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 6.dp),
          )
          if (order.estimatedArrival.isNotBlank()) {
            Text(
              text = "Customer ETA: ${order.estimatedArrival}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.padding(top = 4.dp),
            )
          }
          Text(
            text = "Total Paid: ${formatCurrency(order.totalAmount)}",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 6.dp),
          )
          Text(
            text =
              "Partner Earned: +${formatCurrency(order.commissionEarned)} (${order.commissionRatePercent}%)",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 4.dp),
          )
          Text(
            text =
              "Fulfilled by ${order.supplierName}. Delivery ETAs and warranties are subject to supplier terms; verify part fitment prior to installation.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 6.dp),
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            completedOrder = null
            navController.navigate(ROUTE_CART) {
              popUpTo(ROUTE_SEARCH) { saveState = true }
              launchSingleTop = true
            }
          },
          modifier = Modifier.testTag("view_order_receipt_button"),
        ) {
          Text("View Orders")
        }
      },
    )
  }
}

@Composable
private fun NavIconWithBadge(
  dest: TopDestination,
  selected: Boolean,
  cartCount: Int,
) {
  val icon = if (selected) dest.selectedIcon else dest.unselectedIcon
  if (dest.route == ROUTE_CART && cartCount > 0) {
    BadgedBox(
      badge = {
        Badge {
          Text(if (cartCount > 99) "99+" else "$cartCount")
        }
      },
    ) {
      Icon(
        imageVector = icon,
        contentDescription = stringResource(id = dest.labelRes),
      )
    }
  } else {
    Icon(
      imageVector = icon,
      contentDescription = stringResource(id = dest.labelRes),
    )
  }
}
