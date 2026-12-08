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
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.layout.ContentScale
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
        if (!BuildConfig.OFFLINE_PREVIEW && (BuildConfig.PREMIUM_CHECKOUT_ENABLED || BuildConfig.PREMIUM_TRIAL_SERVER_ENABLED)) {
            com.google.firebase.appcheck.FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory.getInstance()
            )
        }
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
                                        if (BuildConfig.OFFLINE_PREVIEW) UnifiedLauncher(onSignOut = {}, consent = consent)
                                        else CloudAuthGate { signOut, purchase, joinTrial, checkout, finished, declined ->
                                            UnifiedLauncher(onSignOut = signOut, onGuestPurchase = purchase, onGuestTrial = joinTrial, registrationCheckout = checkout,
                                                onCheckoutFinished = finished, onCheckoutDeclined = declined, consent = consent)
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
}

@Composable
private fun FirstLaunchLanguageScreen(onContinue: (String) -> Unit) {
    val languages = AppLanguage.options
    var selected by remember { mutableStateOf("en") }
    var expanded by remember { mutableStateOf(false) }
    androidx.compose.foundation.layout.BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        val pictureWidth = minOf(maxWidth, maxHeight * (2f / 3f))
        val pictureHeight = pictureWidth * 1.5f
        Box(modifier = Modifier.width(pictureWidth).height(pictureHeight)) {
            Image(
                painter = androidx.compose.ui.res.painterResource(R.drawable.tarkastuscloud),
                contentDescription = "Tarkastus Pro — Inspect. Document. Share.",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
            Column(
                modifier = Modifier.align(Alignment.BottomCenter)
                    .width(pictureWidth * 0.78f)
                    .padding(bottom = pictureHeight * 0.035f),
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
}

@Composable
private fun UnifiedLauncher(onSignOut: () -> Unit, onGuestPurchase: () -> Unit = {}, onGuestTrial: ((Long) -> Unit)? = null, registrationCheckout: Boolean = false, onCheckoutFinished: () -> Unit = {}, onCheckoutDeclined: () -> Unit = {}, consent: AdConsentManager?) {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) { SharedDocumentsArchive.ensureFolder(context) }
    }
    val premium = rememberPremiumController()
    val trial = rememberPremiumTrial()
    val accountTrial = rememberAccountTrial()
    val (network, baseMayWork) = rememberWorkNetwork(premium)
    val guestTrialAvailable = !registrationCheckout && !premium.active &&
        (BuildConfig.OFFLINE_PREVIEW || com.google.firebase.auth.FirebaseAuth.getInstance().currentUser == null)
    val allowPreviewBenefits = !isDeveloperTestAccount()
    val installTrialActive = guestTrialAvailable && trial.status.active
    val verifiedTrialActive = allowPreviewBenefits && !registrationCheckout && accountTrial.active

    // The preview permits routine offline editing even in Free; that is not a Premium entitlement.
    val personalTools = ProPersonalTools(
        visible = proPersonalToolsAllowed(premium.active, !BuildConfig.OFFLINE_PREVIEW && premium.offlinePaid,
            installTrialActive, verifiedTrialActive),
        check = {
            proPersonalToolsAllowed(
                premium.active,
                !BuildConfig.OFFLINE_PREVIEW && premium.canWorkOfflineNow(),
                guestTrialAvailable && trial.activeNow(),
                allowPreviewBenefits && !registrationCheckout && accountTrial.canWorkOfflineNow(),
            )
        },
    )
    val mayWork = baseMayWork || installTrialActive || verifiedTrialActive
    LaunchedEffect(consent, network.validated, context) {
        val manager = consent ?: return@LaunchedEffect
        if (!network.validated) return@LaunchedEffect
        // UMP can present its form only on an active task. Re-enter on foreground or reconnection.
        (context as ComponentActivity).lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            manager.requestForLaunch()
        }
    }
    LaunchedEffect(network.validated, accountTrial.uid) {
        if (network.validated && accountTrial.uid != null && allowPreviewBenefits) {
            while (true) {
                accountTrial.refresh()
                delay(60_000L)
            }
        }
    }
    LaunchedEffect(accountTrial.justVerifiedRemaining) {
        accountTrial.justVerifiedRemaining?.let(trial::capRemaining)
    }
    val work = remember(network, premium, mayWork, trial, accountTrial, guestTrialAvailable, allowPreviewBenefits, registrationCheckout) {
        fi.vladi.tarkastuspoytakirja.ReportWorkAccess(mayWork, eagerFields = true) {
            network.permitsNow(
                premium.canWorkOfflineNow() ||
                    (guestTrialAvailable && trial.activeNow()) ||
                    (allowPreviewBenefits && !registrationCheckout && accountTrial.canWorkOfflineNow())
            )
        }
    }
    var offlinePremiumDetails by rememberSaveable { mutableStateOf(false) }
    var showPremium by rememberSaveable { mutableStateOf(registrationCheckout) }
    LaunchedEffect(registrationCheckout, premium.active) {
        if (registrationCheckout) {
            showPremium = true
            if (premium.active) onCheckoutFinished()
        }
    }
    val closePremium: () -> Unit = {
        showPremium = false
        if (registrationCheckout && !premium.active) onCheckoutDeclined()
    }
    var showValvonta by rememberSaveable { mutableStateOf(false) }
    var showFireReport by rememberSaveable { mutableStateOf(false) }
    var showMoistureReport by rememberSaveable { mutableStateOf(false) }
    var showFreeReport by rememberSaveable { mutableStateOf(false) }
    var showReportCollection by rememberSaveable { mutableStateOf(false) }
    var showLocalBackup by rememberSaveable { mutableStateOf(false) }
    val checkoutState = androidx.compose.runtime.rememberUpdatedState(registrationCheckout)
    val trialAdBlock = androidx.compose.runtime.rememberUpdatedState(guestTrialAvailable)
    val allowServerTrialAdsBlock = androidx.compose.runtime.rememberUpdatedState(allowPreviewBenefits)
    val interstitial = remember(context, premium, consent, trial, accountTrial) {
        PdfInterstitialManager(context as ComponentActivity) {
            !premium.canWorkOfflineNow() &&
                !(trialAdBlock.value && trial.activeNow()) &&
                !(allowServerTrialAdsBlock.value && accountTrial.canWorkOfflineNow()) &&
                pdfAdsAllowed(premium, consent, checkoutState.value)
        }
    }
    val pdfAdsEnabled = !premium.offlinePaid && !installTrialActive && !verifiedTrialActive && pdfAdsAllowed(premium, consent, registrationCheckout)
    androidx.compose.runtime.SideEffect { interstitial.updateAllowed(pdfAdsEnabled) }
    DisposableEffect(interstitial) { onDispose { interstitial.close() } }
    var showSharedSettings by rememberSaveable { mutableStateOf(false) }
    var showManagement by rememberSaveable { mutableStateOf(false) }
    var showCloudBackup by rememberSaveable { mutableStateOf(false) }
    var showPersonalDriveBackup by rememberSaveable { mutableStateOf(false) }
    val hasDrivePremium = premium.active || (allowPreviewBenefits && network.validated && accountTrial.canUseCloud)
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
            onBuy = { trial.dismissOffer(); showPremium = false; onGuestPurchase() },
            onFree = trial::dismissOffer,
            purchaseAvailable = BuildConfig.PREMIUM_CHECKOUT_ENABLED
        )
    }
    var signedTrialOfferDismissed by rememberSaveable(accountTrial.uid) { mutableStateOf(false) }
    if (safeOfferSurface && allowPreviewBenefits && !registrationCheckout && !premium.active && !premium.offlinePaid &&
        accountTrial.started && !accountTrial.active && !signedTrialOfferDismissed) {
        PremiumTrialOffer(
            onBuy = { signedTrialOfferDismissed = true; showPremium = true },
            onFree = { signedTrialOfferDismissed = true },
            purchaseAvailable = BuildConfig.PREMIUM_CHECKOUT_ENABLED
        )
    }
    if (offlinePremiumDetails) {
        androidx.compose.ui.window.Dialog(onDismissRequest = { offlinePremiumDetails = false }) {
            Surface(modifier = Modifier.fillMaxSize(.88f), shape = MaterialTheme.shapes.extraLarge) {
                PremiumManagementScreen(premium, onBack = { offlinePremiumDetails = false }, onSignIn = onSignOut,
                    trial = trial.takeIf { guestTrialAvailable }, onGuestPurchase = onGuestPurchase,
                    onGuestTrial = onGuestTrial, accountTrial = accountTrial.takeIf { allowPreviewBenefits && !registrationCheckout },
                    mayConnectTrial = network.validated, localTrial = trial, online = network.validated)
            }
        }
    }
    androidx.compose.runtime.CompositionLocalProvider(
        fi.vladi.tarkastuspoytakirja.LocalReportWorkAccess provides work,
        LocalProPersonalTools provides personalTools,
    ) {
      Column(Modifier.fillMaxSize()) {
        val atHome = !showLocalBackup && !showPremium && !showUserGuide &&
            !(showCloudBackup && !BuildConfig.OFFLINE_PREVIEW) && !showSharedSettings &&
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
        PremiumManagementScreen(premium, onBack = closePremium, onSignIn = onSignOut,
            registrationCheckout = registrationCheckout, trial = trial.takeIf { guestTrialAvailable },
            onGuestPurchase = onGuestPurchase,
            onGuestTrial = onGuestTrial, accountTrial = accountTrial.takeIf { allowPreviewBenefits && !registrationCheckout },
            mayConnectTrial = network.validated, localTrial = trial, online = network.validated)
    } else if (showUserGuide) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.weight(1f)) { UserGuideScreen(onBack = { showUserGuide = false }) }
            if ((pdfAdsEnabled)) CloudAdMobBanner()
        }
    } else if (showCloudBackup && !BuildConfig.OFFLINE_PREVIEW) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.weight(1f)) {
                CloudBackupScreen(personalBackups = showPersonalDriveBackup, onBack = { showCloudBackup = false })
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
                if (hasDrivePremium) {
                    showPersonalDriveBackup = false
                    showCloudBackup = true
                } else showPremium = true
            },
            onPremium = { showPremium = true },
            onLocalBackup = {
                if (!BuildConfig.OFFLINE_PREVIEW && network.validated && hasDrivePremium &&
                    com.google.firebase.auth.FirebaseAuth.getInstance().currentUser != null
                ) {
                    showPersonalDriveBackup = true
                    showCloudBackup = true
                } else showLocalBackup = true
            },
            onUserGuide = { showUserGuide = true },
            onBack = { showManagement = false },
            onSignOut = onSignOut,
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
    onPremium: () -> Unit,
    onLocalBackup: () -> Unit,
    onUserGuide: () -> Unit,
    onBack: () -> Unit,
    onSignOut: () -> Unit,
    consent: AdConsentManager?
) {
    val context = LocalContext.current
    val guestMode = BuildConfig.OFFLINE_PREVIEW || com.google.firebase.auth.FirebaseAuth.getInstance().currentUser == null
    var languageMenu by remember { mutableStateOf(false) }
    var confirmSignOut by remember { mutableStateOf(false) }
    if (confirmSignOut) {
        AlertDialog(
            onDismissRequest = { confirmSignOut = false },
            title = { Text(stringResource(R.string.sign_out)) },
            text = { Text(stringResource(R.string.logout_confirm)) },
            confirmButton = { TextButton(onClick = { confirmSignOut = false; onSignOut() }) { Text(stringResource(R.string.confirm)) } },
            dismissButton = { TextButton(onClick = { confirmSignOut = false }) { Text(stringResource(R.string.cancel)) } }
        )
    }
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
        SuiteProMenuCard(personalBackupTitle(AppLanguage.selected(context)), SuiteProSymbol.Backup, onLocalBackup)
        SuiteProMenuCard("Premium", SuiteProSymbol.Premium, onPremium)
        if (!guestMode) BiometricSettingsControl()
        else {
            Text(stringResource(R.string.bio_title))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.bio_disabled), modifier = Modifier.weight(1f))
                Switch(checked = false, onCheckedChange = {}, enabled = false)
            }
        }
        SuiteProMenuCard(stringResource(R.string.shared_settings), SuiteProSymbol.Person, onSettings)
        SuiteProMenuCard(stringResource(R.string.user_guide_title), SuiteProSymbol.Guide, onUserGuide)
        SuiteProMenuCard("Google Drive", SuiteProSymbol.Drive,
            onClick = { if (guestMode) onSignOut() else onCloudBackup() }, enabled = !BuildConfig.OFFLINE_PREVIEW)
        if (guestMode) Text(stringResource(R.string.guest_local_notice))
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("← " + stringResource(R.string.back))
        }
        OutlinedButton(onClick = { if (guestMode) onSignOut() else confirmSignOut = true },
            enabled = !BuildConfig.OFFLINE_PREVIEW, modifier = Modifier.fillMaxWidth()) {
            Text(if (guestMode) stringResource(R.string.guest_sign_in) else stringResource(R.string.sign_out))
        }
        AdPrivacySettingsButton(consent)
        if (!guestMode) DeleteAccountControl(onDeleted = onSignOut)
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
