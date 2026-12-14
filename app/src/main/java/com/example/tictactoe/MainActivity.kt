package com.example.tictactoe

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.ComponentActivity

class MainActivity : ComponentActivity() {

    private lateinit var buttons: List<Button>
    private lateinit var statusText: TextView
    private lateinit var resetButton: Button

    private var currentPlayer = "X"
    private var gameOver = false

    private val winLines = listOf(
        listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
        listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
        listOf(0, 4, 8), listOf(2, 4, 6)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        statusText = findViewById(R.id.statusText)
        resetButton = findViewById(R.id.resetButton)
        buttons = listOf(
            findViewById(R.id.btn0), findViewById(R.id.btn1), findViewById(R.id.btn2),
            findViewById(R.id.btn3), findViewById(R.id.btn4), findViewById(R.id.btn5),
            findViewById(R.id.btn6), findViewById(R.id.btn7), findViewById(R.id.btn8)
        )

        for (button in buttons) {
            button.setOnClickListener { onCellClicked(button) }
        }
        resetButton.setOnClickListener { resetGame() }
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