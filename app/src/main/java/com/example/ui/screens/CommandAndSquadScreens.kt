package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.luminance
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.NavTab
import com.example.core.UiStrings
import com.example.model.CornerZone
import com.example.model.GameState
import com.example.model.Player
import com.example.model.RegistrationList
import com.example.ui.components.ClubCrestCanvas
import com.example.ui.components.GlassCard
import com.example.ui.components.MiniStatusTag
import com.example.ui.components.PlayerCardView
import com.example.ui.theme.*
import com.example.viewmodel.GameViewModel

@Composable
fun CommandScreen(
    state: GameState,
    strings: UiStrings,
    vm: GameViewModel
) {
    val club = state.userClub
    val nextFix = state.nextFixture
    val opp = nextFix?.let { fix ->
        val oppId = if (fix.homeClubId == club.id) fix.awayClubId else fix.homeClubId
        state.clubs.firstOrNull { it.id == oppId }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Hero Banner with generated stadium artwork
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.2.dp, NeonPurple.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_stadium_hero),
                    contentDescription = "Stadium Hero",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(RoyalVoid.copy(alpha = 0.90f), RoyalVoid.copy(alpha = 0.45f), Color.Transparent)
                            )
                        )
                )
                Row(
                    modifier = Modifier.fillMaxSize().padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                        MiniStatusTag(nextFix?.competition ?: "UEFA Champions League", LuxuryGold)
                        Text(
                            text = "${club.name} vs ${opp?.name ?: "Barcelona"}",
                            style = MaterialTheme.typography.headlineLarge,
                            color = TextPrimary
                        )
                        Text(
                            text = "${nextFix?.stage ?: "Matchday"} • ${club.stadiumName} • ${nextFix?.weather?.name ?: "NIGHT"}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 4.dp)) {
                            Button(
                                onClick = { vm.openPreMatchBriefing() },
                                colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                                modifier = Modifier.heightIn(min = 48.dp).testTag("cmd_play_match_btn")
                            ) {
                                Icon(Icons.Filled.PlayArrow, null)
                                Spacer(Modifier.width(4.dp))
                                Text(strings.playMatch, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { vm.selectTab(NavTab.SQUAD) },
                                modifier = Modifier.heightIn(min = 48.dp).testTag("cmd_open_squad_btn")
                            ) {
                                Text(strings.navLabels[NavTab.SQUAD] ?: "Squad", color = LuxuryGold)
                            }
                        }
                    }
                    if (opp != null) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            ClubCrestCanvas(club, size = 56.dp)
                            Text("VS", fontFamily = OutfitFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = LuxuryGold)
                            ClubCrestCanvas(opp, size = 56.dp)
                        }
                    }
                }
            }
        }

        // 4 KPI Quick Cards
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DashboardKpi("Fan Mood", "${club.fanMood}%", EmeraldPitch, Icons.Filled.Favorite, Modifier.weight(1f))
                DashboardKpi("Board Trust", "${club.boardConfidence}%", NeonPurpleBright, Icons.Filled.VerifiedUser, Modifier.weight(1f))
                DashboardKpi("Job Security", "${state.manager.jobSecurity}%", LuxuryGold, Icons.Filled.WorkspacePremium, Modifier.weight(1f))
                DashboardKpi("Wage Cap", "${state.totalWageK}/${club.wageCapK}K", if (state.totalWageK <= club.wageCapK) StatusCyan else StatusCrimson, Icons.Filled.Payments, Modifier.weight(1f))
            }
        }

        // Split row: Top 3 Stars + Last Match / Dressing Room Pulse
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                GlassCard(modifier = Modifier.weight(1.3f)) {
                    Text("Key Superstars", style = MaterialTheme.typography.titleMedium, color = LuxuryGold)
                    Spacer(Modifier.height(8.dp))
                    val stars = state.userSquad.sortedByDescending { it.ovr }.take(3)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (p in stars) {
                            PlayerCardView(
                                player = p,
                                clubColor = Color(club.primaryColorHex),
                                onClick = { vm.selectedPlayerForDetail.value = p }
                            )
                        }
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    GlassCard(glow = state.lastMatchSummary != null) {
                        Text("Recent Match", style = MaterialTheme.typography.titleMedium, color = NeonPurpleBright)
                        Spacer(Modifier.height(6.dp))
                        val last = state.lastMatchSummary
                        if (last != null) {
                            Text("${last.homeName} ${last.homeGoals} - ${last.awayGoals} ${last.awayName}", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text("MOTM: ${last.motmName} (${String.format("%.1f", last.motmRating)})", style = MaterialTheme.typography.bodySmall, color = LuxuryGold)
                            Text("Possession ${last.possessionHome}% • xG ${String.format("%.2f", last.xgHome)}-${String.format("%.2f", last.xgAway)}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        } else {
                            Text("Ready for opening 3D kickoff! Weather: ${nextFix?.weather?.name ?: "NIGHT"}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }
                    }
                    GlassCard {
                        Text(strings.dressingRoom, style = MaterialTheme.typography.titleMedium, color = StatusCyan)
                        Spacer(Modifier.height(6.dp))
                        for (cl in state.cliques) {
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${cl.groupA} ↔ ${cl.groupB}", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                                Text("${cl.harmony}%", fontFamily = OutfitFontFamily, fontWeight = FontWeight.Bold, color = if (cl.harmony >= 80) EmeraldPitch else StatusAmber, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardKpi(label: String, value: String, tint: Color, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier) {
    GlassCard(modifier = modifier, borderColor = tint.copy(alpha = 0.5f), contentPadding = 12.dp) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(tint.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp))
            }
            Column {
                Text(label, style = MaterialTheme.typography.bodySmall, color = TextMuted, maxLines = 1)
                Text(value, fontFamily = OutfitFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = TextPrimary)
            }
        }
    }
}

@Composable
fun SquadAndTacticsScreen(
    state: GameState,
    strings: UiStrings,
    vm: GameViewModel
) {
    var subTab by remember { mutableIntStateOf(0) }
    val subTabs = listOf(strings.startingXi, strings.tactics, strings.setPieces, strings.registration, strings.scouting, strings.staff)
    val clubColor = Color(state.userClub.primaryColorHex)

    Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Sub-tab selector row
        ScrollableTabRow(
            selectedTabIndex = subTab,
            containerColor = RoyalSurface.copy(alpha = 0.8f),
            contentColor = LuxuryGold,
            edgePadding = 4.dp,
            modifier = Modifier.clip(RoundedCornerShape(12.dp))
        ) {
            subTabs.forEachIndexed { idx, title ->
                Tab(
                    selected = subTab == idx,
                    onClick = { subTab = idx },
                    text = { Text(title, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = if (subTab == idx) LuxuryGold else TextSecondary) },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
        }

        when (subTab) {
            0 -> {
                Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Left: Tactical 3D-tilted Formation Board
                    GlassCard(modifier = Modifier.weight(0.95f).fillMaxHeight(), contentPadding = 8.dp) {
                        Text("${strings.formation}: ${state.tactics.formation} (${state.teamOvr} OVR)", style = MaterialTheme.typography.titleSmall, color = LuxuryGold)
                        Spacer(Modifier.height(6.dp))
                        FormationPitchPreview(
                            starters = state.userSquad.filter { it.isStarter }.take(11),
                            formation = state.tactics.formation,
                            clubColor = clubColor,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    // Right: Full Squad Cards Grid
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 230.dp),
                        modifier = Modifier.weight(1.45f).fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(state.userSquad.sortedByDescending { (if (it.isStarter) 100 else 0) + it.ovr }, key = { it.id }) { p ->
                            PlayerCardView(
                                player = p,
                                clubColor = clubColor,
                                onClick = { vm.selectedPlayerForDetail.value = p },
                                trailingAction = {
                                    IconButton(onClick = { vm.toggleStarter(p.id) }) {
                                        Icon(
                                            if (p.isStarter) Icons.Filled.CheckCircle else Icons.Filled.AddCircleOutline,
                                            contentDescription = "Toggle starter",
                                            tint = if (p.isStarter) EmeraldPitch else TextMuted,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            )
                        }
                    }
                }
            }
            1 -> {
                // Smart Tactics & Conditional Match-State Plans
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
                    item {
                        GlassCard {
                            Text(strings.formation, style = MaterialTheme.typography.titleMedium, color = LuxuryGold)
                            Spacer(Modifier.height(6.dp))
                            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("4-3-3", "4-2-3-1", "3-5-2", "4-4-2", "5-3-2").forEach { f ->
                                    FilterChip(
                                        selected = state.tactics.formation == f,
                                        onClick = { vm.updateTactics(formation = f) },
                                        label = { Text(f) },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(strings.mentality, style = MaterialTheme.typography.titleSmall, color = NeonPurpleBright)
                            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Ultra Attack", "Attacking", "Balanced", "Counter", "Low Block").forEach { m ->
                                    FilterChip(
                                        selected = state.tactics.mentality == m,
                                        onClick = { vm.updateTactics(mentality = m) },
                                        label = { Text(m, fontSize = 11.sp) },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    )
                                }
                            }
                        }
                    }
                    item {
                        GlassCard(glow = true) {
                            Text(strings.autoTactics, style = MaterialTheme.typography.titleMedium, color = NeonPurpleBright)
                            Spacer(Modifier.height(8.dp))
                            AutoRuleRow(strings.trailing70, state.tactics.trailing70Plan, listOf("All-Out Attack (3-4-3)", "Long Ball Targetman", "High Overload 4-2-4")) {
                                vm.updateTactics(trailing70 = it)
                            }
                            AutoRuleRow(strings.leading2, state.tactics.leading2Plan, listOf("Control & Low Block (5-4-1)", "Slow Possession", "Fresh Counter")) {
                                vm.updateTactics(leading2 = it)
                            }
                            AutoRuleRow(strings.redCardPlan, state.tactics.redCardPlan, listOf("Compact 4-4-1 Counter", "Back 5 Shield (5-3-1)")) {
                                vm.updateTactics(redCard = it)
                            }
                        }
                    }
                }
            }
            2 -> {
                // Set-Piece Designer
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(strings.setPieces, style = MaterialTheme.typography.titleMedium, color = LuxuryGold)
                    Spacer(Modifier.height(10.dp))
                    Text(strings.cornersTarget, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 6.dp)) {
                        listOf(
                            CornerZone.NEAR_POST to strings.nearPost,
                            CornerZone.FAR_POST to strings.farPost,
                            CornerZone.EDGE_OF_BOX to strings.edgeBox
                        ).forEach { (zone, lbl) ->
                            FilterChip(
                                selected = state.tactics.cornerZone == zone,
                                onClick = { vm.updateTactics(cornerZone = zone) },
                                label = { Text(lbl) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("${strings.wallCount}: ${state.tactics.wallCount}", color = TextPrimary)
                        Slider(
                            value = state.tactics.wallCount.toFloat(),
                            onValueChange = { vm.updateTactics(wallCount = it.toInt()) },
                            valueRange = 2f..6f,
                            steps = 3,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text(strings.gkRush, color = TextPrimary)
                        Switch(checked = state.tactics.gkRush, onCheckedChange = { vm.updateTactics(gkRush = it) })
                    }
                }
            }
            3 -> {
                // Official Squad Registration (Domestic, UCL, List B Youth, Injury Slot)
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.userSquad, key = { "reg_${it.id}" }) { p ->
                        GlassCard(contentPadding = 10.dp) {
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${p.name} (${p.position.code} ${p.ovr})", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    Text("Age ${p.age} • ${if (p.injuredWeeks > 0) "Long-term Injury Slot" else "Eligible"}", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    FilterChip(selected = p.regDomestic, onClick = { vm.toggleRegistration(p.id, RegistrationList.DOMESTIC) }, label = { Text("League", fontSize = 10.sp) }, modifier = Modifier.heightIn(min = 48.dp))
                                    FilterChip(selected = p.regContinental, onClick = { vm.toggleRegistration(p.id, RegistrationList.CONTINENTAL) }, label = { Text("UCL", fontSize = 10.sp) }, modifier = Modifier.heightIn(min = 48.dp))
                                    FilterChip(selected = p.regListB, onClick = { vm.toggleRegistration(p.id, RegistrationList.LIST_B_YOUTH) }, label = { Text("List B", fontSize = 10.sp) }, modifier = Modifier.heightIn(min = 48.dp))
                                }
                            }
                        }
                    }
                }
            }
            4 -> {
                // Opponent Scouting Report
                val next = state.nextFixture
                val opp = state.clubs.firstOrNull { it.id != state.userClubId && (it.id == next?.awayClubId || it.id == next?.homeClubId) } ?: state.clubs.last()
                GlassCard(glow = true, modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ClubCrestCanvas(opp, size = 50.dp)
                        Column {
                            Text("Scouting Brief: ${opp.name}", style = MaterialTheme.typography.headlineMedium, color = LuxuryGold)
                            Text("OVR ${opp.ovr} • ${opp.leagueName} • Stadium ${opp.stadiumName}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("• Tactical Weakness: Vulnerable behind high fullbacks on quick vertical switches.", color = EmeraldPitchLight)
                    Text("• Fatigue Index: 74% — Press intensely after minute 60 to force turnovers.", color = StatusAmber)
                    Text("• Weather Impact (${next?.weather?.name}): ${if (next?.weather?.name == "RAIN") "Wet turf slows short passes & increases slips." else "Normal ball friction expected."}", color = StatusCyan)
                }
            }
            5 -> {
                // Coaching Staff
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.staff, key = { it.id }) { st ->
                        GlassCard(contentPadding = 12.dp) {
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${st.roleKey} — ${st.name}", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    Text("Lv.${st.level} • ${st.boostLabel}", style = MaterialTheme.typography.bodySmall, color = EmeraldPitchLight)
                                }
                                Button(
                                    onClick = { vm.upgradeStaff(st.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text("Upgrade (${state.settings.language.formatMoney(st.upgradeCostM)})", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AutoRuleRow(title: String, selected: String, options: List<String>, onPick: (String) -> Unit) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(title, style = MaterialTheme.typography.labelLarge, color = TextSecondary)
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            options.forEach { opt ->
                FilterChip(
                    selected = selected == opt,
                    onClick = { onPick(opt) },
                    label = { Text(opt, fontSize = 10.sp) },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
        }
    }
}

@Composable
private fun FormationPitchPreview(
    starters: List<Player>,
    formation: String,
    clubColor: Color,
    modifier: Modifier = Modifier
) {
    val coords = when (formation) {
        "4-2-3-1" -> listOf(
            0.5f to 0.88f,
            0.16f to 0.72f, 0.39f to 0.74f, 0.61f to 0.74f, 0.84f to 0.72f,
            0.35f to 0.56f, 0.65f to 0.56f,
            0.18f to 0.36f, 0.50f to 0.36f, 0.82f to 0.36f,
            0.50f to 0.16f
        )
        "3-5-2" -> listOf(
            0.5f to 0.88f,
            0.25f to 0.73f, 0.50f to 0.75f, 0.75f to 0.73f,
            0.12f to 0.48f, 0.33f to 0.52f, 0.50f to 0.44f, 0.67f to 0.52f, 0.88f to 0.48f,
            0.36f to 0.18f, 0.64f to 0.18f
        )
        "4-4-2" -> listOf(
            0.5f to 0.88f,
            0.16f to 0.71f, 0.39f to 0.73f, 0.61f to 0.73f, 0.84f to 0.71f,
            0.16f to 0.46f, 0.39f to 0.49f, 0.61f to 0.49f, 0.84f to 0.46f,
            0.36f to 0.18f, 0.64f to 0.18f
        )
        "5-3-2" -> listOf(
            0.5f to 0.88f,
            0.12f to 0.68f, 0.31f to 0.74f, 0.50f to 0.76f, 0.69f to 0.74f, 0.88f to 0.68f,
            0.28f to 0.48f, 0.50f to 0.52f, 0.72f to 0.48f,
            0.36f to 0.19f, 0.64f to 0.19f
        )
        else -> listOf( // 4-3-3
            0.5f to 0.88f,
            0.18f to 0.70f, 0.39f to 0.73f, 0.61f to 0.73f, 0.82f to 0.70f,
            0.26f to 0.48f, 0.50f to 0.54f, 0.74f to 0.48f,
            0.20f to 0.22f, 0.50f to 0.16f, 0.80f to 0.22f
        )
    }
    val kitNumColor = if (clubColor.luminance() > 0.55f) RoyalVoid else TextPrimary
    Box(modifier = modifier.clip(RoundedCornerShape(12.dp))) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(Brush.verticalGradient(listOf(PitchStripeA, PitchStripeB, PitchStripeA)))
            val lineCol = Color.White.copy(alpha = 0.55f)
            drawRect(lineCol, style = androidx.compose.ui.graphics.drawscope.Stroke(2f))
            drawLine(lineCol, Offset(0f, size.height * 0.5f), Offset(size.width, size.height * 0.5f), 2f)
            drawCircle(lineCol, radius = size.minDimension * 0.14f, center = Offset(size.width * 0.5f, size.height * 0.5f), style = androidx.compose.ui.graphics.drawscope.Stroke(2f))
        }
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            starters.forEachIndexed { idx, p ->
                val (nx, ny) = coords.getOrElse(idx) { 0.5f to 0.5f }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.offset(x = maxWidth * nx - 20.dp, y = maxHeight * ny - 16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(if (idx == 0) EmeraldPitch else clubColor)
                            .border(1.5.dp, LuxuryGold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(p.jerseyNumber.toString(), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (idx == 0) RoyalVoid else kitNumColor)
                    }
                    Text(
                        text = p.name.split(" ").last(),
                        fontSize = 8.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.background(RoyalVoid.copy(alpha = 0.72f), RoundedCornerShape(4.dp)).padding(horizontal = 3.dp)
                    )
                }
            }
        }
    }
}
