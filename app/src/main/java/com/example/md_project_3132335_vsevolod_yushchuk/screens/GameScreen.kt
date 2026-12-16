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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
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
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.*
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import android.content.Context
import android.util.Log
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.core.tween
import com.example.md_project_3132335_vsevolod_yushchuk.script.ScriptEngine
import com.example.md_project_3132335_vsevolod_yushchuk.script.ScriptEvent
import androidx.compose.runtime.rememberCoroutineScope
import com.example.md_project_3132335_vsevolod_yushchuk.data.PlayerDataStore
import kotlinx.coroutines.launch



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


    var currentSpeaker by remember {
        mutableStateOf("")
    }


    var currentDialogue by remember {
        mutableStateOf("")
    }

    var currentSprite by remember {
        mutableStateOf<String?>(null)
    }

    val spriteAlpha = remember { androidx.compose.animation.core.Animatable(0f) }
    val spriteOffset = remember { androidx.compose.animation.core.Animatable(-20f) }


    var currentBackground by remember {
        mutableStateOf("black")
    }

    var currentChoice by remember {
        mutableStateOf<ScriptEvent.Choice?>(null)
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
    val scope = rememberCoroutineScope()



    DisposableEffect(Unit) {
        onDispose {
            MusicManager.start(
                context,
                "main_menu_music"
            )
        }
    }

    val playerData = remember {
        PlayerDataStore(context)
    }

    val script = remember {
        ScriptEngine(context, "chapter1.txt")
    }

    var currentChapter by remember {
        mutableStateOf("chapter1")
    }


    suspend fun advanceDialogue() {

        while (true) {

            when (val event = script.next()) {

                is ScriptEvent.Dialogue -> {
                    currentSpeaker = event.speaker
                    currentDialogue = event.text
                    return
                }


                is ScriptEvent.ChangeSprite -> {

                    val newSprite =
                        if (event.spriteName == "none")
                            null
                        else
                            event.spriteName


                    if (newSprite == null) {

                        // Exit animation
                        spriteAlpha.animateTo(
                            targetValue = 0f,
                            animationSpec = tween(250)
                        )

                        spriteOffset.animateTo(
                            targetValue = 20f,
                            animationSpec = tween(250)
                        )

                        currentSprite = null

                    } else {

                        // Set new sprite first
                        currentSprite = newSprite

                        // Reset position
                        spriteAlpha.snapTo(0f)
                        spriteOffset.snapTo(-20f)


                        // Enter animation together
                        kotlinx.coroutines.coroutineScope {

                            launch {

                                spriteAlpha.animateTo(
                                    targetValue = 1f,
                                    animationSpec = tween(250)
                                )

                            }


                            launch {

                                spriteOffset.animateTo(
                                    targetValue = 0f,
                                    animationSpec = tween(250)
                                )

                            }
                        }
                    }
                }


                is ScriptEvent.ChangeBackground -> {

                    currentBackground = event.backgroundName

                }


                is ScriptEvent.PlayMusic -> {

                    MusicManager.start(
                        context,
                        event.musicName
                    )

                }


                ScriptEvent.StopMusic -> {

                    MusicManager.stop()

                }


                ScriptEvent.WaitForShake -> {

                    waitingForShake = true
                    return

                }


                is ScriptEvent.Choice -> {

                    currentChoice = event
                    return

                }


                null -> {

                    // Chapter finished
                    scope.launch {

                        playerData.completeChapter(
                            currentChapter
                        )
                        Log.d(
                            "ChapterProgress",
                            "Completed: $currentChapter"
                        )

                    }

                    return
                }


                else -> {}

            }
        }
    }

    LaunchedEffect(Unit) {
        advanceDialogue()
    }

    val accelerometer = remember {

        AccelerometerManager(context) {

            if (!latestWaitingForShake)
                return@AccelerometerManager

            waitingForShake = false

            scope.launch {
                advanceDialogue()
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

            android.util.Log.d("VN", "currentBackground = '$currentBackground'")

            // Background
            Image(
                painter = painterResource(drawableId(context, currentBackground)),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            // Character sprite
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.BottomCenter
            ) {

                currentSprite?.let { sprite ->

                    Image(
                        painter = painterResource(
                            drawableId(context, sprite)
                        ),
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxHeight(0.85f)
                            .offset(
                                x = spriteOffset.value.dp,
                                y = 250.dp
                            )
                            .graphicsLayer {
                                alpha = spriteAlpha.value
                                scaleX = 2.5f
                                scaleY = 2.5f
                            },
                        contentScale = ContentScale.Fit
                    )
                }
            }

            // Dialogue window stays fixed at the bottom
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Bottom
            ) {

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .clickable(enabled = currentChoice == null) {
                            if (waitingForShake)
                                return@clickable

                            scope.launch {
                                advanceDialogue()
                            }
                        },
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 8.dp
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {

                        if (currentSpeaker.isNotBlank()) {
                            Text(
                                text = currentSpeaker,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        Text(
                            text = if (waitingForShake) {
                                "<Shake your phone>"
                            } else {
                                currentDialogue
                            },
                            style = MaterialTheme.typography.bodyLarge
                        )

                        if (currentChoice != null) {

                            Spacer(modifier = Modifier.height(20.dp))

                            currentChoice!!.options.forEach { option ->

                                Button(
                                    onClick = {
                                        currentChoice = null

                                        script.loadScript(option.nextScript)

                                        scope.launch {
                                            advanceDialogue()
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(option.text)
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }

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
                                            MusicManager.start(
                                                context,
                                                "main_menu_music"
                                            )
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

 private fun drawableId(context: Context, name: String): Int {
    return context.resources.getIdentifier(
        name,
        "drawable",
        context.packageName
    )
}

