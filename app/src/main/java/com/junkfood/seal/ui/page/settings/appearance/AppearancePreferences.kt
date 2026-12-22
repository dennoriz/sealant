package com.junkfood.seal.ui.page.settings.appearance

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Colorize
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.google.android.material.color.DynamicColors
import com.junkfood.seal.R
import com.junkfood.seal.download.Task
import com.junkfood.seal.ui.common.LocalDarkTheme
import com.junkfood.seal.ui.common.LocalDynamicColorSwitch
import com.junkfood.seal.ui.common.LocalPaletteStyleIndex
import com.junkfood.seal.ui.common.LocalSeedColor
import com.junkfood.seal.ui.common.Route
import com.junkfood.seal.ui.common.intState
import com.junkfood.seal.ui.common.stringState
import com.junkfood.seal.ui.component.AmbientGlassBackdrop
import com.junkfood.seal.ui.component.BackButton
import com.junkfood.seal.ui.component.GlassCard
import com.junkfood.seal.ui.component.glassSurface
import com.junkfood.seal.ui.page.downloadv2.ActionButton
import com.junkfood.seal.ui.page.downloadv2.CardStateIndicator
import com.junkfood.seal.ui.page.downloadv2.VideoCardV2
import com.junkfood.seal.util.DarkThemePreference.Companion.OFF
import com.junkfood.seal.util.DarkThemePreference.Companion.ON
import com.junkfood.seal.util.GLASS_BLUR_DP
import com.junkfood.seal.util.GLASS_WALLPAPER_PATH
import com.junkfood.seal.util.PreferenceUtil
import com.junkfood.seal.util.PreferenceUtil.updateInt
import com.junkfood.seal.util.PreferenceUtil.updateString
import com.junkfood.seal.util.STYLE_MONOCHROME
import com.junkfood.seal.util.STYLE_TONAL_SPOT
import com.junkfood.seal.util.toDisplayName
import io.material.hct.Hct
import java.io.File
import java.util.Locale
import kotlinx.coroutines.Job

private val ColorList =
    ((4..10) + (1..3)).map { it * 35.0 }.map { Color(Hct.from(it, 40.0, 40.0).toInt()) }

private val DrawableList =
    listOf(R.drawable.sample, R.drawable.sample1, R.drawable.sample2, R.drawable.sample3)

