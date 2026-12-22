package com.junkfood.seal.ui.component

import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.runtime.getValue
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.junkfood.seal.ui.common.intState
import com.junkfood.seal.ui.common.stringState
import com.junkfood.seal.util.GLASS_BLUR_DP
import com.junkfood.seal.util.GLASS_WALLPAPER_PATH
import java.io.File
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.junkfood.seal.R
import com.junkfood.seal.ui.common.LocalDarkTheme

/**
 * Ambient soft-mesh backdrop so frosted glass cards and bottom bar have rich depth and color
 * bleeding through without overwhelming readability.
 */
@Composable
fun AmbientGlassBackdrop(modifier: Modifier = Modifier) {
    val isDark = LocalDarkTheme.current.isDarkTheme()
    val baseBg = MaterialTheme.colorScheme.background
    val primary = MaterialTheme.colorScheme.primary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val secondary = MaterialTheme.colorScheme.secondary
    val wallpaperPath by GLASS_WALLPAPER_PATH.stringState
    val blurDp by GLASS_BLUR_DP.intState

    val wallpaperFile =
        if (wallpaperPath.isNotBlank()) File(wallpaperPath).takeIf { it.exists() } else null

    if (wallpaperFile != null) {
        Box(modifier = modifier.fillMaxSize().background(baseBg)) {
            AsyncImage(
                model = wallpaperFile,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier =
                    Modifier.fillMaxSize().let {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurDp > 0) {
                            it.blur(
                                radius = blurDp.coerceIn(0, 40).dp,
                                edgeTreatment = BlurredEdgeTreatment.Rectangle,
                            )
                        } else {
                            it
                        }
                    },
            )
            Box(
                modifier =
                    Modifier.fillMaxSize()
                        .background(
                            if (isDark) Color.Black.copy(alpha = 0.42f)
                            else Color.White.copy(alpha = 0.16f)
                        )
            )
        }
        return
    }

    Canvas(modifier = modifier.fillMaxSize().background(baseBg)) {
        val alphaTop = if (isDark) 0.22f else 0.16f
        val alphaMid = if (isDark) 0.16f else 0.12f
        val alphaBot = if (isDark) 0.20f else 0.15f

        drawCircle(
            brush =
                Brush.radialGradient(
                    colors = listOf(primary.copy(alpha = alphaTop), Color.Transparent),
                    center = Offset(size.width * 0.15f, size.height * 0.12f),
                    radius = size.maxDimension * 0.55f,
                ),
            radius = size.maxDimension * 0.55f,
            center = Offset(size.width * 0.15f, size.height * 0.12f),
        )

        drawCircle(
            brush =
                Brush.radialGradient(
                    colors = listOf(tertiary.copy(alpha = alphaMid), Color.Transparent),
                    center = Offset(size.width * 0.88f, size.height * 0.42f),
                    radius = size.maxDimension * 0.50f,
                ),
            radius = size.maxDimension * 0.50f,
            center = Offset(size.width * 0.88f, size.height * 0.42f),
        )

        drawCircle(
            brush =
                Brush.radialGradient(
                    colors = listOf(secondary.copy(alpha = alphaBot), Color.Transparent),
                    center = Offset(size.width * 0.30f, size.height * 0.86f),
                    radius = size.maxDimension * 0.58f,
                ),
            radius = size.maxDimension * 0.58f,
            center = Offset(size.width * 0.30f, size.height * 0.86f),
        )
    }
}

/**
 * Pure stroke-free glassmorphism surface: layered soft shadow + translucent tint + subtle
 * top-down specular highlight. No borders or strokes.
 */
fun Modifier.glassSurface(
    shape: Shape = RoundedCornerShape(24.dp),
    elevation: Dp = 12.dp,
    tintAlpha: Float? = null,
): Modifier = composed {
    val isDark = LocalDarkTheme.current.isDarkTheme()
    val resolvedAlpha = tintAlpha ?: if (isDark) 0.56f else 0.70f
    val tint =
        if (isDark) {
            MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = resolvedAlpha)
        } else {
            Color.White.copy(alpha = resolvedAlpha)
        }
    val sheen =
        if (isDark) {
            Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = 0.10f),
                    Color.White.copy(alpha = 0.02f),
                    Color.Black.copy(alpha = 0.06f),
                )
            )
        } else {
            Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = 0.55f),
                    Color.White.copy(alpha = 0.15f),
                    Color.White.copy(alpha = 0.30f),
                )
            )
        }

    this.shadow(
            elevation = elevation,
            shape = shape,
            ambientColor = Color.Black.copy(alpha = if (isDark) 0.45f else 0.18f),
            spotColor = Color.Black.copy(alpha = if (isDark) 0.45f else 0.18f),
        )
        .clip(shape)
        .background(tint)
        .background(sheen)
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    elevation: Dp = 12.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier = modifier.glassSurface(shape = shape, elevation = elevation)) { content() }
}

