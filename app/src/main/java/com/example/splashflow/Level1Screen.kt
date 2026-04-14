package com.example.splashflow

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import android.media.MediaPlayer
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.animation.animateColor
import androidx.compose.animation.*
import androidx.compose.ui.geometry.Offset
import kotlin.random.Random
import androidx.compose.foundation.Canvas


enum class AnswerPhase {
    IDLE,
    WRONG_SELECTED,
    SHOW_CORRECT
}
data class Particle(val offset: Offset, val color: Color)
@Composable
fun Level1Screen(onFinished: (Int) -> Unit) {

    var score by remember { mutableStateOf(0) }
    var message by remember { mutableStateOf("") }
    var textColor by remember { mutableStateOf(Color.Black) }
    var isLocked by remember { mutableStateOf(false) }
    var correctAnswer by remember { mutableStateOf(0) }
    var wrongStreak by remember { mutableStateOf(0) }
    val viewModel: AppViewModel = viewModel()
    val context = LocalContext.current
    var showIntro by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()
    var question by remember { mutableStateOf("") }
    var answers by remember { mutableStateOf(listOf<Int>()) }
    var correctStreak by remember { mutableStateOf(0) }
    var subMessage by remember { mutableStateOf("") }
    var answerPhase by remember { mutableStateOf(AnswerPhase.IDLE) }

    // 🎵 Zvuk
    LaunchedEffect(viewModel.soundEvent) {
        when (viewModel.soundEvent) {
            "correct" -> {
                val mp = MediaPlayer.create(context, R.raw.correct)
                mp?.start()
                mp?.setOnCompletionListener { it.release() }
            }

            "wrong" -> {
                val mp = MediaPlayer.create(context, R.raw.wrong)
                mp?.start()
                mp?.setOnCompletionListener { it.release() }
            }
        }
        viewModel.soundPlayed()
    }

    // Intro → prvo pitanje
    LaunchedEffect(showIntro) {
        if (showIntro) {
            val textLength = "ПОЧИЊЕ КВИЗ!".length
            val typingDuration = textLength * 120L

            delay(typingDuration + 2000) // ⏱ dodatna pauza (probaj 600–1200)

            showIntro = false
            val q = generateQuestion()
            question = "${q.first} + ${q.second} = ?"
            correctAnswer = q.first + q.second
            answers = generateAnswers(q.first, q.second)
        }
    }
    var selectedAnswer by remember { mutableStateOf<Int?>(null) }
    var showExplosion by remember { mutableStateOf(false) }
    fun onAnswerClick(selected: Int) {
        if (isLocked) return

        isLocked = true
        selectedAnswer = selected

        scope.launch {

            if (selected == correctAnswer) {
                // ✔ TAČNO
                textColor = Color(0xFF2E7D32)
                message = "БРАВО!"
                viewModel.playCorrectSound()
                showExplosion = true

                delay(1200)

                showExplosion = false
                score++
                correctStreak++
                if (correctStreak == 3) {
                    delay(500)
                    onFinished(score)
                    return@launch
                }
                wrongStreak = 0


                delay(2000) // 🟢 traje 2 sekunde

            } else {
                // ❌ POGREŠNO
                correctStreak = 0   // 🔥 RESET
                textColor = Color(0xFFBE0212)
                message = "Нетачно"
                subMessage = "3 грешке = -1 поен!"
                viewModel.playWrongSound()
                wrongStreak++

                if (wrongStreak >= 3) {
                    score--
                    message = "-1 поен!"
                    subMessage = ""
                    wrongStreak = 0
                }

                answerPhase = AnswerPhase.WRONG_SELECTED

                delay(2200)

                answerPhase = AnswerPhase.SHOW_CORRECT

                delay(1500) // 🔴 samo crveno


                delay(2000) // 🔴 + 🟢 zajedno
            }

            // 🔄 novo pitanje

            val q = generateQuestion()
            question = "${q.first} + ${q.second} = ?"
            correctAnswer = q.first + q.second
            answers = generateAnswers(q.first, q.second)

            // reset
            message = ""
            selectedAnswer = null
            isLocked = false
            answerPhase = AnswerPhase.IDLE
        }
    }

    // 🧠 UI
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A)) // 👈 tamna (modernija)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {


        Spacer(modifier = Modifier.height(40.dp))

        Text("НИВО 1", fontSize = 38.sp, color = Color.Red)

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Низ: $correctStreak / 3",
            fontSize = 20.sp
        )

        LinearProgressIndicator(
            progress = correctStreak / 3f,
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .height(10.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        // 🎬 INTRO
        if (showIntro) {
            val infiniteTransition = rememberInfiniteTransition(label = "")

            val color1 by infiniteTransition.animateColor(
                initialValue = Color(0xFF42A5F5),
                targetValue = Color(0xFF7E57C2),
                animationSpec = infiniteRepeatable(
                    animation = tween(2000),
                    repeatMode = RepeatMode.Reverse
                ),
                label = ""
            )

            val color2 by infiniteTransition.animateColor(
                initialValue = Color(0xFF81C784),
                targetValue = Color(0xFFFFB74D),
                animationSpec = infiniteRepeatable(
                    animation = tween(2000),
                    repeatMode = RepeatMode.Reverse
                ),
                label = ""
            )

            val brush = Brush.linearGradient(listOf(color1, color2))
            LaunchedEffect(Unit) {
                       delay( 1500) // Сачекамо да се испише + мала пауза од пола секунде

                val kviz = MediaPlayer.create(context, R.raw.kviz)
                kviz.start()
                kviz.setOnCompletionListener { it.release() }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(brush),
                contentAlignment = Alignment.Center
            ) {
                TypewriterText("ПОЧИЊЕ КВИЗ!", 120)
            }
        } else {

            // 📢 PORUKA
            Box(
                modifier = Modifier.height(60.dp),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.animation.AnimatedVisibility(
                    visible = message.isNotEmpty(),
                    enter = fadeIn() + scaleIn(initialScale = 0.8f),
                    exit = fadeOut() + scaleOut(targetScale = 0.8f)
                ) {
                    Text(
                        text = message,
                        fontSize = 42.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = textColor
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // ❓ PITANJE
            Card(
                modifier = Modifier.fillMaxWidth(0.9f),
                elevation = CardDefaults.cardElevation(8.dp)
            ) {
                androidx.compose.animation.AnimatedContent(
                    targetState = question,
                    label = ""
                ) { q ->
                    Text(
                        text = q,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 🔘 ODGOVORI
            answers.forEach { answer ->

                val bgColor = when {
                    !isLocked -> Color(0xFF1E3A5F)

                    answerPhase == AnswerPhase.WRONG_SELECTED &&
                            answer == selectedAnswer &&
                            answer != correctAnswer -> Color(0xFFE53935)

                    answerPhase == AnswerPhase.SHOW_CORRECT &&
                            answer == correctAnswer -> Color(0xFF4CAF50)

                    answerPhase == AnswerPhase.SHOW_CORRECT &&
                            answer == selectedAnswer &&
                            answer != correctAnswer -> Color(0xFFE53935)

                    selectedAnswer == correctAnswer &&
                            answer == correctAnswer -> Color(0xFF4CAF50)

                    else -> Color(0xFFB0BEC5)
                }

                var pressed by remember(answer) { mutableStateOf(false) }

                val scaleValue by animateFloatAsState(
                    targetValue = if (pressed) 0.8f else 1f,
                    label = ""
                )

                Button(
                    onClick = {
                        pressed = true
                        scope.launch {
                            delay(120)
                            onAnswerClick(answer)
                            delay(120)
                            pressed = false
                        }
                    },
                    enabled = !isLocked,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = bgColor,
                        contentColor = Color.White,
                        disabledContainerColor = bgColor,
                        disabledContentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth(0.7f)
                        .padding(6.dp)
                        .graphicsLayer {
                            scaleX = scaleValue
                            scaleY = scaleValue
                        },
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = when {
                            isLocked && answer == selectedAnswer && answer == correctAnswer -> "✔ $answer"
                            isLocked && answer == selectedAnswer && answer != correctAnswer -> "✖ $answer"
                            else -> answer.toString()
                        },
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // ⭐ POENI
            Text(
                text = "ПОЕНИ: $score",
                fontSize = 42.sp,
                color = Color.Red,
                fontWeight = FontWeight.Bold
            )

            if (subMessage.isNotEmpty()) {
                Text(
                    text = subMessage,
                    fontSize = 20.sp,
                    color = Color.DarkGray
                )
            }
        }
    }
    // 🔹 EXPLOSION PREKO
    if (showExplosion) {
        FireworksEffect(
            modifier = Modifier.fillMaxSize()
        )
    }
}
// ---------------- LOGIKA ----------------

fun generateQuestion(): Pair<Int, Int> {
    val a = (0..100).random()
    val b = (0..(100 - a)).random()
    return Pair(a, b)
}

fun generateAnswers(a: Int, b: Int): List<Int> {
    val correct = a + b
    val candidates = mutableSetOf<Int>()

    // 1. Додајемо варијације близу тачног одговора (+/- 1, 2, 3)
    val offsets = listOf(-1, 1, -2, 2, -3, 3)
    for (offset in offsets) {
        val candidate = correct + offset
        if (candidate in 0..100) candidates.add(candidate)
    }

    // 2. Додајемо варијације за десетицу (+/- 10)
    if (correct - 10 >= 0) candidates.add(correct - 10)
    if (correct + 10 <= 100) candidates.add(correct + 10)

    // 2.А) Додајемо варијације за две десетице (+/- 20)
    if (correct - 20 >= 0) candidates.add(correct - 20)
    if (correct + 20 <= 100) candidates.add(correct + 20)

    // 3. Додајемо неколико потпуно насумичних бројева (да попунимо фонд)
    while (candidates.size < 10) {
        candidates.add((10..100).random())
    }

    // Уклањамо тачан одговор из кандидата (за сваки случај) да бисмо га сигурно додали на крају
    candidates.remove(correct)

    // 4. Бирамо 3 насумична „нетачна“ одговора из нашег фонда кандидата
    val finalAnswers = candidates.shuffled().take(3).toMutableList()

    // 5. Додајемо тачан одговор и поново промешамо листу од 4 елемента
    finalAnswers.add(correct)
    return finalAnswers.shuffled()
}

@Composable
fun TypewriterText(text: String, delayPerChar: Long) {
    var visible by remember { mutableStateOf("") }

    LaunchedEffect(text) {
        visible = ""
        text.forEachIndexed { i, _ ->
            visible = text.substring(0, i + 1)
            delay(delayPerChar)
        }
    }

    Text(visible, fontSize = 36.sp, fontWeight = FontWeight.Bold)
}

@Composable
fun FireworksEffect(modifier: Modifier = Modifier) {

    val particles = remember { mutableStateListOf<Particle>() }
  //  val random = remember { Random(System.currentTimeMillis()) }
    val random = remember { Random.Default }

    LaunchedEffect(Unit) {
        while (true) {
            delay(200)

            val x = random.nextFloat()
            val y = random.nextFloat()

            val color = Color(
                red = random.nextFloat(),
                green = random.nextFloat(),
                blue = random.nextFloat(),
                alpha = 1f
            )

            particles.add(Particle(Offset(x, y), color))

            if (particles.size > 100) {
                particles.removeAt(0)
            }
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        particles.forEach { particle ->
            drawCircle(
                color = particle.color,
                radius = 28f + random.nextFloat() * 12f,
                center = Offset(
                    particle.offset.x * size.width,
                    particle.offset.y * size.height
                )
            )
        }
    }
}
