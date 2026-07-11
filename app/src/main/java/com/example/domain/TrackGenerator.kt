package com.example.domain

import kotlin.math.cos
import kotlin.math.sin

object TrackGenerator {
    
    fun getAvailableTracks(): List<Track> {
        return listOf(
            generateSakhir(),
            generateJeddah(),
            generateMelbourne(),
            generateSuzuka(),
            generateShanghai(),
            generateMiami(),
            generateImola(),
            generateMonaco(),
            generateMontreal(),
            generateBarcelona(),
            generateRedBullRing(),
            generateSilverstone(),
            generateHungaroring(),
            generateSpa(),
            generateZandvoort(),
            generateMonza(),
            generateBaku(),
            generateSingapore(),
            generateCota(),
            generateMexicoCity(),
            generateInterlagos(),
            generateLasVegas(),
            generateLusail(),
            generateYasMarina(),
            generateNordschleife()
        )
    }

    private fun generateMonza(): Track {
        // Monza - Temple of Speed (High speed, long straights, sharp chicanes)
        val rawPoints = listOf(
            // Pit straight / Start-Finish
            Waypoint(2000f, 4000f, 100f), // Start/Finish grid [Index 0]
            Waypoint(2000f, 3200f, 100f),
            Waypoint(2000f, 2500f, 100f), // Speed trap
            
            // Turn 1 & 2: Variante del Rettifilo (Tight chicane)
            Waypoint(2000f, 2000f, 60f),  // T1 Brake point
            Waypoint(2020f, 1950f, 55f),  // T1 Apex (Right)
            Waypoint(1970f, 1920f, 55f),  // T2 Apex (Left)
            Waypoint(1900f, 1900f, 75f),  // Exit Retifilio
            
            // Curva Grande (High speed right hander)
            Waypoint(1600f, 1800f, 100f),
            Waypoint(1400f, 1600f, 100f),
            Waypoint(1300f, 1300f, 100f),
            Waypoint(1350f, 1000f, 100f),
            
            // Turn 4 & 5: Variante della Roggia (Chicane)
            Waypoint(1500f, 850f, 80f),
            Waypoint(1550f, 800f, 55f),   // Roggia Left Apex
            Waypoint(1500f, 750f, 55f),   // Roggia Right Apex
            Waypoint(1450f, 700f, 75f),
            
            // Turn 6 & 7: Curve di Lesmo (Two medium speed right-handers)
            Waypoint(1600f, 600f, 85f),   // Lesmo 1 Apex
            Waypoint(1800f, 600f, 85f),   
            Waypoint(1950f, 650f, 85f),   // Lesmo 2 Apex
            Waypoint(2100f, 750f, 90f),
            
            // Curva del Serraglio & Straight (DRS Zone 2)
            Waypoint(2400f, 1000f, 100f),
            Waypoint(2800f, 1300f, 100f),
            Waypoint(3200f, 1600f, 100f),
            Waypoint(3500f, 1900f, 100f),
            
            // Turn 8, 9 & 10: Variante Ascari (Fast Left-Right-Left chicane)
            Waypoint(3800f, 2200f, 80f),  // Entry
            Waypoint(3850f, 2280f, 65f),  // Ascari Apex 1
            Waypoint(3780f, 2350f, 65f),  // Ascari Apex 2
            Waypoint(3850f, 2420f, 70f),  // Ascari Apex 3
            Waypoint(4000f, 2500f, 90f),  // Exit
            
            // Back straight (DRS Zone 1)
            Waypoint(4300f, 2800f, 100f),
            Waypoint(4600f, 3200f, 100f),
            
            // Turn 11: Curva Parabolica / Alboreto (Huge sweeping right hander)
            Waypoint(4800f, 3700f, 90f),  // Parabolica entry
            Waypoint(4700f, 4100f, 95f),  // Mid parabolica
            Waypoint(4400f, 4300f, 100f), // Apex Parabolica
            Waypoint(3800f, 4300f, 105f), // Parabolica exit
            Waypoint(3000f, 4200f, 105f)  // Rejoining start-finish straight
        )
        
        return Track(
            id = "monza",
            name = "Monza (Italy)",
            waypoints = subdivideTrack(rawPoints, 3),
            lengthMeters = 5793,
            difficulty = "Easy",
            recordTime = 79120, // 1:19.120
            description = "The 'Temple of Speed'. Features incredibly long straightaways punctuated by tight chicanes, requiring ultra-low aerodynamic drag and massive engine power."
        )
    }

    private fun generateMonaco(): Track {
        // Monaco - Tight Street Circuit (Twisty, narrow, extremely technical, zero room for error)
        val rawPoints = listOf(
            Waypoint(1000f, 1000f, 50f), // Start/Finish grid [Index 0]
            Waypoint(1000f, 850f, 50f),
            
            // Turn 1: Sainte Devote (90 degree right)
            Waypoint(1000f, 700f, 45f),
            Waypoint(1050f, 650f, 40f),
            
            // Beau Rivage climb (Up hill left curve)
            Waypoint(1200f, 600f, 50f),
            Waypoint(1350f, 550f, 50f),
            
            // Turn 3 & 4: Massenet & Casino Square
            Waypoint(1500f, 500f, 45f),  // Massenet (Left)
            Waypoint(1600f, 550f, 45f),  // Casino (Right)
            
            // Mirabeau Haute (Tight right hander)
            Waypoint(1650f, 650f, 40f),
            
            // Turn 6: Grand Hotel Hairpin (The slowest corner in F1, extremely tight)
            Waypoint(1600f, 720f, 35f),
            Waypoint(1530f, 740f, 30f),  // Apex
            Waypoint(1600f, 760f, 35f),
            
            // Turn 7 & 8: Mirabeau Bas & Portier (Right handers leading to tunnel)
            Waypoint(1700f, 800f, 40f),
            Waypoint(1750f, 880f, 45f),  // Portier entry
            
            // The Tunnel (Long sweeping right hander, dark and fast)
            Waypoint(1650f, 1050f, 55f),
            Waypoint(1500f, 1200f, 55f),
            Waypoint(1300f, 1300f, 55f),
            
            // Nouvelle Chicane (Left-Right braking zone at exit of tunnel)
            Waypoint(1150f, 1350f, 40f),  // Braking
            Waypoint(1100f, 1380f, 35f),  // Chicane Left Apex
            Waypoint(1130f, 1420f, 35f),  // Chicane Right Apex
            
            // Tabac (Fast left hander along the harbour)
            Waypoint(1180f, 1500f, 45f),
            
            // Louis Chiron / Swimming Pool Chicane (Fast left-right, then tight right-left)
            Waypoint(1150f, 1650f, 45f),
            Waypoint(1100f, 1720f, 40f),
            Waypoint(1130f, 1780f, 40f),
            
            // Turn 18 & 19: Rascasse & Anthony Noghes (Extremely tight double right)
            Waypoint(1050f, 1850f, 35f),  // Rascasse entry
            Waypoint(980f, 1820f, 35f),   // Rascasse Apex
            Waypoint(980f, 1700f, 40f),   // Noghes Entry
            Waypoint(950f, 1600f, 45f),   // Noghes Exit
            Waypoint(950f, 1300f, 50f)    // Heading back to main straight
        )
        
        return Track(
            id = "monaco",
            name = "Monaco (Monte Carlo)",
            waypoints = subdivideTrack(rawPoints, 3),
            lengthMeters = 3337,
            difficulty = "Expert",
            recordTime = 71010, // 1:11.010
            description = "A tight, narrow, street circuit lined with unforgiving barriers. Zero run-off areas, slow technical corners like the Grand Hotel Hairpin, requiring absolute precision."
        )
    }

