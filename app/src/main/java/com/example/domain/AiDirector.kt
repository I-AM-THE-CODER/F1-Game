package com.example.domain

import kotlin.math.*

object AiDirector {

    data class AiInputs(
        val throttle: Float,
        val brake: Float,
        val steering: Float,
        val ersBoost: Boolean
    )

    /**
     * Compute AI inputs for a car based on track geometry and other race states
     */
    fun computeAiInputs(
        car: Car,
        track: Track,
        playerPositionX: Float,
        playerPositionY: Float,
        playerSpeed: Float,
        isRaining: Boolean,
        difficultyMultiplier: Float = 1.0f
    ): AiInputs {
        val waypoints = track.waypoints
        val n = waypoints.size
        
        // 1. Dynamic Lookahead based on speed
        // The faster the AI goes, the further ahead it must look to steer smoothly!
        val lookAhead = (4 + (car.speed / 60f).toInt()).coerceAtMost(16)
        val targetIndex = (car.currentWaypointIndex + lookAhead) % n
        val targetPt = waypoints[targetIndex]
        
        // Add tiny lateral offsets based on AI personality/aggression to create a "racing line variation"
        // This makes the AI look natural and prevents them from racing in a single file line
        val noiseOffset = sin(car.totalTime.toDouble() / 1500.0 + car.aiAggression * 10f).toFloat() * 12f * (1f - car.aiAggression)
        val targetX = targetPt.x + cos(car.angle + PI.toFloat()/2f) * noiseOffset
        val targetY = targetPt.y + sin(car.angle + PI.toFloat()/2f) * noiseOffset
        
        // 2. Compute Steering Angle
        val desiredAngle = atan2(targetY - car.y, targetX - car.x)
        var angleDiff = desiredAngle - car.angle
        
        // Normalize angleDiff to [-PI, PI]
        while (angleDiff < -PI) angleDiff += (2 * PI).toFloat()
        while (angleDiff > PI) angleDiff -= (2 * PI).toFloat()
        
        // Steer input proportional to angle difference
        val steeringInput = (angleDiff * 3.0f).coerceIn(-1.0f, 1.0f)
        
        // 3. Analyze Track Curvature (Look ahead further to predict corners and brake early!)
        val curveLookAhead = (lookAhead + 10).coerceAtMost(25)
        val curveIndex = (car.currentWaypointIndex + curveLookAhead) % n
        val curvePt = waypoints[curveIndex]
        
        val angleToCurve = atan2(curvePt.y - car.y, curvePt.x - car.x)
        var curvatureDiff = abs(angleToCurve - car.angle)
        while (curvatureDiff > PI) curvatureDiff = (2 * PI).toFloat() - curvatureDiff
        
        // 4. Target Speed computation
        // Scale baseMaxSpeed based on driver skill (real F1 driver talent)
        // A driver with 1.0 skill gets full speed, 0.7 skill gets ~90% speed
        val skillFactor = 0.85f + car.aiSkill * 0.15f
        val baseMaxSpeedScaled = (if (isRaining) 260f else 335f) * skillFactor
        
        // High curvature (sharp corners) drops target speed down to 80-120 km/h
        val curvatureFactor = (curvatureDiff / (PI.toFloat() / 2f)).coerceIn(0f, 1f)
        var targetSpeed = baseMaxSpeedScaled * (1.0f - curvatureFactor * 0.70f) * difficultyMultiplier
        
        // Aggressive AI brakes slightly later and drives harder
        targetSpeed += car.aiAggression * 15f * difficultyMultiplier
        
        // If tyres are highly worn or car is damaged, reduce target speed for safety!
        if (car.tyreWear > 0.7f) targetSpeed *= 0.85f
        if (car.damage > 0.4f) targetSpeed *= (1f - car.damage * 0.3f)
        
        // Off-track: prioritize steering back onto track and slow down
        if (car.isOffTrack) {
            targetSpeed = 70f
        }
        
        // 5. Compute Throttle vs Braking based on speed difference
        var throttle = 0f
        var brake = 0f
        
        val speedKmh = abs(car.speed)
        
        if (speedKmh < targetSpeed) {
            // Accelerate
            // Smoothly ease throttle on wet tracks to avoid wheelspin/skidding
            val throttleGain = if (isRaining) 0.7f else 1.0f
            throttle = ((targetSpeed - speedKmh) / 30f).coerceIn(0.2f, 1.0f) * throttleGain
            brake = 0f
        } else {
            // Decelerate / Brake
            throttle = 0f
            val overspeed = speedKmh - targetSpeed
            // Brake harder if far over target speed
            brake = (overspeed / 25f).coerceIn(0.1f, 1.0f)
        }
        
        // 6. Tactically use ERS Boost and DRS
        var ersBoost = false
        
        // Use ERS boost if on a straightaway (low curvature ahead) and going fast, or chasing the player closely
        val dxPlayer = playerPositionX - car.x
        val dyPlayer = playerPositionY - car.y
        val distToPlayer = sqrt(dxPlayer * dxPlayer + dyPlayer * dyPlayer)
        
        val isOnStraight = curvatureDiff < 0.15f && speedKmh > 160f
        val isChasingPlayer = distToPlayer < 350f && speedKmh < playerSpeed && car.ersEnergy > 20f
        
        if ((isOnStraight || isChasingPlayer) && car.ersEnergy > 5f && throttle > 0.8f) {
            ersBoost = true
        }
        
        // Enable DRS if on a straightway and speed is high
        car.drsActive = isOnStraight && speedKmh > 190f && !isRaining
        
        return AiInputs(
            throttle = throttle,
            brake = brake,
            steering = steeringInput,
            ersBoost = ersBoost
        )
    }
}
