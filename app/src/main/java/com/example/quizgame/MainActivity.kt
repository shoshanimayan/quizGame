package com.example.quizgame

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.xr.compose.platform.LocalSpatialCapabilities
import androidx.xr.compose.platform.LocalSpatialConfiguration
import androidx.xr.compose.spatial.Subspace
import androidx.xr.compose.subspace.SpatialPanel
import androidx.xr.compose.subspace.layout.SubspaceModifier
import androidx.xr.compose.subspace.layout.height
import androidx.xr.compose.subspace.layout.movable
import androidx.xr.compose.subspace.layout.width
import com.example.quizgame.networked.QuizViewModel
import com.example.quizgame.ui.game.GameView
import com.example.quizgame.ui.theme.QuizGameTheme
import kotlinx.coroutines.delay
import androidx.xr.compose.platform.LocalSession
import androidx.xr.scenecore.scene

enum class QuizScreen {
    Start,
    Loading,
    Game
}

class MainActivity : ComponentActivity() {

    @SuppressLint("RestrictedApi")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val quizObj = QuizViewModel()

        setContent {
            val session = LocalSession.current
            val navController = rememberNavController()
            val spatialConfiguration = LocalSpatialConfiguration.current
            val isSpatialUiEnabled = LocalSpatialCapabilities.current.isSpatialUiEnabled

            fun removeState() {
                navController.popBackStack()
            }

            fun addState(nextState: QuizScreen) {
                navController.navigate(nextState.name)
            }

            fun resetState() {
                navController.popBackStack(QuizScreen.Start.name, inclusive = true)
                addState(QuizScreen.Start)
            }

            QuizGameTheme {
                val appNavHost: @Composable () -> Unit = {
                    NavHost(
                        navController = navController,
                        startDestination = QuizScreen.Start.name
                    ) {
                        composable(QuizScreen.Start.name) {
                            if (isSpatialUiEnabled) {
                                MySpatialContent(
                                    startGame = { addState(QuizScreen.Loading) }
                                )
                            } else {
                                My2DContent(
                                    onRequestFullSpaceMode = { session?.scene?.requestFullSpace() },
                                    quizObj = quizObj,
                                    startGame = { addState(QuizScreen.Loading) },
                                    xr = false
                                )
                            }
                        }
                        composable(QuizScreen.Loading.name) {
                            Surface {
                                GenerateQuiz(
                                    modifier = Modifier,
                                    quizObj = quizObj,
                                    addFunc = { addState(QuizScreen.Game) },
                                    onFail = ::removeState
                                )
                            }
                        }
                        composable(QuizScreen.Game.name) {
                            Surface {
                                GameView(
                                    quizObj = quizObj,
                                    modifier = Modifier,
                                    countDownTime = 15,
                                    navBack = ::resetState
                                )
                            }
                        }
                    }
                }

                if (isSpatialUiEnabled) {
                    Subspace {
                        SpatialPanel(
                            modifier = SubspaceModifier
                                .width(1280.dp)
                                .height(800.dp)
                                .movable()
                        ) {
                            appNavHost()
                        }
                    }
                } else {
                    Surface(modifier = Modifier.fillMaxSize()) {
                        appNavHost()
                    }
                }
            }
        }
    }
}

@SuppressLint("RestrictedApi")
@Composable
fun MySpatialContent(startGame: () -> Unit) {
    Surface {
        StartMenu(
            modifier = Modifier.padding(48.dp),
            startGame = startGame,
            xr = true
        )
    }
}

@SuppressLint("RestrictedApi")
@Composable
fun GenerateQuiz(
    modifier: Modifier,
    quizObj: QuizViewModel,
    addFunc: () -> Unit,
    onFail: () -> Unit
) {
    val quiz by remember { mutableStateOf(quizObj) }
    var done by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        quiz.reset()
        quiz.getQuizList(15)    }

    LaunchedEffect(Unit) {
        while (!done) {
            if (quiz.quizList.isNotEmpty()) {
                done = true
                addFunc()
            }
            delay(1000L)
        }
    }

    Surface {
        if (quiz.errorMsg.isEmpty()) {
            CircularProgressIndicator(
                modifier = modifier
                    .fillMaxSize()
                    .wrapContentSize(Alignment.Center)
                    .width(200.dp)
                    .height(200.dp),
                color = MaterialTheme.colorScheme.secondary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )
        } else {
            Column(
                modifier = modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(quiz.errorMsg)
                Button(onClick = onFail) {
                    Text("back to start Menu")
                }
            }
        }
    }
}

@SuppressLint("RestrictedApi")
@Composable
fun My2DContent(
    onRequestFullSpaceMode: () -> Unit,
    quizObj: QuizViewModel,
    startGame: () -> Unit,
    xr: Boolean
) {
    val isSpatialUiEnabled = LocalSpatialCapabilities.current.isSpatialUiEnabled

    Surface {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            StartMenu(
                modifier = Modifier.padding(48.dp),
                startGame = {
                    if (isSpatialUiEnabled) {
                        onRequestFullSpaceMode()
                    }
                    startGame()
                },
                xr = xr
            )
        }
    }
}

@Composable
fun StartMenu(modifier: Modifier = Modifier, startGame: () -> Unit, xr: Boolean) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "QUIZ GAME",
            modifier = Modifier.fillMaxWidth(),
            fontSize = if (!xr) 30.sp else 50.sp,
            textAlign = TextAlign.Center
        )
        Text(
            text = "on starting the game you will be given 15 questions, and 10 seconds to answer each one, try to get as many right as you can",
            modifier = Modifier
                .padding(5.dp)
                .fillMaxWidth(),
            fontSize = if (!xr) 20.sp else 30.sp
        )
        Button(onClick = startGame) {
            Text(
                text = "press here to start",
                fontSize = if (!xr) 20.sp else 40.sp
            )
        }
    }
}