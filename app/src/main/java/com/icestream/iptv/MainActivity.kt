package com.icestream.iptv

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.icestream.iptv.data.Channel
import com.icestream.iptv.ui.MainViewModel
import com.icestream.iptv.ui.screens.HomeScreen
import com.icestream.iptv.ui.screens.PlayerScreen
import com.icestream.iptv.ui.screens.SplashScreen
import com.icestream.iptv.ui.theme.IceStreamTheme

sealed interface Screen {
    data object Splash : Screen
    data object Home : Screen
    data class Player(val channel: Channel) : Screen
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        val app = application as IceStreamApp
        setContent {
            IceStreamTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    val vm: MainViewModel = viewModel(
                        factory = viewModelFactory {
                            initializer { MainViewModel(app.favoritesStore) }
                        }
                    )
                    AppRoot(viewModel = vm)
                }
            }
        }
    }
}

@Composable
fun AppRoot(viewModel: MainViewModel) {
    var screen by remember { mutableStateOf<Screen>(Screen.Splash) }

    AnimatedContent(
        targetState = screen,
        transitionSpec = {
            if (targetState is Screen.Player) {
                (slideInVertically(tween(420)) { it } + fadeIn(tween(420))) togetherWith
                    (slideOutVertically(tween(420)) { it } + fadeOut(tween(420)))
            } else {
                fadeIn(tween(500)) togetherWith fadeOut(tween(500))
            }
        },
        label = "root"
    ) { current ->
        when (current) {
            Screen.Splash -> SplashScreen { screen = Screen.Home }
            Screen.Home -> HomeScreen(viewModel) { screen = Screen.Player(it) }
            is Screen.Player -> PlayerScreen(current.channel) { screen = Screen.Home }
        }
    }
}
