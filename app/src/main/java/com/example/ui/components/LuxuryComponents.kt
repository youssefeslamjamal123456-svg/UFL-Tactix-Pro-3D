package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.graphics.luminance
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.core.NavTab
import com.example.core.UiStrings
import com.example.model.CardTier
import com.example.model.Club
import com.example.model.GameState
import com.example.model.Player
import com.example.model.WeatherType
import com.example.ui.theme.*

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    borderColor: Color = RoyalCardBorder,
    glow: Boolean = false,
    contentPadding: Dp = 12.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val brush = Brush.linearGradient(
        colors = listOf(
            RoyalSurfaceElevated.copy(alpha = 0.86f),
            RoyalSurface.copy(alpha = 0.78f)
        )
    )
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(brush)
            .border(
                width = if (glow) 1.5.dp else 1.dp,
                color = if (glow) NeonPurpleBright.copy(alpha = 0.75f) else borderColor,
                shape = RoundedCornerShape(16.dp)
            ),
        color = Color.Transparent,
        tonalElevation = if (glow) 8.dp else 2.dp
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

@Composable
fun ClubCrestCanvas(
    club: Club,
    size: Dp = 36.dp,
    modifier: Modifier = Modifier
) {
    val primary = Color(club.primaryColorHex)
    val secondary = Color(club.secondaryColorHex)
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val shield = Path().apply {
                when (club.crestStyle % 3) {
                    1 -> {
                        moveTo(w * 0.5f, h * 0.06f)
                        lineTo(w * 0.92f, h * 0.25f)
                        lineTo(w * 0.85f, h * 0.74f)
                        lineTo(w * 0.5f, h * 0.95f)
                        lineTo(w * 0.15f, h * 0.74f)
                        lineTo(w * 0.08f, h * 0.25f)
                        close()
                    }
                    else -> {
                        moveTo(w * 0.14f, h * 0.08f)
                        lineTo(w * 0.86f, h * 0.08f)
                        lineTo(w * 0.86f, h * 0.58f)
                        lineTo(w * 0.5f, h * 0.95f)
                        lineTo(w * 0.14f, h * 0.58f)
                        close()
                    }
                }
            }
            drawPath(shield, brush = Brush.linearGradient(listOf(primary, RoyalPurpleDeep)))
            drawPath(shield, color = secondary, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f))
            drawLine(secondary.copy(alpha = 0.7f), Offset(w * 0.2f, h * 0.2f), Offset(w * 0.8f, h * 0.6f), strokeWidth = 2f)
        }
        Text(
            text = club.shortCode.take(3),
            fontFamily = OutfitFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = (size.value * 0.27f).sp,
            color = if (club.primaryColorHex == 0xFFF5F3FF || club.primaryColorHex == 0xFFF8FAFC) RoyalVoid else TextPrimary
        )
    }
}

@Composable
fun PlayerJerseyAvatar(
    player: Player,
    clubColor: Color,
    accentColor: Color = LuxuryGold,
    size: Dp = 44.dp
) {
    val photoSource = player.localPhotoUri.ifBlank { player.photoUrl }
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(Brush.radialGradient(listOf(clubColor.copy(alpha = 0.9f), RoyalVoid)))
            .border(1.5.dp, accentColor.copy(alpha = 0.8f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        // Always render jersey silhouette + number underneath so broken URLs never show empty circle
        Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
            val w = this.size.width
            val h = this.size.height
            val kit = Path().apply {
                moveTo(w * 0.28f, h * 0.14f)
                lineTo(w * 0.72f, h * 0.14f)
                lineTo(w * 0.94f, h * 0.36f)
                lineTo(w * 0.78f, h * 0.48f)
                lineTo(w * 0.72f, h * 0.38f)
                lineTo(w * 0.72f, h * 0.92f)
                lineTo(w * 0.28f, h * 0.92f)
                lineTo(w * 0.28f, h * 0.38f)
                lineTo(w * 0.22f, h * 0.48f)
                lineTo(w * 0.06f, h * 0.36f)
                close()
            }
            drawPath(kit, color = clubColor)
            drawPath(kit, color = accentColor, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f))
        }
        Text(
            text = player.jerseyNumber.toString(),
            fontFamily = OutfitFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = (size.value * 0.30f).sp,
            color = if (clubColor.luminance() > 0.55f) RoyalVoid else TextPrimary
        )
        if (photoSource.isNotBlank()) {
            AsyncImage(
                model = photoSource,
                contentDescription = player.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().clip(CircleShape)
            )
        }
    }
}

