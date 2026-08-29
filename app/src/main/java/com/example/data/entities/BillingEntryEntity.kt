package com.example.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "billing_entries")
data class BillingEntryEntity(
    @PrimaryKey val id: String,
    val billNumber: String,
    val timestamp: Long = System.currentTimeMillis(),
    val customerName: String = "",
    val mobileNumber: String = "",
    val itemsJson: String = "[]", // JSON array of BillingItem
    val subtotal: Double = 0.0,
    val discountPercent: Double = 0.0,
    val discountAmount: Double = 0.0,
    val taxPercent: Double = 0.0,
    val taxAmount: Double = 0.0,
    val grandTotal: Double = 0.0,
    val paidAmount: Double = 0.0,
    val balanceAmount: Double = 0.0,
    val notes: String = ""
)
