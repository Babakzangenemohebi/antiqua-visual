package com.antiqua.imprint.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antiqua.imprint.data.ImprintAppTheme
import com.antiqua.imprint.data.ImprintLangMode
import com.antiqua.imprint.data.ImprintLesson
import com.antiqua.imprint.data.ImprintRepository
import com.antiqua.imprint.data.LessonTopic
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Dynamic 4-Theme Palette System for Antiqua Visual (Imprint Edition)
 */
data class ImprintPalette(
    val theme: ImprintAppTheme,
    val paperBg: Color,
    val cardSurface: Color,
    val sunkenTint: Color,
    val primaryInk: Color,
    val mutedInk: Color,
    val accentGold: Color,
    val accentGoldSoft: Color,
    val crimson: Color,
    val aegean: Color,
    val aegeanSoft: Color,
    val emerald: Color,
    val emeraldSoft: Color,
    val primaryBtnBg: Color,
    val primaryBtnFg: Color
) {
    fun toColorScheme(): ColorScheme {
        return if (theme.isDark) {
            darkColorScheme(
                primary = primaryBtnBg,
                onPrimary = primaryBtnFg,
                secondary = accentGold,
                onSecondary = Color(0xFF141210),
                tertiary = crimson,
                background = paperBg,
                onBackground = primaryInk,
                surface = cardSurface,
                onSurface = primaryInk,
                surfaceVariant = sunkenTint,
                onSurfaceVariant = mutedInk
            )
        } else {
            lightColorScheme(
                primary = primaryBtnBg,
                onPrimary = primaryBtnFg,
                secondary = accentGold,
                onSecondary = Color.White,
                tertiary = crimson,
                background = paperBg,
                onBackground = primaryInk,
                surface = cardSurface,
                onSurface = primaryInk,
                surfaceVariant = sunkenTint,
                onSurfaceVariant = mutedInk
            )
        }
    }

    companion object {
        fun forTheme(theme: ImprintAppTheme): ImprintPalette = when (theme) {
            ImprintAppTheme.IVORY_PAPER -> ImprintPalette(
                theme = theme,
                paperBg = Color(0xFFF7F4ED),
                cardSurface = Color(0xFFFFFFFF),
                sunkenTint = Color(0xFFEDE7DA),
                primaryInk = Color(0xFF191715),
                mutedInk = Color(0xFF665E54),
                accentGold = Color(0xFFC88728),
                accentGoldSoft = Color(0xFFF6E9D0),
                crimson = Color(0xFF94332A),
                aegean = Color(0xFF285358),
                aegeanSoft = Color(0xFFE3EEEF),
                emerald = Color(0xFF256B48),
                emeraldSoft = Color(0xFFE1F1E8),
                primaryBtnBg = Color(0xFF191715),
                primaryBtnFg = Color(0xFFFFFFFF)
            )
            ImprintAppTheme.MIDNIGHT_OBSIDIAN -> ImprintPalette(
                theme = theme,
                paperBg = Color(0xFF121417),
                cardSurface = Color(0xFF1C1F24),
                sunkenTint = Color(0xFF272B33),
                primaryInk = Color(0xFFF3EFE6),
                mutedInk = Color(0xFFA7A095),
                accentGold = Color(0xFFE3A84B),
                accentGoldSoft = Color(0xFF332919),
                crimson = Color(0xFFE47B70),
                aegean = Color(0xFF77BFC7),
                aegeanSoft = Color(0xFF1C2F33),
                emerald = Color(0xFF5CC892),
                emeraldSoft = Color(0xFF193226),
                primaryBtnBg = Color(0xFFE3A84B),
                primaryBtnFg = Color(0xFF141210)
            )
            ImprintAppTheme.ROYAL_SEPIA -> ImprintPalette(
                theme = theme,
                paperBg = Color(0xFFEDE0C9),
                cardSurface = Color(0xFFF9F1E1),
                sunkenTint = Color(0xFFE0CEAE),
                primaryInk = Color(0xFF25160C),
                mutedInk = Color(0xFF6A4F37),
                accentGold = Color(0xFFB57D27),
                accentGoldSoft = Color(0xFFF2DFBA),
                crimson = Color(0xFF8C2D25),
                aegean = Color(0xFF2C5155),
                aegeanSoft = Color(0xFFDCE6E3),
                emerald = Color(0xFF276444),
                emeraldSoft = Color(0xFFD8E9DC),
                primaryBtnBg = Color(0xFF25160C),
                primaryBtnFg = Color(0xFFFBF5E8)
            )
            ImprintAppTheme.AEGEAN_SAGE -> ImprintPalette(
                theme = theme,
                paperBg = Color(0xFFEAEFEA),
                cardSurface = Color(0xFFF8FBF8),
                sunkenTint = Color(0xFFD9E2DA),
                primaryInk = Color(0xFF162520),
                mutedInk = Color(0xFF52665E),
                accentGold = Color(0xFFA97928),
                accentGoldSoft = Color(0xFFEFE6CE),
                crimson = Color(0xFF8B362F),
                aegean = Color(0xFF22555A),
                aegeanSoft = Color(0xFFD7E8E9),
                emerald = Color(0xFF216B49),
                emeraldSoft = Color(0xFFD6ECE0),
                primaryBtnBg = Color(0xFF1A3A36),
                primaryBtnFg = Color(0xFFFFFFFF)
            )
        }
    }
}

