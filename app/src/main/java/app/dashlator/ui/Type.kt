package app.dashlator.ui

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import app.dashlator.R

/**
 * Barlow Condensed for headings over Barlow for body — the Industry pairing.
 *
 * The bundled faces carry Latin only. Devanagari, Arabic and Urdu fall through
 * to the platform's Noto fallbacks (Devanagari and Naskh Arabic ship on every
 * Android build; Nastaliq is present on most). That is deliberate: shipping
 * three script families would add ~2 MB for glyphs the system already has, and
 * the design's own type rule only ever governs the Latin.
 */
val Barlow = FontFamily(
    Font(R.font.barlow_regular, FontWeight.Normal),
    Font(R.font.barlow_medium, FontWeight.Medium),
    Font(R.font.barlow_bold, FontWeight.Bold),
)

val BarlowCondensed = FontFamily(
    Font(R.font.barlow_condensed_regular, FontWeight.Normal),
    Font(R.font.barlow_condensed_semibold, FontWeight.SemiBold),
)

/**
 * Body copy in Barlow. [size] is the design's CSS px read as sp; [lineHeight]
 * defaults to the sheet's 1.55 body leading.
 */
fun body(
    size: Float,
    color: Color,
    weight: FontWeight = FontWeight.Normal,
    lineHeight: Float = size * 1.55f,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    italic: Boolean = false,
    direction: TextDirection = TextDirection.Content,
): TextStyle = TextStyle(
    fontFamily = Barlow,
    fontWeight = weight,
    fontStyle = if (italic) FontStyle.Italic else FontStyle.Normal,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = letterSpacing,
    color = color,
    textDirection = direction,
)

/** Headings and interface chrome in Barlow Condensed. */
fun cond(
    size: Float,
    color: Color,
    weight: FontWeight = FontWeight.Normal,
    lineHeight: Float = size * 1.2f,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    direction: TextDirection = TextDirection.Content,
): TextStyle = TextStyle(
    fontFamily = BarlowCondensed,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = letterSpacing,
    color = color,
    textDirection = direction,
)

/**
 * The recurring uppercase kicker: Barlow Condensed, wide tracking, small.
 * Used for plate labels, section headers and the offline chip.
 */
fun kicker(
    size: Float = 10f,
    color: Color = DashColors.Ink50,
    tracking: Float = .12f,
    weight: FontWeight = FontWeight.Normal,
): TextStyle = cond(
    size = size,
    color = color,
    weight = weight,
    lineHeight = size * 1.25f,
    letterSpacing = tracking.em,
)

/**
 * The canvas's `dir="rtl"` / `dir="ltr"`. Set on the text style rather than by
 * flipping layout direction, so an Arabic line reads right-to-left inside a
 * plate whose chrome stays where the design put it.
 */
fun textDirection(rtl: Boolean): TextDirection =
    if (rtl) TextDirection.Rtl else TextDirection.Ltr

/**
 * The editable counterpart of [textDirection], for the input plate.
 *
 * Corpus output is known-language text, so it takes its language's direction
 * flat. Typing is mixed: someone writing Arabic still types Latin digits, a
 * site name or a phone number, and forcing the paragraph to RTL throws that
 * run's punctuation to the wrong end mid-keystroke. Resolving by the first
 * strong character and falling back to the language's own direction keeps the
 * caret where the writer expects it while an Arabic field still starts empty
 * at the right edge.
 */
fun editorDirection(rtl: Boolean): TextDirection =
    if (rtl) TextDirection.ContentOrRtl else TextDirection.ContentOrLtr

/** Screen titles — `h2` at 27sp on the tabbed screens, 25sp on pushed ones. */
fun screenTitle(size: Float = 27f, tracking: Float = -.01f): TextStyle = cond(
    size = size,
    color = DashColors.Ink,
    weight = FontWeight.SemiBold,
    lineHeight = size * 1.1f,
    letterSpacing = tracking.em,
)

/** The solid and outlined action buttons. */
fun buttonLabel(size: Float = 14f, color: Color, tracking: Float? = null): TextStyle = cond(
    size = size,
    color = color,
    weight = FontWeight.SemiBold,
    lineHeight = size * 1.1f,
    letterSpacing = tracking?.em ?: TextUnit.Unspecified,
)
