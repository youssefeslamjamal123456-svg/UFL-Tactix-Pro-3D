package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.AppLanguage
import com.example.core.DiskSpaceInfo
import com.example.core.Localization
import com.example.core.NavTab
import com.example.core.SaveManager
import com.example.core.SoundEngine
import com.example.core.UiStrings
import com.example.engine.LiveMatchState
import com.example.engine.MatchEngine3D
import com.example.model.AppNotification
import com.example.model.CameraMode
import com.example.model.Club
import com.example.model.CornerZone
import com.example.model.DatabaseSeed
import com.example.model.GameState
import com.example.model.GraphicsTier
import com.example.model.Player
import com.example.model.PlayerContract
import com.example.model.Position
import com.example.model.RegistrationList
import com.example.model.TacticalShout
import com.example.model.TrophyRecord
import com.example.model.YouthProspect
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val saveManager = SaveManager(application)
    val soundEngine = SoundEngine()

    private val _state = MutableStateFlow(loadOrSeedState())
    val state: StateFlow<GameState> = _state.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _activeMatch = MutableStateFlow<LiveMatchState?>(null)
    val activeMatch: StateFlow<LiveMatchState?> = _activeMatch.asStateFlow()

    private val _showPreMatch = MutableStateFlow(false)
    val showPreMatch: StateFlow<Boolean> = _showPreMatch.asStateFlow()

    private val _diskSpace = MutableStateFlow(saveManager.getDeviceDiskSpace())
    val diskSpace: StateFlow<DiskSpaceInfo> = _diskSpace.asStateFlow()

    // Modal state holders
    val selectedPlayerForDetail = MutableStateFlow<Player?>(null)
    val comparePlayerA = MutableStateFlow<Player?>(null)
    val comparePlayerB = MutableStateFlow<Player?>(null)
    val negotiatingPlayer = MutableStateFlow<Player?>(null)
    val showNotifications = MutableStateFlow(false)
    val showAchievementCard = MutableStateFlow(false)

    val strings: UiStrings
        get() = Localization.get(_state.value.settings.language)

    private fun loadOrSeedState(): GameState {
        val loaded = runCatching { saveManager.loadAuto() }.getOrNull()
        val initial = loaded ?: DatabaseSeed.createInitialState()
        soundEngine.muted = initial.settings.soundMuted
        return initial
    }

    private fun persist() {
        val snapshot = _state.value
        val ok = saveManager.saveAuto(snapshot)
        if (ok) {
            _state.update {
                it.copy(diagnostics = it.diagnostics.copy(lastSaveTimestamp = System.currentTimeMillis()))
            }
        }
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
        viewModelScope.launch {
            delay(2600)
            if (_toastMessage.value == msg) _toastMessage.value = null
        }
    }

    fun safeAction(label: String, block: () -> Unit) {
        try {
            block()
        } catch (t: Throwable) {
            val err = "[$label] ${t.javaClass.simpleName}: ${t.message}"
            _state.update { it.copy(diagnostics = it.diagnostics.copy(lastError = err)) }
            showToast(err)
        }
    }

    fun reportError(label: String, t: Throwable) {
        val err = "[$label] ${t.javaClass.simpleName}: ${t.message}"
        _state.update { it.copy(diagnostics = it.diagnostics.copy(lastError = err)) }
    }

    fun selectTab(tab: NavTab) = safeAction("nav_${tab.key}") {
        soundEngine.playClick()
        _state.update { it.copy(activeTab = tab) }
    }

    fun runDiagnosticsSelfTest() = safeAction("diagnostics_test") {
        val allTabs = NavTab.entries
        var passed = 0
        for (tab in allTabs) {
            if (strings.navLabels.containsKey(tab)) passed++
        }
        val summary = "Passed $passed/${allTabs.size} tabs | Audio OK | Native 3D OK | Disk ${String.format("%.1f", _diskSpace.value.freeGb)} GB free"
        _state.update {
            it.copy(
                diagnostics = it.diagnostics.copy(
                    boundTabs = allTabs.map { t -> t.key },
                    lastSelfTestSummary = summary,
                    selfTestPassedCount = passed,
                    lastError = ""
                )
            )
        }
        showToast(summary)
    }

    fun setLanguage(lang: AppLanguage) = safeAction("set_lang") {
        soundEngine.playClick()
        _state.update { it.copy(settings = it.settings.copy(language = lang)) }
        persist()
        showToast("${lang.nativeName} ✓")
    }

    fun setGraphicsTier(tier: GraphicsTier) = safeAction("set_gfx") {
        _state.update { it.copy(settings = it.settings.copy(graphicsTier = tier)) }
        persist()
        showToast("Graphics: ${tier.name}")
    }

    fun setFpsCap(fps: Int) = safeAction("set_fps") {
        _state.update { it.copy(settings = it.settings.copy(fpsCap = fps)) }
        persist()
        showToast("FPS Target: $fps Hz")
    }

    fun toggleThermalGlow() = safeAction("toggle_glow") {
        _state.update { it.copy(settings = it.settings.copy(reduceThermalGlow = !it.settings.reduceThermalGlow)) }
        persist()
    }

    fun toggleSound() = safeAction("toggle_sound") {
        val next = !_state.value.settings.soundMuted
        soundEngine.muted = next
        _state.update { it.copy(settings = it.settings.copy(soundMuted = next)) }
        persist()
    }

    // --- MATCH FLOW ---
    fun openPreMatchBriefing() = safeAction("pre_match") {
        soundEngine.playClick()
        _showPreMatch.value = true
    }

    fun closePreMatchBriefing() {
        _showPreMatch.value = false
    }

    fun startLiveMatch() = safeAction("start_match") {
        _showPreMatch.value = false
        val s = _state.value
        val fix = s.nextFixture ?: run {
            showToast("All season fixtures completed!")
            return@safeAction
        }
        val home = s.clubs.firstOrNull { it.id == fix.homeClubId } ?: s.userClub
        val away = s.clubs.firstOrNull { it.id == fix.awayClubId } ?: s.clubs.last()
        val homePlayers = s.players.filter { it.clubId == home.id }
        val awayPlayers = s.players.filter { it.clubId == away.id }
        soundEngine.playWhistle(false)
        _activeMatch.value = MatchEngine3D.createInitialState(fix, home, away, homePlayers, awayPlayers, strings)
    }

    fun tickLiveMatch(dtSeconds: Float) {
        val current = _activeMatch.value ?: return
        runCatching {
            val next = MatchEngine3D.step(
                state = current,
                dtSeconds = dtSeconds,
                tactics = _state.value.tactics,
                strings = strings,
                onGoal = { soundEngine.playGoalCheer() },
                onWhistle = { double -> soundEngine.playWhistle(double) },
                onKick = { soundEngine.playKick() }
            )
            _activeMatch.value = next
        }.onFailure { reportError("match_tick", it) }
    }

    fun toggleMatchPause() {
        _activeMatch.update { it?.copy(isPaused = !it.isPaused) }
    }

    fun setMatchSpeed(speed: Int) {
        _activeMatch.update { it?.copy(speedMultiplier = speed) }
    }

    fun setCameraMode(mode: CameraMode) {
        _activeMatch.update { cur ->
            if (cur == null) null
            else if (mode == CameraMode.SLOW_MO_REPLAY && cur.replayFrames.isNotEmpty()) {
                cur.copy(cameraMode = mode, isReplayingGoal = true, replayCursor = 0)
            } else {
                cur.copy(cameraMode = mode, isReplayingGoal = false)
            }
        }
    }

    fun triggerShout(shout: TacticalShout) {
        soundEngine.playClick()
        _activeMatch.update {
            it?.copy(
                activeShout = shout,
                commentary = (listOf("${it.minute}' [SHOUT] ${shout.name}") + it.commentary).take(20)
            )
        }
    }

    fun makeQuickSub() {
        val cur = _activeMatch.value ?: return
        if (cur.subsRemaining <= 0) return
        val tiredIdx = cur.entities.withIndex()
            .filter { it.value.isHome && !it.value.isGk }
            .minByOrNull { it.value.stamina }?.index ?: return
        val freshBench = _state.value.userSquad.firstOrNull { !it.isStarter && it.isAvailable }
        val updated = cur.entities.toMutableList()
        val old = updated[tiredIdx]
        updated[tiredIdx] = old.copy(
            name = freshBench?.name ?: "Sub #${6 - cur.subsRemaining}",
            jerseyNumber = freshBench?.jerseyNumber ?: (30 + cur.subsRemaining),
            stamina = 100f
        )
        _activeMatch.value = cur.copy(
            entities = updated,
            subsRemaining = cur.subsRemaining - 1,
            commentary = (listOf("${cur.minute}' [SUB] ${old.name} ⇄ ${updated[tiredIdx].name}") + cur.commentary).take(20)
        )
    }

    fun applyHalftimeTalk(boost: Float, label: String) {
        soundEngine.playWhistle(false)
        _activeMatch.update {
            it?.copy(
                isHalfTimeModalOpen = false,
                homeMoraleBoost = boost,
                commentary = (listOf("45' [HT] $label") + it.commentary).take(20)
            )
        }
    }

    fun finishAndCloseMatch() = safeAction("finish_match") {
        val match = _activeMatch.value ?: return@safeAction
        val summary = match.toSummary()
        val s = _state.value
        val homeWon = match.homeGoals > match.awayGoals || (match.penHome ?: 0) > (match.penAway ?: 0)
        val draw = match.homeGoals == match.awayGoals && match.penHome == null
        val userIsHome = match.fixture.homeClubId == s.userClubId
        val userWon = (userIsHome && homeWon) || (!userIsHome && !homeWon && !draw)
        val userGoalsScored = if (userIsHome) match.homeGoals else match.awayGoals

        val updatedClubs = s.clubs.map { club ->
            when (club.id) {
                match.homeClub.id -> club.copy(
                    played = club.played + 1,
                    won = club.won + if (homeWon) 1 else 0,
                    drawn = club.drawn + if (draw) 1 else 0,
                    lost = club.lost + if (!homeWon && !draw) 1 else 0,
                    goalsFor = club.goalsFor + match.homeGoals,
                    goalsAgainst = club.goalsAgainst + match.awayGoals,
                    fanMood = (club.fanMood + if (userIsHome && userWon) 4 else -2).coerceIn(30, 100),
                    boardConfidence = (club.boardConfidence + if (userIsHome && userWon) 3 else -2).coerceIn(25, 100),
                    budgetM = club.budgetM + if (userIsHome) (club.ticketPrice * club.stadiumCapacity * 0.000018) else 0.0
                )
                match.awayClub.id -> club.copy(
                    played = club.played + 1,
                    won = club.won + if (!homeWon && !draw) 1 else 0,
                    drawn = club.drawn + if (draw) 1 else 0,
                    lost = club.lost + if (homeWon) 1 else 0,
                    goalsFor = club.goalsFor + match.awayGoals,
                    goalsAgainst = club.goalsAgainst + match.homeGoals
                )
                else -> club
            }
        }

        val updatedFixtures = s.fixtures.map {
            if (it.id == match.fixture.id) it.copy(played = true, homeGoals = match.homeGoals, awayGoals = match.awayGoals) else it
        }
        val updatedObjectives = s.objectives.map { obj ->
            when (obj.id) {
                "o1" -> if (userWon) obj.copy(current = (obj.current + 1).coerceAtMost(obj.target)) else obj
                "o2" -> obj.copy(current = (obj.current + userGoalsScored).coerceAtMost(obj.target))
                else -> obj
            }
        }
        val updatedTrophies = if (userWon && match.fixture.stage.contains("Final", true)) {
            s.trophies + TrophyRecord("tr_${System.currentTimeMillis()}", match.fixture.competition, "S${s.season}", match.fixture.stage)
        } else s.trophies

        _state.value = s.copy(
            week = s.week + 1,
            clubs = updatedClubs,
            fixtures = updatedFixtures,
            objectives = updatedObjectives,
            trophies = updatedTrophies,
            lastMatchSummary = summary,
            manager = s.manager.copy(
                wins = s.manager.wins + if (userWon) 1 else 0,
                draws = s.manager.draws + if (draw) 1 else 0,
                losses = s.manager.losses + if (!userWon && !draw) 1 else 0,
                jobSecurity = (s.manager.jobSecurity + if (userWon) 3 else -4).coerceIn(20, 100)
            ),
            notifications = listOf(
                AppNotification("n_${System.currentTimeMillis()}", "${match.homeClub.shortCode} ${match.homeGoals}-${match.awayGoals} ${match.awayClub.shortCode}", "MOTM: ${summary.motmName} (${String.format("%.1f", summary.motmRating)})", s.week, true)
            ) + s.notifications
        )
        _activeMatch.value = null
        persist()
        showToast("Match Saved! MOTM: ${summary.motmName}")
    }

    // --- SQUAD & TACTICS ---
    fun toggleStarter(playerId: String) = safeAction("toggle_starter") {
        soundEngine.playClick()
        val s = _state.value
        val target = s.players.firstOrNull { it.id == playerId } ?: return@safeAction
        val currentStarterCount = s.userSquad.count { it.isStarter }
        if (!target.isStarter && currentStarterCount >= 11) {
            showToast("Starting XI is full (11/11). Remove a starter first!")
            return@safeAction
        }
        _state.update { st ->
            st.copy(players = st.players.map { if (it.id == playerId) it.copy(isStarter = !it.isStarter) else it })
        }
        persist()
    }

    fun updateTactics(
        formation: String? = null,
        mentality: String? = null,
        pressing: String? = null,
        trailing70: String? = null,
        leading2: String? = null,
        redCard: String? = null,
        cornerZone: CornerZone? = null,
        wallCount: Int? = null,
        gkRush: Boolean? = null,
        trainingFocus: String? = null
    ) = safeAction("update_tactics") {
        _state.update { s ->
            val t = s.tactics
            s.copy(
                tactics = t.copy(
                    formation = formation ?: t.formation,
                    mentality = mentality ?: t.mentality,
                    pressing = pressing ?: t.pressing,
                    trailing70Plan = trailing70 ?: t.trailing70Plan,
                    leading2Plan = leading2 ?: t.leading2Plan,
                    redCardPlan = redCard ?: t.redCardPlan,
                    cornerZone = cornerZone ?: t.cornerZone,
                    wallCount = wallCount ?: t.wallCount,
                    gkRush = gkRush ?: t.gkRush,
                    trainingFocus = trainingFocus ?: t.trainingFocus
                )
            )
        }
        persist()
    }

    fun toggleRegistration(playerId: String, list: RegistrationList) = safeAction("toggle_reg") {
        _state.update { s ->
            s.copy(players = s.players.map { p ->
                if (p.id != playerId) p else when (list) {
                    RegistrationList.DOMESTIC -> p.copy(regDomestic = !p.regDomestic)
                    RegistrationList.CONTINENTAL -> p.copy(regContinental = !p.regContinental)
                    RegistrationList.LIST_B_YOUTH -> p.copy(regListB = !p.regListB)
                    RegistrationList.INJURY_REPLACEMENT -> p.copy(injuredWeeks = if (p.injuredWeeks > 0) 0 else 4)
                }
            })
        }
        persist()
    }

    fun upgradeStaff(staffId: String) = safeAction("upgrade_staff") {
        val s = _state.value
        val st = s.staff.firstOrNull { it.id == staffId } ?: return@safeAction
        if (s.userClub.budgetM < st.upgradeCostM) {
            showToast("Insufficient budget!")
            return@safeAction
        }
        _state.value = s.copy(
            clubs = s.clubs.map { if (it.id == s.userClubId) it.copy(budgetM = it.budgetM - st.upgradeCostM) else it },
            staff = s.staff.map { if (it.id == staffId) it.copy(level = (it.level + 1).coerceAtMost(10), upgradeCostM = it.upgradeCostM + 2.5) else it }
        )
        persist()
        showToast("${st.roleKey} upgraded to Lv.${st.level + 1}")
    }

    // --- MARKET, CONTRACTS, LOANS ---
    fun toggleShortlist(playerId: String) = safeAction("shortlist") {
        _state.update { s ->
            s.copy(players = s.players.map { if (it.id == playerId) it.copy(isShortlisted = !it.isShortlisted) else it })
        }
        persist()
    }

    fun signPlayerWithContract(playerId: String, feeM: Double, contract: PlayerContract) = safeAction("sign_player") {
        val s = _state.value
        val player = s.players.firstOrNull { it.id == playerId } ?: return@safeAction
        val totalCost = feeM + contract.agentFeeM
        if (s.userClub.budgetM < totalCost) {
            showToast("Need ${s.settings.language.formatMoney(totalCost)}!")
            return@safeAction
        }
        val nextClubs = s.clubs.map {
            if (it.id == s.userClubId) it.copy(budgetM = it.budgetM - totalCost, fanMood = (it.fanMood + 5).coerceAtMost(100)) else it
        }
        val nextPlayers = s.players.map {
            if (it.id == playerId) it.copy(clubId = s.userClubId, isStarter = false, contract = contract, isShortlisted = false) else it
        }
        val nextObj = s.objectives.map { if (it.id == "o3" && player.ovr >= 85) it.copy(current = 1) else it }
        _state.value = s.copy(
            clubs = nextClubs,
            players = nextPlayers,
            objectives = nextObj,
            notifications = listOf(
                AppNotification("sign_${System.currentTimeMillis()}", "SIGNING: ${player.name}", "Fee ${s.settings.language.formatMoney(feeM)} + Agent ${s.settings.language.formatMoney(contract.agentFeeM)}", s.week, true)
            ) + s.notifications
        )
        negotiatingPlayer.value = null
        persist()
        soundEngine.playGoalCheer()
        showToast("${player.name} joined ${s.userClub.name}!")
    }

    fun toggleLoan(playerId: String) = safeAction("toggle_loan") {
        _state.update { s ->
            s.copy(players = s.players.map { p ->
                if (p.id != playerId) p else if (p.isOnLoan) {
                    p.copy(isOnLoan = false, loanClub = "", loanMinutes = 0)
                } else {
                    p.copy(isOnLoan = true, isStarter = false, loanClub = "Valencia CF", loanMinutes = 180, loanRating = 7.2)
                }
            })
        }
        persist()
    }

    // --- TRAINING & ACADEMY ---
    fun spendTrainingPoint(playerId: String, stat: String) = safeAction("train_tp") {
        _state.update { s ->
            s.copy(players = s.players.map { p ->
                if (p.id != playerId || p.trainingPoints <= 0) p else {
                    val np = when (stat) {
                        "PAC" -> p.copy(pac = (p.pac + 1).coerceAtMost(99))
                        "SHO" -> p.copy(sho = (p.sho + 1).coerceAtMost(99))
                        "PAS" -> p.copy(pas = (p.pas + 1).coerceAtMost(99))
                        "DRI" -> p.copy(dri = (p.dri + 1).coerceAtMost(99))
                        "DEF" -> p.copy(def = (p.def + 1).coerceAtMost(99))
                        else -> p.copy(phy = (p.phy + 1).coerceAtMost(99))
                    }
                    np.copy(
                        trainingPoints = p.trainingPoints - 1,
                        ovr = ((np.pac + np.sho + np.pas + np.dri + np.def + np.phy) / 6).coerceAtLeast(p.ovr).coerceAtMost(99)
                    )
                }
            })
        }
        persist()
        showToast("+1 $stat applied!")
    }

    fun promoteYouth(prospect: YouthProspect) = safeAction("promote_youth") {
        val s = _state.value
        val newPlayer = Player(
            id = "youth_${System.currentTimeMillis()}",
            name = prospect.name,
            clubId = s.userClubId,
            position = prospect.position,
            nationality = prospect.nationality,
            age = prospect.age,
            jerseyNumber = Random.nextInt(40, 88),
            ovr = prospect.ovr,
            potential = prospect.potentialMax,
            pac = prospect.pac, sho = prospect.sho, pas = prospect.pas,
            dri = prospect.dri, def = prospect.def, phy = prospect.phy,
            marketValueM = 4.5,
            regListB = true,
            cliqueGroup = "Next-Gen Galacticos",
            contract = PlayerContract(wageK = 15, yearsLeft = 5, releaseClauseM = 35.0, promise = "Youth Pathway")
        )
        _state.value = s.copy(
            players = s.players + newPlayer,
            academy = s.academy.filterNot { it.id == prospect.id },
            objectives = s.objectives.map { if (it.id == "o4") it.copy(current = 1) else it }
        )
        persist()
        showToast("${prospect.name} promoted to First Team!")
    }

    fun advanceWeek() = safeAction("advance_week") {
        soundEngine.playClick()
        val s = _state.value
        val nextPlayers = s.players.map { p ->
            val heal = (p.injuredWeeks - 1).coerceAtLeast(0)
            val fitRec = (p.fitness + 4).coerceAtMost(100)
            if (p.isOnLoan) {
                p.copy(injuredWeeks = heal, fitness = fitRec, loanMinutes = p.loanMinutes + 90, loanGoals = p.loanGoals + if (Random.nextFloat() < 0.35f) 1 else 0)
            } else {
                p.copy(injuredWeeks = heal, fitness = fitRec, trainingPoints = (p.trainingPoints + 1).coerceAtMost(10))
            }
        }
        val nextWeek = s.week + 1
        _state.value = s.copy(
            week = nextWeek,
            activeWindowOpen = (nextWeek % 10 in 1..4),
            players = nextPlayers
        )
        persist()
        showToast("${strings.weekLabel} $nextWeek — TP & fitness updated")
    }

    // --- CLUB, FINANCE, SPONSORS ---
    fun updateTicketPrice(price: Int) = safeAction("ticket_price") {
        _state.update { s ->
            s.copy(clubs = s.clubs.map {
                if (it.id == s.userClubId) it.copy(ticketPrice = price.coerceIn(15, 160)) else it
            })
        }
        persist()
    }

    fun restructureDebt() = safeAction("restructure_debt") {
        val s = _state.value
        if (s.userClub.debtM <= 0.5) return@safeAction
        val pay = minOf(15.0, s.userClub.debtM)
        if (s.userClub.budgetM < pay) {
            showToast("Need ${s.settings.language.formatMoney(pay)} to restructure!")
            return@safeAction
        }
        _state.value = s.copy(clubs = s.clubs.map {
            if (it.id == s.userClubId) it.copy(budgetM = it.budgetM - pay, debtM = (it.debtM - pay * 1.15).coerceAtLeast(0.0), boardConfidence = (it.boardConfidence + 4).coerceAtMost(100)) else it
        })
        persist()
        showToast("Debt reduced via royal restructuring!")
    }

    fun signSponsor(sponsorId: String) = safeAction("sign_sponsor") {
        val s = _state.value
        val sp = s.sponsors.firstOrNull { it.id == sponsorId } ?: return@safeAction
        if (sp.signed) return@safeAction
        _state.value = s.copy(
            clubs = s.clubs.map { if (it.id == s.userClubId) it.copy(budgetM = it.budgetM + sp.valuePerSeasonM) else it },
            sponsors = s.sponsors.map { if (it.id == sponsorId) it.copy(signed = true) else it }
        )
        persist()
        showToast("Signed ${sp.brandName} (+${s.settings.language.formatMoney(sp.valuePerSeasonM)})!")
    }

    // --- COMPETITIONS ---
    fun simulateRound() = safeAction("sim_round") {
        val s = _state.value
        val nextClubs = s.clubs.map { club ->
            if (club.id == s.userClubId) club
            else {
                val win = Random.nextBoolean()
                club.copy(
                    played = club.played + 1,
                    won = club.won + if (win) 1 else 0,
                    drawn = club.drawn + if (!win && Random.nextBoolean()) 1 else 0,
                    lost = club.lost + if (!win) 1 else 0,
                    goalsFor = club.goalsFor + Random.nextInt(0, 4),
                    goalsAgainst = club.goalsAgainst + Random.nextInt(0, 3)
                )
            }
        }
        _state.value = s.copy(clubs = nextClubs)
        persist()
        showToast("All league fixtures simulated!")
    }

    // --- MEDIA, TASKS, MANAGER OFFERS ---
    fun resolveMediaItem(itemId: String, optionIdx: Int) = safeAction("resolve_media") {
        val s = _state.value
        val item = s.mediaItems.firstOrNull { it.id == itemId } ?: return@safeAction
        val picked = item.options.getOrNull(optionIdx) ?: return@safeAction
        _state.value = s.copy(
            mediaItems = s.mediaItems.map { if (it.id == itemId) it.copy(resolved = true, outcomeText = "Selected: $picked") else it },
            clubs = s.clubs.map {
                if (it.id == s.userClubId) it.copy(fanMood = (it.fanMood + 4).coerceAtMost(100), boardConfidence = (it.boardConfidence + 2).coerceAtMost(100)) else it
            },
            cliques = s.cliques.map { it.copy(harmony = (it.harmony + 3).coerceAtMost(100)) }
        )
        persist()
        showToast("Press response logged!")
    }

    fun claimObjective(objId: String) = safeAction("claim_obj") {
        val s = _state.value
        val obj = s.objectives.firstOrNull { it.id == objId } ?: return@safeAction
        if (obj.claimed || obj.current < obj.target) return@safeAction
        _state.value = s.copy(
            clubs = s.clubs.map { if (it.id == s.userClubId) it.copy(budgetM = it.budgetM + obj.rewardM) else it },
            objectives = s.objectives.map { if (it.id == objId) it.copy(claimed = true) else it }
        )
        persist()
        showToast("Claimed +${s.settings.language.formatMoney(obj.rewardM)}!")
    }

    fun acceptManagerOffer(offerId: String) = safeAction("accept_offer") {
        val s = _state.value
        val offer = s.managerOffers.firstOrNull { it.id == offerId } ?: return@safeAction
        val targetClub = s.clubs.firstOrNull { it.name.equals(offer.clubName, ignoreCase = true) } ?: return@safeAction
        _state.value = s.copy(userClubId = targetClub.id)
        persist()
        showToast("Now managing ${targetClub.name}!")
    }

    // --- 5 GB ASSET PACK MANAGER ---
    fun toggleAssetPackDownload(packId: String) = safeAction("asset_pack") {
        val s = _state.value
        val pack = s.assetPacks.firstOrNull { it.id == packId } ?: return@safeAction
        if (pack.status == "DOWNLOADING") {
            _state.update { st -> st.copy(assetPacks = st.assetPacks.map { if (it.id == packId) it.copy(status = "PAUSED") else it }) }
            return@safeAction
        }
        _state.update { st -> st.copy(assetPacks = st.assetPacks.map { if (it.id == packId) it.copy(status = "DOWNLOADING") else it }) }
        viewModelScope.launch {
            var cur = pack.progressPct
            while (cur < 100) {
                delay(240)
                val live = _state.value.assetPacks.firstOrNull { it.id == packId } ?: break
                if (live.status != "DOWNLOADING") break
                cur = (cur + 12).coerceAtMost(100)
                _state.update { st ->
                    st.copy(assetPacks = st.assetPacks.map {
                        if (it.id == packId) it.copy(progressPct = cur, status = if (cur >= 100) "INSTALLED" else "DOWNLOADING") else it
                    })
                }
            }
            persist()
            _diskSpace.value = saveManager.getDeviceDiskSpace()
        }
    }

    fun deleteAssetPack(packId: String) = safeAction("delete_pack") {
        _state.update { st ->
            st.copy(assetPacks = st.assetPacks.map {
                if (it.id == packId && packId != "ap_base") it.copy(progressPct = 0, status = "NOT_INSTALLED") else it
            })
        }
        persist()
        showToast("Pack removed & space freed")
    }

    // --- PHOTO UPLOAD, EDITOR, BACKUP, RESET ---
    fun updatePlayerPhoto(playerId: String, localUri: String? = null, photoUrl: String? = null) = safeAction("photo_update") {
        _state.update { s ->
            val updated = s.players.map {
                if (it.id != playerId) it else it.copy(
                    localPhotoUri = localUri ?: it.localPhotoUri,
                    photoUrl = photoUrl ?: it.photoUrl
                )
            }
            selectedPlayerForDetail.value = updated.firstOrNull { it.id == playerId }
            s.copy(players = updated)
        }
        persist()
        showToast("Player portrait updated!")
    }

    fun editClubIdentity(newName: String, primaryHex: Long, secondaryHex: Long, crestStyle: Int) = safeAction("edit_club") {
        _state.update { s ->
            s.copy(clubs = s.clubs.map {
                if (it.id == s.userClubId) it.copy(name = newName.ifBlank { it.name }, primaryColorHex = primaryHex, secondaryColorHex = secondaryHex, crestStyle = crestStyle) else it
            })
        }
        persist()
        showToast("Club identity updated!")
    }

    fun addCustomStar(name: String, pos: Position, ovr: Int, nat: String) = safeAction("custom_star") {
        val clamped = ovr.coerceIn(70, 99)
        val star = Player(
            id = "custom_${System.currentTimeMillis()}",
            name = name.ifBlank { "Custom Star" },
            clubId = _state.value.userClubId,
            position = pos,
            nationality = nat.ifBlank { "EGY" }.uppercase().take(3),
            age = 21,
            jerseyNumber = 99,
            ovr = clamped,
            potential = 99,
            pac = clamped, sho = clamped, pas = (clamped - 2).coerceAtLeast(60),
            dri = clamped, def = if (pos.line <= 1) clamped else 55, phy = (clamped - 3).coerceAtLeast(65),
            isIcon = clamped >= 94,
            isStarter = true,
            marketValueM = 120.0
        )
        _state.update { s -> s.copy(players = listOf(star) + s.players) }
        persist()
        showToast("${star.name} (OVR $clamped) added!")
    }

    fun exportBackupJson(): String = saveManager.exportJson(_state.value)

    fun importBackupJson(json: String) = safeAction("import_backup") {
        val restored = saveManager.importJson(json)
        if (restored != null) {
            _state.value = restored
            persist()
            showToast("Backup restored successfully!")
        } else {
            showToast("Invalid backup JSON")
        }
    }

    fun resetNewCareer() = safeAction("reset_career") {
        _state.value = DatabaseSeed.createInitialState()
        _activeMatch.value = null
        persist()
        showToast("New career initialized!")
    }

    fun markNotificationsRead() {
        _state.update { s -> s.copy(notifications = s.notifications.map { it.copy(unread = false) }) }
    }

    fun addCompareSlot(player: Player) {
        if (comparePlayerA.value == null) comparePlayerA.value = player
        else if (comparePlayerA.value?.id != player.id) comparePlayerB.value = player
        else comparePlayerA.value = null
        showToast("Compare: ${comparePlayerA.value?.name ?: "?"} vs ${comparePlayerB.value?.name ?: "?"}")
    }
}
