package com.example.model

object DatabaseSeed {
    fun createInitialState(): GameState {
        val clubs = listOf(
            Club("real_madrid", "Real Madrid", "RMA", "La Liga", 0xFFF5F3FF, 0xFFF5C451, 0, 90, 210.0, 48.0, 4200, "Santiago Bernabeu", 85000, 65, 62000, 88, 90, 15, 4, 3, 1, 0, 9, 3),
            Club("man_city", "Manchester City", "MCI", "Premier League", 0xFF38BDF8, 0xFF0F172A, 1, 90, 240.0, 25.0, 4500, "Etihad Stadium", 61000, 60, 48000, 85, 88, 10, 4, 3, 0, 1, 10, 4),
            Club("barcelona", "Barcelona", "BAR", "La Liga", 0xFF9D174D, 0xFF1D4ED8, 2, 87, 115.0, 120.0, 3600, "Spotify Camp Nou", 99000, 58, 70000, 80, 76, 5, 4, 2, 2, 0, 8, 5),
            Club("liverpool", "Liverpool", "LIV", "Premier League", 0xFFDC2626, 0xFFFBBF24, 0, 88, 160.0, 35.0, 3400, "Anfield", 61000, 55, 51000, 87, 86, 6, 4, 2, 1, 1, 7, 4),
            Club("al_ahly", "Al Ahly", "AHL", "Egyptian Premier League", 0xFFEF4444, 0xFFF8FAFC, 1, 82, 48.0, 6.0, 1200, "Cairo International", 75000, 18, 45000, 92, 90, 12, 4, 3, 1, 0, 8, 2),
            Club("zamalek", "Zamalek", "ZAM", "Egyptian Premier League", 0xFFF8FAFC, 0xFFEF4444, 2, 79, 26.0, 14.0, 900, "Cairo Stadium", 75000, 16, 38000, 78, 75, 5, 4, 2, 1, 1, 6, 5),
            Club("pyramids", "Pyramids", "PYR", "Egyptian Premier League", 0xFF2563EB, 0xFFF8FAFC, 3, 78, 52.0, 4.0, 1100, "30 June Stadium", 30000, 15, 16000, 74, 82, 1, 4, 2, 1, 1, 6, 5),
            Club("al_hilal", "Al Hilal", "HIL", "Saudi Pro League", 0xFF1D4ED8, 0xFFF8FAFC, 0, 84, 185.0, 0.0, 3100, "Kingdom Arena", 30000, 35, 24000, 89, 91, 4, 4, 3, 0, 1, 9, 4),
            Club("al_nassr", "Al Nassr", "NAS", "Saudi Pro League", 0xFFFACC15, 0xFF1E3A8A, 1, 83, 175.0, 5.0, 3200, "Al-Awwal Park", 25000, 38, 21000, 84, 83, 3, 4, 2, 1, 1, 8, 6),
            Club("arsenal", "Arsenal", "ARS", "Premier League", 0xFFEF4444, 0xFFFFFFFF, 0, 87, 150.0, 42.0, 3200, "Emirates Stadium", 60700, 62, 47000, 85, 86, 3, 4, 2, 2, 0, 7, 3)
        )

        val players = mutableListOf(
            // Real Madrid (User Starting Club — 18 players)
            makePlayer("p_courtois", "Thibaut Courtois", "real_madrid", Position.GK, "BEL", 32, 1, 89, 89, 50, 45, 76, 54, 48, 86, 95, true, 48.0, 240, "Core Leaders"),
            makePlayer("p_carvajal", "Dani Carvajal", "real_madrid", Position.RB, "ESP", 32, 2, 86, 86, 81, 58, 82, 81, 84, 82, 92, true, 32.0, 180, "Spanish Bloc"),
            makePlayer("p_rudiger", "Antonio Rudiger", "real_madrid", Position.CB, "GER", 31, 22, 88, 88, 82, 54, 72, 68, 87, 88, 94, true, 45.0, 220, "Core Leaders"),
            makePlayer("p_militao", "Eder Militao", "real_madrid", Position.CB, "BRA", 26, 3, 86, 89, 85, 52, 74, 72, 86, 84, 96, true, 64.0, 190, "Brazilian Trio"),
            makePlayer("p_mendy", "Ferland Mendy", "real_madrid", Position.LB, "FRA", 29, 23, 84, 85, 88, 62, 76, 79, 82, 85, 93, true, 38.0, 160, "French Guard"),
            makePlayer("p_tchouameni", "Aurelien Tchouameni", "real_madrid", Position.CDM, "FRA", 24, 14, 86, 90, 74, 70, 84, 79, 85, 86, 95, true, 82.0, 195, "French Guard"),
            makePlayer("p_valverde", "Fede Valverde", "real_madrid", Position.CM, "URU", 26, 8, 89, 92, 88, 83, 86, 84, 81, 86, 97, true, 120.0, 260, "Core Leaders"),
            makePlayer("p_bellingham", "Jude Bellingham", "real_madrid", Position.CAM, "ENG", 21, 5, 91, 95, 84, 88, 87, 90, 78, 85, 96, true, 180.0, 310, "Next-Gen Galacticos"),
            makePlayer("p_vini", "Vinicius Junior", "real_madrid", Position.LW, "BRA", 24, 7, 92, 95, 95, 86, 83, 94, 34, 70, 96, true, 185.0, 340, "Brazilian Trio"),
            makePlayer("p_rodrygo", "Rodrygo", "real_madrid", Position.RW, "BRA", 23, 11, 87, 91, 89, 82, 81, 89, 36, 66, 95, true, 105.0, 210, "Brazilian Trio"),
            makePlayer("p_mbappe", "Kylian Mbappe", "real_madrid", Position.ST, "FRA", 26, 9, 93, 95, 97, 91, 82, 93, 38, 78, 97, true, 200.0, 420, "French Guard"),
            // Bench & Depth
            makePlayer("p_lunin", "Andriy Lunin", "real_madrid", Position.GK, "UKR", 25, 13, 82, 86, 48, 40, 71, 48, 44, 78, 98, false, 24.0, 90, "Core Leaders"),
            makePlayer("p_camavinga", "Eduardo Camavinga", "real_madrid", Position.CM, "FRA", 22, 6, 84, 90, 81, 69, 83, 85, 80, 79, 96, false, 92.0, 170, "French Guard"),
            makePlayer("p_modric", "Luka Modric", "real_madrid", Position.CM, "CRO", 39, 10, 86, 86, 70, 76, 90, 88, 70, 64, 88, false, 14.0, 180, "Core Leaders", isIcon = true),
            makePlayer("p_guler", "Arda Guler", "real_madrid", Position.CAM, "TUR", 19, 15, 79, 91, 79, 77, 83, 85, 42, 58, 98, false, 45.0, 75, "Next-Gen Galacticos"),
            makePlayer("p_brahim", "Brahim Diaz", "real_madrid", Position.RW, "MAR", 25, 21, 82, 85, 84, 77, 80, 86, 38, 62, 95, false, 40.0, 110, "Spanish Bloc"),
            makePlayer("p_endrick", "Endrick", "real_madrid", Position.ST, "BRA", 18, 16, 78, 92, 86, 79, 68, 82, 32, 74, 99, false, 52.0, 68, "Brazilian Trio", regListB = true),
            makePlayer("p_alaba", "David Alaba", "real_madrid", Position.CB, "AUT", 32, 4, 85, 85, 78, 68, 83, 79, 84, 78, 82, false, 22.0, 210, "Core Leaders", injuredWeeks = 2),
            makePlayer("p_nico_paz", "Nico Paz", "real_madrid", Position.CAM, "ARG", 20, 32, 75, 86, 76, 72, 78, 80, 50, 66, 97, false, 16.0, 35, "Next-Gen Galacticos", isOnLoan = true, loanClub = "Como", loanMinutes = 612, loanGoals = 3, loanRating = 7.4),

            // Iconic Transfer Market Targets & Rivals
            makePlayer("p_salah", "Mohamed Salah", "liverpool", Position.RW, "EGY", 32, 11, 91, 91, 90, 90, 84, 90, 45, 76, 96, true, 110.0, 350, "Club Legends"),
            makePlayer("p_haaland", "Erling Haaland", "man_city", Position.ST, "NOR", 24, 9, 92, 95, 90, 94, 68, 81, 46, 91, 97, true, 195.0, 390, "City Core"),
            makePlayer("p_kdb", "Kevin De Bruyne", "man_city", Position.CAM, "BEL", 33, 17, 90, 90, 72, 87, 94, 87, 64, 75, 90, true, 75.0, 360, "City Core", isIcon = true),
            makePlayer("p_rodri", "Rodri", "man_city", Position.CDM, "ESP", 28, 16, 91, 92, 69, 80, 88, 82, 89, 87, 94, true, 130.0, 290, "City Core"),
            makePlayer("p_yamal", "Lamine Yamal", "barcelona", Position.RW, "ESP", 17, 19, 85, 96, 87, 78, 83, 91, 29, 54, 98, true, 150.0, 120, "La Masia"),
            makePlayer("p_pedri", "Pedri", "barcelona", Position.CM, "ESP", 22, 8, 87, 92, 79, 73, 89, 90, 68, 66, 95, true, 110.0, 210, "La Masia"),
            makePlayer("p_vvd", "Virgil van Dijk", "liverpool", Position.CB, "NED", 33, 4, 89, 89, 79, 60, 73, 72, 90, 88, 93, true, 58.0, 270, "Club Legends"),
            makePlayer("p_saka", "Bukayo Saka", "arsenal", Position.RW, "ENG", 23, 7, 88, 92, 86, 83, 84, 89, 62, 72, 96, true, 140.0, 250, "Gunners"),
            makePlayer("p_emam", "Emam Ashour", "al_ahly", Position.CM, "EGY", 26, 22, 81, 86, 83, 82, 81, 84, 70, 79, 97, true, 18.0, 55, "Red Eagles"),
            makePlayer("p_wessam", "Wessam Abou Ali", "al_ahly", Position.ST, "PLE", 25, 9, 80, 85, 84, 82, 70, 77, 40, 82, 96, true, 14.0, 48, "Red Eagles"),
            makePlayer("p_zizo", "Zizo", "zamalek", Position.RW, "EGY", 28, 25, 81, 83, 86, 81, 82, 84, 52, 74, 96, true, 16.0, 52, "White Knights"),
            makePlayer("p_marmoush", "Omar Marmoush", "man_city", Position.ST, "EGY", 25, 7, 86, 90, 91, 86, 79, 88, 42, 77, 97, true, 78.0, 175, "Pharaohs Abroad"),
            makePlayer("p_salem", "Salem Al-Dawsari", "al_hilal", Position.LW, "KSA", 33, 29, 82, 82, 85, 80, 78, 86, 48, 70, 94, true, 14.0, 140, "Blue Wave"),
            makePlayer("p_ronaldo", "Cristiano Ronaldo", "al_nassr", Position.ST, "POR", 39, 7, 87, 87, 78, 90, 77, 82, 34, 78, 91, true, 22.0, 450, "Legend Icons", isIcon = true),
            makePlayer("p_mane", "Sadio Mane", "al_nassr", Position.LW, "SEN", 32, 10, 85, 85, 87, 84, 79, 86, 46, 76, 93, true, 28.0, 290, "Legend Icons"),
            makePlayer("p_trezeguet", "Trezeguet", "pyramids", Position.LW, "EGY", 30, 7, 79, 80, 85, 77, 74, 81, 45, 72, 95, true, 10.0, 42, "Pharaohs Abroad"),
            makePlayer("p_mostafa", "Mostafa Mohamed", "arsenal", Position.ST, "EGY", 27, 31, 80, 84, 78, 81, 68, 74, 38, 85, 95, false, 18.0, 68, "Pharaohs Abroad")
        )

        val academy = listOf(
            YouthProspect("y1", "Youssef Samir", Position.CAM, "EGY", 17, 68, 84, 92, "Left-footed playmaker with elite vision", 74, 67, 74, 76, 44, 58),
            YouthProspect("y2", "Mateo Valdes", Position.CB, "ESP", 16, 65, 82, 90, "Composed ball-playing center back", 68, 42, 64, 59, 71, 70),
            YouthProspect("y3", "Karim Benzema Jr.", Position.ST, "FRA", 17, 69, 85, 94, "Clinical link-up striker, cold finisher", 77, 74, 69, 73, 35, 68),
            YouthProspect("y4", "Kenji Sato", Position.RW, "JPN", 16, 66, 83, 91, "Explosive winger with nonstop stamina", 84, 63, 66, 75, 36, 56)
        )

        val fixtures = listOf(
            Fixture("f1", 1, "real_madrid", "barcelona", "La Liga", "Matchday 5", false, 0, 0, WeatherType.NIGHT),
            Fixture("f2", 2, "al_ahly", "real_madrid", "UEFA Champions League", "Quarter-Finals (Leg 1)", false, 0, 0, WeatherType.RAIN),
            Fixture("f3", 3, "real_madrid", "man_city", "UEFA Champions League", "Quarter-Finals (Leg 2)", false, 0, 0, WeatherType.NIGHT),
            Fixture("f4", 4, "liverpool", "real_madrid", "UEFA Champions League", "Semi-Finals", false, 0, 0, WeatherType.FOG),
            Fixture("f5", 5, "real_madrid", "arsenal", "UEFA Champions League", "Final", false, 0, 0, WeatherType.SUN),
            Fixture("f6", 6, "zamalek", "al_ahly", "Egyptian Premier League", "Cairo Derby", false, 0, 0, WeatherType.HEAT),
            Fixture("f7", 7, "al_hilal", "al_nassr", "Saudi Pro League", "Riyadh Derby", false, 0, 0, WeatherType.WIND),
            Fixture("f8", 8, "real_madrid", "pyramids", "Club World Cup", "Showcase Final", false, 0, 0, WeatherType.NIGHT)
        )

        val staff = listOf(
            StaffMember("st1", "Assistant Coach", "Carlos Mendoza", 4, "+4% Tactical Cohesion", 4.5),
            StaffMember("st2", "Fitness Coach", "Dr. Antonio Pintus", 5, "-15% Fatigue Drain", 6.0),
            StaffMember("st3", "GK Coach", "Iker Valdes", 3, "+3 GK Reflexes", 3.5),
            StaffMember("st4", "Chief Scout", "Juni Calafat", 5, "+18% Wonderkid Find", 5.5),
            StaffMember("st5", "Head Doctor", "Dr. Sarah Mansour", 4, "-30% Injury Time", 4.0)
        )

        val sponsors = listOf(
            SponsorOffer("sp1", "Kit Front", "Fly Emirates Royal", 68.0, "+12M UCL Semi Bonus", signed = true),
            SponsorOffer("sp2", "Sleeve", "PurplePulse Tech", 22.0, "+4M Top 2 Finish", signed = false),
            SponsorOffer("sp3", "Training Kit", "RedMagic Gaming", 18.0, "+3M Youth Promotion", signed = false),
            SponsorOffer("sp4", "Stadium Naming", "Aura Arena Global", 42.0, "5-Yr Long Term Deal", signed = false)
        )

        val mediaItems = listOf(
            MediaItem(
                "m1", "Press Conference",
                "Title Race Pressure Before El Clasico",
                "Fans demand ruthless attacking football against Barcelona. What is your message?",
                listOf("Promise total attack (+Fan Mood)", "Calm tactical focus (+Team Morale)", "Praise opponent (+Board Respect)")
            ),
            MediaItem(
                "m2", "Locker Room Leak",
                "Rumor: Rotation Discontent in Midfield",
                "Sources claim veteran players want guaranteed UCL minutes after Mbappe's arrival.",
                listOf("Hold team dinner (+Harmony)", "Back the captain (+Leadership)", "Deny rumor publicly (+Media Control)")
            ),
            MediaItem(
                "m3", "Transfer Speculation",
                "Mohamed Salah Linked With Mega Move",
                "Press asks if you will activate a blockbuster offer this window.",
                listOf("Confirm admiration (+Hype)", "Keep cards close (+Negotiation)", "Back current wingers (+Squad Trust)")
            )
        )

        val cliques = listOf(
            CliqueTension("c1", "Core Leaders", "French Guard", "High Synergy", 91, "Valverde and Mbappe link smoothly on transitions."),
            CliqueTension("c2", "Brazilian Trio", "Next-Gen Galacticos", "Strong Friendship", 88, "Vinicius Jr. mentors Endrick in finishing drills."),
            CliqueTension("c3", "Veteran Core", "New Signings", "Mild Tension", 66, "Wage gap discussions need captain reassurance.")
        )

        val objectives = listOf(
            ObjectiveItem("o1", "Win 3 Matches in Current Campaign", "Board", 1, 3, 12.0),
            ObjectiveItem("o2", "Score 8 Goals in Live 3D Matches", "Tactical", 3, 8, 8.5),
            ObjectiveItem("o3", "Sign 1 Star Player (OVR 85+)", "Market", 0, 1, 15.0),
            ObjectiveItem("o4", "Promote 1 Youth Prospect (15-18)", "Academy", 0, 1, 6.0),
            ObjectiveItem("o5", "Maintain FFP Wage Cap Compliance", "Finance", 1, 1, 10.0)
        )

        val trophies = listOf(
            TrophyRecord("t1", "UEFA Champions League", "2024/25", "Europe Elite"),
            TrophyRecord("t2", "La Liga Royal Trophy", "2024/25", "Spain"),
            TrophyRecord("t3", "UEFA Super Cup", "2025/26", "Europe Elite")
        )

        val archive = listOf(
            ArchiveEntry("All-Time Top Scorer", "Cristiano Ronaldo", "450 goals in 438 matches"),
            ArchiveEntry("Biggest Club Win", "11 - 1 vs Barcelona", "Historic Copa semi-final"),
            ArchiveEntry("Record Transfer Fee", "€180.0M", "Jude Bellingham / Blockbuster Era"),
            ArchiveEntry("Win Rate vs Predecessors", "73.7% vs 68.2%", "Top 2 all-time club boss")
        )

        val offers = listOf(
            ManagerOffer("mo1", "Al Hilal", "Saudi Pro League", 185.0, "Win Domestic & Continental Double"),
            ManagerOffer("mo2", "Manchester City", "Premier League", 240.0, "Defend Premier League Crown"),
            ManagerOffer("mo3", "Al Ahly", "Egyptian Premier League", 48.0, "Dominate Cairo Derby & CAF")
        )

        val assetPacks = listOf(
            AssetPack("ap_base", "Base Core Engine & 3D Pitch", "Instant Play", 420, 100, "INSTALLED"),
            AssetPack("ap_laliga", "La Liga HD Faces & Kits", "La Liga", 850, 0, "NOT_INSTALLED"),
            AssetPack("ap_epl", "Premier League Ultra Pack", "Premier League", 920, 0, "NOT_INSTALLED"),
            AssetPack("ap_ucl", "UCL Stadiums & Night Broadcast", "UEFA Champions League", 1100, 0, "NOT_INSTALLED"),
            AssetPack("ap_egypt", "Egyptian League & Cairo Stadium", "Egyptian Premier League", 560, 0, "NOT_INSTALLED"),
            AssetPack("ap_3d_faces", "3D Player Scans Ultra High-Res", "Global 3D", 680, 0, "NOT_INSTALLED"),
            AssetPack("ap_audio", "7-Language Commentary Pack", "Audio", 470, 0, "NOT_INSTALLED")
        )

        val notifications = listOf(
            AppNotification("n1", "Welcome to UFL Tactix Pro 3D", "Base engine ready! All 11 systems online in Royal Purple mode.", 1, true),
            AppNotification("n2", "El Clasico Approaching", "Barcelona visit the Bernabeu this week under night floodlights.", 1, true),
            AppNotification("n3", "Transfer Window Open", "Shortlist targets or trigger release clauses before week 4.", 1, false)
        )

        return GameState(
            season = 1,
            week = 1,
            userClubId = "real_madrid",
            clubs = clubs,
            players = players,
            academy = academy,
            fixtures = fixtures,
            staff = staff,
            sponsors = sponsors,
            mediaItems = mediaItems,
            cliques = cliques,
            objectives = objectives,
            trophies = trophies,
            archive = archive,
            managerOffers = offers,
            assetPacks = assetPacks,
            notifications = notifications
        )
    }

