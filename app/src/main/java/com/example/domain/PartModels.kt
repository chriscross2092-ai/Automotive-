package com.example.domain

import com.example.data.local.PartCompatibilityEntity
import com.example.data.local.PartEntity
import com.example.data.local.ReviewEntity
import com.example.data.local.SavedVehicleEntity
import com.example.data.local.SupplierOfferEntity

enum class CompatibilityStatus {
  EXACT_FIT,
  UNIVERSAL_FIT,
  NOT_COMPATIBLE,
  NO_VEHICLE_SELECTED,
}

enum class SortMode(val label: String) {
  BEST_OVERALL("Best Overall"),
  TOP_RATED("Top Reviews"),
  LOWEST_PRICE("Lowest Price"),
  EXACT_FIT_FIRST("Exact Fit First"),
}

enum class BestPartPriority(val label: String, val subtitle: String) {
  BALANCED("Balanced Best", "40% Reviews • 35% Price • 25% Fit"),
  BEST_PRICE("Price Priority", "60% Price • 25% Reviews • 15% Fit"),
  TOP_REVIEWS("Reviews Priority", "60% Reviews • 20% Price • 20% Fit"),
  COMPATIBILITY_FIRST("Fitment Priority", "45% Fit • 35% Reviews • 20% Price"),
}

data class ScoreBreakdown(
  val reviewScore: Int,
  val priceScore: Int,
  val fitmentScore: Int,
  val totalMatchScore: Int,
)

data class PartWithDetails(
  val part: PartEntity,
  val compatibilities: List<PartCompatibilityEntity>,
  val offers: List<SupplierOfferEntity>,
  val reviews: List<ReviewEntity>,
  val averageRating: Double,
  val reviewCount: Int,
  val lowestTotalPrice: Double,
  val bestOffer: SupplierOfferEntity?,
  val compatibilityStatus: CompatibilityStatus,
  val fitmentDetailNote: String,
  val scoreBreakdown: ScoreBreakdown,
) {
  val matchScore: Int
    get() = scoreBreakdown.totalMatchScore
}

data class CartItemDetail(
  val cartItemId: Int,
  val part: PartEntity,
  val offer: SupplierOfferEntity,
  val quantity: Int,
  val compatibilityStatus: CompatibilityStatus,
) {
  val itemTotal: Double
    get() = (offer.price * quantity) + offer.shippingCost
}

data class SupplierCartGroup(
  val supplierName: String,
  val supplierUrl: String,
  val items: List<CartItemDetail>,
  val subtotal: Double,
  val shippingTotal: Double,
) {
  val grandTotal: Double
    get() = subtotal + shippingTotal
}

data class GarageRecommendation(
  val vehicle: SavedVehicleEntity,
  val topPart: PartWithDetails,
)
