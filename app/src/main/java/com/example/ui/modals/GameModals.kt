package com.example.ui.modals

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.UiStrings
import com.example.model.GameState
import com.example.model.Player
import com.example.model.PlayerContract
import com.example.ui.components.ClubCrestCanvas
import com.example.ui.components.GlassCard
import com.example.ui.components.MiniStatusTag
import com.example.ui.components.PlayerJerseyAvatar
import com.example.ui.components.StatChip
import com.example.ui.theme.*
import com.example.viewmodel.GameViewModel

@Composable
fun GameModalsOverlay(
    state: GameState,
    strings: UiStrings,
    vm: GameViewModel
) {
    val detailPlayer by vm.selectedPlayerForDetail.collectAsState()
    val negPlayer by vm.negotiatingPlayer.collectAsState()
    val compA by vm.comparePlayerA.collectAsState()
    val compB by vm.comparePlayerB.collectAsState()
    val showNotif by vm.showNotifications.collectAsState()
    val showAch by vm.showAchievementCard.collectAsState()
    val showPre by vm.showPreMatch.collectAsState()

    // 1. Pre-Match Briefing Modal
    if (showPre) {
        val fix = state.nextFixture
        val home = state.clubs.firstOrNull { it.id == fix?.homeClubId } ?: state.userClub
        val away = state.clubs.firstOrNull { it.id == fix?.awayClubId } ?: state.clubs.last()
        ModalScrim(onDismiss = { vm.closePreMatchBriefing() }) {
            GlassCard(glow = true, borderColor = LuxuryGold, modifier = Modifier.widthIn(max = 560.dp)) {
                Text(strings.preMatchTitle, style = MaterialTheme.typography.headlineMedium, color = LuxuryGold)
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        ClubCrestCanvas(home, size = 56.dp)
                        Text(home.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Text("OVR ${home.ovr}", color = EmeraldPitchLight, fontSize = 12.sp)
                    }
                    Text("VS", fontFamily = OutfitFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, color = LuxuryGold)
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        ClubCrestCanvas(away, size = 56.dp)
                        Text(away.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Text("OVR ${away.ovr}", color = NeonPurpleBright, fontSize = 12.sp)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("Stadium: ${home.stadiumName} • Weather: ${fix?.weather?.name ?: "NIGHT"} • Atmosphere: 96%", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Text("Tactics: ${state.tactics.formation} (${state.tactics.mentality}) • Corners: ${state.tactics.cornerZone.name}", style = MaterialTheme.typography.bodySmall, color = StatusCyan)
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { vm.closePreMatchBriefing() }, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text(strings.cancel)
                    }
                    Button(
                        onClick = { vm.startLiveMatch() },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Filled.PlayArrow, null)
                        Spacer(Modifier.width(4.dp))
                        Text(strings.kickoff, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // 2. Player Detail + Zero-Permission Local Photo Picker + URL Field
    if (detailPlayer != null) {
        val p = detailPlayer!!
        val club = state.clubs.firstOrNull { it.id == p.clubId } ?: state.userClub
        var urlInput by remember(p.id) { mutableStateOf(p.photoUrl) }
        val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) vm.updatePlayerPhoto(p.id, localUri = uri.toString())
        }

        ModalScrim(onDismiss = { vm.selectedPlayerForDetail.value = null }) {
            GlassCard(glow = true, borderColor = if (p.ovr >= 88) LuxuryGold else NeonPurpleBright, modifier = Modifier.widthIn(max = 560.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    PlayerJerseyAvatar(p, Color(club.primaryColorHex), LuxuryGold, size = 62.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${p.name} (#${p.jerseyNumber})", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                        Text("${p.position.code} • ${p.nationality} • ${p.age}y • ${club.name}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Text("Clique: ${p.cliqueGroup} • Contract: ${state.settings.language.formatWage(p.contract.wageK)} (${p.contract.yearsLeft}y)", style = MaterialTheme.typography.bodySmall, color = StatusCyan)
                    }
                    Text("${p.ovr}", fontFamily = OutfitFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 32.sp, color = LuxuryGold)
                }
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    StatChip("PAC", p.pac); StatChip("SHO", p.sho); StatChip("PAS", p.pas)
                    StatChip("DRI", p.dri); StatChip("DEF", p.def); StatChip("PHY", p.phy)
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Button(
                        onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalPurpleDeep),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) { Text(strings.uploadPhoto, fontSize = 11.sp) }
                    OutlinedTextField(
                        value = urlInput,
                        onValueChange = { urlInput = it },
                        placeholder = { Text(strings.photoUrlHint, fontSize = 10.sp) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = { vm.updatePlayerPhoto(p.id, photoUrl = urlInput) },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) { Text(strings.save, fontSize = 11.sp) }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { vm.addCompareSlot(p) }, modifier = Modifier.heightIn(min = 48.dp)) { Text(strings.compare, color = LuxuryGold) }
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = { vm.selectedPlayerForDetail.value = null }, modifier = Modifier.heightIn(min = 48.dp)) { Text(strings.close) }
                }
            }
        }
    }

    // 3. Advanced Contract & Agent Negotiation Modal
    if (negPlayer != null) {
        val p = negPlayer!!
        var fee by remember(p.id) { mutableStateOf(p.marketValueM.toFloat()) }
        var wage by remember(p.id) { mutableStateOf((p.contract.wageK + 25).toFloat()) }
        var clause by remember(p.id) { mutableStateOf((p.marketValueM * 1.4).toFloat()) }
        var sellOn by remember(p.id) { mutableStateOf(p.contract.sellOnPct.toFloat()) }
        var promise by remember(p.id) { mutableStateOf("Key Starter") }
        val agentFee = (fee * 0.08).coerceAtLeast(1.0)

        ModalScrim(onDismiss = { vm.negotiatingPlayer.value = null }) {
            GlassCard(glow = true, borderColor = LuxuryGold, modifier = Modifier.widthIn(max = 580.dp)) {
                Text("${strings.contractTitle}: ${p.name}", style = MaterialTheme.typography.headlineMedium, color = LuxuryGold)
                Text("Transfer Fee: ${state.settings.language.formatMoney(fee.toDouble())} • ${strings.agentFee}: ${state.settings.language.formatMoney(agentFee)}", style = MaterialTheme.typography.bodySmall, color = NeonPurpleBright)
                Slider(value = fee, onValueChange = { fee = it }, valueRange = (p.marketValueM * 0.7f).toFloat()..(p.marketValueM * 1.6f).toFloat())

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${strings.wageWeekly}: €${wage.toInt()}K", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                        Slider(value = wage, onValueChange = { wage = it }, valueRange = 20f..550f)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${strings.releaseClause}: €${clause.toInt()}M", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                        Slider(value = clause, onValueChange = { clause = it }, valueRange = 15f..350f)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${strings.sellOnPct}: ${sellOn.toInt()}%", style = MaterialTheme.typography.bodySmall, color = StatusCyan)
                        Slider(value = sellOn, onValueChange = { sellOn = it }, valueRange = 0f..30f)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${strings.promiseLabel}: $promise", style = MaterialTheme.typography.bodySmall, color = StatusCyan)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf("Key Starter", "Preferred Role", "Build Around").forEach { pr ->
                                FilterChip(selected = promise == pr, onClick = { promise = pr }, label = { Text(pr, fontSize = 9.sp) }, modifier = Modifier.heightIn(min = 48.dp))
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { vm.negotiatingPlayer.value = null }, modifier = Modifier.heightIn(min = 48.dp)) { Text(strings.cancel) }
                    Button(
                        onClick = {
                            vm.signPlayerWithContract(
                                p.id, fee.toDouble(),
                                PlayerContract(
                                    wageK = wage.toInt(),
                                    yearsLeft = 4,
                                    releaseClauseM = clause.toDouble(),
                                    appearanceBonusK = (wage * 0.1f).toInt(),
                                    trophyBonusM = 2.5,
                                    sellOnPct = sellOn.toInt(),
                                    agentFeeM = agentFee,
                                    promise = promise
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPitch),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Text(strings.confirm, color = RoyalVoid, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // 4. Direct 2-Player Comparison Modal
    if (compA != null && compB != null) {
        val a = compA!!
        val b = compB!!
        ModalScrim(onDismiss = { vm.comparePlayerA.value = null; vm.comparePlayerB.value = null }) {
            GlassCard(glow = true, borderColor = NeonPurpleBright, modifier = Modifier.widthIn(max = 520.dp)) {
                Text("${strings.compare}: ${a.name} vs ${b.name}", style = MaterialTheme.typography.titleMedium, color = LuxuryGold)
                Spacer(Modifier.height(8.dp))
                CompareRow("OVR", a.ovr, b.ovr)
                CompareRow("PAC", a.pac, b.pac)
                CompareRow("SHO", a.sho, b.sho)
                CompareRow("PAS", a.pas, b.pas)
                CompareRow("DRI", a.dri, b.dri)
                CompareRow("DEF", a.def, b.def)
                CompareRow("PHY", a.phy, b.phy)
                Spacer(Modifier.height(8.dp))
                Button(onClick = { vm.comparePlayerA.value = null; vm.comparePlayerB.value = null }, modifier = Modifier.align(Alignment.End).heightIn(min = 48.dp)) {
                    Text(strings.close)
                }
            }
        }
    }

    // 5. Notifications Drawer
    if (showNotif) {
        ModalScrim(onDismiss = { vm.markNotificationsRead(); vm.showNotifications.value = false }) {
            GlassCard(glow = true, modifier = Modifier.widthIn(max = 500.dp).heightIn(max = 360.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(strings.notifications, style = MaterialTheme.typography.titleMedium, color = LuxuryGold)
                    TextButton(onClick = { vm.markNotificationsRead(); vm.showNotifications.value = false }, modifier = Modifier.heightIn(min = 48.dp)) { Text(strings.close) }
                }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(state.notifications, key = { it.id }) { n ->
                        Column(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(RoyalVoid.copy(alpha = 0.6f)).padding(10.dp)
                        ) {
                            Text("W${n.week} • ${n.title}", style = MaterialTheme.typography.titleSmall, color = if (n.unread) LuxuryGold else TextPrimary)
                            Text(n.body, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                }
            }
        }
    }

    // 6. Exportable Achievement Card Modal
    if (showAch) {
        val context = LocalContext.current
        ModalScrim(onDismiss = { vm.showAchievementCard.value = false }) {
            GlassCard(glow = true, borderColor = LuxuryGold, modifier = Modifier.widthIn(max = 460.dp)) {
                Text("UFL TACTIX PRO 3D — CAREER CARD", fontFamily = OutfitFontFamily, fontWeight = FontWeight.ExtraBold, color = LuxuryGold, fontSize = 14.sp)
                Spacer(Modifier.height(6.dp))
                Text("${state.manager.name} • ${state.userClub.name}", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                Text("Season ${state.season} • Team OVR ${state.teamOvr} • Trophies: ${state.trophies.size}", style = MaterialTheme.typography.bodyMedium, color = NeonPurpleBright)
                Text("Record: ${state.manager.wins}W - ${state.manager.draws}D - ${state.manager.losses}L", style = MaterialTheme.typography.bodySmall, color = EmeraldPitchLight)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            val shareText = "UFL Tactix Pro 3D | ${state.manager.name} @ ${state.userClub.name} | OVR ${state.teamOvr} | Trophies: ${state.trophies.size} | Record ${state.manager.wins}W-${state.manager.draws}D-${state.manager.losses}L"
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            runCatching { context.startActivity(Intent.createChooser(intent, strings.exportCard)) }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = LuxuryGold),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) { Text(strings.exportCard, color = RoyalVoid, fontWeight = FontWeight.Bold) }
                    TextButton(onClick = { vm.showAchievementCard.value = false }, modifier = Modifier.heightIn(min = 48.dp)) { Text(strings.close) }
                }
            }
        }
    }
}

@Composable
private fun CompareRow(label: String, a: Int, b: Int) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(a.toString(), fontFamily = OutfitFontFamily, fontWeight = FontWeight.Bold, color = if (a >= b) EmeraldPitch else TextSecondary, modifier = Modifier.width(36.dp))
        LinearProgressIndicator(progress = { a / 100f }, color = if (a >= b) EmeraldPitch else NeonPurple, trackColor = RoyalVoid, modifier = Modifier.weight(1f).height(6.dp).clip(RoundedCornerShape(3.dp)))
        Text(label, fontFamily = OutfitFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = LuxuryGold, modifier = Modifier.padding(horizontal = 10.dp))
        LinearProgressIndicator(progress = { b / 100f }, color = if (b >= a) EmeraldPitch else StatusCyan, trackColor = RoyalVoid, modifier = Modifier.weight(1f).height(6.dp).clip(RoundedCornerShape(3.dp)))
        Text(b.toString(), fontFamily = OutfitFontFamily, fontWeight = FontWeight.Bold, color = if (b >= a) EmeraldPitch else TextSecondary, modifier = Modifier.width(36.dp))
    }
}

@Composable
private fun ModalScrim(onDismiss: () -> Unit, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xB8090512))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center
    ) {
        Box(modifier = Modifier.clickable(enabled = false) {}) {
            content()
        }
    }
}