val LocalImprintPalette = staticCompositionLocalOf {
    ImprintPalette.forTheme(ImprintAppTheme.IVORY_PAPER)
}

object ImprintBitmapCache {
    private val cache = object : LruCache<String, Bitmap>(16 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount / 1024
    }

    fun load(context: Context, drawableName: String, thumbnail: Boolean): ImageBitmap? {
        val key = "$drawableName:${if (thumbnail) "t" else "f"}"
        cache.get(key)?.let { if (!it.isRecycled) return it.asImageBitmap() }
        val resId = context.resources.getIdentifier(drawableName, "drawable", context.packageName)
        if (resId == 0) return null
        return runCatching {
            val opts = BitmapFactory.Options().apply {
                inSampleSize = if (thumbnail) 2 else 1
                inPreferredConfig = if (thumbnail) Bitmap.Config.RGB_565 else Bitmap.Config.ARGB_8888
            }
            val bmp = BitmapFactory.decodeResource(context.resources, resId, opts) ?: return null
            cache.put(key, bmp)
            bmp.asImageBitmap()
        }.getOrNull()
    }
}

@Composable
fun ImprintPlateImage(
    drawableName: String,
    contentDescription: String?,
    thumbnail: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val pal = LocalImprintPalette.current
    var bmp by remember(drawableName, thumbnail) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(drawableName, thumbnail) {
        bmp = withContext(Dispatchers.IO) {
            ImprintBitmapCache.load(context, drawableName, thumbnail)
        }
    }
    val cur = bmp
    if (cur != null) {
        Image(
            bitmap = cur,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        Box(modifier = modifier.background(pal.sunkenTint))
    }
}

@Composable
fun ImprintQuillIcon(tint: Color, size: Dp = 15.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val s = Stroke(width = w * 0.10f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val p = Path().apply {
            moveTo(w * 0.16f, h * 0.86f)
            lineTo(w * 0.36f, h * 0.64f)
            cubicTo(w * 0.34f, h * 0.36f, w * 0.58f, h * 0.14f, w * 0.86f, h * 0.12f)
            cubicTo(w * 0.84f, h * 0.42f, w * 0.64f, h * 0.66f, w * 0.36f, h * 0.64f)
        }
        drawPath(p, color = tint, style = s)
        drawLine(tint, Offset(w * 0.22f, h * 0.80f), Offset(w * 0.76f, h * 0.24f), strokeWidth = w * 0.08f)
    }
}

@Composable
fun ImprintTempleIcon(tint: Color, size: Dp = 15.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = w * 0.095f
        val roof = Path().apply {
            moveTo(w * 0.12f, h * 0.34f)
            lineTo(w * 0.50f, h * 0.12f)
            lineTo(w * 0.88f, h * 0.34f)
            close()
        }
        drawPath(roof, color = tint, style = Stroke(width = sw, join = StrokeJoin.Round))
        for (cx in listOf(0.26f, 0.50f, 0.74f)) {
            drawLine(tint, Offset(w * cx, h * 0.36f), Offset(w * cx, h * 0.78f), strokeWidth = sw)
        }
        drawLine(tint, Offset(w * 0.10f, h * 0.82f), Offset(w * 0.90f, h * 0.82f), strokeWidth = sw * 1.1f)
    }
}

