package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AutoPartRepository
import com.example.data.cloud.CloudCartItem
import com.example.data.cloud.CloudOrder
import com.example.data.cloud.CloudReview
import com.example.data.cloud.CloudSavedVehicle
import com.example.data.cloud.CloudUserProfile
import com.example.data.cloud.FirestoreRepository
import com.example.data.local.OrderEntity
import com.example.data.local.PartCompatibilityEntity
import com.example.data.local.PartEntity
import com.example.data.local.ReviewEntity
import com.example.data.local.SavedVehicleEntity
import com.example.data.local.SupplierOfferEntity
import com.example.domain.BestPartPriority
import com.example.domain.CartItemDetail
import com.example.domain.CommissionCalculator
import com.example.domain.CompatibilityStatus
import com.example.domain.GarageSpecialDeal
import com.example.domain.GarageSpecialsEngine
import com.example.domain.MatchScoringEngine
import com.example.domain.ObdDiagnosis
import com.example.domain.PartWithDetails
import com.example.domain.RepairBuddyEngine
import com.example.domain.SortMode
import com.example.domain.SupplierCartGroup
import com.example.notifications.AutoPartNotificationBridge
import com.google.firebase.firestore.FirebaseFirestoreException
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class NotificationSettings(
  val osPermissionGranted: Boolean = false,
  val shippingAlertsEnabled: Boolean = false,
  val garageSpecialsEnabled: Boolean = false,
)

data class PartnerPayoutProfile(
  val partnerTag: String = CommissionCalculator.DEFAULT_PARTNER_TAG,
  val amazonAssociatesTag: String = "",
  val affiliateNetworkId: String = "",
  val payoutContactEmail: String = "",
)

data class FilterSettings(
  val searchQuery: String = "",
  val selectedCategory: String = "All",
  val sortMode: SortMode = SortMode.BEST_OVERALL,
  val priority: BestPartPriority = BestPartPriority.BALANCED,
  val strictCompatibilityOnly: Boolean = true,
  val includeUniversalParts: Boolean = false,
  val freeShippingOnly: Boolean = false,
  val minRating: Double = 0.0,
  val maxPrice: Double? = null,
)

data class AutoPartUiState(
  val isLoading: Boolean = true,
  val userDisplayName: String = "",
  val userEmail: String = "",
  val cloudError: String? = null,
  val filters: FilterSettings = FilterSettings(),
  val savedVehicles: List<SavedVehicleEntity> = emptyList(),
  val activeVehicle: SavedVehicleEntity? = null,
  val allParts: List<PartWithDetails> = emptyList(),
  val filteredParts: List<PartWithDetails> = emptyList(),
  val topPickPart: PartWithDetails? = null,
  val cartGroups: List<SupplierCartGroup> = emptyList(),
  val cartItemCount: Int = 0,
  val orders: List<OrderEntity> = emptyList(),
  val fairCommissionRatePercent: Double = CommissionCalculator.DEFAULT_FAIR_RATE_PERCENT,
  val partnerProfile: PartnerPayoutProfile = PartnerPayoutProfile(),
  val notificationSettings: NotificationSettings = NotificationSettings(),
  val garageSpecials: List<GarageSpecialDeal> = emptyList(),
  val totalCommissionEarned: Double = 0.0,
  val totalSalesVolume: Double = 0.0,
  val repairBuddyCode: String = "",
  val repairBuddyDiagnosis: ObdDiagnosis? = null,
)

sealed interface AutoPartEvent {
  data class ShowMessage(val message: String) : AutoPartEvent
  data class OrderCompleted(val order: OrderEntity) : AutoPartEvent
}