    private fun makePlayer(
        id: String,
        name: String,
        clubId: String,
        position: Position,
        nat: String,
        age: Int,
        number: Int,
        ovr: Int,
        pot: Int,
        pac: Int,
        sho: Int,
        pas: Int,
        dri: Int,
        def: Int,
        phy: Int,
        fit: Int,
        starter: Boolean,
        valueM: Double,
        wageK: Int,
        clique: String,
        isIcon: Boolean = false,
        injuredWeeks: Int = 0,
        isOnLoan: Boolean = false,
        loanClub: String = "",
        loanMinutes: Int = 0,
        loanGoals: Int = 0,
        loanRating: Double = 7.0,
        regListB: Boolean = false
    ) = Player(
        id = id,
        name = name,
        clubId = clubId,
        position = position,
        nationality = nat,
        age = age,
        jerseyNumber = number,
        ovr = ovr,
        potential = pot,
        pac = pac,
        sho = sho,
        pas = pas,
        dri = dri,
        def = def,
        phy = phy,
        fitness = fit,
        isIcon = isIcon,
        isStarter = starter,
        marketValueM = valueM,
        injuredWeeks = injuredWeeks,
        isOnLoan = isOnLoan,
        loanClub = loanClub,
        loanMinutes = loanMinutes,
        loanGoals = loanGoals,
        loanRating = loanRating,
        cliqueGroup = clique,
        regListB = regListB,
        contract = PlayerContract(
            wageK = wageK,
            yearsLeft = if (age >= 32) 2 else 4,
            releaseClauseM = (valueM * 1.45).coerceAtLeast(12.0),
            appearanceBonusK = (wageK * 0.12).toInt().coerceAtLeast(4),
            trophyBonusM = (valueM * 0.04).coerceAtLeast(0.5),
            sellOnPct = if (age <= 23) 15 else 5,
            agentFeeM = (valueM * 0.08).coerceAtLeast(0.8),
            promise = if (starter) "Key Starter" else "Rotation Role"
        )
    )
}
