package com.example.neonstore

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.neonstore.ui.CartScreen
import com.example.neonstore.ui.DetailScreen
import com.example.neonstore.ui.FavoritesScreen
import com.example.neonstore.ui.FloatingNavBar
import com.example.neonstore.ui.HomeScreen
import com.example.neonstore.ui.ProfileScreen
import com.example.neonstore.ui.ToastHost
import com.example.neonstore.ui.theme.Neon
import com.example.neonstore.ui.theme.NeonTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            NeonTheme { StoreApp() }
        }
    }
}

@Composable
fun StoreApp() {
    val state = remember { StoreState() }

    BackHandler(enabled = state.openedProduct != null) { state.openedProduct = null }
    BackHandler(enabled = state.openedProduct == null && state.tab != Tab.Home) { state.tab = Tab.Home }

    Box(
        Modifier
            .fillMaxSize()
            .background(Neon.screen),
    ) {
        AnimatedContent(
            targetState = state.openedProduct,
            transitionSpec = {
                if (targetState != null) {
                    (scaleIn(initialScale = 0.9f) + fadeIn(tween(300))) togetherWith fadeOut(tween(200))
                } else {
                    fadeIn(tween(300)) togetherWith (scaleOut(targetScale = 0.9f) + fadeOut(tween(200)))
                }
            },
            label = "detail",
        ) { product ->
            if (product != null) {
                DetailScreen(product, state)
            } else {
                Box(Modifier.fillMaxSize()) {
                    AnimatedContent(
                        targetState = state.tab,
                        transitionSpec = {
                            val forward = targetState.ordinal > initialState.ordinal
                            (slideInHorizontally { if (forward) it / 4 else -it / 4 } + fadeIn()) togetherWith
                                (slideOutHorizontally { if (forward) -it / 4 else it / 4 } + fadeOut())
                        },
                        label = "tabs",
                    ) { tab ->
                        when (tab) {
                            Tab.Home -> HomeScreen(state)
                            Tab.Favorites -> FavoritesScreen(state)
                            Tab.Cart -> CartScreen(state)
                            Tab.Profile -> ProfileScreen(state)
                        }
                    }
                    FloatingNavBar(state, Modifier.align(Alignment.BottomCenter))
                }
            }
        }

        ToastHost(state, Modifier.align(Alignment.TopCenter))
    }
}
