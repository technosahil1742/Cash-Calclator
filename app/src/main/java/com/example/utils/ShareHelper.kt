package com.example.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.data.entities.BillingEntryEntity
import com.example.data.entities.CashCounterEntryEntity
import com.example.data.entities.KhataCustomerEntity
import com.example.data.entities.KhataTransactionEntity
import com.example.model.AppSettings
import com.example.model.BillingItem
import kotlinx.serialization.json.Json

object ShareHelper {
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    fun generateCounterReceiptText(
        entry: CashCounterEntryEntity,
        settings: AppSettings,
        quantitiesMap: Map<Int, Int>
    ): String {
        val header = "==============================\n   ${settings.receiptHeader.uppercase()}\n       BY ${settings.ownerName}\n==============================\n"
        val sub = "Date: ${IndianCurrencyFormatter.formatDateTime(entry.timestamp)}\n" +
                (if (entry.customerName.isNotBlank()) "Customer: ${entry.customerName}\n" else "") +
                (if (entry.mobileNumber.isNotBlank()) "Mobile: ${entry.mobileNumber}\n" else "") +
                "------------------------------\nDENOMINATION BREAKDOWN:\n------------------------------\n"

        val sorted = quantitiesMap.filter { it.value > 0 }.toList().sortedByDescending { it.first }
        var breakdown = ""
        sorted.forEach { (denom, qty) ->
            val amt = denom * qty
            breakdown += "₹${denom.toString().padEnd(5)} × ${qty.toString().padStart(4)} = ₹${IndianCurrencyFormatter.formatIndianNumber(amt.toDouble())}\n"
        }

        if (sorted.isEmpty()) {
            breakdown += "(No notes entered)\n"
        }

        var totals = "------------------------------\nTOTAL NOTES : ${entry.totalNotes}\nNOTES TOTAL : ${IndianCurrencyFormatter.formatIndianCurrency(entry.denominationTotal, settings.currencySymbol)}\n"
        if (entry.otherPlus > 0) {
            totals += "OTHER (+)   : ${IndianCurrencyFormatter.formatIndianCurrency(entry.otherPlus, settings.currencySymbol)}\n"
        }
        if (entry.otherMinus > 0) {
            totals += "OTHER (-)   : ${IndianCurrencyFormatter.formatIndianCurrency(entry.otherMinus, settings.currencySymbol)}\n"
        }
        totals += "------------------------------\nFINAL CASH  : ${IndianCurrencyFormatter.formatIndianCurrency(entry.finalTotal, settings.currencySymbol)}\n==============================\n"

        val words = "In Words: ${NumberToWords.toWordsEnglish(entry.finalTotal)}\nशब्दों में: ${NumberToWords.toWordsHindi(entry.finalTotal)}\n"
        val footer = "\n${settings.receiptFooter}\nInstagram: @${settings.instagramHandle}\n=============================="

        return header + sub + breakdown + totals + words + footer
    }