@Composable
fun ImprintLotusIcon(tint: Color, size: Dp = 15.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = w * 0.095f
        val st = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        // Center lotus petal
        val centerPetal = Path().apply {
            moveTo(w * 0.50f, h * 0.76f)
            cubicTo(w * 0.28f, h * 0.54f, w * 0.34f, h * 0.24f, w * 0.50f, h * 0.12f)
            cubicTo(w * 0.66f, h * 0.24f, w * 0.72f, h * 0.54f, w * 0.50f, h * 0.76f)
            close()
        }
        drawPath(centerPetal, color = tint, style = st)
        // Left lotus petal
        val leftPetal = Path().apply {
            moveTo(w * 0.46f, h * 0.76f)
            cubicTo(w * 0.20f, h * 0.72f, w * 0.08f, h * 0.48f, w * 0.14f, h * 0.28f)
            cubicTo(w * 0.28f, h * 0.32f, w * 0.36f, h * 0.50f, w * 0.46f, h * 0.76f)
        }
        drawPath(leftPetal, color = tint, style = st)
        // Right lotus petal
        val rightPetal = Path().apply {
            moveTo(w * 0.54f, h * 0.76f)
            cubicTo(w * 0.80f, h * 0.72f, w * 0.92f, h * 0.48f, w * 0.86f, h * 0.28f)
            cubicTo(w * 0.72f, h * 0.32f, w * 0.64f, h * 0.50f, w * 0.54f, h * 0.76f)
        }
        drawPath(rightPetal, color = tint, style = st)
        drawLine(tint, Offset(w * 0.20f, h * 0.86f), Offset(w * 0.80f, h * 0.86f), strokeWidth = sw)
    }
}

@Composable
fun ImprintFaravaharIcon(tint: Color, size: Dp = 15.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = w * 0.095f
        // Central solar ring
        drawCircle(
            color = tint,
            radius = w * 0.16f,
            center = Offset(w * 0.50f, h * 0.48f),
            style = Stroke(width = sw)
        )
        // Left & right tiered outstretched wings
        drawLine(tint, Offset(w * 0.06f, h * 0.36f), Offset(w * 0.33f, h * 0.42f), strokeWidth = sw, cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.12f, h * 0.52f), Offset(w * 0.33f, h * 0.52f), strokeWidth = sw, cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.94f, h * 0.36f), Offset(w * 0.67f, h * 0.42f), strokeWidth = sw, cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.88f, h * 0.52f), Offset(w * 0.67f, h * 0.52f), strokeWidth = sw, cap = StrokeCap.Round)
        // Upper figure & lower tail streamers
        drawCircle(color = tint, radius = w * 0.08f, center = Offset(w * 0.50f, h * 0.22f))
        drawLine(tint, Offset(w * 0.42f, h * 0.64f), Offset(w * 0.28f, h * 0.84f), strokeWidth = sw, cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.58f, h * 0.64f), Offset(w * 0.72f, h * 0.84f), strokeWidth = sw, cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.50f, h * 0.65f), Offset(w * 0.50f, h * 0.86f), strokeWidth = sw, cap = StrokeCap.Round)
    }
}

@Composable
fun ImprintRibbonIcon(tint: Color, filled: Boolean, size: Dp = 18.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val p = Path().apply {
            moveTo(w * 0.22f, h * 0.12f)
            lineTo(w * 0.78f, h * 0.12f)
            lineTo(w * 0.78f, h * 0.88f)
            lineTo(w * 0.50f, h * 0.68f)
            lineTo(w * 0.22f, h * 0.88f)
            close()
        }
        if (filled) drawPath(p, color = tint)
        else drawPath(p, color = tint, style = Stroke(width = w * 0.10f, join = StrokeJoin.Round))
    }
}

