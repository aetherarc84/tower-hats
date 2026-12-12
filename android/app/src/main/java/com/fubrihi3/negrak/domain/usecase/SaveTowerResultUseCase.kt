package com.fubrihi3.negrak.domain.usecase

import com.fubrihi3.negrak.domain.repository.ProgressRepository

class SaveTowerResultUseCase(private val progressRepository: ProgressRepository) {

    operator fun invoke(floors: Int, friendsWaved: Int) {
        progressRepository.recordTower(floors, friendsWaved)
    }
}
