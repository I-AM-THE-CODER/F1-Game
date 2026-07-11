package com.example.domain

import androidx.compose.ui.graphics.Color
import kotlin.math.*

object PhysicsEngine {

    class SegmentDistanceResult(
        val projX: Float,
        val projY: Float,
        val distance: Float,
        val t: Float
    )

    /**
     * Compute closest point and distance from car (px, py) to track centerline segment (ax, ay) -> (bx, by)
     */
    fun getDistanceToSegment(pX: Float, pY: Float, aX: Float, aY: Float, bX: Float, bY: Float): SegmentDistanceResult {
        val abX = bX - aX
        val abY = bY - aY
        val apX = pX - aX
        val apY = pY - aY
        
        val abLenSq = abX * abX + abY * abY
        if (abLenSq == 0f) {
            val dist = sqrt(apX * apX + apY * apY)
            return SegmentDistanceResult(aX, aY, dist, 0f)
        }
        
        var t = (apX * abX + apY * abY) / abLenSq
        t = t.coerceIn(0f, 1f)
        
        val projX = aX + t * abX
        val projY = aY + t * abY
        
        val distX = pX - projX
        val distY = pY - projY
        val dist = sqrt(distX * distX + distY * distY)
        
        return SegmentDistanceResult(projX, projY, dist, t)
    }

    /**
     * Checks if car is on track and returns distance from centerline and nearest track width
     */
    fun checkTrackStatus(car: Car, track: Track): TrackStatus {
        val waypoints = track.waypoints
        val n = waypoints.size
        
        var minDistance = Float.MAX_VALUE
        var closestSegmentIndex = 0
        var closestProjX = 0f
        var closestProjY = 0f
        var interpolatedWidth = 80f
        
        // Check current segment and 5 segments forward/backward to keep it fast (60 FPS!)
        val startIdx = (car.currentWaypointIndex - 8 + n) % n
        for (i in 0 until 18) {
            val idx = (startIdx + i) % n
            val nextIdx = (idx + 1) % n
            
            val p0 = waypoints[idx]
            val p1 = waypoints[nextIdx]
            
            val res = getDistanceToSegment(car.x, car.y, p0.x, p0.y, p1.x, p1.y)
            if (res.distance < minDistance) {
                minDistance = res.distance
                closestSegmentIndex = idx
                closestProjX = res.projX
                closestProjY = res.projY
                // Interpolate width
                interpolatedWidth = p0.width + (p1.width - p0.width) * res.t
            }
        }
        
        // Update car's tracking waypoint
        car.currentWaypointIndex = closestSegmentIndex
        
        // Is car off track? Asphalt edge is at half-width
        val trackBoundary = interpolatedWidth / 2f
        val isOff = minDistance > trackBoundary
        
        return TrackStatus(
            isOffTrack = isOff,
            distanceFromCenter = minDistance,
            boundaryLimit = trackBoundary,
            closestProjX = closestProjX,
            closestProjY = closestProjY,
            segmentIndex = closestSegmentIndex
        )
    }

    data class TrackStatus(
        val isOffTrack: Boolean,
        val distanceFromCenter: Float,
        val boundaryLimit: Float,
        val closestProjX: Float,
        val closestProjY: Float,
        val segmentIndex: Int
    )

