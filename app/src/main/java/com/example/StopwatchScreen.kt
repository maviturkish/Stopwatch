package com.example

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ActionPause
import com.example.ui.theme.ActionPauseContainer
import com.example.ui.theme.ActionReset
import com.example.ui.theme.ActionResetContainer
import com.example.ui.theme.ActionResume
import com.example.ui.theme.ActionResumeContainer
import com.example.ui.theme.ActionStart
import com.example.ui.theme.ActionStartContainer
import com.example.ui.theme.MyApplicationTheme

/**
 * Main Stopwatch Screen Composable.
 * Features a large central chronometer display (HH:MM:SS) and four controls (Start, Pause, Resume, Reset).
 */
@Composable
fun StopwatchScreen(
  state: StopwatchState,
  onStart: () -> Unit,
  onPause: () -> Unit,
  onResume: () -> Unit,
  onReset: () -> Unit,
  modifier: Modifier = Modifier
) {
  BoxWithConstraints(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .windowInsetsPadding(WindowInsets.statusBars)
      .windowInsetsPadding(WindowInsets.navigationBars)
  ) {
    val isLandscape = maxWidth > maxHeight && maxWidth > 600.dp

    if (isLandscape) {
      // Landscape / Wide Screen Adaptive Layout
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(24.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
      ) {
        // Left Column: Header & Large Timer Display
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
          modifier = Modifier.weight(1f)
        ) {
          StopwatchHeader(status = state.status)
          Spacer(modifier = Modifier.height(16.dp))
          TimerClockFace(
            state = state,
            dialSize = 260.dp
          )
        }

        // Right Column: Four Action Buttons
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
          modifier = Modifier
            .weight(1f)
            .widthIn(max = 400.dp)
        ) {
          ActionControlsGrid(
            state = state,
            onStart = onStart,
            onPause = onPause,
            onResume = onResume,
            onReset = onReset
          )
        }
      }
    } else {
      // Portrait Layout for Mobile / Standard Screen
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
      ) {
        // Top Header
        StopwatchHeader(status = state.status)

        // Center Large Chronometer Display
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
        ) {
          TimerClockFace(
            state = state,
            dialSize = 300.dp
          )
        }

        // Bottom Four Buttons Grid
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 440.dp)
            .padding(bottom = 12.dp),
          contentAlignment = Alignment.Center
        ) {
          ActionControlsGrid(
            state = state,
            onStart = onStart,
            onPause = onPause,
            onResume = onResume,
            onReset = onReset
          )
        }
      }
    }
  }
}

/**
 * Top App Bar Header with Title and Current Status Badge.
 */
@Composable
fun StopwatchHeader(
  status: StopwatchStatus,
  modifier: Modifier = Modifier
) {
  Row(
    modifier = modifier
      .fillMaxWidth()
      .padding(vertical = 8.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Box(
        modifier = Modifier
          .size(36.dp)
          .clip(CircleShape)
          .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = Icons.Default.Timer,
          contentDescription = "Stopwatch Icon",
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(20.dp)
        )
      }
      Spacer(modifier = Modifier.width(10.dp))
      Text(
        text = "Stopwatch",
        style = MaterialTheme.typography.titleLarge.copy(
          fontWeight = FontWeight.Bold,
          letterSpacing = 0.5.sp
        ),
        color = MaterialTheme.colorScheme.onBackground
      )
    }

    // Status Badge
    val statusColor by animateColorAsState(
      targetValue = when (status) {
        StopwatchStatus.IDLE -> MaterialTheme.colorScheme.onSurfaceVariant
        StopwatchStatus.RUNNING -> ActionStart
        StopwatchStatus.PAUSED -> ActionPause
      },
      label = "statusColor"
    )

    Surface(
      shape = RoundedCornerShape(20.dp),
      color = statusColor.copy(alpha = 0.15f),
      border = androidx.compose.foundation.BorderStroke(1.dp, statusColor.copy(alpha = 0.4f)),
      modifier = Modifier.testTag("stopwatch_status")
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Box(
          modifier = Modifier
            .size(8.dp)
            .clip(CircleShape)
            .background(statusColor)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = status.name,
          style = MaterialTheme.typography.labelMedium.copy(
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
          ),
          color = statusColor
        )
      }
    }
  }
}

/**
 * Large Circular Chronometer Face with HH:MM:SS Time Display in the center.
 */
