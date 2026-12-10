package com.example.ui.screens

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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.domain.CodeSeverity
import com.example.domain.LegalDisclaimers
import com.example.domain.RepairBuddyEngine
import com.example.ui.AutoPartUiState
import com.example.ui.components.LegalDisclaimerCard
import com.example.ui.components.LegalTermsDialog
import com.example.ui.components.PartListingCard
import com.example.ui.components.VehicleFitmentBar
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerRedContainer
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberContainer

@Composable
fun RepairBuddyScreen(
  uiState: AutoPartUiState,
  onCodeChange: (String) -> Unit,
  onDiagnoseClick: (String?) -> Unit,
  onOpenGarage: () -> Unit,
  onPartClick: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val diagnosis = uiState.repairBuddyDiagnosis
  val isFormatWarning =
    uiState.repairBuddyCode.isNotBlank() && !RepairBuddyEngine.isValidObdFormat(uiState.repairBuddyCode)
  var showLegalDialog by remember { mutableStateOf(false) }

  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = modifier.fillMaxSize().testTag("repair_buddy_screen"),
  ) {
    // Pinned Top OBD-II Search Bar
    Surface(
      color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
      tonalElevation = 2.dp,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier =
          Modifier
            .widthIn(max = 780.dp)
            .align(Alignment.CenterHorizontally)
            .padding(horizontal = 16.dp, vertical = 10.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Filled.Build,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.secondary,
              modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Repair Buddy",
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
            )
          }
          Text(
            text = "OBD-II Code Search",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
          )
        }

        Row(
          verticalAlignment = Alignment.Top,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          OutlinedTextField(
            value = uiState.repairBuddyCode,
            onValueChange = onCodeChange,
            placeholder = { Text("Enter OBD-II code (e.g. P0304, P0171, C0035)") },
            singleLine = true,
            isError = isFormatWarning,
            supportingText =
              if (isFormatWarning) {
                { Text("Standard OBD-II codes start with P, C, B, or U + 4 hex digits") }
              } else null,
            trailingIcon = {
              if (uiState.repairBuddyCode.isNotEmpty()) {
                IconButton(
                  onClick = { onCodeChange("") },
                  modifier = Modifier.testTag("clear_obd_code_button"),
                ) {
                  Icon(Icons.Filled.Close, contentDescription = "Clear OBD code")
                }
              }
            },
            keyboardOptions =
              KeyboardOptions(
                capitalization = KeyboardCapitalization.Characters,
                imeAction = ImeAction.Search,
              ),
            keyboardActions = KeyboardActions(onSearch = { onDiagnoseClick(null) }),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.weight(1f).testTag("obd_code_input"),
          )

          Button(
            onClick = { onDiagnoseClick(null) },
            enabled = uiState.repairBuddyCode.isNotBlank(),
            colors =
              ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.height(56.dp).testTag("diagnose_code_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.ElectricBolt,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text("Diagnose")
          }
        }
      }
    }

    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
      LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize().widthIn(max = 780.dp),
      ) {
        item(key = "vehicle_context") {
          VehicleFitmentBar(
            activeVehicle = uiState.activeVehicle,
            onSelectVehicleClick = onOpenGarage,
          )
        }

        item(key = "quick_sample_codes") {
          Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            shape = RoundedCornerShape(18.dp),
          ) {
            Column(
              verticalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier.padding(14.dp),
            ) {
              Text(
                text = "Common scan tool codes — tap to diagnose:",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(RepairBuddyEngine.quickSampleCodes) { (code, label) ->
                  FilterChip(
                    selected = diagnosis?.code == code,
                    onClick = { onDiagnoseClick(code) },
                    label = { Text("$code • $label") },
                    modifier = Modifier.testTag("sample_obd_${code.lowercase()}"),
                  )
                }
              }
            }
          }
        }

      if (diagnosis == null) {
        item(key = "disclaimer_preview") {
          DisclaimerBannerCard()
        }
      } else {
        // Diagnosis Summary Card
        item(key = "diagnosis_result") {
          val (sevBg, sevFg) =
            when (diagnosis.severity) {
              CodeSeverity.HIGH -> DangerRedContainer to DangerRed
              CodeSeverity.MODERATE -> WarningAmberContainer to WarningAmber
              CodeSeverity.LOW ->
                MaterialTheme.colorScheme.primaryContainer to
                  MaterialTheme.colorScheme.onPrimaryContainer
            }

          Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
            shape = RoundedCornerShape(18.dp),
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
                Surface(
                  color = MaterialTheme.colorScheme.primaryContainer,
                  shape = RoundedCornerShape(8.dp),
                ) {
                  Text(
                    text = diagnosis.code,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                  )
                }
                Surface(
                  color = sevBg,
                  shape = RoundedCornerShape(8.dp),
                ) {
                  Text(
                    text = diagnosis.severity.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = sevFg,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                  )
                }
              }

              Text(
                text = diagnosis.title,
                style = MaterialTheme.typography.titleLarge,
              )
              Text(
                text = "System Affected: ${diagnosis.systemAffected}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
              )
              Text(
                text = diagnosis.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )

              Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(
                  verticalArrangement = Arrangement.spacedBy(4.dp),
                  modifier = Modifier.padding(12.dp),
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                      imageVector = Icons.Filled.Info,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                      text = "Other Issues That Can Affect This System",
                      style = MaterialTheme.typography.titleSmall,
                    )
                  }
                  diagnosis.otherPossibleCauses.forEach { cause ->
                    Text(
                      text = "• $cause",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              }
            }
          }
        }

        // Mandatory Prominent Disclaimer
        item(key = "disclaimer_active") {
          DisclaimerBannerCard()
        }

        // Recommended Primary & Secondary Parts
        item(key = "recommended_parts_header") {
          Column {
            Text(
              text = "Most Common Part to Fix ${diagnosis.code}",
              style = MaterialTheme.typography.titleLarge,
            )
            Text(
              text =
                if (uiState.activeVehicle != null) {
                  "Filtered for compatibility with your ${uiState.activeVehicle.fullDisplay()} and ranked by reviews & price"
                } else {
                  "Ranked by verified user reviews & lowest supplier price"
                },
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        val primary = diagnosis.primaryPart
        if (primary == null) {
          item(key = "no_part_match") {
            Surface(
              color = MaterialTheme.colorScheme.surface,
              shape = RoundedCornerShape(16.dp),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text =
                  "No exact-fit part found in catalog for ${uiState.activeVehicle?.displayTitle() ?: "this vehicle"} under ${diagnosis.systemAffected}. Switch or clear your Garage vehicle to view all available parts.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(16.dp),
              )
            }
          }
        } else {
          item(key = "primary_part") {
            PartListingCard(
              item = primary,
              isTopPick = true,
              onClick = { onPartClick(primary.part.id) },
              onQuickAddBestOffer = { onPartClick(primary.part.id) },
            )
          }

          if (diagnosis.secondaryParts.isNotEmpty()) {
            item(key = "secondary_header") {
              Text(
                text = "Related Common Replacements",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 4.dp),
              )
            }
            items(
              items = diagnosis.secondaryParts,
              key = { "rb_${it.part.id}" },
            ) { item ->
              PartListingCard(
                item = item,
                isTopPick = false,
                onClick = { onPartClick(item.part.id) },
                onQuickAddBestOffer = { onPartClick(item.part.id) },
              )
            }
          }
        }
      }

      item(key = "repair_legal_footer") {
        LegalDisclaimerCard(
          title = "Safety, Liability & Professional Inspection Notice",
          body = "${LegalDisclaimers.TIRE_AND_SAFETY_CRITICAL}\n\n${LegalDisclaimers.APP_LIMITATION_OF_LIABILITY}",
          onViewAllLegal = { showLegalDialog = true },
          modifier = Modifier.testTag("repair_buddy_legal_footer"),
        )
      }
      }
    }
  }

  if (showLegalDialog) {
    LegalTermsDialog(onDismiss = { showLegalDialog = false })
  }
}

@Composable
private fun DisclaimerBannerCard() {
  Surface(
    color = WarningAmberContainer,
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.55f)),
    modifier = Modifier.fillMaxWidth().testTag("repair_buddy_disclaimer"),
  ) {
    Row(
      verticalAlignment = Alignment.Top,
      modifier = Modifier.padding(14.dp),
    ) {
      Icon(
        imageVector = Icons.Filled.WarningAmber,
        contentDescription = "Diagnostic disclaimer",
        tint = WarningAmber,
        modifier = Modifier.size(22.dp).padding(top = 2.dp),
      )
      Spacer(modifier = Modifier.width(10.dp))
      Text(
        text = RepairBuddyEngine.DISCLAIMER_TEXT,
        style = MaterialTheme.typography.bodySmall,
        color = WarningAmber,
        fontWeight = FontWeight.Medium,
      )
    }
  }
}
