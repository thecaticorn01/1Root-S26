package com.oneroot.s26u99491.ui

import androidx.compose.foundation.Canvas
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Theme engine ported/adapted from Boot-image-ExtractorAPK (DFRoot/OneUI theme set).
 * Supports live switching: style + dark/light + AMOLED + monochrome.
 */
enum class AppThemeStyle(val id: String, val label: String) {
    ONEUI("oneui", "OneUI"),
    DFROOT("dfroot", "DFRoot"),
    OCEAN("ocean", "Ocean"),
    SUNSET("sunset", "Sunset"),
    FOREST("forest", "Forest"),
    VIOLET("violet", "Violet"),
    ROSE("rose", "Rose"),
    MIDNIGHT("midnight", "Midnight"),
    GOLD("gold", "Gold"),
    CRIMSON("crimson", "Crimson");

    companion object {
        fun fromId(id: String?): AppThemeStyle = entries.find { it.id == id } ?: ONEUI
    }
}

data class ThemeConfig(
    val style: AppThemeStyle = AppThemeStyle.ONEUI,
    val dark: Boolean = true,
    val amoled: Boolean = false,
    val monochrome: Boolean = false
)

private data class ThemeSpec(
    val accent: Color,
    val bgDark: Color,
    val surfaceDark: Color,
    val surfaceHighDark: Color,
    val bgLight: Color,
    val surfaceLight: Color,
    val surfaceHighLight: Color
)

private fun spec(style: AppThemeStyle): ThemeSpec = when (style) {
    AppThemeStyle.ONEUI -> ThemeSpec(Color(0xFF387AFF), Color(0xFF1A1A1C), Color(0xFF141416), Color(0xFF2A2A2D), Color(0xFFF3F3F5), Color(0xFFFCFCFF), Color(0xFFE9E9EC))
    AppThemeStyle.DFROOT -> ThemeSpec(Color(0xFF4EA6FF), Color(0xFF10141A), Color(0xFF171D26), Color(0xFF232C38), Color(0xFFF8FAFC), Color(0xFFFFFFFF), Color(0xFFE8EEF6))
    AppThemeStyle.OCEAN -> ThemeSpec(Color(0xFF00A9C7), Color(0xFF09161C), Color(0xFF0F2028), Color(0xFF18313B), Color(0xFFF1FAFC), Color(0xFFFFFFFF), Color(0xFFDDF1F6))
    AppThemeStyle.SUNSET -> ThemeSpec(Color(0xFFFF7A45), Color(0xFF1A1210), Color(0xFF241816), Color(0xFF33211D), Color(0xFFFFF7F4), Color(0xFFFFFFFF), Color(0xFFFBE7DF))
    AppThemeStyle.FOREST -> ThemeSpec(Color(0xFF34B26B), Color(0xFF0E1712), Color(0xFF15211A), Color(0xFF1E3026), Color(0xFFF3FAF6), Color(0xFFFFFFFF), Color(0xFFE2F1E8))
    AppThemeStyle.VIOLET -> ThemeSpec(Color(0xFF9A7BFF), Color(0xFF14121B), Color(0xFF1C1927), Color(0xFF282337), Color(0xFFF8F6FF), Color(0xFFFFFFFF), Color(0xFFEAE6F8))
    AppThemeStyle.ROSE -> ThemeSpec(Color(0xFFFF5D8A), Color(0xFF1A1216), Color(0xFF24181E), Color(0xFF34222B), Color(0xFFFFF6F8), Color(0xFFFFFFFF), Color(0xFFF8E5EB))
    AppThemeStyle.MIDNIGHT -> ThemeSpec(Color(0xFF7AA2FF), Color(0xFF0B1020), Color(0xFF121A2E), Color(0xFF1B2742), Color(0xFFF5F7FF), Color(0xFFFFFFFF), Color(0xFFE4E9F8))
    AppThemeStyle.GOLD -> ThemeSpec(Color(0xFFE0B04A), Color(0xFF18140D), Color(0xFF221D13), Color(0xFF312A1A), Color(0xFFFFFBF0), Color(0xFFFFFFFF), Color(0xFFF5ECD2))
    AppThemeStyle.CRIMSON -> ThemeSpec(Color(0xFFD1001F), Color(0xFF1A1012), Color(0xFF241416), Color(0xFF341C20), Color(0xFFFFF6F7), Color(0xFFFFFFFF), Color(0xFFF8E6E9))
}

