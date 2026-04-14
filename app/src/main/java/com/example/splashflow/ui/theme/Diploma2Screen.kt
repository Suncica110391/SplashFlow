package com.example.splashflow.ui.theme

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.media.MediaPlayer
import kotlinx.coroutines.delay
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import com.example.splashflow.FireworksEffect
import com.example.splashflow.R

@Composable
fun Diploma2Screen(score: Int, onRestart: () -> Unit) {

    val context = LocalContext.current
    var showCelebration by remember { mutableStateOf(true) }
    var showCertificate by remember { mutableStateOf(false) }

    // 🎵 + animacija flow
    LaunchedEffect(Unit) {

        // 👏 applause
        val applause = MediaPlayer.create(context, R.raw.applause)
        applause.start()
        applause.setOnCompletionListener { it.release() }

        delay(3000)
        showCelebration = false

        // 🎺 fanfare
        val fanfare = MediaPlayer.create(context, R.raw.fanfaras)
        fanfare.start()
        fanfare.setOnCompletionListener { it.release() }

        showCertificate = true
    }

    Box(modifier = Modifier.fillMaxSize()) {

        if (showCelebration) {
            FireworksEffect()

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "БРАВО!",
                    fontSize = 48.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFFFD700)
                )
            }
        }

        if (showCertificate) {

            // 📜 POZADINA (slika diplome)
            Image(
                painter = painterResource(id = R.drawable.diploma),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth(1.0f)
                    .padding(16.dp)
                    .clip(RoundedCornerShape(16.dp)),   // 👈 OVO
             //       .shadow(8.dp),                     // 👈 I OVO
                contentScale = ContentScale.Fit
            )

            // 📝 TEKST PREKO
            Column(
                modifier = Modifier
                    //    .background(Color(0x3F0F172A)) // 👈 tamna (modernija)
                    .background(Color(0x36000000))   // 👈 svetlija
                    .fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(270.dp))
                Text(
                    text = "Браво, Лука!",
                    fontSize = 45.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF3E2723)
                )

                //    Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "Освојио си",
                    fontSize = 45.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF3E2723)
                )
                Text(
                    text = "и други ниво!",
                    fontSize = 45.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF3E2723)
                )
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "Освојени поени: $score",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
                LaunchedEffect(Unit) {
                    //   delay( 500) // Сачекамо да се испише + мала пауза од пола секунде

                    val nivo1 = MediaPlayer.create(context, R.raw.pohvala2)
                    nivo1.start()
                    nivo1.setOnCompletionListener { it.release() }
                }
                Spacer(modifier = Modifier.height(40.dp))

                Button(onClick = onRestart,
                 modifier = Modifier
                    .width(250.dp)
                    .height(70.dp)) {
                    Text("Наградна игра 🎁",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
