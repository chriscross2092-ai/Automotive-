package com.example.domain

import com.example.data.local.OrderEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

object CommissionCalculator {

  const val DEFAULT_FAIR_RATE_PERCENT = 5.0
  const val MIN_FAIR_RATE_PERCENT = 2.0
  const val MAX_FAIR_RATE_PERCENT = 10.0
  const val DEFAULT_PARTNER_TAG = "autopartbuddy"

  fun clampFairRate(ratePercent: Double): Double {
    val clamped = ratePercent.coerceIn(MIN_FAIR_RATE_PERCENT, MAX_FAIR_RATE_PERCENT)
    return (clamped * 10.0).roundToInt() / 10.0
  }

  fun calculateCommission(saleSubtotal: Double, ratePercent: Double): Double {
    if (saleSubtotal <= 0.0) return 0.0
    val safeRate = clampFairRate(ratePercent)
    val raw = saleSubtotal * (safeRate / 100.0)
    return (raw * 100.0).roundToInt() / 100.0
  }

  fun sanitizeTag(rawTag: String, fallback: String = DEFAULT_PARTNER_TAG): String {
    val cleaned = rawTag.trim().replace(Regex("[^A-Za-z0-9_-]"), "")
    return cleaned.ifBlank { fallback }
  }

  fun appendPartnerTag(
    supplierUrl: String,
    ratePercent: Double,
    partnerTag: String = DEFAULT_PARTNER_TAG,
    amazonTag: String = "",
  ): String {
    if (supplierUrl.isBlank()) return supplierUrl
    val safeRate = clampFairRate(ratePercent)
    val safePartnerTag = sanitizeTag(partnerTag)
    val separator = if (supplierUrl.contains("?")) "&" else "?"
    val base = "${supplierUrl}${separator}ref=${safePartnerTag}&partner_rate=${safeRate}"
    val cleanAmazonTag = amazonTag.trim().replace(Regex("[^A-Za-z0-9_-]"), "")
    return if (supplierUrl.contains("amazon.com", ignoreCase = true) && cleanAmazonTag.isNotBlank()) {
      "$base&tag=$cleanAmazonTag"
    } else {
      base
    }
  }

  fun buildCommissionCsvStatement(
    orders: List<OrderEntity>,
    partnerTag: String,
    affiliateNetworkId: String,
    payoutEmail: String,
  ): String {
    val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
    val totalEarned = orders.sumOf { it.commissionEarned }
    val totalVolume = orders.sumOf { it.totalAmount }
    val sb = StringBuilder()
    sb.appendLine("# Auto Part Buddy Partner Commission Statement")
    sb.appendLine("# Partner Tag: ${sanitizeTag(partnerTag)}")
    if (affiliateNetworkId.isNotBlank()) {
      sb.appendLine("# Affiliate Network ID: ${affiliateNetworkId.trim()}")
    }
    if (payoutEmail.isNotBlank()) {
      sb.appendLine("# Statement Contact: ${payoutEmail.trim()}")
    }
    sb.appendLine(
      String.format(
        Locale.US,
        "# Orders: %d, Gross Sales: $%.2f, Total Commission Earned: $%.2f",
        orders.size,
        totalVolume,
        totalEarned,
      )
    )
    sb.appendLine("OrderID,Date,Supplier,Vehicle,Items,GrossTotal,CommissionRatePercent,CommissionEarned,Status")
    orders.forEach { order ->
      val safeItems = order.itemsSummary.replace("\"", "\"\"")
      val safeVehicle = order.vehicleLabel.replace("\"", "\"\"")
      val safeSupplier = order.supplierName.replace("\"", "\"\"")
      val formattedDate = dateFormat.format(Date(order.orderedAtMillis))
      sb.appendLine(
        String.format(
          Locale.US,
          "%s,%s,\"%s\",\"%s\",\"%s\",%.2f,%.1f,%.2f,%s",
          order.id,
          formattedDate,
          safeSupplier,
          safeVehicle,
          safeItems,
          order.totalAmount,
          order.commissionRatePercent,
          order.commissionEarned,
          order.status,
        )
      )
    }
    return sb.toString()
  }
}
