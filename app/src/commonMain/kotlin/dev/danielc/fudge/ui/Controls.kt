package dev.danielc.fudge.ui

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.mohamedrejeb.calf.ui.button.AdaptiveButton
import com.mohamedrejeb.calf.ui.button.AdaptiveIconButton
import com.mohamedrejeb.calf.ui.button.LiquidGlassButtonColors
import dev.danielc.fudge.BuildInfo

@Composable
internal fun AdaptiveTextButton(onClick: () -> Unit, content: @Composable RowScope.() -> Unit) {
    if (BuildInfo.isIos) {
        val colors = ButtonDefaults.textButtonColors()
        AdaptiveButton(
            onClick = onClick,
            colors = colors,
            liquidGlassColors = LiquidGlassButtonColors(
                tintColor = Color.Transparent,
                surfaceColor = Color.Transparent,
                contentColor = colors.contentColor,
                disabledContentColor = colors.disabledContentColor,
            ),
            content = content,
        )
    } else {
        TextButton(onClick = onClick, content = content)
    }
}

@Composable
internal fun AdaptiveShapedIconButton(
    onClick: () -> Unit,
    modifier: Modifier,
    shape: Shape,
    colors: IconButtonColors = IconButtonDefaults.iconButtonColors(),
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit,
) {
    if (BuildInfo.isIos) {
        AdaptiveIconButton(
            onClick = onClick,
            modifier = modifier,
            colors = colors,
            interactionSource = interactionSource ?: remember { MutableInteractionSource() },
            content = content,
        )
    } else {
        IconButton(
            onClick = onClick,
            modifier = modifier,
            shape = shape,
            colors = colors,
            interactionSource = interactionSource,
            content = content,
        )
    }
}

@Composable
internal fun FudgeTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    label: (@Composable () -> Unit)? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    interactionSource: MutableInteractionSource? = null,
    colors: TextFieldColors = TextFieldDefaults.colors(),
) {
    val scheme = MaterialTheme.colorScheme
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        enabled = enabled,
        readOnly = readOnly,
        label = label,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        keyboardOptions = keyboardOptions,
        interactionSource = interactionSource,
        shape = if (BuildInfo.isIos) MaterialTheme.shapes.medium else TextFieldDefaults.shape,
        colors = if (BuildInfo.isIos) colors.copy(
            focusedContainerColor = scheme.surface,
            unfocusedContainerColor = scheme.surface,
            disabledContainerColor = scheme.surface,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent,
            focusedLabelColor = scheme.onSurfaceVariant,
            unfocusedLabelColor = scheme.onSurfaceVariant,
        ) else colors,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FudgeLinearProgressIndicator(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    color: Color = ProgressIndicatorDefaults.linearColor,
) {
    if (BuildInfo.isIos) {
        LinearProgressIndicator(
            progress = progress,
            modifier = modifier,
            color = color,
            trackColor = MaterialTheme.colorScheme.outlineVariant,
            gapSize = 0.dp,
            drawStopIndicator = {},
        )
    } else {
        LinearProgressIndicator(progress = progress, modifier = modifier, color = color)
    }
}

@Composable
internal fun FudgeHorizontalDivider(modifier: Modifier = Modifier) {
    if (BuildInfo.isIos) {
        HorizontalDivider(
            modifier = modifier,
            thickness = with(LocalDensity.current) { 1.toDp() },
            color = MaterialTheme.colorScheme.outline,
        )
    } else {
        HorizontalDivider(modifier)
    }
}

@Composable
internal fun fudgeCardShape(androidShape: Shape): Shape =
    if (BuildInfo.isIos) MaterialTheme.shapes.medium else androidShape

@Composable
internal fun fudgeCardElevation() = if (BuildInfo.isIos) {
    CardDefaults.cardElevation(
        defaultElevation = 0.dp,
        pressedElevation = 0.dp,
        focusedElevation = 0.dp,
        hoveredElevation = 0.dp,
        draggedElevation = 0.dp,
        disabledElevation = 0.dp,
    )
} else {
    CardDefaults.cardElevation()
}
