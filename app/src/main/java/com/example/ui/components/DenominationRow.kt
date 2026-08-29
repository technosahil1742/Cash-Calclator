package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Denomination
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldSecondary
import com.example.ui.theme.RoseAccent
import com.example.ui.theme.RoseDark
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate850
import com.example.ui.theme.Slate900
import com.example.utils.IndianCurrencyFormatter

@Composable
fun DenominationRow(
    denomination: Denomination,
    quantity: Int,
    currencySymbol: String,
    onQuantityChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val subtotal = (denomination.value * quantity).toDouble()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Slate900, RoundedCornerShape(12.dp))
            .border(1.dp, Slate800, RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Indian Currency Note Badge (Tap to +1)
        Box(
            modifier = Modifier.clickable { onQuantityChange(quantity + 1) }
        ) {
            CurrencyNoteGraphic(value = denomination.value)
        }

        // Multiplier
        Text(
            text = "✕",
            color = Color(0xFF64748B),
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 2.dp)
        )

        // Stepper & Direct Input
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Minus Button
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(
                        if (quantity > 0) RoseDark.copy(alpha = 0.6f) else Slate800,
                        RoundedCornerShape(8.dp)
                    )
                    .border(
                        1.dp,
                        if (quantity > 0) RoseAccent.copy(alpha = 0.5f) else Slate700,
                        RoundedCornerShape(8.dp)
                    )
                    .clickable(enabled = quantity > 0) {
                        onQuantityChange((quantity - 1).coerceAtLeast(0))
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Remove,
                    contentDescription = "Decrease",
                    tint = if (quantity > 0) Color(0xFFFDA4AF) else Color(0xFF64748B),
                    modifier = Modifier.size(16.dp)
                )
            }

            // High-Contrast Quantity Input Box
            Box(
                modifier = Modifier
                    .width(64.dp)
                    .height(34.dp)
                    .background(Color.White, RoundedCornerShape(8.dp))
                    .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(8.dp))
                    .padding(horizontal = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                BasicTextField(
                    value = if (quantity == 0) "" else quantity.toString(),
                    onValueChange = { input ->
                        val clean = input.filter { it.isDigit() }
                        val num = clean.toIntOrNull() ?: 0
                        if (num <= 999999) {
                            onQuantityChange(num)
                        }
                    },
                    textStyle = TextStyle(
                        color = Slate900,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center,
                        fontFamily = FontFamily.Monospace
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    cursorBrush = SolidColor(EmeraldPrimary),
                    decorationBox = { innerTextField ->
                        if (quantity == 0) {
                            Text(
                                text = "0",
                                color = Color(0xFF94A3B8),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        innerTextField()
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Plus Button
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(EmeraldPrimary, RoundedCornerShape(8.dp))
                    .border(1.dp, EmeraldSecondary.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                    .clickable { onQuantityChange(quantity + 1) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Increase",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        // Equals
        Text(
            text = "=",
            color = Color(0xFF64748B),
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 2.dp)
        )

        // Subtotal Amount
        Box(
            modifier = Modifier.width(85.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            Text(
                text = IndianCurrencyFormatter.formatIndianCurrency(subtotal, currencySymbol),
                color = if (subtotal > 0) AmberAccent else Color(0xFF64748B),
                fontWeight = FontWeight.Black,
                fontSize = 13.sp,
                fontFamily = FontFamily.Monospace,
                maxLines = 1
            )
        }
    }
}
