package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.UiStrings
import com.example.engine.LiveMatchState
import com.example.engine.Stadium3DCanvas
import com.example.model.CameraMode
import com.example.model.GameSettings
import com.example.model.TacticalShout
import com.example.ui.components.GlassCard
import com.example.ui.components.MiniStatusTag
import com.example.ui.theme.*
import com.example.viewmodel.GameViewModel
import kotlinx.coroutines.delay

@Composable
fun LiveMatchScreen(
    match: LiveMatchState,
    settings: GameSettings,
    strings: UiStrings,
    vm: GameViewModel
) {
    // High-FPS match loop driven by user's FPS Cap (60 / 120 / 144 Hz)
    LaunchedEffect(match.fixture.id) {
        val frameMs = when (settings.fpsCap) {
            144 -> 12L
            120 -> 14L
            else -> 18L
        }
        var lastTime = System.nanoTime()
        while (true) {
            val now = System.nanoTime()
            val dt = ((now - lastTime) / 1_000_000_000f).coerceIn(0.004f, 0.05f)
            lastTime = now
            vm.tickLiveMatch(dt)
            delay(frameMs)
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(RoyalVoid)) {
        // FULLSCREEN 3D STADIUM CANVAS
        Stadium3DCanvas(
            matchState = match,
            graphicsTier = settings.graphicsTier,
            reduceThermalGlow = settings.reduceThermalGlow,
            modifier = Modifier.fillMaxSize()
        )

        // TOP BROADCAST SCOREBOARD, CAMERAS & STATS (2-tier anti-overflow layout)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Scorebug
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xDD110824),
                    border = BorderStroke(1.2.dp, NeonPurpleBright.copy(alpha = 0.8f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(match.homeClub.shortCode, fontFamily = OutfitFontFamily, fontWeight = FontWeight.ExtraBold, color = TextPrimary, fontSize = 14.sp)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Brush.horizontalGradient(listOf(RoyalPurpleDeep, NeonPurple)))
                                .padding(horizontal = 10.dp, vertical = 2.dp)
                        ) {
                            Text("${match.homeGoals} - ${match.awayGoals}", fontFamily = OutfitFontFamily, fontWeight = FontWeight.ExtraBold, color = LuxuryGold, fontSize = 17.sp)
                        }
                        Text(match.awayClub.shortCode, fontFamily = OutfitFontFamily, fontWeight = FontWeight.ExtraBold, color = TextPrimary, fontSize = 14.sp)
                        VerticalDivider(modifier = Modifier.height(18.dp), color = RoyalCardBorder)
                        Text("${match.minute}'", fontFamily = OutfitFontFamily, fontWeight = FontWeight.ExtraBold, color = EmeraldPitchLight, fontSize = 14.sp)
                        MiniStatusTag(match.weather.name, StatusCyan)
                        MiniStatusTag("${settings.fpsCap}Hz", LuxuryGold)
                    }
                }

                // Camera Angle Selector (scrollable)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CameraChip(strings.camBroadcast, match.cameraMode == CameraMode.BROADCAST) { vm.setCameraMode(CameraMode.BROADCAST) }
                    CameraChip(strings.camTactical, match.cameraMode == CameraMode.TACTICAL_3D) { vm.setCameraMode(CameraMode.TACTICAL_3D) }
                    CameraChip(strings.camGoal, match.cameraMode == CameraMode.GOAL_CAM) { vm.setCameraMode(CameraMode.GOAL_CAM) }
                    CameraChip(strings.camReplay, match.cameraMode == CameraMode.SLOW_MO_REPLAY) { vm.setCameraMode(CameraMode.SLOW_MO_REPLAY) }
                }
            }

            // Sleek Compact Live Stats Strip
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xBA110824),
                border = BorderStroke(0.6.dp, RoyalCardBorder.copy(alpha = 0.6f))
            ) {
                Row(
                    modifier = Modifier
                        .padding(horizontal = 12.dp, vertical = 3.dp)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    LiveStatPill(strings.possession, "${match.possessionHomePct}%")
                    LiveStatPill(strings.shots, "${match.shotsHome}-${match.shotsAway}")
                    LiveStatPill(strings.onTarget, "${match.onTargetHome}-${match.onTargetAway}")
                    LiveStatPill("xG", "${String.format("%.2f", match.xgHome)}-${String.format("%.2f", match.xgAway)}")
                    LiveStatPill(strings.corners, "${match.cornersHome}-${match.cornersAway}")
                    LiveStatPill(strings.fouls, "${match.foulsHome}-${match.foulsAway}")
                    LiveStatPill(strings.cards, "${match.yellowHome}-${match.yellowAway}")
                }
            }
        }

        // GOAL BANNER CELEBRATION
        AnimatedVisibility(
            visible = match.goalBannerText.isNotBlank(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0xEE2B1056),
                border = BorderStroke(2.dp, LuxuryGold),
                shadowElevation = 18.dp
            ) {
                Text(
                    text = match.goalBannerText,
                    style = MaterialTheme.typography.headlineLarge,
                    color = LuxuryGold,
                    modifier = Modifier.padding(horizontal = 28.dp, vertical = 14.dp)
                )
            }
        }

        // BOTTOM LIVE CONTROLS, SHOUTS, SUBS & COMMENTARY
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Live Localized Commentary Ticker
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xD80D071A),
                border = BorderStroke(0.8.dp, NeonPurple.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.GraphicEq, null, tint = LuxuryGold, modifier = Modifier.size(16.dp))
                    Text(
                        text = match.commentary.firstOrNull().orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (match.autoTacticTriggered.isNotBlank()) {
                        MiniStatusTag("AUTO: ${match.autoTacticTriggered}", EmeraldPitch)
                    }
                }
            }

            // Speed, Pause, Shouts, Sub & Exit Bar
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                // Speed & Pause
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(
                        onClick = { vm.toggleMatchPause() },
                        colors = ButtonDefaults.buttonColors(containerColor = if (match.isPaused) EmeraldPitch else RoyalPurpleDeep),
                        modifier = Modifier.heightIn(min = 48.dp).testTag("match_pause_btn")
                    ) {
                        Icon(if (match.isPaused) Icons.Filled.PlayArrow else Icons.Filled.Pause, null)
                    }
                    listOf(1, 2, 4).forEach { spd ->
                        FilterChip(
                            selected = match.speedMultiplier == spd,
                            onClick = { vm.setMatchSpeed(spd) },
                            label = { Text("${spd}x", fontWeight = FontWeight.Bold) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }

                // Tactical Shouts (horizontally scrollable so never crushed on phones)
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 6.dp)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(
                        TacticalShout.ATTACK to strings.shoutAttack,
                        TacticalShout.PRESS to strings.shoutPress,
                        TacticalShout.POSSESSION to strings.shoutKeep,
                        TacticalShout.DEFEND to strings.shoutDefend,
                        TacticalShout.WINGS to strings.shoutWings
                    ).forEach { (sh, lbl) ->
                        FilterChip(
                            selected = match.activeShout == sh,
                            onClick = { vm.triggerShout(sh) },
                            label = { Text(lbl, fontSize = 10.sp) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }

                // Quick Sub + Early Finish
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(
                        onClick = { vm.makeQuickSub() },
                        enabled = match.subsRemaining > 0,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPitchDark),
                        modifier = Modifier.heightIn(min = 48.dp).testTag("match_sub_btn")
                    ) {
                        Text("SUB (${match.subsRemaining})", fontSize = 11.sp, color = EmeraldPitchLight)
                    }
                    OutlinedButton(
                        onClick = { vm.finishAndCloseMatch() },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("match_exit_btn")
                    ) {
                        Text("Finish", fontSize = 11.sp, color = LuxuryGold)
                    }
                }
            }
        }

        // HALFTIME TEAM TALK MODAL
        if (match.isHalfTimeModalOpen) {
            Box(modifier = Modifier.fillMaxSize().background(Color(0xBB090512)), contentAlignment = Alignment.Center) {
                GlassCard(glow = true, borderColor = LuxuryGold, modifier = Modifier.widthIn(max = 520.dp)) {
                    Text(strings.halftimeTitle, style = MaterialTheme.typography.headlineMedium, color = LuxuryGold)
                    Text("${match.homeClub.name} ${match.homeGoals} - ${match.awayGoals} ${match.awayClub.name} (45')", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { vm.applyHalftimeTalk(1.22f, "Fire Them Up! (+Attack)") }, modifier = Modifier.weight(1f).heightIn(min = 48.dp), colors = ButtonDefaults.buttonColors(containerColor = NeonPurple)) {
                            Text("Fire Up!", fontSize = 11.sp)
                        }
                        Button(onClick = { vm.applyHalftimeTalk(1.12f, "Stay Focused (+Control)") }, modifier = Modifier.weight(1f).heightIn(min = 48.dp), colors = ButtonDefaults.buttonColors(containerColor = EmeraldPitchDark)) {
                            Text("Calm Focus", fontSize = 11.sp)
                        }
                        Button(onClick = { vm.applyHalftimeTalk(1.18f, "Demand Better (+Press)") }, modifier = Modifier.weight(1f).heightIn(min = 48.dp), colors = ButtonDefaults.buttonColors(containerColor = StatusAmber)) {
                            Text("Demand More", color = RoyalVoid, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // FULL TIME RATINGS & MOTM MODAL (hidden while watching Slow-Mo Replay!)
        if (match.isFinished && !match.isReplayingGoal) {
            val summary = match.toSummary()
            Box(modifier = Modifier.fillMaxSize().background(Color(0xCC090512)), contentAlignment = Alignment.Center) {
                GlassCard(glow = true, borderColor = LuxuryGold, modifier = Modifier.widthIn(max = 560.dp)) {
                    Text(strings.fullTimeTitle, style = MaterialTheme.typography.headlineMedium, color = LuxuryGold)
                    Text(
                        "${summary.homeName}  ${summary.homeGoals} - ${summary.awayGoals}  ${summary.awayName}" +
                            if (summary.penHome != null) " (PEN ${summary.penHome}-${summary.penAway})" else "",
                        style = MaterialTheme.typography.headlineLarge,
                        color = TextPrimary
                    )
                    Spacer(Modifier.height(6.dp))
                    MiniStatusTag("${strings.motmLabel}: ${summary.motmName} (${String.format("%.1f", summary.motmRating)})", LuxuryGold)
                    Spacer(Modifier.height(8.dp))
                    Text("Possession ${summary.possessionHome}% • Shots ${summary.shotsHome}-${summary.shotsAway} • xG ${String.format("%.2f", summary.xgHome)}-${String.format("%.2f", summary.xgAway)}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = { vm.setCameraMode(CameraMode.SLOW_MO_REPLAY) }, modifier = Modifier.heightIn(min = 48.dp)) {
                            Text(strings.replayGoal, color = NeonPurpleBright)
                        }
                        Button(
                            onClick = { vm.finishAndCloseMatch() },
                            colors = ButtonDefaults.buttonColors(containerColor = LuxuryGold),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("ft_continue_btn")
                        ) {
                            Text(strings.confirm, color = RoyalVoid, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveStatPill(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 9.sp, color = TextMuted)
        Text(value, fontFamily = OutfitFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = TextPrimary)
    }
}

@Composable
private fun CameraChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, fontSize = 10.sp) },
        modifier = Modifier.heightIn(min = 48.dp)
    )
}
