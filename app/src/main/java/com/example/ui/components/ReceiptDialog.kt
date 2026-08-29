package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.entities.BillingEntryEntity
import com.example.data.entities.CashCounterEntryEntity
import com.example.model.AppSettings
import com.example.model.BillingItem
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldPrimaryDark
import com.example.ui.theme.EmeraldSecondary
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate900
import com.example.ui.theme.Slate950
import com.example.utils.IndianCurrencyFormatter
import com.example.utils.NumberToWords
import com.example.utils.ShareHelper
import kotlinx.serialization.json.Json

@Composable
fun ReceiptDialog(
    counterEntry: CashCounterEntryEntity? = null,
    billingEntry: BillingEntryEntity? = null,
    counterQuantities: Map<Int, Int> = emptyMap(),
    settings: AppSettings,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var receiptFormat by remember { mutableStateOf("thermal") } // "thermal" or "a4"

    val isCounter = counterEntry != null
    val totalAmount = if (isCounter) counterEntry!!.finalTotal else (billingEntry?.grandTotal ?: 0.0)

    val receiptText = remember(counterEntry, billingEntry, counterQuantities, settings) {
        if (isCounter && counterEntry != null) {
            ShareHelper.generateCounterReceiptText(counterEntry, settings, counterQuantities)
        } else if (billingEntry != null) {
            ShareHelper.generateBillingReceiptText(billingEntry, settings)
        } else ""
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
            color = Slate900,
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                // Dialog Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(EmeraldPrimaryDark)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isCounter) "CASH MEMO RECEIPT" else "INVOICE / BILL RECEIPT",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp
                    )

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color.White
                        )
                    }
                }

                // Scrollable White Receipt Content (Simulating Real Thermal POS Sheet)
                Box(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White, RoundedCornerShape(12.dp))
                            .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(12.dp))
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Shop / Header
                        Text(
                            text = if (isCounter) settings.receiptHeader.uppercase() else settings.shopName.uppercase(),
                            color = Color(0xFF064E3B),
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "BY ${settings.ownerName}",
                            color = Color(0xFF475569),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = if (isCounter) "CASH DENOMINATION MEMO" else "RETAIL INVOICE",
                            color = Color(0xFF64748B),
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)
                        Spacer(modifier = Modifier.height(8.dp))

                        // Metadata Details
                        val timestamp = counterEntry?.timestamp ?: (billingEntry?.timestamp ?: System.currentTimeMillis())
                        val customerName = counterEntry?.customerName?.ifBlank { null } ?: billingEntry?.customerName?.ifBlank { null }
                        val mobile = counterEntry?.mobileNumber?.ifBlank { null } ?: billingEntry?.mobileNumber?.ifBlank { null }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Date & Time:", color = Color(0xFF64748B), fontSize = 11.sp)
                            Text(IndianCurrencyFormatter.formatDateTime(timestamp), color = Color(0xFF0F172A), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }

                        if (customerName != null) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Customer:", color = Color(0xFF64748B), fontSize = 11.sp)
                                Text(customerName, color = Color(0xFF0F172A), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                        }

                        if (mobile != null) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Mobile:", color = Color(0xFF64748B), fontSize = 11.sp)
                                Text(mobile, color = Color(0xFF0F172A), fontWeight = FontWeight.Bold, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)
                        Spacer(modifier = Modifier.height(8.dp))

                        // DENOMINATIONS TABLE (if Counter)
                        if (isCounter && counterEntry != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("DENOM", color = Color(0xFF64748B), fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                Text("QTY", color = Color(0xFF64748B), fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                Text("AMOUNT", color = Color(0xFF64748B), fontWeight = FontWeight.Bold, fontSize = 10.sp)
                            }
                            Spacer(modifier = Modifier.height(4.dp))

                            val sorted = counterQuantities.filter { it.value > 0 }.toList().sortedByDescending { it.first }
                            sorted.forEach { (denom, qty) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("₹$denom", color = Color(0xFF0F172A), fontWeight = FontWeight.Bold, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                                    Text("× $qty", color = Color(0xFF475569), fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                                    Text("₹${IndianCurrencyFormatter.formatIndianNumber((denom * qty).toDouble())}", color = Color(0xFF0F172A), fontWeight = FontWeight.Black, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                                }
                            }

                            if (sorted.isEmpty()) {
                                Text("(No notes recorded)", color = Color(0xFF94A3B8), fontSize = 11.sp, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)
                            Spacer(modifier = Modifier.height(6.dp))

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Total Notes:", color = Color(0xFF475569), fontSize = 12.sp)
                                Text("${counterEntry.totalNotes}", color = Color(0xFF0F172A), fontWeight = FontWeight.Bold, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                            }
                            if (counterEntry.otherPlus > 0) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Other Plus (+):", color = Color(0xFF047857), fontSize = 12.sp)
                                    Text("+₹${IndianCurrencyFormatter.formatIndianNumber(counterEntry.otherPlus)}", color = Color(0xFF047857), fontWeight = FontWeight.Bold, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                                }
                            }
                            if (counterEntry.otherMinus > 0) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Other Minus (-):", color = Color(0xFFE11D48), fontSize = 12.sp)
                                    Text("-₹${IndianCurrencyFormatter.formatIndianNumber(counterEntry.otherMinus)}", color = Color(0xFFE11D48), fontWeight = FontWeight.Bold, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                                }
                            }
                        }

                        // BILLING ITEMS (if Billing)
                        if (!isCounter && billingEntry != null) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("ITEM", color = Color(0xFF64748B), fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                Text("QTY×RATE", color = Color(0xFF64748B), fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                Text("TOTAL", color = Color(0xFF64748B), fontWeight = FontWeight.Bold, fontSize = 10.sp)
                            }
                            Spacer(modifier = Modifier.height(4.dp))

                            val json = Json { ignoreUnknownKeys = true; isLenient = true }
                            val items = try {
                                json.decodeFromString<List<BillingItem>>(billingEntry.itemsJson)
                            } catch (_: Exception) { emptyList() }

                            items.forEach { item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(item.name.ifBlank { "Item" }, color = Color(0xFF0F172A), fontWeight = FontWeight.Medium, fontSize = 11.sp, modifier = Modifier.weight(1f))
                                    Text("${item.quantity}×₹${item.rate}", color = Color(0xFF475569), fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                                    Text("₹${IndianCurrencyFormatter.formatIndianNumber(item.total)}", color = Color(0xFF0F172A), fontWeight = FontWeight.Bold, fontSize = 11.sp, fontFamily = FontFamily.Monospace, textAlign = TextAlign.End, modifier = Modifier.width(70.dp))
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)
                            Spacer(modifier = Modifier.height(6.dp))

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Subtotal:", color = Color(0xFF475569), fontSize = 11.sp)
                                Text("₹${IndianCurrencyFormatter.formatIndianNumber(billingEntry.subtotal)}", color = Color(0xFF0F172A), fontWeight = FontWeight.Bold, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                            }
                            if (billingEntry.discountAmount > 0) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Discount:", color = Color(0xFFE11D48), fontSize = 11.sp)
                                    Text("-₹${IndianCurrencyFormatter.formatIndianNumber(billingEntry.discountAmount)}", color = Color(0xFFE11D48), fontWeight = FontWeight.Bold, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                                }
                            }
                            if (billingEntry.taxAmount > 0) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Tax (${billingEntry.taxPercent}%):", color = Color(0xFF047857), fontSize = 11.sp)
                                    Text("+₹${IndianCurrencyFormatter.formatIndianNumber(billingEntry.taxAmount)}", color = Color(0xFF047857), fontWeight = FontWeight.Bold, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Grand Total Box
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFFEF3C7), RoundedCornerShape(8.dp))
                                .border(1.dp, Color(0xFFFDE68A), RoundedCornerShape(8.dp))
                                .padding(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("FINAL TOTAL:", color = Color(0xFF78350F), fontWeight = FontWeight.Black, fontSize = 13.sp)
                                Text(
                                    IndianCurrencyFormatter.formatIndianCurrency(totalAmount, settings.currencySymbol),
                                    color = Color(0xFF064E3B),
                                    fontWeight = FontWeight.Black,
                                    fontSize = 17.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Amount In Words
                        Text(
                            text = "In Words: ${NumberToWords.toWordsEnglish(totalAmount)}",
                            color = Color(0xFF475569),
                            fontSize = 10.sp,
                            textAlign = TextAlign.Center,
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                        )
                        Text(
                            text = "शब्दों में: ${NumberToWords.toWordsHindi(totalAmount)}",
                            color = Color(0xFF64748B),
                            fontSize = 10.sp,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)
                        Spacer(modifier = Modifier.height(8.dp))

                        // Footer note
                        Text(
                            text = settings.receiptFooter,
                            color = Color(0xFF0F172A),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center
                        )
                        if (settings.showInstagramOnReceipt) {
                            Text(
                                text = "Instagram: @${settings.instagramHandle}",
                                color = Color(0xFFBE185D),
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // Action Bar: Share WhatsApp / SMS & Copy
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Slate950)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            ShareHelper.shareText(context, receiptText, "Cash Receipt - ${settings.receiptHeader}")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(imageVector = Icons.Default.Share, contentDescription = "Share", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("SHARE RECEIPT", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    Button(
                        onClick = {
                            val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                            val clip = android.content.ClipData.newPlainText("Receipt", receiptText)
                            clipboard.setPrimaryClip(clip)
                            android.widget.Toast.makeText(context, "Receipt copied to clipboard!", android.widget.Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Slate800),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Copy", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("COPY TEXT", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
