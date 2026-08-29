package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.entities.KhataCustomerEntity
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
import com.example.utils.ShareHelper
import java.util.UUID

@Composable
fun KhataScreen(
    customers: List<KhataCustomerEntity>,
    transactions: List<KhataTransactionEntity>,
    settings: AppSettings,
    onAddCustomer: (KhataCustomerEntity) -> Unit,
    onDeleteCustomer: (String) -> Unit,
    onAddTransaction: (KhataTransactionEntity, KhataCustomerEntity) -> Unit,
    onDeleteTransaction: (KhataTransactionEntity, KhataCustomerEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedCustomerId by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var showAddCustomerDialog by remember { mutableStateOf(false) }
    var activeTxType by remember { mutableStateOf<String?>(null) } // "JAMA" or "UDHAR"

    val selectedCustomer = remember(customers, selectedCustomerId) {
        customers.find { it.id == selectedCustomerId }
    }

    val customerTransactions = remember(transactions, selectedCustomerId) {
        if (selectedCustomerId == null) emptyList()
        else transactions.filter { it.customerId == selectedCustomerId }
    }

    val totalUdhar = remember(customers) { customers.filter { it.netBalance > 0 }.sumOf { it.netBalance } }
    val totalJama = remember(customers) { customers.filter { it.netBalance < 0 }.sumOf { Math.abs(it.netBalance) } }

    val filteredCustomers = remember(customers, searchQuery) {
        if (searchQuery.isBlank()) customers
        else customers.filter { it.name.contains(searchQuery, ignoreCase = true) || it.mobile.contains(searchQuery) }
    }

    // Customer Detail View
    if (selectedCustomer != null) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(Slate950)
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Spacer(modifier = Modifier.height(2.dp))

            // Back & Header Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { selectedCustomerId = null },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Column {
                        Text(selectedCustomer.name, color = Color.White, fontWeight = FontWeight.Black, fontSize = 16.sp)
                        if (selectedCustomer.mobile.isNotBlank()) {
                            Text(selectedCustomer.mobile, color = Color(0xFF94A3B8), fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = {
                            val st = ShareHelper.generateKhataStatementText(selectedCustomer, customerTransactions, settings)
                            ShareHelper.shareText(context, st, "Khata Statement - ${selectedCustomer.name}")
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = "Share", tint = EmeraldSecondary)
                    }

                    IconButton(
                        onClick = {
                            onDeleteCustomer(selectedCustomer.id)
                            selectedCustomerId = null
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = RoseAccent)
                    }
                }
            }

            // Customer Balance Summary Box
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Slate900)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val isUdhar = selectedCustomer.netBalance > 0
                    val isAdvance = selectedCustomer.netBalance < 0
                    val balanceAmount = Math.abs(selectedCustomer.netBalance)

                    Text(
                        text = when {
                            isUdhar -> "CUSTOMER OWES YOU (YOU'LL GET)"
                            isAdvance -> "ADVANCE BALANCE (YOU'LL GIVE)"
                            else -> "ACCOUNT IS FULLY SETTLED"
                        },
                        color = when {
                            isUdhar -> RoseAccent
                            isAdvance -> EmeraldSecondary
                            else -> Color(0xFF94A3B8)
                        },
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = IndianCurrencyFormatter.formatIndianCurrency(balanceAmount, settings.currencySymbol),
                        color = when {
                            isUdhar -> RoseAccent
                            isAdvance -> EmeraldSecondary
                            else -> AmberAccent
                        },
                        fontWeight = FontWeight.Black,
                        fontSize = 28.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            // Quick Jama & Udhar Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { activeTxType = "JAMA" },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                ) {
                    Icon(Icons.Default.TrendingUp, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("GOT (जमा +)", fontWeight = FontWeight.Black, fontSize = 12.sp)
                }

                Button(
                    onClick = { activeTxType = "UDHAR" },
                    colors = ButtonDefaults.buttonColors(containerColor = RoseContainer),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                ) {
                    Icon(Icons.Default.TrendingDown, contentDescription = null, tint = RoseAccent, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("GAVE (उधार -)", color = RoseAccent, fontWeight = FontWeight.Black, fontSize = 12.sp)
                }
            }

            // Customer Transactions List
            Text(
                text = "TRANSACTION ENTRIES (${customerTransactions.size})",
                color = Color(0xFF94A3B8),
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (customerTransactions.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No transactions yet. Tap Got or Gave to add entry.", color = Color(0xFF64748B), fontSize = 12.sp)
                        }
                    }
                } else {
                    items(customerTransactions, key = { it.id }) { tx ->
                        val isJama = tx.type == "JAMA"
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Slate900, RoundedCornerShape(12.dp))
                                .border(1.dp, Slate800, RoundedCornerShape(12.dp))
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(
                                            if (isJama) EmeraldPrimaryDark else RoseContainer,
                                            RoundedCornerShape(8.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isJama) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                                        contentDescription = null,
                                        tint = if (isJama) EmeraldSecondary else RoseAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                Column {
                                    Text(
                                        text = if (isJama) "Got / Received (${tx.paymentMode})" else "Gave / Udhar (${tx.paymentMode})",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                    if (tx.remark.isNotBlank()) {
                                        Text(tx.remark, color = Color(0xFFCBD5E1), fontSize = 11.sp)
                                    }
                                    Text(
                                        IndianCurrencyFormatter.formatDateTime(tx.timestamp),
                                        color = Color(0xFF94A3B8),
                                        fontSize = 10.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = (if (isJama) "+ ₹" else "- ₹") + IndianCurrencyFormatter.formatIndianNumber(tx.amount),
                                    color = if (isJama) EmeraldSecondary else RoseAccent,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 14.sp,
                                    fontFamily = FontFamily.Monospace
                                )

                                IconButton(
                                    onClick = { onDeleteTransaction(tx, selectedCustomer) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFF64748B), modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    } else {
        // Main Khata Directory View
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .background(Slate950)
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(2.dp))
                // Ledger Overview Card
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Total You'll Get (Udhar)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(RoseContainer.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                            .border(1.dp, RoseAccent.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                            .padding(12.dp)
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.TrendingDown, contentDescription = null, tint = RoseAccent, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("You'll Get (उधार)", color = RoseAccent, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = IndianCurrencyFormatter.formatIndianCurrency(totalUdhar, settings.currencySymbol),
                                color = Color(0xFFFDA4AF),
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    // Total You'll Give (Advance Jama)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(EmeraldPrimaryDark.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                            .border(1.dp, EmeraldSecondary.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                            .padding(12.dp)
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.TrendingUp, contentDescription = null, tint = EmeraldSecondary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("You'll Give (जमा)", color = EmeraldSecondary, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = IndianCurrencyFormatter.formatIndianCurrency(totalJama, settings.currencySymbol),
                                color = Color(0xFFA7F3D0),
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }

            // Search Bar & Add Customer Button
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search customer...", color = Color(0xFF64748B), fontSize = 12.sp) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF94A3B8), modifier = Modifier.size(18.dp)) },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = EmeraldSecondary,
                            unfocusedBorderColor = Slate700
                        ),
                        singleLine = true
                    )

                    Button(
                        onClick = { showAddCustomerDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 12.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }

            // Customers List
            if (filteredCustomers.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (customers.isEmpty()) "No customers added yet.\nTap '+ Add' to start your digital Khata ledger." else "No matching customers found.",
                            color = Color(0xFF64748B),
                            fontSize = 12.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            } else {
                items(filteredCustomers, key = { it.id }) { cust ->
                    val isUdhar = cust.netBalance > 0
                    val isAdvance = cust.netBalance < 0
                    val balanceAmount = Math.abs(cust.netBalance)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Slate900, RoundedCornerShape(14.dp))
                            .border(1.dp, Slate800, RoundedCornerShape(14.dp))
                            .clickable { selectedCustomerId = cust.id }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(Slate800, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = cust.name.firstOrNull()?.uppercase() ?: "C",
                                    color = Color.White,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 16.sp
                                )
                            }

                            Column {
                                Text(cust.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                if (cust.mobile.isNotBlank()) {
                                    Text(cust.mobile, color = Color(0xFF94A3B8), fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                                }
                            }
                        }

                        // Net Balance Badge
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = IndianCurrencyFormatter.formatIndianCurrency(balanceAmount, settings.currencySymbol),
                                color = when {
                                    isUdhar -> RoseAccent
                                    isAdvance -> EmeraldSecondary
                                    else -> Color(0xFF94A3B8)
                                },
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = when {
                                    isUdhar -> "Due (Udhar)"
                                    isAdvance -> "Advance"
                                    else -> "Settled"
                                },
                                color = when {
                                    isUdhar -> Color(0xFFFDA4AF)
                                    isAdvance -> Color(0xFFA7F3D0)
                                    else -> Color(0xFF64748B)
                                },
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // Add Customer Dialog
    if (showAddCustomerDialog) {
        var newName by remember { mutableStateOf("") }
        var newMobile by remember { mutableStateOf("") }
        var newAddress by remember { mutableStateOf("") }

        Dialog(onDismissRequest = { showAddCustomerDialog = false }) {
            Surface(
                modifier = Modifier.fillMaxWidth(0.95f),
                shape = RoundedCornerShape(20.dp),
                color = Slate900
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("ADD NEW KHATA CUSTOMER", color = Color.White, fontWeight = FontWeight.Black, fontSize = 14.sp)

                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("Customer Name *", color = Color(0xFF94A3B8)) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = EmeraldSecondary,
                            unfocusedBorderColor = Slate700
                        ),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = newMobile,
                        onValueChange = { newMobile = it },
                        label = { Text("Mobile Number", color = Color(0xFF94A3B8)) },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = EmeraldSecondary,
                            unfocusedBorderColor = Slate700
                        ),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = newAddress,
                        onValueChange = { newAddress = it },
                        label = { Text("Address / City", color = Color(0xFF94A3B8)) },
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
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { showAddCustomerDialog = false },
                            colors = ButtonDefaults.buttonColors(containerColor = Slate800),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cancel")
                        }

                        Button(
                            onClick = {
                                if (newName.isNotBlank()) {
                                    val newCust = KhataCustomerEntity(
                                        id = UUID.randomUUID().toString(),
                                        name = newName.trim(),
                                        mobile = newMobile.trim(),
                                        address = newAddress.trim()
                                    )
                                    onAddCustomer(newCust)
                                    showAddCustomerDialog = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Save Customer", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // Add Got / Gave Transaction Dialog
    if (activeTxType != null && selectedCustomer != null) {
        var txAmount by remember { mutableStateOf("") }
        var txMode by remember { mutableStateOf("Cash") }
        var txRemark by remember { mutableStateOf("") }

        val isJama = activeTxType == "JAMA"

        Dialog(onDismissRequest = { activeTxType = null }) {
            Surface(
                modifier = Modifier.fillMaxWidth(0.95f),
                shape = RoundedCornerShape(20.dp),
                color = Slate900
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (isJama) "RECORD PAYMENT (JAMA +)" else "RECORD CREDIT (UDHAR -)",
                        color = if (isJama) EmeraldSecondary else RoseAccent,
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp
                    )

                    OutlinedTextField(
                        value = txAmount,
                        onValueChange = { if (it.all { c -> c.isDigit() || c == '.' }) txAmount = it },
                        label = { Text("Amount (₹) *", color = Color(0xFF94A3B8)) },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = if (isJama) EmeraldSecondary else RoseAccent,
                            unfocusedBorderColor = Slate700
                        ),
                        singleLine = true
                    )

                    // Payment Mode Pills
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Cash", "UPI", "Bank", "Other").forEach { mode ->
                            val isSel = txMode == mode
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(if (isSel) EmeraldPrimary else Slate800, RoundedCornerShape(8.dp))
                                    .clickable { txMode = mode }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = mode,
                                    color = if (isSel) Color.White else Color(0xFF94A3B8),
                                    fontSize = 11.sp,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = txRemark,
                        onValueChange = { txRemark = it },
                        label = { Text("Remark / Details (Optional)", color = Color(0xFF94A3B8)) },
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
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { activeTxType = null },
                            colors = ButtonDefaults.buttonColors(containerColor = Slate800),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cancel")
                        }

                        Button(
                            onClick = {
                                val amt = txAmount.toDoubleOrNull()
                                if (amt != null && amt > 0) {
                                    val newTx = KhataTransactionEntity(
                                        id = UUID.randomUUID().toString(),
                                        customerId = selectedCustomer.id,
                                        type = activeTxType!!,
                                        amount = amt,
                                        timestamp = System.currentTimeMillis(),
                                        remark = txRemark.trim(),
                                        paymentMode = txMode
                                    )
                                    onAddTransaction(newTx, selectedCustomer)
                                    activeTxType = null
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isJama) EmeraldPrimary else RoseAccent
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Save Entry", fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
        }
    }
}
