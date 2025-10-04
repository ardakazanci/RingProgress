package com.ardakazanci.hearthprogress

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ardakazanci.hearthprogress.ui.theme.HearthProgressTheme
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HearthProgressTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    RingStepsComponent()
                }
            }
        }
    }
}

private val AppBackground = Color(0xFF726D6D)

@Composable
fun RingStepsComponent() {
    var fraction by remember { mutableStateOf(0.39f) }
    val goal = 10_000
    val steps = (goal * fraction).toInt()

    var joystick by remember { mutableStateOf(Offset.Zero) }

    fun thicknessFromX(x: Float): Dp = lerp(16f, 44f, (x + 1f) / 2f).dp
    fun shadowFromY(y: Float): Float = lerp(1.0f, 0.1f, (y + 1f) / 2f)

    val thickness = thicknessFromX(joystick.x)
    val shadow = shadowFromY(joystick.y)

    Column(
        Modifier
            .fillMaxSize()
            .background(AppBackground),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(8.dp))

        Box(
            Modifier
                .size(320.dp)
                .background(AppBackground, RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center
        ) {
            RingProgressComponent(
                steps = steps,
                goal = goal,
                ringThickness = thickness,
                startAngle = 130f,
                sweepAngle = 280f,
                interactive = true,
                useInnerShadow = true,
                shadowIntensity = shadow,
                onFractionChange = { fraction = it },
                animationSpec = spring(dampingRatio = 0.8f, stiffness = 250f),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            )
        }

        Joystick(
            modifier = Modifier
                .padding(bottom = 24.dp)
                .shadow(8.dp, RoundedCornerShape(20.dp)),
            onChange = { x, y -> joystick = Offset(x, y) }
        )
    }
}