    private fun generateSilverstone(): Track {
        // Silverstone - Home of British Motor Racing (Fast sweeping corners, high downforce)
        val rawPoints = listOf(
            // Hamilton Straight / Start-Finish
            Waypoint(2000f, 2000f, 95f),
            Waypoint(2000f, 1500f, 95f),
            
            // Abbey & Arena Section
            Waypoint(2000f, 1100f, 90f),  // Abbey fast right
            Waypoint(2100f, 900f, 85f),
            Waypoint(2050f, 750f, 65f),   // Arena sharp hairpin right
            Waypoint(1900f, 750f, 75f),
            
            // Wellington Straight
            Waypoint(1600f, 800f, 95f),
            Waypoint(1200f, 900f, 95f),
            
            // Brooklands & Luffield (Slow double apex left-right)
            Waypoint(900f, 1000f, 75f),   // Brooklands Left
            Waypoint(850f, 1150f, 75f),
            Waypoint(920f, 1300f, 70f),   // Luffield Right looping
            Waypoint(1050f, 1350f, 85f),
            
            // Woodcote & National Pit Straight (DRS Zone)
            Waypoint(1250f, 1400f, 95f),
            Waypoint(1500f, 1450f, 95f),
            
            // Copse Corner (Flat-out high-speed right-hander)
            Waypoint(1850f, 1500f, 95f),  // Copse Apex
            
            // Maggots, Becketts & Chapel (Legendary high-speed sweeping sequence)
            Waypoint(2150f, 1550f, 90f),  // Maggots entry
            Waypoint(2350f, 1500f, 80f),  // Maggots Apex
            Waypoint(2450f, 1350f, 75f),  // Becketts Apex (Left)
            Waypoint(2600f, 1250f, 70f),  // Becketts Apex (Right)
            Waypoint(2650f, 1150f, 75f),  // Chapel Apex (Left)
            
            // Hangar Straight (DRS Zone)
            Waypoint(2800f, 900f, 95f),
            Waypoint(3100f, 600f, 95f),
            
            // Stowe Corner (Fast right-hander)
            Waypoint(3300f, 4000f, 85f),  // Entry
            Waypoint(3200f, 4200f, 85f),  // Stowe Apex
            
            // Vale & Club (Sharp braking zone & looping right corner to grid)
            Waypoint(2900f, 4100f, 80f),  // Vale braking
            Waypoint(2820f, 4180f, 60f),  // Vale sharp left Apex
            Waypoint(2750f, 4000f, 70f),  // Club Right Entry
            Waypoint(2600f, 3800f, 80f),  // Club Apex
            Waypoint(2300f, 3400f, 90f),  // Club Exit
            Waypoint(2100f, 2500f, 95f)   // Straightening out to start finish
        )
        
        return Track(
            id = "silverstone",
            name = "Silverstone (UK)",
            waypoints = subdivideTrack(rawPoints, 3),
            lengthMeters = 5891,
            difficulty = "Medium",
            recordTime = 87030, // 1:27.030
            description = "The historical home of F1. Renowned for fast, sweeping corners like Maggots, Becketts, and Copse, which test aerodynamic downforce and driver courage to the absolute limit."
        )
    }

    /**
     * Smoothly interpolates the waypoints to create a high-density path
     * which makes collision checks and AI driving significantly smoother!
     */
    private fun subdivideTrack(points: List<Waypoint>, factor: Int): List<Waypoint> {
        val output = mutableListOf<Waypoint>()
        val n = points.size
        
        for (i in 0 until n) {
            val p0 = points[i]
            val p1 = points[(i + 1) % n]
            
            output.add(p0)
            
            // Insert linear interpolated points in between
            for (j in 1 until factor) {
                val t = j.toFloat() / factor
                val x = p0.x + (p1.x - p0.x) * t
                val y = p0.y + (p1.y - p0.y) * t
                val w = p0.width + (p1.width - p0.width) * t
                output.add(Waypoint(x, y, w))
            }
        }
        return output
    }