private val StyleLabels = listOf("Tonal", "Spritz", "Fruit", "Vibrant")

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AppearancePreferences(onNavigateBack: () -> Unit, onNavigateTo: (String) -> Unit) {
    val context = LocalContext.current
    val scrollBehavior =
        TopAppBarDefaults.exitUntilCollapsedScrollBehavior(
            rememberTopAppBarState(),
            canScroll = { true },
        )

    val index by remember { mutableIntStateOf(DrawableList.indices.random()) }
    val image by remember(index) { mutableIntStateOf(DrawableList[index]) }

    val wallpaperPath by GLASS_WALLPAPER_PATH.stringState
    val blurDp by GLASS_BLUR_DP.intState

    val wallpaperPicker =
        rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) {
                runCatching {
                    val dest = File(context.filesDir, "glass_wallpaper.jpg")
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        dest.outputStream().use { output -> input.copyTo(output) }
                    }
                    GLASS_WALLPAPER_PATH.updateString(dest.absolutePath)
                }
            }
        }

    Box(modifier = Modifier.fillMaxSize()) {
        AmbientGlassBackdrop()
        Scaffold(
            modifier = Modifier.fillMaxSize().nestedScroll(scrollBehavior.nestedScrollConnection),
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onSurface,
            topBar = {
                LargeTopAppBar(
                    title = {
                        Text(modifier = Modifier, text = stringResource(id = R.string.look_and_feel))
                    },
                    colors =
                        TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent,
                            scrolledContainerColor = Color.Transparent,
                        ),
                    navigationIcon = { BackButton(onNavigateBack) },
                    scrollBehavior = scrollBehavior,
                )
            },
        ) { innerPadding ->
            Column(
                modifier =
                    Modifier.fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(innerPadding)
                        .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                val downloadState = Task.DownloadState.Running(Job(), "", 0.8f)
                VideoCardV2(
                    modifier = Modifier.clearAndSetSemantics {},
                    title = stringResource(R.string.video_title_sample_text),
                    uploader = stringResource(R.string.video_creator_sample_text),
                    thumbnailModel = image,
                    stateIndicator = {
                        CardStateIndicator(modifier = Modifier, downloadState = downloadState)
                    },
                    actionButton = {
                        ActionButton(modifier = Modifier, downloadState = downloadState) {}
                    },
                ) {}

                // Compact Glass Accent Color Grid + Style Selector (No 10-page pager!)
                val currentSeed = LocalSeedColor.current
                val currentStyle = LocalPaletteStyleIndex.current
                val isDynamic = LocalDynamicColorSwitch.current

                GlassCard(modifier = Modifier.fillMaxWidth(), elevation = 12.dp) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Text(
                            text = "Accent Color",
                            style =
                                MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                            color = MaterialTheme.colorScheme.onSurface,
                        )

                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            ColorList.forEach { color ->
                                val selected =
                                    !isDynamic &&
                                        currentStyle != STYLE_MONOCHROME &&
                                        currentSeed == color.toArgb()
                                AccentSwatch(
                                    color = color,
                                    selected = selected,
                                    onClick = {
                                        PreferenceUtil.switchDynamicColor(enabled = false)
                                        val targetStyle =
                                            if (currentStyle == STYLE_MONOCHROME) STYLE_TONAL_SPOT
                                            else currentStyle
                                        PreferenceUtil.modifyThemeSeedColor(
                                            color.toArgb(),
                                            targetStyle,
                                        )
                                    },
                                )
                            }
                            AccentSwatch(
                                color = Color(0xFF2B2B2F),
                                selected = !isDynamic && currentStyle == STYLE_MONOCHROME,
                                onClick = {
                                    PreferenceUtil.switchDynamicColor(enabled = false)
                                    PreferenceUtil.modifyThemeSeedColor(
                                        Color.Black.toArgb(),
                                        STYLE_MONOCHROME,
                                    )
                                },
                            )
                        }

                        // Compact 4-pill style selector
                        Row(
                            modifier =
                                Modifier.fillMaxWidth()
                                    .glassSurface(shape = CircleShape, elevation = 4.dp)
                                    .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            StyleLabels.forEachIndexed { styleIdx, label ->
                                val active = !isDynamic && currentStyle == styleIdx
                                Box(
                                    modifier =
                                        Modifier.weight(1f)
                                            .clip(CircleShape)
                                            .then(
                                                if (active) {
                                                    Modifier.background(
                                                        MaterialTheme.colorScheme.primary.copy(
                                                            alpha = 0.85f
                                                        )
                                                    )
                                                } else {
                                                    Modifier
                                                }
                                            )
                                            .clickable {
                                                PreferenceUtil.switchDynamicColor(enabled = false)
                                                PreferenceUtil.modifyThemeSeedColor(
                                                    currentSeed,
                                                    styleIdx,
                                                )
                                            }
                                            .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color =
                                            if (active) MaterialTheme.colorScheme.onPrimary
                                            else MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }

                // Wallpaper & Glass Blur Intensity Card
                GlassCard(modifier = Modifier.fillMaxWidth(), elevation = 12.dp) {
                    Column(modifier = Modifier.padding(vertical = 6.dp)) {
                        val hasWallpaper =
                            wallpaperPath.isNotBlank() && File(wallpaperPath).exists()
                        Row(
                            modifier =
                                Modifier.fillMaxWidth()
                                    .clickable {
                                        wallpaperPicker.launch(
                                            PickVisualMediaRequest(
                                                ActivityResultContracts.PickVisualMedia.ImageOnly
                                            )
                                        )
                                    }
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier =
                                    Modifier.size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                        ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Image,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Glass Wallpaper",
                                    style =
                                        MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text =
                                        if (hasWallpaper) "Custom wallpaper active"
                                        else "Tap to pick a background image",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (hasWallpaper) {
                                Box(
                                    modifier =
                                        Modifier.clip(CircleShape)
                                            .background(
                                                MaterialTheme.colorScheme.error.copy(alpha = 0.16f)
                                            )
                                            .clickable {
                                                runCatching { File(wallpaperPath).delete() }
                                                GLASS_WALLPAPER_PATH.updateString("")
                                            }
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Reset",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = "Reset",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.error,
                                        )
                                    }
                                }
                            }
                        }

                        Column(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.BlurOn,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = "Blur Intensity",
                                    style =
                                        MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = "${blurDp} dp",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                            Slider(
                                value = blurDp.toFloat(),
                                onValueChange = { GLASS_BLUR_DP.updateInt(it.toInt()) },
                                valueRange = 0f..40f,
                            )
                        }
                    }
                }

                // Theme & Language Card
                val isDarkTheme = LocalDarkTheme.current.isDarkTheme()
                GlassCard(modifier = Modifier.fillMaxWidth(), elevation = 12.dp) {
                    Column(modifier = Modifier.padding(vertical = 6.dp)) {
                        if (DynamicColors.isDynamicColorAvailable()) {
                            GlassToggleRow(
                                title = stringResource(id = R.string.dynamic_color),
                                description = stringResource(id = R.string.dynamic_color_desc),
                                icon = Icons.Outlined.Colorize,
                                checked = isDynamic,
                                onCheckedChange = { PreferenceUtil.switchDynamicColor() },
                                onClick = { PreferenceUtil.switchDynamicColor() },
                            )
                        }
                        GlassToggleRow(
                            title = stringResource(id = R.string.dark_theme),
                            description = LocalDarkTheme.current.getDarkThemeDesc(),
                            icon =
                                if (isDarkTheme) Icons.Outlined.DarkMode
                                else Icons.Outlined.LightMode,
                            checked = isDarkTheme,
                            onCheckedChange = {
                                PreferenceUtil.modifyDarkThemePreference(
                                    if (isDarkTheme) OFF else ON
                                )
                            },
                            onClick = { onNavigateTo(Route.DARK_THEME) },
                        )
                        Row(
                            modifier =
                                Modifier.fillMaxWidth()
                                    .clickable { onNavigateTo(Route.LANGUAGES) }
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier =
                                    Modifier.size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                        ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Language,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.language),
                                    style =
                                        MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = Locale.getDefault().toDisplayName(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(28.dp))
            }
        }
    }
}

@Composable
private fun AccentSwatch(color: Color, selected: Boolean, onClick: () -> Unit) {
    val scale by
        animateFloatAsState(
            targetValue = if (selected) 1.12f else 1f,
            animationSpec = spring(),
            label = "swatch_scale",
        )
    Box(
        modifier =
            Modifier.size(40.dp)
                .scale(scale)
                .shadow(
                    elevation = if (selected) 10.dp else 4.dp,
                    shape = CircleShape,
                    ambientColor = color.copy(alpha = 0.45f),
                    spotColor = color.copy(alpha = 0.45f),
                )
                .clip(CircleShape)
                .background(color)
                .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) {
            Icon(
                imageVector = Icons.Outlined.Check,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun GlassToggleRow(
    title: String,
    description: String,
    icon: ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier.fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
                Modifier.size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.width(8.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
