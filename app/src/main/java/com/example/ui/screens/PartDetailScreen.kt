package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.PartEntity
import com.example.data.local.ReviewEntity
import com.example.data.local.SavedVehicleEntity
import com.example.data.local.SupplierOfferEntity
import com.example.domain.CommissionCalculator
import com.example.domain.LegalDisclaimers
import com.example.domain.PartWithDetails
import com.example.ui.components.CompatibilityBadge
import com.example.ui.components.LegalDisclaimerCard
import com.example.ui.components.LegalTermsDialog
import com.example.ui.components.MatchScoreBadge
import com.example.ui.components.ScoreProgressRow
import com.example.ui.components.formatCurrency
import com.example.ui.components.openSupplierUrl
import com.example.ui.components.partImageRes
import com.example.ui.theme.FitEmerald
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberContainer
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PartDetailScreen(
  partDetails: PartWithDetails?,
  activeVehicle: SavedVehicleEntity?,
  commissionRatePercent: Double,
  partnerTag: String,
  amazonAssociatesTag: String,
  onBack: () -> Unit,
  onAddToCart: (PartEntity, SupplierOfferEntity) -> Unit,
  onInstantBuy: (PartEntity, SupplierOfferEntity) -> Unit,
  onSubmitReview: (String, String, String, Int, String, String, String) -> Unit,
  onMarkHelpful: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBack)

  val context = LocalContext.current
  var showReviewDialog by remember { mutableStateOf(false) }
  var showLegalDialog by remember { mutableStateOf(false) }
  var selectedBuyOffer by remember { mutableStateOf<SupplierOfferEntity?>(null) }

  Scaffold(
    containerColor = Color.Transparent,
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = partDetails?.part?.brand ?: "Part Details",
            maxLines = 1,
          )
        },
        navigationIcon = {
          IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("detail_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back to search",
            )
          }
        },
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
          ),
      )
    },
    modifier = modifier.fillMaxSize(),
  ) { innerPadding ->
    if (partDetails == null) {
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.fillMaxSize().padding(innerPadding),
      ) {
        Text("Part not found")
      }
      return@Scaffold
    }

    Box(
      contentAlignment = Alignment.TopCenter,
      modifier = Modifier.fillMaxSize().padding(innerPadding),
    ) {
      LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize().widthIn(max = 780.dp),
      ) {
        // Product Hero Image & Title
        item(key = "header") {
          Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            Column {
              Box(
                modifier = Modifier.fillMaxWidth().height(200.dp),
              ) {
                Image(
                  painter = painterResource(id = partImageRes(partDetails.part.imageKey)),
                  contentDescription = partDetails.part.name,
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.matchParentSize(),
                )
                Box(
                  modifier =
                    Modifier.matchParentSize()
                      .background(
                        Brush.verticalGradient(
                          colors = listOf(Color.Transparent, Color(0xCC0B0F17))
                        )
                      )
                )
                Row(
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                  modifier =
                    Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(14.dp),
                ) {
                  CompatibilityBadge(status = partDetails.compatibilityStatus)
                  MatchScoreBadge(score = partDetails.matchScore)
                }
              }

              Column(modifier = Modifier.padding(16.dp)) {
                Row(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Text(
                    text =
                      "${partDetails.part.brand} • Part #${partDetails.part.partNumber} • ${partDetails.part.category}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                  )
                  if (partDetails.part.conditionTag != "New") {
                    val isSalvage = partDetails.part.conditionTag.contains("Salvage", ignoreCase = true)
                    Surface(
                      color =
                        if (isSalvage) WarningAmberContainer
                        else MaterialTheme.colorScheme.primaryContainer,
                      shape = RoundedCornerShape(8.dp),
                    ) {
                      Text(
                        text = partDetails.part.conditionTag,
                        style = MaterialTheme.typography.labelSmall,
                        color =
                          if (isSalvage) WarningAmber
                          else MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                      )
                    }
                  }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = partDetails.part.name,
                  style = MaterialTheme.typography.headlineSmall,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                  text = partDetails.part.shortDescription,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                  color = MaterialTheme.colorScheme.surfaceVariant,
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(12.dp),
                  ) {
                    Text(
                      text = "Specs: ${partDetails.part.specsSummary}",
                      style = MaterialTheme.typography.bodySmall,
                    )
                    Text(
                      text =
                        "Position: ${partDetails.part.position} • Warranty: ${partDetails.part.warranty}",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              }
            }
          }
        }

        // Why Ranked Best: Match Score Breakdown
        item(key = "score_breakdown") {
          Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            Column(
              verticalArrangement = Arrangement.spacedBy(10.dp),
              modifier = Modifier.padding(16.dp),
            ) {
              Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text(
                  text = "Best Part Analysis",
                  style = MaterialTheme.typography.titleLarge,
                )
                Text(
                  text = "${partDetails.matchScore}/100",
                  style = MaterialTheme.typography.titleLarge,
                  color = MaterialTheme.colorScheme.secondary,
                )
              }

              ScoreProgressRow(
                label =
                  "User Reviews (${String.format(Locale.US, "%.1f", partDetails.averageRating)}★ across ${partDetails.reviewCount} reviews)",
                score = partDetails.scoreBreakdown.reviewScore,
                accentColor = Color(0xFFF59E0B),
              )
              ScoreProgressRow(
                label = "Price Competitiveness (from ${formatCurrency(partDetails.lowestTotalPrice)})",
                score = partDetails.scoreBreakdown.priceScore,
                accentColor = MaterialTheme.colorScheme.primary,
              )
              ScoreProgressRow(
                label = "Vehicle Compatibility (${partDetails.fitmentDetailNote})",
                score = partDetails.scoreBreakdown.fitmentScore,
                accentColor = FitEmerald,
              )
            }
          }
        }

        // Vehicle Compatibility Matrix
        item(key = "fitment") {
          Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            Column(
              verticalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier.padding(16.dp),
            ) {
              Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text("Vehicle Compatibility", style = MaterialTheme.typography.titleLarge)
                CompatibilityBadge(status = partDetails.compatibilityStatus)
              }
              Text(
                text =
                  if (activeVehicle != null) {
                    "Active Garage Vehicle: ${activeVehicle.fullDisplay()} — ${partDetails.fitmentDetailNote}"
                  } else {
                    partDetails.fitmentDetailNote
                  },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )

              if (!partDetails.part.isUniversal && partDetails.compatibilities.isNotEmpty()) {
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                Text(
                  text = "Confirmed Vehicle Applications",
                  style = MaterialTheme.typography.titleSmall,
                )
                partDetails.compatibilities.forEach { compat ->
                  Row(
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Icon(
                      imageVector = Icons.Filled.CheckCircle,
                      contentDescription = null,
                      tint = FitEmerald,
                      modifier = Modifier.size(16.dp).padding(top = 2.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                      Text(
                        text =
                          "${compat.yearStart}–${compat.yearEnd} ${compat.make} ${compat.model}" +
                            if (compat.engineTrim.isNotBlank()) " (${compat.engineTrim})" else "",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                      )
                      if (compat.fitmentNotes.isNotBlank()) {
                        Text(
                          text = compat.fitmentNotes,
                          style = MaterialTheme.typography.bodySmall,
                          color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                      }
                    }
                  }
                }
              }
              HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
              Text(
                text = LegalDisclaimers.FITMENT_VERIFICATION,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }

        if (
          partDetails.part.conditionTag.contains("Salvage", ignoreCase = true) ||
            partDetails.part.category in listOf("Salvage Yard", "Engines", "Transmissions")
        ) {
          item(key = "salvage_disclaimer") {
            LegalDisclaimerCard(
              title = "Salvage & Used Assembly Notice",
              body = LegalDisclaimers.SALVAGE_AND_USED_PARTS,
              isWarning = true,
              onViewAllLegal = { showLegalDialog = true },
              modifier = Modifier.testTag("detail_salvage_disclaimer"),
            )
          }
        }

        if (partDetails.part.category in listOf("Tires", "Brakes", "Suspension")) {
          item(key = "safety_disclaimer") {
            LegalDisclaimerCard(
              title = "Safety-Critical Installation Notice",
              body = LegalDisclaimers.TIRE_AND_SAFETY_CRITICAL,
              isWarning = true,
              onViewAllLegal = { showLegalDialog = true },
              modifier = Modifier.testTag("detail_safety_disclaimer"),
            )
          }
        }

        // All Suppliers Comparison ("Buy From Any Supplier")
        item(key = "suppliers_header") {
          Column {
            Text(
              text = "Buy From Any Supplier (${partDetails.offers.size} available)",
              style = MaterialTheme.typography.titleLarge,
            )
            Text(
              text = "Sorted by lowest landed price (item + shipping). Add to cart or buy directly.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        items(
          items = partDetails.offers,
          key = { it.id },
        ) { offer ->
          SupplierOfferCard(
            offer = offer,
            isCheapest = offer.id == partDetails.bestOffer?.id,
            onAddToCart = { onAddToCart(partDetails.part, offer) },
            onBuyNow = { selectedBuyOffer = offer },
          )
        }

        item(key = "supplier_eta_disclaimer") {
          LegalDisclaimerCard(
            title = "Third-Party Suppliers, ETAs & Partner Disclosure",
            body = "${LegalDisclaimers.THIRD_PARTY_SUPPLIER_AND_ETA}\n\n${LegalDisclaimers.PARTNER_COMMISSION_DISCLOSURE}",
            onViewAllLegal = { showLegalDialog = true },
            modifier = Modifier.testTag("detail_supplier_disclaimer"),
          )
        }

        // User Reviews Header
        item(key = "reviews_header") {
          Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
          ) {
            Column {
              Text(
                text =
                  "User Reviews (${String.format(Locale.US, "%.1f", partDetails.averageRating)}★)",
                style = MaterialTheme.typography.titleLarge,
              )
              Text(
                text = "${partDetails.reviewCount} verified driver reports",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            OutlinedButton(
              onClick = { showReviewDialog = true },
              modifier = Modifier.testTag("write_review_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.RateReview,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text("Write Review")
            }
          }
        }

        items(
          items = partDetails.reviews,
          key = { it.id },
        ) { review ->
          ReviewCard(
            review = review,
            onHelpfulClick = { onMarkHelpful(review.id) },
          )
        }
      }
    }
  }

  // Buy Now Supplier Choice Dialog (In-App Express Checkout OR Supplier Website)
  selectedBuyOffer?.let { offer ->
    val landedTotal = offer.price + offer.shippingCost
    val partnerEarned = CommissionCalculator.calculateCommission(offer.price, commissionRatePercent)
    val taggedUrl =
      CommissionCalculator.appendPartnerTag(
        offer.supplierUrl,
        commissionRatePercent,
        partnerTag,
        amazonAssociatesTag,
      )
    AlertDialog(
      onDismissRequest = { selectedBuyOffer = null },
      title = { Text("Buy from ${offer.supplierName}") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "${partDetails?.part?.brand} ${partDetails?.part?.name}",
            style = MaterialTheme.typography.titleSmall,
          )
          Text(
            text =
              "Price: ${formatCurrency(offer.price)}  •  Shipping: " +
                if (offer.shippingCost == 0.0) "FREE" else formatCurrency(offer.shippingCost),
            style = MaterialTheme.typography.bodyMedium,
          )
          Text(
            text = "Total: ${formatCurrency(landedTotal)}",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = "Customer ETA: ${offer.deliveryEstimate}",
            style = MaterialTheme.typography.labelMedium,
            color = FitEmerald,
            fontWeight = FontWeight.SemiBold,
          )
          Surface(
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text =
                "Partner share: ${commissionRatePercent}% (${formatCurrency(partnerEarned)} earned on this sale)",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            )
          }
          Text(
            text = "Sold and fulfilled by ${offer.supplierName}. ETA and fitment must be verified with the supplier before installation.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            partDetails?.let { onInstantBuy(it.part, offer) }
            selectedBuyOffer = null
          },
          modifier = Modifier.testTag("confirm_express_order_button"),
        ) {
          Text("Place Express Order")
        }
      },
      dismissButton = {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          TextButton(onClick = { selectedBuyOffer = null }) { Text("Cancel") }
          OutlinedButton(
            onClick = {
              openSupplierUrl(context, taggedUrl)
              selectedBuyOffer = null
            },
            modifier = Modifier.testTag("open_supplier_site_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.OpenInNew,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text("Supplier Site")
          }
        }
      },
    )
  }

  // Write Review Dialog
  if (showReviewDialog && partDetails != null) {
    WriteReviewDialog(
      defaultVehicle = activeVehicle?.displayTitle() ?: "",
      onDismiss = { showReviewDialog = false },
      onSubmit = { author, vehicle, rating, title, comment, mileage ->
        onSubmitReview(partDetails.part.id, author, vehicle, rating, title, comment, mileage)
        showReviewDialog = false
      },
    )
  }

  if (showLegalDialog) {
    LegalTermsDialog(onDismiss = { showLegalDialog = false })
  }
}

@Composable
private fun SupplierOfferCard(
  offer: SupplierOfferEntity,
  isCheapest: Boolean,
  onAddToCart: () -> Unit,
  onBuyNow: () -> Unit,
) {
  val total = offer.price + offer.shippingCost
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border =
      BorderStroke(
        width = if (isCheapest) 1.5.dp else 1.dp,
        color =
          if (isCheapest) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.outlineVariant,
      ),
    shape = RoundedCornerShape(16.dp),
    modifier = Modifier.fillMaxWidth().testTag("supplier_offer_${offer.id}"),
  ) {
    Column(
      verticalArrangement = Arrangement.spacedBy(10.dp),
      modifier = Modifier.padding(14.dp),
    ) {
      Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = offer.supplierName,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
            if (offer.badge.isNotBlank()) {
              Spacer(modifier = Modifier.width(8.dp))
              Surface(
                color =
                  if (isCheapest) MaterialTheme.colorScheme.primaryContainer
                  else MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(6.dp),
              ) {
                Text(
                  text = offer.badge,
                  style = MaterialTheme.typography.labelSmall,
                  color =
                    if (isCheapest) MaterialTheme.colorScheme.onPrimaryContainer
                    else MaterialTheme.colorScheme.onSecondaryContainer,
                  modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                )
              }
            }
          }
          Spacer(modifier = Modifier.height(4.dp))
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Filled.Schedule,
              contentDescription = "Customer ETA",
              tint = FitEmerald,
              modifier = Modifier.size(14.dp),
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
              text = offer.deliveryEstimate,
              style = MaterialTheme.typography.bodySmall,
              color = FitEmerald,
              fontWeight = FontWeight.SemiBold,
            )
          }
          Text(
            text = "${offer.stockCount} in stock • ${offer.returnPolicy}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        Column(horizontalAlignment = Alignment.End) {
          Text(
            text = formatCurrency(total),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text =
              if (offer.shippingCost == 0.0) "Free shipping"
              else "${formatCurrency(offer.price)} + ${formatCurrency(offer.shippingCost)} ship",
            style = MaterialTheme.typography.labelSmall,
            color =
              if (offer.shippingCost == 0.0) FitEmerald
              else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        OutlinedButton(
          onClick = onAddToCart,
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.weight(1f).height(48.dp).testTag("add_to_cart_${offer.id}"),
        ) {
          Icon(
            imageVector = Icons.Filled.AddShoppingCart,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Add to Cart")
        }

        Button(
          onClick = onBuyNow,
          colors =
            ButtonDefaults.buttonColors(
              containerColor =
                if (isCheapest) MaterialTheme.colorScheme.secondary
                else MaterialTheme.colorScheme.primary,
            ),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.weight(1f).height(48.dp).testTag("buy_now_${offer.id}"),
        ) {
          Icon(
            imageVector = Icons.Filled.ShoppingBag,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Buy Here")
        }
      }
    }
  }
}