    private fun generateSpa(): Track {
        // Spa-Francorchamps (Belgium) - Legendary high speed track with Eau Rouge & Radillon
        val rawPoints = listOf(
            Waypoint(2000f, 4000f, 100f), // Start/Finish grid [Index 0]
            Waypoint(2000f, 3200f, 100f), // Downhill straight
            
            // Turn 1: La Source Hairpin (Sharp right hander)
            Waypoint(2000f, 2600f, 60f),  // Braking zone
            Waypoint(2050f, 2520f, 55f),  // Apex
            Waypoint(2150f, 2580f, 75f),  // Exit
            
            // Downhill sweep to Eau Rouge (DRS Straight)
            Waypoint(2400f, 2750f, 100f),
            Waypoint(2700f, 2900f, 100f),
            
            // Eau Rouge & Radillon (Fast uphill S-Curve right-left-right)
            Waypoint(2950f, 2950f, 95f),  // Eau Rouge entry
            Waypoint(3100f, 2920f, 85f),  // Radillon right apex
            Waypoint(3220f, 2820f, 85f),  // Radillon left apex
            Waypoint(3350f, 2700f, 90f),  // Cresting the hill
            
            // Kemmel Straight (Uphill high speed DRS straight)
            Waypoint(3550f, 2500f, 105f),
            Waypoint(3850f, 2200f, 105f),
            Waypoint(4150f, 1900f, 105f),
            
            // Turn 5, 6 & 7: Les Combes & Malmedy (Right-Left-Right chicane)
            Waypoint(4450f, 1600f, 80f),  // Les Combes entry
            Waypoint(4520f, 1500f, 60f),  // T5 Apex (Right)
            Waypoint(4430f, 1420f, 60f),  // T6 Apex (Left)
            Waypoint(4400f, 1320f, 70f),  // T7 Apex (Right)
            
            // Brussels (Turn 8 - Downhill looping right hairpin)
            Waypoint(4100f, 1250f, 80f),
            Waypoint(3880f, 1300f, 60f),  // Brussels apex
            
            // Turn 9: Speaker's Corner (Quick left)
            Waypoint(3700f, 1450f, 75f),  // Apex
            Waypoint(3550f, 1600f, 85f),  // Exit
            
            // Pouhon (Turn 10 & 11 - Incredible double apex high-speed left-hander)
            Waypoint(3250f, 1750f, 95f),  // Fast entry
            Waypoint(2950f, 1800f, 85f),  // First apex
            Waypoint(2700f, 1780f, 85f),  // Second apex
            Waypoint(2520f, 1680f, 90f),  // High-speed exit
            
            // Turn 12 & 13: Fagnes (Right-Left medium speed chicane)
            Waypoint(2380f, 1520f, 75f),  // T12 Apex (Right)
            Waypoint(2260f, 1480f, 75f),  // T13 Apex (Left)
            
            // Turn 14 & 15: Campus & Stavelot (Right sweeping corners)
            Waypoint(2120f, 1550f, 80f),  // Campus apex
            Waypoint(1980f, 1680f, 85f),  // Stavelot apex
            
            // Blanchimont (Turn 16 & 17 - Extremely fast flat-out left-hand sweepers)
            Waypoint(1700f, 1950f, 95f),
            Waypoint(1450f, 2350f, 100f),
            Waypoint(1250f, 2850f, 105f), // Epic high-speed zone
            Waypoint(1180f, 3400f, 105f),
            
            // Turn 18 & 19: Bus Stop Chicane (Heavy braking, slow right-left)
            Waypoint(1200f, 3850f, 75f),  // Braking point
            Waypoint(1300f, 4000f, 50f),  // T18 Apex (Right)
            Waypoint(1250f, 4100f, 50f),  // T19 Apex (Left)
            Waypoint(1380f, 4200f, 80f),  // Exit onto start straight
            
            Waypoint(1700f, 4150f, 95f)   // Straightening to finish
        )

        return Track(
            id = "spa",
            name = "Spa-Francorchamps (Belgium)",
            waypoints = subdivideTrack(rawPoints, 3),
            lengthMeters = 7004,
            difficulty = "Expert",
            recordTime = 101260, // 1:41.260
            description = "The majestic Spa-Francorchamps, set in the Belgian Ardennes forest. Renowned for its massive elevation changes, fast sweeping curves like Pouhon, and the legendary Eau Rouge. A classic Sprint Race weekend venue."
        )
    }

    private fun generateRedBullRing(): Track {
        // Red Bull Ring (Austria) - Short, punchy, extreme elevations, frequent Sprint host
        val rawPoints = listOf(
            Waypoint(2000f, 3500f, 100f), // Start/Finish grid [Index 0]
            Waypoint(2000f, 2800f, 100f), // Pit straight
            
            // Turn 1: Niki Lauda Curve (Fast 90 degree right hander)
            Waypoint(2000f, 2200f, 75f),  // Braking
            Waypoint(2050f, 2060f, 70f),  // Apex
            Waypoint(2180f, 2020f, 90f),  // Uphill acceleration exit
            
            // DRS Straight 1 (Long steep uphill straight)
            Waypoint(2450f, 1900f, 100f),
            Waypoint(2850f, 1700f, 100f),
            Waypoint(3200f, 1500f, 100f),
            
            // Turn 3: Remus Hairpin (Slow right hander at the crest of the hill)
            Waypoint(3450f, 1380f, 55f),  // Braking zone
            Waypoint(3480f, 1320f, 48f),  // Apex (Tight)
            Waypoint(3360f, 1280f, 75f),  // Fast downhill launch
            
            // DRS Straight 2 (Steep downhill straight)
            Waypoint(3050f, 1380f, 100f),
            Waypoint(2700f, 1500f, 100f),
            
            // Turn 4: Schlossgold (Sharp off-camber downhill right hander)
            Waypoint(2400f, 1620f, 70f),  // Heavy braking
            Waypoint(2350f, 1720f, 65f),  // Apex
            Waypoint(2420f, 1920f, 85f),  // Downhill exit
            
            // Turn 5 & 6: Fast left sweeps
            Waypoint(2280f, 2200f, 85f),  // Turn 5 left
            Waypoint(2080f, 2420f, 80f),  // Turn 6 left apex
            
            // Turn 7: Rindt Curve (Extremely fast downhill right-hander)
            Waypoint(1880f, 2580f, 85f),  // Entry
            Waypoint(1740f, 2820f, 80f),  // Apex
            
            // Turn 8: Red Bull Mobile Corner (Final double-apex right-hander onto main straight)
            Waypoint(1650f, 3120f, 80f),  // Braking
            Waypoint(1720f, 3350f, 85f),  // Apex
            Waypoint(1850f, 3480f, 100f)  // Rejoining start-finish
        )

        return Track(
            id = "redbullring",
            name = "Red Bull Ring (Austria)",
            waypoints = subdivideTrack(rawPoints, 3),
            lengthMeters = 4318,
            difficulty = "Medium",
            recordTime = 65610, // 1:05.610
            description = "Spielberg. A high-altitude Alpine powerhouse with huge elevation gains, three heavy braking zones offering fantastic overtaking options, and fast swooping curves. A traditional F1 Sprint host."
        )
    }

