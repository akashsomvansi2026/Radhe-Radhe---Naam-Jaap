package com.skysoftsolutions.localaiapp.core.designsystem.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.skysoftsolutions.localaiapp.R
import com.skysoftsolutions.localaiapp.core.designsystem.DevotionalPalette
import com.skysoftsolutions.localaiapp.core.designsystem.RadheTheme
import java.text.NumberFormat
import java.util.Locale

@Composable
fun GoldenGradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingPainter: Painter? = null,
    showTrailingChevron: Boolean = true,
    enabled: Boolean = true
) {
    val colors = RadheTheme.colors
    val shape = RoundedCornerShape(30.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .shadow(elevation = 8.dp, shape = shape, clip = false)
            .clip(shape)
            .background(colors.buttonGradient)
            .border(
                width = 1.6.dp,
                brush = colors.goldButtonGradient,
                shape = shape
            )
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .alpha(if (enabled) 1f else 0.5f)
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (leadingPainter != null) {
                Icon(
                    painter = leadingPainter,
                    contentDescription = null,
                    tint = DevotionalPalette.DivineGold,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (showTrailingChevron) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = DevotionalPalette.DivineGoldLight,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun MaharajHeroCard(
    message: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    portraitRes: Int = R.drawable.maharaj_dashboard,
    portraitOnRight: Boolean = true
) {
    val infiniteTransition = rememberInfiniteTransition(label = "halo_pulse")
    val haloRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 48000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "halo_rotation"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (!portraitOnRight) {
                MaharajPortraitWithHalo(
                    portraitRes = portraitRes,
                    haloRotation = haloRotation,
                    modifier = Modifier.weight(0.48f)
                )
                Spacer(modifier = Modifier.width(10.dp))
                DevotionalQuoteBlock(
                    message = message,
                    subtitle = subtitle,
                    modifier = Modifier.weight(0.52f)
                )
            } else {
                DevotionalQuoteBlock(
                    message = message,
                    subtitle = subtitle,
                    modifier = Modifier.weight(0.52f)
                )
                Spacer(modifier = Modifier.width(10.dp))
                MaharajPortraitWithHalo(
                    portraitRes = portraitRes,
                    haloRotation = haloRotation,
                    modifier = Modifier.weight(0.48f)
                )
            }
        }
    }
}

@Composable
private fun MaharajPortraitWithHalo(
    portraitRes: Int,
    haloRotation: Float,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.height(175.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Image(
            painter = painterResource(id = R.drawable.divine_halo),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(164.dp)
                .align(Alignment.Center)
                .rotate(haloRotation)
                .alpha(0.68f)
        )
        Image(
            painter = painterResource(id = portraitRes),
            contentDescription = "Shri Premanand Ji Maharaj devotional artwork",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .height(168.dp)
                .clip(RoundedCornerShape(20.dp))
                .border(
                    width = 1.5.dp,
                    color = DevotionalPalette.DivineGold.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(20.dp)
                )
        )
    }
}

@Composable
private fun DevotionalQuoteBlock(
    message: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Color.Black.copy(alpha = 0.18f))
            .border(
                1.dp,
                DevotionalPalette.DivineGold.copy(alpha = 0.35f),
                RoundedCornerShape(18.dp)
            )
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "“$message”",
            style = MaterialTheme.typography.bodyLarge.copy(
                color = DevotionalPalette.SoftCream,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 23.sp
            ),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        LotusDivider(modifier = Modifier.fillMaxWidth(0.75f))
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelMedium.copy(
                color = DevotionalPalette.DivineGoldLight,
                fontStyle = FontStyle.Italic
            ),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun SadhanaStatCard(
    label: String,
    value: String,
    iconPainter: Painter? = null,
    iconVector: ImageVector? = null,
    iconTint: Color = RadheTheme.colors.accentRose,
    modifier: Modifier = Modifier
) {
    val colors = RadheTheme.colors
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = colors.cardSurface,
        border = BorderStroke(1.dp, colors.cardBorder),
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (iconPainter != null) {
                Icon(
                    painter = iconPainter,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(24.dp)
                )
            } else if (iconVector != null) {
                Icon(
                    imageVector = iconVector,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(color = colors.textSecondary),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SankalpProgressCard(
    todayCount: Long,
    dailyGoal: Long,
    onEditGoalClick: () -> Unit,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val colors = RadheTheme.colors
    val numberFmt = NumberFormat.getIntegerInstance(Locale.getDefault())
    val safeGoal = dailyGoal.coerceAtLeast(1L)
    val rawProgress = (todayCount.toFloat() / safeGoal.toFloat()).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
        label = "sankalp_progress"
    )
    val percent = ((todayCount.toDouble() / safeGoal.toDouble()) * 100.0).toInt().coerceIn(0, 100)
    val isComplete = todayCount >= safeGoal
    val malasTarget = (safeGoal / 108L).coerceAtLeast(1L)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(22.dp),
        color = colors.cardSurface,
        border = BorderStroke(1.2.dp, colors.cardBorder),
        shadowElevation = 6.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_sankalp),
                        contentDescription = null,
                        tint = colors.accentRose,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(id = R.string.daily_sankalp_card_title),
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = colors.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .clickable(role = Role.Button, onClick = onEditGoalClick),
                    shape = RoundedCornerShape(20.dp),
                    color = colors.cardElevated,
                    border = BorderStroke(1.dp, colors.cardBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = null,
                            tint = colors.accentRose,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(id = R.string.edit_goal),
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = colors.textPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = numberFmt.format(todayCount),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            color = colors.accentRose,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = " / ${numberFmt.format(safeGoal)}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = colors.textSecondary
                        ),
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }

                AnimatedVisibility(visible = isComplete) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = DevotionalPalette.PrimaryRose
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = DevotionalPalette.DivineGold,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(id = R.string.sankalp_complete_badge),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(CircleShape)
                    .background(colors.cardBorder.copy(alpha = 0.45f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress)
                        .height(10.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    DevotionalPalette.DeepPurple,
                                    DevotionalPalette.PrimaryRose,
                                    DevotionalPalette.DivineGold
                                )
                            )
                        )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "$malasTarget Mala (${numberFmt.format(safeGoal)})",
                    style = MaterialTheme.typography.labelMedium.copy(color = colors.textSecondary)
                )
                Text(
                    text = "$percent%",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = colors.accentRose,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}

@Composable
fun DevotionalFeatureCard(
    title: String,
    iconPainter: Painter? = null,
    iconVector: ImageVector? = null,
    iconTint: Color = RadheTheme.colors.accentRose,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RadheTheme.colors
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(role = Role.Button, onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = colors.cardSurface,
        border = BorderStroke(1.dp, colors.cardBorder),
        shadowElevation = 3.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(colors.lotusPink.copy(alpha = if (colors.isDark) 0.14f else 0.35f)),
                contentAlignment = Alignment.Center
            ) {
                if (iconPainter != null) {
                    Icon(
                        painter = iconPainter,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(22.dp)
                    )
                } else if (iconVector != null) {
                    Icon(
                        imageVector = iconVector,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = colors.textPrimary,
                    fontWeight = FontWeight.SemiBold
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun LotusDivider(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(Color.Transparent, DevotionalPalette.DivineGold)
                    )
                )
        )
        Image(
            painter = painterResource(id = R.drawable.lotus),
            contentDescription = null,
            modifier = Modifier
                .padding(horizontal = 8.dp)
                .size(20.dp)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(DevotionalPalette.DivineGold, Color.Transparent)
                    )
                )
        )
    }
}
