package app.dashlator.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/* ------------------------------------------------------------------ marks */

/**
 * The registration marks every framed object in this system wears: a hairline
 * `+` centred on each of the four corners, 11dp across, drawn half outside the
 * border box exactly as the canvas does it.
 *
 * Marks paint outside the layout bounds, so a marked element needs ~6dp of
 * clearance from any clipping ancestor. Every call site here sits inside the
 * screens' 16dp side padding, which is ample.
 */
fun Modifier.registrationMarks(
    color: Color,
    corners: Set<Corner> = Corner.ALL,
    arm: Dp = 5.5.dp,
    thickness: Dp = 1.dp,
): Modifier = this.drawWithContent {
    drawContent()
    val a = arm.toPx()
    val w = thickness.toPx()
    corners.forEach { corner ->
        val x = if (corner == Corner.TopLeft || corner == Corner.BottomLeft) 0f else size.width
        val y = if (corner == Corner.TopLeft || corner == Corner.TopRight) 0f else size.height
        drawLine(color, Offset(x, y - a), Offset(x, y + a), strokeWidth = w)
        drawLine(color, Offset(x - a, y), Offset(x + a, y), strokeWidth = w)
    }
}

/** Which corners carry a mark. Most objects wear all four; a few wear a diagonal pair. */
enum class Corner {
    TopLeft, TopRight, BottomLeft, BottomRight;

    companion object {
        val ALL: Set<Corner> = entries.toSet()

        /** The top-left / bottom-right pair the packs summary uses. */
        val DIAGONAL: Set<Corner> = setOf(TopLeft, BottomRight)
    }
}

/** The themed keyboard-focus ring: 2dp accent, offset 2dp. Never the platform default. */
private fun Modifier.focusRing(visible: Boolean): Modifier = this.drawWithContent {
    drawContent()
    if (!visible) return@drawWithContent
    val offset = 2.dp.toPx()
    val stroke = 2.dp.toPx()
    val out = offset + stroke / 2f
    drawRect(
        color = DashColors.Accent,
        topLeft = Offset(-out, -out),
        size = Size(size.width + out * 2, size.height + out * 2),
        style = Stroke(stroke),
    )
}

/* --------------------------------------------------------------- surfaces */

/**
 * The one framed object in the system: square corners, an optional hairline
 * border, an optional set of registration marks, and — when [onClick] is
 * given — themed hover and pressed tints instead of a Material ripple.
 */
@Composable
fun DashSurface(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    background: Color = Color.Transparent,
    hoverBackground: Color? = null,
    pressBackground: Color? = null,
    border: Color? = null,
    borderWidth: Dp = 1.dp,
    marks: Color? = null,
    markCorners: Set<Corner> = Corner.ALL,
    padding: PaddingValues = PaddingValues(0.dp),
    contentAlignment: Alignment = Alignment.TopStart,
    role: Role? = Role.Button,
    contentDescription: String? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val label = contentDescription
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val hovered by interaction.collectIsHoveredAsState()
    val focused by interaction.collectIsFocusedAsState()

    val fill = when {
        onClick == null -> background
        pressed -> pressBackground ?: hoverBackground ?: background
        hovered -> hoverBackground ?: background
        else -> background
    }

    Box(
        modifier = modifier
            .background(fill)
            .then(if (border != null) Modifier.border(borderWidth, border) else Modifier)
            .then(if (marks != null) Modifier.registrationMarks(marks, markCorners) else Modifier)
            .focusRing(focused && onClick != null)
            .then(
                if (onClick != null) Modifier.clickable(
                    interactionSource = interaction,
                    indication = null,
                    enabled = enabled,
                    role = role,
                    onClick = onClick,
                ) else Modifier
            )
            // Icon-only controls carry no text for a screen reader to read, so
            // the label goes on the element itself rather than on the click.
            .then(
                if (label != null) {
                    // `this.` is load-bearing: the enclosing parameter of the
                    // same name would otherwise shadow the semantics property.
                    Modifier.semantics(mergeDescendants = true) {
                        this.contentDescription = label
                    }
                } else {
                    Modifier
                }
            )
            .padding(padding),
        contentAlignment = contentAlignment,
        content = content,
    )
}

/* ------------------------------------------------------------------- text */

/** Text, always with an explicit style — this system has no inherited defaults. */
@Composable
fun DashText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    align: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
) {
    BasicText(
        text = text,
        modifier = modifier,
        style = if (align != null) style.copy(textAlign = align) else style,
        maxLines = maxLines,
        overflow = overflow,
    )
}

/* ------------------------------------------------------------------ icons */

/**
 * Builds an [ImageVector] from raw SVG path data in the canvas's 24-unit box.
 *
 * The design's icons are Lucide-shaped outlines at stroke 1.5 with SVG's
 * default butt caps and mitre joins — which is what the prototype renders, so
 * that is what is reproduced here rather than Lucide's rounded defaults.
 */
fun strokeIcon(vararg pathData: String, strokeWidth: Float = 1.5f): ImageVector =
    ImageVector.Builder(
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        pathData.forEach { d ->
            addPath(
                pathData = PathParser().parsePathString(d).toNodes(),
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = strokeWidth,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
            )
        }
    }.build()

/** A filled-and-stroked variant, for the star in its saved state. */
fun filledIcon(pathData: String, strokeWidth: Float = 1.5f): ImageVector =
    ImageVector.Builder(
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        addPath(
            pathData = PathParser().parsePathString(pathData).toNodes(),
            fill = SolidColor(Color.Black),
            stroke = SolidColor(Color.Black),
            strokeLineWidth = strokeWidth,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter,
        )
    }.build()

/** Draws an icon at [size], tinted to [tint]. */
@Composable
fun DashIcon(
    icon: ImageVector,
    size: Dp,
    tint: Color,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
) {
    Image(
        painter = rememberVectorPainter(icon),
        contentDescription = contentDescription,
        modifier = modifier.size(size),
        colorFilter = ColorFilter.tint(tint),
    )
}
