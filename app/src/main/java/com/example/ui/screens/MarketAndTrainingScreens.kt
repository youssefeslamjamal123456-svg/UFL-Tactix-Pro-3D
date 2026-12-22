package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.UiStrings
import com.example.model.GameState
import com.example.model.Position
import com.example.ui.components.GlassCard
import com.example.ui.components.MiniStatusTag
import com.example.ui.components.PlayerCardView
import com.example.ui.theme.*
import com.example.viewmodel.GameViewModel

@Composable
fun TransferMarketScreen(
    state: GameState,
    strings: UiStrings,
    vm: GameViewModel
) {
    var query by remember { mutableStateOf("") }
    var posFilter by remember { mutableStateOf<String>("ALL") }
    var onlyShortlist by remember { mutableStateOf(false) }

    val marketPool = remember(state.players, state.userClubId, query, posFilter, onlyShortlist) {
        state.players.filter { p ->
            p.clubId != state.userClubId &&
                (query.isBlank() || p.name.contains(query, ignoreCase = true)) &&
                (posFilter == "ALL" || p.position.code == posFilter) &&
                (!onlyShortlist || p.isShortlisted)
        }.sortedByDescending { it.ovr }
    }

    Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Filter bar (2 clean rows so search input always stays wide and usable!)
        GlassCard(contentPadding = 10.dp) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MiniStatusTag(
                    if (state.activeWindowOpen) strings.transferWindowOpen else strings.transferWindowClosed,
                    if (state.activeWindowOpen) EmeraldPitch else StatusCrimson
                )
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(strings.search, fontSize = 12.sp) },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Filled.Search, null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.weight(1f).testTag("market_search_input")
                )
                FilterChip(
                    selected = onlyShortlist,
                    onClick = { onlyShortlist = !onlyShortlist },
                    label = { Text(strings.shortlist, fontSize = 11.sp) },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
            Spacer(Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("ALL", "ST", "RW", "LW", "CAM", "CM", "CDM", "CB", "GK").forEach { code ->
                    FilterChip(
                        selected = posFilter == code,
                        onClick = { posFilter = code },
                        label = { Text(if (code == "ALL") strings.filterAll else code, fontSize = 11.sp) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
        }

        // Player cards grid
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 270.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(marketPool, key = { it.id }) { p ->
                val club = state.clubs.firstOrNull { it.id == p.clubId }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    PlayerCardView(
                        player = p,
                        clubColor = Color(club?.primaryColorHex ?: 0xFFA855F7),
                        onClick = { vm.selectedPlayerForDetail.value = p },
                        trailingAction = {
                            IconButton(onClick = { vm.toggleShortlist(p.id) }) {
                                Icon(
                                    if (p.isShortlisted) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                    contentDescription = strings.shortlist,
                                    tint = if (p.isShortlisted) LuxuryGold else TextMuted,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Button(
                            onClick = { vm.negotiatingPlayer.value = p },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("negotiate_${p.id}")
                        ) {
                            Text("${strings.negotiate} • ${state.settings.language.formatMoney(p.marketValueM)}", fontSize = 11.sp, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { vm.addCompareSlot(p) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(strings.compare, fontSize = 11.sp, color = LuxuryGold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TrainingAcademyScreen(
    state: GameState,
    strings: UiStrings,
    vm: GameViewModel
) {
    var subTab by remember { mutableIntStateOf(0) }
    val titles = listOf(strings.trainingTitle, strings.academyTitle, strings.loansTitle)

    Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        TabRow(selectedTabIndex = subTab, containerColor = RoyalSurface.copy(alpha = 0.85f), contentColor = LuxuryGold) {
            titles.forEachIndexed { idx, t ->
                Tab(selected = subTab == idx, onClick = { subTab = idx }, text = { Text(t, fontWeight = FontWeight.Bold, fontSize = 12.sp) }, modifier = Modifier.heightIn(min = 48.dp))
            }
        }

        when (subTab) {
            0 -> {
                // Weekly Training Schedule & TP Allocation
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    GlassCard {
                        Text("Weekly Schedule: ${state.tactics.trainingFocus}", style = MaterialTheme.typography.titleMedium, color = LuxuryGold)
                        Spacer(Modifier.height(6.dp))
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Balanced", "Attack Finishing", "High Stamina", "Tactical Press", "Recovery").forEach { focus ->
                                FilterChip(
                                    selected = state.tactics.trainingFocus == focus,
                                    onClick = { vm.updateTactics(trainingFocus = focus) },
                                    label = { Text(focus, fontSize = 11.sp) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }
                    }
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(state.userSquad.sortedByDescending { it.trainingPoints }, key = { "tr_${it.id}" }) { p ->
                            GlassCard(contentPadding = 10.dp) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text("${p.name} (${p.position.code} ${p.ovr} → POT ${p.potential})", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                        MiniStatusTag("TP: ${p.trainingPoints} • FIT ${p.fitness}%", EmeraldPitchLight)
                                    }
                                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        listOf("PAC", "SHO", "PAS", "DRI", "DEF", "PHY").forEach { attr ->
                                            Button(
                                                onClick = { vm.spendTrainingPoint(p.id, attr) },
                                                enabled = p.trainingPoints > 0,
                                                colors = ButtonDefaults.buttonColors(containerColor = RoyalPurpleDeep),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                                modifier = Modifier.heightIn(min = 48.dp)
                                            ) {
                                                Text("+$attr", fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            1 -> {
                // Youth Academy 15–18
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 280.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.academy, key = { it.id }) { y ->
                        GlassCard(borderColor = NeonPurpleBright.copy(alpha = 0.6f)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(y.name, style = MaterialTheme.typography.titleMedium, color = LuxuryGold)
                                MiniStatusTag("${y.position.code} • ${y.age}y", StatusCyan)
                            }
                            Text("OVR ${y.ovr} • Potential ${y.potentialMin}–${y.potentialMax}", fontFamily = OutfitFontFamily, fontWeight = FontWeight.Bold, color = EmeraldPitchLight, fontSize = 13.sp)
                            Text(y.scoutNote, style = MaterialTheme.typography.bodySmall, color = TextSecondary, modifier = Modifier.padding(vertical = 4.dp))
                            Button(
                                onClick = { vm.promoteYouth(y) },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPitch),
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            ) {
                                Text(strings.promote, color = RoyalVoid, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
            2 -> {
                // Loan Watch
                val loaned = state.userSquad.filter { it.isOnLoan }
                val candidates = state.userSquad.filter { !it.isOnLoan && !it.isStarter && it.age <= 24 }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(loaned, key = { "ln_${it.id}" }) { p ->
                        GlassCard(borderColor = StatusCyan) {
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Column {
                                    Text("${p.name} @ ${p.loanClub}", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    Text("${p.loanMinutes} min • ${p.loanGoals} goals • Avg Rating ${String.format("%.1f", p.loanRating)}", style = MaterialTheme.typography.bodySmall, color = StatusCyan)
                                }
                                OutlinedButton(onClick = { vm.toggleLoan(p.id) }, modifier = Modifier.heightIn(min = 48.dp)) {
                                    Text(strings.recall, color = LuxuryGold)
                                }
                            }
                        }
                    }
                    items(candidates, key = { "lc_${it.id}" }) { p ->
                        GlassCard(contentPadding = 10.dp) {
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${p.name} (${p.age}y • OVR ${p.ovr})", color = TextPrimary)
                                Button(onClick = { vm.toggleLoan(p.id) }, colors = ButtonDefaults.buttonColors(containerColor = RoyalPurpleDeep), modifier = Modifier.heightIn(min = 48.dp)) {
                                    Text(strings.loanOut, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
