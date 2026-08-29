package com.example.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "khata_customers")
data class KhataCustomerEntity(
    @PrimaryKey val id: String,
    val name: String,
    val mobile: String = "",
    val address: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val netBalance: Double = 0.0 // > 0: customer owes you (Udhar), < 0: you owe customer (Advance/Jama)
)

@Serializable
@Entity(tableName = "khata_transactions")
data class KhataTransactionEntity(
    @PrimaryKey val id: String,
    val customerId: String,
    val type: String, // "JAMA" or "UDHAR"
    val amount: Double,
    val timestamp: Long = System.currentTimeMillis(),
    val remark: String = "",
    val paymentMode: String = "Cash" // "Cash", "UPI", "Bank", "Other"
)
