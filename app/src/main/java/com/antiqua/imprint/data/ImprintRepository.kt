package com.antiqua.imprint.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.json.JSONArray

enum class LessonTopic(val labelEn: String, val labelFa: String) {
    ENGLISH_WORDS("Word Origin", "ریشهٔ واژگان"),
    PERSIAN_MYTHOLOGY("Ancient Iran & Shahnameh", "ایران باستان و شاهنامه"),
    GREEK_MYTHOLOGY("Greek Mythology", "اسطوره‌شناسی یونان"),
    INDIAN_MYTHOLOGY("Indian Mythology", "اساطیر و خدایان هند")
}

enum class PersianSubCategory(val titleFa: String, val titleEn: String) {
    ALL_PERSIAN("همهٔ ایران باستان", "All Ancient Iran"),
    SHAHNAMEH_EPICS("شاهنامه و تاریخ", "Shahnameh & Chronicles"),
    PERSIAN_DEITIES("ایزدان و اساطیر", "Yazatas & Cosmology")
}

enum class MythSubCategory(val titleFa: String, val titleEn: String) {
    GREEK_GODS("خدایان یونان", "Greek Gods"),
    ALL_MYTHS("همهٔ اسطوره‌ها", "All Myths"),
    HEROES_EPICS("پهلوانان و حماسه", "Heroes & Epics"),
    TITANS_METAMORPHOSES("دگردیسی و حکمت", "Myths & Wisdom")
}

enum class IndianSubCategory(val titleFa: String, val titleEn: String) {
    INDIAN_GODS("خدایان هند", "Indian Gods"),
    ALL_INDIAN("همهٔ اساطیر هند", "All Indian Myths"),
    INDIAN_EPICS("حماسه‌ها و حکمت", "Epics & Parables")
}

enum class WordSubCategory(val titleFa: String, val titleEn: String) {
    ALL_WORDS("همهٔ واژگان", "All Vocabulary"),
    PERSIAN_SILK_ROAD("فارسی و راه ابریشم", "Persian & Silk-Road"),
    MYTH_CLASSICAL("اساطیر و کلاسیک", "Mythic & Classical"),
    EPONYMS_HISTORY("نام‌آوران و تاریخ", "Eponyms & History"),
    SCIENCE_POETIC("علم، فلسفه و فاخر", "Science & Literary")
}

enum class ImprintLangMode(val label: String) {
    BILINGUAL("EN + فا"),
    ENGLISH("English"),
    PERSIAN("فارسی")
}

enum class ImprintAppTheme(
    val titleEn: String,
    val titleFa: String,
    val subtitle: String,
    val isDark: Boolean
) {
    IVORY_PAPER(
        titleEn = "Editorial Ivory",
        titleFa = "کاغذ عاجی روشن",
        subtitle = "Crisp warm paper with charcoal ink & saffron highlights",
        isDark = false
    ),
    MIDNIGHT_OBSIDIAN(
        titleEn = "Midnight Obsidian",
        titleFa = "شبانه تیره (دارک)",
        subtitle = "Restful night-reading dark slate with luminous gold",
        isDark = true
    ),
    ROYAL_SEPIA(
        titleEn = "Royal Parchment",
        titleFa = "نسخهٔ خطی سپیا",
        subtitle = "Warm museum vellum, espresso ink & crimson wax accents",
        isDark = false
    ),
    AEGEAN_SAGE(
        titleEn = "Aegean Botanical",
        titleFa = "سبز اژه و زیتونی",
        subtitle = "Calming classical olive-sage paper & deep forest slate",
        isDark = false
    )
}

