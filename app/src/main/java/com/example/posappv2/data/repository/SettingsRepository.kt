package com.example.posappv2.data.repository

import com.example.posappv2.data.database.dao.SettingsDao
import com.example.posappv2.data.database.entities.SettingsEntity
import kotlinx.coroutines.flow.Flow

/**
 * Single source of truth for merchant/terminal settings.
 */
class SettingsRepository(private val settingsDao: SettingsDao) {

    fun observeSettings(): Flow<SettingsEntity?> = settingsDao.observeSettings()

    suspend fun getSettings(): SettingsEntity? = settingsDao.getSettings()

    suspend fun saveSettings(settings: SettingsEntity) = settingsDao.insert(settings)

    suspend fun updateSettings(settings: SettingsEntity) = settingsDao.update(settings)
}
