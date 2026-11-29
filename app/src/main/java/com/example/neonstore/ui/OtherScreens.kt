package com.example.neonstore.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.neonstore.StoreState
import com.example.neonstore.Tab
import com.example.neonstore.data.Catalog
import com.example.neonstore.ui.theme.Neon

@Composable
fun FavoritesScreen(state: StoreState) {
    val favorites = Catalog.products.filter { it.id in state.favorites }
    if (favorites.isEmpty()) {
        EmptyState(
            Icons.Rounded.FavoriteBorder, "Тут поки порожньо",
            "Натискай ♥ на товарах, які сподобались", "Знайти щось класне",
        ) { state.tab = Tab.Home }
        return
    }
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 120.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(Modifier.statusBarsPadding().padding(top = 16.dp, bottom = 4.dp)) {
                Text("Обране", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Black)
                Text("Збережено: ${favorites.size}", color = Neon.TextSecondary, fontSize = 13.sp)
            }
        }
        items(favorites, key = { it.id }) { ProductCard(it, state, Modifier.animateItem()) }
    }
}

@Composable
fun ProfileScreen(state: StoreState) {
    var notifications by remember { mutableStateOf(true) }
    var darkMode by remember { mutableStateOf(true) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(16.dp)
            .padding(bottom = 110.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .padding(top = 16.dp)
                .size(110.dp)
                .clip(CircleShape)
                .background(Neon.rainbow)
                .padding(4.dp)
                .clip(CircleShape)
                .background(Neon.Surface),
            contentAlignment = Alignment.Center,
        ) { Text("😎", fontSize = 48.sp) }
        Spacer(Modifier.height(14.dp))
        Text("Покупець", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black)
        Text(
            "NEON GOLD MEMBER",
            style = TextStyle(brush = Neon.rainbow, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp),
        )

        Spacer(Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard("${state.cartCount}", "У кошику", Modifier.weight(1f))
            StatCard("${state.favorites.size}", "Обране", Modifier.weight(1f))
            StatCard("1 250", "Бонуси", Modifier.weight(1f))
        }

        Spacer(Modifier.height(20.dp))
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(Neon.Surface)
                .border(1.dp, Neon.Stroke, RoundedCornerShape(28.dp))
                .padding(vertical = 8.dp),
        ) {
            SettingRow(Icons.Rounded.LocationOn, "Адреси доставки")
            SettingRow(Icons.Rounded.Payments, "Способи оплати")
            SettingRow(Icons.Rounded.Notifications, "Сповіщення") {
                NeonSwitch(notifications) { notifications = it }
            }
            SettingRow(Icons.Rounded.DarkMode, "Темна тема") {
                NeonSwitch(darkMode) { darkMode = it }
            }
        }
    }
}

@Composable
private fun StatCard(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(22.dp))
            .background(Neon.Surface)
            .border(1.dp, Neon.Stroke, RoundedCornerShape(22.dp))
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(value, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Black)
        Text(label, color = Neon.TextMuted, fontSize = 12.sp)
    }
}

@Composable
private fun SettingRow(icon: ImageVector, title: String, trailing: @Composable () -> Unit = {
    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = Neon.TextMuted)
}) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Neon.Surface2),
            contentAlignment = Alignment.Center,
        ) { Icon(icon, null, tint = Neon.Cyan, modifier = Modifier.size(20.dp)) }
        Spacer(Modifier.width(14.dp))
        Text(title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
        trailing()
    }
}

@Composable
private fun NeonSwitch(checked: Boolean, onChange: (Boolean) -> Unit) {
    Switch(
        checked = checked,
        onCheckedChange = onChange,
        colors = SwitchDefaults.colors(
            checkedThumbColor = Color.White,
            checkedTrackColor = Neon.Pink,
            uncheckedThumbColor = Neon.TextMuted,
            uncheckedTrackColor = Neon.Surface2,
            uncheckedBorderColor = Neon.Stroke,
        ),
    )
}
