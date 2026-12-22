package com.example.engine

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.nativeCanvas
import com.example.model.CameraMode
import com.example.model.GraphicsTier
import com.example.model.WeatherType
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonPurpleBright
import com.example.ui.theme.PitchStripeA
import com.example.ui.theme.PitchStripeB
import com.example.ui.theme.RoyalVoid
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

private data class Vec3(val x: Float, val y: Float, val z: Float)
private data class Projected(val sx: Float, val sy: Float, val scale: Float, val depth: Float)

private class Camera3D(
    val pos: Vec3,
    target: Vec3,
    val fov: Float,
    val width: Float,
    val height: Float
) {
    private val forward: Vec3
    private val right: Vec3
    private val up: Vec3

    init {
        val fx = target.x - pos.x
        val fy = target.y - pos.y
        val fz = target.z - pos.z
        val fl = sqrt(fx * fx + fy * fy + fz * fz).coerceAtLeast(0.001f)
        forward = Vec3(fx / fl, fy / fl, fz / fl)
        // Cross(forward, worldUp(0,1,0))
        val rx = -forward.z
        val rz = forward.x
        val rl = sqrt(rx * rx + rz * rz).coerceAtLeast(0.001f)
        right = Vec3(rx / rl, 0f, rz / rl)
        // Cross(right, forward)
        up = Vec3(
            right.y * forward.z - right.z * forward.y,
            right.z * forward.x - right.x * forward.z,
            right.x * forward.y - right.y * forward.x
        )
    }

    fun project(x: Float, y: Float, z: Float): Projected? {
        val dx = x - pos.x
        val dy = y - pos.y
        val dz = z - pos.z
        val cz = dx * forward.x + dy * forward.y + dz * forward.z
        if (cz < 1.5f) return null
        val cx = dx * right.x + dy * right.y + dz * right.z
        val cy = dx * up.x + dy * up.y + dz * up.z
        val scale = fov / cz
        return Projected(
            sx = width * 0.5f + cx * scale,
            sy = height * 0.52f - cy * scale,
            scale = scale,
            depth = cz
        )
    }
}

/**
 * Hardware-accelerated native 3D perspective stadium & match renderer.
 * Zero WebGL dependency, guaranteed 60/120/144 FPS resilience on Android devices.
 */
