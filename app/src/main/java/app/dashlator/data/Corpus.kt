package app.dashlator.data

/**
 * A bundled language: its pack metadata and the BCP-47 tag handed to the
 * platform TextToSpeech engine.
 */
data class Language(
    val code: String,
    val name: String,
    val native: String,
    val ttsTag: String,
    val rtl: Boolean,
    val size: String,
)

/**
 * One phrase in all five languages, plus romanizations for the three
 * non-Latin scripts.
 *
 * PROTOTYPE DATA. These seven phrases are the corpus the design shipped with —
 * hand-written, not sourced. A real build replaces this with a corpus per
 * audience (see "Next steps" on the canvas) behind the same accessors, and
 * swaps [text] for an ML Kit on-device Translator. Nothing above this file
 * knows where the strings come from.
 */
data class Phrase(
    val category: String,
    val en: String,
    val hi: String,
    val ar: String,
    val ur: String,
    val tl: String,
    val romanHi: String,
    val romanAr: String,
    val romanUr: String,
) {
    /** The phrase in [code], the way the canvas indexes `p[src]`. */
    fun text(code: String): String = when (code) {
        "hi" -> hi
        "ar" -> ar
        "ur" -> ur
        "tl" -> tl
        else -> en
    }

    /** The romanization for [code], or null where the script is already Latin. */
    fun roman(code: String): String? = when (code) {
        "hi" -> romanHi
        "ar" -> romanAr
        "ur" -> romanUr
        else -> null
    }
}

/** A scripted conversation turn. */
data class Turn(
    val mine: Boolean,
    val lang: String,
    val text: String,
    val translation: String,
    val translationLang: String,
)

/** One logged translation. */
data class HistoryEntry(
    val phraseIndex: Int,
    val src: String,
    val tgt: String,
    val whenLabel: String,
)

object Corpus {

    /**
     * The five bundled packs. Urdu stands in for Nepali because Google's
     * offline TTS ships an Urdu voice and ships none for Nepali — the whole
     * point of a translator that can be held out and read aloud.
     */
    val languages: List<Language> = listOf(
        Language("en", "English", "English", "en-US", rtl = false, size = "12 MB"),
        Language("hi", "Hindi", "हिन्दी", "hi-IN", rtl = false, size = "26 MB"),
        Language("ar", "Arabic", "العربية", "ar-SA", rtl = true, size = "24 MB"),
        Language("ur", "Urdu", "اردو", "ur-PK", rtl = true, size = "24 MB"),
        Language("tl", "Tagalog", "Tagalog", "fil-PH", rtl = false, size = "18 MB"),
    )

    /** Printed on the packs screen and in onboarding. */
    const val BUNDLE_SIZE = "104 MB"

    val phrases: List<Phrase> = listOf(
        Phrase(
            category = "Health",
            en = "Where is the hospital?",
            hi = "अस्पताल कहाँ है?",
            ar = "أين المستشفى؟",
            ur = "ہسپتال کہاں ہے؟",
            tl = "Nasaan ang ospital?",
            romanHi = "aspataal kahaan hai?",
            romanAr = "ayna al-mustashfa?",
            romanUr = "hospital kahaan hai?",
        ),
        Phrase(
            category = "Health",
            en = "I need help.",
            hi = "मुझे मदद चाहिए।",
            ar = "أحتاج إلى مساعدة.",
            ur = "مجھے مدد چاہیے۔",
            tl = "Kailangan ko ng tulong.",
            romanHi = "mujhe madad chaahiye.",
            romanAr = "ahtaaju ila musaa'ada.",
            romanUr = "mujhe madad chaahiye.",
        ),
        Phrase(
            category = "Work",
            en = "I have not been paid this month.",
            hi = "मुझे इस महीने वेतन नहीं मिला।",
            ar = "لم أتقاضَ راتبي هذا الشهر.",
            ur = "مجھے اس مہینے تنخواہ نہیں ملی۔",
            tl = "Hindi pa ako nabayaran ngayong buwan.",
            romanHi = "mujhe is maheene vetan nahin mila.",
            romanAr = "lam ataqaada raatibi haadha ash-shahr.",
            romanUr = "mujhe is maheene tankhaah nahin mili.",
        ),
        Phrase(
            category = "Work",
            en = "My passport is with my employer.",
            hi = "मेरा पासपोर्ट मेरे नियोक्ता के पास है।",
            ar = "جواز سفري مع صاحب العمل.",
            ur = "میرا پاسپورٹ میرے مالک کے پاس ہے۔",
            tl = "Ang pasaporte ko ay nasa amo ko.",
            romanHi = "mera paasport mere niyokta ke paas hai.",
            romanAr = "jawaaz safari ma'a saahib al-'amal.",
            romanUr = "mera paasport mere maalik ke paas hai.",
        ),
        Phrase(
            category = "Market",
            en = "How much does this cost?",
            hi = "यह कितने का है?",
            ar = "كم سعر هذا؟",
            ur = "یہ کتنے کا ہے؟",
            tl = "Magkano ito?",
            romanHi = "yah kitne ka hai?",
            romanAr = "kam si'r haadha?",
            romanUr = "yeh kitne ka hai?",
        ),
        Phrase(
            category = "Basics",
            en = "Thank you.",
            hi = "धन्यवाद।",
            ar = "شكراً.",
            ur = "شکریہ۔",
            tl = "Salamat.",
            romanHi = "dhanyavaad.",
            romanAr = "shukran.",
            romanUr = "shukriya.",
        ),
        Phrase(
            category = "Basics",
            en = "I do not understand.",
            hi = "मैं समझ नहीं पाया।",
            ar = "لا أفهم.",
            ur = "مجھے سمجھ نہیں آیا۔",
            tl = "Hindi ko maintindihan.",
            romanHi = "main samajh nahin paaya.",
            romanAr = "laa afham.",
            romanUr = "mujhe samajh nahin aaya.",
        ),
    )

