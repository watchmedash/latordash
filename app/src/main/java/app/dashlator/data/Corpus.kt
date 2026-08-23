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

    /** Everything a search should look at: every script, plus the romanizations. */
    val searchable: String
        get() = "$en $hi $ar $ur $tl $romanHi $romanAr $romanUr"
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

    /**
     * The phrasebook.
     *
     * WHAT THIS IS AND IS NOT. The design shipped seven placeholder phrases and
     * listed "a real phrase corpus per audience, sourced not invented" as the
     * last of its Next steps. This is that corpus, and it is worth being exact
     * about how far "sourced" goes:
     *
     * - **Which phrases are here** is sourced. The Basics, Health and Papers
     *   lines follow the coverage of the Refugee Phrasebook (CC0) — a
     *   volunteer-built open corpus organised as basics/orientation, medical
     *   and juridical, for people who have just arrived somewhere and need to
     *   be understood at a counter. https://refugeephrasebook.de
     * - **The Work and Papers lines** follow what the ILO documents as the
     *   things that actually go wrong for migrant workers: unpaid and delayed
     *   wages, hours beyond contract, passport confiscation, and recruitment
     *   fees charged to the worker. Those are not hypotheticals, they are the
     *   ILO's own list of abusive practices, and they are why "I have not been
     *   paid for three months" belongs in a phrasebook next to "Thank you".
     *   https://www.ilo.org/ilo-helpdesk-questions-and-answers-business-and-labour-migration
     * - **Review status differs by language, and that is the thing to check
     *   before trusting a line.**
     *
     *   | Language | Status |
     *   | --- | --- |
     *   | Tagalog | Reviewed by a Tagalog speaker, August 2026. Confirmed as written. |
     *   | English | Source language. |
     *   | Hindi, Arabic, Urdu | Authored, then self-reviewed August 2026. **No native reviewer yet.** |
     *
     *   The self-review pass caught two classes of problem and fixed both. It is
     *   not a substitute for a native reader — it cannot catch what sounds
     *   stilted, regionally odd, or subtly rude — but the two things it found
     *   were worth finding:
     *
     *   **Gender.** Hindi and Urdu inflect the verb for the speaker's gender,
     *   and every first-person line here was written in the masculine. A woman
     *   holding this phone up was made to speak as a man. Since a large share of
     *   the people this app is for are women in domestic work, that is not a
     *   nicety. Seven lines in each language were rephrased onto constructions
     *   that do not inflect for the speaker — `mujhe ... karna hai` rather than
     *   `main ... karna chaahta hoon`. Where a line was already neutral because
     *   agreement falls on the object (`mujhe chot lagi`, `main ne fees di`), it
     *   was left alone. **Keep new phrases neutral the same way.**
     *
     *   **Ambiguity.** Unvocalised Arabic أصبت reads as both "I was injured"
     *   and "you were right". On a screen held up to a stranger there is no
     *   context to disambiguate it, so it became تعرضت لإصابة في العمل.
     *
     *   The romanizations are a pronunciation aid for someone reading aloud, not
     *   a transliteration standard, and they want a native eye too.
     *   `docs/review-tl.md` is the form the Tagalog review used; copy it per
     *   language.
     *
     * Nothing above this file knows where the strings come from: swapping this
     * for a reviewed corpus, or for an on-device model, changes no UI.
     */
    val phrases: List<Phrase> = listOf(
        // ------------------------------------------------------------ Basics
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
            category = "Basics",
            en = "I do not understand.",
            hi = "मुझे समझ नहीं आया।",
            ar = "لا أفهم.",
            ur = "مجھے سمجھ نہیں آیا۔",
            tl = "Hindi ko maintindihan.",
            romanHi = "mujhe samajh nahin aaya.",
            romanAr = "laa afham.",
            romanUr = "mujhe samajh nahin aaya.",
        ),
        Phrase(
            category = "Basics",
            en = "Please speak slowly.",
            hi = "कृपया धीरे बोलिए।",
            ar = "من فضلك تكلم ببطء.",
            ur = "براہ کرم آہستہ بولیں۔",
            tl = "Pakidahan-dahan po ang pagsasalita.",
            romanHi = "kripaya dheere boliye.",
            romanAr = "min fadlik takallam bi-but'.",
            romanUr = "braah-e-karam aahista bolen.",
        ),
        Phrase(
            category = "Basics",
            en = "Please write it down for me.",
            hi = "कृपया यह मेरे लिए लिख दीजिए।",
            ar = "من فضلك اكتب ذلك لي.",
            ur = "براہ کرم یہ میرے لیے لکھ دیں۔",
            tl = "Pakisulat po ninyo ito para sa akin.",
            romanHi = "kripaya yah mere liye likh deejiye.",
            romanAr = "min fadlik uktub dhaalika lee.",
            romanUr = "braah-e-karam yeh mere liye likh den.",
        ),
        Phrase(
            category = "Basics",
            en = "Do you speak English?",
            hi = "क्या आप अंग्रेज़ी बोलते हैं?",
            ar = "هل تتحدث الإنجليزية؟",
            ur = "کیا آپ انگریزی بولتے ہیں؟",
            tl = "Marunong po ba kayong mag-Ingles?",
            romanHi = "kya aap angrezi bolte hain?",
            romanAr = "hal tatahaddath al-injliziyya?",
            romanUr = "kya aap angrezi bolte hain?",
        ),
        Phrase(
            category = "Basics",
            en = "Please wait a moment.",
            hi = "कृपया एक पल रुकिए।",
            ar = "من فضلك انتظر لحظة.",
            ur = "براہ کرم ایک لمحہ انتظار کریں۔",
            tl = "Sandali lang po.",
            romanHi = "kripaya ek pal rukiye.",
            romanAr = "min fadlik intazir lahza.",
            romanUr = "braah-e-karam ek lamha intezaar karen.",
        ),
        Phrase(
            category = "Basics",
            en = "Where is the toilet?",
            hi = "शौचालय कहाँ है?",
            ar = "أين دورة المياه؟",
            ur = "بیت الخلا کہاں ہے؟",
            tl = "Nasaan ang banyo?",
            romanHi = "shauchaalay kahaan hai?",
            romanAr = "ayna dawrat al-miyaah?",
            romanUr = "bait-ul-khala kahaan hai?",
        ),
        Phrase(
            category = "Basics",
            en = "Where is the nearest bus stop?",
            hi = "सबसे नज़दीकी बस स्टॉप कहाँ है?",
            ar = "أين أقرب محطة حافلات؟",
            ur = "قریب ترین بس اسٹاپ کہاں ہے؟",
            tl = "Nasaan ang pinakamalapit na hintuan ng bus?",
            romanHi = "sabse nazdeeki bas stop kahaan hai?",
            romanAr = "ayna aqrab mahattat haafilaat?",
            romanUr = "qareeb-tareen bus stop kahaan hai?",
        ),

        // ------------------------------------------------------------ Health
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
            en = "I need a doctor.",
            hi = "मुझे डॉक्टर की ज़रूरत है।",
            ar = "أحتاج إلى طبيب.",
            ur = "مجھے ڈاکٹر کی ضرورت ہے۔",
            tl = "Kailangan ko ng doktor.",
            romanHi = "mujhe doctor ki zaroorat hai.",
            romanAr = "ahtaaju ila tabeeb.",
            romanUr = "mujhe doctor ki zaroorat hai.",
        ),
        Phrase(
            category = "Health",
            en = "Please call an ambulance.",
            hi = "कृपया एम्बुलेंस बुलाइए।",
            ar = "من فضلك اتصل بسيارة إسعاف.",
            ur = "براہ کرم ایمبولینس بلائیں۔",
            tl = "Pakitawag po ang ambulansya.",
            romanHi = "kripaya ambulance bulaaiye.",
            romanAr = "min fadlik ittasil bi-sayyaarat is'aaf.",
            romanUr = "braah-e-karam ambulance bulaayen.",
        ),
        Phrase(
            category = "Health",
            en = "It hurts here.",
            hi = "यहाँ दर्द होता है।",
            ar = "أشعر بألم هنا.",
            ur = "یہاں درد ہوتا ہے۔",
            tl = "Masakit dito.",
            romanHi = "yahaan dard hota hai.",
            romanAr = "ash'uru bi-alam huna.",
            romanUr = "yahaan dard hota hai.",
        ),
        Phrase(
            category = "Health",
            en = "I was injured at work.",
            hi = "मुझे काम पर चोट लगी।",
            ar = "تعرضت لإصابة في العمل.",
            ur = "مجھے کام پر چوٹ لگی۔",
            tl = "Nasugatan ako sa trabaho.",
            romanHi = "mujhe kaam par chot lagi.",
            romanAr = "ta'arradtu li-isaaba fi al-'amal.",
            romanUr = "mujhe kaam par chot lagi.",
        ),
        Phrase(
            category = "Health",
            en = "I have a fever.",
            hi = "मुझे बुखार है।",
            ar = "عندي حمى.",
            ur = "مجھے بخار ہے۔",
            tl = "May lagnat ako.",
            romanHi = "mujhe bukhaar hai.",
            romanAr = "'indi humma.",
            romanUr = "mujhe bukhaar hai.",
        ),
        Phrase(
            category = "Health",
            en = "I need medicine.",
            hi = "मुझे दवा चाहिए।",
            ar = "أحتاج إلى دواء.",
            ur = "مجھے دوا چاہیے۔",
            tl = "Kailangan ko ng gamot.",
            romanHi = "mujhe dawa chaahiye.",
            romanAr = "ahtaaju ila dawaa'.",
            romanUr = "mujhe dawa chaahiye.",
        ),
        Phrase(
            category = "Health",
            en = "I am allergic to this medicine.",
            hi = "मुझे इस दवा से एलर्जी है।",
            ar = "عندي حساسية من هذا الدواء.",
            ur = "مجھے اس دوا سے الرجی ہے۔",
            tl = "Allergic ako sa gamot na ito.",
            romanHi = "mujhe is dawa se allergy hai.",
            romanAr = "'indi hasaasiyya min haadha ad-dawaa'.",
            romanUr = "mujhe is dawa se allergy hai.",
        ),

        // -------------------------------------------------------------- Work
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
            en = "I have not been paid for three months.",
            hi = "मुझे तीन महीने से वेतन नहीं मिला।",
            ar = "لم أتقاضَ راتبي منذ ثلاثة أشهر.",
            ur = "مجھے تین مہینے سے تنخواہ نہیں ملی۔",
            tl = "Tatlong buwan na akong hindi nababayaran.",
            romanHi = "mujhe teen maheene se vetan nahin mila.",
            romanAr = "lam ataqaada raatibi mundhu thalaathat ashhur.",
            romanUr = "mujhe teen maheene se tankhaah nahin mili.",
        ),
        Phrase(
            category = "Work",
            en = "How much is my salary?",
            hi = "मेरा वेतन कितना है?",
            ar = "كم راتبي؟",
            ur = "میری تنخواہ کتنی ہے؟",
            tl = "Magkano ang sahod ko?",
            romanHi = "mera vetan kitna hai?",
            romanAr = "kam raatibi?",
            romanUr = "meri tankhaah kitni hai?",
        ),
        Phrase(
            category = "Work",
            en = "I am working more hours than my contract.",
            hi = "मुझे अनुबंध से ज़्यादा घंटे काम करना पड़ रहा है।",
            ar = "أعمل ساعات أكثر مما في عقدي.",
            ur = "مجھے معاہدے سے زیادہ گھنٹے کام کرنا پڑ رہا ہے۔",
            tl = "Mas marami akong oras na trabaho kaysa sa kontrata ko.",
            romanHi = "mujhe anubandh se zyaada ghante kaam karna pad raha hai.",
            romanAr = "a'malu saa'aat akthar mimmaa fi 'aqdi.",
            romanUr = "mujhe mu'aahide se zyaada ghante kaam karna pad raha hai.",
        ),
        Phrase(
            category = "Work",
            en = "I want to see my contract.",
            hi = "मुझे अपना अनुबंध देखना है।",
            ar = "أريد أن أرى عقدي.",
            ur = "مجھے اپنا معاہدہ دیکھنا ہے۔",
            tl = "Gusto kong makita ang kontrata ko.",
            romanHi = "mujhe apna anubandh dekhna hai.",
            romanAr = "ureedu an ara 'aqdi.",
            romanUr = "mujhe apna mu'aahida dekhna hai.",
        ),
        Phrase(
            category = "Work",
            en = "I need a day of rest.",
            hi = "मुझे एक दिन आराम चाहिए।",
            ar = "أحتاج إلى يوم راحة.",
            ur = "مجھے ایک دن آرام چاہیے۔",
            tl = "Kailangan ko ng araw ng pahinga.",
            romanHi = "mujhe ek din aaraam chaahiye.",
            romanAr = "ahtaaju ila yawm raaha.",
            romanUr = "mujhe ek din aaraam chaahiye.",
        ),
        Phrase(
            category = "Work",
            en = "This work is not safe.",
            hi = "यह काम सुरक्षित नहीं है।",
            ar = "هذا العمل غير آمن.",
            ur = "یہ کام محفوظ نہیں ہے۔",
            tl = "Hindi ligtas ang trabahong ito.",
            romanHi = "yah kaam surakshit nahin hai.",
            romanAr = "haadha al-'amal ghayr aamin.",
            romanUr = "yeh kaam mahfooz nahin hai.",
        ),
        Phrase(
            category = "Work",
            en = "I want to speak to my employer.",
            hi = "मुझे अपने नियोक्ता से बात करनी है।",
            ar = "أريد التحدث مع صاحب العمل.",
            ur = "مجھے اپنے مالک سے بات کرنی ہے۔",
            tl = "Gusto kong makausap ang amo ko.",
            romanHi = "mujhe apne niyokta se baat karni hai.",
            romanAr = "ureedu at-tahadduth ma'a saahib al-'amal.",
            romanUr = "mujhe apne maalik se baat karni hai.",
        ),

        // ------------------------------------------------------------ Papers
        Phrase(
            category = "Papers",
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
            category = "Papers",
            en = "Please return my passport.",
            hi = "कृपया मेरा पासपोर्ट लौटा दीजिए।",
            ar = "من فضلك أعد لي جواز سفري.",
            ur = "براہ کرم میرا پاسپورٹ واپس کریں۔",
            tl = "Pakibalik po ang pasaporte ko.",
            romanHi = "kripaya mera paasport lauta deejiye.",
            romanAr = "min fadlik a'id li jawaaz safari.",
            romanUr = "braah-e-karam mera paasport waapas karen.",
        ),
        Phrase(
            category = "Papers",
            en = "I need my identity card.",
            hi = "मुझे मेरा पहचान पत्र चाहिए।",
            ar = "أحتاج إلى بطاقة هويتي.",
            ur = "مجھے اپنا شناختی کارڈ چاہیے۔",
            tl = "Kailangan ko ang ID ko.",
            romanHi = "mujhe mera pahchaan patra chaahiye.",
            romanAr = "ahtaaju ila bitaaqat huwiyyati.",
            romanUr = "mujhe apna shanaakhti card chaahiye.",
        ),
        Phrase(
            category = "Papers",
            en = "I do not understand this paper. Please explain it.",
            hi = "मुझे यह कागज़ समझ नहीं आया। कृपया समझाइए।",
            ar = "لا أفهم هذه الورقة. من فضلك اشرحها.",
            ur = "مجھے یہ کاغذ سمجھ نہیں آیا۔ براہ کرم سمجھائیں۔",
            tl = "Hindi ko maintindihan ang papel na ito. Pakipaliwanag po.",
            romanHi = "mujhe yah kaagaz samajh nahin aaya. kripaya samjhaaiye.",
            romanAr = "laa afham haadhihi al-waraqa. min fadlik ishrah-haa.",
            romanUr = "mujhe yeh kaaghaz samajh nahin aaya. braah-e-karam samjhaayen.",
        ),
        Phrase(
            category = "Papers",
            en = "I want to contact my embassy.",
            hi = "मुझे अपने दूतावास से संपर्क करना है।",
            ar = "أريد الاتصال بسفارة بلدي.",
            ur = "مجھے اپنے سفارت خانے سے رابطہ کرنا ہے۔",
            tl = "Gusto kong makontak ang embahada ko.",
            romanHi = "mujhe apne dootaavaas se sampark karna hai.",
            romanAr = "ureedu al-ittisaal bi-sifaarat baladi.",
            romanUr = "mujhe apne sifaarat-khaane se raabta karna hai.",
        ),
        Phrase(
            category = "Papers",
            en = "I paid a fee to a recruitment agent.",
            hi = "मैंने भर्ती एजेंट को शुल्क दिया था।",
            ar = "دفعت رسوماً لوكيل التوظيف.",
            ur = "میں نے بھرتی ایجنٹ کو فیس دی تھی۔",
            tl = "Nagbayad ako ng bayad sa recruitment agent.",
            romanHi = "maine bharti agent ko shulk diya tha.",
            romanAr = "dafa'tu rusooman li-wakeel at-tawzeef.",
            romanUr = "main ne bharti agent ko fees di thi.",
        ),

        // ------------------------------------------------------------ Market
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
            category = "Market",
            en = "That is too expensive.",
            hi = "यह बहुत महँगा है।",
            ar = "هذا غالٍ جداً.",
            ur = "یہ بہت مہنگا ہے۔",
            tl = "Masyadong mahal iyan.",
            romanHi = "yah bahut mahanga hai.",
            romanAr = "haadha ghaalin jiddan.",
            romanUr = "yeh bahut mehnga hai.",
        ),
        Phrase(
            category = "Market",
            en = "I will take this one.",
            hi = "मुझे यही चाहिए।",
            ar = "سآخذ هذا.",
            ur = "مجھے یہی چاہیے۔",
            tl = "Kukunin ko ito.",
            romanHi = "mujhe yahi chaahiye.",
            romanAr = "sa-aakhudh haadha.",
            romanUr = "mujhe yahi chaahiye.",
        ),
        Phrase(
            category = "Market",
            en = "Do you have change?",
            hi = "क्या आपके पास छुट्टे हैं?",
            ar = "هل لديك فكة؟",
            ur = "کیا آپ کے پاس کھلے پیسے ہیں؟",
            tl = "May sukli po ba kayo?",
            romanHi = "kya aapke paas chhutte hain?",
            romanAr = "hal ladayka fakka?",
            romanUr = "kya aap ke paas khule paise hain?",
        ),
        Phrase(
            category = "Market",
            en = "Where can I buy food?",
            hi = "खाना कहाँ ख़रीद सकते हैं?",
            ar = "أين يمكنني شراء الطعام؟",
            ur = "کھانا کہاں سے خرید سکتے ہیں؟",
            tl = "Saan ako makakabili ng pagkain?",
            romanHi = "khaana kahaan khareed sakte hain?",
            romanAr = "ayna yumkinuni shiraa' at-ta'aam?",
            romanUr = "khaana kahaan se khareed sakte hain?",
        ),

        // -------------------------------------------------------------- Home
        Phrase(
            category = "Home",
            en = "Where can I get drinking water?",
            hi = "पीने का पानी कहाँ मिलेगा?",
            ar = "أين أجد ماء للشرب؟",
            ur = "پینے کا پانی کہاں ملے گا؟",
            tl = "Saan ako makakakuha ng tubig na maiinom?",
            romanHi = "peene ka paani kahaan milega?",
            romanAr = "ayna ajidu maa' lish-shurb?",
            romanUr = "peene ka paani kahaan mile ga?",
        ),
        Phrase(
            category = "Home",
            en = "There is no water where I live.",
            hi = "हमारे रहने की जगह पर पानी नहीं है।",
            ar = "لا يوجد ماء حيث أسكن.",
            ur = "ہمارے رہنے کی جگہ پر پانی نہیں ہے۔",
            tl = "Walang tubig sa tinitirhan ko.",
            romanHi = "hamaare rahne ki jagah par paani nahin hai.",
            romanAr = "laa yoojad maa' haythu askun.",
            romanUr = "hamaare rehne ki jagah par paani nahin hai.",
        ),
        Phrase(
            category = "Home",
            en = "Too many people share this room.",
            hi = "इस कमरे में बहुत ज़्यादा लोग रहते हैं।",
            ar = "يسكن في هذه الغرفة أشخاص كثيرون جداً.",
            ur = "اس کمرے میں بہت زیادہ لوگ رہتے ہیں۔",
            tl = "Masyadong maraming tao sa kwartong ito.",
            romanHi = "is kamre mein bahut zyaada log rahte hain.",
            romanAr = "yaskunu fi haadhihi al-ghurfa ashkhaas katheeroon jiddan.",
            romanUr = "is kamre mein bahut zyaada log rehte hain.",
        ),
        Phrase(
            category = "Home",
            en = "The door is locked from the outside.",
            hi = "दरवाज़ा बाहर से बंद है।",
            ar = "الباب مقفل من الخارج.",
            ur = "دروازہ باہر سے بند ہے۔",
            tl = "Nakakandado ang pinto mula sa labas.",
            romanHi = "darvaaza baahar se band hai.",
            romanAr = "al-baab muqfal min al-khaarij.",
            romanUr = "darwaaza baahar se band hai.",
        ),
    )

    /**
     * The phrasebook filters. "All" first, as the canvas has it, then the
     * categories in the order someone reaches for them: what you say to
     * anyone, then what you say when something is wrong.
     */
    val categories: List<String> =
        listOf("All", "Basics", "Health", "Work", "Papers", "Market", "Home")

    /**
     * What the Translate screen offers under the input plate.
     *
     * The canvas showed all seven phrases, because seven fit. A real corpus
     * does not, and a wall of forty chips is not a quick anything — so this is
     * the short list: the phrases that are worth having one tap away whatever
     * has gone wrong. Everything else is one tab away, and the screen says so.
     */
    val quickPhraseIndices: List<Int> = listOf(
        "Thank you.",
        "I need help.",
        "I do not understand.",
        "Please write it down for me.",
        "Where is the hospital?",
        "I have not been paid this month.",
        "My passport is with my employer.",
        "How much does this cost?",
    ).map(::indexOfEnglish)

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
        HistoryEntry(indexOfEnglish("I have not been paid this month."), "en", "ar", "Today 09:22"),
        HistoryEntry(indexOfEnglish("My passport is with my employer."), "ur", "ar", "Today 08:05"),
        HistoryEntry(indexOfEnglish("Where is the hospital?"), "tl", "en", "Yesterday"),
    )

    fun language(code: String): Language =
        languages.firstOrNull { it.code == code } ?: languages.first()

    /**
     * Looks a phrase up by its English line.
     *
     * The seeded history and any other fixed reference used to carry raw
     * indices, which silently pointed at a different phrase the moment the
     * corpus was reordered. Naming the phrase means a reorder cannot rot it —
     * and a typo fails loudly at startup instead of quietly showing the wrong
     * line.
     */
    fun indexOfEnglish(en: String): Int {
        val index = phrases.indexOfFirst { it.en == en }
        require(index >= 0) { "No phrase in the corpus with the English line: $en" }
        return index
    }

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