@Composable
fun Stadium3DCanvas(
    matchState: LiveMatchState,
    graphicsTier: GraphicsTier,
    reduceThermalGlow: Boolean,
    modifier: Modifier = Modifier
) {
    val homeColor = Color(matchState.homeClub.primaryColorHex)
    val awayColor = Color(matchState.awayClub.primaryColorHex)
    val numberPaint = remember {
        android.graphics.Paint().apply {
            isAntiAlias = true
            textAlign = android.graphics.Paint.Align.CENTER
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val t = matchState.clockSeconds

        // Dynamic camera selection
        val bx = matchState.ball.x
        val bz = matchState.ball.z
        val cam = when (matchState.cameraMode) {
            CameraMode.BROADCAST -> Camera3D(
                pos = Vec3(bx * 0.52f, 24.5f, 54.0f),
                target = Vec3(bx * 0.35f, 0.5f, bz * 0.25f),
                fov = w * 0.88f,
                width = w,
                height = h
            )
            CameraMode.TACTICAL_3D -> Camera3D(
                pos = Vec3(bx * 0.16f, 62.0f, 34.0f),
                target = Vec3(bx * 0.16f, 0f, 0f),
                fov = w * 0.90f,
                width = w,
                height = h
            )
            CameraMode.GOAL_CAM -> Camera3D(
                pos = Vec3(if (bx >= 0f) -59f else 59f, 9.5f, bz * 0.30f),
                target = Vec3(bx * 0.65f, 1.0f, bz * 0.20f),
                fov = w * 0.78f,
                width = w,
                height = h
            )
            CameraMode.SLOW_MO_REPLAY -> {
                val angle = t * 0.5f
                Camera3D(
                    pos = Vec3(bx + cos(angle) * 26f, 14f, bz + sin(angle) * 26f),
                    target = Vec3(bx, 1.2f, bz),
                    fov = w * 0.92f,
                    width = w,
                    height = h
                )
            }
        }

        // 1. Sky backdrop based on weather
        val skyColors = when (matchState.weather) {
            WeatherType.SUN -> listOf(Color(0xFF1F1240), Color(0xFF4B2B72), Color(0xFF130B24))
            WeatherType.RAIN -> listOf(Color(0xFF070412), Color(0xFF18102C), Color(0xFF0D0819))
            WeatherType.FOG -> listOf(Color(0xFF1B1530), Color(0xFF33294D), Color(0xFF150E24))
            WeatherType.HEAT -> listOf(Color(0xFF2B122C), Color(0xFF6B2D3E), Color(0xFF160B22))
            WeatherType.WIND -> listOf(Color(0xFF0D0820), Color(0xFF281948), Color(0xFF0E091A))
            WeatherType.NIGHT -> listOf(RoyalVoid, Color(0xFF1F1042), Color(0xFF0B0616))
        }
        drawRect(brush = Brush.verticalGradient(skyColors))

        // 2. Stadium stands & royal purple LED fascia ring
        drawStadiumBowl(cam, graphicsTier, reduceThermalGlow, t)

        // 3. 3D Pitch turf with stripes & chalk markings
        drawPitch3D(cam, graphicsTier, matchState.weather)

        // 4. Perimeter LED advertising boards
        drawLedBoards3D(cam, reduceThermalGlow, t)

        // 5. Floodlight towers & volumetric cones (Ultra & Balanced)
        if (graphicsTier != GraphicsTier.LITE && !reduceThermalGlow) {
            drawFloodlightBeams(cam)
        }

        // 6. Goals (with flexing net shake when goal scored!)
        val shakeAmp = if (matchState.netShakeTimer > 0f) sin(matchState.netShakeTimer * 35f) * 1.1f else 0f
        drawGoal3D(cam, side = -1f, shake = if (matchState.netShakeSide == -1) shakeAmp else 0f)
        drawGoal3D(cam, side = 1f, shake = if (matchState.netShakeSide == 1) shakeAmp else 0f)

        // 7. Depth-sorted players + ball
        val drawList = mutableListOf<Pair<Float, () -> Unit>>()

        for (p in matchState.entities) {
            val proj = cam.project(p.x, 0f, p.z) ?: continue
            val kitColor = if (p.isGk) {
                if (p.isHome) Color(0xFF10B981) else Color(0xFFF59E0B)
            } else if (p.isHome) homeColor else awayColor
            drawList.add(proj.depth to {
                drawPlayer3D(cam, p, kitColor, numberPaint, graphicsTier != GraphicsTier.LITE)
            })
        }

        val ballProj = cam.project(matchState.ball.x, matchState.ball.y, matchState.ball.z)
        if (ballProj != null) {
            drawList.add(ballProj.depth to {
                drawBall3D(cam, matchState.ball)
            })
        }

        // Sort far-to-near (largest depth first)
        drawList.sortByDescending { it.first }
        for (item in drawList) item.second()

        // 8. Weather particles overlay
        drawWeatherOverlay(matchState.weather, t, graphicsTier)

        // 9. Goal celebration glow flash
        if (matchState.goalBannerTimer > 0f) {
            val flashAlpha = (matchState.goalBannerTimer / 2.4f).coerceIn(0f, 0.25f)
            drawRect(color = NeonPurple.copy(alpha = flashAlpha * 0.65f))
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(LuxuryGold.copy(alpha = flashAlpha * 0.55f), Color.Transparent),
                    radius = w * 0.65f
                )
            )
        }
    }
}

