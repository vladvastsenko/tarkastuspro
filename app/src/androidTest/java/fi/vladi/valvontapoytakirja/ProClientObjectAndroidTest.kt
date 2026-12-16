package fi.vladi.valvontapoytakirja

import android.content.Context
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import fi.vladi.tarkastuspoytakirja.AppLanguage
import fi.vladi.tarkastuspoytakirja.ClientObjectScope
import fi.vladi.valvontapoytakirja.cloud.*
import fi.vladi.valvontapoytakirja.data.ReportRepository
import fi.vladi.valvontapoytakirja.model.*
import java.io.File
import java.util.UUID
import java.util.zip.ZipFile
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProClientObjectAndroidTest {
    @get:Rule val compose=createEmptyComposeRule()
    private val context get()=InstrumentationRegistry.getInstrumentation().targetContext

    @Test fun freeEditorCanFilterReportsByClientAndObjectWithoutRemovingEither() {
        assumeTrue(BuildConfig.OFFLINE_PREVIEW)
        val prefs=context.getSharedPreferences("tarkastus_cloud_language",Context.MODE_PRIVATE)
        val guide=context.getSharedPreferences("tarkastus_guide_reminder",Context.MODE_PRIVATE)
        val oldLanguage=prefs.getString("ui_language",null); val oldGuide=guide.all["dont_show_again"] as? Boolean
        val repository=ReportRepository(context)
        val target=InspectionReport(customerId="group-fixture-a",siteId="site-fixture-a",customerName="Client fixture A",siteAddress="Object fixture A")
        val other=InspectionReport(customerId="group-fixture-b",siteId="site-fixture-b",customerName="Client fixture B",siteAddress="Object fixture B")
        try {
            AppLanguage.save(context,"en");guide.edit().putBoolean("dont_show_again",true).commit()
            repository.save(target);repository.save(other)
            ActivityScenario.launch(MainActivity::class.java).use {
                compose.waitUntil(20_000){compose.onAllNodesWithTag("suite-management").fetchSemanticsNodes().isNotEmpty()}
                val title=context.createConfigurationContext(android.content.res.Configuration(context.resources.configuration).apply{
                    setLocale(java.util.Locale.ENGLISH)
                }).getString(R.string.report_valvonta)
                compose.onNodeWithText(title).performScrollTo().performClick()
                compose.onNodeWithText("Object fixture A").assertExists()
                compose.onNodeWithText("Object fixture B").assertExists()
                compose.onNodeWithTag("pro-group-client").performScrollTo().performClick()
                compose.onNodeWithText("Client fixture A (1)").performClick()
                compose.onNodeWithTag("pro-group-object").performScrollTo().performClick()
                compose.onNodeWithText("Object fixture A (1)").performClick()
                compose.onNodeWithText("Object fixture A").assertExists()
                compose.onNodeWithText("Object fixture B").assertDoesNotExist()
                assertEquals(2,repository.listReports().count{it.id in setOf(target.id,other.id)})
            }
        }finally{
            repository.deleteReport(target.id);repository.deleteReport(other.id)
            prefs.edit().apply{if(oldLanguage==null)remove("ui_language")else putString("ui_language",oldLanguage)}.commit()
            guide.edit().apply{if(oldGuide==null)remove("dont_show_again")else putBoolean("dont_show_again",oldGuide)}.commit()
        }
    }

    @Test fun scopedDeviceArchiveKeepsAttachmentAndLinkedRecordsButExcludesAnotherClient() {
        val repository=ReportRepository(context)
        val customer=CustomerProfile(id=UUID.randomUUID().toString(),name="Same name")
        val otherCustomer=CustomerProfile(id=UUID.randomUUID().toString(),name="Same name")
        val site=CustomerSite(id=UUID.randomUUID().toString(),customerId=customer.id,name="Same object")
        val otherSite=CustomerSite(id=UUID.randomUUID().toString(),customerId=otherCustomer.id,name="Same object")
        val target=InspectionReport(customerId=customer.id,siteId=site.id,customerName=customer.name,siteName=site.name)
        val other=InspectionReport(customerId=otherCustomer.id,siteId=otherSite.id,customerName=otherCustomer.name,siteName=otherSite.name)
        val photo=repository.createCameraPhotoFile(target.id).apply{writeText("photo fixture")}
        val zip=File.createTempFile("pro-scope-",".zip",context.cacheDir)
        try {
            listOf(customer,otherCustomer).forEach(repository::saveCustomer)
            listOf(site,otherSite).forEach(repository::saveSite)
            repository.save(target.copy(photos=listOf(ReportPhoto(filePath=photo.absolutePath))))
            repository.save(other)
            CloudBackupManager.backupToDocument(context,android.net.Uri.fromFile(zip),ClientObjectScope("id:${customer.id}","id:${site.id}"))
            ZipFile(zip).use{archive->
                val names=archive.entries().asSequence().map{it.name}.toSet()
                assertTrue(names.contains("files/reports/${target.id}.json"))
                assertTrue(names.contains("files/reports/${target.id}/photos/${photo.name}"))
                assertTrue(names.contains("files/customers/${customer.id}.json"))
                assertTrue(names.contains("files/customer_sites/${site.id}.json"))
                assertTrue(names.none{other.id in it || otherCustomer.id in it || otherSite.id in it})
                assertFalse(names.contains("files/app_settings.json"))
            }
            val previous=zip.readBytes()
            repository.save(target.copy(siteId=otherSite.id))
            assertThrows(IllegalArgumentException::class.java){
                CloudBackupManager.backupToDocument(context,android.net.Uri.fromFile(zip),
                    ClientObjectScope("id:${customer.id}","id:${otherSite.id}"))
            }
            assertArrayEquals(previous,zip.readBytes())
        }finally{
            zip.delete()
            repository.deleteReport(target.id);repository.deleteReport(other.id)
            repository.deleteSite(site.id);repository.deleteSite(otherSite.id)
            repository.deleteCustomer(customer.id);repository.deleteCustomer(otherCustomer.id)
        }
    }
}
