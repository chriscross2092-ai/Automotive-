package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface AutoPartDao {
  @Query("SELECT * FROM parts")
  fun observeAllParts(): Flow<List<PartEntity>>

  @Query("SELECT COUNT(*) FROM parts")
  suspend fun countParts(): Int

  @Query("SELECT EXISTS(SELECT 1 FROM parts WHERE id = :partId)")
  suspend fun hasPart(partId: String): Boolean

  @Query("SELECT * FROM part_compatibility")
  fun observeAllCompatibility(): Flow<List<PartCompatibilityEntity>>

  @Query("SELECT * FROM supplier_offers")
  fun observeAllSupplierOffers(): Flow<List<SupplierOfferEntity>>

  @Query("SELECT * FROM reviews ORDER BY createdAtMillis DESC")
  fun observeAllReviews(): Flow<List<ReviewEntity>>

  @Query("SELECT * FROM saved_vehicles ORDER BY isActive DESC, id DESC")
  fun observeSavedVehicles(): Flow<List<SavedVehicleEntity>>

  @Query("SELECT * FROM cart_items ORDER BY addedAtMillis DESC")
  fun observeCartItems(): Flow<List<CartItemEntity>>

  @Query("SELECT * FROM orders ORDER BY orderedAtMillis DESC")
  fun observeOrders(): Flow<List<OrderEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertParts(parts: List<PartEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertCompatibility(items: List<PartCompatibilityEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertSupplierOffers(offers: List<SupplierOfferEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertReviews(reviews: List<ReviewEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertReview(review: ReviewEntity)

  @Query("UPDATE reviews SET helpfulCount = helpfulCount + 1 WHERE id = :reviewId")
  suspend fun incrementReviewHelpful(reviewId: Int)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertVehicle(vehicle: SavedVehicleEntity): Long

  @Query("UPDATE saved_vehicles SET isActive = 0")
  suspend fun clearActiveVehicles()

  @Query("UPDATE saved_vehicles SET isActive = 1 WHERE id = :vehicleId")
  suspend fun setActiveVehicleById(vehicleId: Int)

  @Transaction
  suspend fun activateVehicle(vehicleId: Int) {
    clearActiveVehicles()
    setActiveVehicleById(vehicleId)
  }

  @Query("DELETE FROM saved_vehicles WHERE id = :vehicleId")
  suspend fun deleteVehicle(vehicleId: Int)

  @Query("SELECT * FROM cart_items WHERE partId = :partId AND offerId = :offerId LIMIT 1")
  suspend fun findCartItem(partId: String, offerId: String): CartItemEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertCartItem(item: CartItemEntity)

  @Query("UPDATE cart_items SET quantity = :quantity WHERE id = :cartItemId")
  suspend fun updateCartItemQuantity(cartItemId: Int, quantity: Int)

  @Query("DELETE FROM cart_items WHERE id = :cartItemId")
  suspend fun deleteCartItem(cartItemId: Int)

  @Query("DELETE FROM cart_items WHERE offerId IN (SELECT id FROM supplier_offers WHERE supplierName = :supplierName)")
  suspend fun clearCartForSupplier(supplierName: String)

  @Query("DELETE FROM cart_items")
  suspend fun clearAllCart()

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertOrder(order: OrderEntity)
}
