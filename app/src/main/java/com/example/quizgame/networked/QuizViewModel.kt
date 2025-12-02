package com.example.quizgame.networked


import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf

import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class QuizViewModel : ViewModel()
{
    var quizList=  mutableStateListOf<QuizData>()
    var errorMsg : String by mutableStateOf("")
    var index : Int by mutableStateOf(0);
    var correctCount : Int by mutableStateOf(0);
    var wrongCount : Int by mutableStateOf(0);



    fun getQuizList( number: Int) {
        viewModelScope.launch {
            val apiService = APIService.getInstance()
            try {
                quizList.clear()
                quizList.addAll(apiService.getQuizQuestions(number))

            } catch (e: Exception) {
                errorMsg = e.message.toString()
            }
        }
    }

    fun getCurrentQuestion(): QuizData?{
        if(!quizList.isEmpty()) {

            return quizList[index];
        }
        else
        {
            return null;
        }
    }

    fun reset()
    {
        quizList.clear();
        index=0;
        correctCount=0;
        wrongCount=0;
    }

    fun getQuestionCount(): Int
    {
        if(!quizList.isEmpty()) {
            return quizList.size;
        }
        else
        {
            return 0;
        }
    }


}