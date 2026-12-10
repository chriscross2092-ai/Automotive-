package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.SavedVehicleEntity
import com.example.domain.CompatibilityStatus
import com.example.domain.LegalDisclaimers
import com.example.domain.PartWithDetails
import com.example.ui.theme.FitEmerald
import com.example.ui.theme.FitEmeraldContainer
import com.example.ui.theme.OnFitEmeraldContainer
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberContainer
import java.util.Locale

fun formatCurrency(amount: Double): String =
  String.format(Locale.US, "$%.2f", amount)

@DrawableRes
fun partImageRes(imageKey: String): Int =
  when (imageKey) {
    "brakes" -> R.drawable.img_part_brakes
    "suspension" -> R.drawable.img_part_suspension
    "tires" -> R.drawable.img_part_tire
    else -> R.drawable.img_part_engine
  }

fun openSupplierUrl(context: Context, url: String) {
  try {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    context.startActivity(intent)
  } catch (_: Exception) {
    Toast.makeText(context, "Unable to open supplier link on this device", Toast.LENGTH_SHORT)
      .show()
  }
}

@Composable
fun CompatibilityBadge(
  status: CompatibilityStatus,
  modifier: Modifier = Modifier,
) {
  val (bg, fg, icon, label) =
    when (status) {
      CompatibilityStatus.EXACT_FIT ->
        Quad(FitEmeraldContainer, OnFitEmeraldContainer, Icons.Filled.CheckCircle, "Exact Fit")
      CompatibilityStatus.UNIVERSAL_FIT ->
        Quad(
          MaterialTheme.colorScheme.primaryContainer,
          MaterialTheme.colorScheme.onPrimaryContainer,
          Icons.Filled.Verified,
          "Universal Fit",
        )
      CompatibilityStatus.NO_VEHICLE_SELECTED ->
        Quad(
          MaterialTheme.colorScheme.surfaceVariant,
          MaterialTheme.colorScheme.onSurfaceVariant,
          Icons.Filled.DirectionsCar,
          "Check Fitment",
        )
      CompatibilityStatus.NOT_COMPATIBLE ->
        Quad(
          MaterialTheme.colorScheme.errorContainer,
          MaterialTheme.colorScheme.error,
          Icons.Filled.Warning,
          "Not Compatible",
        )
    }

  Surface(
    color = bg,
    shape = RoundedCornerShape(8.dp),
    modifier = modifier,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = fg,
        modifier = Modifier.size(14.dp),
      )
      Spacer(modifier = Modifier.width(4.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = fg,
        fontWeight = FontWeight.SemiBold,
      )
    }
  }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
fun MatchScoreBadge(
  score: Int,
  modifier: Modifier = Modifier,
) {
  val containerColor =
    when {
      score >= 88 -> MaterialTheme.colorScheme.secondary
      score >= 75 -> MaterialTheme.colorScheme.primary
      else -> MaterialTheme.colorScheme.surfaceVariant
    }
  val contentColor =
    when {
      score >= 88 -> MaterialTheme.colorScheme.onSecondary
      score >= 75 -> MaterialTheme.colorScheme.onPrimary
      else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

  Surface(
    color = containerColor,
    shape = RoundedCornerShape(10.dp),
    modifier = modifier,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
    ) {
      Icon(
        imageVector = Icons.Filled.ElectricBolt,
        contentDescription = null,
        tint = contentColor,
        modifier = Modifier.size(14.dp),
      )
      Spacer(modifier = Modifier.width(3.dp))
      Text(
        text = "$score MATCH",
        style = MaterialTheme.typography.labelSmall,
        color = contentColor,
        fontWeight = FontWeight.Bold,
      )
    }
  }
}

