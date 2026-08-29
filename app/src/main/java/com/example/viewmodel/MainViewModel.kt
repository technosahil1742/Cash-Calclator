package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.entities.BillingEntryEntity
import com.example.data.entities.CashCounterEntryEntity
import com.example.data.entities.KhataCustomerEntity
import com.example.data.entities.KhataTransactionEntity
import com.example.data.repository.CashRepository
import com.example.model.ActiveTab
import com.example.model.AppSettings
import com.example.model.Denomination
import com.example.utils.SpeechManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = CashRepository(application)
    val speechManager = SpeechManager(application)

    // Navigation State
    private val _activeTab = MutableStateFlow(ActiveTab.COUNTER)
    val activeTab: StateFlow<ActiveTab> = _activeTab.asStateFlow()

    // PIN lock security state
    private val _isUnlocked = MutableStateFlow(false)
    val isUnlocked: StateFlow<Boolean> = _isUnlocked.asStateFlow()

    // Settings & Denominations
    val settings: StateFlow<AppSettings> = repository.settings
    val denominations: StateFlow<List<Denomination>> = repository.denominations

    // Database Flows
    val counterHistory: StateFlow<List<CashCounterEntryEntity>> = repository.counterHistory.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val billingHistory: StateFlow<List<BillingEntryEntity>> = repository.billingHistory.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val khataCustomers: StateFlow<List<KhataCustomerEntity>> = repository.khataCustomers.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val khataTransactions: StateFlow<List<KhataTransactionEntity>> = repository.khataTransactions.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Active Counter Form State
    private val _quantities = MutableStateFlow<Map<Int, Int>>(emptyMap())
    val quantities: StateFlow<Map<Int, Int>> = _quantities.asStateFlow()

    private val _otherPlus = MutableStateFlow(0.0)
    val otherPlus: StateFlow<Double> = _otherPlus.asStateFlow()

    private val _otherMinus = MutableStateFlow(0.0)
    val otherMinus: StateFlow<Double> = _otherMinus.asStateFlow()

    private val _counterCustomerName = MutableStateFlow("")
    val counterCustomerName: StateFlow<String> = _counterCustomerName.asStateFlow()

    private val _counterMobile = MutableStateFlow("")
    val counterMobile: StateFlow<String> = _counterMobile.asStateFlow()

    private val _counterRemark = MutableStateFlow("")
    val counterRemark: StateFlow<String> = _counterRemark.asStateFlow()

    init {
        // If PIN lock is disabled, automatically mark as unlocked
        if (!settings.value.isPinLockEnabled) {
            _isUnlocked.value = true
        }
    }

    fun unlockApp() {
        _isUnlocked.value = true
    }

    fun selectTab(tab: ActiveTab) {
        _activeTab.value = tab
    }

    fun updateQuantity(denomValue: Int, qty: Int) {
        val updated = _quantities.value.toMutableMap()
        if (qty <= 0) {
            updated.remove(denomValue)
        } else {
            updated[denomValue] = qty
        }
        _quantities.value = updated
    }

    fun setOtherPlus(amt: Double) {
        _otherPlus.value = amt
    }

    fun setOtherMinus(amt: Double) {
        _otherMinus.value = amt
    }

    fun setCounterCustomerName(name: String) {
        _counterCustomerName.value = name
    }

    fun setCounterMobile(mobile: String) {
        _counterMobile.value = mobile
    }

    fun setCounterRemark(remark: String) {
        _counterRemark.value = remark
    }

    fun resetCounter() {
        _quantities.value = emptyMap()
        _otherPlus.value = 0.0
        _otherMinus.value = 0.0
        _counterCustomerName.value = ""
        _counterMobile.value = ""
        _counterRemark.value = ""
    }

    fun saveCounterEntry(entry: CashCounterEntryEntity) {
        viewModelScope.launch {
            repository.saveCounterEntry(entry)
        }
    }

    fun deleteCounterEntry(id: String) {
        viewModelScope.launch {
            repository.deleteCounterEntry(id)
        }
    }

    fun saveBillingEntry(entry: BillingEntryEntity) {
        viewModelScope.launch {
            repository.saveBillingEntry(entry)
        }
    }

    fun deleteBillingEntry(id: String) {
        viewModelScope.launch {
            repository.deleteBillingEntry(id)
        }
    }

    fun addKhataCustomer(customer: KhataCustomerEntity) {
        viewModelScope.launch {
            repository.addCustomer(customer)
        }
    }

    fun deleteKhataCustomer(customerId: String) {
        viewModelScope.launch {
            repository.deleteCustomer(customerId)
        }
    }

    fun addKhataTransaction(tx: KhataTransactionEntity, customer: KhataCustomerEntity) {
        viewModelScope.launch {
            repository.addKhataTransaction(tx, customer)
        }
    }

    fun deleteKhataTransaction(tx: KhataTransactionEntity, customer: KhataCustomerEntity) {
        viewModelScope.launch {
            repository.deleteKhataTransaction(tx, customer)
        }
    }

    fun updateSettings(newSettings: AppSettings) {
        repository.updateSettings(newSettings)
        if (!newSettings.isPinLockEnabled) {
            _isUnlocked.value = true
        }
    }

    fun updateDenominations(newList: List<Denomination>) {
        repository.updateDenominations(newList)
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.clearAllData()
            resetCounter()
        }
    }

    fun speakCurrentCashTotal() {
        val denoms = denominations.value.filter { it.enabled }
        val dTotal = denoms.sumOf { (_quantities.value[it.value] ?: 0) * it.value }.toDouble()
        val total = (dTotal + _otherPlus.value - _otherMinus.value).coerceAtLeast(0.0)
        speechManager.speakAmount(total, settings.value.voiceLanguage)
    }

    override fun onCleared() {
        super.onCleared()
        speechManager.shutdown()
    }
}