    private fun generateInterlagos(): Track {
        // Interlagos (Brazil) - Autódromo José Carlos Pace (Counter-Clockwise masterpiece, awesome Sprint)
        val rawPoints = listOf(
            Waypoint(2000f, 2000f, 100f), // Start/Finish grid [Index 0]
            Waypoint(1750f, 2000f, 100f), // Main straight heading to Turn 1 (Going LEFT / counter-clockwise)
            
            // Turn 1 & 2: Senna S (Technical downhill Left-Right sweep)
            Waypoint(1450f, 2000f, 70f),  // Turn 1 (Left entry)
            Waypoint(1380f, 2060f, 62f),  // Apex
            Waypoint(1360f, 2200f, 62f),  // Turn 2 (Right switchback apex)
            Waypoint(1440f, 2350f, 80f),  // Exit
            
            // Turn 3: Curva do Sol (Sweeping full-throttle left corner)
            Waypoint(1600f, 2480f, 95f),  // High-speed acceleration
            Waypoint(1850f, 2580f, 100f), 
            
            // Reta Oposta (Back straight - DRS Zone)
            Waypoint(2150f, 2650f, 100f),
            Waypoint(2450f, 2750f, 100f),
            
            // Turn 4 & 5: Descida do Lago (Left hander, leading to quick right)
            Waypoint(2750f, 2820f, 75f),  // Braking
            Waypoint(2880f, 2850f, 68f),  // T4 Apex (Left)
            Waypoint(2920f, 2750f, 72f),  // T5 Exit (Left sweep)
            
            // Infield straight
            Waypoint(2840f, 2500f, 90f),
            
            // Turn 6 & 7: Ferradura (Double apex fast sweeping right)
            Waypoint(2720f, 2220f, 85f),  // Ferradura 1
            Waypoint(2760f, 1920f, 80f),  // Ferradura 2
            Waypoint(2920f, 1780f, 80f),  // Exit
            
            // Turn 8: Laranjinha (Looping right hander)
            Waypoint(3100f, 1680f, 75f),  // Apex
            
            // Turn 9: Pinheirinho (Slow left)
            Waypoint(3120f, 1500f, 68f),  // Apex
            
            // Turn 10: Bico de Pato (Tight slow 180-degree right hander)
            Waypoint(2950f, 1420f, 62f),  // Entry
            Waypoint(2780f, 1480f, 58f),  // Apex
            Waypoint(2640f, 1540f, 75f),  // Exit
            
            // Turn 11: Mergulho (Fast downhill sweeping Left-hander)
            Waypoint(2480f, 1500f, 85f),  // Apex
            Waypoint(2320f, 1400f, 90f),  // Speeding up
            
            // Turn 12: Junção (Critical uphill left hander leading to start-finish straight)
            Waypoint(2180f, 1260f, 75f),  // Braking
            Waypoint(2080f, 1220f, 70f),  // Apex (Junção)
            
            // Subida dos Boxes & Arquibancadas (Uphill full-throttle climb)
            Waypoint(1950f, 1300f, 90f),  // Sweeping left uphill
            Waypoint(1840f, 1460f, 100f),
            Waypoint(1850f, 1720f, 100f), // Main straight grandstands
            Waypoint(1960f, 1910f, 100f)  // Re-joining grid straight
        )

        return Track(
            id = "interlagos",
            name = "Interlagos (Brazil)",
            waypoints = subdivideTrack(rawPoints, 3),
            lengthMeters = 4309,
            difficulty = "Expert",
            recordTime = 70540, // 1:10.540
            description = "Autódromo José Carlos Pace, São Paulo. A counter-clockwise, historic rollercoaster of a track. Features a highly technical infield, heavy banking, and a continuous uphill full-throttle finish. Hosts legendary F1 Sprints."
        )
    }

    private fun generateSuzuka(): Track {
        val rawPoints = listOf(
            Waypoint(2000f, 3000f, 95f), // Start/Finish
            Waypoint(2000f, 2500f, 95f), // Turn 1-2 Entry
            Waypoint(1800f, 2200f, 85f), // Turn 1 (Right)
            Waypoint(1900f, 1900f, 80f), // First Sector Esses (Left)
            Waypoint(1700f, 1600f, 75f), // Second Ess (Right)
            Waypoint(1800f, 1300f, 80f), // Degner 1 (Right)
            Waypoint(2000f, 1200f, 70f), // Degner 2 (Right)
            Waypoint(2200f, 1500f, 90f), // Underpass heading to Hairpin
            Waypoint(2400f, 1200f, 55f), // Hairpin Apex (Slow left)
            Waypoint(2700f, 1300f, 90f), // Acceleration straight
            Waypoint(2800f, 1700f, 80f), // Spoon Curve 1 (Left)
            Waypoint(2700f, 2000f, 75f), // Spoon Curve 2
            Waypoint(2600f, 2200f, 95f), // Back straight (Crossover bridge over underpass)
            Waypoint(2500f, 2600f, 100f), // 130R high speed sweep
            Waypoint(2100f, 2800f, 60f), // Casio Triangle Chicane (Braking)
            Waypoint(2020f, 2850f, 55f)  // Rejoining start-straight
        )
        return Track(
            id = "suzuka",
            name = "Suzuka (Japan)",
            waypoints = subdivideTrack(rawPoints, 3),
            lengthMeters = 5807,
            difficulty = "Expert",
            recordTime = 90980, // 1:30.980
            description = "A legendary figure-eight masterclass. Combines fast-flowing S-Curves, the punishing Degner curves, the slow uphill hairpin, and the flat-out 130R left-hander."
        )
    }

    private fun generateSingapore(): Track {
        val rawPoints = listOf(
            Waypoint(1500f, 4000f, 90f), // Start/Finish
            Waypoint(1500f, 3500f, 85f), // Turn 1-3 Sheares
            Waypoint(1300f, 3300f, 75f), // Left sweep
            Waypoint(1200f, 3400f, 75f), // Right loop
            Waypoint(1200f, 2500f, 90f), // Raffles Boulevard (Long straight)
            Waypoint(1200f, 1800f, 85f), // Memorial Turn 7 braking
            Waypoint(1400f, 1600f, 70f), // Turn 8 (Right)
            Waypoint(1600f, 1800f, 75f), // Turn 9 (Left)
            Waypoint(1800f, 1900f, 65f), // Singapore Sling Chicane
            Waypoint(2200f, 2000f, 85f), // Esplanade Drive straight
            Waypoint(2400f, 2400f, 80f), // Turn 14 right hander
            Waypoint(2200f, 2800f, 75f), // Bay section
            Waypoint(2000f, 3000f, 75f), // Under-grandstand turn
            Waypoint(1800f, 3200f, 80f), // Turn 20 left
            Waypoint(1600f, 3800f, 85f)  // Double-left onto straight
        )
        return Track(
            id = "singapore",
            name = "Marina Bay (Singapore)",
            waypoints = subdivideTrack(rawPoints, 3),
            lengthMeters = 5063,
            difficulty = "Expert",
            recordTime = 95880, // 1:35.880
            description = "The beautiful and gruelling night street race. Punishing heat, close concrete barriers, and 19 sharp corners requiring maximum technical precision."
        )
    }

    private fun generateZandvoort(): Track {
        val rawPoints = listOf(
            Waypoint(2000f, 2000f, 90f), // Start/Finish straight
            Waypoint(2200f, 1800f, 75f), // Tarzan Curve (Looped banked right-hander)
            Waypoint(2400f, 1900f, 85f), // Gerlachbocht
            Waypoint(2600f, 2200f, 70f), // Hugenholtz (Stunning steep banking left)
            Waypoint(2400f, 2400f, 85f), // Hunserug uphill
            Waypoint(2000f, 2600f, 90f), // Rob Slotemaker Bow
            Waypoint(1700f, 2800f, 80f), // Scheivlak fast right-hander
            Waypoint(1400f, 2600f, 75f), // Masters hairpin
            Waypoint(1500f, 2300f, 80f), // Hans Ernst Chicane (Medium speed right-left)
            Waypoint(1800f, 2100f, 95f)  // Luyendyk Bank (Final 18-degree high-speed banking)
        )
        return Track(
            id = "zandvoort",
            name = "Zandvoort (Netherlands)",
            waypoints = subdivideTrack(rawPoints, 3),
            lengthMeters = 4259,
            difficulty = "Medium",
            recordTime = 71090, // 1:11.090
            description = "A seaside roller-coaster nestled in the North Sea sand dunes. Renowned for its extreme banked corners at Hugenholtz and the sweeping Luyendyk finish."
        )
    }

