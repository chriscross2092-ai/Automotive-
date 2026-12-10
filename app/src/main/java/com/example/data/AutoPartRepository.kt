package com.example.data

import com.example.data.local.AutoPartDao
import com.example.data.local.CartItemEntity
import com.example.data.local.CatalogSeedData
import com.example.data.local.OrderEntity
import com.example.data.local.PartCompatibilityEntity
import com.example.data.local.PartEntity
import com.example.data.local.ReviewEntity
import com.example.data.local.SavedVehicleEntity
import com.example.data.local.SupplierOfferEntity
import com.example.domain.BestPartPriority
import com.example.domain.CartItemDetail
import com.example.domain.MatchScoringEngine
import com.example.domain.PartWithDetails
import com.example.domain.SupplierCartGroup
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class AutoPartRepository(private val dao: AutoPartDao) {

  private val seedMutex = Mutex()

  suspend fun ensureSeeded() {
    seedMutex.withLock {
      withContext(Dispatchers.IO) {
        val isFirstLaunch = dao.countParts() == 0
        if (isFirstLaunch || !dao.hasPart("part_salvage_camry_engine") || !dao.hasPart("part_michelin_defender2")) {
          val missingParts =
            CatalogSeedData.parts.filter { !dao.hasPart(it.id) }
          if (missingParts.isNotEmpty()) {
            val missingIds = missingParts.map { it.id }.toSet()
            dao.insertParts(missingParts)
            dao.insertCompatibility(
              CatalogSeedData.compatibility.filter { it.partId in missingIds }
            )
            dao.insertSupplierOffers(
              CatalogSeedData.supplierOffers.filter { it.partId in missingIds }
            )
            dao.insertReviews(
              CatalogSeedData.reviews.filter { it.partId in missingIds }
            )
          }
          if (isFirstLaunch) {
            CatalogSeedData.defaultGarageVehicles.forEach { dao.insertVehicle(it) }
          }
        }
      }
    }
  }

  val savedVehicles: Flow<List<SavedVehicleEntity>> = dao.observeSavedVehicles()
  val orders: Flow<List<OrderEntity>> = dao.observeOrders()

  fun observeAllParts(): Flow<List<PartEntity>> = dao.observeAllParts()

  fun observeAllCompatibility(): Flow<List<PartCompatibilityEntity>> = dao.observeAllCompatibility()

  fun observeAllSupplierOffers(): Flow<List<SupplierOfferEntity>> = dao.observeAllSupplierOffers()

  fun observeSeedReviews(): Flow<List<ReviewEntity>> = dao.observeAllReviews()

  suspend fun incrementSeedReviewHelpful(reviewId: Int) {
    dao.incrementReviewHelpful(reviewId)
  }

  fun observeCatalogWithRanking(priorityFlow: Flow<BestPartPriority>): Flow<List<PartWithDetails>> {
    val baseDataFlow =
      combine(
        dao.observeAllParts(),
        dao.observeAllCompatibility(),
        dao.observeAllSupplierOffers(),
        dao.observeAllReviews(),
        dao.observeSavedVehicles(),
      ) { parts, compats, offers, reviews, vehicles ->
        CatalogSnapshot(parts, compats, offers, reviews, vehicles)
      }

    return combine(baseDataFlow, priorityFlow) { snapshot, priority ->
      val activeVehicle = snapshot.vehicles.firstOrNull { it.isActive }
      MatchScoringEngine.buildRankedParts(
        parts = snapshot.parts,
        compatByPart = snapshot.compats.groupBy { it.partId },
        offersByPart = snapshot.offers.groupBy { it.partId },
        reviewsByPart = snapshot.reviews.groupBy { it.partId },
        activeVehicle = activeVehicle,
        priority = priority,
      )
    }
  }

  fun observeGarageSpecials(): Flow<List<com.example.domain.GarageSpecialDeal>> {
    return combine(
      dao.observeSavedVehicles(),
      dao.observeAllParts(),
      dao.observeAllCompatibility(),
      dao.observeAllSupplierOffers(),
    ) { vehicles, parts, compats, offers ->
      com.example.domain.GarageSpecialsEngine.findGarageSpecials(
        savedVehicles = vehicles,
        parts = parts,
        compatByPart = compats.groupBy { it.partId },
        offersByPart = offers.groupBy { it.partId },
      )
    }
  }

  fun observeCartGroups(): Flow<List<SupplierCartGroup>> {
    return combine(
      dao.observeCartItems(),
      dao.observeAllParts(),
      dao.observeAllSupplierOffers(),
      dao.observeAllCompatibility(),
      dao.observeSavedVehicles(),
    ) { cartItems, parts, offers, compats, vehicles ->
      val partsById = parts.associateBy { it.id }
      val offersById = offers.associateBy { it.id }
      val compatsByPart = compats.groupBy { it.partId }
      val activeVehicle = vehicles.firstOrNull { it.isActive }

      val details =
        cartItems.mapNotNull { cart ->
          val part = partsById[cart.partId] ?: return@mapNotNull null
          val offer = offersById[cart.offerId] ?: return@mapNotNull null
          val (compatStatus, _) =
            MatchScoringEngine.evaluateCompatibility(
              part = part,
              compatibilities = compatsByPart[part.id].orEmpty(),
              activeVehicle = activeVehicle,
            )
          CartItemDetail(
            cartItemId = cart.id,
            part = part,
            offer = offer,
            quantity = cart.quantity,
            compatibilityStatus = compatStatus,
          )
        }

      details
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
    }
  }

  suspend fun addVehicle(
    year: Int,
    make: String,
    model: String,
    engineTrim: String,
    nickname: String,
    setActive: Boolean = true,
  ) {
    if (setActive) {
      dao.clearActiveVehicles()
    }
    dao.insertVehicle(
      SavedVehicleEntity(
        year = year,
        make = make.trim(),
        model = model.trim(),
        engineTrim = engineTrim.trim(),
        nickname = nickname.trim(),
        isActive = setActive,
      )
    )
  }

  suspend fun activateVehicle(vehicleId: Int) {
    dao.activateVehicle(vehicleId)
  }

  suspend fun clearActiveVehicle() {
    dao.clearActiveVehicles()
  }

  suspend fun deleteVehicle(vehicleId: Int) {
    dao.deleteVehicle(vehicleId)
  }

  suspend fun addToCart(partId: String, offerId: String, quantity: Int = 1) {
    val existing = dao.findCartItem(partId, offerId)
    if (existing != null) {
      dao.updateCartItemQuantity(existing.id, existing.quantity + quantity)
    } else {
      dao.insertCartItem(
        CartItemEntity(partId = partId, offerId = offerId, quantity = quantity)
      )
    }
  }

  suspend fun updateCartQuantity(cartItemId: Int, newQuantity: Int) {
    if (newQuantity <= 0) {
      dao.deleteCartItem(cartItemId)
    } else {
      dao.updateCartItemQuantity(cartItemId, newQuantity)
    }
  }

  suspend fun removeCartItem(cartItemId: Int) {
    dao.deleteCartItem(cartItemId)
  }

  suspend fun checkoutSupplierGroup(
    group: SupplierCartGroup,
    activeVehicleLabel: String,
    commissionRatePercent: Double,
    partnerTag: String = com.example.domain.CommissionCalculator.DEFAULT_PARTNER_TAG,
    amazonTag: String = "",
  ): OrderEntity {
    val safeRate = com.example.domain.CommissionCalculator.clampFairRate(commissionRatePercent)
    val earned = com.example.domain.CommissionCalculator.calculateCommission(group.subtotal, safeRate)
    val taggedUrl =
      com.example.domain.CommissionCalculator.appendPartnerTag(
        group.supplierUrl,
        safeRate,
        partnerTag,
        amazonTag,
      )
    val summary = group.items.joinToString(", ") { "${it.quantity}× ${it.part.brand} ${it.part.partNumber}" }
    val hasPickup = group.items.any { it.offer.deliveryEstimate.contains("Pickup", ignoreCase = true) }
    val etaSummary =
      group.items
        .map { "${it.part.brand}: ${it.offer.deliveryEstimate}" }
        .distinct()
        .joinToString(" | ")
    val order =
      OrderEntity(
        id = "ORD-${UUID.randomUUID().toString().take(6).uppercase()}",
        supplierName = group.supplierName,
        itemsSummary = summary,
        totalAmount = group.grandTotal,
        status = if (hasPickup) "Ready for Pickup" else "Order Confirmed",
        vehicleLabel = activeVehicleLabel.ifBlank { "Universal / Unspecified" },
        supplierUrl = taggedUrl,
        commissionRatePercent = safeRate,
        commissionEarned = earned,
        estimatedArrival = etaSummary,
      )
    dao.insertOrder(order)
    dao.clearCartForSupplier(group.supplierName)
    return order
  }

  suspend fun instantBuyFromSupplier(
    part: PartEntity,
    offer: SupplierOfferEntity,
    activeVehicleLabel: String,
    commissionRatePercent: Double,
    partnerTag: String = com.example.domain.CommissionCalculator.DEFAULT_PARTNER_TAG,
    amazonTag: String = "",
  ): OrderEntity {
    val safeRate = com.example.domain.CommissionCalculator.clampFairRate(commissionRatePercent)
    val earned = com.example.domain.CommissionCalculator.calculateCommission(offer.price, safeRate)
    val taggedUrl =
      com.example.domain.CommissionCalculator.appendPartnerTag(
        offer.supplierUrl,
        safeRate,
        partnerTag,
        amazonTag,
      )
    val hasPickup = offer.deliveryEstimate.contains("Pickup", ignoreCase = true)
    val order =
      OrderEntity(
        id = "ORD-${UUID.randomUUID().toString().take(6).uppercase()}",
        supplierName = offer.supplierName,
        itemsSummary = "1× ${part.brand} ${part.name} (${part.partNumber})",
        totalAmount = offer.price + offer.shippingCost,
        status = if (hasPickup) "Ready for Pickup" else "Order Confirmed",
        vehicleLabel = activeVehicleLabel.ifBlank { "Universal / Unspecified" },
        supplierUrl = taggedUrl,
        commissionRatePercent = safeRate,
        commissionEarned = earned,
        estimatedArrival = offer.deliveryEstimate,
      )
    dao.insertOrder(order)
    return order
  }

  suspend fun submitReview(
    partId: String,
    authorName: String,
    vehicleLabel: String,
    rating: Int,
    title: String,
    comment: String,
    mileageDriven: String,
  ) {
    dao.insertReview(
      ReviewEntity(
        partId = partId,
        authorName = authorName.trim().ifBlank { "Verified Driver" },
        vehicleLabel = vehicleLabel.trim().ifBlank { "Verified Vehicle" },
        rating = rating.coerceIn(1, 5),
        title = title.trim(),
        comment = comment.trim(),
        verifiedPurchase = true,
        helpfulCount = 1,
        mileageDriven = mileageDriven.trim().ifBlank { "New Install" },
        createdAtMillis = System.currentTimeMillis(),
      )
    )
  }

  suspend fun markReviewHelpful(reviewId: Int) {
    dao.incrementReviewHelpful(reviewId)
  }

  private data class CatalogSnapshot(
    val parts: List<PartEntity>,
    val compats: List<PartCompatibilityEntity>,
    val offers: List<SupplierOfferEntity>,
    val reviews: List<ReviewEntity>,
    val vehicles: List<SavedVehicleEntity>,
  )
}
