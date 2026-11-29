@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.neonstore.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.neonstore.Sort
import com.example.neonstore.StoreState
import com.example.neonstore.data.Catalog
import com.example.neonstore.data.Promo
import com.example.neonstore.uah
import com.example.neonstore.ui.theme.Neon
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(state: StoreState) {
    var showFilters by rememberSaveable { mutableStateOf(false) }
    val products = state.visibleProducts

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 120.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) { HomeHeader(state) }
        item(span = { GridItemSpan(maxLineSpan) }) { SearchBar(state) { showFilters = true } }
        if (state.query.isBlank()) {
            item(span = { GridItemSpan(maxLineSpan) }) { PromoCarousel() }
        }
        item(span = { GridItemSpan(maxLineSpan) }) { CategoryRow(state) }
        item(span = { GridItemSpan(maxLineSpan) }) {
            SectionTitle("${state.sort.title} · ${products.size}", Modifier.padding(top = 4.dp)) {
                Text(
                    "Фільтри", color = Neon.Cyan, fontWeight = FontWeight.Bold, fontSize = 14.sp,
                    modifier = Modifier.clickable { showFilters = true },
                )
            }
        }
        items(products, key = { it.id }) { product ->
            ProductCard(product, state, Modifier.animateItem())
        }
        if (products.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) { NothingFound(state) }
        }
    }

    if (showFilters) FilterSheet(state) { showFilters = false }
}

@Composable
private fun HomeHeader(state: StoreState) {
    Row(
        Modifier
            .statusBarsPadding()
            .padding(top = 12.dp, bottom = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(Neon.rainbow)
                .padding(2.dp)
                .clip(CircleShape)
                .background(Neon.Surface),
            contentAlignment = Alignment.Center,
        ) { Text("😎", fontSize = 22.sp) }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("Привіт 👋", color = Neon.TextSecondary, fontSize = 13.sp)
            Text(
                "Neon Store",
                style = TextStyle(brush = Neon.rainbow, fontSize = 24.sp, fontWeight = FontWeight.Black),
            )
        }
        Box {
            GlassIconButton(Icons.Rounded.Notifications) { state.toast = "Нових сповіщень немає" }
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(Neon.Pink),
            )
        }
    }
}

@Composable
private fun SearchBar(state: StoreState, onFilters: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Row(
            Modifier
                .weight(1f)
                .height(54.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Neon.Surface)
                .border(1.dp, Neon.Stroke, RoundedCornerShape(18.dp))
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Rounded.Search, null, tint = Neon.TextMuted)
            Spacer(Modifier.width(10.dp))
            Box(Modifier.weight(1f)) {
                if (state.query.isEmpty()) Text("Пошук гаджетів…", color = Neon.TextMuted, fontSize = 15.sp)
                BasicTextField(
                    value = state.query,
                    onValueChange = { state.query = it },
                    singleLine = true,
                    textStyle = TextStyle(color = Color.White, fontSize = 15.sp),
                    cursorBrush = SolidColor(Neon.Pink),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (state.query.isNotEmpty()) {
                Icon(
                    Icons.Rounded.Close, null, tint = Neon.TextSecondary,
                    modifier = Modifier
                        .size(20.dp)
                        .clickable { state.query = "" },
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Box(
            Modifier
                .size(54.dp)
                .shadow(16.dp, RoundedCornerShape(18.dp), spotColor = Neon.Pink)
                .clip(RoundedCornerShape(18.dp))
                .background(Neon.accent)
                .bouncyClick(onFilters),
            contentAlignment = Alignment.Center,
        ) { Icon(Icons.Rounded.Tune, "Фільтри", tint = Color.White) }
    }
}

@Composable
private fun PromoCarousel() {
    val pager = rememberPagerState { Catalog.promos.size }
    LaunchedEffect(pager) {
        while (true) {
            delay(3500)
            pager.animateScrollToPage((pager.currentPage + 1) % pager.pageCount)
        }
    }
    Column(Modifier.padding(top = 20.dp)) {
        HorizontalPager(pager, pageSpacing = 12.dp) { page -> PromoCard(Catalog.promos[page]) }
        Row(
            Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            horizontalArrangement = Arrangement.Center,
        ) {
            repeat(pager.pageCount) { i ->
                val selected = pager.currentPage == i
                val width by animateDpAsState(if (selected) 26.dp else 8.dp, label = "dot")
                Box(
                    Modifier
                        .padding(horizontal = 3.dp)
                        .height(8.dp)
                        .width(width)
                        .clip(CircleShape)
                        .background(if (selected) Neon.rainbow else SolidColor(Neon.Stroke)),
                )
            }
        }
    }
}

@Composable
private fun PromoCard(promo: Promo) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(210.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.linearGradient(promo.gradient)),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(Color.White.copy(alpha = 0.14f), size.height * 0.9f, Offset(size.width * 0.95f, size.height * 0.2f))
            drawCircle(Color.White.copy(alpha = 0.1f), size.height * 0.45f, Offset(size.width * 0.7f, size.height * 1.05f))
        }
        Icon(
            promo.icon, null, tint = Color.White,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 18.dp)
                .size(116.dp)
                .rotate(-15f),
        )
        Column(
            Modifier
                .align(Alignment.CenterStart)
                .padding(22.dp)
                .fillMaxWidth(0.62f),
        ) {
            TagChip("Тільки тиждень")
            Spacer(Modifier.height(8.dp))
            Text(promo.title, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Black, lineHeight = 26.sp)
            Text(promo.subtitle, color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp, maxLines = 2)
            Spacer(Modifier.height(12.dp))
            Row(
                Modifier
                    .clip(CircleShape)
                    .background(Color.White)
                    .padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(promo.cta, color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Spacer(Modifier.width(4.dp))
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = Color.Black, modifier = Modifier.size(14.dp))
            }
        }
    }
}