    private fun generateCota(): Track {
        val rawPoints = listOf(
            Waypoint(1500f, 3500f, 100f), // Start/Finish
            Waypoint(1500f, 2500f, 70f),  // Turn 1 (Steep uphill blind left-hander)
            Waypoint(1800f, 2200f, 85f),  // S-Curves Entry
            Waypoint(2100f, 2000f, 80f),  // S-Curve mid
            Waypoint(2300f, 1800f, 80f),  // S-Curve exit
            Waypoint(2500f, 1500f, 75f),  // Turn 11 hairpin (Leading to straight)
            Waypoint(2600f, 1300f, 75f),  
            Waypoint(3500f, 1500f, 100f), // Back Straight (Ultra-long DRS)
            Waypoint(4200f, 1700f, 65f),  // Turn 12 braking zone
            Waypoint(4000f, 2200f, 75f),  // Stadium technical loop (Right)
            Waypoint(3800f, 2500f, 75f),  // Turn 15 (Left)
            Waypoint(3200f, 2800f, 90f),  // Triple-apex right hander
            Waypoint(2500f, 3200f, 85f),  // Turn 19
            Waypoint(1800f, 3400f, 95f)   // Turn 20 onto main straight
        )
        return Track(
            id = "cota",
            name = "COTA (Austin, USA)",
            waypoints = subdivideTrack(rawPoints, 3),
            lengthMeters = 5513,
            difficulty = "Medium",
            recordTime = 96170, // 1:36.170
            description = "The Circuit of the Americas. Combines a stunning uphill Turn 1, high-speed esses mirroring Silverstone, and a tight stadium section."
        )
    }

    private fun generateYasMarina(): Track {
        val rawPoints = listOf(
            Waypoint(3000f, 3000f, 95f), // Start/Finish
            Waypoint(3000f, 2500f, 85f), // Turn 1 (Left hander)
            Waypoint(2800f, 2300f, 90f), // Turn 2-3 Esses
            Waypoint(2600f, 2400f, 65f), // Turn 5 hairpin braking
            Waypoint(2000f, 2400f, 100f), // Back Straight (Very long)
            Waypoint(1200f, 2400f, 65f), // Chicane at the end of straight
            Waypoint(1000f, 2600f, 90f), // Straight 2
            Waypoint(1200f, 2800f, 85f), 
            Waypoint(1800f, 2800f, 80f), // Turn 9 hairpin
            Waypoint(2000f, 3000f, 75f), // Marina sweeping curves
            Waypoint(2200f, 3200f, 75f), // Under-hotel section
            Waypoint(2500f, 3400f, 75f), // Hotel exit
            Waypoint(2800f, 3300f, 85f), // Turn 15-16 double right
            Waypoint(3100f, 3200f, 90f)
        )
        return Track(
            id = "yasmarina",
            name = "Yas Marina (Abu Dhabi)",
            waypoints = subdivideTrack(rawPoints, 3),
            lengthMeters = 5281,
            difficulty = "Easy",
            recordTime = 86100, // 1:26.100
            description = "The glamorous twilight finale. Features massive high-speed straights, sharp braking zones, and a slower scenic marina sweep under the hotel bridge."
        )
    }

    private fun generateNordschleife(): Track {
        val rawPoints = listOf(
            Waypoint(1000f, 1000f, 75f), // Start/Finish line (Retro)
            Waypoint(1200f, 1300f, 70f), // Hatzenbach winding curves
            Waypoint(1400f, 1600f, 70f), // Hocheichen
            Waypoint(1300f, 1900f, 75f), // Flugplatz (Fast cresting right)
            Waypoint(1600f, 2200f, 80f), // Schwedenkreuz
            Waypoint(2000f, 2500f, 65f), // Aremberg heavy braking
            Waypoint(2200f, 2900f, 70f), // Fuchsrohre (Diving downhill left)
            Waypoint(1800f, 3200f, 65f), // Adenauer Forst chicane
            Waypoint(1500f, 3400f, 70f), // Metzgesfeld
            Waypoint(1200f, 3700f, 60f), // Wehrseifen steep descent
            Waypoint(1600f, 4000f, 75f), // Breidscheid bridge
            Waypoint(2200f, 4200f, 55f), // Karussell (Legendary concrete banked bowl)
            Waypoint(2600f, 4000f, 70f), // Hohe Acht (Highest point)
            Waypoint(3000f, 3600f, 70f), // Wippermann
            Waypoint(3200f, 3200f, 75f), // Eschbach
            Waypoint(2800f, 2800f, 75f), // Brunnchen (Spectator favorite)
            Waypoint(2500f, 2400f, 80f), // Pflanzgarten jump
            Waypoint(2200f, 2000f, 75f), // Schwalbenschwanz carousel-lite
            Waypoint(2400f, 1600f, 95f), // Dottinger Hohe (Epic 2km straight)
            Waypoint(2000f, 1200f, 95f), 
            Waypoint(1200f, 1000f, 95f), // Tiergarten chicane
            Waypoint(1050f, 1020f, 85f)
        )
        return Track(
            id = "nordschleife",
            name = "Nürburgring Nordschleife (Retro)",
            waypoints = subdivideTrack(rawPoints, 2), // lower subdivision factor due to many points
            lengthMeters = 20832,
            difficulty = "Legend",
            recordTime = 368210, // 6:08.210
            description = "The legendary 'Green Hell' in Germany. An epic, unforgiving 20.8 km rollercoaster of 150+ corners, blind crests, and the steep concrete Karussell bowl."
        )
    }

    private fun generateImola(): Track {
        val rawPoints = listOf(
            Waypoint(2000f, 3000f, 90f), // Start/Finish Straight
            Waypoint(2000f, 2400f, 80f), // Tamburello Chicane (Classic fast left-right)
            Waypoint(2100f, 2300f, 75f), 
            Waypoint(1900f, 2200f, 80f), 
            Waypoint(1800f, 1800f, 75f), // Villeneuve Chicane
            Waypoint(1900f, 1700f, 70f), 
            Waypoint(1750f, 1600f, 70f), 
            Waypoint(1500f, 1400f, 55f), // Tosa Hairpin (Uphill heavy braking)
            Waypoint(1350f, 1450f, 65f), 
            Waypoint(1500f, 1800f, 85f), // Piratella left sweep
            Waypoint(1800f, 2000f, 75f), // Acque Minerali double apex (Downhill into uphill)
            Waypoint(2000f, 1900f, 75f), 
            Waypoint(2100f, 2050f, 80f), 
            Waypoint(2400f, 2200f, 75f), // Variante Alta chicane
            Waypoint(2500f, 2150f, 70f), 
            Waypoint(2600f, 2250f, 75f), 
            Waypoint(2800f, 2600f, 70f), // Rivazza 1 (Steep downhill left)
            Waypoint(2700f, 2800f, 70f), // Rivazza 2
            Waypoint(2500f, 2900f, 85f), // Acceleration onto pit straight
            Waypoint(2200f, 3000f, 90f)
        )
        return Track(
            id = "imola",
            name = "Imola Classic (San Marino - Retro)",
            waypoints = subdivideTrack(rawPoints, 3),
            lengthMeters = 4909,
            difficulty = "Expert",
            recordTime = 75420, // 1:15.420
            description = "A historic high-speed Italian sanctuary. Renowned for natural elevation flows, the iconic Tamburello layout, the testing Tosa, and the sweeping Rivazza climbs."
        )
    }

