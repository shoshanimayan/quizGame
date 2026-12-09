package com.example.quizgame.networked

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

data class QuizData(
    var category: String = "",
    var id: String = "",
    var correctAnswer: String = "",
    var incorrectAnswers: List<String> = emptyList(),
    var question: Question = Question(),
    var tags: List<String> = emptyList(),
    var type: String = "",
    var difficulty: String = "",
    var regions: List<String> = emptyList(),
    var isNiche: Boolean = false
)

data class Question(
    var text: String = ""
)

private const val BASE_URL = "https://the-trivia-api.com/v2/"

interface APIService {
    @GET("questions")
    suspend fun getQuizQuestions(@Query("limit") number: Int): List<QuizData>

    companion object {
        @Volatile
        private var apiService: APIService? = null

        fun getInstance(): APIService {
            return apiService ?: synchronized(this) {
                apiService ?: Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                    .create(APIService::class.java)
                    .also { apiService = it }
            }
        }
    }
}