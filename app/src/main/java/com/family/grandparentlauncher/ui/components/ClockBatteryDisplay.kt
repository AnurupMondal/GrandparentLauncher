package com.family.grandparentlauncher.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.compose.ui.graphics.SolidColor
import com.family.grandparentlauncher.ui.theme.*

enum class BatteryStatus {
    CHARGING,
    FULL,
    DISCHARGING,
    UNKNOWN
}

@Composable
fun ClockBatteryDisplay(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // State for time
    var currentTime by remember { mutableStateOf(getCurrentTime()) }
    var currentTimeAmPm by remember { mutableStateOf(getCurrentTimeAmPm()) }
    var currentDate by remember { mutableStateOf(getCurrentDate()) }

    // State for battery
    var batteryLevel by remember { mutableStateOf(getBatteryLevel(context)) }
    var batteryStatus by remember { mutableStateOf(getBatteryStatus(context)) }

    // Update time every second
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            currentTime = getCurrentTime()
            currentTimeAmPm = getCurrentTimeAmPm()
            currentDate = getCurrentDate()
        }
    }

    // Update battery info periodically
    LaunchedEffect(Unit) {
        while (true) {
            delay(30000) // Update every 30 seconds
            batteryLevel = getBatteryLevel(context)
            batteryStatus = getBatteryStatus(context)
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            // Clock Section (Left)
            Column(
                horizontalAlignment = Alignment.Start,
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = currentTime,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 56.sp,
                            letterSpacing = (-1).sp
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Start
                    )
                    Text(
                        text = currentTimeAmPm,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 16.sp
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = currentDate,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 16.sp
                    ),
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                    textAlign = TextAlign.Start
                )
            }

            // Battery Section (Right)
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.Top,
                modifier = Modifier.weight(1f)
            ) {
                // Battery percentage at top
                Text(
                    text = "$batteryLevel%",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.End
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Battery icon in middle
                BatteryIndicator(
                    level = batteryLevel,
                    batteryStatus = batteryStatus,
                    size = 40.dp
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Status text at bottom
                val statusText = when (batteryStatus) {
                    BatteryStatus.CHARGING -> "Charging"
                    BatteryStatus.FULL -> "Fully Charged"
                    BatteryStatus.DISCHARGING -> ""
                    BatteryStatus.UNKNOWN -> ""
                }
                if (statusText.isNotEmpty()) {
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 14.sp
                        ),
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                        textAlign = TextAlign.End
                    )
                }
            }
        }
    }
}

@Composable
private fun BatteryIndicator(
    level: Int,
    batteryStatus: BatteryStatus,
    size: androidx.compose.ui.unit.Dp
) {
    // Get theme colors for drawing
    val outlineColor = MaterialTheme.colorScheme.onBackground

    // Simplified battery colors - green for good, orange for medium, red for low
    val batteryColor = when {
        level < 20 -> Color(0xFFFF4444) // Red
        level < 50 -> Color(0xFFFFB74D) // Orange
        else -> Color(0xFF4CAF50) // Green
    }

    Canvas(
        modifier = Modifier.size(size),
        onDraw = {
            val width = size.toPx()
            val height = width * 0.55f
            val cornerRadius = width * 0.1f
            val batteryTipWidth = width * 0.06f
            val batteryTipHeight = height * 0.3f
            val strokeWidth = width * 0.05f

            // Simple battery outline
            drawRoundRect(
                color = outlineColor,
                size = Size(width - batteryTipWidth, height),
                cornerRadius = CornerRadius(cornerRadius),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // Battery tip
            drawRoundRect(
                color = outlineColor,
                size = Size(batteryTipWidth, batteryTipHeight),
                cornerRadius = CornerRadius(batteryTipWidth * 0.2f),
                topLeft = Offset(width - batteryTipWidth, height * 0.35f)
            )

            // Battery fill
            val fillWidth = (width - batteryTipWidth - strokeWidth * 2) * (level / 100f)
            val fillHeight = height - strokeWidth * 2

            if (fillWidth > 2f) {
                drawRoundRect(
                    color = batteryColor,
                    size = Size(fillWidth, fillHeight),
                    cornerRadius = CornerRadius(cornerRadius * 0.7f),
                    topLeft = Offset(strokeWidth, strokeWidth)
                )
            }

            // Simple status indicators
            when (batteryStatus) {
                BatteryStatus.CHARGING -> {
                    // Simple lightning bolt in white
                    val boltCenterX = width * 0.75f
                    val boltCenterY = height * 0.5f
                    val boltSize = width * 0.05f

                    val boltPath = androidx.compose.ui.graphics.Path().apply {
                        moveTo(boltCenterX, boltCenterY - boltSize * 0.8f)
                        lineTo(boltCenterX - boltSize * 0.3f, boltCenterY)
                        lineTo(boltCenterX + boltSize * 0.2f, boltCenterY)
                        lineTo(boltCenterX - boltSize * 0.15f, boltCenterY + boltSize * 0.6f)
                        lineTo(boltCenterX, boltCenterY + boltSize * 0.8f)
                        lineTo(boltCenterX + boltSize * 0.3f, boltCenterY + boltSize * 0.3f)
                        lineTo(boltCenterX - boltSize * 0.2f, boltCenterY + boltSize * 0.3f)
                        close()
                    }

                    drawPath(
                        path = boltPath,
                        color = outlineColor,
                        style = androidx.compose.ui.graphics.drawscope.Fill
                    )
                }
                else -> {
                    // No indicator for discharging/full
                }
            }
        }
    )
}

private fun getCurrentTime(): String {
    val sdf = SimpleDateFormat("hh:mm", Locale.getDefault())
    return sdf.format(Date())
}

private fun getCurrentTimeAmPm(): String {
    val sdf = SimpleDateFormat("a", Locale.getDefault())
    return sdf.format(Date())
}

private fun getCurrentDate(): String {
    val sdf = SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault())
    return sdf.format(Date())
}

private fun getBatteryLevel(context: android.content.Context): Int {
    val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1

    return if (level != -1 && scale != -1) {
        (level * 100) / scale
    } else {
        0
    }
}

private fun getBatteryStatus(context: android.content.Context): BatteryStatus {
    val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1

    return when (status) {
        BatteryManager.BATTERY_STATUS_CHARGING -> BatteryStatus.CHARGING
        BatteryManager.BATTERY_STATUS_FULL -> BatteryStatus.FULL
        BatteryManager.BATTERY_STATUS_DISCHARGING,
        BatteryManager.BATTERY_STATUS_NOT_CHARGING -> BatteryStatus.DISCHARGING
        else -> BatteryStatus.UNKNOWN
    }
}