/** Material 3 dark scheme (lavender primary, near-black surfaces). */
fun m3DarkScheme(): ColorScheme = darkColorScheme(
    primary = Color(0xFFD0BCFF),
    onPrimary = Color(0xFF381E72),
    primaryContainer = Color(0xFF4F378B),
    onPrimaryContainer = Color(0xFFEADDFF),
    secondary = Color(0xFFCCC2DC),
    background = Color(0xFF131218),
    onBackground = Color(0xFFE6E0E9),
    surface = Color(0xFF1E1D26),
    onSurface = Color(0xFFE6E0E9),
    surfaceVariant = Color(0xFF2A2933),
    onSurfaceVariant = Color(0xFFCFC8D4),
    outline = Color(0xFF938F99),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410)
)

/** Material 3 light scheme. */
fun m3LightScheme(): ColorScheme = lightColorScheme(
    primary = Color(0xFF6750A4),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFEADDFF),
    onPrimaryContainer = Color(0xFF21005D),
    secondary = Color(0xFF625B71),
    background = Color(0xFFFBF8FF),
    onBackground = Color(0xFF1D1B20),
    surface = Color(0xFFF4EFFA),
    onSurface = Color(0xFF1D1B20),
    surfaceVariant = Color(0xFFE7E0EC),
    onSurfaceVariant = Color(0xFF49454F),
    outline = Color(0xFF79747E),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF)
)

object Palette {
    var Bg by mutableStateOf(Color(0xFF1A1A1C))
        private set
    var Surface by mutableStateOf(Color(0xFF141416))
        private set
    var SurfaceHigh by mutableStateOf(Color(0xFF2A2A2D))
        private set
    var Line by mutableStateOf(Color(0x8D3A3A3D))
        private set
    var Text by mutableStateOf(Color(0xFFF3F3F5))
        private set
    var TextDim by mutableStateOf(Color(0xFFD7D7DB))
        private set
    var Muted by mutableStateOf(Color(0xFFA3A3A7))
        private set
    var Muted2 by mutableStateOf(Color(0xFF7A7A7E))
        private set
    var Accent by mutableStateOf(Color(0xFF387AFF))
        private set
    var Success by mutableStateOf(Color(0xFF11A85F))
        private set
    var Warn by mutableStateOf(Color(0xFFFFB35C))
        private set
    var Danger by mutableStateOf(Color(0xFFD93E36))
        private set
    var Log by mutableStateOf(Color(0xFFD0D0D4))
        private set
    var Config by mutableStateOf(ThemeConfig())
        private set

    /** When true, apply() remaps the palette onto the Material 3 schemes. */
    var useMaterial3 by mutableStateOf(true)
        private set

    fun setMaterial3(enabled: Boolean) {
        useMaterial3 = enabled
        apply(Config)
    }

    fun applyTheme(dark: Boolean) {
        apply(ThemeConfig(style = AppThemeStyle.ONEUI, dark = dark))
    }

    fun apply(config: ThemeConfig) {
        Config = config
        val s = spec(config.style)
        val dark = config.dark
        val accent = if (config.monochrome) (if (dark) Color(0xFFDADADA) else Color(0xFF444444)) else s.accent
        Bg = when {
            config.amoled && dark -> Color(0xFF000000)
            dark -> s.bgDark
            else -> s.bgLight
        }
        Surface = when {
            config.amoled && dark -> Color(0xFF0A0A0A)
            dark -> s.surfaceDark
            else -> s.surfaceLight
        }
        SurfaceHigh = when {
            config.amoled && dark -> Color(0xFF161616)
            dark -> s.surfaceHighDark
            else -> s.surfaceHighLight
        }
        Line = if (dark) Color(0x8D3A3A3D) else Color(0x8DB7B7BB)
        Text = if (dark) Color(0xFFF3F3F5) else Color(0xFF010102)
        TextDim = if (dark) Color(0xFFD7D7DB) else Color(0xFF2A2A2E)
        Muted = if (dark) Color(0xFFA3A3A7) else Color(0xFF636368)
        Muted2 = if (dark) Color(0xFF7A7A7E) else Color(0xFF8A8A8F)
        Accent = accent
        Success = if (config.monochrome) accent else if (dark) Color(0xFF11A85F) else Color(0xFF0E8C4E)
        Warn = if (config.monochrome) accent else if (dark) Color(0xFFFFB35C) else Color(0xFFB26A00)
        Danger = if (config.monochrome) accent else if (dark) Color(0xFFD93E36) else Color(0xFFC8312A)
        Log = if (dark) Color(0xFFD0D0D4) else Color(0xFF2A2A2E)
        if (useMaterial3) {
            val scheme = if (dark) m3DarkScheme() else m3LightScheme()
            Bg = if (config.amoled && dark) Color(0xFF000000) else scheme.background
            Surface = if (config.amoled && dark) Color(0xFF0A0A0A) else scheme.surface
            SurfaceHigh = if (config.amoled && dark) Color(0xFF161616) else scheme.surfaceVariant
            Line = scheme.outline.copy(alpha = 0.55f)
            Text = scheme.onSurface
            TextDim = scheme.onSurfaceVariant
            Muted = scheme.onSurfaceVariant
            Muted2 = scheme.outline
            Accent = scheme.primary
            Log = scheme.onSurfaceVariant
        }
    }
}

