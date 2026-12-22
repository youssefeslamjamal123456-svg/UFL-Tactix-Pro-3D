package com.example.model

import com.example.core.AppLanguage
import com.example.core.NavTab

enum class Position(val code: String, val line: Int) {
    GK("GK", 0),
    CB("CB", 1), LB("LB", 1), RB("RB", 1),
    CDM("CDM", 2), CM("CM", 2), CAM("CAM", 2),
    LW("LW", 3), RW("RW", 3), ST("ST", 3)
}

enum class CardTier {
    ICON_LEGEND,
    ROYAL_GOLD,   // 88+
    NEON_PURPLE,  // 82-87
    SILVER_DARK   // <82
}

enum class WeatherType {
    SUN, NIGHT, RAIN, FOG, WIND, HEAT
}

enum class GraphicsTier {
    ULTRA, BALANCED, LITE
}

enum class CameraMode {
    BROADCAST, TACTICAL_3D, GOAL_CAM, SLOW_MO_REPLAY
}

enum class TacticalShout {
    NONE, ATTACK, PRESS, POSSESSION, DEFEND, WINGS
}

enum class CornerZone {
    NEAR_POST, FAR_POST, EDGE_OF_BOX
}

enum class RegistrationList {
    DOMESTIC, CONTINENTAL, LIST_B_YOUTH, INJURY_REPLACEMENT
}

data class PlayerContract(
    val wageK: Int = 85,
    val yearsLeft: Int = 3,
    val releaseClauseM: Double = 60.0,
    val appearanceBonusK: Int = 15,
    val trophyBonusM: Double = 2.0,
    val sellOnPct: Int = 10,
    val agentFeeM: Double = 3.5,
    val promise: String = "Key Starter"
)

data class Player(
    val id: String,
    val name: String,
    val clubId: String,
    val position: Position,
    val nationality: String,
    val age: Int,
    val jerseyNumber: Int,
    val ovr: Int,
    val potential: Int,
    val pac: Int,
    val sho: Int,
    val pas: Int,
    val dri: Int,
    val def: Int,
    val phy: Int,
    val fitness: Int = 94,
    val morale: Int = 86,
    val marketValueM: Double = 35.0,
    val goals: Int = 0,
    val assists: Int = 0,
    val appearances: Int = 0,
    val yellowCards: Int = 0,
    val redCardSuspended: Boolean = false,
    val injuredWeeks: Int = 0,
    val isIcon: Boolean = false,
    val isStarter: Boolean = false,
    val isShortlisted: Boolean = false,
    val isOnLoan: Boolean = false,
    val loanClub: String = "",
    val loanMinutes: Int = 0,
    val loanGoals: Int = 0,
    val loanRating: Double = 7.0,
    val cliqueGroup: String = "Core Leaders",
    val photoUrl: String = "",
    val localPhotoUri: String = "",
    val trainingPoints: Int = 2,
    val regDomestic: Boolean = true,
    val regContinental: Boolean = true,
    val regListB: Boolean = false,
    val contract: PlayerContract = PlayerContract()
) {
    val tier: CardTier
        get() = when {
            isIcon -> CardTier.ICON_LEGEND
            ovr >= 88 -> CardTier.ROYAL_GOLD
            ovr >= 82 -> CardTier.NEON_PURPLE
            else -> CardTier.SILVER_DARK
        }

    val isAvailable: Boolean
        get() = injuredWeeks == 0 && !redCardSuspended && !isOnLoan
}

data class YouthProspect(
    val id: String,
    val name: String,
    val position: Position,
    val nationality: String,
    val age: Int,
    val ovr: Int,
    val potentialMin: Int,
    val potentialMax: Int,
    val scoutNote: String,
    val pac: Int,
    val sho: Int,
    val pas: Int,
    val dri: Int,
    val def: Int,
    val phy: Int
)

data class Club(
    val id: String,
    val name: String,
    val shortCode: String,
    val leagueName: String,
    val primaryColorHex: Long,
    val secondaryColorHex: Long,
    val crestStyle: Int = 0,
    val ovr: Int,
    val budgetM: Double,
    val debtM: Double = 45.0,
    val wageCapK: Int = 3400,
    val stadiumName: String,
    val stadiumCapacity: Int = 78000,
    val ticketPrice: Int = 55,
    val seasonTicketsSold: Int = 54000,
    val fanMood: Int = 82,
    val boardConfidence: Int = 84,
    val trophiesCount: Int = 0,
    val played: Int = 0,
    val won: Int = 0,
    val drawn: Int = 0,
    val lost: Int = 0,
    val goalsFor: Int = 0,
    val goalsAgainst: Int = 0,
    val h2hBonus: Int = 0
) {
    val points: Int get() = won * 3 + drawn
    val goalDiff: Int get() = goalsFor - goalsAgainst
}

data class TacticConfig(
    val formation: String = "4-3-3",
    val mentality: String = "Attacking",
    val pressing: String = "High Press",
    val tempo: String = "Fast",
    val trailing70Plan: String = "All-Out Attack (3-4-3)",
    val leading2Plan: String = "Control & Low Block (5-4-1)",
    val redCardPlan: String = "Compact 4-4-1 Counter",
    val cornerZone: CornerZone = CornerZone.NEAR_POST,
    val wallCount: Int = 4,
    val gkRush: Boolean = true,
    val trainingFocus: String = "Balanced"
)

data class StaffMember(
    val id: String,
    val roleKey: String,
    val name: String,
    val level: Int,
    val boostLabel: String,
    val upgradeCostM: Double
)

