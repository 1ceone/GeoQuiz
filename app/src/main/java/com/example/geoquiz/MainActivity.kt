package com.example.geoquiz

import android.app.AlertDialog
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {

    private lateinit var questionTextView: TextView
    private lateinit var trueButton: Button
    private lateinit var falseButton: Button
    private lateinit var nextButton: Button
    private lateinit var restartButton: Button

    private val questionBank = listOf(
        Question("Москва - столица России?", true),
        Question("Волга впадает в Черное море?", false),
        Question("Эверест - самая высокая гора в мире?", true),
        Question("Австралия - самый большой континент?", false),
        Question("Солнце вращается вокруг Земли?", false),
        Question("Амазонка - самая длинная река в мире?", true)
    )

    private var currentIndex = 0
    private var score = 0
    private var isQuizFinished = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initializeViews()
        setupClickListeners()
        updateQuestion()
    }

    private fun initializeViews() {
        questionTextView = findViewById(R.id.question_text_view)
        trueButton = findViewById(R.id.true_button)
        falseButton = findViewById(R.id.false_button)
        nextButton = findViewById(R.id.next_button)
        restartButton = findViewById(R.id.restart_button)
    }

    private fun setupClickListeners() {
        trueButton.setOnClickListener {
            if (!isQuizFinished) {
                checkAnswer(true)
                hideAnswerButtons()
            }
        }

        falseButton.setOnClickListener {
            if (!isQuizFinished) {
                checkAnswer(false)
                hideAnswerButtons()
            }
        }

        nextButton.setOnClickListener {
            if (!isQuizFinished) {
                moveToNextQuestion()
            }
        }

        restartButton.setOnClickListener {
            restartQuiz()
        }
    }

    private fun checkAnswer(userAnswer: Boolean) {
        val correctAnswer = questionBank[currentIndex].answer

        if (userAnswer == correctAnswer) {
            score++
            showToast("Правильно! ✅")
        } else {
            showToast("Неправильно! ❌")
        }
    }

    private fun hideAnswerButtons() {
        trueButton.visibility = android.view.View.GONE
        falseButton.visibility = android.view.View.GONE

        // Проверяем, является ли это последним вопросом
        if (currentIndex == questionBank.size - 1) {
            isQuizFinished = true
            disableNextButton()
            showResultDialog() // Показываем всплывающую панель с результатами
        } else {
            nextButton.visibility = android.view.View.VISIBLE
        }
    }

    private fun showResultDialog() {
        // Создаем кастомное диалоговое окно
        val dialogView = layoutInflater.inflate(R.layout.dialog_result, null)

        val resultText = dialogView.findViewById<TextView>(R.id.result_text)
        val resultPercentage = dialogView.findViewById<TextView>(R.id.result_percentage)
        val restartDialogButton = dialogView.findViewById<Button>(R.id.restart_dialog_button)
        val closeDialogButton = dialogView.findViewById<Button>(R.id.close_dialog_button)

        // Рассчитываем процент правильных ответов
        val percentage = (score.toDouble() / questionBank.size * 100).toInt()

        // Устанавливаем результаты
        resultText.text = "Правильных ответов: $score из ${questionBank.size}"
        resultPercentage.text = "$percentage%"

        // Меняем цвет процентов в зависимости от результата
        when {
            percentage >= 80 -> resultPercentage.setTextColor(Color.GREEN)
            percentage >= 60 -> resultPercentage.setTextColor(Color.YELLOW)
            else -> resultPercentage.setTextColor(Color.RED)
        }

        // Создаем диалог
        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(false) // Запрещаем закрытие по клику вне диалога
            .create()

        // Обработчики кнопок диалога
        restartDialogButton.setOnClickListener {
            dialog.dismiss()
            restartQuiz()
        }

        closeDialogButton.setOnClickListener {
            dialog.dismiss()
            // После закрытия диалога показываем кнопку перезапуска
            restartButton.visibility = android.view.View.VISIBLE
        }

        // Показываем диалог
        dialog.show()
    }

    private fun disableNextButton() {
        nextButton.visibility = android.view.View.GONE
        nextButton.isEnabled = false
    }

    private fun enableNextButton() {
        nextButton.visibility = android.view.View.VISIBLE
        nextButton.isEnabled = true
    }

    private fun showAnswerButtons() {
        trueButton.visibility = android.view.View.VISIBLE
        falseButton.visibility = android.view.View.VISIBLE
        nextButton.visibility = android.view.View.GONE
    }

    private fun moveToNextQuestion() {
        if (currentIndex < questionBank.size - 1) {
            currentIndex++
            updateQuestion()
            showAnswerButtons()
        }
    }

    private fun updateQuestion() {
        val currentQuestion = questionBank[currentIndex]
        val questionText = "Вопрос ${currentIndex + 1}/${questionBank.size}\n${currentQuestion.text}"
        questionTextView.text = questionText
    }

    private fun restartQuiz() {
        currentIndex = 0
        score = 0
        isQuizFinished = false
        updateQuestion()
        showAnswerButtons()
        enableNextButton()
        restartButton.visibility = android.view.View.GONE // Скрываем кнопку перезапуска
        showToast("Тест начат заново!")
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}

data class Question(val text: String, val answer: Boolean)