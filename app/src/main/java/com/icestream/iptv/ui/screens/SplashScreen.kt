package com.icestream.iptv.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.icestream.iptv.ui.components.AnimatedIceBackground
import com.icestream.iptv.ui.components.FrostSpinner
import com.icestream.iptv.ui.components.FrostTitle
import com.icestream.iptv.ui.theme.FrostDim
import com.icestream.iptv.ui.theme.IceBright
import com.icestream.iptv.ui.theme.IceMid
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onDone: () -> Unit) {

    LaunchedEffect(Unit) {
        delay(2600)
        onDone()
    }

    AnimatedIceBackground {
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val flakeAppear = remember { Animatable(0f) }
            val wobble = rememberInfiniteTransition(label = "wobble").animateFloat(
                initialValue = -8f,
                targetValue = 8f,
                animationSpec = infiniteRepeatable(
                    tween(2400, easing = LinearEasing),
                    RepeatMode.Reverse
                ),
                label = "wobble"
            )
            LaunchedEffect(Unit) {
                flakeAppear.animateTo(1f, tween(1100, easing = FastOutSlowInEasing))
            }
            Icon(
                imageVector = Icons.Rounded.AcUnit,
                contentDescription = null,
                modifier = Modifier
                    .size(110.dp)
                    .graphicsLayer {
                        scaleX = flakeAppear.value
                        scaleY = flakeAppear.value
                        alpha = flakeAppear.value
                        rotationZ = wobble.value
                    },
                tint = IceBright
            )

            Spacer(modifier = Modifier.height(18.dp))

            val titleAppear = remember { Animatable(0f) }
            LaunchedEffect(Unit) {
                delay(350)
                titleAppear.animateTo(1f, tween(900, easing = FastOutSlowInEasing))
            }
            Box(
                modifier = Modifier.graphicsLayer {
                    alpha = titleAppear.value
                    translationY = (1f - titleAppear.value) * 40f
                }
            ) {
                FrostTitle(text = "IceStream")
            }

            Spacer(modifier = Modifier.height(10.dp))

            val subAppear = remember { Animatable(0f) }
            LaunchedEffect(Unit) {
                delay(700)
                subAppear.animateTo(1f, tween(800))
            }
            Text(
                text = "پخش زنده شبکه‌های تلویزیونی با تم یخی",
                color = FrostDim,
                fontSize = 14.sp,
                modifier = Modifier.graphicsLayer { alpha = subAppear.value }
            )

            Spacer(modifier = Modifier.height(40.dp))
            FrostSpinner(size = 30.dp)
        }

        Text(
            text = "منبع شبکه‌ها: پروژه متن‌باز iptv-org",
            color = IceMid,
            fontSize = 11.sp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 28.dp)
        )
    }
}
