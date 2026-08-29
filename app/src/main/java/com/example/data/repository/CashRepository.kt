package com.example.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.data.AppDatabase
import com.example.data.entities.BillingEntryEntity
import com.example.data.entities.CashCounterEntryEntity
import com.example.data.entities.KhataCustomerEntity
import com.example.data.entities.KhataTransactionEntity
import com.example.model.AppSettings
import com.example.model.DEFAULT_DENOMINATIONS
import com.example.model.Denomination
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class CashRepository(private val context: Context) {
    private val database = AppDatabase.getDatabase(context)
    private val counterDao = database.cashCounterDao()
    private val billingDao = database.billingDao()
    private val khataDao = database.khataDao()

    private val prefs: SharedPreferences =
        context.getSharedPreferences("cash_calc_prefs", Context.MODE_PRIVATE)

    private val json = Json { ignoreUnknownKeys = true; isLenient = true; encodeDefaults = true }

    // Settings StateFlow
    private val _settings = MutableStateFlow(loadSettings())
    val settings = _settings.asStateFlow()

    // Denominations StateFlow
    private val _denominations = MutableStateFlow(loadDenominations())
    val denominations = _denominations.asStateFlow()

    val counterHistory: Flow<List<CashCounterEntryEntity>> = counterDao.getAll()
    val billingHistory: Flow<List<BillingEntryEntity>> = billingDao.getAll()
    val khataCustomers: Flow<List<KhataCustomerEntity>> = khataDao.getAllCustomers()
    val khataTransactions: Flow<List<KhataTransactionEntity>> = khataDao.getAllTransactions()

    fun getTransactionsForCustomer(customerId: String): Flow<List<KhataTransactionEntity>> =
        khataDao.getTransactionsForCustomer(customerId)

    // Counter operations
    suspend fun saveCounterEntry(entry: CashCounterEntryEntity) {
        counterDao.insert(entry)
    }

    suspend fun deleteCounterEntry(id: String) {
        counterDao.deleteById(id)
    }

    // Billing operations
    suspend fun saveBillingEntry(entry: BillingEntryEntity) {
        billingDao.insert(entry)
    }

    suspend fun deleteBillingEntry(id: String) {
        billingDao.deleteById(id)
    }

    // Khata operations
    suspend fun addCustomer(customer: KhataCustomerEntity) {
        khataDao.insertCustomer(customer)
    }

    suspend fun updateCustomer(customer: KhataCustomerEntity) {
        khataDao.updateCustomer(customer)
    }

    suspend fun deleteCustomer(customerId: String) {
        khataDao.deleteTransactionsForCustomer(customerId)
        khataDao.deleteCustomer(customerId)
    }

    suspend fun addKhataTransaction(
        tx: KhataTransactionEntity,
        currentCustomer: KhataCustomerEntity
    ) {
        khataDao.insertTransaction(tx)
        val delta = if (tx.type == "UDHAR") tx.amount else -tx.amount
        val updatedCustomer = currentCustomer.copy(netBalance = currentCustomer.netBalance + delta)
        khataDao.updateCustomer(updatedCustomer)
    }

    suspend fun deleteKhataTransaction(tx: KhataTransactionEntity, customer: KhataCustomerEntity) {
        khataDao.deleteTransaction(tx.id)
        val delta = if (tx.type == "UDHAR") -tx.amount else tx.amount
        val updatedCustomer = customer.copy(netBalance = customer.netBalance + delta)
        khataDao.updateCustomer(updatedCustomer)
    }

    // Settings
    private fun loadSettings(): AppSettings {
        return AppSettings(
            shopName = prefs.getString("shopName", "SAHIL CASH STORE") ?: "SAHIL CASH STORE",
            ownerName = prefs.getString("ownerName", "SAHIL") ?: "SAHIL",
            instagramHandle = prefs.getString("instagramHandle", "Heart_hacker_gkp") ?: "Heart_hacker_gkp",
            receiptHeader = prefs.getString("receiptHeader", "CASH MEMO / STATEMENT") ?: "CASH MEMO / STATEMENT",
            receiptFooter = prefs.getString("receiptFooter", "Thank you! Visit again.") ?: "Thank you! Visit again.",
            currencySymbol = prefs.getString("currencySymbol", "₹") ?: "₹",
            isPinLockEnabled = prefs.getBoolean("isPinLockEnabled", false),
            pinCode = prefs.getString("pinCode", "") ?: "",
            voiceLanguage = prefs.getString("voiceLanguage", "hi-IN") ?: "hi-IN",
            showInstagramOnReceipt = prefs.getBoolean("showInstagramOnReceipt", true),
            theme = prefs.getString("theme", "emerald") ?: "emerald"
        )
    }

    fun updateSettings(newSettings: AppSettings) {
        prefs.edit().apply {
            putString("shopName", newSettings.shopName)
            putString("ownerName", newSettings.ownerName)
            putString("instagramHandle", newSettings.instagramHandle)
            putString("receiptHeader", newSettings.receiptHeader)
            putString("receiptFooter", newSettings.receiptFooter)
            putString("currencySymbol", newSettings.currencySymbol)
            putBoolean("isPinLockEnabled", newSettings.isPinLockEnabled)
            putString("pinCode", newSettings.pinCode)
            putString("voiceLanguage", newSettings.voiceLanguage)
            putBoolean("showInstagramOnReceipt", newSettings.showInstagramOnReceipt)
            putString("theme", newSettings.theme)
            apply()
        }
        _settings.value = newSettings
    }

    // Denominations
    private fun loadDenominations(): List<Denomination> {
        val storedJson = prefs.getString("denominations_json", null)
        if (!storedJson.isNullOrEmpty()) {
            try {
                return json.decodeFromString<List<Denomination>>(storedJson)
            } catch (_: Exception) {}
        }
        return DEFAULT_DENOMINATIONS
    }

    fun updateDenominations(newList: List<Denomination>) {
        try {
            val encoded = json.encodeToString(newList)
            prefs.edit().putString("denominations_json", encoded).apply()
            _denominations.value = newList
        } catch (_: Exception) {}
    }

    suspend fun clearAllData() {
        counterDao.clearAll()
        billingDao.clearAll()
        khataDao.clearAllCustomers()
        khataDao.clearAllTransactions()
    }
}
