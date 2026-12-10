package com.example.notifications

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.OrderEntity
import java.util.Locale

class AutoPartNotificationBridge(appContext: Context) {
  private val context = appContext.applicationContext

  fun createChannels() = AutoPartNotificationHelper.createChannels(context)

  fun hasNotificationPermission(): Boolean =
    AutoPartNotificationHelper.hasNotificationPermission(context)

  fun sendShippingNotification(order: OrderEntity): Boolean =
    AutoPartNotificationHelper.sendShippingNotification(context, order)

  fun sendGarageSpecialNotification(
    notificationId: Int,
    vehicleLabel: String,
    partName: String,
    supplierName: String,
    salePrice: Double,
    discountPercent: Int,
    eta: String,
  ): Boolean =
    AutoPartNotificationHelper.sendGarageSpecialNotification(
      context = context,
      notificationId = notificationId,
      vehicleLabel = vehicleLabel,
      partName = partName,
      supplierName = supplierName,
      salePrice = salePrice,
      discountPercent = discountPercent,
      eta = eta,
    )
}

object AutoPartNotificationHelper {

  const val CHANNEL_SHIPPING = "shipping_updates"
  const val CHANNEL_SPECIALS = "garage_specials"

  fun createChannels(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        ?: return

      val shippingChannel =
        NotificationChannel(
          CHANNEL_SHIPPING,
          "Shipping & ETA Updates",
          NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
          description = "Order confirmations, tracking dispatch, and customer ETA updates"
        }

      val specialsChannel =
        NotificationChannel(
          CHANNEL_SPECIALS,
          "Garage Vehicle Specials",
          NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
          description = "Price drops and supplier specials matched to cars in your Garage"
        }

      manager.createNotificationChannel(shippingChannel)
      manager.createNotificationChannel(specialsChannel)
    }
  }

  fun hasNotificationPermission(context: Context): Boolean {
    val runtimeGranted =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
          PackageManager.PERMISSION_GRANTED
      } else {
        true
      }
    return runtimeGranted && NotificationManagerCompat.from(context).areNotificationsEnabled()
  }

  private fun launchAppIntent(context: Context): PendingIntent {
    val intent =
      Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
      }
    return PendingIntent.getActivity(
      context,
      0,
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
  }

  @SuppressLint("MissingPermission")
  fun sendShippingNotification(
    context: Context,
    order: OrderEntity,
  ): Boolean {
    if (!hasNotificationPermission(context)) return false
    createChannels(context)

    val etaLine =
      if (order.estimatedArrival.isNotBlank()) " • ${order.estimatedArrival}" else ""
    val title = "${order.supplierName}: ${order.status}"
    val text = "${order.id} (${order.vehicleLabel})$etaLine — ${order.itemsSummary}"

    val notification =
      NotificationCompat.Builder(context, CHANNEL_SHIPPING)
        .setSmallIcon(R.mipmap.ic_launcher_round)
        .setContentTitle(title)
        .setContentText(text)
        .setStyle(NotificationCompat.BigTextStyle().bigText(text))
        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        .setAutoCancel(true)
        .setContentIntent(launchAppIntent(context))
        .build()

    NotificationManagerCompat.from(context)
      .notify(1000 + (order.id.hashCode() and 0x7FFF), notification)
    return true
  }

  @SuppressLint("MissingPermission")
  fun sendGarageSpecialNotification(
    context: Context,
    notificationId: Int,
    vehicleLabel: String,
    partName: String,
    supplierName: String,
    salePrice: Double,
    discountPercent: Int,
    eta: String,
  ): Boolean {
    if (!hasNotificationPermission(context)) return false
    createChannels(context)

    val formattedPrice = String.format(Locale.US, "$%.2f", salePrice)
    val title = "$discountPercent% Off for $vehicleLabel"
    val body = "$partName now $formattedPrice at $supplierName ($eta)"

    val notification =
      NotificationCompat.Builder(context, CHANNEL_SPECIALS)
        .setSmallIcon(R.mipmap.ic_launcher_round)
        .setContentTitle(title)
        .setContentText(body)
        .setStyle(NotificationCompat.BigTextStyle().bigText(body))
        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        .setAutoCancel(true)
        .setContentIntent(launchAppIntent(context))
        .build()

    NotificationManagerCompat.from(context).notify(notificationId, notification)
    return true
  }
}
