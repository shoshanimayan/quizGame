package com.example.quizgame.networked

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query


data class QuizData
    (
    var category: String,
    var id : String,
    var correctAnswer: String,
    var incorrectAnswers : List<String>,
    var question : question,
    var tags: List<String>,
    var type: String,
    var difficulty : String,
    var regions :  List<String>,
    var isNiche: Boolean,)


data class question(
    var text: String
)

const val URL = "https://the-trivia-api.com/v2/"

interface APIService {
    @GET("questions")

    suspend fun getQuizQuestions(@Query("limit") number: Int): List<QuizData>

    companion object {
        var apiService: APIService? = null
        fun getInstance(): APIService {
            if (apiService == null) {
                apiService = Retrofit.Builder()
                    .baseUrl(URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build().create(APIService::class.java)
            }
            return apiService!!
        }
    }
}