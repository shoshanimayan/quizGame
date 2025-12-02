package com.example.quizgame

import android.annotation.SuppressLint
import android.content.Context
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
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.xr.compose.platform.LocalSpatialCapabilities
import androidx.xr.compose.platform.LocalSpatialConfiguration
import androidx.xr.compose.platform.SpatialConfiguration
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

enum class state {
    start,  loading, game
}

class MainActivity : ComponentActivity() {

    @SuppressLint("RestrictedApi")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        var QuizObj = QuizViewModel()
        setContent {
            val navController = rememberNavController()

            fun RemoveState()
            {
                navController.popBackStack()
            }

            fun AddState(nextState: state)
            {
                navController.navigate(nextState.name);
            }


            fun ResetState()
            {
                navController.popBackStack(state.start.name,true)
                AddState(state.start);
                QuizObj.reset();
            }



            QuizGameTheme {
                val spatialConfiguration = LocalSpatialConfiguration.current
                if (LocalSpatialCapabilities.current.isSpatialUiEnabled) {
                    Subspace {
                        SpatialPanel(
                            SubspaceModifier.width(1280.dp).height(800.dp)
                                .movable()
                        )
                        {
                        NavHost(navController, startDestination = state.start.name)
                        {
                            composable(state.start.name) {
                                MySpatialContent()
                                {
                                    AddState(state.loading)
                                }
                            }
                            composable(state.loading.name) {
                                    Surface {
                                        GenerateQuiz(modifier = Modifier, quizObj = QuizObj, {
                                            AddState(state.game)
                                        }, ::RemoveState)
                                    }
                            }
                            composable(state.game.name) {
                                    Surface {
                                        GameView( QuizObj,  Modifier, 15,::ResetState)
                                    }
                            }
                        }


                    }
                }

            }
                else
                {
                    Surface(modifier = Modifier.fillMaxSize()) {
                    NavHost(navController, startDestination = state.start.name)
                    {
                        composable(state.start.name) {

                                My2DContent(
                                    onRequestFullSpaceMode =
                                        spatialConfiguration::requestFullSpaceMode,
                                    QuizObj,
                                    startGame = {
                                        AddState(state.loading)
                                                },
                                    xr= false,

                                )

                        }
                        composable(state.loading.name) {

                                GenerateQuiz(modifier = Modifier, quizObj = QuizObj, {
                                    AddState(state.game)
                                }, ::RemoveState)

                        }
                        composable(state.game.name) {

                            GameView( QuizObj,  Modifier, 15,::ResetState)


                        }


                    }
                        }
                }


            }
        }
    }
}

@SuppressLint("RestrictedApi")
@Composable
fun MySpatialContent(startGame: ()->Unit) {

        Surface {
            StartMenu (modifier = Modifier.padding(48.dp),startGame,true)
        }

}

@SuppressLint("RestrictedApi")
@Composable
fun GenerateQuiz(modifier: Modifier, quizObj: QuizViewModel, AddFunc: ()-> Unit,  onFail: ()->Unit) {
    var quiz by remember{mutableStateOf(quizObj)}
    var done by remember{mutableStateOf(false)}

    LaunchedEffect(Unit, block = {
        quiz.getQuizList(15)
    })

    LaunchedEffect(Unit, block = {
        while(!done) {
            if(!quiz.quizList.isEmpty())
            {
                done=true
                AddFunc();

            }
            delay(1000)
        }
    })

    Surface {
            if(quiz.errorMsg.isEmpty()) {
                CircularProgressIndicator(
                    modifier = modifier.fillMaxSize().wrapContentSize(Alignment.Center)
                        .width(200.dp)
                        .height(200.dp),
                    color = MaterialTheme.colorScheme.secondary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                )
            }
        else{
            Column( modifier.fillMaxSize()
                ,horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center) {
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
fun My2DContent(onRequestFullSpaceMode: () -> Unit, quizObj: QuizViewModel, startGame: ()->Unit, xr: Boolean) {
    var quiz by remember{mutableStateOf(quizObj)}
    val context: Context = LocalContext.current

    LaunchedEffect(quiz) {
    }

    Surface {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            StartMenu (modifier = Modifier.padding(48.dp,),
                {
                    if(SpatialConfiguration.hasXrSpatialFeature(context))
                    {
                        onRequestFullSpaceMode();
                    }
                    startGame();
                },
                xr
            )
        }
    }
}

@Composable
fun StartMenu(modifier: Modifier = Modifier, startGame: ()-> Unit, xr: Boolean) {
    Column( modifier.fillMaxWidth().fillMaxHeight()
        ,horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center) {
        Text("QUIZ GAME", modifier.fillMaxWidth(), fontSize = (if (!xr) 30.sp else 50.sp),     textAlign = TextAlign.Center,
        )
        Text("on starting the game you will be given 15 questions, and 10 seconds to answer each one, try to get as many right as you can", modifier.padding(5.dp).fillMaxWidth(), fontSize =  (if (!xr) 20.sp else 30.sp))
        Button(onClick = startGame) {
            Text("press here to start", fontSize = (if (!xr) 20.sp else 40.sp))
        }
    }
}




