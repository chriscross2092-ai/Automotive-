package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.OrderEntity
import com.example.domain.CommissionCalculator
import com.example.domain.LegalDisclaimers
import com.example.domain.SupplierCartGroup
import com.example.ui.AutoPartUiState
import com.example.ui.components.CompatibilityBadge
import com.example.ui.components.LegalDisclaimerCard
import com.example.ui.components.LegalTermsDialog
import com.example.ui.components.formatCurrency
import com.example.ui.components.openSupplierUrl
import com.example.ui.components.partImageRes
import com.example.ui.theme.FitEmerald
import com.example.ui.theme.FitEmeraldContainer
import com.example.ui.theme.OnFitEmeraldContainer

@Composable
fun CartAndOrdersScreen(
  uiState: AutoPartUiState,
  onUpdateQuantity: (Int, Int) -> Unit,
  onRemoveItem: (Int) -> Unit,
  onCheckoutSupplierGroup: (SupplierCartGroup) -> Unit,
  onSetFairCommissionRate: (Double) -> Unit,
  onSavePartnerPayoutProfile: (String, String, String, String) -> Unit,
  onRefreshNotificationPermission: (Boolean) -> Unit,
  onToggleShippingAlerts: (Boolean) -> Unit,
  onSendShippingAlertNow: () -> Unit,
  onPartClick: (String) -> Unit,
  onBrowseParts: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedTab by remember { mutableIntStateOf(0) }
  var showLegalDialog by remember { mutableStateOf(false) }
  val context = LocalContext.current
  val notifPermissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      onRefreshNotificationPermission(granted)
    }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier = Modifier.fillMaxSize().widthIn(max = 780.dp),
    ) {
      Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
      ) {
        Text(
          text = "Cart, Orders & Earnings",
          style = MaterialTheme.typography.headlineMedium,
        )

        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
          SegmentedButton(
            selected = selectedTab == 0,
            onClick = { selectedTab = 0 },
            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3),
            modifier = Modifier.testTag("cart_tab_button"),
          ) {
            Text("Cart (${uiState.cartItemCount})")
          }
          SegmentedButton(
            selected = selectedTab == 1,
            onClick = { selectedTab = 1 },
            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3),
            modifier = Modifier.testTag("orders_tab_button"),
          ) {
            Text("Orders (${uiState.orders.size})")
          }
          SegmentedButton(
            selected = selectedTab == 2,
            onClick = { selectedTab = 2 },
            shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3),
            modifier = Modifier.testTag("earnings_tab_button"),
          ) {
            Text("Earnings")
          }
        }

        if (!uiState.cloudError.isNullOrBlank()) {
          Surface(
            color = MaterialTheme.colorScheme.errorContainer,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().testTag("cart_cloud_error_banner"),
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

      when (selectedTab) {
        0 -> {
          if (uiState.cartGroups.isEmpty()) {
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier.fillMaxSize().padding(24.dp),
            ) {
              Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              ) {
                Column(
                  horizontalAlignment = Alignment.CenterHorizontally,
                  modifier = Modifier.padding(28.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.ShoppingCart,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp),
                  )
                  Spacer(modifier = Modifier.height(10.dp))
                  Text(
                    text = "Your supplier cart is empty",
                    style = MaterialTheme.typography.titleMedium,
                  )
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(
                    text = "Compare offers across RockAuto, AutoZone, Amazon, Summit Racing, and more, then add your preferred supplier.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  Spacer(modifier = Modifier.height(14.dp))
                  Button(
                    onClick = onBrowseParts,
                    modifier = Modifier.testTag("browse_parts_button"),
                  ) {
                    Text("Find Auto Parts")
                  }
                }
              }
            }
          } else {
            LazyColumn(
              contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
              verticalArrangement = Arrangement.spacedBy(14.dp),
              modifier = Modifier.fillMaxSize().testTag("cart_groups_list"),
            ) {
              items(
                items = uiState.cartGroups,
                key = { it.supplierName },
              ) { group ->
                val taggedUrl =
                  CommissionCalculator.appendPartnerTag(
                    group.supplierUrl,
                    uiState.fairCommissionRatePercent,
                    uiState.partnerProfile.partnerTag,
                    uiState.partnerProfile.amazonAssociatesTag,
                  )
                SupplierCartGroupCard(
                  group = group,
                  commissionRatePercent = uiState.fairCommissionRatePercent,
                  onPartClick = onPartClick,
                  onUpdateQuantity = onUpdateQuantity,
                  onRemoveItem = onRemoveItem,
                  onCheckout = { onCheckoutSupplierGroup(group) },
                  onOpenSupplierSite = { openSupplierUrl(context, taggedUrl) },
                )
              }

              item(key = "cart_legal_footer") {
                LegalDisclaimerCard(
                  title = "Third-Party Fulfillment & Checkout Notice",
                  body = LegalDisclaimers.THIRD_PARTY_SUPPLIER_AND_ETA,
                  onViewAllLegal = { showLegalDialog = true },
                  modifier = Modifier.testTag("cart_legal_disclaimer"),
                )
              }
            }
          }
        }

        1 -> {
          LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize().testTag("orders_list"),
          ) {
            item(key = "shipping_alerts_banner") {
              val settings = uiState.notificationSettings
              Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().testTag("orders_shipping_alerts_card"),
              ) {
                Column(
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                  modifier = Modifier.padding(14.dp),
                ) {
                  Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                      Icon(
                        imageVector = Icons.Filled.NotificationsActive,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                      )
                      Spacer(modifier = Modifier.width(8.dp))
                      Column {
                        Text(
                          text = "Shipping & ETA Notifications",
                          style = MaterialTheme.typography.titleSmall,
                          fontWeight = FontWeight.Bold,
                        )
                        Text(
                          text = "Get notified on order dispatch, ETA & pickup readiness",
                          style = MaterialTheme.typography.bodySmall,
                          color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                      }
                    }
                    Switch(
                      checked = settings.shippingAlertsEnabled && settings.osPermissionGranted,
                      onCheckedChange = { enabled ->
                        if (enabled && !settings.osPermissionGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                          notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                          onToggleShippingAlerts(enabled)
                        }
                      },
                      modifier = Modifier.testTag("orders_shipping_switch"),
                    )
                  }

                  Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!settings.osPermissionGranted) {
                      Button(
                        onClick = {
                          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                          } else {
                            onRefreshNotificationPermission(true)
                          }
                        },
                        modifier = Modifier.height(44.dp),
                      ) {
                        Text("Allow Notifications")
                      }
                    } else if (uiState.orders.isNotEmpty()) {
                      OutlinedButton(
                        onClick = onSendShippingAlertNow,
                        modifier = Modifier.height(44.dp).testTag("orders_send_shipping_alert_button"),
                      ) {
                        Text("Send Shipping Update")
                      }
                    }
                  }
                }
              }
            }

            if (uiState.orders.isEmpty()) {
              item(key = "empty_orders") {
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
                      imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.size(48.dp),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                      text = "No orders placed yet",
                      style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                      text = "Your confirmed supplier orders and partner earnings receipts will appear here.",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              }
            } else {
              items(
                items = uiState.orders,
                key = { it.id },
              ) { order ->
                OrderCard(
                  order = order,
                  onOpenSupplierSite = { openSupplierUrl(context, order.supplierUrl) },
                )
              }

              item(key = "orders_legal_footer") {
                LegalDisclaimerCard(
                  title = "Order Fulfillment, ETA & Liability Notice",
                  body = "${LegalDisclaimers.THIRD_PARTY_SUPPLIER_AND_ETA}\n\n${LegalDisclaimers.APP_LIMITATION_OF_LIABILITY}",
                  onViewAllLegal = { showLegalDialog = true },
                  modifier = Modifier.testTag("orders_legal_disclaimer"),
                )
              }
            }
          }
        }

        else -> {
          PartnerEarningsTab(
            uiState = uiState,
            onSetFairCommissionRate = onSetFairCommissionRate,
            onSavePartnerPayoutProfile = onSavePartnerPayoutProfile,
            onViewAllLegal = { showLegalDialog = true },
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
private fun PartnerEarningsTab(
  uiState: AutoPartUiState,
  onSetFairCommissionRate: (Double) -> Unit,
  onSavePartnerPayoutProfile: (String, String, String, String) -> Unit,
  onViewAllLegal: () -> Unit,
) {
  val context = LocalContext.current
  var partnerTag by remember(uiState.partnerProfile.partnerTag) {
    mutableStateOf(uiState.partnerProfile.partnerTag)
  }
  var amazonTag by remember(uiState.partnerProfile.amazonAssociatesTag) {
    mutableStateOf(uiState.partnerProfile.amazonAssociatesTag)
  }
  var networkId by remember(uiState.partnerProfile.affiliateNetworkId) {
    mutableStateOf(uiState.partnerProfile.affiliateNetworkId)
  }
  var contactEmail by remember(uiState.partnerProfile.payoutContactEmail) {
    mutableStateOf(uiState.partnerProfile.payoutContactEmail)
  }

  LazyColumn(
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
    modifier = Modifier.fillMaxSize().testTag("earnings_list"),
  ) {
    item(key = "earnings_summary") {
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth().testTag("earnings_summary_card"),
      ) {
        Column(
          verticalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.padding(18.dp),
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Filled.AttachMoney,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "PARTNER EARNINGS",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
          }
          Text(
            text = formatCurrency(uiState.totalCommissionEarned),
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
          )
          Text(
            text =
              "${uiState.orders.size} sale(s) • ${formatCurrency(uiState.totalSalesVolume)} gross volume • Current fair rate ${uiState.fairCommissionRatePercent}%",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
          )
        }
      }
    }

    item(key = "commission_rate_config") {
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth(),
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
              text = "Fair Sale Percentage",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
            Surface(
              color = FitEmeraldContainer,
              shape = RoundedCornerShape(8.dp),
            ) {
              Text(
                text = "${uiState.fairCommissionRatePercent}% per sale",
                style = MaterialTheme.typography.labelMedium,
                color = OnFitEmeraldContainer,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              )
            }
          }

          Text(
            text =
              "Earn a fair, transparent partner share (2%–10%) on every sale subtotal without inflating buyer shipping or hidden markups. Outbound supplier links also carry your partner referral tag.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val presets = listOf(3.0 to "3% Light", 5.0 to "5% Fair", 6.5 to "6.5% Plus", 8.0 to "8% Pro")
            items(presets) { (rate, label) ->
              FilterChip(
                selected = uiState.fairCommissionRatePercent == rate,
                onClick = { onSetFairCommissionRate(rate) },
                label = { Text(label) },
                modifier = Modifier.testTag("commission_preset_${rate.toString().replace(".", "_")}"),
              )
            }
          }

          Slider(
            value = uiState.fairCommissionRatePercent.toFloat(),
            onValueChange = { onSetFairCommissionRate(it.toDouble()) },
            valueRange =
              CommissionCalculator.MIN_FAIR_RATE_PERCENT.toFloat()..
                CommissionCalculator.MAX_FAIR_RATE_PERCENT.toFloat(),
            steps = 15,
            modifier = Modifier.fillMaxWidth().testTag("commission_rate_slider"),
          )
        }
      }
    }

    item(key = "payout_collection_setup") {
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth().testTag("payout_collection_card"),
      ) {
        Column(
          verticalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.padding(16.dp),
        ) {
          Text(
            text = "Collect Your Earnings (Affiliate Payout Setup)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text =
              "Configure your affiliate IDs to automatically tag every outbound supplier link, export commission statements for settlement, and manage payouts through official supplier partner networks.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          OutlinedTextField(
            value = partnerTag,
            onValueChange = { partnerTag = it },
            label = { Text("Partner Referral Tag (ref=...)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("partner_tag_input"),
          )
          OutlinedTextField(
            value = amazonTag,
            onValueChange = { amazonTag = it },
            label = { Text("Amazon Associates Store ID (e.g. yourtag-20)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("amazon_tag_input"),
          )
          OutlinedTextField(
            value = networkId,
            onValueChange = { networkId = it },
            label = { Text("Impact / CJ / AvantLink Publisher ID") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("affiliate_network_id_input"),
          )
          OutlinedTextField(
            value = contactEmail,
            onValueChange = { contactEmail = it },
            label = { Text("Payout Statement Email (for invoice headers)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("payout_email_input"),
          )

          Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Button(
              onClick = {
                onSavePartnerPayoutProfile(partnerTag, amazonTag, networkId, contactEmail)
              },
              modifier = Modifier.weight(1f).height(48.dp).testTag("save_payout_profile_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.Save,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text("Save IDs")
            }

            OutlinedButton(
              onClick = {
                val csv =
                  CommissionCalculator.buildCommissionCsvStatement(
                    orders = uiState.orders,
                    partnerTag = partnerTag,
                    affiliateNetworkId = networkId,
                    payoutEmail = contactEmail,
                  )
                val shareIntent =
                  Intent(Intent.ACTION_SEND).apply {
                    type = "text/csv"
                    putExtra(Intent.EXTRA_SUBJECT, "Auto Part Buddy Commission Statement")
                    putExtra(Intent.EXTRA_TEXT, csv)
                  }
                context.startActivity(
                  Intent.createChooser(shareIntent, "Export Commission Statement")
                )
              },
              modifier = Modifier.weight(1f).height(48.dp).testTag("export_commission_csv_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.Download,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text("Export CSV")
            }
          }

          Text(
            text = "Supplier Affiliate Payout Portals:",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
          )
          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val portals =
              listOf(
                "Amazon Associates" to "https://affiliate-program.amazon.com/",
                "Impact (Tire Rack / Auto)" to "https://impact.com/",
                "CJ Affiliate (AutoZone / AAP)" to "https://www.cj.com/",
                "AvantLink (Summit / Off-Road)" to "https://www.avantlink.com/",
              )
            items(portals) { (name, url) ->
              AssistChip(
                onClick = { openSupplierUrl(context, url) },
                label = { Text(name) },
                trailingIcon = {
                  Icon(
                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                  )
                },
              )
            }
          }

          Text(
            text =
              "Note: Banking credentials and direct ACH/wire transfers are not collected inside this app so it stays compliant with Google Play Creator Program rules. Settle and withdraw affiliate earnings directly inside your linked supplier network dashboard.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    item(key = "ledger_header") {
      Text(
        text = "Commission Ledger",
        style = MaterialTheme.typography.titleLarge,
      )
    }

    if (uiState.orders.isEmpty()) {
      item(key = "empty_ledger") {
        Surface(
          color = MaterialTheme.colorScheme.surface,
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "Complete an Express Order or Supplier Cart checkout to record your partner commission on each sale.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(16.dp),
          )
        }
      }
    } else {
      items(
        items = uiState.orders,
        key = { "ledger_${it.id}" },
      ) { order ->
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(14.dp).fillMaxWidth(),
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "${order.id} • ${order.supplierName}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = order.itemsSummary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = "Sale ${formatCurrency(order.totalAmount)} at ${order.commissionRatePercent}%",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Surface(
              color = FitEmeraldContainer,
              shape = RoundedCornerShape(8.dp),
            ) {
              Text(
                text = "+${formatCurrency(order.commissionEarned)}",
                style = MaterialTheme.typography.titleSmall,
                color = OnFitEmeraldContainer,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              )
            }
          }
        }
      }
    }

    item(key = "earnings_ftc_disclaimer") {
      LegalDisclaimerCard(
        title = "Affiliate Disclosure & Legal Notice",
        body = "${LegalDisclaimers.PARTNER_COMMISSION_DISCLOSURE}\n\n${LegalDisclaimers.APP_LIMITATION_OF_LIABILITY}",
        onViewAllLegal = onViewAllLegal,
        modifier = Modifier.testTag("earnings_legal_disclaimer"),
      )
    }
  }
}

@Composable
private fun SupplierCartGroupCard(
  group: SupplierCartGroup,
  commissionRatePercent: Double,
  onPartClick: (String) -> Unit,
  onUpdateQuantity: (Int, Int) -> Unit,
  onRemoveItem: (Int) -> Unit,
  onCheckout: () -> Unit,
  onOpenSupplierSite: () -> Unit,
) {
  val estimatedCommission =
    CommissionCalculator.calculateCommission(group.subtotal, commissionRatePercent)

  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    shape = RoundedCornerShape(18.dp),
    modifier = Modifier.fillMaxWidth().testTag("cart_supplier_${group.supplierName}"),
  ) {
    Column(
      verticalArrangement = Arrangement.spacedBy(12.dp),
      modifier = Modifier.padding(14.dp),
    ) {
      Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Filled.LocalShipping,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = group.supplierName,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
        }
        Text(
          text = "${group.items.sumOf { it.quantity }} item(s)",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      HorizontalDivider()

      group.items.forEach { item ->
        Surface(
          onClick = { onPartClick(item.part.id) },
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(10.dp),
          ) {
            Image(
              painter = painterResource(id = partImageRes(item.part.imageKey)),
              contentDescription = item.part.name,
              contentScale = ContentScale.Crop,
              modifier = Modifier.size(64.dp).clip(RoundedCornerShape(10.dp)),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "${item.part.brand} • ${item.part.partNumber}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
              )
              Text(
                text = item.part.name,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
              Spacer(modifier = Modifier.height(4.dp))
              CompatibilityBadge(status = item.compatibilityStatus)
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = "${formatCurrency(item.offer.price)} each • ${item.offer.deliveryEstimate}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }

        Row(
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
              onClick = { onUpdateQuantity(item.cartItemId, item.quantity - 1) },
              modifier = Modifier.size(48.dp).testTag("cart_dec_${item.cartItemId}"),
            ) {
              Icon(Icons.Filled.Remove, contentDescription = "Decrease quantity")
            }
            Text(
              text = "${item.quantity}",
              style = MaterialTheme.typography.titleMedium,
              modifier = Modifier.padding(horizontal = 6.dp),
            )
            IconButton(
              onClick = { onUpdateQuantity(item.cartItemId, item.quantity + 1) },
              modifier = Modifier.size(48.dp).testTag("cart_inc_${item.cartItemId}"),
            ) {
              Icon(Icons.Filled.Add, contentDescription = "Increase quantity")
            }
          }

          IconButton(
            onClick = { onRemoveItem(item.cartItemId) },
            modifier = Modifier.size(48.dp).testTag("cart_remove_${item.cartItemId}"),
          ) {
            Icon(
              imageVector = Icons.Filled.DeleteOutline,
              contentDescription = "Remove from cart",
              tint = MaterialTheme.colorScheme.error,
            )
          }
        }
      }

      HorizontalDivider()

      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text("Subtotal", style = MaterialTheme.typography.bodyMedium)
          Text(formatCurrency(group.subtotal), style = MaterialTheme.typography.labelLarge)
        }
        Row(
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text("Shipping", style = MaterialTheme.typography.bodyMedium)
          Text(
            text = if (group.shippingTotal == 0.0) "FREE" else formatCurrency(group.shippingTotal),
            style = MaterialTheme.typography.labelLarge,
            color = if (group.shippingTotal == 0.0) FitEmerald else MaterialTheme.colorScheme.onSurface,
          )
        }
        Row(
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "Partner Share ($commissionRatePercent%)",
            style = MaterialTheme.typography.bodySmall,
            color = FitEmerald,
          )
          Text(
            text = "+${formatCurrency(estimatedCommission)}",
            style = MaterialTheme.typography.labelMedium,
            color = FitEmerald,
          )
        }
        Row(
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text("Supplier Total", style = MaterialTheme.typography.titleMedium)
          Text(
            text = formatCurrency(group.grandTotal),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
          )
        }
      }

      Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        OutlinedButton(
          onClick = onOpenSupplierSite,
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.weight(1f).height(48.dp),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Site")
        }
        Button(
          onClick = onCheckout,
          colors =
            ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
          shape = RoundedCornerShape(10.dp),
          modifier =
            Modifier.weight(1.6f)
              .height(48.dp)
              .testTag("checkout_${group.supplierName.lowercase().replace(" ", "_")}"),
        ) {
          Text("Order (${formatCurrency(group.grandTotal)})")
        }
      }
    }
  }
}