    private fun generateSakhir(): Track {
        val rawPoints = listOf(
            Waypoint(2000f, 3000f, 100f), // Start/Finish Straight
            Waypoint(2000f, 2200f, 60f),  // Turn 1 (Michael Schumacher corner, tight right)
            Waypoint(2100f, 2150f, 65f),  // Turn 2
            Waypoint(2300f, 2200f, 85f),  // Turn 3 acceleration
            Waypoint(2600f, 2300f, 95f),  // Straight
            Waypoint(2800f, 2500f, 70f),  // Turn 4 (Braking zone)
            Waypoint(2750f, 2700f, 80f),  // Turn 5-6-7 high speed chicane
            Waypoint(2600f, 2800f, 80f),
            Waypoint(2400f, 2750f, 65f),  // Turn 8 tight hairpin right
            Waypoint(2200f, 2800f, 85f),  // Downhill straight
            Waypoint(2000f, 2900f, 55f),  // Turn 9-10 (Tricky downhill double left)
            Waypoint(1850f, 2800f, 60f),
            Waypoint(1900f, 2500f, 95f),  // Back Straight (DRS Zone)
            Waypoint(2000f, 1900f, 75f),  // Turn 11 (Uphill left-hander)
            Waypoint(2200f, 1800f, 80f),  // Turn 12 sweeping right
            Waypoint(2400f, 1850f, 70f),  // Turn 13
            Waypoint(2700f, 2000f, 95f),  // Straight
            Waypoint(2900f, 2200f, 75f),  // Turn 14 (Entry to main straight)
            Waypoint(2600f, 2700f, 95f)
        )
        return Track(
            id = "sakhir",
            name = "Bahrain (Sakhir)",
            waypoints = subdivideTrack(rawPoints, 3),
            lengthMeters = 5412,
            difficulty = "Medium",
            recordTime = 91440, // 1:31.440
            description = "The modern crown of the desert. Known for heavy braking zones, long straights, the highly technical and blind downhill Turn 9/10, and high tyre degradation."
        )
    }

    private fun generateJeddah(): Track {
        val rawPoints = listOf(
            Waypoint(1500f, 3500f, 95f), // Start/Finish
            Waypoint(1500f, 2900f, 65f), // Turn 1-2 tight chicane
            Waypoint(1550f, 2800f, 75f),
            Waypoint(1650f, 2600f, 90f), // Sweeping esses
            Waypoint(1800f, 2300f, 90f),
            Waypoint(1900f, 1900f, 85f),
            Waypoint(1850f, 1500f, 85f),
            Waypoint(1700f, 1200f, 70f), // Turn 13 banked loop
            Waypoint(1550f, 1100f, 75f),
            Waypoint(1400f, 1300f, 90f), // Fast return sweepers
            Waypoint(1300f, 1700f, 90f),
            Waypoint(1350f, 2100f, 90f),
            Waypoint(1450f, 2500f, 90f),
            Waypoint(1400f, 2900f, 65f), // Turn 27 final hairpin
            Waypoint(1300f, 3200f, 90f)
        )
        return Track(
            id = "jeddah",
            name = "Saudi Arabia (Jeddah)",
            waypoints = subdivideTrack(rawPoints, 3),
            lengthMeters = 6174,
            difficulty = "Expert",
            recordTime = 90700, // 1:30.700
            description = "The fastest street track in F1. A high-speed, concrete-walled adrenaline rush with 27 blind sweeping curves, demanding total concentration and millimetric accuracy."
        )
    }

    private fun generateMelbourne(): Track {
        val rawPoints = listOf(
            Waypoint(2000f, 3000f, 100f), // Start/Finish
            Waypoint(2000f, 2400f, 75f),  // Turn 1-2 chicane
            Waypoint(2100f, 2300f, 80f),
            Waypoint(2200f, 1900f, 70f),  // Turn 3-4 braking 90 left
            Waypoint(2050f, 1800f, 75f),
            Waypoint(1800f, 1600f, 85f),  // Turn 6 flat-out right
            Waypoint(1500f, 1400f, 90f),  // High-speed lake sweep (DRS Zone)
            Waypoint(1200f, 1500f, 90f),
            Waypoint(1000f, 1800f, 85f),  // Turn 9-10 fast chicane
            Waypoint(1050f, 2000f, 80f),
            Waypoint(1200f, 2300f, 90f),  // Back straight
            Waypoint(1400f, 2700f, 70f),  // Turn 11-12 chicane
            Waypoint(1500f, 2800f, 75f),
            Waypoint(1700f, 2900f, 65f),  // Turn 13 right-hander
            Waypoint(1850f, 2950f, 75f)   // Turn 14 onto pit straight
        )
        return Track(
            id = "melbourne",
            name = "Australia (Melbourne)",
            waypoints = subdivideTrack(rawPoints, 3),
            lengthMeters = 5278,
            difficulty = "Medium",
            recordTime = 80260, // 1:20.260
            description = "Albert Park Circuit. A fast and flowing parkland track featuring rapid directional shifts, unforgiving gravel traps, and scenic lakeside backdrops."
        )
    }

    private fun generateShanghai(): Track {
        val rawPoints = listOf(
            Waypoint(2000f, 3000f, 100f), // Start/Finish straight
            Waypoint(2000f, 2200f, 75f),  // Turn 1-2 (The 'Snail' tightening loop)
            Waypoint(2100f, 2100f, 60f),
            Waypoint(2150f, 2150f, 50f),  // Turn 3 apex
            Waypoint(2000f, 2250f, 65f),  // Turn 4 exit
            Waypoint(1800f, 2100f, 80f),  // Turn 6 hairpin braking
            Waypoint(1500f, 1900f, 85f),  // High-speed sweeps (Turn 7-8)
            Waypoint(1400f, 1600f, 85f),
            Waypoint(1600f, 1400f, 70f),  // Turn 9-10 slow lefts
            Waypoint(1800f, 1500f, 75f),
            Waypoint(2100f, 1700f, 90f),  // Fast sweeping Turn 11-12
            Waypoint(2400f, 1900f, 85f),  // Turn 13 banked leading to straight
            Waypoint(3500f, 2200f, 100f), // Epic 1.2km Back Straight
            Waypoint(4200f, 2300f, 55f),  // Turn 14 heavy braking hairpin
            Waypoint(3800f, 2700f, 85f)   // Turn 16 final corner onto grid
        )
        return Track(
            id = "shanghai",
            name = "China (Shanghai)",
            waypoints = subdivideTrack(rawPoints, 3),
            lengthMeters = 5451,
            difficulty = "Medium",
            recordTime = 92230, // 1:32.230
            description = "Autodromo based on the Chinese 'Shang' (上) character. Features the legendary tightening 'Snail' corner (Turn 1) and one of the longest straights in F1."
        )
    }

