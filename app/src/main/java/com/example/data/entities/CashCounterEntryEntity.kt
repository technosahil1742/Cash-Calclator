package com.example.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "counter_entries")
data class CashCounterEntryEntity(
    @PrimaryKey val id: String,
    val timestamp: Long = System.currentTimeMillis(),
    val quantitiesJson: String = "{}", // JSON map of denom -> qty
    val otherPlus: Double = 0.0,
    val otherMinus: Double = 0.0,
    val totalNotes: Int = 0,
    val denominationTotal: Double = 0.0,
    val finalTotal: Double = 0.0,
    val customerName: String = "",
    val mobileNumber: String = "",
    val remark: String = ""
)
