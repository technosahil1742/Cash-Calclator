package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.entities.BillingEntryEntity
import com.example.data.entities.CashCounterEntryEntity
import com.example.model.ActiveTab
import com.example.ui.components.AboutDialog
import com.example.ui.components.BottomNavBar
import com.example.ui.components.HeaderBar
import com.example.ui.components.HistoryDialog
import com.example.ui.components.ManageDenominationsDialog
import com.example.ui.components.PinLockScreen
import com.example.ui.components.ReceiptDialog
import com.example.ui.components.SettingsDialog
import com.example.ui.components.SummaryDialog
import com.example.ui.screens.BillingScreen
import com.example.ui.screens.CalcScreen
import com.example.ui.screens.CounterScreen
import com.example.ui.screens.KhataScreen
import com.example.ui.theme.CashCalculatorTheme
import com.example.ui.theme.Slate950
import com.example.utils.ShareHelper
import com.example.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MainViewModel = viewModel()
            val settings by viewModel.settings.collectAsStateWithLifecycle()

            CashCalculatorTheme(themePreference = settings.theme) {
                CashCalculatorApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun CashCalculatorApp(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val context = androidx.compose.ui.platform.LocalContext.current

    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val isUnlocked by viewModel.isUnlocked.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val denominations by viewModel.denominations.collectAsStateWithLifecycle()

    val quantities by viewModel.quantities.collectAsStateWithLifecycle()
    val otherPlus by viewModel.otherPlus.collectAsStateWithLifecycle()
    val otherMinus by viewModel.otherMinus.collectAsStateWithLifecycle()
    val counterCustomerName by viewModel.counterCustomerName.collectAsStateWithLifecycle()
    val counterMobile by viewModel.counterMobile.collectAsStateWithLifecycle()
    val counterRemark by viewModel.counterRemark.collectAsStateWithLifecycle()

    val counterHistory by viewModel.counterHistory.collectAsStateWithLifecycle()
    val billingHistory by viewModel.billingHistory.collectAsStateWithLifecycle()
    val khataCustomers by viewModel.khataCustomers.collectAsStateWithLifecycle()
    val khataTransactions by viewModel.khataTransactions.collectAsStateWithLifecycle()

    // Dialog States
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showManageDenominationsDialog by remember { mutableStateOf(false) }
    var showSummaryDialog by remember { mutableStateOf(false) }
    var showHistoryDialog by remember { mutableStateOf(false) }

    // Active Receipt Target
    var receiptCounterEntry by remember { mutableStateOf<CashCounterEntryEntity?>(null) }
    var receiptBillingEntry by remember { mutableStateOf<BillingEntryEntity?>(null) }

    // PIN lock screen check
    if (settings.isPinLockEnabled && !isUnlocked && settings.pinCode.isNotBlank()) {
        PinLockScreen(
            correctPin = settings.pinCode,
            onUnlocked = { viewModel.unlockApp() }
        )
        return
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(Slate950),
        topBar = {
            HeaderBar(
                settings = settings,
                onSpeakTotal = { viewModel.speakCurrentCashTotal() },
                onOpenSummary = { showSummaryDialog = true },
                onOpenHistory = { showHistoryDialog = true },
                onOpenSettings = { showSettingsDialog = true },
                onOpenInstagram = { ShareHelper.openInstagram(context, settings.instagramHandle) }
            )
        },
        bottomBar = {
            BottomNavBar(
                selectedTab = activeTab,
                onTabSelected = { viewModel.selectTab(it) }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Slate950)
        ) {
            when (activeTab) {
                ActiveTab.COUNTER -> {
                    CounterScreen(
                        denominations = denominations,
                        quantities = quantities,
                        otherPlus = otherPlus,
                        otherMinus = otherMinus,
                        customerName = counterCustomerName,
                        mobileNumber = counterMobile,
                        remark = counterRemark,
                        settings = settings,
                        onQuantityChange = { denom, qty -> viewModel.updateQuantity(denom, qty) },
                        onOtherPlusChange = { viewModel.setOtherPlus(it) },
                        onOtherMinusChange = { viewModel.setOtherMinus(it) },
                        onCustomerNameChange = { viewModel.setCounterCustomerName(it) },
                        onMobileNumberChange = { viewModel.setCounterMobile(it) },
                        onRemarkChange = { viewModel.setCounterRemark(it) },
                        onReset = {
                            viewModel.resetCounter()
                            Toast.makeText(context, "Counter reset", Toast.LENGTH_SHORT).show()
                        },
                        onSaveEntry = { entry ->
                            viewModel.saveCounterEntry(entry)
                            Toast.makeText(context, "Cash record saved to history!", Toast.LENGTH_SHORT).show()
                        },
                        onOpenReceipt = { entry ->
                            receiptCounterEntry = entry
                            receiptBillingEntry = null
                        },
                        onSpeakTotal = { viewModel.speakCurrentCashTotal() },
                        onOpenManageDenominations = { showManageDenominationsDialog = true }
                    )
                }

                ActiveTab.BILLING -> {
                    BillingScreen(
                        settings = settings,
                        onSaveBill = { bill ->
                            viewModel.saveBillingEntry(bill)
                            Toast.makeText(context, "Bill #${bill.billNumber} saved!", Toast.LENGTH_SHORT).show()
                        },
                        onOpenReceipt = { bill ->
                            receiptBillingEntry = bill
                            receiptCounterEntry = null
                        }
                    )
                }

                ActiveTab.CALC -> {
                    CalcScreen(settings = settings)
                }

                ActiveTab.KHATA -> {
                    KhataScreen(
                        customers = khataCustomers,
                        transactions = khataTransactions,
                        settings = settings,
                        onAddCustomer = { cust ->
                            viewModel.addKhataCustomer(cust)
                            Toast.makeText(context, "Customer added to Khata", Toast.LENGTH_SHORT).show()
                        },
                        onDeleteCustomer = { id ->
                            viewModel.deleteKhataCustomer(id)
                            Toast.makeText(context, "Customer removed", Toast.LENGTH_SHORT).show()
                        },
                        onAddTransaction = { tx, cust ->
                            viewModel.addKhataTransaction(tx, cust)
                            Toast.makeText(context, "Transaction recorded", Toast.LENGTH_SHORT).show()
                        },
                        onDeleteTransaction = { tx, cust ->
                            viewModel.deleteKhataTransaction(tx, cust)
                            Toast.makeText(context, "Transaction deleted", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }
    }

    // Modal Dialogs
    if (receiptCounterEntry != null || receiptBillingEntry != null) {
        ReceiptDialog(
            counterEntry = receiptCounterEntry,
            billingEntry = receiptBillingEntry,
            counterQuantities = quantities,
            settings = settings,
            onDismiss = {
                receiptCounterEntry = null
                receiptBillingEntry = null
            }
        )
    }

    if (showSettingsDialog) {
        SettingsDialog(
            settings = settings,
            onSaveSettings = { updated ->
                viewModel.updateSettings(updated)
                Toast.makeText(context, "Settings saved!", Toast.LENGTH_SHORT).show()
            },
            onOpenManageDenominations = { showManageDenominationsDialog = true },
            onOpenAbout = { showAboutDialog = true },
            onClearAllData = {
                viewModel.clearAllData()
                Toast.makeText(context, "All data wiped cleanly.", Toast.LENGTH_LONG).show()
                showSettingsDialog = false
            },
            onDismiss = { showSettingsDialog = false }
        )
    }

    if (showAboutDialog) {
        AboutDialog(
            settings = settings,
            onOpenInstagram = { ShareHelper.openInstagram(context, settings.instagramHandle) },
            onDismiss = { showAboutDialog = false }
        )
    }

    if (showManageDenominationsDialog) {
        ManageDenominationsDialog(
            denominations = denominations,
            onSaveDenominations = { list ->
                viewModel.updateDenominations(list)
                Toast.makeText(context, "Active currency notes updated", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { showManageDenominationsDialog = false }
        )
    }

    if (showSummaryDialog) {
        SummaryDialog(
            counterEntries = counterHistory,
            billingEntries = billingHistory,
            khataTransactions = khataTransactions,
            settings = settings,
            onDismiss = { showSummaryDialog = false }
        )
    }

    if (showHistoryDialog) {
        HistoryDialog(
            counterEntries = counterHistory,
            billingEntries = billingHistory,
            khataTransactions = khataTransactions,
            khataCustomers = khataCustomers,
            settings = settings,
            onOpenReceipt = { counter, bill ->
                receiptCounterEntry = counter
                receiptBillingEntry = bill
            },
            onDeleteCounter = { id ->
                viewModel.deleteCounterEntry(id)
                Toast.makeText(context, "Counter entry deleted", Toast.LENGTH_SHORT).show()
            },
            onDeleteBilling = { id ->
                viewModel.deleteBillingEntry(id)
                Toast.makeText(context, "Bill deleted", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { showHistoryDialog = false }
        )
    }
}
