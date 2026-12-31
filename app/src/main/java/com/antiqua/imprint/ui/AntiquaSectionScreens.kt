package com.antiqua.imprint.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antiqua.imprint.data.ImprintLangMode
import com.antiqua.imprint.data.ImprintLesson
import com.antiqua.imprint.data.ImprintRepository
import com.antiqua.imprint.data.IndianSubCategory
import com.antiqua.imprint.data.LessonTopic
import com.antiqua.imprint.data.MythSubCategory
import com.antiqua.imprint.data.PersianSubCategory

private fun LazyListScope.posterGridItems(
    lessons: List<ImprintLesson>,
    completedIds: Set<String>,
    savedIds: Set<String>,
    onToggleBookmark: (String) -> Unit,
    onSelect: (ImprintLesson) -> Unit
) {
    val rows = lessons.chunked(2)
    items(rows, key = { it.first().id }) { pair ->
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
                    onToggleBookmark = { onToggleBookmark(first.id) },
                    onClick = { onSelect(first) },
                    modifier = Modifier.weight(1f)
                )
                if (pair.size > 1) {
                    val second = pair[1]
                    PosterLessonCard(
                        lesson = second,
                        isCompleted = second.id in completedIds,
                        isSaved = second.id in savedIds,
                        onToggleBookmark = { onToggleBookmark(second.id) },
                        onClick = { onSelect(second) },
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

/**
 * Screen 1 in v5 Mockup: ایران باستان و شاهنامه
 * Deep turquoise + Persian gold + Girih tile backdrop + Hero Continue Card + Horizontal Shahnameh carousel + 2-column Poster Grid
 */
@Composable
fun PersianMythologySectionTab(
    repo: ImprintRepository,
    revision: Long,
    completedIds: Set<String>,
    savedIds: Set<String>,
    onToggleBookmark: (String) -> Unit,
    onStartLesson: (ImprintLesson, String) -> Unit
) {
    var selectedCategory by remember { mutableStateOf(PersianSubCategory.ALL_PERSIAN) }
    var query by remember { mutableStateOf("") }

    val allPersian = repo.persianMythologyAll
    val totalCount = allPersian.size
    val shahnamehCount = repo.shahnamehEpics.size
    val deitiesCount = repo.persianDeities.size
    val donePersian = remember(completedIds, totalCount) { allPersian.count { it.id in completedIds } }
    val progress = if (totalCount > 0) donePersian.toFloat() / totalCount.toFloat() else 0f
    val pct = (progress * 100).toInt()
    val heroPersian = remember(completedIds, totalCount) {
        allPersian.firstOrNull { it.id !in completedIds } ?: allPersian.first()
    }

    val itemsToShow = remember(selectedCategory, query, revision) {
        repo.filterPersianMythology(selectedCategory, query)
    }
    val poolTag = when (selectedCategory) {
        PersianSubCategory.SHAHNAMEH_EPICS -> "POOL_SHAHNAMEH"
        PersianSubCategory.PERSIAN_DEITIES -> "POOL_PERSIAN_DEITIES"
        PersianSubCategory.ALL_PERSIAN -> "POOL_PERSIAN_ALL"
    }
    val cats = listOf(
        PersianSubCategory.ALL_PERSIAN to "همه (${toPersianDigits(totalCount)})",
        PersianSubCategory.SHAHNAMEH_EPICS to "شاهنامه (${toPersianDigits(shahnamehCount)})",
        PersianSubCategory.PERSIAN_DEITIES to "ایزدان (${toPersianDigits(deitiesCount)})"
    )

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeroHeader(
                titleFa = "ایران باستان و شاهنامه",
                titleEn = "Ancient Iran & Shahnameh",
                subtitleFa = "حماسه‌های فردوسی، تاریخ شاهنشاهی ایران و ایزدان باستانی در قاب‌های تصویری",
                icon = { tint -> ImprintFaravaharIcon(tint = tint, size = 26.dp) }
            )
        }

        item {
            ContinueHeroCard(
                lesson = heroPersian,
                progress = progress.coerceAtLeast(0.06f),
                progressLabel = "${toPersianDigits(pct)}٪",
                caption = "درس جاری · ${toPersianDigits(donePersian)} از ${toPersianDigits(totalCount)}",
                onClick = { onStartLesson(heroPersian, "POOL_PERSIAN_ALL") }
            )
        }

        if (query.isBlank()) {
            item {
                SectionLabel(
                    title = "برگزیدهٔ شاهنامه",
                    action = "${toPersianDigits(shahnamehCount)} حماسه",
                    onAction = { selectedCategory = PersianSubCategory.SHAHNAMEH_EPICS }
                )
            }
            item {
                Rtl {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(repo.shahnamehEpics.take(10), key = { "strip_${it.id}" }) { epic ->
                            PosterLessonCard(
                                lesson = epic,
                                isCompleted = epic.id in completedIds,
                                isSaved = epic.id in savedIds,
                                onToggleBookmark = null,
                                onClick = { onStartLesson(epic, "POOL_SHAHNAMEH") },
                                modifier = Modifier.width(122.dp),
                                aspect = 0.72f,
                                compact = true
                            )
                        }
                    }
                }
            }
        }

        item {
            GlassSearchField(
                query = query,
                onQuery = { query = it },
                hint = "جستجو در شاهنامه و ایران باستان (رستم، سیمرغ، کوروش، مهر...)"
            )
        }

        item {
            SegmentedPills(
                options = cats.map { it.second },
                selected = cats.indexOfFirst { it.first == selectedCategory }.coerceAtLeast(0),
                onSelect = { selectedCategory = cats[it].first }
            )
        }

        if (itemsToShow.isEmpty()) {
            item { EmptyResultsCard(query = query, onClear = { query = "" }) }
        } else {
            posterGridItems(
                lessons = itemsToShow,
                completedIds = completedIds,
                savedIds = savedIds,
                onToggleBookmark = onToggleBookmark,
                onSelect = { onStartLesson(it, poolTag) }
            )
        }
    }
}

