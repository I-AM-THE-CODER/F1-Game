package com.example.ui

import android.app.Application
import android.speech.tts.TextToSpeech
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.data.*
import com.example.domain.*
import com.example.sound.F1SoundSynth
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import java.util.Locale
import kotlin.math.*

enum class AppScreen {
    MAIN_MENU,
    CAR_SELECTION,
    TRACK_SELECTION,
    STRATEGY,
    PLAYING,
    PIT_STOP,
    RESULTS,
    CHAMPIONSHIP_STANDINGS
}

class GameViewModel(application: Application) : AndroidViewModel(application) {

    // 1. Local Database & Repository Setup
    private val database: AppDatabase by lazy {
        Room.databaseBuilder(
            application,
            AppDatabase::class.java,
            "apex_formula_db"
        ).fallbackToDestructiveMigration().build()
    }
    
    private val repository: RacingRepository by lazy {
        RacingRepository(database.racingDao())
    }

    // 2. Sound Synthesizer
    private val engineSound = F1SoundSynth()

    // 3. Persistent UI state flows
    val playerProfile: StateFlow<PlayerProfile> = repository.playerProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PlayerProfile())
        
    val bestLapRecords: StateFlow<List<BestLapRecord>> = repository.bestLapRecords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val driverStandings: StateFlow<List<DriverStanding>> = repository.driverStandings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // F1 Clash & Race Engineer state properties
    private var tts: TextToSpeech? = null
    var engineerMessage by mutableStateOf<String?>(null)
    var engineerSpeechEnabled by mutableStateOf(true)
    
    // Gaps to car behind/ahead
    var gapAheadText by mutableStateOf("--")
    var gapBehindText by mutableStateOf("--")
    
    // Warning state trackers (for voice/text cooldowns)
    private var lastTyreWarning = 0 // 0: none, 40: 40%, 60: 60%, 80: 80%
    private var lastDamageWarning = 0 // 0: none, 20: 20%, 50: 50%, 80: 80%
    private var lastRainState = false
    private var lastLapSpoken = 0
    private var gapSpokenTick = 0L

    // F1 Clash card crate state
    var openedCrateReward by mutableStateOf<Map<String, Int>?>(null)
    var raceRewardsCards by mutableStateOf<Map<String, Int>?>(null)

    init {
        tts = TextToSpeech(application) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.US
            }
        }
    }

    fun speakEngineerMessage(message: String) {
        engineerMessage = message
        if (engineerSpeechEnabled) {
            tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "engineer_tts")
        }
    }

    fun buyCratePack() {
        viewModelScope.launch {
            val rewards = repository.buyCrate(2500)
            if (rewards != null) {
                openedCrateReward = rewards
            }
        }
    }

    fun dismissCrateReward() {
        openedCrateReward = null
    }

    fun getRequiredCards(currentLevel: Int): Int {
        return repository.getRequiredCardsForUpgrade(currentLevel)
    }

    fun getUpgradeCost(currentLevel: Int): Int {
        return repository.getUpgradeCost(currentLevel)
    }

    fun getCardsForType(profile: PlayerProfile, type: String): Int {
        return when (type) {
            "engine" -> profile.engineCards
            "aero" -> profile.aeroCards
            "brakes" -> profile.brakesCards
            "ers" -> profile.ersCards
            else -> 0
        }
    }

    // Season Championship Mode states
    var isSeasonActive by mutableStateOf(false)
    var activeSeasonRound by mutableStateOf(1) // 1 to 6
    var seasonFinishedBonusAwarded by mutableStateOf(false)
    var transferErrorText by mutableStateOf<String?>(null)

    // 4. Game Screen Navigation
    var currentScreen by mutableStateOf(AppScreen.MAIN_MENU)
        private set

    // 5. Selected Race Config
    var selectedTrack by mutableStateOf<Track?>(null)
        private set
    var selectedTyreCompound by mutableStateOf(TyreCompound.MEDIUM)
    var selectedGameMode by mutableStateOf(GameMode.PRACTICE)
    var selectedWeather by mutableStateOf(Weather.DRY)
    var selectedDifficulty by mutableStateOf(GameDifficulty.MEDIUM)

    // 6. Active Race States
    var playerCar by mutableStateOf<Car?>(null)
    var aiCars = mutableListOf<Car>()
    var particles = mutableListOf<Particle>()
    var leaderboard = mutableListOf<RaceResult>()
    var cameraMode by mutableStateOf(CameraMode.CHASE)
    val isChaseCamera: Boolean get() = cameraMode != CameraMode.BIRDS_EYE
    
    fun toggleCameraMode() {
        cameraMode = when (cameraMode) {
            CameraMode.BIRDS_EYE -> CameraMode.CHASE
            CameraMode.CHASE -> CameraMode.COCKPIT
            CameraMode.COCKPIT -> CameraMode.BIRDS_EYE
        }
    }
    
    val carCrossedHalfway = mutableMapOf<String, Boolean>()
    
    var raceLapLimit = 3
    var isRainingNow by mutableStateOf(false)
    var rainIntensity by mutableStateOf(0f) // 0 to 1
    var sessionTimeMillis by mutableStateOf(0L)
    var isGameRunning by mutableStateOf(false)
    
    // Live Telemetry/HUD
    var speedText by mutableStateOf("0")
    var gearText by mutableStateOf("N")
    var rpmValue by mutableStateOf(1000f)
    var tyreWearPct by mutableStateOf(0f)
    var damagePct by mutableStateOf(0f)
    var ersPct by mutableStateOf(100f)
    var drsState by mutableStateOf(0) // 0 = unavailable, 1 = available, 2 = active
    var racePosition by mutableStateOf(1)
    
    // Lap timing details
    var bestLapMillis by mutableStateOf(0L)
    var currentLapMillis by mutableStateOf(0L)
    var lastLapMillis by mutableStateOf(0L)
    var sector1Millis by mutableStateOf(0L)
    var sector2Millis by mutableStateOf(0L)
    var deltaText by mutableStateOf("+0.0s")
    var isDeltaNegative by mutableStateOf(false)
    
    // Interactive controls states
    var throttleInput = 0f
    var brakeInput = 0f
    var steerInput = 0f
    var ersBoostInput = false
    var drsInput = false
    
    // Pit Stop QTE states
    var pitStopStage by mutableStateOf(0) // 0 = stopped, 1 = tyre select, 2 = jacks up, 3 = tyre swap, 4 = jacks down, 5 = release
    var pitStopTimer by mutableStateOf(0f)
    var pitPromptText by mutableStateOf("")
    var qteNeedleAngle by mutableStateOf(0f)
    var qteTargetAngleStart by mutableStateOf(45f)
    var qteTargetAngleEnd by mutableStateOf(85f)
    var pitStopResultText by mutableStateOf("")
    var selectedPitTyre by mutableStateOf(TyreCompound.MEDIUM)
    var showPitEntryPrompt by mutableStateOf(false)
    private var qteLoopJob: Job? = null
    private var stopwatchJob: Job? = null


    // Teams Definition with Real F1 Drivers and Ratings
    val teams = listOf(
        TeamData(
            "apex_red", "Ferrari", "#E10600", 94f, 95f, 92f, "Scuderia Ferrari - The legendary Italian outfit starring Leclerc and Hamilton.",
            listOf(
                DriverData("Charles Leclerc", 0.96f, isAggressive = true),
                DriverData("Lewis Hamilton", 0.95f, isAggressive = false)
            ),
            transferPrice = 36000,
            minLevel = 5
        ),
        TeamData(
            "silver_arrow", "Mercedes", "#00A19B", 91f, 92f, 90f, "Mercedes-AMG Petronas - Brackley-based powerhouses Russell and Antonelli.",
            listOf(
                DriverData("George Russell", 0.91f, isAggressive = true),
                DriverData("Kimi Antonelli", 0.84f, isAggressive = true)
            ),
            transferPrice = 28000,
            minLevel = 4
        ),
        TeamData(
            "papaya_orange", "McLaren", "#FF8700", 96f, 94f, 95f, "McLaren F1 Team - Woking speed demons Norris and Piastri.",
            listOf(
                DriverData("Lando Norris", 0.95f, isAggressive = false),
                DriverData("Oscar Piastri", 0.92f, isAggressive = false)
            ),
            transferPrice = 40000,
            minLevel = 6
        ),
        TeamData(
            "blue_horizon", "Red Bull", "#0C1F3F", 98f, 96f, 97f, "Oracle Red Bull Racing - Defending world champions Verstappen and Lawson.",
            listOf(
                DriverData("Max Verstappen", 0.99f, isAggressive = true),
                DriverData("Liam Lawson", 0.81f, isAggressive = true)
            ),
            transferPrice = 48000,
            minLevel = 7
        ),
        TeamData(
            "green_aston", "Aston Martin", "#006F62", 87f, 86f, 85f, "Aston Martin Aramco - Silverstone green machines Alonso and Stroll.",
            listOf(
                DriverData("Fernando Alonso", 0.93f, isAggressive = true),
                DriverData("Lance Stroll", 0.76f, isAggressive = false)
            ),
            transferPrice = 18000,
            minLevel = 3
        ),
        TeamData(
            "blue_williams", "Williams", "#005AFF", 84f, 85f, 83f, "Williams Racing - Historic British outfit starring Sainz and Albon.",
            listOf(
                DriverData("Carlos Sainz", 0.90f, isAggressive = false),
                DriverData("Alex Albon", 0.83f, isAggressive = false)
            ),
            transferPrice = 12000,
            minLevel = 2
        ),
        TeamData(
            "neon_sauber", "Sauber", "#52E252", 78f, 79f, 77f, "Stake Kick Sauber - Bright green speed led by Hulkenberg and Bortoleto.",
            listOf(
                DriverData("Nico Hulkenberg", 0.83f, isAggressive = false),
                DriverData("Gabriel Bortoleto", 0.77f, isAggressive = false)
            ),
            transferPrice = 0,
            minLevel = 1
        ),
        TeamData(
            "blue_alpine", "Alpine", "#0090FF", 81f, 82f, 80f, "Alpine F1 Team - Enstone's French blue entry Gasly and Doohan.",
            listOf(
                DriverData("Pierre Gasly", 0.83f, isAggressive = true),
                DriverData("Jack Doohan", 0.75f, isAggressive = false)
            ),
            transferPrice = 4000,
            minLevel = 1
        ),
        TeamData(
            "black_haas", "Haas", "#D0202F", 83f, 81f, 82f, "MoneyGram Haas F1 Team - American fighters Ocon and Bearman.",
            listOf(
                DriverData("Esteban Ocon", 0.82f, isAggressive = true),
                DriverData("Oliver Bearman", 0.79f, isAggressive = true)
            ),
            transferPrice = 8000,
            minLevel = 1
        ),
        TeamData(
            "indigo_vcarb", "RB", "#1157EC", 82f, 83f, 81f, "Visa Cash App RB - Faenza's sister team Yuki Tsunoda and Isack Hadjar.",
            listOf(
                DriverData("Yuki Tsunoda", 0.83f, isAggressive = true),
                DriverData("Isack Hadjar", 0.76f, isAggressive = false)
            ),
            transferPrice = 6000,
            minLevel = 1
        )
    )

    data class TeamData(
        val id: String,
        val name: String,
        val colorHex: String,
        val speedRating: Float,
        val handlingRating: Float,
        val aeroRating: Float,
        val description: String,
        val drivers: List<DriverData>,
        val transferPrice: Int = 0,
        val minLevel: Int = 1
    )

    fun navigateTo(screen: AppScreen) {
        currentScreen = screen
        if (screen == AppScreen.PLAYING) {
            startRace()
        } else {
            stopRace()
        }
    }

    fun selectTrack(track: Track) {
        selectedTrack = track
    }

    init {
        viewModelScope.launch {
            val standings = repository.getDriverStandingsSync()
            if (standings.isEmpty()) {
                initializeStandings()
            }
        }
    }

    fun initializeStandings() {
        viewModelScope.launch {
            val profile = repository.getProfile()
            val initialStandings = mutableListOf<DriverStanding>()
            
            initialStandings.add(DriverStanding(profile.driverName, profile.selectedCarId, 0))
            
            teams.forEach { team ->
                if (team.id == profile.selectedCarId) {
                    val teammate = team.drivers.getOrNull(1)
                    if (teammate != null) {
                        initialStandings.add(DriverStanding(teammate.name, team.id, 0))
                    }
                } else {
                    val opponent = team.drivers.getOrNull(0)
                    if (opponent != null) {
                        initialStandings.add(DriverStanding(opponent.name, team.id, 0))
                    }
                }
            }
            repository.saveAllDriverStandings(initialStandings)
        }
    }

    fun updateDriverName(newName: String) {
        if (newName.isBlank()) return
        val profile = playerProfile.value
        val oldName = profile.driverName
        if (oldName == newName) return
        
        viewModelScope.launch {
            repository.saveProfile(profile.copy(driverName = newName))
            
            val currentStandings = repository.getDriverStandingsSync()
            val updated = currentStandings.map {
                if (it.driverName == oldName) {
                    it.copy(driverName = newName)
                } else {
                    it
                }
            }
            repository.saveAllDriverStandings(updated)
        }
    }

    fun selectCar(carId: String) {
        val team = teams.find { it.id == carId } ?: return
        val profile = playerProfile.value
        val level = 1 + (profile.driverXp / 1000)
        
        if (profile.selectedCarId == carId) {
            transferErrorText = null
            return
        }
        
        if (profile.credits < team.transferPrice) {
            transferErrorText = "INSUFFICIENT CREDITS! Transfer requires CR ${team.transferPrice}."
            return
        }
        if (level < team.minLevel) {
            transferErrorText = "INSUFFICIENT DRIVER LEVEL! Requires Level ${team.minLevel}."
            return
        }
        
        transferErrorText = null
        viewModelScope.launch {
            val updated = profile.copy(
                credits = profile.credits - team.transferPrice,
                selectedCarId = carId
            )
            repository.saveProfile(updated)
            initializeStandings()
        }
    }

    fun buyUpgrade(componentType: String) {
        viewModelScope.launch {
            repository.upgradeComponent(componentType)
        }
    }

    fun resetGame() {
        viewModelScope.launch {
            repository.resetProfile()
            delay(100)
            initializeStandings()
        }
    }

    // 7. Start active race simulation
    private fun startRace() {
        val track = selectedTrack ?: return
        val profile = playerProfile.value
        
        // Setup Weather
        when (selectedWeather) {
            Weather.DRY -> {
                isRainingNow = false
                rainIntensity = 0f
            }
            Weather.RAIN -> {
                isRainingNow = true
                rainIntensity = 0.8f
            }
            Weather.DYNAMIC -> {
                isRainingNow = Math.random() < 0.4
                rainIntensity = if (isRainingNow) 0.5f else 0f
            }
        }

        // Reset Race Engineer States
        carCrossedHalfway.clear()
        lastTyreWarning = 0
        lastDamageWarning = 0
        lastRainState = isRainingNow
        lastLapSpoken = 0
        gapSpokenTick = System.currentTimeMillis()
        engineerMessage = null
        gapAheadText = "--"
        gapBehindText = "--"
        raceRewardsCards = null
        
        raceLapLimit = when (selectedGameMode) {
            GameMode.PRACTICE -> 100 // Infinite practice
            GameMode.QUALIFYING -> 1  // One flying lap
            GameMode.SPRINT -> 2      // 2-Lap Sprint
            GameMode.RACE -> 4        // 4-Lap Grand Prix
            GameMode.RETRO_LEGENDS -> 3 // 3-Lap Retro Battle
        }
        
        sessionTimeMillis = 0
        particles.clear()
        
        // Spawn players on start/finish grid (waypoint 0)
        val gridStart = track.waypoints[0]
        val nextPt = track.waypoints[1]
        // Compute heading angle pointing from 0 to 1
        val gridAngle = atan2(nextPt.y - gridStart.y, nextPt.x - gridStart.x)
        
        val teamData = teams.firstOrNull { it.id == profile.selectedCarId } ?: teams[0]
        
        // Initialize player car
        playerCar = Car(
            id = "player",
            name = "YOU (${teamData.name})",
            x = gridStart.x,
            y = gridStart.y,
            angle = gridAngle,
            tyreCompound = selectedTyreCompound,
            teamColorHex = teamData.colorHex,
            isAi = false
        )
        
        // Initialize AI opponents (Teammate + 9 opponent drivers representing the full F1 field)
        aiCars.clear()
        
        val aiDriversToSpawn = mutableListOf<Pair<TeamData, DriverData>>()
        
        if (selectedGameMode == GameMode.RETRO_LEGENDS) {
            val retroLegends = listOf(
                Pair(TeamData("retro_mclaren", "McLaren '88", "#E10600", 99f, 98f, 99f, "", emptyList()), DriverData("Ayrton Senna", 1.0f, isAggressive = true)),
                Pair(TeamData("retro_ferrari", "Ferrari '04", "#D10000", 100f, 99f, 99f, "", emptyList()), DriverData("Michael Schumacher", 1.0f, isAggressive = true)),
                Pair(TeamData("retro_williams_92", "Williams '92", "#FFD200", 98f, 97f, 98f, "", emptyList()), DriverData("Nigel Mansell", 0.95f, isAggressive = true)),
                Pair(TeamData("retro_williams_93", "Williams '93", "#005FFF", 98f, 98f, 98f, "", emptyList()), DriverData("Alain Prost", 0.98f, isAggressive = false)),
                Pair(TeamData("retro_ferrari_75", "Ferrari '75", "#A00000", 96f, 96f, 95f, "", emptyList()), DriverData("Niki Lauda", 0.96f, isAggressive = false)),
                Pair(TeamData("retro_mclaren_98", "McLaren '98", "#808080", 97f, 96f, 97f, "", emptyList()), DriverData("Mika Häkkinen", 0.96f, isAggressive = false)),
                Pair(TeamData("retro_lotus", "Lotus '63", "#004B23", 95f, 95f, 94f, "", emptyList()), DriverData("Jim Clark", 0.97f, isAggressive = false)),
                Pair(TeamData("retro_ferrari_79", "Ferrari '79", "#FF0000", 95f, 94f, 95f, "", emptyList()), DriverData("Gilles Villeneuve", 0.95f, isAggressive = true)),
                Pair(TeamData("retro_brabham", "Brabham '83", "#002060", 96f, 95f, 96f, "", emptyList()), DriverData("Nelson Piquet", 0.94f, isAggressive = false)),
                Pair(TeamData("retro_redbull", "Red Bull '13", "#0F1E36", 97f, 98f, 97f, "", emptyList()), DriverData("Sebastian Vettel", 0.94f, isAggressive = false))
            )
            aiDriversToSpawn.addAll(retroLegends)
        } else {
            val teammateDriver = teamData.drivers.getOrNull(1)
            if (teammateDriver != null) {
                aiDriversToSpawn.add(Pair(teamData, teammateDriver))
            }
            teams.forEach { otherTeam ->
                if (otherTeam.id != teamData.id) {
                    val driver = otherTeam.drivers.firstOrNull()
                    if (driver != null) {
                        aiDriversToSpawn.add(Pair(otherTeam, driver))
                    }
                }
            }
        }
        
        // Place AI slightly behind or to the sides of the player on the staggered grid
        val n = track.waypoints.size
        aiDriversToSpawn.forEachIndexed { index, (aiTeam, driver) ->
            val gridIdx = index + 1
            // Compute a tight grid spacing slot: 35f distance per grid row behind the player
            val (baseX, baseY, wpIdx) = getPointBackwards(track, gridIdx * 35f)
            
            val wp = track.waypoints[wpIdx]
            val nextWp = track.waypoints[(wpIdx + 1) % n]
            
            // Track direction angle
            val angle = atan2(nextWp.y - wp.y, nextWp.x - wp.x)
            // Left or right staggered offset
            val sideOffset = if (gridIdx % 2 == 1) 0.16f else -0.16f
            
            val spawnX = baseX - sin(angle) * (wp.width * sideOffset)
            val spawnY = baseY + cos(angle) * (wp.width * sideOffset)
            
            val modeBonus = if (selectedGameMode == GameMode.SPRINT) 0.15f else if (selectedGameMode == GameMode.RETRO_LEGENDS) 0.25f else 0.0f
            val baseAggression = (if (driver.isAggressive) 0.6f else 0.35f) + modeBonus
            
            aiCars.add(
                Car(
                    id = "ai_${aiTeam.id}_${driver.name.replace(" ", "_")}",
                    name = "${driver.name} (${aiTeam.name})",
                    x = spawnX,
                    y = spawnY,
                    angle = angle,
                    tyreCompound = if (isRainingNow) TyreCompound.WET else TyreCompound.MEDIUM,
                    teamColorHex = aiTeam.colorHex,
                    isAi = true,
                    aiAggression = baseAggression.coerceIn(0.1f, 1.0f),
                    aiSkill = driver.skillRating,
                    currentWaypointIndex = wpIdx,
                    checkpoint = wpIdx
                )
            )
        }
        
        // Start Game Loop Ticker
        isGameRunning = true
        engineSound.start()
        engineSound.volume = 0.15f
        
        gameLoopJob = viewModelScope.launch(Dispatchers.Default) {
            var lastTime = System.currentTimeMillis()
            
            while (isGameRunning) {
                val now = System.currentTimeMillis()
                val delta = (now - lastTime).coerceIn(1L, 100L) // prevent massive jumps if app lags
                lastTime = now
                
                val dt = delta / 1000f
                
                sessionTimeMillis += delta
                if (currentScreen == AppScreen.PLAYING) {
                    currentLapMillis += delta
                }
                
                // Perform Physics and AI ticks
                gameTick(dt)
                
                // Sleep to aim for ~60fps
                delay(15)
            }
        }
    }

    private var gameLoopJob: Job? = null

    private fun stopRace() {
        isGameRunning = false
        gameLoopJob?.cancel()
        engineSound.stop()
        engineSound.volume = 0f
    }

    // 8. Main Game Simulation Tick
    private suspend fun gameTick(dt: Float) {
        val track = selectedTrack ?: return
        val player = playerCar ?: return
        val profile = playerProfile.value
        
        // Sync sound synthesizer parameters
        engineSound.targetFrequency = (150f + (player.rpm / 15000f) * 750f) * (1f - player.damage * 0.2f)
        engineSound.volume = if (currentScreen == AppScreen.PLAYING) 0.30f else 0.05f
        
        player.totalTime += (dt * 1000).toLong()
        
        // 1. Weather dynamic updates
        if (selectedWeather == Weather.DYNAMIC && Math.random() < 0.0005) {
            isRainingNow = !isRainingNow
            rainIntensity = if (isRainingNow) 0.6f else 0f
        }
        
        // Spawn rain particles
        if (isRainingNow && Math.random() < 0.4) {
            for (i in 0..3) {
                val rx = player.x + (Math.random() * 800 - 400).toFloat()
                val ry = player.y + (Math.random() * 800 - 400).toFloat()
                particles.add(
                    Particle(
                        x = rx,
                        y = ry,
                        vx = -120f,
                        vy = 160f, // diagonal falling rain
                        life = 0.8f,
                        maxLife = 0.8f,
                        type = ParticleType.RAIN,
                        color = Color(0x6000A3E0),
                        size = 3f
                    )
                )
            }
        }

        // 2. Player Physics Update
        val playerStatus = PhysicsEngine.checkTrackStatus(player, track)
        player.isOffTrack = playerStatus.isOffTrack
        
        val playerNewParticles = PhysicsEngine.updateCarPhysics(
            car = player,
            throttleInput = throttleInput,
            brakeInput = brakeInput,
            steerInput = steerInput,
            ersBoostActive = ersBoostInput,
            drsActive = player.drsActive,
            isRaining = isRainingNow,
            engineLevel = profile.engineUpgradeLevel,
            aeroLevel = profile.aeroUpgradeLevel,
            brakesLevel = profile.brakesUpgradeLevel,
            dt = dt
        )
        synchronized(particles) {
            particles.addAll(playerNewParticles)
            val pSpark = PhysicsEngine.handleWallCollision(player, playerStatus, dt)
            if (pSpark != null) particles.add(pSpark)
        }
        
        // DRS activation zone logic (Only allowed if speed > 180 and track segment is straights)
        val idx = player.currentWaypointIndex
        // Monza straights
        val isStraightway = if (track.id == "monza") {
            (idx in 0..10) || (idx in 25..32) || (idx in 40..50)
        } else if (track.id == "silverstone") {
            (idx in 0..15) || (idx in 35..45) || (idx in 60..70)
        } else {
            (idx in 0..5) || (idx in 30..38) // Monaco minor tunnels/straights
        }
        player.drsActive = isStraightway && abs(player.speed) > 175f && drsInput && !isRainingNow
        drsState = when {
            isRainingNow -> 0
            !isStraightway -> 0
            player.drsActive -> 2
            else -> 1
        }
        
        // Checkpoints / Lap progression for player
        updateLapTracking(player, track, isPlayer = true)
        
        // 3. AI Opponents Update
        aiCars.forEach { ai ->
            ai.totalTime += (dt * 1000).toLong()
            val aiInputs = AiDirector.computeAiInputs(
                car = ai,
                track = track,
                playerPositionX = player.x,
                playerPositionY = player.y,
                playerSpeed = player.speed,
                isRaining = isRainingNow,
                difficultyMultiplier = selectedDifficulty.speedMultiplier
            )
            
            val aiStatus = PhysicsEngine.checkTrackStatus(ai, track)
            ai.isOffTrack = aiStatus.isOffTrack
            
            val aiNewParticles = PhysicsEngine.updateCarPhysics(
                car = ai,
                throttleInput = aiInputs.throttle,
                brakeInput = aiInputs.brake,
                steerInput = aiInputs.steering,
                ersBoostActive = aiInputs.ersBoost,
                drsActive = ai.drsActive,
                isRaining = isRainingNow,
                engineLevel = 1, // standard AI values
                aeroLevel = 1,
                brakesLevel = 1,
                dt = dt
            )
            synchronized(particles) {
                particles.addAll(aiNewParticles)
                val pWall = PhysicsEngine.handleWallCollision(ai, aiStatus, dt)
                if (pWall != null) particles.add(pWall)
            }
            
            updateLapTracking(ai, track, isPlayer = false)
        }
        
        // 4. Resolve Car-to-Car Collisions
        val allCars = mutableListOf(player) + aiCars
        for (i in allCars.indices) {
            for (j in (i + 1) until allCars.size) {
                val spark = PhysicsEngine.resolveCarCollision(allCars[i], allCars[j])
                if (spark != null) {
                    synchronized(particles) {
                        particles.add(spark)
                    }
                }
            }
        }
        
        // 5. Update Particles
        synchronized(particles) {
            val iterator = particles.iterator()
            while (iterator.hasNext()) {
                val p = iterator.next()
                p.x += p.vx * dt
                p.y += p.vy * dt
                p.life -= dt
                if (p.life <= 0f) {
                    iterator.remove()
                }
            }
        }
        
        // 6. Compute Real-time Positions/Leaderboard
        // Sort by LAP, CHECKPOINT (nearest waypoint)
        val rankedCars = allCars.sortedWith(compareByDescending<Car> { it.lap }
            .thenByDescending { it.checkpoint }
            .thenBy { it.totalTime }
        )
        
        val newLeaderboard = rankedCars.mapIndexed { idx, car ->
            val pointsAwarded = when (idx) {
                0 -> 25
                1 -> 18
                2 -> 15
                3 -> 12
                4 -> 10
                5 -> 8
                6 -> 6
                7 -> 4
                8 -> 2
                9 -> 1
                else -> 0
            }
            RaceResult(
                position = idx + 1,
                carName = car.name,
                teamColorHex = car.teamColorHex,
                bestLapTime = if (car.bestLapTime == Long.MAX_VALUE) 0L else car.bestLapTime,
                totalTime = car.totalTime,
                points = pointsAwarded,
                isPlayer = !car.isAi,
                status = if (car.damage >= 0.95f) "DNF" else "FINISHED"
            )
        }
        
        leaderboard.clear()
        leaderboard.addAll(newLeaderboard)
        
        // Find player and opponents in rankedCars to compute physical time gaps
        val playerIndex = rankedCars.indexOfFirst { !it.isAi }
        val carAhead = if (playerIndex > 0) rankedCars[playerIndex - 1] else null
        val carBehind = if (playerIndex < rankedCars.size - 1) rankedCars[playerIndex + 1] else null
        
        val playerWpCount = player.lap * track.waypoints.size + player.currentWaypointIndex
        val aheadWpCount = carAhead?.let { it.lap * track.waypoints.size + it.currentWaypointIndex } ?: 0
        val behindWpCount = carBehind?.let { it.lap * track.waypoints.size + it.currentWaypointIndex } ?: 0
        
        val gapAheadSeconds = if (carAhead != null) {
            val diff = aheadWpCount - playerWpCount
            (diff * 0.15f).coerceAtLeast(0.1f)
        } else 0f
        
        val gapBehindSeconds = if (carBehind != null) {
            val diff = playerWpCount - behindWpCount
            (diff * 0.15f).coerceAtLeast(0.1f)
        } else 0f
        
        gapAheadText = if (carAhead != null) "${String.format("%.1f", gapAheadSeconds)}s" else "--"
        gapBehindText = if (carBehind != null) "${String.format("%.1f", gapBehindSeconds)}s" else "--"
        
        // --- CONTEXTUAL RACE ENGINEER SYSTEM TRIGGERS ---
        val sysTime = System.currentTimeMillis()
        
        // A. Race session startup message (only if player has just started moving/grid check)
        if (player.lap == 1 && player.checkpoint == 0 && lastLapSpoken == 0) {
            speakEngineerMessage("Radio check, radio check. We are good to go, let's keep it clean on lap one.")
            lastLapSpoken = 1
        }
        
        // B. Lap crossing contextual update
        if (player.lap > lastLapSpoken) {
            lastLapSpoken = player.lap
            val lapPhrase = when {
                selectedGameMode == GameMode.PRACTICE -> "Starting lap ${player.lap}. Keep pushing, gathering data."
                racePosition == 1 -> "Lap ${player.lap}. You are in the lead. Beautiful drive so far, keep it tidy."
                else -> {
                    val gapPart = if (gapAheadSeconds > 0.1f) "Gap to the car ahead is ${String.format("%.1f", gapAheadSeconds)} seconds." else ""
                    "Lap ${player.lap}. We are currently P${racePosition}. $gapPart"
                }
            }
            speakEngineerMessage(lapPhrase)
        }
        
        // C. Live gap threats
        if (sysTime - gapSpokenTick > 15000) { // every 15s max to avoid audio overload
            gapSpokenTick = sysTime
            if (player.lap > 1 && selectedGameMode != GameMode.PRACTICE) {
                if (gapBehindSeconds in 0.1f..1.5f) {
                    speakEngineerMessage("Car behind is closing in, gap is ${String.format("%.1f", gapBehindSeconds)} seconds. Defensive line!")
                } else if (racePosition > 1 && gapAheadSeconds in 0.1f..2.5f) {
                    speakEngineerMessage("You are catching the car in front, gap is ${String.format("%.1f", gapAheadSeconds)} seconds. Power up the ERS!")
                }
            }
        }
        
        // D. Tyre wear thresholds
        val currentWearPct = (player.tyreWear * 100).toInt()
        if (currentWearPct >= 80 && lastTyreWarning < 80) {
            lastTyreWarning = 80
            speakEngineerMessage("Warning: tyres are completely worn out! Critical grip loss. Box box this lap, box box!")
        } else if (currentWearPct >= 60 && lastTyreWarning < 60) {
            lastTyreWarning = 60
            speakEngineerMessage("Tyres are heavily degraded, wear is at sixty percent. Plan for a pit stop.")
        } else if (currentWearPct >= 40 && lastTyreWarning < 40) {
            lastTyreWarning = 40
            speakEngineerMessage("Tyre wear is crossing forty percent. Cornering traction is dropping.")
        } else if (currentWearPct < 20) {
            // Reset warning when fitting fresh tires
            lastTyreWarning = 0
        }
        
        // E. Collision / Damage warning
        val currentDamagePct = (player.damage * 100).toInt()
        if (currentDamagePct >= 80 && lastDamageWarning < 80) {
            lastDamageWarning = 80
            speakEngineerMessage("Critical car damage! Bring the car in this lap, box box!")
        } else if (currentDamagePct >= 50 && lastDamageWarning < 50) {
            lastDamageWarning = 50
            speakEngineerMessage("Severe wing and chassis damage. Take it easy on the curbs or we will crash.")
        } else if (currentDamagePct >= 20 && lastDamageWarning < 20) {
            lastDamageWarning = 20
            speakEngineerMessage("Collision detected. We have taken minor bodywork damage. Try to keep it clean.")
        } else if (currentDamagePct < 10) {
            lastDamageWarning = 0
        }
        
        // F. Rain / Track weather updates
        if (isRainingNow && !lastRainState) {
            lastRainState = true
            speakEngineerMessage("Heavy rain is starting to fall! The track is wet. We need to box for wet tyres, copy?")
        } else if (!isRainingNow && lastRainState) {
            lastRainState = false
            speakEngineerMessage("The rain is stopping. A dry line will appear soon.")
        }
        
        // Live UI telemetry
        val playerPosIdx = leaderboard.indexOfFirst { it.isPlayer }
        racePosition = if (playerPosIdx != -1) playerPosIdx + 1 else 1
        
        speedText = abs(player.speed).toInt().toString()
        gearText = when {
            player.speed < 1f && brakeInput > 0.5f -> "R"
            player.speed < 2f -> "N"
            else -> player.gear.toString()
        }
        rpmValue = player.rpm
        tyreWearPct = player.tyreWear
        damagePct = player.damage
        ersPct = player.ersEnergy
        
        // 7. Check DNF/Finishing conditions
        if (player.damage >= 0.95f) {
            // Player DNFed
            withContext(Dispatchers.Main) {
                navigateTo(AppScreen.RESULTS)
            }
        } else if (selectedGameMode != GameMode.PRACTICE && player.lap > raceLapLimit) {
            // Race finished successfully!
            withContext(Dispatchers.Main) {
                // Award currency based on position and game mode
                val prize = when (selectedGameMode) {
                    GameMode.RETRO_LEGENDS -> when (racePosition) {
                        1 -> 25000
                        2 -> 18000
                        3 -> 12000
                        else -> 6000
                    }
                    GameMode.RACE -> when (racePosition) {
                        1 -> 15000
                        2 -> 10000
                        3 -> 7500
                        else -> 4000
                    }
                    GameMode.SPRINT -> when (racePosition) {
                        1 -> 8000
                        2 -> 5500
                        3 -> 4000
                        else -> 2000
                    }
                    else -> when (racePosition) { // Qualifying
                        1 -> 4000
                        2 -> 3000
                        3 -> 2000
                        else -> 1000
                    }
                }

                // Award Driver XP
                val xpEarned = when (racePosition) {
                    1 -> 500
                    2 -> 400
                    3 -> 300
                    in 4..10 -> 200
                    else -> 100
                }

                val currentProfile = repository.getProfile()
                val isWin = racePosition == 1
                val isPodium = racePosition <= 3

                val updatedProfile = currentProfile.copy(
                    credits = currentProfile.credits + prize,
                    driverXp = currentProfile.driverXp + xpEarned,
                    racesCompleted = currentProfile.racesCompleted + 1,
                    wins = currentProfile.wins + (if (isWin) 1 else 0),
                    podiums = currentProfile.podiums + (if (isPodium) 1 else 0)
                )
                repository.saveProfile(updatedProfile)
                
                // Award F1 Clash-style random cards as a race victory crate!
                val cardRewards = repository.awardRandomCards(minAmount = 4, maxAmount = 12)
                raceRewardsCards = cardRewards
                
                // Update best lap record
                if (player.bestLapTime != Long.MAX_VALUE) {
                    repository.checkAndUpdateBestLap(track.id, player.bestLapTime, player.tyreCompound.name)
                }

                // If in Season Mode, update driver standings!
                if (isSeasonActive) {
                    val standings = repository.getDriverStandingsSync().toMutableList()
                    newLeaderboard.forEach { res ->
                        val driverName = if (res.isPlayer) updatedProfile.driverName else res.carName.substringBefore(" (")
                        val matchIdx = standings.indexOfFirst { it.driverName == driverName }
                        if (matchIdx != -1) {
                            val current = standings[matchIdx]
                            standings[matchIdx] = current.copy(points = current.points + res.points)
                        }
                    }
                    repository.saveAllDriverStandings(standings)

                    if (activeSeasonRound >= 6) {
                        // Season Completed! Pay out 25,000 CR championship reward bonus
                        seasonFinishedBonusAwarded = true
                        isSeasonActive = false
                        activeSeasonRound = 1
                        repository.saveProfile(updatedProfile.copy(credits = updatedProfile.credits + 25000))
                    } else {
                        activeSeasonRound += 1
                    }
                }
                
                navigateTo(AppScreen.RESULTS)
            }
        }
        
        // Pit Lane Detection for all tracks
        val totalWps = track.waypoints.size
        val pitEntryStart = totalWps - 15
        val pitEntryEnd = totalWps - 2
        
        val inPitZone = player.currentWaypointIndex in pitEntryStart..pitEntryEnd
        
        if (inPitZone && currentScreen == AppScreen.PLAYING) {
            if (player.speed < 95f) {
                showPitEntryPrompt = false
                withContext(Dispatchers.Main) {
                    enterPitStop()
                }
            } else {
                showPitEntryPrompt = true
            }
        } else {
            showPitEntryPrompt = false
        }
    }

    private fun updateLapTracking(car: Car, track: Track, isPlayer: Boolean) {
        val n = track.waypoints.size
        
        // Checkpoints are divided along the waypoints
        val curCheckpoint = car.currentWaypointIndex
        car.checkpoint = curCheckpoint
        
        // Track if this car has crossed the halfway mark (middle sector of the track)
        if (curCheckpoint in (n / 2 - 10)..(n / 2 + 10)) {
            carCrossedHalfway[car.id] = true
        }
        
        // Crossed start finish line (moving from waypoint (N-5..N-1) to (0..5))
        if (car.checkpoint in 0..5 && car.currentWaypointIndex < 10) {
            // Prevent backwards lap cheat and premature start triggers: 
            // Verify they have completed at least the halfway mark of the track during this lap
            val completedPreviousLapCheck = carCrossedHalfway[car.id] == true
            if (completedPreviousLapCheck && car.totalTime > 5000) {
                // Save sector times & full lap
                if (isPlayer) {
                    lastLapMillis = currentLapMillis
                    if (currentLapMillis < bestLapMillis || bestLapMillis == 0L) {
                        bestLapMillis = currentLapMillis
                    }
                    
                    // Delta calculation against Track record
                    val diff = currentLapMillis - track.recordTime
                    isDeltaNegative = diff < 0
                    val sign = if (isDeltaNegative) "" else "+"
                    deltaText = "$sign${String.format("%.2f", diff / 1000f)}s"
                    
                    currentLapMillis = 0L
                    sector1Millis = 0L
                    sector2Millis = 0L
                }
                
                if (currentLapMillis < car.bestLapTime) {
                    car.bestLapTime = currentLapMillis
                }
                car.lastLapTime = currentLapMillis
                car.lap++
                
                // Reset halfway flag for the new lap
                carCrossedHalfway[car.id] = false
            }
        }
        
        // Sectors timing triggers
        val sector1Point = n / 3
        val sector2Point = (n * 2) / 3
        
        if (isPlayer) {
            if (car.currentWaypointIndex == sector1Point && sector1Millis == 0L) {
                sector1Millis = currentLapMillis
            }
            if (car.currentWaypointIndex == sector2Point && sector2Millis == 0L) {
                sector2Millis = currentLapMillis - sector1Millis
            }
        }
    }

    private fun getPointBackwards(track: Track, distance: Float): Triple<Float, Float, Int> {
        val waypoints = track.waypoints
        val n = waypoints.size
        var remaining = distance
        var currIdx = 0
        while (remaining > 0f) {
            val prevIdx = (currIdx - 1 + n) % n
            val pCurr = waypoints[currIdx]
            val pPrev = waypoints[prevIdx]
            val dx = pCurr.x - pPrev.x
            val dy = pCurr.y - pPrev.y
            val segLen = kotlin.math.sqrt(dx * dx + dy * dy)
            if (segLen == 0f) {
                currIdx = prevIdx
                continue
            }
            if (remaining <= segLen) {
                val t = (segLen - remaining) / segLen
                val x = pPrev.x + dx * t
                val y = pPrev.y + dy * t
                return Triple(x, y, prevIdx)
            }
            remaining -= segLen
            currIdx = prevIdx
        }
        val p = waypoints[0]
        return Triple(p.x, p.y, 0)
    }

    // 9. PIT STOP MINIGAME LOGIC
    private fun enterPitStop() {
        val player = playerCar ?: return
        player.speed = 0f
        player.vx = 0f
        player.vy = 0f
        
        pitStopStage = 1 // Tyre Selection Screen first
        pitStopTimer = 0f
        pitPromptText = "SELECT NEW TYRE COMPOUND"
        pitStopResultText = ""
        navigateTo(AppScreen.PIT_STOP)
    }

    fun confirmTyresAndStart(compound: TyreCompound) {
        selectedPitTyre = compound
        pitStopStage = 2
        pitPromptText = "TAP WHEN GAUGE IS IN GREEN TO JACK UP!"
        
        // Randomize first QTE target zone
        qteTargetAngleStart = 35f + (Math.random() * 50f).toFloat()
        qteTargetAngleEnd = qteTargetAngleStart + 40f + (Math.random() * 10f).toFloat()
        
        startQteLoop()
        startPitStopStopwatch()
    }

    private fun startQteLoop() {
        qteLoopJob?.cancel()
        qteNeedleAngle = 0f
        var direction = 1f
        val sweepSpeed = 240f // degrees per second
        qteLoopJob = viewModelScope.launch(Dispatchers.Default) {
            var lastTime = System.currentTimeMillis()
            while (isActive && (pitStopStage in 2..4)) {
                val now = System.currentTimeMillis()
                val dt = (now - lastTime) / 1000f
                lastTime = now
                
                qteNeedleAngle += direction * sweepSpeed * dt
                if (qteNeedleAngle >= 180f) {
                    qteNeedleAngle = 180f
                    direction = -1f
                } else if (qteNeedleAngle <= 0f) {
                    qteNeedleAngle = 0f
                    direction = 1f
                }
                delay(16)
            }
        }
    }

    private fun startPitStopStopwatch() {
        stopwatchJob?.cancel()
        pitStopTimer = 0f
        stopwatchJob = viewModelScope.launch(Dispatchers.Default) {
            var lastTime = System.currentTimeMillis()
            while (isActive && currentScreen == AppScreen.PIT_STOP && pitStopStage in 2..4) {
                val now = System.currentTimeMillis()
                val dt = (now - lastTime) / 1000f
                lastTime = now
                pitStopTimer += dt
                delay(20)
            }
        }
    }

    fun onPitStopTap() {
        if (pitStopStage !in 2..4) return
        
        val hit = qteNeedleAngle in qteTargetAngleStart..qteTargetAngleEnd
        
        if (hit) {
            pitStopResultText = "PERFECT ACTION! ✨"
            // No penalty
        } else {
            pitStopResultText = "JAMMED NUT! (+1.5s PENALTY) ⚠️"
            pitStopTimer += 1.5f // instant 1.5s penalty
        }
        
        // Move to next stage
        pitStopStage++
        
        if (pitStopStage == 3) {
            pitPromptText = "TAP WHEN GAUGE IS IN GREEN TO SWAP TYRES!"
            // Randomize next target zone
            qteTargetAngleStart = 30f + (Math.random() * 60f).toFloat()
            qteTargetAngleEnd = qteTargetAngleStart + 35f + (Math.random() * 10f).toFloat()
        } else if (pitStopStage == 4) {
            pitPromptText = "TAP WHEN GAUGE IS IN GREEN TO LOWER JACKS!"
            // Randomize next target zone
            qteTargetAngleStart = 40f + (Math.random() * 50f).toFloat()
            qteTargetAngleEnd = qteTargetAngleStart + 35f + (Math.random() * 10f).toFloat()
        } else if (pitStopStage == 5) {
            pitPromptText = "PIT STOP COMPLETED!"
            qteLoopJob?.cancel()
            stopwatchJob?.cancel()
        }
    }

    fun completePitStopAndResume() {
        val player = playerCar ?: return
        val track = selectedTrack ?: return
        
        // Fit chosen tyres, fully repair damage, and reset wear
        player.tyreCompound = selectedPitTyre
        player.tyreWear = 0f
        player.damage = 0f
        
        // Resume race screen
        navigateTo(AppScreen.PLAYING)
        
        // Push player forward on pit exit (Waypoints 1 or 2 is a great launching spot)
        player.speed = 85f
        
        // Place them slightly ahead of start/finish at waypoint 2 or 3 to simulate exiting the pitlane safely
        val launchWpIdx = (track.waypoints.size / 30).coerceIn(2, 5)
        val nextPt = track.waypoints[launchWpIdx]
        val afterPt = track.waypoints[launchWpIdx + 1]
        val launchAngle = atan2(afterPt.y - nextPt.y, afterPt.x - nextPt.x)
        
        player.x = nextPt.x
        player.y = nextPt.y
        player.angle = launchAngle
        player.vx = cos(launchAngle) * 850f
        player.vy = sin(launchAngle) * 850f
        
        stopwatchJob?.cancel()
        qteLoopJob?.cancel()
    }

    fun exitToMenu() {
        stopRace()
        navigateTo(AppScreen.MAIN_MENU)
    }

    fun cleanup() {
        stopRace()
    }

    override fun onCleared() {
        super.onCleared()
        stopRace()
        tts?.stop()
        tts?.shutdown()
    }
}
