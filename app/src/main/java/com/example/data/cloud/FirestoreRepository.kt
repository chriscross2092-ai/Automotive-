package com.example.data.cloud

import android.content.Context
import com.example.R
import com.example.data.local.CatalogSeedData
import com.example.data.local.OrderEntity
import com.example.domain.CommissionCalculator
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class FirestoreRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = Firebase.auth,
) {
  constructor(context: Context) : this(
    FirebaseFirestore.getInstance(
      context.applicationContext.getString(R.string.firestore_database_id)
    )
  )

  private fun requireSignedInUid(expectedUid: String): String {
    val activeUid =
      auth.currentUser?.uid
        ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    check(activeUid == expectedUid) { "Signed-in user changed; refusing cross-user write." }
    return activeUid
  }

  private fun sanitizeDocId(raw: String): String {
    val clean = raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
    return clean.take(128).ifBlank { UUID.randomUUID().toString() }
  }

  private fun <T> Flow<T>.logFirestoreErrorsWhileSignedIn(
    uid: String,
    operationType: OperationType,
    path: String,
  ): Flow<T> = catch { error ->
    val firestoreError =
      generateSequence(error) { it.cause }
        .filterIsInstance<FirebaseFirestoreException>()
        .firstOrNull()
    if (firestoreError == null && error is CancellationException) throw error
    val exceptionToLog = firestoreError ?: (error as? Exception)
    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
      handleFirestoreError(exceptionToLog, operationType, path)
    }
    throw error
  }

  fun observeUserProfile(userId: String): Flow<CloudUserProfile?> = flow {
    if (userId.isBlank()) {
      emit(null)
      return@flow
    }
    val path = "users/$userId"
    emitAll(
      db.collection("users")
        .document(userId)
        .snapshots()
        .map { snapshot ->
          snapshot.toObject(
            CloudUserProfile::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
        }
        .logFirestoreErrorsWhileSignedIn(userId, OperationType.GET, path)
    )
  }

  fun observeSavedVehicles(userId: String): Flow<List<CloudSavedVehicle>> = flow {
    if (userId.isBlank()) {
      emit(emptyList())
      return@flow
    }
    val path = "users/$userId/saved_vehicles"
    emitAll(
      db.collection("users")
        .document(userId)
        .collection("saved_vehicles")
        .snapshots()
        .map { snapshot ->
          snapshot
            .toObjects(
              CloudSavedVehicle::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            )
            .sortedWith(
              compareByDescending<CloudSavedVehicle> { it.active }
                .thenByDescending { it.createdAt?.toDate()?.time ?: 0L }
            )
        }
        .logFirestoreErrorsWhileSignedIn(userId, OperationType.LIST, path)
    )
  }

  fun observeCartItems(userId: String): Flow<List<CloudCartItem>> = flow {
    if (userId.isBlank()) {
      emit(emptyList())
      return@flow
    }
    val path = "users/$userId/cart_items"
    emitAll(
      db.collection("users")
        .document(userId)
        .collection("cart_items")
        .snapshots()
        .map { snapshot ->
          snapshot
            .toObjects(
              CloudCartItem::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            )
            .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
        }
        .logFirestoreErrorsWhileSignedIn(userId, OperationType.LIST, path)
    )
  }

  fun observeOrders(userId: String): Flow<List<CloudOrder>> = flow {
    if (userId.isBlank()) {
      emit(emptyList())
      return@flow
    }
    val path = "users/$userId/orders"
    emitAll(
      db.collection("users")
        .document(userId)
        .collection("orders")
        .orderBy("createdAt", Query.Direction.DESCENDING)
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(
            CloudOrder::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
        }
        .logFirestoreErrorsWhileSignedIn(userId, OperationType.LIST, path)
    )
  }

  fun observeUserReviews(userId: String): Flow<List<CloudReview>> = flow {
    if (userId.isBlank()) {
      emit(emptyList())
      return@flow
    }
    val path = "users/$userId/reviews"
    emitAll(
      db.collection("users")
        .document(userId)
        .collection("reviews")
        .orderBy("createdAt", Query.Direction.DESCENDING)
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(
            CloudReview::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
        }
        .logFirestoreErrorsWhileSignedIn(userId, OperationType.LIST, path)
    )
  }

  suspend fun ensureUserInitialized(
    userId: String,
    displayName: String,
    email: String,
  ): Result<Unit> {
    val userPath = "users/$userId"
    return try {
      val uid = requireSignedInUid(userId)
      val userRef = db.collection("users").document(uid)
      val snapshot = userRef.get().await()
      if (!snapshot.exists()) {
        val cleanName = displayName.trim().take(100)
        val cleanEmail = email.trim().take(200)
        val batch = db.batch()
        val profilePayload =
          mapOf(
            "userId" to uid,
            "displayName" to cleanName,
            "email" to cleanEmail,
            "fairCommissionRatePercent" to CommissionCalculator.DEFAULT_FAIR_RATE_PERCENT,
            "partnerTag" to CommissionCalculator.DEFAULT_PARTNER_TAG,
            "amazonAssociatesTag" to "",
            "affiliateNetworkId" to "",
            "payoutContactEmail" to cleanEmail,
            "shippingAlertsEnabled" to false,
            "garageSpecialsEnabled" to false,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        batch.set(userRef, profilePayload)

        CatalogSeedData.defaultGarageVehicles.forEachIndexed { index, starter ->
          val docId = sanitizeDocId("starter_${starter.year}_${starter.make}_${starter.model}_$index")
          val vehicleRef = userRef.collection("saved_vehicles").document(docId)
          batch.set(
            vehicleRef,
            mapOf(
              "userId" to uid,
              "year" to starter.year.toLong(),
              "make" to starter.make.take(60),
              "model" to starter.model.take(80),
              "engineTrim" to starter.engineTrim.take(100),
              "nickname" to starter.nickname.take(60),
              "active" to starter.isActive,
              "createdAt" to FieldValue.serverTimestamp(),
              "updatedAt" to FieldValue.serverTimestamp(),
            ),
          )
        }
        batch.commit().await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, userPath)
      Result.failure(e)
    }
  }

  suspend fun saveAffiliateSettings(
    userId: String,
    fairCommissionRatePercent: Double,
    partnerTag: String,
    amazonAssociatesTag: String,
    affiliateNetworkId: String,
    payoutContactEmail: String,
  ): Result<Unit> {
    val path = "users/$userId"
    return try {
      val uid = requireSignedInUid(userId)
      val safeRate = CommissionCalculator.clampFairRate(fairCommissionRatePercent)
      val safeTag = CommissionCalculator.sanitizeTag(partnerTag).take(64)
      db.collection("users")
        .document(uid)
        .update(
          mapOf(
            "fairCommissionRatePercent" to safeRate,
            "partnerTag" to safeTag,
            "amazonAssociatesTag" to amazonAssociatesTag.trim().take(64),
            "affiliateNetworkId" to affiliateNetworkId.trim().take(64),
            "payoutContactEmail" to payoutContactEmail.trim().take(200),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun saveNotificationSettings(
    userId: String,
    shippingAlertsEnabled: Boolean,
    garageSpecialsEnabled: Boolean,
  ): Result<Unit> {
    val path = "users/$userId"
    return try {
      val uid = requireSignedInUid(userId)
      db.collection("users")
        .document(uid)
        .update(
          mapOf(
            "shippingAlertsEnabled" to shippingAlertsEnabled,
            "garageSpecialsEnabled" to garageSpecialsEnabled,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun addVehicle(
    userId: String,
    year: Int,
    make: String,
    model: String,
    engineTrim: String,
    nickname: String,
    setActive: Boolean = true,
  ): Result<String> {
    val collectionPath = "users/$userId/saved_vehicles"
    return try {
      val uid = requireSignedInUid(userId)
      val cleanMake = make.trim().take(60)
      val cleanModel = model.trim().take(80)
      require(year in 1960..2030) { "Vehicle year must be between 1960 and 2030" }
      require(cleanMake.isNotEmpty() && cleanModel.isNotEmpty()) { "Make and model are required" }

      val vehiclesRef = db.collection("users").document(uid).collection("saved_vehicles")
      val newDocRef = vehiclesRef.document()
      val batch = db.batch()
      if (setActive) {
        val currentActive = vehiclesRef.whereEqualTo("active", true).get().await()
        currentActive.documents.forEach { doc ->
          batch.update(
            doc.reference,
            mapOf("active" to false, "updatedAt" to FieldValue.serverTimestamp()),
          )
        }
      }
      batch.set(
        newDocRef,
        mapOf(
          "userId" to uid,
          "year" to year.toLong(),
          "make" to cleanMake,
          "model" to cleanModel,
          "engineTrim" to engineTrim.trim().take(100),
          "nickname" to nickname.trim().take(60),
          "active" to setActive,
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      )
      batch.commit().await()
      Result.success(newDocRef.id)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, collectionPath)
      Result.failure(e)
    }
  }

  suspend fun activateVehicle(userId: String, vehicleDocId: String): Result<Unit> {
    val path = "users/$userId/saved_vehicles/$vehicleDocId"
    return try {
      val uid = requireSignedInUid(userId)
      require(vehicleDocId.isNotBlank()) { "Vehicle ID must not be blank" }
      val vehiclesRef = db.collection("users").document(uid).collection("saved_vehicles")
      val currentActive = vehiclesRef.whereEqualTo("active", true).get().await()
      val batch = db.batch()
      currentActive.documents.forEach { doc ->
        if (doc.id != vehicleDocId) {
          batch.update(
            doc.reference,
            mapOf("active" to false, "updatedAt" to FieldValue.serverTimestamp()),
          )
        }
      }
      batch.update(
        vehiclesRef.document(vehicleDocId),
        mapOf("active" to true, "updatedAt" to FieldValue.serverTimestamp()),
      )
      batch.commit().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun clearActiveVehicles(userId: String): Result<Unit> {
    val path = "users/$userId/saved_vehicles"
    return try {
      val uid = requireSignedInUid(userId)
      val vehiclesRef = db.collection("users").document(uid).collection("saved_vehicles")
      val currentActive = vehiclesRef.whereEqualTo("active", true).get().await()
      if (!currentActive.isEmpty) {
        val batch = db.batch()
        currentActive.documents.forEach { doc ->
          batch.update(
            doc.reference,
            mapOf("active" to false, "updatedAt" to FieldValue.serverTimestamp()),
          )
        }
        batch.commit().await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun deleteVehicle(userId: String, vehicleDocId: String): Result<Unit> {
    val path = "users/$userId/saved_vehicles/$vehicleDocId"
    return try {
      val uid = requireSignedInUid(userId)
      require(vehicleDocId.isNotBlank()) { "Vehicle ID must not be blank" }
      db.collection("users")
        .document(uid)
        .collection("saved_vehicles")
        .document(vehicleDocId)
        .delete()
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }

  suspend fun addToCart(
    userId: String,
    partId: String,
    offerId: String,
    quantity: Int = 1,
  ): Result<Unit> {
    val docId = sanitizeDocId("${partId}__$offerId")
    val path = "users/$userId/cart_items/$docId"
    return try {
      val uid = requireSignedInUid(userId)
      require(partId.isNotBlank() && offerId.isNotBlank()) { "Part and offer IDs are required" }
      val docRef = db.collection("users").document(uid).collection("cart_items").document(docId)
      val snapshot = docRef.get().await()
      if (snapshot.exists()) {
        val existingQty = (snapshot.getLong("quantity") ?: 0L).toInt()
        val nextQty = (existingQty + quantity).coerceIn(1, 99)
        docRef.update(
          mapOf("quantity" to nextQty.toLong(), "updatedAt" to FieldValue.serverTimestamp())
        ).await()
      } else {
        docRef.set(
          mapOf(
            "userId" to uid,
            "partId" to partId.take(128),
            "offerId" to offerId.take(128),
            "quantity" to quantity.coerceIn(1, 99).toLong(),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun updateCartQuantity(
    userId: String,
    cartDocId: String,
    newQuantity: Int,
  ): Result<Unit> {
    val path = "users/$userId/cart_items/$cartDocId"
    return try {
      val uid = requireSignedInUid(userId)
      require(cartDocId.isNotBlank()) { "Cart item ID must not be blank" }
      val docRef = db.collection("users").document(uid).collection("cart_items").document(cartDocId)
      if (newQuantity <= 0) {
        docRef.delete().await()
      } else {
        docRef.update(
          mapOf(
            "quantity" to newQuantity.coerceIn(1, 99).toLong(),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun removeCartItem(userId: String, cartDocId: String): Result<Unit> {
    val path = "users/$userId/cart_items/$cartDocId"
    return try {
      val uid = requireSignedInUid(userId)
      require(cartDocId.isNotBlank()) { "Cart item ID must not be blank" }
      db.collection("users")
        .document(uid)
        .collection("cart_items")
        .document(cartDocId)
        .delete()
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }

  suspend fun placeOrderAndClearCart(
    userId: String,
    order: OrderEntity,
    cartDocIdsToDelete: List<String> = emptyList(),
  ): Result<OrderEntity> {
    val orderId = sanitizeDocId(order.id)
    val path = "users/$userId/orders/$orderId"
    return try {
      val uid = requireSignedInUid(userId)
      require(order.totalAmount > 0.0 && order.totalAmount <= 500000.0) {
        "Order total must be positive"
      }
      val safeRate = CommissionCalculator.clampFairRate(order.commissionRatePercent)
      val safeStatus =
        if (order.status in listOf("Order Confirmed", "Ready for Pickup", "Shipped", "Delivered")) {
          order.status
        } else {
          "Order Confirmed"
        }
      val batch = db.batch()
      val userDoc = db.collection("users").document(uid)
      val orderRef = userDoc.collection("orders").document(orderId)
      batch.set(
        orderRef,
        mapOf(
          "userId" to uid,
          "supplierName" to order.supplierName.trim().take(100).ifBlank { "Auto Supplier" },
          "itemsSummary" to order.itemsSummary.trim().take(500).ifBlank { "Auto part order" },
          "totalAmount" to order.totalAmount,
          "status" to safeStatus,
          "vehicleLabel" to order.vehicleLabel.trim().take(160).ifBlank { "Universal / Unspecified" },
          "supplierUrl" to order.supplierUrl.trim().take(500).ifBlank { "https://www.rockauto.com/" },
          "commissionRatePercent" to safeRate,
          "commissionEarned" to order.commissionEarned.coerceIn(0.0, 50000.0),
          "estimatedArrival" to order.estimatedArrival.trim().take(200),
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      )
      cartDocIdsToDelete.filter { it.isNotBlank() }.forEach { docId ->
        batch.delete(userDoc.collection("cart_items").document(docId))
      }
      batch.commit().await()
      Result.success(order.copy(id = orderId, status = safeStatus, commissionRatePercent = safeRate))
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  suspend fun submitReview(
    userId: String,
    partId: String,
    authorName: String,
    vehicleLabel: String,
    rating: Int,
    title: String,
    comment: String,
    mileageDriven: String,
  ): Result<Unit> {
    val path = "users/$userId/reviews"
    return try {
      val uid = requireSignedInUid(userId)
      val cleanTitle = title.trim().take(120)
      val cleanComment = comment.trim().take(1000)
      require(partId.isNotBlank()) { "Part ID required" }
      require(cleanTitle.isNotEmpty() && cleanComment.isNotEmpty()) {
        "Review title and comment are required"
      }
      val docRef = db.collection("users").document(uid).collection("reviews").document()
      docRef.set(
        mapOf(
          "userId" to uid,
          "partId" to partId.take(128),
          "authorName" to authorName.trim().take(80).ifBlank { "Verified Driver" },
          "vehicleLabel" to vehicleLabel.trim().take(120).ifBlank { "Verified Vehicle" },
          "rating" to rating.coerceIn(1, 5).toLong(),
          "title" to cleanTitle,
          "comment" to cleanComment,
          "verifiedPurchase" to true,
          "helpfulCount" to 1L,
          "mileageDriven" to mileageDriven.trim().take(60).ifBlank { "New Install" },
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  suspend fun incrementReviewHelpful(userId: String, reviewDocId: String): Result<Unit> {
    val path = "users/$userId/reviews/$reviewDocId"
    return try {
      val uid = requireSignedInUid(userId)
      require(reviewDocId.isNotBlank()) { "Review ID must not be blank" }
      db.collection("users")
        .document(uid)
        .collection("reviews")
        .document(reviewDocId)
        .update(
          mapOf(
            "helpfulCount" to FieldValue.increment(1L),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }
}
