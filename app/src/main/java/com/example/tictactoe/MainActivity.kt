package com.example.tictactoe

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity

class MainActivity : ComponentActivity() {

    private lateinit var buttons: List<Button>
    private lateinit var statusText: TextView
    private lateinit var modeText: TextView
    private lateinit var resetButton: Button
    private lateinit var welcomeText: TextView
    private lateinit var startButton: Button
    private lateinit var friendButton: Button
    private lateinit var computerButton: Button
    private lateinit var menuContainer: LinearLayout
    private lateinit var gameContainer: LinearLayout

    private var currentPlayer = "X"
    private var gameOver = false
    private var vsComputer = false

    private val winLines = listOf(
        listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
        listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
        listOf(0, 4, 8), listOf(2, 4, 6)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        statusText = findViewById(R.id.statusText)
        modeText = findViewById(R.id.modeText)
        resetButton = findViewById(R.id.resetButton)
        welcomeText = findViewById(R.id.welcomeText)
        startButton = findViewById(R.id.startButton)
        friendButton = findViewById(R.id.friendButton)
        computerButton = findViewById(R.id.computerButton)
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
        resetButton.setOnClickListener { resetGame() }
        startButton.setOnClickListener { showMenu() }
        friendButton.setOnClickListener { startGame(false) }
        computerButton.setOnClickListener { startGame(true) }
    }

    private fun showMenu() {
        welcomeText.visibility = View.GONE
        startButton.visibility = View.GONE
        menuContainer.visibility = View.VISIBLE
    }

    private fun startGame(computerMode: Boolean) {
        vsComputer = computerMode
        modeText.text = if (computerMode) "Playing the computer" else "Playing with a friend"
        menuContainer.visibility = View.GONE
        gameContainer.visibility = View.VISIBLE
        resetGame()
    }

    private fun onCellClicked(button: Button) {
        if (gameOver || button.text.isNotEmpty()) return

        button.text = currentPlayer

        if (hasWon()) {
            statusText.text = "Player $currentPlayer wins!"
            gameOver = true
        } else if (buttons.all { it.text.isNotEmpty() }) {
            statusText.text = "It's a draw!"
            gameOver = true
        } else {
            currentPlayer = if (currentPlayer == "X") "O" else "X"
            statusText.text = "Player $currentPlayer's turn"
        }
    }

    private fun hasWon(): Boolean {
        return winLines.any { line ->
            val a = buttons[line[0]].text
            a.isNotEmpty() && a == buttons[line[1]].text && a == buttons[line[2]].text
        }
    }

    private fun resetGame() {
        buttons.forEach { it.text = "" }
        currentPlayer = "X"
        gameOver = false
        statusText.text = "Player X's turn"
    }
}