@Composable
private fun ReviewCard(
  review: ReviewEntity,
  onHelpfulClick: () -> Unit,
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    shape = RoundedCornerShape(14.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      verticalArrangement = Arrangement.spacedBy(6.dp),
      modifier = Modifier.padding(14.dp),
    ) {
      Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          repeat(5) { idx ->
            Icon(
              imageVector = Icons.Filled.Star,
              contentDescription = null,
              tint = if (idx < review.rating) Color(0xFFF59E0B) else Color(0xFFCBD5E1),
              modifier = Modifier.size(16.dp),
            )
          }
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = review.authorName,
            style = MaterialTheme.typography.titleSmall,
          )
          if (review.verifiedPurchase) {
            Spacer(modifier = Modifier.width(5.dp))
            Icon(
              imageVector = Icons.Filled.Verified,
              contentDescription = "Verified purchase",
              tint = FitEmerald,
              modifier = Modifier.size(15.dp),
            )
          }
        }
        Text(
          text = review.mileageDriven,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Text(
        text = review.vehicleLabel,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
      )
      Text(
        text = review.title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = review.comment,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Row(
        horizontalArrangement = Arrangement.End,
        modifier = Modifier.fillMaxWidth(),
      ) {
        TextButton(
          onClick = onHelpfulClick,
          modifier = Modifier.testTag("helpful_review_${review.id}"),
        ) {
          Icon(
            imageVector = Icons.Filled.ThumbUp,
            contentDescription = "Mark helpful",
            modifier = Modifier.size(15.dp),
          )
          Spacer(modifier = Modifier.width(5.dp))
          Text("Helpful (${review.helpfulCount})")
        }
      }
    }
  }
}

