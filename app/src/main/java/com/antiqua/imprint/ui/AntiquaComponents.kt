package com.antiqua.imprint.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antiqua.imprint.data.ImprintLesson

fun toPersianDigits(n: Int): String {
    val fa = "۰۱۲۳۴۵۶۷۸۹"
    return n.toString().map { if (it.isDigit()) fa[it - '0'] else it }.joinToString("")
}

@Composable
fun Rtl(content: @Composable () -> Unit) =
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl, content = content)

@Composable
fun ProgressRing(
    progress: Float,
    color: Color,
    track: Color,
    size: Dp = 64.dp,
    stroke: Dp = 6.dp,
    label: String? = null,
    labelColor: Color = color
) {
    val animated by androidx.compose.animation.core.animateFloatAsState(
        progress.coerceIn(0f, 1f), androidx.compose.animation.core.tween(900), label = "ring"
    )
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(size)) {
        Canvas(Modifier.fillMaxSize()) {
            val sw = stroke.toPx()
            drawArc(track, 0f, 360f, false, style = Stroke(sw), topLeft = Offset(sw / 2, sw / 2),
                size = androidx.compose.ui.geometry.Size(this.size.width - sw, this.size.height - sw))
            drawArc(color, -90f, 360f * animated, false, style = Stroke(sw, cap = StrokeCap.Round),
                topLeft = Offset(sw / 2, sw / 2),
                size = androidx.compose.ui.geometry.Size(this.size.width - sw, this.size.height - sw))
        }
        if (label != null) {
            Text(label, color = labelColor, fontWeight = FontWeight.ExtraBold, fontSize = (size.value * 0.22f).sp)
        }
    }
}

