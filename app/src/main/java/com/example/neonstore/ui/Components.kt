package com.example.neonstore.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.neonstore.StoreState
import com.example.neonstore.Tab
import com.example.neonstore.data.Product
import com.example.neonstore.uah
import com.example.neonstore.ui.theme.Neon
import kotlinx.coroutines.delay

/** Модифікатор «пружного» натискання: елемент трохи стискається під пальцем. */
@Composable
fun Modifier.bouncyClick(onClick: () -> Unit): Modifier {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.95f else 1f, spring(dampingRatio = 0.5f), label = "press")
    return this
        .scale(scale)
        .clickable(interactionSource = source, indication = null, onClick = onClick)
}

@Composable
fun GlassIconButton(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    tint: Color = Color.White,
    size: Dp = 46.dp,
    onClick: () -> Unit,
) {
    Box(
        modifier
            .size(size)
            .clip(CircleShape)
            .background(Color(0x1FFFFFFF))
            .border(1.dp, Neon.Stroke, CircleShape)
            .bouncyClick(onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(size * 0.48f))
    }
}

@Composable
fun GradientButton(
    text: String,
    modifier: Modifier = Modifier,
    brush: Brush = Neon.accent,
    icon: ImageVector? = null,
    onClick: () -> Unit,
) {
    Row(
        modifier
            .height(56.dp)
            .shadow(18.dp, CircleShape, ambientColor = Neon.Pink, spotColor = Neon.Pink)
            .clip(CircleShape)
            .background(brush)
            .bouncyClick(onClick)
            .padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (icon != null) {
            Icon(icon, null, tint = Color.White, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}

/** «Ілюстрація» товару: градієнт, декоративні кола та велика іконка. */
@Composable
fun ProductArt(product: Product, modifier: Modifier = Modifier, iconSize: Dp = 72.dp, iconRotation: Float = -12f) {
    Box(modifier.background(Brush.linearGradient(product.gradient)), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(Color.White.copy(alpha = 0.12f), radius = size.minDimension * 0.55f, center = Offset(size.width * 0.9f, size.height * 0.1f))
            drawCircle(Color.White.copy(alpha = 0.08f), radius = size.minDimension * 0.35f, center = Offset(size.width * 0.05f, size.height * 0.95f))
            drawCircle(Color.Black.copy(alpha = 0.18f), radius = size.minDimension * 0.3f, center = center.copy(y = center.y + size.minDimension * 0.08f))
        }
        Icon(
            product.icon, null, tint = Color.White,
            modifier = Modifier
                .size(iconSize)
                .rotate(iconRotation)
                .shadow(0.dp),
        )
    }
}

@Composable
fun RatingRow(rating: Float, reviews: Int, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Rounded.Star, null, tint = Neon.Gold, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(3.dp))
        Text("$rating", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Text(" ($reviews)", color = Neon.TextMuted, fontSize = 12.sp)
    }
}

@Composable
fun TagChip(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        color = Color.White,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        modifier = modifier
            .clip(CircleShape)
            .background(Color(0x55000000))
            .border(1.dp, Color(0x33FFFFFF), CircleShape)
            .padding(horizontal = 10.dp, vertical = 4.dp),
    )
}

@Composable
fun HeartButton(checked: Boolean, modifier: Modifier = Modifier, size: Dp = 34.dp, onClick: () -> Unit) {
    val scale by animateFloatAsState(
        if (checked) 1.15f else 1f,
        spring(dampingRatio = Spring.DampingRatioHighBouncy, stiffness = Spring.StiffnessMedium),
        label = "heart",
    )
    val tint by animateColorAsState(if (checked) Neon.Pink else Color.White, label = "heartColor")
    Box(
        modifier
            .size(size)
            .clip(CircleShape)
            .background(Color(0x55000000))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            if (checked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
            null, tint = tint, modifier = Modifier.size(size * 0.55f).scale(scale),
        )
    }
}

@Composable
fun QuantityStepper(qty: Int, onMinus: () -> Unit, onPlus: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier
            .clip(CircleShape)
            .background(Neon.Surface2)
            .border(1.dp, Neon.Stroke, CircleShape)
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StepperButton(Icons.Rounded.Remove, onMinus)
        AnimatedContent(
            targetState = qty,
            transitionSpec = {
                val up = targetState > initialState
                (slideInVertically { if (up) it else -it } + fadeIn()) togetherWith
                    (slideOutVertically { if (up) -it else it } + fadeOut())
            },
            label = "qty",
        ) { value ->
            Text(
                "$value", color = Color.White, fontWeight = FontWeight.Bold,
                modifier = Modifier.width(32.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
        }
        StepperButton(Icons.Rounded.Add, onPlus)
    }
}

@Composable
private fun StepperButton(icon: ImageVector, onClick: () -> Unit) {
    Box(
        Modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(Color(0x1FFFFFFF))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, null, tint = Color.White, modifier = Modifier.size(16.dp)) }
}

@Composable
fun ProductCard(product: Product, state: StoreState, modifier: Modifier = Modifier) {
    val inCart = state.cart.containsKey(product.id)
    Column(
        modifier
            .clip(RoundedCornerShape(26.dp))
            .background(Neon.Surface)
            .border(1.dp, Neon.Stroke, RoundedCornerShape(26.dp))
            .bouncyClick { state.openedProduct = product }
            .padding(8.dp),
    ) {
        Box {
            ProductArt(
                product,
                Modifier
                    .fillMaxWidth()
                    .height(138.dp)
                    .clip(RoundedCornerShape(20.dp)),
            )
            product.tag?.let { TagChip(it, Modifier.padding(10.dp)) }
            HeartButton(
                state.isFavorite(product),
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp),
            ) { state.toggleFavorite(product) }
        }
        Column(Modifier.padding(horizontal = 6.dp, vertical = 10.dp)) {
            Text(product.brand.uppercase(), color = Neon.TextMuted, fontSize = 10.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold)
            Text(
                product.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            RatingRow(product.rating, product.reviews, Modifier.padding(top = 4.dp))
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    product.oldPrice?.let {
                        Text(it.uah(), color = Neon.TextMuted, fontSize = 11.sp, textDecoration = TextDecoration.LineThrough)
                    }
                    Text(product.price.uah(), color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                }
                AddButton(inCart) { state.addToCart(product) }
            }
        }
    }
}