/**
 * Screen 2 in v5 Mockup: اسطوره‌شناسی یونان
 * Aegean navy-blue + marble gold + meander frieze + Segmented category bar + 2-column tall Poster Grid
 */
@Composable
fun GreekMythologySectionTab(
    repo: ImprintRepository,
    revision: Long,
    completedIds: Set<String>,
    savedIds: Set<String>,
    onToggleBookmark: (String) -> Unit,
    onStartLesson: (ImprintLesson, String) -> Unit
) {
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

    val cats = listOf(
        MythSubCategory.GREEK_GODS to "خدایان (${toPersianDigits(godsCount)})",
        MythSubCategory.HEROES_EPICS to "قهرمانان (${toPersianDigits(heroesCount)})",
        MythSubCategory.TITANS_METAMORPHOSES to "دگردیسی و حکمت (${toPersianDigits(wisdomCount)})",
        MythSubCategory.ALL_MYTHS to "همه (${toPersianDigits(totalMythsCount)})"
    )

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeroHeader(
                titleFa = "اسطوره‌شناسی یونان",
                titleEn = "Greek Mythology",
                subtitleFa = "خدایان کوه المپ، تایتان‌ها، پهلوانان ادیسه و دگردیسی‌های باستانی",
                icon = { tint -> ImprintTempleIcon(tint = tint, size = 25.dp) }
            )
        }

        item {
            SegmentedPills(
                options = cats.map { it.second },
                selected = cats.indexOfFirst { it.first == selectedCategory }.coerceAtLeast(0),
                onSelect = { selectedCategory = cats[it].first }
            )
        }

        item {
            GlassSearchField(
                query = query,
                onQuery = { query = it },
                hint = "جستجوی خدایان و اسطوره‌های یونان (زئوس، آتنا، ادیسه...)"
            )
        }

        if (itemsToShow.isEmpty()) {
            item { EmptyResultsCard(query = query, onClear = { query = "" }) }
        } else {
            posterGridItems(
                lessons = itemsToShow,
                completedIds = completedIds,
                savedIds = savedIds,
                onToggleBookmark = onToggleBookmark,
                onSelect = { onStartLesson(it, poolTag) }
            )
        }
    }
}

