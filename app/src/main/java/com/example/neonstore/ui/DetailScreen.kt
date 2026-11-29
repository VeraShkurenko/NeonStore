package com.example.neonstore.ui

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.neonstore.StoreState
import com.example.neonstore.data.Product
import com.example.neonstore.uah
import com.example.neonstore.ui.theme.Neon

@Composable
fun DetailScreen(product: Product, state: StoreState) {
    var qty by remember(product.id) { mutableIntStateOf(1) }
    var variant by remember(product.id) { mutableIntStateOf(0) }

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 120.dp),
        ) {
            DetailHero(product, product.variants[variant])
            Column(
                Modifier
                    .offset(y = (-36).dp)
                    .clip(RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp))
                    .background(Neon.Background)
                    .padding(24.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(product.brand.uppercase(), color = Neon.Cyan, fontSize = 12.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
                        Text(product.name, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Black)
                    }
                    product.discountPercent?.let {
                        Text(
                            "−$it%", color = Color.Black, fontWeight = FontWeight.Black,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Neon.Lime)
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }
                RatingRow(product.rating, product.reviews, Modifier.padding(top = 6.dp))

                Spacer(Modifier.height(20.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(product.price.uah(), color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Black)
                    product.oldPrice?.let {
                        Text(
                            it.uah(), color = Neon.TextMuted, fontSize = 16.sp, textDecoration = TextDecoration.LineThrough,
                            modifier = Modifier.padding(start = 10.dp, bottom = 5.dp),
                        )
                    }
                }

                Spacer(Modifier.height(22.dp))
                Text("Колір", color = Neon.TextSecondary, fontSize = 14.sp)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    product.variants.forEachIndexed { i, color -> ColorDot(color, i == variant) { variant = i } }
                }

                Spacer(Modifier.height(24.dp))
                ExpandableDescription(product.description)

                Spacer(Modifier.height(24.dp))
                Text("Характеристики", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(12.dp))
                product.specs.chunked(2).forEach { row ->
                    Row(Modifier.padding(bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        row.forEach { (label, value) -> SpecCard(label, value, Modifier.weight(1f)) }
                    }
                }

                Spacer(Modifier.height(8.dp))
                PerkRow(Icons.Rounded.LocalShipping, "Безкоштовна доставка від ${StoreState.FREE_DELIVERY.uah()}")
                PerkRow(Icons.Rounded.Verified, "Офіційна гарантія 24 місяці")
            }
        }

        Row(
            Modifier
                .statusBarsPadding()
                .padding(16.dp)
                .fillMaxWidth(),
        ) {
            GlassIconButton(Icons.AutoMirrored.Rounded.ArrowBack) { state.openedProduct = null }
            Spacer(Modifier.weight(1f))
            HeartButton(state.isFavorite(product), size = 46.dp) { state.toggleFavorite(product) }
        }

        BottomBuyBar(
            qty = qty,
            price = product.price,
            onMinus = { if (qty > 1) qty-- },
            onPlus = { qty++ },
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            state.addToCart(product, qty)
            qty = 1
        }
    }
}

/** Велика анімована «вітрина» товару: іконка плаває, навколо крутиться неонове кільце. */
@Composable
private fun DetailHero(product: Product, accent: Color) {
    val transition = rememberInfiniteTransition(label = "hero")
    val float by transition.animateFloat(
        -10f, 10f,
        infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "float",
    )
    val angle by transition.animateFloat(
        0f, 360f,
        infiniteRepeatable(tween(6000, easing = LinearEasing)),
        label = "ring",
    )
    Box(
        Modifier
            .fillMaxWidth()
            .height(400.dp)
            .background(Brush.verticalGradient(listOf(product.gradient[0].copy(alpha = 0.9f), product.gradient[1].copy(alpha = 0.6f), Neon.Background))),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .size(220.dp)
                .blur(60.dp, BlurredEdgeTreatment.Unbounded)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.7f)),
        )
        Canvas(Modifier.size(270.dp)) {
            rotate(angle) {
                drawCircle(
                    Brush.sweepGradient(listOf(Color.Transparent, Color.White, Neon.Pink, Color.Transparent)),
                    style = Stroke(width = 4.dp.toPx()),
                )
            }
            drawCircle(Color.White.copy(alpha = 0.12f), radius = size.minDimension / 2.6f)
            drawCircle(Color.White.copy(alpha = 0.6f), radius = 5.dp.toPx(), center = Offset(size.width * 0.1f, size.height * 0.3f))
        }
        Icon(
            product.icon, null, tint = Color.White,
            modifier = Modifier
                .size(150.dp)
                .graphicsLayer { translationY = float.dp.toPx() }
                .rotate(-10f),
        )
    }
}

@Composable
private fun ColorDot(color: Color, selected: Boolean, onClick: () -> Unit) {
    val ring by animateDpAsState(if (selected) 3.dp else 0.dp, label = "ring")
    Box(
        Modifier
            .size(44.dp)
            .clip(CircleShape)
            .border(ring, Neon.rainbow, CircleShape)
            .padding(6.dp)
            .clip(CircleShape)
            .background(color)
            .border(1.dp, Neon.Stroke, CircleShape)
            .clickable(onClick = onClick),
    )
}

@Composable
private fun ExpandableDescription(text: String) {
    var expanded by remember { mutableStateOf(false) }
    Column(Modifier.animateContentSize()) {
        Text("Опис", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(8.dp))
        Text(
            text, color = Neon.TextSecondary, fontSize = 14.sp, lineHeight = 21.sp,
            maxLines = if (expanded) Int.MAX_VALUE else 2,
        )
        Text(
            if (expanded) "Згорнути" else "Читати більше",
            color = Neon.Pink, fontWeight = FontWeight.Bold, fontSize = 14.sp,
            modifier = Modifier
                .padding(top = 6.dp)
                .clickable { expanded = !expanded },
        )
    }
}

@Composable
private fun SpecCard(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Neon.Surface)
            .border(1.dp, Neon.Stroke, RoundedCornerShape(20.dp))
            .padding(16.dp),
    ) {
        Text(label, color = Neon.TextMuted, fontSize = 12.sp)
        Text(value, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun PerkRow(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(Neon.Surface2),
            contentAlignment = Alignment.Center,
        ) { Icon(icon, null, tint = Neon.Cyan, modifier = Modifier.size(18.dp)) }
        Spacer(Modifier.width(12.dp))
        Text(text, color = Neon.TextSecondary, fontSize = 14.sp)
    }
}

@Composable
private fun BottomBuyBar(
    qty: Int,
    price: Int,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    modifier: Modifier = Modifier,
    onAdd: () -> Unit,
) {
    Row(
        modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(Color.Transparent, Neon.Background, Neon.Background)))
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        QuantityStepper(qty, onMinus, onPlus)
        Spacer(Modifier.width(12.dp))
        GradientButton(
            "У кошик · ${(price * qty).uah()}",
            Modifier.weight(1f),
            icon = Icons.Rounded.ShoppingBag,
            onClick = onAdd,
        )
    }
}