@Composable
private fun CategoryRow(state: StoreState) {
    LazyRow(
        Modifier.padding(top = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(Catalog.categories) { category ->
            val selected = state.category == category.title
            val textColor by animateColorAsState(if (selected) Color.White else Neon.TextSecondary, label = "cat")
            Row(
                Modifier
                    .height(44.dp)
                    .clip(CircleShape)
                    .background(if (selected) Neon.accent else SolidColor(Neon.Surface))
                    .border(1.dp, if (selected) Color.Transparent else Neon.Stroke, CircleShape)
                    .bouncyClick { state.category = category.title }
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(category.icon, null, tint = textColor, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(category.title, color = textColor, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            }
        }
    }
}

@Composable
private fun NothingFound(state: StoreState) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(Icons.Rounded.SearchOff, null, tint = Neon.TextMuted, modifier = Modifier.size(64.dp))
        Spacer(Modifier.height(12.dp))
        Text("Нічого не знайдено", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Spacer(Modifier.height(16.dp))
        GradientButton("Скинути фільтри") {
            state.query = ""
            state.category = Catalog.ALL
            state.resetFilters()
        }
    }
}

@Composable
private fun FilterSheet(state: StoreState, onDismiss: () -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var range by remember { mutableStateOf(state.priceRange) }
    var sort by remember { mutableStateOf(state.sort) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Neon.Surface,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
    ) {
        Column(Modifier.padding(horizontal = 24.dp).padding(bottom = 32.dp)) {
            SectionTitle("Фільтри") {
                Text(
                    "Скинути", color = Neon.Pink, fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable {
                        range = 0f..StoreState.MAX_PRICE
                        sort = Sort.Popular
                    },
                )
            }
            Spacer(Modifier.height(20.dp))
            Text("Сортування", color = Neon.TextSecondary, fontSize = 14.sp)
            Spacer(Modifier.height(10.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Sort.entries.forEach { option ->
                    val selected = option == sort
                    Text(
                        option.title,
                        color = if (selected) Color.White else Neon.TextSecondary,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (selected) Neon.accent else SolidColor(Neon.Surface2))
                            .clickable { sort = option }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
            Row {
                Text("Ціна", color = Neon.TextSecondary, fontSize = 14.sp, modifier = Modifier.weight(1f))
                Text(
                    "${range.start.toInt().uah()} — ${range.endInclusive.toInt().uah()}",
                    color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp,
                )
            }
            RangeSlider(
                value = range,
                onValueChange = { range = it },
                valueRange = 0f..StoreState.MAX_PRICE,
                colors = SliderDefaults.colors(
                    thumbColor = Color.White,
                    activeTrackColor = Neon.Pink,
                    inactiveTrackColor = Neon.Surface2,
                ),
            )
            Spacer(Modifier.height(24.dp))
            GradientButton(
                "Показати результати",
                Modifier.fillMaxWidth(),
            ) {
                state.priceRange = range
                state.sort = sort
                onDismiss()
            }
        }
    }
}
