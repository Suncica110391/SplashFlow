package com.example.splashflow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.animation.core.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.airbnb.lottie.compose.*
import android.media.MediaPlayer
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.runtime.saveable.rememberSaveable
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine
import androidx.compose.foundation.background
import com.example.splashflow.ui.theme.Diploma2Screen
import com.example.splashflow.ui.theme.RewardIntroScreen
import com.example.splashflow.ui.theme.TicTacToeScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                AppRoot()
            }
        }
    }
}

enum class Screen {
    LEVEL1,
    DIPLOMA1,
    LEVEL2,
    DIPLOMA2,
    REWARDINTROSCREEN,
    TICTACTOESCREEN

}

@Composable
fun App() {
 //   var currentScreen by remember { mutableStateOf(Screen.LEVEL1) }
    var currentScreen by remember { mutableStateOf(Screen.TICTACTOESCREEN) }
 //   var currentScreen by remember { mutableStateOf(Screen.REWARDINTROSCREEN) }
    var finalScore by remember { mutableStateOf(0) }

    when (currentScreen) {
        Screen.LEVEL1 -> Level1Screen(
            onFinished = { score ->
                finalScore = score
                currentScreen = Screen.DIPLOMA1
            }
        )

        Screen.DIPLOMA1 -> Diploma1Screen(
            score = finalScore,
            onRestart = {
                currentScreen = Screen.LEVEL2
            }
        )
        Screen.LEVEL2 -> Level2Screen(
            onFinished = { score ->
                finalScore = score
                currentScreen = Screen.DIPLOMA2
            }
        )

        Screen.DIPLOMA2 -> Diploma2Screen(
            score = finalScore,
            onRestart = {
                currentScreen = Screen.REWARDINTROSCREEN
            }
        )
        Screen.REWARDINTROSCREEN -> RewardIntroScreen(
            onStartGame = {
                currentScreen = Screen.TICTACTOESCREEN
            }
        )
        Screen.TICTACTOESCREEN -> TicTacToeScreen(
            onExit = {
                currentScreen = Screen.LEVEL1
            }
        )
    }
}

@Composable
fun AppRoot() {

    var showSplash by rememberSaveable { mutableStateOf(true) }

// 👇 prati da li je app bio u background-u
    var wasInBackground by remember { mutableStateOf(false) }

    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->

            when (event) {

                Lifecycle.Event.ON_STOP -> {
                    wasInBackground = true
                }

                Lifecycle.Event.ON_START -> {
                    if (wasInBackground) {
                        showSplash = true
                        wasInBackground = false
                    }
                }

                else -> Unit
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    if (showSplash) {
        SplashContent(
            onAnimationEnd = {
                showSplash = false
            }
        )
    } else {
        App()
    }
}

@Composable
fun SplashContent(onAnimationEnd: () -> Unit) {

    val composition by rememberLottieComposition(
        LottieCompositionSpec.RawRes(R.raw.splash_anim)
    )

    val animationState = animateLottieCompositionAsState(
        composition = composition,
        iterations = 2
    )

    val context = LocalContext.current

    val hajdePlayer = remember(context) {
        MediaPlayer.create(context, R.raw.hajde)
    }

    val jedanPlayer = remember(context) {
        MediaPlayer.create(context, R.raw.jedan)
    }
    suspend fun MediaPlayer.awaitEnd() = suspendCancellableCoroutine<Unit> { cont ->
        setOnCompletionListener {
            if (cont.isActive) cont.resume(Unit)
        }
    }
    // 🔊 sigurni start zvuka
    fun MediaPlayer.safeStart() {
        try {
            if (isPlaying) {
                pause()
                seekTo(0)
            }
            start()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    val textAlpha = remember { Animatable(0f) }
    val textScale = remember { Animatable(1.8f) }
    val textOffset = remember { Animatable(0f) }

    // 🎬 GLAVNA ANIMACIJA + ZVUK
    LaunchedEffect(Unit) {

        delay(300)

        launch {
            textAlpha.animateTo(1.0f, tween(1000))
        }

        launch {
            textScale.animateTo(1.0f, tween(3000))
        }

        launch {
            delay(700)
            textOffset.animateTo(110f, tween(1000))
        }

        delay(500)

        // 🔊 1. zvuk
        hajdePlayer.safeStart()
        hajdePlayer.awaitEnd()

        // 🔊 2. zvuk
        jedanPlayer.safeStart()
        jedanPlayer.awaitEnd()

        // ✅ tek sada izlaz
        onAnimationEnd()
    }



    Box(
        modifier = Modifier
          //  .background(Color(0xFFE1BEE7)) //  Nežno ljubičasta
            .background(Color(0xFFFFCDD2)) //  Nežno crvena
            .background(Color.Red)   //  osnovna crvena
      //      .background(Color(0xFFB71C1C))   // tamno crvena (svečana)
     //       .background(Color(0xFFFF0000))  //živa crvena
            .background(Color(0xFFDD0550))  //živa crvena
      //      .background(Color(0xFF000550))  //živa crvena
            .fillMaxSize()
    ) {

        LottieAnimation(
            composition = composition,
            progress = { animationState.progress }, // 🔥 KLJUČNO
            modifier = Modifier
                .size(380.dp)
                .align(Alignment.Center)
        )

        Text(
            text = "ХАЈДЕ ДА ВЕЖБАМО\nСАБИРАЊЕ",
            style = MaterialTheme.typography.headlineLarge.copy(
                fontWeight = FontWeight.Bold
            ),
     //       color = Color(0xFF2E7D32),
            color =Color.White,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = (-textOffset.value).dp)
                .graphicsLayer {
                    alpha = textAlpha.value
                    scaleX = textScale.value
                    scaleY = textScale.value
                }
        )
    }

    DisposableEffect(Unit) {
        onDispose {
            hajdePlayer.release()
            jedanPlayer.release()
        }
    }
}

