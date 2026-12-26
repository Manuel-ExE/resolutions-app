package com.joel.resolutions

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.joel.resolutions.data.UserPreferences
import com.joel.resolutions.data.UserProfile
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TransitionModeUiTest {
    @get:Rule
    val composeRule = createEmptyComposeRule()

    private var scenario: ActivityScenario<MainActivity>? = null

    @After
    fun closeActivity() {
        scenario?.close()
    }

    @Test
    fun fullScreenMode_switchesFromHomeToGoals() {
        launch(modeIsLowEnd = false)
        openMenuAndSwitchToGoals()
    }

    @Test
    fun lowEndMode_switchesFromHomeToGoals() {
        launch(modeIsLowEnd = true)
        openMenuAndSwitchToGoals()
    }

    private fun launch(modeIsLowEnd: Boolean) {
        val context = ApplicationProvider.getApplicationContext<Context>()
        UserPreferences.save(
            context,
            UserProfile(
                name = "UI test",
                country = "United States",
                onboardingComplete = true,
                lowEndTransitions = modeIsLowEnd
            )
        )
        scenario = ActivityScenario.launch(MainActivity::class.java)
        composeRule.waitForIdle()
    }

    private fun openMenuAndSwitchToGoals() {
        composeRule.onNodeWithContentDescription("Open menu").performClick()
        composeRule.onNodeWithText("Goals").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("All goals").assertIsDisplayed()
    }
}
