package com.skysoftsolutions.localaiapp.core.designsystem.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.skysoftsolutions.localaiapp.R
import com.skysoftsolutions.localaiapp.core.designsystem.DevotionalPalette
import com.skysoftsolutions.localaiapp.core.designsystem.RadheTheme
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun DigitalMalaCounter(
    currentBeadCount: Int,
    malaUnit: Int = 108,
    justCompletedMala: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = RadheTheme.colors
    val progressFraction = (currentBeadCount.toFloat() / malaUnit.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val animatedSweep by animateFloatAsState(
        targetValue = progressFraction * 360f,
        animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
        label = "mala_sweep"
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(236.dp),
            contentAlignment = Alignment.Center
        ) {
            // Subtle golden glow behind mala
            Box(
                modifier = Modifier
                    .size(214.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                DevotionalPalette.DivineGold.copy(alpha = 0.25f),
                                Color.Transparent
                            )
                        )
                    )
            )

            // Artwork ring of 108 beads
            Image(
                painter = painterResource(id = R.drawable.mala_ring),
                contentDescription = null,
                modifier = Modifier.size(232.dp)
            )

            // Inner cream medallion
            Surface(
                modifier = Modifier.size(182.dp),
                shape = CircleShape,
                color = colors.cardSurface,
                border = BorderStroke(2.dp, DevotionalPalette.DivineGold.copy(alpha = 0.7f)),
                shadowElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.lotus),
                        contentDescription = null,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(id = R.string.app_title_hindi),
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = colors.accentRose,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = currentBeadCount.toString(),
                        style = MaterialTheme.typography.displayLarge.copy(
                            color = colors.textPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 46.sp
                        )
                    )
                    Text(
                        text = "/ $malaUnit",
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = colors.textSecondary
                        )
                    )
                }
            }

            // Progress arc + active bead indicator along the mala track
            Canvas(modifier = Modifier.size(216.dp)) {
                val strokeWidth = 4.dp.toPx()
                val radius = (size.minDimension - strokeWidth) / 2f
                val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
                val arcSize = Size(radius * 2f, radius * 2f)

                drawArc(
                    color = DevotionalPalette.DivineGold.copy(alpha = 0.22f),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth)
                )

                if (animatedSweep > 0f) {
                    drawArc(
                        brush = Brush.sweepGradient(
                            listOf(
                                DevotionalPalette.DivineGold,
                                DevotionalPalette.MagentaAccent,
                                DevotionalPalette.DivineGold
                            )
                        ),
                        startAngle = -90f,
                        sweepAngle = animatedSweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )

                    val angleRad = Math.toRadians((-90f + animatedSweep).toDouble())
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val dotCenter = Offset(
                        x = center.x + (radius * cos(angleRad)).toFloat(),
                        y = center.y + (radius * sin(angleRad)).toFloat()
                    )
                    drawCircle(
                        color = DevotionalPalette.DivineGold,
                        radius = 6.dp.toPx(),
                        center = dotCenter
                    )
                    drawCircle(
                        color = DevotionalPalette.PrimaryRose,
                        radius = 3.dp.toPx(),
                        center = dotCenter
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        AnimatedVisibility(
            visible = justCompletedMala,
            enter = fadeIn() + scaleIn(initialScale = 0.85f),
            exit = fadeOut()
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = colors.goldSoft,
                border = BorderStroke(1.dp, DevotionalPalette.DivineGold)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = DevotionalPalette.PrimaryRose,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(id = R.string.jaap_mala_complete),
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = DevotionalPalette.PrimaryText,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun JaapTapButton(
    label: String,
    onTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.93f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 500f),
        label = "jaap_button_scale"
    )

    Box(
        modifier = modifier
            .size(144.dp)
            .scale(scale)
            .shadow(elevation = 14.dp, shape = CircleShape)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        DevotionalPalette.MagentaAccent,
                        DevotionalPalette.PrimaryRose,
                        DevotionalPalette.DeepPurple
                    )
                )
            )
            .border(
                width = 3.dp,
                brush = Brush.linearGradient(
                    listOf(
                        DevotionalPalette.DivineGoldLight,
                        DevotionalPalette.DivineGold,
                        DevotionalPalette.DivineGoldDark
                    )
                ),
                shape = CircleShape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = DevotionalPalette.DivineGoldLight),
                role = Role.Button,
                onClick = onTap
            )
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(12.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.TouchApp,
                contentDescription = null,
                tint = DevotionalPalette.DivineGoldLight,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 20.sp
                ),
                textAlign = TextAlign.Center
            )
        }
    }
}

data class DailyChartBar(
    val label: String,
    val count: Long,
    val goal: Long
)

@Composable
fun DailyProgressChart(
    bars: List<DailyChartBar>,
    modifier: Modifier = Modifier
) {
    val colors = RadheTheme.colors
    if (bars.isEmpty()) return

    val maxCount = maxOf(
        bars.maxOfOrNull { maxOf(it.count, it.goal) } ?: 108L,
        108L
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp)
                .padding(horizontal = 4.dp)
        ) {
            val barCount = bars.size
            val slotWidth = size.width / barCount
            val barWidth = (slotWidth * 0.46f).coerceIn(8.dp.toPx(), 26.dp.toPx())
            val chartHeight = size.height - 8.dp.toPx()

            // Subtle baseline
            drawLine(
                color = colors.cardBorder,
                start = Offset(0f, chartHeight),
                end = Offset(size.width, chartHeight),
                strokeWidth = 1.dp.toPx()
            )

            bars.forEachIndexed { index, bar ->
                val x = index * slotWidth + (slotWidth - barWidth) / 2f
                val ratio = (bar.count.toFloat() / maxCount.toFloat()).coerceIn(0f, 1f)
                val barHeight = (chartHeight * ratio).coerceAtLeast(if (bar.count > 0) 6.dp.toPx() else 2.dp.toPx())
                val top = chartHeight - barHeight

                val barBrush = if (bar.count >= bar.goal && bar.goal > 0) {
                    Brush.verticalGradient(
                        listOf(DevotionalPalette.DivineGold, DevotionalPalette.PrimaryRose)
                    )
                } else {
                    Brush.verticalGradient(
                        listOf(DevotionalPalette.MagentaAccent, DevotionalPalette.DeepPurple)
                    )
                }

                drawRoundRect(
                    brush = barBrush,
                    topLeft = Offset(x, top),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            bars.forEach { bar ->
                Text(
                    text = bar.label,
                    style = MaterialTheme.typography.labelSmall.copy(color = colors.textSecondary),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                    maxLines = 1
                )
            }
        }
    }
}
