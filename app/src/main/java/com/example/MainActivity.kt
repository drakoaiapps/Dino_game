package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.game.AppScreen
import com.example.game.GameViewModel
import com.example.ui.CardsScreen
import com.example.ui.DigScreen
import com.example.ui.DinosScreen
import com.example.ui.FutureSecretEndingScreen
import com.example.ui.GameScreen
import com.example.ui.HomeScreen
import com.example.ui.IntroStoryScreen
import com.example.ui.MissionsScreen
import com.example.ui.ShellyNotebookScreen
import com.example.ui.ShopScreen
import com.example.ui.StoryEndingScreen
import com.example.ui.TrophiesScreen
import com.example.ui.theme.DinoCaosTheme

class MainActivity : ComponentActivity() {
    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DinoCaosTheme {
                val screen by viewModel.screen.collectAsStateWithLifecycle()
                val saveData by viewModel.saveData.collectAsStateWithLifecycle()
                val selectedDiff by viewModel.selectedDifficulty.collectAsStateWithLifecycle()
                val selectedMode by viewModel.selectedMode.collectAsStateWithLifecycle()
                val hud by viewModel.hud.collectAsStateWithLifecycle()

                when (screen) {
                    AppScreen.MENU -> HomeScreen(
                        saveData = saveData,
                        selectedDifficulty = selectedDiff,
                        selectedMode = selectedMode,
                        onSelectDifficulty = viewModel::selectDifficulty,
                        onSelectMode = viewModel::selectMode,
                        onPlay = viewModel::startRun,
                        onPlayClassic = viewModel::startClassicRun,
                        onNavigate = viewModel::openScreen,
                        onToggleSound = viewModel::toggleSound,
                        onToggleHaptics = viewModel::toggleHaptics,
                        onStartTutorial = viewModel::startTutorial,
                        onExportSaveCode = viewModel::exportSaveCode,
                        onImportSaveCode = viewModel::importSaveCode,
                        onExportSaveJson = viewModel::exportSaveJson,
                        onImportSaveJson = viewModel::importSaveJson,
                        onClaimDailyReward = viewModel::claimDailyReward,
                    )

                    AppScreen.PLAYING -> GameScreen(
                        engine = viewModel.engine,
                        hud = hud,
                        onJump = viewModel::onJump,
                        onDuckChanged = viewModel::onDuckChanged,
                        onDash = viewModel::onDash,
                        onPause = viewModel::pauseGame,
                        onResume = viewModel::resumeGame,
                        onRetry = viewModel::retryRun,
                        onPickCard = viewModel::pickCard,
                        onSkipTutorial = viewModel::skipTutorial,
                        onBackToMenu = { viewModel.openScreen(AppScreen.MENU) },
                    )

                    AppScreen.CARDS -> CardsScreen(
                        saveData = saveData,
                        onBack = { viewModel.openScreen(AppScreen.MENU) },
                    )

                    AppScreen.SHOP -> ShopScreen(
                        saveData = saveData,
                        onBuyUpgrade = viewModel::buyUpgrade,
                        onBuyOrEquipRelic = viewModel::buyOrEquipRelic,
                        onBack = { viewModel.openScreen(AppScreen.MENU) },
                    )

                    AppScreen.DINOS -> DinosScreen(
                        saveData = saveData,
                        onUnlockOrSelect = viewModel::unlockOrSelectSkin,
                        onUnlockOrSelectCharacterSkin = viewModel::unlockOrSelectCharacterSkin,
                        onBack = { viewModel.openScreen(AppScreen.MENU) },
                    )

                    AppScreen.MISSIONS -> MissionsScreen(
                        saveData = saveData,
                        onClaim = viewModel::claimMission,
                        onBack = { viewModel.openScreen(AppScreen.MENU) },
                    )

                    AppScreen.DIG -> DigScreen(
                        saveData = saveData,
                        onPerformDig = viewModel::performDig,
                        onPebbleAmber = viewModel::awardDigPebbleAmber,
                        onBack = { viewModel.openScreen(AppScreen.MENU) },
                        onWatchEnding = { viewModel.openScreen(AppScreen.STORY_ENDING) },
                    )

                    AppScreen.STORY_INTRO -> IntroStoryScreen(
                        onFinish = viewModel::completeIntroStory,
                        onBack = { viewModel.openScreen(AppScreen.MENU) },
                    )

                    AppScreen.STORY_ENDING -> StoryEndingScreen(
                        alreadySeen = saveData.storyEndingSeen,
                        onFinish = viewModel::completeShellyEnding,
                        onBack = { viewModel.openScreen(AppScreen.MENU) },
                    )

                    AppScreen.FUTURE_SECRET_ENDING -> FutureSecretEndingScreen(
                        onFinish = viewModel::completeFutureSecretEnding,
                        onBack = { viewModel.openScreen(AppScreen.MENU) },
                    )

                    AppScreen.NOTEBOOK -> ShellyNotebookScreen(
                        saveData = saveData,
                        onBack = { viewModel.openScreen(AppScreen.MENU) },
                    )

                    AppScreen.TROPHIES -> TrophiesScreen(
                        saveData = saveData,
                        onClaimAchievement = viewModel::claimAchievement,
                        onBack = { viewModel.openScreen(AppScreen.MENU) },
                    )
                }
            }
        }
    }

    override fun onPause() {
        super.onPause()
        viewModel.pauseGame()
    }
}
