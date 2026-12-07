package com.skysoftsolutions.localaiapp.ui

import android.content.Context
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.skysoftsolutions.localaiapp.R
import com.skysoftsolutions.localaiapp.core.designsystem.RadheRadheTheme
import com.skysoftsolutions.localaiapp.core.designsystem.ThemeMode
import com.skysoftsolutions.localaiapp.feature.home.domain.model.HomeDashboardStats
import com.skysoftsolutions.localaiapp.feature.home.domain.model.JaapLiveState
import com.skysoftsolutions.localaiapp.feature.jaap.presentation.JaapScreen
import com.skysoftsolutions.localaiapp.feature.jaap.presentation.JaapUiState
import com.skysoftsolutions.localaiapp.feature.onboarding.presentation.OnboardingScreen
import com.skysoftsolutions.localaiapp.feature.onboarding.presentation.OnboardingUiState
import com.skysoftsolutions.localaiapp.feature.sankalp.presentation.SankalpScreen
import com.skysoftsolutions.localaiapp.feature.sankalp.presentation.SankalpUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RadheRadheComposeUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context
        get() = ApplicationProvider.getApplicationContext()

    @Test
    fun onboardingFlow_navigatesThreePagesAndCompletes() {
        var completed = false
        var selectedGoal = 108L

        composeRule.setContent {
            var state by remember { mutableStateOf(OnboardingUiState(selectedGoal = 108L)) }
            RadheRadheTheme(themeMode = ThemeMode.LIGHT) {
                OnboardingScreen(
                    uiState = state,
                    presetGoals = listOf(108L, 1_008L, 5_400L, 10_800L, 21_600L),
                    onSelectPresetGoal = {
                        selectedGoal = it
                        state = state.copy(selectedGoal = it, isCustomGoalSelected = false)
                    },
                    onSelectCustomMode = { state = state.copy(isCustomGoalSelected = true) },
                    onCustomGoalChange = {},
                    onComplete = { completed = true }
                )
            }
        }

        // Page 1 -> Next
        composeRule.onNodeWithText(context.getString(R.string.onboarding_next)).performClick()
        // Page 2 -> Select 1,008 and confirm
        composeRule.onNodeWithText("1,008").performScrollTo().performClick()
        composeRule.onNodeWithText(context.getString(R.string.onboarding_sankalp_confirm)).performClick()
        // Page 3 -> Start Sadhana
        composeRule.onNodeWithText(context.getString(R.string.onboarding_start)).performClick()

        assertEquals(1_008L, selectedGoal)
        assertTrue(completed)
    }

    @Test
    fun jaapScreen_rapidTapsIncrementAndResetShowsConfirmationDialog() {
        composeRule.setContent {
            var count by remember { mutableLongStateOf(0L) }
            var showReset by remember { mutableStateOf(false) }

            val state = JaapUiState(
                liveState = JaapLiveState(
                    activeDateKey = "2026-04-15",
                    currentMalaBeads = (count % 108).toInt(),
                    sessionChantCount = count,
                    sessionMalasCompleted = (count / 108).toInt(),
                    sessionTarget = 108,
                    todayTotalChants = count,
                    todayCompletedMalas = (count / 108).toInt(),
                    dailyGoal = 108L
                ),
                displayBeads = (count % 108).toInt(),
                showResetDialog = showReset
            )

            RadheRadheTheme(themeMode = ThemeMode.LIGHT) {
                JaapScreen(
                    uiState = state,
                    presetTargets = listOf(27, 54, 108, 1008),
                    contentPadding = PaddingValues(0.dp),
                    onBackClick = {},
                    onTapChant = { count++ },
                    onDecrement = { if (count > 0) count-- },
                    onUndo = {},
                    onSelectTarget = {},
                    onOpenCustomTarget = {},
                    onDismissCustomTarget = {},
                    onConfirmCustomTarget = {},
                    onRequestReset = { showReset = true },
                    onDismissReset = { showReset = false },
                    onConfirmReset = {
                        count = 0
                        showReset = false
                    },
                    onSaveSession = {},
                    onToggleSound = {},
                    onToggleVibration = {},
                    onToggleKeepAwake = {}
                )
            }
        }

        val tapButton = composeRule.onNodeWithContentDescription("Increment count")
        repeat(5) { tapButton.performClick() }

        composeRule.onAllNodesWithText("5 / 108", substring = true)[0].assertIsDisplayed()

        // Request reset -> confirmation dialog must appear
        composeRule.onNodeWithText(context.getString(R.string.jaap_reset)).performScrollTo().performClick()
        composeRule.onNodeWithText(context.getString(R.string.jaap_reset_confirm_title)).assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.confirm)).performClick()
        composeRule.onAllNodesWithText("0 / 108", substring = true)[0].assertIsDisplayed()
    }

    @Test
    fun sankalpScreen_updatesGoalSelection() {
        var savedGoal = 108L
        composeRule.setContent {
            var draftGoal by remember { mutableLongStateOf(108L) }
            var savedBanner by remember { mutableStateOf(false) }
            val state = SankalpUiState(
                stats = HomeDashboardStats(todayChants = 54L, dailyGoal = savedGoal),
                selectedDraftGoal = draftGoal,
                goalUpdatedBanner = savedBanner
            )
            RadheRadheTheme(themeMode = ThemeMode.LIGHT) {
                SankalpScreen(
                    uiState = state,
                    presetGoals = listOf(108L, 1_008L, 5_400L),
                    contentPadding = PaddingValues(0.dp),
                    onBackClick = {},
                    onSelectPreset = { draftGoal = it },
                    onSelectCustom = {},
                    onCustomInputChange = {},
                    onSaveGoal = {
                        savedGoal = draftGoal
                        savedBanner = true
                    },
                    onOpenReminders = {}
                )
            }
        }

        composeRule.onNodeWithText("1,008").performScrollTo().performClick()
        composeRule.onNodeWithText("${context.getString(R.string.save)} (1,008)")
            .performScrollTo()
            .performClick()
        assertEquals(1_008L, savedGoal)
    }
}
