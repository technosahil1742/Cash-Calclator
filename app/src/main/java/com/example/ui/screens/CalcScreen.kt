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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppSettings
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.AmberAccentDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldSecondary
import com.example.ui.theme.RoseAccent
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate850
import com.example.ui.theme.Slate900
import com.example.ui.theme.Slate950
import com.example.utils.IndianCurrencyFormatter
import com.example.utils.NumberToWords

@Composable
fun CalcScreen(
    settings: AppSettings,
    modifier: Modifier = Modifier
) {
    var displayValue by remember { mutableStateOf("0") }
    var expression by remember { mutableStateOf("") }
    var lastOp by remember { mutableStateOf<String?>(null) }
    var prevNumber by remember { mutableStateOf<Double?>(null) }
    var shouldResetInput by remember { mutableStateOf(false) }

    fun currentNum(): Double = displayValue.toDoubleOrNull() ?: 0.0

    fun calculate(a: Double, b: Double, op: String): Double {
        return when (op) {
            "+" -> a + b
            "-" -> a - b
            "×", "*" -> a * b
            "÷", "/" -> if (b != 0.0) a / b else 0.0
            "%" -> (a * b) / 100.0
            else -> b
        }
    }

    fun onDigit(d: String) {
        if (shouldResetInput || displayValue == "0") {
            displayValue = d
            shouldResetInput = false
        } else {
            if (displayValue.length < 12) {
                displayValue += d
            }
        }
    }

    fun onDecimal() {
        if (shouldResetInput) {
            displayValue = "0."
            shouldResetInput = false
        } else if (!displayValue.contains(".")) {
            displayValue += "."
        }
    }

    fun onOperation(op: String) {
        val curr = currentNum()
        if (prevNumber == null) {
            prevNumber = curr
            expression = "${IndianCurrencyFormatter.formatIndianNumber(curr)} $op"
        } else if (lastOp != null) {
            val res = calculate(prevNumber!!, curr, lastOp!!)
            prevNumber = res
            displayValue = IndianCurrencyFormatter.formatIndianNumber(res)
            expression = "${IndianCurrencyFormatter.formatIndianNumber(res)} $op"
        }
        lastOp = op
        shouldResetInput = true
    }

    fun onEquals() {
        if (prevNumber != null && lastOp != null) {
            val curr = currentNum()
            val res = calculate(prevNumber!!, curr, lastOp!!)
            expression = "${IndianCurrencyFormatter.formatIndianNumber(prevNumber!!)} $lastOp ${IndianCurrencyFormatter.formatIndianNumber(curr)} ="
            displayValue = IndianCurrencyFormatter.formatIndianNumber(res)
            prevNumber = null
            lastOp = null
            shouldResetInput = true
        }
    }

    fun onClear() {
        displayValue = "0"
        expression = ""
        prevNumber = null
        lastOp = null
        shouldResetInput = false
    }

    fun onBackspace() {
        if (!shouldResetInput && displayValue.length > 1 && displayValue != "0") {
            displayValue = displayValue.dropLast(1)
        } else {
            displayValue = "0"
        }
    }

    // Commercial Multipliers
    fun applyGst(percent: Double, isReverse: Boolean = false) {
        val num = currentNum()
        val calculated = if (isReverse) {
            num / (1.0 + percent / 100.0)
        } else {
            num + (num * percent / 100.0)
        }
        displayValue = IndianCurrencyFormatter.formatIndianNumber(calculated)
        expression = if (isReverse) "₹$num - $percent% GST" else "₹$num + $percent% GST"
        shouldResetInput = true
    }

    fun applyMultiplier(factor: Double, label: String) {
        val num = currentNum()
        val multiplied = num * factor
        displayValue = IndianCurrencyFormatter.formatIndianNumber(multiplied)
        expression = "₹$num × $label"
        shouldResetInput = true
    }

    val currentNumericAmount = currentNum()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Slate950)
            .padding(horizontal = 12.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Spacer(modifier = Modifier.height(2.dp))

        // Display Card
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
                horizontalAlignment = Alignment.End
            ) {
                // Expression history
                Text(
                    text = expression.ifBlank { " " },
                    color = Color(0xFF94A3B8),
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Big Result
                Text(
                    text = displayValue,
                    color = AmberAccent,
                    fontWeight = FontWeight.Black,
                    fontSize = 32.sp,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    letterSpacing = (-0.5).sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Words
                Text(
                    text = NumberToWords.toWordsEnglish(currentNumericAmount),
                    color = Color(0xFFCBD5E1),
                    fontSize = 10.sp,
                    maxLines = 1,
                    textAlign = TextAlign.End
                )
            }
        }

        // Quick GST Tax Bar
        Text(
            text = "QUICK GST / TAX ADDER",
            color = Color(0xFF94A3B8),
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf(
                "+5% GST" to 5.0,
                "+12% GST" to 12.0,
                "+18% GST" to 18.0,
                "+28% GST" to 28.0,
                "-GST" to -18.0
            ).forEach { (label, rate) ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(EmeraldPrimaryDark.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                        .border(1.dp, EmeraldSecondary.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                        .clickable {
                            if (rate < 0) applyGst(18.0, isReverse = true)
                            else applyGst(rate)
                        }
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = Color(0xFFA7F3D0),
                        fontWeight = FontWeight.Black,
                        fontSize = 10.sp
                    )
                }
            }
        }

        // Indian Denomination Multipliers (1K, 10K, 1 Lakh, 1 Cr)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf(
                "×1 Thousand" to (1000.0 to "1K"),
                "×10 Thousand" to (10000.0 to "10K"),
                "×1 Lakh" to (100000.0 to "1L"),
                "×1 Crore" to (10000000.0 to "1Cr")
            ).forEach { (name, pair) ->
                val (factor, label) = pair
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(Slate850, RoundedCornerShape(8.dp))
                        .border(1.dp, Slate700, RoundedCornerShape(8.dp))
                        .clickable { applyMultiplier(factor, label) }
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = AmberAccent,
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Main Standard Keypad Grid
        val buttonRows = listOf(
            listOf("C", "%", "÷", "DEL"),
            listOf("7", "8", "9", "×"),
            listOf("4", "5", "6", "-"),
            listOf("1", "2", "3", "+"),
            listOf("00", "0", ".", "=")
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            buttonRows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    row.forEach { btn ->
                        val isOp = btn in listOf("÷", "×", "-", "+", "%")
                        val isEq = btn == "="
                        val isClear = btn == "C"
                        val isDel = btn == "DEL"

                        val btnBg = when {
                            isEq -> AmberAccentDark
                            isOp -> EmeraldPrimary
                            isClear || isDel -> Slate800
                            else -> Slate900
                        }

                        val btnTextCol = when {
                            isEq -> Color.White
                            isOp -> Color.White
                            isClear -> RoseAccent
                            else -> Color.White
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .background(btnBg, RoundedCornerShape(14.dp))
                                .border(
                                    1.dp,
                                    if (isOp || isEq) EmeraldSecondary.copy(alpha = 0.4f) else Slate800,
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable {
                                    when (btn) {
                                        "C" -> onClear()
                                        "DEL" -> onBackspace()
                                        "=" -> onEquals()
                                        "+", "-", "×", "÷", "%" -> onOperation(btn)
                                        "." -> onDecimal()
                                        "00" -> {
                                            if (displayValue != "0" && !shouldResetInput) {
                                                displayValue += "00"
                                            }
                                        }
                                        else -> onDigit(btn)
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isDel) {
                                Icon(Icons.Default.Backspace, contentDescription = "Delete", tint = RoseAccent, modifier = Modifier.size(20.dp))
                            } else {
                                Text(
                                    text = btn,
                                    color = btnTextCol,
                                    fontWeight = FontWeight.Black,
                                    fontSize = if (isOp || isEq) 20.sp else 18.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}
