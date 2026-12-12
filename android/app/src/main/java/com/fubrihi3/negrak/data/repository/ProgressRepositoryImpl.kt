package com.fubrihi3.negrak.data.repository

import com.fubrihi3.negrak.data.local.TowerPreferences
import com.fubrihi3.negrak.domain.model.PlayerProgress
import com.fubrihi3.negrak.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ProgressRepositoryImpl(private val preferences: TowerPreferences) : ProgressRepository {

    private val current = MutableStateFlow(preferences.read())

    override val progress: StateFlow<PlayerProgress> = current.asStateFlow()

    override fun setBigHelper(enabled: Boolean) {
        preferences.writeBigHelper(enabled)
        current.value = current.value.copy(bigHelper = enabled)
    }

    override fun recordTower(floors: Int, friendsWaved: Int) {
        val previous = current.value
        val next = previous.copy(
            towersBuilt = previous.towersBuilt + 1,
            friendsWaved = previous.friendsWaved + friendsWaved,
            bestFloors = maxOf(previous.bestFloors, floors)
        )
        preferences.writeProgress(next)
        current.value = next
    }
}