data class ImprintLesson(
    val id: String,
    val topic: LessonTopic,
    val subCategory: String,
    val deityDomain: String,
    val deityDomainFa: String,
    val title: String,
    val subtitle: String,
    val persianTitle: String,
    val persianShortMeaning: String,
    val etymologyChain: String,
    val compactHookEn: String,
    val compactHookFa: String,
    val mediumInsightEn: String,
    val mediumInsightFa: String,
    val fullStoryEn: String,
    val fullStoryFa: String,
    val drawableName: String
) {
    val isGreekGod: Boolean get() = subCategory == "GREEK_GODS"
    val isIndianGod: Boolean get() = subCategory == "INDIAN_GODS"
    val isPersianDeity: Boolean get() = subCategory == "PERSIAN_DEITIES"
    val isDeity: Boolean get() = isGreekGod || isIndianGod || isPersianDeity

    fun etymologySteps(): List<String> {
        val raw = etymologyChain.split("→", "->").map { it.trim() }.filter { it.isNotEmpty() }
        return if (raw.size >= 2) raw else listOf(subtitle, etymologyChain)
    }

    fun storyScenesEn(): Pair<String, String> = splitIntoTwoScenes(fullStoryEn, mediumInsightEn)
    fun storyScenesFa(): Pair<String, String> = splitIntoTwoScenes(fullStoryFa, mediumInsightFa)

    private fun splitIntoTwoScenes(text: String, fallbackSecond: String): Pair<String, String> {
        val paragraphs = text.split("\n\n").map { it.trim() }.filter { it.isNotEmpty() }
        if (paragraphs.size >= 2) {
            val mid = (paragraphs.size + 1) / 2
            return paragraphs.subList(0, mid).joinToString("\n\n") to
                paragraphs.subList(mid, paragraphs.size).joinToString("\n\n")
        }
        val sentences = text.split(Regex("(?<=[.!?؟।])\\s+")).filter { it.isNotBlank() }
        if (sentences.size >= 2) {
            val mid = (sentences.size + 1) / 2
            return sentences.subList(0, mid).joinToString(" ") to
                sentences.subList(mid, sentences.size).joinToString(" ")
        }
        return text to fallbackSecond
    }
}

data class VisualCourse(
    val id: String,
    val title: String,
    val persianSubtitle: String,
    val description: String,
    val lessons: List<ImprintLesson>
)

class ImprintRepository private constructor(private val appContext: Context) {

    private val prefs = appContext.getSharedPreferences("antiqua_imprint_prefs", Context.MODE_PRIVATE)
    private val _revision = MutableStateFlow(0L)
    val revision: StateFlow<Long> = _revision

    val lessons: List<ImprintLesson> by lazy { loadCatalog() }
    val persianMythologyAll: List<ImprintLesson> by lazy {
        lessons.filter { it.topic == LessonTopic.PERSIAN_MYTHOLOGY }
    }
    val persianDeities: List<ImprintLesson> by lazy {
        persianMythologyAll.filter { it.isPersianDeity }
    }
    val shahnamehEpics: List<ImprintLesson> by lazy {
        persianMythologyAll.filter { !it.isPersianDeity }
    }
    val greekMythologyAll: List<ImprintLesson> by lazy {
        lessons.filter { it.topic == LessonTopic.GREEK_MYTHOLOGY }
    }
    val greekGods: List<ImprintLesson> by lazy {
        val primaryGods = greekMythologyAll.filter { it.id.startsWith("god_") }
        val otherDeities = greekMythologyAll.filter { it.isGreekGod && !it.id.startsWith("god_") }
        primaryGods + otherDeities
    }
    val indianMythologyAll: List<ImprintLesson> by lazy {
        lessons.filter { it.topic == LessonTopic.INDIAN_MYTHOLOGY }
    }
    val indianGods: List<ImprintLesson> by lazy {
        indianMythologyAll.filter { it.isIndianGod }
    }
    val vocabularyAll: List<ImprintLesson> by lazy {
        lessons.filter { it.topic == LessonTopic.ENGLISH_WORDS }
    }
    val courses: List<VisualCourse> by lazy { buildCourses(lessons) }

    private fun bumpRevision() {
        _revision.value = _revision.value + 1L
    }

