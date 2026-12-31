package com.aegissoft.qcybutmod.ui.screens

import com.aegissoft.qcybutmod.R
import androidx.compose.ui.res.stringResource
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.aegissoft.qcybutmod.core.audio.FitTestError
import com.aegissoft.qcybutmod.core.audio.FitTestManager
import com.aegissoft.qcybutmod.core.audio.FitTestState
import com.aegissoft.qcybutmod.core.bluetooth.BleConnectionManager
import com.aegissoft.qcybutmod.ui.components.AegisCard
import com.aegissoft.qcybutmod.ui.components.ScreenColumn
import com.aegissoft.qcybutmod.ui.theme.*

@Composable
fun FitTestScreen(
    bleManager: BleConnectionManager,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val theme = LocalAppColors.current
    val fitTestManager = remember { FitTestManager(context, bleManager) }
    val testState by fitTestManager.testState.collectAsState()

    var micDenied by remember { mutableStateOf(false) }
    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        if (perms.values.all { it }) {
            micDenied = false
            fitTestManager.startTest()
        } else {
            micDenied = true
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            fitTestManager.cancelTest()
        }
    }

    // Pulse animation for testing phase
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    ScreenColumn {
        // Top Bar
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
                    text = stringResource(R.string.fit_test_title),
                    color = theme.surfaces.text,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(R.string.fit_test_subtitle),
                    color = theme.surfaces.secondaryText,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Center Visual Indicator
        Box(
            modifier = Modifier.size(180.dp),
            contentAlignment = Alignment.Center
        ) {
            when (testState) {
                is FitTestState.InProgress -> {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = theme.primary.copy(alpha = 0.25f),
                            radius = (size.minDimension / 2f) * pulseScale,
                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = stringResource(R.string.fit_test_running),
                        tint = theme.primary,
                        modifier = Modifier.size(64.dp)
                    )
                }
                is FitTestState.Completed -> {
                    val comp = testState as FitTestState.Completed
                    Icon(
                        imageVector = if (comp.overallPassed) Icons.Rounded.Verified else Icons.Rounded.WarningAmber,
                        contentDescription = stringResource(R.string.fit_test_result),
                        tint = if (comp.overallPassed) theme.surfaces.success else theme.surfaces.warning,
                        modifier = Modifier.size(64.dp)
                    )
                }
                else -> {
                    Icon(
                        imageVector = Icons.Rounded.Headphones,
                        contentDescription = stringResource(R.string.earbud),
                        tint = theme.primary,
                        modifier = Modifier.size(64.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // State info & Guidance
        when (testState) {
            is FitTestState.Idle -> {
                Text(
                    text = stringResource(R.string.fit_test_instructions),
                    color = theme.surfaces.text,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.fit_test_description),
                    color = theme.surfaces.secondaryText,
                    fontSize = 13.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
            is FitTestState.InProgress -> {
                Text(
                    text = stringResource(R.string.fit_test_analyzing),
                    color = theme.primary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.fit_test_keep_still),
                    color = theme.surfaces.secondaryText,
                    fontSize = 13.sp
                )
            }
            is FitTestState.Completed -> {
                val comp = testState as FitTestState.Completed
                AegisCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = if (comp.overallPassed) stringResource(R.string.fit_test_excellent) else stringResource(R.string.fit_test_poor_fit),
                        color = if (comp.overallPassed) theme.surfaces.success else theme.surfaces.warning,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = stringResource(R.string.left_earbud), color = theme.surfaces.secondaryText, fontSize = 13.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (comp.leftGood) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                                    contentDescription = null,
                                    tint = if (comp.leftGood) theme.surfaces.success else theme.surfaces.danger,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (comp.leftGood) stringResource(R.string.fit_test_good_fit) else stringResource(R.string.fit_test_air_leak),
                                    color = if (comp.leftGood) theme.surfaces.success else theme.surfaces.danger,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = stringResource(R.string.right_earbud), color = theme.surfaces.secondaryText, fontSize = 13.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (comp.rightGood) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                                    contentDescription = null,
                                    tint = if (comp.rightGood) theme.surfaces.success else theme.surfaces.danger,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (comp.rightGood) stringResource(R.string.fit_test_good_fit) else stringResource(R.string.fit_test_air_leak),
                                    color = if (comp.rightGood) theme.surfaces.success else theme.surfaces.danger,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                    if (!comp.overallPassed) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = stringResource(R.string.fit_test_tip),
                            color = theme.surfaces.mutedText,
                            fontSize = 11.sp
                        )
                    }
                }
            }
            is FitTestState.Failed -> {
                val failed = testState as FitTestState.Failed
                val title: String
                val solution: String
                val failIcon = when (failed.kind) {
                    FitTestError.NOT_CONNECTED -> {
                        title = stringResource(R.string.earbuds_not_connected)
                        solution = stringResource(R.string.fit_test_reconnect)
                        Icons.Rounded.BluetoothDisabled
                    }
                    FitTestError.PERMISSION_DENIED -> {
                        title = stringResource(R.string.mic_permission_required)
                        solution = stringResource(R.string.fit_test_mic_reason)
                        Icons.Rounded.MicOff
                    }
                    FitTestError.SCO_UNAVAILABLE -> {
                        title = stringResource(R.string.fit_test_audio_unavailable)
                        solution = stringResource(R.string.fit_test_audio_solution)
                        Icons.Rounded.BluetoothAudio
                    }
                    FitTestError.LOW_CONFIDENCE -> {
                        title = stringResource(R.string.fit_test_unreliable)
                        solution = stringResource(R.string.fit_test_unreliable_solution)
                        Icons.Rounded.Info
                    }
                    FitTestError.UNKNOWN -> {
                        title = stringResource(R.string.fit_test_failed)
                        solution = stringResource(R.string.fit_test_retry_wait)
                        Icons.Rounded.ErrorOutline
                    }
                }
                AegisCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = failIcon,
                            contentDescription = null,
                            tint = theme.surfaces.danger,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = title,
                                color = theme.surfaces.danger,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = failed.reason,
                                color = theme.surfaces.secondaryText,
                                fontSize = 12.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = stringResource(R.string.fit_test_solution, solution),
                        color = theme.surfaces.mutedText,
                        fontSize = 11.sp
                    )
                    if (failed.kind == FitTestError.PERMISSION_DENIED) {
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = {
                                runCatching {
                                    context.startActivity(
                                        Intent(
                                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                            Uri.parse("package:${context.packageName}")
                                        )
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = null,
                                tint = theme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.open_app_settings), color = theme.primary, fontSize = 13.sp)
                        }
                    } else {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.fit_test_retry_hint),
                            color = theme.surfaces.mutedText,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        if (micDenied && testState is FitTestState.Idle) {
            AegisCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.MicOff,
                        contentDescription = null,
                        tint = theme.surfaces.warning,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.mic_permission_required),
                            color = theme.surfaces.warning,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(R.string.fit_test_grant_mic),
                            color = theme.surfaces.mutedText,
                            fontSize = 11.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        runCatching {
                            context.startActivity(
                                Intent(
                                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                    Uri.parse("package:${context.packageName}")
                                )
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = null,
                        tint = theme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.open_app_settings), color = theme.primary, fontSize = 13.sp)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Action Button
        Button(
            onClick = {
                if (testState is FitTestState.InProgress) {
                    fitTestManager.cancelTest()
                } else if (
                    ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                    PackageManager.PERMISSION_GRANTED
                ) {
                    fitTestManager.startTest()
                } else {
                    micPermissionLauncher.launch(arrayOf(Manifest.permission.RECORD_AUDIO))
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (testState is FitTestState.InProgress) theme.surfaces.danger else theme.primary
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = when (testState) {
                    is FitTestState.InProgress -> stringResource(R.string.stop)
                    is FitTestState.Completed -> stringResource(R.string.fit_test_again)
                    else -> stringResource(R.string.fit_test_start)
                },
                color = if (testState is FitTestState.InProgress) theme.onDanger else theme.onPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }
    }
}
