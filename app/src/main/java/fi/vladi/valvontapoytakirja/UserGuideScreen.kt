package fi.vladi.valvontapoytakirja

import fi.vladi.tarkastuspoytakirja.SuiteButton as Button
import fi.vladi.tarkastuspoytakirja.SuiteOutlinedButton as OutlinedButton

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import fi.vladi.tarkastuspoytakirja.AppLanguage

@Composable
internal fun UserGuideScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val language = AppLanguage.selected(context)
    val guide = UserGuideTexts.content[language] ?: pendingUserGuidesByLanguage[language] ?: UserGuideTexts.content["en"].orEmpty()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("← " + stringResource(R.string.back)) }
        Button(
            onClick = { uriHandler.openUri(USER_GUIDE_URL) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(pendingGuideAndCatalogLabels[language]?.fullGuide ?: when (language) {
                "ru" -> "Полное руководство пользователя"
                "fi" -> "Täydellinen käyttöopas"
                "sv" -> "Fullständig användarhandbok"
                "nb" -> "Fullstendig brukerveiledning"
                "da" -> "Komplet brugervejledning"
                "et" -> "Täielik kasutusjuhend"
                "lv" -> "Pilna lietotāja rokasgrāmata"
                "lt" -> "Išsamus naudotojo vadovas"
                "fr" -> "Guide utilisateur complet"
                "es" -> "Manual de usuario completo"
                "it" -> "Manuale utente completo"
                "de" -> "Vollständiges Benutzerhandbuch"
                "pl" -> "Pełna instrukcja obsługi"
                "nl" -> "Volledige gebruikershandleiding"
                else -> "Full user guide"
            })
        }
        Text(pendingGuideAndCatalogLabels[language]?.quickGuide ?: when (language) {
            "ru" -> "Краткая инструкция"
            "fi" -> "Pikaohje"
            "sv" -> "Snabbguide"
            "nb" -> "Hurtigveiledning"
            "da" -> "Kort vejledning"
            "et" -> "Lühijuhend"
            "lv" -> "Īsā instrukcija"
            "lt" -> "Trumpa instrukcija"
            "fr" -> "Guide rapide"
            "es" -> "Guía rápida"
            "it" -> "Guida rapida"
            "de" -> "Kurzanleitung"
            "pl" -> "Krótka instrukcja"
            "nl" -> "Snelstartgids"
            else -> "Quick guide"
        }, style = MaterialTheme.typography.headlineMedium)
        Text("Premium", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(proPersonalToolsGuide(language), style = MaterialTheme.typography.bodyMedium)
        guide.lines().filter { it.isNotBlank() }.forEach { line ->
            val title = line.substringBefore("|")
            val body = line.substringAfter("|", "")
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(body, style = MaterialTheme.typography.bodyMedium)
        }
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.back))
        }
    }
}

