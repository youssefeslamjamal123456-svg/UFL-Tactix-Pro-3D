package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.AppLanguage
import com.example.core.UiStrings
import com.example.model.GameState
import com.example.model.GraphicsTier
import com.example.model.Position
import com.example.ui.components.GlassCard
import com.example.ui.components.MiniStatusTag
import com.example.ui.theme.*
import com.example.viewmodel.GameViewModel

@Composable
fun AssetPacksScreen(
    state: GameState,
    strings: UiStrings,
    vm: GameViewModel
) {
    val disk by vm.diskSpace.collectAsState()
    val usedMb = state.assetPacks.filter { it.status == "INSTALLED" }.sumOf { it.sizeMb } +
        state.assetPacks.filter { it.status != "INSTALLED" }.sumOf { (it.sizeMb * it.progressPct) / 100 }
    val usedGb = usedMb / 1024.0
    val maxCapGb = 5.0

    Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        GlassCard(glow = true) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text(strings.assetPacks, style = MaterialTheme.typography.headlineMedium, color = LuxuryGold)
                    Text("${strings.usedByPacks}: ${String.format("%.2f", usedGb)} / $maxCapGb GB • ${strings.freeSpace}: ${String.format("%.1f", disk.freeGb)} GB", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
                MiniStatusTag("MAX 5.0 GB SMART STREAM", EmeraldPitch)
            }
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { (usedGb / maxCapGb).toFloat().coerceIn(0f, 1f) },
                color = NeonPurple,
                trackColor = RoyalVoid,
                modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp))
            )
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.assetPacks, key = { it.id }) { pack ->
                val isBase = pack.id == "ap_base"
                GlassCard(contentPadding = 12.dp, borderColor = if (pack.status == "INSTALLED") EmeraldPitch.copy(alpha = 0.6f) else RoyalCardBorder) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(pack.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                MiniStatusTag(pack.leagueTag, StatusCyan)
                            }
                            Text("${pack.sizeMb} MB • ${pack.status} (${pack.progressPct}%)", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            if (pack.progressPct in 1..99) {
                                Spacer(Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { pack.progressPct / 100f },
                                    color = LuxuryGold,
                                    trackColor = RoyalVoid,
                                    modifier = Modifier.fillMaxWidth(0.75f).height(6.dp).clip(RoundedCornerShape(3.dp))
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            when (pack.status) {
                                "INSTALLED" -> {
                                    MiniStatusTag(strings.installed, EmeraldPitch)
                                    if (!isBase) {
                                        IconButton(onClick = { vm.deleteAssetPack(pack.id) }) {
                                            Icon(Icons.Filled.Delete, contentDescription = strings.delete, tint = StatusCrimson, modifier = Modifier.size(20.dp))
                                        }
                                    }
                                }
                                "DOWNLOADING" -> {
                                    Button(onClick = { vm.toggleAssetPackDownload(pack.id) }, colors = ButtonDefaults.buttonColors(containerColor = StatusAmber), modifier = Modifier.heightIn(min = 48.dp)) {
                                        Text(strings.pause, color = RoyalVoid, fontSize = 11.sp)
                                    }
                                }
                                else -> {
                                    Button(onClick = { vm.toggleAssetPackDownload(pack.id) }, colors = ButtonDefaults.buttonColors(containerColor = NeonPurple), modifier = Modifier.heightIn(min = 48.dp)) {
                                        Text(if (pack.status == "PAUSED") strings.resume else strings.download, fontSize = 11.sp)
                                    }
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
fun SettingsDiagnosticsScreen(
    state: GameState,
    strings: UiStrings,
    vm: GameViewModel
) {
    val context = LocalContext.current
    var showResetConfirm by remember { mutableStateOf(false) }
    var clubNameInput by remember(state.userClub.name) { mutableStateOf(state.userClub.name) }
    var selectedClubColorHex by remember(state.userClub.primaryColorHex) { mutableLongStateOf(state.userClub.primaryColorHex) }
    var customStarName by remember { mutableStateOf("") }
    var customStarOvr by remember { mutableStateOf("92") }
    var customStarNat by remember { mutableStateOf("EGY") }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { it.write(vm.exportBackupJson().toByteArray()) }
                vm.showToast("JSON Backup exported!")
            }.onFailure { vm.reportError("export_backup", it) }
        }
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.readText().orEmpty()
                vm.importBackupJson(text)
            }.onFailure { vm.reportError("import_backup", it) }
        }
    }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // §0 DIAGNOSTICS & ERROR ISOLATION BAR
        item {
            GlassCard(glow = true, borderColor = if (state.diagnostics.lastError.isBlank()) EmeraldPitch else StatusAmber) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.HealthAndSafety, null, tint = EmeraldPitch, modifier = Modifier.size(20.dp))
                            Text(strings.diagnosticsTitle, style = MaterialTheme.typography.titleMedium, color = EmeraldPitchLight)
                        }
                        Text(
                            text = if (state.diagnostics.lastError.isBlank()) strings.noErrors else "${strings.lastError}: ${state.diagnostics.lastError}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (state.diagnostics.lastError.isBlank()) TextSecondary else StatusAmber
                        )
                        Text(
                            text = state.diagnostics.lastSelfTestSummary.ifBlank { strings.allTabsOk },
                            style = MaterialTheme.typography.bodySmall,
                            color = NeonPurpleBright
                        )
                    }
                    Button(
                        onClick = { vm.runDiagnosticsSelfTest() },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPitch),
                        modifier = Modifier.heightIn(min = 48.dp).testTag("diagnostics_selftest_btn")
                    ) {
                        Text(strings.runSelfTest, color = RoyalVoid, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }
            }
        }

        // §2 MULTI-LANGUAGE ENGINE (7 Instant Languages RTL/LTR)
        item {
            GlassCard {
                Text(strings.languageTitle, style = MaterialTheme.typography.titleMedium, color = LuxuryGold)
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AppLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = state.settings.language == lang,
                            onClick = { vm.setLanguage(lang) },
                            label = { Text("${lang.nativeName}${if (lang.isRtl) " • RTL" else ""}", fontSize = 11.sp) },
                            modifier = Modifier.heightIn(min = 48.dp).testTag("lang_${lang.code}")
                        )
                    }
                }
            }
        }

        // §5 GRAPHICS, FPS (60/120/144), THERMAL GLOW & AUDIO
        item {
            GlassCard {
                Text(strings.graphicsTitle, style = MaterialTheme.typography.titleMedium, color = NeonPurpleBright)
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    GraphicsTier.entries.forEach { tier ->
                        val label = when (tier) {
                            GraphicsTier.ULTRA -> strings.ultra
                            GraphicsTier.BALANCED -> strings.balanced
                            GraphicsTier.LITE -> strings.lite
                        }
                        FilterChip(
                            selected = state.settings.graphicsTier == tier,
                            onClick = { vm.setGraphicsTier(tier) },
                            label = { Text(label, fontSize = 11.sp) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(strings.fpsCap, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    listOf(60, 120, 144).forEach { fps ->
                        FilterChip(
                            selected = state.settings.fpsCap == fps,
                            onClick = { vm.setFpsCap(fps) },
                            label = { Text("$fps Hz") },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                    Text(strings.thermalGlow, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Switch(checked = state.settings.reduceThermalGlow, onCheckedChange = { vm.toggleThermalGlow() })
                }
            }
        }

        // §9 INTEGRATED CLUB & CUSTOM STAR EDITOR
        item {
            GlassCard {
                Text(strings.editorTitle, style = MaterialTheme.typography.titleMedium, color = StatusCyan)
                Spacer(Modifier.height(8.dp))
                val palette = listOf(0xFFA855F7, 0xFFF5F3FF, 0xFFEF4444, 0xFF38BDF8, 0xFF9D174D, 0xFF10B981, 0xFFFACC15)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = clubNameInput,
                        onValueChange = { clubNameInput = it },
                        label = { Text("Club Name") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = { vm.editClubIdentity(clubNameInput, selectedClubColorHex, 0xFFF5C451, (state.userClub.crestStyle + 1) % 3) },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) { Text(strings.save) }
                }
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Kit Color:", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    palette.forEach { hex ->
                        val active = selectedClubColorHex == hex
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(hex))
                                .border(if (active) 2.5.dp else 1.dp, if (active) LuxuryGold else RoyalCardBorder, CircleShape)
                                .clickable { selectedClubColorHex = hex }
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(strings.createCustomStar, style = MaterialTheme.typography.titleSmall, color = LuxuryGold)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = customStarName, onValueChange = { customStarName = it }, placeholder = { Text("Star Name") }, singleLine = true, modifier = Modifier.weight(1.3f))
                    OutlinedTextField(value = customStarOvr, onValueChange = { customStarOvr = it.filter { c -> c.isDigit() }.take(2) }, placeholder = { Text("OVR") }, singleLine = true, modifier = Modifier.width(80.dp))
                    OutlinedTextField(value = customStarNat, onValueChange = { customStarNat = it.take(3) }, placeholder = { Text("NAT") }, singleLine = true, modifier = Modifier.width(84.dp))
                    Button(
                        onClick = {
                            vm.addCustomStar(customStarName, Position.ST, customStarOvr.toIntOrNull() ?: 90, customStarNat)
                            customStarName = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = LuxuryGold),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) { Text("Add", color = RoyalVoid, fontWeight = FontWeight.Bold) }
                }
            }
        }

        // §10 BACKUP, IMPORT & RESET CAREER
        item {
            GlassCard {
                Text(strings.backupTitle, style = MaterialTheme.typography.titleMedium, color = NeonPurpleBright)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { exportLauncher.launch("ufl_tactix_backup.json") },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalPurpleDeep),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) { Text(strings.exportBackup) }
                    OutlinedButton(
                        onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) { Text(strings.importBackup, color = LuxuryGold) }
                    OutlinedButton(
                        onClick = { showResetConfirm = true },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) { Text(strings.resetCareer, color = StatusCrimson) }
                }
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text(strings.resetCareer, color = StatusCrimson) },
            text = { Text("Are you sure you want to wipe progress and start a fresh career?") },
            confirmButton = {
                Button(onClick = { showResetConfirm = false; vm.resetNewCareer() }, colors = ButtonDefaults.buttonColors(containerColor = StatusCrimson)) {
                    Text(strings.confirm)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text(strings.cancel) }
            }
        )
    }
}
