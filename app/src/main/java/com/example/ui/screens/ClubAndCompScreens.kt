package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.UiStrings
import com.example.model.GameState
import com.example.ui.components.ClubCrestCanvas
import com.example.ui.components.GlassCard
import com.example.ui.components.MiniStatusTag
import com.example.ui.theme.*
import com.example.viewmodel.GameViewModel

@Composable
fun ClubFinanceScreen(
    state: GameState,
    strings: UiStrings,
    vm: GameViewModel
) {
    val club = state.userClub
    val lang = state.settings.language
    val wageRatio = (state.totalWageK.toFloat() / club.wageCapK.coerceAtLeast(1)).coerceIn(0f, 1.25f)
    val ffpOk = state.totalWageK <= club.wageCapK
    val estFill = ((96 - (club.ticketPrice - 40) * 0.45f) + (club.fanMood - 70) * 0.25f).toInt().coerceIn(38, 100)

    LazyColumn(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                // FFP & Wage Cap
                GlassCard(modifier = Modifier.weight(1f), glow = !ffpOk, borderColor = if (ffpOk) EmeraldPitch else StatusCrimson) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(strings.financeTitle, style = MaterialTheme.typography.titleMedium, color = LuxuryGold)
                        MiniStatusTag(if (ffpOk) "FFP OK" else "FFP RISK", if (ffpOk) EmeraldPitch else StatusCrimson)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("Budget: ${lang.formatMoney(club.budgetM)}", fontFamily = OutfitFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = TextPrimary)
                    Text("Weekly Payroll: ${lang.formatWage(state.totalWageK)} / ${lang.formatWage(club.wageCapK)}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { wageRatio.coerceAtMost(1f) },
                        color = if (ffpOk) EmeraldPitch else StatusCrimson,
                        trackColor = RoyalVoid,
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text(strings.debtTitle, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                            Text(lang.formatMoney(club.debtM), fontFamily = OutfitFontFamily, fontWeight = FontWeight.Bold, color = StatusAmber, fontSize = 15.sp)
                        }
                        Button(
                            onClick = { vm.restructureDebt() },
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalPurpleDeep),
                            modifier = Modifier.heightIn(min = 48.dp).testTag("restructure_debt_btn")
                        ) {
                            Text(strings.restructureLoan, fontSize = 11.sp)
                        }
                    }
                }

                // Dynamic Tickets & Attendance
                GlassCard(modifier = Modifier.weight(1f)) {
                    Text(strings.ticketsTitle, style = MaterialTheme.typography.titleMedium, color = StatusCyan)
                    Spacer(Modifier.height(6.dp))
                    Text("${club.stadiumName} • Cap ${lang.formatInt(club.stadiumCapacity)}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Spacer(Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${strings.ticketPrice}: €${club.ticketPrice}", fontFamily = OutfitFontFamily, fontWeight = FontWeight.Bold, color = LuxuryGold)
                        Text("${strings.stadiumFill}: $estFill%", fontFamily = OutfitFontFamily, fontWeight = FontWeight.Bold, color = EmeraldPitchLight)
                    }
                    Slider(
                        value = club.ticketPrice.toFloat(),
                        onValueChange = { vm.updateTicketPrice(it.toInt()) },
                        valueRange = 15f..150f,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("${strings.seasonTickets}: ${lang.formatInt(club.seasonTicketsSold)}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    val matchdayRev = (club.ticketPrice * club.stadiumCapacity * (estFill / 100.0)) / 1_000_000.0
                    Text("Est. Matchday Revenue: ${lang.formatMoney(matchdayRev)}", fontFamily = OutfitFontFamily, fontWeight = FontWeight.Bold, color = NeonPurpleBright, fontSize = 12.sp)
                }
            }
        }

        // Sponsor Auctions
        item {
            GlassCard {
                Text(strings.sponsorsTitle, style = MaterialTheme.typography.titleMedium, color = LuxuryGold)
                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (sp in state.sponsors) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(RoyalVoid.copy(alpha = 0.5f))
                                .border(0.8.dp, if (sp.signed) EmeraldPitch else RoyalCardBorder, RoundedCornerShape(10.dp))
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${sp.slot} — ${sp.brandName}", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Text("${lang.formatMoney(sp.valuePerSeasonM)}/season • ${sp.bonusClause}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            if (sp.signed) {
                                MiniStatusTag("ACTIVE", EmeraldPitch)
                            } else {
                                Button(
                                    onClick = { vm.signSponsor(sp.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text(strings.acceptSponsor, fontSize = 11.sp)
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
fun CompetitionsScreen(
    state: GameState,
    strings: UiStrings,
    vm: GameViewModel
) {
    var subTab by remember { mutableIntStateOf(0) }
    val titles = listOf(strings.leagueTable, strings.championsCup, strings.fixtures)

    Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TabRow(
                selectedTabIndex = subTab,
                containerColor = RoyalSurface.copy(alpha = 0.85f),
                contentColor = LuxuryGold,
                modifier = Modifier.weight(1f).clip(RoundedCornerShape(12.dp))
            ) {
                titles.forEachIndexed { idx, t ->
                    Tab(selected = subTab == idx, onClick = { subTab = idx }, text = { Text(t, fontWeight = FontWeight.Bold, fontSize = 12.sp) }, modifier = Modifier.heightIn(min = 48.dp))
                }
            }
            Button(
                onClick = { vm.simulateRound() },
                colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                modifier = Modifier.heightIn(min = 48.dp).testTag("sim_round_btn")
            ) {
                Icon(Icons.Filled.FastForward, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(strings.simRound, fontSize = 12.sp)
            }
        }

        when (subTab) {
            0 -> {
                val sorted = state.clubs.sortedWith(compareByDescending<com.example.model.Club> { it.points }.thenByDescending { it.goalDiff }.thenByDescending { it.h2hBonus })
                GlassCard(modifier = Modifier.fillMaxSize(), contentPadding = 10.dp) {
                    Row(modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
                        Text("#", Modifier.width(28.dp), color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text("Club", Modifier.weight(1f), color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text("League", Modifier.width(104.dp), color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text("P", Modifier.width(28.dp), color = TextMuted, fontSize = 11.sp)
                        Text("W", Modifier.width(28.dp), color = TextMuted, fontSize = 11.sp)
                        Text("D", Modifier.width(28.dp), color = TextMuted, fontSize = 11.sp)
                        Text("L", Modifier.width(28.dp), color = TextMuted, fontSize = 11.sp)
                        Text("GD", Modifier.width(34.dp), color = TextMuted, fontSize = 11.sp)
                        Text("PTS", Modifier.width(36.dp), color = LuxuryGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        itemsIndexed(sorted, key = { _, c -> c.id }) { idx, club ->
                            val isUser = club.id == state.userClubId
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isUser) NeonPurple.copy(alpha = 0.25f) else RoyalVoid.copy(alpha = 0.35f))
                                    .padding(horizontal = 6.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${idx + 1}", Modifier.width(28.dp), fontFamily = OutfitFontFamily, fontWeight = FontWeight.Bold, color = if (idx < 4) EmeraldPitch else TextPrimary, fontSize = 12.sp)
                                Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    ClubCrestCanvas(club, size = 24.dp)
                                    Text(club.name, color = TextPrimary, fontWeight = if (isUser) FontWeight.Bold else FontWeight.Normal, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Text(club.leagueName, Modifier.width(104.dp), color = TextSecondary, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${club.played}", Modifier.width(28.dp), fontFamily = OutfitFontFamily, fontSize = 12.sp, color = TextPrimary)
                                Text("${club.won}", Modifier.width(28.dp), fontFamily = OutfitFontFamily, fontSize = 12.sp, color = EmeraldPitchLight)
                                Text("${club.drawn}", Modifier.width(28.dp), fontFamily = OutfitFontFamily, fontSize = 12.sp, color = TextSecondary)
                                Text("${club.lost}", Modifier.width(28.dp), fontFamily = OutfitFontFamily, fontSize = 12.sp, color = StatusCrimson)
                                Text("${if (club.goalDiff > 0) "+" else ""}${club.goalDiff}", Modifier.width(34.dp), fontFamily = OutfitFontFamily, fontSize = 12.sp, color = TextPrimary)
                                Text("${club.points}", Modifier.width(36.dp), fontFamily = OutfitFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = LuxuryGold)
                            }
                        }
                    }
                }
            }
            1 -> {
                // UEFA Champions League Bracket Overview
                GlassCard(glow = true, modifier = Modifier.fillMaxSize()) {
                    Text("UEFA Champions League — Knockout Stage (${state.uclStage})", style = MaterialTheme.typography.titleMedium, color = LuxuryGold)
                    Text("Includes Two-Legged Aggregate, Extra Time & Live Penalty Shootouts", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Spacer(Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        BracketCard("QF Leg 1", "Real Madrid vs Al Ahly", "Night • Live 3D", Modifier.width(180.dp))
                        BracketCard("QF Leg 2", "Real Madrid vs Manchester City", "Rain • Aggregate", Modifier.width(180.dp))
                        BracketCard("Semi-Final", "Liverpool vs Real Madrid", "Fog • Extra Time", Modifier.width(180.dp))
                        BracketCard("Grand Final", "Real Madrid vs Arsenal", "Gold Trophy + Penalties", Modifier.width(180.dp))
                    }
                }
            }
            2 -> {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.fixtures, key = { it.id }) { fix ->
                        val home = state.clubs.firstOrNull { it.id == fix.homeClubId }
                        val away = state.clubs.firstOrNull { it.id == fix.awayClubId }
                        GlassCard(contentPadding = 10.dp) {
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                MiniStatusTag("W${fix.week} • ${fix.competition}", if (fix.played) EmeraldPitch else NeonPurpleBright)
                                Text("${home?.name ?: fix.homeClubId}  ${if (fix.played) "${fix.homeGoals} - ${fix.awayGoals}" else "vs"}  ${away?.name ?: fix.awayClubId}", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                MiniStatusTag(fix.weather.name, StatusCyan)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BracketCard(stage: String, match: String, meta: String, modifier: Modifier) {
    GlassCard(modifier = modifier, borderColor = LuxuryGold.copy(alpha = 0.5f), contentPadding = 12.dp) {
        MiniStatusTag(stage, LuxuryGold)
        Spacer(Modifier.height(6.dp))
        Text(match, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
        Text(meta, style = MaterialTheme.typography.bodySmall, color = NeonPurpleBright)
    }
}
