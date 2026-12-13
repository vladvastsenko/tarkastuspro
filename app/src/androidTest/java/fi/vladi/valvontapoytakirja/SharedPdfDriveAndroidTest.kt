package fi.vladi.valvontapoytakirja

import android.net.Uri
import android.os.ParcelFileDescriptor
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import fi.vladi.tarkastuspoytakirja.SuiteProTheme
import fi.vladi.valvontapoytakirja.cloud.SharedPdfDriveActions
import fi.vladi.valvontapoytakirja.cloud.SharedPdfEntry
import fi.vladi.valvontapoytakirja.cloud.SharedPdfPickerDialog
import fi.vladi.valvontapoytakirja.cloud.SharedPdfPickerEntries
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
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
    @Test fun pickerKeepsLeftAlignedWrappingFileRowsRefreshAndBack() {
        var refreshed = 0
        var dismissed = 0
        val short = SharedPdfEntry(Uri.parse("content://fixture/1"), "A.pdf", false)
        val long = SharedPdfEntry(
            Uri.parse("content://fixture/2"),
            "Esimerkkikohteen kosteuden mittausraportti — tarkistettu 08.12.2026.pdf",
            false,
        )
        compose.setContent {
            val current = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(current.density, fontScale = 1.5f)) {
                SuiteProTheme {
                    var selected by remember { mutableStateOf<SharedPdfEntry?>(null) }
                    SharedPdfPickerDialog(currentTitle = selected?.name, busy = false, onBack = {
                        if (selected == null) dismissed++ else selected = null
                    }) {
                        if (selected == null) {
                            SharedPdfPickerEntries(
                                entries = listOf(short, long), busy = false, loading = false,
                                refreshLabel = "Päivitä", onEntry = { selected = it }, onRefresh = { refreshed++ },
                            )
                        }
                    }
                }
            }
        }

        compose.onNodeWithText("Tarkastus PDF").assertIsDisplayed()
        val shortRow = compose.onNodeWithText("PDF · ${short.name}").assertHasClickAction().assertHeightIsAtLeast(48.dp)
        val longRow = compose.onNodeWithText("PDF · ${long.name}").assertHasClickAction().assertHeightIsAtLeast(48.dp)
        val firstBounds = shortRow.fetchSemanticsNode().boundsInRoot
        val secondBounds = longRow.fetchSemanticsNode().boundsInRoot
        assertEquals(firstBounds.left, secondBounds.left, 1f)
        assertEquals(firstBounds.right, secondBounds.right, 1f)
        assertTrue(secondBounds.top > firstBounds.bottom)
        assertTrue(secondBounds.height > firstBounds.height)
        val layouts = mutableListOf<TextLayoutResult>()
        compose.onNodeWithText("PDF · ${long.name}", useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { getter -> getter(layouts) }
        assertTrue(layouts.single().lineCount > 1)
        assertFalse(layouts.single().hasVisualOverflow)
        assertEquals(androidx.compose.ui.text.style.TextAlign.Start, layouts.single().layoutInput.style.textAlign)

        if (BuildConfig.OFFLINE_PREVIEW) {
            val capture = InstrumentationRegistry.getInstrumentation().uiAutomation.executeShellCommand(
                "screencap -p /data/local/tmp/suite-pro-shared-drive.png"
            )
            ParcelFileDescriptor.AutoCloseInputStream(capture).use { it.readBytes() }
        }

        compose.onNodeWithText("Päivitä").performScrollTo().assertHasClickAction().performClick()
        compose.runOnIdle { assertEquals(1, refreshed) }
        longRow.performScrollTo().performClick()
        compose.onNodeWithText(long.name).assertIsDisplayed()
        compose.onNodeWithText(compose.activity.getString(R.string.cloud_back)).performClick()
        compose.onNodeWithText("Tarkastus PDF").assertIsDisplayed()
        compose.onNodeWithText(compose.activity.getString(R.string.cloud_back)).performClick()
        compose.runOnIdle { assertEquals(1, dismissed) }
    }
}
