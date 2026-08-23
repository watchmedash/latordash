package app.dashlator.ui

import androidx.compose.ui.graphics.Color

/**
 * Industry design system — the mono steel-blue wireframe palette.
 *
 * Values are lifted verbatim from the Dashlator canvas so the app and the
 * design stay in step. The design uses `rgba(ink, a)` for every muted tone
 * rather than a second grey ramp, so the alpha helpers below are the palette,
 * not a convenience.
 */
object DashColors {
    /** `--color-bg` — the paper ground. */
    val Bg = Color(0xFFF2F2F3)

    /** `--color-text` — the ink everything is drawn in. */
    val Ink = Color(0xFF1D1F20)

    /** `--color-accent` — the single steel accent; the only fill on the board. */
    val Accent = Color(0xFF5980A6)

    /** Accent hover, one step warm of base. */
    val AccentHover = Color(0xFF597EA3)

    /** Accent pressed / accent text on the light ground (meets contrast for copy). */
    val AccentDeep = Color(0xFF416180)

    /** The deep accent field — camera chrome and the modal scrim. */
    val AccentDark = Color(0xFF1D2D3D)

    /** Tag foreground on an accent tint. */
    val TagFg = Color(0xFF2C455D)

    /** Paper reversed out of the accent. */
    val OnAccent = Bg

    // Hairlines and rules ---------------------------------------------------
    val Line = Ink.copy(alpha = .16f)
    val LineSoft = Ink.copy(alpha = .12f)
    val LineAccent = Accent.copy(alpha = .30f)

    // Registration marks ----------------------------------------------------
    val Mark = Ink.copy(alpha = .45f)
    val MarkAccent = Accent.copy(alpha = .75f)

    // Muted ink -------------------------------------------------------------
    val Ink75 = Ink.copy(alpha = .75f)
    val Ink70 = Ink.copy(alpha = .70f)
    val Ink65 = Ink.copy(alpha = .65f)
    val Ink62 = Ink.copy(alpha = .62f)
    val Ink60 = Ink.copy(alpha = .60f)
    val Ink55 = Ink.copy(alpha = .55f)
    val Ink50 = Ink.copy(alpha = .50f)
    val Ink45 = Ink.copy(alpha = .45f)
    val Ink35 = Ink.copy(alpha = .35f)
    val Ink28 = Ink.copy(alpha = .28f)

    // Tints -----------------------------------------------------------------
    /** Hover wash on a ghost control. */
    val Hover = Ink.copy(alpha = .06f)
    /** The slightly lighter wash the pair bar's two halves take. */
    val HoverPair = Ink.copy(alpha = .05f)
    /** Row hover in lists. */
    val HoverSoft = Ink.copy(alpha = .04f)
    /** The output plate's field. */
    val PlateTint = Accent.copy(alpha = .07f)
    /** A turn you spoke, in conversation. */
    val TurnTint = Accent.copy(alpha = .09f)
    /** Selected chip / selected language row. */
    val SelectTint = Accent.copy(alpha = .12f)
    /** Selected quick-phrase chip and the "Bundled" tag. */
    val SelectTintStrong = Accent.copy(alpha = .16f)
    /** Pressed accent-outline control and the romanization toggle when on. */
    val AccentTint18 = Accent.copy(alpha = .18f)
    val AccentTint14 = Accent.copy(alpha = .14f)
    /** The steel wash behind the offline chip's border. */
    val ChipBorder = Accent.copy(alpha = .50f)

    /** The field behind the permanent offline-lock note in Settings. */
    val LockTint = Accent.copy(alpha = .08f)

    /** The scrim under the voice and language sheets. */
    val Scrim = AccentDark.copy(alpha = .55f)

    // Camera chrome ---------------------------------------------------------
    val PaperOnDark35 = Bg.copy(alpha = .35f)
    val PaperOnDark30 = Bg.copy(alpha = .30f)
    val PaperOnDark50 = Bg.copy(alpha = .50f)
    val PaperOnDark05 = Bg.copy(alpha = .05f)
    val ScanBox = Accent.copy(alpha = .90f)
    val ScanBoxFill = AccentDark.copy(alpha = .70f)
}