class AutoPartViewModel(
  private val catalogRepository: AutoPartRepository,
  private val firestoreRepository: FirestoreRepository,
  private val notificationBridge: AutoPartNotificationBridge,
  private val currentUserId: String,
  private val currentUserDisplayName: String,
  private val currentUserEmail: String,
) : ViewModel() {

  private val filterState = MutableStateFlow(FilterSettings())
  private val priorityFlow = MutableStateFlow(BestPartPriority.BALANCED)
  private val osNotificationPermissionFlow =
    MutableStateFlow(notificationBridge.hasNotificationPermission())
  private val commissionRateOverrideFlow = MutableStateFlow<Double?>(null)
  private val repairBuddyCodeFlow = MutableStateFlow("")
  private val submittedObdCodeFlow = MutableStateFlow("")
  private val isInitialized = MutableStateFlow(false)

  private val vehicleDocIdsByIntId = ConcurrentHashMap<Int, String>()
  private val cartDocIdsByIntId = ConcurrentHashMap<Int, String>()
  private val reviewDocIdsByIntId = ConcurrentHashMap<Int, String>()
  private var latestCartDocIdsBySupplier: Map<String, List<String>> = emptyMap()
  private var latestCloudProfile: CloudUserProfile? = null
  private var commissionSyncJob: Job? = null

  private val _events = MutableSharedFlow<AutoPartEvent>()
  val events: SharedFlow<AutoPartEvent> = _events.asSharedFlow()

  init {
    notificationBridge.createChannels()
    viewModelScope.launch {
      catalogRepository.ensureSeeded()
      val initResult =
        firestoreRepository.ensureUserInitialized(
          userId = currentUserId,
          displayName = currentUserDisplayName,
          email = currentUserEmail,
        )
      initResult.onFailure { error ->
        _events.emit(
          AutoPartEvent.ShowMessage(error.localizedMessage ?: "Failed to sync cloud profile")
        )
      }
      isInitialized.value = true
    }
  }

  private fun <T> Flow<T>.asCloudResultFlow(
    label: String,
    fallback: T,
  ): Flow<CloudResult<T>> =
    this.map { CloudResult(value = it, error = null) }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing $label", rootError)
        emit(
          CloudResult(
            value = fallback,
            error = rootError.message ?: "Cloud sync unavailable ($label)",
          )
        )
      }

  private val catalogFlow: Flow<CatalogBundle> =
    combine(
      catalogRepository.observeAllParts(),
      catalogRepository.observeAllCompatibility(),
      catalogRepository.observeAllSupplierOffers(),
      catalogRepository.observeSeedReviews(),
    ) { parts, compats, offers, seedReviews ->
      CatalogBundle(parts, compats, offers, seedReviews)
    }

  private val cloudFlow: Flow<CloudBundle> =
    combine(
      firestoreRepository
        .observeUserProfile(currentUserId)
        .asCloudResultFlow("user profile", null),
      firestoreRepository
        .observeSavedVehicles(currentUserId)
        .asCloudResultFlow("garage vehicles", emptyList()),
      firestoreRepository
        .observeCartItems(currentUserId)
        .asCloudResultFlow("cart items", emptyList()),
      firestoreRepository
        .observeOrders(currentUserId)
        .asCloudResultFlow("orders", emptyList()),
      firestoreRepository
        .observeUserReviews(currentUserId)
        .asCloudResultFlow("reviews", emptyList()),
    ) { profileRes, vehiclesRes, cartRes, ordersRes, reviewsRes ->
      latestCloudProfile = profileRes.value
      vehicleDocIdsByIntId.clear()
      vehiclesRes.value.forEach { v -> vehicleDocIdsByIntId[v.stableIntId()] = v.id }

      cartDocIdsByIntId.clear()
      cartRes.value.forEach { c -> cartDocIdsByIntId[c.stableIntId()] = c.id }

      reviewDocIdsByIntId.clear()
      reviewsRes.value.forEach { r -> reviewDocIdsByIntId[r.stableIntId()] = r.id }

      val firstError =
        listOfNotNull(
          profileRes.error,
          vehiclesRes.error,
          cartRes.error,
          ordersRes.error,
          reviewsRes.error,
        ).firstOrNull()

      CloudBundle(
        profile = profileRes.value,
        vehicles = vehiclesRes.value,
        cartItems = cartRes.value,
        orders = ordersRes.value,
        reviews = reviewsRes.value,
        cloudError = firstError,
      )
    }

  private val extrasFlow: Flow<UiExtras> =
    combine(
      isInitialized,
      filterState,
      priorityFlow,
      osNotificationPermissionFlow,
      commissionRateOverrideFlow,
      repairBuddyCodeFlow,
      submittedObdCodeFlow,
    ) { values ->
      UiExtras(
        initialized = values[0] as Boolean,
        filters = values[1] as FilterSettings,
        priority = values[2] as BestPartPriority,
        osPermissionGranted = values[3] as Boolean,
        commissionRateOverride = values[4] as Double?,
        inputCode = values[5] as String,
        submittedCode = values[6] as String,
      )
    }

  val uiState: StateFlow<AutoPartUiState> =
    combine(catalogFlow, cloudFlow, extrasFlow) { catalog, cloud, extras ->
      val vehicles = cloud.vehicles.map { it.toDomainEntity() }
      val activeVehicle = vehicles.firstOrNull { it.isActive }
      val combinedReviews = cloud.reviews.map { it.toDomainEntity() } + catalog.seedReviews

      val compatsByPart = catalog.compats.groupBy { it.partId }
      val offersByPart = catalog.offers.groupBy { it.partId }

      val rankedParts =
        MatchScoringEngine.buildRankedParts(
          parts = catalog.parts,
          compatByPart = compatsByPart,
          offersByPart = offersByPart,
          reviewsByPart = combinedReviews.groupBy { it.partId },
          activeVehicle = activeVehicle,
          priority = extras.priority,
        )

      val filtered = applyFiltersAndSort(rankedParts, extras.filters, activeVehicle != null)
      val topPick =
        filtered.firstOrNull {
          it.compatibilityStatus == CompatibilityStatus.EXACT_FIT ||
            it.compatibilityStatus == CompatibilityStatus.UNIVERSAL_FIT ||
            it.compatibilityStatus == CompatibilityStatus.NO_VEHICLE_SELECTED
        } ?: filtered.firstOrNull()

      val partsById = catalog.parts.associateBy { it.id }
      val offersById = catalog.offers.associateBy { it.id }
      val cartDetailsWithDocId =
        cloud.cartItems.mapNotNull { cart ->
          val part = partsById[cart.partId] ?: return@mapNotNull null
          val offer = offersById[cart.offerId] ?: return@mapNotNull null
          val (compatStatus, _) =
            MatchScoringEngine.evaluateCompatibility(
              part = part,
              compatibilities = compatsByPart[part.id].orEmpty(),
              activeVehicle = activeVehicle,
            )
          val detail =
            CartItemDetail(
              cartItemId = cart.stableIntId(),
              part = part,
              offer = offer,
              quantity = cart.quantity.toInt().coerceIn(1, 99),
              compatibilityStatus = compatStatus,
            )
          detail to cart.id
        }

      latestCartDocIdsBySupplier =
        cartDetailsWithDocId.groupBy(
          keySelector = { it.first.offer.supplierName },
          valueTransform = { it.second },
        )

      val cartGroups =
        cartDetailsWithDocId
          .map { it.first }
          .groupBy { it.offer.supplierName }
          .map { (supplierName, groupItems) ->
            val subtotal = groupItems.sumOf { it.offer.price * it.quantity }
            val shipping = groupItems.maxOfOrNull { it.offer.shippingCost } ?: 0.0
            SupplierCartGroup(
              supplierName = supplierName,
              supplierUrl = groupItems.first().offer.supplierUrl,
              items = groupItems,
              subtotal = subtotal,
              shippingTotal = shipping,
            )
          }

      val domainOrders = cloud.orders.map { it.toDomainEntity() }
      val cloudProfile = cloud.profile
      val effectiveRate =
        CommissionCalculator.clampFairRate(
          extras.commissionRateOverride
            ?: cloudProfile?.fairCommissionRatePercent
            ?: CommissionCalculator.DEFAULT_FAIR_RATE_PERCENT
        )
      val partnerProfile =
        PartnerPayoutProfile(
          partnerTag =
            cloudProfile?.partnerTag?.ifBlank { CommissionCalculator.DEFAULT_PARTNER_TAG }
              ?: CommissionCalculator.DEFAULT_PARTNER_TAG,
          amazonAssociatesTag = cloudProfile?.amazonAssociatesTag.orEmpty(),
          affiliateNetworkId = cloudProfile?.affiliateNetworkId.orEmpty(),
          payoutContactEmail = cloudProfile?.payoutContactEmail.orEmpty().ifBlank { currentUserEmail },
        )
      val notifSettings =
        NotificationSettings(
          osPermissionGranted = extras.osPermissionGranted,
          shippingAlertsEnabled = cloudProfile?.shippingAlertsEnabled ?: false,
          garageSpecialsEnabled = cloudProfile?.garageSpecialsEnabled ?: false,
        )

      val diagnosis =
        if (extras.submittedCode.isBlank()) null
        else RepairBuddyEngine.diagnose(extras.submittedCode, rankedParts, activeVehicle)

      val specials =
        GarageSpecialsEngine.findGarageSpecials(
          savedVehicles = vehicles,
          parts = catalog.parts,
          compatByPart = compatsByPart,
          offersByPart = offersByPart,
        )

      AutoPartUiState(
        isLoading = !extras.initialized,
        userDisplayName = cloudProfile?.displayName?.ifBlank { currentUserDisplayName }
          ?: currentUserDisplayName,
        userEmail = cloudProfile?.email?.ifBlank { currentUserEmail } ?: currentUserEmail,
        cloudError = cloud.cloudError,
        filters = extras.filters,
        savedVehicles = vehicles,
        activeVehicle = activeVehicle,
        allParts = rankedParts,
        filteredParts = filtered,
        topPickPart = topPick,
        cartGroups = cartGroups,
        cartItemCount = cartGroups.sumOf { g -> g.items.sumOf { it.quantity } },
        orders = domainOrders,
        fairCommissionRatePercent = effectiveRate,
        partnerProfile = partnerProfile,
        notificationSettings = notifSettings,
        garageSpecials = specials,
        totalCommissionEarned = domainOrders.sumOf { it.commissionEarned },
        totalSalesVolume = domainOrders.sumOf { it.totalAmount },
        repairBuddyCode = extras.inputCode,
        repairBuddyDiagnosis = diagnosis,
      )
    }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue =
          AutoPartUiState(
            userDisplayName = currentUserDisplayName,
            userEmail = currentUserEmail,
          ),
      )

  private fun applyFiltersAndSort(
    parts: List<PartWithDetails>,
    filters: FilterSettings,
    hasActiveVehicle: Boolean,
  ): List<PartWithDetails> {
    val q = filters.searchQuery.trim().lowercase()
    val filtered =
      parts.filter { item ->
        val matchesCategory =
          when (filters.selectedCategory) {
            "All" -> true
            "Brakes & Suspension" ->
              item.part.category.equals("Brakes", ignoreCase = true) ||
                item.part.category.equals("Suspension", ignoreCase = true)
            "Powertrain" ->
              item.part.category.equals("Engines", ignoreCase = true) ||
                item.part.category.equals("Transmissions", ignoreCase = true) ||
                item.part.category.equals("Engine & Filters", ignoreCase = true)
            "Tires" -> item.part.category.equals("Tires", ignoreCase = true)
            "Salvage Yard" ->
              item.part.category.equals("Salvage Yard", ignoreCase = true) ||
                item.part.conditionTag.contains("Salvage", ignoreCase = true)
            "Ignition & Electrical" ->
              item.part.category.equals("Ignition", ignoreCase = true) ||
                item.part.category.equals("Electrical", ignoreCase = true) ||
                item.part.category.equals("Lighting", ignoreCase = true)
            else -> item.part.category.equals(filters.selectedCategory, ignoreCase = true)
          }

        val matchesQuery =
          q.isEmpty() ||
            item.part.name.lowercase().contains(q) ||
            item.part.brand.lowercase().contains(q) ||
            item.part.partNumber.lowercase().contains(q) ||
            item.part.category.lowercase().contains(q) ||
            item.part.shortDescription.lowercase().contains(q) ||
            item.offers.any { it.supplierName.lowercase().contains(q) }

        val matchesFit =
          if (!hasActiveVehicle || !filters.strictCompatibilityOnly) {
            true
          } else {
            item.compatibilityStatus == CompatibilityStatus.EXACT_FIT ||
              (filters.includeUniversalParts &&
                item.compatibilityStatus == CompatibilityStatus.UNIVERSAL_FIT)
          }

        val matchesShipping =
          !filters.freeShippingOnly || item.offers.any { it.inStock && it.shippingCost == 0.0 }

        val matchesRating = item.averageRating >= filters.minRating

        val matchesMaxPrice =
          filters.maxPrice == null || item.lowestTotalPrice <= filters.maxPrice

        matchesCategory &&
          matchesQuery &&
          matchesFit &&
          matchesShipping &&
          matchesRating &&
          matchesMaxPrice
      }

    return when (filters.sortMode) {
      SortMode.BEST_OVERALL ->
        filtered.sortedWith(
          compareByDescending<PartWithDetails> { it.matchScore }
            .thenByDescending { it.averageRating }
            .thenBy { it.lowestTotalPrice }
        )
      SortMode.TOP_RATED ->
        filtered.sortedWith(
          compareByDescending<PartWithDetails> { it.averageRating }
            .thenByDescending { it.reviewCount }
            .thenByDescending { it.matchScore }
        )
      SortMode.LOWEST_PRICE ->
        filtered.sortedWith(
          compareBy<PartWithDetails> { it.lowestTotalPrice }
            .thenByDescending { it.matchScore }
        )
      SortMode.EXACT_FIT_FIRST ->
        filtered.sortedWith(
          compareBy<PartWithDetails> {
              when (it.compatibilityStatus) {
                CompatibilityStatus.EXACT_FIT -> 0
                CompatibilityStatus.UNIVERSAL_FIT -> 1
                CompatibilityStatus.NO_VEHICLE_SELECTED -> 2
                CompatibilityStatus.NOT_COMPATIBLE -> 3
              }
            }
            .thenByDescending { it.matchScore }
        )
    }
  }

  fun updateSearchQuery(query: String) {
    filterState.value = filterState.value.copy(searchQuery = query)
  }

  fun selectCategory(category: String) {
    filterState.value = filterState.value.copy(selectedCategory = category)
  }

  fun selectSortMode(mode: SortMode) {
    filterState.value = filterState.value.copy(sortMode = mode)
  }

  fun selectPriority(priority: BestPartPriority) {
    filterState.value = filterState.value.copy(priority = priority)
    priorityFlow.value = priority
  }

  fun toggleStrictCompatibility(enabled: Boolean) {
    filterState.value = filterState.value.copy(strictCompatibilityOnly = enabled)
  }

  fun toggleIncludeUniversal(enabled: Boolean) {
    filterState.value = filterState.value.copy(includeUniversalParts = enabled)
  }

  fun toggleFreeShippingOnly(enabled: Boolean) {
    filterState.value = filterState.value.copy(freeShippingOnly = enabled)
  }

  fun setMinRating(minRating: Double) {
    filterState.value = filterState.value.copy(minRating = minRating)
  }

  fun setMaxPrice(maxPrice: Double?) {
    filterState.value = filterState.value.copy(maxPrice = maxPrice)
  }

  fun resetFilters() {
    filterState.value = FilterSettings()
    priorityFlow.value = BestPartPriority.BALANCED
  }

  fun activateVehicle(vehicleId: Int) {
    val docId = vehicleDocIdsByIntId[vehicleId] ?: return
    viewModelScope.launch {
      firestoreRepository
        .activateVehicle(currentUserId, docId)
        .onSuccess { _events.emit(AutoPartEvent.ShowMessage("Active garage vehicle updated")) }
        .onFailure { err ->
          _events.emit(AutoPartEvent.ShowMessage(err.localizedMessage ?: "Failed to update vehicle"))
        }
    }
  }

  fun clearActiveVehicle() {
    viewModelScope.launch {
      firestoreRepository
        .clearActiveVehicles(currentUserId)
        .onSuccess { _events.emit(AutoPartEvent.ShowMessage("Showing parts for all vehicles")) }
        .onFailure { err ->
          _events.emit(AutoPartEvent.ShowMessage(err.localizedMessage ?: "Failed to clear active vehicle"))
        }
    }
  }

  fun addVehicle(
    year: Int,
    make: String,
    model: String,
    engineTrim: String,
    nickname: String,
  ) {
    viewModelScope.launch {
      firestoreRepository
        .addVehicle(
          userId = currentUserId,
          year = year,
          make = make,
          model = model,
          engineTrim = engineTrim,
          nickname = nickname,
          setActive = true,
        )
        .onSuccess { _events.emit(AutoPartEvent.ShowMessage("Added $year $make $model to Garage")) }
        .onFailure { err ->
          _events.emit(AutoPartEvent.ShowMessage(err.localizedMessage ?: "Failed to save vehicle"))
        }
    }
  }

  fun deleteVehicle(vehicleId: Int) {
    val docId = vehicleDocIdsByIntId[vehicleId] ?: return
    viewModelScope.launch {
      firestoreRepository
        .deleteVehicle(currentUserId, docId)
        .onSuccess { _events.emit(AutoPartEvent.ShowMessage("Vehicle removed from Garage")) }
        .onFailure { err ->
          _events.emit(AutoPartEvent.ShowMessage(err.localizedMessage ?: "Failed to remove vehicle"))
        }
    }
  }

  fun addToCart(part: PartEntity, offer: SupplierOfferEntity) {
    viewModelScope.launch {
      firestoreRepository
        .addToCart(currentUserId, part.id, offer.id, 1)
        .onSuccess {
          _events.emit(
            AutoPartEvent.ShowMessage("Added ${part.brand} ${part.partNumber} from ${offer.supplierName}")
          )
        }
        .onFailure { err ->
          _events.emit(AutoPartEvent.ShowMessage(err.localizedMessage ?: "Failed to add to cart"))
        }
    }
  }

  fun updateCartQuantity(cartItemId: Int, newQuantity: Int) {
    val docId = cartDocIdsByIntId[cartItemId] ?: return
    viewModelScope.launch {
      firestoreRepository.updateCartQuantity(currentUserId, docId, newQuantity).onFailure { err ->
        _events.emit(AutoPartEvent.ShowMessage(err.localizedMessage ?: "Failed to update cart"))
      }
    }
  }

  fun removeCartItem(cartItemId: Int) {
    val docId = cartDocIdsByIntId[cartItemId] ?: return
    viewModelScope.launch {
      firestoreRepository.removeCartItem(currentUserId, docId).onFailure { err ->
        _events.emit(AutoPartEvent.ShowMessage(err.localizedMessage ?: "Failed to remove item"))
      }
    }
  }

  fun setFairCommissionRate(ratePercent: Double) {
    val clamped = CommissionCalculator.clampFairRate(ratePercent)
    commissionRateOverrideFlow.value = clamped
    val profile = uiState.value.partnerProfile
    commissionSyncJob?.cancel()
    commissionSyncJob =
      viewModelScope.launch {
        delay(250)
        firestoreRepository
          .saveAffiliateSettings(
            userId = currentUserId,
            fairCommissionRatePercent = clamped,
            partnerTag = profile.partnerTag,
            amazonAssociatesTag = profile.amazonAssociatesTag,
            affiliateNetworkId = profile.affiliateNetworkId,
            payoutContactEmail = profile.payoutContactEmail,
          )
          .onSuccess { commissionRateOverrideFlow.value = null }
      }
  }

  fun savePartnerPayoutProfile(
    partnerTag: String,
    amazonAssociatesTag: String,
    affiliateNetworkId: String,
    payoutContactEmail: String,
  ) {
    val sanitizedPartnerTag = CommissionCalculator.sanitizeTag(partnerTag)
    val rate = uiState.value.fairCommissionRatePercent
    viewModelScope.launch {
      firestoreRepository
        .saveAffiliateSettings(
          userId = currentUserId,
          fairCommissionRatePercent = rate,
          partnerTag = sanitizedPartnerTag,
          amazonAssociatesTag = amazonAssociatesTag.trim(),
          affiliateNetworkId = affiliateNetworkId.trim(),
          payoutContactEmail = payoutContactEmail.trim(),
        )
        .onSuccess {
          _events.emit(
            AutoPartEvent.ShowMessage("Saved partner affiliate IDs to your cloud profile")
          )
        }
        .onFailure { err ->
          _events.emit(
            AutoPartEvent.ShowMessage(err.localizedMessage ?: "Failed to save affiliate profile")
          )
        }
    }
  }

  fun checkoutSupplierGroup(group: SupplierCartGroup) {
    viewModelScope.launch {
      val state = uiState.value
      val vehicleLabel =
        state.activeVehicle?.displayTitle()?.ifBlank { "Universal / Unspecified" }
          ?: "Universal / Unspecified"
      val rate = state.fairCommissionRatePercent
      val profile = state.partnerProfile
      val safeRate = CommissionCalculator.clampFairRate(rate)
      val earned = CommissionCalculator.calculateCommission(group.subtotal, safeRate)
      val taggedUrl =
        CommissionCalculator.appendPartnerTag(
          group.supplierUrl,
          safeRate,
          profile.partnerTag,
          profile.amazonAssociatesTag,
        )
      val summary =
        group.items.joinToString(", ") { "${it.quantity}× ${it.part.brand} ${it.part.partNumber}" }
      val hasPickup =
        group.items.any { it.offer.deliveryEstimate.contains("Pickup", ignoreCase = true) }
      val etaSummary =
        group.items
          .map { "${it.part.brand}: ${it.offer.deliveryEstimate}" }
          .distinct()
          .joinToString(" | ")
      val draftOrder =
        OrderEntity(
          id = "ORD-${UUID.randomUUID().toString().take(6).uppercase()}",
          supplierName = group.supplierName,
          itemsSummary = summary,
          totalAmount = group.grandTotal,
          status = if (hasPickup) "Ready for Pickup" else "Order Confirmed",
          vehicleLabel = vehicleLabel,
          supplierUrl = taggedUrl,
          commissionRatePercent = safeRate,
          commissionEarned = earned,
          estimatedArrival = etaSummary,
        )
      val cartDocIds = latestCartDocIdsBySupplier[group.supplierName].orEmpty()
      firestoreRepository
        .placeOrderAndClearCart(currentUserId, draftOrder, cartDocIds)
        .onSuccess { savedOrder ->
          val notif = state.notificationSettings
          if (notif.osPermissionGranted && notif.shippingAlertsEnabled) {
            notificationBridge.sendShippingNotification(savedOrder)
          }
          _events.emit(AutoPartEvent.OrderCompleted(savedOrder))
        }
        .onFailure { err ->
          _events.emit(
            AutoPartEvent.ShowMessage(err.localizedMessage ?: "Failed to record order in cloud")
          )
        }
    }
  }

  fun instantBuyFromSupplier(part: PartEntity, offer: SupplierOfferEntity) {
    viewModelScope.launch {
      val state = uiState.value
      val vehicleLabel =
        state.activeVehicle?.displayTitle()?.ifBlank { "Universal / Unspecified" }
          ?: "Universal / Unspecified"
      val safeRate = CommissionCalculator.clampFairRate(state.fairCommissionRatePercent)
      val profile = state.partnerProfile
      val earned = CommissionCalculator.calculateCommission(offer.price, safeRate)
      val taggedUrl =
        CommissionCalculator.appendPartnerTag(
          offer.supplierUrl,
          safeRate,
          profile.partnerTag,
          profile.amazonAssociatesTag,
        )
      val hasPickup = offer.deliveryEstimate.contains("Pickup", ignoreCase = true)
      val draftOrder =
        OrderEntity(
          id = "ORD-${UUID.randomUUID().toString().take(6).uppercase()}",
          supplierName = offer.supplierName,
          itemsSummary = "1× ${part.brand} ${part.name} (${part.partNumber})",
          totalAmount = offer.price + offer.shippingCost,
          status = if (hasPickup) "Ready for Pickup" else "Order Confirmed",
          vehicleLabel = vehicleLabel,
          supplierUrl = taggedUrl,
          commissionRatePercent = safeRate,
          commissionEarned = earned,
          estimatedArrival = offer.deliveryEstimate,
        )
      firestoreRepository
        .placeOrderAndClearCart(currentUserId, draftOrder)
        .onSuccess { savedOrder ->
          val notif = state.notificationSettings
          if (notif.osPermissionGranted && notif.shippingAlertsEnabled) {
            notificationBridge.sendShippingNotification(savedOrder)
          }
          _events.emit(AutoPartEvent.OrderCompleted(savedOrder))
        }
        .onFailure { err ->
          _events.emit(
            AutoPartEvent.ShowMessage(err.localizedMessage ?: "Failed to place express order")
          )
        }
    }
  }

  fun refreshNotificationPermission(enableDefaultsOnGrant: Boolean = false) {
    val granted = notificationBridge.hasNotificationPermission()
    osNotificationPermissionFlow.value = granted
    if (enableDefaultsOnGrant && granted) {
      viewModelScope.launch {
        firestoreRepository.saveNotificationSettings(
          userId = currentUserId,
          shippingAlertsEnabled = true,
          garageSpecialsEnabled = true,
        )
      }
    }
  }

  fun setShippingAlertsEnabled(enabled: Boolean) {
    osNotificationPermissionFlow.value = notificationBridge.hasNotificationPermission()
    val currentSpecials = latestCloudProfile?.garageSpecialsEnabled ?: false
    viewModelScope.launch {
      firestoreRepository
        .saveNotificationSettings(
          userId = currentUserId,
          shippingAlertsEnabled = enabled,
          garageSpecialsEnabled = currentSpecials,
        )
        .onFailure { err ->
          _events.emit(
            AutoPartEvent.ShowMessage(err.localizedMessage ?: "Failed to update notification setting")
          )
        }
    }
  }

  fun setGarageSpecialsEnabled(enabled: Boolean) {
    osNotificationPermissionFlow.value = notificationBridge.hasNotificationPermission()
    val currentShipping = latestCloudProfile?.shippingAlertsEnabled ?: false
    viewModelScope.launch {
      firestoreRepository
        .saveNotificationSettings(
          userId = currentUserId,
          shippingAlertsEnabled = currentShipping,
          garageSpecialsEnabled = enabled,
        )
        .onFailure { err ->
          _events.emit(
            AutoPartEvent.ShowMessage(err.localizedMessage ?: "Failed to update specials alert")
          )
        }
    }
  }

  fun sendGarageSpecialNotificationNow() {
    viewModelScope.launch {
      val settings = uiState.value.notificationSettings
      if (!notificationBridge.hasNotificationPermission()) {
        _events.emit(
          AutoPartEvent.ShowMessage("Please allow notifications first to receive sale alerts")
        )
        return@launch
      }
      if (!settings.garageSpecialsEnabled) {
        _events.emit(
          AutoPartEvent.ShowMessage("Enable Garage Specials alerts above to receive sale notices")
        )
        return@launch
      }
      val topDeal = uiState.value.garageSpecials.firstOrNull()
      if (topDeal == null) {
        _events.emit(
          AutoPartEvent.ShowMessage("Save a vehicle in your Garage to match parts on sale")
        )
        return@launch
      }
      val sent =
        notificationBridge.sendGarageSpecialNotification(
          notificationId = 2000 + topDeal.vehicleId,
          vehicleLabel = topDeal.vehicleLabel,
          partName = "${topDeal.brand} ${topDeal.partName}",
          supplierName = topDeal.supplierName,
          salePrice = topDeal.salePrice,
          discountPercent = topDeal.discountPercent,
          eta = topDeal.deliveryEstimate,
        )
      if (sent) {
        _events.emit(
          AutoPartEvent.ShowMessage(
            "Sent alert: ${topDeal.discountPercent}% off ${topDeal.brand} for ${topDeal.vehicleLabel}"
          )
        )
      }
    }
  }

  fun sendShippingUpdateAlertNow() {
    viewModelScope.launch {
      val settings = uiState.value.notificationSettings
      if (!notificationBridge.hasNotificationPermission()) {
        _events.emit(
          AutoPartEvent.ShowMessage("Please allow notifications first for shipping updates")
        )
        return@launch
      }
      if (!settings.shippingAlertsEnabled) {
        _events.emit(
          AutoPartEvent.ShowMessage("Enable Shipping & ETA alerts to receive order updates")
        )
        return@launch
      }
      val latestOrder = uiState.value.orders.firstOrNull()
      if (latestOrder == null) {
        _events.emit(
          AutoPartEvent.ShowMessage(
            "Shipping alerts are active and will notify you as soon as an order is placed"
          )
        )
        return@launch
      }
      val sent = notificationBridge.sendShippingNotification(latestOrder)
      if (sent) {
        _events.emit(
          AutoPartEvent.ShowMessage("Dispatched shipping ETA notification for ${latestOrder.id}")
        )
      }
    }
  }

  fun submitReview(
    partId: String,
    authorName: String,
    vehicleLabel: String,
    rating: Int,
    title: String,
    comment: String,
    mileageDriven: String,
  ) {
    viewModelScope.launch {
      firestoreRepository
        .submitReview(
          userId = currentUserId,
          partId = partId,
          authorName = authorName.ifBlank { currentUserDisplayName },
          vehicleLabel = vehicleLabel,
          rating = rating,
          title = title,
          comment = comment,
          mileageDriven = mileageDriven,
        )
        .onSuccess {
          _events.emit(AutoPartEvent.ShowMessage("Review published to cloud! Match score updated."))
        }
        .onFailure { err ->
          _events.emit(
            AutoPartEvent.ShowMessage(err.localizedMessage ?: "Failed to publish review")
          )
        }
    }
  }

  fun markReviewHelpful(reviewId: Int) {
    viewModelScope.launch {
      if (reviewId < 0) {
        val docId = reviewDocIdsByIntId[reviewId] ?: return@launch
        firestoreRepository.incrementReviewHelpful(currentUserId, docId)
      } else {
        catalogRepository.incrementSeedReviewHelpful(reviewId)
      }
    }
  }

  fun updateRepairBuddyCode(code: String) {
    repairBuddyCodeFlow.value = code.uppercase().take(8)
  }

  fun diagnoseRepairBuddyCode(codeOverride: String? = null) {
    val target = (codeOverride ?: repairBuddyCodeFlow.value).trim().uppercase()
    repairBuddyCodeFlow.value = target
    submittedObdCodeFlow.value = target
  }

  private data class CloudResult<T>(
    val value: T,
    val error: String?,
  )

  private data class CatalogBundle(
    val parts: List<PartEntity>,
    val compats: List<PartCompatibilityEntity>,
    val offers: List<SupplierOfferEntity>,
    val seedReviews: List<ReviewEntity>,
  )

  private data class CloudBundle(
    val profile: CloudUserProfile?,
    val vehicles: List<CloudSavedVehicle>,
    val cartItems: List<CloudCartItem>,
    val orders: List<CloudOrder>,
    val reviews: List<CloudReview>,
    val cloudError: String?,
  )

  private data class UiExtras(
    val initialized: Boolean,
    val filters: FilterSettings,
    val priority: BestPartPriority,
    val osPermissionGranted: Boolean,
    val commissionRateOverride: Double?,
    val inputCode: String,
    val submittedCode: String,
  )

  private companion object {
    const val TAG = "AutoPartViewModel"
    const val STOP_TIMEOUT_MILLIS = 5000L
  }
}
