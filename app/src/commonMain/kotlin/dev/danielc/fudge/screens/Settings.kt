package dev.danielc.fudge.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import dev.danielc.fudge.BuildInfo
import dev.danielc.fudge.FileLayer
import dev.danielc.fudge.NativeRuntime
import fantasyfudge.app.generated.resources.*
import dev.danielc.fudge.Runtime
import dev.danielc.fudge.ui.DynamicScaffold
import dev.danielc.fudge.ui.fudgeCardElevation
import dev.danielc.fudge.ui.theme.FudgeTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.mohamedrejeb.calf.ui.toggle.AdaptiveSwitch
import dev.danielc.fudge.ui.FudgeHorizontalDivider
import dev.danielc.fudge.ui.FudgeTextField

@Composable
fun ClickableCard(text: String, icon: Painter, colors: CardColors = CardDefaults.cardColors(), onClick: () -> Unit = {}) {
    Card(onClick, Modifier.fillMaxWidth(), colors = colors, elevation = fudgeCardElevation()) {
        Row(Modifier.padding(20.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(icon, contentDescription = null)
            Text(text)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true, device = "id:pixel_7", uiMode = 32)
@Composable
fun SettingsScreen(navController: NavController = rememberNavController()) {
    val settingsValue by Runtime.appSettings.collectAsStateWithLifecycle()

    fun setPerDeviceSubFolder(enabled: Boolean) {
        CoroutineScope(Dispatchers.IO).launch {
            NativeRuntime.getDatabaseNullable()!!.settingsDao().save(settingsValue.copy(perDeviceSubFolder = enabled))
        }
    }

    fun resetSettings() {
        NativeRuntime.resetEverything()
        navController.navigateUp()
    }

    return FudgeTheme {
        DynamicScaffold(
            topTitle = stringResource(Res.string.settings),
            onBackPressed = { navController.navigateUp() },
        ) { innerPadding ->
            if (BuildInfo.isIos) {
                IosSettings(
                    modifier = Modifier.padding(innerPadding),
                    perDeviceSubFolder = settingsValue.perDeviceSubFolder,
                    onPerDeviceSubFolderChange = ::setPerDeviceSubFolder,
                    onInfo = { navController.navigate("info") },
                    onConsole = { navController.navigate("console") },
                    onReset = ::resetSettings,
                )
                return@DynamicScaffold
            }

            Box(Modifier.padding(innerPadding)) {
                Column(Modifier
                    .fillMaxSize()
                    .padding(10.dp)
                    .verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    FudgeTextField(modifier = Modifier.fillMaxWidth(),
                        leadingIcon = {
                            Icon(painterResource(Res.drawable.baseline_download_24), contentDescription = null)
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text
                        ),
                        value = settingsValue.downloadsLocation,
                        onValueChange = {
                            CoroutineScope(Dispatchers.IO).launch {
                                NativeRuntime.getDatabaseNullable()!!.settingsDao().save(settingsValue.copy(downloadsLocation = it))
                            }
                        },
                        label = { Text(stringResource(Res.string.downloads_location)) }
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(Res.string.store_downloads_in_per_device_subfolders))
                        AdaptiveSwitch(settingsValue.perDeviceSubFolder, onCheckedChange = ::setPerDeviceSubFolder)
                    }
                    FudgeHorizontalDivider()
                    ClickableCard(stringResource(Res.string.info), painterResource(Res.drawable.outline_info_24)) {
                        navController.navigate("info")
                    }
                    ClickableCard(stringResource(Res.string.debug_console), painterResource(Res.drawable.baseline_terminal_24)) {
                        navController.navigate("console")
                    }
                    FudgeHorizontalDivider()
                    val red = CardColors(
                        MaterialTheme.colorScheme.error,
                        MaterialTheme.colorScheme.errorContainer,
                        MaterialTheme.colorScheme.error,
                        MaterialTheme.colorScheme.errorContainer
                    )
                    ClickableCard(stringResource(Res.string.reset_all_settings), painterResource(Res.drawable.outline_reset_settings_24), colors = red, onClick = ::resetSettings)
                    ClickableCard(stringResource(Res.string.grant_access_to_all_local_images_optional), painterResource(Res.drawable.outline_photo_library_24)) {
                        FileLayer.requestExternalImagesPermission()
                    }
                }
            }
        }
    }
}

@Composable
private fun IosSettings(
    modifier: Modifier,
    perDeviceSubFolder: Boolean,
    onPerDeviceSubFolderChange: (Boolean) -> Unit,
    onInfo: () -> Unit,
    onConsole: () -> Unit,
    onReset: () -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        IosSettingsSection {
            Row(
                modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp).padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(stringResource(Res.string.downloads_location), Modifier.weight(1f))
                Text(stringResource(Res.string.photos), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            FudgeHorizontalDivider(Modifier.padding(start = 16.dp))
            Row(
                modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp).padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(stringResource(Res.string.store_downloads_in_per_device_subfolders), Modifier.weight(1f))
                AdaptiveSwitch(perDeviceSubFolder, onCheckedChange = onPerDeviceSubFolderChange)
            }
        }
        IosSettingsSection {
            IosSettingsAction(
                text = stringResource(Res.string.info),
                icon = painterResource(Res.drawable.outline_info_24),
                onClick = onInfo,
            )
            FudgeHorizontalDivider(Modifier.padding(start = 52.dp))
            IosSettingsAction(
                text = stringResource(Res.string.debug_console),
                icon = painterResource(Res.drawable.baseline_terminal_24),
                onClick = onConsole,
            )
        }
        IosSettingsSection {
            IosSettingsAction(
                text = stringResource(Res.string.reset_all_settings),
                icon = painterResource(Res.drawable.outline_reset_settings_24),
                color = MaterialTheme.colorScheme.error,
                onClick = onReset,
            )
        }
    }
}

@Composable
private fun IosSettingsSection(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(content = content)
    }
}

@Composable
private fun IosSettingsAction(
    text: String,
    icon: Painter,
    color: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 44.dp)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = color)
        Text(text, color = color)
    }
}
