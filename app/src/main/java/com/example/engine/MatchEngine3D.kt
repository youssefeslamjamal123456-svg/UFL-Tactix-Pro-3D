package com.example.engine

import com.example.core.UiStrings
import com.example.model.CameraMode
import com.example.model.Club
import com.example.model.Fixture
import com.example.model.MatchPlayerStat
import com.example.model.MatchSummary
import com.example.model.Player
import com.example.model.TacticConfig
import com.example.model.TacticalShout
import com.example.model.WeatherType
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

data class PlayerEntity3D(
    val id: String,
    val name: String,
    val jerseyNumber: Int,
    val isHome: Boolean,
    val isGk: Boolean,
    val baseX: Float,
    val baseZ: Float,
    val x: Float = baseX,
    val z: Float = baseZ,
    val vx: Float = 0f,
    val vz: Float = 0f,
    val animPhase: Float = 0f,
    val stamina: Float = 100f,
    val hasBall: Boolean = false,
    val celebrating: Boolean = false,
    val rating: Double = 6.6,
    val goals: Int = 0,
    val assists: Int = 0
)

data class Ball3D(
    val x: Float = 0f,
    val y: Float = 0.25f,
    val z: Float = 0f,
    val vx: Float = 0f,
    val vy: Float = 0f,
    val vz: Float = 0f,
    val spin: Float = 0f
)

data class ReplayFrame(
    val entities: List<PlayerEntity3D>,
    val ball: Ball3D,
    val minute: Int
)

data class LiveMatchState(
    val fixture: Fixture,
    val homeClub: Club,
    val awayClub: Club,
    val minute: Int = 0,
    val clockSeconds: Float = 0f,
    val isPaused: Boolean = false,
    val isHalfTimeModalOpen: Boolean = false,
    val halfTimeDone: Boolean = false,
    val isFinished: Boolean = false,
    val speedMultiplier: Int = 1, // 1, 2, 4
    val cameraMode: CameraMode = CameraMode.BROADCAST,
    val activeShout: TacticalShout = TacticalShout.NONE,
    val homeGoals: Int = 0,
    val awayGoals: Int = 0,
    val possessionHomeTicks: Int = 1,
    val possessionTotalTicks: Int = 2,
    val shotsHome: Int = 0,
    val shotsAway: Int = 0,
    val onTargetHome: Int = 0,
    val onTargetAway: Int = 0,
    val xgHome: Double = 0.0,
    val xgAway: Double = 0.0,
    val cornersHome: Int = 0,
    val cornersAway: Int = 0,
    val foulsHome: Int = 0,
    val foulsAway: Int = 0,
    val yellowHome: Int = 0,
    val yellowAway: Int = 0,
    val subsRemaining: Int = 5,
    val entities: List<PlayerEntity3D> = emptyList(),
    val ball: Ball3D = Ball3D(),
    val commentary: List<String> = emptyList(),
    val goalBannerText: String = "",
    val goalBannerTimer: Float = 0f,
    val lastScorerIsHome: Boolean = true,
    val netShakeSide: Int = 0, // -1 left goal, +1 right goal
    val netShakeTimer: Float = 0f,
    val autoTacticTriggered: String = "",
    val replayFrames: List<ReplayFrame> = emptyList(),
    val isReplayingGoal: Boolean = false,
    val replayCursor: Int = 0,
    val homeMoraleBoost: Float = 1.0f,
    val penHome: Int? = null,
    val penAway: Int? = null,
    val weather: WeatherType = WeatherType.NIGHT
) {
    val possessionHomePct: Int
        get() = ((possessionHomeTicks.toFloat() / possessionTotalTicks.coerceAtLeast(1)) * 100f)
            .toInt().coerceIn(28, 72)

    fun toSummary(): MatchSummary {
        val allStats = entities.map {
            MatchPlayerStat(it.id, it.name, it.isHome, it.rating, it.goals, it.assists)
        }.sortedByDescending { it.rating }
        val motm = allStats.firstOrNull()
        return MatchSummary(
            fixtureId = fixture.id,
            homeName = homeClub.name,
            awayName = awayClub.name,
            homeGoals = homeGoals,
            awayGoals = awayGoals,
            motmName = motm?.name ?: "Kylian Mbappe",
            motmRating = motm?.rating ?: 8.4,
            possessionHome = possessionHomePct,
            shotsHome = shotsHome,
            shotsAway = shotsAway,
            xgHome = xgHome,
            xgAway = xgAway,
            playerStats = allStats.take(12),
            penHome = penHome,
            penAway = penAway
        )
    }
}

