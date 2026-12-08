package fi.vladi.valvontapoytakirja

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

    @Test fun freeCanRestoreExistingZipButOnlyPremiumCanCreateOne() {
        val hasPremium = mutableStateOf(false)
        val labels = localBackupLabels(AppLanguage.selected(compose.activity))
        compose.setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalProPersonalTools provides ProPersonalTools(hasPremium.value)) {
                    LocalBackupScreen(onBack = {})
                }
            }
        }
        compose.onNodeWithText(labels[1]).assertDoesNotExist()
        compose.onNodeWithText(labels[2]).assertIsDisplayed()
        compose.runOnIdle { hasPremium.value = true }
        val save = compose.onNodeWithText(labels[1]).assertIsDisplayed()
        val restore = compose.onNodeWithText(labels[2]).assertIsDisplayed()
        org.junit.Assert.assertTrue(save.fetchSemanticsNode().boundsInRoot.top < restore.fetchSemanticsNode().boundsInRoot.top)
    }
}
