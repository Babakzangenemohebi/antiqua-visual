package com.antiqua.imprint.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.antiqua.imprint.R
import com.antiqua.imprint.data.ImprintAppTheme
import com.antiqua.imprint.data.LessonTopic

/** Vazirmatn — elegant, highly legible Persian typeface (SIL OFL 1.1). */
val Vazirmatn = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_medium, FontWeight.Medium),
    Font(R.font.vazirmatn_semibold, FontWeight.SemiBold),
    Font(R.font.vazirmatn_bold, FontWeight.Bold),
    Font(R.font.vazirmatn_extrabold, FontWeight.ExtraBold),
    Font(R.font.vazirmatn_extrabold, FontWeight.Black)
)

fun antiquaTypography(): Typography {
    val b = Typography()
    return Typography(
        displayLarge = b.displayLarge.copy(fontFamily = Vazirmatn),
        displayMedium = b.displayMedium.copy(fontFamily = Vazirmatn),
        displaySmall = b.displaySmall.copy(fontFamily = Vazirmatn),
        headlineLarge = b.headlineLarge.copy(fontFamily = Vazirmatn),
        headlineMedium = b.headlineMedium.copy(fontFamily = Vazirmatn),
        headlineSmall = b.headlineSmall.copy(fontFamily = Vazirmatn),
        titleLarge = b.titleLarge.copy(fontFamily = Vazirmatn),
        titleMedium = b.titleMedium.copy(fontFamily = Vazirmatn),
        titleSmall = b.titleSmall.copy(fontFamily = Vazirmatn),
        bodyLarge = b.bodyLarge.copy(fontFamily = Vazirmatn),
        bodyMedium = b.bodyMedium.copy(fontFamily = Vazirmatn),
        bodySmall = b.bodySmall.copy(fontFamily = Vazirmatn),
        labelLarge = b.labelLarge.copy(fontFamily = Vazirmatn),
        labelMedium = b.labelMedium.copy(fontFamily = Vazirmatn),
        labelSmall = b.labelSmall.copy(fontFamily = Vazirmatn)
    )
}

/**
 * Each mythology section owns a distinct visual identity:
 * Iran = deep turquoise + gold tilework, Greece = Aegean navy + meander, India = saffron + maroon mandala.
 */
enum class SectionIdentity(
    val gradTop: Color,
    val gradBottom: Color,
    val accent: Color,
    val gold: Color,
    val ink: Color,
    val muted: Color,
    val card: Color,
    val sunken: Color
) {
    IRAN(
        gradTop = Color(0xFF0F4644), gradBottom = Color(0xFF061F1E),
        accent = Color(0xFFE6BD5C), gold = Color(0xFFE6BD5C),
        ink = Color(0xFFF7EFDC), muted = Color(0xFFB4CBC3),
        card = Color(0xFF123F3D), sunken = Color(0xFF1C5450)
    ),
    GREECE(
        gradTop = Color(0xFF173A6B), gradBottom = Color(0xFF07132A),
        accent = Color(0xFF94C6FA), gold = Color(0xFFE9CB7F),
        ink = Color(0xFFF1F5FB), muted = Color(0xFFA9BAD3),
        card = Color(0xFF142A4D), sunken = Color(0xFF213E68)
    ),
    INDIA(
        gradTop = Color(0xFF6B1F22), gradBottom = Color(0xFF2A090D),
        accent = Color(0xFFFFAE45), gold = Color(0xFFF6C35A),
        ink = Color(0xFFFFF3E3), muted = Color(0xFFE5C0A6),
        card = Color(0xFF55191E), sunken = Color(0xFF6E2629)
    ),
    WORDS(
        gradTop = Color(0xFF3A2416), gradBottom = Color(0xFF170E08),
        accent = Color(0xFFF0C36A), gold = Color(0xFFF0C36A),
        ink = Color(0xFFFBF2E4), muted = Color(0xFFCBB69B),
        card = Color(0xFF2B1B11), sunken = Color(0xFF422A1B)
    );

    fun palette(base: ImprintPalette): ImprintPalette {
        val soft = lerp(card, accent, 0.20f)
        return base.copy(
            theme = ImprintAppTheme.MIDNIGHT_OBSIDIAN,
            paperBg = gradBottom,
            cardSurface = card,
            sunkenTint = sunken,
            primaryInk = ink,
            mutedInk = muted,
            accentGold = gold,
            accentGoldSoft = lerp(card, gold, 0.20f),
            crimson = if (this == IRAN || this == WORDS) gold else Color(0xFFFF9184),
            aegean = if (this == GREECE) accent else Color(0xFF8FD3CC),
            aegeanSoft = if (this == GREECE) soft else lerp(card, Color(0xFF8FD3CC), 0.18f),
            emerald = if (this == INDIA) accent else Color(0xFF74D6A4),
            emeraldSoft = if (this == INDIA) soft else lerp(card, Color(0xFF74D6A4), 0.18f),
            primaryBtnBg = accent,
            primaryBtnFg = gradBottom
        )
    }

    companion object {
        fun forTab(tab: Int): SectionIdentity? = when (tab) {
            1 -> IRAN
            2 -> GREECE
            3 -> INDIA
            4 -> WORDS
            else -> null
        }

        fun forTopic(topic: LessonTopic): SectionIdentity = when (topic) {
            LessonTopic.PERSIAN_MYTHOLOGY -> IRAN
            LessonTopic.GREEK_MYTHOLOGY -> GREECE
            LessonTopic.INDIAN_MYTHOLOGY -> INDIA
            LessonTopic.ENGLISH_WORDS -> WORDS
        }
    }
}