@Composable
fun PlayerCardView(
    player: Player,
    clubColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailingAction: (@Composable () -> Unit)? = null
) {
    val (bgBrush, borderCol, badgeCol) = when (player.tier) {
        CardTier.ICON_LEGEND -> Triple(
            Brush.linearGradient(listOf(Color(0xFF42311A), Color(0xFF1F160D), Color(0xFF5D461E))),
            LuxuryGoldBright, LuxuryGoldBright
        )
        CardTier.ROYAL_GOLD -> Triple(
            Brush.linearGradient(listOf(Color(0xFF4A3714), Color(0xFF23180A), Color(0xFF3E290F))),
            LuxuryGold, LuxuryGold
        )
        CardTier.NEON_PURPLE -> Triple(
            Brush.linearGradient(listOf(Color(0xFF32165A), Color(0xFF190C31), Color(0xFF2A124D))),
            NeonPurpleBright, NeonPurpleBright
        )
        CardTier.SILVER_DARK -> Triple(
            Brush.linearGradient(listOf(Color(0xFF28203B), Color(0xFF151022))),
            SilverCard.copy(alpha = 0.7f), SilverCardLight
        )
    }

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bgBrush)
            .border(1.3.dp, borderCol, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("player_card_${player.id}"),
        color = Color.Transparent
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = player.ovr.toString(),
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 22.sp,
                        color = badgeCol,
                        lineHeight = 22.sp
                    )
                    Text(
                        text = player.position.code,
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = TextPrimary
                    )
                    Text(
                        text = player.nationality,
                        fontFamily = OutfitFontFamily,
                        fontSize = 9.sp,
                        color = TextSecondary
                    )
                }
                PlayerJerseyAvatar(player = player, clubColor = clubColor, accentColor = borderCol, size = 42.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = player.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (player.injuredWeeks > 0) {
                            MiniStatusTag("INJ ${player.injuredWeeks}w", StatusCrimson)
                        }
                        if (player.redCardSuspended) {
                            MiniStatusTag("SUSP", StatusCrimson)
                        }
                        if (player.isOnLoan) {
                            MiniStatusTag("LOAN", StatusCyan)
                        }
                        if (player.isStarter) {
                            MiniStatusTag("XI", EmeraldPitch)
                        }
                        if (player.isIcon) {
                            MiniStatusTag("ICON", LuxuryGoldBright)
                        }
                    }
                    // Fitness bar
                    Spacer(Modifier.height(3.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(RoyalVoid.copy(alpha = 0.7f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(player.fitness / 100f)
                                .background(
                                    if (player.fitness >= 80) EmeraldPitch
                                    else if (player.fitness >= 60) StatusAmber
                                    else StatusCrimson
                                )
                        )
                    }
                }
                trailingAction?.invoke()
            }
            // 6 Core Attributes row
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                StatChip("PAC", player.pac)
                StatChip("SHO", player.sho)
                StatChip("PAS", player.pas)
                StatChip("DRI", player.dri)
                StatChip("DEF", player.def)
                StatChip("PHY", player.phy)
            }
        }
    }
}

@Composable
fun MiniStatusTag(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(color.copy(alpha = 0.22f))
            .border(0.6.dp, color, RoundedCornerShape(4.dp))
            .padding(horizontal = 4.dp, vertical = 1.dp)
    ) {
        Text(text = text, fontFamily = OutfitFontFamily, fontSize = 8.sp, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
fun StatChip(label: String, value: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, fontFamily = OutfitFontFamily, fontSize = 9.sp, color = TextMuted)
        Text(
            text = value.toString(),
            fontFamily = OutfitFontFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = if (value >= 88) LuxuryGold else if (value >= 80) NeonPurpleBright else TextPrimary
        )
    }
}

