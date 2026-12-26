package fi.vladi.valvontapoytakirja

import fi.vladi.tarkastuspoytakirja.SuiteLightSystemBars
import fi.vladi.tarkastuspoytakirja.SuiteProTheme
import fi.vladi.tarkastuspoytakirja.SuiteProContent
import fi.vladi.tarkastuspoytakirja.SuiteProLayout
import fi.vladi.tarkastuspoytakirja.SuiteProMenuCard
import fi.vladi.tarkastuspoytakirja.SuiteProSymbol
import fi.vladi.tarkastuspoytakirja.SuiteProBrandBar
import fi.vladi.tarkastuspoytakirja.SuiteSelector
import fi.vladi.tarkastuspoytakirja.SuiteButton as Button
import fi.vladi.tarkastuspoytakirja.SuiteOutlinedButton as OutlinedButton

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import fi.vladi.tarkastuspoytakirja.AppLanguage
import fi.vladi.valvontapoytakirja.cloud.CloudBackupScreen
import fi.vladi.tarkastuspoytakirja.storage.SharedDocumentsArchive
import fi.vladi.valvontapoytakirja.data.ReportRepository
import fi.vladi.valvontapoytakirja.model.InspectorProfile
import fi.vladi.valvontapoytakirja.model.AppSettings
import fi.vladi.valvontapoytakirja.model.CustomerProfile
import fi.vladi.valvontapoytakirja.model.CustomerSite
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : androidx.fragment.app.FragmentActivity() {
    private var greetingDeadline: Long? = null

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        greetingDeadline?.let { outState.putLong("pro_launch_greeting_deadline", it) }
    }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppLanguage.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val recovery = runCatching {
            fi.vladi.valvontapoytakirja.cloud.recoverInterruptedRestore(java.io.File(applicationInfo.dataDir, "files"))
        }
        if (recovery.isFailure) {
            setContent { SuiteProTheme { Box(Modifier.fillMaxSize().safeDrawingPadding()) { SuiteProContent { RecoveryScreen(File(applicationInfo.dataDir, "files")) { recreate() } } } } }
            return
        }
        val savedDeadline = savedInstanceState?.getLong("pro_launch_greeting_deadline") ?: 0L
        val showGreeting = ProLaunchGreeting.shouldShow(
            AppLanguage.hasSelection(this),
            savedInstanceState != null,
            savedDeadline,
            SystemClock.elapsedRealtime()
        )
        greetingDeadline = savedDeadline.takeIf { showGreeting && it > 0L }
        setContent {
            MaterialTheme(colorScheme = fi.vladi.tarkastuspoytakirja.TarkastusBlueColors) {
                var greetingVisible by remember { mutableStateOf(showGreeting) }
                if (greetingVisible) {
                    ProLaunchGreetingScreen(this@MainActivity)
                    LaunchedEffect(Unit) {
                        val deadline = greetingDeadline ?: (SystemClock.elapsedRealtime() +
                            ProLaunchGreeting.DURATION_MS).also { greetingDeadline = it }
                        delay((deadline - SystemClock.elapsedRealtime()).coerceAtLeast(0L))
                        greetingDeadline = null
                        greetingVisible = false
                    }
                } else {
                    Surface(modifier = Modifier.fillMaxSize().safeDrawingPadding(), color = MaterialTheme.colorScheme.background) {
                        var languageChosen by remember { mutableStateOf(AppLanguage.hasSelection(this@MainActivity)) }
                        if (!languageChosen) {
                            FirstLaunchLanguageScreen { language ->
                                AppLanguage.save(this@MainActivity, language)
                                languageChosen = true
                                recreate()
                            }
                        } else {
                            SuiteProTheme {
                                SuiteLightSystemBars(window)
                                SuiteProContent {
                                    // Keep the timed greeting separate. Unchecked Continue dismisses this session only.
                                    var guideContinued by rememberSaveable { mutableStateOf(false) }
                                    val guideIntroduced = remember { GuideReminderPreferences.alreadyIntroduced(this@MainActivity) }
                                    if (!guideContinued && !guideIntroduced) {
                                        FirstLaunchGuideDialog(onContinue = { guideContinued = true })
                                    } else {
                                        val consent = remember { if (BuildConfig.OFFLINE_PREVIEW) null else AdConsentManager(this@MainActivity) }
                                        // Keep access independent of ad consent/availability. UMP is requested once internet is validated.
                                        if (BuildConfig.OFFLINE_PREVIEW) UnifiedLauncher(consent)
                                        else BiometricSessionGate { UnifiedLauncher(consent) }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FirstLaunchLanguageScreen(onContinue: (String) -> Unit) {
    val languages = AppLanguage.options
    var selected by remember { mutableStateOf("en") }
    var expanded by remember { mutableStateOf(false) }
    ProLaunchArtworkLayout {
        Column(
            modifier = Modifier.widthIn(max = 360.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box {
                androidx.compose.material3.OutlinedButton(
                    onClick = { expanded = true },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = androidx.compose.ui.graphics.Color.White
                    )
                ) {
                    Text(AppLanguage.flaggedLabel(selected) + " ▾")
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    languages.forEach { (code, label) ->
                        DropdownMenuItem(text = { Text(AppLanguage.flaggedLabel(code)) }, onClick = {
                            selected = code
                            expanded = false
                        })
                    }
                }
            }
            androidx.compose.material3.Button(onClick = { onContinue(selected) }, modifier = Modifier.fillMaxWidth()) {
                Text((guideReminderTranslations[selected] ?: pendingGuideAndCatalogLabels[selected]?.reminder ?: guideReminderTranslations.getValue("en")).proceed)
            }
        }
    }
}

@Composable
private fun UnifiedLauncher(consent: AdConsentManager?) {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) { SharedDocumentsArchive.ensureFolder(context) }
    }
    val premium = rememberPremiumController()
    val trial = rememberPremiumTrial()
    val (network, baseMayWork) = rememberWorkNetwork(premium)
    val guestTrialAvailable = !isDeveloperTestAccount() && !premium.active && !premium.offlinePaid
    val installTrialActive = !isDeveloperTestAccount() && trial.status.active

    DisposableEffect(trial) {
        PremiumAccess.attachTrial(trial)
        onDispose { PremiumAccess.detachTrial(trial) }
    }

    // Personal tools (including the catalog and local backup) share the same trial.
    val personalTools = ProPersonalTools(
        visible = proPersonalToolsAllowed(premium.active, !BuildConfig.OFFLINE_PREVIEW && premium.offlinePaid,
            installTrialActive, false),
        check = {
            proPersonalToolsAllowed(
                if (BuildConfig.OFFLINE_PREVIEW) premium.active else premium.canWorkOfflineNow(),
                !BuildConfig.OFFLINE_PREVIEW && premium.canWorkOfflineNow(),
                guestTrialAvailable && trial.activeNow(), false,
            )
        },
    )
    val mayWork = baseMayWork || installTrialActive
    LaunchedEffect(consent, network.validated, context, installTrialActive) {
        val manager = consent ?: return@LaunchedEffect
        if (!network.validated || installTrialActive) return@LaunchedEffect
        // UMP can present its form only on an active task. Re-enter on foreground or reconnection.
        (context as ComponentActivity).lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            manager.requestForLaunch()
        }
    }
    val work = remember(network, premium, mayWork, trial, guestTrialAvailable) {
        fi.vladi.tarkastuspoytakirja.ReportWorkAccess(mayWork, eagerFields = true) {
            network.permitsNow(premium.canWorkOfflineNow() || (guestTrialAvailable && trial.activeNow()))
        }
    }
    var offlinePremiumDetails by rememberSaveable { mutableStateOf(false) }
    var showPremium by rememberSaveable { mutableStateOf(false) }
    val closePremium: () -> Unit = { showPremium = false }
    var showValvonta by rememberSaveable { mutableStateOf(false) }
    var showFireReport by rememberSaveable { mutableStateOf(false) }
    var showMoistureReport by rememberSaveable { mutableStateOf(false) }
    var showFreeReport by rememberSaveable { mutableStateOf(false) }
    var showReportCollection by rememberSaveable { mutableStateOf(false) }
    var showLocalBackup by rememberSaveable { mutableStateOf(false) }
    val trialAdBlock = androidx.compose.runtime.rememberUpdatedState(guestTrialAvailable)
    val onlineForAds = androidx.compose.runtime.rememberUpdatedState(network.validated)
    val interstitial = remember(context, premium, consent, trial) {
        PdfInterstitialManager(context as ComponentActivity) {
            onlineForAds.value && !premium.canWorkOfflineNow() &&
                !(trialAdBlock.value && trial.activeNow()) && pdfAdsAllowed(premium, consent, false)
        }
    }
    val pdfAdsEnabled = network.validated && !premium.offlinePaid && !installTrialActive && pdfAdsAllowed(premium, consent, false)
    androidx.compose.runtime.SideEffect { interstitial.updateAllowed(pdfAdsEnabled) }
    DisposableEffect(interstitial) { onDispose { interstitial.close() } }
    var showSharedSettings by rememberSaveable { mutableStateOf(false) }
    var showManagement by rememberSaveable { mutableStateOf(false) }
    var showCloudBackup by rememberSaveable { mutableStateOf(false) }
    // Keep the chosen Drive view mounted across Android's document pickers.
    var driveOnlineAtEntry by rememberSaveable { mutableStateOf(false) }
    val hasDrivePremium = proDriveEntitled(BuildConfig.OFFLINE_PREVIEW, network.validated, premium.driveAllowed, installTrialActive)
    var showUserGuide by rememberSaveable { mutableStateOf(false) }

    androidx.activity.compose.BackHandler(enabled = (showLocalBackup || showPremium || showUserGuide || showCloudBackup || showSharedSettings || showManagement)) {
        when {
            showLocalBackup -> showLocalBackup = false
            showPremium -> closePremium()
            showUserGuide -> showUserGuide = false
            showCloudBackup -> showCloudBackup = false
            showSharedSettings -> showSharedSettings = false
            showManagement -> showManagement = false
        }
    }
    val safeOfferSurface = !showValvonta && !showFireReport && !showMoistureReport &&
        !showFreeReport && !showReportCollection && !showLocalBackup && !showCloudBackup
    if (safeOfferSurface && guestTrialAvailable && trial.status.needsOffer) {
        PremiumTrialOffer(
            onBuy = { trial.dismissOffer(); showPremium = true },
            onFree = trial::dismissOffer,
            purchaseAvailable = BuildConfig.PREMIUM_CHECKOUT_ENABLED
        )
    }
    if (offlinePremiumDetails) {
        androidx.compose.ui.window.Dialog(onDismissRequest = { offlinePremiumDetails = false }) {
            Surface(modifier = Modifier.fillMaxSize(.88f), shape = MaterialTheme.shapes.extraLarge) {
                PremiumManagementScreen(premium, onBack = { offlinePremiumDetails = false },
                    trial = trial.takeIf { guestTrialAvailable }, online = network.validated)
            }
        }
    }
    androidx.compose.runtime.CompositionLocalProvider(
        fi.vladi.tarkastuspoytakirja.LocalReportWorkAccess provides work,
        LocalProPersonalTools provides personalTools,
    ) {
      Column(Modifier.fillMaxSize()) {
        val atHome = !showLocalBackup && !showPremium && !showUserGuide &&
            !showCloudBackup && !showSharedSettings &&
            !showManagement && !showReportCollection && !showFreeReport && !showMoistureReport &&
            !showFireReport && !showValvonta
        if (atHome) {
            SuiteProBrandBar(settingsLabel = stringResource(R.string.settings_sync)) { showManagement = true }
        } else {
            SuiteProBrandBar()
        }
        if (!mayWork && !showPremium) OfflineWorkNotice(
            onRetry = { network.recheck(); premium.refresh() },
            onLearn = { offlinePremiumDetails = true }
        )
        Box(Modifier.weight(1f)) {
    if (showLocalBackup) {
        LocalBackupScreen(onBack = { showLocalBackup = false })
    } else if (showPremium) {
        PremiumManagementScreen(premium, onBack = closePremium,
            trial = trial.takeIf { guestTrialAvailable }, online = network.validated)
    } else if (showUserGuide) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.weight(1f)) { UserGuideScreen(onBack = { showUserGuide = false }) }
            if ((pdfAdsEnabled)) CloudAdMobBanner()
        }
    } else if (showCloudBackup) {
        val openLocalBackup: (() -> Unit)? = if (personalTools.visible) {
            { if (personalTools.check()) showLocalBackup = true else showPremium = true }
        } else null
        Column(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.weight(1f)) {
                if (driveOnlineAtEntry && !BuildConfig.OFFLINE_PREVIEW) {
                    CloudBackupScreen(onBack = { showCloudBackup = false }, onLocalBackup = openLocalBackup)
                } else {
                    LocalOnlyDriveScreen(onBack = { showCloudBackup = false }, onLocalBackup = openLocalBackup)
                }
            }
            if ((pdfAdsEnabled)) CloudAdMobBanner()
        }
    } else if (showSharedSettings) {
        SharedSettingsApp(onBack = { showSharedSettings = false })
    } else if (showManagement) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.weight(1f)) {
                ManagementScreen(
            onSettings = {
                showSharedSettings = true
            },
            onCloudBackup = {
                val onlineDriveNow = hasDrivePremium && PremiumAccess.canUseDrive()
                if (onlineDriveNow || personalTools.check()) {
                    driveOnlineAtEntry = onlineDriveNow
                    showCloudBackup = true
                } else showPremium = true
            },
            paidSettingsBadge = premium.paidSettingsBadge,
            trialDaysRemaining = trial.status.daysRemaining.takeIf { installTrialActive },
            onPremium = { showPremium = true },
            onUserGuide = { showUserGuide = true },
            onBack = { showManagement = false },
            consent = consent
                )
            }
            if ((pdfAdsEnabled)) CloudAdMobBanner()
        }
    } else if (showReportCollection) {
        ProReportCollectionScreen(onBack = { showReportCollection = false }, reportListEffect = { PdfInterstitialReportList(interstitial) })
    } else if(showFreeReport){
        val context=LocalContext.current
        val country=remember{ReportRepository(context).loadSettings().defaultCountryCode}
        fi.vladi.tarkastuspoytakirja.TarkastusApp(
            freeformOnly=true,onExit={showFreeReport=false},defaultCountryCode=country,
            homeFooter={PdfInterstitialReportList(interstitial)},
            countryControl={code,_->ReportCountryLabel(code)},
            photoControl={count,change->ProPhotoCountChoice(count,onChange=change)},
            pdfLayoutControl={id,layout,enabled,change -> ProReportPdfLayout(id,layout,enabled,change)},
            previewContent={file,close->ProPdfPreviewDialog(file,close)},
            partyLabels=listOf(fireText(AppLanguage.selected(context),"customer"),stringResource(R.string.settings_site_name),
                proAddressLabel(AppLanguage.selected(context)),fireText(AppLanguage.selected(context),"installer"))
        )
    } else if (showMoistureReport) {
        MoistureReportScreen(onBack = { showMoistureReport = false }, reportListEffect = { PdfInterstitialReportList(interstitial) })
    } else if (showFireReport) {
        FireReportScreen(onBack = { showFireReport = false }, reportListEffect = { PdfInterstitialReportList(interstitial) })
    } else if (showValvonta) {
        ValvontaApp(
            onBackToLauncher = { showValvonta = false },
            reportListEffect = { PdfInterstitialReportList(interstitial) }
        )
    } else {
        // Expose specialized editors and freeform only; retain other legacy records without exposing their editors.
        UnifiedStartScreen(
            onValvonta = { showValvonta = true },
            onFireReport = { showFireReport = true },
            onMoistureReport = { showMoistureReport = true },
            onFreeReport = { showFreeReport = true },
            onCollection = { showReportCollection = true },
            showAds = pdfAdsEnabled
        )
    }
        }
      }
    }
}