@Composable
private fun OrderCard(
  order: OrderEntity,
  onOpenSupplierSite: () -> Unit,
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    shape = RoundedCornerShape(16.dp),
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
        Text(
          text = "${order.id} • ${order.supplierName}",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
        )
        Surface(
          color = FitEmeraldContainer,
          shape = RoundedCornerShape(6.dp),
        ) {
          Text(
            text = order.status,
            style = MaterialTheme.typography.labelSmall,
            color = OnFitEmeraldContainer,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }
      }

      Text(
        text = order.itemsSummary,
        style = MaterialTheme.typography.bodyMedium,
      )
      Text(
        text = "Vehicle: ${order.vehicleLabel}",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      if (order.estimatedArrival.isNotBlank()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Filled.Schedule,
            contentDescription = "Customer ETA",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(14.dp),
          )
          Spacer(modifier = Modifier.width(5.dp))
          Text(
            text = order.estimatedArrival,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold,
          )
        }
      }
      Text(
        text =
          "Partner Commission Earned: +${formatCurrency(order.commissionEarned)} (${order.commissionRatePercent}%)",
        style = MaterialTheme.typography.labelMedium,
        color = FitEmerald,
      )

      Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
      ) {
        Text(
          text = "Paid ${formatCurrency(order.totalAmount)}",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.primary,
        )
        OutlinedButton(
          onClick = onOpenSupplierSite,
          modifier = Modifier.height(44.dp),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Supplier Portal")
        }
      }
    }
  }
}
