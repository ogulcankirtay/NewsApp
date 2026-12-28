package com.oglcnkrty.feature.auth.login

import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import com.oglcnkrty.core.common.error.AppException
import com.oglcnkrty.core.common.ui.messageRes
import com.oglcnkrty.feature.auth.R
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class LoginContentTest {

    @get:Rule
    val compose = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val button = hasText(context.getString(R.string.login_button)) and hasClickAction()

    @Test
    fun emptyFormCannotBeSent() {
        compose.setContent { LoginContent(LoginUiState(), {}, {}, {}) }
        compose.onNode(button).assertIsNotEnabled()
    }

    @Test
    fun errorIsShownAndTheFormCanBeSentAgain() {
        val error = AppException.InvalidCredentials()
        var logins = 0
        compose.setContent {
            LoginContent(LoginUiState("emilys", "wrong", error = error), {}, {}, { logins++ })
        }
        compose.onNodeWithText(context.getString(error.messageRes())).assertExists()
        compose.onNode(button).assertIsEnabled().performClick()
        assertEquals(1, logins)
    }
}
