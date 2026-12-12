package com.fubrihi3.negrak.data.local

import android.content.Context
import android.content.SharedPreferences
import com.fubrihi3.negrak.domain.model.PlayerProgress

class TowerPreferences(context: Context) {

    private val preferences: SharedPreferences =
        context.getSharedPreferences(STORE, Context.MODE_PRIVATE)

    fun read(): PlayerProgress = PlayerProgress(
        towersBuilt = preferences.getInt(KEY_TOWERS_BUILT, 0),
        friendsWaved = preferences.getInt(KEY_FRIENDS_WAVED, 0),
        bestFloors = preferences.getInt(KEY_BEST_FLOORS, 0),
        bigHelper = preferences.getBoolean(KEY_BIG_HELPER, true)
    )

    fun writeBigHelper(enabled: Boolean) {
        preferences.edit().putBoolean(KEY_BIG_HELPER, enabled).apply()
    }

    fun writeProgress(progress: PlayerProgress) {
        preferences.edit()
            .putInt(KEY_TOWERS_BUILT, progress.towersBuilt)
            .putInt(KEY_FRIENDS_WAVED, progress.friendsWaved)
            .putInt(KEY_BEST_FLOORS, progress.bestFloors)
            .apply()
    }

    private companion object {
        const val STORE = "tower_hats_progress"
        const val KEY_TOWERS_BUILT = "towers_built"
        const val KEY_FRIENDS_WAVED = "friends_waved"
        const val KEY_BEST_FLOORS = "best_floors"
        const val KEY_BIG_HELPER = "big_helper"
    }
}
