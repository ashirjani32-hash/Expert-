package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.AppScreen
import com.example.data.model.findThemeById
import com.example.ui.ExpertViewModel
import com.example.ui.components.ExpertControlDrawer
import com.example.ui.screens.ChatHubScreen
import com.example.ui.screens.DeviceControlScreen
import com.example.ui.screens.LiveCallScreen
import com.example.ui.screens.SkillsMemoryScreen
import com.example.ui.screens.SwarmScreen
import com.example.ui.screens.ThemesGalleryScreen
import com.example.ui.screens.VoiceStudioScreen
import com.example.ui.theme.ExpertTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent BEFORE UI, ViewModels, or Firebase calls
        configureAppCheck(this, intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )

        setContent {
            val vm: ExpertViewModel = viewModel()
            ExpertAppRoot(viewModel = vm)
        }
    }
}

@Composable
private fun ExpertAppRoot(viewModel: ExpertViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val snackbarHostState = remember { SnackbarHostState() }

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val memories by viewModel.memories.collectAsStateWithLifecycle()
    val skills by viewModel.skills.collectAsStateWithLifecycle()
    val swarmLogs by viewModel.swarmLogs.collectAsStateWithLifecycle()
    val availableVoices by viewModel.availableVoices.collectAsStateWithLifecycle()
    val liveCallActive by viewModel.liveCallActive.collectAsStateWithLifecycle()
    val isListening by viewModel.isListening.collectAsStateWithLifecycle()
    val isSpeaking by viewModel.isSpeaking.collectAsStateWithLifecycle()
    val isThinking by viewModel.isThinking.collectAsStateWithLifecycle()
    val isSwarmRunning by viewModel.isSwarmRunning.collectAsStateWithLifecycle()
    val alwaysOnRunning by viewModel.alwaysOnRunning.collectAsStateWithLifecycle()
    val partialText by viewModel.partialText.collectAsStateWithLifecycle()
    val liveSubtitle by viewModel.liveSubtitle.collectAsStateWithLifecycle()
    val audioLevel by viewModel.audioLevel.collectAsStateWithLifecycle()
    val torchOn by viewModel.torchOn.collectAsStateWithLifecycle()
    val volumeFraction by viewModel.volumeFraction.collectAsStateWithLifecycle()
    val attachedImageUri by viewModel.attachedImageUri.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()
    val infoToast by viewModel.infoToast.collectAsStateWithLifecycle()

    val activeTheme = remember(settings.themeId) { findThemeById(settings.themeId) }

    var pendingMicAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val micGranted = grants[Manifest.permission.RECORD_AUDIO] == true ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        if (micGranted) {
            pendingMicAction?.invoke()
        } else {
            scope.launch {
                snackbarHostState.showSnackbar("Microphone permission is needed to listen to your voice.")
            }
        }
        pendingMicAction = null
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.attachImage(uri)
            if (currentScreen != AppScreen.CHAT_HUB) {
                viewModel.navigateTo(AppScreen.CHAT_HUB)
            }
        }
    }

    fun runWithMicPermission(includeNotification: Boolean = false, action: () -> Unit) {
        val hasMic = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        val needsNotif = includeNotification &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED

        if (hasMic && !needsNotif) {
            action()
        } else {
            val perms = buildList {
                if (!hasMic) add(Manifest.permission.RECORD_AUDIO)
                if (needsNotif) add(Manifest.permission.POST_NOTIFICATIONS)
            }.toTypedArray()
            pendingMicAction = action
            micPermissionLauncher.launch(perms)
        }
    }

    fun toggleAlwaysOnWithPermission(target: Boolean) {
        if (!target) {
            viewModel.toggleAlwaysOnService(false)
        } else {
            runWithMicPermission(includeNotification = true) {
                viewModel.toggleAlwaysOnService(true)
            }
        }
    }

    LaunchedEffect(errorMessage) {
        errorMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Long)
            viewModel.clearError()
        }
    }

    LaunchedEffect(infoToast) {
        infoToast?.let { msg ->
            snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
            viewModel.clearToast()
        }
    }

    BackHandler(enabled = drawerState.isOpen) {
        scope.launch { drawerState.close() }
    }
    BackHandler(enabled = !drawerState.isOpen && currentScreen != AppScreen.LIVE_CALL) {
        viewModel.navigateTo(AppScreen.LIVE_CALL)
    }

    ExpertTheme(preset = activeTheme) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ExpertControlDrawer(
                    currentScreen = currentScreen,
                    settings = settings,
                    alwaysOnRunning = alwaysOnRunning,
                    onNavigate = viewModel::navigateTo,
                    onToggleAlwaysOn = ::toggleAlwaysOnWithPermission,
                    onClose = { scope.launch { drawerState.close() } }
                )
            }
        ) {
            Scaffold(
                containerColor = activeTheme.background,
                snackbarHost = {
                    SnackbarHost(hostState = snackbarHostState) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = activeTheme.surfaceVariant,
                            contentColor = Color.White,
                            actionColor = activeTheme.primary
                        )
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = innerPadding.calculateBottomPadding().coerceAtMost(0.dp))
                ) {
                    val lastAssistantText = remember(messages) {
                        messages.lastOrNull { it.role == "model" && it.content.isNotBlank() }?.content.orEmpty()
                    }
                    Crossfade(targetState = currentScreen, label = "screen_switch") { screen ->
                        when (screen) {
                            AppScreen.LIVE_CALL -> LiveCallScreen(
                                settings = settings,
                                liveCallActive = liveCallActive,
                                isListening = isListening,
                                isSpeaking = isSpeaking,
                                isThinking = isThinking,
                                alwaysOnRunning = alwaysOnRunning,
                                partialText = partialText,
                                liveSubtitle = liveSubtitle,
                                audioLevel = audioLevel,
                                lastShareableText = lastAssistantText,
                                onOpenDrawer = { scope.launch { drawerState.open() } },
                                onToggleCall = {
                                    if (liveCallActive) {
                                        viewModel.endLiveCall()
                                    } else {
                                        runWithMicPermission { viewModel.startLiveCall() }
                                    }
                                },
                                onQuickMic = {
                                    if (isListening) {
                                        viewModel.stopAllAudio()
                                    } else {
                                        runWithMicPermission { viewModel.startSingleVoiceInput(forLiveMode = true) }
                                    }
                                },
                                onStopAll = viewModel::stopAllAudio,
                                onToggleAlwaysOn = { toggleAlwaysOnWithPermission(!alwaysOnRunning) },
                                onPickImageForVision = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                onSelectPersona = viewModel::selectPersona,
                                onNavigate = viewModel::navigateTo
                            )

                            AppScreen.CHAT_HUB -> ChatHubScreen(
                                messages = messages,
                                isThinking = isThinking,
                                isListening = isListening,
                                audioLevel = audioLevel,
                                attachedImageUri = attachedImageUri,
                                activePersonaId = settings.personaId,
                                onOpenDrawer = { scope.launch { drawerState.open() } },
                                onBackToLive = { viewModel.navigateTo(AppScreen.LIVE_CALL) },
                                onSend = { text -> viewModel.sendPrompt(text, isVoiceCallMode = false) },
                                onVoiceInput = {
                                    runWithMicPermission { viewModel.startSingleVoiceInput(forLiveMode = false) }
                                },
                                onPickImage = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                onClearImage = { viewModel.attachImage(null) },
                                onSpeakMessage = viewModel::speakText,
                                onDeleteMessage = viewModel::deleteMessage,
                                onClearChat = viewModel::clearChat,
                                onSelectPersona = viewModel::selectPersona,
                                onNavigate = viewModel::navigateTo
                            )

                            AppScreen.DEVICE_CONTROL -> DeviceControlScreen(
                                torchOn = torchOn,
                                volumeFraction = volumeFraction,
                                onBack = { viewModel.navigateTo(AppScreen.LIVE_CALL) },
                                onToggleTorch = viewModel::toggleTorch,
                                onVolumeChange = viewModel::setMediaVolume,
                                onVolumeStep = viewModel::stepMediaVolume,
                                onOpenApp = viewModel::openDeviceApp,
                                onOpenSettingsPanel = viewModel::openSettingsPanel,
                                onSendWhatsApp = viewModel::dispatchWhatsApp,
                                onSendSms = viewModel::dispatchSms,
                                onDialNumber = viewModel::dialPhoneNumber,
                                onSetAlarm = viewModel::setDeviceAlarm,
                                onSetTimer = viewModel::setDeviceTimer
                            )

                            AppScreen.SWARM -> SwarmScreen(
                                logs = swarmLogs,
                                isRunning = isSwarmRunning,
                                onBack = { viewModel.navigateTo(AppScreen.LIVE_CALL) },
                                onLaunchMission = viewModel::launchSwarmMission,
                                onClearLogs = viewModel::clearSwarmLogs
                            )

                            AppScreen.THEMES -> ThemesGalleryScreen(
                                settings = settings,
                                onBack = { viewModel.navigateTo(AppScreen.LIVE_CALL) },
                                onSelectTheme = viewModel::selectTheme,
                                onToggleAvatarOverlay = viewModel::setShowAvatarOverlay,
                                onToggleAnimateBg = viewModel::setAnimateBackground
                            )

                            AppScreen.VOICE_STUDIO -> VoiceStudioScreen(
                                settings = settings,
                                availableVoices = availableVoices,
                                alwaysOnRunning = alwaysOnRunning,
                                onBack = { viewModel.navigateTo(AppScreen.LIVE_CALL) },
                                onSelectLanguage = viewModel::selectLanguage,
                                onSelectPersona = viewModel::selectPersona,
                                onSelectVoice = viewModel::selectVoice,
                                onSelectGeminiVoice = viewModel::selectGeminiVoice,
                                onUseNeuralVoiceChange = viewModel::setUseNeuralVoice,
                                onPitchChange = viewModel::setSpeechPitch,
                                onRateChange = viewModel::setSpeechRate,
                                onAutoSpeakChange = viewModel::setAutoSpeak,
                                onAlwaysOnChange = ::toggleAlwaysOnWithPermission,
                                onWakeWordChange = viewModel::setWakeWord,
                                onPreviewVoice = viewModel::previewCurrentVoice
                            )

                            AppScreen.SKILLS_MEMORY -> SkillsMemoryScreen(
                                settings = settings,
                                memories = memories,
                                skills = skills,
                                onBack = { viewModel.navigateTo(AppScreen.LIVE_CALL) },
                                onSaveUserName = viewModel::setUserName,
                                onSaveCustomPrompt = viewModel::setCustomSystemPrompt,
                                onAddMemory = viewModel::addMemory,
                                onDeleteMemory = viewModel::deleteMemory,
                                onAddSkill = viewModel::addSkill,
                                onToggleSkill = viewModel::toggleSkill,
                                onDeleteSkill = viewModel::deleteSkill
                            )
                        }
                    }
                }
            }
        }
    }
}
