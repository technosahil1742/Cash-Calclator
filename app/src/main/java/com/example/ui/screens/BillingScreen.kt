package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ClearAll
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entities.BillingEntryEntity
import com.example.model.AppSettings
import com.example.model.BillingItem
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
import com.example.utils.NumberToWords
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID

@Composable
fun BillingScreen(
    settings: AppSettings,
    onSaveBill: (BillingEntryEntity) -> Unit,
    onOpenReceipt: (BillingEntryEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var billNumber by remember { mutableStateOf("BILL-${(1000..9999).random()}") }
    var customerName by remember { mutableStateOf("") }
    var mobileNumber by remember { mutableStateOf("") }

    var items by remember {
        mutableStateOf(
            listOf(
                BillingItem(id = UUID.randomUUID().toString(), name = "", quantity = 1.0, rate = 0.0, total = 0.0)
            )
        )
    }

    var overallDiscountPercent by remember { mutableStateOf(0.0) }
    var taxPercent by remember { mutableStateOf(0.0) }
    var paidAmount by remember { mutableStateOf(0.0) }
    var notes by remember { mutableStateOf("") }

    fun updateItem(index: Int, newItem: BillingItem) {
        val baseAmt = newItem.quantity * newItem.rate
        val discAmt = baseAmt * (newItem.discountPercent / 100.0)
        val computedTotal = (baseAmt - discAmt).coerceAtLeast(0.0)
        val finalized = newItem.copy(total = computedTotal)

        val updated = items.toMutableList()
        updated[index] = finalized
        items = updated
    }

    fun addItem() {
        items = items + BillingItem(id = UUID.randomUUID().toString(), name = "", quantity = 1.0, rate = 0.0, total = 0.0)
    }

    fun removeItem(index: Int) {
        if (items.size > 1) {
            val updated = items.toMutableList()
            updated.removeAt(index)
            items = updated
        }
    }

    fun resetBill() {
        billNumber = "BILL-${(1000..9999).random()}"
        customerName = ""
        mobileNumber = ""
        overallDiscountPercent = 0.0
        taxPercent = 0.0
        paidAmount = 0.0
        notes = ""
        items = listOf(BillingItem(id = UUID.randomUUID().toString(), name = "", quantity = 1.0, rate = 0.0, total = 0.0))
    }

    val subtotal = remember(items) { items.sumOf { it.total } }
    val discountAmount = subtotal * (overallDiscountPercent / 100.0)
    val afterDiscount = (subtotal - discountAmount).coerceAtLeast(0.0)
    val taxAmount = afterDiscount * (taxPercent / 100.0)
    val grandTotal = afterDiscount + taxAmount
    val balanceAmount = (grandTotal - paidAmount).coerceAtLeast(0.0)

    fun buildBillingEntity(): BillingEntryEntity {
        val itemsJson = Json.encodeToString(items)
        return BillingEntryEntity(
            id = UUID.randomUUID().toString(),
            billNumber = billNumber,
            timestamp = System.currentTimeMillis(),
            customerName = customerName,
            mobileNumber = mobileNumber,
            itemsJson = itemsJson,
            subtotal = subtotal,
            discountPercent = overallDiscountPercent,
            discountAmount = discountAmount,
            taxPercent = taxPercent,
            taxAmount = taxAmount,
            grandTotal = grandTotal,
            paidAmount = paidAmount,
            balanceAmount = balanceAmount,
            notes = notes
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Slate950)
            .padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(4.dp))
            // Grand Total Header Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.2.dp, EmeraldSecondary.copy(alpha = 0.4f), RoundedCornerShape(18.dp)),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Slate900)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "BILL GRAND TOTAL",
                            color = Color(0xFFA7F3D0),
                            fontWeight = FontWeight.Black,
                            fontSize = 11.sp,
                            letterSpacing = 1.sp
                        )

                        Text(
                            text = billNumber,
                            color = AmberAccent,
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = IndianCurrencyFormatter.formatIndianCurrency(grandTotal, settings.currencySymbol),
                        color = AmberAccent,
                        fontWeight = FontWeight.Black,
                        fontSize = 30.sp,
                        fontFamily = FontFamily.Monospace
                    )

                    Text(
                        text = NumberToWords.toWordsEnglish(grandTotal),
                        color = Color(0xFFCBD5E1),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }

        // Customer Details Row
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Slate900)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = customerName,
                        onValueChange = { customerName = it },
                        label = { Text("Customer Name", color = Color(0xFF94A3B8), fontSize = 11.sp) },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = EmeraldSecondary,
                            unfocusedBorderColor = Slate700
                        ),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = mobileNumber,
                        onValueChange = { mobileNumber = it },
                        label = { Text("Mobile No.", color = Color(0xFF94A3B8), fontSize = 11.sp) },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = EmeraldSecondary,
                            unfocusedBorderColor = Slate700
                        ),
                        singleLine = true
                    )
                }
            }
        }

        // Billing Items Title & Add Action
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ITEMS LIST (${items.size})",
                    color = Color(0xFF94A3B8),
                    fontWeight = FontWeight.Black,
                    fontSize = 11.sp
                )

                Button(
                    onClick = { addItem() },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Item", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Items List
        itemsIndexed(items) { index, item ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Slate900)
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        OutlinedTextField(
                            value = item.name,
                            onValueChange = { updateItem(index, item.copy(name = it)) },
                            placeholder = { Text("Item ${index + 1} Name / Description", color = Color(0xFF64748B), fontSize = 11.sp) },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = EmeraldSecondary,
                                unfocusedBorderColor = Slate700
                            ),
                            singleLine = true
                        )

                        if (items.size > 1) {
                            IconButton(
                                onClick = { removeItem(index) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = RoseAccent, modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Qty
                        OutlinedTextField(
                            value = if (item.quantity == 0.0) "" else item.quantity.toString(),
                            onValueChange = { input ->
                                updateItem(index, item.copy(quantity = input.toDoubleOrNull() ?: 0.0))
                            },
                            label = { Text("Qty", color = Color(0xFF94A3B8), fontSize = 9.sp) },
                            modifier = Modifier.weight(0.8f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = EmeraldSecondary,
                                unfocusedBorderColor = Slate700
                            ),
                            singleLine = true
                        )

                        // Rate
                        OutlinedTextField(
                            value = if (item.rate == 0.0) "" else item.rate.toString(),
                            onValueChange = { input ->
                                updateItem(index, item.copy(rate = input.toDoubleOrNull() ?: 0.0))
                            },
                            label = { Text("Rate (₹)", color = Color(0xFF94A3B8), fontSize = 9.sp) },
                            modifier = Modifier.weight(1.2f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = EmeraldSecondary,
                                unfocusedBorderColor = Slate700
                            ),
                            singleLine = true
                        )

                        // Disc %
                        OutlinedTextField(
                            value = if (item.discountPercent == 0.0) "" else item.discountPercent.toString(),
                            onValueChange = { input ->
                                updateItem(index, item.copy(discountPercent = input.toDoubleOrNull() ?: 0.0))
                            },
                            label = { Text("Disc %", color = Color(0xFF94A3B8), fontSize = 9.sp) },
                            modifier = Modifier.weight(0.9f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = EmeraldSecondary,
                                unfocusedBorderColor = Slate700
                            ),
                            singleLine = true
                        )

                        // Item Total
                        Box(
                            modifier = Modifier
                                .weight(1.3f)
                                .height(50.dp)
                                .background(Slate850, RoundedCornerShape(8.dp))
                                .border(1.dp, Slate700, RoundedCornerShape(8.dp))
                                .padding(horizontal = 6.dp),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            Text(
                                text = "₹${IndianCurrencyFormatter.formatIndianNumber(item.total)}",
                                color = AmberAccent,
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }

        // Taxes & Paid Calculation Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Slate900)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = if (overallDiscountPercent == 0.0) "" else overallDiscountPercent.toString(),
                            onValueChange = { overallDiscountPercent = it.toDoubleOrNull() ?: 0.0 },
                            label = { Text("Bill Discount %", color = Color(0xFF94A3B8), fontSize = 10.sp) },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = EmeraldSecondary,
                                unfocusedBorderColor = Slate700
                            ),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = if (taxPercent == 0.0) "" else taxPercent.toString(),
                            onValueChange = { taxPercent = it.toDoubleOrNull() ?: 0.0 },
                            label = { Text("GST / Tax %", color = Color(0xFF94A3B8), fontSize = 10.sp) },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = EmeraldSecondary,
                                unfocusedBorderColor = Slate700
                            ),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = if (paidAmount == 0.0) "" else paidAmount.toString(),
                            onValueChange = { paidAmount = it.toDoubleOrNull() ?: 0.0 },
                            label = { Text("Paid Cash", color = EmeraldSecondary, fontSize = 10.sp) },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color(0xFFA7F3D0),
                                unfocusedTextColor = Color(0xFFA7F3D0),
                                focusedBorderColor = EmeraldSecondary,
                                unfocusedBorderColor = Slate700
                            ),
                            singleLine = true
                        )
                    }

                    if (balanceAmount > 0) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("BALANCE REMAINING DUE:", color = RoseAccent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(
                                "₹${IndianCurrencyFormatter.formatIndianNumber(balanceAmount)}",
                                color = RoseAccent,
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }

        // Action Buttons: Save Bill, Receipt & Share, Clear
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { resetBill() },
                    colors = ButtonDefaults.buttonColors(containerColor = Slate850),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Default.ClearAll, contentDescription = null, tint = Color(0xFF94A3B8), modifier = Modifier.size(16.dp))
                }

                Button(
                    onClick = {
                        val entity = buildBillingEntity()
                        onSaveBill(entity)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Slate800),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(Icons.Default.BookmarkBorder, contentDescription = null, tint = EmeraldSecondary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("SAVE BILL", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color.White)
                }

                Button(
                    onClick = {
                        val entity = buildBillingEntity()
                        onOpenReceipt(entity)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1.2f)
                        .height(48.dp)
                ) {
                    Icon(Icons.Default.Receipt, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("RECEIPT & SHARE", fontWeight = FontWeight.Black, fontSize = 11.sp)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
