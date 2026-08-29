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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.data.entities.KhataTransactionEntity
import com.example.model.AppSettings
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldPrimaryDark
import com.example.ui.theme.EmeraldSecondary
import com.example.ui.theme.RoseAccent
import com.example.ui.theme.RoseContainer
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate850
import com.example.ui.theme.Slate900
import com.example.ui.theme.Slate950
import com.example.utils.IndianCurrencyFormatter
import kotlinx.serialization.json.Json
import java.util.Calendar

@Composable
fun SummaryDialog(
    counterEntries: List<CashCounterEntryEntity>,
    billingEntries: List<BillingEntryEntity>,
    khataTransactions: List<KhataTransactionEntity>,
    settings: AppSettings,
    onDismiss: () -> Unit
) {
    var period by remember { mutableStateOf("today") } // "today", "week", "month", "all"

    val now = System.currentTimeMillis()
    val cutoff = remember(period) {
        val cal = Calendar.getInstance()
        when (period) {
            "today" -> {
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                cal.timeInMillis
            }
            "week" -> now - 7L * 24 * 3600 * 1000
            "month" -> now - 30L * 24 * 3600 * 1000
            else -> 0L
        }
    }

    val filteredCounters = remember(counterEntries, cutoff) { counterEntries.filter { it.timestamp >= cutoff } }
    val filteredBills = remember(billingEntries, cutoff) { billingEntries.filter { it.timestamp >= cutoff } }
    val filteredKhata = remember(khataTransactions, cutoff) { khataTransactions.filter { it.timestamp >= cutoff } }

    val totalCounterCash = remember(filteredCounters) { filteredCounters.sumOf { it.finalTotal } }
    val totalNotesCount = remember(filteredCounters) { filteredCounters.sumOf { it.totalNotes } }

    val totalBillingRevenue = remember(filteredBills) { filteredBills.sumOf { it.grandTotal } }
    val totalKhataJama = remember(filteredKhata) { filteredKhata.filter { it.type == "JAMA" }.sumOf { it.amount } }
    val totalKhataUdhar = remember(filteredKhata) { filteredKhata.filter { it.type == "UDHAR" }.sumOf { it.amount } }
    val totalActivityCount = filteredCounters.size + filteredBills.size + filteredKhata.size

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
                        Icon(Icons.Default.BarChart, contentDescription = null, tint = EmeraldSecondary, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("CASH SUMMARY & ANALYTICS", color = Color.White, fontWeight = FontWeight.Black, fontSize = 14.sp)
                    }

                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                // Timeframe Selector Tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Slate850)
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        "today" to "Today",
                        "week" to "7 Days",
                        "month" to "30 Days",
                        "all" to "All Time"
                    ).forEach { (id, label) ->
                        val isSel = period == id
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(
                                    if (isSel) EmeraldPrimary else Slate900,
                                    RoundedCornerShape(10.dp)
                                )
                                .border(1.dp, if (isSel) EmeraldSecondary else Slate800, RoundedCornerShape(10.dp))
                                .clickable { period = id }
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

                // Body
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Key Stats Grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Cash Counted Card
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(EmeraldPrimaryDark.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                                .border(1.dp, EmeraldSecondary.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                                .padding(12.dp)
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Payments, contentDescription = null, tint = AmberAccent, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Cash in Hand", color = EmeraldSecondary, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = IndianCurrencyFormatter.formatIndianCurrency(totalCounterCash, settings.currencySymbol),
                                    color = AmberAccent,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 16.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text("$totalNotesCount notes counted", color = Color(0xFF94A3B8), fontSize = 10.sp)
                            }
                        }

                        // Bills Revenue Card
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(Slate850, RoundedCornerShape(14.dp))
                                .border(1.dp, Slate800, RoundedCornerShape(14.dp))
                                .padding(12.dp)
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.ReceiptLong, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Bills Generated", color = Color(0xFF38BDF8), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = IndianCurrencyFormatter.formatIndianCurrency(totalBillingRevenue, settings.currencySymbol),
                                    color = Color.White,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 16.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text("${filteredBills.size} invoices made", color = Color(0xFF94A3B8), fontSize = 10.sp)
                            }
                        }
                    }

                    // Khata Cashflow Breakdown
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Slate850, RoundedCornerShape(14.dp))
                            .border(1.dp, Slate800, RoundedCornerShape(14.dp))
                            .padding(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "CUSTOMER KHATA CASHFLOW",
                                color = Color(0xFFCBD5E1),
                                fontWeight = FontWeight.Black,
                                fontSize = 11.sp
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // Jama Received
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(EmeraldPrimaryDark.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                                        .border(1.dp, EmeraldSecondary.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                                        .padding(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text("TOTAL JAMA", color = EmeraldSecondary, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                            Text(
                                                "+₹${IndianCurrencyFormatter.formatIndianNumber(totalKhataJama)}",
                                                color = Color(0xFFA7F3D0),
                                                fontWeight = FontWeight.Black,
                                                fontSize = 14.sp,
                                                fontFamily = FontFamily.Monospace
                                            )
                                        }
                                        Icon(Icons.Default.TrendingUp, contentDescription = null, tint = EmeraldSecondary, modifier = Modifier.size(20.dp))
                                    }
                                }

                                // Udhar Given
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(RoseContainer.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                                        .border(1.dp, RoseAccent.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                                        .padding(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text("TOTAL UDHAR", color = RoseAccent, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                            Text(
                                                "-₹${IndianCurrencyFormatter.formatIndianNumber(totalKhataUdhar)}",
                                                color = Color(0xFFFDA4AF),
                                                fontWeight = FontWeight.Black,
                                                fontSize = 14.sp,
                                                fontFamily = FontFamily.Monospace
                                            )
                                        }
                                        Icon(Icons.Default.TrendingDown, contentDescription = null, tint = RoseAccent, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }
                    }

                    // Activity Summary
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Slate850, RoundedCornerShape(14.dp))
                            .border(1.dp, Slate800, RoundedCornerShape(14.dp))
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Total Activity Entries", color = Color(0xFF94A3B8), fontSize = 11.sp)
                                Text("$totalActivityCount Records in Period", color = Color.White, fontWeight = FontWeight.Black, fontSize = 14.sp)
                            }
                            Text(
                                "${filteredCounters.size} counts • ${filteredBills.size} bills",
                                color = Color(0xFFCBD5E1),
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                // Footer
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Slate950)
                        .padding(12.dp)
                ) {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("CLOSE SUMMARY", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
