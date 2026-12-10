package dev.danielc.fudge

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.UIKitView
import dev.danielc.fudge.screens.LiveviewModel
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSURL
import platform.Foundation.NSURLRequest
import platform.UIKit.UIColor
import platform.WebKit.WKWebView

@OptIn(ExperimentalForeignApi::class)
@Composable
private fun WebKitView(transparent: Boolean, load: (WKWebView) -> Unit) {
    UIKitView(
        factory = {
            WKWebView().apply {
                if (transparent) {
                    opaque = false
                    backgroundColor = UIColor.clearColor
                }
            }
        },
        update = load,
    )
}

@Composable
actual fun WebView(url: String, transparent: Boolean) {
    WebKitView(transparent) { view ->
        NSURL.URLWithString(url)?.let { view.loadRequest(NSURLRequest.requestWithURL(it)) }
    }
}

@Composable
actual fun WebViewHTML(html: String, transparent: Boolean) {
    WebKitView(transparent) { view -> view.loadHTMLString(html, null) }
}

/** Live view is not ported to iOS yet; the model accepts calls and renders nothing. */
actual class ModuleLiveviewModel actual constructor(actual val mod: ModuleInstance) : LiveviewModel() {
    actual fun setPaused(v: Boolean) {}
    actual suspend fun stopThread() {}
    actual fun update(w: Int, h: Int) {}
    actual fun clear() {}
}

@Composable
actual fun FramebufferSurface(modifier: Modifier, model: LiveviewModel) {
    Box(modifier)
}
