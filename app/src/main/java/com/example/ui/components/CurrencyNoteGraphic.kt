package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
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
import com.example.ui.theme.AmberAccentLight

data class NoteVisualConfig(
    val bgColors: List<Color>,
    val borderColor: Color,
    val hindiText: String,
    val motif: String
)

fun getNoteVisualConfig(value: Int): NoteVisualConfig {
    return when (value) {
        2000 -> NoteVisualConfig(
            listOf(Color(0xFFBE185D), Color(0xFFDB2777), Color(0xFF9D174D)),
            Color(0xFFF472B6),
            "दो हज़ार रुपये",
            "MANGALYAAN"
        )
        500 -> NoteVisualConfig(
            listOf(Color(0xFF475569), Color(0xFF64748B), Color(0xFF334155)),
            Color(0xFF94A3B8),
            "पाँच सौ रुपये",
            "RED FORT"
        )
        200 -> NoteVisualConfig(
            listOf(Color(0xFFC2410C), Color(0xFFEA580C), Color(0xFFD97706)),
            Color(0xFFFDBA74),
            "दो सौ रुपये",
            "SANCHI STUPA"
        )
        100 -> NoteVisualConfig(
            listOf(Color(0xFF4338CA), Color(0xFF6366F1), Color(0xFF7C3AED)),
            Color(0xFFC7D2FE),
            "एक सौ रुपये",
            "RANI KI VAV"
        )
        50 -> NoteVisualConfig(
            listOf(Color(0xFF0891B2), Color(0xFF06B6D4), Color(0xFF0E7490)),
            Color(0xFFA5F3FC),
            "पचास रुपये",
            "HAMPI"
        )
        20 -> NoteVisualConfig(
            listOf(Color(0xFF65A30D), Color(0xFF84CC16), Color(0xFF4D7C0F)),
            Color(0xFFBEF264),
            "बीस रुपये",
            "ELLORA"
        )
        10 -> NoteVisualConfig(
            listOf(Color(0xFF78350F), Color(0xFF92400E), Color(0xFF451A03)),
            Color(0xFFFDE68A),
            "दस रुपये",
            "SUN TEMPLE"
        )
        5 -> NoteVisualConfig(
            listOf(Color(0xFF065F46), Color(0xFF047857), Color(0xFF064E3B)),
            Color(0xFF6EE7B7),
            "पाँच रुपये",
            "TRACTOR"
        )
        2 -> NoteVisualConfig(
            listOf(Color(0xFF9F1239), Color(0xFF881337), Color(0xFF4C0519)),
            Color(0xFFFDA4AF),
            "दो रुपये",
            "TIGER"
        )
        1 -> NoteVisualConfig(
            listOf(Color(0xFF1E3A8A), Color(0xFF1D4ED8), Color(0xFF1E40AF)),
            Color(0xFF93C5FD),
            "एक रुपया",
            "INDIA"
        )
        else -> NoteVisualConfig(
            listOf(Color(0xFF334155), Color(0xFF475569), Color(0xFF1E293B)),
            Color(0xFF94A3B8),
            "$value रुपये",
            "COIN/NOTE"
        )
    }
}

@Composable
fun CurrencyNoteGraphic(
    value: Int,
    modifier: Modifier = Modifier,
    isSmallBadge: Boolean = false
) {
    val cfg = getNoteVisualConfig(value)

    if (isSmallBadge) {
        Box(
            modifier = modifier
                .background(Brush.horizontalGradient(cfg.bgColors), RoundedCornerShape(6.dp))
                .border(1.dp, cfg.borderColor, RoundedCornerShape(6.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "₹$value",
                color = Color.White,
                fontWeight = FontWeight.Black,
                fontSize = 11.sp
            )
        }
        return
    }

    // Realistic Indian Mini Note Graphic (for Denomination Row)
    Box(
        modifier = modifier
            .width(82.dp)
            .height(38.dp)
            .background(
                brush = Brush.linearGradient(cfg.bgColors),
                shape = RoundedCornerShape(6.dp)
            )
            .border(1.dp, cfg.borderColor.copy(alpha = 0.8f), RoundedCornerShape(6.dp))
            .padding(horizontal = 4.dp, vertical = 2.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top RBI Header
            Row(
                modifier = Modifier.fillMaxSize().weight(1f),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "रिज़र्व बैंक",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 6.sp,
                    fontWeight = FontWeight.Bold
                )
                Box(
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(2.dp))
                        .padding(horizontal = 2.dp)
                ) {
                    Text(
                        text = "₹$value",
                        color = Color.White,
                        fontSize = 7.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            // Center: Gandhi circle + Big Denomination
            Row(
                modifier = Modifier.fillMaxSize().weight(1.4f),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Circle watermark
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .background(Color.White.copy(alpha = 0.2f), CircleShape)
                        .border(0.6.dp, Color.White.copy(alpha = 0.5f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "₹",
                        color = Color.White,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Big denomination numeral
                Text(
                    text = "₹$value",
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 12.sp
                )
            }

            // Bottom Hindi name & RBI
            Row(
                modifier = Modifier.fillMaxSize().weight(1f),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = cfg.hindiText.split(" ").firstOrNull() ?: "",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 6.sp
                )
                Text(
                    text = "RBI",
                    color = AmberAccentLight,
                    fontSize = 6.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
