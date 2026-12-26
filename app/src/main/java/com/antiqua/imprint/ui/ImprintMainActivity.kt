package com.antiqua.imprint.ui

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ViewCarousel
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antiqua.imprint.data.ImprintAppTheme
import com.antiqua.imprint.data.ImprintLangMode
import com.antiqua.imprint.data.ImprintLesson
import com.antiqua.imprint.data.ImprintRepository
import com.antiqua.imprint.data.IndianSubCategory
import com.antiqua.imprint.data.LessonTopic
import com.antiqua.imprint.data.MythSubCategory
import com.antiqua.imprint.data.PersianSubCategory
import com.antiqua.imprint.data.VisualCourse

class ImprintMainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            val repo = remember { ImprintRepository.getInstance(this) }
            val revision by repo.revision.collectAsState()
            val appTheme = remember(revision) { repo.getAppTheme() }
            val palette = remember(appTheme) { ImprintPalette.forTheme(appTheme) }

            LaunchedEffect(appTheme.isDark) {
                if (appTheme.isDark) {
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

            CompositionLocalProvider(LocalImprintPalette provides palette) {
                MaterialTheme(colorScheme = palette.toColorScheme()) {
                    AntiquaImprintApp(repo = repo, revision = revision)
                }
            }
        }
    }
}

