package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.entities.BillingEntryEntity
import com.example.data.entities.CashCounterEntryEntity
import com.example.data.entities.KhataCustomerEntity
import com.example.data.entities.KhataTransactionEntity
import com.example.model.AppSettings
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldPrimaryDark
import com.example.ui.theme.EmeraldSecondary
import com.example.ui.theme.RoseAccent
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate850
import com.example.ui.theme.Slate900
import com.example.ui.theme.Slate950
import com.example.utils.IndianCurrencyFormatter

sealed class HistoryItem(val id: String, val timestamp: Long) {
    data class Counter(val entry: CashCounterEntryEntity) : HistoryItem(entry.id, entry.timestamp)
    data class Bill(val entry: BillingEntryEntity) : HistoryItem(entry.id, entry.timestamp)
    data class Khata(val entry: KhataTransactionEntity, val customerName: String) : HistoryItem(entry.id, entry.timestamp)
}

@Composable
fun HistoryDialog(
    counterEntries: List<CashCounterEntryEntity>,
    billingEntries: List<BillingEntryEntity>,
    khataTransactions: List<KhataTransactionEntity>,
    khataCustomers: List<KhataCustomerEntity>,
    settings: AppSettings,
    onOpenReceipt: (CashCounterEntryEntity?, BillingEntryEntity?) -> Unit,
    onDeleteCounter: (String) -> Unit,
    onDeleteBilling: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var filterType by remember { mutableStateOf("ALL") } // "ALL", "COUNTER", "BILLING", "KHATA"
    var searchQuery by remember { mutableStateOf("") }

    val customerMap = remember(khataCustomers) { khataCustomers.associate { it.id to it.name } }

    val allHistory = remember(counterEntries, billingEntries, khataTransactions, customerMap, filterType, searchQuery) {
        val list = mutableListOf<HistoryItem>()
        if (filterType == "ALL" || filterType == "COUNTER") {
            list.addAll(counterEntries.map { HistoryItem.Counter(it) })
        }
        if (filterType == "ALL" || filterType == "BILLING") {
            list.addAll(billingEntries.map { HistoryItem.Bill(it) })
        }
        if (filterType == "ALL" || filterType == "KHATA") {
            list.addAll(khataTransactions.map {
                HistoryItem.Khata(it, customerMap[it.customerId] ?: "Customer")
            })
        }
        val sorted = list.sortedByDescending { it.timestamp }
        if (searchQuery.isBlank()) {
            sorted
        } else {
            val q = searchQuery.lowercase()
            sorted.filter { item ->
                when (item) {
                    is HistoryItem.Counter -> item.entry.customerName.lowercase().contains(q) || item.entry.mobileNumber.contains(q) || item.entry.remark.lowercase().contains(q)
                    is HistoryItem.Bill -> item.entry.billNumber.lowercase().contains(q) || item.entry.customerName.lowercase().contains(q) || item.entry.mobileNumber.contains(q)
                    is HistoryItem.Khata -> item.customerName.lowercase().contains(q) || item.entry.remark.lowercase().contains(q)
                }
            }
        }
    }

    val totalSum = remember(allHistory) {
        allHistory.sumOf { item ->
            when (item) {
                is HistoryItem.Counter -> item.entry.finalTotal
                is HistoryItem.Bill -> item.entry.grandTotal
                is HistoryItem.Khata -> item.entry.amount
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .padding(vertical = 24.dp),
            shape = RoundedCornerShape(20.dp),
            color = Slate900
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(EmeraldPrimaryDark)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.History, contentDescription = null, tint = AmberAccent, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("TRANSACTION HISTORY", color = Color.White, fontWeight = FontWeight.Black, fontSize = 14.sp)
                    }

                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                // Filter & Search
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Slate850)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search by customer, bill #, mobile...", color = Color(0xFF64748B), fontSize = 12.sp) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF94A3B8), modifier = Modifier.size(18.dp)) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = EmeraldSecondary,
                            unfocusedBorderColor = Slate700
                        ),
                        singleLine = true
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(
                            "ALL" to "All",
                            "COUNTER" to "Counter",
                            "BILLING" to "Bills",
                            "KHATA" to "Khata"
                        ).forEach { (id, label) ->
                            val isSel = filterType == id
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(if (isSel) EmeraldPrimary else Slate900, RoundedCornerShape(8.dp))
                                    .border(1.dp, if (isSel) EmeraldSecondary else Slate800, RoundedCornerShape(8.dp))
                                    .clickable { filterType = id }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = if (isSel) Color.White else Color(0xFF94A3B8),
                                    fontWeight = if (isSel) FontWeight.Black else FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }

                // List
                LazyColumn(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (allHistory.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("No records found.", color = Color(0xFF64748B), fontSize = 13.sp)
                            }
                        }
                    } else {
                        items(allHistory, key = { it.id }) { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Slate850, RoundedCornerShape(12.dp))
                                    .border(1.dp, Slate800, RoundedCornerShape(12.dp))
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    // Badge Icon
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .background(
                                                when (item) {
                                                    is HistoryItem.Counter -> EmeraldPrimaryDark.copy(alpha = 0.5f)
                                                    is HistoryItem.Bill -> Color(0xFF0C4A6E).copy(alpha = 0.5f)
                                                    is HistoryItem.Khata -> if (item.entry.type == "JAMA") EmeraldPrimaryDark else Color(0xFF4C0519)
                                                },
                                                RoundedCornerShape(8.dp)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = when (item) {
                                                is HistoryItem.Counter -> Icons.Default.Payments
                                                is HistoryItem.Bill -> Icons.Default.ReceiptLong
                                                is HistoryItem.Khata -> if (item.entry.type == "JAMA") Icons.Default.TrendingUp else Icons.Default.TrendingDown
                                            },
                                            contentDescription = null,
                                            tint = when (item) {
                                                is HistoryItem.Counter -> EmeraldSecondary
                                                is HistoryItem.Bill -> Color(0xFF38BDF8)
                                                is HistoryItem.Khata -> if (item.entry.type == "JAMA") EmeraldSecondary else RoseAccent
                                            },
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }

                                    Column {
                                        Text(
                                            text = when (item) {
                                                is HistoryItem.Counter -> item.entry.customerName.ifBlank { "Cash Counter Entry" }
                                                is HistoryItem.Bill -> "${item.entry.billNumber} • ${item.entry.customerName.ifBlank { "Cash Customer" }}"
                                                is HistoryItem.Khata -> "${item.customerName} (${item.entry.type})"
                                            },
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                        Text(
                                            text = IndianCurrencyFormatter.formatDateTime(item.timestamp),
                                            color = Color(0xFF94A3B8),
                                            fontSize = 10.sp,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }
                                }

                                // Amount & Actions
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = IndianCurrencyFormatter.formatIndianCurrency(
                                            when (item) {
                                                is HistoryItem.Counter -> item.entry.finalTotal
                                                is HistoryItem.Bill -> item.entry.grandTotal
                                                is HistoryItem.Khata -> item.entry.amount
                                            },
                                            settings.currencySymbol
                                        ),
                                        color = AmberAccent,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 13.sp,
                                        fontFamily = FontFamily.Monospace
                                    )

                                    if (item is HistoryItem.Counter) {
                                        IconButton(
                                            onClick = { onOpenReceipt(item.entry, null) },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(Icons.Default.Receipt, contentDescription = "Receipt", tint = EmeraldSecondary, modifier = Modifier.size(16.dp))
                                        }
                                        IconButton(
                                            onClick = { onDeleteCounter(item.entry.id) },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = RoseAccent, modifier = Modifier.size(16.dp))
                                        }
                                    } else if (item is HistoryItem.Bill) {
                                        IconButton(
                                            onClick = { onOpenReceipt(null, item.entry) },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(Icons.Default.Receipt, contentDescription = "Receipt", tint = Color(0xFF38BDF8), modifier = Modifier.size(16.dp))
                                        }
                                        IconButton(
                                            onClick = { onDeleteBilling(item.entry.id) },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = RoseAccent, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Footer Total
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Slate950)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Total for shown records:", color = Color(0xFF94A3B8), fontSize = 11.sp)
                    Text(
                        IndianCurrencyFormatter.formatIndianCurrency(totalSum, settings.currencySymbol),
                        color = AmberAccent,
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}
