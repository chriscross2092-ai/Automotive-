package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "parts")
data class PartEntity(
  @PrimaryKey val id: String,
  val name: String,
  val brand: String,
  val partNumber: String,
  val category: String,
  val shortDescription: String,
  val specsSummary: String,
  val warranty: String,
  val imageKey: String,
  val isUniversal: Boolean,
  val position: String,
  val conditionTag: String = "New",
)

@Entity(tableName = "part_compatibility")
data class PartCompatibilityEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val partId: String,
  val yearStart: Int,
  val yearEnd: Int,
  val make: String,
  val model: String,
  val engineTrim: String,
  val fitmentNotes: String,
)

@Entity(tableName = "supplier_offers")
data class SupplierOfferEntity(
  @PrimaryKey val id: String,
  val partId: String,
  val supplierName: String,
  val price: Double,
  val shippingCost: Double,
  val deliveryEstimate: String,
  val inStock: Boolean,
  val stockCount: Int,
  val returnPolicy: String,
  val supplierUrl: String,
  val badge: String,
)

@Entity(tableName = "reviews")
data class ReviewEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val partId: String,
  val authorName: String,
  val vehicleLabel: String,
  val rating: Int,
  val title: String,
  val comment: String,
  val verifiedPurchase: Boolean,
  val helpfulCount: Int,
  val mileageDriven: String,
  val createdAtMillis: Long,
)

@Entity(tableName = "saved_vehicles")
data class SavedVehicleEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val year: Int,
  val make: String,
  val model: String,
  val engineTrim: String,
  val nickname: String,
  val isActive: Boolean,
) {
  fun displayTitle(): String = "$year $make $model"

  fun fullDisplay(): String =
    if (engineTrim.isNotBlank()) "$year $make $model ($engineTrim)" else "$year $make $model"
}

@Entity(tableName = "cart_items")
data class CartItemEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val partId: String,
  val offerId: String,
  val quantity: Int,
  val addedAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "orders")
data class OrderEntity(
  @PrimaryKey val id: String,
  val supplierName: String,
  val itemsSummary: String,
  val totalAmount: Double,
  val status: String,
  val vehicleLabel: String,
  val supplierUrl: String,
  val orderedAtMillis: Long = System.currentTimeMillis(),
  val commissionRatePercent: Double = 5.0,
  val commissionEarned: Double = 0.0,
  val estimatedArrival: String = "",
)