    /**
     * Physics Tick: Update car position, velocity, heading, RPM, and gear
     */
    fun updateCarPhysics(
        car: Car,
        throttleInput: Float, // 0 to 1
        brakeInput: Float,    // 0 to 1
        steerInput: Float,    // -1 to 1
        ersBoostActive: Boolean,
        drsActive: Boolean,
        isRaining: Boolean,
        engineLevel: Int, // 0 to 5 upgrades
        aeroLevel: Int,   // 0 to 5 upgrades
        brakesLevel: Int,  // 0 to 5 upgrades
        dt: Float         // Delta time (seconds)
    ): List<Particle> {
        val particles = mutableListOf<Particle>()
        
        car.isBraking = brakeInput > 0.15f
        
        // 1. Upgrade coefficients (levels 1 to 10, where 1 is base level)
        val enginePowerCoeff = 1.0f + ((engineLevel - 1) * 0.05f)
        val aeroGripCoeff = 1.0f + ((aeroLevel - 1) * 0.06f)
        val brakePowerCoeff = 1.0f + ((brakesLevel - 1) * 0.07f)
        
        // 2. Tyre Wear & Grip multipliers
        val wearPenalty = (1f - car.tyreWear * 0.40f) // Soft tires lose 40% grip when fully worn
        var weatherMultiplier = 1.0f
        
        if (isRaining) {
            weatherMultiplier = car.tyreCompound.wetGrip // Wet tires excel in wet, slicks fail (wetGrip < 0.6)
        } else {
            // Wet tires degrade fast on dry track
            if (car.tyreCompound == TyreCompound.WET) {
                car.tyreWear = (car.tyreWear + TyreCompound.WET.wearRate * 1.5f * dt).coerceAtMost(1f)
                weatherMultiplier = 0.85f // Wets have slightly less dry grip
            }
        }
        
        val baseTyreGrip = car.tyreCompound.baseGrip * wearPenalty * weatherMultiplier
        
        // 3. Accelerate Tyre Degradation based on lateral slip and wheelspin
        val lateralSlipForce = abs(car.vx * -sin(car.angle) + car.vy * cos(car.angle))
        val gripStress = (lateralSlipForce / 120f).coerceIn(1.0f, 3.5f)
        val finalWearRate = car.tyreCompound.wearRate * gripStress
        car.tyreWear = (car.tyreWear + finalWearRate * dt).coerceAtMost(1f)
        
        // 4. ERS Hybrid Boost Logic (Player and AI can trigger this)
        var isBoosting = false
        if (ersBoostActive && car.ersEnergy > 0f) {
            isBoosting = true
            car.ersEnergy = (car.ersEnergy - 12f * dt).coerceAtLeast(0f) // 8.3 seconds of battery
        } else if (!ersBoostActive && car.speed > 50f) {
            // Recharge ERS under braking/deceleration
            if (brakeInput > 0.2f) {
                car.ersEnergy = (car.ersEnergy + 10f * dt * brakeInput).coerceAtMost(100f)
            } else {
                car.ersEnergy = (car.ersEnergy + 1.2f * dt).coerceAtMost(100f) // Slow passive charge
            }
        }
        
        // 5. Compute forces
        // Engine Force (HP)
        val baseEngineForce = 1500f * enginePowerCoeff
        val boostForce = if (isBoosting) 700f else 0f
        val currentEngineForce = (throttleInput * (baseEngineForce + boostForce)) * (1.0f - car.damage * 0.5f) // Damage cuts power by up to 50%
        
        // Aero Downforce - provides massive grip at high speed
        val currentSpeedMS = car.speed / 3.6f
        val downforceGripFactor = 0.0035f * aeroGripCoeff * (currentSpeedMS * currentSpeedMS)
        val totalGrip = (baseTyreGrip * 15f + downforceGripFactor).coerceAtMost(55f)
        
        // Drag Force (increases quadratically with speed)
        // DRS reduces drag by 35% on straightaways
        val dragCoeff = if (drsActive) 0.00018f else 0.00028f
        val dragForce = dragCoeff * (car.speed * car.speed)
        
        // Rolling resistance / Grass friction
        val baseFriction = 0.15f * car.speed
        val offTrackFriction = if (car.isOffTrack) 1.2f * car.speed else 0f
        val frictionForce = baseFriction + offTrackFriction
        
        // Braking Force
        val brakeForce = brakeInput * 3000f * brakePowerCoeff
        
        // 6. Project Velocity to local Space (Forward vs Sideways)
        // Cos/Sin of Heading
        val cosA = cos(car.angle)
        val sinA = sin(car.angle)
        
        // Local velocities
        var vForward = car.vx * cosA + car.vy * sinA
        var vSide = -car.vx * sinA + car.vy * cosA
        
        // Update Steering
        val steerSpeed = 4.8f * (1.0f - (car.speed / 340f).coerceIn(0f, 0.5f)) // Less steering angle at high speed
        car.steerAngle = steerInput * 0.35f
        
        // Rotate heading based on steering and velocity
        if (abs(vForward) > 5f) {
            val directionFactor = if (vForward > 0) 1f else -1f
            car.angle += car.steerAngle * steerSpeed * directionFactor * dt
            // Wrap angle [0, 2pi]
            if (car.angle < 0) car.angle += (2.0 * PI).toFloat()
            if (car.angle > 2.0 * PI) car.angle -= (2.0 * PI).toFloat()
        }
        
        // Apply Forward Acceleration
        var forceForward = currentEngineForce - dragForce - frictionForce
        if (vForward > 2f) {
            forceForward -= brakeForce
        } else if (vForward < -1f) {
            forceForward += brakeForce // Reverse brake
        } else if (brakeInput > 0.5f && vForward <= 2f && vForward >= -15f) {
            // Brake triggers Reverse when static/very slow
            forceForward -= 600f
        }
        
        val mass = 800f // 800kg F1 car
        val accelForward = forceForward / mass
        vForward += accelForward * (dt * 60f) // scale time steps for gameplay feel
        
        // Cap max backward speed
        if (vForward < -35f) vForward = -35f
        
        // Apply Lateral Grip and Slide Physics
        // Tires resist side velocity. Under perfect grip: vSide -> 0
        // Max side speed holding grip is totalGrip
        val maxHoldingSideForce = totalGrip * 8f
        val targetSideReduction = vSide * totalGrip * 0.25f // Grip pulls side speed back
        
        val gripThreshold = totalGrip * 1.5f
        val isSkidding = abs(vSide) > gripThreshold
        
        if (isSkidding) {
            // Skidding/Drifting: slide sideways, lose speed, create smoke particles!
            vSide -= (targetSideReduction * 0.45f) * dt
            vForward -= (abs(vSide) * 0.15f) * dt // Skidding scrubs off forward momentum
            
            // Generate tyre mark / gravel groove particles (at rear wheels)
            if (car.speed > 80f && Math.random() < 0.3) {
                val tyreMarkColor = if (car.isOffTrack) Color(0x20B59768) else Color(0x30111111)
                particles.add(
                    Particle(
                        x = car.x - cosA * 20f + (Math.random() * 6 - 3).toFloat(),
                        y = car.y - sinA * 20f + (Math.random() * 6 - 3).toFloat(),
                        vx = 0f,
                        vy = 0f,
                        life = 1.5f,
                        maxLife = 1.5f,
                        type = ParticleType.TYRE_MARK,
                        color = tyreMarkColor,
                        size = 6f
                    )
                )
                // Emit tire smoke or brown gravel dust particles
                val dustColor = if (car.isOffTrack) Color(0x55C2A677) else Color(0x40CCCCCC)
                val dustSize = if (car.isOffTrack) 14f else 8f
                particles.add(
                    Particle(
                        x = car.x - cosA * 20f,
                        y = car.y - sinA * 20f,
                        vx = -cosA * car.speed * 0.1f + (Math.random() * 20 - 10).toFloat(),
                        vy = -sinA * car.speed * 0.1f + (Math.random() * 20 - 10).toFloat(),
                        life = 0.6f,
                        maxLife = 0.6f,
                        type = ParticleType.SMOKE,
                        color = dustColor,
                        size = dustSize
                    )
                )
            }
        } else {
            // High grip: side velocity is zeroed almost instantly
            vSide -= targetSideReduction * 0.95f
        }
        
        // Re-combine Forward and Side velocities into World coordinates
        car.vx = vForward * cosA - vSide * sinA
        car.vy = vForward * sinA + vSide * cosA
        
        // Update Position
        car.x += car.vx * dt
        car.y += car.vy * dt
        
        // Update Speed (km/h)
        val velocityMagnitude = sqrt(car.vx * car.vx + car.vy * car.vy)
        car.speed = velocityMagnitude * 0.1f // scaled mapping
        if (vForward < 0) car.speed = -car.speed
        
        // 7. Gearbox & RPM model
        updateGearAndRpm(car)
        
        // 8. Titanium underfloor sparks from bottoming out on kerbs / off-track
        val sparkChance = if (car.isOffTrack) 0.14f else 0.02f
        if (car.speed > 140f && Math.random() < (sparkChance * (car.speed / 200f))) {
            val sparkColor = if (Math.random() < 0.3) Color(0xFFFFB300) else Color(0xFFFF5722)
            particles.add(
                Particle(
                    x = car.x - cosA * 12f + (Math.random() * 8 - 4).toFloat(),
                    y = car.y - sinA * 12f + (Math.random() * 8 - 4).toFloat(),
                    vx = -cosA * car.speed * 0.3f + (Math.random() * 50 - 25).toFloat(),
                    vy = -sinA * car.speed * 0.3f + (Math.random() * 50 - 25).toFloat(),
                    life = 0.3f + (Math.random() * 0.2f).toFloat(),
                    maxLife = 0.5f,
                    type = ParticleType.SPARK,
                    color = sparkColor,
                    size = 2f + (Math.random() * 2f).toFloat()
                )
            )
            // Minor floor wear/damage if off-track & speed is high
            if (!car.isAi && car.isOffTrack && abs(car.speed) > 150f && Math.random() < 0.1) {
                car.damage = (car.damage + 0.002f).coerceAtMost(0.95f)
            }
        }

        // 9. Rain Spray / Rooster Tail plume at high speeds
        if (isRaining && car.speed > 70f) {
            val sprayDensity = if (car.speed > 180f) 0.65f else 0.32f
            if (Math.random() < sprayDensity) {
                particles.add(
                    Particle(
                        x = car.x - cosA * 22f + (Math.random() * 8 - 4).toFloat(),
                        y = car.y - sinA * 22f + (Math.random() * 8 - 4).toFloat(),
                        vx = -cosA * car.speed * 0.15f + (Math.random() * 25 - 12.5f).toFloat(),
                        vy = -sinA * car.speed * 0.15f + (Math.random() * 25 - 12.5f).toFloat(),
                        life = 0.4f + (Math.random() * 0.3f).toFloat(),
                        maxLife = 0.7f,
                        type = ParticleType.SMOKE,
                        color = Color(0x30E2EAFB), // Soft misty white-blue rain spray
                        size = 5f + (Math.random() * 9f).toFloat()
                    )
                )
            }
        }
        
        return particles
    }

