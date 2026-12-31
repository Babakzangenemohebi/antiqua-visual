package com.antiqua.imprint.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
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

