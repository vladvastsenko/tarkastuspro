package fi.vladi.valvontapoytakirja

import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import fi.vladi.tarkastuspoytakirja.AppLanguage
import fi.vladi.valvontapoytakirja.cloud.PublishSharedPdfDialog
import fi.vladi.valvontapoytakirja.cloud.SharedPdfDriveActions
import fi.vladi.valvontapoytakirja.cloud.sharedPdfCommonFolderLabel
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SharedPdfDriveAndroidTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun driveEntryPointsAreSeparateAndNeverOfferEditableSync() {
        var opened = 0
        var published = 0
        compose.setContent {
            MaterialTheme {
                Column {
                    SharedPdfDriveActions("Test open", "Test publish", true,
                        onOpen = { opened++ }, onPublish = { published++ })
                }
            }
        }
        compose.onNodeWithText("Test publish").performClick()
        compose.runOnIdle { assertEquals(1, published); assertEquals(0, opened) }
        compose.onNodeWithText("Test open").performClick()
        compose.runOnIdle { assertEquals(1, published); assertEquals(1, opened) }
        compose.onNodeWithText(compose.activity.getString(R.string.cloud_sync_now)).assertDoesNotExist()
    }

    @Test fun publishDialogShowsLocallyChosenPathsButDoesNotAutomaticallyUpload() {
        compose.setContent {
            MaterialTheme {
                PublishSharedPdfDialog(Uri.parse("content://fixture/tree/root"), "fixture",
                    destinations = listOf("_Client — Object_sync"),
                    onDismiss = {}, onResult = { error("No PDF selected") })
            }
        }
        val common = sharedPdfCommonFolderLabel(AppLanguage.selected(compose.activity))
        compose.onNodeWithText(common).assertExists()
        compose.onNodeWithText("_Client — Object_sync").assertExists()
    }
}