    private fun updateGearAndRpm(car: Car) {
        val speedKmh = abs(car.speed)
        
        // Automatic gearbox mapping
        val nextGear = when {
            speedKmh < 50f -> 1
            speedKmh < 90f -> 2
            speedKmh < 130f -> 3
            speedKmh < 170f -> 4
            speedKmh < 210f -> 5
            speedKmh < 255f -> 6
            speedKmh < 300f -> 7
            else -> 8
        }
        
        if (nextGear != car.gear) {
            car.gear = nextGear
        }
        
        // RPM model matching speed in that gear
        val maxRpmInGear = 15000f
        val idleRpm = 1200f
        
        val gearSpeedMin = when (car.gear) {
            1 -> 0f
            2 -> 45f
            3 -> 85f
            4 -> 125f
            5 -> 165f
            6 -> 205f
            7 -> 250f
            else -> 295f
        }
        
        val gearSpeedMax = when (car.gear) {
            1 -> 55f
            2 -> 95f
            3 -> 135f
            4 -> 175f
            5 -> 215f
            6 -> 260f
            7 -> 305f
            else -> 360f
        }
        
        val ratio = ((speedKmh - gearSpeedMin) / (gearSpeedMax - gearSpeedMin)).coerceIn(0f, 1f)
        car.rpm = idleRpm + ratio * (maxRpmInGear - idleRpm)
    }

