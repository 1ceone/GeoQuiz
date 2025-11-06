package com.example.geoquiz  // Замените на ваш реальный package name

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity

class MainActivity : ComponentActivity() {

    private lateinit var questionTextView: TextView
    private lateinit var trueButton: Button
    private lateinit var falseButton: Button
    private lateinit var nextButton: Button

    // База вопросов для викторины
    private val questionBank = listOf(
        Question("Москва - столица России?", true),
        Question("Волга впадает в Черное море?", false),
        Question("Эверест - самая высокая гора в мире?", true),
        Question("Австралия - самый большой континент?", false),
        Question("Солнце вращается вокруг Земли?", false),
        Question("Амазонка - самая длинная река в мире?", true),
        Question("Антарктида - самый холодный материк?", true),
        Question("Япония находится в Европе?", false)
    )

    private var currentIndex = 0
    private var score = 0
    private var isQuizFinished = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)  // Убедитесь, что ваш XML файл называется activity_main

        initializeViews()
        setupClickListeners()
        updateQuestion()
    }

    private fun initializeViews() {
        questionTextView = findViewById(R.id.question_text_view)
        trueButton = findViewById(R.id.true_button)
        falseButton = findViewById(R.id.false_button)
        nextButton = findViewById(R.id.next_button)
    }

    private fun setupClickListeners() {
        // Обработчик для кнопки True
        trueButton.setOnClickListener {
            if (!isQuizFinished) {
                checkAnswer(true)
                hideAnswerButtons()
            }
        }

        // Обработчик для кнопки False
        falseButton.setOnClickListener {
            if (!isQuizFinished) {
                checkAnswer(false)
                hideAnswerButtons()
            }
        }

        // Обработчик для кнопки Next
        nextButton.setOnClickListener {
            if (!isQuizFinished) {
                moveToNextQuestion()
            }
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
        // Скрываем кнопки ответов
        trueButton.visibility = android.view.View.GONE
        falseButton.visibility = android.view.View.GONE

        // Показываем кнопку Next
        nextButton.visibility = android.view.View.VISIBLE

        // Если это последний вопрос, показываем финальный счет
        if (currentIndex == questionBank.size - 1) {
            isQuizFinished = true
            showFinalScore()
            disableNextButton()
        }
    }
    private fun disableNextButton() {
        // Делаем кнопку невидимой и неактивной
        nextButton.visibility = android.view.View.GONE
        nextButton.isEnabled = false

        // Можно также изменить текст или добавить сообщение
        showToast("Тест завершен! Нажмите 'Restart' для начала заново.")
    }

    private fun enableNextButton() {
        nextButton.visibility = android.view.View.VISIBLE
        nextButton.isEnabled = true
    }

    private fun showAnswerButtons() {
        // Показываем кнопки ответов
        trueButton.visibility = android.view.View.VISIBLE
        falseButton.visibility = android.view.View.VISIBLE

        // Скрываем кнопку Next
        nextButton.visibility = android.view.View.GONE
    }

    private fun moveToNextQuestion() {
        if (currentIndex < questionBank.size - 1) {
            // Переход к следующему вопросу
            currentIndex++
            updateQuestion()
            showAnswerButtons()
        } else {
            // Если вопросы закончились, начинаем заново
            restartQuiz()
        }
    }

    private fun updateQuestion() {
        val currentQuestion = questionBank[currentIndex]
        val questionText = "Вопрос ${currentIndex + 1}/${questionBank.size}\n${currentQuestion.text}"
        questionTextView.text = questionText
    }

    private fun showFinalScore() {
        // Показываем результат после последнего вопроса
        val scoreMessage = "Тест завершен!\nВаш результат: $score/${questionBank.size}"

        // Обновляем TextView чтобы показать финальный результат
        questionTextView.text = "$scoreMessage\n\nНажмите 'Restart' для начала заново."
    }

    private fun restartQuiz() {
        // Сбрасываем викторину
        currentIndex = 0
        score = 0
        isQuizFinished = false
        updateQuestion()
        showAnswerButtons()
        enableNextButton()
        showToast("Тест начат заново!")
    }

    private fun updateUI() {
        // Обновляем интерфейс в зависимости от состояния викторины
        if (isQuizFinished) {
            disableNextButton()
        } else {
            enableNextButton()
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}

// Data class для хранения вопроса и ответа
data class Question(val text: String, val answer: Boolean)