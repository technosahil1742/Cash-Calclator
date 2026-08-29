package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ActiveTab
import com.example.ui.theme.EmeraldSecondary
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate950

data class NavTabItem(
    val tab: ActiveTab,
    val label: String,
    val icon: ImageVector
)

val NAV_TABS = listOf(
    NavTabItem(ActiveTab.COUNTER, "Counter", Icons.Default.Payments),
    NavTabItem(ActiveTab.BILLING, "Billing", Icons.Default.ReceiptLong),
    NavTabItem(ActiveTab.CALC, "Calculator", Icons.Default.Calculate),
    NavTabItem(ActiveTab.KHATA, "Khata", Icons.Default.MenuBook)
)

@Composable
fun BottomNavBar(
    selectedTab: ActiveTab,
    onTabSelected: (ActiveTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Slate950)
            .navigationBarsPadding()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        NAV_TABS.forEach { item ->
            val isSelected = selectedTab == item.tab
            val bgColor = if (isSelected) EmeraldSecondary.copy(alpha = 0.15f) else Color.Transparent
            val contentColor = if (isSelected) EmeraldSecondary else Color(0xFF94A3B8)

            Box(
                modifier = Modifier
                    .weight(1f)
                    .background(bgColor, RoundedCornerShape(12.dp))
                    .clickable { onTabSelected(item.tab) }
                    .padding(vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        tint = contentColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = item.label,
                        color = contentColor,
                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Normal,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}
