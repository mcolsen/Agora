package com.newoether.agora.ui.chat.bottombar

import android.app.Application
import android.text.InputType
import android.view.inputmethod.EditorInfo
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.InterceptPlatformTextInput
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performClick
import kotlinx.coroutines.awaitCancellation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class ChatComposerLayoutTest {
    @get:Rule val compose = createComposeRule()

    @OptIn(ExperimentalComposeUiApi::class)
    @Test fun composerRequestsSentenceCapitalizationAndAutocorrectForMultilineText() {
        val info = EditorInfo()
        val field = TextFieldState()
        val focus = FocusRequester()
        compose.setContent {
            InterceptPlatformTextInput(interceptor = { request, _ ->
                request.createInputConnection(info)
                awaitCancellation()
            }) {
                ChatComposerLayout(
                    textFieldState = field,
                    focusRequester = focus,
                    onInputFocusChanged = {},
                    isExpanded = false,
                    isExpandAnimating = false,
                    onExpand = {},
                    onCollapse = {},
                    controls = {},
                )
            }
        }

        compose.onNode(hasSetTextAction()).performClick()
        compose.runOnIdle {
            assertEquals(InputType.TYPE_CLASS_TEXT, info.inputType and InputType.TYPE_MASK_CLASS)
            assertTrue(info.inputType and InputType.TYPE_TEXT_FLAG_CAP_SENTENCES != 0)
            assertTrue(info.inputType and InputType.TYPE_TEXT_FLAG_AUTO_CORRECT != 0)
            assertTrue(info.inputType and InputType.TYPE_TEXT_FLAG_MULTI_LINE != 0)
        }
    }
}
