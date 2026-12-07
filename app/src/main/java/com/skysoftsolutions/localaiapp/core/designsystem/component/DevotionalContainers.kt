package com.skysoftsolutions.localaiapp.core.designsystem.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.skysoftsolutions.localaiapp.R
import com.skysoftsolutions.localaiapp.core.designsystem.DevotionalPalette
import com.skysoftsolutions.localaiapp.core.designsystem.RadheTheme

@Composable
fun DevotionalBackground(
    modifier: Modifier = Modifier,
    showTempleSilhouette: Boolean = true,
    useHeroTopGradient: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = RadheTheme.colors
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                if (useHeroTopGradient) {
                    colors.screenGradient
                } else {
                    Brush.verticalGradient(
                        listOf(colors.background, colors.background)
                    )
                }
            )
    ) {
        if (showTempleSilhouette) {
            Image(
                painter = painterResource(id = R.drawable.bg_temple),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(170.dp)
                    .alpha(if (colors.isDark) 0.14f else 0.24f)
            )
        }
        content()
    }
}

@Composable
fun DevotionalScaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    snackbarHost: @Composable () -> Unit = {},
    showTempleSilhouette: Boolean = true,
    useHeroTopGradient: Boolean = true,
    content: @Composable (androidx.compose.foundation.layout.PaddingValues) -> Unit
) {
    DevotionalBackground(
        modifier = modifier,
        showTempleSilhouette = showTempleSilhouette,
        useHeroTopGradient = useHeroTopGradient
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = topBar,
            bottomBar = bottomBar,
            snackbarHost = snackbarHost,
            content = content
        )
    }
}

@Composable
fun DevotionalTopBar(
    title: String = stringResource(id = R.string.app_title_hindi),
    subtitle: String? = stringResource(id = R.string.app_subtitle_hindi),
    modifier: Modifier = Modifier,
    onBackClick: (() -> Unit)? = null,
    onMenuClick: (() -> Unit)? = null,
    rightIcon: ImageVector? = Icons.Rounded.Notifications,
    rightIconDescription: String? = null,
    showNotificationBadge: Boolean = false,
    onRightClick: (() -> Unit)? = null,
    trailingContent: (@Composable RowScope.() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        when {
            onBackClick != null -> {
                CircularTopIconButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(id = R.string.back),
                    onClick = onBackClick
                )
            }
            onMenuClick != null -> {
                CircularTopIconButton(
                    icon = Icons.Rounded.Menu,
                    contentDescription = "Menu",
                    onClick = onMenuClick
                )
            }
            else -> {
                Spacer(modifier = Modifier.size(48.dp))
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = DevotionalPalette.DivineGoldLight
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(18.dp)
                            .height(1.dp)
                            .background(DevotionalPalette.DivineGold.copy(alpha = 0.7f))
                    )
                    Text(
                        text = " $subtitle ",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = DevotionalPalette.SoftCream.copy(alpha = 0.92f),
                            letterSpacing = 0.5.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Box(
                        modifier = Modifier
                            .width(18.dp)
                            .height(1.dp)
                            .background(DevotionalPalette.DivineGold.copy(alpha = 0.7f))
                    )
                }
            }
        }

        when {
            trailingContent != null -> {
                Row(verticalAlignment = Alignment.CenterVertically, content = trailingContent)
            }
            rightIcon != null && onRightClick != null -> {
                Box {
                    CircularTopIconButton(
                        icon = rightIcon,
                        contentDescription = rightIconDescription ?: "Action",
                        onClick = onRightClick
                    )
                    if (showNotificationBadge) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = (-4).dp, y = 4.dp)
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(DevotionalPalette.MagentaAccent)
                                .border(1.5.dp, Color.White, CircleShape)
                        )
                    }
                }
            }
            else -> {
                Spacer(modifier = Modifier.size(48.dp))
            }
        }
    }
}

@Composable
fun CircularTopIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        shape = CircleShape,
        color = Color.White.copy(alpha = 0.92f),
        shadowElevation = 4.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = DevotionalPalette.DeepPurple,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

data class DevotionalNavItem(
    val route: String,
    val label: String,
    val iconPainter: Painter? = null,
    val iconVector: ImageVector? = null
)

@Composable
fun DevotionalBottomNavigation(
    items: List<DevotionalNavItem>,
    selectedRoute: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RadheTheme.colors
    Surface(
        modifier = modifier
            .fillMaxWidth(),
        color = colors.navBarContainer,
        shadowElevation = 12.dp,
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                val selected = item.route == selectedRoute
                val pillBg = if (selected) {
                    Brush.verticalGradient(
                        listOf(
                            DevotionalPalette.MagentaAccent,
                            DevotionalPalette.PrimaryRose
                        )
                    )
                } else {
                    Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                }
                val contentTint = if (selected) {
                    Color.White
                } else {
                    DevotionalPalette.SoftCream.copy(alpha = 0.78f)
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(pillBg)
                        .clickable(role = Role.Tab) { onSelect(item.route) }
                        .padding(vertical = 8.dp, horizontal = 4.dp)
                        .semantics { contentDescription = item.label },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    if (item.iconPainter != null) {
                        Icon(
                            painter = item.iconPainter,
                            contentDescription = null,
                            tint = contentTint,
                            modifier = Modifier.size(22.dp)
                        )
                    } else if (item.iconVector != null) {
                        Icon(
                            imageVector = item.iconVector,
                            contentDescription = null,
                            tint = contentTint,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = contentTint,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
