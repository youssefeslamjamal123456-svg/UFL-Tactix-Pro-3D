package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.UiStrings
import com.example.model.GameState
import com.example.ui.components.GlassCard
import com.example.ui.components.MiniStatusTag
import com.example.ui.theme.*
import com.example.viewmodel.GameViewModel

@Composable
fun TrophiesManagerScreen(
    state: GameState,
    strings: UiStrings,
    vm: GameViewModel
) {
    val m = state.manager
    LazyColumn(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(155.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.3.dp, LuxuryGold.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_trophy_hall),
                    contentDescription = "Royal Trophy Room",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(modifier = Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(RoyalVoid.copy(alpha = 0.9f), RoyalVoid.copy(alpha = 0.4f)))))
                Row(modifier = Modifier.fillMaxSize().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        MiniStatusTag(strings.trophyRoom, LuxuryGold)
                        Text(m.name, style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
                        Text("Lv.${m.level} • Rep ${m.reputation} • W${m.wins} D${m.draws} L${m.losses} • ${m.preferredStyle}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                    Button(
                        onClick = { vm.showAchievementCard.value = true },
                        colors = ButtonDefaults.buttonColors(containerColor = LuxuryGold),
                        modifier = Modifier.heightIn(min = 48.dp).testTag("export_achievement_btn")
                    ) {
                        Icon(Icons.Filled.Share, null, tint = RoyalVoid)
                        Spacer(Modifier.width(4.dp))
                        Text(strings.exportCard, color = RoyalVoid, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                GlassCard(modifier = Modifier.weight(1f)) {
                    Text(strings.trophyRoom, style = MaterialTheme.typography.titleMedium, color = LuxuryGold)
                    Spacer(Modifier.height(6.dp))
                    for (t in state.trophies) {
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.EmojiEvents, null, tint = LuxuryGold, modifier = Modifier.size(20.dp))
                            Column {
                                Text(t.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Text("${t.season} • ${t.competition}", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                            }
                        }
                    }
                }
                GlassCard(modifier = Modifier.weight(1f)) {
                    Text(strings.clubArchive, style = MaterialTheme.typography.titleMedium, color = NeonPurpleBright)
                    Spacer(Modifier.height(6.dp))
                    for (ar in state.archive) {
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ar.title, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                Text(ar.subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            Text(ar.value, fontFamily = OutfitFontFamily, fontWeight = FontWeight.Bold, color = LuxuryGold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        item {
            GlassCard {
                Text(strings.jobOffers, style = MaterialTheme.typography.titleMedium, color = StatusCyan)
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (offer in state.managerOffers) {
                        GlassCard(modifier = Modifier.weight(1f), borderColor = StatusCyan.copy(alpha = 0.5f), contentPadding = 10.dp) {
                            Text(offer.clubName, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text("${offer.leagueName} • ${state.settings.language.formatMoney(offer.budgetM)}", style = MaterialTheme.typography.bodySmall, color = LuxuryGold)
                            Text(offer.targetText, style = MaterialTheme.typography.bodySmall, color = TextSecondary, modifier = Modifier.padding(vertical = 4.dp))
                            Button(
                                onClick = { vm.acceptManagerOffer(offer.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = RoyalPurpleDeep),
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            ) {
                                Text("Take Job", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MediaTechScreen(
    state: GameState,
    strings: UiStrings,
    vm: GameViewModel
) {
    LazyColumn(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            GlassCard(glow = true) {
                Text(strings.dressingRoom, style = MaterialTheme.typography.titleMedium, color = StatusCyan)
                Spacer(Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (cl in state.cliques) {
                        GlassCard(modifier = Modifier.weight(1f), borderColor = if (cl.harmony >= 80) EmeraldPitch else StatusAmber, contentPadding = 10.dp) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(cl.status, style = MaterialTheme.typography.labelLarge, color = if (cl.harmony >= 80) EmeraldPitchLight else StatusAmber)
                                Text("${cl.harmony}%", fontFamily = OutfitFontFamily, fontWeight = FontWeight.Bold, color = TextPrimary)
                            }
                            Text("${cl.groupA} ↔ ${cl.groupB}", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text(cl.detail, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                }
            }
        }
        items(state.mediaItems, key = { it.id }) { item ->
            GlassCard(borderColor = if (item.resolved) EmeraldPitch.copy(alpha = 0.5f) else NeonPurpleBright.copy(alpha = 0.6f)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    MiniStatusTag(item.category, if (item.resolved) EmeraldPitch else LuxuryGold)
                    if (item.resolved) MiniStatusTag("RESOLVED", EmeraldPitch)
                }
                Spacer(Modifier.height(4.dp))
                Text(item.headline, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text(item.question, style = MaterialTheme.typography.bodyMedium, color = TextSecondary, modifier = Modifier.padding(vertical = 4.dp))
                if (item.resolved) {
                    Text(item.outcomeText, style = MaterialTheme.typography.bodySmall, color = EmeraldPitchLight)
                } else {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item.options.forEachIndexed { idx, opt ->
                            Button(
                                onClick = { vm.resolveMediaItem(item.id, idx) },
                                colors = ButtonDefaults.buttonColors(containerColor = RoyalPurpleDeep),
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                            ) {
                                Text(opt, fontSize = 10.sp, maxLines = 2)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ObjectivesScreen(
    state: GameState,
    strings: UiStrings,
    vm: GameViewModel
) {
    Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(strings.objectives, style = MaterialTheme.typography.headlineMedium, color = LuxuryGold)
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 300.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(state.objectives, key = { it.id }) { obj ->
                val done = obj.current >= obj.target
                GlassCard(glow = done && !obj.claimed, borderColor = if (obj.claimed) EmeraldPitch else if (done) LuxuryGold else RoyalCardBorder) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        MiniStatusTag(obj.category, NeonPurpleBright)
                        Text("+${state.settings.language.formatMoney(obj.rewardM)}", fontFamily = OutfitFontFamily, fontWeight = FontWeight.Bold, color = LuxuryGold)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(obj.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { (obj.current.toFloat() / obj.target.coerceAtLeast(1)).coerceIn(0f, 1f) },
                        color = if (done) EmeraldPitch else NeonPurple,
                        trackColor = RoyalVoid,
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("${obj.current} / ${obj.target}", fontFamily = OutfitFontFamily, color = TextSecondary, fontSize = 12.sp)
                        if (obj.claimed) {
                            MiniStatusTag("CLAIMED", EmeraldPitch)
                        } else if (done) {
                            Button(onClick = { vm.claimObjective(obj.id) }, colors = ButtonDefaults.buttonColors(containerColor = LuxuryGold), modifier = Modifier.heightIn(min = 48.dp)) {
                                Text("Claim Reward", color = RoyalVoid, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
