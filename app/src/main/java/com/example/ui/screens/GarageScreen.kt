package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.CatalogSeedData
import com.example.data.local.SavedVehicleEntity
import com.example.domain.CompatibilityStatus
import com.example.domain.GarageSpecialDeal
import com.example.domain.LegalDisclaimers
import com.example.ui.AutoPartUiState
import com.example.ui.components.LegalDisclaimerCard
import com.example.ui.components.LegalTermsDialog
import com.example.ui.components.PartListingCard
import com.example.ui.components.formatCurrency
import com.example.ui.theme.FitEmerald
import com.example.ui.theme.FitEmeraldContainer
import com.example.ui.theme.OnFitEmeraldContainer

@Composable
fun GarageScreen(
  uiState: AutoPartUiState,
  onActivateVehicle: (Int) -> Unit,
  onClearActiveVehicle: () -> Unit,
  onAddVehicle: (Int, String, String, String, String) -> Unit,
  onDeleteVehicle: (Int) -> Unit,
  onRefreshNotificationPermission: (Boolean) -> Unit,
  onToggleShippingAlerts: (Boolean) -> Unit,
  onToggleGarageSpecials: (Boolean) -> Unit,
  onSendGarageSpecialAlertNow: () -> Unit,
  onPartClick: (String) -> Unit,
  onSearchForActiveVehicle: () -> Unit,
  onSignOut: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  var showAddDialog by remember { mutableStateOf(false) }
  var showLegalDialog by remember { mutableStateOf(false) }
  var permissionDeniedOnce by remember { mutableStateOf(false) }
  val context = LocalContext.current
  val notifPermissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      permissionDeniedOnce = !granted
      onRefreshNotificationPermission(granted)
    }

  val strictCompatibleParts =
    remember(uiState.allParts, uiState.activeVehicle) {
      if (uiState.activeVehicle == null) emptyList()
      else
        uiState.allParts
          .filter { it.compatibilityStatus == CompatibilityStatus.EXACT_FIT }
          .sortedByDescending { it.matchScore }
    }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
      modifier = Modifier.fillMaxSize().widthIn(max = 780.dp).testTag("garage_list"),
    ) {
      item(key = "garage_header") {
        Row(
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "My Garage",
              style = MaterialTheme.typography.headlineMedium,
            )
            Text(
              text = "Saved vehicles automatically enforce strict compatibility in searches",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Spacer(modifier = Modifier.width(12.dp))
          Button(
            onClick = { showAddDialog = true },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.height(48.dp).testTag("add_vehicle_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Add,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Add Car")
          }
        }
      }

      item(key = "cloud_account_status") {
        Surface(
          color = MaterialTheme.colorScheme.surface,
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth().testTag("cloud_account_card"),
        ) {
          Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text =
                  if (uiState.userDisplayName.isNotBlank()) "Cloud Sync • ${uiState.userDisplayName}"
                  else "Cloud Sync Active",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              if (uiState.userEmail.isNotBlank()) {
                Text(
                  text = uiState.userEmail,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
            Spacer(modifier = Modifier.width(10.dp))
            OutlinedButton(
              onClick = onSignOut,
              modifier = Modifier.height(48.dp).testTag("sign_out_button"),
            ) {
              Text("Sign Out")
            }
          }
        }
      }

      if (!uiState.cloudError.isNullOrBlank()) {
        item(key = "garage_cloud_error") {
          Surface(
            color = MaterialTheme.colorScheme.errorContainer,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().testTag("garage_cloud_error_banner"),
          ) {
            Text(
              text = "Cloud sync warning: ${uiState.cloudError}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onErrorContainer,
              modifier = Modifier.padding(12.dp),
            )
          }
        }
      }

      if (uiState.savedVehicles.isEmpty()) {
        item(key = "empty_garage") {
          Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              modifier = Modifier.padding(28.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.DirectionsCar,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(48.dp),
              )
              Spacer(modifier = Modifier.height(10.dp))
              Text(
                text = "Your garage is empty",
                style = MaterialTheme.typography.titleMedium,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = "Save your car's year, make, model, and trim to automatically filter every search for strict fitment.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Spacer(modifier = Modifier.height(14.dp))
              Button(onClick = { showAddDialog = true }) {
                Text("Save Your First Vehicle")
              }
            }
          }
        }
      } else {
        items(
          items = uiState.savedVehicles,
          key = { it.id },
        ) { vehicle ->
          SavedVehicleCard(
            vehicle = vehicle,
            onActivate = { onActivateVehicle(vehicle.id) },
            onDelete = { onDeleteVehicle(vehicle.id) },
          )
        }

        if (uiState.activeVehicle != null) {
          item(key = "clear_active") {
            Row(
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.fillMaxWidth(),
            ) {
              TextButton(
                onClick = onClearActiveVehicle,
                modifier = Modifier.testTag("clear_active_vehicle_button"),
              ) {
                Text("Browse Without Vehicle Filter")
              }
              OutlinedButton(
                onClick = onSearchForActiveVehicle,
                modifier = Modifier.height(44.dp).testTag("search_vehicle_parts_button"),
              ) {
                Text("Search All ${uiState.activeVehicle.model} Parts")
              }
            }
          }
        }
      }

      item(key = "garage_notifications_and_specials") {
        GarageAlertsAndSpecialsCard(
          uiState = uiState,
          permissionDeniedOnce = permissionDeniedOnce,
          onAllowNotificationsClick = {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
              notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
              onRefreshNotificationPermission(true)
            }
          },
          onOpenSystemNotificationSettings = {
            val intent =
              Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
              }
            context.startActivity(intent)
          },
          onToggleShippingAlerts = { enabled ->
            if (enabled && !uiState.notificationSettings.osPermissionGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
              notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
              onToggleShippingAlerts(enabled)
            }
          },
          onToggleGarageSpecials = { enabled ->
            if (enabled && !uiState.notificationSettings.osPermissionGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
              notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
              onToggleGarageSpecials(enabled)
            }
          },
          onSendGarageSpecialAlertNow = onSendGarageSpecialAlertNow,
          onPartClick = onPartClick,
        )
      }

      if (uiState.activeVehicle != null) {
        item(key = "recommended_header") {
          Column(modifier = Modifier.padding(top = 6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Filled.Verified,
                contentDescription = null,
                tint = FitEmerald,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "Strict Exact-Fit Parts (${strictCompatibleParts.size})",
                style = MaterialTheme.typography.titleLarge,
              )
            }
            Text(
              text = "Verified for ${uiState.activeVehicle.fullDisplay()}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        if (strictCompatibleParts.isEmpty()) {
          item(key = "no_exact_matches") {
            Surface(
              color = MaterialTheme.colorScheme.surface,
              shape = RoundedCornerShape(14.dp),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text =
                  "No model-specific parts in catalog for ${uiState.activeVehicle.fullDisplay()} yet. Enable \"+ Universal\" on the Search tab to see universal accessories.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(16.dp),
              )
            }
          }
        } else {
          items(
            items = strictCompatibleParts.take(5),
            key = { "garage_${it.part.id}" },
          ) { item ->
            PartListingCard(
              item = item,
              isTopPick = item.part.id == strictCompatibleParts.firstOrNull()?.part?.id,
              onClick = { onPartClick(item.part.id) },
              onQuickAddBestOffer = { onPartClick(item.part.id) },
            )
          }
        }
      }

      item(key = "garage_fitment_disclaimer") {
        LegalDisclaimerCard(
          title = "Fitment Verification & Liability Notice",
          body = LegalDisclaimers.FITMENT_VERIFICATION,
          onViewAllLegal = { showLegalDialog = true },
          modifier = Modifier.testTag("garage_legal_disclaimer"),
        )
      }
    }
  }

  if (showAddDialog) {
    AddVehicleDialog(
      onDismiss = { showAddDialog = false },
      onSave = { year, make, model, trim, nickname ->
        onAddVehicle(year, make, model, trim, nickname)
        showAddDialog = false
      },
    )
  }

  if (showLegalDialog) {
    LegalTermsDialog(onDismiss = { showLegalDialog = false })
  }
}

