package dev.danielc.fudge.ui

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideIn
import androidx.compose.animation.slideOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.ShapeDefaults
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.mohamedrejeb.calf.ui.ExperimentalCalfUiApi
import com.mohamedrejeb.calf.ui.navigation.AdaptiveNavigationBar
import com.mohamedrejeb.calf.ui.navigation.AdaptiveScaffold
import com.mohamedrejeb.calf.ui.navigation.AdaptiveTopBar
import com.mohamedrejeb.calf.ui.navigation.UIKitUIBarButtonItem
import com.mohamedrejeb.calf.ui.navigation.UIKitUITabBarItem
import com.mohamedrejeb.calf.ui.uikit.UIKitImage
import dev.danielc.fudge.BuildInfo
import fantasyfudge.app.generated.resources.*
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.mohamedrejeb.calf.ui.dialog.AdaptiveAlertDialog
import com.mohamedrejeb.calf.ui.dialog.uikit.AlertDialogIosActionStyle

@Preview(
    showSystemUi = true,
    showBackground = false,
    backgroundColor = 0,
    device = "id:pixel_9_pro",
    uiMode = 32
)
annotation class PreviewPixel9ProDark

@Preview(
    showSystemUi = true,
    device = "spec:width=2500px,height=1700px,dpi=440",
    uiMode = 32
)
annotation class PreviewTabletDark

@Composable
fun ClickableCard(color: Color = MaterialTheme.colorScheme.surfaceContainerHigh, click: () -> Unit = {}, longClick: () -> Unit = {}, content: @Composable BoxScope.() -> Unit) {
    Box(modifier = Modifier
        .fillMaxWidth()
        .clip(fudgeCardShape(RoundedCornerShape(12.dp)))
        .background(color)
        .combinedClickable(
            onClick = {
                click()
            },
            onLongClick = {
                longClick()
            }
        )
        .padding(16.dp)
        .alpha(1f),
    ) {
        content()
    }
}

