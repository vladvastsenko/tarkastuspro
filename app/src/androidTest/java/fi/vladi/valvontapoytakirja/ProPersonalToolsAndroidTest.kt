package fi.vladi.valvontapoytakirja

import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import fi.vladi.tarkastuspoytakirja.AppLanguage
import fi.vladi.valvontapoytakirja.model.MaterialEntry
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProPersonalToolsAndroidTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun freeCanEnterMaterialsAndCatalogAppearsOnlyWithEntitlement() {
        val hasPremium = mutableStateOf(false)
        val material = mutableStateOf(MaterialEntry(category = "Vedeneriste", productName = "Existing material"))
        val context = compose.activity
        val manufacturer = context.getString(R.string.ui_choose_manufacturer)
        compose.setContent {
            MaterialTheme {
                MaterialCard(
                    material.value, familyManufacturer = "", isFamilyAnchor = false,
                    useCatalog = hasPremium.value, canSelectCatalog = { hasPremium.value },
                    onChange = { material.value = it }, onRemove = {},
                )
            }
        }
        compose.onNodeWithText(manufacturer).assertDoesNotExist()
        compose.onNode(hasSetTextAction() and hasText("Existing material")).performTextReplacement("Manual material")
        compose.runOnIdle { assertEquals("Manual material", material.value.productName) }

        compose.runOnIdle { hasPremium.value = true }
        compose.onNodeWithText(manufacturer).assertIsDisplayed()
        compose.onNodeWithText(manufacturer).performClick()
        compose.onNodeWithText("Kiilto", substring = true).assertExists()
        compose.runOnIdle { hasPremium.value = false }
        compose.onNodeWithText(manufacturer).assertDoesNotExist()
        compose.onNode(hasSetTextAction() and hasText("Manual material")).assertExists()
        compose.runOnIdle { assertEquals("Manual material", material.value.productName) }
    }

    @Test fun waterproofingEditorShowsSeparateFloorOnlyAfterOptIn() {
        val report = mutableStateOf(fi.vladi.valvontapoytakirja.model.InspectionReport())
        val context = compose.activity
        val different = context.getString(R.string.ui_floor_different_waterproofing)
        val same = context.getString(R.string.ui_floor_same_waterproofing)
        compose.setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalProPersonalTools provides ProPersonalTools(false)) {
                    EditorScreen(report.value, emptyList(), emptyList(), emptyList(),
                        onChange = { report.value = it }, onAcceptedAttachment = {}, pdfBusy = false,
                        onBack = {}, onCamera = {}, onGallery = {}, onSaveTemplate = {},
                        onExport = {}, onPreview = {}, onDeletePhoto = {})
                }
            }
        }
        compose.onNodeWithText(same).assertDoesNotExist()
        compose.onNodeWithText(different).performScrollTo().assertIsDisplayed().performClick()
        compose.onNodeWithText(different).assertDoesNotExist()
        compose.onNodeWithText(same).performScrollTo().assertIsDisplayed().performClick()
        compose.onNodeWithText(different).performScrollTo().assertIsDisplayed()
    }

    @Test fun premiumCanSaveAndRestoreDeviceZipWithoutDriveControls() {
        val hasPremium = mutableStateOf(false)
        val labels = localBackupLabels(AppLanguage.selected(compose.activity))
        compose.setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalProPersonalTools provides ProPersonalTools(hasPremium.value)) {
                    LocalBackupScreen(onBack = {})
                }
            }
        }
        val save = compose.onNodeWithText(labels[1])
        val restore = compose.onNodeWithText(labels[2])
        save.assertDoesNotExist()
        restore.assertDoesNotExist()
        compose.onNodeWithText(compose.activity.getString(R.string.cloud_choose_private_backup_folder)).assertDoesNotExist()
        compose.runOnIdle { hasPremium.value = true }
        save.assertIsDisplayed().assertIsEnabled()
        restore.assertIsDisplayed().assertIsEnabled()
        compose.onNodeWithText(compose.activity.getString(R.string.cloud_choose_private_backup_folder)).assertDoesNotExist()
        org.junit.Assert.assertTrue(save.fetchSemanticsNode().boundsInRoot.top < restore.fetchSemanticsNode().boundsInRoot.top)
        compose.runOnIdle { hasPremium.value = false }
        save.assertDoesNotExist()
        restore.assertDoesNotExist()

        val intent = CreateDeviceBackup().createIntent(compose.activity, "backup.zip")
        assertEquals(Intent.ACTION_CREATE_DOCUMENT, intent.action)
        org.junit.Assert.assertTrue(intent.getBooleanExtra(Intent.EXTRA_LOCAL_ONLY, false))
        val openIntent = OpenDeviceBackup().createIntent(compose.activity, arrayOf("application/zip"))
        assertEquals(Intent.ACTION_OPEN_DOCUMENT, openIntent.action)
        org.junit.Assert.assertTrue(openIntent.getBooleanExtra(Intent.EXTRA_LOCAL_ONLY, false))
    }
}