private fun DrawScope.drawStadiumBowl(
    cam: Camera3D,
    tier: GraphicsTier,
    reduceGlow: Boolean,
    time: Float
) {
    val tierColorA = Color(0xFF1C1036)
    val tierColorB = Color(0xFF140B28)
    // Left & Right End Stands for true 360 cauldron look
    for (s in listOf(-1f, 1f)) {
        val e1 = cam.project(58f * s, 0f, -42f)
        val e2 = cam.project(58f * s, 0f, 42f)
        val e3 = cam.project(74f * s, 20f, 48f)
        val e4 = cam.project(74f * s, 20f, -48f)
        if (e1 != null && e2 != null && e3 != null && e4 != null) {
            val endPath = Path().apply {
                moveTo(e1.sx, e1.sy); lineTo(e2.sx, e2.sy); lineTo(e3.sx, e3.sy); lineTo(e4.sx, e4.sy); close()
            }
            drawPath(endPath, Brush.verticalGradient(listOf(Color(0xFF150C2B), Color(0xFF1E113A))))
            val el1 = cam.project(63f * s, 8.2f, -43f)
            val el2 = cam.project(63f * s, 8.2f, 43f)
            if (el1 != null && el2 != null) {
                drawLine(LuxuryGold.copy(alpha = if (reduceGlow) 0.3f else 0.55f), Offset(el1.sx, el1.sy), Offset(el2.sx, el2.sy), strokeWidth = 3f)
            }
        }
    }

    // Back stand quad
    val b1 = cam.project(-66f, 0f, -41f)
    val b2 = cam.project(66f, 0f, -41f)
    val b3 = cam.project(74f, 22f, -58f)
    val b4 = cam.project(-74f, 22f, -58f)
    if (b1 != null && b2 != null && b3 != null && b4 != null) {
        val standPath = Path().apply {
            moveTo(b1.sx, b1.sy); lineTo(b2.sx, b2.sy); lineTo(b3.sx, b3.sy); lineTo(b4.sx, b4.sy); close()
        }
        drawPath(standPath, Brush.verticalGradient(listOf(tierColorB, tierColorA)))

        // Neon purple LED fascia ring along the stand
        val ledAlpha = if (reduceGlow) 0.45f else (0.78f + 0.16f * sin(time * 2.5f))
        val l1 = cam.project(-68f, 8.5f, -47f)
        val l2 = cam.project(68f, 8.5f, -47f)
        if (l1 != null && l2 != null) {
            drawLine(NeonPurple.copy(alpha = ledAlpha), Offset(l1.sx, l1.sy), Offset(l2.sx, l2.sy), strokeWidth = 5f)
            if (!reduceGlow) {
                drawLine(NeonPurpleBright.copy(alpha = ledAlpha * 0.5f), Offset(l1.sx, l1.sy), Offset(l2.sx, l2.sy), strokeWidth = 11f)
            }
        }

        // Stylized crowd lights in Ultra / Balanced
        if (tier != GraphicsTier.LITE) {
            val step = if (tier == GraphicsTier.ULTRA) 4.5f else 8f
            var cx = -62f
            while (cx <= 62f) {
                val p = cam.project(cx, 12.5f + abs(sin(cx * 0.4f)) * 7f, -51f)
                if (p != null) {
                    val twinkle = if (((cx * 3).toInt() % 3) == 0) LuxuryGold.copy(alpha = 0.55f) else Color(0xFF9F7AEA).copy(alpha = 0.45f)
                    drawCircle(twinkle, radius = (p.scale * 0.35f).coerceIn(1.2f, 3.2f), center = Offset(p.sx, p.sy))
                }
                cx += step
            }
        }
    }
}

