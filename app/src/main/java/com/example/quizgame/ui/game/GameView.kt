package com.example.quizgame.ui.game

import android.annotation.SuppressLint
import android.media.MediaPlayer
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults.topAppBarColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.xr.compose.platform.LocalSpatialCapabilities
import androidx.xr.compose.spatial.Orbiter
import androidx.xr.compose.spatial.OrbiterPosition
import androidx.xr.compose.subspace.layout.SpatialRoundedCornerShape
import com.example.quizgame.R
import com.example.quizgame.networked.QuizData
import com.example.quizgame.networked.QuizViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("RestrictedApi")
@Composable
fun GameView(
    quizObj: QuizViewModel,
    modifier: Modifier = Modifier,
    countDownTime: Int,
    navBack: () -> Unit
) {
    val context = LocalContext.current
    val isSpatialUiEnabled = LocalSpatialCapabilities.current.isSpatialUiEnabled

    val quiz by remember { mutableStateOf(quizObj) }
    var currentAnswer by remember { mutableStateOf("") }
    var currentQuestion by remember { mutableStateOf("") }
    val currentOptions = remember { mutableStateListOf("", "", "", "") }
    var timer by remember { mutableFloatStateOf(countDownTime.toFloat()) }
    var gameDone by remember { mutableStateOf(false) }

    val failSound = remember { MediaPlayer.create(context, R.raw.fail) }
    val successSound = remember { MediaPlayer.create(context, R.raw.success) }

    fun playFailSound() {
        failSound?.let { player ->
            player.seekTo(0)
            if (!player.isPlaying) {
                player.start()
            }
        }
    }

    fun playSuccessSound() {
        successSound?.let { player ->
            player.seekTo(0)
            if (!player.isPlaying) {
                player.start()
            }
        }
    }

    fun setQuestion() {
        val currentDetails: QuizData? = quiz.getCurrentQuestion()
        if (currentDetails != null) {
            currentAnswer = currentDetails.correctAnswer
            currentQuestion = currentDetails.question.text

            for ((index, item) in currentDetails.incorrectAnswers.withIndex()) {
                currentOptions[index] = item
            }
            currentOptions[3] = currentDetails.correctAnswer
            currentOptions.shuffle()
        }
    }

    fun nextQuestion() {
        quiz.index += 1
        setQuestion()
        timer = countDownTime.toFloat()
    }

    fun checkIfGameProgress() {
        if (quiz.index + 1 < quiz.getQuestionCount()) {
            nextQuestion()
        } else {
            gameDone = true
        }
    }

    fun checkAnswer(answer: String) {
        if (answer == currentAnswer) {
            playSuccessSound()
            quiz.correctCount += 1
        } else {
            playFailSound()
            quiz.wrongCount += 1
        }
        checkIfGameProgress()
    }

    DisposableEffect(Unit) {
        onDispose {
            failSound?.release()
            successSound?.release()
        }
    }

    LaunchedEffect(Unit) {
        setQuestion()
        while (!gameDone) {
            timer -= 0.1f
            if (timer <= 0f) {
                quiz.wrongCount += 1
                playFailSound()
                checkIfGameProgress()
            }
            delay(100L)
        }
    }

    Surface {
        if (isSpatialUiEnabled) {
            if (gameDone) {
                Column(
                    modifier = modifier
                        .fillMaxWidth()
                        .fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Quiz Complete!",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(25.dp),
                        fontSize = 50.sp,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "you got ${quiz.wrongCount} questions wrong, and ${quiz.correctCount} correct",
                        modifier = Modifier
                            .padding(20.dp)
                            .fillMaxWidth(),
                        fontSize = 40.sp,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = navBack,
                        modifier = Modifier.padding(10.dp)
                    ) {
                        Text(text = "press to return to menu", fontSize = 30.sp)
                    }
                }
            } else {
                Scaffold(modifier = modifier.fillMaxSize()) { padding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        LinearProgressIndicator(
                            progress = { 1f - (timer / countDownTime) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(0.01f),
                            gapSize = 1.dp
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(0.25f)
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            BasicText(
                                text = currentQuestion,
                                modifier = Modifier.fillMaxWidth(),
                                autoSize = TextAutoSize.StepBased(),
                                color = { Color.White },
                                style = TextStyle(textAlign = TextAlign.Center)
                            )
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                            ) {
                                Button(
                                    onClick = { checkAnswer(currentOptions[0]) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .padding(4.dp),
                                    shape = RoundedCornerShape(25.dp)
                                ) {
                                    BasicText(
                                        text = currentOptions[0],
                                        modifier = Modifier.fillMaxWidth(),
                                        autoSize = TextAutoSize.StepBased(
                                            minFontSize = 10.sp,
                                            maxFontSize = 60.sp,
                                            stepSize = 5.sp
                                        ),
                                        maxLines = 2,
                                        color = { Color.White },
                                        style = TextStyle(textAlign = TextAlign.Center)
                                    )
                                }
                                Button(
                                    onClick = { checkAnswer(currentOptions[1]) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .padding(4.dp),
                                    shape = RoundedCornerShape(25.dp)
                                ) {
                                    BasicText(
                                        text = currentOptions[1],
                                        modifier = Modifier.fillMaxWidth(),
                                        autoSize = TextAutoSize.StepBased(
                                            minFontSize = 10.sp,
                                            maxFontSize = 60.sp,
                                            stepSize = 5.sp
                                        ),
                                        maxLines = 2,
                                        color = { Color.White },
                                        style = TextStyle(textAlign = TextAlign.Center)
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                            ) {
                                Button(
                                    onClick = { checkAnswer(currentOptions[2]) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .padding(4.dp),
                                    shape = RoundedCornerShape(25.dp)
                                ) {
                                    BasicText(
                                        text = currentOptions[2],
                                        modifier = Modifier.fillMaxWidth(),
                                        autoSize = TextAutoSize.StepBased(
                                            minFontSize = 10.sp,
                                            maxFontSize = 60.sp,
                                            stepSize = 5.sp
                                        ),
                                        maxLines = 2,
                                        color = { Color.White },
                                        style = TextStyle(textAlign = TextAlign.Center)
                                    )
                                }
                                Button(
                                    onClick = { checkAnswer(currentOptions[3]) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .padding(4.dp),
                                    shape = RoundedCornerShape(25.dp)
                                ) {
                                    BasicText(
                                        text = currentOptions[3],
                                        modifier = Modifier.fillMaxWidth(),
                                        autoSize = TextAutoSize.StepBased(
                                            minFontSize = 10.sp,
                                            maxFontSize = 60.sp,
                                            stepSize = 5.sp
                                        ),
                                        maxLines = 2,
                                        color = { Color.White },
                                        style = TextStyle(textAlign = TextAlign.Center)
                                    )
                                }
                            }
                        }
                    }
                }
                Orbiter(
                    position = OrbiterPosition.TopStart(),
                    shape = SpatialRoundedCornerShape(CornerSize(28.dp))
                ) {
                    Surface(Modifier.clip(CircleShape)) {
                        Row(
                            modifier = Modifier
                                .background(color = Color.Black)
                                .height(60.dp)
                                .width(300.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Correct: ${quiz.correctCount}",
                                color = Color.White,
                                fontSize = 35.sp
                            )
                        }
                    }
                }
                Orbiter(
                    position = OrbiterPosition.TopCenter(),
                    shape = SpatialRoundedCornerShape(CornerSize(28.dp))
                ) {
                    Surface(Modifier.clip(CircleShape)) {
                        Row(
                            modifier = Modifier
                                .background(color = Color.Black)
                                .height(60.dp)
                                .width(400.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Question Number: ${quiz.index + 1}",
                                color = Color.White,
                                fontSize = 35.sp
                            )
                        }
                    }
                }
                Orbiter(
                    position = OrbiterPosition.TopEnd(),
                    shape = SpatialRoundedCornerShape(CornerSize(28.dp))
                ) {
                    Surface(Modifier.clip(CircleShape)) {
                        Row(
                            modifier = Modifier
                                .background(color = Color.Black)
                                .height(60.dp)
                                .width(300.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Incorrect: ${quiz.wrongCount}",
                                color = Color.White,
                                fontSize = 35.sp
                            )
                        }
                    }
                }
            }
        } else {
            if (!gameDone) {
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = {
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Correct: ${quiz.correctCount}",
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "# ${quiz.index + 1}",
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Incorrect: ${quiz.wrongCount}",
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            },
                            colors = topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                titleContentColor = MaterialTheme.colorScheme.primary,
                            )
                        )
                    },
                    modifier = modifier.fillMaxSize()
                ) { padding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        LinearProgressIndicator(
                            progress = { 1f - (timer / countDownTime) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(0.01f),
                            gapSize = 1.dp
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(0.25f)
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            BasicText(
                                text = currentQuestion,
                                modifier = Modifier.fillMaxWidth(),
                                autoSize = TextAutoSize.StepBased(),
                                color = { Color.White }

                            )
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                            ) {
                                Button(
                                    onClick = { checkAnswer(currentOptions[0]) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .padding(4.dp),
                                    shape = RoundedCornerShape(25.dp)
                                ) {
                                    BasicText(
                                        text = currentOptions[0],
                                        modifier = Modifier.fillMaxWidth(),
                                        autoSize = TextAutoSize.StepBased(
                                            minFontSize = 10.sp,
                                            maxFontSize = 40.sp,
                                            stepSize = 5.sp
                                        ),
                                        maxLines = 2,
                                        color = { Color.White }
                                    )
                                }
                                Button(
                                    onClick = { checkAnswer(currentOptions[1]) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .padding(4.dp),
                                    shape = RoundedCornerShape(25.dp)
                                ) {
                                    BasicText(
                                        text = currentOptions[1],
                                        modifier = Modifier.fillMaxWidth(),
                                        autoSize = TextAutoSize.StepBased(
                                            minFontSize = 10.sp,
                                            maxFontSize = 40.sp,
                                            stepSize = 5.sp
                                        ),
                                        maxLines = 2,
                                        color = { Color.White }
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                            ) {
                                Button(
                                    onClick = { checkAnswer(currentOptions[2]) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .padding(4.dp),
                                    shape = RoundedCornerShape(25.dp)
                                ) {
                                    BasicText(
                                        text = currentOptions[2],
                                        modifier = Modifier.fillMaxWidth(),
                                        autoSize = TextAutoSize.StepBased(
                                            minFontSize = 10.sp,
                                            maxFontSize = 40.sp,
                                            stepSize = 5.sp
                                        ),
                                        maxLines = 2,
                                        color = { Color.White }
                                    )
                                }
                                Button(
                                    onClick = { checkAnswer(currentOptions[3]) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .padding(4.dp),
                                    shape = RoundedCornerShape(25.dp)
                                ) {
                                    BasicText(
                                        text = currentOptions[3],
                                        modifier = Modifier.fillMaxWidth(),
                                        autoSize = TextAutoSize.StepBased(
                                            minFontSize = 10.sp,
                                            maxFontSize = 40.sp,
                                            stepSize = 5.sp
                                        ),
                                        maxLines = 2,
                                        color = { Color.White }
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                Column(
                    modifier = modifier
                        .fillMaxWidth()
                        .fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Quiz Complete!",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        fontSize = 30.sp,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "you got ${quiz.wrongCount} questions wrong, and ${quiz.correctCount} correct",
                        modifier = Modifier
                            .padding(5.dp)
                            .fillMaxWidth(),
                        fontSize = 20.sp,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = navBack,
                        modifier = Modifier.padding(10.dp)
                    ) {
                        Text(text = "press to return to menu", fontSize = 20.sp)
                    }
                }
            }
        }
    }
}