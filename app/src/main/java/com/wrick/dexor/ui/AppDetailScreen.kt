package com.wrick.dexor.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wrick.dexor.R
import com.wrick.dexor.model.AppInfo
import com.wrick.dexor.model.CompileMode
import androidx.compose.runtime.saveable.rememberSaveable
import com.wrick.dexor.model.InstallSource
import com.wrick.dexor.ui.theme.DexorCodeFont
import com.wrick.dexor.ui.theme.DexorDimensions
import com.wrick.dexor.ui.util.AppIconImageLoader
import com.wrick.dexor.ui.util.AppIconKey
import coil.compose.AsyncImage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDetailScreen(
    app: AppInfo,
    isCompiling: Boolean,
    isShizukuReady: Boolean = true,
    onRequestPermission: () -> Unit = {},
    onBack: () -> Unit,
    onCompile: (CompileMode) -> Unit,
    showBackButton: Boolean = true
) {
    // Intercept back navigation so back gesture always takes the user back to the list
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    var selectedMode by rememberSaveable(app.packageName) { mutableStateOf(CompileMode.DEFAULT) }
    var showFilterDialog by rememberSaveable { mutableStateOf(false) }

    if (showFilterDialog) {
        AlertDialog(
            onDismissRequest = { showFilterDialog = false },
            title = { Text(stringResource(R.string.select_filter)) },
            text = {
                CompileModeList(selectedMode) { mode ->
                    selectedMode = mode
                    showFilterDialog = false
                }
            },
            confirmButton = {
                TextButton(onClick = { showFilterDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = app.name,
                            maxLines = 1,
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = app.packageName,
                            maxLines = 1,
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = DexorCodeFont),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    if (showBackButton) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.size(DexorDimensions.minTouchTarget)
                        ) {
                            Icon(Icons.Default.ArrowBack, contentDescription = stringResource(R.string.back))
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                tonalElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(DexorDimensions.spaceDefault),
                    horizontalArrangement = Arrangement.spacedBy(DexorDimensions.spaceSmall),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Only bottom-left compiler filter option kept
                    Surface(
                        onClick = { showFilterDialog = true },
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(DexorDimensions.cornerMedium),
                        modifier = Modifier.weight(1f).defaultMinSize(minHeight = DexorDimensions.minTouchTarget)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    stringResource(R.string.selected_filter),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    selectedMode.id,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                Icons.Default.ArrowDropDown,
                                contentDescription = stringResource(R.string.change_filter),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Button(
                        onClick = {
                            if (!isShizukuReady) {
                                onRequestPermission()
                            } else {
                                onCompile(selectedMode)
                            }
                        },
                        enabled = !isCompiling,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isShizukuReady) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                        ),
                        shape = RoundedCornerShape(DexorDimensions.cornerMedium),
                        modifier = Modifier.weight(1f).defaultMinSize(minHeight = DexorDimensions.minTouchTarget)
                    ) {
                        if (isCompiling) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(DexorDimensions.iconSizeSmall),
                                color = LocalContentColor.current,
                                strokeWidth = 2.dp
                            )
                            Spacer(Modifier.width(DexorDimensions.spaceSmall))
                            Text(stringResource(R.string.optimizing))
                        } else if (!isShizukuReady) {
                            Icon(
                                Icons.Default.Info,
                                contentDescription = null,
                                modifier = Modifier.size(DexorDimensions.iconSizeSmall)
                            )
                            Spacer(Modifier.width(DexorDimensions.spaceExtraSmall))
                            Text(stringResource(R.string.grant_permission))
                        } else {
                            Icon(
                                Icons.Default.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(DexorDimensions.iconSizeSmall)
                            )
                            Spacer(Modifier.width(DexorDimensions.spaceExtraSmall))
                            Text(stringResource(R.string.apply_mode))
                        }
                    }
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(DexorDimensions.spaceDefault),
            verticalArrangement = Arrangement.spacedBy(DexorDimensions.spaceDefault)
        ) {
            // Header Info Card
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(DexorDimensions.cornerLarge),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(DexorDimensions.spaceDefault)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(DexorDimensions.cornerSmall),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.size(DexorDimensions.appIconSizeDetail)
                        ) {
                            AsyncImage(
                                model = remember(app.packageName) { AppIconKey(app.packageName) },
                                contentDescription = null,
                                imageLoader = AppIconImageLoader.get(context),
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Spacer(Modifier.width(DexorDimensions.spaceDefault))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                app.name,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(DexorDimensions.spaceExtraSmall))
                            Text(
                                app.packageName,
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = DexorCodeFont),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (app.source == InstallSource.GOOGLE_PLAY) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = RoundedCornerShape(DexorDimensions.cornerSmall)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.ic_google_play),
                                        contentDescription = "Google Play",
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "Google Play",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        } else {
                            Surface(
                                color = when (app.source) {
                                    InstallSource.SYSTEM -> Color(0xFF37474F)
                                    else -> Color(0xFF0D47A1)
                                },
                                shape = RoundedCornerShape(DexorDimensions.cornerSmall)
                            ) {
                                Text(
                                    text = if (app.source == InstallSource.SYSTEM) stringResource(R.string.system) else stringResource(R.string.user),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(DexorDimensions.spaceMedium))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(Modifier.height(DexorDimensions.spaceMedium))

                    // Live Metrics Badges: DEX Filter & Trigger Reason
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(DexorDimensions.spaceMedium)
                    ) {
                        MetricCard(
                            label = stringResource(R.string.dex_filter),
                            value = displayValue(app.dexStatus),
                            color = statusColor(app.dexStatus),
                            modifier = Modifier.weight(1f)
                        )
                        MetricCard(
                            label = stringResource(R.string.trigger_reason),
                            value = displayValue(app.dexReason),
                            color = Color(0xFF263238),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Technical Specs Card
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(DexorDimensions.cornerLarge),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    Modifier.padding(DexorDimensions.spaceDefault),
                    verticalArrangement = Arrangement.spacedBy(DexorDimensions.spaceMedium)
                ) {
                    Text(
                        stringResource(R.string.info_paths),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    SpecRow(stringResource(R.string.version), "${displayValue(app.versionName)} (${app.versionCode})")
                    SpecRow(stringResource(R.string.sdk), "${app.targetSdk} / ${app.minSdk ?: stringResource(R.string.unavailable)}")
                    SpecRow(stringResource(R.string.updated), formatDetailTime(app.lastUpdateTime))
                    SpecRow(stringResource(R.string.apk_path), app.codePath ?: stringResource(R.string.unknown), isMonospace = true)
                    SpecRow(stringResource(R.string.data_dir), app.dataDir ?: stringResource(R.string.unknown), isMonospace = true)
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MetricCard(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        color = color,
        shape = RoundedCornerShape(DexorDimensions.cornerMedium),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = DexorDimensions.spaceMedium,
                vertical = DexorDimensions.spaceMedium
            ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                maxLines = 1
            )
            Spacer(Modifier.height(DexorDimensions.spaceExtraSmall))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                maxLines = 1,
                modifier = Modifier.basicMarquee()
            )
        }
    }
}

@Composable
private fun SpecRow(label: String, value: String, isMonospace: Boolean = false) {
    Column {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = if (isMonospace) MaterialTheme.typography.bodySmall.copy(fontFamily = DexorCodeFont)
                    else MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

private val detailDateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

private fun formatDetailTime(ts: Long): String {
    return synchronized(detailDateFormat) {
        detailDateFormat.format(Date(ts))
    }
}

