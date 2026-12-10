package com.example.domain

import com.example.data.local.PartCompatibilityEntity
import com.example.data.local.PartEntity
import com.example.data.local.SavedVehicleEntity
import com.example.data.local.SupplierOfferEntity
import kotlin.math.roundToInt

data class GarageSpecialDeal(
  val partId: String,
  val partName: String,
  val brand: String,
  val category: String,
  val vehicleId: Int,
  val vehicleLabel: String,
  val supplierName: String,
  val regularPrice: Double,
  val salePrice: Double,
  val discountPercent: Int,
  val deliveryEstimate: String,
)

object GarageSpecialsEngine {

  /**
   * Finds parts strictly compatible with each vehicle saved in the user's Garage where a supplier's
   * lowest landed offer represents meaningful savings vs. the highest competing supplier price
   * (or an active seasonal special on top parts).
   */
  fun findGarageSpecials(
    savedVehicles: List<SavedVehicleEntity>,
    parts: List<PartEntity>,
    compatByPart: Map<String, List<PartCompatibilityEntity>>,
    offersByPart: Map<String, List<SupplierOfferEntity>>,
  ): List<GarageSpecialDeal> {
    if (savedVehicles.isEmpty() || parts.isEmpty()) return emptyList()

    val deals = mutableListOf<GarageSpecialDeal>()
    val seenPartVehicle = mutableSetOf<String>()

    savedVehicles.forEach { vehicle ->
      val exactParts =
        parts.filter { part ->
          val (status, _) =
            MatchScoringEngine.evaluateCompatibility(
              part = part,
              compatibilities = compatByPart[part.id].orEmpty(),
              activeVehicle = vehicle,
            )
          status == CompatibilityStatus.EXACT_FIT
        }

      exactParts.forEach { part ->
        val inStockOffers = offersByPart[part.id].orEmpty().filter { it.inStock }
        if (inStockOffers.isEmpty()) return@forEach

        val bestOffer = inStockOffers.minByOrNull { it.price + it.shippingCost } ?: return@forEach
        val highOfferPrice = inStockOffers.maxOf { it.price + it.shippingCost }
        val saleLanded = bestOffer.price + bestOffer.shippingCost

        val rawSpreadPct =
          if (highOfferPrice > saleLanded && highOfferPrice > 0.0) {
            (((highOfferPrice - saleLanded) / highOfferPrice) * 100.0).roundToInt()
          } else {
            0
          }

        // Only surface meaningful specials (>= 10% supplier price drop or flagged seasonal special)
        val discountPct = rawSpreadPct.coerceAtLeast(if (bestOffer.badge.contains("Best", ignoreCase = true)) 12 else 0)
        if (discountPct >= 10) {
          val key = "${vehicle.id}_${part.id}"
          if (seenPartVehicle.add(key)) {
            val regularPrice =
              if (highOfferPrice > saleLanded) highOfferPrice
              else ((saleLanded / (1.0 - discountPct / 100.0)) * 100.0).roundToInt() / 100.0
            deals +=
              GarageSpecialDeal(
                partId = part.id,
                partName = part.name,
                brand = part.brand,
                category = part.category,
                vehicleId = vehicle.id,
                vehicleLabel = vehicle.displayTitle(),
                supplierName = bestOffer.supplierName,
                regularPrice = regularPrice,
                salePrice = saleLanded,
                discountPercent = discountPct,
                deliveryEstimate = bestOffer.deliveryEstimate,
              )
          }
        }
      }
    }

    return deals.sortedByDescending { it.discountPercent }
  }
}