@Composable
private fun GarageAlertsAndSpecialsCard(
  uiState: AutoPartUiState,
  permissionDeniedOnce: Boolean,
  onAllowNotificationsClick: () -> Unit,
  onOpenSystemNotificationSettings: () -> Unit,
  onToggleShippingAlerts: (Boolean) -> Unit,
  onToggleGarageSpecials: (Boolean) -> Unit,
  onSendGarageSpecialAlertNow: () -> Unit,
  onPartClick: (String) -> Unit,
) {
  val settings = uiState.notificationSettings
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
    shape = RoundedCornerShape(18.dp),
    modifier = Modifier.fillMaxWidth().testTag("garage_alerts_card"),
  ) {
    Column(
      verticalArrangement = Arrangement.spacedBy(10.dp),
      modifier = Modifier.padding(16.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
          Icon(
            imageVector =
              if (settings.osPermissionGranted) Icons.Filled.NotificationsActive
              else Icons.Filled.NotificationsOff,
            contentDescription = null,
            tint =
              if (settings.osPermissionGranted) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.width(8.dp))
          Column {
            Text(
              text = "Garage Sale & Shipping Alerts",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text =
                if (settings.osPermissionGranted) "Allowed • Tailored to your saved vehicles"
                else "Allow notifications for order shipping & part sales",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      if (!settings.osPermissionGranted) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Button(
            onClick = onAllowNotificationsClick,
            modifier = Modifier.height(44.dp).testTag("allow_notifications_button"),
          ) {
            Text("Allow Notifications")
          }
          if (permissionDeniedOnce) {
            OutlinedButton(
              onClick = onOpenSystemNotificationSettings,
              modifier = Modifier.height(44.dp),
            ) {
              Text("App Settings")
            }
          }
        }
      }

      Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text("Parts on Sale for Saved Cars", style = MaterialTheme.typography.titleSmall)
          Text(
            text = "Alerts when compatible parts drop in price",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Switch(
          checked = settings.garageSpecialsEnabled && settings.osPermissionGranted,
          onCheckedChange = onToggleGarageSpecials,
          modifier = Modifier.testTag("garage_specials_switch"),
        )
      }

      Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text("Shipping & Customer ETA Updates", style = MaterialTheme.typography.titleSmall)
          Text(
            text = "Order dispatch, pickup readiness & ETA changes",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Switch(
          checked = settings.shippingAlertsEnabled && settings.osPermissionGranted,
          onCheckedChange = onToggleShippingAlerts,
          modifier = Modifier.testTag("shipping_alerts_switch"),
        )
      }

      if (uiState.garageSpecials.isNotEmpty()) {
        Row(
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "Live Garage Specials (${uiState.garageSpecials.size})",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
          )
          TextButton(
            onClick = onSendGarageSpecialAlertNow,
            modifier = Modifier.testTag("send_garage_special_alert_button"),
          ) {
            Text("Notify Top Deal")
          }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          items(
            items = uiState.garageSpecials.take(6),
            key = { "${it.vehicleId}_${it.partId}" },
          ) { deal ->
            GarageSpecialDealChipCard(
              deal = deal,
              onClick = { onPartClick(deal.partId) },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun GarageSpecialDealChipCard(
  deal: GarageSpecialDeal,
  onClick: () -> Unit,
) {
  Card(
    onClick = onClick,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    shape = RoundedCornerShape(14.dp),
    modifier = Modifier.width(230.dp).testTag("garage_special_${deal.partId}"),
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
        Surface(
          color = FitEmeraldContainer,
          shape = RoundedCornerShape(6.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.LocalOffer,
              contentDescription = null,
              tint = OnFitEmeraldContainer,
              modifier = Modifier.size(12.dp),
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
              text = "${deal.discountPercent}% OFF",
              style = MaterialTheme.typography.labelSmall,
              color = OnFitEmeraldContainer,
              fontWeight = FontWeight.Bold,
            )
          }
        }
        Text(
          text = deal.vehicleLabel,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.primary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Text(
        text = "${deal.brand} ${deal.partName}",
        style = MaterialTheme.typography.titleSmall,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Text(
          text = formatCurrency(deal.salePrice),
          style = MaterialTheme.typography.titleMedium,
          color = FitEmerald,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = formatCurrency(deal.regularPrice),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textDecoration = TextDecoration.LineThrough,
        )
      }
      Text(
        text = "${deal.supplierName} • ${deal.deliveryEstimate}",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun SavedVehicleCard(
  vehicle: SavedVehicleEntity,
  onActivate: () -> Unit,
  onDelete: () -> Unit,
) {
  Card(
    onClick = onActivate,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border =
      BorderStroke(
        width = if (vehicle.isActive) 1.5.dp else 1.dp,
        color =
          if (vehicle.isActive) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.outlineVariant,
      ),
    elevation = CardDefaults.cardElevation(defaultElevation = if (vehicle.isActive) 3.dp else 1.dp),
    shape = RoundedCornerShape(16.dp),
    modifier = Modifier.fillMaxWidth().testTag("garage_vehicle_${vehicle.id}"),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(14.dp),
    ) {
      Icon(
        imageVector = Icons.Filled.DirectionsCar,
        contentDescription = vehicle.displayTitle(),
        tint =
          if (vehicle.isActive) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(30.dp),
      )
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = "${vehicle.year} ${vehicle.make} ${vehicle.model}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          if (vehicle.isActive) {
            Surface(
              color = FitEmeraldContainer,
              shape = RoundedCornerShape(6.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.CheckCircle,
                  contentDescription = null,
                  tint = OnFitEmeraldContainer,
                  modifier = Modifier.size(12.dp),
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                  text = "Active",
                  style = MaterialTheme.typography.labelSmall,
                  color = OnFitEmeraldContainer,
                )
              }
            }
          }
        }
        if (vehicle.engineTrim.isNotBlank()) {
          Text(
            text = "Trim: ${vehicle.engineTrim}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary,
          )
        }
        if (vehicle.nickname.isNotBlank()) {
          Text(
            text = vehicle.nickname,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      if (!vehicle.isActive) {
        TextButton(
          onClick = onActivate,
          modifier = Modifier.testTag("activate_vehicle_${vehicle.id}"),
        ) {
          Text("Use")
        }
      }

      IconButton(
        onClick = onDelete,
        modifier = Modifier.testTag("delete_vehicle_${vehicle.id}"),
      ) {
        Icon(
          imageVector = Icons.Filled.DeleteOutline,
          contentDescription = "Remove vehicle",
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun AddVehicleDialog(
  onDismiss: () -> Unit,
  onSave: (Int, String, String, String, String) -> Unit,
) {
  var yearText by remember { mutableStateOf("") }
  var make by remember { mutableStateOf("") }
  var model by remember { mutableStateOf("") }
  var trim by remember { mutableStateOf("") }
  var nickname by remember { mutableStateOf("") }

  val parsedYear = yearText.trim().toIntOrNull()
  val isValid =
    parsedYear != null && parsedYear in 1960..2030 && make.isNotBlank() && model.isNotBlank()

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Save Vehicle to Garage") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "Quick presets or enter your car details below:",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          items(CatalogSeedData.vehiclePresets) { preset ->
            FilterChip(
              selected =
                yearText == preset.year.toString() &&
                  make == preset.make &&
                  model == preset.model,
              onClick = {
                yearText = preset.year.toString()
                make = preset.make
                model = preset.model
                trim = preset.engineTrim
              },
              label = { Text("${preset.year} ${preset.make} ${preset.model}") },
            )
          }
        }
        OutlinedTextField(
          value = yearText,
          onValueChange = { if (it.length <= 4) yearText = it.filter { ch -> ch.isDigit() } },
          label = { Text("Year * (e.g. 2020)") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          modifier = Modifier.fillMaxWidth().testTag("vehicle_year_input"),
        )
        OutlinedTextField(
          value = make,
          onValueChange = { make = it },
          label = { Text("Make * (e.g. Honda)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("vehicle_make_input"),
        )
        OutlinedTextField(
          value = model,
          onValueChange = { model = it },
          label = { Text("Model * (e.g. Civic)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("vehicle_model_input"),
        )
        OutlinedTextField(
          value = trim,
          onValueChange = { trim = it },
          label = { Text("Trim / Engine (e.g. 1.5L Turbo EX)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("vehicle_trim_input"),
        )
        OutlinedTextField(
          value = nickname,
          onValueChange = { nickname = it },
          label = { Text("Nickname (optional)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("vehicle_nickname_input"),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (parsedYear != null) {
            onSave(parsedYear, make, model, trim, nickname)
          }
        },
        enabled = isValid,
        modifier = Modifier.testTag("save_vehicle_button"),
      ) {
        Text("Save & Activate")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancel") }
    },
  )
}
