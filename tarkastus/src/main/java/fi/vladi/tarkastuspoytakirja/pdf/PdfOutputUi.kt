package fi.vladi.tarkastuspoytakirja.pdf

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.ContextWrapper
import android.os.Handler
import android.os.Looper
import android.text.format.Formatter
import fi.vladi.tarkastuspoytakirja.AppLanguage
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume

data class PdfOutputLabels(val title:String, val ordinary:String, val high:String)

fun pdfOutputLabels(context:Context):PdfOutputLabels = pdfOutputLabels(AppLanguage.selected(context))

fun pdfOutputLabels(language:String):PdfOutputLabels = outputRows[language] ?: outputRows.getValue("en")

private val outputRows = mapOf(
    "en" to PdfOutputLabels("PDF photo quality", "Standard PDF", "High quality"),
    "fi" to PdfOutputLabels("PDF-kuvien laatu", "Tavallinen PDF", "Korkea laatu"),
    "ru" to PdfOutputLabels("Качество фотографий в PDF", "Обычный PDF", "Высокое качество"),
    "et" to PdfOutputLabels("PDF-i fotode kvaliteet", "Tavaline PDF", "Kõrge kvaliteet"),
    "sv" to PdfOutputLabels("Fotokvalitet i PDF", "Standard-PDF", "Hög kvalitet"),
    "nb" to PdfOutputLabels("Bildekvalitet i PDF", "Standard-PDF", "Høy kvalitet"),
    "da" to PdfOutputLabels("Fotokvalitet i PDF", "Standard-PDF", "Høj kvalitet"),
    "de" to PdfOutputLabels("Fotoqualität im PDF", "Standard-PDF", "Hohe Qualität"),
    "fr" to PdfOutputLabels("Qualité des photos dans le PDF", "PDF standard", "Haute qualité"),
    "es" to PdfOutputLabels("Calidad de las fotos en PDF", "PDF estándar", "Alta calidad"),
    "it" to PdfOutputLabels("Qualità delle foto nel PDF", "PDF standard", "Alta qualità"),
    "pl" to PdfOutputLabels("Jakość zdjęć w PDF", "Standardowy PDF", "Wysoka jakość"),
    "lt" to PdfOutputLabels("PDF nuotraukų kokybė", "Standartinis PDF", "Aukšta kokybė"),
    "lv" to PdfOutputLabels("PDF fotoattēlu kvalitāte", "Standarta PDF", "Augsta kvalitāte"),
    "nl" to PdfOutputLabels("Fotokwaliteit in PDF", "Standaard-pdf", "Hoge kwaliteit"),
    "pt" to PdfOutputLabels("Qualidade das fotografias no PDF", "PDF padrão", "Alta qualidade"),
    "cs" to PdfOutputLabels("Kvalita fotografií v PDF", "Standardní PDF", "Vysoká kvalita"),
    "sk" to PdfOutputLabels("Kvalita fotografií v PDF", "Štandardný PDF", "Vysoká kvalita"),
    "hu" to PdfOutputLabels("A PDF fényképeinek minősége", "Normál PDF", "Kiváló minőség"),
    "ro" to PdfOutputLabels("Calitatea fotografiilor în PDF", "PDF standard", "Calitate înaltă"),
    "bg" to PdfOutputLabels("Качество на снимките в PDF", "Стандартен PDF", "Високо качество"),
    "hr" to PdfOutputLabels("Kvaliteta fotografija u PDF-u", "Standardni PDF", "Visoka kvaliteta"),
    "sl" to PdfOutputLabels("Kakovost fotografij v PDF", "Standardni PDF", "Visoka kakovost"),
    "el" to PdfOutputLabels("Ποιότητα φωτογραφιών στο PDF", "Τυπικό PDF", "Υψηλή ποιότητα"),
    "uk" to PdfOutputLabels("Якість фотографій у PDF", "Звичайний PDF", "Висока якість"),
    "is" to PdfOutputLabels("Myndgæði í PDF", "Venjulegt PDF", "Mikil gæði"),
)

fun pdfOutputSize(context:Context,file:File):String = Formatter.formatShortFileSize(context,file.length())

private tailrec fun Context.activity():Activity? = when(this){
    is Activity -> this
    is ContextWrapper -> if(baseContext === this) null else baseContext.activity()
    else -> null
}

/** Ask about the actual rendered file before it is archived, counted, or sent anywhere. */
suspend fun confirmPdfOutput(context:Context,file:File):Boolean = withContext(Dispatchers.Main.immediate){
    val owner=context.activity() ?: return@withContext false
    if(owner.isFinishing || owner.isDestroyed || !file.isFile || file.length() <= 0L) return@withContext false
    val labels=pdfOutputLabels(context)
    val profile=if(PdfPhotoQuality.selected(context)==PdfPhotoQuality.HIGH) labels.high else labels.ordinary
    suspendCancellableCoroutine { result ->
        val dialog=AlertDialog.Builder(context).setTitle("PDF · "+pdfOutputSize(context,file))
            .setMessage(profile)
            .setPositiveButton(android.R.string.ok){_,_->if(result.isActive)result.resume(true)}
            .setNegativeButton(android.R.string.cancel,null)
            .create()
        dialog.setOnDismissListener{if(result.isActive)result.resume(false)}
        result.invokeOnCancellation { Handler(Looper.getMainLooper()).post { dialog.dismiss() } }
        if(result.isActive)dialog.show()
    }
}