@Composable
private fun ac(c: Color): Color = animateColorAsState(c, tween(480), label = "pal").value

/** Smoothly cross-fades every palette color when switching sections. */
@Composable
fun animatePalette(t: ImprintPalette): ImprintPalette = t.copy(
    paperBg = ac(t.paperBg),
    cardSurface = ac(t.cardSurface),
    sunkenTint = ac(t.sunkenTint),
    primaryInk = ac(t.primaryInk),
    mutedInk = ac(t.mutedInk),
    accentGold = ac(t.accentGold),
    accentGoldSoft = ac(t.accentGoldSoft),
    crimson = ac(t.crimson),
    aegean = ac(t.aegean),
    aegeanSoft = ac(t.aegeanSoft),
    emerald = ac(t.emerald),
    emeraldSoft = ac(t.emeraldSoft),
    primaryBtnBg = ac(t.primaryBtnBg),
    primaryBtnFg = ac(t.primaryBtnFg)
)

@Composable
fun animatedColor(c: Color): Color = ac(c)

@Composable
fun pressScale(pressed: Boolean): Float =
    animateFloatAsState(if (pressed) 0.96f else 1f, spring(dampingRatio = 0.6f, stiffness = 500f), label = "press").value

@Composable
fun animatedOffset(target: androidx.compose.ui.unit.Dp) =
    animateDpAsState(target, spring(dampingRatio = 0.72f, stiffness = 380f), label = "indicator").value

/** Backdrop gradient brush for a section (or a soft paper gradient for neutral tabs). */
fun sectionBrush(id: SectionIdentity?, pal: ImprintPalette): Brush =
    if (id != null) Brush.verticalGradient(listOf(id.gradTop, id.gradBottom))
    else Brush.verticalGradient(listOf(lerp(pal.paperBg, pal.accentGold, 0.06f), pal.paperBg))

/** Draws the section's signature ornament very faintly behind content. */
fun Modifier.sectionOrnament(id: SectionIdentity?, color: Color): Modifier = drawBehind {
    when (id) {
        SectionIdentity.IRAN -> drawGirihTiles(color.copy(alpha = 0.07f))
        SectionIdentity.GREECE -> {
            drawMeanderBand(color.copy(alpha = 0.16f), y = 10f * density)
            drawMeanderBand(color.copy(alpha = 0.05f), y = size.height * 0.55f)
        }
        SectionIdentity.INDIA -> drawMandala(color.copy(alpha = 0.09f))
        SectionIdentity.WORDS -> drawAstrolabeFolio(color.copy(alpha = 0.08f))
        null -> Unit
    }
}