/** Floating pill-shaped navigation bar with a spring-animated active indicator. */
@Composable
fun GlassBottomBar(selectedTab: Int, onSelectTab: (Int) -> Unit) {
    val pal = LocalImprintPalette.current
    val labels = listOf("امروز", "ایران", "یونان", "هند", "واژگان")
    Rtl {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Surface(
                color = pal.cardSurface.copy(alpha = 0.95f),
                shape = RoundedCornerShape(32.dp),
                border = BorderStroke(1.dp, pal.accentGold.copy(alpha = 0.25f)),
                shadowElevation = 16.dp,
                modifier = Modifier.fillMaxWidth().height(66.dp)
            ) {
                BoxWithConstraints(Modifier.fillMaxSize().padding(6.dp)) {
                    val itemW = maxWidth / labels.size
                    val visualIdx = if (selectedTab < 0) 0 else selectedTab
                    val x = animatedOffset(itemW * visualIdx)
                    if (selectedTab >= 0) {
                        Box(
                            Modifier
                                .align(Alignment.CenterStart)
                                .offset(x = x)
                                .width(itemW)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(26.dp))
                                .background(pal.primaryBtnBg.copy(alpha = 0.20f))
                                .border(1.dp, pal.accentGold.copy(alpha = 0.35f), RoundedCornerShape(26.dp))
                        )
                    }
                    Row(Modifier.fillMaxSize()) {
                        labels.forEachIndexed { idx, title ->
                            val active = idx == selectedTab
                            val tint by animateColorAsState(
                                if (active) (if (pal.theme.isDark) pal.primaryBtnBg else pal.primaryInk) else pal.mutedInk,
                                label = "tab"
                            )
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(26.dp))
                                    .clickable { onSelectTab(idx) }
                            ) {
                                when (idx) {
                                    0 -> Icon(Icons.Default.Home, contentDescription = title, tint = tint, modifier = Modifier.size(21.dp))
                                    1 -> ImprintFaravaharIcon(tint = tint, size = 22.dp)
                                    2 -> ImprintTempleIcon(tint = tint, size = 20.dp)
                                    3 -> ImprintLotusIcon(tint = tint, size = 21.dp)
                                    else -> Icon(Icons.Default.AutoStories, contentDescription = title, tint = tint, modifier = Modifier.size(20.dp))
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    title, fontSize = 10.5.sp, color = tint, maxLines = 1,
                                    fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Medium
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
private fun pressedModifier(onClick: () -> Unit): Pair<Modifier, Float> {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val s = pressScale(pressed)
    return Modifier.clickable(interactionSource = src, indication = null, onClick = onClick) to s
}

/** Tall museum poster card: full-bleed plate, soft gradient veil, bilingual titles. */
@Composable
fun PosterLessonCard(
    lesson: ImprintLesson,
    isCompleted: Boolean,
    isSaved: Boolean,
    onToggleBookmark: (() -> Unit)?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    aspect: Float = 0.72f,
    compact: Boolean = false
) {
    val pal = LocalImprintPalette.current
    val (click, scale) = pressedModifier(onClick)
    val shape = RoundedCornerShape(if (compact) 18.dp else 24.dp)
    Box(
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .aspectRatio(aspect)
            .shadow(if (compact) 4.dp else 8.dp, shape, ambientColor = Color.Black, spotColor = Color.Black)
            .clip(shape)
            .background(pal.sunkenTint)
            .border(1.dp, pal.accentGold.copy(alpha = 0.30f), shape)
            .then(click)
    ) {
        ImprintPlateImage(lesson.drawableName, lesson.title, thumbnail = true, modifier = Modifier.fillMaxSize())
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    0f to Color.Transparent,
                    0.45f to Color.Transparent,
                    1f to Color.Black.copy(alpha = 0.88f)
                )
            )
        )
        if (isCompleted) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.align(Alignment.TopStart).padding(8.dp).size(24.dp)
                    .clip(CircleShape).background(pal.emerald)
            ) {
                Icon(Icons.Default.Check, contentDescription = "Completed", tint = Color.White, modifier = Modifier.size(15.dp))
            }
        }
        if (onToggleBookmark != null) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.align(Alignment.TopEnd).padding(8.dp).size(32.dp)
                    .clip(CircleShape).background(Color.Black.copy(alpha = 0.35f))
                    .clickable(onClick = onToggleBookmark)
            ) {
                ImprintRibbonIcon(tint = if (isSaved) pal.accentGold else Color.White, filled = isSaved, size = 16.dp)
            }
        }
        val mainFa = remember(lesson.id) { lesson.persianTitle.substringBefore("—").trim() }
        val mainEn = remember(lesson.id) { lesson.title.substringBefore("—").trim() }
        val subFa = remember(lesson.id) {
            lesson.deityDomainFa.ifBlank {
                lesson.persianTitle.substringAfter("—", "").trim().ifBlank { lesson.persianShortMeaning }
            }
        }
        Rtl {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = if (compact) 9.dp else 13.dp)
            ) {
                Text(
                    mainFa, color = Color.White, fontWeight = FontWeight.ExtraBold,
                    fontSize = if (compact) 13.sp else 15.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Text(
                    mainEn, color = Color(0xFFF3CF7A), fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.SemiBold, fontSize = if (compact) 10.5.sp else 12.sp,
                    maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center
                )
                if (!compact && subFa.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        subFa, color = Color.White.copy(alpha = 0.76f), fontSize = 10.5.sp,
                        maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

/** Large "continue learning" hero with progress ring. */
@Composable
fun ContinueHeroCard(
    lesson: ImprintLesson,
    progress: Float,
    progressLabel: String,
    caption: String,
    onClick: () -> Unit
) {
    val pal = LocalImprintPalette.current
    val (click, scale) = pressedModifier(onClick)
    val shape = RoundedCornerShape(28.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(196.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .shadow(12.dp, shape)
            .clip(shape)
            .background(pal.cardSurface)
            .border(1.2.dp, pal.accentGold.copy(alpha = 0.55f), shape)
            .then(click)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1.15f).fillMaxHeight()) {
                ImprintPlateImage(lesson.drawableName, lesson.title, thumbnail = false, modifier = Modifier.fillMaxSize())
                Box(
                    Modifier.fillMaxSize().background(
                        Brush.horizontalGradient(0.55f to Color.Transparent, 1f to pal.cardSurface)
                    )
                )
            }
            Rtl {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.weight(1f).fillMaxHeight().padding(horizontal = 12.dp, vertical = 12.dp)
                ) {
                    ProgressRing(progress, pal.accentGold, pal.sunkenTint, size = 56.dp, stroke = 5.dp, label = progressLabel)
                    Spacer(Modifier.height(8.dp))
                    Text(caption, color = pal.mutedInk, fontSize = 11.sp)
                    Text(
                        lesson.persianTitle, color = pal.primaryInk, fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(8.dp))
                    Surface(color = pal.primaryBtnBg, shape = RoundedCornerShape(50)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            Text("ادامهٔ یادگیری", color = pal.primaryBtnFg, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = pal.primaryBtnFg, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }
        }
        }
    }
}

/** Centered section title block (Persian display title + English subtitle). */
@Composable
fun SectionHeroHeader(titleFa: String, titleEn: String, subtitleFa: String, icon: @Composable (Color) -> Unit) {
    val pal = LocalImprintPalette.current
    Rtl {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 6.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(52.dp).clip(CircleShape)
                    .background(pal.accentGold.copy(alpha = 0.14f))
                    .border(1.dp, pal.accentGold.copy(alpha = 0.55f), CircleShape)
            ) { icon(pal.accentGold) }
            Spacer(Modifier.height(10.dp))
            Text(titleFa, color = pal.accentGold, fontWeight = FontWeight.ExtraBold, fontSize = 27.sp, textAlign = TextAlign.Center)
            Text(titleEn, color = pal.primaryInk.copy(alpha = 0.75f), fontFamily = FontFamily.Serif, fontSize = 14.sp, letterSpacing = 1.sp)
            Spacer(Modifier.height(6.dp))
            Text(
                subtitleFa, color = pal.mutedInk, fontSize = 12.5.sp, lineHeight = 21.sp,
                textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 12.dp)
            )
        }
    }
}