@Composable
fun TopicPill(topic: LessonTopic) {
    val pal = LocalImprintPalette.current
    val bg = when (topic) {
        LessonTopic.ENGLISH_WORDS -> pal.sunkenTint
        LessonTopic.PERSIAN_MYTHOLOGY -> pal.accentGoldSoft
        LessonTopic.GREEK_MYTHOLOGY -> pal.aegeanSoft
        LessonTopic.INDIAN_MYTHOLOGY -> pal.emeraldSoft
    }
    val fg = when (topic) {
        LessonTopic.ENGLISH_WORDS -> pal.primaryInk
        LessonTopic.PERSIAN_MYTHOLOGY -> pal.crimson
        LessonTopic.GREEK_MYTHOLOGY -> pal.aegean
        LessonTopic.INDIAN_MYTHOLOGY -> pal.emerald
    }
    Surface(color = bg, shape = RoundedCornerShape(20.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        ) {
            when (topic) {
                LessonTopic.ENGLISH_WORDS -> ImprintQuillIcon(tint = fg, size = 12.dp)
                LessonTopic.PERSIAN_MYTHOLOGY -> ImprintFaravaharIcon(tint = fg, size = 13.dp)
                LessonTopic.GREEK_MYTHOLOGY -> ImprintTempleIcon(tint = fg, size = 12.dp)
                LessonTopic.INDIAN_MYTHOLOGY -> ImprintLotusIcon(tint = fg, size = 12.dp)
            }
            Text(
                text = "${topic.labelEn} · ${topic.labelFa}",
                color = fg,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * IN-WINDOW FULL-SCREEN IMPRINT 5-SLIDE VISUAL PLAYER
 * Uses Activity window hierarchy + BackHandler instead of Dialog so Android system navigation bars
 * and rounded screen corners NEVER clip or push bottom buttons off-screen!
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
    var slideIndex by remember(lesson.id) { mutableIntStateOf(0) }
    val totalSlides = 5
    val isSaved = remember(lesson.id, revision) { repo.isBookmarked(lesson.id) }
    val isDone = remember(lesson.id, revision) { repo.isCompleted(lesson.id) }
    val langMode = remember(revision) { repo.getLangMode() }

    val (scene1En, scene2En) = remember(lesson.id) { lesson.storyScenesEn() }
    val (scene1Fa, scene2Fa) = remember(lesson.id) { lesson.storyScenesFa() }
    val etymSteps = remember(lesson.id) { lesson.etymologySteps() }

    BackHandler(onBack = {
        if (slideIndex > 0) slideIndex-- else onDismiss()
    })

    LaunchedEffect(lesson.id, slideIndex) {
        if (slideIndex == totalSlides - 1) {
            repo.markCompleted(lesson.id)
        }
    }

    Surface(color = pal.paperBg, modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 1. Top Segmented Progress Header (statusBarsPadding safe + 22dp comfortable touch target)
            val stageLabels = listOf(
                "نمای کلی · Hook",
                "ریشه و تبار · Roots",
                "پردهٔ اول · Scene I",
                "پردهٔ دوم · Scene II",
                "جمع‌بندی · Synthesis"
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(pal.cardSurface)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (i in 0 until totalSlides) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .height(20.dp)
                                .clickable { slideIndex = i }
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.5.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(
                                        when {
                                            i < slideIndex -> pal.primaryInk
                                            i == slideIndex -> pal.accentGold
                                            else -> pal.sunkenTint
                                        }
                                    )
                            )
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(onClick = onDismiss, modifier = Modifier.size(34.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = pal.primaryInk)
                        }
                        Text(
                            text = "${slideIndex + 1}/$totalSlides · ${stageLabels[slideIndex]}",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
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
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                        IconButton(
                            onClick = { repo.toggleBookmark(lesson.id) },
                            modifier = Modifier.size(34.dp)
                        ) {
                            ImprintRibbonIcon(
                                tint = if (isSaved) pal.crimson else pal.mutedInk,
                                filled = isSaved,
                                size = 18.dp
                            )
                        }
                    }
                }
            }

            // 2. Animated Visual Slide Body (supports horizontal swipe + resets scroll on lesson/slide change!)
            var dragAccum by remember(lesson.id, slideIndex) { mutableFloatStateOf(0f) }
            AnimatedContent(
                targetState = lesson.id to slideIndex,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .pointerInput(lesson.id, slideIndex) {
                        detectHorizontalDragGestures(
                            onDragStart = { dragAccum = 0f },
                            onHorizontalDrag = { _, dragAmount -> dragAccum += dragAmount },
                            onDragEnd = {
                                if (dragAccum < -95f && slideIndex < totalSlides - 1) {
                                    slideIndex++
                                } else if (dragAccum > 95f && slideIndex > 0) {
                                    slideIndex--
                                }
                                dragAccum = 0f
                            }
                        )
                    },
                label = "imprint_slide"
            ) { (_, step) ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(15.dp)
                ) {
                    when (step) {
                        0 -> Slide1VisualHook(lesson, langMode)
                        1 -> Slide2LineageDiagram(lesson, etymSteps, langMode)
                        2 -> Slide3StoryScene(
                            stepTitle = "VISUAL SCENE I · THE SPARK",
                            stepTitleFa = "پردهٔ اول · آغازِ روایت",
                            lesson = lesson,
                            bodyEn = scene1En,
                            bodyFa = scene1Fa,
                            calloutEn = lesson.compactHookEn,
                            langMode = langMode
                        )
                        3 -> Slide3StoryScene(
                            stepTitle = "VISUAL SCENE II · THE TURNING POINT",
                            stepTitleFa = "پردهٔ دوم · نقطهٔ عطف و معنا",
                            lesson = lesson,
                            bodyEn = scene2En,
                            bodyFa = scene2Fa,
                            calloutEn = lesson.mediumInsightEn,
                            langMode = langMode
                        )
                        else -> Slide5PersianTakeaway(lesson, isDone, langMode)
                    }
                }
            }

            // 3. Inset-Safe, Weighted Bottom Action Bar (Never protrudes off bottom or sides!)
            Surface(
                color = pal.cardSurface,
                border = BorderStroke(0.8.dp, pal.sunkenTint),
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (slideIndex < totalSlides - 1) {
                        if (slideIndex > 0) {
                            OutlinedButton(
                                onClick = { slideIndex-- },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, pal.mutedInk.copy(alpha = 0.45f)),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                                modifier = Modifier.height(46.dp)
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = pal.primaryInk,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = "Back",
                                    color = pal.primaryInk,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.5.sp,
                                    maxLines = 1
                                )
                            }
                        }

                        Button(
                            onClick = { slideIndex++ },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = pal.primaryBtnBg,
                                contentColor = pal.primaryBtnFg
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                            modifier = Modifier.weight(1f).height(46.dp)
                        ) {
                            Text(
                                text = "Continue",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.width(7.dp))
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    } else {
                        // Slide 5: 3 bounded, weighted buttons that fit even 320dp screens!
                        OutlinedButton(
                            onClick = { slideIndex-- },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, pal.mutedInk.copy(alpha = 0.45f)),
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier.size(46.dp)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = pal.primaryInk,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        OutlinedButton(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.2.dp, pal.emerald),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                            modifier = Modifier.weight(0.85f).height(46.dp)
                        ) {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = null,
                                tint = pal.emerald,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Done",
                                color = pal.emerald,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Button(
                            onClick = {
                                repo.getNextLesson(lesson.id, courseId)?.let { next ->
                                    onSwitchLesson(next)
                                } ?: onDismiss()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = pal.accentGold,
                                contentColor = if (pal.theme.isDark) Color(0xFF141210) else Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            modifier = Modifier.weight(1.25f).height(46.dp)
                        ) {
                            Text(
                                text = "Next Lesson",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.width(5.dp))
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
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
    val badgeLabel = when {
        lesson.isPersianDeity -> "ایزدان ایران · YAZATAS"
        lesson.topic == LessonTopic.PERSIAN_MYTHOLOGY -> "شاهنامه · SHAHNAMEH"
        lesson.isIndianGod -> "خدایان هند · PANTHEON"
        lesson.isGreekGod -> "خدایان یونان · PANTHEON"
        else -> null
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.weight(1f, fill = false)) {
            TopicPill(lesson.topic)
        }
        if (badgeLabel != null) {
            Surface(
                color = pal.accentGoldSoft,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, pal.accentGold)
            ) {
                Text(
                    text = badgeLabel,
                    color = pal.primaryInk,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }

    Surface(
        color = pal.cardSurface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(
            1.2.dp,
            if (lesson.isDeity || lesson.topic == LessonTopic.PERSIAN_MYTHOLOGY) pal.accentGold else pal.sunkenTint
        ),
        shadowElevation = 3.dp
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            ImprintPlateImage(
                drawableName = lesson.drawableName,
                contentDescription = lesson.title,
                thumbnail = false,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, pal.accentGold.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
            )
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = lesson.title,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            fontSize = 27.sp,
            lineHeight = 33.sp,
            color = pal.primaryInk
        )
        Text(
            text = lesson.subtitle,
            fontFamily = FontFamily.Serif,
            fontStyle = FontStyle.Italic,
            fontSize = 13.5.sp,
            color = pal.mutedInk
        )
        if (lesson.deityDomainFa.isNotBlank() || lesson.deityDomain.isNotBlank()) {
            val domainBg = when (lesson.topic) {
                LessonTopic.PERSIAN_MYTHOLOGY -> pal.accentGoldSoft
                LessonTopic.INDIAN_MYTHOLOGY -> pal.emeraldSoft
                else -> pal.aegeanSoft
            }
            val domainFg = when (lesson.topic) {
                LessonTopic.PERSIAN_MYTHOLOGY -> pal.crimson
                LessonTopic.INDIAN_MYTHOLOGY -> pal.emerald
                else -> pal.aegean
            }
            val prefixFa = if (lesson.isDeity) "قلمرو ایزدی: " else "خاستگاه حماسی: "
            Surface(
                color = domainBg,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)) {
                    if (lesson.deityDomainFa.isNotBlank() && langMode != ImprintLangMode.ENGLISH) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = "$prefixFa${lesson.deityDomainFa}",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = domainFg,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    if (lesson.deityDomain.isNotBlank() && langMode != ImprintLangMode.PERSIAN) {
                        Text(
                            text = lesson.deityDomain,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = pal.mutedInk
                        )
                    }
                }
            }
        }
    }

    if (langMode != ImprintLangMode.ENGLISH) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Surface(
                color = pal.accentGoldSoft,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, pal.accentGold.copy(alpha = 0.55f))
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(15.dp)) {
                    Text(
                        text = lesson.persianTitle,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        lineHeight = 26.sp,
                        color = pal.primaryInk
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = lesson.persianShortMeaning,
                        fontSize = 14.5.sp,
                        lineHeight = 24.sp,
                        color = pal.mutedInk
                    )
                }
            }
        }
    }

    if (langMode != ImprintLangMode.PERSIAN) {
        Surface(
            color = pal.cardSurface,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, pal.sunkenTint)
        ) {
            Text(
                text = lesson.compactHookEn,
                fontFamily = FontFamily.Serif,
                fontSize = 16.5.sp,
                lineHeight = 25.sp,
                color = pal.primaryInk,
                modifier = Modifier.padding(16.dp)
            )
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
    Text(
        text = "CONCEPT ANATOMY & ROOTS",
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.2.sp,
        color = pal.crimson
    )
    Text(
        text = "How ${lesson.title} Travelled Through Time",
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 23.sp,
        lineHeight = 29.sp,
        color = pal.primaryInk
    )

    Surface(
        color = pal.cardSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.2.dp, pal.sunkenTint),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            steps.forEachIndexed { idx, node ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = if (idx == steps.lastIndex) pal.primaryBtnBg else pal.accentGoldSoft,
                        shape = CircleShape,
                        border = BorderStroke(1.2.dp, pal.accentGold),
                        modifier = Modifier.size(30.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "${idx + 1}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = if (idx == steps.lastIndex) pal.primaryBtnFg else pal.primaryInk
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Surface(
                        color = if (idx == steps.lastIndex) pal.accentGoldSoft else pal.paperBg,
                        shape = RoundedCornerShape(11.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = node,
                            fontFamily = FontFamily.Serif,
                            fontWeight = if (idx == steps.lastIndex) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 14.5.sp,
                            color = pal.primaryInk,
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp)
                        )
                    }
                }
                if (idx < steps.lastIndex) {
                    Box(
                        modifier = Modifier
                            .padding(start = 14.dp)
                            .width(2.dp)
                            .height(18.dp)
                            .background(pal.accentGold)
                    )
                }
            }
        }
    }

    if (langMode != ImprintLangMode.PERSIAN) {
        Surface(
            color = pal.aegeanSoft,
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(
                text = lesson.mediumInsightEn,
                fontFamily = FontFamily.Serif,
                fontSize = 16.sp,
                lineHeight = 25.sp,
                color = pal.primaryInk,
                modifier = Modifier.padding(16.dp)
            )
        }
    }

    if (langMode != ImprintLangMode.ENGLISH) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Surface(
                color = pal.cardSurface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, pal.sunkenTint)
            ) {
                Text(
                    text = lesson.mediumInsightFa,
                    fontSize = 15.5.sp,
                    lineHeight = 26.sp,
                    color = pal.primaryInk,
                    modifier = Modifier.fillMaxWidth().padding(16.dp)
                )
            }
        }
    }
}