val SansFamily = FontFamily.SansSerif
val MonoFamily = FontFamily.Monospace

fun textStyle(
    size: Float,
    color: Color,
    weight: FontWeight = FontWeight.Normal,
    family: FontFamily = SansFamily,
    lineHeight: Float? = null,
    letterSpacing: Float = 0f
): TextStyle = TextStyle(
    color = color,
    fontSize = size.sp,
    fontWeight = weight,
    fontFamily = family,
    lineHeight = (lineHeight ?: size * 1.3f).sp,
    letterSpacing = letterSpacing.sp
)

@Composable
fun Text(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    textAlign: TextAlign? = null
) {
    BasicText(
        text = text,
        modifier = modifier,
        style = style.copy(textAlign = textAlign ?: style.textAlign),
        overflow = TextOverflow.Clip,
        softWrap = true
    )
}

@Composable
fun PageTitle(title: String, subtitle: String) {
    Column(Modifier.fillMaxWidth()) {
        Text(
            title,
            textStyle(32f, Palette.Text, FontWeight.Bold, letterSpacing = -0.4f)
        )
        Spacer(Modifier.height(4.dp))
        Text(subtitle, textStyle(14f, Palette.Muted))
    }
}

@Composable
fun GroupHeader(title: String) {
    Text(
        title,
        textStyle(15f, Palette.Muted, FontWeight.SemiBold, letterSpacing = 0.1f),
        Modifier.padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 8.dp)
    )
}

@Composable
fun Group(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(Palette.Surface),
        content = content
    )
}

@Composable
fun GroupDivider(startPadding: Dp = 20.dp) {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(start = startPadding)
            .height(0.5.dp)
            .background(Palette.Line)
    )
}

@Composable
fun StatusDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(7.dp))
        Text(label, textStyle(13f, color, FontWeight.Medium))
    }
}

@Composable
fun ActionRow(
    glyph: Glyph,
    title: String,
    subtitle: String? = null,
    trailing: String? = null,
    trailingColor: Color = Palette.Accent,
    iconTint: Color = Palette.Accent,
    enabled: Boolean = true,
    divider: Boolean = true,
    onClick: (() -> Unit)? = null
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer { alpha = if (enabled) 1f else 0.45f }
                .then(
                    if (onClick != null) {
                        Modifier.clickable(enabled = enabled, role = Role.Button, onClick = onClick)
                    } else {
                        Modifier
                    }
                )
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(iconTint.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                GlyphIcon(glyph, iconTint, Modifier.size(21.dp))
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(title, textStyle(16f, Palette.Text, FontWeight.Medium))
                if (subtitle != null) {
                    Spacer(Modifier.height(2.dp))
                    Text(subtitle, textStyle(13f, Palette.Muted))
                }
            }
            if (trailing != null) {
                Spacer(Modifier.width(10.dp))
                Text(
                    trailing,
                    textStyle(15f, if (enabled) trailingColor else Palette.Muted2, FontWeight.Medium)
                )
            } else if (onClick != null) {
                Spacer(Modifier.width(8.dp))
                GlyphIcon(Glyph.Chevron, Palette.Muted2, Modifier.size(18.dp))
            }
        }
        if (divider) GroupDivider()
    }
}

@Composable
fun InfoRow(label: String, value: String, divider: Boolean = true) {
    Column {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                label,
                textStyle(15f, Palette.Muted),
                Modifier.weight(1f)
            )
            Spacer(Modifier.width(12.dp))
            Text(
                value,
                textStyle(15f, Palette.Text, FontWeight.Medium, lineHeight = 20f),
                Modifier.weight(1.3f),
                textAlign = TextAlign.End
            )
        }
        if (divider) GroupDivider(startPadding = 20.dp)
    }
}

