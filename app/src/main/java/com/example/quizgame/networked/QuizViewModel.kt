package com.example.quizgame.networked

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class QuizViewModel : ViewModel() {
    val quizList = mutableStateListOf<QuizData>()
    var errorMsg: String by mutableStateOf("")
    var index: Int by mutableStateOf(0)
    var correctCount: Int by mutableStateOf(0)
    var wrongCount: Int by mutableStateOf(0)

    fun getQuizList(number: Int) {
        viewModelScope.launch {
            errorMsg = ""
            val apiService = APIService.getInstance()
            try {
                val questions = apiService.getQuizQuestions(number)
                quizList.clear()
                quizList.addAll(questions)
                index = 0
            } catch (e: Exception) {
                errorMsg = e.message ?: "Failed to load quiz questions"
            }
        }
    }

    fun getCurrentQuestion(): QuizData? = quizList.getOrNull(index)

    fun reset() {
        quizList.clear()
        index = 0
        correctCount = 0
        wrongCount = 0
        errorMsg = ""
    }

    fun getQuestionCount(): Int = quizList.size
}