    /**
     * Resolves collisions between two cars
     */
    fun resolveCarCollision(carA: Car, carB: Car): Particle? {
        val dx = carB.x - carA.x
        val dy = carB.y - carA.y
        val dist = sqrt(dx * dx + dy * dy)
        
        val minCollisionDistance = 32f // size threshold for cars
        
        if (dist < minCollisionDistance && dist > 0f) {
            // Overlap depth
            val overlap = minCollisionDistance - dist
            
            // Normal collision vector
            val nx = dx / dist
            val ny = dy / dist
            
            // Push cars away equally based on mass (800kg each)
            carA.x -= nx * (overlap / 2f)
            carA.y -= ny * (overlap / 2f)
            carB.x += nx * (overlap / 2f)
            carB.y += ny * (overlap / 2f)
            
            // Elastic collision bounce calculation
            val kx = carA.vx - carB.vx
            val ky = carA.vy - carB.vy
            val relativeSpeed = kx * nx + ky * ny
            
            if (relativeSpeed > 0) {
                // Bounce impulse
                val restitution = 0.35f // F1 cars are brittle, don't bounce extremely like bumper cars
                val impulse = (1f + restitution) * relativeSpeed / 2f
                
                carA.vx -= nx * impulse
                carA.vy -= ny * impulse
                carB.vx += nx * impulse
                carB.vy += ny * impulse
                
                // Take damage depending on collision energy
                if (relativeSpeed > 15f) {
                    val damageAmt = (relativeSpeed / 1500f).coerceAtMost(0.20f)
                    if (!carA.isAi) carA.damage = (carA.damage + damageAmt).coerceAtMost(0.95f)
                    if (!carB.isAi) carB.damage = (carB.damage + damageAmt).coerceAtMost(0.95f)
                }
                
                // Return a spark particle at the midpoint of collision
                return Particle(
                    x = (carA.x + carB.x) / 2f,
                    y = (carA.y + carB.y) / 2f,
                    vx = (Math.random() * 120 - 60).toFloat(),
                    vy = (Math.random() * 120 - 60).toFloat(),
                    life = 0.5f,
                    maxLife = 0.5f,
                    type = ParticleType.SPARK,
                    color = Color(0xFFFF5722),
                    size = 5f
                )
            }
        }
        return null
    }

