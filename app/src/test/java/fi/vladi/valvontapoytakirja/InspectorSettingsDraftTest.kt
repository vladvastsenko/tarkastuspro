package fi.vladi.valvontapoytakirja

import fi.vladi.valvontapoytakirja.model.AppSettings
import fi.vladi.valvontapoytakirja.model.SignaturePoint
import fi.vladi.valvontapoytakirja.model.SignatureStroke
import org.junit.Assert.assertEquals
import org.junit.Test

class InspectorSettingsDraftTest {
    private val saved = AppSettings(
        inspectorName = "Original", inspectorCertificateNumber = "123",
        inspectorPhone = "555", inspectorEmail = "original@example.com",
        signatureImagePath = "/settings/signature_original.png", logoPath = "original-logo",
        headerText = "Original header", footerText = "Original footer"
    )

    @Test fun editingDraftDoesNotMutateSavedSettings() {
        val draft = saved.copy(inspectorName = "", signatureImagePath = "", headerText = "", footerText = "")
        assertEquals("", draft.inspectorName)
        assertEquals("Original", saved.inspectorName)
        assertEquals("Original header", saved.headerText)
        assertEquals("Original footer", saved.footerText)
        assertEquals("/settings/signature_original.png", saved.signatureImagePath)
    }

    @Test fun explicitSaveAppliesInspectorFieldsAndLogoAndPreservesCountry() {
        val strokes = listOf(SignatureStroke(listOf(SignaturePoint(0.5f, 0.5f))))
        val draft = saved.copy(inspectorName = "New", inspectorCertificateNumber = "456",
            inspectorPhone = "777", inspectorEmail = "new@example.com",
            signatureImagePath = "", signatureStrokes = strokes,
            headerText = "new header", footerText = "new footer", logoPath = "new-logo")
        val current = saved.copy(defaultCountryCode = "EE")
        assertEquals(draft.copy(defaultCountryCode = "EE"),
            current.withInspectorDetailsFrom(draft))
    }

    @Test fun replacingImageRequiresExplicitCommit() {
        val draft = saved.copy(signatureImagePath = "/settings/signature_new.png", logoPath = "")
        assertEquals("original-logo", saved.logoPath)
        assertEquals("", saved.withInspectorDetailsFrom(draft).logoPath)
        assertEquals("/settings/signature_original.png", saved.signatureImagePath)
        assertEquals("/settings/signature_new.png", saved.withInspectorDetailsFrom(draft).signatureImagePath)
    }
}
