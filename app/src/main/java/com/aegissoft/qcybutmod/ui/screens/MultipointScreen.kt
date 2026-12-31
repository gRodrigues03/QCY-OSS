package com.aegissoft.qcybutmod.ui.screens

import com.aegissoft.qcybutmod.R
import androidx.compose.ui.res.stringResource
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aegissoft.qcybutmod.core.bluetooth.BleConnectionManager
import com.aegissoft.qcybutmod.core.bluetooth.MultipointQueryStatus
import com.aegissoft.qcybutmod.core.models.ProductDatabase
import com.aegissoft.qcybutmod.ui.components.AegisCard
import com.aegissoft.qcybutmod.ui.components.ScreenList
import com.aegissoft.qcybutmod.ui.theme.*

@Composable
fun MultipointScreen(
    bleManager: BleConnectionManager,
    onBack: () -> Unit
) {
    val state by bleManager.deviceState.collectAsState()
    val theme = LocalAppColors.current
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    val queryStatus by bleManager.multipointQueryStatus.collectAsState()
    val localBonded = remember(state.isConnected) { bleManager.localBondedDevices() }
    val hasMultipoint = remember(state.vendorId, state.modelUiVersion) {
        ProductDatabase.getCapabilities(state.vendorId).hasMultipoint
    }

    LaunchedEffect(state.isConnected) {
        if (state.isConnected) {
            bleManager.refreshMultipointDevices()
        }
    }

    ScreenList {
        // Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(theme.surfaces.surfaceVariant)
                        .size(42.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.back),
                        tint = theme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = stringResource(R.string.multipoint_title),
                        color = theme.surfaces.text,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(R.string.multipoint_subtitle),
                        color = theme.surfaces.secondaryText,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Master Switch Card bound directly to live hardware state.isMultipointOn
        item {
            AegisCard(
                modifier = Modifier.fillMaxWidth(),
                hasGlow = state.isMultipointOn && state.isConnected
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.feature_multipoint),
                            color = theme.surfaces.text,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.multipoint_description),
                            color = theme.surfaces.secondaryText,
                            fontSize = 12.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Switch(
                        checked = state.isMultipointOn,
                        enabled = state.isConnected && hasMultipoint,
                        onCheckedChange = { enabled ->
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            bleManager.setMultipoint(enabled)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = theme.onPrimary,
                            checkedTrackColor = theme.primary
                        )
                    )
                }
            }
        }

        // Yetenek kapısı: model multipoint desteklemiyorsa açıklayıcı kart
        if (!hasMultipoint) {
            item {
                AegisCard(
                    modifier = Modifier.fillMaxWidth(),
                    backgroundColor = theme.surfaces.surfaceVariant
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = theme.surfaces.warning,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.multipoint_unsupported_title),
                            color = theme.surfaces.warning,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.multipoint_unsupported_body),
                        color = theme.surfaces.secondaryText,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // Active Hardware Devices from Opcode 77 (0x4D) & 79 (0x4F)
        item {
            AegisCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.multipoint_paired_devices),
                            color = theme.surfaces.text,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (state.isConnected) stringResource(R.string.multipoint_device_counts, state.pairedPhones.count { it.isConnected }, state.pairedPhones.size)
                            else stringResource(R.string.earbuds_not_connected),
                            color = theme.surfaces.secondaryText,
                            fontSize = 11.sp
                        )
                    }
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            bleManager.refreshMultipointDevices()
                        },
                        enabled = state.isConnected,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = stringResource(R.string.refresh),
                            tint = if (state.isConnected) theme.primary else theme.surfaces.mutedText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (!state.isConnected) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.BluetoothDisabled,
                            contentDescription = null,
                            tint = theme.surfaces.mutedText,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.multipoint_connect_to_view),
                            color = theme.surfaces.secondaryText,
                            fontSize = 12.sp
                        )
                    }
                } else if (state.pairedPhones.isEmpty()) {
                    when (queryStatus) {
                        MultipointQueryStatus.WAITING -> Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                tint = theme.primary,
                                modifier = Modifier.size(30.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(R.string.multipoint_awaiting_reply),
                                color = theme.surfaces.text,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = stringResource(R.string.multipoint_request_detail),
                                color = theme.surfaces.mutedText,
                                fontSize = 11.sp
                            )
                        }
                        MultipointQueryStatus.NO_RESPONSE -> Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.BluetoothDisabled,
                                    contentDescription = null,
                                    tint = theme.surfaces.warning,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.multipoint_no_reply),
                                    color = theme.surfaces.warning,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = stringResource(R.string.multipoint_no_reply_detail),
                                color = theme.surfaces.secondaryText,
                                fontSize = 11.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = stringResource(R.string.multipoint_troubleshooting),
                                color = theme.surfaces.mutedText,
                                fontSize = 11.sp
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        bleManager.refreshMultipointDevices()
                                    },
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = null,
                                        tint = theme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(stringResource(R.string.retry), color = theme.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = {
                                        runCatching {
                                            val send = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.multipoint_diagnostic_subject))
                                                putExtra(Intent.EXTRA_TEXT, bleManager.multipointDiagnosticsText())
                                            }
                                            context.startActivity(Intent.createChooser(send, context.getString(R.string.share_diagnostic_log)))
                                        }
                                    },
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Share,
                                        contentDescription = null,
                                        tint = theme.surfaces.secondaryText,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(stringResource(R.string.diagnostic_log), color = theme.surfaces.secondaryText, fontSize = 12.sp)
                                }
                            }
                        }
                        MultipointQueryStatus.ANSWERED -> Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DevicesOther,
                                contentDescription = null,
                                tint = theme.surfaces.mutedText,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(R.string.multipoint_no_second_device),
                                color = theme.surfaces.secondaryText,
                                fontSize = 12.sp
                            )
                            Text(
                                text = stringResource(R.string.multipoint_empty_list),
                                color = theme.surfaces.mutedText,
                                fontSize = 10.sp
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    bleManager.refreshMultipointDevices()
                                },
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = null,
                                    tint = theme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.refresh),
                                    color = theme.primary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        else -> Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DevicesOther,
                                contentDescription = null,
                                tint = theme.surfaces.mutedText,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(R.string.multipoint_no_paired_phone),
                                color = theme.surfaces.secondaryText,
                                fontSize = 12.sp
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    bleManager.refreshMultipointDevices()
                                },
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = null,
                                    tint = theme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.refresh),
                                    color = theme.primary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        state.pairedPhones.forEach { phone ->
                            val isLocalPrimary = phone.isLocalPrimary
                            val addressLabel = if (isLocalPrimary) stringResource(R.string.multipoint_primary_device) else phone.mac
                            val phoneLabel = phone.name.ifBlank { stringResource(R.string.unnamed_device) }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(theme.surfaces.surfaceVariant)
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    val isComputer = phone.name.contains("PC", ignoreCase = true) ||
                                            phone.name.contains("Laptop", ignoreCase = true) ||
                                            phone.name.contains("Mac", ignoreCase = true) ||
                                            phone.name.contains("Windows", ignoreCase = true) ||
                                            phone.name.contains("Desktop", ignoreCase = true)
                                    Icon(
                                        imageVector = if (isComputer) Icons.Rounded.Laptop else Icons.Rounded.Smartphone,
                                        contentDescription = null,
                                        tint = when {
                                            phone.isAudioActive -> theme.surfaces.success
                                            phone.isConnected -> theme.primary
                                            else -> theme.surfaces.secondaryText
                                        },
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = phoneLabel,
                                            color = theme.surfaces.text,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            maxLines = 1
                                        )
                                        val subLabel = when {
                                            phone.isAudioActive -> stringResource(R.string.multipoint_audio_active_address, addressLabel)
                                            phone.isConnected -> stringResource(R.string.multipoint_standby_address, addressLabel)
                                            else -> stringResource(R.string.multipoint_saved_address, addressLabel)
                                        }
                                        Text(
                                            text = subLabel,
                                            color = if (phone.isAudioActive) theme.surfaces.success else theme.surfaces.mutedText,
                                            fontSize = 11.sp
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                if (!isLocalPrimary && phone.mac.contains(":")) {
                                    OutlinedButton(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            bleManager.setPhoneBtAction(!phone.isConnected, phone.mac)
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(
                                            1.dp,
                                            if (phone.isConnected) theme.primary.copy(alpha = 0.6f) else theme.surfaces.border
                                        ),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.height(32.dp)
                                    ) {
                                        Text(
                                            text = if (phone.isConnected) stringResource(R.string.disconnect) else stringResource(R.string.connect),
                                            color = if (phone.isConnected) theme.primary else theme.surfaces.text,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                } else {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (phone.isAudioActive) theme.surfaces.success.copy(alpha = 0.15f)
                                        else if (phone.isConnected) theme.primary.copy(alpha = 0.15f)
                                        else theme.surfaces.border.copy(alpha = 0.3f),
                                        border = BorderStroke(
                                            1.dp,
                                            if (phone.isAudioActive) theme.surfaces.success.copy(alpha = 0.5f)
                                            else if (phone.isConnected) theme.primary.copy(alpha = 0.5f)
                                            else theme.surfaces.border
                                        )
                                    ) {
                                        Text(
                                            text = if (phone.isAudioActive) stringResource(R.string.multipoint_audio_active) else if (phone.isConnected) stringResource(R.string.connected) else stringResource(R.string.saved),
                                            color = if (phone.isAudioActive) theme.surfaces.success else if (phone.isConnected) theme.primary else theme.surfaces.mutedText,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Yerel telefon eşleşmeleri — kulaklığın kendi multipoint listesi değildir
        if (state.isConnected && localBonded.isNotEmpty()) {
            item {
                AegisCard(
                    modifier = Modifier.fillMaxWidth(),
                    backgroundColor = theme.surfaces.surfaceVariant
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.PhoneAndroid,
                            contentDescription = null,
                            tint = theme.surfaces.mutedText,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.multipoint_local_pairings),
                                color = theme.surfaces.text,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = stringResource(R.string.multipoint_local_pairings_detail),
                                color = theme.surfaces.mutedText,
                                fontSize = 10.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    localBonded.forEach { (name, mac) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = name,
                                color = theme.surfaces.secondaryText,
                                fontSize = 12.sp,
                                maxLines = 1,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = mac,
                                color = theme.surfaces.mutedText,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }

        // Note Card regarding LDAC + Multipoint
        item {
            AegisCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = theme.surfaces.surfaceVariant
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = theme.surfaces.warning,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.multipoint_ldac_title),
                        color = theme.surfaces.warning,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.multipoint_ldac_detail),
                    color = theme.surfaces.secondaryText,
                    fontSize = 11.sp
                )
            }
        }
    }
}