/**
 * اساطیر و خدایان هند — Saffron & Maroon Mandala Identity + 2-column tall Poster Grid
 */
@Composable
fun IndianMythologySectionTab(
    repo: ImprintRepository,
    revision: Long,
    completedIds: Set<String>,
    savedIds: Set<String>,
    onToggleBookmark: (String) -> Unit,
    onStartLesson: (ImprintLesson, String) -> Unit
) {
    var selectedCategory by remember { mutableStateOf(IndianSubCategory.INDIAN_GODS) }
    var query by remember { mutableStateOf("") }

    val godsCount = repo.indianGods.size
    val totalIndianCount = repo.indianMythologyAll.size
    val epicsCount = totalIndianCount - godsCount

    val itemsToShow = remember(selectedCategory, query, revision) {
        repo.filterIndianMythology(selectedCategory, query)
    }
    val poolTag = if (selectedCategory == IndianSubCategory.INDIAN_GODS) "POOL_INDIAN_GODS" else "POOL_INDIAN_MYTHS"

    val cats = listOf(
        IndianSubCategory.INDIAN_GODS to "خدایان (${toPersianDigits(godsCount)})",
        IndianSubCategory.INDIAN_EPICS to "حماسه‌ها و حکمت (${toPersianDigits(epicsCount)})",
        IndianSubCategory.ALL_INDIAN to "همه (${toPersianDigits(totalIndianCount)})"
    )

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeroHeader(
                titleFa = "خدایان و اساطیر هند",
                titleEn = "Indian Mythology",
                subtitleFa = "ایزدان ودایی، رامایانا، مهابهاراتا و حکایت‌های کهن سانسکریت",
                icon = { tint -> ImprintLotusIcon(tint = tint, size = 25.dp) }
            )
        }

        item {
            SegmentedPills(
                options = cats.map { it.second },
                selected = cats.indexOfFirst { it.first == selectedCategory }.coerceAtLeast(0),
                onSelect = { selectedCategory = cats[it].first }
            )
        }

        item {
            GlassSearchField(
                query = query,
                onQuery = { query = it },
                hint = "جستجوی خدایان و اساطیر هند (گانشا، شیوا، کریشنا، راما...)"
            )
        }

        if (itemsToShow.isEmpty()) {
            item { EmptyResultsCard(query = query, onClear = { query = "" }) }
        } else {
            posterGridItems(
                lessons = itemsToShow,
                completedIds = completedIds,
                savedIds = savedIds,
                onToggleBookmark = onToggleBookmark,
                onSelect = { onStartLesson(it, poolTag) }
            )
        }
    }
}

/**
 * Museum Home Stream ("امروز"):
 * Continue Hero Card with progress ring + Compact section stat pills + 3 Horizontal Poster Carousels + Daily Visual Stream
 */
