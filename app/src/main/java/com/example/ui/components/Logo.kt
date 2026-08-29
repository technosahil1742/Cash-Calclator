package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldSecondary
import com.example.ui.theme.TealDark

@Composable
fun Logo(
    modifier: Modifier = Modifier,
    showSubtitle: Boolean = true,
    isLarge: Boolean = false
) {
    val iconSize = if (isLarge) 52.dp else 40.dp
    val titleSize = if (isLarge) 18.sp else 15.sp

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Geometric Note + Rupee Icon Box
        Box(
            modifier = Modifier
                .size(iconSize)
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(EmeraldSecondary, EmeraldPrimary, TealDark)
                    ),
                    shape = RoundedCornerShape(12.dp)
                )
                .border(1.dp, EmeraldSecondary.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "₹",
                color = AmberAccent,
                fontWeight = FontWeight.Black,
                fontSize = if (isLarge) 24.sp else 18.sp
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column {
            Text(
                text = "CASH CALCULATOR",
                color = Color.White,
                fontWeight = FontWeight.Black,
                fontSize = titleSize,
                letterSpacing = (-0.3).sp
            )
            if (showSubtitle) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "BY ",
                        color = Color(0xFFA7F3D0),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.sp
                    )
                    Box(
                        modifier = Modifier
                            .background(
                                color = AmberAccent.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(4.dp)
                            )
                            .border(0.8.dp, AmberAccent.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = "SAHIL",
                            color = AmberAccent,
                            fontWeight = FontWeight.Black,
                            fontSize = 9.sp
                        )
                    }
                }
            }
        }
    }
}
