package com.stickman.combat.model

enum class CharacterCategory(val label: String) {
    ALL("All"),
    BRAWLERS("Brawlers"),
    ELEMENTAL("Elemental"),
    TECH("Tech"),
    MARTIAL("Martial")
}

data class MoveInfo(
    val name: String,
    val command: String,
    val description: String,
    val damage: Int
)

data class UltimateMoveConfig(
    val name: String,
    val command: String,
    val description: String,
    val damage: Int,
    val badge: String
)

data class FighterStats(
    val speed: Int,
    val power: Int,
    val combos: Int,
    val range: Int
)

data class CharacterConfig(
    val id: String,
    val name: String,
    val title: String,
    val tagline: String,
    val colorHex: Long,
    val accentColorHex: Long,
    val speed: Float,
    val dashSpeed: Float,
    val comboCount: Int,
    val difficulty: String,
    val category: CharacterCategory,
    val price: Int,
    val isFree: Boolean = false,
    val ult1: UltimateMoveConfig,
    val ult2: UltimateMoveConfig,
    val moves: List<MoveInfo>,
    val stats: FighterStats
)

object CharacterRoster {
    val characters = listOf(
        CharacterConfig(
            id = "white",
            name = "Stickman Pro",
            title = "Grandmaster Brawler",
            tagline = "Balanced martial arts mastery with high-impact kinetic force.",
            colorHex = 0xFFFFFFFF,
            accentColorHex = 0xFFF59E0B,
            speed = 8.0f,
            dashSpeed = 28f,
            comboCount = 3,
            difficulty = "Easy",
            category = CharacterCategory.BRAWLERS,
            price = 0,
            isFree = true,
            ult1 = UltimateMoveConfig(
                name = "Mega Punch",
                command = "ULT 1",
                description = "Charges kinetic shockwave blast forward.",
                damage = 95,
                badge = "Kinetic Blast"
            ),
            ult2 = UltimateMoveConfig(
                name = "Lock-on Rush Combo",
                command = "ULT 2",
                description = "Hypersonic rush combo with wall slam finisher.",
                damage = 95,
                badge = "Lock-on Beatdown"
            ),
            moves = listOf(
                MoveInfo("Jab & Cross", "Attack 1-2", "Fast 2-hit punch setup", 20),
                MoveInfo("Heavy Blow", "Attack 3", "3rd punch launching opponent backward", 18),
                MoveInfo("Uppercut", "Up + Attack", "Launches opponent into air for juggles", 24),
                MoveInfo("Burst Dash", "Dash", "Fast horizontal dash with invulnerability frames", 0)
            ),
            stats = FighterStats(speed = 7, power = 8, combos = 7, range = 6)
        ),
        CharacterConfig(
            id = "white2",
            name = "Stickman Pro V2",
            title = "Apex Combo Sovereign",
            tagline = "Fluid multi-hit aerial juggle chains and relentless pressure.",
            colorHex = 0xFFE2E8F0,
            accentColorHex = 0xFF38BDF8,
            speed = 8.5f,
            dashSpeed = 30f,
            comboCount = 4,
            difficulty = "Medium",
            category = CharacterCategory.BRAWLERS,
            price = 5000,
            isFree = false,
            ult1 = UltimateMoveConfig(
                name = "Endless Velocity Barrage",
                command = "ULT 1",
                description = "Multihit high-speed kinetic flurry into ground slam.",
                damage = 100,
                badge = "Velocity Storm"
            ),
            ult2 = UltimateMoveConfig(
                name = "Apex Orbital Shatter",
                command = "ULT 2",
                description = "Spins target into stratosphere and pile-drives them down.",
                damage = 105,
                badge = "Orbital Impact"
            ),
            moves = listOf(
                MoveInfo("Triple Jab", "Attack 1-3", "Quick 3-hit rhythm combo", 22),
                MoveInfo("Flying Knee", "Jump + Attack", "Mid-air launcher knee", 25),
                MoveInfo("Spinning Sweep", "Down + Attack", "Low tripping sweep", 18)
            ),
            stats = FighterStats(speed = 9, power = 7, combos = 9, range = 6)
        ),
        CharacterConfig(
            id = "dragon",
            name = "Flame Dragon",
            title = "Incarnation of Dragonfire",
            tagline = "Draconic claws, ascending fire leaps, and blazing dragon blasts.",
            colorHex = 0xFFEF4444,
            accentColorHex = 0xFFF97316,
            speed = 7.5f,
            dashSpeed = 26f,
            comboCount = 3,
            difficulty = "Medium",
            category = CharacterCategory.ELEMENTAL,
            price = 8000,
            isFree = false,
            ult1 = UltimateMoveConfig(
                name = "Ascending Dragon Fist",
                command = "ULT 1",
                description = "Summons a gigantic roaring fire dragon spiral.",
                damage = 110,
                badge = "Dragon Spiral"
            ),
            ult2 = UltimateMoveConfig(
                name = "Infernal Meteor Crash",
                command = "ULT 2",
                description = "Meteor dive that scorches the entire arena floor.",
                damage = 115,
                badge = "Inferno Slam"
            ),
            moves = listOf(
                MoveInfo("Dragon Claws", "Attack 1-2", "Fiery claw slashes", 24),
                MoveInfo("Fire Breath", "Down + Attack", "Spits short-range burst of flame", 26),
                MoveInfo("Dragon Kick", "Up + Attack", "Flaming somersault kick", 28)
            ),
            stats = FighterStats(speed = 7, power = 9, combos = 7, range = 8)
        ),
        CharacterConfig(
            id = "lightning",
            name = "Volt Striker",
            title = "Thundergod Prodigy",
            tagline = "Instant teleportation, lightning strikes, and shocking chain stun.",
            colorHex = 0xFF38BDF8,
            accentColorHex = 0xFFFACC15,
            speed = 9.2f,
            dashSpeed = 34f,
            comboCount = 4,
            difficulty = "Advanced",
            category = CharacterCategory.ELEMENTAL,
            price = 10000,
            isFree = false,
            ult1 = UltimateMoveConfig(
                name = "Thunder God Judgement",
                command = "ULT 1",
                description = "Calls down colossal lightning bolts across the battlefield.",
                damage = 105,
                badge = "Judgement Bolt"
            ),
            ult2 = UltimateMoveConfig(
                name = "Flash Teleport Flurry",
                command = "ULT 2",
                description = "Teleports 8 times across the screen slashing target at light speed.",
                damage = 110,
                badge = "Lightning Mirage"
            ),
            moves = listOf(
                MoveInfo("Spark Jabs", "Attack 1-3", "Electrified fast jabs", 21),
                MoveInfo("Thunder Palm", "Down + Attack", "Electric ground shock", 24),
                MoveInfo("Volt Dash", "Dash", "Passes through enemies causing paralysis", 15)
            ),
            stats = FighterStats(speed = 10, power = 8, combos = 9, range = 7)
        ),
        CharacterConfig(
            id = "titan",
            name = "Iron Titan",
            title = "Unbreakable Colossus",
            tagline = "Massive health, hyper armor against stuns, and earth-shattering slams.",
            colorHex = 0xFF78716C,
            accentColorHex = 0xFFA8A29E,
            speed = 5.8f,
            dashSpeed = 20f,
            comboCount = 2,
            difficulty = "Easy",
            category = CharacterCategory.BRAWLERS,
            price = 6500,
            isFree = false,
            ult1 = UltimateMoveConfig(
                name = "Tectonic World Smasher",
                command = "ULT 1",
                description = "Pounds fists into the earth erupting rock pillars.",
                damage = 120,
                badge = "Tectonic Slam"
            ),
            ult2 = UltimateMoveConfig(
                name = "Titan Armor Rampage",
                command = "ULT 2",
                description = "Becomes immune to damage and bulldozes forward like a train.",
                damage = 110,
                badge = "Titan Charge"
            ),
            moves = listOf(
                MoveInfo("Heavy Slam", "Attack 1", "Earth-shaking heavy punch with super armor", 32),
                MoveInfo("Ground Stomp", "Down + Attack", "Quake shockwave that trips nearby foes", 25),
                MoveInfo("Battering Ram", "Dash + Attack", "Charging shoulder tackle", 28)
            ),
            stats = FighterStats(speed = 5, power = 10, combos = 5, range = 6)
        ),
        CharacterConfig(
            id = "master",
            name = "Grandmaster Shin",
            title = "Ancient Dojo Patriarch",
            tagline = "Counter-strike specialist who deflects attacks into lethal ripostes.",
            colorHex = 0xFF10B981,
            accentColorHex = 0xFF34D399,
            speed = 8.2f,
            dashSpeed = 29f,
            comboCount = 3,
            difficulty = "Advanced",
            category = CharacterCategory.MARTIAL,
            price = 12000,
            isFree = false,
            ult1 = UltimateMoveConfig(
                name = "One Thousand Palms",
                command = "ULT 1",
                description = "Unleashes 1,000 internal energy palm strikes in 2 seconds.",
                damage = 115,
                badge = "Palm Flurry"
            ),
            ult2 = UltimateMoveConfig(
                name = "Zen Absolute Counter",
                command = "ULT 2",
                description = "Deflects any incoming attack and executes instant fatal strike.",
                damage = 125,
                badge = "Zen Riposte"
            ),
            moves = listOf(
                MoveInfo("Gentle Fist", "Attack 1-2", "Ki-infused palm strikes", 24),
                MoveInfo("Deflection Stance", "Block", "Parries physical hits with 0 block damage", 0),
                MoveInfo("Wind Kick", "Up + Attack", "Crescent air blade kick", 26)
            ),
            stats = FighterStats(speed = 8, power = 8, combos = 8, range = 7)
        )
    )

    fun getById(id: String): CharacterConfig {
        return characters.find { it.id == id } ?: characters.first()
    }
}