@Composable
private fun WriteReviewDialog(
  defaultVehicle: String,
  onDismiss: () -> Unit,
  onSubmit: (String, String, Int, String, String, String) -> Unit,
) {
  var author by remember { mutableStateOf("") }
  var vehicle by remember { mutableStateOf(defaultVehicle) }
  var rating by remember { mutableIntStateOf(5) }
  var title by remember { mutableStateOf("") }
  var comment by remember { mutableStateOf("") }
  var mileage by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Write a Part Review") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text("Rating:", style = MaterialTheme.typography.titleSmall)
          (1..5).forEach { star ->
            IconButton(
              onClick = { rating = star },
              modifier = Modifier.size(40.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = "$star stars",
                tint = if (star <= rating) Color(0xFFF59E0B) else Color(0xFFCBD5E1),
              )
            }
          }
        }
        OutlinedTextField(
          value = author,
          onValueChange = { author = it },
          label = { Text("Your Name") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = vehicle,
          onValueChange = { vehicle = it },
          label = { Text("Vehicle (e.g. 2021 Toyota Camry)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = title,
          onValueChange = { title = it },
          label = { Text("Headline") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("review_title_input"),
        )
        OutlinedTextField(
          value = comment,
          onValueChange = { comment = it },
          label = { Text("Review & Fitment Feedback") },
          minLines = 2,
          modifier = Modifier.fillMaxWidth().testTag("review_comment_input"),
        )
        OutlinedTextField(
          value = mileage,
          onValueChange = { mileage = it },
          label = { Text("Miles Driven (optional)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = { onSubmit(author, vehicle, rating, title, comment, mileage) },
        enabled = title.isNotBlank() && comment.isNotBlank(),
        modifier = Modifier.testTag("submit_review_button"),
      ) {
        Text("Publish")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancel") }
    },
  )
}
