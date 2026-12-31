package com.antiqua.imprint.ui

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antiqua.imprint.data.ImprintAppTheme
import com.antiqua.imprint.data.ImprintLangMode
import com.antiqua.imprint.data.ImprintLesson
import com.antiqua.imprint.data.ImprintRepository
import com.antiqua.imprint.data.LessonTopic
import com.antiqua.imprint.data.VisualCourse

class ImprintMainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            val repo = remember { ImprintRepository.getInstance(this) }
            val revision by repo.revision.collectAsState()
            val typography = remember { antiquaTypography() }

            AntiquaImprintApp(
                repo = repo,
                revision = revision,
                typography = typography,
                onUpdateSystemBars = { isDark ->
                    if (isDark) {
                        enableEdgeToEdge(
                            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
                            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                        )
                    } else {
                        enableEdgeToEdge(
                            statusBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
                            navigationBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                        )
                    }
                }
            )
        }
    }
}

@Composable
fun AntiquaImprintApp(
    repo: ImprintRepository,
    revision: Long,
    typography: androidx.compose.material3.Typography = remember { antiquaTypography() },
    onUpdateSystemBars: (Boolean) -> Unit = {}
) {
    // 0 = امروز, 1 = ایران, 2 = یونان, 3 = هند, 4 = واژگان
    var selectedTab by remember { mutableIntStateOf(1) }
    var librarySubMode by remember { mutableIntStateOf(0) } // 0 = Lexicon, 1 = Courses, 2 = Themes
    var showThemesOverlay by remember { mutableStateOf(false) }
    var activeLesson by remember { mutableStateOf<ImprintLesson?>(null) }
    var lastLessonSnapshot by remember { mutableStateOf<ImprintLesson?>(null) }
    var activePoolTag by remember { mutableStateOf<String?>(null) }
    var expandedCourseId by remember { mutableStateOf<String?>("course_eastern_words") }

    if (activeLesson != null) lastLessonSnapshot = activeLesson

    val completedIds = remember(revision) { repo.getCompletedIds() }
    val savedIds = remember(revision) { repo.getBookmarkedIds() }
    val langMode = remember(revision) { repo.getLangMode() }
    val currentTheme = remember(revision) { repo.getAppTheme() }
    val sectionIdentityOn = remember(revision) { repo.isSectionIdentityEnabled() }

    val basePalette = remember(currentTheme) { ImprintPalette.forTheme(currentTheme) }
    val activeIdentity = remember(sectionIdentityOn, activeLesson, showThemesOverlay, selectedTab, librarySubMode) {
        when {
            !sectionIdentityOn -> null
            activeLesson != null -> SectionIdentity.forTopic(activeLesson!!.topic)
            showThemesOverlay || (selectedTab == 4 && librarySubMode == 2) -> null
            else -> SectionIdentity.forTab(selectedTab)
        }
    }
    val targetPalette = remember(activeIdentity, basePalette) {
        activeIdentity?.palette(basePalette) ?: basePalette
    }
    val pal = animatePalette(targetPalette)

    LaunchedEffect(targetPalette.theme.isDark) {
        onUpdateSystemBars(targetPalette.theme.isDark)
    }

    BackHandler(enabled = showThemesOverlay && activeLesson == null) {
        showThemesOverlay = false
    }

    CompositionLocalProvider(LocalImprintPalette provides pal) {
        MaterialTheme(colorScheme = pal.toColorScheme(), typography = typography) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(sectionBrush(activeIdentity, pal))
                    .sectionOrnament(activeIdentity, pal.accentGold)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Sleek museum header bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 18.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Antiqua Visual",
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 21.sp,
                                letterSpacing = 0.5.sp,
                                color = pal.primaryInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${toPersianDigits(repo.lessons.size)} درس تصویری · ایران، یونان، هند و واژگان",
                                fontSize = 11.sp,
                                color = pal.mutedInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = pal.primaryInk.copy(alpha = 0.08f),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, pal.primaryInk.copy(alpha = 0.14f)),
                                modifier = Modifier.clickable { repo.cycleLangMode() }
                            ) {
                                Text(
                                    text = langMode.label,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = pal.primaryInk,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                                )
                            }

                            Surface(
                                color = if (showThemesOverlay) pal.primaryBtnBg else pal.primaryInk.copy(alpha = 0.08f),
                                shape = CircleShape,
                                border = BorderStroke(1.dp, pal.accentGold.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .size(36.dp)
                                    .clickable { showThemesOverlay = !showThemesOverlay }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Default.Palette,
                                        contentDescription = "Themes",
                                        tint = if (showThemesOverlay) pal.primaryBtnFg else pal.accentGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            Surface(
                                color = pal.primaryInk.copy(alpha = 0.08f),
                                shape = CircleShape,
                                border = BorderStroke(1.dp, pal.primaryInk.copy(alpha = 0.14f)),
                                modifier = Modifier
                                    .size(36.dp)
                                    .clickable {
                                        showThemesOverlay = false
                                        librarySubMode = 0
                                        selectedTab = 4
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Default.Search,
                                        contentDescription = "Search",
                                        tint = pal.primaryInk,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Quick-jump section chips (ایران، یونان، هند، واژه‌ها)
                    if (!showThemesOverlay) {
                        TopSectionPillsRow(
                            selectedTab = selectedTab,
                            onSelectTab = {
                                showThemesOverlay = false
                                selectedTab = it
                            }
                        )
                    }

                    // Animated main tab content
                    val pageState = if (showThemesOverlay) -1 else selectedTab
                    AnimatedContent(
                        targetState = pageState,
                        transitionSpec = {
                            val dir = if (targetState > initialState) -1 else 1
                            (slideInHorizontally(tween(320)) { dir * it / 7 } + fadeIn(tween(300))) togetherWith
                                (slideOutHorizontally(tween(260)) { -dir * it / 9 } + fadeOut(tween(220)))
                        },
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        label = "main_tab_transition"
                    ) { tab ->
                        when (tab) {
                            -1 -> ImprintThemesTab(
                                currentTheme = currentTheme,
                                langMode = langMode,
                                sectionIdentityEnabled = sectionIdentityOn,
                                onToggleSectionIdentity = { repo.setSectionIdentityEnabled(it) },
                                onSelectTheme = { repo.setAppTheme(it) },
                                onSelectLangMode = { repo.setLangMode(it) },
                                onCloseSheet = { showThemesOverlay = false }
                            )
                            0 -> TodayVisualStreamTab(
                                repo = repo,
                                revision = revision,
                                completedIds = completedIds,
                                savedIds = savedIds,
                                langMode = langMode,
                                onStartLesson = { lesson, pool ->
                                    activePoolTag = pool
                                    activeLesson = lesson
                                },
                                onOpenPersianMythology = { selectedTab = 1 },
                                onOpenGreekMythology = { selectedTab = 2 },
                                onOpenIndianMythology = { selectedTab = 3 },
                                onOpenWordsLibrary = {
                                    librarySubMode = 0
                                    selectedTab = 4
                                },
                                onOpenCourses = {
                                    librarySubMode = 1
                                    selectedTab = 4
                                }
                            )
                            1 -> PersianMythologySectionTab(
                                repo = repo,
                                revision = revision,
                                completedIds = completedIds,
                                savedIds = savedIds,
                                onToggleBookmark = { repo.toggleBookmark(it) },
                                onStartLesson = { lesson, pool ->
                                    activePoolTag = pool
                                    activeLesson = lesson
                                }
                            )
                            2 -> GreekMythologySectionTab(
                                repo = repo,
                                revision = revision,
                                completedIds = completedIds,
                                savedIds = savedIds,
                                onToggleBookmark = { repo.toggleBookmark(it) },
                                onStartLesson = { lesson, pool ->
                                    activePoolTag = pool
                                    activeLesson = lesson
                                }
                            )
                            3 -> IndianMythologySectionTab(
                                repo = repo,
                                revision = revision,
                                completedIds = completedIds,
                                savedIds = savedIds,
                                onToggleBookmark = { repo.toggleBookmark(it) },
                                onStartLesson = { lesson, pool ->
                                    activePoolTag = pool
                                    activeLesson = lesson
                                }
                            )
                            else -> WordsAndCoursesHubTab(
                                repo = repo,
                                revision = revision,
                                subMode = librarySubMode,
                                onChangeSubMode = { librarySubMode = it },
                                completedIds = completedIds,
                                savedIds = savedIds,
                                currentTheme = currentTheme,
                                langMode = langMode,
                                sectionIdentityEnabled = sectionIdentityOn,
                                onToggleSectionIdentity = { repo.setSectionIdentityEnabled(it) },
                                expandedCourseId = expandedCourseId,
                                onToggleExpandCourse = { id -> expandedCourseId = if (expandedCourseId == id) null else id },
                                onSelectTheme = { repo.setAppTheme(it) },
                                onSelectLangMode = { repo.setLangMode(it) },
                                onStartLesson = { lesson, pool ->
                                    activePoolTag = pool
                                    activeLesson = lesson
                                }
                            )
                        }
                    }
                }

                // Bottom soft vignette + Floating Glass Pill Navigation Bar
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, pal.paperBg.copy(alpha = 0.88f), pal.paperBg)
                            )
                        )
                ) {
                    GlassBottomBar(
                        selectedTab = if (showThemesOverlay) -1 else selectedTab,
                        onSelectTab = {
                            showThemesOverlay = false
                            selectedTab = it
                        }
                    )
                }

                // Animated Full-Screen 5-Slide Reader Overlay
                AnimatedVisibility(
                    visible = activeLesson != null,
                    enter = fadeIn(tween(260)) + scaleIn(tween(280), initialScale = 0.96f),
                    exit = fadeOut(tween(220)) + scaleOut(tween(220), targetScale = 0.97f)
                ) {
                    val displayed = activeLesson ?: lastLessonSnapshot
                    if (displayed != null) {
                        ImprintSlideDeckOverlay(
                            lesson = displayed,
                            courseId = activePoolTag,
                            repo = repo,
                            revision = revision,
                            onSwitchLesson = { next -> activeLesson = next },
                            onDismiss = { activeLesson = null }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WordsAndCoursesHubTab(
    repo: ImprintRepository,
    revision: Long,
    subMode: Int,
    onChangeSubMode: (Int) -> Unit,
    completedIds: Set<String>,
    savedIds: Set<String>,
    currentTheme: ImprintAppTheme,
    langMode: ImprintLangMode,
    sectionIdentityEnabled: Boolean,
    onToggleSectionIdentity: (Boolean) -> Unit,
    expandedCourseId: String?,
    onToggleExpandCourse: (String) -> Unit,
    onSelectTheme: (ImprintAppTheme) -> Unit,
    onSelectLangMode: (ImprintLangMode) -> Unit,
    onStartLesson: (ImprintLesson, String?) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            SegmentedPills(
                options = listOf(
                    "واژگان و کتابخانه",
                    "دوره‌ها (${toPersianDigits(repo.courses.size)})",
                    "ظاهر و تم"
                ),
                selected = subMode,
                onSelect = onChangeSubMode
            )
        }

        when (subMode) {
            1 -> VisualCoursesTab(
                courses = repo.courses,
                completedIds = completedIds,
                savedIds = savedIds,
                expandedCourseId = expandedCourseId,
                onToggleExpand = onToggleExpandCourse,
                onToggleBookmark = { repo.toggleBookmark(it) },
                onStartLesson = { lesson, courseId -> onStartLesson(lesson, courseId) }
            )
            2 -> ImprintThemesTab(
                currentTheme = currentTheme,
                langMode = langMode,
                sectionIdentityEnabled = sectionIdentityEnabled,
                onToggleSectionIdentity = onToggleSectionIdentity,
                onSelectTheme = onSelectTheme,
                onSelectLangMode = onSelectLangMode
            )
            else -> VisualLibraryTab(
                repo = repo,
                revision = revision,
                completedIds = completedIds,
                savedIds = savedIds,
                onStartLesson = { lesson, pool -> onStartLesson(lesson, pool) }
            )
        }
    }
}

@Composable
private fun VisualLibraryTab(
    repo: ImprintRepository,
    revision: Long,
    completedIds: Set<String>,
    savedIds: Set<String>,
    onStartLesson: (ImprintLesson, String?) -> Unit
) {
    val pal = LocalImprintPalette.current
    var query by remember { mutableStateOf("") }
    var filterSlot by remember { mutableIntStateOf(0) }
    var posterMode by remember { mutableStateOf(false) }

    val vocabAll = repo.vocabularyAll
    val wordCount = vocabAll.size
    val persianWordsCount = remember(wordCount) { vocabAll.count { it.subCategory == "PERSIAN_SILK_ROAD" } }
    val mythWordsCount = remember(wordCount) { vocabAll.count { it.subCategory == "MYTH_CLASSICAL" } }
    val scienceWordsCount = remember(wordCount) { vocabAll.count { it.subCategory == "SCIENCE_POETIC" } }
    val eponymWordsCount = remember(wordCount) { vocabAll.count { it.subCategory == "EPONYMS_HISTORY" } }
    val doneWords = remember(completedIds, wordCount) { vocabAll.count { it.id in completedIds } }
    val wordProgress = if (wordCount > 0) doneWords.toFloat() / wordCount.toFloat() else 0f
    val wordPct = (wordProgress * 100).toInt()
    val heroWord = remember(completedIds, wordCount) {
        vocabAll.firstOrNull { it.id !in completedIds } ?: vocabAll.first()
    }

    val filters = listOf(
        "WORDS_ALL" to "همهٔ واژگان (${toPersianDigits(wordCount)})",
        "PERSIAN_SILK_ROAD" to "فارسی و راه ابریشم (${toPersianDigits(persianWordsCount)})",
        "MYTH_CLASSICAL" to "اساطیر و کلاسیک (${toPersianDigits(mythWordsCount)})",
        "SCIENCE_POETIC" to "علم و واژگان فاخر (${toPersianDigits(scienceWordsCount)})",
        "EPONYMS_HISTORY" to "نام‌آوران و تاریخ (${toPersianDigits(eponymWordsCount)})",
        "SAVED" to "ذخیره (${toPersianDigits(savedIds.size)})",
        "DONE" to "آموخته (${toPersianDigits(completedIds.size)})",
        "CATALOG_ALL" to "کل کاتالوگ (${toPersianDigits(repo.lessons.size)})"
    )
    val filterKey = filters[filterSlot].first

    val poolTag = when (filterKey) {
        "PERSIAN_SILK_ROAD" -> "POOL_WORDS_PERSIAN"
        "MYTH_CLASSICAL" -> "POOL_WORDS_MYTH"
        "SCIENCE_POETIC" -> "POOL_WORDS_SCIENCE"
        "EPONYMS_HISTORY" -> "POOL_WORDS_EPONYMS"
        "WORDS_ALL" -> "POOL_WORDS_ALL"
        else -> null
    }

    val filtered = remember(query, filterKey, revision) {
        val base = when (filterKey) {
            "WORDS_ALL" -> vocabAll
            "PERSIAN_SILK_ROAD", "MYTH_CLASSICAL", "SCIENCE_POETIC", "EPONYMS_HISTORY" ->
                vocabAll.filter { it.subCategory == filterKey }
            "SAVED" -> repo.lessons.filter { it.id in savedIds }
            "DONE" -> repo.lessons.filter { it.id in completedIds }
            else -> repo.lessons
        }
        val q = query.trim().lowercase()
        if (q.isEmpty()) base else base.filter { item ->
            item.title.lowercase().contains(q) ||
                item.subtitle.lowercase().contains(q) ||
                item.persianTitle.lowercase().contains(q) ||
                item.persianShortMeaning.lowercase().contains(q) ||
                item.deityDomain.lowercase().contains(q) ||
                item.deityDomainFa.lowercase().contains(q) ||
                item.etymologyChain.lowercase().contains(q)
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (query.isBlank()) {
            item {
                SectionHeroHeader(
                    titleFa = "گنجینهٔ ریشهٔ واژگان",
                    titleEn = "${wordCount} Illustrated Word Origins",
                    subtitleFa = "ریشه‌شناسیِ تصویریِ واژگانِ انگلیسی از فارسی و راه ابریشم تا اساطیر یونان، تاریخ و دانش",
                    icon = { tint -> ImprintQuillIcon(tint = tint, size = 24.dp) }
                )
            }
            item {
                ContinueHeroCard(
                    lesson = heroWord,
                    progress = wordProgress.coerceAtLeast(0.05f),
                    progressLabel = "${toPersianDigits(wordPct)}٪",
                    caption = "واژهٔ بعدی · ${toPersianDigits(doneWords)} از ${toPersianDigits(wordCount)}",
                    onClick = { onStartLesson(heroWord, "POOL_WORDS_ALL") }
                )
            }
        }

        item {
            GlassSearchField(
                query = query,
                onQuery = { query = it },
                hint = "جستجوی واژه، تلفظ، معنی فارسی یا ریشهٔ تاریخی..."
            )
        }

        item {
            SegmentedPills(
                options = filters.map { it.second },
                selected = filterSlot,
                onSelect = { filterSlot = it }
            )
        }

        item {
            Rtl {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${toPersianDigits(filtered.size)} عنوان در این بخش",
                        color = pal.mutedInk,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Surface(
                        color = pal.primaryInk.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, pal.accentGold.copy(alpha = 0.35f)),
                        modifier = Modifier.clickable { posterMode = !posterMode }
                    ) {
                        Text(
                            text = if (posterMode) "نمای کارت واژه‌نامه" else "نمای پوستری ۲ ستونه",
                            color = pal.accentGold,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item { EmptyResultsCard(query = query, onClear = { query = "" }) }
        } else if (posterMode) {
            items(filtered.chunked(2), key = { "p_${it.first().id}" }) { pair ->
                Rtl {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val first = pair[0]
                        PosterLessonCard(
                            lesson = first,
                            isCompleted = first.id in completedIds,
                            isSaved = first.id in savedIds,
                            onToggleBookmark = { repo.toggleBookmark(first.id) },
                            onClick = { onStartLesson(first, poolTag) },
                            modifier = Modifier.weight(1f)
                        )
                        if (pair.size > 1) {
                            val second = pair[1]
                            PosterLessonCard(
                                lesson = second,
                                isCompleted = second.id in completedIds,
                                isSaved = second.id in savedIds,
                                onToggleBookmark = { repo.toggleBookmark(second.id) },
                                onClick = { onStartLesson(second, poolTag) },
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        } else {
            items(filtered, key = { it.id }) { item ->
                if (item.topic == LessonTopic.ENGLISH_WORDS) {
                    WordLexiconCard(
                        word = item,
                        isCompleted = item.id in completedIds,
                        isSaved = item.id in savedIds,
                        onToggleBookmark = { repo.toggleBookmark(item.id) },
                        onClick = { onStartLesson(item, poolTag) }
                    )
                } else {
                    ImprintLessonRowCard(
                        lesson = item,
                        isCompleted = item.id in completedIds,
                        isSaved = item.id in savedIds,
                        onToggleBookmark = { repo.toggleBookmark(item.id) },
                        onClick = { onStartLesson(item, poolTag) }
                    )
                }
            }
        }
    }
}

@Composable
private fun WordLexiconCard(
    word: ImprintLesson,
    isCompleted: Boolean,
    isSaved: Boolean,
    onToggleBookmark: () -> Unit,
    onClick: () -> Unit
) {
    val pal = LocalImprintPalette.current
    val badgeFa = when (word.subCategory) {
        "PERSIAN_SILK_ROAD" -> "فارسی و راه ابریشم"
        "MYTH_CLASSICAL" -> "ریشهٔ اساطیری و کلاسیک"
        "EPONYMS_HISTORY" -> "نام‌آوران و تاریخ"
        else -> "علم، فلسفه و واژگان فاخر"
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = pal.cardSurface),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.1.dp, if (isCompleted) pal.emerald.copy(alpha = 0.6f) else pal.accentGold.copy(alpha = 0.26f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Rtl {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(width = 86.dp, height = 78.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(pal.sunkenTint)
                            .border(1.dp, pal.accentGold.copy(alpha = 0.40f), RoundedCornerShape(16.dp))
                    ) {
                        ImprintPlateImage(
                            drawableName = word.drawableName,
                            contentDescription = word.title,
                            thumbnail = true,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (isCompleted) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(5.dp)
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(pal.emerald)
                            ) {
                                Icon(Icons.Default.Check, "Completed", tint = Color.White, modifier = Modifier.size(13.dp))
                            }
                        }
                    }

                    Spacer(Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Surface(
                            color = pal.accentGold.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = badgeFa,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = pal.accentGold,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = word.title,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = pal.primaryInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = word.subtitle,
                            fontSize = 11.sp,
                            color = pal.mutedInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(onClick = onToggleBookmark, modifier = Modifier.size(36.dp)) {
                        ImprintRibbonIcon(
                            tint = if (isSaved) pal.accentGold else pal.mutedInk,
                            filled = isSaved,
                            size = 17.dp
                        )
                    }
                }
            }

            Rtl {
                Surface(
                    color = pal.paperBg.copy(alpha = 0.50f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp)) {
                        Text(
                            text = word.persianTitle,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = pal.accentGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = word.persianShortMeaning,
                            fontSize = 12.sp,
                            lineHeight = 20.sp,
                            color = pal.primaryInk.copy(alpha = 0.88f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VisualCoursesTab(
    courses: List<VisualCourse>,
    completedIds: Set<String>,
    savedIds: Set<String>,
    expandedCourseId: String?,
    onToggleExpand: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onStartLesson: (ImprintLesson, String) -> Unit
) {
    val pal = LocalImprintPalette.current
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Rtl {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "دوره‌های موضوعی و مسیرهای یادگیری",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 21.sp,
                        color = pal.primaryInk
                    )
                    Text(
                        text = "فصل‌های مرحله‌به‌مرحله با روایت کاملاً تصویری — بدون آزمون",
                        fontSize = 12.5.sp,
                        color = pal.mutedInk
                    )
                }
            }
        }

        items(courses, key = { it.id }) { course ->
            val doneCount = course.lessons.count { it.id in completedIds }
            val total = course.lessons.size.coerceAtLeast(1)
            val fraction = doneCount.toFloat() / total.toFloat()
            val isExpanded = expandedCourseId == course.id
            val nextInCourse = course.lessons.firstOrNull { it.id !in completedIds } ?: course.lessons.firstOrNull()

            Card(
                colors = CardDefaults.cardColors(containerColor = pal.cardSurface),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.2.dp, if (isExpanded) pal.accentGold else pal.sunkenTint),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Rtl {
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { onToggleExpand(course.id) },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = course.persianSubtitle,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = pal.primaryInk
                                )
                                Text(
                                    text = course.title,
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    color = pal.accentGold
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            ProgressRing(
                                progress = fraction,
                                color = pal.accentGold,
                                track = pal.sunkenTint,
                                size = 46.dp,
                                stroke = 4.dp,
                                label = "${toPersianDigits(doneCount)}/${toPersianDigits(course.lessons.size)}"
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Text(text = course.description, fontSize = 12.5.sp, color = pal.mutedInk)
                    Spacer(Modifier.height(10.dp))

                    LinearProgressIndicator(
                        progress = { fraction },
                        color = pal.accentGold,
                        trackColor = pal.sunkenTint,
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
                    )

                    Spacer(Modifier.height(12.dp))

                    Rtl {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isExpanded) "بستن فهرست فصل‌ها ▲" else "مشاهدهٔ ${toPersianDigits(course.lessons.size)} فصل ▼",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = pal.mutedInk,
                                modifier = Modifier.clickable { onToggleExpand(course.id) }
                            )
                            if (nextInCourse != null) {
                                Button(
                                    onClick = { onStartLesson(nextInCourse, course.id) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = pal.primaryBtnBg,
                                        contentColor = pal.primaryBtnFg
                                    ),
                                    shape = RoundedCornerShape(50),
                                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = if (doneCount == 0) "شروع دوره" else "ادامهٔ دوره",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    if (isExpanded) {
                        Spacer(Modifier.height(12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            course.lessons.forEach { lesson ->
                                ImprintLessonRowCard(
                                    lesson = lesson,
                                    isCompleted = lesson.id in completedIds,
                                    isSaved = lesson.id in savedIds,
                                    onToggleBookmark = { onToggleBookmark(lesson.id) },
                                    onClick = { onStartLesson(lesson, course.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ImprintThemesTab(
    currentTheme: ImprintAppTheme,
    langMode: ImprintLangMode,
    sectionIdentityEnabled: Boolean,
    onToggleSectionIdentity: (Boolean) -> Unit,
    onSelectTheme: (ImprintAppTheme) -> Unit,
    onSelectLangMode: (ImprintLangMode) -> Unit,
    onCloseSheet: (() -> Unit)? = null
) {
    val pal = LocalImprintPalette.current
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Rtl {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "ظاهر، هویت رنگی و زبان",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 21.sp,
                            color = pal.primaryInk
                        )
                        Text(
                            text = "هویت رنگی بخش‌ها، تم پایه و زبان نمایش اسلایدها",
                            fontSize = 12.5.sp,
                            color = pal.mutedInk
                        )
                    }
                    if (onCloseSheet != null) {
                        Surface(
                            color = pal.sunkenTint,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.clickable { onCloseSheet() }
                        ) {
                            Text(
                                text = "بستن ✕",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = pal.primaryInk,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = pal.cardSurface),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.2.dp, pal.accentGold.copy(alpha = 0.5f))
            ) {
                Rtl {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(
                                "هویت رنگی اختصاصی هر تمدن",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                                color = pal.primaryInk
                            )
                            Text(
                                "ایران فیروزه‌ای و طلایی · یونان آبی اژه · هند زعفرانی و زرشکی",
                                fontSize = 12.sp,
                                color = pal.mutedInk
                            )
                        }
                        Switch(
                            checked = sectionIdentityEnabled,
                            onCheckedChange = onToggleSectionIdentity,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = pal.primaryBtnFg,
                                checkedTrackColor = pal.accentGold
                            )
                        )
                    }
                }
            }
        }

        items(ImprintAppTheme.entries) { theme ->
            val preview = remember(theme) { ImprintPalette.forTheme(theme) }
            val selected = currentTheme == theme

            Card(
                colors = CardDefaults.cardColors(containerColor = pal.cardSurface),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) pal.accentGold else pal.sunkenTint
                ),
                modifier = Modifier.fillMaxWidth().clickable { onSelectTheme(theme) }
            ) {
                Rtl {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 64.dp, height = 52.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(preview.paperBg)
                                .border(1.2.dp, preview.accentGold, RoundedCornerShape(14.dp))
                                .padding(6.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(preview.cardSurface)
                                    .padding(5.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.75f)
                                        .height(5.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(preview.primaryInk)
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(preview.accentGold))
                                    Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(preview.crimson))
                                    Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(preview.aegean))
                                }
                            }
                        }

                        Spacer(Modifier.width(13.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = theme.titleFa,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = pal.primaryInk
                            )
                            Text(
                                text = theme.titleEn,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.5.sp,
                                color = pal.accentGold
                            )
                            Text(text = theme.subtitle, fontSize = 11.sp, color = pal.mutedInk)
                        }

                        RadioButton(
                            selected = selected,
                            onClick = { onSelectTheme(theme) },
                            colors = RadioButtonDefaults.colors(selectedColor = pal.accentGold)
                        )
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = pal.cardSurface),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, pal.sunkenTint)
            ) {
                Rtl {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "زبان نمایش اسلایدها",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = pal.accentGold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ImprintLangMode.entries.forEach { mode ->
                                val active = langMode == mode
                                Surface(
                                    color = if (active) pal.primaryBtnBg else pal.sunkenTint,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(50))
                                        .clickable { onSelectLangMode(mode) }
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp)
                                    ) {
                                        Text(
                                            text = mode.label,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (active) pal.primaryBtnFg else pal.primaryInk,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ImprintLessonRowCard(
    lesson: ImprintLesson,
    isCompleted: Boolean,
    isSaved: Boolean,
    onToggleBookmark: () -> Unit,
    onClick: () -> Unit
) {
    val pal = LocalImprintPalette.current
    val tagLabel = when {
        lesson.isPersianDeity -> "ایزدان ایران باستان"
        lesson.topic == LessonTopic.PERSIAN_MYTHOLOGY -> "شاهنامه و ایران"
        lesson.isGreekGod -> "خدایان یونان"
        lesson.isIndianGod -> "خدایان هند"
        lesson.topic == LessonTopic.INDIAN_MYTHOLOGY -> "اساطیر هند"
        lesson.topic == LessonTopic.GREEK_MYTHOLOGY -> "اسطورهٔ یونان"
        else -> "ریشهٔ واژگان"
    }
    val tagColor = when (lesson.topic) {
        LessonTopic.ENGLISH_WORDS -> pal.accentGold
        LessonTopic.PERSIAN_MYTHOLOGY -> SectionIdentity.IRAN.accent
        LessonTopic.GREEK_MYTHOLOGY -> SectionIdentity.GREECE.accent
        LessonTopic.INDIAN_MYTHOLOGY -> SectionIdentity.INDIA.accent
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = pal.cardSurface),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, if (isCompleted) pal.emerald.copy(alpha = 0.55f) else pal.accentGold.copy(alpha = 0.18f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
    ) {
        Rtl {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 88.dp, height = 76.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(pal.sunkenTint)
                        .border(1.dp, pal.accentGold.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                ) {
                    ImprintPlateImage(
                        drawableName = lesson.drawableName,
                        contentDescription = lesson.title,
                        thumbnail = true,
                        modifier = Modifier.fillMaxSize()
                    )
                    if (isCompleted) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(5.dp)
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(pal.emerald)
                        ) {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = "Completed",
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$tagLabel · ۵ اسلاید",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = tagColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = lesson.persianTitle,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = pal.primaryInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = lesson.title,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.5.sp,
                        color = pal.mutedInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(onClick = onToggleBookmark, modifier = Modifier.size(36.dp)) {
                    ImprintRibbonIcon(
                        tint = if (isSaved) pal.accentGold else pal.mutedInk,
                        filled = isSaved,
                        size = 17.dp
                    )
                }
            }
        }
    }
}