    /**
     * Resolves track boundary collisions, preventing cars from flying into outer space!
     */
    fun handleWallCollision(car: Car, status: TrackStatus, dt: Float): Particle? {
        val margin = status.boundaryLimit + 10f // safety barrier buffer
        if (status.distanceFromCenter > margin) {
            // Calculate outward normal from track centerline
            val nx = (car.x - status.closestProjX) / status.distanceFromCenter
            val ny = (car.y - status.closestProjY) / status.distanceFromCenter
            
            // Pull car back inside the barrier
            car.x = status.closestProjX + nx * margin
            car.y = status.closestProjY + ny * margin
            
            // Reflect velocity with heavy bounce dampening (F1 safety barrier absorbs energy)
            val velDotNormal = car.vx * nx + car.vy * ny
            if (velDotNormal > 0) {
                car.vx = (car.vx - 2 * velDotNormal * nx) * 0.15f
                car.vy = (car.vy - 2 * velDotNormal * ny) * 0.15f
                
                // Take structural damage from crash
                val impactForce = velDotNormal * 0.12f
                if (!car.isAi && impactForce > 4f) {
                    val damageAmt = (impactForce / 400f).coerceAtMost(0.35f)
                    car.damage = (car.damage + damageAmt).coerceAtMost(0.95f)
                }
                
                // Spark splash!
                return Particle(
                    x = car.x - nx * 10f,
                    y = car.y - ny * 10f,
                    vx = nx * -80f + (Math.random() * 80 - 40).toFloat(),
                    vy = ny * -80f + (Math.random() * 80 - 40).toFloat(),
                    life = 0.6f,
                    maxLife = 0.6f,
                    type = ParticleType.SPARK,
                    color = Color(0xFFFFCC00),
                    size = 4f
                )
            }
        }
        return null
    }
}
