package com.stickman.combat.model

import android.content.Context
import android.content.SharedPreferences

data class PlayerProfile(
    val xp: Int = 1200,
    val coins: Int = 8500,
    val winStreak: Int = 3,
    val bestStreak: Int = 5,
    val wins: Int = 12,
    val losses: Int = 4,
    val selectedCharacterId: String = "white",
    val unlockedCharacterIds: Set<String> = setOf("white"),
    val activeBoosters: Set<String> = emptySet(),
    val sfxEnabled: Boolean = true
)

class ProfileRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("stickman_pro_profile", Context.MODE_PRIVATE)

    fun loadProfile(): PlayerProfile {
        val xp = prefs.getInt("xp", 1200)
        val coins = prefs.getInt("coins", 8500)
        val winStreak = prefs.getInt("win_streak", 3)
        val bestStreak = prefs.getInt("best_streak", 5)
        val wins = prefs.getInt("wins", 12)
        val losses = prefs.getInt("losses", 4)
        val charId = prefs.getString("selected_char", "white") ?: "white"
        val unlocked = prefs.getStringSet("unlocked_chars", setOf("white")) ?: setOf("white")
        val boosters = prefs.getStringSet("active_boosters", emptySet()) ?: emptySet()
        val sfx = prefs.getBoolean("sfx_enabled", true)

        return PlayerProfile(
            xp = xp,
            coins = coins,
            winStreak = winStreak,
            bestStreak = bestStreak,
            wins = wins,
            losses = losses,
            selectedCharacterId = charId,
            unlockedCharacterIds = unlocked,
            activeBoosters = boosters,
            sfxEnabled = sfx
        )
    }

    fun saveProfile(profile: PlayerProfile) {
        prefs.edit()
            .putInt("xp", profile.xp)
            .putInt("coins", profile.coins)
            .putInt("win_streak", profile.winStreak)
            .putInt("best_streak", profile.bestStreak)
            .putInt("wins", profile.wins)
            .putInt("losses", profile.losses)
            .putString("selected_char", profile.selectedCharacterId)
            .putStringSet("unlocked_chars", profile.unlockedCharacterIds)
            .putStringSet("active_boosters", profile.activeBoosters)
            .putBoolean("sfx_enabled", profile.sfxEnabled)
            .apply()
    }
}