    private fun generateMiami(): Track {
        val rawPoints = listOf(
            Waypoint(1500f, 3000f, 100f), // Start/Finish
            Waypoint(1500f, 2500f, 75f),  // Turn 1 90-degree right
            Waypoint(1700f, 2300f, 80f),  // High-speed sweep around stadium
            Waypoint(2000f, 2200f, 85f),
            Waypoint(2200f, 2400f, 75f),  // Turn 7-8 chicane
            Waypoint(2400f, 2800f, 95f),  // DRS Zone 2
            Waypoint(2800f, 3000f, 70f),  // Turn 11 slow left
            Waypoint(2600f, 3200f, 75f),  // Turn 12
            Waypoint(2300f, 3300f, 50f),  // Turn 14-15 tight overpass chicane
            Waypoint(2100f, 3400f, 55f),
            Waypoint(1800f, 3500f, 95f),  // Back Straight
            Waypoint(1100f, 3400f, 60f),  // Turn 17 heavy braking hairpin
            Waypoint(1300f, 3200f, 85f)   // Turn 19 onto pit straight
        )
        return Track(
            id = "miami",
            name = "Miami Autodrome (USA)",
            waypoints = subdivideTrack(rawPoints, 3),
            lengthMeters = 5412,
            difficulty = "Medium",
            recordTime = 89780, // 1:29.780
            description = "A modern street circuit wrapped around the Hard Rock Stadium. Combines sweeping high-speed segments with an extremely tight, slow chicane under the turnpike overpass."
        )
    }

    private fun generateMontreal(): Track {
        val rawPoints = listOf(
            Waypoint(1000f, 1000f, 90f), // Start/Finish line
            Waypoint(1000f, 700f, 65f),  // Turn 1-2 (Sennas S, looping left-right)
            Waypoint(1150f, 650f, 70f),
            Waypoint(1400f, 750f, 85f),  // Straight
            Waypoint(1600f, 900f, 65f),  // Turn 3-4 chicane
            Waypoint(1800f, 1100f, 90f), // Straight
            Waypoint(2000f, 1300f, 65f),  // Turn 6-7 slow chicane
            Waypoint(2100f, 1500f, 85f), // Straight
            Waypoint(2300f, 1800f, 60f),  // Turn 10 Hairpin (Heavy braking)
            Waypoint(2000f, 2000f, 95f),  // Ultra-fast Olympic Straight (DRS)
            Waypoint(1400f, 1800f, 95f),
            Waypoint(1100f, 1500f, 55f),  // Turn 13-14 chicane & Wall of Champions!
            Waypoint(1050f, 1200f, 85f)
        )
        return Track(
            id = "montreal",
            name = "Canada (Montreal)",
            waypoints = subdivideTrack(rawPoints, 3),
            lengthMeters = 4361,
            difficulty = "Hard",
            recordTime = 73070, // 1:13.070
            description = "Circuit Gilles Villeneuve. A park-based high-speed stop-and-go masterpiece. Features low-downforce chicanes and the legendary 'Wall of Champions' waiting at the final corner."
        )
    }

    private fun generateBarcelona(): Track {
        val rawPoints = listOf(
            Waypoint(2000f, 3500f, 100f), // Start/Finish
            Waypoint(2000f, 2500f, 80f),  // Turn 1-2 classic right-left chicane
            Waypoint(2100f, 2400f, 75f),
            Waypoint(2300f, 2200f, 85f),  // Turn 3 (Sweeping high-G uphill right hander)
            Waypoint(2500f, 2300f, 75f),  // Turn 4 90-degree right
            Waypoint(2400f, 2500f, 70f),  // Turn 5 tight downhill left
            Waypoint(2100f, 2700f, 85f),  // Turn 7-8 uphill esses
            Waypoint(1800f, 2600f, 80f),
            Waypoint(1600f, 2300f, 90f),  // Turn 9 (Campsa - ultra fast blind right hander)
            Waypoint(1300f, 2400f, 95f),  // Back Straight (DRS)
            Waypoint(1000f, 2600f, 65f),  // Turn 10 heavy braking left
            Waypoint(1200f, 2800f, 75f),  // Turn 11-12 stadium loop
            Waypoint(1500f, 3000f, 80f),  // Turn 13-14 final corners (layout returned to high-speed sweeps)
            Waypoint(1800f, 3300f, 90f)
        )
        return Track(
            id = "barcelona",
            name = "Spain (Barcelona)",
            waypoints = subdivideTrack(rawPoints, 3),
            lengthMeters = 4657,
            difficulty = "Medium",
            recordTime = 78180, // 1:18.180
            description = "Circuit de Barcelona-Catalunya. The canonical test track of F1. Renowned for the high-speed sweeping Turn 3 and Campsa, requiring high aerodynamic balance."
        )
    }

    private fun generateHungaroring(): Track {
        val rawPoints = listOf(
            Waypoint(2000f, 3000f, 95f), // Start/Finish
            Waypoint(2000f, 2200f, 60f), // Turn 1 (Looping 180-degree downhill right)
            Waypoint(2100f, 2000f, 70f), // Turn 2 sweeping downhill left
            Waypoint(2300f, 1900f, 85f), // Turn 3 flat out right
            Waypoint(2500f, 1700f, 75f), // Turn 4 blind fast uphill left
            Waypoint(2600f, 1800f, 70f), // Turn 5 long looping right
            Waypoint(2400f, 2000f, 65f), // Turn 6-7 slow chicane
            Waypoint(2300f, 2100f, 65f),
            Waypoint(2100f, 2200f, 70f), // Turn 8-9 mid speed lefts
            Waypoint(1900f, 2100f, 75f),
            Waypoint(1700f, 1900f, 70f), // Turn 11 fast right
            Waypoint(1500f, 2100f, 65f), // Turn 12 90-degree right
            Waypoint(1600f, 2500f, 65f), // Turn 13 looping left
            Waypoint(1800f, 2800f, 75f)  // Turn 14 final loop to straight
        )
        return Track(
            id = "hungaroring",
            name = "Hungary (Budapest)",
            waypoints = subdivideTrack(rawPoints, 3),
            lengthMeters = 4381,
            difficulty = "Hard",
            recordTime = 76620, // 1:16.620
            description = "Hungaroring. Often compared to 'Monaco without walls' due to its twisty, non-stop sequence of low-speed turns, making overtaking extremely challenging."
        )
    }

