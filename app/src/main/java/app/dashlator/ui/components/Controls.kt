package app.dashlator.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.dashlator.ui.DashColors
import app.dashlator.ui.DashIcon
import app.dashlator.ui.DashIcons
import app.dashlator.ui.DashSurface
import app.dashlator.ui.DashText
import app.dashlator.ui.buttonLabel
import app.dashlator.ui.screenTitle

/**
 * The one solid object on the board: an accent fill that keeps the square
 * corners. Everything else in this system is a line drawing.
 */
@Composable
fun PrimaryButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    iconSize: Dp = 17.dp,
    height: Dp = 40.dp,
    fontSize: Float = 14f,
    tracking: Float? = .02f,
    horizontalPadding: Dp = 0.dp,
) {
    DashSurface(
        modifier = modifier.height(height),
        onClick = onClick,
        background = DashColors.Accent,
        hoverBackground = DashColors.AccentHover,
        pressBackground = DashColors.AccentDeep,
        border = DashColors.Accent,
        padding = PaddingValues(horizontal = horizontalPadding),
        contentAlignment = Alignment.Center,
        contentDescription = label,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            if (icon != null) DashIcon(icon, iconSize, DashColors.OnAccent)
            DashText(
                text = label,
                style = buttonLabel(fontSize, DashColors.OnAccent, tracking),
            )
        }
    }
}

/** The outlined counterpart: accent hairline, accent copy, no fill until hover. */
@Composable
fun OutlineButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    iconSize: Dp = 16.dp,
    height: Dp = 38.dp,
    fontSize: Float = 14f,
) {
    DashSurface(
        modifier = modifier.height(height),
        onClick = onClick,
        border = DashColors.Accent,
        hoverBackground = DashColors.AccentTint14,
        pressBackground = DashColors.AccentTint18,
        contentAlignment = Alignment.Center,
        contentDescription = label,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            if (icon != null) DashIcon(icon, iconSize, DashColors.AccentDeep)
            DashText(text = label, style = buttonLabel(fontSize, DashColors.AccentDeep))
        }
    }
}

/** A square, hairline-bordered icon button — the system's ghost action. */
@Composable
fun GhostIconButton(
    icon: ImageVector,
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    size: Dp = 34.dp,
    iconSize: Dp = 16.dp,
    tint: Color = DashColors.Ink,
    border: Color? = DashColors.Line,
) {
    DashSurface(
        modifier = modifier.size(size),
        onClick = onClick,
        border = border,
        hoverBackground = DashColors.Hover,
        pressBackground = DashColors.SelectTint,
        contentAlignment = Alignment.Center,
        contentDescription = contentDescription,
    ) {
        DashIcon(icon = icon, size = iconSize, tint = tint, contentDescription = null)
    }
}

/** The back chevron and title that head the two pushed screens. */
@Composable
fun ScreenHeader(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        GhostIconButton(
            icon = DashIcons.ChevronLeft,
            onClick = onBack,
            contentDescription = "Back to Translate",
            size = 32.dp,
            iconSize = 15.dp,
        )
        DashText(text = title, style = screenTitle(25f, tracking = 0f))
    }
}
