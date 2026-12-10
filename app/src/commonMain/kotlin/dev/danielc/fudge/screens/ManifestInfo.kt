package dev.danielc.fudge.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import fantasyfudge.app.generated.resources.*
import dev.danielc.fudge.ModuleManifest
import dev.danielc.fudge.ui.DynamicScaffold
import dev.danielc.fudge.ui.dummyManifestList
import dev.danielc.fudge.ui.theme.FudgeTheme
import dev.danielc.fudge.ui.theme.errorIconButtonColors
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.mohamedrejeb.calf.ui.button.AdaptiveButton
import com.mohamedrejeb.calf.ui.button.AdaptiveIconButton
import com.mohamedrejeb.calf.ui.toggle.AdaptiveSwitch

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true, device = "id:pixel_7", uiMode = 32)
@Composable
fun ManifestInfoScreen(manifest: ModuleManifest = dummyManifestList[0], close: () -> Unit = {}) {
    val uriHandler = LocalUriHandler.current
    val haptic = LocalHapticFeedback.current
    return FudgeTheme {
        DynamicScaffold(
            topTitle = stringResource(Res.string.manifest_info),
            onBackPressed = close,
        ) { innerPadding ->
            Box(Modifier.padding(innerPadding)) {
                Column(Modifier
                    .fillMaxSize()
                    .padding(10.dp)) {
                    Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        AdaptiveSwitch(checked = true, onCheckedChange = {})
                        Text(manifest.name, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                        AdaptiveIconButton(onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                        }) {
                            Icon(
                                modifier = Modifier.size(27.dp),
                                painter = painterResource(Res.drawable.outline_upgrade_24),
                                contentDescription = null
                            )
                        }
                        AdaptiveIconButton(onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                        }, colors = errorIconButtonColors(), enabled = false) {
                            Icon(
                                modifier = Modifier.size(27.dp),
                                painter = painterResource(Res.drawable.outline_delete_24),
                                contentDescription = null
                            )
                        }
                    }
                    if (manifest.author != null) Text("Author: ${manifest.author}")
                    if (manifest.description != null) Text("Description: ${manifest.description}")
                    Text("Version: ${manifest.version}")
                    if (manifest.targets.isNotEmpty()) {
                        Text("Targets:")
                        Column(Modifier.padding(horizontal = 5.dp)) {
                            for (e in manifest.targets) {
                                Text("Company: ${e.company}")
                                Text("Type: ${e.deviceId.id}")
                                if (e.products.isNotEmpty()) {
                                    Text("Products: " + e.products.joinToString(", "), overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        if (manifest.website != null) {
                            AdaptiveButton(modifier = Modifier.weight(1f), onClick = {
                                uriHandler.openUri(manifest.website)
                            }) {
                                Text(stringResource(Res.string.visit_website))
                            }
                        }
                        AdaptiveButton(modifier = Modifier.weight(1f), onClick = {}, enabled = false) {
                            Text(stringResource(Res.string.report_bugs))
                        }
                    }
                }
            }
        }
    }
}