    private fun generateBaku(): Track {
        val rawPoints = listOf(
            Waypoint(1000f, 3000f, 95f), // Start/Finish (Part of the epic 2.2km flat out section!)
            Waypoint(1000f, 2400f, 60f), // Turn 1 90-degree left
            Waypoint(1200f, 2300f, 60f), // Turn 2 90-degree left
            Waypoint(1500f, 2400f, 90f), // Straight 2
            Waypoint(1800f, 2500f, 60f), // Turn 3 90-degree left
            Waypoint(1700f, 2700f, 65f), // Turn 4 90-degree right
            Waypoint(1500f, 2900f, 85f), // Straight
            Waypoint(1300f, 3100f, 60f), // Turn 5-6 chicane
            Waypoint(1200f, 3050f, 60f),
            Waypoint(1100f, 2900f, 40f), // Turn 8 (Infamous Castle Section, 7.6m wide narrow apex)
            Waypoint(1130f, 2800f, 45f), // Turn 9 castle exit
            Waypoint(1200f, 2600f, 70f), // Turn 11-12 sweeps
            Waypoint(1400f, 2450f, 65f), // Turn 15 downhill brake-check left
            Waypoint(1600f, 2400f, 70f), // Turn 16 left leading to final flat out sweep
            Waypoint(1500f, 2800f, 95f), // Turn 18-19-20 full throttle section
            Waypoint(1200f, 3100f, 95f)
        )
        return Track(
            id = "baku",
            name = "Azerbaijan (Baku)",
            waypoints = subdivideTrack(rawPoints, 3),
            lengthMeters = 6003,
            difficulty = "Expert",
            recordTime = 103000, // 1:43.000
            description = "Baku City Circuit. A wild street layout pairing an ultra-wide 2.2 km flat-out main straight with the microscopic, castle-lined Turn 8 measuring just 7.6 meters wide."
        )
    }

    private fun generateMexicoCity(): Track {
        val rawPoints = listOf(
            Waypoint(2000f, 3500f, 100f), // Start/Finish
            Waypoint(2000f, 2300f, 60f),  // Turn 1-2-3 (Moisés Solana S, right-left-right)
            Waypoint(2100f, 2200f, 65f),
            Waypoint(2200f, 2100f, 65f),
            Waypoint(2500f, 1900f, 90f),  // Straight 2
            Waypoint(2700f, 1700f, 65f),  // Turn 4-5 chicane
            Waypoint(2800f, 1800f, 70f),
            Waypoint(3000f, 2000f, 85f),  // Lake Esses (Rapid sweeping sequence)
            Waypoint(3200f, 2100f, 80f),
            Waypoint(3400f, 2300f, 80f),
            Waypoint(3600f, 2500f, 70f),  // Turn 12 right-hander
            Waypoint(3500f, 2800f, 50f),  // Turn 13-14 (Foro Sol Stadium Section, very slow)
            Waypoint(3300f, 2900f, 55f),  // Turn 15 stadium exit
            Waypoint(3000f, 3100f, 85f),  // Turn 17 (Peraltada classic sweep entry)
            Waypoint(2500f, 3300f, 90f)
        )
        return Track(
            id = "mexicocity",
            name = "Mexico City (Mexico)",
            waypoints = subdivideTrack(rawPoints, 3),
            lengthMeters = 4304,
            difficulty = "Easy",
            recordTime = 74750, // 1:14.750
            description = "Autódromo Hermanos Rodríguez. High-altitude track (2,200m) with thin air reducing downforce. Famous for its massive main straight and the unique slow-speed Stadium complex."
        )
    }

    private fun generateLasVegas(): Track {
        val rawPoints = listOf(
            Waypoint(1000f, 3000f, 95f), // Start/Finish
            Waypoint(1000f, 2700f, 60f), // Turn 1 hairpin
            Waypoint(1100f, 2500f, 80f), // Turn 3 sweep
            Waypoint(1300f, 2400f, 85f), // Turn 4
            Waypoint(1500f, 2500f, 65f), // Turn 5 90-degree right
            Waypoint(1600f, 2800f, 70f), // Turn 6-7-8 looping back section
            Waypoint(1800f, 2900f, 70f),
            Waypoint(2000f, 2800f, 65f), // Turn 12 90-degree left
            Waypoint(2200f, 2400f, 95f), // Turn 13 flat out leading to Strip
            Waypoint(2800f, 2000f, 100f), // The Las Vegas Strip Straight (Flat out 2km!)
            Waypoint(3400f, 1600f, 100f),
            Waypoint(4000f, 1200f, 55f), // Turn 14 heavy braking left (Harmon Ave)
            Waypoint(3600f, 1000f, 80f), // Turn 16 final sweeping right
            Waypoint(2500f, 2000f, 90f)
        )
        return Track(
            id = "lasvegas",
            name = "USA (Las Vegas)",
            waypoints = subdivideTrack(rawPoints, 3),
            lengthMeters = 6201,
            difficulty = "Easy",
            recordTime = 95490, // 1:35.490
            description = "Las Vegas Strip Circuit. A glitzy high-speed street track weaving past the Sphere and iconic casinos. Centered on an incredible 2 km flat-out blast down the Strip."
        )
    }

    private fun generateLusail(): Track {
        val rawPoints = listOf(
            Waypoint(2000f, 3000f, 100f), // Start/Finish
            Waypoint(2000f, 2300f, 80f),  // Turn 1 sweeping right
            Waypoint(2200f, 2100f, 85f),  // Turn 2-3 Esses
            Waypoint(2400f, 2000f, 85f),
            Waypoint(2600f, 2100f, 75f),  // Turn 4 right-hander
            Waypoint(2700f, 2300f, 70f),  // Turn 5 left-hander
            Waypoint(2500f, 2500f, 80f),  // Turn 6 slow hairpin left
            Waypoint(2200f, 2600f, 85f),  // Turn 7-8 sweeping right-handers
            Waypoint(1900f, 2700f, 85f),
            Waypoint(1600f, 2600f, 75f),  // Turn 10 left-hander
            Waypoint(1400f, 2300f, 85f),  // Turn 12-13-14 triple high-speed right sweep
            Waypoint(1200f, 2100f, 85f),
            Waypoint(1100f, 2300f, 80f),
            Waypoint(1300f, 2600f, 70f),  // Turn 15 left-hander
            Waypoint(1600f, 2800f, 85f)   // Turn 16 final corner to straight
        )
        return Track(
            id = "lusail",
            name = "Qatar (Lusail)",
            waypoints = subdivideTrack(rawPoints, 3),
            lengthMeters = 5419,
            difficulty = "Hard",
            recordTime = 84380, // 1:24.380
            description = "Lusail International Circuit. A relentless high-speed rollercoaster of sweeping medium-speed corners. Subjects drivers to continuous high lateral G-forces."
        )
    }
}
