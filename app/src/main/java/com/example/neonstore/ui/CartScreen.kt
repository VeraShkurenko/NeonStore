@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.neonstore.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.neonstore.StoreState
import com.example.neonstore.Tab
import com.example.neonstore.data.Product
import com.example.neonstore.uah
import com.example.neonstore.ui.theme.Neon

@Composable
fun CartScreen(state: StoreState) {
    var ordered by remember { mutableStateOf(false) }

    if (state.cartItems.isEmpty()) {
        EmptyState(
            Icons.Rounded.ShoppingBag, "Кошик порожній",
            "Додай кілька крутих гаджетів — і вони зʼявляться тут", "До покупок",
        ) { state.tab = Tab.Home }
    } else {
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column(Modifier.statusBarsPadding().padding(top = 16.dp, bottom = 4.dp)) {
                    Text("Кошик", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Black)
                    Text("Товарів: ${state.cartCount} · свайпни вліво, щоб видалити", color = Neon.TextSecondary, fontSize = 13.sp)
                }
            }
            item { FreeDeliveryProgress(state.subtotal) }
            items(state.cartItems, key = { it.first.id }) { (product, qty) ->
                SwipeableCartRow(product, qty, state, Modifier.animateItem())
            }
            item { Summary(state) { ordered = true } }
        }
    }

    if (ordered) {
        OrderSuccessDialog(state.total) {
            ordered = false
            state.cart.clear()
            state.tab = Tab.Home
        }
    }
}

@Composable
private fun FreeDeliveryProgress(subtotal: Int) {
    val progress by animateFloatAsState((subtotal.toFloat() / StoreState.FREE_DELIVERY).coerceAtMost(1f), label = "delivery")
    val left = StoreState.FREE_DELIVERY - subtotal
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Neon.Surface)
            .border(1.dp, Neon.Stroke, RoundedCornerShape(20.dp))
            .padding(16.dp),
    ) {
        Text(
            if (left > 0) "Ще ${left.uah()} до безкоштовної доставки 🚚" else "Доставка безкоштовна 🎉",
            color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape),
            color = Neon.Lime,
            trackColor = Neon.Surface2,
            drawStopIndicator = {},
        )
    }
}

@Composable
private fun SwipeableCartRow(product: Product, qty: Int, state: StoreState, modifier: Modifier = Modifier) {
    val dismissState = rememberSwipeToDismissBoxState()
    SwipeToDismissBox(
        state = dismissState,
        modifier = modifier,
        enableDismissFromStartToEnd = false,
        onDismiss = { direction -> if (direction == SwipeToDismissBoxValue.EndToStart) state.remove(product) },
        backgroundContent = {
            Box(
                Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Neon.Danger)
                    .padding(end = 24.dp),
                contentAlignment = Alignment.CenterEnd,
            ) { Icon(Icons.Rounded.Delete, "Видалити", tint = Color.White) }
        },
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Neon.Surface)
                .border(1.dp, Neon.Stroke, RoundedCornerShape(24.dp))
                .bouncyClick { state.openedProduct = product }
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ProductArt(
                product,
                Modifier
                    .size(84.dp)
                    .clip(RoundedCornerShape(18.dp)),
                iconSize = 44.dp,
            )
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(product.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(product.category, color = Neon.TextMuted, fontSize = 12.sp)
                Spacer(Modifier.height(8.dp))
                Text((product.price * qty).uah(), color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
            }
            QuantityStepper(qty, onMinus = { state.changeQty(product, -1) }, onPlus = { state.changeQty(product, 1) })
        }
    }
}

@Composable
private fun Summary(state: StoreState, onCheckout: () -> Unit) {
    val total by animateIntAsState(state.total, tween(600), label = "total")
    Column(
        Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(Neon.Surface)
            .border(1.dp, Neon.Stroke, RoundedCornerShape(28.dp))
            .padding(20.dp),
    ) {
        SummaryRow("Товари", state.subtotal.uah())
        if (state.savings > 0) SummaryRow("Економія", "−" + state.savings.uah(), Neon.Lime)
        SummaryRow("Доставка", if (state.delivery == 0) "Безкоштовно" else state.delivery.uah())
        Box(
            Modifier
                .padding(vertical = 12.dp)
                .fillMaxWidth()
                .height(1.dp)
                .background(Neon.Stroke),
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Разом", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text(total.uah(), color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Black)
        }
        Spacer(Modifier.height(18.dp))
        GradientButton("Оформити замовлення", Modifier.fillMaxWidth(), icon = Icons.Rounded.CreditCard, onClick = onCheckout)
    }
}

@Composable
private fun SummaryRow(label: String, value: String, valueColor: Color = Color.White) {
    Row(Modifier.padding(vertical = 4.dp)) {
        Text(label, color = Neon.TextSecondary, fontSize = 15.sp, modifier = Modifier.weight(1f))
        Text(value, color = valueColor, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
    }
}

/** Діалог успіху з анімованою галочкою, що «малюється» лінією. */
@Composable
private fun OrderSuccessDialog(total: Int, onDone: () -> Unit) {
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { started = true }
    val progress by animateFloatAsState(if (started) 1f else 0f, tween(900), label = "check")

    AlertDialog(
        onDismissRequest = onDone,
        containerColor = Neon.Surface,
        shape = RoundedCornerShape(32.dp),
        confirmButton = { GradientButton("Супер!", Modifier.fillMaxWidth(), onClick = onDone) },
        text = {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier
                        .size(110.dp)
                        .clip(CircleShape)
                        .background(Neon.rainbow),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(Modifier.size(56.dp)) {
                        val path = Path().apply {
                            moveTo(size.width * 0.1f, size.height * 0.55f)
                            lineTo(size.width * 0.4f, size.height * 0.82f)
                            lineTo(size.width * 0.92f, size.height * 0.2f)
                        }
                        val measure = PathMeasure().apply { setPath(path, false) }
                        val partial = Path()
                        measure.getSegment(0f, measure.length * progress, partial, true)
                        drawPath(partial, Color.White, style = Stroke(8.dp.toPx(), cap = StrokeCap.Round))
                        drawCircle(Color.White.copy(alpha = 0.3f * progress), radius = 4.dp.toPx(), center = Offset(size.width, 0f))
                    }
                }
                Spacer(Modifier.height(20.dp))
                Text("Замовлення оформлено!", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Сума ${total.uah()}. Ми вже пакуємо твої гаджети 📦",
                    color = Neon.TextSecondary, fontSize = 14.sp, textAlign = TextAlign.Center,
                )
            }
        },
    )
}