@Composable
fun RingProgressComponent(
    steps: Int,
    goal: Int,
    modifier: Modifier = Modifier,
    ringThickness: Dp = 28.dp,
    startAngle: Float = 130f,
    sweepAngle: Float = 280f,
    colors: List<Color> = listOf(Color(0xFFFF7485), Color(0xFFFFB074), Color(0xFFFFD074)),
    trackColor: Color = Color(0x14000000),
    showKnob: Boolean = true,
    animate: Boolean = true,
    interactive: Boolean = true,
    onFractionChange: ((Float) -> Unit)? = null,
    useInnerShadow: Boolean = true,
    shadowIntensity: Float = 0.6f,
    animationSpec: AnimationSpec<Float> = spring(dampingRatio = 0.8f, stiffness = 250f)
) {
    val scope = rememberCoroutineScope()
    val stroke =
        with(LocalDensity.current) { Stroke(width = ringThickness.toPx(), cap = StrokeCap.Round) }
    val target = (steps.toFloat() / goal.coerceAtLeast(1)).coerceIn(0f, 1f)
    val fraction = remember { Animatable(0f) }

    LaunchedEffect(target, animationSpec) {
        if (animate) fraction.animateTo(target, animationSpec) else fraction.snapTo(target)
    }

    val k = shadowIntensity.coerceIn(0f, 1f)
    val darkRadius = lerp(6f, 18f, k).dp
    val darkOffsetX = lerp(1f, 5f, k).dp
    val darkOffsetY = lerp(2f, 10f, k).dp
    val darkAlpha = lerp(0.20f, 0.60f, k)

    val lightRadius = lerp(3f, 10f, k).dp
    val lightOffset = DpOffset(lerp(-1f, -4f, k).dp, lerp(-1f, -4f, k).dp)
    val lightAlpha = lerp(0.04f, 0.14f, k)

    Box(
        modifier = modifier.let {
            if (useInnerShadow) {
                it
                    .innerShadow(
                        shape = ProgressShape(ringThickness),
                        shadow = Shadow(
                            radius = darkRadius,
                            spread = 2.dp,
                            offset = DpOffset(darkOffsetX, darkOffsetY),
                            color = Color.Black.copy(alpha = darkAlpha),
                            alpha = 1f,
                            blendMode = BlendMode.SrcOver
                        )
                    )
                    .innerShadow(
                        shape = ProgressShape(ringThickness),
                        shadow = Shadow(
                            radius = lightRadius,
                            spread = 1.dp,
                            offset = lightOffset,
                            color = Color.White.copy(alpha = lightAlpha),
                            alpha = 1f,
                            blendMode = BlendMode.SrcOver
                        )
                    )
            } else it
        },
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val minSide = min(size.width, size.height)
            val inset = stroke.width / 2f + 2f
            val arcSize = Size(minSide - inset * 2, minSide - inset * 2)
            val topLeft =
                Offset((size.width - arcSize.width) / 2f, (size.height - arcSize.height) / 2f)
            val center = Offset(topLeft.x + arcSize.width / 2f, topLeft.y + arcSize.height / 2f)

            drawArc(
                color = trackColor,
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = stroke
            )
            drawArc(
                color = Color.White.copy(alpha = 0.06f),
                startAngle = startAngle - 2f,
                sweepAngle = sweepAngle * 0.18f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(stroke.width * .55f, cap = StrokeCap.Round)
            )

            val progressBrush = Brush.sweepGradient(colors)
            drawArc(
                brush = progressBrush,
                startAngle = startAngle,
                sweepAngle = sweepAngle * fraction.value,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = stroke
            )

            if (showKnob) {
                val endAngle = startAngle + sweepAngle * fraction.value
                drawKnob(
                    center = center,
                    ringRadius = arcSize.width / 2f,
                    angleDeg = endAngle,
                    baseColor = Color(0xFFFFB6A0)
                )
            }
        }

        if (interactive) {
            val start = startAngle
            val sweep = sweepAngle
            var dragging by remember { mutableStateOf(false) }

            Box(
                Modifier
                    .matchParentSize()
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { pos ->
                                val (hit, _) = hitTestKnob(
                                    touch = pos,
                                    stroke = stroke,
                                    startAngle = start,
                                    sweepAngle = sweep,
                                    fraction = fraction.value,
                                    canvasSize = size
                                )
                                dragging = hit
                            },
                            onDrag = { change, _ ->
                                if (!dragging) return@detectDragGestures
                                val c = Offset(size.width / 2f, size.height / 2f)
                                val dx = change.position.x - c.x
                                val dy = change.position.y - c.y
                                var angle = Math.toDegrees(atan2(dy, dx).toDouble()).toFloat()
                                if (angle < 0) angle += 360f
                                var delta = angle - start
                                while (delta < 0f) delta += 360f
                                while (delta > 360f) delta -= 360f
                                val f = (delta / sweep).coerceIn(0f, 1f)
                                scope.launch { fraction.snapTo(f) }
                                onFractionChange?.invoke(f)
                            },
                            onDragEnd = { dragging = false },
                            onDragCancel = { dragging = false }
                        )
                    }
            )
        }

        val labelColor = Color.White.copy(alpha = if (isSystemInDarkTheme()) 0.8f else 0.9f)
        val stepsText =
            remember(steps) { NumberFormat.getNumberInstance(Locale.getDefault()).format(steps) }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "STEPS",
                color = labelColor,
                letterSpacing = 2.sp,
                fontSize = 16.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                stepsText,
                color = Color.White,
                fontSize = 52.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun Joystick(
    modifier: Modifier = Modifier,
    size: Dp = 240.dp,
    corner: Dp = 20.dp,
    onChange: (x: Float, y: Float) -> Unit
) {
    var handle by remember { mutableStateOf(Offset.Zero) }
    val density = LocalDensity.current

    val panelColor = Color(0x66000000)
    val panelStroke = Color(0x66000000)
    val labelColor = Color.White
    val handleFill = Brush.radialGradient(listOf(Color(0xFFFFFFFF), Color(0xFFE7EEF9)))
    val handleShadow = Color(0x55000000)

    Box(
        modifier = modifier
            .size(size)
            .background(panelColor, RoundedCornerShape(corner))
            .border(1.dp, panelStroke, RoundedCornerShape(corner))
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { pos ->
                        val pad = with(density) { 24.dp.toPx() }
                        handle = toNormalized(pos, this.size, pad)
                        onChange(handle.x, handle.y)
                    },
                    onDrag = { change, _ ->
                        val pad = with(density) { 24.dp.toPx() }
                        handle = toNormalized(change.position, this.size, pad)
                        onChange(handle.x, handle.y)
                    }
                )
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = {
                        handle = Offset.Zero
                        onChange(0f, 0f)
                    }
                )
            }
    ) {
        Text(
            "Thicker",
            color = labelColor,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 10.dp)
        )
        Text(
            "Thinner",
            color = labelColor,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 10.dp)
        )
        Text(
            "Softer",
            color = labelColor,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 10.dp)
                .graphicsLayer { rotationZ = -90f }
        )
        Text(
            "Deeper",
            color = labelColor,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 10.dp)
                .graphicsLayer { rotationZ = 90f }
        )

        Box(
            Modifier
                .fillMaxSize()
                .drawWithContent {
                    drawContent()
                    val halfW = this.size.width / 2f
                    val halfH = this.size.height / 2f
                    val pad = with(density) { 24.dp.toPx() }
                    val cx = halfW + handle.x * (halfW - pad)
                    val cy = halfH + handle.y * (halfH - pad)
                    drawCircle(
                        color = handleShadow,
                        radius = 22.dp.toPx(),
                        center = Offset(cx, cy + 6.dp.toPx())
                    )
                    drawCircle(brush = handleFill, radius = 22.dp.toPx(), center = Offset(cx, cy))
                    drawCircle(
                        color = Color(0x22000000),
                        radius = 22.dp.toPx(),
                        center = Offset(cx, cy),
                        style = Stroke(2.dp.toPx())
                    )
                }
        )
    }
}