@Composable
private fun UnifiedStartScreen(
    onValvonta: () -> Unit,
    onFireReport: () -> Unit,
    onMoistureReport: () -> Unit,
    onFreeReport: () -> Unit,
    onCollection: () -> Unit,
    showAds: Boolean
) {
    val language = AppLanguage.selected(LocalContext.current)
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(SuiteProLayout.gutter),
        verticalArrangement = Arrangement.spacedBy(SuiteProLayout.gap)
    ) {
        Text(stringResource(R.string.choose_report), style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        SuiteProMenuCard(stringResource(R.string.report_valvonta), SuiteProSymbol.Inspection, onValvonta)
        SuiteProMenuCard(fireText(language, "title"), SuiteProSymbol.Firestop, onFireReport)
        SuiteProMenuCard(moistureLabels(language).getValue("title"), SuiteProSymbol.Moisture, onMoistureReport)
        SuiteProMenuCard(fi.vladi.tarkastuspoytakirja.model.ReportTypes.title("freeform",language), SuiteProSymbol.FreeReport, onFreeReport)
        SuiteProMenuCard(fi.vladi.tarkastuspoytakirja.reportCollectionLabels(language).bundle, SuiteProSymbol.Collection, onCollection)
        if (showAds) CloudAdMobBanner()
    }
}