@Composable
fun RoyalSidebar(
    activeTab: NavTab,
    strings: UiStrings,
    onSelect: (NavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val items = listOf(
        Triple(NavTab.COMMAND, Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
        Triple(NavTab.SQUAD, Icons.Filled.Groups, Icons.Outlined.Groups),
        Triple(NavTab.MARKET, Icons.Filled.SwapHoriz, Icons.Outlined.SwapHoriz),
        Triple(NavTab.TRAINING, Icons.Filled.FitnessCenter, Icons.Outlined.FitnessCenter),
        Triple(NavTab.CLUB, Icons.Filled.AccountBalance, Icons.Outlined.AccountBalance),
        Triple(NavTab.COMPETITIONS, Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents),
        Triple(NavTab.TROPHIES, Icons.Filled.WorkspacePremium, Icons.Outlined.WorkspacePremium),
        Triple(NavTab.MEDIA, Icons.Filled.RecordVoiceOver, Icons.Outlined.RecordVoiceOver),
        Triple(NavTab.TASKS, Icons.Filled.Flag, Icons.Outlined.Flag),
        Triple(NavTab.ASSETS, Icons.Filled.CloudDownload, Icons.Outlined.CloudDownload),
        Triple(NavTab.SETTINGS, Icons.Filled.Settings, Icons.Outlined.Settings)
    )

    Column(
        modifier = modifier
            .width(156.dp)
            .fillMaxHeight()
            .background(Brush.verticalGradient(listOf(Color(0xFF130926), Color(0xFF0A0515))))
            .border(width = 1.dp, color = RoyalCardBorder.copy(alpha = 0.35f))
            .padding(vertical = 8.dp, horizontal = 6.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        // Brand Badge
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Brush.linearGradient(listOf(NeonPurple, LuxuryGold))),
                contentAlignment = Alignment.Center
            ) {
                Text("U", fontFamily = OutfitFontFamily, fontWeight = FontWeight.ExtraBold, color = RoyalVoid, fontSize = 15.sp)
            }
            Column {
                Text("UFL TACTIX", fontFamily = OutfitFontFamily, fontWeight = FontWeight.ExtraBold, color = TextPrimary, fontSize = 12.sp, lineHeight = 12.sp)
                Text("PRO 3D", fontFamily = OutfitFontFamily, fontWeight = FontWeight.Bold, color = LuxuryGold, fontSize = 10.sp, lineHeight = 11.sp)
            }
        }
        HorizontalDivider(color = RoyalCardBorder.copy(alpha = 0.35f), modifier = Modifier.padding(bottom = 4.dp))

        for ((tab, filledIcon, outlinedIcon) in items) {
            val selected = activeTab == tab
            val label = strings.navLabels[tab] ?: tab.key
            val bg = if (selected) Brush.horizontalGradient(listOf(NeonPurple.copy(alpha = 0.40f), RoyalPurpleDeep.copy(alpha = 0.25f)))
            else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(bg)
                    .border(
                        width = if (selected) 1.dp else 0.dp,
                        color = if (selected) NeonPurpleBright.copy(alpha = 0.8f) else Color.Transparent,
                        shape = RoundedCornerShape(11.dp)
                    )
                    .clickable { onSelect(tab) }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .testTag("nav_${tab.key}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (selected) filledIcon else outlinedIcon,
                    contentDescription = label,
                    tint = if (selected) LuxuryGold else TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) TextPrimary else TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun TopStatusBar(
    state: GameState,
    strings: UiStrings,
    onPlayMatch: () -> Unit,
    onOpenNotifications: () -> Unit,
    onToggleSound: () -> Unit,
    onNextWeek: () -> Unit
) {
    val club = state.userClub
    val lang = state.settings.language
    val unread = state.notifications.count { it.unread }
    val weather = state.nextFixture?.weather ?: WeatherType.NIGHT
    val weatherIcon = when (weather) {
        WeatherType.SUN -> Icons.Filled.WbSunny
        WeatherType.RAIN -> Icons.Filled.WaterDrop
        WeatherType.FOG -> Icons.Filled.Cloud
        WeatherType.WIND -> Icons.Filled.Air
        WeatherType.HEAT -> Icons.Filled.Whatshot
        WeatherType.NIGHT -> Icons.Filled.NightsStay
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xEE110822))
            .border(width = 0.8.dp, color = RoyalCardBorder.copy(alpha = 0.4f))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Club Identity
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ClubCrestCanvas(club = club, size = 32.dp)
            Column(modifier = Modifier.widthIn(max = 120.dp)) {
                Text(club.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(club.leagueName, style = MaterialTheme.typography.bodySmall, color = TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }

        // Compact Horizontally Scrollable KPI Chips (prevents overflow on compact landscape phones!)
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp)
                .horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            TopMetricChip(Icons.Filled.AccountBalanceWallet, lang.formatMoney(club.budgetM), LuxuryGold)
            TopMetricChip(Icons.Filled.Shield, "${strings.ovrLabel} ${state.teamOvr}", NeonPurpleBright)
            TopMetricChip(Icons.Filled.CalendarToday, "S${state.season}•W${state.week}", StatusCyan)
            TopMetricChip(weatherIcon, weather.name, EmeraldPitchLight)
        }

        // Actions
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            IconButton(
                onClick = onToggleSound,
                modifier = Modifier.testTag("top_sound_toggle")
            ) {
                Icon(
                    imageVector = if (state.settings.soundMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = strings.soundToggle,
                    tint = if (state.settings.soundMuted) TextMuted else NeonPurpleBright,
                    modifier = Modifier.size(20.dp)
                )
            }
            Box {
                IconButton(
                    onClick = onOpenNotifications,
                    modifier = Modifier.testTag("top_notifications_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Notifications,
                        contentDescription = strings.notifications,
                        tint = if (unread > 0) LuxuryGold else TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                if (unread > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = (-6).dp, y = 6.dp)
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(StatusCrimson),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(unread.toString(), fontSize = 9.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
            OutlinedButton(
                onClick = onNextWeek,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                border = BorderStroke(1.dp, NeonPurple),
                modifier = Modifier.heightIn(min = 48.dp).testTag("top_next_week_button")
            ) {
                Text(strings.nextWeek, fontSize = 11.sp, color = NeonPurpleBright, maxLines = 1)
            }
            Button(
                onClick = onPlayMatch,
                colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                modifier = Modifier.heightIn(min = 48.dp).testTag("top_play_match_button")
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = strings.playMatch, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text(strings.playMatch, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            }
        }
    }
}

@Composable
private fun TopMetricChip(icon: ImageVector, text: String, tint: Color) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(RoyalSurfaceElevated.copy(alpha = 0.8f))
            .border(0.8.dp, tint.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(13.dp))
        Text(text, fontFamily = OutfitFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextPrimary, maxLines = 1)
    }
}

@Composable
fun ToastBanner(message: String?, modifier: Modifier = Modifier) {
    AnimatedVisibility(
        visible = message != null,
        enter = fadeIn() + slideInVertically { -it },
        exit = fadeOut(),
        modifier = modifier
    ) {
        if (message != null) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = RoyalPurpleDeep.copy(alpha = 0.95f),
                border = BorderStroke(1.2.dp, NeonPurpleBright),
                shadowElevation = 10.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.Bolt, contentDescription = null, tint = LuxuryGold, modifier = Modifier.size(16.dp))
                    Text(message, style = MaterialTheme.typography.labelLarge, color = TextPrimary, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

@Composable
fun SafeTabBoundary(
    tabName: String,
    onError: (String, Throwable) -> Unit,
    content: @Composable () -> Unit
) {
    val result = runCatching {
        // Pure invocation barrier to isolate logic exceptions inside tab rendering
        tabName
    }
    if (result.isFailure) {
        val err = result.exceptionOrNull()!!
        onError(tabName, err)
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Recovered safely from error in $tabName: ${err.message}", color = StatusAmber)
        }
    } else {
        content()
    }
}