@Composable
fun AntiquaImprintApp(repo: ImprintRepository, revision: Long) {
    val pal = LocalImprintPalette.current
    // 0 = Today, 1 = ایران (Ancient Iran & Shahnameh), 2 = یونان (Greek Gods & Myths), 3 = هند (Indian Gods & Myths), 4 = واژگان (Words, Courses & Themes)
    var selectedTab by remember { mutableIntStateOf(0) }
    var librarySubMode by remember { mutableIntStateOf(0) } // 0 = Lexicon & Library, 1 = 9 Visual Courses, 2 = Themes
    var showThemesOverlay by remember { mutableStateOf(false) }
    var activeLesson by remember { mutableStateOf<ImprintLesson?>(null) }
    var activePoolTag by remember { mutableStateOf<String?>(null) }
    var expandedCourseId by remember { mutableStateOf<String?>("course_shahnameh_epics") }

    val completedIds = remember(revision) { repo.getCompletedIds() }
    val savedIds = remember(revision) { repo.getBookmarkedIds() }
    val langMode = remember(revision) { repo.getLangMode() }
    val currentTheme = remember(revision) { repo.getAppTheme() }

    BackHandler(enabled = showThemesOverlay && activeLesson == null) {
        showThemesOverlay = false
    }

    Box(modifier = Modifier.fillMaxSize().background(pal.paperBg)) {
        Scaffold(
            containerColor = pal.paperBg,
            contentWindowInsets = WindowInsets.systemBars,
            topBar = {
                Surface(
                    color = pal.cardSurface,
                    border = BorderStroke(0.8.dp, pal.sunkenTint)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 11.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(
                                text = "ANTIQUA VISUAL",
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                letterSpacing = 1.1.sp,
                                color = pal.primaryInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${repo.lessons.size} Decks · ایران باستان و شاهنامه، یونان، هند و واژگان",
                                fontSize = 11.sp,
                                color = pal.mutedInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                color = if (showThemesOverlay) pal.primaryBtnBg else pal.accentGoldSoft,
                                shape = CircleShape,
                                border = BorderStroke(1.dp, pal.accentGold.copy(alpha = 0.65f)),
                                modifier = Modifier
                                    .size(34.dp)
                                    .clickable { showThemesOverlay = !showThemesOverlay }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Default.Palette,
                                        contentDescription = "Themes & Appearance",
                                        tint = if (showThemesOverlay) pal.primaryBtnFg else pal.primaryInk,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }

                            Surface(
                                color = pal.sunkenTint,
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier.clickable { repo.cycleLangMode() }
                            ) {
                                Text(
                                    text = langMode.label,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = pal.primaryInk,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            },
            bottomBar = {
                ImprintSafeBottomBar(
                    selectedTab = if (showThemesOverlay) -1 else selectedTab,
                    onSelectTab = {
                        showThemesOverlay = false
                        selectedTab = it
                    }
                )
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
                if (showThemesOverlay) {
                    ImprintThemesTab(
                        currentTheme = currentTheme,
                        langMode = langMode,
                        onSelectTheme = { repo.setAppTheme(it) },
                        onSelectLangMode = { repo.setLangMode(it) },
                        onCloseSheet = { showThemesOverlay = false }
                    )
                } else {
                    when (selectedTab) {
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
        }

        activeLesson?.let { current ->
            ImprintSlideDeckOverlay(
                lesson = current,
                courseId = activePoolTag,
                repo = repo,
                revision = revision,
                onSwitchLesson = { next -> activeLesson = next },
                onDismiss = { activeLesson = null }
            )
        }
    }
}

/**
 * Inset-Safe, Bounded 5-Tab Bottom Bar:
 * Today | ایران (Shahnameh & Ancient Iran) | یونان (Greek Gods & Myths) | هند (Indian Gods & Myths) | واژگان (Words, Courses & Themes)
 */
@Composable
private fun ImprintSafeBottomBar(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit
) {
    val pal = LocalImprintPalette.current
    val labels = listOf(
        "Today",
        "ایران",
        "یونان",
        "هند",
        "واژگان"
    )

    Surface(
        color = pal.cardSurface,
        border = BorderStroke(0.8.dp, pal.sunkenTint),
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            labels.forEachIndexed { idx, title ->
                val active = selectedTab == idx
                val tint = if (active) pal.primaryBtnFg else pal.mutedInk
                Surface(
                    color = if (active) pal.primaryBtnBg else Color.Transparent,
                    shape = RoundedCornerShape(13.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(13.dp))
                        .clickable { onSelectTab(idx) }
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(vertical = 6.dp, horizontal = 2.dp)
                    ) {
                        when (idx) {
                            0 -> Icon(Icons.Default.ViewCarousel, contentDescription = title, tint = tint, modifier = Modifier.size(18.dp))
                            1 -> ImprintFaravaharIcon(tint = tint, size = 19.dp)
                            2 -> ImprintTempleIcon(tint = tint, size = 18.dp)
                            3 -> ImprintLotusIcon(tint = tint, size = 18.dp)
                            else -> Icon(Icons.Default.AutoStories, contentDescription = title, tint = tint, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = title,
                            fontSize = 10.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            color = tint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptySearchStateCard(query: String, onClear: () -> Unit) {
    val pal = LocalImprintPalette.current
    Surface(
        color = pal.cardSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, pal.sunkenTint),
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(22.dp)
        ) {
            Text(
                text = "نتیجه‌ای برای «$query» یافت نشد",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = pal.primaryInk
            )
            Text(
                text = "No matching visual decks found — try another Persian or English keyword.",
                fontSize = 12.sp,
                color = pal.mutedInk
            )
            Button(
                onClick = onClear,
                colors = ButtonDefaults.buttonColors(
                    containerColor = pal.accentGoldSoft,
                    contentColor = pal.primaryInk
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("پاک کردن جستجو · Clear", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

/**
 * BRAND-NEW DEDICATED SECTION: ایران باستان و شاهنامهٔ فردوسی (44 Visual Decks!)
 */
@Composable
private fun PersianMythologySectionTab(
    repo: ImprintRepository,
    revision: Long,
    completedIds: Set<String>,
    savedIds: Set<String>,
    onToggleBookmark: (String) -> Unit,
    onStartLesson: (ImprintLesson, String) -> Unit
) {
    val pal = LocalImprintPalette.current
    var selectedCategory by remember { mutableStateOf(PersianSubCategory.ALL_PERSIAN) }
    var query by remember { mutableStateOf("") }

    val totalCount = repo.persianMythologyAll.size
    val shahnamehCount = repo.shahnamehEpics.size
    val deitiesCount = repo.persianDeities.size

    val itemsToShow = remember(selectedCategory, query, revision) {
        repo.filterPersianMythology(selectedCategory, query)
    }

    val poolTag = when (selectedCategory) {
        PersianSubCategory.SHAHNAMEH_EPICS -> "POOL_SHAHNAMEH"
        PersianSubCategory.PERSIAN_DEITIES -> "POOL_PERSIAN_DEITIES"
        PersianSubCategory.ALL_PERSIAN -> "POOL_PERSIAN_ALL"
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                color = pal.cardSurface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.5.dp, pal.crimson.copy(alpha = 0.75f)),
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = pal.accentGoldSoft,
                                shape = CircleShape,
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    ImprintFaravaharIcon(tint = pal.crimson, size = 19.dp)
                                }
                            }
                            Text(
                                text = "ANCIENT IRAN & SHAHNAMEH",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                                color = pal.crimson
                            )
                        }
                        Surface(
                            color = pal.accentGoldSoft,
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = "$shahnamehCount شاهنامه · $deitiesCount ایزد",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = pal.crimson,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "ایران باستان و شاهنامهٔ حکیم فردوسی",
                                fontWeight = FontWeight.Bold,
                                fontSize = 21.sp,
                                color = pal.primaryInk
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = "حماسه‌های شاهنامه (رستم و سهراب، سیاوش، آرش کمانگیر، زال و سیمرغ، گردآفرید، کاوهٔ آهنگر، جمشید، کیخسرو)، تاریخ ایران (کوروش، تخت جمشید، سورنا، بزرگمهر، باربد، گندی‌شاپور) و ایزدان باستانی (اهورامزدا، مهر، آناهیتا، تیشتر، سروش، فروهر)",
                                fontSize = 12.5.sp,
                                lineHeight = 20.sp,
                                color = pal.mutedInk
                            )
                        }
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = {
                    Text("جستجو در شاهنامه و ایران باستان (رستم، سیاوش، آرش، سیمرغ، کوروش، مهر...)", fontSize = 12.5.sp)
                },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = pal.mutedInk) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear", tint = pal.mutedInk)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = pal.cardSurface,
                    unfocusedContainerColor = pal.cardSurface,
                    focusedBorderColor = pal.crimson,
                    unfocusedBorderColor = pal.sunkenTint,
                    focusedTextColor = pal.primaryInk,
                    unfocusedTextColor = pal.primaryInk
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                listOf(
                    PersianSubCategory.ALL_PERSIAN to "همهٔ ایران باستان ($totalCount)",
                    PersianSubCategory.SHAHNAMEH_EPICS to "شاهنامه و تاریخ ($shahnamehCount)",
                    PersianSubCategory.PERSIAN_DEITIES to "ایزدان و اساطیر ($deitiesCount)"
                ).forEach { (cat, label) ->
                    val selected = selectedCategory == cat
                    FilterChip(
                        selected = selected,
                        onClick = { selectedCategory = cat },
                        label = { Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = pal.primaryBtnBg,
                            selectedLabelColor = pal.primaryBtnFg
                        )
                    )
                }
            }
        }

        if (itemsToShow.isEmpty()) {
            item {
                EmptySearchStateCard(query = query, onClear = { query = "" })
            }
        } else {
            items(itemsToShow, key = { it.id }) { item ->
                DeityPantheonCard(
                    god = item,
                    badgeText = if (item.isPersianDeity) "ایزدان ایران باستان · YAZATAS" else "شاهنامه و ایران باستان · SHAHNAMEH",
                    isCompleted = item.id in completedIds,
                    isSaved = item.id in savedIds,
                    onToggleBookmark = { onToggleBookmark(item.id) },
                    onClick = { onStartLesson(item, poolTag) }
                )
            }
        }
    }
}

/**
 * DEDICATED SECTION 1: اسطوره‌شناسی یونان (Greek Mythology & Expanded 40 Greek Gods Pantheon)
 */
@Composable
private fun GreekMythologySectionTab(
    repo: ImprintRepository,
    revision: Long,
    completedIds: Set<String>,
    savedIds: Set<String>,
    onToggleBookmark: (String) -> Unit,
    onStartLesson: (ImprintLesson, String) -> Unit
) {
    val pal = LocalImprintPalette.current
    var selectedCategory by remember { mutableStateOf(MythSubCategory.GREEK_GODS) }
    var query by remember { mutableStateOf("") }

    val godsCount = repo.greekGods.size
    val totalMythsCount = repo.greekMythologyAll.size
    val heroesCount = remember { repo.greekMythologyAll.count { it.subCategory == "HEROES_EPICS" } }
    val wisdomCount = remember { repo.greekMythologyAll.count { it.subCategory == "TITANS_METAMORPHOSES" } }

    val itemsToShow = remember(selectedCategory, query, revision) {
        repo.filterGreekMythology(selectedCategory, query)
    }

    val poolTag = if (selectedCategory == MythSubCategory.GREEK_GODS) "POOL_GREEK_GODS" else "POOL_GREEK_MYTHS"

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                color = pal.cardSurface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.4.dp, pal.accentGold),
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = pal.accentGoldSoft,
                                shape = CircleShape,
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    ImprintTempleIcon(tint = pal.accentGold, size = 18.dp)
                                }
                            }
                            Text(
                                text = "GREEK PANTHEON & MYTHS",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.1.sp,
                                color = pal.aegean
                            )
                        }
                        Surface(
                            color = pal.aegeanSoft,
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = "$godsCount Gods · $totalMythsCount Total",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = pal.aegean,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "اسطوره‌شناسی یونان و ۴۰ ایزدِ باستان",
                                fontWeight = FontWeight.Bold,
                                fontSize = 21.sp,
                                color = pal.primaryInk
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = "مجموعهٔ کاملِ خدایان المپ، تایتان‌ها و ایزدانِ نخستین (زئوس، آتنا، نیکس، گایا، اروس، هکاته، آسکلپیوس، مویرای، نمسیس...) به همراهِ پهلوانان و حماسه‌های یونان",
                                fontSize = 12.5.sp,
                                lineHeight = 20.sp,
                                color = pal.mutedInk
                            )
                        }
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = {
                    Text("جستجو در خدایان و اسطوره‌های یونان (زئوس، آتنا، نیکس، Zeus, Nyx...)", fontSize = 12.5.sp)
                },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = pal.mutedInk) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear", tint = pal.mutedInk)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = pal.cardSurface,
                    unfocusedContainerColor = pal.cardSurface,
                    focusedBorderColor = pal.accentGold,
                    unfocusedBorderColor = pal.sunkenTint,
                    focusedTextColor = pal.primaryInk,
                    unfocusedTextColor = pal.primaryInk
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                listOf(
                    MythSubCategory.GREEK_GODS to "خدایان یونان ($godsCount)",
                    MythSubCategory.ALL_MYTHS to "همهٔ اسطوره‌ها ($totalMythsCount)",
                    MythSubCategory.HEROES_EPICS to "پهلوانان و حماسه ($heroesCount)",
                    MythSubCategory.TITANS_METAMORPHOSES to "دگردیسی و حکمت ($wisdomCount)"
                ).forEach { (cat, label) ->
                    val selected = selectedCategory == cat
                    FilterChip(
                        selected = selected,
                        onClick = { selectedCategory = cat },
                        label = { Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = pal.primaryBtnBg,
                            selectedLabelColor = pal.primaryBtnFg
                        )
                    )
                }
            }
        }

        if (itemsToShow.isEmpty()) {
            item {
                EmptySearchStateCard(query = query, onClear = { query = "" })
            }
        } else {
            items(itemsToShow, key = { it.id }) { item ->
                if (item.isDeity) {
                    DeityPantheonCard(
                        god = item,
                        badgeText = "خدایان یونان · GREEK DEITY",
                        isCompleted = item.id in completedIds,
                        isSaved = item.id in savedIds,
                        onToggleBookmark = { onToggleBookmark(item.id) },
                        onClick = { onStartLesson(item, poolTag) }
                    )
                } else {
                    ImprintLessonRowCard(
                        lesson = item,
                        isCompleted = item.id in completedIds,
                        isSaved = item.id in savedIds,
                        onToggleBookmark = { onToggleBookmark(item.id) },
                        onClick = { onStartLesson(item, poolTag) }
                    )
                }
            }
        }
    }
}

