package com.example.neonstore

import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.neonstore.data.Catalog
import com.example.neonstore.data.Product
import java.text.NumberFormat
import java.util.Locale

enum class Tab(val title: String) { Home("Головна"), Favorites("Обране"), Cart("Кошик"), Profile("Профіль") }

enum class Sort(val title: String) {
    Popular("Популярні"), Cheap("Дешевші"), Expensive("Дорожчі"), Rating("За рейтингом")
}

/** Увесь стан магазину в одному місці. Compose перемальовує екрани при зміні будь-якого поля. */
class StoreState {
    var tab by mutableStateOf(Tab.Home)
    var openedProduct by mutableStateOf<Product?>(null)
    var category by mutableStateOf(Catalog.ALL)
    var query by mutableStateOf("")
    var sort by mutableStateOf(Sort.Popular)
    var priceRange by mutableStateOf(0f..MAX_PRICE)
    var toast by mutableStateOf<String?>(null)

    val favorites = mutableStateListOf<Int>()
    val cart = mutableStateMapOf<Int, Int>() // id товару -> кількість

    val visibleProducts by derivedStateOf {
        Catalog.products
            .filter { category == Catalog.ALL || it.category == category }
            .filter { query.isBlank() || it.name.contains(query, true) || it.brand.contains(query, true) }
            .filter { it.price.toFloat() in priceRange }
            .let { list ->
                when (sort) {
                    Sort.Popular -> list.sortedByDescending { it.reviews }
                    Sort.Cheap -> list.sortedBy { it.price }
                    Sort.Expensive -> list.sortedByDescending { it.price }
                    Sort.Rating -> list.sortedByDescending { it.rating }
                }
            }
    }

    val cartItems by derivedStateOf {
        cart.mapNotNull { (id, qty) -> Catalog.products.find { it.id == id }?.let { it to qty } }
            .sortedBy { it.first.name }
    }

    val cartCount by derivedStateOf { cart.values.sum() }
    val subtotal by derivedStateOf { cartItems.sumOf { (p, q) -> p.price * q } }
    val savings by derivedStateOf { cartItems.sumOf { (p, q) -> ((p.oldPrice ?: p.price) - p.price) * q } }
    val delivery by derivedStateOf { if (subtotal == 0 || subtotal >= FREE_DELIVERY) 0 else 150 }
    val total by derivedStateOf { subtotal + delivery }

    fun isFavorite(p: Product) = p.id in favorites

    fun toggleFavorite(p: Product) {
        if (isFavorite(p)) favorites.remove(p.id) else {
            favorites.add(p.id)
            toast = "♥ ${p.name} в обраному"
        }
    }

    fun addToCart(p: Product, qty: Int = 1) {
        cart[p.id] = (cart[p.id] ?: 0) + qty
        toast = "${p.name} додано в кошик"
    }

    fun changeQty(p: Product, delta: Int) {
        val q = (cart[p.id] ?: 0) + delta
        if (q <= 0) cart.remove(p.id) else cart[p.id] = q
    }

    fun remove(p: Product) {
        cart.remove(p.id)
    }

    fun resetFilters() {
        sort = Sort.Popular
        priceRange = 0f..MAX_PRICE
    }

    companion object {
        const val MAX_PRICE = 60000f
        const val FREE_DELIVERY = 5000
    }
}

private val priceFormat = NumberFormat.getIntegerInstance(Locale.forLanguageTag("uk-UA"))

fun Int.uah(): String = priceFormat.format(this) + " ₴"
