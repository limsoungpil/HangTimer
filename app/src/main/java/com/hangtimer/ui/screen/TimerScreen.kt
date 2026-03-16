package com.hangtimer.ui.screen

import android.app.Activity
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hangtimer.data.model.TimerPhase
import com.hangtimer.ui.theme.CompleteColor
import com.hangtimer.ui.theme.CompleteColorDim
import com.hangtimer.ui.theme.HangColor
import com.hangtimer.ui.theme.HangColorDim
import com.hangtimer.ui.theme.PrepareColor
import com.hangtimer.ui.theme.PrepareColorDim
import com.hangtimer.ui.theme.RestColor
import com.hangtimer.ui.theme.RestColorDim
import com.hangtimer.ui.theme.SetRestColor
import com.hangtimer.ui.theme.SetRestColorDim
import com.hangtimer.ui.theme.TimerCountdownStyle
import com.hangtimer.ui.viewmodel.TimerViewModel

@Composable
fun TimerScreen(
    presetId: Long,
    onNavigateBack: () -> Unit,
    viewModel: TimerViewModel = viewModel(factory = TimerViewModel.Factory)
) {
    val timerState by viewModel.timerState.collectAsState()
    val preset by viewModel.preset.collectAsState()
    var showStopDialog by remember { mutableStateOf(false) }

    LaunchedEffect(presetId) {
        viewModel.loadAndStart(presetId)
    }

    val context = LocalContext.current
    DisposableEffect(Unit) {
        val window = (context as? Activity)?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose { window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
    }

    BackHandler(enabled = timerState.isRunning || timerState.isPaused) {
        showStopDialog = true
    }

    val phaseColor = when (timerState.phase) {
        TimerPhase.PREPARE -> PrepareColor
        TimerPhase.HANG -> HangColor
        TimerPhase.REST -> RestColor
        TimerPhase.SET_REST -> SetRestColor
        TimerPhase.COMPLETE -> CompleteColor
        TimerPhase.IDLE -> Color.Gray
    }

    val phaseColorDim = when (timerState.phase) {
        TimerPhase.PREPARE -> PrepareColorDim
        TimerPhase.HANG -> HangColorDim
        TimerPhase.REST -> RestColorDim
        TimerPhase.SET_REST -> SetRestColorDim
        TimerPhase.COMPLETE -> CompleteColorDim
        TimerPhase.IDLE -> Color.Gray.copy(alpha = 0.2f)
    }

    val phaseName = when (timerState.phase) {
        TimerPhase.PREPARE -> "준비"
        TimerPhase.HANG -> "행!"
        TimerPhase.REST -> "휴식"
        TimerPhase.SET_REST -> "세트 휴식"
        TimerPhase.COMPLETE -> "완료!"
        TimerPhase.IDLE -> ""
    }

    // Smooth continuous animation synced with countdown
    val animatedProgress = remember { Animatable(1f) }

    LaunchedEffect(timerState.remainingSeconds, timerState.phaseTotalSeconds, timerState.isPaused) {
        val total = timerState.phaseTotalSeconds.toFloat()
        if (total <= 0f) return@LaunchedEffect

        val from = timerState.remainingSeconds / total
        val to = (timerState.remainingSeconds - 1f).coerceAtLeast(0f) / total

        if (timerState.isPaused) {
            // Paused -> freeze at current position
            animatedProgress.snapTo(from)
            return@LaunchedEffect
        }

        // New phase (progress jumps up) -> snap to start
        if (from > animatedProgress.value + 0.05f) {
            animatedProgress.snapTo(from)
        }

        // Animate from current remaining to next tick over exactly 1 second
        animatedProgress.animateTo(
            targetValue = to,
            animationSpec = tween(durationMillis = 1000, easing = LinearEasing)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                if (timerState.phase == TimerPhase.IDLE) {
                    Brush.verticalGradient(listOf(Color(0xFF1A1A1A), Color(0xFF0D0D0D)))
                } else {
                    Brush.verticalGradient(listOf(phaseColor.copy(alpha = 0.6f), Color(0xFF0D0D0D)))
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        if (timerState.phase != TimerPhase.IDLE) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Spacer(modifier = Modifier.weight(1f))

                // Phase name
                Text(
                    text = phaseName,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Circular progress ring + countdown
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(280.dp)
                ) {
                    Canvas(modifier = Modifier.size(280.dp)) {
                        val strokeWidth = 14.dp.toPx()
                        val radius = (size.minDimension - strokeWidth) / 2
                        val center = Offset(size.width / 2, size.height / 2)

                        drawCircle(
                            color = phaseColorDim,
                            radius = radius,
                            center = center,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )

                        val sweepAngle = 360f * animatedProgress.value
                        drawArc(
                            color = phaseColor,
                            startAngle = -90f,
                            sweepAngle = sweepAngle,
                            useCenter = false,
                            topLeft = Offset(center.x - radius, center.y - radius),
                            size = Size(radius * 2, radius * 2),
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }

                    Text(
                        text = "${timerState.remainingSeconds}",
                        style = TimerCountdownStyle,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Set/Rep info
                if (timerState.phase != TimerPhase.COMPLETE) {
                    Text(
                        text = "세트 ${timerState.currentSet}/${timerState.totalSets}  ·  반복 ${timerState.currentRep}/${timerState.totalReps}",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    preset?.let { p ->
                        Text(
                            text = p.gripType.displayName,
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White.copy(alpha = 0.6f)
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // Control buttons
                when {
                    timerState.phase == TimerPhase.COMPLETE -> {
                        Button(
                            onClick = { viewModel.stop(); onNavigateBack() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White.copy(alpha = 0.2f),
                                contentColor = Color.White
                            ),
                            modifier = Modifier.padding(bottom = 48.dp)
                        ) {
                            Text("돌아가기", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                    }

                    timerState.isRunning || timerState.isPaused -> {
                        val inactiveBg = Color(0xFF1A1A1A)
                        val inactiveIcon = Color(0xFF444444)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 48.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Pause — 활성: 노란 배경
                            IconButton(
                                onClick = { viewModel.pause() },
                                enabled = timerState.isRunning,
                                modifier = Modifier
                                    .size(64.dp)
                                    .background(
                                        if (timerState.isRunning) Color(0xFFFFB300) else inactiveBg,
                                        CircleShape
                                    ),
                                colors = IconButtonDefaults.iconButtonColors(
                                    contentColor = Color(0xFF1A1A1A),
                                    disabledContentColor = inactiveIcon
                                )
                            ) {
                                Icon(Icons.Filled.Pause, "일시정지", modifier = Modifier.size(32.dp))
                            }

                            Spacer(modifier = Modifier.width(24.dp))

                            // Resume — 활성: 초록 배경
                            IconButton(
                                onClick = { viewModel.resume() },
                                enabled = timerState.isPaused,
                                modifier = Modifier
                                    .size(64.dp)
                                    .background(
                                        if (timerState.isPaused) Color(0xFF00E676) else inactiveBg,
                                        CircleShape
                                    ),
                                colors = IconButtonDefaults.iconButtonColors(
                                    contentColor = Color(0xFF1A1A1A),
                                    disabledContentColor = inactiveIcon
                                )
                            ) {
                                Icon(Icons.Filled.PlayArrow, "재개", modifier = Modifier.size(32.dp))
                            }

                            Spacer(modifier = Modifier.width(24.dp))

                            // Stop — 항상 빨간 배경
                            IconButton(
                                onClick = { showStopDialog = true },
                                modifier = Modifier
                                    .size(64.dp)
                                    .background(Color(0xFFFF1744), CircleShape),
                                colors = IconButtonDefaults.iconButtonColors(
                                    contentColor = Color.White
                                )
                            ) {
                                Icon(Icons.Filled.Stop, "정지", modifier = Modifier.size(32.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showStopDialog) {
        AlertDialog(
            onDismissRequest = { showStopDialog = false },
            title = { Text("운동 중단") },
            text = { Text("운동을 중단하시겠습니까?") },
            confirmButton = {
                TextButton(onClick = { showStopDialog = false; viewModel.stop(); onNavigateBack() }) {
                    Text("중단", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showStopDialog = false }) { Text("계속") }
            }
        )
    }
}
