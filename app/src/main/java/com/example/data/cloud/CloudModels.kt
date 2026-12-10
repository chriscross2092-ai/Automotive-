package com.example.data.cloud

import androidx.annotation.Keep
import com.example.data.local.OrderEntity
import com.example.data.local.ReviewEntity
import com.example.data.local.SavedVehicleEntity
import com.example.domain.CommissionCalculator
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import kotlin.math.abs

@Keep
@IgnoreExtraProperties
data class CloudUserProfile(
  @DocumentId val id: String = "",
  val userId: String = "",
  val displayName: String = "",
  val email: String = "",
  val fairCommissionRatePercent: Double = CommissionCalculator.DEFAULT_FAIR_RATE_PERCENT,
  val partnerTag: String = CommissionCalculator.DEFAULT_PARTNER_TAG,
  val amazonAssociatesTag: String = "",
  val affiliateNetworkId: String = "",
  val payoutContactEmail: String = "",
  val shippingAlertsEnabled: Boolean = false,
  val garageSpecialsEnabled: Boolean = false,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CloudSavedVehicle(
  @DocumentId val id: String = "",
  val userId: String = "",
  val year: Long = 2021L,
  val make: String = "",
  val model: String = "",
  val engineTrim: String = "",
  val nickname: String = "",
  val active: Boolean = false,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun stableIntId(): Int {
    val raw = abs(id.hashCode())
    return if (raw == 0) 1 else raw
  }

  fun toDomainEntity(): SavedVehicleEntity =
    SavedVehicleEntity(
      id = stableIntId(),
      year = year.toInt().coerceIn(1960, 2030),
      make = make,
      model = model,
      engineTrim = engineTrim,
      nickname = nickname,
      isActive = active,
    )
}

@Keep
@IgnoreExtraProperties
data class CloudCartItem(
  @DocumentId val id: String = "",
  val userId: String = "",
  val partId: String = "",
  val offerId: String = "",
  val quantity: Long = 1L,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun stableIntId(): Int {
    val raw = abs(id.hashCode())
    return if (raw == 0) 1 else raw
  }
}

@Keep
@IgnoreExtraProperties
data class CloudOrder(
  @DocumentId val id: String = "",
  val userId: String = "",
  val supplierName: String = "",
  val itemsSummary: String = "",
  val totalAmount: Double = 0.0,
  val status: String = "Order Confirmed",
  val vehicleLabel: String = "",
  val supplierUrl: String = "",
  val commissionRatePercent: Double = CommissionCalculator.DEFAULT_FAIR_RATE_PERCENT,
  val commissionEarned: Double = 0.0,
  val estimatedArrival: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toDomainEntity(): OrderEntity =
    OrderEntity(
      id = id,
      supplierName = supplierName,
      itemsSummary = itemsSummary,
      totalAmount = totalAmount,
      status = status,
      vehicleLabel = vehicleLabel,
      supplierUrl = supplierUrl,
      orderedAtMillis = createdAt?.toDate()?.time ?: System.currentTimeMillis(),
      commissionRatePercent = commissionRatePercent,
      commissionEarned = commissionEarned,
      estimatedArrival = estimatedArrival,
    )
}

@Keep
@IgnoreExtraProperties
data class CloudReview(
  @DocumentId val id: String = "",
  val userId: String = "",
  val partId: String = "",
  val authorName: String = "",
  val vehicleLabel: String = "",
  val rating: Long = 5L,
  val title: String = "",
  val comment: String = "",
  val verifiedPurchase: Boolean = true,
  val helpfulCount: Long = 0L,
  val mileageDriven: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun stableIntId(): Int {
    // Negative ID space distinguishes cloud reviews from auto-incremented local Room IDs (>0)
    val raw = abs(id.hashCode()).coerceAtLeast(1)
    return -raw
  }

  fun toDomainEntity(): ReviewEntity =
    ReviewEntity(
      id = stableIntId(),
      partId = partId,
      authorName = authorName,
      vehicleLabel = vehicleLabel,
      rating = rating.toInt().coerceIn(1, 5),
      title = title,
      comment = comment,
      verifiedPurchase = verifiedPurchase,
      helpfulCount = helpfulCount.toInt().coerceAtLeast(0),
      mileageDriven = mileageDriven,
      createdAtMillis = createdAt?.toDate()?.time ?: System.currentTimeMillis(),
    )
}