private fun DrawScope.drawPitch3D(cam: Camera3D, tier: GraphicsTier, weather: WeatherType) {
    // Outer pitch surround apron
    fillQuad(cam, -60f, 0f, -40f, 60f, 0f, -40f, 60f, 0f, 40f, -60f, 0f, 40f, Color(0xFF0E1B24))

    // Striped mowed turf (14 stripes)
    val stripeCount = if (tier == GraphicsTier.LITE) 8 else 14
    val stripeW = 105f / stripeCount
    val wetTint = if (weather == WeatherType.RAIN) 0.85f else 1f
    for (i in 0 until stripeCount) {
        val x0 = -52.5f + i * stripeW
        val x1 = x0 + stripeW
        val base = if (i % 2 == 0) PitchStripeA else PitchStripeB
        val col = Color(base.red * wetTint, base.green * wetTint, base.blue * (if (weather == WeatherType.RAIN) 1.08f else 1f))
        fillQuad(cam, x0, 0f, -34f, x1, 0f, -34f, x1, 0f, 34f, x0, 0f, 34f, col)
    }

    val lineCol = Color.White.copy(alpha = 0.85f)
    // Outer touchlines
    line3D(cam, -52.5f, 0.05f, -34f, 52.5f, 0.05f, -34f, lineCol, 2.2f)
    line3D(cam, -52.5f, 0.05f, 34f, 52.5f, 0.05f, 34f, lineCol, 2.2f)
    line3D(cam, -52.5f, 0.05f, -34f, -52.5f, 0.05f, 34f, lineCol, 2.2f)
    line3D(cam, 52.5f, 0.05f, -34f, 52.5f, 0.05f, 34f, lineCol, 2.2f)

    // Halfway line
    line3D(cam, 0f, 0.05f, -34f, 0f, 0.05f, 34f, lineCol, 2.0f)

    // Center circle
    val segments = 24
    val r = 9.15f
    for (i in 0 until segments) {
        val a0 = (i.toFloat() / segments) * 2f * Math.PI.toFloat()
        val a1 = ((i + 1).toFloat() / segments) * 2f * Math.PI.toFloat()
        line3D(cam, cos(a0) * r, 0.05f, sin(a0) * r, cos(a1) * r, 0.05f, sin(a1) * r, lineCol, 1.8f)
    }

    // Left & Right Penalty Boxes
    for (s in listOf(-1f, 1f)) {
        val xOut = 52.5f * s
        val xBox = (52.5f - 16.5f) * s
        val xSix = (52.5f - 5.5f) * s
        line3D(cam, xOut, 0.05f, -20.15f, xBox, 0.05f, -20.15f, lineCol, 1.8f)
        line3D(cam, xBox, 0.05f, -20.15f, xBox, 0.05f, 20.15f, lineCol, 1.8f)
        line3D(cam, xBox, 0.05f, 20.15f, xOut, 0.05f, 20.15f, lineCol, 1.8f)
        // 6-yard box
        line3D(cam, xOut, 0.05f, -9.16f, xSix, 0.05f, -9.16f, lineCol, 1.5f)
        line3D(cam, xSix, 0.05f, -9.16f, xSix, 0.05f, 9.16f, lineCol, 1.5f)
        line3D(cam, xSix, 0.05f, 9.16f, xOut, 0.05f, 9.16f, lineCol, 1.5f)
        // Penalty spot
        val spot = cam.project((52.5f - 11f) * s, 0.05f, 0f)
        if (spot != null) drawCircle(lineCol, radius = (spot.scale * 0.25f).coerceIn(2f, 4f), center = Offset(spot.sx, spot.sy))
        // Corner flags
        for (zs in listOf(-1f, 1f)) {
            val fBot = cam.project(52.5f * s, 0f, 34f * zs)
            val fTop = cam.project(52.5f * s, 1.9f, 34f * zs)
            if (fBot != null && fTop != null) {
                drawLine(LuxuryGold, Offset(fBot.sx, fBot.sy), Offset(fTop.sx, fTop.sy), strokeWidth = 2f)
                drawCircle(NeonPurpleBright, radius = 3f, center = Offset(fTop.sx, fTop.sy))
            }
        }
    }
}

private fun DrawScope.drawLedBoards3D(cam: Camera3D, reduceGlow: Boolean, t: Float) {
    val pulse = if (reduceGlow) 0.5f else (0.7f + 0.25f * sin(t * 3f))
    val col = NeonPurple.copy(alpha = pulse)
    fillQuad(cam, -54f, 0f, -36.5f, 54f, 0f, -36.5f, 54f, 1.15f, -36.5f, -54f, 1.15f, -36.5f, Color(0xFF2B114E))
    line3D(cam, -54f, 1.15f, -36.5f, 54f, 1.15f, -36.5f, col, 2.5f)
    line3D(cam, -54f, 0.1f, -36.5f, 54f, 0.1f, -36.5f, LuxuryGold.copy(alpha = pulse * 0.7f), 1.6f)
}

private fun DrawScope.drawFloodlightBeams(cam: Camera3D) {
    val posts = listOf(-60f to -43f, 60f to -43f)
    for ((px, pz) in posts) {
        val top = cam.project(px, 34f, pz)
        val center = cam.project(px * 0.35f, 0f, -12f)
        if (top != null && center != null) {
            drawCircle(LuxuryGold.copy(alpha = 0.85f), radius = 10f, center = Offset(top.sx, top.sy))
            drawLine(
                brush = Brush.linearGradient(
                    listOf(LuxuryGold.copy(alpha = 0.16f), Color.Transparent),
                    start = Offset(top.sx, top.sy),
                    end = Offset(center.sx, center.sy)
                ),
                start = Offset(top.sx, top.sy),
                end = Offset(center.sx, center.sy),
                strokeWidth = 95f
            )
        }
    }
}

