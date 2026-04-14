package com.example.splashflow.ui.theme

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import kotlinx.coroutines.delay
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.scale
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.example.splashflow.R

enum class Cell {
    EMPTY, X, O
}

enum class GamePhase {
    PLAYING,
    ROUND_END,
    FINAL
}

@Composable
fun TicTacToeScreen(onExit: () -> Unit) {

    val winningCombinations = listOf(
        listOf(0, 1, 2),
        listOf(3, 4, 5),
        listOf(6, 7, 8),
        listOf(0, 3, 6),
        listOf(1, 4, 7),
        listOf(2, 5, 8),
        listOf(0, 4, 8),
        listOf(2, 4, 6)
    )

    var board by remember { mutableStateOf(List(9) { Cell.EMPTY }) }

    var playerWins by remember { mutableFloatStateOf(0f) }
    var robotWins by remember { mutableFloatStateOf(0f) }
    var draws by remember { mutableIntStateOf(0) }

    var round by remember { mutableIntStateOf(1) }
    var phase by remember { mutableStateOf(GamePhase.PLAYING) }

    var playerStarts by remember { mutableStateOf(listOf(true, false).random()) }
    var isPlayerTurn by remember { mutableStateOf(playerStarts) }

    var winningCells by remember { mutableStateOf<List<Int>>(emptyList()) }
    var resultType by remember { mutableStateOf("") }

    // 🧠 DRAW CHECK
    fun isDraw(b: List<Cell>): Boolean {
        val isFull = b.all { it != Cell.EMPTY }
        val hasWinner = winningCombinations.any { combo ->
            val (a, c, d) = combo

            b[a] != Cell.EMPTY &&
                    b[a] == b[c] &&
                    b[a] == b[d]
        }
        return isFull && !hasWinner
    }

    // 🧠 WIN CHECK
    fun checkWinner(b: List<Cell>): Cell? {
        for (combo in winningCombinations) {
            val (a, b2, c) = combo

            if (b[a] != Cell.EMPTY &&
                b[a] == b[b2] &&
                b[a] == b[c]
            ) {
                winningCells = combo
                return b[a]
            }
        }
        return null
    }

    // 🤖 AI
    fun robotMove(b: List<Cell>): Int {
        val empty = b.mapIndexedNotNull { i, c ->
            if (c == Cell.EMPTY) i else null
        }
        return empty.random()
    }

    // 🤖 ROBOT FLOW
    LaunchedEffect(board, isPlayerTurn, phase) {

        if (!isPlayerTurn && phase == GamePhase.PLAYING) {

            delay(800)

            if (board.any { it == Cell.EMPTY }) {

                val move = robotMove(board)
                val newBoard = board.toMutableList()
                newBoard[move] = Cell.O
                board = newBoard
            }

            val winner = checkWinner(board)

            if (winner != null) {

                when (winner) {
                    Cell.X -> playerWins++
                    Cell.O -> robotWins++
                    Cell.EMPTY -> {}
                }

                phase = if (round == 3) GamePhase.FINAL else GamePhase.ROUND_END

            } else if (isDraw(board)) {

                draws++
                playerWins += 0.5f
                robotWins += 0.5f
                winningCells = emptyList()

                phase = if (round == 3) GamePhase.FINAL else GamePhase.ROUND_END

            } else {
                isPlayerTurn = true
            }
        }
    }

    // 🎨 UI
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text("Рунда $round / 3", fontSize = 52.sp)

        Spacer(Modifier.height(12.dp))

        Text("Ти: $playerWins   Робот: $robotWins", fontSize = 38.sp)

  //      Spacer(Modifier.height(20.dp))

        // 🎮 BOARD
        for (row in 0..2) {
            Row {
                for (col in 0..2) {

                    val index = row * 3 + col
                    val isWinning = winningCells.contains(index)

                    val scale = remember { Animatable(0.5f) }

                    LaunchedEffect(board[index]) {
                        if (board[index] != Cell.EMPTY) {
                            scale.snapTo(0.5f)
                            scale.animateTo(2.4f, tween(500))
                            scale.animateTo(1.2f, tween(300))
                        }
                    }

                    Button(
                        onClick = {

                            if (board[index] == Cell.EMPTY &&
                                isPlayerTurn &&
                                phase == GamePhase.PLAYING
                            ) {

                                val newBoard = board.toMutableList()
                                newBoard[index] = Cell.X
                                board = newBoard

                                val winner = checkWinner(board)

                                if (winner != null) {

                                    when (winner) {
                                        Cell.X -> playerWins++
                                        Cell.O -> robotWins++
                                        Cell.EMPTY -> {}
                                    }

                                    phase = if (round == 3)
                                        GamePhase.FINAL
                                    else
                                        GamePhase.ROUND_END

                                } else if (isDraw(board)) {

                                    draws++
                                    playerWins += 0.5f
                                    robotWins += 0.5f
                                    winningCells = emptyList()

                                    phase = if (round == 3)
                                        GamePhase.FINAL
                                    else
                                        GamePhase.ROUND_END

                                } else {
                                    isPlayerTurn = false
                                }
                            }
                        },

                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isWinning)
                                Color(0xFFFFD54F)
                            else
                                Color.Gray
                        ),

                        modifier = Modifier
                            .size(100.dp)
                            .padding(4.dp)
                            .background(
                                if (isWinning) Color.Yellow else Color.Gray
                            )

                    ) {

                        Text(
                            text = when (board[index]) {
                                Cell.X -> "X"
                                Cell.O -> "O"
                                else -> ""
                            },
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.scale(scale.value),
                            color = when (board[index]) {
                                Cell.X -> Color.Blue
                                Cell.O -> Color.Red
                                else -> Color.Unspecified
                            }
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        if (phase == GamePhase.PLAYING) {
            Text(
                text = if (isPlayerTurn)
                    "👉 Ти си на потезу"
                else
                    "🤖 Робот размишља...",
                fontSize = 38.sp,
                fontWeight = FontWeight.Bold,
                color = if (isPlayerTurn) Color.Blue else Color.Magenta
            )
        }

    //    Spacer(Modifier.height(20.dp))

        // 🔁 NEXT ROUND
        if (phase == GamePhase.ROUND_END) {

            Button(
                onClick = {
                    round++
                    board = List(9) { Cell.EMPTY }
                    winningCells = emptyList()
                    phase = GamePhase.PLAYING
                    playerStarts = !playerStarts
                    isPlayerTurn = playerStarts
                },
                modifier = Modifier
                    .width(250.dp)
                    .height(70.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Blue,
                    contentColor = Color.White
                )
            ) {
                Text("Следећа рунда", fontSize = 28.sp)
            }
        }

        // 🏁 FINAL
        if (phase == GamePhase.FINAL) {

      //      Spacer(Modifier.height(20.dp))

            Text(
                when {
                    playerWins > robotWins -> "Победио си! 🏆"
                    robotWins > playerWins -> "Робот побеђује 🤖"
                    else -> "Нерешено 😄"
                },
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )

         //   Spacer(Modifier.height(20.dp))
         //   showResultImage = true

            resultType = when {
                playerWins > robotWins -> "player"
                robotWins > playerWins -> "robot"
                else -> "draw"
            }


        //        Spacer(Modifier.height(20.dp))

                val image = when (resultType) {
                    "player" -> R.drawable.igrac
                    "robot" -> R.drawable.robot
                    else -> R.drawable.nereseno
                }

                Image(
                    painter = painterResource(id = image),
                    contentDescription = null,
                    modifier = Modifier.size(390.dp)
                )

            Button(
                onClick = onExit,
                modifier = Modifier
                    .width(250.dp)
                    .height(70.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Blue,
                    contentColor = Color.White
                )
            ) {
                Text("Назад на квиз", fontSize = 28.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