@Composable
fun TodayVisualStreamTab(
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
    val totalLessons = repo.lessons.size.coerceAtLeast(1)
    val overallProgress = completedIds.size.toFloat() / totalLessons.toFloat()
    val pct = (overallProgress * 100).toInt()

    val wordsTotal = remember { repo.lessons.count { it.topic == LessonTopic.ENGLISH_WORDS } }
    val persianTotal = repo.persianMythologyAll.size
    val greekTotal = repo.greekMythologyAll.size
    val indianTotal = repo.indianMythologyAll.size

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            ContinueHeroCard(
                lesson = heroLesson,
                progress = overallProgress.coerceAtLeast(0.04f),
                progressLabel = "${toPersianDigits(pct)}٪",
                caption = "پیشنهاد امروز · ${toPersianDigits(completedIds.size)} از ${toPersianDigits(repo.lessons.size)}",
                onClick = { onStartLesson(heroLesson, null) }
            )
        }

        item {
            Rtl {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        Triple(toPersianDigits(persianTotal), "ایران", SectionIdentity.IRAN.accent),
                        Triple(toPersianDigits(greekTotal), "یونان", SectionIdentity.GREECE.accent),
                        Triple(toPersianDigits(indianTotal), "هند", SectionIdentity.INDIA.accent),
                        Triple(toPersianDigits(wordsTotal), "واژگان", pal.accentGold)
                    ).forEachIndexed { idx, (num, lbl, accent) ->
                        Surface(
                            color = pal.cardSurface,
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    when (idx) {
                                        0 -> onOpenPersianMythology()
                                        1 -> onOpenGreekMythology()
                                        2 -> onOpenIndianMythology()
                                        else -> onOpenWordsLibrary()
                                    }
                                }
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)
                            ) {
                                Text(num, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = accent)
                                Text(lbl, fontSize = 11.sp, color = pal.mutedInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }

        item {
            PantheonPosterStrip(
                titleFa = "ایران باستان و شاهنامه",
                actionFa = "همه (${toPersianDigits(persianTotal)}) ←",
                accentColor = SectionIdentity.IRAN.accent,
                lessons = repo.persianMythologyAll.take(14),
                completedIds = completedIds,
                savedIds = savedIds,
                onOpenSection = onOpenPersianMythology,
                onSelect = { onStartLesson(it, "POOL_PERSIAN_ALL") }
            )
        }

        item {
            PantheonPosterStrip(
                titleFa = "خدایان و اسطوره‌های یونان",
                actionFa = "همه (${toPersianDigits(greekTotal)}) ←",
                accentColor = SectionIdentity.GREECE.accent,
                lessons = repo.greekGods.take(14),
                completedIds = completedIds,
                savedIds = savedIds,
                onOpenSection = onOpenGreekMythology,
                onSelect = { onStartLesson(it, "POOL_GREEK_GODS") }
            )
        }

        item {
            PantheonPosterStrip(
                titleFa = "گنجینهٔ ریشهٔ واژگان · فارسی، اساطیر و دانش",
                actionFa = "همه (${toPersianDigits(wordsTotal)}) ←",
                accentColor = SectionIdentity.WORDS.accent,
                lessons = repo.vocabularyAll.take(16),
                completedIds = completedIds,
                savedIds = savedIds,
                onOpenSection = onOpenWordsLibrary,
                onSelect = { onStartLesson(it, "POOL_WORDS_ALL") }
            )
        }

        item {
            PantheonPosterStrip(
                titleFa = "خدایان و اساطیر هند",
                actionFa = "همه (${toPersianDigits(indianTotal)}) ←",
                accentColor = SectionIdentity.INDIA.accent,
                lessons = repo.indianGods.take(14),
                completedIds = completedIds,
                savedIds = savedIds,
                onOpenSection = onOpenIndianMythology,
                onSelect = { onStartLesson(it, "POOL_INDIAN_GODS") }
            )
        }

        item {
            SectionLabel(
                title = "جریان تصویری امروز",
                action = "${toPersianDigits(repo.courses.size)} دورهٔ موضوعی ←",
                onAction = onOpenCourses
            )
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
private fun PantheonPosterStrip(
    titleFa: String,
    actionFa: String,
    accentColor: Color,
    lessons: List<ImprintLesson>,
    completedIds: Set<String>,
    savedIds: Set<String>,
    onOpenSection: () -> Unit,
    onSelect: (ImprintLesson) -> Unit
) {
    val pal = LocalImprintPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Rtl {
            Row(
                modifier = Modifier.fillMaxWidth().clickable { onOpenSection() },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    titleFa,
                    color = pal.primaryInk,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    actionFa,
                    color = accentColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    maxLines = 1
                )
            }
        }
        Rtl {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(lessons, key = { "home_${it.id}" }) { item ->
                    PosterLessonCard(
                        lesson = item,
                        isCompleted = item.id in completedIds,
                        isSaved = item.id in savedIds,
                        onToggleBookmark = null,
                        onClick = { onSelect(item) },
                        modifier = Modifier.width(126.dp),
                        aspect = 0.72f,
                        compact = true
                    )
                }
            }
        }
    }
}