/**
 * NEW DEDICATED SECTION 2: اساطیر و خدایان هند (Indian Mythology, Vedic/Trimurti Gods & Epics)
 */
@Composable
private fun IndianMythologySectionTab(
    repo: ImprintRepository,
    revision: Long,
    completedIds: Set<String>,
    savedIds: Set<String>,
    onToggleBookmark: (String) -> Unit,
    onStartLesson: (ImprintLesson, String) -> Unit
) {
    val pal = LocalImprintPalette.current
    var selectedCategory by remember { mutableStateOf(IndianSubCategory.INDIAN_GODS) }
    var query by remember { mutableStateOf("") }

    val godsCount = repo.indianGods.size
    val totalIndianCount = repo.indianMythologyAll.size
    val epicsCount = totalIndianCount - godsCount

    val itemsToShow = remember(selectedCategory, query, revision) {
        repo.filterIndianMythology(selectedCategory, query)
    }

    val poolTag = if (selectedCategory == IndianSubCategory.INDIAN_GODS) "POOL_INDIAN_GODS" else "POOL_INDIAN_MYTHS"

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                color = pal.cardSurface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.4.dp, pal.emerald),
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = pal.emeraldSoft,
                                shape = CircleShape,
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    ImprintLotusIcon(tint = pal.emerald, size = 18.dp)
                                }
                            }
                            Text(
                                text = "INDIAN GODS & MYTHOLOGY",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.1.sp,
                                color = pal.emerald
                            )
                        }
                        Surface(
                            color = pal.emeraldSoft,
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = "$godsCount Gods · $epicsCount Epics",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = pal.emerald,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "اساطیر و خدایانِ هند باستان",
                                fontWeight = FontWeight.Bold,
                                fontSize = 21.sp,
                                color = pal.primaryInk
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = "ایزدانِ وداها و تریمورتی (شیوا، ویشنو، برهما، ساراسواتی، گانشا، لاکشمی، دورگا، ایندرا، آگنی، سوریا، وارونا-میترا، یاما...) به همراهِ حماسه‌های مهابهاراتا، رامایانا، اوپانیشادها و پیوندهای مشترکِ هندوایرانی",
                                fontSize = 12.5.sp,
                                lineHeight = 20.sp,
                                color = pal.mutedInk
                            )
                        }
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = {
                    Text("جستجو در خدایان و اساطیر هند (شیوا، ویشنو، گانشا، رامایانا، Shiva...)", fontSize = 12.5.sp)
                },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = pal.mutedInk) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear", tint = pal.mutedInk)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = pal.cardSurface,
                    unfocusedContainerColor = pal.cardSurface,
                    focusedBorderColor = pal.emerald,
                    unfocusedBorderColor = pal.sunkenTint,
                    focusedTextColor = pal.primaryInk,
                    unfocusedTextColor = pal.primaryInk
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                listOf(
                    IndianSubCategory.INDIAN_GODS to "خدایان هند ($godsCount)",
                    IndianSubCategory.INDIAN_EPICS to "حماسه‌ها و حکمت ($epicsCount)",
                    IndianSubCategory.ALL_INDIAN to "همهٔ اساطیر هند ($totalIndianCount)"
                ).forEach { (cat, label) ->
                    val selected = selectedCategory == cat
                    FilterChip(
                        selected = selected,
                        onClick = { selectedCategory = cat },
                        label = { Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = pal.primaryBtnBg,
                            selectedLabelColor = pal.primaryBtnFg
                        )
                    )
                }
            }
        }

        if (itemsToShow.isEmpty()) {
            item {
                EmptySearchStateCard(query = query, onClear = { query = "" })
            }
        } else {
            items(itemsToShow, key = { it.id }) { item ->
                if (item.isDeity) {
                    DeityPantheonCard(
                        god = item,
                        badgeText = "خدایان هند · VEDIC & PURANIC DEITY",
                        isCompleted = item.id in completedIds,
                        isSaved = item.id in savedIds,
                        onToggleBookmark = { onToggleBookmark(item.id) },
                        onClick = { onStartLesson(item, poolTag) }
                    )
                } else {
                    ImprintLessonRowCard(
                        lesson = item,
                        isCompleted = item.id in completedIds,
                        isSaved = item.id in savedIds,
                        onToggleBookmark = { onToggleBookmark(item.id) },
                        onClick = { onStartLesson(item, poolTag) }
                    )
                }
            }
        }
    }
}