data class SponsorOffer(
    val id: String,
    val slot: String, // Kit, Sleeve, Training, Stadium
    val brandName: String,
    val valuePerSeasonM: Double,
    val bonusClause: String,
    val signed: Boolean = false
)

data class MediaItem(
    val id: String,
    val category: String, // Press, Leak, Rumor
    val headline: String,
    val question: String,
    val options: List<String>,
    val resolved: Boolean = false,
    val outcomeText: String = ""
)

data class CliqueTension(
    val id: String,
    val groupA: String,
    val groupB: String,
    val status: String,
    val harmony: Int, // 0..100
    val detail: String
)

data class ObjectiveItem(
    val id: String,
    val title: String,
    val category: String,
    val current: Int,
    val target: Int,
    val rewardM: Double,
    val claimed: Boolean = false
)

data class TrophyRecord(
    val id: String,
    val name: String,
    val season: String,
    val competition: String
)

data class ArchiveEntry(
    val title: String,
    val value: String,
    val subtitle: String
)

data class ManagerOffer(
    val id: String,
    val clubName: String,
    val leagueName: String,
    val budgetM: Double,
    val targetText: String
)

data class Fixture(
    val id: String,
    val week: Int,
    val homeClubId: String,
    val awayClubId: String,
    val competition: String,
    val stage: String = "League",
    val played: Boolean = false,
    val homeGoals: Int = 0,
    val awayGoals: Int = 0,
    val weather: WeatherType = WeatherType.NIGHT
)

data class AssetPack(
    val id: String,
    val title: String,
    val leagueTag: String,
    val sizeMb: Int,
    val progressPct: Int = 0,
    val status: String = "NOT_INSTALLED" // NOT_INSTALLED, DOWNLOADING, PAUSED, INSTALLED
)

data class AppNotification(
    val id: String,
    val title: String,
    val body: String,
    val week: Int,
    val unread: Boolean = true
)

data class ManagerProfile(
    val name: String = "Youssef El-Masry",
    val level: Int = 14,
    val reputation: Int = 87,
    val wins: Int = 28,
    val draws: Int = 6,
    val losses: Int = 4,
    val jobSecurity: Int = 88,
    val preferredStyle: String = "Vertical Gegenpress"
)

data class MatchPlayerStat(
    val playerId: String,
    val name: String,
    val isHome: Boolean,
    val rating: Double,
    val goals: Int,
    val assists: Int
)

data class MatchSummary(
    val fixtureId: String,
    val homeName: String,
    val awayName: String,
    val homeGoals: Int,
    val awayGoals: Int,
    val motmName: String,
    val motmRating: Double,
    val possessionHome: Int,
    val shotsHome: Int,
    val shotsAway: Int,
    val xgHome: Double,
    val xgAway: Double,
    val playerStats: List<MatchPlayerStat>,
    val penHome: Int? = null,
    val penAway: Int? = null
)

data class DiagnosticInfo(
    val boundTabs: List<String> = NavTab.entries.map { it.key },
    val lastError: String = "",
    val lastSelfTestSummary: String = "",
    val selfTestPassedCount: Int = 11,
    val lastSaveTimestamp: Long = 0L
)

data class GameSettings(
    val language: AppLanguage = AppLanguage.AR,
    val graphicsTier: GraphicsTier = GraphicsTier.ULTRA,
    val fpsCap: Int = 120,
    val reduceThermalGlow: Boolean = false,
    val shadowsQuality: String = "High",
    val grassQuality: String = "Ultra 3D",
    val soundMuted: Boolean = false
)

data class GameState(
    val season: Int = 1,
    val week: Int = 1,
    val userClubId: String = "real_madrid",
    val clubs: List<Club> = emptyList(),
    val players: List<Player> = emptyList(),
    val academy: List<YouthProspect> = emptyList(),
    val fixtures: List<Fixture> = emptyList(),
    val tactics: TacticConfig = TacticConfig(),
    val staff: List<StaffMember> = emptyList(),
    val sponsors: List<SponsorOffer> = emptyList(),
    val mediaItems: List<MediaItem> = emptyList(),
    val cliques: List<CliqueTension> = emptyList(),
    val objectives: List<ObjectiveItem> = emptyList(),
    val trophies: List<TrophyRecord> = emptyList(),
    val archive: List<ArchiveEntry> = emptyList(),
    val managerOffers: List<ManagerOffer> = emptyList(),
    val manager: ManagerProfile = ManagerProfile(),
    val assetPacks: List<AssetPack> = emptyList(),
    val notifications: List<AppNotification> = emptyList(),
    val settings: GameSettings = GameSettings(),
    val diagnostics: DiagnosticInfo = DiagnosticInfo(),
    val activeWindowOpen: Boolean = true,
    val uclStage: String = "Quarter-Finals (Leg 1)",
    val ffpFineIssued: Boolean = false,
    val lastMatchSummary: MatchSummary? = null,
    val activeTab: NavTab = NavTab.COMMAND
) {
    val userClub: Club
        get() = clubs.firstOrNull { it.id == userClubId } ?: clubs.first()

    val userSquad: List<Player>
        get() = players.filter { it.clubId == userClubId }

    val teamOvr: Int
        get() {
            val starters = userSquad.filter { it.isStarter }
            return if (starters.isNotEmpty()) starters.map { it.ovr }.average().toInt()
            else userSquad.take(11).map { it.ovr }.average().toInt().coerceAtLeast(70)
        }

    val totalWageK: Int
        get() = userSquad.sumOf { it.contract.wageK }

    val nextFixture: Fixture?
        get() = fixtures.firstOrNull { !it.played && (it.homeClubId == userClubId || it.awayClubId == userClubId) }
            ?: fixtures.firstOrNull { !it.played }
}
