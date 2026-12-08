package fi.vladi.valvontapoytakirja

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import fi.vladi.valvontapoytakirja.cloud.SharedPdfDriveActions
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SharedPdfDriveAndroidTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun sharedDriveOffersFolderSelectionAndThenOpeningOnly() {
        var chosen = 0
        var opened = 0
        val folderSelected = mutableStateOf(false)
        compose.setContent {
            MaterialTheme {
                Column {
                    SharedPdfDriveActions("Choose test folder", "Open test folder",
                        folderSelected = folderSelected.value, enabled = true,
                        onChoose = { chosen++; folderSelected.value = true }, onOpen = { opened++ })
                }
            }
        }

        compose.onNodeWithText("Open test folder").assertDoesNotExist()
        compose.onNodeWithText("Choose test folder").performClick()
        compose.runOnIdle { assertEquals(1, chosen); assertEquals(0, opened) }
        compose.onNodeWithText("Open test folder").performClick()
        compose.runOnIdle { assertEquals(1, opened) }
        listOf("Publish PDF", "Опубликовать PDF", "Julkaise PDF").forEach {
            compose.onNodeWithText(it).assertDoesNotExist()
        }
        compose.onNodeWithText(compose.activity.getString(R.string.cloud_sync_now)).assertDoesNotExist()
        compose.onNodeWithText(compose.activity.getString(R.string.cloud_invite_teammate)).assertDoesNotExist()
    }
}