    fun getNextLesson(currentId: String, poolTag: String?): ImprintLesson? {
        val pool = when {
            poolTag == "POOL_PERSIAN_ALL" -> persianMythologyAll
            poolTag == "POOL_SHAHNAMEH" -> shahnamehEpics
            poolTag == "POOL_PERSIAN_DEITIES" -> persianDeities
            poolTag == "POOL_GREEK_GODS" -> greekGods
            poolTag == "POOL_GREEK_MYTHS" -> greekMythologyAll
            poolTag == "POOL_INDIAN_GODS" -> indianGods
            poolTag == "POOL_INDIAN_MYTHS" -> indianMythologyAll
            poolTag == "POOL_WORDS_ALL" -> vocabularyAll
            poolTag == "POOL_WORDS_PERSIAN" -> vocabularyAll.filter { it.subCategory == "PERSIAN_SILK_ROAD" }
            poolTag == "POOL_WORDS_MYTH" -> vocabularyAll.filter { it.subCategory == "MYTH_CLASSICAL" }
            poolTag == "POOL_WORDS_EPONYMS" -> vocabularyAll.filter { it.subCategory == "EPONYMS_HISTORY" }
            poolTag == "POOL_WORDS_SCIENCE" -> vocabularyAll.filter { it.subCategory == "SCIENCE_POETIC" }
            poolTag != null -> courses.firstOrNull { it.id == poolTag }?.lessons ?: lessons
            else -> lessons
        }
        if (pool.isEmpty()) return null
        val idx = pool.indexOfFirst { it.id == currentId }
        return if (idx in 0 until pool.lastIndex) pool[idx + 1] else pool.first()
    }

    fun filterVocabulary(category: WordSubCategory, query: String): List<ImprintLesson> {
        val base = when (category) {
            WordSubCategory.ALL_WORDS -> vocabularyAll
            WordSubCategory.PERSIAN_SILK_ROAD -> vocabularyAll.filter { it.subCategory == "PERSIAN_SILK_ROAD" }
            WordSubCategory.MYTH_CLASSICAL -> vocabularyAll.filter { it.subCategory == "MYTH_CLASSICAL" }
            WordSubCategory.EPONYMS_HISTORY -> vocabularyAll.filter { it.subCategory == "EPONYMS_HISTORY" }
            WordSubCategory.SCIENCE_POETIC -> vocabularyAll.filter { it.subCategory == "SCIENCE_POETIC" }
        }
        return filterPoolByQuery(base, query)
    }

    fun filterPersianMythology(category: PersianSubCategory, query: String): List<ImprintLesson> {
        val base = when (category) {
            PersianSubCategory.ALL_PERSIAN -> persianMythologyAll
            PersianSubCategory.SHAHNAMEH_EPICS -> shahnamehEpics
            PersianSubCategory.PERSIAN_DEITIES -> persianDeities
        }
        return filterPoolByQuery(base, query)
    }

    fun filterGreekMythology(category: MythSubCategory, query: String): List<ImprintLesson> {
        val base = when (category) {
            MythSubCategory.GREEK_GODS -> greekGods
            MythSubCategory.ALL_MYTHS -> greekMythologyAll
            MythSubCategory.HEROES_EPICS -> greekMythologyAll.filter { it.subCategory == "HEROES_EPICS" }
            MythSubCategory.TITANS_METAMORPHOSES -> greekMythologyAll.filter { it.subCategory == "TITANS_METAMORPHOSES" }
        }
        return filterPoolByQuery(base, query)
    }

    fun filterIndianMythology(category: IndianSubCategory, query: String): List<ImprintLesson> {
        val base = when (category) {
            IndianSubCategory.INDIAN_GODS -> indianGods
            IndianSubCategory.ALL_INDIAN -> indianMythologyAll
            IndianSubCategory.INDIAN_EPICS -> indianMythologyAll.filter { !it.isIndianGod }
        }
        return filterPoolByQuery(base, query)
    }