@Composable
private fun DeityPantheonCard(
    god: ImprintLesson,
    badgeText: String,
    isCompleted: Boolean,
    isSaved: Boolean,
    onToggleBookmark: () -> Unit,
    onClick: () -> Unit
) {
    val pal = LocalImprintPalette.current
    val badgeBg = when (god.topic) {
        LessonTopic.INDIAN_MYTHOLOGY -> pal.emeraldSoft
        LessonTopic.GREEK_MYTHOLOGY -> pal.aegeanSoft
        else -> pal.accentGoldSoft
    }
    val badgeFg = when (god.topic) {
        LessonTopic.INDIAN_MYTHOLOGY -> pal.emerald
        LessonTopic.GREEK_MYTHOLOGY -> pal.aegean
        else -> pal.crimson
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = pal.cardSurface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = if (isCompleted) 1.5.dp else 1.2.dp,
            color = when {
                isCompleted -> pal.emerald.copy(alpha = 0.65f)
                god.topic == LessonTopic.INDIAN_MYTHOLOGY -> pal.emerald.copy(alpha = 0.45f)
                god.topic == LessonTopic.PERSIAN_MYTHOLOGY -> pal.crimson.copy(alpha = 0.45f)
                else -> pal.accentGold.copy(alpha = 0.65f)
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(width = 96.dp, height = 86.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(pal.sunkenTint)
                    .border(1.dp, pal.accentGold.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
            ) {
                ImprintPlateImage(
                    drawableName = god.drawableName,
                    contentDescription = god.title,
                    thumbnail = true,
                    modifier = Modifier.fillMaxSize()
                )
                if (isCompleted) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(4.dp)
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Surface(
                        color = badgeBg,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = badgeText,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = badgeFg,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Spacer(Modifier.height(4.dp))

                Text(
                    text = god.title,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.5.sp,
                    color = pal.primaryInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = god.persianTitle,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = pal.accentGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (god.deityDomainFa.isNotBlank()) {
                        Text(
                            text = god.deityDomainFa,
                            fontSize = 11.5.sp,
                            color = pal.mutedInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            IconButton(onClick = onToggleBookmark, modifier = Modifier.size(34.dp)) {
                ImprintRibbonIcon(
                    tint = if (isSaved) pal.crimson else pal.mutedInk,
                    filled = isSaved,
                    size = 17.dp
                )
            }
        }
    }
}

@Composable
private fun TodayVisualStreamTab(
    repo: ImprintRepository,
    revision: Long,
    completedIds: Set<String>,
    savedIds: Set<String>,
    langMode: ImprintLangMode,
    onStartLesson: (ImprintLesson, String?) -> Unit,
    onOpenPersianMythology: () -> Unit,
    onOpenGreekMythology: () -> Unit,
    onOpenIndianMythology: () -> Unit,
    onOpenWordsLibrary: () -> Unit,
    onOpenCourses: () -> Unit
) {
    val pal = LocalImprintPalette.current
    val heroLesson = remember(revision) { repo.getResumeLesson() }
    val stream = remember(revision) { repo.getDailyVisualStream(limit = 14) }
    val wordsTotal = remember { repo.lessons.count { it.topic == LessonTopic.ENGLISH_WORDS } }
    val persianTotal = repo.persianMythologyAll.size
    val greekGodsTotal = repo.greekGods.size
    val indianGodsTotal = repo.indianGods.size

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "${completedIds.size}" to "Mastered",
                    "$persianTotal" to "ایران و شاهنامه",
                    "$greekGodsTotal" to "خدایان یونان",
                    "$wordsTotal" to "واژگان"
                ).forEachIndexed { idx, (num, lbl) ->
                    Surface(
                        color = pal.cardSurface,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, pal.sunkenTint),
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                when (idx) {
                                    1 -> onOpenPersianMythology()
                                    2 -> onOpenGreekMythology()
                                    3 -> onOpenWordsLibrary()
                                }
                            }
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)
                        ) {
                            Text(
                                text = num,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = pal.primaryInk
                            )
                            Text(text = lbl, fontSize = 10.sp, color = pal.mutedInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        // Featured Horizontal Strip 1: ایران باستان و شاهنامهٔ فردوسی
        item {
            PantheonPreviewStrip(
                titleFa = "ایران باستان و شاهنامه · فردوسی و ایزدان",
                actionFa = "همه ($persianTotal) ←",
                accentColor = pal.crimson,
                topicIcon = LessonTopic.PERSIAN_MYTHOLOGY,
                deities = repo.persianMythologyAll.take(16),
                onOpenSection = onOpenPersianMythology,
                onSelectDeity = { onStartLesson(it, "POOL_PERSIAN_ALL") }
            )
        }

        // Featured Horizontal Strip 2: اسطوره‌شناسی یونان و ۴۰ خدای باستان
        item {
            PantheonPreviewStrip(
                titleFa = "اسطوره‌شناسی یونان · خدایان المپ",
                actionFa = "همه ($greekGodsTotal) ←",
                accentColor = pal.accentGold,
                topicIcon = LessonTopic.GREEK_MYTHOLOGY,
                deities = repo.greekGods.take(14),
                onOpenSection = onOpenGreekMythology,
                onSelectDeity = { onStartLesson(it, "POOL_GREEK_GODS") }
            )
        }

        // Featured Horizontal Strip 3: اساطیر و خدایان هند
        item {
            PantheonPreviewStrip(
                titleFa = "اساطیر و خدایان هند · ایزدان ودایی",
                actionFa = "همه ($indianGodsTotal ایزد) ←",
                accentColor = pal.emerald,
                topicIcon = LessonTopic.INDIAN_MYTHOLOGY,
                deities = repo.indianGods.take(14),
                onOpenSection = onOpenIndianMythology,
                onSelectDeity = { onStartLesson(it, "POOL_INDIAN_GODS") }
            )
        }

        // Hero Up-Next Visual Card (with proper RTL layout direction for Persian hook text!)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = pal.cardSurface),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.5.dp, pal.accentGold.copy(alpha = 0.7f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier.fillMaxWidth().clickable { onStartLesson(heroLesson, null) }
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(1f, fill = false)) {
                            TopicPill(heroLesson.topic)
                        }
                        Text(
                            text = "5 CARDS · 2 MIN",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            color = pal.mutedInk
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    ImprintPlateImage(
                        drawableName = heroLesson.drawableName,
                        contentDescription = heroLesson.title,
                        thumbnail = false,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 10f)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, pal.accentGold.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        text = heroLesson.title,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 23.sp,
                        lineHeight = 29.sp,
                        color = pal.primaryInk
                    )

                    if (langMode != ImprintLangMode.ENGLISH) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = heroLesson.persianTitle,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = pal.accentGold,
                                modifier = Modifier.fillMaxWidth().padding(top = 2.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(6.dp))

                    if (langMode == ImprintLangMode.PERSIAN) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = heroLesson.compactHookFa,
                                fontSize = 14.sp,
                                lineHeight = 23.sp,
                                color = pal.mutedInk,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    } else {
                        Text(
                            text = heroLesson.compactHookEn,
                            fontSize = 14.sp,
                            lineHeight = 21.sp,
                            color = pal.mutedInk,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    Button(
                        onClick = { onStartLesson(heroLesson, null) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = pal.primaryBtnBg,
                            contentColor = pal.primaryBtnFg
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(46.dp)
                    ) {
                        Text("Start Visual Lesson", fontWeight = FontWeight.Bold, fontSize = 14.5.sp, maxLines = 1)
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(17.dp))
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Today's Visual Stream",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.5.sp,
                    color = pal.primaryInk
                )
                Text(
                    text = "${repo.courses.size} Courses →",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = pal.accentGold,
                    modifier = Modifier.clickable { onOpenCourses() }
                )
            }
        }

        items(stream, key = { it.id }) { item ->
            ImprintLessonRowCard(
                lesson = item,
                isCompleted = item.id in completedIds,
                isSaved = item.id in savedIds,
                onToggleBookmark = { repo.toggleBookmark(item.id) },
                onClick = { onStartLesson(item, null) }
            )
        }
    }
}

@Composable
private fun ImprintThemesTab(
    currentTheme: ImprintAppTheme,
    langMode: ImprintLangMode,
    onSelectTheme: (ImprintAppTheme) -> Unit,
    onSelectLangMode: (ImprintLangMode) -> Unit,
    onCloseSheet: (() -> Unit)? = null
) {
    val pal = LocalImprintPalette.current
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Appearance & Visual Themes",
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 21.sp,
                        color = pal.primaryInk
                    )
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = "تمِ دلخواهِ برنامه و زبانِ نمایشِ اسلایدها را انتخاب کنید",
                            fontSize = 13.sp,
                            color = pal.mutedInk,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                if (onCloseSheet != null) {
                    Surface(
                        color = pal.sunkenTint,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.clickable { onCloseSheet() }
                    ) {
                        Text(
                            text = "بازگشت ✕",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = pal.primaryInk,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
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
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) pal.accentGold else pal.sunkenTint
                ),
                modifier = Modifier.fillMaxWidth().clickable { onSelectTheme(theme) }
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 64.dp, height = 52.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(preview.paperBg)
                            .border(1.2.dp, preview.accentGold, RoundedCornerShape(11.dp))
                            .padding(6.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(6.dp))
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
                            text = theme.titleEn,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.5.sp,
                            color = pal.primaryInk
                        )
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = theme.titleFa,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = pal.accentGold,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Text(text = theme.subtitle, fontSize = 11.5.sp, color = pal.mutedInk)
                    }

                    RadioButton(
                        selected = selected,
                        onClick = { onSelectTheme(theme) },
                        colors = RadioButtonDefaults.colors(selectedColor = pal.accentGold)
                    )
                }
            }
        }

        item {
            Spacer(Modifier.height(4.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = pal.cardSurface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, pal.sunkenTint)
            ) {
                Column(modifier = Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "SLIDE DECK LANGUAGE · زبان نمایش درس‌ها",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.9.sp,
                        color = pal.crimson
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ImprintLangMode.entries.forEach { mode ->
                            val active = langMode == mode
                            Surface(
                                color = if (active) pal.primaryBtnBg else pal.sunkenTint,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onSelectLangMode(mode) }
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp)
                                ) {
                                    Text(
                                        text = mode.label,
                                        fontSize = 12.sp,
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
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Visual Courses & Tracks",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = pal.primaryInk
                )
                Text(
                    text = "Structured step-by-step visual chapters — pure illustrated storytelling with zero tests.",
                    fontSize = 13.sp,
                    color = pal.mutedInk
                )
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
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.2.dp, if (isExpanded) pal.accentGold else pal.sunkenTint),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { onToggleExpand(course.id) },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = course.title,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.5.sp,
                                color = pal.primaryInk
                            )
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(
                                    text = course.persianSubtitle,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = pal.accentGold,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Surface(
                            color = pal.accentGoldSoft,
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = "$doneCount/${course.lessons.size}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = pal.primaryInk,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Text(text = course.description, fontSize = 12.5.sp, color = pal.mutedInk)
                    Spacer(Modifier.height(10.dp))

                    LinearProgressIndicator(
                        progress = { fraction },
                        color = pal.emerald,
                        trackColor = pal.sunkenTint,
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
                    )

                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isExpanded) "Hide Chapters ▲" else "Browse ${course.lessons.size} Chapters ▼",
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
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    text = if (doneCount == 0) "Start Track" else "Continue",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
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
private fun PantheonPreviewStrip(
    titleFa: String,
    actionFa: String,
    accentColor: Color,
    topicIcon: LessonTopic,
    deities: List<ImprintLesson>,
    onOpenSection: () -> Unit,
    onSelectDeity: (ImprintLesson) -> Unit
) {
    val pal = LocalImprintPalette.current
    Surface(
        color = pal.cardSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.65f))
    ) {
        Column(modifier = Modifier.padding(vertical = 13.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .clickable { onOpenSection() },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f).padding(end = 6.dp)
                ) {
                    when (topicIcon) {
                        LessonTopic.PERSIAN_MYTHOLOGY -> ImprintFaravaharIcon(tint = accentColor, size = 16.dp)
                        LessonTopic.INDIAN_MYTHOLOGY -> ImprintLotusIcon(tint = accentColor, size = 16.dp)
                        else -> ImprintTempleIcon(tint = accentColor, size = 16.dp)
                    }
                    Text(
                        text = titleFa,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = pal.primaryInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = actionFa,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                    maxLines = 1
                )
            }

            Spacer(Modifier.height(10.dp))

            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(deities, key = { it.id }) { god ->
                    Surface(
                        color = pal.paperBg,
                        shape = RoundedCornerShape(13.dp),
                        border = BorderStroke(1.dp, pal.sunkenTint),
                        modifier = Modifier
                            .width(128.dp)
                            .clickable { onSelectDeity(god) }
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            ImprintPlateImage(
                                drawableName = god.drawableName,
                                contentDescription = god.title,
                                thumbnail = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(74.dp)
                                    .clip(RoundedCornerShape(9.dp))
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = god.title.substringBefore("—").trim(),
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = pal.primaryInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(
                                    text = god.persianTitle.substringBefore("—").trim(),
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = accentColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.fillMaxWidth()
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
private fun WordsAndCoursesHubTab(
    repo: ImprintRepository,
    revision: Long,
    subMode: Int,
    onChangeSubMode: (Int) -> Unit,
    completedIds: Set<String>,
    savedIds: Set<String>,
    currentTheme: ImprintAppTheme,
    langMode: ImprintLangMode,
    expandedCourseId: String?,
    onToggleExpandCourse: (String) -> Unit,
    onSelectTheme: (ImprintAppTheme) -> Unit,
    onSelectLangMode: (ImprintLangMode) -> Unit,
    onStartLesson: (ImprintLesson, String?) -> Unit
) {
    val pal = LocalImprintPalette.current
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                0 to "واژگان و کتابخانه",
                1 to "دوره‌ها (${repo.courses.size})",
                2 to "تم‌ها"
            ).forEach { (idx, title) ->
                val active = subMode == idx
                Surface(
                    color = if (active) pal.primaryBtnBg else pal.cardSurface,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, if (active) pal.primaryBtnBg else pal.sunkenTint),
                    modifier = Modifier
                        .weight(if (idx == 0) 1.35f else 0.9f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onChangeSubMode(idx) }
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(vertical = 9.dp, horizontal = 4.dp)
                    ) {
                        Text(
                            text = title,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (active) pal.primaryBtnFg else pal.primaryInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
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
                onSelectTheme = onSelectTheme,
                onSelectLangMode = onSelectLangMode
            )
            else -> VisualLibraryTab(
                repo = repo,
                revision = revision,
                completedIds = completedIds,
                savedIds = savedIds,
                onStartLesson = { lesson -> onStartLesson(lesson, null) }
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
    onStartLesson: (ImprintLesson) -> Unit
) {
    val pal = LocalImprintPalette.current
    var query by remember { mutableStateOf("") }
    // Default to Words (1) so tapping "واژگان" immediately highlights English Words, with 1-tap access to All/Iran/Greek/Indian/Saved
    var filterIdx by remember { mutableIntStateOf(1) }

    val wordCount = remember { repo.lessons.count { it.topic == LessonTopic.ENGLISH_WORDS } }
    val persianCount = repo.persianMythologyAll.size
    val greekCount = repo.greekMythologyAll.size
    val indianCount = repo.indianMythologyAll.size

    val filtered = remember(query, filterIdx, revision) {
        repo.searchLessons(
            query = query,
            topicFilter = when (filterIdx) {
                1 -> LessonTopic.ENGLISH_WORDS
                2 -> LessonTopic.PERSIAN_MYTHOLOGY
                3 -> LessonTopic.GREEK_MYTHOLOGY
                4 -> LessonTopic.INDIAN_MYTHOLOGY
                else -> null
            },
            onlySaved = filterIdx == 5,
            onlyCompleted = filterIdx == 6
        )
    }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search ${repo.lessons.size} visual lessons or جستجوی فارسی...", fontSize = 13.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = pal.mutedInk) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear", tint = pal.mutedInk)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = pal.cardSurface,
                unfocusedContainerColor = pal.cardSurface,
                focusedBorderColor = pal.accentGold,
                unfocusedBorderColor = pal.sunkenTint,
                focusedTextColor = pal.primaryInk,
                unfocusedTextColor = pal.primaryInk
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            listOf(
                1 to "واژگان ($wordCount)",
                0 to "All (${repo.lessons.size})",
                2 to "ایران ($persianCount)",
                3 to "یونان ($greekCount)",
                4 to "هند ($indianCount)",
                5 to "Saved (${savedIds.size})",
                6 to "Done (${completedIds.size})"
            ).forEach { (idx, lbl) ->
                FilterChip(
                    selected = filterIdx == idx,
                    onClick = { filterIdx = idx },
                    label = { Text(lbl, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = pal.primaryBtnBg,
                        selectedLabelColor = pal.primaryBtnFg
                    )
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        if (filtered.isEmpty()) {
            EmptySearchStateCard(query = query, onClear = { query = "" })
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(9.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                items(filtered, key = { it.id }) { item ->
                    ImprintLessonRowCard(
                        lesson = item,
                        isCompleted = item.id in completedIds,
                        isSaved = item.id in savedIds,
                        onToggleBookmark = { repo.toggleBookmark(item.id) },
                        onClick = { onStartLesson(item) }
                    )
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
        lesson.isPersianDeity -> "ANCIENT IRAN · ایزدان ایران"
        lesson.topic == LessonTopic.PERSIAN_MYTHOLOGY -> "SHAHNAMEH · شاهنامه و ایران"
        lesson.isGreekGod -> "GREEK GOD · خدایان یونان"
        lesson.isIndianGod -> "INDIAN GOD · خدایان هند"
        lesson.topic == LessonTopic.INDIAN_MYTHOLOGY -> "INDIAN MYTH · اساطیر هند"
        lesson.topic == LessonTopic.GREEK_MYTHOLOGY -> "GREEK MYTH · اسطورهٔ یونان"
        else -> "WORD ORIGIN · ریشهٔ واژگان"
    }
    val tagColor = when (lesson.topic) {
        LessonTopic.ENGLISH_WORDS -> pal.primaryInk
        LessonTopic.PERSIAN_MYTHOLOGY -> pal.crimson
        LessonTopic.GREEK_MYTHOLOGY -> pal.aegean
        LessonTopic.INDIAN_MYTHOLOGY -> pal.emerald
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = pal.cardSurface),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, if (isCompleted) pal.emerald.copy(alpha = 0.5f) else pal.sunkenTint),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(width = 86.dp, height = 70.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(pal.sunkenTint)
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
                            .padding(4.dp)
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
                    text = "$tagLabel · 5 CARDS",
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp,
                    color = tagColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = lesson.title,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = pal.primaryInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = lesson.persianTitle,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = pal.accentGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            IconButton(onClick = onToggleBookmark, modifier = Modifier.size(34.dp)) {
                ImprintRibbonIcon(
                    tint = if (isSaved) pal.crimson else pal.mutedInk,
                    filled = isSaved,
                    size = 17.dp
                )
            }
        }
    }
}
