package de.meshkidschat.app

import android.content.Context
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class ChatTheme(
    val id: String,
    val labelKey: String,
    val subtitleKey: String,
    val baseColor: Color,
    val patternColor: Color,
    val accentColor: Color,
    val incomingBubbleColor: Color = Color.White,
    val incomingTextColor: Color = Color(0xFF111111),
    val bubbleBorderColor: Color? = null,
    val bubbleBorderWidth: Dp = 0.dp,
    val messageFontSize: TextUnit = 18.sp,
    val messageLineHeight: TextUnit = 24.sp,
    val bubbleHorizontalPadding: Dp = 16.dp,
    val bubbleVerticalPadding: Dp = 12.dp,
    val isSeniorFriendly: Boolean = false
) {
    CLASSIC(
        id = "classic",
        labelKey = "Classic",
        subtitleKey = "Standard",
        baseColor = Color(0xFFF4F8FB),
        patternColor = Color.Transparent,
        accentColor = Color(0xFF1E88E5)
    ),
    DOODLE(
        id = "doodle",
        labelKey = "Doodle",
        subtitleKey = "Spiel & Spaß",
        baseColor = Color(0xFFFFFBF0),
        patternColor = Color(0xFFE6D7B8),
        accentColor = Color(0xFFD99B26)
    ),
    SPACE(
        id = "space",
        labelKey = "Weltraum",
        subtitleKey = "Entdecker",
        baseColor = Color(0xFFF0F5FC),
        patternColor = Color(0xFFC5D5EA),
        accentColor = Color(0xFF3B6998)
    ),
    MAGIC_FOREST(
        id = "forest",
        labelKey = "Zauberwald",
        subtitleKey = "Fantasie",
        baseColor = Color(0xFFFCF2F7),
        patternColor = Color(0xFFE8C6D8),
        accentColor = Color(0xFFD97AA6)
    ),
    SKATER(
        id = "skater",
        labelKey = "Skater & Comic",
        subtitleKey = "Cool & Bunt",
        baseColor = Color(0xFFF0F9F8),
        patternColor = Color(0xFFBEE0DC),
        accentColor = Color(0xFF2E8B82)
    ),
    NATURE_BOTANIC(
        id = "botanic",
        labelKey = "Natur & Botanik",
        subtitleKey = "Warm & Ruhig",
        baseColor = Color(0xFFEFF4EE),
        patternColor = Color(0xFFC7D6C4),
        accentColor = Color(0xFF4A7250),
        incomingBubbleColor = Color(0xFFFCFDFB),
        incomingTextColor = Color(0xFF142416),
        bubbleBorderColor = Color(0xFFB5C7B2),
        bubbleBorderWidth = 1.dp,
        messageFontSize = 19.sp,
        messageLineHeight = 26.sp,
        isSeniorFriendly = true
    ),
    CLASSIC_PAPER(
        id = "paper",
        labelKey = "Klassisch & Papier",
        subtitleKey = "Buchseite / Kontrast",
        baseColor = Color(0xFFFAF6EE),
        patternColor = Color(0xFFE3DAC9),
        accentColor = Color(0xFF6D5538),
        incomingBubbleColor = Color(0xFFFFFEFA),
        incomingTextColor = Color(0xFF0F0D0A),
        bubbleBorderColor = Color(0xFF9C8970),
        bubbleBorderWidth = 1.5.dp,
        messageFontSize = 20.sp,
        messageLineHeight = 27.sp,
        bubbleHorizontalPadding = 18.dp,
        bubbleVerticalPadding = 14.dp,
        isSeniorFriendly = true
    ),
    CLEAR_CONTRAST(
        id = "clear_contrast",
        labelKey = "Klar & Kontrastreich",
        subtitleKey = "Senioren-Modus Pur",
        baseColor = Color(0xFFEBF0F5),
        patternColor = Color(0xFF7D93AA),
        accentColor = Color(0xFF163A5F),
        incomingBubbleColor = Color.White,
        incomingTextColor = Color.Black,
        bubbleBorderColor = Color(0xFF2C4D6E),
        bubbleBorderWidth = 2.dp,
        messageFontSize = 21.sp,
        messageLineHeight = 29.sp,
        bubbleHorizontalPadding = 20.dp,
        bubbleVerticalPadding = 15.dp,
        isSeniorFriendly = true
    );

    companion object {
        fun fromId(id: String?): ChatTheme =
            entries.firstOrNull { it.id == id } ?: CLASSIC
    }
}

