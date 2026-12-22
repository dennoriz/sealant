package com.junkfood.seal.ui.page.settings

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.EnergySavingsLeaf
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.SettingsApplications
import androidx.compose.material.icons.rounded.SignalCellular4Bar
import androidx.compose.material.icons.rounded.SignalWifi4Bar
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.VideoFile
import androidx.compose.material.icons.rounded.ViewComfy
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.junkfood.seal.App
import com.junkfood.seal.R
import com.junkfood.seal.ui.common.Route
import com.junkfood.seal.ui.common.intState
import com.junkfood.seal.ui.component.GlassCard
import com.junkfood.seal.util.PreferenceUtil.updateInt
import com.junkfood.seal.util.SHOW_SPONSOR_MSG

@SuppressLint("BatteryLife")
@Composable
fun SettingsPage(onNavigateBack: () -> Unit, onNavigateTo: (String) -> Unit) {
    val context = LocalContext.current
    val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
    var showBatteryHint by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                !pm.isIgnoringBatteryOptimizations(context.packageName)
            } else {
                false
            }
        )
    }
    val intent =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                data = Uri.parse("package:${context.packageName}")
            }
        } else {
            Intent()
        }
    val isActivityAvailable: Boolean =
        if (Build.VERSION.SDK_INT < 23) false
        else if (Build.VERSION.SDK_INT < 33)
            context.packageManager
                .queryIntentActivities(intent, PackageManager.MATCH_ALL)
                .isNotEmpty()
        else
            context.packageManager
                .queryIntentActivities(
                    intent,
                    PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_SYSTEM_ONLY.toLong()),
                )
                .isNotEmpty()

    val launcher =
        rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                showBatteryHint = !pm.isIgnoringBatteryOptimizations(context.packageName)
            }
        }

    val showSponsorMessage by SHOW_SPONSOR_MSG.intState

    LaunchedEffect(Unit) { SHOW_SPONSOR_MSG.updateInt(showSponsorMessage + 1) }

    Scaffold(
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding =
                PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    top = innerPadding.calculateTopPadding() + 12.dp,
                    bottom = innerPadding.calculateBottomPadding() + 116.dp,
                ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Column(modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)) {
                    Text(
                        text = stringResource(id = R.string.settings),
                        style =
                            MaterialTheme.typography.headlineLarge.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-0.5).sp,
                            ),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${stringResource(R.string.app_name)} ${App.packageInfo.versionName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                item {
                    AnimatedVisibility(
                        visible = showBatteryHint && isActivityAvailable,
                        exit = shrinkVertically() + fadeOut(),
                    ) {
                        GlassCard(modifier = Modifier.fillMaxWidth(), elevation = 12.dp) {
                            GlassSettingRow(
                                title = stringResource(R.string.battery_configuration),
                                description = stringResource(R.string.battery_configuration_desc),
                                icon = Icons.Rounded.EnergySavingsLeaf,
                                iconTint = MaterialTheme.colorScheme.tertiary,
                                iconBg = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.16f),
                                onClick = {
                                    launcher.launch(intent)
                                    showBatteryHint =
                                        !pm.isIgnoringBatteryOptimizations(context.packageName)
                                },
                            )
                        }
                    }
                }
            }

            if (!showBatteryHint && showSponsorMessage > 30) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth(), elevation = 12.dp) {
                        GlassSettingRow(
                            title = stringResource(id = R.string.sponsor),
                            description = stringResource(id = R.string.sponsor_desc),
                            icon = Icons.Rounded.VolunteerActivism,
                            iconTint = MaterialTheme.colorScheme.secondary,
                            iconBg = MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f),
                            onClick = { onNavigateTo(Route.DONATE) },
                        )
                    }
                }
            }

            // Group 1: Core & Downloads
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), elevation = 14.dp) {
                    Column(modifier = Modifier.padding(vertical = 6.dp)) {
                        GlassSettingRow(
                            title = stringResource(id = R.string.general_settings),
                            description = stringResource(id = R.string.general_settings_desc),
                            icon = Icons.Rounded.SettingsApplications,
                            onClick = { onNavigateTo(Route.GENERAL_DOWNLOAD_PREFERENCES) },
                        )
                        GlassSettingRow(
                            title = stringResource(id = R.string.download_directory),
                            description = stringResource(id = R.string.download_directory_desc),
                            icon = Icons.Rounded.Folder,
                            onClick = { onNavigateTo(Route.DOWNLOAD_DIRECTORY) },
                        )
                        GlassSettingRow(
                            title = stringResource(id = R.string.format),
                            description = stringResource(id = R.string.format_settings_desc),
                            icon =
                                if (App.isFDroidBuild()) Icons.Rounded.AudioFile
                                else Icons.Rounded.VideoFile,
                            onClick = { onNavigateTo(Route.DOWNLOAD_FORMAT) },
                        )
                        GlassSettingRow(
                            title = stringResource(id = R.string.network),
                            description = stringResource(id = R.string.network_settings_desc),
                            icon =
                                if (App.isFDroidBuild()) Icons.Rounded.SignalCellular4Bar
                                else Icons.Rounded.SignalWifi4Bar,
                            onClick = { onNavigateTo(Route.NETWORK_PREFERENCES) },
                        )
                    }
                }
            }

            // Group 2: Customization & Commands
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), elevation = 14.dp) {
                    Column(modifier = Modifier.padding(vertical = 6.dp)) {
                        GlassSettingRow(
                            title = stringResource(id = R.string.custom_command),
                            description = stringResource(id = R.string.custom_command_desc),
                            icon = Icons.Rounded.Terminal,
                            onClick = { onNavigateTo(Route.TEMPLATE) },
                        )
                        GlassSettingRow(
                            title = stringResource(id = R.string.look_and_feel),
                            description = stringResource(id = R.string.display_settings),
                            icon = Icons.Rounded.Palette,
                            onClick = { onNavigateTo(Route.APPEARANCE) },
                        )
                        GlassSettingRow(
                            title = stringResource(id = R.string.interface_and_interaction),
                            description = stringResource(id = R.string.settings_before_download),
                            icon = Icons.Rounded.ViewComfy,
                            onClick = { onNavigateTo(Route.INTERACTION) },
                        )
                    }
                }
            }

            // Group 3: Support & Info
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), elevation = 14.dp) {
                    Column(modifier = Modifier.padding(vertical = 6.dp)) {
                        GlassSettingRow(
                            title = stringResource(R.string.trouble_shooting),
                            description = stringResource(R.string.trouble_shooting_desc),
                            icon = Icons.Rounded.BugReport,
                            iconTint = MaterialTheme.colorScheme.error,
                            iconBg = MaterialTheme.colorScheme.error.copy(alpha = 0.14f),
                            onClick = { onNavigateTo(Route.TROUBLESHOOTING) },
                        )
                        GlassSettingRow(
                            title = stringResource(id = R.string.about),
                            description = stringResource(id = R.string.about_page),
                            icon = Icons.Rounded.Info,
                            onClick = { onNavigateTo(Route.ABOUT) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GlassSettingRow(
    title: String,
    description: String,
    icon: ImageVector,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    iconBg: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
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
                Modifier.size(42.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(iconBg),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(22.dp),
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (description.isNotBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
            modifier = Modifier.size(20.dp),
        )
    }
}
