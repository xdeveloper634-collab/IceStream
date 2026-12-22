package com.icestream.iptv.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.icestream.iptv.ui.theme.Frost
import com.icestream.iptv.ui.theme.FrostDim
import com.icestream.iptv.ui.theme.GlassBorder
import com.icestream.iptv.ui.theme.GlassStrong
import com.icestream.iptv.ui.theme.GlassWhite
import com.icestream.iptv.ui.theme.IceBlue
import com.icestream.iptv.ui.theme.IceBright
import com.icestream.iptv.ui.theme.IceCyan
import com.icestream.iptv.ui.theme.IceDeep
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private fun DrawScope.auroraBlob(fx: Float, fy: Float, fr: Float, color: Color, alpha: Float) {
    val center = Offset(size.width * fx, size.height * fy)
    val radius = size.width * fr
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(color.copy(alpha = alpha), Color.Transparent),
            center = center,
            radius = radius
        ),
        radius = radius,
        center = center
    )
}

@Composable
fun AnimatedIceBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val transition = rememberInfiniteTransition(label = "aurora")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing)),
        label = "phase"
    )

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        com.icestream.iptv.ui.theme.IceDeep,
                        com.icestream.iptv.ui.theme.IceDark.copy(alpha = 0.96f),
                        com.icestream.iptv.ui.theme.IceMid.copy(alpha = 0.75f)
                    )
                )
            )
            val p = phase * 2f * PI.toFloat()
            auroraBlob(0.30f + 0.10f * sin(p), 0.14f, 0.55f, IceBlue, 0.30f)
            auroraBlob(0.74f + 0.08f * sin(p + 2.1f), 0.42f, 0.48f, IceCyan, 0.16f)
            auroraBlob(0.52f + 0.12f * sin(p * 0.7f + 4.2f), 0.88f, 0.58f, IceBlue, 0.22f)
        }
        Snowfall()
        content()
    }
}

@Composable
fun Snowfall(
    modifier: Modifier = Modifier,
    flakeCount: Int = 46,
    flakeAlpha: Float = 0.55f
) {
    val time = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        while (true) {
            time.animateTo(1000f, tween(16000, easing = LinearEasing))
            time.snapTo(0f)
        }
    }
    val seeds = remember(flakeCount) {
        List(flakeCount) {
            listOf(
                Random.nextFloat(),
                0.55f + Random.nextFloat() * 0.9f,
                1.6f + Random.nextFloat() * 3.2f
            )
        }
    }
    Canvas(modifier = modifier.fillMaxSize()) {
        val t = time.value
        seeds.forEach { seed ->
            val x0 = seed[0]
            val speed = seed[1]
            val radius = seed[2].dp.toPx()
            val period = 16f * speed
            val y = ((t / period) % 1.15f) * size.height - 0.06f * size.height
            val x = x0 * size.width + sin(t * 1.4f + x0 * 38f) * size.width * 0.018f
            drawCircle(
                color = Color.White.copy(
                    alpha = flakeAlpha * (0.35f + 0.65f * (speed - 0.55f) / 0.9f)
                ),
                radius = radius / 2f,
                center = Offset(x, y)
            )
        }
    }
}

@Composable
fun IceCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    content: @Composable ColumnScope.() -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "cardScale"
    )
    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(listOf(GlassStrong, GlassWhite)))
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(listOf(GlassBorder, Color(0x14FFFFFF))),
                shape = RoundedCornerShape(22.dp)
            )
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interaction,
                        indication = null,
                        onClick = onClick
                    )
                } else {
                    Modifier
                }
            )
    ) {
        Column(horizontalAlignment = horizontalAlignment, content = content)
    }
}

@Composable
fun IceChip(text: String, selected: Boolean, onClick: () -> Unit) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1f else 0.94f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 380f),
        label = "chipScale"
    )
    Box(
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(50))
            .background(
                if (selected) {
                    Brush.linearGradient(listOf(IceBright, IceCyan))
                } else {
                    SolidColor(GlassWhite)
                }
            )
            .border(
                width = 1.dp,
                color = if (selected) Color.Transparent else GlassBorder,
                shape = RoundedCornerShape(50)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 9.dp)
    ) {
        Text(
            text = text,
            color = if (selected) IceDeep else Frost,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
fun ShimmerChannelCard() {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val x by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1300, easing = LinearEasing)),
        label = "shimmerX"
    )
    val brush = Brush.linearGradient(
        colors = listOf(Color(0x12FFFFFF), Color(0x30FFFFFF), Color(0x12FFFFFF)),
        start = Offset(x * 900f - 450f, 0f),
        end = Offset(x * 900f, 450f)
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(listOf(GlassWhite, Color(0x08FFFFFF))))
            .border(1.dp, GlassBorder, RoundedCornerShape(22.dp))
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 22.dp)
                .size(56.dp)
                .clip(CircleShape)
                .background(brush)
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(14.dp)
                .height(12.dp)
                .width(80.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(brush)
        )
    }
}

@Composable
fun FrostSpinner(modifier: Modifier = Modifier, size: Dp = 44.dp) {
    val angle by rememberInfiniteTransition(label = "spinner").animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(1600, easing = LinearEasing)),
        label = "angle"
    )
    Icon(
        imageVector = Icons.Rounded.AcUnit,
        contentDescription = null,
        modifier = modifier.size(size).rotate(angle),
        tint = IceCyan
    )
}

@Composable
fun StaggeredAppear(index: Int, content: @Composable () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay((index.coerceAtMost(12)) * 45L)
        visible = true
    }
    val alpha by animateFloatAsState(if (visible) 1f else 0f, tween(320), label = "alpha")
    val scale by animateFloatAsState(if (visible) 1f else 0.92f, tween(320), label = "scale")
    Box(
        modifier = Modifier.graphicsLayer {
            this.alpha = alpha
            scaleX = scale
            scaleY = scale
        }
    ) {
        content()
    }
}

@Composable
fun FrostTitle(text: String, modifier: Modifier = Modifier, fontSize: TextUnit = 40.sp) {
    Text(
        text = text,
        modifier = modifier,
        style = TextStyle(
            brush = Brush.linearGradient(listOf(Frost, IceBright, IceCyan)),
            fontSize = fontSize,
            fontWeight = FontWeight.Black,
            letterSpacing = 2.sp
        )
    )
}

@Composable
fun SectionLabel(text: String) {
    val underline by rememberInfiniteTransition(label = "underline").animateFloat(
        initialValue = 0.6f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Reverse),
        label = "underline"
    )
    Column {
        Text(text = text, color = FrostDim, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        Box(
            modifier = Modifier
                .padding(top = 5.dp)
                .width((30f * underline).dp)
                .height(3.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Brush.horizontalGradient(listOf(IceBright, IceCyan)))
        )
    }
}
