package com.aegissoft.qcybutmod.ui.screens

import com.aegissoft.qcybutmod.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import android.content.Intent
import android.widget.Toast
import com.aegissoft.qcybutmod.BuildConfig
import com.aegissoft.qcybutmod.core.bluetooth.BleConnectionManager
import com.aegissoft.qcybutmod.core.models.ProductDatabase
import com.aegissoft.qcybutmod.core.net.PanelRepository
import com.aegissoft.qcybutmod.core.utils.CrashReporter
import com.aegissoft.qcybutmod.core.utils.AegisLogger
import com.aegissoft.qcybutmod.ui.components.AegisCard
import com.aegissoft.qcybutmod.ui.components.ScreenList
import com.aegissoft.qcybutmod.ui.theme.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    bleManager: BleConnectionManager,
    shading: AppShading,
    color: AppThemeColor,
    onShadingSelected: (AppShading) -> Unit,
    onColorSelected: (AppThemeColor) -> Unit,
    onBack: () -> Unit
) {
    val state by bleManager.deviceState.collectAsState()
    val actionHistory by bleManager.actionHistory.collectAsState()
    val panelStatus by PanelRepository.status.collectAsState()
    val theme = LocalAppColors.current
    val haptic = LocalHapticFeedback.current

    var showRenameDialog by remember { mutableStateOf(false) }
    var renameInput by remember(state.modelName) { mutableStateOf(state.modelName) }
    var showResetDialog by remember { mutableStateOf(false) }
    var showUnpairDialog by remember { mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current
    var modelMenuExpanded by remember { mutableStateOf(false) }
    val applyForcedModel: (Int?) -> Unit = { id ->
        bleManager.applyForcedModel(id)
        modelMenuExpanded = false
        Toast.makeText(
            context,
            if (id == null) context.getString(R.string.device_model_auto_enabled) else context.getString(R.string.device_model_selected, ProductDatabase.getProduct(id).title),
            Toast.LENGTH_SHORT
        ).show()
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
                        text = stringResource(R.string.settings_title),
                        color = theme.surfaces.text,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(R.string.settings_subtitle),
                        color = theme.surfaces.secondaryText,
                        fontSize = 12.sp
                    )
                }
            }
        }

        item {
            AegisCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Palette,
                        contentDescription = null,
                        tint = theme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.settings_theme_title),
                        color = theme.surfaces.text,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text(stringResource(R.string.settings_shading), color = theme.surfaces.secondaryText)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppShading.entries.forEach { option ->
                        FilterChip(
                            selected = shading == option,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onShadingSelected(option)
                            },
                            label = { Text(stringResource(option.titleRes)) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(stringResource(R.string.settings_accent_color), color = theme.surfaces.secondaryText)
                Spacer(modifier = Modifier.height(6.dp))

                var colorMenuExpanded by remember { mutableStateOf(false) }
                Box(modifier = Modifier.fillMaxWidth()) {
                    Surface(
                        onClick = { colorMenuExpanded = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = theme.surfaces.surfaceVariant,
                        border = BorderStroke(1.dp, theme.surfaces.border)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(Modifier.size(20.dp).clip(CircleShape).background(theme.primary))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = stringResource(color.titleRes),
                                modifier = Modifier.weight(1f),
                                color = theme.surfaces.text,
                                fontWeight = FontWeight.SemiBold
                            )
                            Icon(
                                imageVector = if (colorMenuExpanded) Icons.Rounded.KeyboardArrowUp
                                else Icons.Rounded.KeyboardArrowDown,
                                contentDescription = null,
                                tint = theme.primary
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = colorMenuExpanded,
                        onDismissRequest = { colorMenuExpanded = false }
                    ) {
                        AppThemeColor.entries.forEach { option ->
                            val accent = theme.accentFor(option)
                            DropdownMenuItem(
                                text = { Text(stringResource(option.titleRes)) },
                                leadingIcon = {
                                    Box(Modifier.size(16.dp).clip(CircleShape).background(accent))
                                },
                                trailingIcon = if (color == option) {
                                    { Icon(Icons.Rounded.Check, contentDescription = null, tint = accent) }
                                } else null,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onColorSelected(option)
                                    colorMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        }

        // Prompt Tone Volume
        item {
            AegisCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.VolumeUp,
                            contentDescription = null,
                            tint = theme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.earbuds_prompt_volume),
                            color = theme.surfaces.text,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                    Text(
                        text = stringResource(R.string.level_out_of_fifteen, state.promptVolume),
                        color = theme.primary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Slider(
                    value = state.promptVolume.toFloat(),
                    onValueChange = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        bleManager.setPromptVolume(it.toInt())
                    },
                    enabled = state.isConnected,
                    valueRange = 0f..15f,
                    steps = 14,
                    colors = SliderDefaults.colors(thumbColor = theme.primary, activeTrackColor = theme.primary)
                )
            }
        }

        // Channel Balance Slider
        item {
            AegisCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = null,
                            tint = theme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.feature_balance),
                            color = theme.surfaces.text,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                    val balText = when {
                        state.channelBalance == 10 -> stringResource(R.string.balance_center)
                        state.channelBalance < 10 -> stringResource(R.string.balance_left, (10 - state.channelBalance) * 10)
                        else -> stringResource(R.string.balance_right, (state.channelBalance - 10) * 10)
                    }
                    Text(
                        text = balText,
                        color = theme.primary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Slider(
                    value = state.channelBalance.toFloat(),
                    onValueChange = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        bleManager.setChannelBalance(it.toInt())
                    },
                    valueRange = 0f..20f,
                    steps = 19,
                    colors = SliderDefaults.colors(thumbColor = theme.primary, activeTrackColor = theme.primary)
                )
            }
        }

        // Device Management & Hardware Technical Specs
        item {
            AegisCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.settings_device_info),
                    color = theme.surfaces.text,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))

                // Visible Current Device Name Card + Explicit "Adlandır" Button
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = theme.surfaces.surfaceVariant,
                    border = BorderStroke(1.dp, theme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.device_current_name),
                                color = theme.surfaces.secondaryText,
                                fontSize = 11.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = state.modelName.ifEmpty { stringResource(R.string.default_device_name) },
                                color = theme.surfaces.text,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                renameInput = state.modelName
                                showRenameDialog = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = theme.primary),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = null,
                                tint = theme.onPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = stringResource(R.string.rename),
                                color = theme.onPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Manuel model seçimi: otomatik algılama / genel QCY / ürün listesi
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = theme.surfaces.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.earbud_model),
                                color = theme.surfaces.secondaryText,
                                fontSize = 11.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            val effectiveVid = ProductDatabase.forcedVendorId ?: state.vendorId
                            val effectiveProduct = ProductDatabase.getProduct(effectiveVid)
                            val isUnknownModel = effectiveProduct.title.startsWith(ProductDatabase.UNKNOWN_DEVICE_PREFIX + " (0x")
                            Text(
                                text = if (isUnknownModel) {
                                    stringResource(R.string.device_unknown_model, effectiveVid)
                                } else effectiveProduct.title,
                                color = theme.surfaces.text,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                            )
                            if (isUnknownModel) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = stringResource(R.string.device_model_unrecognized),
                                    color = theme.surfaces.warning,
                                    fontSize = 10.sp
                                )
                            } else if (ProductDatabase.forcedVendorId != null) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = stringResource(R.string.device_model_manual),
                                    color = theme.surfaces.mutedText,
                                    fontSize = 10.sp
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Box {
                            Button(
                                onClick = { modelMenuExpanded = true },
                                colors = ButtonDefaults.buttonColors(containerColor = theme.primary),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.change),
                                    color = theme.onPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                            DropdownMenu(
                                expanded = modelMenuExpanded,
                                onDismissRequest = { modelMenuExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.device_model_auto), fontSize = 13.sp) },
                                    onClick = { applyForcedModel(null) }
                                )
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.device_generic), fontSize = 13.sp) },
                                    onClick = { applyForcedModel(0) }
                                )
                                ProductDatabase.getAllProducts()
                                    .sortedBy { it.title }
                                    .forEach { p ->
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = if (p.subTitle.isNotEmpty()) stringResource(R.string.device_model_with_subtitle, p.title, p.subTitle) else p.title,
                                                    fontSize = 13.sp,
                                                    maxLines = 1,
                                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                                )
                                            },
                                            onClick = { applyForcedModel(p.vendorId) }
                                        )
                                    }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Technical Info Grid
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(theme.surfaces.surfaceVariant)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val classicMac = state.classicMac.ifEmpty { state.bleAddress.ifEmpty { "--" } }
                    // Show BLE GATT MAC only when it is a DISTINCT address; after a failed
                    // direct-LE attempt bleAddress falls back to classicMac and would duplicate the row.
                    val bleMac = state.bleAddress
                        .takeIf { it.isNotEmpty() && !it.equals(state.classicMac, ignoreCase = true) }
                        ?: "--"
                    val fw = state.firmwareVersion.ifEmpty { "--" }
                    val vendorHex = "0x${state.vendorId.toString(16).uppercase()} (${state.vendorId})"
                    val rssiStr = if (state.isConnected && state.rssi in -104..-11) {
                        val pct = (((state.rssi + 95) * 100f) / 70f).toInt().coerceIn(1, 100)
                        stringResource(R.string.signal_strength_value, state.rssi, pct)
                    } else stringResource(R.string.signal_disconnected)

                    val battStr = if (state.isConnected) {
                        val l = if (state.battery.leftLevel in 0..100) stringResource(R.string.percentage, state.battery.leftLevel) else "--"
                        val r = if (state.battery.rightLevel in 0..100) stringResource(R.string.percentage, state.battery.rightLevel) else "--"
                        val c = if (state.battery.caseLevel in 0..100) stringResource(R.string.percentage, state.battery.caseLevel) else "--"
                        stringResource(R.string.device_battery_levels, l, r, c)
                    } else stringResource(R.string.device_battery_levels, "--", "--", "--")

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = stringResource(R.string.bluetooth_classic_mac), color = theme.surfaces.secondaryText, fontSize = 12.sp)
                        Text(text = classicMac, color = theme.surfaces.text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = stringResource(R.string.bluetooth_ble_mac), color = theme.surfaces.secondaryText, fontSize = 12.sp)
                        Text(text = bleMac, color = theme.surfaces.text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = stringResource(R.string.device_vendor_chip), color = theme.surfaces.secondaryText, fontSize = 12.sp)
                        Text(text = stringResource(R.string.device_vendor_chip_value, vendorHex), color = theme.primary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = stringResource(R.string.device_firmware_version), color = theme.surfaces.secondaryText, fontSize = 12.sp)
                        Text(text = fw, color = theme.surfaces.text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = stringResource(R.string.device_battery_levels_title), color = theme.surfaces.secondaryText, fontSize = 12.sp)
                        Text(text = battStr, color = if (state.isConnected) theme.surfaces.success else theme.surfaces.mutedText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    if (state.battery.systemLevel in 1..100) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = stringResource(R.string.device_battery_system), color = theme.surfaces.secondaryText, fontSize = 12.sp)
                            Text(text = stringResource(R.string.percentage, state.battery.systemLevel), color = theme.surfaces.text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = stringResource(R.string.device_signal_strength), color = theme.surfaces.secondaryText, fontSize = 12.sp)
                        Text(text = rssiStr, color = if (state.isConnected) theme.primary else theme.surfaces.danger, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = stringResource(R.string.device_protocol_status), color = theme.surfaces.secondaryText, fontSize = 12.sp)
                        Text(
                            text = if (state.isConnected) stringResource(R.string.device_protocol_connected) else stringResource(R.string.disconnected),
                            color = if (state.isConnected) theme.surfaces.success else theme.surfaces.mutedText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Actions: Disconnect/Reconnect & Unpair (Row 1), Factory Reset (Row 2)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Disconnect / Reconnect Button
                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                if (state.isConnected) {
                                    bleManager.disconnect()
                                } else {
                                    bleManager.reconnectSelectedDevice()
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (state.isConnected) theme.surfaces.surfaceVariant else theme.primary
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp)
                        ) {
                            Icon(
                                imageVector = if (state.isConnected) Icons.Rounded.LinkOff else Icons.Rounded.BluetoothConnected,
                                contentDescription = null,
                                tint = if (state.isConnected) theme.surfaces.text else theme.onPrimary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (state.isConnected) stringResource(R.string.disconnect) else stringResource(R.string.reconnect),
                                color = if (state.isConnected) theme.surfaces.text else theme.onPrimary,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }

                        // Unpair Button
                        Button(
                            onClick = { showUnpairDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = theme.surfaces.surfaceVariant),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = null,
                                tint = theme.surfaces.warning,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.unpair),
                                color = theme.surfaces.warning,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    // Reset Button (Full width)
                    Button(
                        onClick = { showResetDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = theme.surfaces.danger.copy(alpha = 0.15f)),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RestartAlt,
                            contentDescription = null,
                            tint = theme.surfaces.danger,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.factory_reset),
                            color = theme.surfaces.danger,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Panel JSON durum satırı (firmware delta takibi — Task 11)
        item {
            val panelStatusText = when (val s = panelStatus) {
                is PanelRepository.Status.Idle -> "—"
                is PanelRepository.Status.Fetching -> stringResource(R.string.refreshing)
                is PanelRepository.Status.Ok -> s.file
                is PanelRepository.Status.Error -> stringResource(R.string.error_with_detail, s.message ?: stringResource(s.reasonRes))
            }
            AegisCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.panel_json_status, if (state.vendorId == 0) "--" else state.vendorId, state.firmwareVersion.ifEmpty { "--" }, panelStatusText),
                    color = theme.surfaces.secondaryText,
                    fontSize = 12.sp
                )
            }
        }

        // Log Yönetimi (Forensic Debug Logs)
        item {
            AegisCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Terminal,
                        contentDescription = null,
                        tint = theme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.diagnostic_logs),
                            color = theme.surfaces.text,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(R.string.diagnostic_logs_description),
                            color = theme.surfaces.secondaryText,
                            fontSize = 11.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            val logContent = AegisLogger.getLogText(context)
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.diagnostic_log_subject))
                                putExtra(Intent.EXTRA_TEXT, logContent)
                            }
                            context.startActivity(Intent.createChooser(shareIntent, context.getString(R.string.share_log)))
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = theme.primary.copy(alpha = 0.15f)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = null,
                            tint = theme.primary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.share_log),
                            color = theme.primary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Button(
                        onClick = {
                            AegisLogger.clear()
                            Toast.makeText(context, context.getString(R.string.logs_cleared), Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = theme.surfaces.border),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteSweep,
                            contentDescription = null,
                            tint = theme.surfaces.secondaryText,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.clear),
                            color = theme.surfaces.text,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Son Hareketler (Action Memory)
        item {
            AegisCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = null,
                        tint = theme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.action_history_title),
                            color = theme.surfaces.text,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(R.string.action_history_description),
                            color = theme.surfaces.secondaryText,
                            fontSize = 11.sp
                        )
                    }
                    IconButton(
                        onClick = {
                            bleManager.clearActionHistory()
                            Toast.makeText(context, context.getString(R.string.action_history_cleared), Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteSweep,
                            contentDescription = stringResource(R.string.action_history_clear),
                            tint = theme.surfaces.secondaryText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                if (actionHistory.isEmpty()) {
                    Text(
                        text = stringResource(R.string.action_history_empty),
                        color = theme.surfaces.mutedText,
                        fontSize = 12.sp
                    )
                } else {
                    actionHistory.take(8).forEach { entry ->
                        val timeText = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(java.util.Date(entry.attemptedAt))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = timeText,
                                color = theme.surfaces.mutedText,
                                fontSize = 11.sp,
                                modifier = Modifier.width(38.dp)
                            )
                            Icon(
                                imageVector = if (entry.success) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                                contentDescription = if (entry.success) stringResource(R.string.successful) else stringResource(R.string.failed),
                                tint = if (entry.success) theme.surfaces.success else theme.surfaces.danger,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = entry.feature,
                                    color = theme.surfaces.text,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                )
                                Text(
                                    text = entry.targetDevice,
                                    color = theme.surfaces.mutedText,
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                )
                                if (entry.detail.isNotBlank()) {
                                    Text(
                                        text = entry.detail,
                                        color = theme.surfaces.mutedText,
                                        fontSize = 10.sp,
                                        maxLines = 2,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                    if (actionHistory.size > 8) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(R.string.action_history_more, actionHistory.size - 8),
                            color = theme.surfaces.mutedText,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(start = 46.dp)
                        )
                    }
                }
            }
        }

        // About & aegisSoft Signature
        item {
            AegisCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = theme.surfaces.surfaceVariant
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = theme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.app_version, BuildConfig.VERSION_NAME),
                        color = theme.surfaces.text,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.app_developer),
                    color = theme.primary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.app_privacy_summary),
                    color = theme.surfaces.mutedText,
                    fontSize = 11.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.app_debug_update_hint),
                    color = theme.surfaces.mutedText,
                    fontSize = 10.sp
                )
                if (CrashReporter.lastCrashFile(context) != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            CrashReporter.shareIntent(context)?.let {
                                context.startActivity(Intent.createChooser(it, context.getString(R.string.share_crash_report)))
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, theme.surfaces.warning),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = theme.surfaces.warning)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.BugReport,
                            contentDescription = null,
                            tint = theme.surfaces.warning,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.share_crash_report),
                            color = theme.surfaces.warning,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }

    // Rename Dialog
    if (showRenameDialog) {
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            modifier = Modifier.imePadding(),
            properties = DialogProperties(decorFitsSystemWindows = false),
            title = { Text(text = stringResource(R.string.rename_earbuds), color = theme.surfaces.text) },
            text = {
                OutlinedTextField(
                    value = renameInput,
                    onValueChange = { renameInput = it },
                    label = { Text(stringResource(R.string.device_new_name)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = theme.primary,
                        unfocusedBorderColor = theme.surfaces.border,
                        focusedTextColor = theme.surfaces.text,
                        unfocusedTextColor = theme.surfaces.text
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        bleManager.renameDevice(renameInput.trim())
                        showRenameDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = theme.primary)
                ) {
                    Text(text = stringResource(R.string.save), color = theme.onPrimary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) {
                    Text(text = stringResource(R.string.cancel), color = theme.surfaces.secondaryText)
                }
            },
            containerColor = theme.surfaces.surface
        )
    }

    // Reset Dialog
    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text(text = stringResource(R.string.factory_reset), color = theme.surfaces.danger) },
            text = {
                Text(
                    text = stringResource(R.string.factory_reset_confirm),
                    color = theme.surfaces.text
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        bleManager.factoryReset()
                        showResetDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = theme.surfaces.danger)
                ) {
                    Text(text = stringResource(R.string.factory_reset_accept), color = theme.onDanger, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(text = stringResource(R.string.cancel), color = theme.surfaces.secondaryText)
                }
            },
            containerColor = theme.surfaces.surface
        )
    }

    // Unpair Dialog
    if (showUnpairDialog) {
        AlertDialog(
            onDismissRequest = { showUnpairDialog = false },
            title = { Text(text = stringResource(R.string.unpair_device), color = theme.surfaces.warning) },
            text = {
                Text(
                    text = stringResource(R.string.unpair_confirm),
                    color = theme.surfaces.text
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val targetAddr = state.classicMac.ifEmpty { state.bleAddress }
                        bleManager.unpairDevice(targetAddr)
                        showUnpairDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = theme.surfaces.warning)
                ) {
                    Text(text = stringResource(R.string.unpair_accept), color = contrastingText(theme.surfaces.warning), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showUnpairDialog = false }) {
                    Text(text = stringResource(R.string.cancel), color = theme.surfaces.secondaryText)
                }
            },
            containerColor = theme.surfaces.surface
        )
    }
}
