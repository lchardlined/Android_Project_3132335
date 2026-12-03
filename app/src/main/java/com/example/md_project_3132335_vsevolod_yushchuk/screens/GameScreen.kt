package com.example.md_project_3132335_vsevolod_yushchuk.screens


//Vsevolod Yushchuk
//3132335
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import kotlinx.coroutines.delay
import androidx.compose.runtime.remember
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext
import com.example.md_project_3132335_vsevolod_yushchuk.sensor.AccelerometerManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    navController: NavHostController
) {




    var showTopBar by remember { mutableStateOf(false) }
    var screenHeight by remember { mutableIntStateOf(0) }

    LaunchedEffect(showTopBar) {
        if (showTopBar) {
            delay(3000)
            showTopBar = false
        }
    }

    var dialogueIndex by remember {
        mutableIntStateOf(0)
    }

    var waitingForShake by remember {
        mutableStateOf(false)
    }

    val latestWaitingForShake by rememberUpdatedState(waitingForShake)
    val latestDialogueIndex by rememberUpdatedState(dialogueIndex)

    val context = LocalContext.current

    val dialogues = listOf(
        "It's quiet...",
        "I think someone is behind me.",
        "You quickly turn around.",
        "A mysterious girl is standing behind you..."
    )

    val accelerometer = remember {

        AccelerometerManager(context) {

            if (latestWaitingForShake) {

                waitingForShake = false

                if (latestDialogueIndex < dialogues.lastIndex) {
                    dialogueIndex++
                }
            }

        }

    }



    DisposableEffect(Unit) {

        accelerometer.start()

        onDispose {
            accelerometer.stop()
        }

    }







    Scaffold(
        topBar = {
            if (showTopBar) {
                AnimatedVisibility(
                    visible = showTopBar
                ) {
                    CenterAlignedTopAppBar(
                        title = {
                            Text("Visual Novel")
                        },
                        navigationIcon = {
                            IconButton(
                                onClick = {
                                    navController.popBackStack()
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ArrowBack,
                                    contentDescription = "Back"
                                )
                            }
                        }
                    )
                }
            }
        }
    ) { paddingValues ->

        Box(

            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged {
                    screenHeight = it.height
                }
                .pointerInput(Unit) {
                    detectTapGestures { offset ->

                        if (offset.y <= screenHeight * 0.2f) {
                            showTopBar = true
                        }

                    }
                }

        ) {

            Column(

                modifier = Modifier.fillMaxSize(),

                horizontalAlignment = Alignment.CenterHorizontally,

                verticalArrangement = Arrangement.SpaceBetween

            ) {

                Spacer(modifier = Modifier.height(16.dp))

                Column(

                    horizontalAlignment = Alignment.CenterHorizontally

                ) {

                    Icon(

                        imageVector = Icons.Default.Person,

                        contentDescription = "Character",

                        modifier = Modifier.size(220.dp)

                    )

                }

                Card(

                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .clickable {

                            if (waitingForShake) {
                                return@clickable
                            }

                            if (dialogueIndex == dialogues.lastIndex - 1) {

                                waitingForShake = true

                            } else if (dialogueIndex < dialogues.lastIndex) {

                                dialogueIndex++

                            }

                        },

                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 8.dp
                    )

                ) {

                    Column(

                        modifier = Modifier.padding(20.dp)

                    ) {

                        Text(

                            text = "Narrator",

                            style = MaterialTheme.typography.titleLarge,

                            fontWeight = FontWeight.Bold

                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(

                            text = if (waitingForShake) {
                                "Shake your phone to turn around..."
                            } else {
                                dialogues[dialogueIndex]
                            },

                            style = MaterialTheme.typography.bodyLarge

                        )

                        Spacer(modifier = Modifier.height(12.dp))



                    }

                }

            }

        }

    }

}