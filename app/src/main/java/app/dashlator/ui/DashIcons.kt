package app.dashlator.ui

import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Every icon in the Dashlator canvas, transcribed from its SVG path data.
 *
 * The canvas expresses some shapes as `<circle>` / `<rect>` elements; those are
 * rewritten here as equivalent arc and line paths so the whole set can go
 * through one path parser. Geometry is unchanged.
 */
object DashIcons {

    /** Wi-fi struck through — the persistent offline chip. Drawn at stroke 2. */
    val Offline: ImageVector = strokeIcon(
        "M2 3l20 18",
        "M5 12.5a11 11 0 0 1 4-2.6",
        "M9.5 16a6 6 0 0 1 6.5-.4",
        // <circle cx="12" cy="20" r="1" />
        "M11 20a1 1 0 1 0 2 0a1 1 0 1 0-2 0",
        strokeWidth = 2f,
    )

    /** Clock — opens History from the Translate header. */
    val Clock: ImageVector = strokeIcon(
        // <circle cx="12" cy="12" r="9" />
        "M3 12a9 9 0 1 0 18 0a9 9 0 1 0-18 0",
        "M12 7v5l4 2",
    )

    /** Sliders — opens Settings from the Translate header. */
    val Sliders: ImageVector = strokeIcon(
        "M4 8h9M19 8h1M4 16h3M13 16h7",
        // <circle cx="16" cy="8" r="2.2" />
        "M13.8 8a2.2 2.2 0 1 0 4.4 0a2.2 2.2 0 1 0-4.4 0",
        // <circle cx="10" cy="16" r="2.2" />
        "M7.8 16a2.2 2.2 0 1 0 4.4 0a2.2 2.2 0 1 0-4.4 0",
    )

    /** The two-way arrows in the language pair bar. */
    val Swap: ImageVector = strokeIcon("M4 8h13l-3.5-3.5M20 16H7l3.5 3.5")

    /** Microphone with its stand — "Speak to translate". */
    val Mic: ImageVector = strokeIcon(
        // <rect x="9" y="2.5" width="6" height="11" rx="3" />
        "M9 5.5a3 3 0 0 1 6 0v5a3 3 0 0 1-6 0z",
        "M5 10.5v1a7 7 0 0 0 14 0v-1",
        "M12 19v3",
    )

    /** Microphone without the stand — the conversation turn buttons. */
    val MicShort: ImageVector = strokeIcon(
        "M9 5.5a3 3 0 0 1 6 0v5a3 3 0 0 1-6 0z",
        "M5 10.5v1a7 7 0 0 0 14 0v-1",
    )

    /** Speaker with one wave — read this side aloud. */
    val Speaker1: ImageVector = strokeIcon(
        "M11 5L6 9H3v6h3l5 4z",
        "M15.5 9.5a4 4 0 0 1 0 5",
    )

    /** Speaker with two waves — the primary "Play aloud" on the output plate. */
    val Speaker2: ImageVector = strokeIcon(
        "M11 5L6 9H3v6h3l5 4z",
        "M15.5 9.5a4 4 0 0 1 0 5",
        "M18.5 7a7.5 7.5 0 0 1 0 10",
    )

    /** Camera — opens the scan view. */
    val Camera: ImageVector = strokeIcon(
        "M3 8h3.5L8.5 6h7l2 2H21v12H3z",
        // <circle cx="12" cy="14" r="3.5" />
        "M8.5 14a3.5 3.5 0 1 0 7 0a3.5 3.5 0 1 0-7 0",
    )

    /**
     * Four corner brackets — opens reader mode.
     *
     * Not in the canvas: reader mode is one of its Next steps, so the icon is
     * drawn in the same idiom as the set, square-cornered rather than Lucide's
     * rounded `maximize`.
     */
    val Expand: ImageVector = strokeIcon(
        "M3 8V3h5",
        "M16 3h5v5",
        "M21 16v5h-5",
        "M8 21H3v-5",
    )

    /** A circling arrow — scan again after the frame came back empty. */
    val Rescan: ImageVector = strokeIcon(
        "M20 12a8 8 0 1 1-2.34-5.66",
        "M20 3v4h-4",
    )

    /** The microphone struck through — this device has no speech recogniser. */
    val MicOff: ImageVector = strokeIcon(
        "M9 5.5a3 3 0 0 1 6 0v5a3 3 0 0 1-6 0z",
        "M5 10.5v1a7 7 0 0 0 14 0v-1",
        "M12 19v3",
        "M4 3l16 18",
    )

    /** The phrasebook star, outlined. */
    private const val STAR = "M12 3.5l2.7 5.5 6 .9-4.3 4.2 1 6-5.4-2.9-5.4 2.9 1-6L3.3 9.9l6-.9z"
    val Star: ImageVector = strokeIcon(STAR)

    /** The same star, filled — a saved phrase. */
    val StarFilled: ImageVector = filledIcon(STAR)

    /** Back chevron on the pushed screens. */
    val ChevronLeft: ImageVector = strokeIcon("M15 5l-7 7 7 7")

    /** Close — the language sheet and the camera view. */
    val Close: ImageVector = strokeIcon("M6 6l12 12M18 6L6 18")

    /** Padlock — the permanent offline lock note in Settings. */
    val Lock: ImageVector = strokeIcon(
        // <rect x="4" y="10" width="16" height="11" />
        "M4 10h16v11H4z",
        "M8 10V7a4 4 0 0 1 8 0v3",
    )

    // Bottom tab bar ------------------------------------------------------

    val TabTranslate: ImageVector = strokeIcon(
        "M3 6h9M7.5 6v1.5c0 3-2 5.5-4.5 6.5M8 12c1.4 2 3.4 3 5 3.5",
        "M13 20l4.2-10L21.5 20M15 16.5h5",
    )

    val TabTalk: ImageVector = strokeIcon(
        "M4 5h11v8H8l-4 3z",
        "M9 10h11v8l-4-3h-3",
    )

    val TabPhrases: ImageVector = strokeIcon(
        "M12 4l2.5 5.2 5.5.8-4 3.9.9 5.6L12 16.9 7.1 19.5l.9-5.6-4-3.9 5.5-.8z",
    )

    val TabPacks: ImageVector = strokeIcon(
        "M12 3v11M7.5 10L12 14.5 16.5 10",
        "M4 18h16v3H4z",
    )
}