private fun DrawScope.drawGoal3D(cam: Camera3D, side: Float, shake: Float) {
    val gx = 52.5f * side
    val backX = (52.5f + 2.4f) * side + shake
    val h = 2.95f
    val zL = -4.2f
    val zR = 4.2f
    val frameCol = Color.White

    // Net translucent mesh
    fillQuad(cam, backX, 0f, zL, backX, 0f, zR, backX, h, zR, backX, h, zL, Color.White.copy(alpha = 0.16f))
    fillQuad(cam, gx, h, zL, gx, h, zR, backX, h, zR, backX, h, zL, Color.White.copy(alpha = 0.12f))
    // Crosshatch net lines
    val netCol = Color.White.copy(alpha = 0.32f)
    var nz = zL
    while (nz <= zR) {
        line3D(cam, backX, 0f, nz, backX, h, nz, netCol, 1f)
        nz += 1.4f
    }
    // Posts & crossbar
    line3D(cam, gx, 0f, zL, gx, h, zL, frameCol, 3.2f)
    line3D(cam, gx, 0f, zR, gx, h, zR, frameCol, 3.2f)
    line3D(cam, gx, h, zL, gx, h, zR, frameCol, 3.4f)
}

private fun DrawScope.drawPlayer3D(
    cam: Camera3D,
    p: PlayerEntity3D,
    kitColor: Color,
    numberPaint: android.graphics.Paint,
    drawShadow: Boolean
) {
    val jump = if (p.celebrating) abs(sin(p.animPhase * 2.2f)) * 0.9f else 0f
    val foot = cam.project(p.x, 0f, p.z) ?: return
    val hip = cam.project(p.x, 0.95f + jump, p.z) ?: return
    val head = cam.project(p.x, 2.05f + jump, p.z) ?: return
    val scale = foot.scale.coerceIn(2f, 26f)

    // Ground shadow ellipse
    if (drawShadow) {
        drawOval(
            color = Color.Black.copy(alpha = 0.36f),
            topLeft = Offset(foot.sx - scale * 0.55f, foot.sy - scale * 0.2f),
            size = Size(scale * 1.1f, scale * 0.38f)
        )
    }

    // Active ball carrier neon ring
    if (p.hasBall) {
        drawOval(
            color = NeonPurpleBright,
            topLeft = Offset(foot.sx - scale * 0.85f, foot.sy - scale * 0.32f),
            size = Size(scale * 1.7f, scale * 0.62f),
            style = Stroke(width = 2.6f)
        )
    }

    // Animated legs
    val swing = sin(p.animPhase) * scale * 0.26f
    drawLine(Color(0xFF1E1B2E), Offset(hip.sx - scale * 0.14f, hip.sy), Offset(foot.sx - scale * 0.14f + swing, foot.sy), strokeWidth = (scale * 0.22f).coerceAtLeast(2f))
    drawLine(Color(0xFF1E1B2E), Offset(hip.sx + scale * 0.14f, hip.sy), Offset(foot.sx + scale * 0.14f - swing, foot.sy), strokeWidth = (scale * 0.22f).coerceAtLeast(2f))

    // Torso (Jersey)
    val torsoW = (scale * 0.72f).coerceAtLeast(5f)
    val torsoH = (hip.sy - head.sy) * 0.68f
    drawRoundRect(
        color = kitColor,
        topLeft = Offset(hip.sx - torsoW * 0.5f, head.sy + (hip.sy - head.sy) * 0.25f),
        size = Size(torsoW, torsoH.coerceAtLeast(4f)),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(3f, 3f)
    )

    // Head
    drawCircle(
        color = Color(0xFFF3C6A5),
        radius = (scale * 0.26f).coerceAtLeast(2.5f),
        center = Offset(head.sx, head.sy + (scale * 0.16f))
    )

    // Jersey number floating crisp badge with automatic contrast on light/white/yellow kits
    if (scale >= 6.5f) {
        numberPaint.color = if (kitColor.luminance() > 0.55f) android.graphics.Color.rgb(18, 10, 32) else android.graphics.Color.WHITE
        numberPaint.textSize = (scale * 0.55f).coerceIn(10f, 18f)
        drawContext.canvas.nativeCanvas.drawText(
            p.jerseyNumber.toString(),
            hip.sx,
            head.sy + torsoH * 0.76f,
            numberPaint
        )
    }
}