/** Segmented pill selector with animated selection. */
@Composable
fun SegmentedPills(options: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    val pal = LocalImprintPalette.current
    Rtl {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(50))
                .background(pal.primaryInk.copy(alpha = 0.07f))
                .border(1.dp, pal.primaryInk.copy(alpha = 0.08f), RoundedCornerShape(50))
                .horizontalScroll(rememberScrollState())
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            options.forEachIndexed { i, label ->
                val active = i == selected
                val bg by animateColorAsState(if (active) pal.primaryBtnBg else Color.Transparent, label = "seg")
                val fg by animateColorAsState(if (active) pal.primaryBtnFg else pal.mutedInk, label = "segfg")
                Text(
                    label, color = fg, fontSize = 12.5.sp, maxLines = 1,
                    fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Medium,
                    modifier = Modifier.clip(RoundedCornerShape(50)).background(bg)
                        .clickable { onSelect(i) }.padding(horizontal = 16.dp, vertical = 9.dp)
                )
            }
        }
    }
}

@Composable
fun GlassSearchField(query: String, onQuery: (String) -> Unit, hint: String) {
    val pal = LocalImprintPalette.current
    Rtl {
        TextField(
            value = query,
            onValueChange = onQuery,
            placeholder = { Text(hint, fontSize = 12.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            leadingIcon = { Icon(Icons.Default.Search, null, tint = pal.mutedInk) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    Icon(Icons.Default.Clear, "Clear", tint = pal.mutedInk, modifier = Modifier.clickable { onQuery("") })
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(50),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = pal.primaryInk.copy(alpha = 0.08f),
                unfocusedContainerColor = pal.primaryInk.copy(alpha = 0.06f),
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                focusedTextColor = pal.primaryInk,
                unfocusedTextColor = pal.primaryInk,
                cursorColor = pal.accentGold,
                focusedPlaceholderColor = pal.mutedInk,
                unfocusedPlaceholderColor = pal.mutedInk
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun SectionLabel(title: String, action: String? = null, onAction: (() -> Unit)? = null) {
    val pal = LocalImprintPalette.current
    Rtl {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, color = pal.primaryInk, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
            if (action != null) {
                Text(
                    action, color = pal.accentGold, fontWeight = FontWeight.Bold, fontSize = 12.5.sp,
                    modifier = Modifier.clip(RoundedCornerShape(50)).clickable { onAction?.invoke() }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
fun EmptyResultsCard(query: String, onClear: () -> Unit) {
    val pal = LocalImprintPalette.current
    Rtl {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                .background(pal.cardSurface.copy(alpha = 0.7f)).padding(24.dp)
        ) {
            Icon(Icons.Default.Search, null, tint = pal.accentGold, modifier = Modifier.size(34.dp))
            Spacer(Modifier.height(8.dp))
            Text("نتیجه‌ای برای «$query» پیدا نشد", color = pal.primaryInk, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text("واژهٔ دیگری به فارسی یا انگلیسی امتحان کنید", color = pal.mutedInk, fontSize = 12.sp)
            Spacer(Modifier.height(12.dp))
            Surface(color = pal.primaryBtnBg, shape = RoundedCornerShape(50), modifier = Modifier.clickable(onClick = onClear)) {
                Text("پاک کردن جستجو", color = pal.primaryBtnFg, fontWeight = FontWeight.Bold, fontSize = 12.5.sp,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp))
            }
        }
    }
}

/** Top quick-jump pill chips (ایران، یونان، هند، واژه‌ها) matching Screen 1 of the v5 mockup. */
@Composable
fun TopSectionPillsRow(selectedTab: Int, onSelectTab: (Int) -> Unit) {
    val pal = LocalImprintPalette.current
    val items = listOf(1 to "ایران", 2 to "یونان", 3 to "هند", 4 to "واژه‌ها")
    Rtl {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items.forEach { (tabIdx, label) ->
                val active = selectedTab == tabIdx
                val bg by animateColorAsState(
                    if (active) pal.accentGold.copy(alpha = 0.18f) else pal.primaryInk.copy(alpha = 0.06f),
                    label = "topchip_bg"
                )
                val borderCol by animateColorAsState(
                    if (active) pal.accentGold else pal.primaryInk.copy(alpha = 0.14f),
                    label = "topchip_border"
                )
                val fg by animateColorAsState(
                    if (active) pal.accentGold else pal.mutedInk,
                    label = "topchip_fg"
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(50))
                        .background(bg)
                        .border(if (active) 1.4.dp else 1.dp, borderCol, RoundedCornerShape(50))
                        .clickable { onSelectTab(tabIdx) }
                        .padding(vertical = 7.dp)
                ) {
                    Text(
                        label,
                        color = fg,
                        fontSize = 12.sp,
                        fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