    private fun filterPoolByQuery(base: List<ImprintLesson>, query: String): List<ImprintLesson> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return base
        return base.filter { item ->
            item.title.lowercase().contains(q) ||
                item.persianTitle.lowercase().contains(q) ||
                item.persianShortMeaning.lowercase().contains(q) ||
                item.deityDomain.lowercase().contains(q) ||
                item.deityDomainFa.lowercase().contains(q) ||
                item.subtitle.lowercase().contains(q) ||
                item.etymologyChain.lowercase().contains(q)
        }
    }

    fun getCompletedIds(): Set<String> = prefs.getStringSet(KEY_COMPLETED, emptySet()) ?: emptySet()

    fun isCompleted(id: String): Boolean = id in getCompletedIds()

    fun markCompleted(id: String) {
        val next = getCompletedIds().toMutableSet()
        if (next.add(id)) {
            prefs.edit().putStringSet(KEY_COMPLETED, next).putString(KEY_LAST_LESSON, id).apply()
            bumpRevision()
        }
    }

    fun getBookmarkedIds(): Set<String> = prefs.getStringSet(KEY_BOOKMARKS, emptySet()) ?: emptySet()

    fun isBookmarked(id: String): Boolean = id in getBookmarkedIds()

    fun toggleBookmark(id: String) {
        val next = getBookmarkedIds().toMutableSet()
        if (!next.add(id)) next.remove(id)
        prefs.edit().putStringSet(KEY_BOOKMARKS, next).apply()
        bumpRevision()
    }

    fun getLangMode(): ImprintLangMode {
        val name = prefs.getString(KEY_LANG_MODE, ImprintLangMode.BILINGUAL.name)
        return runCatching { ImprintLangMode.valueOf(name!!) }.getOrDefault(ImprintLangMode.BILINGUAL)
    }

    fun cycleLangMode(): ImprintLangMode {
        val entries = ImprintLangMode.entries
        val next = entries[(getLangMode().ordinal + 1) % entries.size]
        prefs.edit().putString(KEY_LANG_MODE, next.name).apply()
        bumpRevision()
        return next
    }

    fun setLangMode(mode: ImprintLangMode) {
        prefs.edit().putString(KEY_LANG_MODE, mode.name).apply()
        bumpRevision()
    }

    fun getAppTheme(): ImprintAppTheme {
        val name = prefs.getString("imprint_app_theme_v5", ImprintAppTheme.MIDNIGHT_OBSIDIAN.name)
        return runCatching { ImprintAppTheme.valueOf(name!!) }.getOrDefault(ImprintAppTheme.MIDNIGHT_OBSIDIAN)
    }

    fun setAppTheme(theme: ImprintAppTheme) {
        prefs.edit().putString("imprint_app_theme_v5", theme.name).apply()
        bumpRevision()
    }

    fun isSectionIdentityEnabled(): Boolean =
        prefs.getBoolean("imprint_section_identity_v5", true)

    fun setSectionIdentityEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("imprint_section_identity_v5", enabled).apply()
        bumpRevision()
    }

    fun cycleAppTheme(): ImprintAppTheme {
        val entries = ImprintAppTheme.entries
        val next = entries[(getAppTheme().ordinal + 1) % entries.size]
        setAppTheme(next)
        return next
    }

    fun getResumeLesson(): ImprintLesson {
        val completed = getCompletedIds()
        val lastId = prefs.getString(KEY_LAST_LESSON, null)
        if (lastId != null) {
            val idx = lessons.indexOfFirst { it.id == lastId }
            if (idx >= 0) {
                val candidate = lessons[(idx + 1) % lessons.size]
                if (candidate.id !in completed) return candidate
            }
        }
        return lessons.firstOrNull { it.id !in completed } ?: lessons.first()
    }

    fun getDailyVisualStream(limit: Int = 14): List<ImprintLesson> {
        val completed = getCompletedIds()
        val uncompleted = lessons.filter { it.id !in completed }
        val pAll = uncompleted.filter { it.topic == LessonTopic.PERSIAN_MYTHOLOGY }
        val gGods = uncompleted.filter { it.isGreekGod }
        val iGods = uncompleted.filter { it.isIndianGod }
        val words = uncompleted.filter { it.topic == LessonTopic.ENGLISH_WORDS }
        val gMyths = uncompleted.filter { it.topic == LessonTopic.GREEK_MYTHOLOGY && !it.isGreekGod }
        val mixed = ArrayList<ImprintLesson>(limit)
        var i = 0
        while (mixed.size < limit && (i < pAll.size || i < words.size || i < gGods.size || i < iGods.size || i < gMyths.size)) {
            if (mixed.size < limit && i < pAll.size) mixed.add(pAll[i])
            if (mixed.size < limit && i < gGods.size) mixed.add(gGods[i])
            if (mixed.size < limit && i < iGods.size) mixed.add(iGods[i])
            if (mixed.size < limit && i < words.size) mixed.add(words[i])
            if (mixed.size < limit && i < gMyths.size) mixed.add(gMyths[i])
            i++
        }
        return if (mixed.isNotEmpty()) mixed else lessons.take(limit)
    }

    fun searchLessons(
        query: String,
        topicFilter: LessonTopic?,
        onlySaved: Boolean,
        onlyCompleted: Boolean = false
    ): List<ImprintLesson> {
        val q = query.trim().lowercase()
        val saved = getBookmarkedIds()
        val done = getCompletedIds()
        return lessons.filter { item ->
            if (topicFilter != null && item.topic != topicFilter) return@filter false
            if (onlySaved && item.id !in saved) return@filter false
            if (onlyCompleted && item.id !in done) return@filter false
            if (q.isEmpty()) return@filter true
            item.title.lowercase().contains(q) ||
                item.subtitle.lowercase().contains(q) ||
                item.persianTitle.lowercase().contains(q) ||
                item.persianShortMeaning.lowercase().contains(q) ||
                item.deityDomain.lowercase().contains(q) ||
                item.deityDomainFa.lowercase().contains(q) ||
                item.etymologyChain.lowercase().contains(q) ||
                item.compactHookEn.lowercase().contains(q)
        }
    }

    private fun buildCourses(all: List<ImprintLesson>): List<VisualCourse> {
        val allWords = all.filter { it.topic == LessonTopic.ENGLISH_WORDS }
        val easternWords = allWords.filter { it.subCategory == "PERSIAN_SILK_ROAD" }
        val mythicWords = allWords.filter { it.subCategory == "MYTH_CLASSICAL" }
        val eponymWords = allWords.filter { it.subCategory == "EPONYMS_HISTORY" }
        val sciencePoeticWords = allWords.filter { it.subCategory == "SCIENCE_POETIC" }

        val heroMyths = greekMythologyAll.filter { !it.isGreekGod && it.subCategory == "HEROES_EPICS" }
        val wisdomMyths = greekMythologyAll.filter { !it.isGreekGod && it.subCategory != "HEROES_EPICS" }
        val indEpicsList = indianMythologyAll.filter { !it.isIndianGod }

        return listOf(
            VisualCourse(
                id = "course_eastern_words",
                title = "Persian, Sanskrit & Silk-Road Words in English",
                persianSubtitle = "واژگانِ انگلیسی با ریشهٔ فارسی، سانسکریت و راهِ ابریشم",
                description = "57 illustrated etymologies: Paradise, Serendipity, Algebra, Algorithm, Checkmate, Turban & Tulip, Balcony, Peach, Khaki, Seersucker, Borax, Avatar, Mantra & Karma.",
                lessons = easternWords
            ),
            VisualCourse(
                id = "course_myth_words",
                title = "Mythological & Classical Word Origins",
                persianSubtitle = "واژگانِ برآمده از اساطیر و آیین‌های یونان و روم",
                description = "43 visual stories tracing Catharsis, Hubris, Lethargy, Hypnosis, Amnesia & Amnesty, Charisma, Tantalize, Odyssey, Candidate, Salary & Rubicon.",
                lessons = mythicWords
            ),
            VisualCourse(
                id = "course_science_poetic_words",
                title = "Science, Philosophy & Literary Vocabulary Gems",
                persianSubtitle = "واژگانِ فاخر علمی، فلسفی و ادبی (Academic & Literary)",
                description = "41 high-register gems: Petrichor, Ephemeral, Liminal, Palimpsest, Kaleidoscope, Placebo, Solstice & Equinox, Perspicacious, Ubiquitous, Vernacular & Quintessence.",
                lessons = sciencePoeticWords
            ),
            VisualCourse(
                id = "course_eponym_words",
                title = "Eponyms: Historical Figures & Famous Inventions",
                persianSubtitle = "واژگانِ نام‌آوران: شخصیت‌ها، اختراعات و رخدادهای تاریخی",
                description = "39 human stories behind Platonic, Epicurean, Procrustean, Machiavellian, Braille, Pasteurize, Saxophone, Sandwich, Dunce, Gerrymander, Boycott & Maverick.",
                lessons = eponymWords
            ),
            VisualCourse(
                id = "course_shahnameh_epics",
                title = "Ferdowsi's Shahnameh & Ancient Iranian Chronicles",
                persianSubtitle = "شاهنامهٔ فردوسی، پهلوانان و تاریخِ ایران باستان",
                description = "Visual chapters of Ferdowsi, Jamshid, Kaveh, Arash, Zal & Simurgh, Tahmineh, Rostam & Sohrab, Siavash, Cyrus, Persepolis, Behistun, Pasargadae & Zurkhaneh.",
                lessons = shahnamehEpics
            ),
            VisualCourse(
                id = "course_persian_deities",
                title = "Yazatas, Faravahar & Cosmology of Ancient Iran",
                persianSubtitle = "ایزدان، فروهر، فرّ ایزدی و جشن‌های ایران باستان",
                description = "Ahura Mazda, the Amesha Spentas, Mithra (Mehr), Anahita, Tishtrya (Tir), Bahram, Sorush, Faravahar, and Nowruz/Yalda/Sadeh.",
                lessons = persianDeities
            ),
            VisualCourse(
                id = "course_greek_gods",
                title = "Greek Gods: Olympus, Titans & Cosmos",
                persianSubtitle = "خدایان یونان باستان، تایتان‌ها و کوه المپ",
                description = "40 illustrated 5-slide profiles of Olympian, primordial, and cosmic Greek deities.",
                lessons = greekGods
            ),
            VisualCourse(
                id = "course_indian_gods",
                title = "Indian Gods of Vedas & Trimurti",
                persianSubtitle = "خدایان هند باستان، تریمورتی و ایزدان ودایی",
                description = "20 visual profiles of Shiva, Vishnu, Brahma, Saraswati, Ganesha, Lakshmi, Durga, Kali, Kubera, Indra, Agni, Surya, Varuna-Mitra & Yama.",
                lessons = indianGods
            ),
            VisualCourse(
                id = "course_indian_epics",
                title = "Indian Epics: Mahabharata, Ramayana & Panchatantra",
                persianSubtitle = "حماسه‌ها، بهگود گیتا، اوپانیشادها و حکمتِ هند باستان",
                description = "Bhagavad Gita's Chariot, Draupadi's Riddle, Sita & the Golden Deer, Vikram & Vetala, Samudra Manthan, Savitri, Nachiketa & Kalila wa Dimna.",
                lessons = indEpicsList
            ),
            VisualCourse(
                id = "course_epic_odysseys",
                title = "Epic Voyages, Heroes & Labours",
                persianSubtitle = "سفرهای حماسی و پهلوانانِ اساطیر یونان",
                description = "Visual chapters through Homer's Iliad and Odyssey, Laocoön at Troy, Alexander & Bucephalus, Heracles's labours & heroic quests.",
                lessons = heroMyths
            ),
            VisualCourse(
                id = "course_metamorphoses_wisdom",
                title = "Metamorphoses & Philosophical Parables",
                persianSubtitle = "اسطوره‌های دگردیسی، فلسفه و حکمتِ یونان",
                description = "Bite-sized visual stories of Orpheus, Psyche, Plato's Cave, the Ship of Theseus, and ancient wisdom.",
                lessons = wisdomMyths
            )
        )
    }

    private fun loadCatalog(): List<ImprintLesson> {
        val parsed = runCatching {
            val raw = appContext.assets.open("antiqua_catalog.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
            val arr = JSONArray(raw)
            val list = ArrayList<ImprintLesson>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                runCatching {
                    val topicStr = obj.optString("topic", "ENGLISH_WORDS")
                    val topic = when (topicStr) {
                        "PERSIAN_MYTHOLOGY" -> LessonTopic.PERSIAN_MYTHOLOGY
                        "GREEK_MYTHOLOGY" -> LessonTopic.GREEK_MYTHOLOGY
                        "INDIAN_MYTHOLOGY" -> LessonTopic.INDIAN_MYTHOLOGY
                        else -> LessonTopic.ENGLISH_WORDS
                    }
                    val defaultSub = when (topic) {
                        LessonTopic.PERSIAN_MYTHOLOGY -> "SHAHNAMEH_EPICS"
                        LessonTopic.GREEK_MYTHOLOGY -> "TITANS_METAMORPHOSES"
                        LessonTopic.INDIAN_MYTHOLOGY -> "INDIAN_EPICS"
                        LessonTopic.ENGLISH_WORDS -> "WORD"
                    }
                    val compactEn = obj.optString("compactWording")
                    val mediumEn = obj.optString("mediumWording").ifBlank { compactEn }
                    val fullEn = obj.optString("fullStoryEn").ifBlank { mediumEn }
                    val shortFa = obj.optString("persianShortMeaning")
                    val compactFa = obj.optString("persianCompactWording").ifBlank { shortFa }
                    val mediumFa = obj.optString("persianMediumWording").ifBlank { compactFa }
                    val fullFa = obj.optString("fullStoryFa").ifBlank { mediumFa }

                    val item = ImprintLesson(
                        id = obj.optString("id", "lesson_$i"),
                        topic = topic,
                        subCategory = obj.optString("subCategory", defaultSub),
                        deityDomain = obj.optString("deityDomain", ""),
                        deityDomainFa = obj.optString("deityDomainFa", ""),
                        title = obj.optString("title"),
                        subtitle = obj.optString("subtitle"),
                        persianTitle = obj.optString("persianTitle"),
                        persianShortMeaning = shortFa,
                        etymologyChain = obj.optString("etymologyChain"),
                        compactHookEn = compactEn,
                        compactHookFa = compactFa,
                        mediumInsightEn = mediumEn,
                        mediumInsightFa = mediumFa,
                        fullStoryEn = fullEn,
                        fullStoryFa = fullFa,
                        drawableName = obj.optString("drawableName", "plate_serendipity")
                    )
                    if (item.title.isNotBlank()) list.add(item)
                }
            }
            list
        }.getOrNull()

        if (!parsed.isNullOrEmpty()) return parsed

        return listOf(
            ImprintLesson(
                id = "god_zeus",
                topic = LessonTopic.GREEK_MYTHOLOGY,
                subCategory = "GREEK_GODS",
                deityDomain = "Sky, Thunder & Hospitality",
                deityDomainFa = "خدای آسمان و آذرخش",
                title = "Zeus — Lord of Sky & Thunderbolt",
                subtitle = "King of Mount Olympus",
                persianTitle = "زئوس — فرمانروای آسمان و کوه المپ",
                persianShortMeaning = "پادشاه ایزدان المپ و نگهبان سوگند و مهمان‌نوازی",
                etymologyChain = "*Dyeu-pater → Zeus",
                compactHookEn = "Ruler of Olympus wielding the Cyclopes' thunderbolt.",
                compactHookFa = "فرمانروای المپ و دارندهٔ آذرخش.",
                mediumInsightEn = "Zeus upheld Xenia—the sacred law protecting guests and travellers.",
                mediumInsightFa = "زئوس پشتیبان قانون مقدس مهمان‌نوازی در یونان باستان بود.",
                fullStoryEn = "Rescued as an infant on Crete, Zeus freed his siblings and ruled Mount Olympus.",
                fullStoryFa = "زئوس در غار کرت پرورش یافت، خواهران و برادرانش را رها کرد و فرمانروای المپ شد.",
                drawableName = "plate_god_zeus"
            )
        )
    }

    companion object {
        private const val KEY_COMPLETED = "completed_lesson_ids"
        private const val KEY_BOOKMARKS = "bookmarked_lesson_ids"
        private const val KEY_LANG_MODE = "imprint_lang_mode"
        private const val KEY_LAST_LESSON = "last_completed_lesson_id"

        @Volatile
        private var INSTANCE: ImprintRepository? = null

        fun getInstance(context: Context): ImprintRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: ImprintRepository(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
