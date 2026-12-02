package fi.vladi.valvontapoytakirja

import fi.vladi.tarkastuspoytakirja.model.EuropeanReportText

internal val pendingPdfCaptionsByLanguage get()=EuropeanReportText.pdfCaptions
internal val pendingPortuguesePdfCaptions get()=pendingPdfCaptionsByLanguage.getValue("pt")
internal val pendingCzechPdfCaptions get()=pendingPdfCaptionsByLanguage.getValue("cs")
internal val pendingRomanianPdfCaptions get()=pendingPdfCaptionsByLanguage.getValue("ro")
internal val pendingHungarianPdfCaptions get()=pendingPdfCaptionsByLanguage.getValue("hu")
internal val pendingGreekPdfCaptions get()=pendingPdfCaptionsByLanguage.getValue("el")
internal val pendingSlovakPdfCaptions get()=pendingPdfCaptionsByLanguage.getValue("sk")
internal val pendingBulgarianPdfCaptions get()=pendingPdfCaptionsByLanguage.getValue("bg")
internal val pendingCroatianPdfCaptions get()=pendingPdfCaptionsByLanguage.getValue("hr")
internal val pendingSlovenianPdfCaptions get()=pendingPdfCaptionsByLanguage.getValue("sl")
internal val pendingUkrainianPdfCaptions get()=pendingPdfCaptionsByLanguage.getValue("uk")
internal val pendingIcelandicPdfCaptions get()=pendingPdfCaptionsByLanguage.getValue("is")