@Composable
private fun AddButton(inCart: Boolean, onClick: () -> Unit) {
    val bg by animateColorAsState(if (inCart) Neon.Lime else Neon.Violet, label = "addBg")
    Box(
        Modifier
            .size(38.dp)
            .shadow(10.dp, CircleShape, spotColor = bg, ambientColor = bg)
            .clip(CircleShape)
            .background(bg)
            .bouncyClick(onClick),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedContent(
            inCart,
            transitionSpec = { (scaleIn() + fadeIn()) togetherWith (scaleOut() + fadeOut()) },
            label = "addIcon",
        ) { added ->
            Icon(
                if (added) Icons.Rounded.Check else Icons.Rounded.Add, null,
                tint = if (added) Color.Black else Color.White, modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
fun SectionTitle(title: String, modifier: Modifier = Modifier, action: @Composable () -> Unit = {}) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
        action()
    }
}

@Composable
fun EmptyState(icon: ImageVector, title: String, subtitle: String, button: String, onClick: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier
                .size(120.dp)
                .shadow(40.dp, CircleShape, spotColor = Neon.Violet, ambientColor = Neon.Violet)
                .clip(CircleShape)
                .background(Neon.rainbow),
            contentAlignment = Alignment.Center,
        ) { Icon(icon, null, tint = Color.White, modifier = Modifier.size(54.dp)) }
        Spacer(Modifier.height(24.dp))
        Text(title, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(8.dp))
        Text(subtitle, color = Neon.TextSecondary, fontSize = 14.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        Spacer(Modifier.height(24.dp))
        GradientButton(button, onClick = onClick)
    }
}

/** Плаваюча нижня навігація: обрана вкладка розгортається й показує підпис. */
@Composable
fun FloatingNavBar(state: StoreState, modifier: Modifier = Modifier) {
    Row(
        modifier
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .fillMaxWidth()
            .height(68.dp)
            .shadow(30.dp, CircleShape, spotColor = Neon.Violet)
            .clip(CircleShape)
            .background(Color(0xF0191832))
            .border(1.dp, Neon.Stroke, CircleShape)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Tab.entries.forEach { tab ->
            val selected = state.tab == tab
            val icon = when (tab) {
                Tab.Home -> Icons.Rounded.Home
                Tab.Favorites -> Icons.Rounded.Favorite
                Tab.Cart -> Icons.Rounded.ShoppingBag
                Tab.Profile -> Icons.Rounded.Person
            }
            val badge = when (tab) {
                Tab.Cart -> state.cartCount
                Tab.Favorites -> state.favorites.size
                else -> 0
            }
            Row(
                Modifier
                    .height(50.dp)
                    .clip(CircleShape)
                    .background(if (selected) Neon.accent else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent)))
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { state.tab = tab }
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box {
                    Icon(icon, tab.title, tint = if (selected) Color.White else Neon.TextMuted, modifier = Modifier.size(24.dp))
                    CountBadge(badge, Modifier.align(Alignment.TopEnd).offset(x = 8.dp, y = (-6).dp))
                }
                AnimatedVisibility(
                    selected,
                    enter = expandHorizontally() + fadeIn(),
                    exit = shrinkHorizontally() + fadeOut(),
                ) {
                    Text(tab.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.padding(start = if (badge > 0) 14.dp else 8.dp))
                }
            }
        }
    }
}

@Composable
fun CountBadge(count: Int, modifier: Modifier = Modifier) {
    AnimatedVisibility(count > 0, modifier, enter = scaleIn(), exit = scaleOut()) {
        AnimatedContent(
            count,
            transitionSpec = { (scaleIn(initialScale = 1.6f) + fadeIn()) togetherWith fadeOut() },
            label = "badge",
        ) { value ->
            Box(
                Modifier
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(Neon.Lime),
                contentAlignment = Alignment.Center,
            ) { Text("$value", color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold) }
        }
    }
}

/** Спливаюче повідомлення зверху екрана. */
@Composable
fun ToastHost(state: StoreState, modifier: Modifier = Modifier) {
    val message = state.toast
    // Запамʼятовуємо останній текст, щоб він не зникав під час анімації виходу
    val lastMessage = remember { mutableStateOf("") }
    if (message != null) lastMessage.value = message
    LaunchedEffect(message) {
        if (message != null) {
            delay(1800)
            state.toast = null
        }
    }
    AnimatedVisibility(
        visible = message != null,
        modifier = modifier.statusBarsPadding(),
        enter = slideInVertically { -it } + fadeIn(),
        exit = slideOutVertically { -it } + fadeOut(),
    ) {
        Row(
            Modifier
                .padding(16.dp)
                .shadow(20.dp, CircleShape, spotColor = Neon.Lime)
                .clip(CircleShape)
                .background(Neon.Surface2)
                .border(1.dp, Neon.Lime.copy(alpha = 0.5f), CircleShape)
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(Neon.Lime),
                contentAlignment = Alignment.Center,
            ) { Icon(Icons.Rounded.Check, null, tint = Color.Black, modifier = Modifier.size(16.dp)) }
            Spacer(Modifier.width(10.dp))
            Text(lastMessage.value, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        }
    }
}
