package com.example.tictactoe

import android.os.Bundle
import android.os.CountDownTimer
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity

class MainActivity : ComponentActivity() {

    private lateinit var buttons: List<Button>
    private lateinit var statusText: TextView
    private lateinit var levelText: TextView
    private lateinit var timerText: TextView
    private lateinit var welcomeText: TextView
    private lateinit var startButton: Button
    private lateinit var nextLevelButton: Button
    private lateinit var menuContainer: LinearLayout
    private lateinit var gameContainer: LinearLayout

    private var currentPlayer = "X"
    private var gameOver = false
    private var vsComputer = false
    private var level = 1
    private var timer: CountDownTimer? = null

    private val winLines = listOf(
        listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
        listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
        listOf(0, 4, 8), listOf(2, 4, 6)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        statusText = findViewById(R.id.statusText)
        levelText = findViewById(R.id.levelText)
        timerText = findViewById(R.id.timerText)
        welcomeText = findViewById(R.id.welcomeText)
        startButton = findViewById(R.id.startButton)
        nextLevelButton = findViewById(R.id.nextLevelButton)
        menuContainer = findViewById(R.id.menuContainer)
        gameContainer = findViewById(R.id.gameContainer)

        buttons = listOf(
            findViewById(R.id.btn0), findViewById(R.id.btn1), findViewById(R.id.btn2),
            findViewById(R.id.btn3), findViewById(R.id.btn4), findViewById(R.id.btn5),
            findViewById(R.id.btn6), findViewById(R.id.btn7), findViewById(R.id.btn8)
        )
        for (button in buttons) {
            button.setOnClickListener { onCellClicked(button) }
        }

        startButton.setOnClickListener { showScreen(menuContainer) }
        findViewById<Button>(R.id.friendButton).setOnClickListener { startMatch(false) }
        findViewById<Button>(R.id.computerButton).setOnClickListener { startMatch(true) }
        findViewById<Button>(R.id.menuBackButton).setOnClickListener { showWelcome() }
        findViewById<Button>(R.id.resetButton).setOnClickListener {
            level = 1
            resetGame()
        }
        findViewById<Button>(R.id.backButton).setOnClickListener {
            timer?.cancel()
            showScreen(menuContainer)
        }
        nextLevelButton.setOnClickListener {
            level++
            resetGame()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        timer?.cancel()
    }

    private fun showWelcome() {
        welcomeText.visibility = View.VISIBLE
        startButton.visibility = View.VISIBLE
        menuContainer.visibility = View.GONE
        gameContainer.visibility = View.GONE
    }

    private fun showScreen(screen: LinearLayout) {
        welcomeText.visibility = View.GONE
        startButton.visibility = View.GONE
        menuContainer.visibility = View.GONE
        gameContainer.visibility = View.GONE
        screen.visibility = View.VISIBLE
    }

    private fun startMatch(computer: Boolean) {
        vsComputer = computer
        level = 1
        showScreen(gameContainer)
        resetGame()
    }

    private fun onCellClicked(button: Button) {
        if (gameOver || button.text.isNotEmpty()) return
        if (vsComputer && currentPlayer == "O") return
        timer?.cancel()
        timerText.text = ""
        playMove(button)
        if (vsComputer && !gameOver && currentPlayer == "O") {
            computerMove()
        }
    }

    private fun playMove(button: Button) {
        button.text = currentPlayer
        if (hasWon()) {
            gameOver = true
            if (vsComputer && currentPlayer == "X") {
                if (level < 5) {
                    statusText.text = "You win level $level!"
                    nextLevelButton.visibility = View.VISIBLE
                } else {
                    statusText.text = "You beat all 5 levels! Champion!"
                }
            } else if (vsComputer) {
                statusText.text = "Computer wins. Try again!"
            } else {
                statusText.text = "Player $currentPlayer wins!"
            }
        } else if (buttons.all { it.text.isNotEmpty() }) {
            gameOver = true
            if (vsComputer && level in 3..4) {
                statusText.text = "Draw! You can go up a level."
                nextLevelButton.visibility = View.VISIBLE
            } else if (vsComputer && level == 5) {
                statusText.text = "Draw against level 5. Well played!"
            } else {
                statusText.text = "It's a draw!"
            }
        } else {
            currentPlayer = if (currentPlayer == "X") "O" else "X"
            statusText.text = "Player $currentPlayer's turn"
        }
    }

    private fun computerMove() {
        val index = when (level) {
            1 -> randomMove()
            2 -> findLineMove("O") ?: findLineMove("X") ?: randomMove()
            else -> bestMove()
        }
        playMove(buttons[index])
        if (!gameOver) startTimerIfNeeded()
    }

    private fun randomMove(): Int {
        return buttons.indices.filter { buttons[it].text.isEmpty() }.random()
    }

    private fun findLineMove(player: String): Int? {
        for (line in winLines) {
            val marks = line.map { buttons[it].text.toString() }
            if (marks.count { it == player } == 2 && marks.count { it.isEmpty() } == 1) {
                return line[marks.indexOf("")]
            }
        }
        return null
    }

    private fun bestMove(): Int {
        val board = Array(9) { buttons[it].text.toString() }
        var bestScore = Int.MIN_VALUE
        var move = randomMove()
        for (i in 0..8) {
            if (board[i].isEmpty()) {
                board[i] = "O"
                val score = minimax(board, false)
                board[i] = ""
                if (score > bestScore) {
                    bestScore = score
                    move = i
                }
            }
        }
        return move
    }

    private fun minimax(board: Array<String>, computerTurn: Boolean): Int {
        val winner = winnerOf(board)
        if (winner == "O") return 1
        if (winner == "X") return -1
        if (board.all { it.isNotEmpty() }) return 0

        var best = if (computerTurn) Int.MIN_VALUE else Int.MAX_VALUE
        for (i in 0..8) {
            if (board[i].isEmpty()) {
                board[i] = if (computerTurn) "O" else "X"
                val score = minimax(board, !computerTurn)
                board[i] = ""
                best = if (computerTurn) maxOf(best, score) else minOf(best, score)
            }
        }
        return best
    }

    private fun winnerOf(board: Array<String>): String {
        for (line in winLines) {
            val a = board[line[0]]
            if (a.isNotEmpty() && a == board[line[1]] && a == board[line[2]]) return a
        }
        return ""
    }

    private fun hasWon(): Boolean {
        return winnerOf(Array(9) { buttons[it].text.toString() }).isNotEmpty()
    }

    private fun startTimerIfNeeded() {
        timer?.cancel()
        if (vsComputer && level >= 4 && !gameOver) {
            timer = object : CountDownTimer(5000, 1000) {
                override fun onTick(millisUntilFinished: Long) {
                    timerText.text = "Time left: ${millisUntilFinished / 1000 + 1}"
                }

                override fun onFinish() {
                    if (!gameOver) {
                        timerText.text = ""
                        statusText.text = "Time's up! Computer wins."
                        gameOver = true
                    }
                }
            }.start()
        } else {
            timerText.text = ""
        }
    }

    private fun resetGame() {
        timer?.cancel()
        timerText.text = ""
        for (button in buttons) button.text = ""
        currentPlayer = "X"
        gameOver = false
        nextLevelButton.visibility = View.GONE
        levelText.text = if (vsComputer) "Level $level" else "Two players"
        statusText.text = "Player X's turn"
        if (vsComputer && level == 5) {
            currentPlayer = "O"
            statusText.text = "Computer starts"
            computerMove()
        } else {
            startTimerIfNeeded()
        }
    }
}