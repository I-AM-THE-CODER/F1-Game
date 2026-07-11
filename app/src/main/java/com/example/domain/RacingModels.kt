package com.example.domain

import androidx.compose.ui.graphics.Color

enum class GameMode {
    PRACTICE,
    QUALIFYING,
    RACE,
    SPRINT,
    RETRO_LEGENDS
}

enum class Weather {
    DRY,
    RAIN,
    DYNAMIC
}

enum class ParticleType {
    SMOKE,
    SPARK,
    RAIN,
    TYRE_MARK
}

enum class CameraMode {
    BIRDS_EYE,
    CHASE,
    COCKPIT
}

data class Particle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var life: Float,
    var maxLife: Float,
    val type: ParticleType,
    val color: Color,
    val size: Float = 4f
)

data class Waypoint(
    val x: Float,
    val y: Float,
    val width: Float
)

data class Track(
    val id: String,
    val name: String,
    val waypoints: List<Waypoint>,
    val lengthMeters: Int,
    val difficulty: String,
    val recordTime: Long,
    val description: String
)

data class TyreCompound(
    val name: String,
    val baseGrip: Float,
    val wearRate: Float, // Wear per second of running
    val wetGrip: Float,
    val colorHex: String,
    val description: String
) {
    companion object {
        val SOFT = TyreCompound("SOFT", 1.25f, 0.04f, 0.5f, "#E10600", "Maximum grip, very fast degradation")
        val MEDIUM = TyreCompound("MEDIUM", 1.12f, 0.018f, 0.6f, "#FFD200", "Balanced performance and longevity")
        val HARD = TyreCompound("HARD", 1.0f, 0.008f, 0.65f, "#FFFFFF", "Lower grip, extremely long life")
        val WET = TyreCompound("WET", 0.6f, 0.03f, 1.25f, "#00A3E0", "Treaded tire for rainy tracks")
    }
}

data class Car(
    val id: String,
    val name: String,
    var x: Float,
    var y: Float,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var angle: Float = 0f, // in radians
    var steerAngle: Float = 0f,
    var speed: Float = 0f, // km/h
    var gear: Int = 1,
    var rpm: Float = 1000f,
    var tyreWear: Float = 0f, // 0 to 1 (1 = fully worn, 0 = brand new)
    var tyreCompound: TyreCompound = TyreCompound.MEDIUM,
    var damage: Float = 0f, // 0 to 1 (1 = destroyed)
    val teamColorHex: String,
    val isAi: Boolean,
    val aiAggression: Float = 0.5f,
    val aiSkill: Float = 0.8f,
    
    // Racing tracking
    var currentWaypointIndex: Int = 0,
    var lap: Int = 1,
    var checkpoint: Int = 0,
    var lastLapTime: Long = 0,
    var bestLapTime: Long = Long.MAX_VALUE,
    var currentLapTime: Long = 0,
    
    // F1 Hybrid systems
    var ersEnergy: Float = 100f, // 0 to 100%
    var drsActive: Boolean = false,
    var isOffTrack: Boolean = false,
    var isBraking: Boolean = false, // Glow effect during heavy braking
    var totalTime: Long = 0
)

data class RaceResult(
    val position: Int,
    val carName: String,
    val teamColorHex: String,
    val bestLapTime: Long,
    val totalTime: Long,
    val points: Int,
    val isPlayer: Boolean,
    val status: String // "FINISHED", "DNF", "PIT"
)

enum class GameDifficulty(val displayName: String, val speedMultiplier: Float, val description: String) {
    EASY("EASY", 0.85f, "AI drivers are conservative and brake early."),
    MEDIUM("MEDIUM", 1.0f, "Standard realistic competition."),
    HARD("HARD", 1.12f, "AI drives aggressively and brakes late!"),
    LEGEND("LEGEND", 1.25f, "AI is lightning fast and near flawless!")
}

data class DriverData(
    val name: String,
    val skillRating: Float, // 0.0f to 1.0f
    val isAggressive: Boolean = false
)