@Composable
fun VehicleFitmentBar(
  activeVehicle: SavedVehicleEntity?,
  onSelectVehicleClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onSelectVehicleClick,
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(16.dp),
    border =
      BorderStroke(
        width = 1.dp,
        color =
          if (activeVehicle != null) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
          else MaterialTheme.colorScheme.outline,
      ),
    tonalElevation = 2.dp,
    modifier = modifier.fillMaxWidth().testTag("vehicle_fitment_bar"),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
      Box(
        contentAlignment = Alignment.Center,
        modifier =
          Modifier.size(40.dp)
            .clip(CircleShape)
            .background(
              if (activeVehicle != null) MaterialTheme.colorScheme.primaryContainer
              else MaterialTheme.colorScheme.surfaceVariant
            ),
      ) {
        Icon(
          imageVector = Icons.Filled.DirectionsCar,
          contentDescription = "Active vehicle",
          tint =
            if (activeVehicle != null) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(22.dp),
        )
      }
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = if (activeVehicle != null) "ACTIVE VEHICLE" else "NO VEHICLE SELECTED",
          style = MaterialTheme.typography.labelSmall,
          color =
            if (activeVehicle != null) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
          text = activeVehicle?.fullDisplay() ?: "Tap to choose your car or truck",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = RoundedCornerShape(8.dp),
      ) {
        Text(
          text = if (activeVehicle != null) "Switch" else "Select",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onPrimaryContainer,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
        )
      }
    }
  }
}

@Composable
fun PartListingCard(
  item: PartWithDetails,
  isTopPick: Boolean,
  onClick: () -> Unit,
  onQuickAddBestOffer: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val bestOffer = item.bestOffer
  Card(
    onClick = onClick,
    colors =
      CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surface,
      ),
    border =
      BorderStroke(
        width = if (isTopPick) 1.5.dp else 1.dp,
        color =
          if (isTopPick) MaterialTheme.colorScheme.secondary
          else MaterialTheme.colorScheme.outlineVariant,
      ),
    elevation = CardDefaults.cardElevation(defaultElevation = if (isTopPick) 4.dp else 1.dp),
    shape = RoundedCornerShape(18.dp),
    modifier = modifier.fillMaxWidth().testTag("part_card_${item.part.id}"),
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      if (isTopPick) {
        Surface(
          color = MaterialTheme.colorScheme.secondaryContainer,
          shape = RoundedCornerShape(8.dp),
          modifier = Modifier.padding(bottom = 10.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.Verified,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.secondary,
              modifier = Modifier.size(14.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "#1 BEST PART PICK • REVIEWS + PRICE + FIT",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSecondaryContainer,
              fontWeight = FontWeight.Bold,
            )
          }
        }
      }

      Row(
        verticalAlignment = Alignment.Top,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Box(
          modifier =
            Modifier.size(94.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
          Image(
            painter = painterResource(id = partImageRes(item.part.imageKey)),
            contentDescription = item.part.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize(),
          )
          Box(
            modifier =
              Modifier.matchParentSize()
                .background(
                  Brush.verticalGradient(
                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.28f))
                  )
                )
          )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
          Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = "${item.part.brand} • ${item.part.partNumber}",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.primary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(6.dp))
            MatchScoreBadge(score = item.matchScore)
          }

          Spacer(modifier = Modifier.height(4.dp))

          Text(
            text = item.part.name,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )

          Spacer(modifier = Modifier.height(6.dp))

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = "Rating",
                tint = Color(0xFFF59E0B),
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(3.dp))
              Text(
                text = String.format(Locale.US, "%.1f", item.averageRating),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = " (${item.reviewCount})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            CompatibilityBadge(status = item.compatibilityStatus)
          }
        }
      }

      if (item.part.conditionTag != "New") {
        Spacer(modifier = Modifier.height(8.dp))
        val isSalvage = item.part.conditionTag.contains("Salvage", ignoreCase = true)
        Surface(
          color =
            if (isSalvage) WarningAmberContainer
            else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
          shape = RoundedCornerShape(8.dp),
        ) {
          Text(
            text = item.part.conditionTag,
            style = MaterialTheme.typography.labelSmall,
            color =
              if (isSalvage) WarningAmber
              else MaterialTheme.colorScheme.onPrimaryContainer,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = item.fitmentDetailNote,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )

      Spacer(modifier = Modifier.height(12.dp))

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
          Text(
            text = "From ${formatCurrency(item.lowestTotalPrice)}",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          if (bestOffer != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Filled.LocalShipping,
                contentDescription = null,
                tint = FitEmerald,
                modifier = Modifier.size(13.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "${bestOffer.supplierName} • ${item.offers.size} suppliers",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Filled.Schedule,
                contentDescription = "Customer ETA",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(13.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = bestOffer.deliveryEstimate,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }

        if (bestOffer != null) {
          Button(
            onClick = onQuickAddBestOffer,
            colors =
              ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
              ),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.testTag("quick_add_${item.part.id}"),
          ) {
            Text(
              text = "Compare ${item.offers.size}",
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }
      }
    }
  }
}

@Composable
fun ScoreProgressRow(
  label: String,
  score: Int,
  accentColor: Color,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxWidth()) {
    Row(
      horizontalArrangement = Arrangement.SpaceBetween,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = "$score/100",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
    Spacer(modifier = Modifier.height(4.dp))
    LinearProgressIndicator(
      progress = { (score / 100f).coerceIn(0f, 1f) },
      color = accentColor,
      trackColor = MaterialTheme.colorScheme.surfaceVariant,
      modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
    )
  }
}

@Composable
fun LegalDisclaimerCard(
  title: String,
  body: String,
  modifier: Modifier = Modifier,
  isWarning: Boolean = false,
  onViewAllLegal: (() -> Unit)? = null,
) {
  val bg =
    if (isWarning) WarningAmberContainer
    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
  val borderColor =
    if (isWarning) WarningAmber.copy(alpha = 0.55f)
    else MaterialTheme.colorScheme.outlineVariant
  val titleColor =
    if (isWarning) WarningAmber else MaterialTheme.colorScheme.onSurface
  val bodyColor =
    if (isWarning) WarningAmber else MaterialTheme.colorScheme.onSurfaceVariant

  Surface(
    color = bg,
    shape = RoundedCornerShape(14.dp),
    border = BorderStroke(1.dp, borderColor),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(
      verticalArrangement = Arrangement.spacedBy(4.dp),
      modifier = Modifier.padding(12.dp),
    ) {
      Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f),
        ) {
          Icon(
            imageVector = if (isWarning) Icons.Filled.WarningAmber else Icons.Filled.Gavel,
            contentDescription = null,
            tint = if (isWarning) WarningAmber else MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = titleColor,
            fontWeight = FontWeight.Bold,
          )
        }
        if (onViewAllLegal != null) {
          TextButton(
            onClick = onViewAllLegal,
            modifier = Modifier.testTag("view_full_legal_terms_button"),
          ) {
            Text("Full Legal Terms", style = MaterialTheme.typography.labelSmall)
          }
        }
      }
      Text(
        text = body,
        style = MaterialTheme.typography.bodySmall,
        color = bodyColor,
      )
    }
  }
}