object MatchEngine3D {
    private const val HALF_LENGTH = 52.5f
    private const val HALF_WIDTH = 34.0f

    fun createInitialState(
        fixture: Fixture,
        homeClub: Club,
        awayClub: Club,
        homePlayers: List<Player>,
        awayPlayers: List<Player>,
        strings: UiStrings
    ): LiveMatchState {
        val homeXi = pickXi(homePlayers, homeClub.name, true)
        val awayXi = pickXi(awayPlayers, awayClub.name, false)
        return LiveMatchState(
            fixture = fixture,
            homeClub = homeClub,
            awayClub = awayClub,
            weather = fixture.weather,
            entities = homeXi + awayXi,
            ball = Ball3D(0f, 0.3f, 0f),
            commentary = listOf("0' ${strings.commentaryKickoff}"),
            goalBannerText = "",
            goalBannerTimer = 0f
        )
    }

    private fun pickXi(players: List<Player>, clubName: String, isHome: Boolean): List<PlayerEntity3D> {
        val formationOffsets = listOf(
            -47f to 0f,    // GK
            -33f to -19f,  // LB
            -36f to -7f,   // CB
            -36f to 7f,    // CB
            -33f to 19f,   // RB
            -18f to -11f,  // CM
            -21f to 0f,    // CDM
            -18f to 11f,   // CM
            -6f to -20f,   // LW
            -4f to 0f,     // ST
            -6f to 20f     // RW
        )
        val sorted = players.sortedByDescending { (if (it.isStarter) 100 else 0) + it.ovr }
        val sign = if (isHome) 1f else -1f
        return formationOffsets.mapIndexed { idx, (ox, oz) ->
            val p = sorted.getOrNull(idx)
            val x = ox * sign
            val z = oz * sign
            PlayerEntity3D(
                id = p?.id ?: "${if (isHome) "h" else "a"}_$idx",
                name = p?.name ?: "$clubName #$idx",
                jerseyNumber = p?.jerseyNumber ?: (idx + 1),
                isHome = isHome,
                isGk = idx == 0,
                baseX = x,
                baseZ = z,
                hasBall = (isHome && idx == 9)
            )
        }
    }

