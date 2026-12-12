package com.fubrihi3.negrak.domain.repository

import com.fubrihi3.negrak.domain.model.PlayerProgress
import kotlinx.coroutines.flow.StateFlow

interface ProgressRepository {
    val progress: StateFlow<PlayerProgress>

    fun setBigHelper(enabled: Boolean)

    fun recordTower(floors: Int, friendsWaved: Int)
}
