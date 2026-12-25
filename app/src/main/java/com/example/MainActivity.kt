package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.SettingsGuideScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.VoiceFiltersScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.BdLiveVoiceReaderTheme
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.StudioNavyBase
import com.example.ui.theme.StudioNavyVoid
import com.example.ui.theme.StudioTextSecondary
import com.example.ui.viewmodel.ReaderViewModel

private enum class AppStage {
    SPLASH,
    WELCOME,
    MAIN
}

private enum class MainTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    DASHBOARD("dashboard", R.string.nav_dashboard, Icons.Rounded.Dashboard, Icons.Outlined.Dashboard),
    VOICE("voice", R.string.nav_voice, Icons.Rounded.Tune, Icons.Outlined.Tune),
    HISTORY("history", R.string.nav_history, Icons.Rounded.History, Icons.Outlined.History),
    SETTINGS("settings", R.string.nav_settings, Icons.Rounded.Settings, Icons.Outlined.Settings)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        val container = (application as BdLiveReaderApp).container

        setContent {
            BdLiveVoiceReaderTheme {
                val readerViewModel: ReaderViewModel = viewModel(
                    factory = ReaderViewModel.Factory(
                        controller = container.liveReaderController,
                        localRepository = container.localRepository,
                        settingsDataStore = container.settingsDataStore
                    )
                )
                BdLiveVoiceReaderRoot(viewModel = readerViewModel)
            }
        }
    }
}

@Composable
private fun BdLiveVoiceReaderRoot(viewModel: ReaderViewModel) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val session by viewModel.session.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()
    val blockedRules by viewModel.blockedRules.collectAsStateWithLifecycle()
    val recentStreams by viewModel.recentStreams.collectAsStateWithLifecycle()
    val isBengaliVoiceAvailable by viewModel.isBengaliVoiceAvailable.collectAsStateWithLifecycle()

    var stage by rememberSaveable { mutableStateOf(AppStage.SPLASH) }
    var currentTab by rememberSaveable { mutableStateOf(MainTab.DASHBOARD) }

    var hasNotificationPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        )
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotificationPermission = granted
    }

    val requestNotificationIfNeeded: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    when (stage) {
        AppStage.SPLASH -> SplashScreen(
            onFinished = {
                stage = if (settings.hasSeenWelcome) AppStage.MAIN else AppStage.WELCOME
            }
        )

        AppStage.WELCOME -> WelcomeScreen(
            onGetStarted = {
                viewModel.markWelcomeSeen()
                stage = AppStage.MAIN
            }
        )

        AppStage.MAIN -> {
            BackHandler(enabled = currentTab != MainTab.DASHBOARD) {
                currentTab = MainTab.DASHBOARD
            }

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 600.dp

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = StudioNavyVoid,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    bottomBar = {
                        if (!useRail) {
                            NavigationBar(
                                containerColor = StudioNavyBase,
                                windowInsets = WindowInsets.navigationBars
                            ) {
                                MainTab.entries.forEach { tab ->
                                    val selected = currentTab == tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { currentTab = tab },
                                        modifier = Modifier.testTag("nav_${tab.route}"),
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = stringResource(tab.labelRes)
                                            )
                                        },
                                        label = { Text(stringResource(tab.labelRes)) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = EmeraldBright,
                                            selectedTextColor = EmeraldBright,
                                            indicatorColor = EmeraldContainer,
                                            unselectedIconColor = StudioTextSecondary,
                                            unselectedTextColor = StudioTextSecondary
                                        )
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (useRail) {
                            NavigationRail(
                                containerColor = StudioNavyBase,
                                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                            ) {
                                MainTab.entries.forEach { tab ->
                                    val selected = currentTab == tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { currentTab = tab },
                                        modifier = Modifier.testTag("rail_${tab.route}"),
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = stringResource(tab.labelRes)
                                            )
                                        },
                                        label = { Text(stringResource(tab.labelRes)) },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = EmeraldBright,
                                            selectedTextColor = EmeraldBright,
                                            indicatorColor = EmeraldContainer,
                                            unselectedIconColor = StudioTextSecondary,
                                            unselectedTextColor = StudioTextSecondary
                                        )
                                    )
                                }
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize(),
                            color = Color.Transparent
                        ) {
                            val hasApiKey = viewModel.hasConfiguredBuildKey ||
                                settings.customYouTubeApiKey.isNotBlank()

                            when (currentTab) {
                                MainTab.DASHBOARD -> DashboardScreen(
                                    session = session,
                                    recentComments = history,
                                    recentStreams = recentStreams,
                                    isBengaliVoiceAvailable = isBengaliVoiceAvailable,
                                    aiNoticeBn = viewModel.aiNoticeBn,
                                    hasApiKey = hasApiKey,
                                    onConnectStream = { url -> viewModel.connectToStream(url) },
                                    onStartReading = {
                                        requestNotificationIfNeeded()
                                        viewModel.startReading()
                                    },
                                    onPauseReading = viewModel::pauseReading,
                                    onResumeReading = viewModel::resumeReading,
                                    onStopReading = viewModel::stopReading,
                                    onRepeatLast = viewModel::repeatLastComment,
                                    onSampleTest = viewModel::enqueueSampleTestComments,
                                    onGenerateSummary = viewModel::generateAiSummary,
                                    onDismissError = viewModel::dismissError,
                                    onOpenSettings = { currentTab = MainTab.SETTINGS }
                                )

                                MainTab.VOICE -> VoiceFiltersScreen(
                                    settings = settings,
                                    blockedRules = blockedRules,
                                    aiNoticeBn = viewModel.aiNoticeBn,
                                    onSelectLanguage = viewModel::setOutputLanguage,
                                    onUpdateSettings = viewModel::updateSettings,
                                    onTestVoice = viewModel::testVoice,
                                    onAddBlockedRule = viewModel::addBlockedRule,
                                    onRemoveBlockedRule = viewModel::removeBlockedRule
                                )

                                MainTab.HISTORY -> HistoryScreen(
                                    comments = history,
                                    onReplayComment = viewModel::replayComment,
                                    onClearHistory = viewModel::clearHistory
                                )

                                MainTab.SETTINGS -> SettingsGuideScreen(
                                    settings = settings,
                                    hasConfiguredBuildKey = viewModel.hasConfiguredBuildKey,
                                    hasNotificationPermission = hasNotificationPermission,
                                    aiNoticeBn = viewModel.aiNoticeBn,
                                    onUpdateSettings = viewModel::updateSettings,
                                    onRequestNotificationPermission = requestNotificationIfNeeded
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
