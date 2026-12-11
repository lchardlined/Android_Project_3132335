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
import com.example.md_project_3132335_vsevolod_yushchuk.music.MusicManager
import androidx.compose.material.icons.filled.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    navController: NavHostController
) {




    var showTopBar by remember { mutableStateOf(false) }
    var screenHeight by remember { mutableIntStateOf(0) }

    var showSettings by remember { mutableStateOf(false) }

    var musicEnabled by remember {
        mutableStateOf(MusicManager.enabled)
    }

    var soundEffectsEnabled by remember {
        mutableStateOf(MusicManager.soundEffectsEnabled)
    }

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
                        },
                        actions = {

                            IconButton(
                                onClick = {
                                    showSettings = true
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = "Settings"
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
            //SETTINGS POPUP

            if (showSettings) {

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.55f))
                        .clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }
                        ) {
                            showSettings = false
                        }
                ) {

                    Card(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .fillMaxWidth(0.85f)
                            .clickable(
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() }
                            ) {},
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(
                            2.dp,
                            MaterialTheme.colorScheme.primary
                        )
                    ) {

                        Column(
                            modifier = Modifier.padding(24.dp)
                        ) {

                            Text(
                                text = "Settings",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.primary
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                Text(
                                    text = "Background Music",
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Switch(
                                    checked = musicEnabled,
                                    onCheckedChange = { enabled ->
                                        musicEnabled = enabled
                                        MusicManager.enabled = enabled

                                        if (enabled) {
                                            MusicManager.start(context)
                                        } else {
                                            MusicManager.stop()
                                        }
                                    }
                                )
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                Text(
                                    text = "Sound Effects",
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Switch(
                                    checked = soundEffectsEnabled,
                                    onCheckedChange = { enabled ->
                                        soundEffectsEnabled = enabled
                                        MusicManager.soundEffectsEnabled = enabled
                                    }
                                )
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            Button(
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    navController.popBackStack()
                                }
                            ) {
                                Text("Leave Game")
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Button(
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    showSettings = false
                                }
                            ) {
                                Text("Close")
                            }
                        }
                    }
                }
            }
        }
    }
}

