package dev.danielc.fudge

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.window.ComposeUIViewController
import androidx.navigation.compose.rememberNavController
import dev.danielc.fudge.screens.MainNav
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import platform.Foundation.NSProcessInfo

@CalledFromNative
@Suppress("unused")
fun MainViewController() = ComposeUIViewController {
    App()
}

@Composable
private fun App() {
    NativeRuntime.setup()
    val navController = rememberNavController()
    MainNav(navController)
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            Runtime.refreshManifests()
            Runtime.refreshConnectableDevices()
        }
        // Debug builds open FUDGE_START_ROUTE (for example "settings") at launch.
        val route = NSProcessInfo.processInfo.environment["FUDGE_START_ROUTE"] as? String
        if (BuildInfo.isDebug && !route.isNullOrEmpty()) navController.navigate(route)
    }
}
