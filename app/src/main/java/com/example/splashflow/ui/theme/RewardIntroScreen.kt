package com.example.splashflow.ui.theme

import android.media.MediaPlayer
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalContext
import com.example.splashflow.R
import kotlinx.coroutines.delay

@Composable
fun RewardIntroScreen(onStartGame: () -> Unit) {

    val context = LocalContext.current

    LaunchedEffect(Unit) {

        // 🔊 (opciono) zvuk robota
        val sound = MediaPlayer.create(context, R.raw.robot_voice)
        sound.start()
        sound.setOnCompletionListener { it.release() }

        delay(6000) // ⏳ trajanje intro ekrana
        onStartGame()
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {

        Column(horizontalAlignment = Alignment.CenterHorizontally) {

            Image(
                painter = painterResource(id = R.drawable.robot_intro2),
                contentDescription = null,
                modifier = Modifier.size(400.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Хеј! 🤖",
                fontSize = 40.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Играћеш против мене!",
                fontSize = 36.sp
            )
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Једва чекам 😄",
                fontSize = 40.sp
            )
        }
    }
}