object ChatThemeManager {
    private const val PREFS = "meshkids_ui_theme"
    private const val KEY_THEME = "selected_chat_theme"
    private var initialized = false

    var current: ChatTheme by mutableStateOf(ChatTheme.CLASSIC)
        private set

    @Synchronized
    fun init(context: Context) {
        if (initialized) return
        val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        current = ChatTheme.fromId(prefs.getString(KEY_THEME, ChatTheme.CLASSIC.id))
        initialized = true
    }

    fun set(context: Context, theme: ChatTheme) {
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_THEME, theme.id).apply()
        current = theme
        initialized = true
    }
}

@Composable
fun ChatThemedBackground(
    theme: ChatTheme = ChatThemeManager.current,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(theme.baseColor)
    ) {
        when (theme) {
            ChatTheme.CLASSIC -> Unit
            ChatTheme.CLEAR_CONTRAST -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val inset = 8.dp.toPx()
                    drawRoundRect(
                        color = theme.patternColor.copy(alpha = 0.45f),
                        topLeft = Offset(inset, inset),
                        size = Size(size.width - inset * 2f, size.height - inset * 2f),
                        cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                        style = Stroke(width = 2.dp.toPx())
                    )
                }
            }
            ChatTheme.CLASSIC_PAPER -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val lineStep = 14.dp.toPx()
                    val linenColor = theme.patternColor.copy(alpha = 0.35f)
                    val strokeThin = 0.8.dp.toPx()
                    var y = 0f
                    while (y < size.height) {
                        drawLine(linenColor, Offset(0f, y), Offset(size.width, y), strokeWidth = strokeThin)
                        y += lineStep
                    }
                    var x = 0f
                    while (x < size.width) {
                        drawLine(linenColor.copy(alpha = 0.22f), Offset(x, 0f), Offset(x, size.height), strokeWidth = strokeThin)
                        x += lineStep * 2f
                    }
                    drawPaperCornerOrnaments(theme.patternColor)
                }
            }
            else -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val step = 112.dp.toPx()
                    val stroke = Stroke(width = 1.6.dp.toPx())
                    val cols = (size.width / step).toInt() + 2
                    val rows = (size.height / step).toInt() + 2

                    for (r in 0 until rows) {
                        for (c in 0 until cols) {
                            val offsetX = if (r % 2 == 1) step * 0.5f else 0f
                            val cx = c * step + offsetX
                            val cy = r * step
                            val variant = (r + c) % 3
                            when (theme) {
                                ChatTheme.DOODLE -> drawDoodleMotif(cx, cy, variant, theme.patternColor, stroke)
                                ChatTheme.SPACE -> drawSpaceMotif(cx, cy, variant, theme.patternColor, stroke)
                                ChatTheme.MAGIC_FOREST -> drawForestMotif(cx, cy, variant, theme.patternColor, stroke)
                                ChatTheme.SKATER -> drawSkaterMotif(cx, cy, variant, theme.patternColor, stroke)
                                ChatTheme.NATURE_BOTANIC -> drawBotanicMotif(cx, cy, variant, theme.patternColor, stroke)
                                else -> Unit
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawPaperCornerOrnaments(color: Color) {
    val margin = 12.dp.toPx()
    val len = 26.dp.toPx()
    val inner = 6.dp.toPx()
    val stroke = Stroke(width = 1.4.dp.toPx())

    drawLine(color, Offset(margin, margin), Offset(margin + len, margin), stroke.width)
    drawLine(color, Offset(margin, margin), Offset(margin, margin + len), stroke.width)
    drawRect(color, topLeft = Offset(margin + inner, margin + inner), size = Size(6.dp.toPx(), 6.dp.toPx()), style = stroke)

    drawLine(color, Offset(size.width - margin, margin), Offset(size.width - margin - len, margin), stroke.width)
    drawLine(color, Offset(size.width - margin, margin), Offset(size.width - margin, margin + len), stroke.width)
    drawRect(color, topLeft = Offset(size.width - margin - inner - 6.dp.toPx(), margin + inner), size = Size(6.dp.toPx(), 6.dp.toPx()), style = stroke)

    drawLine(color, Offset(margin, size.height - margin), Offset(margin + len, size.height - margin), stroke.width)
    drawLine(color, Offset(margin, size.height - margin), Offset(margin, size.height - margin - len), stroke.width)
    drawRect(color, topLeft = Offset(margin + inner, size.height - margin - inner - 6.dp.toPx()), size = Size(6.dp.toPx(), 6.dp.toPx()), style = stroke)

    drawLine(color, Offset(size.width - margin, size.height - margin), Offset(size.width - margin - len, size.height - margin), stroke.width)
    drawLine(color, Offset(size.width - margin, size.height - margin), Offset(size.width - margin, size.height - margin - len), stroke.width)
    drawRect(color, topLeft = Offset(size.width - margin - inner - 6.dp.toPx(), size.height - margin - inner - 6.dp.toPx()), size = Size(6.dp.toPx(), 6.dp.toPx()), style = stroke)
}

private fun DrawScope.drawBotanicMotif(cx: Float, cy: Float, variant: Int, color: Color, stroke: Stroke) {
    val s = 15.dp.toPx()
    when (variant) {
        0 -> {
            drawLine(color, Offset(cx - s, cy + s * 0.6f), Offset(cx + s, cy - s * 0.6f), stroke.width)
            drawOval(color, topLeft = Offset(cx - s * 0.6f, cy - s * 0.25f), size = Size(s * 0.55f, s * 0.28f), style = stroke)
            drawOval(color, topLeft = Offset(cx + s * 0.05f, cy + s * 0.05f), size = Size(s * 0.55f, s * 0.28f), style = stroke)
            drawOval(color, topLeft = Offset(cx + s * 0.2f, cy - s * 0.65f), size = Size(s * 0.55f, s * 0.28f), style = stroke)
        }
        1 -> {
            val petalR = s * 0.24f
            val dist = s * 0.45f
            for (i in 0 until 6) {
                val angle = (i * 60.0) * PI / 180.0
                val px = cx + (dist * cos(angle)).toFloat()
                val py = cy + (dist * sin(angle)).toFloat()
                drawCircle(color = color, radius = petalR, center = Offset(px, py), style = stroke)
            }
            drawCircle(color = color, radius = s * 0.22f, center = Offset(cx, cy), style = stroke)
        }
        else -> {
            val path = Path().apply {
                moveTo(cx - s * 0.8f, cy + s * 0.4f)
                quadraticBezierTo(cx, cy - s * 0.8f, cx + s * 0.8f, cy - s * 0.4f)
                quadraticBezierTo(cx, cy + s * 0.8f, cx - s * 0.8f, cy + s * 0.4f)
            }
            drawPath(path, color = color, style = stroke)
            drawLine(color, Offset(cx - s * 0.65f, cy + s * 0.32f), Offset(cx + s * 0.65f, cy - s * 0.32f), stroke.width)
        }
    }
}

private fun DrawScope.drawStar(cx: Float, cy: Float, radius: Float, color: Color, stroke: Stroke) {
    val path = Path()
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) radius else radius * 0.45f
        val angle = (i * 36.0 - 90.0) * PI / 180.0
        val x = cx + (r * cos(angle)).toFloat()
        val y = cy + (r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color = color, style = stroke)
}

private fun DrawScope.drawDoodleMotif(cx: Float, cy: Float, variant: Int, color: Color, stroke: Stroke) {
    val s = 14.dp.toPx()
    when (variant) {
        0 -> drawStar(cx, cy, s, color, stroke)
        1 -> {
            drawCircle(color = color, radius = s * 0.75f, center = Offset(cx, cy), style = stroke)
            drawCircle(color = color, radius = 1.5.dp.toPx(), center = Offset(cx - s * 0.25f, cy - s * 0.15f))
            drawCircle(color = color, radius = 1.5.dp.toPx(), center = Offset(cx + s * 0.25f, cy - s * 0.15f))
        }
        else -> {
            val path = Path().apply {
                moveTo(cx - s, cy)
                lineTo(cx + s, cy - s * 0.6f)
                lineTo(cx + s * 0.3f, cy + s * 0.7f)
                close()
            }
            drawPath(path, color = color, style = stroke)
        }
    }
}

private fun DrawScope.drawSpaceMotif(cx: Float, cy: Float, variant: Int, color: Color, stroke: Stroke) {
    val s = 15.dp.toPx()
    when (variant) {
        0 -> {
            drawCircle(color = color, radius = s * 0.6f, center = Offset(cx, cy), style = stroke)
            drawOval(color = color, topLeft = Offset(cx - s * 1.1f, cy - s * 0.25f), size = Size(s * 2.2f, s * 0.5f), style = stroke)
        }
        1 -> drawStar(cx, cy, s * 0.8f, color, stroke)
        else -> {
            drawCircle(color = color, radius = s * 0.65f, center = Offset(cx, cy), style = stroke)
            drawCircle(color = color, radius = 2.dp.toPx(), center = Offset(cx + s * 0.9f, cy - s * 0.7f))
        }
    }
}

private fun DrawScope.drawForestMotif(cx: Float, cy: Float, variant: Int, color: Color, stroke: Stroke) {
    val s = 14.dp.toPx()
    when (variant) {
        0 -> {
            drawArc(color = color, startAngle = 180f, sweepAngle = 180f, useCenter = false, topLeft = Offset(cx - s, cy - s * 0.5f), size = Size(s * 2f, s * 1.4f), style = stroke)
            drawArc(color = color, startAngle = 180f, sweepAngle = 180f, useCenter = false, topLeft = Offset(cx - s * 0.65f, cy - s * 0.2f), size = Size(s * 1.3f, s * 0.9f), style = stroke)
        }
        1 -> drawStar(cx, cy, s * 0.85f, color, stroke)
        else -> {
            val path = Path().apply {
                moveTo(cx, cy + s * 0.7f)
                cubicTo(cx - s * 1.1f, cy, cx - s * 0.5f, cy - s * 0.9f, cx, cy - s * 0.3f)
                cubicTo(cx + s * 0.5f, cy - s * 0.9f, cx + s * 1.1f, cy, cx, cy + s * 0.7f)
            }
            drawPath(path, color = color, style = stroke)
        }
    }
}

private fun DrawScope.drawSkaterMotif(cx: Float, cy: Float, variant: Int, color: Color, stroke: Stroke) {
    val s = 15.dp.toPx()
    when (variant) {
        0 -> {
            drawRoundRect(color = color, topLeft = Offset(cx - s, cy - s * 0.25f), size = Size(s * 2f, s * 0.5f), cornerRadius = CornerRadius(s * 0.25f, s * 0.25f), style = stroke)
            drawCircle(color = color, radius = 2.5.dp.toPx(), center = Offset(cx - s * 0.55f, cy + s * 0.42f), style = stroke)
            drawCircle(color = color, radius = 2.5.dp.toPx(), center = Offset(cx + s * 0.55f, cy + s * 0.42f), style = stroke)
        }
        1 -> {
            val path = Path().apply {
                moveTo(cx + s * 0.2f, cy - s * 0.8f)
                lineTo(cx - s * 0.4f, cy + s * 0.05f)
                lineTo(cx + s * 0.05f, cy + s * 0.05f)
                lineTo(cx - s * 0.2f, cy + s * 0.8f)
                lineTo(cx + s * 0.4f, cy - s * 0.05f)
                lineTo(cx - s * 0.05f, cy - s * 0.05f)
                close()
            }
            drawPath(path, color = color, style = stroke)
        }
        else -> {
            drawRoundRect(color = color, topLeft = Offset(cx - s * 0.8f, cy - s * 0.55f), size = Size(s * 1.6f, s * 1.0f), cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()), style = stroke)
        }
    }
}