@Composable
private fun Slide3StoryScene(
    stepTitle: String,
    stepTitleFa: String,
    lesson: ImprintLesson,
    bodyEn: String,
    bodyFa: String,
    calloutEn: String,
    langMode: ImprintLangMode
) {
    val pal = LocalImprintPalette.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ImprintPlateImage(
            drawableName = lesson.drawableName,
            contentDescription = lesson.title,
            thumbnail = true,
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, pal.accentGold, RoundedCornerShape(12.dp))
        )
        Column {
            Text(
                text = if (langMode == ImprintLangMode.PERSIAN) stepTitleFa else stepTitle,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = pal.aegean
            )
            Text(
                text = lesson.title,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = pal.primaryInk
            )
        }
    }

    if (langMode != ImprintLangMode.PERSIAN) {
        Surface(
            color = pal.cardSurface,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.2.dp, pal.sunkenTint),
            shadowElevation = 2.dp
        ) {
            Text(
                text = bodyEn,
                fontFamily = FontFamily.Serif,
                fontSize = 17.sp,
                lineHeight = 28.sp,
                color = pal.primaryInk,
                modifier = Modifier.padding(18.dp)
            )
        }
    }

    if (langMode != ImprintLangMode.ENGLISH) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Surface(
                color = pal.cardSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.2.dp, pal.accentGold.copy(alpha = 0.45f)),
                shadowElevation = 1.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
                    Text(
                        text = stepTitleFa,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = pal.crimson
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = bodyFa,
                        fontSize = 16.sp,
                        lineHeight = 28.sp,
                        color = pal.primaryInk
                    )
                }
            }
        }
    }

    if (langMode == ImprintLangMode.ENGLISH) {
        Surface(
            color = pal.accentGoldSoft,
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(modifier = Modifier.padding(14.dp)) {
                Box(
                    modifier = Modifier
                        .width(3.5.dp)
                        .height(44.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(pal.accentGold)
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = calloutEn,
                    fontFamily = FontFamily.Serif,
                    fontStyle = FontStyle.Italic,
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                    color = pal.primaryInk
                )
            }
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
    Surface(
        color = pal.emeraldSoft,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, pal.emerald.copy(alpha = 0.4f))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
        ) {
            Icon(
                Icons.Default.Check,
                contentDescription = null,
                tint = pal.emerald,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = if (isDone) "VISUAL LESSON MASTERED · NO QUIZ" else "LESSON COMPLETE",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.9.sp,
                color = pal.emerald
            )
        }
    }

    Text(
        text = if (langMode == ImprintLangMode.ENGLISH) "Complete Synthesis & Takeaway" else "جمع‌بندی کامل و چکیدهٔ فارسی",
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 23.sp,
        color = pal.primaryInk
    )

    if (langMode != ImprintLangMode.ENGLISH) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Surface(
                color = pal.cardSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.5.dp, pal.accentGold),
                shadowElevation = 3.dp
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "✦ " + lesson.persianTitle,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.5.sp,
                        lineHeight = 28.sp,
                        color = pal.primaryInk
                    )
                    Surface(
                        color = pal.accentGoldSoft,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "معنی و چکیده: ${lesson.persianShortMeaning}",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            lineHeight = 23.sp,
                            color = pal.primaryInk,
                            modifier = Modifier.fillMaxWidth().padding(11.dp)
                        )
                    }
                    Text(
                        text = lesson.fullStoryFa,
                        fontSize = 16.sp,
                        lineHeight = 28.sp,
                        color = pal.primaryInk,
                        textAlign = TextAlign.Start
                    )
                }
            }
        }
    } else {
        Surface(
            color = pal.cardSurface,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.5.dp, pal.accentGold),
            shadowElevation = 3.dp
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "✦ " + lesson.title,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = pal.primaryInk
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
        color = pal.cardSurface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, pal.sunkenTint)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(15.dp)) {
            Text(
                text = "MEMORY ANCHOR",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = pal.mutedInk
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
