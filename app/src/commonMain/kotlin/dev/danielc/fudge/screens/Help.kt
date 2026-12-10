package dev.danielc.fudge.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import dev.danielc.fudge.ui.DynamicScaffold
import dev.danielc.fudge.ui.theme.FudgeTheme
import dev.danielc.fudge.WebView
import org.jetbrains.compose.resources.stringResource
import fantasyfudge.app.generated.resources.*

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true, device = "id:pixel_7", uiMode = 32)
@Composable
fun HelpScreen(navController: NavHostController = rememberNavController()) {
    return FudgeTheme {
        DynamicScaffold(
            topTitle = stringResource(Res.string.help),
            onBackPressed = { navController.navigateUp() },
        ) { innerPadding ->
            Box(Modifier.padding(innerPadding)) {
                WebView("https://example.com/")
            }
        }
    }
}