private fun DrawScope.drawGirihTiles(c: Color) {
    val step = 64f * density
    val r = step * 0.32f
    val sw = 1.1f * density
    var y = step / 2
    var row = 0
    while (y < size.height + step) {
        var x = if (row % 2 == 0) step / 2 else step
        while (x < size.width + step) {
            translate(x, y) {
                // 8-point star: two overlapping squares
                for (angle in listOf(0f, 45f)) {
                    rotate(angle, pivot = Offset.Zero) {
                        drawRect(
                            color = c,
                            topLeft = Offset(-r, -r),
                            size = androidx.compose.ui.geometry.Size(r * 2, r * 2),
                            style = Stroke(width = sw)
                        )
                    }
                }
                drawCircle(c, radius = r * 0.28f, center = Offset.Zero, style = Stroke(width = sw))
            }
            x += step
        }
        y += step * 0.9f
        row++
    }
}

private fun DrawScope.drawMeanderBand(c: Color, y: Float) {
    val u = 7f * density
    val sw = 1.6f * density
    val p = Path()
    var x = -u
    p.moveTo(x, y + 3 * u)
    while (x < size.width + 4 * u) {
        p.lineTo(x, y)
        p.lineTo(x + 3 * u, y)
        p.lineTo(x + 3 * u, y + 2 * u)
        p.lineTo(x + u, y + 2 * u)
        p.lineTo(x + u, y + u)
        p.lineTo(x + 2 * u, y + u)
        p.moveTo(x + 3 * u, y + 3 * u)
        p.lineTo(x + 4 * u, y + 3 * u)
        x += 4 * u
        p.moveTo(x, y + 3 * u)
    }
    drawPath(p, c, style = Stroke(width = sw, cap = StrokeCap.Square))
    drawLine(c, Offset(0f, y + 4 * u), Offset(size.width, y + 4 * u), strokeWidth = sw * 0.7f)
}

private fun DrawScope.drawMandala(c: Color) {
    val center = Offset(size.width * 0.92f, 90f * density)
    val sw = 1.2f * density
    for (i in 1..6) drawCircle(c, radius = 26f * density * i, center = center, style = Stroke(width = sw))
    val petals = 16
    val rr = 110f * density
    for (k in 0 until petals) {
        rotate(360f / petals * k, pivot = center) {
            val p = Path().apply {
                moveTo(center.x, center.y - rr * 0.35f)
                quadraticTo(center.x + rr * 0.16f, center.y - rr * 0.7f, center.x, center.y - rr)
                quadraticTo(center.x - rr * 0.16f, center.y - rr * 0.7f, center.x, center.y - rr * 0.35f)
            }
            drawPath(p, c, style = Stroke(width = sw))
        }
    }
    val c2 = Offset(size.width * 0.04f, size.height * 0.62f)
    for (i in 1..4) drawCircle(c.copy(alpha = c.alpha * 0.7f), radius = 30f * density * i, center = c2, style = Stroke(width = sw))
}

private fun DrawScope.drawAstrolabeFolio(c: Color) {
    val sw = 1.1f * density
    val center = Offset(size.width * 0.88f, 108f * density)
    for (r in listOf(38f, 72f, 106f, 140f)) {
        drawCircle(c, radius = r * density, center = center, style = Stroke(width = sw))
    }
    for (k in 0 until 12) {
        rotate(30f * k, pivot = center) {
            drawLine(c, Offset(center.x, center.y - 38f * density), Offset(center.x, center.y - 140f * density), strokeWidth = sw)
        }
    }
    // Subtle manuscript margin ruling
    val margin = 14f * density
    drawLine(c.copy(alpha = c.alpha * 0.6f), Offset(margin, 0f), Offset(margin, size.height), strokeWidth = sw)
    drawLine(c.copy(alpha = c.alpha * 0.6f), Offset(size.width - margin, 0f), Offset(size.width - margin, size.height), strokeWidth = sw)
}
