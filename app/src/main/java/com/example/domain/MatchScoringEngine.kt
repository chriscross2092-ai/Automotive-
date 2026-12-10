package com.example.domain

import com.example.data.local.PartCompatibilityEntity
import com.example.data.local.PartEntity
import com.example.data.local.ReviewEntity
import com.example.data.local.SavedVehicleEntity
import com.example.data.local.SupplierOfferEntity
import kotlin.math.roundToInt

object MatchScoringEngine {

  fun evaluateCompatibility(
    part: PartEntity,
    compatibilities: List<PartCompatibilityEntity>,
    activeVehicle: SavedVehicleEntity?,
  ): Pair<CompatibilityStatus, String> {
    if (activeVehicle == null) {
      return if (part.isUniversal) {
        CompatibilityStatus.UNIVERSAL_FIT to "Universal fitment • Select a vehicle to confirm"
      } else {
        CompatibilityStatus.NO_VEHICLE_SELECTED to "Select a vehicle in Garage to verify exact fitment"
      }
    }

    if (part.isUniversal) {
      return CompatibilityStatus.UNIVERSAL_FIT to "Universal fit for ${activeVehicle.displayTitle()}"
    }

    val match =
      compatibilities.firstOrNull { compat ->
        activeVehicle.year in compat.yearStart..compat.yearEnd &&
          compat.make.equals(activeVehicle.make, ignoreCase = true) &&
          compat.model.equals(activeVehicle.model, ignoreCase = true) &&
          trimMatches(compat.engineTrim, activeVehicle.engineTrim)
      }

    return if (match != null) {
      val note =
        match.fitmentNotes.ifBlank { "Direct OEM fit for ${activeVehicle.fullDisplay()}" }
      CompatibilityStatus.EXACT_FIT to note
    } else {
      CompatibilityStatus.NOT_COMPATIBLE to
        "Does not match ${activeVehicle.displayTitle()} (${part.position})"
    }
  }

  private fun trimMatches(compatTrim: String, vehicleTrim: String): Boolean {
    if (compatTrim.isBlank() || vehicleTrim.isBlank()) return true
    val normalizedCompat = compatTrim.trim().lowercase()
    val normalizedVehicle = vehicleTrim.trim().lowercase()
    if (normalizedVehicle.contains(normalizedCompat) ||
      normalizedCompat.contains(normalizedVehicle)
    ) {
      return true
    }
    val compatTokens = normalizedCompat.split(" ").filter { it.length >= 2 }
    val vehicleTokens = normalizedVehicle.split(" ").filter { it.length >= 2 }
    return compatTokens.isNotEmpty() &&
      (compatTokens.all { token -> vehicleTokens.any { it == token } } ||
        vehicleTokens.all { token -> compatTokens.any { it == token } })
  }

