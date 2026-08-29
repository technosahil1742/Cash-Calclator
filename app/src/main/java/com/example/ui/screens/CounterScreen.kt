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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ClearAll
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VolumeUp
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entities.CashCounterEntryEntity
import com.example.model.AppSettings
import com.example.model.Denomination
import com.example.ui.components.DenominationRow
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.AmberAccentDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldPrimaryDark
import com.example.ui.theme.EmeraldSecondary
import com.example.ui.theme.RoseAccent
import com.example.ui.theme.RoseDark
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
fun CounterScreen(
    denominations: List<Denomination>,
    quantities: Map<Int, Int>,
    otherPlus: Double,
    otherMinus: Double,
    customerName: String,
    mobileNumber: String,
    remark: String,
    settings: AppSettings,
    onQuantityChange: (Int, Int) -> Unit,
    onOtherPlusChange: (Double) -> Unit,
    onOtherMinusChange: (Double) -> Unit,
    onCustomerNameChange: (String) -> Unit,
    onMobileNumberChange: (String) -> Unit,
    onRemarkChange: (String) -> Unit,
    onReset: () -> Unit,
    onSaveEntry: (CashCounterEntryEntity) -> Unit,
    onOpenReceipt: (CashCounterEntryEntity) -> Unit,
    onSpeakTotal: () -> Unit,
    onOpenManageDenominations: () -> Unit,
    modifier: Modifier = Modifier
) {
    val enabledDenoms = remember(denominations) { denominations.filter { it.enabled } }

    val totalNotes = remember(quantities, enabledDenoms) {
        enabledDenoms.sumOf { quantities[it.value] ?: 0 }
    }

    val denomTotal = remember(quantities, enabledDenoms) {
        enabledDenoms.sumOf { (quantities[it.value] ?: 0) * it.value }.toDouble()
    }

    val finalTotal = (denomTotal + otherPlus - otherMinus).coerceAtLeast(0.0)

    var showCustomerInputs by remember { mutableStateOf(false) }

    fun buildCurrentEntity(): CashCounterEntryEntity {
        val quantitiesJson = Json.encodeToString(quantities)
        return CashCounterEntryEntity(
            id = UUID.randomUUID().toString(),
            timestamp = System.currentTimeMillis(),
            quantitiesJson = quantitiesJson,
            otherPlus = otherPlus,
            otherMinus = otherMinus,
            totalNotes = totalNotes,
            denominationTotal = denomTotal,
            finalTotal = finalTotal,
            customerName = customerName,
            mobileNumber = mobileNumber,
            remark = remark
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
            // Big Cash Header / Live Summary Card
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
                            text = "TOTAL CASH IN HAND",
                            color = Color(0xFFA7F3D0),
                            fontWeight = FontWeight.Black,
                            fontSize = 11.sp,
                            letterSpacing = 1.sp
                        )

                        // Notes Badge
                        Box(
                            modifier = Modifier
                                .background(EmeraldPrimaryDark, RoundedCornerShape(20.dp))
                                .border(1.dp, EmeraldSecondary.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                                .padding(horizontal = 10.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "$totalNotes Notes",
                                color = AmberAccent,
                                fontWeight = FontWeight.Black,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Big Amount in Gold
                    Text(
                        text = IndianCurrencyFormatter.formatIndianCurrency(finalTotal, settings.currencySymbol),
                        color = AmberAccent,
                        fontWeight = FontWeight.Black,
                        fontSize = 32.sp,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = (-0.5).sp
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // In Words (English & Hindi)
                    Text(
                        text = NumberToWords.toWordsEnglish(finalTotal),
                        color = Color(0xFFCBD5E1),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = NumberToWords.toWordsHindi(finalTotal),
                        color = Color(0xFF94A3B8),
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Action Toolbar (Customer Details toggle, Manage Notes, Reset)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(
                        onClick = { showCustomerInputs = !showCustomerInputs },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (showCustomerInputs) EmeraldPrimary else Slate850
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(14.dp), tint = if (showCustomerInputs) Color.White else Color(0xFFCBD5E1))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (showCustomerInputs) "Hide Details" else "+ Customer / Memo", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    IconButton(
                        onClick = onOpenManageDenominations,
                        modifier = Modifier
                            .size(34.dp)
                            .background(Slate850, RoundedCornerShape(10.dp))
                    ) {
                        Icon(Icons.Default.Tune, contentDescription = "Manage Notes", tint = Color(0xFF94A3B8), modifier = Modifier.size(16.dp))
                    }
                }

                Button(
                    onClick = onReset,
                    colors = ButtonDefaults.buttonColors(containerColor = RoseContainer),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.ClearAll, contentDescription = null, tint = RoseAccent, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Clear", color = RoseAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Optional Customer Inputs Box
        if (showCustomerInputs) {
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
                                value = customerName,
                                onValueChange = onCustomerNameChange,
                                label = { Text("Customer / Party Name", color = Color(0xFF94A3B8), fontSize = 11.sp) },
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
                                onValueChange = onMobileNumberChange,
                                label = { Text("Mobile Number", color = Color(0xFF94A3B8), fontSize = 11.sp) },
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

                        OutlinedTextField(
                            value = remark,
                            onValueChange = onRemarkChange,
                            label = { Text("Remark / Note (e.g. Morning Shift Cash)", color = Color(0xFF94A3B8), fontSize = 11.sp) },
                            modifier = Modifier.fillMaxWidth(),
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
        }

        // Active Denomination Rows
        items(enabledDenoms, key = { it.id }) { denom ->
            val qty = quantities[denom.value] ?: 0
            DenominationRow(
                denomination = denom,
                quantity = qty,
                currencySymbol = settings.currencySymbol,
                onQuantityChange = { newQty -> onQuantityChange(denom.value, newQty) }
            )
        }

        // Other Plus (+) and Other Minus (-) Row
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
                    Text(
                        text = "EXTRA ADJUSTMENTS (OTHER CASH)",
                        color = Color(0xFF94A3B8),
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Other Plus (+)
                        OutlinedTextField(
                            value = if (otherPlus == 0.0) "" else otherPlus.toLong().toString(),
                            onValueChange = { input ->
                                val clean = input.filter { it.isDigit() }
                                onOtherPlusChange(clean.toDoubleOrNull() ?: 0.0)
                            },
                            label = { Text("Other Plus (+)", color = EmeraldSecondary, fontSize = 11.sp) },
                            leadingIcon = { Icon(Icons.Default.Add, contentDescription = null, tint = EmeraldSecondary, modifier = Modifier.size(16.dp)) },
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

                        // Other Minus (-)
                        OutlinedTextField(
                            value = if (otherMinus == 0.0) "" else otherMinus.toLong().toString(),
                            onValueChange = { input ->
                                val clean = input.filter { it.isDigit() }
                                onOtherMinusChange(clean.toDoubleOrNull() ?: 0.0)
                            },
                            label = { Text("Other Minus (-)", color = RoseAccent, fontSize = 11.sp) },
                            leadingIcon = { Icon(Icons.Default.Remove, contentDescription = null, tint = RoseAccent, modifier = Modifier.size(16.dp)) },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color(0xFFFDA4AF),
                                unfocusedTextColor = Color(0xFFFDA4AF),
                                focusedBorderColor = RoseAccent,
                                unfocusedBorderColor = Slate700
                            ),
                            singleLine = true
                        )
                    }
                }
            }
        }

        // Big Action Buttons: SAVE RECORD & GENERATE RECEIPT
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        val entity = buildCurrentEntity()
                        onSaveEntry(entity)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Slate800),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(Icons.Default.BookmarkBorder, contentDescription = null, tint = EmeraldSecondary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("SAVE RECORD", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                }

                Button(
                    onClick = {
                        val entity = buildCurrentEntity()
                        onOpenReceipt(entity)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(Icons.Default.Receipt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("RECEIPT & SHARE", fontWeight = FontWeight.Black, fontSize = 12.sp)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
