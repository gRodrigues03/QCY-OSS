package com.aegissoft.qcybutmod.ui.screens

import com.aegissoft.qcybutmod.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aegissoft.qcybutmod.core.audio.VoiceSettings
import com.aegissoft.qcybutmod.core.bluetooth.BleConnectionManager
import com.aegissoft.qcybutmod.core.bluetooth.PromptMutePolicy
import com.aegissoft.qcybutmod.core.models.GestureFunctions
import com.aegissoft.qcybutmod.core.models.ProductDatabase
import com.aegissoft.qcybutmod.core.models.TouchSides
import com.aegissoft.qcybutmod.ui.components.AegisCard
import android.widget.Toast
import kotlinx.coroutines.delay
import com.aegissoft.qcybutmod.ui.theme.*

data class GestureConfig(
    val gestureNameRes: Int,
    val keyId: Int,
    var selectedFuncId: Int
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GestureScreen(
    bleManager: BleConnectionManager,
    onBack: () -> Unit
) {
    val theme = LocalAppThemeColor.current
    val state by bleManager.deviceState.collectAsState()
    var selectedEarbud by remember { mutableStateOf(0) } // 0 = Left, 1 = Right
    val capabilities = remember(state.vendorId, state.modelUiVersion) { ProductDatabase.getCapabilities(state.vendorId) }
    val context = androidx.compose.ui.platform.LocalContext.current
    val assistantAllowed = remember(context) {
        PromptMutePolicy.shouldAllowVoiceAssistantGesture(VoiceSettings.getVoiceSource(context).id)
    }
    val pickerFunctions = remember(assistantAllowed) {
        GestureFunctions.functionList.toList().filter { (id, _) ->
            assistantAllowed || id != GestureFunctions.VOICE_ASSISTANT
        }
    }

    // Query gesture mappings from earbud hardware (0000000D + 0x2B) on screen open
    LaunchedEffect(Unit) {
        bleManager.refreshKeyMappings()
    }

    val leftGestures = remember(state.keyMappings) {
        listOf(
            GestureConfig(R.string.gesture_single_tap, 1, state.keyMappings[1] ?: GestureFunctions.NONE),
            GestureConfig(R.string.gesture_double_tap, 3, state.keyMappings[3] ?: GestureFunctions.PLAY_PAUSE),
            GestureConfig(R.string.gesture_triple_tap, 5, state.keyMappings[5] ?: GestureFunctions.VOICE_ASSISTANT),
            // 0x2B tablosu keyId 7/8 canlı kanıtlandı; modelden bağımsız hep görünür (kullanıcı talebi)
            GestureConfig(R.string.gesture_long_press, 7, state.keyMappings[7] ?: GestureFunctions.NONE)
        )
    }

    val rightGestures = remember(state.keyMappings) {
        listOf(
            GestureConfig(R.string.gesture_single_tap, 2, state.keyMappings[2] ?: GestureFunctions.NONE),
            GestureConfig(R.string.gesture_double_tap, 4, state.keyMappings[4] ?: GestureFunctions.PLAY_PAUSE),
            GestureConfig(R.string.gesture_triple_tap, 6, state.keyMappings[6] ?: GestureFunctions.NEXT_TRACK),
            GestureConfig(R.string.gesture_long_press, 8, state.keyMappings[8] ?: GestureFunctions.NONE)
        )
    }

    var dialogGestureTarget by remember { mutableStateOf<GestureConfig?>(null) }
    // Uzun basma write → 350ms readback sonrası firmware farklı değer dönerse kullanıcıya söyle
    var longPressCheck by remember { mutableStateOf<Pair<Int, Int>?>(null) }

    LaunchedEffect(longPressCheck) {
        val (keyId, requested) = longPressCheck ?: return@LaunchedEffect
        delay(1500)
        if (state.keyMappings[keyId] != requested) {
            Toast.makeText(
                context,
                context.getString(R.string.gesture_long_press_unsupported),
                Toast.LENGTH_LONG
            ).show()
        }
        longPressCheck = null
    }

    fun updateGesture(config: GestureConfig, funcId: Int) {
        val earbudName = if (selectedEarbud == 0) context.getString(R.string.left_earbud) else context.getString(R.string.right_earbud)
        bleManager.setTouchGesture(config.keyId, funcId, earbudName, context.getString(config.gestureNameRes))
        if (config.keyId == 7 || config.keyId == 8) longPressCheck = config.keyId to funcId
    }

    val currentList = if (selectedEarbud == 0) leftGestures else rightGestures
    // Yetenek kapısı (H4): seçili tarafta dokunmatik sensör yoksa içerik yerine bilgi kartı
    val sideMissingTouch = if (selectedEarbud == 0) {
        capabilities.touchSides == TouchSides.RIGHT
    } else {
        capabilities.touchSides == TouchSides.LEFT
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(OledBlack)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp)
    ) {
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
                        .background(DarkSurfaceVariant)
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
                        text = stringResource(R.string.gestures_title),
                        color = TextPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(R.string.gestures_subtitle),
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Earbud Tab (Sol vs Sağ)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(DarkSurfaceVariant)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(0 to stringResource(R.string.left_earbud_short), 1 to stringResource(R.string.right_earbud_short)).forEach { (idx, label) ->
                    val isSelected = selectedEarbud == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) theme.primary else Color.Transparent)
                            .clickable { selectedEarbud = idx }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Headphones,
                                contentDescription = null,
                                tint = if (isSelected) OledBlack else TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = label,
                                color = if (isSelected) OledBlack else TextSecondary,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }

        // Gestures List — yetenek kapısı: tarafta dokunmatik sensör yoksa açıklayıcı kart
        if (sideMissingTouch) {
            item {
                AegisCard(
                    modifier = Modifier.fillMaxWidth(),
                    backgroundColor = DarkSurfaceVariant
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = WarningAmber,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (selectedEarbud == 0) {
                                stringResource(R.string.gestures_left_unsupported)
                            } else {
                                stringResource(R.string.gestures_right_unsupported)
                            },
                            color = WarningAmber,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        } else {
            items(currentList.size) { index ->
                val gesture = currentList[index]
                val funcName = stringResource(
                    GestureFunctions.functionList[gesture.selectedFuncId] ?: R.string.gesture_unassigned
                )

                AegisCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { dialogGestureTarget = gesture }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = stringResource(gesture.gestureNameRes),
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = funcName,
                                color = theme.primary,
                                fontSize = 13.sp
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = stringResource(R.string.edit),
                            tint = TextTertiary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }

    // Function Selection Modal Dialog
    if (dialogGestureTarget != null) {
        val target = dialogGestureTarget!!
        AlertDialog(
            onDismissRequest = { dialogGestureTarget = null },
            title = {
                Text(
                    text = stringResource(R.string.gesture_action_title, stringResource(target.gestureNameRes)),
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 350.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(pickerFunctions.size) { idx ->
                        val (funcId, label) = pickerFunctions[idx]
                        val isSelected = target.selectedFuncId == funcId
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    updateGesture(target, funcId)
                                    dialogGestureTarget = null
                                },
                            color = if (isSelected) theme.primary.copy(alpha = 0.2f) else DarkSurfaceVariant
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(label),
                                    color = if (isSelected) theme.primary else TextPrimary,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 14.sp
                                )
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = stringResource(R.string.selected),
                                        tint = theme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { dialogGestureTarget = null }) {
                    Text(text = stringResource(R.string.close), color = TextSecondary)
                }
            },
            containerColor = DarkSurface,
            shape = RoundedCornerShape(20.dp)
        )
    }
}