  fun buildRankedParts(
    parts: List<PartEntity>,
    compatByPart: Map<String, List<PartCompatibilityEntity>>,
    offersByPart: Map<String, List<SupplierOfferEntity>>,
    reviewsByPart: Map<String, List<ReviewEntity>>,
    activeVehicle: SavedVehicleEntity?,
    priority: BestPartPriority,
  ): List<PartWithDetails> {
    if (parts.isEmpty()) return emptyList()

    val minPriceByCategory = mutableMapOf<String, Double>()
    val maxPriceByCategory = mutableMapOf<String, Double>()

    parts.forEach { part ->
      val offers = offersByPart[part.id].orEmpty().filter { it.inStock }
      val lowest = offers.minOfOrNull { it.price + it.shippingCost } ?: Double.MAX_VALUE
      if (lowest < Double.MAX_VALUE) {
        val currentMin = minPriceByCategory[part.category]
        val currentMax = maxPriceByCategory[part.category]
        if (currentMin == null || lowest < currentMin) minPriceByCategory[part.category] = lowest
        if (currentMax == null || lowest > currentMax) maxPriceByCategory[part.category] = lowest
      }
    }

    return parts.map { part ->
      val compatibilities = compatByPart[part.id].orEmpty()
      val offers =
        offersByPart[part.id]
          .orEmpty()
          .sortedWith(
            compareBy<SupplierOfferEntity> { !it.inStock }
              .thenBy { it.price + it.shippingCost }
          )
      val reviews = reviewsByPart[part.id].orEmpty().sortedByDescending { it.helpfulCount }
      val avgRating =
        if (reviews.isEmpty()) 0.0 else reviews.map { it.rating }.average()
      val bestOffer = offers.firstOrNull { it.inStock } ?: offers.firstOrNull()
      val lowestTotal = bestOffer?.let { it.price + it.shippingCost } ?: 0.0

      val (compatStatus, fitmentNote) = evaluateCompatibility(part, compatibilities, activeVehicle)

      val reviewScore = computeReviewScore(avgRating, reviews.size)
      val priceScore =
        computePriceScore(
          lowestTotal = lowestTotal,
          hasFreeShipping = bestOffer?.shippingCost == 0.0,
          categoryMin = minPriceByCategory[part.category] ?: lowestTotal,
          categoryMax = maxPriceByCategory[part.category] ?: lowestTotal,
        )
      val fitmentScore =
        when (compatStatus) {
          CompatibilityStatus.EXACT_FIT -> 100
          CompatibilityStatus.UNIVERSAL_FIT -> 85
          CompatibilityStatus.NO_VEHICLE_SELECTED -> 72
          CompatibilityStatus.NOT_COMPATIBLE -> 15
        }

      val weightedTotal =
        when (priority) {
          BestPartPriority.BALANCED ->
            reviewScore * 0.40 + priceScore * 0.35 + fitmentScore * 0.25
          BestPartPriority.BEST_PRICE ->
            reviewScore * 0.25 + priceScore * 0.60 + fitmentScore * 0.15
          BestPartPriority.TOP_REVIEWS ->
            reviewScore * 0.60 + priceScore * 0.20 + fitmentScore * 0.20
          BestPartPriority.COMPATIBILITY_FIRST ->
            reviewScore * 0.35 + priceScore * 0.20 + fitmentScore * 0.45
        }.roundToInt().coerceIn(0, 100)

      PartWithDetails(
        part = part,
        compatibilities = compatibilities,
        offers = offers,
        reviews = reviews,
        averageRating = avgRating,
        reviewCount = reviews.size,
        lowestTotalPrice = lowestTotal,
        bestOffer = bestOffer,
        compatibilityStatus = compatStatus,
        fitmentDetailNote = fitmentNote,
        scoreBreakdown =
          ScoreBreakdown(
            reviewScore = reviewScore,
            priceScore = priceScore,
            fitmentScore = fitmentScore,
            totalMatchScore = weightedTotal,
          ),
      )
    }
  }

  private fun computeReviewScore(avgRating: Double, reviewCount: Int): Int {
    if (reviewCount == 0) return 50
    val priorMean = 4.2
    val priorWeight = 2.0
    val bayesian =
      ((reviewCount * avgRating) + (priorWeight * priorMean)) / (reviewCount + priorWeight)
    return (((bayesian - 1.0) / 4.0) * 100.0).roundToInt().coerceIn(10, 100)
  }

  private fun computePriceScore(
    lowestTotal: Double,
    hasFreeShipping: Boolean,
    categoryMin: Double,
    categoryMax: Double,
  ): Int {
    if (lowestTotal <= 0.0) return 50
    val range = (categoryMax - categoryMin).coerceAtLeast(1.0)
    val relative =
      if (categoryMax <= categoryMin) 1.0 else 1.0 - ((lowestTotal - categoryMin) / range)
    val baseScore = (52.0 + relative * 44.0).roundToInt()
    val shippingBonus = if (hasFreeShipping) 4 else 0
    return (baseScore + shippingBonus).coerceIn(35, 100)
  }
}