private fun DrawScope.drawBlurCircle(center: Offset, radius: Float, color: Color, blur: Float) {
    drawIntoCanvas { canvas ->
        val paint = Paint().apply {
            val p = asFrameworkPaint()
            p.isAntiAlias = true
            p.color = color.toArgb()
            p.maskFilter =
                android.graphics.BlurMaskFilter(blur, android.graphics.BlurMaskFilter.Blur.NORMAL)
        }
        canvas.drawCircle(center, radius, paint)
    }
}

private fun DrawScope.drawKnob(
    center: Offset,
    ringRadius: Float,
    angleDeg: Float,
    baseColor: Color
) {
    val angleRad = Math.toRadians(angleDeg.toDouble()).toFloat()
    val knobCenter = polarToCartesian(center, ringRadius, angleRad)
    val knobRadius = size.minDimension * 0.035f
    val strokeWidth = knobRadius * 0.22f
    val blur = knobRadius * 0.75f

    drawBlurCircle(
        center = knobCenter + Offset(0f, knobRadius * 0.35f),
        radius = knobRadius * 1.15f,
        color = Color(0x66000000),
        blur = blur
    )

    val body = Brush.radialGradient(
        colors = listOf(Color.White.copy(alpha = 0.70f), baseColor),
        center = knobCenter + Offset(-knobRadius * 0.18f, -knobRadius * 0.18f),
        radius = knobRadius * 1.25f
    )
    drawCircle(brush = body, radius = knobRadius, center = knobCenter)

    drawCircle(
        color = Color.White.copy(alpha = 0.55f),
        radius = knobRadius,
        center = knobCenter,
        style = Stroke(width = strokeWidth)
    )

    val innerR = knobRadius * 0.42f
    drawCircle(color = Color(0xFFFF6B90), radius = innerR, center = knobCenter)
    drawCircle(
        color = Color.White.copy(alpha = 0.70f),
        radius = innerR * 0.45f,
        center = knobCenter + Offset(innerR * 0.22f, -innerR * 0.22f)
    )
}

private fun polarToCartesian(center: Offset, radius: Float, angleRad: Float): Offset {
    val x = center.x + radius * cos(angleRad)
    val y = center.y + radius * sin(angleRad)
    return Offset(x, y)
}

private fun hitTestKnob(
    touch: Offset,
    stroke: Stroke,
    startAngle: Float,
    sweepAngle: Float,
    fraction: Float,
    canvasSize: IntSize
): Pair<Boolean, Offset> {
    val minSide = min(canvasSize.width.toFloat(), canvasSize.height.toFloat())
    val inset = stroke.width / 2f + 2f
    val arcSize = Size(minSide - inset * 2, minSide - inset * 2)
    val center = Offset(
        x = (canvasSize.width.toFloat() - arcSize.width) / 2f + arcSize.width / 2f,
        y = (canvasSize.height.toFloat() - arcSize.height) / 2f + arcSize.height / 2f
    )
    val endDeg = startAngle + sweepAngle * fraction
    val endRad = Math.toRadians(endDeg.toDouble()).toFloat()
    val knobCenter = polarToCartesian(center, arcSize.width / 2f, endRad)
    val distance =
        hypot((touch.x - knobCenter.x).toDouble(), (touch.y - knobCenter.y).toDouble()).toFloat()
    val hit = distance <= stroke.width * 1.1f
    return hit to knobCenter
}

private fun lerp(a: Float, b: Float, t: Float) = a + (b - a) * t

private fun toNormalized(pos: Offset, size: IntSize, padPx: Float): Offset {
    val halfW = size.width / 2f
    val halfH = size.height / 2f
    val nx = ((pos.x - halfW) / (halfW - padPx)).coerceIn(-1f, 1f)
    val ny = ((pos.y - halfH) / (halfH - padPx)).coerceIn(-1f, 1f)
    return Offset(nx, ny)
}

@Preview(showBackground = true, backgroundColor = 0xFF726D6D)
@Composable
private fun PreviewProgress() = RingStepsComponent()
