package com.fubrihi3.negrak.core.di

import android.content.Context
import com.fubrihi3.negrak.data.local.TowerPreferences
import com.fubrihi3.negrak.data.repository.ProgressRepositoryImpl
import com.fubrihi3.negrak.domain.repository.ProgressRepository

object ServiceLocator {

    private var repository: ProgressRepository? = null

    fun init(context: Context) {
        if (repository == null) {
            repository = ProgressRepositoryImpl(TowerPreferences(context.applicationContext))
        }
    }

    val progressRepository: ProgressRepository
        get() = requireNotNull(repository)
}