    fun step(
        state: LiveMatchState,
        dtSeconds: Float,
        tactics: TacticConfig,
        strings: UiStrings,
        onGoal: () -> Unit,
        onWhistle: (Boolean) -> Unit,
        onKick: () -> Unit
    ): LiveMatchState {
        if (state.isPaused || state.isHalfTimeModalOpen || state.isFinished) return state

        // Replay mode playback
        if (state.isReplayingGoal && state.replayFrames.isNotEmpty()) {
            val nextIdx = state.replayCursor + 1
            return if (nextIdx >= state.replayFrames.size) {
                state.copy(isReplayingGoal = false, replayCursor = 0, cameraMode = CameraMode.BROADCAST)
            } else {
                val frame = state.replayFrames[nextIdx]
                state.copy(
                    replayCursor = nextIdx,
                    entities = frame.entities,
                    ball = frame.ball
                )
            }
        }

        val simDt = (dtSeconds * state.speedMultiplier).coerceAtMost(0.14f)
        val newClock = state.clockSeconds + simDt * 1.4f // ~65s real time at 1x -> 90'
        val newMinute = (newClock / 1.0f).toInt().coerceAtMost(90)

        // Halftime pause trigger
        if (newMinute >= 45 && !state.halfTimeDone) {
            onWhistle(false)
            return state.copy(
                minute = 45,
                clockSeconds = 45f,
                halfTimeDone = true,
                isHalfTimeModalOpen = true,
                commentary = (listOf("45' ${strings.commentaryHalfTime}") + state.commentary).take(20)
            )
        }

        // Weather modifiers
        val passSpeedFactor = when (state.weather) {
            WeatherType.RAIN -> 0.86f
            WeatherType.FOG -> 0.94f
            else -> 1f
        }
        val staminaDrainMult = if (state.weather == WeatherType.HEAT) 1.55f else 1.0f
        val windDriftZ = if (state.weather == WeatherType.WIND) 1.8f * sin(newClock * 0.7f) else 0f

        var homeGoals = state.homeGoals
        var awayGoals = state.awayGoals
        var shotsHome = state.shotsHome
        var shotsAway = state.shotsAway
        var onTargetHome = state.onTargetHome
        var onTargetAway = state.onTargetAway
        var xgHome = state.xgHome
        var xgAway = state.xgAway
        var cornersHome = state.cornersHome
        var cornersAway = state.cornersAway
        var foulsHome = state.foulsHome
        var foulsAway = state.foulsAway
        var yellowHome = state.yellowHome
        var yellowAway = state.yellowAway
        var possHome = state.possessionHomeTicks
        var possTotal = state.possessionTotalTicks
        var goalBanner = state.goalBannerText
        var goalTimer = (state.goalBannerTimer - dtSeconds).coerceAtLeast(0f)
        var lastScorerHome = state.lastScorerIsHome
        if (goalTimer == 0f) goalBanner = ""
        var netSide = state.netShakeSide
        var netTimer = (state.netShakeTimer - dtSeconds).coerceAtLeast(0f)
        if (netTimer == 0f) netSide = 0
        var newCommentary = state.commentary
        var autoTactic = state.autoTacticTriggered

        // Conditional match-state auto-tactics
        if (newMinute >= 70 && homeGoals < awayGoals && autoTactic != tactics.trailing70Plan) {
            autoTactic = tactics.trailing70Plan
            newCommentary = (listOf("$newMinute' [AUTO] ${tactics.trailing70Plan}") + newCommentary).take(20)
        } else if (homeGoals - awayGoals >= 2 && autoTactic != tactics.leading2Plan) {
            autoTactic = tactics.leading2Plan
            newCommentary = (listOf("$newMinute' [AUTO] ${tactics.leading2Plan}") + newCommentary).take(20)
        }

        // Shout attack modifiers
        val homeAtkShift = when (state.activeShout) {
            TacticalShout.ATTACK -> 12f
            TacticalShout.PRESS -> 8f
            TacticalShout.DEFEND -> -9f
            TacticalShout.WINGS -> 5f
            else -> if (autoTactic == tactics.trailing70Plan) 10f else 0f
        }

        // Move ball with simple gravity + bounce + wind
        var bx = state.ball.x + state.ball.vx * simDt * passSpeedFactor
        var by = state.ball.y + state.ball.vy * simDt
        var bz = state.ball.z + (state.ball.vz + windDriftZ * (if (by > 1.2f) 1f else 0f)) * simDt
        var bvx = state.ball.vx * (1f - 1.2f * simDt)
        var bvy = state.ball.vy - 9.8f * simDt
        var bvz = state.ball.vz * (1f - 1.2f * simDt)

        if (by < 0.25f) {
            by = 0.25f
            bvy = if (bvy < -2f) -bvy * 0.42f else 0f
        }
        if (bz > HALF_WIDTH - 1f || bz < -(HALF_WIDTH - 1f)) {
            bz = bz.coerceIn(-(HALF_WIDTH - 1f), HALF_WIDTH - 1f)
            bvz = -bvz * 0.6f
        }

        // Determine ball carrier
        val currentCarrier = state.entities.firstOrNull { it.hasBall }
        if (currentCarrier != null) {
            if (currentCarrier.isHome) possHome++
            possTotal++
            bx = currentCarrier.x + (if (currentCarrier.isHome) 0.9f else -0.9f)
            bz = currentCarrier.z
        }

        // Update 22 players smoothly around tactical anchors & ball
        val tWave = newClock * 1.15f
        val updatedEntities = state.entities.mapIndexed { idx, p ->
            val phase = p.animPhase + simDt * (5.5f + idx % 3)
            val isHome = p.isHome
            val shiftX = if (isHome) homeAtkShift else 0f
            val ballPull = if (p.isGk) 0.08f else if (p.hasBall) 0.65f else 0.42f
            val targetX = if (p.isGk) {
                p.baseX
            } else {
                (p.baseX + shiftX + (bx - p.baseX) * ballPull + sin(tWave + idx * 0.9f) * 6.5f)
                    .coerceIn(-HALF_LENGTH + 4f, HALF_LENGTH - 4f)
            }
            val targetZ = if (p.isGk) {
                (bz * 0.26f).coerceIn(-6.5f, 6.5f)
            } else {
                (p.baseZ + (bz - p.baseZ) * ballPull + cos(tWave * 0.8f + idx * 1.3f) * 7.2f)
                    .coerceIn(-HALF_WIDTH + 3f, HALF_WIDTH - 3f)
            }
            val dx = targetX - p.x
            val dz = targetZ - p.z
            val dist = sqrt(dx * dx + dz * dz).coerceAtLeast(0.01f)
            val maxSpeed = (if (p.hasBall) 9.8f else 8.6f) * (0.75f + 0.25f * (p.stamina / 100f))
            val moveX = if (dist > 0.3f) (dx / dist) * minOf(dist, maxSpeed * simDt) else 0f
            val moveZ = if (dist > 0.3f) (dz / dist) * minOf(dist, maxSpeed * simDt) else 0f
            p.copy(
                x = p.x + moveX,
                z = p.z + moveZ,
                vx = moveX / simDt.coerceAtLeast(0.01f),
                vz = moveZ / simDt.coerceAtLeast(0.01f),
                animPhase = phase,
                stamina = (p.stamina - simDt * 0.14f * staminaDrainMult).coerceAtLeast(42f),
                celebrating = goalTimer > 0f && (isHome == lastScorerHome)
            )
        }.toMutableList()

        // Discrete tactical events on random tick probability scaled by minute progression
        if (newMinute > state.minute && goalTimer <= 0f) {
            val roll = Random.nextFloat()
            val homeAttackAdvantage = ((state.homeClub.ovr - state.awayClub.ovr) * 0.014f) +
                (state.homeMoraleBoost - 1f) * 0.25f +
                (if (state.activeShout == TacticalShout.ATTACK) 0.05f else 0f)
            val weatherSlipChance = if (state.weather == WeatherType.RAIN) 0.06f else 0f

            when {
                roll < weatherSlipChance -> {
                    val slipIdx = Random.nextInt(updatedEntities.size)
                    val p = updatedEntities[slipIdx]
                    newCommentary = (listOf("$newMinute' ${String.format(strings.commentarySlip, p.name)}") + newCommentary).take(20)
                }
                roll < 0.095f + homeAttackAdvantage.coerceAtLeast(-0.03f) -> {
                    // Home chance / shot / goal
                    val shooterIdx = (1..10).random()
                    val shooter = updatedEntities[shooterIdx]
                    shotsHome++
                    xgHome += Random.nextDouble(0.08, 0.34)
                    bvx = 36f; bvy = 6.2f; bvz = (Random.nextFloat() - 0.5f) * 11f
                    bx = 34f; bz = (Random.nextFloat() - 0.5f) * 14f
                    onKick()
                    if (Random.nextFloat() < 0.56f) {
                        onTargetHome++
                        if (Random.nextFloat() < 0.44f + homeAttackAdvantage.coerceAtLeast(0f)) {
                            homeGoals++
                            lastScorerHome = true
                            goalBanner = "GOAL! ${shooter.name} ($newMinute')"
                            goalTimer = 2.4f
                            netSide = 1
                            netTimer = 1.6f
                            bx = HALF_LENGTH - 0.5f; bz = 0f; by = 1.4f
                            updatedEntities[shooterIdx] = shooter.copy(
                                goals = shooter.goals + 1,
                                rating = (shooter.rating + 0.8).coerceAtMost(10.0)
                            )
                            newCommentary = (listOf("$newMinute' ${String.format(strings.commentaryGoal, shooter.name)}") + newCommentary).take(20)
                            onGoal()
                        } else {
                            updatedEntities[11] = updatedEntities[11].copy(rating = (updatedEntities[11].rating + 0.3).coerceAtMost(9.5))
                            newCommentary = (listOf("$newMinute' ${String.format(strings.commentarySave, state.awayClub.name)}") + newCommentary).take(20)
                        }
                    } else {
                        newCommentary = (listOf("$newMinute' ${String.format(strings.commentaryShot, shooter.name)}") + newCommentary).take(20)
                    }
                    reassignBall(updatedEntities, shooterIdx)
                }
                roll > 0.905f -> {
                    // Away chance / shot / goal
                    val shooterIdx = (12..21).random()
                    val shooter = updatedEntities[shooterIdx]
                    shotsAway++
                    xgAway += Random.nextDouble(0.07, 0.30)
                    bvx = -35f; bvy = 5.8f; bvz = (Random.nextFloat() - 0.5f) * 11f
                    bx = -34f; bz = (Random.nextFloat() - 0.5f) * 14f
                    onKick()
                    if (Random.nextFloat() < 0.52f) {
                        onTargetAway++
                        if (Random.nextFloat() < 0.38f) {
                            awayGoals++
                            lastScorerHome = false
                            goalBanner = "GOAL! ${shooter.name} ($newMinute')"
                            goalTimer = 2.4f
                            netSide = -1
                            netTimer = 1.6f
                            bx = -HALF_LENGTH + 0.5f; bz = 0f; by = 1.4f
                            updatedEntities[shooterIdx] = shooter.copy(
                                goals = shooter.goals + 1,
                                rating = (shooter.rating + 0.8).coerceAtMost(10.0)
                            )
                            newCommentary = (listOf("$newMinute' ${String.format(strings.commentaryGoal, shooter.name)}") + newCommentary).take(20)
                            onGoal()
                        } else {
                            updatedEntities[0] = updatedEntities[0].copy(rating = (updatedEntities[0].rating + 0.35).coerceAtMost(9.6))
                            newCommentary = (listOf("$newMinute' ${String.format(strings.commentarySave, state.homeClub.name)}") + newCommentary).take(20)
                        }
                    } else {
                        newCommentary = (listOf("$newMinute' ${String.format(strings.commentaryShot, shooter.name)}") + newCommentary).take(20)
                    }
                    reassignBall(updatedEntities, shooterIdx)
                }
                roll in 0.42f..0.46f -> {
                    val isHomeCorner = Random.nextBoolean()
                    if (isHomeCorner) cornersHome++ else cornersAway++
                    val team = if (isHomeCorner) state.homeClub.name else state.awayClub.name
                    bx = if (isHomeCorner) HALF_LENGTH - 2f else -HALF_LENGTH + 2f
                    bz = if (Random.nextBoolean()) HALF_WIDTH - 2f else -HALF_WIDTH + 2f
                    newCommentary = (listOf("$newMinute' ${String.format(strings.commentaryCorner, team)}") + newCommentary).take(20)
                }
                roll in 0.65f..0.685f -> {
                    val isHomeFoul = Random.nextBoolean()
                    val foulerIdx = if (isHomeFoul) (1..10).random() else (12..21).random()
                    if (isHomeFoul) foulsHome++ else foulsAway++
                    if (Random.nextFloat() < 0.35f) {
                        if (isHomeFoul) yellowHome++ else yellowAway++
                    }
                    newCommentary = (listOf("$newMinute' ${String.format(strings.commentaryFoul, updatedEntities[foulerIdx].name)}") + newCommentary).take(20)
                }
                roll in 0.25f..0.38f -> {
                    // Clean pass between teammates
                    val nextOwner = if (Random.nextFloat() < 0.56f) (1..10).random() else (12..21).random()
                    reassignBall(updatedEntities, nextOwner)
                    val owner = updatedEntities[nextOwner]
                    bx = owner.x
                    bz = owner.z
                    bvx = owner.vx * 1.4f
                    bvz = owner.vz * 1.4f
                    bvy = 1.6f
                    onKick()
                }
            }
        }

        bx = bx.coerceIn(-HALF_LENGTH, HALF_LENGTH)
        val newBall = Ball3D(bx, by, bz, bvx, bvy, bvz, state.ball.spin + simDt * 18f)

        // Maintain rolling replay buffer (~45 frames)
        val nextReplay = (state.replayFrames + ReplayFrame(updatedEntities, newBall, newMinute)).takeLast(45)

        val finished = newMinute >= 90
        var penHome: Int? = null
        var penAway: Int? = null
        if (finished) {
            onWhistle(true)
            newCommentary = (listOf("90' ${strings.commentaryFullTime}") + newCommentary).take(20)
            // Knockout tie -> Penalty shootout!
            if (homeGoals == awayGoals && state.fixture.stage.contains("Final", ignoreCase = true)) {
                penHome = Random.nextInt(4, 6)
                penAway = if (Random.nextBoolean()) penHome - 1 else penHome + 1
                newCommentary = (listOf("PEN ${state.homeClub.shortCode} $penHome - $penAway ${state.awayClub.shortCode}") + newCommentary).take(20)
            }
        }

        return state.copy(
            minute = newMinute,
            clockSeconds = newClock,
            isFinished = finished,
            homeGoals = homeGoals,
            awayGoals = awayGoals,
            shotsHome = shotsHome,
            shotsAway = shotsAway,
            onTargetHome = onTargetHome,
            onTargetAway = onTargetAway,
            xgHome = xgHome,
            xgAway = xgAway,
            cornersHome = cornersHome,
            cornersAway = cornersAway,
            foulsHome = foulsHome,
            foulsAway = foulsAway,
            yellowHome = yellowHome,
            yellowAway = yellowAway,
            possessionHomeTicks = possHome,
            possessionTotalTicks = possTotal,
            entities = updatedEntities,
            ball = newBall,
            commentary = newCommentary,
            goalBannerText = goalBanner,
            goalBannerTimer = goalTimer,
            lastScorerIsHome = lastScorerHome,
            netShakeSide = netSide,
            netShakeTimer = netTimer,
            autoTacticTriggered = autoTactic,
            replayFrames = nextReplay,
            penHome = penHome,
            penAway = penAway
        )
    }

    private fun reassignBall(entities: MutableList<PlayerEntity3D>, ownerIdx: Int) {
        for (i in entities.indices) {
            val cur = entities[i]
            if (cur.hasBall != (i == ownerIdx)) {
                entities[i] = cur.copy(hasBall = (i == ownerIdx))
            }
        }
    }
}