@Composable
fun LegalTermsDialog(
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Legal Notices & Terms of Use") },
    text = {
      Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.verticalScroll(rememberScrollState()),
      ) {
        Text(
          text = LegalDisclaimers.APP_LIMITATION_OF_LIABILITY,
          style = MaterialTheme.typography.bodySmall,
        )
        Text(
          text = LegalDisclaimers.FITMENT_VERIFICATION,
          style = MaterialTheme.typography.bodySmall,
        )
        Text(
          text = LegalDisclaimers.REPAIR_BUDDY_DIAGNOSTIC,
          style = MaterialTheme.typography.bodySmall,
        )
        Text(
          text = LegalDisclaimers.SALVAGE_AND_USED_PARTS,
          style = MaterialTheme.typography.bodySmall,
        )
        Text(
          text = LegalDisclaimers.TIRE_AND_SAFETY_CRITICAL,
          style = MaterialTheme.typography.bodySmall,
        )
        Text(
          text = LegalDisclaimers.THIRD_PARTY_SUPPLIER_AND_ETA,
          style = MaterialTheme.typography.bodySmall,
        )
        Text(
          text = LegalDisclaimers.PARTNER_COMMISSION_DISCLOSURE,
          style = MaterialTheme.typography.bodySmall,
        )
      }
    },
    confirmButton = {
      Button(
        onClick = onDismiss,
        modifier = Modifier.testTag("close_legal_terms_button"),
      ) {
        Text("Acknowledge")
      }
    },
  )
}