    fun generateBillingReceiptText(
        bill: BillingEntryEntity,
        settings: AppSettings
    ): String {
        var text = "==============================\n   ${settings.shopName.uppercase()}\n      INVOICE / CASH MEMO\n==============================\n"
        text += "Bill No: ${bill.billNumber}\nDate: ${IndianCurrencyFormatter.formatDateTime(bill.timestamp)}\n"
        if (bill.customerName.isNotBlank()) text += "Customer: ${bill.customerName}\n"
        if (bill.mobileNumber.isNotBlank()) text += "Mobile: ${bill.mobileNumber}\n"
        text += "------------------------------\nITEMS:\n"

        try {
            val items = json.decodeFromString<List<BillingItem>>(bill.itemsJson)
            items.forEachIndexed { idx, item ->
                text += "${idx + 1}. ${item.name.ifBlank { "Item ${idx + 1}" }}\n   ${item.quantity} × ₹${item.rate} = ₹${IndianCurrencyFormatter.formatIndianNumber(item.total)}\n"
            }
        } catch (_: Exception) {}

        text += "------------------------------\nSubtotal   : ${IndianCurrencyFormatter.formatIndianCurrency(bill.subtotal, settings.currencySymbol)}\n"
        if (bill.discountAmount > 0) {
            text += "Discount   : -${IndianCurrencyFormatter.formatIndianCurrency(bill.discountAmount, settings.currencySymbol)}\n"
        }
        if (bill.taxAmount > 0) {
            text += "Tax (${bill.taxPercent}%) : +${IndianCurrencyFormatter.formatIndianCurrency(bill.taxAmount, settings.currencySymbol)}\n"
        }
        text += "==============================\nGRAND TOTAL: ${IndianCurrencyFormatter.formatIndianCurrency(bill.grandTotal, settings.currencySymbol)}\nPAID AMOUNT: ${IndianCurrencyFormatter.formatIndianCurrency(bill.paidAmount, settings.currencySymbol)}\n"
        if (bill.balanceAmount > 0) {
            text += "BALANCE DUE: ${IndianCurrencyFormatter.formatIndianCurrency(bill.balanceAmount, settings.currencySymbol)}\n"
        }
        text += "==============================\nIn Words: ${NumberToWords.toWordsEnglish(bill.grandTotal)}\n\n${settings.receiptFooter}\nContact/Instagram: @${settings.instagramHandle}\n=============================="
        return text
    }

    fun generateKhataStatementText(
        customer: KhataCustomerEntity,
        transactions: List<KhataTransactionEntity>,
        settings: AppSettings
    ): String {
        var text = "==============================\n   KHATA STATEMENT\n   ${settings.shopName.uppercase()}\n==============================\n"
        text += "Customer: ${customer.name}\n"
        if (customer.mobile.isNotBlank()) text += "Mobile: ${customer.mobile}\n"
        text += "Date: ${IndianCurrencyFormatter.formatDateTime(System.currentTimeMillis())}\n"
        text += "------------------------------\nRECENT TRANSACTIONS:\n"

        transactions.take(10).forEach { tx ->
            val sign = if (tx.type == "UDHAR") "[-] Gave" else "[+] Got"
            text += "${IndianCurrencyFormatter.formatDateOnly(tx.timestamp)}: $sign ₹${IndianCurrencyFormatter.formatIndianNumber(tx.amount)} (${tx.paymentMode})\n"
            if (tx.remark.isNotBlank()) text += "   Note: ${tx.remark}\n"
        }

        text += "==============================\n"
        if (customer.netBalance > 0) {
            text += "NET BALANCE DUE (You'll Pay): ${IndianCurrencyFormatter.formatIndianCurrency(customer.netBalance, settings.currencySymbol)}\n"
        } else if (customer.netBalance < 0) {
            text += "NET ADVANCE (You'll Get): ${IndianCurrencyFormatter.formatIndianCurrency(Math.abs(customer.netBalance), settings.currencySymbol)}\n"
        } else {
            text += "ACCOUNT IS FULLY SETTLED (₹0)\n"
        }
        text += "==============================\n${settings.receiptFooter}\nBrand: SAHIL (@${settings.instagramHandle})"
        return text
    }

    fun shareText(context: Context, text: String, subject: String = "Cash Receipt") {
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, text)
            putExtra(Intent.EXTRA_SUBJECT, subject)
            type = "text/plain"
        }
        val shareIntent = Intent.createChooser(sendIntent, "Share Receipt via")
        context.startActivity(shareIntent)
    }

    fun openInstagram(context: Context, handle: String) {
        val cleanHandle = handle.replace("@", "").trim()
        val uri = Uri.parse("https://instagram.com/$cleanHandle")
        val intent = Intent(Intent.ACTION_VIEW, uri)
        try {
            context.startActivity(intent)
        } catch (_: Exception) {}
    }
}
