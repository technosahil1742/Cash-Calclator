package com.example.model

import androidx.compose.ui.graphics.Color
import kotlinx.serialization.Serializable

@Serializable
data class Denomination(
    val id: String,
    val value: Int,
    val label: String,
    val enabled: Boolean = true,
    val isCustom: Boolean = false,
    val noteBgColor: Long = 0xFF065F46,
    val borderColor: Long = 0xFF34D399,
    val motifName: String = "NOTE"
)

val DEFAULT_DENOMINATIONS = listOf(
    Denomination(id = "500", value = 500, label = "₹500", noteBgColor = 0xFF52525B, borderColor = 0xFF94A3B8, motifName = "RED FORT"),
    Denomination(id = "200", value = 200, label = "₹200", noteBgColor = 0xFFC2410C, borderColor = 0xFFFDBA74, motifName = "SANCHI STUPA"),
    Denomination(id = "100", value = 100, label = "₹100", noteBgColor = 0xFF4338CA, borderColor = 0xFFC7D2FE, motifName = "RANI KI VAV"),
    Denomination(id = "50", value = 50, label = "₹50", noteBgColor = 0xFF0891B2, borderColor = 0xFFA5F3FC, motifName = "HAMPI CHARIOT"),
    Denomination(id = "20", value = 20, label = "₹20", noteBgColor = 0xFF65A30D, borderColor = 0xFFBEF264, motifName = "ELLORA CAVES"),
    Denomination(id = "10", value = 10, label = "₹10", noteBgColor = 0xFF78350F, borderColor = 0xFFFDE68A, motifName = "SUN TEMPLE"),
    Denomination(id = "5", value = 5, label = "₹5", noteBgColor = 0xFF065F46, borderColor = 0xFF6EE7B7, motifName = "TRACTOR"),
    Denomination(id = "2", value = 2, label = "₹2", noteBgColor = 0xFF9F1239, borderColor = 0xFFFDA4AF, motifName = "TIGER NOTE"),
    Denomination(id = "1", value = 1, label = "₹1", noteBgColor = 0xFF1E3A8A, borderColor = 0xFF93C5FD, motifName = "GOVT OF INDIA")
)

@Serializable
data class BillingItem(
    val id: String,
    val name: String = "",
    val quantity: Double = 1.0,
    val rate: Double = 0.0,
    val discountPercent: Double = 0.0,
    val total: Double = 0.0
)

enum class KhataType {
    JAMA,  // Received money (+)
    UDHAR  // Given credit (-)
}

data class AppSettings(
    val shopName: String = "SAHIL CASH STORE",
    val ownerName: String = "SAHIL",
    val instagramHandle: String = "Heart_hacker_gkp",
    val receiptHeader: String = "CASH MEMO / STATEMENT",
    val receiptFooter: String = "Thank you! Visit again.",
    val currencySymbol: String = "₹",
    val isPinLockEnabled: Boolean = false,
    val pinCode: String = "",
    val voiceLanguage: String = "hi-IN", // "hi-IN", "en-IN", "en-US"
    val showInstagramOnReceipt: Boolean = true,
    val theme: String = "emerald" // "emerald", "dark", "light"
)

enum class ActiveTab {
    COUNTER,
    BILLING,
    CALC,
    KHATA
}