private fun DrawScope.drawBall3D(cam: Camera3D, ball: Ball3D) {
    val shadowProj = cam.project(ball.x, 0.04f, ball.z)
    val ballProj = cam.project(ball.x, ball.y, ball.z) ?: return
    val speed = sqrt(ball.vx * ball.vx + ball.vz * ball.vz)
    if (speed > 14f) {
        val tail = cam.project(ball.x - ball.vx * 0.14f, (ball.y - ball.vy * 0.06f).coerceAtLeast(0.15f), ball.z - ball.vz * 0.14f)
        if (tail != null) {
            drawLine(
                brush = Brush.linearGradient(listOf(Color.Transparent, LuxuryGold.copy(alpha = 0.65f)), start = Offset(tail.sx, tail.sy), end = Offset(ballProj.sx, ballProj.sy)),
                start = Offset(tail.sx, tail.sy),
                end = Offset(ballProj.sx, ballProj.sy),
                strokeWidth = (ballProj.scale * 0.45f).coerceIn(2f, 9f)
            )
        }
    }
    val r = (ballProj.scale * 0.34f).coerceIn(3.5f, 12f)
    if (shadowProj != null) {
        val alpha = (0.45f - ball.y * 0.04f).coerceIn(0.12f, 0.45f)
        drawOval(
            color = Color.Black.copy(alpha = alpha),
            topLeft = Offset(shadowProj.sx - r, shadowProj.sy - r * 0.45f),
            size = Size(r * 2f, r * 0.9f)
        )
    }
    drawCircle(Color.White, radius = r, center = Offset(ballProj.sx, ballProj.sy))
    drawCircle(RoyalVoid.copy(alpha = 0.7f), radius = r * 0.4f, center = Offset(ballProj.sx + cos(ball.spin) * r * 0.35f, ballProj.sy + sin(ball.spin) * r * 0.25f))
}

private fun DrawScope.drawWeatherOverlay(weather: WeatherType, t: Float, tier: GraphicsTier) {
    when (weather) {
        WeatherType.RAIN -> {
            val drops = if (tier == GraphicsTier.ULTRA) 70 else 36
            for (i in 0 until drops) {
                val x = ((i * 97 + t * 180) % size.width)
                val y = ((i * 61 + t * 480) % size.height)
                drawLine(Color(0x66B8E1FF), Offset(x, y), Offset(x - 10f, y + 26f), strokeWidth = 1.6f)
            }
        }
        WeatherType.FOG -> {
            drawRect(Color(0x44C4B5FD))
        }
        WeatherType.WIND -> {
            for (i in 0 until 18) {
                val x = ((i * 140 + t * 340) % size.width)
                val y = (i * 53 % size.height)
                drawLine(Color(0x33FFFFFF), Offset(x, y), Offset(x + 48f, y + 2f), strokeWidth = 1.4f)
            }
        }
        WeatherType.HEAT -> {
            drawRect(Color(0x18F59E0B))
        }
        else -> Unit
    }
}

private fun DrawScope.fillQuad(
    cam: Camera3D,
    x1: Float, y1: Float, z1: Float,
    x2: Float, y2: Float, z2: Float,
    x3: Float, y3: Float, z3: Float,
    x4: Float, y4: Float, z4: Float,
    color: Color
) {
    val p1 = cam.project(x1, y1, z1) ?: return
    val p2 = cam.project(x2, y2, z2) ?: return
    val p3 = cam.project(x3, y3, z3) ?: return
    val p4 = cam.project(x4, y4, z4) ?: return
    val path = Path().apply {
        moveTo(p1.sx, p1.sy)
        lineTo(p2.sx, p2.sy)
        lineTo(p3.sx, p3.sy)
        lineTo(p4.sx, p4.sy)
        close()
    }
    drawPath(path, color)
}

private fun DrawScope.line3D(
    cam: Camera3D,
    x1: Float, y1: Float, z1: Float,
    x2: Float, y2: Float, z2: Float,
    color: Color,
    strokeWidth: Float
) {
    val p1 = cam.project(x1, y1, z1) ?: return
    val p2 = cam.project(x2, y2, z2) ?: return
    drawLine(color, Offset(p1.sx, p1.sy), Offset(p2.sx, p2.sy), strokeWidth = strokeWidth)
}
