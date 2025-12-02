package com.example.quizgame.ui.game

import android.annotation.SuppressLint

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults.topAppBarColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.xr.compose.platform.LocalHasXrSpatialFeature
import com.example.quizgame.networked.QuizData
import com.example.quizgame.networked.QuizViewModel
import kotlinx.coroutines.delay
import android.media.MediaPlayer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.xr.compose.spatial.EdgeOffset
import androidx.xr.compose.spatial.Orbiter
import androidx.xr.compose.spatial.OrbiterEdge
import androidx.xr.compose.subspace.layout.SpatialRoundedCornerShape
import com.example.quizgame.R


@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("RestrictedApi")
@Composable
fun GameView( quizObj: QuizViewModel,modifier: Modifier, countDownTime: Int, navBack: ()-> Unit) {
    val context = LocalContext.current

    var quiz by remember{mutableStateOf(quizObj)}
    var currentAnswer by remember{mutableStateOf("")}
    var currentQuestion by remember{mutableStateOf("")}
    var currentOptions = remember { mutableStateListOf<String>("","","","") }
    var timer by remember { mutableFloatStateOf(countDownTime.toFloat()) }
    var gameDone by remember { mutableStateOf(false) }
    val failSound = MediaPlayer.create(context, R.raw.fail);
    val successSound = MediaPlayer.create(context,R.raw.success);
    val progress = remember { mutableStateOf(0f) } // Represents 100% initially


    fun playFailSound()
    {
        failSound.seekTo(0);
        if(!failSound.isPlaying)
        {
            failSound.start();
        }
    }

    fun playSuccessSound()
    {
        successSound.seekTo(0);
        if(!successSound.isPlaying)
        {
            successSound.start();
        }
    }

    fun setQuestion()
    {
        val currentDetails: QuizData ? = quiz.getCurrentQuestion();

        if(currentDetails!=null)
        {

            currentAnswer = currentDetails.correctAnswer;
            currentQuestion = currentDetails.question.text;

            for( (index,item) in currentDetails.incorrectAnswers.withIndex())
            {
                currentOptions[index]=item;
            }
            currentOptions[3]=(currentDetails.correctAnswer);
            currentOptions.shuffle();
        }

    }
    fun nextQuestion(){
        quiz.index+=1;
        setQuestion();
        timer=countDownTime.toFloat()
    }

    fun checkIfGameProgress()
    {
        if(quiz.index+1<quiz.getQuestionCount())
        {
            nextQuestion();
        }
        else
        {
            gameDone=true;
        }
    }


    fun CheckAnswer(answer: String)
    {
        val result : Boolean= answer == currentAnswer;
        if(result)
        {
            playSuccessSound();
            quiz.correctCount+=1;
        }
        else
        {
            playFailSound();
            quiz.wrongCount+=1;
        }
        checkIfGameProgress()

    }

    fun charCount(sentence: String,character:Char): Int
    {
        var counter = 0
        for (c in sentence) {
            if (c == character) {
                counter++
            }
        }
        return counter;
    }

    DisposableEffect(Unit) {
        onDispose {
            failSound.release()
            successSound.release();
        }
    }



    LaunchedEffect(modifier) {
        setQuestion();
        while(!gameDone)
        {
            timer-=.1f;
            if(timer<=0)
            {
                quiz.wrongCount+=1;
                playFailSound();
                checkIfGameProgress()
            }
            delay(100L)
        }

    }


    Surface {
        if (LocalHasXrSpatialFeature.current) {
            if (gameDone) {

                Column( modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    ,horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center) {
                    Text(
                        "Quiz Complete!",
                        modifier
                            .fillMaxWidth()
                            .padding(25.dp),
                        fontSize = 50.sp,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        "you got ${quiz.wrongCount} questions wrong, and ${quiz.correctCount} correct",
                        modifier
                            .padding(20.dp)
                            .fillMaxWidth(),
                        fontSize = 40.sp,
                        textAlign = TextAlign.Center,
                    )
                    Button(
                        onClick = navBack,
                        modifier.padding(10.dp)
                    ) {
                        Text("press to return to menu", fontSize = 30.sp,)
                    }
                }
            }
            else
            {
                Scaffold(
                     modifier = modifier.fillMaxSize())
                { padding ->
                    Column(
                        modifier
                            .fillMaxSize()
                            .padding(padding),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        LinearProgressIndicator(
                            progress = { 1f-(timer/countDownTime) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(.01f),
                            gapSize = 1.dp
                        )
                        Column(
                            modifier = modifier
                                .fillMaxWidth()
                                .weight(.25f)
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center

                        ) {
                            BasicText(currentQuestion,
                                modifier = Modifier.fillMaxWidth(),
                                autoSize = TextAutoSize.StepBased(),
                                color = {Color.White},
                                style = TextStyle(
                                    textAlign = TextAlign.Center
                                )



                            )
                        }
                        Column(
                            modifier = modifier
                                .fillMaxWidth()
                                .weight(1f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                            ) {
                                Button(
                                    onClick = { CheckAnswer(currentOptions[0]) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .padding(4.dp),
                                    shape = RoundedCornerShape(25.dp)
                                ) {
                                    BasicText(
                                        currentOptions[0],
                                        modifier = Modifier.fillMaxWidth(),
                                        autoSize =  TextAutoSize.StepBased(minFontSize = 10.sp, maxFontSize = 60.sp, stepSize = 5.sp),
                                        maxLines = 2,
                                        color = {Color.White},
                                        style = TextStyle(
                                            textAlign = TextAlign.Center
                                        )

                                    )
                                }
                                Button(
                                    onClick = { CheckAnswer(currentOptions[1], ) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .padding(4.dp),
                                    shape = RoundedCornerShape(25.dp)
                                ) {
                                    BasicText(
                                        currentOptions[1],
                                        modifier = Modifier.fillMaxWidth(),
                                        autoSize =  TextAutoSize.StepBased(minFontSize = 10.sp, maxFontSize = 60.sp, stepSize = 5.sp),
                                        maxLines = 2,
                                        color = {Color.White},
                                        style = TextStyle(
                                            textAlign = TextAlign.Center
                                        )

                                    )

                                }
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                            ) {
                                Button(
                                    onClick = { CheckAnswer(currentOptions[2]) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .padding(4.dp),
                                    shape = RoundedCornerShape(25.dp)
                                ) {
                                    BasicText(
                                        currentOptions[2],
                                        modifier = Modifier.fillMaxWidth(),
                                        autoSize =  TextAutoSize.StepBased(minFontSize = 10.sp, maxFontSize = 60.sp, stepSize = 5.sp),
                                        maxLines = 2,
                                        color = {Color.White},
                                        style = TextStyle(
                                            textAlign = TextAlign.Center
                                        )

                                    )
                                }
                                Button(
                                    onClick = { CheckAnswer(currentOptions[3]) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()

                                        .padding(4.dp),
                                    shape = RoundedCornerShape(25.dp)
                                ) {
                                    BasicText(
                                        currentOptions[3],
                                        modifier = Modifier.fillMaxWidth(),
                                        autoSize =  TextAutoSize.StepBased(minFontSize = 10.sp, maxFontSize = 60.sp, stepSize = 5.sp),
                                        maxLines = 2,
                                        color = {Color.White},
                                        style = TextStyle(
                                            textAlign = TextAlign.Center
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
                Orbiter(
                    position = OrbiterEdge.Top,
                    offset = EdgeOffset.inner(offset = 20.dp),
                    alignment = Alignment.Start,
                    shape = SpatialRoundedCornerShape(CornerSize(28.dp))
                ) {
                    Surface(Modifier.clip(CircleShape)) {
                        Row(
                            Modifier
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
                    position = OrbiterEdge.Top,
                    offset = EdgeOffset.inner(offset = 20.dp),
                    alignment = Alignment.CenterHorizontally,
                    shape = SpatialRoundedCornerShape(CornerSize(28.dp))
                ) {
                    Surface(Modifier.clip(CircleShape)) {
                        Row(
                            Modifier
                                .background(color = Color.Black)
                                .height(60.dp)
                                .width(400.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Question Number: ${quiz.index+1}",
                                color = Color.White,
                                fontSize = 35.sp
                            )
                        }
                    }
                }
                Orbiter(
                    position = OrbiterEdge.Top,
                    offset = EdgeOffset.inner(offset = 20.dp),
                    alignment = Alignment.End,
                    shape = SpatialRoundedCornerShape(CornerSize(28.dp))
                ) {
                    Surface(Modifier.clip(CircleShape)) {
                        Row(
                            Modifier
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
                /*Orbiter(
                    position = OrbiterEdge.Top,
                    offset = EdgeOffset.inner(offset = 20.dp),
                    alignment = Alignment.CenterHorizontally,
                    shape = SpatialRoundedCornerShape(CornerSize(28.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth()
                        , contentAlignment = Alignment.Center
                    ) {
                        Text("question number: ${quiz.index+1}",  textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth())
                    }
                }*/

            }

        } else {
            if (!gameDone) {
                Scaffold(topBar = {
                    TopAppBar(
                        title = {
                            Row(
                                modifier = Modifier.fillMaxWidth() // The Row fills the entire width of the TopAppBar.
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                    , contentAlignment = Alignment.Center
                                ) {
                                    Text("Correct: ${quiz.correctCount}",  textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth())
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight() ,
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("# ${quiz.index+1}", textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth())
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight() ,
                                    contentAlignment = Alignment.Center

                                ) {
                                    Text("Incorrect: ${quiz.wrongCount}", textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth())
                                }

                            }

                        },
                        colors = topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            titleContentColor = MaterialTheme.colorScheme.primary,
                        )
                    )

                }, modifier = modifier.fillMaxSize())
                { padding ->
                    Column(
                        modifier
                            .fillMaxSize()
                            .padding(padding),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        LinearProgressIndicator(
                            progress = { 1f-(timer/countDownTime) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(.01f),
                            gapSize = 1.dp
                        )
                        Column(
                            modifier = modifier
                                .fillMaxWidth()
                                .weight(.25f)
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center

                        ) {
                            BasicText(currentQuestion,
                                modifier = Modifier.fillMaxWidth(),
                                autoSize = TextAutoSize.StepBased()


                            )
                        }
                        Column(
                            modifier = modifier
                                .fillMaxWidth()
                                .weight(1f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                            ) {
                                Button(
                                    onClick = { CheckAnswer(currentOptions[0]) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .padding(4.dp),
                                    shape = RoundedCornerShape(25.dp)
                                ) {
                                    BasicText(
                                        currentOptions[0],
                                        modifier = Modifier.fillMaxWidth(),
                                        autoSize =  TextAutoSize.StepBased(minFontSize = 10.sp, maxFontSize = 40.sp, stepSize = 5.sp),
                                        maxLines = 2,
                                        color = {Color.White}

                                    )
                                }
                                Button(
                                    onClick = { CheckAnswer(currentOptions[1], ) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .padding(4.dp),
                                    shape = RoundedCornerShape(25.dp)
                                ) {
                                        BasicText(
                                            currentOptions[1],
                                            modifier = Modifier.fillMaxWidth(),
                                            autoSize =  TextAutoSize.StepBased(minFontSize = 10.sp, maxFontSize = 40.sp, stepSize = 5.sp),
                                            maxLines = 2,
                                            color = {Color.White}

                                        )

                                }
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                            ) {
                                Button(
                                    onClick = { CheckAnswer(currentOptions[2]) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .padding(4.dp),
                                    shape = RoundedCornerShape(25.dp)
                                ) {
                                    BasicText(
                                        currentOptions[2],
                                        modifier = Modifier.fillMaxWidth(),
                                        autoSize =  TextAutoSize.StepBased(minFontSize = 10.sp, maxFontSize = 40.sp, stepSize = 5.sp),
                                        maxLines = 2,
                                        color = {Color.White}

                                    )
                                }
                                Button(
                                    onClick = { CheckAnswer(currentOptions[3]) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()

                                        .padding(4.dp),
                                    shape = RoundedCornerShape(25.dp)
                                ) {
                                    BasicText(
                                        currentOptions[3],
                                        modifier = Modifier.fillMaxWidth(),
                                        autoSize =  TextAutoSize.StepBased(minFontSize = 10.sp, maxFontSize = 40.sp, stepSize = 5.sp),

                                        maxLines = 2,
                                        color = {Color.White}

                                    )
                                }
                            }
                        }
                    }
                }
            }
            else
            {
                Column( modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    ,horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center) {
                    Text("Quiz Complete!", modifier
                        .fillMaxWidth()
                        .padding(10.dp), fontSize = 30.sp,     textAlign = TextAlign.Center,
                    )
                    Text("you got ${quiz.wrongCount} questions wrong, and ${quiz.correctCount} correct", modifier
                        .padding(5.dp)
                        .fillMaxWidth(), fontSize = 20.sp ,textAlign = TextAlign.Center,)
                    Button(onClick = navBack,
                        modifier.padding(10.dp)
                    ) {
                        Text("press to return to menu", fontSize = 20.sp, )
                    }
                }
            }
        }
    }
}