@Composable
private fun CloudAdMobBanner() {
    val context = LocalContext.current
    val adView = remember(context) {
        AdView(context).apply {
            setAdSize(AdSize.BANNER)
            // Production IDs require explicit productionAds opt-in.
            adUnitId = BuildConfig.CLOUD_BANNER_ID
            loadAd(AdRequest.Builder().build())
        }
    }
    DisposableEffect(adView) {
        onDispose { adView.destroy() }
    }
    AndroidView(factory = { adView }, modifier = Modifier.fillMaxWidth())
}

@Composable
private fun ManagementScreen(
    onSettings: () -> Unit,
    onCloudBackup: () -> Unit,
    paidSettingsBadge: Boolean,
    trialDaysRemaining: Int?,
    onPremium: () -> Unit,
    onUserGuide: () -> Unit,
    onBack: () -> Unit,
    consent: AdConsentManager?
) {
    val context = LocalContext.current
    var languageMenu by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(SuiteProLayout.gutter),
        verticalArrangement = Arrangement.spacedBy(SuiteProLayout.gap)
    ) {
        Text(stringResource(R.string.settings_sync), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(stringResource(R.string.language), fontWeight = FontWeight.Bold)
        Box {
            SuiteSelector(AppLanguage.flaggedLabel(AppLanguage.selected(context)), { languageMenu = true }, Modifier.fillMaxWidth())
            DropdownMenu(expanded = languageMenu, onDismissRequest = { languageMenu = false }) {
                AppLanguage.options.forEach { (code, label) ->
                    DropdownMenuItem(text = { Text(AppLanguage.flaggedLabel(code)) }, onClick = {
                        languageMenu = false
                        if (AppLanguage.selected(context) != code) {
                            AppLanguage.save(context, code)
                            (context as? android.app.Activity)?.recreate()
                        }
                    })
                }
            }
        }
        val qualityLabels = fi.vladi.tarkastuspoytakirja.pdf.pdfOutputLabels(context)
        var pdfQuality by remember { mutableStateOf(fi.vladi.tarkastuspoytakirja.pdf.PdfPhotoQuality.selected(context)) }
        var pdfQualityMenu by remember { mutableStateOf(false) }
        Text(qualityLabels.title, fontWeight = FontWeight.Bold)
        Box {
            SuiteSelector(
                if (pdfQuality == fi.vladi.tarkastuspoytakirja.pdf.PdfPhotoQuality.HIGH) qualityLabels.high else qualityLabels.ordinary,
                { pdfQualityMenu = true }, Modifier.fillMaxWidth(),
            )
            DropdownMenu(expanded = pdfQualityMenu, onDismissRequest = { pdfQualityMenu = false }) {
                fi.vladi.tarkastuspoytakirja.pdf.PdfPhotoQuality.entries.forEach { quality ->
                    DropdownMenuItem(text = {
                        Text(if (quality == fi.vladi.tarkastuspoytakirja.pdf.PdfPhotoQuality.HIGH) qualityLabels.high else qualityLabels.ordinary)
                    }, onClick = {
                        pdfQuality = quality
                        fi.vladi.tarkastuspoytakirja.pdf.PdfPhotoQuality.save(context, quality)
                        pdfQualityMenu = false
                    })
                }
            }
        }
        ProPremiumSettingsCard(paidSettingsBadge, trialDaysRemaining, AppLanguage.selected(context), onPremium)
        if (!BuildConfig.OFFLINE_PREVIEW) BiometricSettingsControl()
        SuiteProMenuCard(stringResource(R.string.shared_settings), SuiteProSymbol.Person, onSettings)
        SuiteProMenuCard(stringResource(R.string.user_guide_title), SuiteProSymbol.Guide, onUserGuide)
        SuiteProMenuCard("Google Drive", SuiteProSymbol.Drive, onClick = onCloudBackup)
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("← " + stringResource(R.string.back))
        }
        val uriHandler = androidx.compose.ui.platform.LocalUriHandler.current
        OutlinedButton(
            onClick = { uriHandler.openUri(PRO_PRIVACY_POLICY_URL) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(privacyPolicyLabel(AppLanguage.selected(context)))
        }
        AdPrivacySettingsButton(consent)
        TextButton(
            onClick = { runCatching { uriHandler.openUri("https://vladi.fi/") } },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("VLADI Mobile Tools & Vision · vladi.fi", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

// The local ZIP also remains usable offline during the installation trial.
@Composable
private fun LocalOnlyDriveScreen(onBack: () -> Unit, onLocalBackup: (() -> Unit)?) {
    val language = AppLanguage.selected(LocalContext.current)
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(SuiteProLayout.gutter),
        verticalArrangement = Arrangement.spacedBy(SuiteProLayout.gap),
    ) {
        OutlinedButton(onClick = onBack) { Text(stringResource(R.string.cloud_back)) }
        Text("Google Drive", style = MaterialTheme.typography.headlineMedium)
        if (onLocalBackup != null) {
            Text(personalBackupTitle(language), style = MaterialTheme.typography.titleLarge)
            SuiteProMenuCard(localBackupLabels(language)[0], SuiteProSymbol.Backup, onLocalBackup)
        }
    }
}

@Composable
private fun SharedSettingsApp(onBack: () -> Unit) {
    val context = LocalContext.current
    val repository = remember { ReportRepository(context) }
    var appSettings by remember { mutableStateOf(repository.loadSettings()) }
    var customers by remember { mutableStateOf(repository.listCustomers()) }
    var inspectors by remember { mutableStateOf(repository.listInspectors()) }
    var sites by remember { mutableStateOf(repository.listSites()) }
    fun saveAppSettings(settings: AppSettings) {
        appSettings = settings
        repository.saveSettings(settings)
    }

    var pendingSettingsLogo by remember { mutableStateOf<((String) -> Unit)?>(null) }
    val settingsLogoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val onImported = pendingSettingsLogo
        pendingSettingsLogo = null
        if (uri != null && onImported != null) {
            repository.importSettingsLogo(uri)?.let { logo -> onImported(logo.absolutePath) }
        }
    }

    var pendingInspectorSignature by remember { mutableStateOf<Pair<String, (String) -> Unit>?>(null) }
    val inspectorSignatureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val pending = pendingInspectorSignature
        pendingInspectorSignature = null
        if (uri != null && pending != null) {
            repository.importInspectorSignature(pending.first, uri)?.let { image ->
                pending.second(image.absolutePath)
            }
        }
    }

    var pendingSettingsSignature by remember { mutableStateOf<((String) -> Unit)?>(null) }
    val settingsSignatureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val onImported = pendingSettingsSignature
        pendingSettingsSignature = null
        if (uri != null && onImported != null) {
            repository.importSettingsSignature(uri)?.let { signature -> onImported(signature.absolutePath) }
        }
    }

        SettingsScreen(
            settings = appSettings,
            customers = customers,
            inspectors = inspectors,
            onSaveInspector = { inspector ->
                repository.saveInspector(inspector)
                inspectors = repository.listInspectors()
            },
            onPickInspectorSignature = { inspector, onImported ->
                pendingInspectorSignature = inspector.id to onImported
                inspectorSignatureLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            onDeleteInspector = { id ->
                repository.deleteInspector(id)
                inspectors = repository.listInspectors()
            },
            sites = sites,
            onSettingsChange = ::saveAppSettings,
            onSaveCustomer = { customer ->
                repository.saveCustomer(customer)
                customers = repository.listCustomers()
            },
            onDeleteCustomer = { id ->
                repository.deleteCustomer(id)
                customers = repository.listCustomers()
                sites = repository.listSites()
            },
            onSaveSite = { site ->
                repository.saveSite(site)
                sites = repository.listSites()
            },
            onDeleteSite = { id ->
                repository.deleteSite(id)
                sites = repository.listSites()
            },
            onPickLogo = { onImported ->
                pendingSettingsLogo = onImported
                settingsLogoLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            onPickSignature = { onImported ->
                pendingSettingsSignature = onImported
                settingsSignatureLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            onBack = onBack
        )

}