    /** The phrasebook filters, in canvas order. */
    val categories: List<String> = listOf("All", "Basics", "Health", "Work", "Market")

    /** The conversation the two-sided screen opens on. */
    val openingConversation: List<Turn> = listOf(
        Turn(
            mine = false,
            lang = "ar",
            text = "هل لديك بطاقة العمل؟",
            translation = "Do you have your labour card?",
            translationLang = "en",
        ),
        Turn(
            mine = true,
            lang = "en",
            text = "It is with my employer.",
            translation = "إنها مع صاحب العمل.",
            translationLang = "ar",
        ),
    )

    /**
     * Scripted turns, cycled by the two mic buttons. Stands in for the real
     * SpeechRecognizer, which this build does not open a microphone for.
     */
    val conversationQueue: List<Turn> = listOf(
        Turn(
            mine = true,
            lang = "en",
            text = "I have not been paid this month.",
            translation = "لم أتقاضَ راتبي هذا الشهر.",
            translationLang = "ar",
        ),
        Turn(
            mine = false,
            lang = "ar",
            text = "سأتحقق مع المحاسب غداً.",
            translation = "I will check with the accountant tomorrow.",
            translationLang = "en",
        ),
        Turn(
            mine = true,
            lang = "en",
            text = "Please write that down for me.",
            translation = "من فضلك اكتب ذلك لي.",
            translationLang = "ar",
        ),
    )

    /** The history the app opens with, so the screen is never empty on first run. */
    val seedHistory: List<HistoryEntry> = listOf(
        HistoryEntry(4, "en", "ar", "Today 09:22"),
        HistoryEntry(2, "ur", "ar", "Today 08:05"),
        HistoryEntry(0, "tl", "en", "Yesterday"),
    )

    fun language(code: String): Language =
        languages.firstOrNull { it.code == code } ?: languages.first()

    /**
     * Canned scan results for the camera view: a site sign, in the language the
     * pair bar is pointed at.
     */
    fun scanHelmet(tgt: String, currentPhrase: Phrase, phraseIndex: Int): String =
        if (phraseIndex == 0) currentPhrase.text(tgt) else when (tgt) {
            "ar" -> "خوذة السلامة مطلوبة"
            "hi" -> "सुरक्षा हेलमेट आवश्यक है"
            "ur" -> "حفاظتی ہیلمٹ لازمی ہے"
            "tl" -> "Kailangan ang helmet"
            else -> "Safety helmet required"
        }

    fun scanReport(tgt: String): String = when (tgt) {
        "ar" -> "راجع مكتب الموقع"
        "hi" -> "साइट ऑफिस में रिपोर्ट करें"
        "ur" -> "سائٹ آفس میں رپورٹ کریں"
        "tl" -> "Magpunta sa site office"
        else -> "Report to site office"
    }
}
