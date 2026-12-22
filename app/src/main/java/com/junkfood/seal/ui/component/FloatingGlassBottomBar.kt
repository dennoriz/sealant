package com.junkfood.seal.ui.component

import android.os.Build
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Subscriptions
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Subscriptions
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.junkfood.seal.R
import com.junkfood.seal.ui.common.HapticFeedback.slightHapticFeedback
import com.junkfood.seal.ui.common.LocalDarkTheme
import com.junkfood.seal.ui.common.Route
import com.junkfood.seal.ui.common.intState
import com.junkfood.seal.util.GLASS_BLUR_DP

data class GlassNavItem(
    val route: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val contentDescriptionRes: Int,
)

private val DefaultGlassNavItems =
    listOf(
        GlassNavItem(
            route = Route.HOME,
            selectedIcon = Icons.Filled.Download,
            unselectedIcon = Icons.Outlined.Download,
            contentDescriptionRes = R.string.download_queue,
        ),
        GlassNavItem(
            route = Route.DOWNLOADS,
            selectedIcon = Icons.Filled.Subscriptions,
            unselectedIcon = Icons.Outlined.Subscriptions,
            contentDescriptionRes = R.string.downloads_history,
        ),
        GlassNavItem(
            route = Route.TASK_LIST,
            selectedIcon = Icons.Filled.Terminal,
            unselectedIcon = Icons.Outlined.Terminal,
            contentDescriptionRes = R.string.custom_command,
        ),
        GlassNavItem(
            route = Route.SETTINGS_PAGE,
            selectedIcon = Icons.Filled.Settings,
            unselectedIcon = Icons.Outlined.Settings,
            contentDescriptionRes = R.string.settings,
        ),
    )

@Composable
fun FloatingGlassBottomBar(
    currentRoute: String?,
    onNavigateToRoute: (String) -> Unit,
    backdropLayer: GraphicsLayer? = null,
    modifier: Modifier = Modifier,
    items: List<GlassNavItem> = DefaultGlassNavItems,
) {
    val view = LocalView.current
    val isDark = LocalDarkTheme.current.isDarkTheme()
    val blurDp by GLASS_BLUR_DP.intState
    val selectedIndex = items.indexOfFirst { it.route == currentRoute }.coerceAtLeast(0)
    var barPositionInRoot by remember { mutableStateOf(Offset.Zero) }

    val glassTint =
        if (isDark) {
            MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.42f)
        } else {
            Color.White.copy(alpha = 0.38f)
        }

    val specularBrush =
        if (isDark) {
            Brush.verticalGradient(
                colors =
                    listOf(
                        Color.White.copy(alpha = 0.12f),
                        Color.White.copy(alpha = 0.02f),
                        Color.Black.copy(alpha = 0.08f),
                    )
            )
        } else {
            Brush.verticalGradient(
                colors =
                    listOf(
                        Color.White.copy(alpha = 0.26f),
                        Color.White.copy(alpha = 0.05f),
                        Color.White.copy(alpha = 0.14f),
                    )
            )
        }

    val pillColor =
        if (isDark) {
            Color.White.copy(alpha = 0.15f)
        } else {
            Color.Black.copy(alpha = 0.08f)
        }

    val activeIconColor =
        if (isDark) Color.White else Color(0xFF111114)
    val inactiveIconColor =
        if (isDark) Color.White.copy(alpha = 0.68f) else Color(0xFF111114).copy(alpha = 0.60f)

    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier =
                Modifier.widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .height(64.dp)
                    .onGloballyPositioned { coordinates ->
                        barPositionInRoot = coordinates.positionInRoot()
                    }
                    .shadow(
                        elevation = 18.dp,
                        shape = CircleShape,
                        ambientColor = Color.Black.copy(alpha = 0.28f),
                        spotColor = Color.Black.copy(alpha = 0.28f),
                    )
                    .clip(CircleShape)
        ) {
            // Live frosted backdrop blur layer (Android 12+ RenderEffect via Modifier.blur)
            if (backdropLayer != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurDp > 0) {
                Box(
                    modifier =
                        Modifier.fillMaxSize()
                            .blur(
                                radius = blurDp.coerceIn(4, 40).dp,
                                edgeTreatment = BlurredEdgeTreatment.Rectangle,
                            )
                            .drawWithContent {
                                translate(
                                    left = -barPositionInRoot.x,
                                    top = -barPositionInRoot.y,
                                ) {
                                    drawLayer(backdropLayer)
                                }
                            }
                )
            }

            // Frosted glass tint + specular sheen (pure shadow + blur, zero strokes/borders)
            Box(
                modifier =
                    Modifier.fillMaxSize()
                        .background(glassTint)
                        .background(specularBrush)
                        .padding(horizontal = 6.dp, vertical = 6.dp)
            ) {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val itemWidth = maxWidth / items.size
                    val indicatorOffset by
                        animateDpAsState(
                            targetValue = itemWidth * selectedIndex,
                            animationSpec =
                                spring(
                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                    stiffness = Spring.StiffnessMediumLow,
                                ),
                            label = "glass_pill_offset",
                        )

                    // Sliding active frosted pill indicator (no border)
                    Box(
                        modifier =
                            Modifier.offset(x = indicatorOffset)
                                .width(itemWidth)
                                .fillMaxHeight()
                                .shadow(
                                    elevation = 4.dp,
                                    shape = CircleShape,
                                    ambientColor = Color.Black.copy(alpha = 0.14f),
                                    spotColor = Color.Black.copy(alpha = 0.14f),
                                )
                                .clip(CircleShape)
                                .background(pillColor)
                    )

                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        items.forEachIndexed { index, item ->
                            val selected = index == selectedIndex
                            Box(
                                modifier =
                                    Modifier.weight(1f)
                                        .fillMaxHeight()
                                        .clip(CircleShape)
                                        .clickable(
                                            interactionSource =
                                                remember { MutableInteractionSource() },
                                            indication = null,
                                            role = Role.Tab,
                                            onClick = {
                                                view.slightHapticFeedback()
                                                onNavigateToRoute(item.route)
                                            },
                                        ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector =
                                        if (selected) item.selectedIcon
                                        else item.unselectedIcon,
                                    contentDescription =
                                        stringResource(item.contentDescriptionRes),
                                    tint = if (selected) activeIconColor else inactiveIconColor,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
