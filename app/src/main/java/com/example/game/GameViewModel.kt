package com.example.game

import android.app.Application
import android.content.Context
import android.graphics.Point
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GameDatabase
import com.example.data.GameRepository
import com.example.data.LeaderboardEntry
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Random
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

enum class GameState {
    LOGIN,
    INSTRUCTIONS,
    PLAYING,
    PAUSED,
    GAME_OVER
}

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val sharedPrefs = application.getSharedPreferences("ushostel_catdrop_prefs", Context.MODE_PRIVATE)
    private val database = GameDatabase.getDatabase(application)
    private val repository = GameRepository(database.leaderboardDao())

    // Game states
    private val _gameState = MutableStateFlow(GameState.LOGIN)
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()

    // User Profile
    private val _userEmail = MutableStateFlow("")
    val userEmail: StateFlow<String> = _userEmail.asStateFlow()

    private val _userUsername = MutableStateFlow("")
    val userUsername: StateFlow<String> = _userUsername.asStateFlow()

    // Score Board
    private val _score = MutableStateFlow(0)
    val score: StateFlow<Int> = _score.asStateFlow()

    private val _highScore = MutableStateFlow(0)
    val highScore: StateFlow<Int> = _highScore.asStateFlow()

    private val _lives = MutableStateFlow(3)
    val lives: StateFlow<Int> = _lives.asStateFlow()

    private val _timeRemainingMillis = MutableStateFlow(60000L) // 60 Seconds Match
    val timeRemainingMillis: StateFlow<Long> = _timeRemainingMillis.asStateFlow()

    private val _speedLevel = MutableStateFlow(1)
    val speedLevel: StateFlow<Int> = _speedLevel.asStateFlow()

    // Active Game Elements
    private val _fallingItems = MutableStateFlow<List<FallingItem>>(emptyList())
    val fallingItems: StateFlow<List<FallingItem>> = _fallingItems.asStateFlow()

    private val _floatingPoints = MutableStateFlow<List<FloatingPoint>>(emptyList())
    val floatingPoints: StateFlow<List<FloatingPoint>> = _floatingPoints.asStateFlow()

    private val _particles = MutableStateFlow<List<CatchParticle>>(emptyList())
    val particles: StateFlow<List<CatchParticle>> = _particles.asStateFlow()

    // Leaderboard flow from Room
    val leaderboardEntries = repository.topScores

    // Player Virtual metrics
    private val _playerX = MutableStateFlow(380f) // virtual width is 1000f, catcher starts centered
    val playerX: StateFlow<Float> = _playerX.asStateFlow()

    private var targetPlayerX = 380f
    val playerWidth = 240f // Catcher width
    val playerHeight = 75f

    // Internal physics engines
    private var gameLoopJob: Job? = null
    private val random = Random()
    private var itemIdCounter = 0L
    private var floatingIdCounter = 0L
    private var particleIdCounter = 0L
    private var spawnAccumulator = 0f

    // Performance and Reward
    private val _unlockedReward = MutableStateFlow(false)
    val unlockedReward: StateFlow<Boolean> = _unlockedReward.asStateFlow()

    private val _performancePercentage = MutableStateFlow(0f)
    val performancePercentage: StateFlow<Float> = _performancePercentage.asStateFlow()

    // Vibration / Flashing feedback State
    private val _screenFlash = MutableStateFlow(false)
    val screenFlash: StateFlow<Boolean> = _screenFlash.asStateFlow()

    init {
        // Load logged in Profile if exists
        val savedEmail = sharedPrefs.getString("email", "") ?: ""
        val savedName = sharedPrefs.getString("username", "") ?: ""
        if (savedEmail.isNotEmpty() && savedName.isNotEmpty()) {
            _userEmail.value = savedEmail
            _userUsername.value = savedName
            _gameState.value = GameState.INSTRUCTIONS
            fetchHighScore(savedEmail)
        }
    }

    private fun fetchHighScore(email: String) {
        viewModelScope.launch {
            _highScore.value = repository.getUserHighScore(email)
        }
    }

    fun login(email: String, username: String) {
        val cleanEmail = email.trim()
        val cleanName = username.trim()
        if (cleanEmail.isNotEmpty() && cleanName.isNotEmpty()) {
            sharedPrefs.edit()
                .putString("email", cleanEmail)
                .putString("username", cleanName)
                .apply()

            _userEmail.value = cleanEmail
            _userUsername.value = cleanName
            _gameState.value = GameState.INSTRUCTIONS
            fetchHighScore(cleanEmail)
        }
    }

    fun logout() {
        sharedPrefs.edit().clear().apply()
        _userEmail.value = ""
        _userUsername.value = ""
        _gameState.value = GameState.LOGIN
    }

    fun startGame() {
        _score.value = 0
        _lives.value = 3
        _timeRemainingMillis.value = 60000L
        _speedLevel.value = 1
        _fallingItems.value = emptyList()
        _floatingPoints.value = emptyList()
        _particles.value = emptyList()
        _unlockedReward.value = false
        _performancePercentage.value = 0f
        targetPlayerX = 380f
        _playerX.value = 380f
        spawnAccumulator = 0f

        _gameState.value = GameState.PLAYING
        startPhysicsLoop()
    }

    fun pauseGame() {
        if (_gameState.value == GameState.PLAYING) {
            _gameState.value = GameState.PAUSED
        }
    }

    fun resumeGame() {
        if (_gameState.value == GameState.PAUSED) {
            _gameState.value = GameState.PLAYING
        }
    }

    fun setInstructionsRead() {
        if (_gameState.value == GameState.INSTRUCTIONS) {
            startGame()
        }
    }

    // Input handlers
    fun moveCatcherDelta(deltaPx: Float, canvasWidth: Float) {
        if (_gameState.value != GameState.PLAYING) return
        val conversionFactor = 1000f / canvasWidth
        val virtualDelta = deltaPx * conversionFactor
        targetPlayerX = (targetPlayerX + virtualDelta).coerceIn(0f, 1000f - playerWidth)
    }

    fun tapMoveLeft() {
        if (_gameState.value != GameState.PLAYING) return
        targetPlayerX = (targetPlayerX - 85f).coerceIn(0f, 1000f - playerWidth)
    }

    fun tapMoveRight() {
        if (_gameState.value != GameState.PLAYING) return
        targetPlayerX = (targetPlayerX + 85f).coerceIn(0f, 1000f - playerWidth)
    }

    fun keyboardMove(direction: Int) { // -1 for left, 1 for right
        if (_gameState.value != GameState.PLAYING) return
        val speedFactor = 50f
        targetPlayerX = (targetPlayerX + direction * speedFactor).coerceIn(0f, 1000f - playerWidth)
    }

    private fun startPhysicsLoop() {
        gameLoopJob?.cancel()
        gameLoopJob = viewModelScope.launch {
            var lastTime = System.currentTimeMillis()
            while (isActive && _gameState.value == GameState.PLAYING) {
                val now = System.currentTimeMillis()
                val elapsed = (now - lastTime).coerceIn(10L, 100L)
                lastTime = now

                tickPhysics(elapsed)
                delay(33L) // Target 30 FPS gameplay updates
            }
        }
    }

    private fun tickPhysics(dtMillis: Long) {
        // Decrease time
        val currentTimer = _timeRemainingMillis.value
        val newTimer = currentTimer - dtMillis
        if (newTimer <= 0) {
            _timeRemainingMillis.value = 0L
            endGame()
            return
        }
        _timeRemainingMillis.value = newTimer

        // Dynamic difficulty calculation based on matching timeline (Every 8 seconds)
        val elapsedSeconds = (60000L - newTimer) / 1000f
        val newSpeedLevel = (elapsedSeconds / 8f).toInt() + 1
        _speedLevel.value = newSpeedLevel

        val speedMultiplier = 1.0f + (newSpeedLevel - 1) * 0.15f // 15% increase per level
        val spawnMultiplier = 1.0f + (newSpeedLevel - 1) * 0.12f // spawn rate increases

        // Smoothly interpolate player catcher x
        val diffX = targetPlayerX - _playerX.value
        _playerX.value += diffX * 0.28f // Juicy slide interpolation!

        // Update active falling elements
        val itemsList = _fallingItems.value.toMutableList()
        val iterator = itemsList.iterator()

        val baseSpeed = 11f // Default falling speed
        val stepShift = baseSpeed * speedMultiplier * (dtMillis / 33f)

        while (iterator.hasNext()) {
            val item = iterator.next()
            val nextY = item.y + stepShift
            var keep = true

            // Collision check with catcher at bottom (between Virtual Y = 1380 and 1450)
            if (nextY >= 1370f && nextY <= 1440f) {
                val playerLeft = _playerX.value
                val playerRight = playerLeft + playerWidth
                val itemCenterX = item.x

                // Horizontal hit check with small padding
                if (itemCenterX >= playerLeft - 20f && itemCenterX <= playerRight + 20f) {
                    // Item CAUGHT!
                    scoreItem(item)
                    keep = false
                    iterator.remove()
                }
            }

            // Drop past screen limit
            if (keep && nextY > 1650f) {
                if (item.type == ItemType.CAT) {
                    // Small penalty/visual drop for missed cats
                    _score.value = max(0, _score.value - 5)
                    addFloatingPoint(item.x, 1550f, "-5 Miss 😿", Color.Gray)
                }
                keep = false
                iterator.remove()
            }

            if (keep) {
                // Update item states
                val nextRotation = (item.rotation + item.rotationSpeed * (dtMillis / 33f)) % 360f
                val idx = itemsList.indexOf(item)
                if (idx != -1) {
                    itemsList[idx] = item.copy(y = nextY, rotation = nextRotation)
                }
            }
        }
        _fallingItems.value = itemsList

        // Spawner algorithm
        val spawnDelay = max(450f, 1400f / spawnMultiplier)
        spawnAccumulator += dtMillis
        if (spawnAccumulator >= spawnDelay) {
            spawnItem()
            spawnAccumulator = 0f
        }

        // Particle updates
        val particleList = _particles.value.mapNotNull { particle ->
            if (particle.age >= particle.maxAge) null
            else particle.copy(
                x = particle.x + particle.vx,
                y = particle.y + particle.vy,
                age = particle.age + 1
            )
        }
        _particles.value = particleList

        // Floating points text animation updates
        val pointList = _floatingPoints.value.mapNotNull { floatText ->
            if (floatText.age >= floatText.maxAge) null
            else floatText.copy(
                y = floatText.y - 3f, // Float upwards
                age = floatText.age + 1
            )
        }
        _floatingPoints.value = pointList
    }

    private fun spawnItem() {
        val randVal = random.nextInt(100)
        val type: ItemType
        val emoji: String
        val scoreValue: Int
        val label: String

        when {
            randVal < 70 -> { // 70% Cats
                type = ItemType.CAT
                val cat = GameData.HOSTEL_CATS[random.nextInt(GameData.HOSTEL_CATS.size)]
                emoji = cat.emoji
                scoreValue = cat.score
                label = cat.name
            }
            randVal < 85 -> { // 15% Avocado
                type = ItemType.AVOCADO
                emoji = GameData.AVOCADO_EMOJI
                scoreValue = GameData.AVOCADO_SCORE
                label = "Avocado Bonus"
            }
            else -> { // 15% Junk
                type = ItemType.JUNK
                val junk = GameData.JUNK_ITEMS[random.nextInt(GameData.JUNK_ITEMS.size)]
                emoji = junk.emoji
                scoreValue = junk.penalty
                label = junk.name
            }
        }

        val vx = random.nextFloat() * 900f + 50f // Virtual width bounds
        val rotSpeed = (random.nextFloat() * 8f - 4f) // random spin

        val item = FallingItem(
            id = itemIdCounter++,
            x = vx,
            y = -100f,
            type = type,
            emoji = emoji,
            pointValue = scoreValue,
            name = label,
            rotationSpeed = rotSpeed
        )
        _fallingItems.value = _fallingItems.value + item
    }

    private fun scoreItem(item: FallingItem) {
        val isNegativeScore = item.pointValue < 0
        val sign = if (isNegativeScore) "" else "+"
        val scoreDiff = item.pointValue

        // Update score
        _score.value = max(0, _score.value + scoreDiff)

        // Floating color styling
        val color = when (item.type) {
            ItemType.CAT -> Color(0xFFFFB74D) // Bright Peach
            ItemType.AVOCADO -> Color(0xFF81C784) // Luminous Lime
            ItemType.JUNK -> Color(0xFFE57373) // Alert Red
        }

        // Add Juice Floating text
        addFloatingPoint(item.x, 1370f, "$sign$scoreDiff ${item.emoji}", color)

        // Emit explosion particles
        generateParticles(item.x, 1390f, color, if (item.type == ItemType.AVOCADO) 25 else 12)

        // Handle negative traps / life rules
        if (item.type == ItemType.JUNK) {
            val remainLives = _lives.value - 1
            _lives.value = max(0, remainLives)
            triggerScreenFlash()
            if (remainLives <= 0) {
                endGame()
            }
        }
    }

    private fun addFloatingPoint(x: Float, y: Float, text: String, color: Color) {
        val floatText = FloatingPoint(
            id = floatingIdCounter++,
            x = x,
            y = y,
            text = text,
            color = color,
            age = 0
        )
        _floatingPoints.value = _floatingPoints.value + floatText
    }

    private fun generateParticles(cx: Float, cy: Float, color: Color, count: Int) {
        val newParticles = mutableListOf<CatchParticle>()
        for (i in 0 until count) {
            val angle = random.nextFloat() * 2 * Math.PI
            val speed = random.nextFloat() * 12f + 3f
            val vx = (cos(angle) * speed).toFloat()
            val vy = (sin(angle) * speed).toFloat() - 3f // burst with floating rise bias
            val size = random.nextFloat() * 14f.dpToPx() + 6f.dpToPx()

            newParticles.add(
                CatchParticle(
                    id = particleIdCounter++,
                    x = cx,
                    y = cy,
                    vx = vx,
                    vy = vy,
                    color = color,
                    size = size,
                    age = 0
                )
            )
        }
        _particles.value = _particles.value + newParticles
    }

    private fun triggerScreenFlash() {
        viewModelScope.launch {
            _screenFlash.value = true
            delay(120)
            _screenFlash.value = false
        }
    }

    private fun endGame() {
        _gameState.value = GameState.GAME_OVER
        gameLoopJob?.cancel()

        // Calculate performance ratio
        val currentScore = _score.value
        val pr = (currentScore.toFloat() / GameData.TARGET_SCORE.toFloat()) * 100f
        _performancePercentage.value = pr

        val unlocked = pr >= 95f
        _unlockedReward.value = unlocked

        // Track and persist in local Room Leaderboard Database
        val email = _userEmail.value
        val username = _userUsername.value
        if (email.isNotEmpty() && username.isNotEmpty()) {
            viewModelScope.launch {
                val entity = LeaderboardEntry(
                    username = username,
                    email = email,
                    score = currentScore,
                    performancePercentage = pr,
                    rewardUnlocked = unlocked
                )
                repository.insertScore(entity)

                // Refresh high score
                val currentHigh = _highScore.value
                if (currentScore > currentHigh) {
                    _highScore.value = currentScore
                }
            }
        }
    }

    fun clearScores() {
        viewModelScope.launch {
            repository.clearLeaderboard()
            _highScore.value = 0
        }
    }

    private fun dpToPx(): Float {
        return 2f // virtual representation
    }

    private fun Float.dpToPx(): Float = this * 2.5f

    override fun onCleared() {
        super.onCleared()
        gameLoopJob?.cancel()
    }
}
