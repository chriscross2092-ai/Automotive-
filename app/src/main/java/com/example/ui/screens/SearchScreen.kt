package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.BestPartPriority
import com.example.domain.LegalDisclaimers
import com.example.domain.SortMode
import com.example.ui.AutoPartUiState
import com.example.ui.components.LegalDisclaimerCard
import com.example.ui.components.LegalTermsDialog
import com.example.ui.components.PartListingCard
import com.example.ui.components.VehicleFitmentBar
import com.example.ui.theme.FitEmeraldContainer
import com.example.ui.theme.OnFitEmeraldContainer
import com.example.ui.theme.currentSeasonalCarTheme

private val Categories =
  listOf(
    "All",
    "Brakes & Suspension",
    "Powertrain",
    "Tires",
    "Salvage Yard",
    "Ignition & Electrical",
  )

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
  uiState: AutoPartUiState,
  onQueryChange: (String) -> Unit,
  onCategorySelect: (String) -> Unit,
  onSortSelect: (SortMode) -> Unit,
  onPrioritySelect: (BestPartPriority) -> Unit,
  onStrictCompatibilityToggle: (Boolean) -> Unit,
  onIncludeUniversalToggle: (Boolean) -> Unit,
  onFreeShippingToggle: (Boolean) -> Unit,
  onMinRatingSelect: (Double) -> Unit,
  onMaxPriceSelect: (Double?) -> Unit,
  onResetFilters: () -> Unit,
  onActivateVehicle: (Int) -> Unit,
  onClearVehicle: () -> Unit,
  onOpenGarage: () -> Unit,
  onPartClick: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var showFilterSheet by remember { mutableStateOf(false) }
  var showVehicleSheet by remember { mutableStateOf(false) }
  var showLegalDialog by remember { mutableStateOf(false) }

  if (uiState.isLoading) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      CircularProgressIndicator()
    }
    return
  }

  val seasonal = remember { currentSeasonalCarTheme() }

  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = modifier.fillMaxSize(),
  ) {
    // Pinned Top Search Bar & Streamlined Categories
    Surface(
      color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
      tonalElevation = 2.dp,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier =
          Modifier
            .widthIn(max = 780.dp)
            .align(Alignment.CenterHorizontally)
            .padding(horizontal = 16.dp, vertical = 10.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          OutlinedTextField(
            value = uiState.filters.searchQuery,
            onValueChange = onQueryChange,
            placeholder = {
              Text(
                text = stringResource(id = R.string.search_placeholder),
                style = MaterialTheme.typography.bodyMedium,
              )
            },
            leadingIcon = {
              Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = "Search parts",
              )
            },
            trailingIcon = {
              if (uiState.filters.searchQuery.isNotEmpty()) {
                IconButton(
                  onClick = { onQueryChange("") },
                  modifier = Modifier.testTag("clear_search_button"),
                ) {
                  Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Clear search",
                  )
                }
              }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
              ),
            modifier = Modifier.weight(1f).testTag("search_input_field"),
          )

          Surface(
            onClick = { showFilterSheet = true },
            color =
              if (hasActiveTuning(uiState)) MaterialTheme.colorScheme.primaryContainer
              else MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(14.dp),
            tonalElevation = 2.dp,
            modifier = Modifier.size(54.dp).testTag("open_filters_button"),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Filled.Tune,
                contentDescription = "Tune ranking and filters",
                tint =
                  if (hasActiveTuning(uiState)) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }

        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.fillMaxWidth().testTag("streamlined_categories_row"),
        ) {
          items(Categories) { category ->
            val selected = uiState.filters.selectedCategory == category
            FilterChip(
              selected = selected,
              onClick = { onCategorySelect(category) },
              label = { Text(category) },
              leadingIcon =
                if (selected) {
                  {
                    Icon(
                      imageVector = Icons.Filled.Check,
                      contentDescription = null,
                      modifier = Modifier.size(16.dp),
                    )
                  }
                } else null,
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primary,
                  selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                  selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
                ),
              modifier = Modifier.testTag("category_chip_${category.lowercase().replace(" ", "_")}"),
            )
          }
        }
      }
    }

    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
      LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize().widthIn(max = 780.dp).testTag("search_parts_list"),
      ) {
        // Seasonal Holiday Garage Banner
        item(key = "hero") {
          Box(
            modifier =
              Modifier.fillMaxWidth()
                .height(148.dp)
                .clip(RoundedCornerShape(22.dp)),
          ) {
            Image(
              painter = painterResource(id = seasonal.heroBannerRes),
              contentDescription = seasonal.greetingTitle,
              contentScale = ContentScale.Crop,
              modifier = Modifier.matchParentSize(),
            )
            Box(
              modifier =
                Modifier.matchParentSize()
                  .background(
                    Brush.horizontalGradient(
                      colors =
                        listOf(
                          Color(0xD90E2747),
                          Color(0x99123052),
                          Color(0x22123052),
                        )
                    )
                  )
            )
            Column(
              verticalArrangement = Arrangement.Center,
              modifier = Modifier.fillMaxSize().padding(18.dp),
            ) {
              Surface(
                color = MaterialTheme.colorScheme.secondary,
                shape = RoundedCornerShape(6.dp),
              ) {
                Text(
                  text = seasonal.badgeLabel,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSecondary,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
              }
              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = "Auto Part Buddy",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
              )
              Text(
                text = "${seasonal.greetingTitle} • Ranked by reviews, price & strict fitment",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFE2EEFF),
                maxLines = 2,
              )
            }
          }
        }

        // Active Vehicle Fitment Selector
        item(key = "vehicle_bar") {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            VehicleFitmentBar(
              activeVehicle = uiState.activeVehicle,
              onSelectVehicleClick = { showVehicleSheet = true },
            )

            if (uiState.activeVehicle != null) {
              Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Surface(
                  onClick = {
                    onStrictCompatibilityToggle(!uiState.filters.strictCompatibilityOnly)
                  },
                  color =
                    if (uiState.filters.strictCompatibilityOnly) FitEmeraldContainer
                    else MaterialTheme.colorScheme.surfaceVariant,
                  shape = RoundedCornerShape(10.dp),
                  modifier = Modifier.testTag("strict_compatibility_banner_chip"),
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Filled.Verified,
                      contentDescription = null,
                      tint =
                        if (uiState.filters.strictCompatibilityOnly) OnFitEmeraldContainer
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.size(15.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                      text =
                        if (uiState.filters.strictCompatibilityOnly) {
                          "Strict Fit Active: ${uiState.activeVehicle.displayTitle()}"
                        } else {
                          "Strict Fit Off (Showing All)"
                        },
                      style = MaterialTheme.typography.labelSmall,
                      color =
                        if (uiState.filters.strictCompatibilityOnly) OnFitEmeraldContainer
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                      fontWeight = FontWeight.SemiBold,
                    )
                  }
                }

                if (uiState.filters.strictCompatibilityOnly) {
                  FilterChip(
                    selected = uiState.filters.includeUniversalParts,
                    onClick = { onIncludeUniversalToggle(!uiState.filters.includeUniversalParts) },
                    label = { Text("+ Universal", style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.testTag("include_universal_chip"),
                  )
                }
              }
            }
          }
        }

      // Sort & Ranking Mode Strip
      item(key = "sort_strip") {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = "${uiState.filteredParts.size} parts • ${uiState.filters.priority.label}",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            TextButton(
              onClick = { showFilterSheet = true },
              modifier = Modifier.testTag("ranking_priority_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.FilterList,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text("Ranking Weights")
            }
          }

          LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            items(SortMode.entries) { mode ->
              val selected = uiState.filters.sortMode == mode
              FilterChip(
                selected = selected,
                onClick = { onSortSelect(mode) },
                label = { Text(mode.label) },
                modifier = Modifier.testTag("sort_chip_${mode.name.lowercase()}"),
              )
            }
          }
        }
      }

      // Empty State
      if (uiState.filteredParts.isEmpty()) {
        item(key = "empty") {
          Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(18.dp),
            tonalElevation = 1.dp,
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
          ) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              modifier = Modifier.padding(28.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(44.dp),
              )
              Spacer(modifier = Modifier.height(10.dp))
              Text(
                text = "No strictly compatible parts in this filter",
                style = MaterialTheme.typography.titleMedium,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text =
                  if (uiState.activeVehicle != null && uiState.filters.strictCompatibilityOnly) {
                    "Strict fitment is enabled for ${uiState.activeVehicle.fullDisplay()}. Try including universal parts, switching category, or resetting filters."
                  } else {
                    "Try clearing filters or switching your vehicle to see more compatible options."
                  },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Spacer(modifier = Modifier.height(14.dp))
              Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (uiState.activeVehicle != null && !uiState.filters.includeUniversalParts) {
                  OutlinedButton(
                    onClick = { onIncludeUniversalToggle(true) },
                  ) {
                    Text("Include Universal")
                  }
                }
                Button(
                  onClick = onResetFilters,
                  modifier = Modifier.testTag("reset_filters_button"),
                ) {
                  Text("Reset Filters")
                }
              }
            }
          }
        }
      } else {
        items(
          items = uiState.filteredParts,
          key = { it.part.id },
        ) { item ->
          PartListingCard(
            item = item,
            isTopPick =
              item.part.id == uiState.topPickPart?.part?.id &&
                uiState.filters.sortMode == SortMode.BEST_OVERALL,
            onClick = { onPartClick(item.part.id) },
            onQuickAddBestOffer = { onPartClick(item.part.id) },
          )
        }
      }

      if (uiState.filters.selectedCategory in listOf("Salvage Yard", "Powertrain")) {
        item(key = "salvage_disclaimer") {
          LegalDisclaimerCard(
            title = "Salvage & Used Assembly Notice",
            body = LegalDisclaimers.SALVAGE_AND_USED_PARTS,
            isWarning = true,
            onViewAllLegal = { showLegalDialog = true },
            modifier = Modifier.testTag("search_salvage_disclaimer"),
          )
        }
      }

      item(key = "legal_footer") {
        LegalDisclaimerCard(
          title = "Fitment, ETA & Legal Notice",
          body = "${LegalDisclaimers.FITMENT_VERIFICATION}\n\n${LegalDisclaimers.APP_LIMITATION_OF_LIABILITY}",
          onViewAllLegal = { showLegalDialog = true },
          modifier = Modifier.testTag("search_legal_disclaimer"),
        )
      }
      }
    }
  }

  // Ranking & Filter Bottom Sheet
  if (showFilterSheet) {
    ModalBottomSheet(
      onDismissRequest = { showFilterSheet = false },
      sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
      Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
      ) {
        Row(
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "Best Part Ranking & Filters",
            style = MaterialTheme.typography.headlineSmall,
          )
          TextButton(onClick = onResetFilters) { Text("Reset") }
        }

        Text(
          text = "What matters most for your Best Match Score?",
          style = MaterialTheme.typography.titleSmall,
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          BestPartPriority.entries.forEach { priority ->
            val selected = uiState.filters.priority == priority
            Surface(
              onClick = { onPrioritySelect(priority) },
              color =
                if (selected) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceVariant,
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.fillMaxWidth().testTag("priority_${priority.name.lowercase()}"),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(12.dp),
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = priority.label,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = priority.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                if (selected) {
                  Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = "Selected",
                    tint = MaterialTheme.colorScheme.primary,
                  )
                }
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
            Text("Strict Vehicle Compatibility", style = MaterialTheme.typography.titleSmall)
            Text(
              "Automatically show only exact-fit parts for your active garage vehicle",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Switch(
            checked = uiState.filters.strictCompatibilityOnly,
            onCheckedChange = onStrictCompatibilityToggle,
            modifier = Modifier.testTag("exact_fit_switch"),
          )
        }

        Row(
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text("Include Universal Parts", style = MaterialTheme.typography.titleSmall)
            Text(
              "Include universal accessories like LED bulbs & jump starters",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Switch(
            checked = uiState.filters.includeUniversalParts,
            onCheckedChange = onIncludeUniversalToggle,
            modifier = Modifier.testTag("include_universal_switch"),
          )
        }

        Row(
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text("Free Shipping Available", style = MaterialTheme.typography.titleSmall)
            Text(
              "Must have at least one $0 shipping supplier",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Switch(
            checked = uiState.filters.freeShippingOnly,
            onCheckedChange = onFreeShippingToggle,
            modifier = Modifier.testTag("free_shipping_switch"),
          )
        }

        Text("Minimum User Rating", style = MaterialTheme.typography.titleSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          listOf(0.0 to "Any", 4.0 to "4.0+", 4.5 to "4.5+").forEach { (rating, label) ->
            FilterChip(
              selected = uiState.filters.minRating == rating,
              onClick = { onMinRatingSelect(rating) },
              leadingIcon = {
                Icon(
                  imageVector = Icons.Filled.Star,
                  contentDescription = null,
                  modifier = Modifier.size(15.dp),
                )
              },
              label = { Text(label) },
            )
          }
        }

        Text("Maximum Price", style = MaterialTheme.typography.titleSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          listOf(null to "Any", 50.0 to "Under $50", 100.0 to "Under $100", 200.0 to "Under $200")
            .forEach { (price, label) ->
              FilterChip(
                selected = uiState.filters.maxPrice == price,
                onClick = { onMaxPriceSelect(price) },
                label = { Text(label) },
              )
            }
        }

        Button(
          onClick = { showFilterSheet = false },
          modifier = Modifier.fillMaxWidth().height(50.dp).testTag("apply_filters_button"),
        ) {
          Text("Apply (${uiState.filteredParts.size} parts)")
        }
        Spacer(modifier = Modifier.height(12.dp))
      }
    }
  }

  // Quick Garage Vehicle Switcher Sheet
  if (showVehicleSheet) {
    ModalBottomSheet(
      onDismissRequest = { showVehicleSheet = false },
      sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
      Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
      ) {
        Text(
          text = "Select Active Vehicle",
          style = MaterialTheme.typography.headlineSmall,
        )
        Text(
          text = "Part searches automatically filter for strict year, make, model, and trim compatibility.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        uiState.savedVehicles.forEach { vehicle ->
          Surface(
            onClick = {
              onActivateVehicle(vehicle.id)
              showVehicleSheet = false
            },
            color =
              if (vehicle.isActive) MaterialTheme.colorScheme.primaryContainer
              else MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().testTag("sheet_vehicle_${vehicle.id}"),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(14.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.DirectionsCar,
                contentDescription = null,
                tint =
                  if (vehicle.isActive) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = vehicle.fullDisplay(),
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.SemiBold,
                )
                if (vehicle.nickname.isNotBlank()) {
                  Text(
                    text = vehicle.nickname,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
              if (vehicle.isActive) {
                Icon(
                  imageVector = Icons.Filled.Check,
                  contentDescription = "Active",
                  tint = MaterialTheme.colorScheme.primary,
                )
              }
            }
          }
        }

        Row(
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          OutlinedButton(
            onClick = {
              onClearVehicle()
              showVehicleSheet = false
            },
            modifier = Modifier.weight(1f).height(48.dp),
          ) {
            Text("All Vehicles")
          }
          Button(
            onClick = {
              showVehicleSheet = false
              onOpenGarage()
            },
            modifier = Modifier.weight(1f).height(48.dp).testTag("sheet_manage_garage_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Add,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Add Vehicle")
          }
        }
        Spacer(modifier = Modifier.height(14.dp))
      }
    }
  }

  if (showLegalDialog) {
    LegalTermsDialog(onDismiss = { showLegalDialog = false })
  }
}

private fun hasActiveTuning(uiState: AutoPartUiState): Boolean {
  val f = uiState.filters
  return !f.strictCompatibilityOnly ||
    f.includeUniversalParts ||
    f.freeShippingOnly ||
    f.minRating > 0.0 ||
    f.maxPrice != null ||
    f.priority != BestPartPriority.BALANCED
}
