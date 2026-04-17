package com.example.posappv2.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity for merchant/terminal settings. Only one row (id = 1) ever exists.
 */
@Entity(tableName = "settings")
data class SettingsEntity(
    @PrimaryKey
    val id: Int = 1,

    val merchantName: String = "Novus Store",
    val merchantId: String = "M123456",
    val terminalId: String = "T001",

    /** 4-digit PIN required to access settings screen */
    val settingsPin: String = "1234"
)