@Composable
fun PrimaryButton(
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    if (Palette.useMaterial3) {
        androidx.compose.material3.Button(
            onClick = onClick,
            enabled = enabled,
            modifier = modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(26.dp)
        ) {
            Text(label, textStyle(16f, Color.White, FontWeight.SemiBold))
        }
        return
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(if (enabled) Palette.Accent else Palette.SurfaceHigh)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            textStyle(16f, if (enabled) Color.White else Palette.Muted2, FontWeight.SemiBold)
        )
    }
}

@Composable
fun SecondaryButton(
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    if (Palette.useMaterial3) {
        androidx.compose.material3.OutlinedButton(
            onClick = onClick,
            enabled = enabled,
            modifier = modifier.height(52.dp),
            shape = RoundedCornerShape(26.dp)
        ) {
            Text(
                label,
                textStyle(15f, if (enabled) Palette.Accent else Palette.Muted2, FontWeight.SemiBold),
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
        return
    }
    Box(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(Palette.SurfaceHigh)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            textStyle(15f, if (enabled) Palette.Accent else Palette.Muted2, FontWeight.SemiBold),
            modifier = Modifier.padding(horizontal = 16.dp)
        )
    }
}

@Composable
fun NoticeCard(
    title: String,
    body: String,
    glyph: Glyph = Glyph.Warning,
    accent: Color = Palette.Warn,
    modifier: Modifier = Modifier
) {
    Column(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(Palette.Surface)
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                GlyphIcon(glyph, accent, Modifier.size(21.dp))
            }
            Spacer(Modifier.width(16.dp))
            Text(title, textStyle(16f, Palette.Text, FontWeight.SemiBold), Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        Text(body, textStyle(13.5f, Palette.TextDim, lineHeight = 20f))
    }
}

enum class Glyph {
    Shield, Terminal, Info, Bolt, Power, Box, Trash, Copy, Export, Download, Warning, Check, Chevron
}

@Composable
fun GlyphIcon(
    glyph: Glyph,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier) {
        val factor = size.minDimension / 24f
        val dx = (size.width - 24f * factor) / 2f
        val dy = (size.height - 24f * factor) / 2f
        withTransform({
            translate(dx, dy)
            scale(factor, factor, pivot = Offset.Zero)
        }) {
            val stroke = Stroke(width = 1.75f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            fun p(x: Float, y: Float) = Offset(x, y)
            val path = Path()
            when (glyph) {
                Glyph.Shield -> {
                    path.moveTo(12f, 2.6f)
                    path.lineTo(20f, 5.7f)
                    path.lineTo(20f, 11f)
                    path.cubicTo(20f, 16.2f, 16.8f, 20.3f, 12f, 21.7f)
                    path.cubicTo(7.2f, 20.3f, 4f, 16.2f, 4f, 11f)
                    path.lineTo(4f, 5.7f)
                    path.close()
                    drawPath(path, tint, style = stroke)
                    val check = Path()
                    check.moveTo(8.6f, 11.8f)
                    check.lineTo(11f, 14.2f)
                    check.lineTo(15.6f, 9.4f)
                    drawPath(check, tint, style = stroke)
                }
                Glyph.Terminal -> {
                    drawRoundRect(
                        color = tint,
                        topLeft = p(3f, 4.5f),
                        size = Size(18f, 15f),
                        cornerRadius = CornerRadius(3f, 3f),
                        style = stroke
                    )
                    val chevron = Path()
                    chevron.moveTo(7.1f, 9.2f)
                    chevron.lineTo(10.4f, 12f)
                    chevron.lineTo(7.1f, 14.8f)
                    chevron.moveTo(12.6f, 15f)
                    chevron.lineTo(17f, 15f)
                    drawPath(chevron, tint, style = stroke)
                }
                Glyph.Info -> {
                    drawCircle(tint, radius = 9f, center = p(12f, 12f), style = stroke)
                    val line = Path()
                    line.moveTo(12f, 10.9f)
                    line.lineTo(12f, 17f)
                    drawPath(line, tint, style = stroke)
                    drawCircle(tint, radius = 1.2f, center = p(12f, 7.8f))
                }
                Glyph.Bolt -> {
                    val bolt = Path()
                    bolt.moveTo(13.4f, 2f)
                    bolt.lineTo(5.2f, 13.4f)
                    bolt.lineTo(10.6f, 13.4f)
                    bolt.lineTo(9.7f, 22f)
                    bolt.lineTo(19f, 10.2f)
                    bolt.lineTo(13.4f, 10.2f)
                    bolt.close()
                    drawPath(bolt, tint, style = Fill)
                }
                Glyph.Power -> {
                    drawArc(
                        color = tint,
                        startAngle = -60f,
                        sweepAngle = 300f,
                        useCenter = false,
                        topLeft = p(4.2f, 4.4f),
                        size = Size(15.6f, 15.6f),
                        style = stroke
                    )
                    val stem = Path()
                    stem.moveTo(12f, 2.8f)
                    stem.lineTo(12f, 10.4f)
                    drawPath(stem, tint, style = stroke)
                }
                Glyph.Box -> {
                    path.moveTo(12f, 2.8f)
                    path.lineTo(20.5f, 7.2f)
                    path.lineTo(20.5f, 16.8f)
                    path.lineTo(12f, 21.2f)
                    path.lineTo(3.5f, 16.8f)
                    path.lineTo(3.5f, 7.2f)
                    path.close()
                    path.moveTo(3.5f, 7.2f)
                    path.lineTo(12f, 11.6f)
                    path.lineTo(20.5f, 7.2f)
                    path.moveTo(12f, 11.6f)
                    path.lineTo(12f, 21.2f)
                    drawPath(path, tint, style = stroke)
                }
                Glyph.Trash -> {
                    path.moveTo(4f, 6.5f)
                    path.lineTo(20f, 6.5f)
                    path.moveTo(9f, 6.5f)
                    path.lineTo(9f, 4f)
                    path.lineTo(15f, 4f)
                    path.lineTo(15f, 6.5f)
                    path.moveTo(6.2f, 6.5f)
                    path.lineTo(7.2f, 21f)
                    path.lineTo(16.8f, 21f)
                    path.lineTo(17.8f, 6.5f)
                    path.moveTo(10.2f, 10.2f)
                    path.lineTo(10.2f, 17.4f)
                    path.moveTo(13.8f, 10.2f)
                    path.lineTo(13.8f, 17.4f)
                    drawPath(path, tint, style = stroke)
                }
                Glyph.Copy -> {
                    drawRoundRect(
                        color = tint,
                        topLeft = p(8.5f, 8.5f),
                        size = Size(11.5f, 11.5f),
                        cornerRadius = CornerRadius(2.2f, 2.2f),
                        style = stroke
                    )
                    val back = Path()
                    back.moveTo(5f, 15.5f)
                    back.lineTo(5f, 5f)
                    back.lineTo(15.5f, 5f)
                    drawPath(back, tint, style = stroke)
                }
                Glyph.Export -> {
                    path.moveTo(12f, 16f)
                    path.lineTo(12f, 4.2f)
                    path.moveTo(8f, 8.2f)
                    path.lineTo(12f, 4.2f)
                    path.lineTo(16f, 8.2f)
                    path.moveTo(4.5f, 14.5f)
                    path.lineTo(4.5f, 19.5f)
                    path.lineTo(19.5f, 19.5f)
                    path.lineTo(19.5f, 14.5f)
                    drawPath(path, tint, style = stroke)
                }
                Glyph.Download -> {
                    path.moveTo(12f, 3.5f)
                    path.lineTo(12f, 14.6f)
                    path.moveTo(7.6f, 10.2f)
                    path.lineTo(12f, 14.6f)
                    path.lineTo(16.4f, 10.2f)
                    path.moveTo(4.5f, 18.8f)
                    path.lineTo(19.5f, 18.8f)
                    drawPath(path, tint, style = stroke)
                }
                Glyph.Warning -> {
                    path.moveTo(12f, 3f)
                    path.lineTo(21.6f, 20f)
                    path.lineTo(2.4f, 20f)
                    path.close()
                    drawPath(path, tint, style = stroke)
                    val bang = Path()
                    bang.moveTo(12f, 8.8f)
                    bang.lineTo(12f, 14.2f)
                    drawPath(bang, tint, style = stroke)
                    drawCircle(tint, radius = 1.15f, center = p(12f, 17.2f))
                }
                Glyph.Check -> {
                    path.moveTo(5f, 12.5f)
                    path.lineTo(10f, 17.5f)
                    path.lineTo(19.5f, 7f)
                    drawPath(path, tint, style = stroke)
                }
                Glyph.Chevron -> {
                    path.moveTo(9f, 5f)
                    path.lineTo(16f, 12f)
                    path.lineTo(9f, 19f)
                    drawPath(path, tint, style = stroke)
                }
            }
        }
    }
}
