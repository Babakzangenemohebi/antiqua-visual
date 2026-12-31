package com.antiqua.imprint.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antiqua.imprint.data.ImprintLangMode
import com.antiqua.imprint.data.ImprintLesson
import com.antiqua.imprint.data.ImprintRepository
import com.antiqua.imprint.data.LessonTopic

/**
 * v5 Museum 5-Slide Visual Reader (matching Screen 3 of the v5 Mockup):
 * - Section-aware gradient & ornament backdrop (Iran turquoise/gold, Greece Aegean blue, India saffron/maroon)
 * - Top glowing capsule story progress bar + translucent circular close & bookmark buttons
 * - Full-bleed framed artwork + floating rounded 28dp glass story cards with Vazirmatn Persian typography
 * - Directional slide transitions + horizontal swipe + large glowing pill action button ("بعدی ←")
 */
@Composable
fun ImprintSlideDeckOverlay(
    lesson: ImprintLesson,
    courseId: String?,
    repo: ImprintRepository,
    revision: Long,
    onSwitchLesson: (ImprintLesson) -> Unit,
    onDismiss: () -> Unit
) {
    val pal = LocalImprintPalette.current
    val sectionIdentityOn = remember(revision) { repo.isSectionIdentityEnabled() }
    val slideIdentity = remember(lesson.topic, sectionIdentityOn) {
        if (sectionIdentityOn) SectionIdentity.forTopic(lesson.topic) else null
    }

    var slideIndex by remember(lesson.id) { mutableIntStateOf(0) }
    val totalSlides = 5
    val isSaved = remember(lesson.id, revision) { repo.isBookmarked(lesson.id) }
    val isDone = remember(lesson.id, revision) { repo.isCompleted(lesson.id) }
    val langMode = remember(revision) { repo.getLangMode() }

    val (scene1En, scene2En) = remember(lesson.id) { lesson.storyScenesEn() }
    val (scene1Fa, scene2Fa) = remember(lesson.id) { lesson.storyScenesFa() }
    val etymSteps = remember(lesson.id) { lesson.etymologySteps() }

    val stageLabelsFa = listOf("نمای کلی", "ریشه و تبار", "پردهٔ اول", "پردهٔ دوم", "جمع‌بندی")
    val stageLabelsEn = listOf("Visual Hook", "Roots & Lineage", "Scene I", "Scene II", "Synthesis")

    BackHandler(onBack = {
        if (slideIndex > 0) slideIndex-- else onDismiss()
    })

    LaunchedEffect(lesson.id, slideIndex) {
        if (slideIndex == totalSlides - 1) {
            repo.markCompleted(lesson.id)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(sectionBrush(slideIdentity, pal))
            .sectionOrnament(slideIdentity, pal.accentGold)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 1. Top Segmented Story Progress + Floating Glass Controls
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    for (i in 0 until totalSlides) {
                        val barColor by animateColorAsState(
                            when {
                                i == slideIndex -> pal.accentGold
                                i < slideIndex -> pal.accentGold.copy(alpha = 0.55f)
                                else -> pal.primaryInk.copy(alpha = 0.16f)
                            },
                            tween(260),
                            label = "story_bar"
                        )
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .height(22.dp)
                                .clickable { slideIndex = i }
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(if (i == slideIndex) 6.dp else 4.5.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(barColor)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))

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
                            color = pal.primaryInk.copy(alpha = 0.10f),
                            shape = CircleShape,
                            border = BorderStroke(1.dp, pal.primaryInk.copy(alpha = 0.18f)),
                            modifier = Modifier.size(36.dp).clickable(onClick = onDismiss)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Close, contentDescription = "Close", tint = pal.primaryInk, modifier = Modifier.size(18.dp))
                            }
                        }

                        Surface(
                            color = pal.primaryInk.copy(alpha = 0.10f),
                            shape = CircleShape,
                            border = BorderStroke(1.dp, if (isSaved) pal.accentGold else pal.primaryInk.copy(alpha = 0.18f)),
                            modifier = Modifier.size(36.dp).clickable { repo.toggleBookmark(lesson.id) }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                ImprintRibbonIcon(
                                    tint = if (isSaved) pal.accentGold else pal.primaryInk,
                                    filled = isSaved,
                                    size = 16.dp
                                )
                            }
                        }

                        Surface(
                            color = pal.primaryInk.copy(alpha = 0.10f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, pal.primaryInk.copy(alpha = 0.16f)),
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
                    }

                    val headerText = if (langMode == ImprintLangMode.ENGLISH) {
                        "Slide ${slideIndex + 1} of $totalSlides · ${stageLabelsEn[slideIndex]}"
                    } else {
                        "اسلاید ${toPersianDigits(slideIndex + 1)} از ${toPersianDigits(totalSlides)} · ${stageLabelsFa[slideIndex]}"
                    }
                    Text(
                        text = headerText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = pal.primaryInk.copy(alpha = 0.88f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }

            // 2. Directional Animated Slide Body with Horizontal Swipe
            var dragAccum by remember(lesson.id, slideIndex) { mutableFloatStateOf(0f) }
            AnimatedContent(
                targetState = lesson.id to slideIndex,
                transitionSpec = {
                    val forward = if (targetState.first != initialState.first) true else targetState.second >= initialState.second
                    val dir = if (forward) 1 else -1
                    (slideInHorizontally(tween(300)) { dir * it / 5 } + fadeIn(tween(280))) togetherWith
                        (slideOutHorizontally(tween(240)) { -dir * it / 6 } + fadeOut(tween(200)))
                },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .pointerInput(lesson.id, slideIndex) {
                        detectHorizontalDragGestures(
                            onDragStart = { dragAccum = 0f },
                            onHorizontalDrag = { _, dragAmount -> dragAccum += dragAmount },
                            onDragEnd = {
                                if (dragAccum < -90f && slideIndex < totalSlides - 1) {
                                    slideIndex++
                                } else if (dragAccum > 90f && slideIndex > 0) {
                                    slideIndex--
                                }
                                dragAccum = 0f
                            }
                        )
                    },
                label = "v5_imprint_slide"
            ) { (_, step) ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    when (step) {
                        0 -> Slide1VisualHook(lesson, langMode)
                        1 -> Slide2LineageDiagram(lesson, etymSteps, langMode)
                        2 -> Slide3StoryScene(
                            stepTitleEn = "SCENE I · THE SPARK",
                            stepTitleFa = "پردهٔ اول · آغاز روایت",
                            lesson = lesson,
                            bodyEn = scene1En,
                            bodyFa = scene1Fa,
                            calloutEn = lesson.compactHookEn,
                            langMode = langMode
                        )
                        3 -> Slide3StoryScene(
                            stepTitleEn = "SCENE II · THE TURNING POINT",
                            stepTitleFa = "پردهٔ دوم · نقطهٔ عطف و معنا",
                            lesson = lesson,
                            bodyEn = scene2En,
                            bodyFa = scene2Fa,
                            calloutEn = lesson.mediumInsightEn,
                            langMode = langMode
                        )
                        else -> Slide5PersianTakeaway(lesson, isDone, langMode)
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }

            // 3. Bottom Pill Action Bar (matching Screen 3's glowing pill button)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, pal.paperBg.copy(alpha = 0.92f), pal.paperBg)
                        )
                    )
                    .navigationBarsPadding()
                    .padding(horizontal = 18.dp, vertical = 12.dp)
            ) {
                val isEn = langMode == ImprintLangMode.ENGLISH
                if (slideIndex < totalSlides - 1) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (slideIndex > 0) {
                            Surface(
                                color = pal.cardSurface.copy(alpha = 0.9f),
                                shape = CircleShape,
                                border = BorderStroke(1.dp, pal.accentGold.copy(alpha = 0.35f)),
                                modifier = Modifier.size(50.dp).clickable { slideIndex-- }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back",
                                        tint = pal.primaryInk,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = { slideIndex++ },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = pal.primaryBtnBg,
                                contentColor = pal.primaryBtnFg
                            ),
                            shape = RoundedCornerShape(50),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp),
                            modifier = Modifier.weight(1f).height(52.dp)
                        ) {
                            if (isEn) {
                                Text("Continue", fontWeight = FontWeight.ExtraBold, fontSize = 15.5.sp)
                                Spacer(Modifier.width(8.dp))
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, null, modifier = Modifier.size(18.dp))
                            } else {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("بعدی", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = pal.cardSurface.copy(alpha = 0.9f),
                            shape = CircleShape,
                            border = BorderStroke(1.dp, pal.accentGold.copy(alpha = 0.35f)),
                            modifier = Modifier.size(48.dp).clickable { slideIndex-- }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = pal.primaryInk, modifier = Modifier.size(19.dp))
                            }
                        }

                        OutlinedButton(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.3.dp, pal.emerald),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            modifier = Modifier.weight(0.85f).height(50.dp)
                        ) {
                            Icon(Icons.Default.Check, null, tint = pal.emerald, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = if (isEn) "Done" else "تمام",
                                color = pal.emerald,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                maxLines = 1
                            )
                        }

                        Button(
                            onClick = {
                                repo.getNextLesson(lesson.id, courseId)?.let { next ->
                                    onSwitchLesson(next)
                                } ?: onDismiss()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = pal.primaryBtnBg,
                                contentColor = pal.primaryBtnFg
                            ),
                            shape = RoundedCornerShape(50),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                            modifier = Modifier.weight(1.35f).height(50.dp)
                        ) {
                            if (isEn) {
                                Text("Next Lesson", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, maxLines = 1)
                                Spacer(Modifier.width(6.dp))
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, null, modifier = Modifier.size(16.dp))
                            } else {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("درس بعدی", fontWeight = FontWeight.ExtraBold, fontSize = 14.5.sp, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Slide1VisualHook(lesson: ImprintLesson, langMode: ImprintLangMode) {
    val pal = LocalImprintPalette.current
    val artShape = RoundedCornerShape(28.dp)
    val cardShape = RoundedCornerShape(28.dp)

    Column(modifier = Modifier.fillMaxWidth()) {
        // Framed Museum Painting with Soft Bottom Veil
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.12f)
                .shadow(14.dp, artShape)
                .clip(artShape)
                .background(pal.sunkenTint)
                .border(1.2.dp, pal.accentGold.copy(alpha = 0.45f), artShape)
        ) {
            ImprintPlateImage(
                drawableName = lesson.drawableName,
                contentDescription = lesson.title,
                thumbnail = false,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Black.copy(alpha = 0.15f),
                            0.60f to Color.Transparent,
                            1f to pal.paperBg.copy(alpha = 0.85f)
                        )
                    )
            )
            Box(modifier = Modifier.align(Alignment.TopStart).padding(12.dp)) {
                TopicPill(lesson.topic)
            }
        }

        // Overlapping Floating Glass Card (matching Screen 3 of the mockup)
        Surface(
            color = pal.cardSurface.copy(alpha = 0.95f),
            shape = cardShape,
            border = BorderStroke(1.2.dp, pal.accentGold.copy(alpha = 0.40f)),
            shadowElevation = 10.dp,
            modifier = Modifier.fillMaxWidth().offset(y = (-18).dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (langMode != ImprintLangMode.ENGLISH) {
                    Rtl {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = lesson.persianTitle,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 21.sp,
                                lineHeight = 30.sp,
                                color = pal.accentGold,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = buildString {
                                    append(lesson.title)
                                    val sub = lesson.deityDomain.ifBlank { lesson.subtitle }
                                    if (sub.isNotBlank()) append(" · ").append(sub)
                                },
                                fontFamily = FontFamily.Serif,
                                fontSize = 13.sp,
                                color = pal.mutedInk,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = lesson.title,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 25.sp,
                            color = pal.accentGold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = lesson.deityDomain.ifBlank { lesson.subtitle },
                            fontFamily = FontFamily.Serif,
                            fontStyle = FontStyle.Italic,
                            fontSize = 13.5.sp,
                            color = pal.mutedInk,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                if (lesson.deityDomainFa.isNotBlank() && langMode != ImprintLangMode.ENGLISH) {
                    Rtl {
                        Surface(
                            color = pal.accentGold.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val prefix = if (lesson.isDeity) "قلمرو ایزدی: " else "خاستگاه حماسی: "
                            Text(
                                text = "$prefix${lesson.deityDomainFa}",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = pal.accentGold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                if (langMode != ImprintLangMode.ENGLISH) {
                    Rtl {
                        Text(
                            text = lesson.persianShortMeaning,
                            fontSize = 15.5.sp,
                            lineHeight = 27.sp,
                            color = pal.primaryInk,
                            textAlign = TextAlign.Start,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                if (langMode != ImprintLangMode.PERSIAN) {
                    Surface(
                        color = pal.paperBg.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, pal.primaryInk.copy(alpha = 0.08f))
                    ) {
                        Text(
                            text = lesson.compactHookEn,
                            fontFamily = FontFamily.Serif,
                            fontSize = 15.5.sp,
                            lineHeight = 24.sp,
                            color = pal.primaryInk.copy(alpha = 0.92f),
                            modifier = Modifier.fillMaxWidth().padding(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Slide2LineageDiagram(
    lesson: ImprintLesson,
    steps: List<String>,
    langMode: ImprintLangMode
) {
    val pal = LocalImprintPalette.current
    Rtl {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = if (langMode == ImprintLangMode.ENGLISH) "CONCEPT ANATOMY & ROOTS" else "تبارشناسی و مسیر تاریخی",
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                color = pal.accentGold
            )
            Text(
                text = if (langMode == ImprintLangMode.ENGLISH) "How ${lesson.title} Travelled Through Time" else "سفرِ «${lesson.persianTitle.substringBefore("—").trim()}» در گذر زمان",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 21.sp,
                lineHeight = 30.sp,
                color = pal.primaryInk
            )
        }
    }

    Surface(
        color = pal.cardSurface.copy(alpha = 0.94f),
        shape = RoundedCornerShape(26.dp),
        border = BorderStroke(1.2.dp, pal.accentGold.copy(alpha = 0.38f)),
        shadowElevation = 8.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
            steps.forEachIndexed { idx, node ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = if (idx == steps.lastIndex) pal.primaryBtnBg else pal.accentGold.copy(alpha = 0.18f),
                        shape = CircleShape,
                        border = BorderStroke(1.3.dp, pal.accentGold),
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "${idx + 1}",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.5.sp,
                                color = if (idx == steps.lastIndex) pal.primaryBtnFg else pal.accentGold
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Surface(
                        color = if (idx == steps.lastIndex) pal.accentGold.copy(alpha = 0.16f) else pal.paperBg.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, pal.accentGold.copy(alpha = if (idx == steps.lastIndex) 0.45f else 0.12f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = node,
                            fontFamily = FontFamily.Serif,
                            fontWeight = if (idx == steps.lastIndex) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 14.5.sp,
                            color = pal.primaryInk,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp)
                        )
                    }
                }
                if (idx < steps.lastIndex) {
                    Box(
                        modifier = Modifier
                            .padding(start = 15.dp)
                            .width(2.dp)
                            .height(18.dp)
                            .background(pal.accentGold.copy(alpha = 0.65f))
                    )
                }
            }
        }
    }

    if (langMode != ImprintLangMode.ENGLISH) {
        Rtl {
            Surface(
                color = pal.cardSurface.copy(alpha = 0.94f),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, pal.accentGold.copy(alpha = 0.30f)),
                shadowElevation = 6.dp
            ) {
                Text(
                    text = lesson.mediumInsightFa,
                    fontSize = 15.5.sp,
                    lineHeight = 28.sp,
                    color = pal.primaryInk,
                    modifier = Modifier.fillMaxWidth().padding(18.dp)
                )
            }
        }
    }

    if (langMode != ImprintLangMode.PERSIAN) {
        Surface(
            color = pal.cardSurface.copy(alpha = 0.85f),
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, pal.primaryInk.copy(alpha = 0.10f))
        ) {
            Text(
                text = lesson.mediumInsightEn,
                fontFamily = FontFamily.Serif,
                fontSize = 15.5.sp,
                lineHeight = 25.sp,
                color = pal.primaryInk.copy(alpha = 0.92f),
                modifier = Modifier.fillMaxWidth().padding(18.dp)
            )
        }
    }
}

@Composable
private fun Slide3StoryScene(
    stepTitleEn: String,
    stepTitleFa: String,
    lesson: ImprintLesson,
    bodyEn: String,
    bodyFa: String,
    calloutEn: String,
    langMode: ImprintLangMode
) {
    val pal = LocalImprintPalette.current
    val bannerShape = RoundedCornerShape(26.dp)

    // Atmospheric Art Banner
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(168.dp)
            .shadow(10.dp, bannerShape)
            .clip(bannerShape)
            .background(pal.sunkenTint)
            .border(1.1.dp, pal.accentGold.copy(alpha = 0.40f), bannerShape)
    ) {
        ImprintPlateImage(
            drawableName = lesson.drawableName,
            contentDescription = lesson.title,
            thumbnail = false,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.40f to Color.Black.copy(alpha = 0.25f),
                        1f to Color.Black.copy(alpha = 0.86f)
                    )
                )
        )
        Rtl {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text = if (langMode == ImprintLangMode.ENGLISH) stepTitleEn else stepTitleFa,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFF3CF7A)
                )
                Text(
                    text = if (langMode == ImprintLangMode.ENGLISH) lesson.title else lesson.persianTitle,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }

    // Floating Glass Story Card
    if (langMode != ImprintLangMode.ENGLISH) {
        Rtl {
            Surface(
                color = pal.cardSurface.copy(alpha = 0.95f),
                shape = RoundedCornerShape(26.dp),
                border = BorderStroke(1.2.dp, pal.accentGold.copy(alpha = 0.38f)),
                shadowElevation = 8.dp
            ) {
                Text(
                    text = bodyFa,
                    fontSize = 16.sp,
                    lineHeight = 29.sp,
                    color = pal.primaryInk,
                    modifier = Modifier.fillMaxWidth().padding(20.dp)
                )
            }
        }
    }

    if (langMode != ImprintLangMode.PERSIAN) {
        Surface(
            color = pal.cardSurface.copy(alpha = 0.90f),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, pal.primaryInk.copy(alpha = 0.12f)),
            shadowElevation = 4.dp
        ) {
            Text(
                text = bodyEn,
                fontFamily = FontFamily.Serif,
                fontSize = 16.5.sp,
                lineHeight = 27.sp,
                color = pal.primaryInk,
                modifier = Modifier.fillMaxWidth().padding(20.dp)
            )
        }
    }

    if (langMode == ImprintLangMode.ENGLISH) {
        Surface(
            color = pal.accentGold.copy(alpha = 0.15f),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, pal.accentGold.copy(alpha = 0.35f))
        ) {
            Text(
                text = "“$calloutEn”",
                fontFamily = FontFamily.Serif,
                fontStyle = FontStyle.Italic,
                fontSize = 14.5.sp,
                lineHeight = 22.sp,
                color = pal.primaryInk,
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            )
        }
    }
}

@Composable
private fun Slide5PersianTakeaway(
    lesson: ImprintLesson,
    isDone: Boolean,
    langMode: ImprintLangMode
) {
    val pal = LocalImprintPalette.current
    Rtl {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(
                color = pal.emerald.copy(alpha = 0.18f),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, pal.emerald.copy(alpha = 0.55f))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Icon(Icons.Default.Check, null, tint = pal.emerald, modifier = Modifier.size(16.dp))
                    Text(
                        text = if (langMode == ImprintLangMode.ENGLISH) "LESSON MASTERED" else if (isDone) "این درس آموخته شد" else "پایان درس تصویری",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = pal.emerald
                    )
                }
            }
        }
    }

    if (langMode != ImprintLangMode.ENGLISH) {
        Rtl {
            Surface(
                color = pal.cardSurface.copy(alpha = 0.96f),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.5.dp, pal.accentGold.copy(alpha = 0.65f)),
                shadowElevation = 10.dp
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "✦ ${lesson.persianTitle}",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        lineHeight = 30.sp,
                        color = pal.accentGold
                    )
                    Surface(
                        color = pal.accentGold.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            text = "چکیده: ${lesson.persianShortMeaning}",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.5.sp,
                            lineHeight = 25.sp,
                            color = pal.primaryInk,
                            modifier = Modifier.fillMaxWidth().padding(14.dp)
                        )
                    }
                    Text(
                        text = lesson.fullStoryFa,
                        fontSize = 15.5.sp,
                        lineHeight = 29.sp,
                        color = pal.primaryInk,
                        textAlign = TextAlign.Start
                    )
                }
            }
        }
    } else {
        Surface(
            color = pal.cardSurface.copy(alpha = 0.96f),
            shape = RoundedCornerShape(28.dp),
            border = BorderStroke(1.5.dp, pal.accentGold.copy(alpha = 0.65f)),
            shadowElevation = 10.dp
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "✦ ${lesson.title}",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = pal.accentGold
                )
                Text(
                    text = lesson.fullStoryEn,
                    fontFamily = FontFamily.Serif,
                    fontSize = 16.5.sp,
                    lineHeight = 27.sp,
                    color = pal.primaryInk
                )
            }
        }
    }

    Surface(
        color = pal.cardSurface.copy(alpha = 0.88f),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, pal.accentGold.copy(alpha = 0.25f))
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Text(
                text = "MEMORY ANCHOR · حلقهٔ یادسپاری",
                fontSize = 10.5.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.8.sp,
                color = pal.accentGold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${lesson.title} — ${lesson.etymologyChain}",
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = pal.primaryInk
            )
        }
    }
}