/**
 * Peace-of-mind error banner shown directly on failed download cards so users immediately see
 * what went wrong and can retry or copy the error without digging through menus.
 */
@Composable
fun GlassErrorBanner(
    errorMessage: String,
    onRetry: () -> Unit,
    onCopyError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = LocalDarkTheme.current.isDarkTheme()
    val errorBg =
        MaterialTheme.colorScheme.errorContainer.copy(alpha = if (isDark) 0.65f else 0.78f)
    val errorFg = MaterialTheme.colorScheme.onErrorContainer
    val shape = RoundedCornerShape(16.dp)

    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 6.dp,
                    shape = shape,
                    ambientColor = MaterialTheme.colorScheme.error.copy(alpha = 0.25f),
                    spotColor = MaterialTheme.colorScheme.error.copy(alpha = 0.25f),
                )
                .clip(shape)
                .background(errorBg)
                .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = errorFg,
                modifier = Modifier.size(16.dp).padding(top = 1.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = errorMessage.ifBlank { stringResource(R.string.status_error) },
                style = MaterialTheme.typography.bodySmall,
                color = errorFg,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GlassActionChip(
                icon = Icons.Rounded.ContentCopy,
                label = stringResource(R.string.copy_error_report),
                containerColor = errorFg.copy(alpha = 0.12f),
                contentColor = errorFg,
                onClick = onCopyError,
            )
            Spacer(Modifier.width(8.dp))
            GlassActionChip(
                icon = Icons.Rounded.Refresh,
                label = stringResource(R.string.restart),
                containerColor = MaterialTheme.colorScheme.error,
                contentColor = MaterialTheme.colorScheme.onError,
                onClick = onRetry,
            )
        }
    }
}

@Composable
private fun GlassActionChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier.clip(CircleShape)
                .background(containerColor)
                .clickable(onClick = onClick)
                .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(14.dp),
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = contentColor,
        )
    }
}

/**
 * Frosted glass floating action button (no stroke, soft layered shadow, translucent glass).
 */
@Composable
fun GlassFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    content: @Composable () -> Unit,
) {
    val isDark = LocalDarkTheme.current.isDarkTheme()
    val tint =
        if (isDark) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.58f)
        } else {
            Color.White.copy(alpha = 0.78f)
        }
    val sheen =
        if (isDark) {
            Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = 0.16f),
                    Color.White.copy(alpha = 0.03f),
                )
            )
        } else {
            Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = 0.70f),
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                )
            )
        }

    Box(
        modifier =
            modifier
                .size(60.dp)
                .shadow(
                    elevation = 16.dp,
                    shape = shape,
                    ambientColor = Color.Black.copy(alpha = if (isDark) 0.50f else 0.22f),
                    spotColor = Color.Black.copy(alpha = if (isDark) 0.50f else 0.22f),
                )
                .clip(shape)
                .background(tint)
                .background(sheen)
                .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.material3.LocalContentColor provides
                if (isDark) Color.White else MaterialTheme.colorScheme.primary
        ) {
            content()
        }
    }
}

/**
 * Primary frosted glass pill button (no stroke, soft shadow, translucent primary tint).
 */
@Composable
fun GlassPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    enabled: Boolean = true,
) {
    val primary = MaterialTheme.colorScheme.primary
    val bgAlpha = if (enabled) 0.86f else 0.35f
    Row(
        modifier =
            modifier
                .shadow(
                    elevation = if (enabled) 12.dp else 2.dp,
                    shape = CircleShape,
                    ambientColor = primary.copy(alpha = 0.40f),
                    spotColor = primary.copy(alpha = 0.40f),
                )
                .clip(CircleShape)
                .background(primary.copy(alpha = bgAlpha))
                .clickable(enabled = enabled, onClick = onClick)
                .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary.copy(alpha = if (enabled) 1f else 0.6f),
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = if (enabled) 1f else 0.6f),
        )
    }
}

/**
 * Secondary neutral frosted glass pill button (no stroke, soft shadow).
 */
@Composable
fun GlassSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
) {
    Row(
        modifier =
            modifier
                .glassSurface(shape = CircleShape, elevation = 8.dp)
                .clickable(onClick = onClick)
                .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

/**
 * Recessed stroke-free frosted glass text field.
 */
@Composable
fun GlassTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    maxLines: Int = 3,
    trailingIcon: (@Composable () -> Unit)? = null,
) {
    val isDark = LocalDarkTheme.current.isDarkTheme()
    val container =
        if (isDark) {
            Color.White.copy(alpha = 0.08f)
        } else {
            Color.Black.copy(alpha = 0.05f)
        }
    val shape = RoundedCornerShape(18.dp)
    androidx.compose.material3.TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.clip(shape),
        label = { Text(label) },
        maxLines = maxLines,
        trailingIcon = trailingIcon,
        shape = shape,
        colors =
            androidx.compose.material3.TextFieldDefaults.colors(
                focusedContainerColor = container,
                unfocusedContainerColor = container,
                disabledContainerColor = container,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,
            ),
    )
}