@Composable
fun TimerClockFace(
  state: StopwatchState,
  dialSize: Dp,
  modifier: Modifier = Modifier
) {
  val infiniteTransition = rememberInfiniteTransition(label = "ring_pulse")
  val pulseProgress by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 360f,
    animationSpec = infiniteRepeatable(
      animation = tween(2000, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "pulse_angle"
  )

  val activeColor = when (state.status) {
    StopwatchStatus.IDLE -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
    StopwatchStatus.RUNNING -> ActionStart
    StopwatchStatus.PAUSED -> ActionPause
  }

  val baseRingColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)

  Box(
    contentAlignment = Alignment.Center,
    modifier = modifier.size(dialSize)
  ) {
    // Canvas Background Rings & Rotating Tick Indicator
    Canvas(modifier = Modifier.fillMaxSize()) {
      val strokeWidth = 8.dp.toPx()
      val padding = strokeWidth / 2
      val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)

      // Base background circle
      drawArc(
        color = baseRingColor,
        startAngle = 0f,
        sweepAngle = 360f,
        useCenter = false,
        topLeft = Offset(padding, padding),
        size = arcSize,
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
      )

      // Active indicator arc
      if (state.status == StopwatchStatus.RUNNING) {
        // Dynamic continuous sweep based on seconds & centiseconds
        val secondsSweep = ((state.seconds * 1000 + state.centiseconds * 10) % 60000) / 60000f * 360f
        drawArc(
          brush = Brush.sweepGradient(
            colors = listOf(
              ActionStart.copy(alpha = 0.2f),
              ActionStart,
              ActionStart
            )
          ),
          startAngle = -90f,
          sweepAngle = secondsSweep.coerceAtLeast(4f),
          useCenter = false,
          topLeft = Offset(padding, padding),
          size = arcSize,
          style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )
      } else if (state.status == StopwatchStatus.PAUSED) {
        val secondsSweep = (state.seconds / 60f) * 360f
        drawArc(
          color = ActionPause,
          startAngle = -90f,
          sweepAngle = secondsSweep.coerceAtLeast(10f),
          useCenter = false,
          topLeft = Offset(padding, padding),
          size = arcSize,
          style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )
      }
    }

    // Dial Interior Card
    Card(
      shape = CircleShape,
      colors = CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surface
      ),
      elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
      modifier = Modifier
        .size(dialSize - 32.dp)
        .border(
          width = 1.dp,
          color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f),
          shape = CircleShape
        )
    ) {
      Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
      ) {
        // Label above digits
        Text(
          text = "ELAPSED TIME",
          style = MaterialTheme.typography.labelSmall.copy(
            letterSpacing = 2.sp,
            fontWeight = FontWeight.SemiBold
          ),
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Large HH:MM:SS Digital Time Display
        Text(
          text = state.formattedTime,
          style = MaterialTheme.typography.headlineLarge.copy(
            fontSize = 40.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            fontFamily = FontFamily.Monospace
          ),
          color = MaterialTheme.colorScheme.onSurface,
          textAlign = TextAlign.Center,
          modifier = Modifier.testTag("timer_display")
        )

        // Centiseconds sub-display
        Text(
          text = state.formattedCentiseconds,
          style = MaterialTheme.typography.titleMedium.copy(
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = FontFamily.Monospace
          ),
          color = activeColor
        )
      }
    }
  }
}

/**
 * 2x2 Grid / Row hosting the four core buttons: Start, Pause, Resume, Reset.
 */
@Composable
fun ActionControlsGrid(
  state: StopwatchState,
  onStart: () -> Unit,
  onPause: () -> Unit,
  onResume: () -> Unit,
  onReset: () -> Unit,
  modifier: Modifier = Modifier
) {
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    // Row 1: Start and Pause
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      StopwatchButton(
        text = "Start",
        icon = Icons.Default.PlayArrow,
        color = ActionStart,
        containerColor = ActionStartContainer,
        enabled = state.isStartEnabled,
        onClick = onStart,
        testTag = "start_button",
        modifier = Modifier.weight(1f)
      )

      StopwatchButton(
        text = "Pause",
        icon = Icons.Default.Pause,
        color = ActionPause,
        containerColor = ActionPauseContainer,
        enabled = state.isPauseEnabled,
        onClick = onPause,
        testTag = "pause_button",
        modifier = Modifier.weight(1f)
      )
    }

    // Row 2: Resume and Reset
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      StopwatchButton(
        text = "Resume",
        icon = Icons.Default.PlayArrow,
        color = ActionResume,
        containerColor = ActionResumeContainer,
        enabled = state.isResumeEnabled,
        onClick = onResume,
        testTag = "resume_button",
        modifier = Modifier.weight(1f)
      )

      StopwatchButton(
        text = "Reset",
        icon = Icons.Default.Refresh,
        color = ActionReset,
        containerColor = ActionResetContainer,
        enabled = state.isResetEnabled,
        onClick = onReset,
        testTag = "reset_button",
        modifier = Modifier.weight(1f)
      )
    }
  }
}

/**
 * Reusable stylized Action Button with accessible 48dp+ touch target, clear icons, and active state feedback.
 */
@Composable
fun StopwatchButton(
  text: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  color: Color,
  containerColor: Color,
  enabled: Boolean,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier
) {
  val buttonBg = if (enabled) color else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
  val contentColor = if (enabled) Color.White else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)

  Button(
    onClick = onClick,
    enabled = enabled,
    shape = RoundedCornerShape(16.dp),
    colors = ButtonDefaults.buttonColors(
      containerColor = buttonBg,
      contentColor = contentColor,
      disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
      disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
    ),
    elevation = ButtonDefaults.buttonElevation(
      defaultElevation = if (enabled) 3.dp else 0.dp,
      pressedElevation = 6.dp
    ),
    modifier = modifier
      .height(56.dp)
      .testTag(testTag)
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center
    ) {
      Icon(
        imageVector = icon,
        contentDescription = text,
        modifier = Modifier.size(22.dp)
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = text,
        style = MaterialTheme.typography.titleMedium.copy(
          fontWeight = FontWeight.Bold,
          letterSpacing = 0.5.sp
        )
      )
    }
  }
}

@Preview(showBackground = true)
@Composable
fun StopwatchScreenPreview() {
  MyApplicationTheme(darkTheme = true) {
    StopwatchScreen(
      state = StopwatchState(
        elapsedTimeMs = 3723450L, // 01:02:03.45
        status = StopwatchStatus.RUNNING
      ),
      onStart = {},
      onPause = {},
      onResume = {},
      onReset = {}
    )
  }
}