// useless
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Material3DropDown(expanded: Boolean, current: String, options: List<String>, setExpanded: (Boolean) -> Unit, onSelected: (Int) -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { setExpanded(!expanded) }
    ) {
        FudgeTextField(
            value = current,
            onValueChange = {},
            readOnly = true,
            enabled = false,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            interactionSource = interactionSource,
            colors = TextFieldDefaults.colors(
                disabledTextColor = MaterialTheme.colorScheme.onSurface,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                disabledIndicatorColor = MaterialTheme.colorScheme.outline,
                disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                disabledPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(),
                    onClick = { }
                )
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { setExpanded(false) }
        ) {
            for (i in options.indices) {
                DropdownMenuItem(
                    text = { Text(options[i]) },
                    onClick = {
                        onSelected(i)
                        setExpanded(false)
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LargeCustomAlertDialog(
    onDismissRequest: () -> Unit,
    title: String,
    icon: @Composable () -> Unit = {},
    actionButtons: @Composable () -> Unit = {},
    content: @Composable () -> Unit
) {
    BasicAlertDialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .wrapContentHeight(),
            shape = ShapeDefaults.ExtraLarge,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 3.dp
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    icon()
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Column(modifier = Modifier
                    .fillMaxWidth()
                    .weight(weight = 1f, fill = false)) { content() }
                Spacer(modifier = Modifier.height(24.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    actionButtons()
                }
            }
        }
    }
}

@Composable
fun DeleteDialog(nameOfDevice: String = "FooBar", yes: () -> Unit = {}, no: () -> Unit = {}) {
    AdaptiveAlertDialog(
        title = stringResource(Res.string.delete),
        text = "Delete ${nameOfDevice}?",
        confirmText = "Yes",
        dismissText = "No",
        onConfirm = yes,
        onDismiss = no,
        materialConfirmButton = { TextButton(onClick = yes) { Text("Yes") } },
        materialDismissButton = { TextButton(onClick = no) { Text("No") } },
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        iosConfirmButtonStyle = AlertDialogIosActionStyle.Destructive,
        iosDismissButtonStyle = AlertDialogIosActionStyle.Cancel,
    )
}

@Composable
fun DisconnectDialog(nameOfDevice: String = "FooBar", yes: () -> Unit = {}, no: () -> Unit = {}) {
    val confirm = stringResource(Res.string.yes)
    val dismiss = stringResource(Res.string.no)
    AdaptiveAlertDialog(
        title = stringResource(Res.string.disconnect),
        text = "Disconnect from ${nameOfDevice}?",
        confirmText = confirm,
        dismissText = dismiss,
        onConfirm = yes,
        onDismiss = no,
        materialConfirmButton = { TextButton(onClick = yes) { Text(confirm) } },
        materialDismissButton = { TextButton(onClick = no) { Text(dismiss) } },
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        iosConfirmButtonStyle = AlertDialogIosActionStyle.Destructive,
        iosDismissButtonStyle = AlertDialogIosActionStyle.Cancel,
    )
}

//@Preview
@Composable
private fun PreviewGraph() {
    Column(Modifier.size(200.dp)) {
        IntGridGraph(listOf(0 to 10, 1 to 4, 2 to 4, 3 to 5, 4 to 4, 5 to 7, 6 to 40, 10 to 4, 20 to 40, 40 to 30))
    }
}

@Composable
fun IntGridGraph(
    points: List<Pair<Int, Int>>,
    modifier: Modifier = Modifier
) {
    val dataLineColor = Color(0xffab3e4e)
    val backgroundLineColor = Color(0xff2b2b2b)
    Canvas(modifier = modifier
        .fillMaxSize()
        .background(backgroundLineColor)
        .padding(24.dp)) {
        val canvasWidth = size.width
        val canvasHeight = size.height

        var maxX = 0
        var maxY = 0
        for (p in points) {
            if (p.first > maxX) maxX = p.first
            if (p.second > maxY) maxY = p.second
        }

        val spacingX = canvasWidth / maxX
        val spacingY = canvasHeight / maxY

        val pixelPoints = points.map { (x, y) ->
            Offset(
                x = x.toFloat() * spacingX,
                y = canvasHeight - (y.toFloat() * spacingY)
            )
        }

        if (pixelPoints.isNotEmpty()) {
            val path = Path().apply {
                val first = pixelPoints.first()
                moveTo(first.x, first.y)
                pixelPoints.drop(1).forEach { point ->
                    lineTo(point.x, point.y)
                }
            }

            drawPath(
                path = path,
                color = dataLineColor,
                style = Stroke(width = 3.dp.toPx())
            )
        }
    }
}

@Composable
fun SnackbarWithIcon(snackbarHostState: SnackbarHostState) {
    SnackbarHost(hostState = snackbarHostState) { data ->
        Snackbar(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(painter = painterResource(Res.drawable.outline_info_24), contentDescription = "Success Status")
                Spacer(modifier = Modifier.width(8.dp))
                Text(data.visuals.message)
            }
        }
    }
}

data class DynamicScaffoldNavBarItem(
    val title: String,
    val iosSymbol: String,
    val label: @Composable (() -> Unit) = { Text(title) },
    val icon: @Composable (() -> Unit) = {},
    val selected: Boolean,
    val onClick: () -> Unit,
    val enabled: Boolean = true,
)

data class DynamicScaffoldTopBarAction(
    val icon: DrawableResource,
    val iosSymbol: String,
    val description: String? = null,
    val enabled: Boolean = true,
    val onClick: () -> Unit,
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalCalfUiApi::class)
@Composable
fun DynamicScaffoldTopBar(
    title: String,
    onBackPressed: (() -> Unit)? = null,
    actions: List<DynamicScaffoldTopBarAction> = emptyList(),
    navigationIcon: @Composable () -> Unit = {
        if (onBackPressed != null) {
            IconButton(onClick = onBackPressed) {
                Icon(painterResource(Res.drawable.outline_arrow_back_24), contentDescription = null)
            }
        }
    },
) {
    AdaptiveTopBar(
        title = { Text(title) },
        navigationIcon = navigationIcon,
        actions = {
            for (action in actions) {
                IconButton(onClick = action.onClick, enabled = action.enabled) {
                    Icon(painterResource(action.icon), contentDescription = action.description)
                }
            }
        },
        iosTitle = title,
        iosLeadingItems = if (onBackPressed == null) emptyList() else listOf(
            UIKitUIBarButtonItem.image(UIKitImage.SystemName("chevron.backward"), onClick = onBackPressed)
        ),
        // UIKit lays out trailing items starting at the outer edge.
        iosTrailingItems = actions.asReversed().map { action ->
            UIKitUIBarButtonItem.image(UIKitImage.SystemName(action.iosSymbol), action.enabled, action.onClick)
        },
    )
}

@OptIn(ExperimentalCalfUiApi::class)
@Composable
private fun DynamicScaffoldNavigationBar(items: List<DynamicScaffoldNavBarItem>) {
    val selectedIndex = items.indexOfFirst { it.selected }.coerceAtLeast(0)
    var tabBarVersion by remember { mutableIntStateOf(0) }
    key(tabBarVersion) {
        AdaptiveNavigationBar(
            iosItems = items.map { UIKitUITabBarItem(it.title, UIKitImage.SystemName(it.iosSymbol)) },
            iosSelectedIndex = selectedIndex,
            iosOnItemSelected = { index ->
                val item = items.getOrNull(index) ?: return@AdaptiveNavigationBar
                if (item.enabled) {
                    item.onClick()
                } else if (index != selectedIndex) {
                    // Calf selects the native item before calling back. Restore the selected tab.
                    tabBarVersion++
                }
            },
        ) {
            for (item in items) {
                NavigationBarItem(
                    icon = item.icon,
                    label = item.label,
                    selected = item.selected,
                    onClick = item.onClick,
                    enabled = item.enabled,
                )
            }
        }
    }
}

@OptIn(ExperimentalCalfUiApi::class)
@Composable
fun DynamicScaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable (() -> Unit)? = null,
    topTitle: String? = null,
    onBackPressed: (() -> Unit)? = null,
    topActions: List<DynamicScaffoldTopBarAction> = emptyList(),
    bottomBar: @Composable (() -> Unit)? = null,
    navBarItems: List<DynamicScaffoldNavBarItem> = emptyList(),
    overlay: @Composable (BoxScope.() -> Unit) = {},
    snackbarHost: @Composable (() -> Unit) = {},
    content: @Composable ((PaddingValues) -> Unit),
) {
    BoxWithConstraints {
        val showRail = !BuildInfo.isIos && maxWidth > maxHeight && bottomBar == null && navBarItems.isNotEmpty()
        AdaptiveScaffold(
            snackbarHost = snackbarHost,
            modifier = modifier,
            topBar = {
                if (topBar != null) {
                    topBar()
                } else if (topTitle != null || onBackPressed != null || topActions.isNotEmpty()) {
                    DynamicScaffoldTopBar(topTitle.orEmpty(), onBackPressed, topActions)
                }
            },
            bottomBar = {
                if (bottomBar != null) {
                    bottomBar()
                } else if (!showRail && navBarItems.isNotEmpty()) {
                    if (BuildInfo.isIos) {
                        Column {
                            Box(content = overlay)
                            DynamicScaffoldNavigationBar(navBarItems)
                        }
                    } else {
                        Box {
                            DynamicScaffoldNavigationBar(navBarItems)
                            overlay()
                        }
                    }
                }
            },
            content = { padding ->
                if (showRail) {
                    NavigationRail {
                        Spacer(Modifier.weight(1f))
                        for (e in navBarItems) {
                            NavigationRailItem(
                                icon = e.icon,
                                label = e.label,
                                selected = e.selected,
                                onClick = e.onClick,
                            )
                        }
                        Spacer(Modifier.weight(1f))
                    }
                    content(padding + PaddingValues(start = 80.dp))
                } else {
                    content(padding)
                }
            }
        )
    }
}

private const val transitionDuration = 250

@Composable
fun DefaultNavHost(
    navController: NavHostController,
    startDestination: String,
    modifier: Modifier = Modifier,
    route: String? = null,
    builder: NavGraphBuilder.() -> Unit
) {
    NavHost(navController, startDestination = startDestination, modifier = modifier, route = route, builder = builder,
        enterTransition = {
            if (targetState.destination.route == "disconnected") {
                slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Right, animationSpec = tween(transitionDuration, easing = FastOutSlowInEasing))
            } else {
                slideIn(
                    initialOffset = { IntOffset(it.width, 0) },
                    animationSpec = tween(transitionDuration, easing = FastOutSlowInEasing)
                )
            }
        },
        exitTransition = {
            if (targetState.destination.route == "disconnected") {
                slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, animationSpec = tween(transitionDuration, easing = FastOutSlowInEasing))
            } else {
                slideOut(
                    targetOffset = { IntOffset(-it.width / 4, 0) },
                    animationSpec = tween(transitionDuration, easing = FastOutSlowInEasing)
                )
            }
        },
        popEnterTransition = {
            slideIn(
                initialOffset = { IntOffset(-it.width / 4, 0) },
                animationSpec = tween(transitionDuration, easing = FastOutSlowInEasing)
            )
        },
        popExitTransition = {
            slideOut(
                targetOffset = { IntOffset(it.width, 0) },
                animationSpec = tween(transitionDuration, easing = FastOutSlowInEasing)
            )
        },
    )
}