// Offline translations are bundled in the APK; review build.
internal object UserGuideTexts {
    val content: Map<String, String> = mapOf(
        "ru" to """Контроль гидроизоляции|В меню нового отчёта выберите специализированный протокол гидроизоляции. Укажите основания, условия работ, материалы, расход, толщину сухой плёнки, результат и фотографии. Проверяйте актуальные инструкции производителя.
Назначение|Tarkastus Pro предназначен для создания, хранения и обмена строительными протоколами осмотра.
Первый запуск и языки|При первом запуске выберите язык интерфейса. По умолчанию выбран английский. Доступные языки указаны в настройках. Язык PDF можно изменить отдельно в форме отчёта. Введённый текст автоматически не переводится. Страна объекта определяет национальный профиль и каталог независимо от языка.
Premium · Google Play|Для Google Drive нужны интернет и платная подписка Premium через Google Play. Аккаунт Tarkastus не нужен.
Биометрическая защита|На поддерживаемых устройствах доступна биометрическая защита.
Главный экран|На главном экране выберите контроль гидроизоляции, противопожарные проходки, отчёт о влажности или свободный отчёт. В свободном отчёте распределите наблюдения по разделам и добавьте фотографии. Чтобы собрать итоговый документ, выберите объект, отметьте сохранённые отчёты, расставьте их в нужном порядке и создайте единый PDF с оглавлением. Приложение берёт актуальные данные отчётов, а не старые PDF. Шестерёнка открывает «Настройки и синхронизация», где данные инспектора и страна находятся в «Общих настройках».
Palokatkopöytäkirja|Palokatkopöytäkirja предназначен для монтажа и измерений или проверки и обслуживания противопожарных проходок. Выберите объект и ответственных, создайте отдельную запись каждой проходки, укажите проект и подтверждение пригодности, приложите фото до/после и номерные отметки на плане. Результат проверки указывает контролёр. Каталог не подтверждает пригодность всей системы. Шаблоны не копируют фактические измерения и утверждения.
Kosteusraportti|Выберите назначение и метод. Добавьте точки и повторные измерения с фактической шкалой, глубиной, прибором и условиями. Перед сравнением RH проверьте источник и погрешность. Графики сравнивают только документированные сопоставимые серии; цвет на плане не означает утверждение.
Первоначальные настройки|Укажите данные компании и инспектора, контакты, логотип, подпись, верхний и нижний колонтитулы, постоянных заказчиков и объекты. Логотип и подпись можно загрузить из файлов. Пустые необязательные поля не выводятся в PDF. Каждый сотрудник использует собственные персональные настройки.
Заказчики и объекты|Сохраните постоянных заказчиков и объекты для повторного использования. При создании отчёта выберите объект и при необходимости измените «Уточнение объекта», например номер квартиры.
Фотографии|Используйте «Сделать фото» для камеры или «Выбрать фото» для галереи. Проверяйте соответствие изображений замечаниям и объекту. Ненужные фотографии можно удалить из отчёта. Выбранные из галереи снимки не дублируются в галерее.
PDF и хранение|Проверьте язык, сведения и фотографии в предпросмотре. Для контроля гидроизоляции имя файла состоит из названия контроля и уточнения объекта. Пример для финского PDF: Valvontapöytäkirja_B44.pdf. Страна нужна для справочного профиля и в PDF не печатается. Сохраните документ и при необходимости поделитесь им через Android.
Шаблоны|Шаблоны позволяют повторно использовать подготовленные данные отчёта. Перед созданием нового документа проверьте объект, даты, материалы, язык и результаты. Личные шаблоны не передаются автоматически через общую синхронизацию.
Общая папка Google Drive|Владелец создаёт папку в Google Drive и выдаёт коллегам права. Для просмотра PDF достаточно доступа на чтение; для загрузки нужны права на изменение. Управляйте доступом в Google Drive.
Общие PDF|В «Настройки и синхронизация → Google Drive» выберите общую папку и открывайте готовые PDF. Чтобы загрузить готовый документ, воспользуйтесь приложением Google Drive. Черновики отчётов, исходные фотографии и шаблоны не синхронизируются.
Личные резервные копии|Откройте «Настройки и синхронизация → Google Drive → Личные резервные копии → Локальная резервная копия». Нажмите «Сохранить ZIP» или «Восстановить ZIP». Восстановление после подтверждения заменяет текущие данные приложения: сначала сделайте свежую копию. Не храните архив в общей папке.
Без интернета|Premium добавляет каталог материалов, работу без интернета и рекламы, а также личные копии в разделе «Настройки → Google Drive».
Удаление отчётов|Используйте «Удалить» только после проверки необходимости документа. Удаление локального файла не обязательно удаляет облачную копию. Управляйте доступом сотрудников в Google Drive, а не удалением файлов.
Частые вопросы|На новом телефоне восстановите личный ZIP и заново выберите папку общих PDF. Если папка не открывается, проверьте интернет, выбранный аккаунт Google и права на папку.
Ответственность|Приложение помогает документировать работы, но не заменяет профессиональную оценку инспектора, строительные нормы или инструкции производителей. За достоверность сведений и результаты проверки отвечает пользователь.
Рекомендации|Проверяйте PDF перед отправкой, храните личные ZIP отдельно и сделайте резервную копию перед удалением приложения.""",
        "en" to """Waterproofing inspection|Choose the dedicated waterproofing report in the new report menu. Record substrates, working conditions, materials, consumption, dry film thickness, result and photos. Verify current manufacturer instructions.
Purpose|Tarkastus Pro creates, stores and shares construction inspection reports.
First launch and languages|Choose the interface language at first launch; English is the default. Available languages are listed in Settings. PDF language can be selected independently in each report. Typed text is not translated automatically. The construction country determines the reference profile and catalog independently of language.
Premium · Google Play|Google Drive requires internet and a paid Premium subscription through Google Play. No Tarkastus account is needed.
Biometric lock|Supported devices offer optional biometric protection.
Home screen|On the home screen choose waterproofing, firestopping, moisture or a free-form report. In a free-form report, organise observations into sections and add photos. For a final site document, choose the site, tick and reorder the saved reports, then preview or create one PDF with a table of contents. The combined document uses current saved report data, not old exports. The gear opens Settings & sync; choose General settings for inspector and country details.
Palokatkopöytäkirja|Palokatkopöytäkirja records firestop installation and measurements or inspection and maintenance. Select the site and responsible persons, add a separate entry for each seal, document the design and evidence, take before/after photos and attach numbered plans. Record the inspector’s finding yourself. The catalog is not proof of system approval. Templates omit actual measurements and approvals.
Kosteusraportti|Select the report purpose and measurement method. Add points and repeat readings with the actual scale, depth, instrument and conditions. Check the source and uncertainty before reviewing RH limits. Graphs compare only documented comparable series; a plan color is not approval.
Initial setup|Enter company and inspector details, contact information, logo, signature, header, footer, regular customers and sites. Upload the logo and signature from files. Empty optional fields are omitted from PDFs. Each employee maintains their own personal settings.
Customers and sites|Save regular customers and sites to reuse them. Select a site when creating a report and edit the site detail, such as an apartment number, when needed.
Photos|Use “Take photo” for the camera or “Choose photo” for the gallery. Check that photos match the site and findings. Remove unwanted photos from the report. Gallery photos are not duplicated in the gallery.
PDF and storage|Check the PDF language, details and photos in the preview. For waterproofing, the name uses the report title and the site detail, for example Valvontapöytäkirja_B44.pdf in Finnish. Country is used for reference and is not printed. Save the PDF and share it using Android.
Templates|Templates reuse prepared report details. Check site, dates, materials, language and results before creating a new report. Personal templates are not shared automatically.
Shared Google Drive folder|One employee creates a Google Drive folder and grants colleagues read and edit access. No separate administrator app is needed. Manage access in Google Drive.
Shared PDFs|In Settings & sync → Google Drive, choose the shared folder and open finished PDFs. Upload finished PDFs from the Google Drive app. Editable reports, photos and templates are not synchronised.
Private backups|Go to Settings & sync → Google Drive → Personal backups → Local backup to save or restore a ZIP. Restoring replaces current app data after confirmation; save a fresh copy first. Use a private location outside the shared folder.
Offline use|Premium adds the material catalog, offline work, no ads and private backups under Settings → Google Drive.
Deleting reports|Use Delete only after checking that the document is no longer needed. Deleting a local file does not necessarily delete its cloud copy. Control employee access through Google Drive.
Frequently asked questions|On a new phone, restore a private ZIP and select the shared PDF folder again. If the folder does not open, check the connection, the Google account selected in Drive and your folder permissions.
Responsibility|The app documents work but does not replace professional judgment, building regulations or manufacturers’ instructions. The user is responsible for the accuracy of entered information and findings.
Recommendations|Check the PDF before sharing, keep personal ZIPs separate and back up your data before uninstalling.""",
        "fi" to """Valvontapöytäkirja|Valitse uuden raportin valikosta Valvontapöytäkirja. Kirjaa alustat, työolosuhteet, materiaalit, menekki, kuivakalvon paksuus, tulos ja kuvat. Tarkista valmistajan ajantasaiset ohjeet.
Käyttötarkoitus|Tarkastus Prolla laaditaan, tallennetaan ja jaetaan rakennustöiden tarkastuspöytäkirjoja.
Ensimmäinen käynnistys ja kielet|Valitse käyttöliittymän kieli ensimmäisellä käynnistyskerralla. Oletus on englanti. Saatavilla olevat kielet näkyvät asetuksissa. PDF-kielen voi valita erikseen raportissa. Itse kirjoitettua tekstiä ei käännetä automaattisesti. Kohteen maa määrää viiteprofiilin ja tuoteluettelon kielestä riippumatta.
Premium · Google Play|Google Drive edellyttää internetyhteyttä ja Google Playn maksullista Premium-tilausta. Tarkastus-tiliä ei tarvita.
Biometrinen suojaus|Tuetuilla laitteilla voi käyttää biometristä lukitusta.
Aloitusnäyttö|Valitse aloitusnäytössä Valvontapöytäkirja, palokatko- tai kosteusraportti tai vapaamuotoinen raportti. Jäsennä havainnot osioihin ja lisää kuvat. Kun kokoat kohteen loppudokumentin, valitse kohde, rastita tallennetut raportit, muuta tarvittaessa järjestystä ja luo yksi PDF sisällysluetteloineen. Koonti käyttää raporttien nykyisiä tallennettuja tietoja. Hammasrattaasta pääset asetuksiin; tarkastajan tiedot ja kohteen maa ovat yleisissä asetuksissa.
Palokatkopöytäkirja|Palokatkopöytäkirjalla dokumentoidaan palokatkojen asennus ja mittaukset tai tarkastus ja huolto. Valitse kohde ja vastuuhenkilöt, lisää jokaiselle palokatkolle oma kirjaus, dokumentoi suunnitelma ja kelpoisuus, liitä ennen/jälkeen-kuvat ja numeroidut pohjapiirrosmerkinnät. Kirjaa tarkastustulos itse. Tuoteluettelo ei osoita järjestelmän hyväksyntää. Mallipohjat eivät kopioi toteutuneita mittauksia tai hyväksyntöjä.
Kosteusraportti|Valitse raportin tarkoitus ja mittausmenetelmä. Lisää pisteet ja uusintamittaukset todellisella asteikolla, syvyydellä, mittarilla ja olosuhteilla. Tarkista lähde ja epävarmuus ennen RH-vertailua. Kuvaajat vertaavat vain dokumentoituja vertailukelpoisia sarjoja; pohjakuvan väri ei ole hyväksyntä.
Alkuasetukset|Täytä yrityksen ja tarkastajan tiedot, yhteystiedot, logo, allekirjoitus, ylä- ja alatunnisteet sekä vakioasiakkaat ja kohteet. Logon ja allekirjoituksen voi tuoda tiedostoista. Tyhjiä valinnaisia kenttiä ei tulosteta PDF:ään. Jokaisella työntekijällä on omat henkilökohtaiset asetukset.
Asiakkaat ja kohteet|Tallenna vakioasiakkaat ja kohteet myöhempää käyttöä varten. Valitse kohde raporttia tehdessä ja muuta tarvittaessa kohteen tarkennetta, esimerkiksi huoneiston numeroa.
Valokuvat|Ota kuva kameralla tai valitse kuva galleriasta. Tarkista kuvien liittyminen kohteeseen ja havaintoihin. Tarpeettomat kuvat voi poistaa raportista. Galleriasta valittuja kuvia ei tallenneta sinne uudelleen.
PDF ja tallennus|Tarkista kieli, tiedot ja kuvat esikatselussa. Valvontapöytäkirjan tiedostonimessä on raportin nimi ja kohteen tarkenne, esimerkiksi Valvontapöytäkirja_B44.pdf. Kohteen maata käytetään viitetietoihin eikä tulosteta PDF:ään. Tallenna tiedosto ja jaa se tarvittaessa Androidilla.
Mallipohjat|Mallipohjilla voi käyttää valmiita raporttitietoja uudelleen. Tarkista kohde, päivämäärät, materiaalit, kieli ja tulokset ennen uuden raportin luontia. Henkilökohtaisia mallipohjia ei synkronoida automaattisesti.
Jaettu Google Drive -kansio|Yksi työntekijä luo Google Drive -kansion ja antaa muille luku- ja muokkausoikeudet. Erillistä ylläpitäjän sovellusta ei tarvita. Käyttöoikeudet hallitaan Google Drivessa.
Yhteiset PDF:t|Valitse jaettu kansio ja avaa valmiit PDF:t kohdassa Asetukset → Google Drive. Lataa valmiit PDF:t Google Drive -sovelluksella. Muokattavia raportteja, valokuvia ja mallipohjia ei synkronoida.
Henkilökohtaiset varmuuskopiot|Tallenna tai palauta ZIP kohdassa Asetukset → Google Drive → Henkilökohtaiset varmuuskopiot → Paikallinen varmuuskopio. Palautus korvaa nykyiset sovellustiedot vahvistuksen jälkeen. Tee ensin uusi kopio ja säilytä se jaetun kansion ulkopuolella.
Käyttö ilman verkkoa|Premium sisältää materiaaliluettelon, käytön ilman verkkoyhteyttä ja mainoksia sekä henkilökohtaiset varmuuskopiot kohdassa Asetukset → Google Drive.
Raporttien poistaminen|Poista raportti vasta, kun sitä ei enää tarvita. Paikallisen tiedoston poistaminen ei välttämättä poista pilvikopiota. Työntekijöiden käyttöoikeuksia hallitaan Google Drivessa.
Usein kysytyt kysymykset|Palauta uudessa puhelimessa oma ZIP ja valitse yhteinen PDF-kansio uudelleen. Jos kansio ei avaudu, tarkista verkkoyhteys, Drivessa valittu Google-tili ja kansion käyttöoikeudet.
Vastuu|Sovellus auttaa dokumentoinnissa, mutta ei korvaa ammattimaista arviointia, rakennusmääräyksiä tai materiaalivalmistajien ohjeita. Käyttäjä vastaa tietojen ja havaintojen oikeellisuudesta.
Suositukset|Tarkista PDF ennen jakamista, säilytä omat ZIP-kopiot erillään ja varmuuskopioi tiedot ennen sovelluksen poistamista.""",
        "sv" to """Tätskiktskontroll|Välj tätskiktsrapporten och dokumentera underlag, arbetsförhållanden, material, åtgång, torrfilm, resultat och bilder. Kontrollera tillverkarens aktuella anvisningar.
Syfte|Tarkastus Pro skapar, lagrar och delar besiktningsprotokoll för byggarbeten.
Första start och språk|Välj gränssnittets språk vid första starten; engelska är standard. Tillgängliga språk visas i inställningarna. PDF-språket kan väljas separat i varje rapport. Egen text översätts inte automatiskt. Objektets land styr referensprofil och katalog oberoende av språk.
Premium · Google Play|Google Drive kräver internet och en betald Premium-prenumeration via Google Play. Inget Tarkastus-konto behövs.
Biometriskt lås|Biometriskt skydd finns på kompatibla enheter.
Startskärm|Välj tätskikts-, brandtätnings- eller fuktrapport eller en rapport i fritt format. Samla platsens sparade rapporter i slutdokumentet: markera dem, ändra ordningen och skapa en PDF med innehållsförteckning.
Palokatkopöytäkirja|Palokatkopöytäkirja dokumenterar montering och mätningar eller kontroll och underhåll. Välj objekt och ansvariga, skapa en post per brandtätning, dokumentera projektering och underlag, lägg till före-/efterbilder och numrerade planmarkeringar. Ange kontrollresultatet själv. Katalogen styrker inte systemets godkännande. Mallar kopierar inte faktiska mätningar eller godkännanden.
Kosteusraportti|Välj syfte och metod. Lägg till punkter och upprepade mätningar med faktisk skala, djup, instrument och förhållanden. Kontrollera källa och osäkerhet före RH-jämförelsen. Diagram jämför bara dokumenterade jämförbara serier; planfärgen är inte ett godkännande.
Grundinställningar|Ange företagets och inspektörens uppgifter, kontaktuppgifter, logotyp, underskrift, sidhuvud och sidfot samt återkommande kunder och objekt. Logotyp och underskrift kan importeras från filer. Tomma valfria fält utelämnas ur PDF. Varje medarbetare har egna personliga inställningar.
Kunder och objekt|Spara återkommande kunder och objekt. Välj objekt när rapporten skapas och ändra objektdetaljer vid behov, till exempel lägenhetsnummer.
Fotografier|Ta ett foto med kameran eller välj från galleriet. Kontrollera att bilderna hör till rätt objekt och anmärkning. Ta bort onödiga foton ur rapporten. Galleri-bilder dupliceras inte i galleriet.
PDF och lagring|Kontrollera språk, uppgifter och foton i förhandsvisningen. Tätskiktsrapportens namn innehåller rapporttypen och objektdetaljen. Landet skrivs inte ut. Spara och dela PDF-filen via Android.
Mallar|Mallar återanvänder förberedda rapportuppgifter. Kontrollera objekt, datum, material, språk och resultat. Personliga mallar synkroniseras inte automatiskt.
Delad Google Drive-mapp|En medarbetare skapar en Google Drive-mapp och ger kollegor läs- och redigeringsrättigheter. Ingen separat administratörsapp behövs. Behörigheter hanteras i Google Drive.
Delade PDF-filer|Välj mappen under Inställningar → Google Drive och öppna färdiga PDF-filer. Ladda upp dem via Google Drive-appen. Redigerbara rapporter, foton och mallar synkroniseras inte.
Privata säkerhetskopior|Spara eller återställ ZIP-filen under Inställningar → Google Drive → Personliga säkerhetskopior. En återställning ersätter nuvarande data efter bekräftelse. Skapa först en ny privat kopia.
Utan internet|Premium ger materialkatalog, offlinearbete, inga annonser och privata kopior i Inställningar → Google Drive.
Radera rapporter|Radera bara rapporter som inte längre behövs. Radering lokalt tar inte nödvändigtvis bort molnkopian. Hantera personalens åtkomst via Google Drive.
Vanliga frågor|På en ny telefon återställer du din ZIP-fil och väljer PDF-mappen igen. Kontrollera internet, rätt Google-konto och mappens behörigheter om den inte öppnas.
Ansvar|Appen hjälper till med dokumentation men ersätter inte yrkesbedömning, byggregler eller tillverkarnas anvisningar. Användaren ansvarar för uppgifternas riktighet.
Rekommendationer|Kontrollera PDF-filen före delning och spara en privat kopia innan du avinstallerar.""",
        "nb" to """Våtromskontroll|Velg membranrapporten og registrer underlag, arbeidsforhold, materialer, forbruk, tørrfilm, resultat og bilder. Kontroller produsentens gjeldende anvisninger.
Formål|Tarkastus Pro oppretter, lagrer og deler inspeksjonsrapporter for byggearbeid.
Første oppstart og språk|Velg grensesnittspråk ved første oppstart. Engelsk er standard. Tilgjengelige språk vises i innstillingene. PDF-språket kan velges separat i rapporten. Egen tekst oversettes ikke automatisk. Landet der byggeprosjektet ligger bestemmer referanseprofilen og katalogen uavhengig av språk.
Premium · Google Play|Google Drive krever internett og et betalt Premium-abonnement via Google Play. Du trenger ingen Tarkastus-konto.
Biometrisk lås|Biometrisk beskyttelse er tilgjengelig på støttede enheter.
Startskjerm|Velg rapport for våtrom, branntetting eller fukt, eller velg en fritekstrapport. I sluttdokumentet for objektet kan du velge og sortere lagrede rapporter og lage én PDF med innholdsfortegnelse.
Palokatkopöytäkirja|Palokatkopöytäkirja dokumenterer montering og målinger eller kontroll og vedlikehold. Velg objekt og ansvarlige, opprett en post per branntetting, dokumenter prosjektering og underlag, legg til før-/etterbilder og nummererte planmarkeringer. Registrer kontrollresultatet selv. Katalogen dokumenterer ikke systemgodkjenning. Maler kopierer ikke faktiske målinger eller godkjenninger.
Kosteusraportti|Velg formål og metode. Legg til punkter og gjentatte målinger med faktisk skala, dybde, instrument og forhold. Kontroller kilde og usikkerhet før RH-sammenligning. Diagrammer sammenligner bare dokumenterte sammenlignbare serier; planfargen er ikke en godkjenning.
Førstegangsoppsett|Oppgi firma- og kontrolløropplysninger, kontaktinformasjon, logo, signatur, topptekst, bunntekst samt faste kunder og objekter. Logo og signatur kan importeres fra filer. Tomme valgfrie felt utelates fra PDF. Hver ansatt bruker egne personlige innstillinger.
Kunder og objekter|Lagre faste kunder og objekter for gjenbruk. Velg objekt når rapporten opprettes, og endre objektdetaljer ved behov, for eksempel leilighetsnummer.
Bilder|Ta bilde med kameraet eller velg fra galleriet. Kontroller at bildene gjelder riktig objekt og funn. Fjern unødvendige bilder fra rapporten. Bilder fra galleriet dupliseres ikke der.
PDF og lagring|Kontroller språk, opplysninger og bilder i forhåndsvisningen. Filnavnet for våtromskontrollen bruker rapporttittel og objektdetalj. Landet skrives ikke ut. Lagre og del PDF-en via Android.
Maler|Maler gjør det mulig å gjenbruke rapportopplysninger. Kontroller objekt, datoer, materialer, språk og resultater. Personlige maler synkroniseres ikke automatisk.
Delt Google Drive-mappe|Én ansatt oppretter en Google Drive-mappe og gir kolleger lese- og redigeringstilgang. Egen administratorapp er ikke nødvendig. Tilgang styres i Google Drive.
Delte PDF-filer|Velg mappen under Innstillinger → Google Drive og åpne ferdige PDF-er. Last dem opp via Google Drive-appen. Redigerbare rapporter, bilder og maler synkroniseres ikke.
Private sikkerhetskopier|Lagre eller gjenopprett ZIP under Innstillinger → Google Drive → Personlige sikkerhetskopier. Gjenoppretting erstatter gjeldende data etter bekreftelse. Lag først en ny privat kopi.
Uten internett|Premium gir materialkatalog, arbeid uten nett eller annonser og private kopier i Innstillinger → Google Drive.
Slette rapporter|Slett bare rapporter du ikke lenger trenger. Lokal sletting fjerner ikke nødvendigvis skykopien. Administrer ansattes tilgang via Google Drive.
Vanlige spørsmål|På en ny telefon gjenoppretter du ZIP-filen og velger PDF-mappen på nytt. Sjekk nett, Google-konto og mappeadgang dersom mappen ikke åpnes.
Ansvar|Appen dokumenterer arbeid, men erstatter ikke faglig vurdering, byggeforskrifter eller produsentens anvisninger. Brukeren er ansvarlig for riktige opplysninger og funn.
Anbefalinger|Kontroller PDF-en før deling, og lag en privat sikkerhetskopi før avinstallering.""",
        "da" to """Vådrumskontrol|Vælg membranrapporten og registrer underlag, arbejdsforhold, materialer, forbrug, tørfilm, resultat og billeder. Kontrollér producentens aktuelle anvisninger.
Formål|Tarkastus Pro opretter, gemmer og deler inspektionsrapporter for byggearbejde.
Første start og sprog|Vælg grænsefladens sprog ved første start. Engelsk er standard. Tilgængelige sprog vises i indstillingerne. PDF-sprog vælges særskilt i rapporten. Din egen tekst oversættes ikke automatisk. Byggepladsens land bestemmer referenceprofil og katalog uafhængigt af sprog.
Premium · Google Play|Google Drive kræver internet og et betalt Premium-abonnement via Google Play. En Tarkastus-konto er ikke nødvendig.
Biometrisk lås|Biometrisk beskyttelse er mulig på understøttede enheder.
Startskærm|Vælg en rapport for vådrum, brandtætning eller fugt eller en rapport i frit format. I pladsens slutdokument kan du vælge og sortere de gemte rapporter og oprette én PDF med indholdsfortegnelse.
Palokatkopöytäkirja|Palokatkopöytäkirja dokumenterer montering og målinger eller kontrol og vedligeholdelse. Vælg objekt og ansvarlige, opret en post pr. brandtætning, dokumentér projekt og dokumentation, tilføj før-/efterfotos og nummererede planmarkeringer. Registrér selv kontrolresultatet. Kataloget dokumenterer ikke systemgodkendelse. Skabeloner kopierer ikke faktiske målinger eller godkendelser.
Kosteusraportti|Vælg formål og metode. Tilføj punkter og gentagne målinger med faktisk skala, dybde, instrument og forhold. Kontrollér kilde og usikkerhed før RH-sammenligning. Diagrammer sammenligner kun dokumenterede sammenlignelige serier; planfarven er ikke en godkendelse.
Første opsætning|Angiv firma- og inspektøroplysninger, kontaktoplysninger, logo, underskrift, sidehoved, sidefod samt faste kunder og byggepladser. Logo og underskrift kan importeres fra filer. Tomme valgfrie felter udelades fra PDF. Hver medarbejder har egne personlige indstillinger.
Kunder og byggepladser|Gem faste kunder og byggepladser til genbrug. Vælg byggeplads ved oprettelse af en rapport, og ret detaljer som lejlighedsnummer efter behov.
Fotos|Tag et foto med kameraet eller vælg et fra galleriet. Kontroller at billederne passer til byggeplads og observation. Fjern unødvendige billeder fra rapporten. Galleri-billeder duplikeres ikke i galleriet.
PDF og lagring|Tjek sprog, oplysninger og billeder i forhåndsvisningen. Filnavnet for vådrumskontrol indeholder rapporttitel og objektdetalje. Landet vises ikke i PDF. Gem og del via Android.
Skabeloner|Skabeloner genbruger forberedte rapportoplysninger. Kontroller byggeplads, datoer, materialer, sprog og resultater. Personlige skabeloner synkroniseres ikke automatisk.
Delt Google Drive-mappe|En medarbejder opretter en Google Drive-mappe og giver kolleger læse- og redigeringsadgang. En særskilt administratorapp er ikke nødvendig. Adgang styres i Google Drive.
Delte PDF-filer|Vælg mappen under Indstillinger → Google Drive, og åbn de færdige PDF'er. Overfør dem i Google Drive-appen. Redigerbare rapporter, fotos og skabeloner synkroniseres ikke.
Private sikkerhedskopier|Gem eller gendan ZIP under Indstillinger → Google Drive → Personlige sikkerhedskopier. Gendannelse erstatter de aktuelle data efter bekræftelse. Lav en ny privat kopi først.
Uden internet|Premium giver materialekatalog, offlinearbejde, ingen annoncer og private kopier under Indstillinger → Google Drive.
Sletning af rapporter|Slet kun rapporter, der ikke længere skal bruges. Lokal sletning fjerner ikke nødvendigvis kopien i skyen. Administrer medarbejderadgang i Google Drive.
Ofte stillede spørgsmål|På en ny telefon skal du gendanne din ZIP-fil og vælge PDF-mappen igen. Tjek internet, Google-konto og mapperettigheder, hvis mappen ikke åbnes.
Ansvar|Appen hjælper med dokumentation, men erstatter ikke faglig vurdering, bygningsregler eller producentens anvisninger. Brugeren har ansvaret for korrekte oplysninger og observationer.
Anbefalinger|Kontrollér PDF'en før deling, og behold en privat sikkerhedskopi før afinstallation.""",
        "et" to """Hüdroisolatsiooni kontroll|Vali eraldi kontrollakt ning dokumenteeri aluspinnad, töötingimused, materjalid, kulu, kuiva kihi paksus, tulemus ja fotod. Kontrolli tootja kehtivaid juhiseid.
Eesmärk|Tarkastus Pro võimaldab koostada, salvestada ja jagada ehitustööde ülevaatusprotokolle.
Esmakäivitus ja keeled|Vali esmakäivitusel kasutajaliidese keel. Vaikimisi on inglise keel. Saadaval olevad keeled kuvatakse seadetes. PDF-i keelt saab aruandes eraldi valida. Sisestatud teksti automaatselt ei tõlgita. Objekti riik määrab viiteprofiili ja tootekataloogi keelest sõltumatult.
Premium · Google Play|Google Drive vajab internetti ja Google Play kaudu tasulist Premiumi tellimust. Tarkastuse kontot pole vaja.
Biomeetriline lukustus|Toetatud seadmetel saab kasutada biomeetrilist kaitset.
Avaleht|Vali avaekraanil hüdroisolatsiooni, tuletõkke või niiskuse aruanne või vabas vormis aruanne. Objekti lõppdokumendis vali salvestatud aruanded, muuda nende järjekorda ja loo üks sisukorraga PDF.
Palokatkopöytäkirja|Palokatkopöytäkirja dokumenteerib tuletõkkeläbiviikude paigaldust ja mõõtmisi või kontrolli ja hooldust. Vali objekt ja vastutavad isikud, lisa iga läbiviigu kohta kirje, dokumenteeri projekt ja sobivus, lisa enne/pärast fotod ning nummerdatud plaanimärked. Kontrollija sisestab tulemuse ise. Kataloog ei tõenda süsteemi sobivust. Mallid ei kopeeri tegelikke mõõtmisi ega heakskiite.
Kosteusraportti|Vali eesmärk ja meetod. Lisa punktid ja kordusmõõtmised tegeliku skaala, sügavuse, seadme ja tingimustega. Kontrolli enne RH võrdlust allikat ja määramatust. Graafikud võrdlevad ainult dokumenteeritud võrreldavaid seeriaid; plaani värv ei tähenda heakskiitu.
Esialgsed seaded|Sisesta ettevõtte ja kontrollija andmed, kontaktid, logo, allkiri, päis, jalus ning püsikliendid ja objektid. Logo ja allkirja saab failidest importida. Tühjad valikulised väljad jäetakse PDF-ist välja. Igal töötajal on isiklikud seaded.
Kliendid ja objektid|Salvesta püsikliendid ja objektid korduvaks kasutamiseks. Aruande koostamisel vali objekt ja muuda vajaduse korral täpsustust, näiteks korteri numbrit.
Fotod|Tee foto kaameraga või vali galeriist. Kontrolli, et pildid vastaksid objektile ja tähelepanekutele. Eemalda tarbetud fotod aruandest. Galeriist valitud pilte ei dubleerita galeriisse.
PDF ja salvestamine|Kontrolli eelvaates keelt, andmeid ja fotosid. Hüdroisolatsiooni kontrolli failinimes on aruande pealkiri ja objekti täpsustus. Riiki ei trükita. Salvesta ja jaga PDF-i Androidi kaudu.
Mallid|Mallidega saab ettevalmistatud andmeid uuesti kasutada. Kontrolli objekti, kuupäevi, materjale, keelt ja tulemusi. Isiklikke malle automaatselt ei sünkroonita.
Jagatud Google Drive'i kaust|Üks töötaja loob Google Drive'i kausta ja annab kolleegidele lugemis- ning muutmisõiguse. Eraldi administraatorirakendust pole vaja. Juurdepääsu hallatakse Google Drive'is.
Ühised PDF-id|Vali kaust ja ava valmis PDF-id menüüs Seaded → Google Drive. Laadi need üles Google Drive’i rakenduses. Muudetavaid aruandeid, fotosid ega malle ei sünkroonita.
Isiklikud varukoopiad|Salvesta või taasta ZIP menüüs Seaded → Google Drive → Isiklikud varukoopiad. Pärast kinnitamist asendab taastamine praegused andmed. Tee enne uus isiklik varukoopia.
Võrguühenduseta töö|Premium lisab materjalikataloogi, võrguühenduseta ja reklaamideta töö ning isiklikud varukoopiad jaotises Seaded → Google Drive.
Aruannete kustutamine|Kustuta ainult aruanded, mida enam vaja pole. Kohaliku faili kustutamine ei pruugi pilvekoopiat eemaldada. Töötajate õigusi halda Google Drive'is.
Korduma kippuvad küsimused|Uues telefonis taasta ZIP ja vali PDF-kaust uuesti. Kui kaust ei avane, kontrolli internetti, Google’i kontot ja kausta õigusi.
Vastutus|Rakendus aitab töid dokumenteerida, kuid ei asenda professionaalset hinnangut, ehitusnõudeid ega tootja juhiseid. Andmete ja tulemuste õigsuse eest vastutab kasutaja.
Soovitused|Kontrolli PDF-i enne jagamist ja varunda andmed enne rakenduse eemaldamist.""",
        "lv" to """Hidroizolācijas pārbaude|Izvēlies īpašo pārbaudes aktu un norādi pamatnes, darba apstākļus, materiālus, patēriņu, sausās plēves biezumu, rezultātu un foto. Pārbaudi ražotāja aktuālos norādījumus.
Mērķis|Tarkastus Pro ļauj izveidot, glabāt un koplietot būvdarbu apskates protokolus.
Pirmā palaišana un valodas|Pirmajā palaišanas reizē izvēlieties saskarnes valodu. Noklusējums ir angļu valoda. Pieejamās valodas ir iestatījumos. PDF valodu var izvēlēties atsevišķi pārskatā. Ievadītais teksts netiek automātiski tulkots. Objekta valsts neatkarīgi no valodas nosaka atsauces profilu un katalogu.
Premium · Google Play|Google Drive ir nepieciešams internets un maksas Premium abonements pakalpojumā Google Play. Tarkastus konts nav vajadzīgs.
Biometriskā bloķēšana|Atbalstītajās ierīcēs pieejama biometriskā aizsardzība.
Sākuma ekrāns|Sākuma ekrānā izvēlieties hidroizolācijas, ugunsdrošo blīvējumu, mitruma vai brīvas formas atskaiti. Objekta gala dokumentā atlasiet un sakārtojiet saglabātās atskaites, lai izveidotu vienu PDF ar satura rādītāju.
Palokatkopöytäkirja|Palokatkopöytäkirja dokumentē montāžu un mērījumus vai pārbaudi un apkopi. Izvēlieties objektu un atbildīgās personas, izveidojiet ierakstu katram blīvējumam, norādiet projektu un piemērotības pierādījumus, pievienojiet pirms/pēc foto un numurētas plāna atzīmes. Pārbaudītājs pats norāda rezultātu. Katalogs nepierāda sistēmas apstiprinājumu. Veidnes nekopē faktiskos mērījumus un apstiprinājumus.
Kosteusraportti|Izvēlieties mērķi un metodi. Pievienojiet punktus un atkārtotus mērījumus ar faktisko skalu, dziļumu, ierīci un apstākļiem. Pirms RH salīdzinājuma pārbaudiet avotu un nenoteiktību. Grafiki salīdzina tikai dokumentētas salīdzināmas sērijas; plāna krāsa nav apstiprinājums.
Sākotnējie iestatījumi|Ievadiet uzņēmuma un inspektora datus, kontaktus, logotipu, parakstu, galveni, kājeni, pastāvīgos klientus un objektus. Logotipu un parakstu var importēt no failiem. Tukši neobligātie lauki netiek iekļauti PDF. Katram darbiniekam ir savi personīgie iestatījumi.
Klienti un objekti|Saglabājiet pastāvīgos klientus un objektus atkārtotai izmantošanai. Veidojot pārskatu, izvēlieties objektu un vajadzības gadījumā mainiet precizējumu, piemēram, dzīvokļa numuru.
Fotogrāfijas|Uzņemiet attēlu ar kameru vai izvēlieties galerijā. Pārbaudiet, vai attēli atbilst objektam un novērojumiem. Nevajadzīgos attēlus var izņemt no pārskata. Galerijas attēli tajā netiek dublēti.
PDF un glabāšana|Priekšskatījumā pārbaudiet valodu, datus un fotoattēlus. Hidroizolācijas PDF nosaukumā ir atskaites veids un objekta precizējums. Valsts netiek drukāta. Saglabājiet un kopīgojiet PDF ar Android.
Veidnes|Veidnes ļauj atkārtoti izmantot sagatavotus pārskata datus. Pārbaudiet objektu, datumus, materiālus, valodu un rezultātus. Personīgās veidnes netiek automātiski sinhronizētas.
Koplietota Google Drive mape|Viens darbinieks izveido Google Drive mapi un piešķir kolēģiem lasīšanas un rediģēšanas tiesības. Atsevišķa administratora lietotne nav vajadzīga. Piekļuvi pārvalda Google Drive.
Koplietotie PDF|Atlasiet mapi un atveriet gatavos PDF sadaļā Iestatījumi → Google Drive. Augšupielādējiet tos lietotnē Google Drive. Rediģējamās atskaites, fotoattēli un veidnes netiek sinhronizēti.
Personīgās rezerves kopijas|Saglabājiet vai atjaunojiet ZIP sadaļā Iestatījumi → Google Drive → Personīgās rezerves kopijas. Atjaunošana pēc apstiprināšanas aizstāj pašreizējos datus. Vispirms izveidojiet jaunu privātu kopiju.
Bez interneta|Premium nodrošina materiālu katalogu, darbu bez interneta un reklāmām un privātas rezerves kopijas sadaļā Iestatījumi → Google Drive.
Pārskatu dzēšana|Dzēsiet tikai vairs nevajadzīgus pārskatus. Vietējā faila dzēšana ne vienmēr izdzēš mākoņa kopiju. Darbinieku piekļuvi pārvaldiet Google Drive.
Biežākie jautājumi|Jaunā tālrunī atjaunojiet savu ZIP un vēlreiz atlasiet PDF mapi. Ja tā neatveras, pārbaudiet internetu, Google kontu un mapes piekļuves tiesības.
Atbildība|Lietotne palīdz dokumentēt darbus, bet neaizstāj profesionālu vērtējumu, būvnormatīvus vai ražotāju instrukcijas. Par datu un rezultātu pareizību atbild lietotājs.
Ieteikumi|Pirms kopīgošanas pārbaudiet PDF un pirms lietotnes dzēšanas saglabājiet privātu kopiju.""",
        "lt" to """Hidroizoliacijos patikra|Pasirink specialų aktą ir nurodyk pagrindus, darbo sąlygas, medžiagas, sąnaudas, sausos plėvelės storį, rezultatą ir nuotraukas. Patikrink gamintojo galiojančias instrukcijas.
Paskirtis|Tarkastus Pro leidžia kurti, saugoti ir bendrinti statybos darbų apžiūros protokolus.
Pirmasis paleidimas ir kalbos|Pirmą kartą paleidę pasirinkite sąsajos kalbą. Numatytoji yra anglų. Galimos kalbos nurodytos nustatymuose. PDF kalbą galima pasirinkti atskirai ataskaitoje. Įvestas tekstas automatiškai neverčiamas. Statybos objekto šalis nepriklausomai nuo kalbos lemia nuorodų profilį ir katalogą.
Premium · Google Play|Google Drive reikia interneto ir mokamos „Premium“ prenumeratos per Google Play. Tarkastus paskyra nereikalinga.
Biometrinis užraktas|paštu.
Pradžios ekranas|Pradžios ekrane pasirinkite hidroizoliacijos, priešgaisrinio sandarinimo, drėgmės arba laisvos formos ataskaitą. Galutiniame objekto dokumente pažymėkite išsaugotas ataskaitas, nustatykite jų eilę ir sukurkite vieną PDF su turiniu.
Palokatkopöytäkirja|Palokatkopöytäkirja dokumentuoja montavimą ir matavimus arba patikrą ir priežiūrą. Pasirinkite objektą ir atsakingus asmenis, sukurkite kiekvieno sandarinimo įrašą, nurodykite projektą ir tinkamumo įrodymus, pridėkite nuotraukas prieš ir po bei numeruotas plano žymas. Tikrintojas pats įrašo rezultatą. Katalogas neįrodo sistemos tinkamumo. Šablonai nekopijuoja faktinių matavimų ir patvirtinimų.
Kosteusraportti|Pasirinkite paskirtį ir metodą. Pridėkite taškus ir pakartotinius matavimus su faktine skale, gyliu, prietaisu ir sąlygomis. Prieš RH palyginimą patikrinkite šaltinį ir neapibrėžtį. Grafikai lygina tik dokumentuotas palyginamas serijas; plano spalva nėra patvirtinimas.
Pradiniai nustatymai|Įveskite įmonės ir inspektoriaus duomenis, kontaktus, logotipą, parašą, antraštę, poraštę, nuolatinius klientus ir objektus. Logotipą bei parašą galima importuoti iš failų. Tušti neprivalomi laukai PDF nerodomi. Kiekvienas darbuotojas turi savo asmeninius nustatymus.
Klientai ir objektai|Išsaugokite nuolatinius klientus ir objektus pakartotiniam naudojimui. Kurdami ataskaitą pasirinkite objektą ir prireikus patikslinkite, pavyzdžiui, buto numerį.
Nuotraukos|Fotografuokite kamera arba pasirinkite iš galerijos. Patikrinkite, ar nuotraukos atitinka objektą ir pastabas. Nereikalingas nuotraukas pašalinkite iš ataskaitos. Galerijos nuotraukos joje nedubliuojamos.
PDF ir saugojimas|Peržiūroje patikrinkite kalbą, duomenis ir nuotraukas. Hidroizoliacijos PDF pavadinime nurodoma ataskaita ir objekto patikslinimas. Šalis nespausdinama. Išsaugokite ir bendrinkite PDF per „Android“.
Šablonai|Šablonai leidžia pakartotinai naudoti parengtus duomenis. Patikrinkite objektą, datas, medžiagas, kalbą ir rezultatus. Asmeniniai šablonai automatiškai nesinchronizuojami.
Bendras Google Drive aplankas|Vienas darbuotojas sukuria Google Drive aplanką ir suteikia kolegoms skaitymo bei redagavimo teises. Atskiros administratoriaus programos nereikia. Prieiga valdoma Google Drive.
Bendrinami PDF|Pasirinkite aplanką ir atidarykite paruoštus PDF per Nustatymai → Google Drive. Įkelkite juos „Google Drive“ programėlėje. Redaguojamos ataskaitos, nuotraukos ir šablonai nesinchronizuojami.
Asmeninės atsarginės kopijos|Išsaugokite arba atkurkite ZIP per Nustatymai → Google Drive → Asmeninės atsarginės kopijos. Patvirtinus atkūrimą esami duomenys pakeičiami. Pirma sukurkite naują asmeninę kopiją.
Darbas be interneto|Premium suteikia medžiagų katalogą, darbą be interneto ir reklamų bei privačias kopijas skiltyje Nustatymai → Google Drive.
Ataskaitų trynimas|Trinkite tik nebereikalingas ataskaitas. Ištrynus vietinį failą jo debesijos kopija gali likti. Darbuotojų prieigą valdykite Google Drive.
Dažniausi klausimai|Naujame telefone atkurkite savo ZIP ir iš naujo pasirinkite PDF aplanką. Jei jis neatsidaro, patikrinkite internetą, „Google“ paskyrą ir aplanko teises.
Atsakomybė|Programa padeda dokumentuoti darbus, tačiau nepakeičia specialisto vertinimo, statybos reikalavimų ar gamintojų instrukcijų. Už duomenų ir rezultatų tikslumą atsako naudotojas.
Rekomendacijos|Prieš bendrindami patikrinkite PDF, o prieš pašalindami programėlę sukurkite asmeninę kopiją.""",
        "fr" to """Contrôle d’étanchéité|Choisissez le rapport dédié et renseignez supports, conditions, matériaux, consommation, épaisseur sèche, résultat et photos. Vérifiez les instructions du fabricant.
Objectif|Tarkastus Pro permet de créer, conserver et partager des rapports de contrôle de construction.
Premier lancement et langues|Choisissez la langue de l’interface au premier lancement. L’anglais est la langue par défaut. Les langues disponibles figurent dans les paramètres. La langue du PDF peut être choisie séparément dans chaque rapport. Le texte saisi ne se traduit pas automatiquement. Le pays du chantier détermine le profil de référence et le catalogue indépendamment de la langue.
Premium · Google Play|Google Drive nécessite Internet et un abonnement Premium payant via Google Play. Aucun compte Tarkastus n’est nécessaire.
Verrouillage biométrique|La protection biométrique est disponible sur les appareils compatibles.
Écran principal|Choisissez un rapport d’étanchéité, de calfeutrement coupe-feu, d’humidité ou un rapport libre. Dans le dossier final du chantier, sélectionnez et ordonnez les rapports enregistrés pour créer un PDF unique avec sommaire.
Palokatkopöytäkirja|Palokatkopöytäkirja documente la pose et les mesures ou le contrôle et la maintenance. Sélectionnez le chantier et les responsables, créez une entrée par calfeutrement, documentez le projet et les justificatifs, ajoutez des photos avant/après et des repères numérotés sur le plan. Le contrôleur saisit lui-même le résultat. Le catalogue ne prouve pas l'aptitude du système. Les modèles ne copient ni mesures réelles ni acceptations.
Kosteusraportti|Choisissez l’objet et la méthode. Ajoutez les points et mesures répétées avec échelle, profondeur, appareil et conditions réels. Vérifiez la source et l’incertitude avant la comparaison RH. Les graphiques comparent uniquement les séries comparables documentées; la couleur du plan ne vaut pas approbation.
Configuration initiale|Renseignez les coordonnées de l’entreprise et du contrôleur, le logo, la signature, l’en-tête, le pied de page, les clients et les chantiers. Importez le logo et la signature depuis des fichiers. Les champs facultatifs vides sont omis du PDF. Chaque collaborateur conserve ses paramètres personnels.
Clients et chantiers|Enregistrez les clients et chantiers récurrents. Sélectionnez le chantier et adaptez ses détails, par exemple le numéro d’appartement.
Photos|Prenez une photo ou choisissez des images dans la galerie. Vérifiez leur correspondance avec les observations. Supprimez les images inutiles. Les images sélectionnées ne sont pas dupliquées dans la galerie. Vous pouvez annoter les photos et les classer avant/après.
PDF et stockage|Vérifiez la langue, les données et les photos dans l’aperçu. Le nom du PDF d’étanchéité reprend le type de rapport et la précision du chantier. Le pays n’est pas imprimé. Enregistrez puis partagez le PDF via Android.
Modèles|Réutilisez les données préparées. Vérifiez le chantier, les dates, la langue et les résultats avant de créer un nouveau document. Les modèles personnels ne sont pas automatiquement synchronisés.
Dossier Google Drive partagé|Un collaborateur crée un dossier et accorde aux collègues les droits de lecture et de modification. Aucune application administrateur distincte n’est nécessaire. Gérez les accès dans Google Drive.
PDF partagés|Dans Paramètres → Google Drive, choisissez le dossier et ouvrez les PDF finaux. Téléversez-les dans l’application Google Drive. Les rapports modifiables, photos et modèles ne sont pas synchronisés.
Sauvegardes personnelles|Enregistrez ou restaurez le ZIP dans Paramètres → Google Drive → Sauvegardes personnelles. Après confirmation, la restauration remplace les données actuelles. Créez d’abord une copie privée récente.
Hors connexion|Premium ajoute le catalogue de matériaux, le travail hors ligne, l’absence de publicité et les sauvegardes privées dans Paramètres → Google Drive.
Suppression des rapports|Ne supprimez que les rapports inutiles. Une copie cloud peut subsister. Gérez les accès des collaborateurs dans Google Drive.
Questions fréquentes|Sur le nouveau téléphone, restaurez le ZIP et sélectionnez à nouveau le dossier PDF. S’il ne s’ouvre pas, vérifiez la connexion, le compte Google et les autorisations du dossier.
Responsabilité|L’application facilite la documentation mais ne remplace pas le jugement professionnel, les normes de construction ni les instructions des fabricants. L’utilisateur est responsable de l’exactitude des données.
Recommandations|Vérifiez le PDF avant de le partager et sauvegardez vos données avant de désinstaller l’application.""",
        "es" to """Control de impermeabilización|Elija el informe específico y registre soportes, condiciones, materiales, consumo, espesor seco, resultado y fotos. Compruebe las instrucciones vigentes del fabricante.
Finalidad|Tarkastus Pro permite crear, guardar y compartir informes de inspección de construcción.
Primer inicio e idiomas|Elija el idioma de la interfaz al iniciar por primera vez. El inglés es el predeterminado. Los idiomas disponibles se muestran en los ajustes. El idioma del PDF se elige por separado en cada informe. El texto introducido no se traduce automáticamente. El país de la obra determina el perfil de referencia y el catálogo con independencia del idioma.
Premium · Google Play|Google Drive requiere internet y una suscripción Premium de pago en Google Play. No hace falta una cuenta de Tarkastus.
Bloqueo biométrico|Los dispositivos compatibles permiten protección biométrica.
Pantalla principal|Selecciona un informe de impermeabilización, sellado cortafuegos, humedad o formato libre. En el documento final de obra, selecciona y ordena los informes guardados para crear un solo PDF con índice.
Palokatkopöytäkirja|Palokatkopöytäkirja documenta la instalación y las mediciones o la inspección y el mantenimiento. Seleccione obra y responsables, cree una entrada por sellado, indique el proyecto y las pruebas de idoneidad, añada fotos antes/después y marcas numeradas en planos. El inspector registra el resultado. El catálogo no acredita el sistema. Las plantillas no copian mediciones reales ni aceptaciones.
Kosteusraportti|Seleccione finalidad y método. Añada puntos y mediciones repetidas con escala, profundidad, instrumento y condiciones reales. Compruebe fuente e incertidumbre antes de comparar RH. Los gráficos comparan solo series comparables documentadas; el color del plano no es una aprobación.
Configuración inicial|Introduzca los datos de empresa e inspector, contactos, logotipo, firma, encabezado, pie de página, clientes y obras. Importe logotipo y firma desde archivos. Los campos opcionales vacíos se omiten del PDF. Cada empleado conserva sus ajustes personales.
Clientes y obras|Guarde clientes y obras habituales. Seleccione la obra y adapte sus detalles, por ejemplo el número de vivienda.
Fotos|Tome fotos o elija imágenes de la galería. Compruebe que correspondan a las observaciones. Elimine las innecesarias. Las imágenes elegidas no se duplican en la galería. Puede anotarlas y clasificarlas como antes/después.
PDF y almacenamiento|Comprueba el idioma, los datos y las fotos en la vista previa. El nombre del PDF de impermeabilización incluye el tipo de informe y el detalle de la obra. El país no se imprime. Guarda y comparte el PDF con Android.
Plantillas|Reutilice datos preparados. Revise obra, fechas, idioma y resultados antes de crear un documento nuevo. Las plantillas personales no se sincronizan automáticamente.
Carpeta compartida de Google Drive|Un empleado crea una carpeta y concede permisos de lectura y edición a sus compañeros. No hace falta una aplicación de administrador. Gestione el acceso en Google Drive.
PDF compartidos|En Ajustes → Google Drive, elige la carpeta y abre los PDF terminados. Súbelos desde la app de Google Drive. No se sincronizan los informes editables, las fotos ni las plantillas.
Copias personales|Guarda o restaura el ZIP en Ajustes → Google Drive → Copias personales. Tras la confirmación, la restauración sustituye los datos actuales. Crea antes una copia privada nueva.
Sin conexión|Premium añade el catálogo de materiales, el trabajo sin conexión ni anuncios y las copias privadas en Ajustes → Google Drive.
Eliminar informes|Elimine solo informes innecesarios. Puede quedar una copia en la nube. Gestione el acceso de empleados en Google Drive.
Preguntas frecuentes|En el teléfono nuevo, restaura el ZIP y vuelve a elegir la carpeta PDF. Si no se abre, comprueba la conexión, la cuenta de Google y los permisos de la carpeta.
Responsabilidad|La aplicación facilita la documentación, pero no sustituye el criterio profesional, las normas de construcción ni las instrucciones de fabricantes. El usuario responde de la exactitud de los datos.
Recomendaciones|Revisa el PDF antes de compartirlo y guarda una copia privada antes de desinstalar.""",
        "it" to """Controllo impermeabilizzazione|Selezionare il verbale dedicato e registrare supporti, condizioni, materiali, consumo, spessore secco, esito e foto. Verificare le istruzioni del produttore.
Scopo|Tarkastus Pro consente di creare, conservare e condividere verbali di ispezione edilizia.
Primo avvio e lingue|Scegli la lingua dell’interfaccia al primo avvio. La lingua predefinita è l’inglese. Le lingue disponibili sono indicate nelle impostazioni. La lingua del PDF si sceglie separatamente nel rapporto. Il testo inserito non viene tradotto automaticamente. Il paese del cantiere determina il profilo di riferimento e il catalogo indipendentemente dalla lingua.
Premium · Google Play|Google Drive richiede Internet e un abbonamento Premium a pagamento tramite Google Play. Non serve un account Tarkastus.
Blocco biometrico|I dispositivi compatibili offrono protezione biometrica.
Schermata principale|Scegli un rapporto di impermeabilizzazione, sigillature tagliafuoco, umidità o in formato libero. Nel documento finale del cantiere, seleziona e ordina i rapporti salvati per creare un unico PDF con indice.
Palokatkopöytäkirja|Palokatkopöytäkirja documenta posa e misurazioni oppure controllo e manutenzione. Seleziona cantiere e responsabili, crea una voce per ogni sigillatura, documenta progetto e prove di idoneità, aggiungi foto prima/dopo e marcature numerate sui disegni. L'ispettore registra l'esito. Il catalogo non dimostra l'idoneità del sistema. I modelli non copiano misure effettive né accettazioni.
Kosteusraportti|Scegli scopo e metodo. Aggiungi punti e misure ripetute con scala, profondità, strumento e condizioni effettivi. Verifica fonte e incertezza prima del confronto RH. I grafici confrontano solo serie documentate comparabili; il colore del piano non è un’approvazione.
Configurazione iniziale|Inserisci dati aziendali e del verificatore, contatti, logo, firma, intestazione, piè di pagina, clienti e cantieri. Importa logo e firma da file. I campi facoltativi vuoti sono omessi dal PDF. Ogni dipendente conserva le proprie impostazioni.
Clienti e cantieri|Salva clienti e cantieri ricorrenti. Seleziona il cantiere e modifica i dettagli, ad esempio il numero di appartamento.
Foto|Scatta foto o scegli immagini dalla galleria. Verifica che corrispondano alle osservazioni. Elimina quelle inutili. Le immagini selezionate non vengono duplicate nella galleria. Puoi annotarle e classificarle come prima/dopo.
PDF e archiviazione|Controlla lingua, dati e foto nell’anteprima. Il nome del PDF di impermeabilizzazione contiene il titolo e il dettaglio del cantiere. Il paese non viene stampato. Salva e condividi il PDF tramite Android.
Modelli|Riutilizza dati già preparati. Controlla cantiere, date, lingua e risultati prima di creare un nuovo documento. I modelli personali non vengono sincronizzati automaticamente.
Cartella Google Drive condivisa|Un dipendente crea una cartella e concede ai colleghi accesso in lettura e modifica. Non serve una app amministratore separata. Gestisci gli accessi in Google Drive.
PDF condivisi|In Impostazioni → Google Drive, scegli la cartella e apri i PDF definitivi. Caricali nell’app Google Drive. Rapporti modificabili, foto e modelli non vengono sincronizzati.
Backup personali|Salva o ripristina lo ZIP da Impostazioni → Google Drive → Backup personali. Dopo la conferma il ripristino sostituisce i dati attuali. Crea prima un nuovo backup privato.
Offline|Premium aggiunge il catalogo dei materiali, il lavoro offline e senza annunci e i backup privati in Impostazioni → Google Drive.
Eliminazione rapporti|Elimina solo rapporti non più necessari. Una copia cloud può rimanere. Gestisci gli accessi dei dipendenti in Google Drive.
Domande frequenti|Sul nuovo telefono ripristina lo ZIP e seleziona di nuovo la cartella PDF. Se non si apre, verifica connessione, account Google e autorizzazioni della cartella.
Responsabilità|L’app facilita la documentazione ma non sostituisce il giudizio professionale, le norme edilizie o le istruzioni dei produttori. L’utente è responsabile della correttezza dei dati.
Raccomandazioni|Controlla il PDF prima di condividerlo e salva un backup privato prima di disinstallare l’app.""",
        "de" to """Abdichtungsprüfung|Wählen Sie den speziellen Bericht und erfassen Sie Untergründe, Arbeitsbedingungen, Materialien, Verbrauch, Trockenschichtdicke, Ergebnis und Fotos. Prüfen Sie die aktuellen Herstelleranweisungen.
Zweck|Tarkastus Pro dient zum Erstellen, Speichern und Teilen von Prüfberichten im Bauwesen.
Erster Start und Sprachen|Wählen Sie beim ersten Start die Sprache der Benutzeroberfläche. Englisch ist voreingestellt. Verfügbare Sprachen stehen in den Einstellungen. Die PDF-Sprache lässt sich im Bericht separat wählen. Eingegebener Text wird nicht automatisch übersetzt. Das Land der Baustelle bestimmt Referenzprofil und Katalog unabhängig von der Sprache.
Premium · Google Play|Google Drive setzt Internet und ein kostenpflichtiges Premium-Abo über Google Play voraus. Ein Tarkastus-Konto ist nicht nötig.
Biometrische Sperre|Unterstützte Geräte bieten biometrischen Schutz.
Startseite|Wählen Sie einen Abdichtungs-, Brandschott- oder Feuchtebericht oder einen Freitextbericht. Für das Abschlussdokument wählen und sortieren Sie gespeicherte Berichte des Objekts und erstellen eine PDF-Datei mit Inhaltsverzeichnis.
Palokatkopöytäkirja|Palokatkopöytäkirja dokumentiert Montage und Messungen oder Prüfung und Wartung. Wählen Sie Objekt und Verantwortliche, erfassen Sie jede Abschottung einzeln, dokumentieren Sie Planung und Eignungsnachweise und ergänzen Sie Vorher-/Nachher-Fotos und nummerierte Planmarkierungen. Der Prüfer erfasst das Ergebnis selbst. Der Katalog belegt keine Systemzulassung. Vorlagen übernehmen keine tatsächlichen Messungen oder Freigaben.
Kosteusraportti|Wählen Sie Zweck und Methode. Erfassen Sie Messpunkte und Wiederholungen mit tatsächlicher Skala, Tiefe, Gerät und Bedingungen. Prüfen Sie Quelle und Unsicherheit vor dem RH-Vergleich. Diagramme vergleichen nur dokumentierte vergleichbare Reihen; die Planfarbe ist keine Freigabe.
Ersteinrichtung|Erfassen Sie Firmen- und Prüferdaten, Kontakte, Logo, Unterschrift, Kopf- und Fußzeile, Auftraggeber und Objekte. Importieren Sie Logo und Unterschrift aus Dateien. Leere optionale Felder werden im PDF ausgelassen. Jeder Mitarbeiter behält eigene Einstellungen.
Auftraggeber und Objekte|Speichern Sie wiederkehrende Auftraggeber und Objekte. Wählen Sie das Objekt und passen Sie Details wie die Wohnungsnummer an.
Fotos|Nehmen Sie Fotos auf oder wählen Sie Bilder aus der Galerie. Prüfen Sie die Zuordnung zu den Feststellungen. Entfernen Sie unnötige Bilder. Ausgewählte Bilder werden in der Galerie nicht dupliziert. Fotos lassen sich markieren und als Vorher/Nachher einordnen.
PDF und Speicherung|Prüfen Sie Sprache, Daten und Fotos in der Vorschau. Der Dateiname des Abdichtungsberichts umfasst Berichtstitel und Objektdetails. Das Land erscheint nicht im PDF. Die Datei lässt sich in Android speichern und teilen.
Vorlagen|Verwenden Sie vorbereitete Daten erneut. Prüfen Sie Objekt, Termine, Sprache und Ergebnisse vor dem Erstellen eines neuen Dokuments. Persönliche Vorlagen werden nicht automatisch synchronisiert.
Freigegebener Google-Drive-Ordner|Ein Mitarbeiter erstellt einen Ordner und gewährt Kollegen Lese- und Schreibrechte. Eine separate Administrator-App ist nicht erforderlich. Verwalten Sie Zugriffe in Google Drive.
Geteilte PDFs|Wählen Sie unter Einstellungen → Google Drive den Ordner und öffnen Sie fertige PDFs. Laden Sie sie in der Google-Drive-App hoch. Bearbeitbare Berichte, Fotos und Vorlagen werden nicht synchronisiert.
Persönliche Sicherungen|Speichern oder laden Sie die ZIP-Datei unter Einstellungen → Google Drive → Persönliche Sicherungen. Nach der Bestätigung ersetzt die Wiederherstellung aktuelle Daten. Erstellen Sie zuvor eine neue private Sicherung.
Offline-Arbeit|Premium bietet den Materialkatalog, Arbeit offline und ohne Werbung sowie private Sicherungen unter Einstellungen → Google Drive.
Berichte löschen|Löschen Sie nur nicht mehr benötigte Berichte. Eine Cloud-Kopie kann bestehen bleiben. Verwalten Sie Mitarbeiterzugriffe in Google Drive.
Häufige Fragen|Stellen Sie auf einem neuen Telefon die ZIP-Datei wieder her und wählen Sie den PDF-Ordner erneut. Prüfen Sie bei Problemen die Verbindung, das Google-Konto und die Ordnerberechtigungen.
Verantwortung|Die App unterstützt die Dokumentation, ersetzt aber weder fachliche Beurteilung noch Bauvorschriften oder Herstelleranweisungen. Der Nutzer ist für die Richtigkeit der Daten verantwortlich.
Empfehlungen|Prüfen Sie das PDF vor dem Teilen und sichern Sie Ihre Daten vor der Deinstallation.""",
        "pl" to """Kontrola hydroizolacji|Wybierz specjalny protokół i zapisz podłoża, warunki pracy, materiały, zużycie, grubość suchej warstwy, wynik i zdjęcia. Sprawdź aktualne instrukcje producenta.
Przeznaczenie|Tarkastus Pro umożliwia tworzenie, przechowywanie i udostępnianie protokołów kontroli budowlanych.
Pierwsze uruchomienie i języki|Wybierz język interfejsu przy pierwszym uruchomieniu. Domyślny jest angielski. Dostępne języki są wymienione w ustawieniach. Język PDF można wybrać osobno w raporcie. Wprowadzony tekst nie jest automatycznie tłumaczony. Kraj budowy określa profil odniesienia i katalog niezależnie od języka.
Premium · Google Play|Google Drive wymaga internetu i płatnej subskrypcji Premium w Google Play. Konto Tarkastus nie jest potrzebne.
Blokada biometryczna|Obsługiwane urządzenia oferują ochronę biometryczną.
Ekran główny|Wybierz raport kontroli hydroizolacji, uszczelnień przeciwpożarowych, wilgotności lub raport swobodny. W dokumencie końcowym obiektu wskaż zapisane raporty, ustaw kolejność i utwórz jeden PDF ze spisem treści.
Palokatkopöytäkirja|Palokatkopöytäkirja dokumentuje montaż i pomiary lub kontrolę i konserwację. Wybierz obiekt i odpowiedzialnych, utwórz wpis dla każdego uszczelnienia, udokumentuj projekt i dowody przydatności, dodaj zdjęcia przed/po i numerowane oznaczenia na planach. Inspektor sam wpisuje wynik. Katalog nie potwierdza przydatności systemu. Szablony nie kopiują rzeczywistych pomiarów ani akceptacji.
Kosteusraportti|Wybierz cel i metodę. Dodaj punkty i powtórne pomiary z rzeczywistą skalą, głębokością, przyrządem i warunkami. Przed porównaniem RH sprawdź źródło i niepewność. Wykresy porównują tylko udokumentowane porównywalne serie; kolor na planie nie oznacza zatwierdzenia.
Konfiguracja początkowa|Wprowadź dane firmy i kontrolera, kontakty, logo, podpis, nagłówek, stopkę, klientów i obiekty. Wczytaj logo i podpis z plików. Puste pola opcjonalne są pomijane w PDF. Każdy pracownik zachowuje własne ustawienia.
Klienci i obiekty|Zapisz stałych klientów i obiekty. Wybierz obiekt i dostosuj szczegóły, np. numer mieszkania.
Zdjęcia|Zrób zdjęcie lub wybierz obrazy z galerii. Sprawdź ich zgodność z uwagami. Usuń zbędne zdjęcia. Wybrane obrazy nie są powielane w galerii. Można dodawać adnotacje i klasyfikować zdjęcia jako przed/po.
PDF i przechowywanie|Sprawdź język, dane i zdjęcia w podglądzie. Nazwa PDF kontroli hydroizolacji zawiera tytuł raportu i szczegół obiektu. Kraj nie jest drukowany. Zapisz PDF i udostępnij go przez Androida.
Szablony|Wykorzystuj ponownie przygotowane dane. Sprawdź obiekt, daty, język i wyniki przed utworzeniem dokumentu. Szablony osobiste nie są automatycznie synchronizowane.
Wspólny folder Dysku Google|Jeden pracownik tworzy folder i przyznaje współpracownikom prawa odczytu i edycji. Osobna aplikacja administratora nie jest potrzebna. Zarządzaj dostępem na Dysku Google.
Udostępnione PDF-y|Wybierz folder w Ustawienia → Google Drive i otwieraj gotowe PDF-y. Przesyłaj je w aplikacji Dysk Google. Edytowalne raporty, zdjęcia i szablony nie są synchronizowane.
Osobiste kopie zapasowe|Zapisuj i przywracaj ZIP w Ustawienia → Google Drive → Osobiste kopie zapasowe. Przywracanie po potwierdzeniu zastępuje bieżące dane. Najpierw utwórz świeżą prywatną kopię.
Praca offline|Premium dodaje katalog materiałów, pracę bez internetu i reklam oraz prywatne kopie w sekcji Ustawienia → Google Drive.
Usuwanie raportów|Usuwaj tylko zbędne raporty. Kopia w chmurze może pozostać. Zarządzaj dostępem pracowników na Dysku Google.
Częste pytania|Na nowym telefonie przywróć ZIP i ponownie wybierz folder PDF. Jeśli się nie otwiera, sprawdź internet, konto Google i uprawnienia folderu.
Odpowiedzialność|Aplikacja wspomaga dokumentację, ale nie zastępuje oceny specjalisty, przepisów budowlanych ani instrukcji producentów. Użytkownik odpowiada za poprawność danych.
Zalecenia|Sprawdź PDF przed udostępnieniem i zrób prywatną kopię przed odinstalowaniem.""",
        "nl" to """Waterdichtheidscontrole|Kies het gespecialiseerde rapport. Leg ondergronden, werkomstandigheden, materialen, verbruik, droge laagdikte, uitkomst en foto's vast. Raadpleeg de actuele instructies van de fabrikant.
Doel|Tarkastus Pro maakt, bewaart en deelt bouwkundige controlerapporten.
Eerste start en talen|Kies de taal van de app. Je kunt de PDF-taal afzonderlijk kiezen. Zelf ingevoerde tekst wordt niet vertaald. Het ingestelde land bepaalt het referentieprofiel en de materiaalcatalogus.
Premium · Google Play|Google Drive vereist internet en een betaald Premium-abonnement via Google Play. Een Tarkastus-account is niet nodig.
Biometrische beveiliging|Op geschikte apparaten kun je de app biometrisch beveiligen.
Startscherm|Kies een rapport voor waterdichting, brandwerende afdichting of vocht, of maak een vrij rapport. Selecteer in het einddocument de locatie en opgeslagen rapporten, zet ze in de juiste volgorde en maak één PDF met inhoudsopgave. De samenvatting gebruikt de opgeslagen rapportgegevens.
Brandwerende afdichtingen|Leg de installatie of inspectie van brandwerende afdichtingen vast. Maak per afdichting een vermelding met ontwerp, bewijs en foto's. Nummer zo nodig de markeringen op de plattegrond. Leg het oordeel zelf vast; de catalogus bewijst niet dat het systeem voldoet.
Vochtmetingen|Kies doel en meetmethode. Leg meetpunten, herhaalde metingen, diepte, apparatuur en omstandigheden vast. Vergelijk alleen vergelijkbare metingen en controleer de bron en meetonzekerheid.
Begininstellingen|Leg de bedrijfs- en inspecteursgegevens vast. Voeg zo nodig logo, handtekening, koptekst en voettekst toe. Lege optionele velden worden niet afgedrukt.
Klanten en locaties|Bewaar vaste klanten en locaties voor hergebruik. Selecteer de locatie en voeg indien nodig een toelichting toe, bijvoorbeeld een appartementnummer.
Foto’s|Maak een foto met de camera of kies bestaande foto's in de galerij. Controleer of ze bij de locatie en de waarneming horen. Verwijder foto's die niet in het rapport thuishoren.
PDF en opslag|Controleer taal, gegevens en foto's in het voorbeeld. De bestandsnaam van het waterdichtheidsrapport bevat de rapporttitel en de locatieaanduiding. Het land wordt niet afgedrukt. Sla de PDF op en deel deze via Android.
Sjablonen|Gebruik eerder ingevulde gegevens opnieuw. Controleer locatie, datums, materialen, taal en uitkomsten. Persoonlijke sjablonen worden niet automatisch gedeeld.
Gedeelde Google Drive-map|De eigenaar maakt de map en geeft collega’s de benodigde lees- of bewerkingsrechten. Beheer die rechten in Google Drive.
Gedeelde PDF’s|Kies de map en open voltooide PDF’s via Instellingen → Google Drive. Upload de PDF’s vanuit de Google Drive-app. Bewerkbare rapporten, foto’s en sjablonen worden niet gesynchroniseerd.
Persoonlijke back-ups|Sla een ZIP op of herstel deze onder Instellingen → Google Drive → Persoonlijke back-ups. Na bevestiging vervangt het herstel je huidige gegevens. Maak eerst een nieuwe privékopie en bewaar deze buiten de gedeelde map.
Offline werken|Premium biedt een materiaalcatalogus, offline werken zonder advertenties en persoonlijke back-ups onder Instellingen → Google Drive.
Rapporten verwijderen|Verwijder alleen rapporten die je niet meer nodig hebt. Een PDF die in Drive staat, verdwijnt niet door het lokale rapport te wissen. Pas toegangsrechten aan in Google Drive.
Veelgestelde vragen|Herstel de ZIP op een nieuwe telefoon en selecteer de gedeelde PDF-map opnieuw. Controleer verbinding, Google-account en maprechten als de map niet opent.
Verantwoordelijkheid|De app documenteert werk en vervangt geen vakkennis, bouwvoorschriften of instructies van fabrikanten.
Aanbevelingen|Controleer de PDF voor je hem deelt en bewaar een persoonlijke back-up voordat je de app verwijdert."""
    )
}
