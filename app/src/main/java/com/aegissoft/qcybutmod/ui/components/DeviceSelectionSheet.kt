package com.aegissoft.qcybutmod.ui.components

import com.aegissoft.qcybutmod.R
import androidx.compose.ui.res.stringResource
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aegissoft.qcybutmod.core.bluetooth.DiscoveredQcyDevice
import com.aegissoft.qcybutmod.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceSelectionSheet(
    devices: List<DiscoveredQcyDevice>,
    connectedAddress: String,
    connectedClassicMac: String = "",
    connectedModelName: String = "",
    isStateConnected: Boolean = false,
    isConnecting: Boolean = false,
    connectingAddress: String = "",
    isScanning: Boolean,
    onStartScan: () -> Unit,
    onStopScan: () -> Unit,
    onSelectDevice: (DiscoveredQcyDevice) -> Unit,
    onDisconnectDevice: () -> Unit = {},
    onDismissRequest: () -> Unit
) {
    val theme = LocalAppColors.current
    val haptic = LocalHapticFeedback.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    fun isDeviceConnected(dev: DiscoveredQcyDevice): Boolean {
        if (!isStateConnected) return false
        if (connectedAddress.isNotEmpty() && (
                connectedAddress.equals(dev.bleAddress, ignoreCase = true) ||
                (dev.classicMac != null && connectedAddress.equals(dev.classicMac, ignoreCase = true))
            )
        ) return true
        if (connectedClassicMac.isNotEmpty() && (
                connectedClassicMac.equals(dev.bleAddress, ignoreCase = true) ||
                (dev.classicMac != null && connectedClassicMac.equals(dev.classicMac, ignoreCase = true))
            )
        ) return true
        return false
    }

    // Deduplicate and group by canonical MAC or normalized name
    val displayDevices = remember(devices, connectedAddress, connectedClassicMac, isStateConnected) {
        devices
            .filter { com.aegissoft.qcybutmod.core.bluetooth.BleAdvertisementParser.isQcyDeviceName(it.deviceName) }
            .groupBy { (it.classicMac ?: it.bleAddress).uppercase() }
            .values
            .map { group ->
                group.maxByOrNull {
                    (if (isDeviceConnected(it)) 4000 else 0) +
                    (if (it.isReachable) 2000 else 0) +
                    (if (it.isBonded) 1000 else 0) +
                    (if (it.battery.hasValidBattery) 500 else 0) +
                    it.rssi
                } ?: group.first()
            }
            .sortedWith(
                compareByDescending<DiscoveredQcyDevice> { isDeviceConnected(it) }
                    .thenByDescending { it.isReachable }
                    .thenByDescending { it.isBonded }
                    .thenBy { it.deviceName }
            )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "scanRotate")
    val scanRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "scanRotateVal"
    )

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = theme.surfaces.surface,
        dragHandle = {
            Surface(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .size(width = 36.dp, height = 4.dp),
                shape = CircleShape,
                color = theme.surfaces.border
            ) {}
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(theme.primary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Headphones,
                            contentDescription = null,
                            tint = theme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.device_picker_title),
                            color = theme.surfaces.text,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        val reachableCount = displayDevices.count { it.isReachable || isDeviceConnected(it) }
                        Text(
                            text = if (isScanning) stringResource(R.string.device_picker_scanning)
                            else stringResource(R.string.device_picker_device_counts, displayDevices.size, reachableCount),
                            color = theme.surfaces.secondaryText,
                            fontSize = 12.sp
                        )
                    }
                }

                IconButton(
                    onClick = onDismissRequest,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(theme.surfaces.surfaceVariant)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.close),
                        tint = theme.surfaces.secondaryText,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Device List
            if (displayDevices.isEmpty()) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = theme.surfaces.surfaceVariant,
                    border = BorderStroke(1.dp, theme.surfaces.border)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.BluetoothSearching,
                            contentDescription = null,
                            tint = theme.primary,
                            modifier = Modifier
                                .size(42.dp)
                                .then(if (isScanning) Modifier.rotate(scanRotation) else Modifier)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (isScanning) stringResource(R.string.scanning) else stringResource(R.string.device_picker_empty),
                            color = theme.surfaces.text,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.device_picker_pairing_hint),
                            color = theme.surfaces.secondaryText,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(displayDevices, key = { (it.classicMac ?: it.bleAddress) + it.deviceName }) { dev ->
                        val isConnected = isDeviceConnected(dev)
                        val isThisDeviceConnecting = isConnecting && connectingAddress.isNotEmpty() && (
                            connectingAddress.equals(dev.bleAddress, ignoreCase = true) ||
                            (dev.classicMac != null && connectingAddress.equals(dev.classicMac, ignoreCase = true))
                        )
                        val isOnline = isConnected || dev.isReachable || dev.isAudioConnected

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    if (!isConnected && !isThisDeviceConnecting) {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onSelectDevice(dev)
                                    }
                                },
                            shape = RoundedCornerShape(14.dp),
                            color = theme.surfaces.surfaceVariant,
                            border = BorderStroke(
                                width = 1.dp,
                                color = when {
                                    isConnected -> theme.primary.copy(alpha = 0.7f)
                                    isOnline -> theme.surfaces.success.copy(alpha = 0.35f)
                                    else -> theme.surfaces.border
                                }
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    isConnected -> theme.primary.copy(alpha = 0.2f)
                                                    isOnline -> theme.surfaces.success.copy(alpha = 0.12f)
                                                    else -> theme.surfaces.surface
                                                }
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (isOnline) Icons.Rounded.Headphones else Icons.Rounded.BluetoothDisabled,
                                            contentDescription = null,
                                            tint = when {
                                                isConnected -> theme.primary
                                                isOnline -> theme.surfaces.success
                                                else -> theme.surfaces.mutedText
                                            },
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = dev.deviceName,
                                            color = if (isOnline) theme.surfaces.text else theme.surfaces.secondaryText,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            maxLines = 1,
                                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        val statusText = when {
                                            isConnected -> stringResource(R.string.device_picker_connected_detail)
                                            isThisDeviceConnecting -> stringResource(R.string.device_picker_connecting_detail)
                                            isOnline -> {
                                                if (dev.rssi in -99..-15) {
                                                    stringResource(R.string.device_picker_reachable_rssi, dev.rssi)
                                                } else {
                                                    stringResource(R.string.device_picker_reachable)
                                                }
                                            }
                                            dev.isBonded -> stringResource(R.string.device_picker_out_of_range)
                                            else -> stringResource(R.string.device_picker_found)
                                        }
                                        Text(
                                            text = statusText,
                                            color = when {
                                                isConnected -> theme.surfaces.success
                                                isThisDeviceConnecting -> theme.primary
                                                isOnline -> theme.surfaces.success
                                                else -> theme.surfaces.mutedText
                                            },
                                            fontSize = 11.sp,
                                            maxLines = 1,
                                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                        )

                                        // Only display real battery when the device is actually reachable/connected
                                        if (isOnline && dev.battery.hasValidBattery) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                if (dev.battery.leftLevel in 0..100) {
                                                    Surface(
                                                        shape = RoundedCornerShape(4.dp),
                                                        color = theme.primary.copy(alpha = 0.15f)
                                                    ) {
                                                        Text(
                                                            text = stringResource(R.string.battery_left_short, dev.battery.leftLevel),
                                                            color = theme.primary,
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                        )
                                                    }
                                                }
                                                if (dev.battery.rightLevel in 0..100) {
                                                    Surface(
                                                        shape = RoundedCornerShape(4.dp),
                                                        color = theme.primary.copy(alpha = 0.15f)
                                                    ) {
                                                        Text(
                                                            text = stringResource(R.string.battery_right_short, dev.battery.rightLevel),
                                                            color = theme.primary,
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                        )
                                                    }
                                                }
                                                if (dev.battery.caseLevel in 0..100) {
                                                    Surface(
                                                        shape = RoundedCornerShape(4.dp),
                                                        color = theme.surfaces.surface
                                                    ) {
                                                        Text(
                                                            text = stringResource(R.string.battery_case_short, dev.battery.caseLevel),
                                                            color = theme.surfaces.secondaryText,
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.SemiBold,
                                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.width(10.dp))

                                when {
                                    isConnected -> {
                                        OutlinedButton(
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                onDisconnectDevice()
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, theme.primary.copy(alpha = 0.6f)),
                                            colors = ButtonDefaults.outlinedButtonColors(
                                                containerColor = theme.primary.copy(alpha = 0.12f)
                                            ),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(6.dp)
                                                    .clip(CircleShape)
                                                    .background(theme.surfaces.success)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = stringResource(R.string.connected),
                                                color = theme.primary,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    isThisDeviceConnecting -> {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = theme.primary.copy(alpha = 0.12f),
                                            border = BorderStroke(1.dp, theme.primary.copy(alpha = 0.4f))
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(12.dp),
                                                    strokeWidth = 2.dp,
                                                    color = theme.primary
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = stringResource(R.string.connecting),
                                                    color = theme.primary,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                    isOnline -> {
                                        Button(
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                onSelectDevice(dev)
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = theme.primary),
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = stringResource(R.string.connect),
                                                color = contrastingText(theme.surfaces.success),
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    else -> {
                                        OutlinedButton(
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                onSelectDevice(dev)
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, theme.surfaces.border),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = stringResource(R.string.device_picker_off_scan),
                                                color = theme.surfaces.mutedText,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Bottom Scan Trigger Button (STRICTLY scans only, never auto-connects)
            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    if (isScanning) onStopScan() else onStartScan()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isScanning) theme.surfaces.surfaceVariant else theme.primary
                ),
                border = if (isScanning) BorderStroke(1.dp, theme.primary.copy(alpha = 0.5f)) else null
            ) {
                Icon(
                    imageVector = if (isScanning) Icons.Rounded.BluetoothSearching else Icons.Rounded.Refresh,
                    contentDescription = null,
                    tint = if (isScanning) theme.primary else theme.onPrimary,
                    modifier = Modifier
                        .size(18.dp)
                        .then(if (isScanning) Modifier.rotate(scanRotation) else Modifier)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isScanning) stringResource(R.string.device_picker_stop_scan) else stringResource(R.string.device_picker_scan),
                    color = if (isScanning) theme.primary else theme.onPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }
}
