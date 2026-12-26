package com.example.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AmberGold
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.ShellBrown
import com.example.ui.theme.ShellCream
import com.example.ui.theme.ShellTan
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Custom animated Shelly (Dandy's World inspired ammonite fossil-shell shopkeeper).
 */
@Composable
fun ShellyShopkeeperCanvas(
    modifier: Modifier = Modifier,
    sizeDp: Dp = 76.dp,
    moodHappy: Boolean = true,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "shelly_idle")
    val bob by infiniteTransition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "shelly_bob",
    )
    val wave by infiniteTransition.animateFloat(
        initialValue = -14f,
        targetValue = 18f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "shelly_wave",
    )

    Canvas(
        modifier = modifier
            .size(sizeDp)
            .semantics { contentDescription = "Shelly, vendedora de fósseis" },
    ) {
        val w = size.width
        val h = size.height
        val s = minOf(w, h) / 100f
        val outline = Color(0xFF2B1C12)
        val cheekPink = Color(0xFFFF96A8)
        val oliveDress = Color(0xFF7D9354)
        val skirtDark = Color(0xFF566B36)
        val apronCream = Color(0xFFFFF4DC)

        withTransform({ translate(0f, bob * s) }) {
            // Soft shadow
            drawOval(
                Color.Black.copy(alpha = 0.25f),
                Offset(28f * s, 90f * s),
                Size(44f * s, 8f * s),
            )

            // Little legs
            drawRoundRect(ShellBrown, Offset(38f * s, 77f * s), Size(9f * s, 14f * s), CornerRadius(4f * s))
            drawRoundRect(ShellBrown, Offset(53f * s, 77f * s), Size(9f * s, 14f * s), CornerRadius(4f * s))

            // Left arm resting
            drawLine(ShellBrown, Offset(34f * s, 62f * s), Offset(22f * s, 71f * s), 7f * s, StrokeCap.Round)
            drawCircle(ShellCream, 4.5f * s, Offset(21f * s, 72f * s))
            drawCircle(outline, 4.5f * s, Offset(21f * s, 72f * s), style = Stroke(1.8f * s))

            // Waving right arm!
            rotate(degrees = wave, pivot = Offset(66f * s, 60f * s)) {
                drawLine(ShellBrown, Offset(66f * s, 60f * s), Offset(82f * s, 46f * s), 7f * s, StrokeCap.Round)
                drawCircle(ShellCream, 5f * s, Offset(83f * s, 45f * s))
                drawCircle(outline, 5f * s, Offset(83f * s, 45f * s), style = Stroke(1.8f * s))
            }

            // Cozy olive dress / skirt + shopkeeper apron
            val dress = Path().apply {
                moveTo(35f * s, 54f * s)
                lineTo(65f * s, 54f * s)
                lineTo(73f * s, 82f * s)
                lineTo(27f * s, 82f * s)
                close()
            }
            drawPath(dress, oliveDress)
            drawPath(dress, outline, style = Stroke(2.4f * s))
            drawLine(skirtDark, Offset(29f * s, 78f * s), Offset(71f * s, 78f * s), 4f * s)

            // Cream shop apron with little amber pocket gem
            drawRoundRect(apronCream, Offset(40f * s, 58f * s), Size(20f * s, 21f * s), CornerRadius(4f * s))
            drawRoundRect(outline, Offset(40f * s, 58f * s), Size(20f * s, 21f * s), CornerRadius(4f * s), style = Stroke(1.6f * s))
            drawCircle(AmberGold, 3.2f * s, Offset(50f * s, 69f * s))

            // Amber bow/scarf
            drawRoundRect(AmberGold, Offset(38f * s, 52f * s), Size(24f * s, 6f * s), CornerRadius(3f * s))
            drawRoundRect(outline, Offset(38f * s, 52f * s), Size(24f * s, 6f * s), CornerRadius(3f * s), style = Stroke(1.6f * s))

            // Iconic Ammonite Fossil Shell Head!
            val headCx = 50f * s
            val headCy = 32f * s
            val headR = 23f * s
            drawCircle(ShellTan, headR + 2.5f * s, Offset(headCx, headCy))
            drawCircle(outline, headR + 2.5f * s, Offset(headCx, headCy), style = Stroke(2.6f * s))
            // Cream face inside shell opening
            drawOval(ShellCream, Offset(headCx - 17f * s, headCy - 14f * s), Size(38f * s, 32f * s))
            drawOval(outline, Offset(headCx - 17f * s, headCy - 14f * s), Size(38f * s, 32f * s), style = Stroke(2.2f * s))

            // Distinct ammonite spiral curl on top-left of shell
            val spiral = Path().apply {
                val scx = headCx - 8f * s
                val scy = headCy - 10f * s
                for (i in 0..22) {
                    val t = i * 0.34f
                    val rr = (1.5f + t * 1.45f) * s
                    val px = scx + cos(t) * rr
                    val py = scy + sin(t) * rr
                    if (i == 0) moveTo(px, py) else lineTo(px, py)
                }
            }
            drawPath(spiral, ShellBrown, style = Stroke(2.2f * s, cap = StrokeCap.Round))

            // Little shell notch ridges along top curve
            for (k in 0..3) {
                val ang = (-135f + k * 24f) * (PI / 180.0).toFloat()
                val p1 = Offset(headCx + cos(ang) * (headR - 2f * s), headCy + sin(ang) * (headR - 2f * s))
                val p2 = Offset(headCx + cos(ang) * (headR + 3.5f * s), headCy + sin(ang) * (headR + 3.5f * s))
                drawLine(ShellBrown, p1, p2, 2.2f * s, StrokeCap.Round)
            }

            // Expressive cute eyes
            val eyeY = headCy + 1f * s
            drawOval(outline, Offset(headCx - 7f * s, eyeY - 4f * s), Size(5.5f * s, 8.2f * s))
            drawOval(outline, Offset(headCx + 8f * s, eyeY - 4f * s), Size(5.5f * s, 8.2f * s))
            drawCircle(Color.White, 1.8f * s, Offset(headCx - 4.8f * s, eyeY - 1.4f * s))
            drawCircle(Color.White, 1.8f * s, Offset(headCx + 10.2f * s, eyeY - 1.4f * s))

            // Rosy blush cheeks
            drawOval(cheekPink.copy(alpha = 0.65f), Offset(headCx - 13.5f * s, eyeY + 5f * s), Size(7f * s, 4f * s))
            drawOval(cheekPink.copy(alpha = 0.65f), Offset(headCx + 12f * s, eyeY + 5f * s), Size(7f * s, 4f * s))

            // Cute smile or gentle 'o' mouth
            val mouth = Path().apply {
                if (moodHappy) {
                    moveTo(headCx - 1f * s, eyeY + 7f * s)
                    quadraticTo(headCx + 3.5f * s, eyeY + 12.5f * s, headCx + 8f * s, eyeY + 7f * s)
                } else {
                    moveTo(headCx, eyeY + 9.5f * s)
                    quadraticTo(headCx + 3.5f * s, eyeY + 6.5f * s, headCx + 7f * s, eyeY + 9.5f * s)
                }
            }
            drawPath(mouth, outline, style = Stroke(2.2f * s, cap = StrokeCap.Round))
        }
    }
}

@Composable
fun ShellyDialogueRow(
    quote: String,
    modifier: Modifier = Modifier,
    label: String = "SHELLY",
    moodHappy: Boolean = true,
    avatarSize: Dp = 64.dp,
    onClick: (() -> Unit)? = null,
) {
    Surface(
        modifier = modifier
            .then(
                if (onClick != null) {
                    Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onClick() }
                } else Modifier,
            ),
        color = ShellCream,
        border = BorderStroke(2.dp, AmberGold),
        shape = RoundedCornerShape(16.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ShellyShopkeeperCanvas(sizeDp = avatarSize, moodHappy = moodHappy)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                    ),
                    color = ShellBrown,
                )
                Text(
                    text = quote,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 12.sp,
                        lineHeight = 15.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                    color = ObsidianNight,
                    maxLines = 2,
                )
            }
        }
    }
}
