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
            onClick = { uriHandler.openUri(userGuideUrl(language)) },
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
            else -> "Quick guide"
        }, style = MaterialTheme.typography.headlineMedium)
        Text("Premium", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(proPersonalToolsGuide(language), style = MaterialTheme.typography.bodyMedium)
        val catalogSettingsPath = listOf(
            stringResource(R.string.settings_sync),
            stringResource(R.string.shared_settings),
            countryWords(language)[0],
        ).joinToString(" → ")
        Text(
            text = (proCatalogCountryNotes[language] ?: proCatalogCountryNotes.getValue("en"))
                .replace("{path}", catalogSettingsPath),
            style = MaterialTheme.typography.bodyMedium,
        )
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
Главный экран|На главном экране доступен протокол контроля гидроизоляции. Значок шестерёнки открывает настройки и Google Drive.
Протокол противопожарных проходок|Этот протокол предназначен для монтажа и измерений или проверки и обслуживания противопожарных проходок. Выберите объект и ответственных, создайте отдельную запись каждой проходки, укажите проект и подтверждение пригодности, приложите фото до/после и номерные отметки на плане. Результат проверки указывает контролёр. Каталог не подтверждает пригодность всей системы. Шаблоны не копируют фактические измерения и утверждения.
Отчёт о влажности|Выберите назначение и метод. Добавьте точки и повторные измерения с фактической шкалой, глубиной, прибором и условиями. Перед сравнением RH проверьте источник и погрешность. Графики сравнивают только документированные сопоставимые серии; цвет на плане не означает утверждение.
Первоначальные настройки|Укажите данные компании и инспектора, контакты, логотип, подпись, верхний и нижний колонтитулы, постоянных заказчиков и объекты. Логотип и подпись можно загрузить из файлов. Пустые необязательные поля не выводятся в PDF. Каждый сотрудник использует собственные персональные настройки.
Заказчики и объекты|Сохраните постоянных заказчиков и объекты для повторного использования. При создании отчёта выберите объект и при необходимости измените «Уточнение объекта», например номер квартиры.


Фотографии|Используйте «Сделать фото» для камеры или «Выбрать фото» для галереи. Проверяйте соответствие изображений замечаниям и объекту. Ненужные фотографии можно удалить из отчёта. Выбранные из галереи снимки не дублируются в галерее.
PDF и хранение|Перед созданием PDF проверьте язык, данные и фотографии. Имя файла содержит тип отчёта и уточнение объекта, например Контроль гидроизоляции_B44.pdf. PDF сохраняются на устройстве, открываются стандартными программами и могут передаваться через Android. При синхронизации рабочие PDF доступны участникам общей папки.
Шаблоны|Шаблоны позволяют повторно использовать подготовленные данные отчёта. Перед созданием нового документа проверьте объект, даты, материалы, язык и результаты. Личные шаблоны не передаются автоматически через общую синхронизацию.
Общая папка Google Drive|Один сотрудник создаёт папку Google Drive и предоставляет коллегам права чтения и изменения. Отдельное приложение администратора не требуется. Доступ выдаётся и отзывается через Google Drive.
Общие PDF|Выберите общую папку и открывайте PDF здесь. Загружайте готовые PDF через приложение Google Drive.
Личные резервные копии|Выберите отдельную личную папку, не входящую в общую папку компании. Создайте ZIP-архив через раздел резервного копирования. Для восстановления выберите архив и подтвердите операцию. Восстановление может заменить текущие локальные данные; перед ним желательно создать свежую копию. Не храните личные архивы в общей папке.
Без интернета|Premium добавляет каталог материалов, работу без интернета и рекламы, а также личные копии в разделе «Настройки → Google Drive».
Удаление отчётов|Используйте «Удалить» только после проверки необходимости документа. Удаление локального файла не обязательно удаляет облачную копию. Управляйте доступом сотрудников в Google Drive, а не удалением файлов.
Частые вопросы|При смене телефона используйте личную резервную копию и заново выберите общую папку. Если синхронизация не работает, проверьте интернет и права доступа. При увольнении сотрудника владелец папки отзывает доступ.
Ответственность|Приложение помогает документировать работы, но не заменяет профессиональную оценку инспектора, строительные нормы или инструкции производителей. За достоверность сведений и результаты проверки отвечает пользователь.
Рекомендации|Проверяйте язык и данные PDF, блокируйте телефон и не передавайте пароли. Храните личные ZIP-копии отдельно от общей папки. Перед удалением приложения убедитесь, что нужные данные сохранены.""",
        "en" to """Waterproofing inspection|Choose the dedicated waterproofing report in the new report menu. Record substrates, working conditions, materials, consumption, dry film thickness, result and photos. Verify current manufacturer instructions.
Purpose|Tarkastus Pro creates, stores and shares construction inspection reports.
First launch and languages|Choose the interface language at first launch; English is the default. Available languages are listed in Settings. PDF language can be selected independently in each report. Typed text is not translated automatically. The construction country determines the reference profile and catalog independently of language.
Premium · Google Play|Google Drive requires internet and a paid Premium subscription through Google Play. No Tarkastus account is needed.
Biometric lock|Supported devices offer optional biometric protection.
Home screen|Select the waterproofing inspection report. The gear icon opens settings and Google Drive.
Firestop report|This report records firestop installation and measurements or inspection and maintenance. Select the site and responsible persons, add a separate entry for each seal, document the design and evidence, take before/after photos and attach numbered plans. Record the inspector’s finding yourself. The catalog is not proof of system approval. Templates omit actual measurements and approvals.
Moisture report|Select the report purpose and measurement method. Add points and repeat readings with the actual scale, depth, instrument and conditions. Check the source and uncertainty before reviewing RH limits. Graphs compare only documented comparable series; a plan color is not approval.
Initial setup|Enter company and inspector details, contact information, logo, signature, header, footer, regular customers and sites. Upload the logo and signature from files. Empty optional fields are omitted from PDFs. Each employee maintains their own personal settings.
Customers and sites|Save regular customers and sites to reuse them. Select a site when creating a report and edit the site detail, such as an apartment number, when needed.


Photos|Use “Take photo” for the camera or “Choose photo” for the gallery. Check that photos match the site and findings. Remove unwanted photos from the report. Gallery photos are not duplicated in the gallery.
PDF and storage|Check language, details and photos before generating a PDF. The filename includes the report type and site detail, for example Waterproofing inspection_B44.pdf. PDFs are stored on the device, open in standard viewers and can be shared through Android. Synchronized work PDFs are accessible to members of the shared folder.
Templates|Templates reuse prepared report details. Check site, dates, materials, language and results before creating a new report. Personal templates are not shared automatically.
Shared Google Drive folder|One employee creates a Google Drive folder and grants colleagues read and edit access. No separate administrator app is needed. Manage access in Google Drive.
Shared PDFs|Choose a shared folder and open PDFs here. Upload finished PDFs from the Google Drive app.
Private backups|Choose a separate private folder outside the company shared folder. Create a ZIP backup in the backup section. To restore, select an archive and confirm. Restoring may replace current local data; create a fresh backup first. Never store private backups in the shared folder.
Offline use|Premium adds the material catalog, offline work, no ads and private backups under Settings → Google Drive.
Deleting reports|Use Delete only after checking that the document is no longer needed. Deleting a local file does not necessarily delete its cloud copy. Control employee access through Google Drive.
Frequently asked questions|When changing phones, restore a private backup and select the shared folder again. For sync problems check internet and permissions. Revoke a departing employee’s Drive access.
Responsibility|The app documents work but does not replace professional judgment, building regulations or manufacturers’ instructions. The user is responsible for the accuracy of entered information and findings.
Recommendations|Check the PDF language and details, lock your phone and do not share passwords. Keep personal ZIP backups outside the shared folder and save important data before uninstalling.""",
        "fi" to """Valvontapöytäkirja|Valitse uuden raportin valikosta Valvontapöytäkirja. Kirjaa alustat, työolosuhteet, materiaalit, menekki, kuivakalvon paksuus, tulos ja kuvat. Tarkista valmistajan ajantasaiset ohjeet.
Käyttötarkoitus|Tarkastus Prolla laaditaan, tallennetaan ja jaetaan rakennustöiden tarkastuspöytäkirjoja.
Ensimmäinen käynnistys ja kielet|Valitse käyttöliittymän kieli ensimmäisellä käynnistyskerralla. Oletus on englanti. Saatavilla olevat kielet näkyvät asetuksissa. PDF-kielen voi valita erikseen raportissa. Itse kirjoitettua tekstiä ei käännetä automaattisesti. Kohteen maa määrää viiteprofiilin ja tuoteluettelon kielestä riippumatta.
Premium · Google Play|Google Drive edellyttää internetyhteyttä ja Google Playn maksullista Premium-tilausta. Tarkastus-tiliä ei tarvita.
Biometric protection|Tuetuilla laitteilla voi käyttää biometristä lukitusta.
Aloitusnäyttö|Valitse Valvontapöytäkirja. Hammasrataskuvake avaa asetukset ja synkronoinnin.
Palokatkopöytäkirja|Palokatkopöytäkirjalla dokumentoidaan palokatkojen asennus ja mittaukset tai tarkastus ja huolto. Valitse kohde ja vastuuhenkilöt, lisää jokaiselle palokatkolle oma kirjaus, dokumentoi suunnitelma ja kelpoisuus, liitä ennen/jälkeen-kuvat ja numeroidut pohjapiirrosmerkinnät. Kirjaa tarkastustulos itse. Tuoteluettelo ei osoita järjestelmän hyväksyntää. Mallipohjat eivät kopioi toteutuneita mittauksia tai hyväksyntöjä.
Kosteusraportti|Valitse raportin tarkoitus ja mittausmenetelmä. Lisää pisteet ja uusintamittaukset todellisella asteikolla, syvyydellä, mittarilla ja olosuhteilla. Tarkista lähde ja epävarmuus ennen RH-vertailua. Kuvaajat vertaavat vain dokumentoituja vertailukelpoisia sarjoja; pohjakuvan väri ei ole hyväksyntä.
Alkuasetukset|Täytä yrityksen ja tarkastajan tiedot, yhteystiedot, logo, allekirjoitus, ylä- ja alatunnisteet sekä vakioasiakkaat ja kohteet. Logon ja allekirjoituksen voi tuoda tiedostoista. Tyhjiä valinnaisia kenttiä ei tulosteta PDF:ään. Jokaisella työntekijällä on omat henkilökohtaiset asetukset.
Asiakkaat ja kohteet|Tallenna vakioasiakkaat ja kohteet myöhempää käyttöä varten. Valitse kohde raporttia tehdessä ja muuta tarvittaessa kohteen tarkennetta, esimerkiksi huoneiston numeroa.


Valokuvat|Ota kuva kameralla tai valitse kuva galleriasta. Tarkista kuvien liittyminen kohteeseen ja havaintoihin. Tarpeettomat kuvat voi poistaa raportista. Galleriasta valittuja kuvia ei tallenneta sinne uudelleen.
PDF ja tallennus|Tarkista kieli, tiedot ja kuvat ennen PDF:n luontia. Tiedostonimi sisältää raporttityypin ja kohteen tarkenteen, esimerkiksi valvontapoytakirja_B44.pdf. PDF tallentuu laitteeseen, avautuu tavallisilla lukijoilla ja on jaettavissa Androidin kautta. Synkronoidut PDF:t näkyvät yhteiskansion käyttäjille.
Mallipohjat|Mallipohjilla voi käyttää valmiita raporttitietoja uudelleen. Tarkista kohde, päivämäärät, materiaalit, kieli ja tulokset ennen uuden raportin luontia. Henkilökohtaisia mallipohjia ei synkronoida automaattisesti.
Jaettu Google Drive -kansio|Yksi työntekijä luo Google Drive -kansion ja antaa muille luku- ja muokkausoikeudet. Erillistä ylläpitäjän sovellusta ei tarvita. Käyttöoikeudet hallitaan Google Drivessa.
Yhteiset PDF:t|Valitse jaettu kansio ja avaa PDF-tiedostot täällä. Lataa valmiit PDF-tiedostot Google Drive -sovelluksella.
Henkilökohtaiset varmuuskopiot|Valitse erillinen yksityinen kansio yrityksen yhteiskansion ulkopuolelta. Luo ZIP-varmuuskopio. Palautuksessa valitse arkisto ja vahvista toiminto. Palautus voi korvata nykyiset paikalliset tiedot; tee ensin uusi varmuuskopio. Älä tallenna henkilökohtaisia varmuuskopioita yhteiskansioon.
Käyttö ilman verkkoa|Premium sisältää materiaaliluettelon, käytön ilman verkkoyhteyttä ja mainoksia sekä henkilökohtaiset varmuuskopiot kohdassa Asetukset → Google Drive.
Raporttien poistaminen|Poista raportti vasta, kun sitä ei enää tarvita. Paikallisen tiedoston poistaminen ei välttämättä poista pilvikopiota. Työntekijöiden käyttöoikeuksia hallitaan Google Drivessa.
Usein kysytyt kysymykset|Puhelinta vaihtaessa palauta henkilökohtainen varmuuskopio ja valitse yhteiskansio uudelleen. Synkronointiongelmissa tarkista verkko ja oikeudet. Poista lähteneen työntekijän Drive-oikeudet.
Vastuu|Sovellus auttaa dokumentoinnissa, mutta ei korvaa ammattimaista arviointia, rakennusmääräyksiä tai materiaalivalmistajien ohjeita. Käyttäjä vastaa tietojen ja havaintojen oikeellisuudesta.
Suositukset|Tarkista PDF:n kieli ja tiedot, lukitse puhelin, älä jaa salasanoja, synkronoi ja varmuuskopioi säännöllisesti, säilytä yksityiset varmuuskopiot erillään ja varmista tietojen tallennus ennen sovelluksen poistamista.""",
        "sv" to """Tätskiktskontroll|Välj tätskiktsrapporten och dokumentera underlag, arbetsförhållanden, material, åtgång, torrfilm, resultat och bilder. Kontrollera tillverkarens aktuella anvisningar.
Syfte|Tarkastus Pro skapar, lagrar och delar besiktningsprotokoll för byggarbeten.
Första start och språk|Välj gränssnittets språk vid första starten; engelska är standard. Tillgängliga språk visas i inställningarna. PDF-språket kan väljas separat i varje rapport. Egen text översätts inte automatiskt. Objektets land styr referensprofil och katalog oberoende av språk.
Premium · Google Play|Google Drive kräver internet och en betald Premium-prenumeration via Google Play. Inget Tarkastus-konto behövs.
Biometriskt lås|Biometriskt skydd finns på kompatibla enheter.
Startskärm|Välj protokollet för tätskiktskontroll. Kugghjulet öppnar inställningar och synkronisering.
Brandtätningsprotokoll|Detta protokoll dokumenterar montering och mätningar eller kontroll och underhåll. Välj objekt och ansvariga, skapa en post per brandtätning, dokumentera projektering och underlag, lägg till före-/efterbilder och numrerade planmarkeringar. Ange kontrollresultatet själv. Katalogen styrker inte systemets godkännande. Mallar kopierar inte faktiska mätningar eller godkännanden.
Fuktrapport|Välj syfte och metod. Lägg till punkter och upprepade mätningar med faktisk skala, djup, instrument och förhållanden. Kontrollera källa och osäkerhet före RH-jämförelsen. Diagram jämför bara dokumenterade jämförbara serier; planfärgen är inte ett godkännande.
Grundinställningar|Ange företagets och inspektörens uppgifter, kontaktuppgifter, logotyp, underskrift, sidhuvud och sidfot samt återkommande kunder och objekt. Logotyp och underskrift kan importeras från filer. Tomma valfria fält utelämnas ur PDF. Varje medarbetare har egna personliga inställningar.
Kunder och objekt|Spara återkommande kunder och objekt. Välj objekt när rapporten skapas och ändra objektdetaljer vid behov, till exempel lägenhetsnummer.


Fotografier|Ta ett foto med kameran eller välj från galleriet. Kontrollera att bilderna hör till rätt objekt och anmärkning. Ta bort onödiga foton ur rapporten. Galleri-bilder dupliceras inte i galleriet.
PDF och lagring|Kontrollera språk, uppgifter och bilder innan PDF skapas. Filnamnet innehåller rapporttyp och objektdetalj, till exempel Tätskiktskontroll_B44.pdf. PDF sparas på enheten, öppnas med vanliga läsare och kan delas via Android. Synkroniserade PDF är tillgängliga för personer med åtkomst till den delade mappen.
Mallar|Mallar återanvänder förberedda rapportuppgifter. Kontrollera objekt, datum, material, språk och resultat. Personliga mallar synkroniseras inte automatiskt.
Delad Google Drive-mapp|En medarbetare skapar en Google Drive-mapp och ger kollegor läs- och redigeringsrättigheter. Ingen separat administratörsapp behövs. Behörigheter hanteras i Google Drive.
Delade PDF-filer|Välj en delad mapp och öppna PDF-filer här. Ladda upp färdiga PDF-filer i Google Drive-appen.
Privata säkerhetskopior|Välj en separat privat mapp utanför företagets delade mapp. Skapa en ZIP-säkerhetskopia. Välj arkiv och bekräfta för återställning. Återställning kan ersätta lokala data; skapa en ny kopia först. Lägg aldrig privata kopior i den delade mappen.
Utan internet|Premium ger materialkatalog, offlinearbete, inga annonser och privata kopior i Inställningar → Google Drive.
Radera rapporter|Radera bara rapporter som inte längre behövs. Radering lokalt tar inte nödvändigtvis bort molnkopian. Hantera personalens åtkomst via Google Drive.
Vanliga frågor|Vid telefonbyte: återställ privat säkerhetskopia och välj delad mapp igen. Kontrollera nätverk och rättigheter vid synkroniseringsproblem. Återkalla Drive-åtkomst när en anställd slutar.
Ansvar|Appen hjälper till med dokumentation men ersätter inte yrkesbedömning, byggregler eller tillverkarnas anvisningar. Användaren ansvarar för uppgifternas riktighet.
Rekommendationer|Kontrollera PDF-språk och uppgifter, lås telefonen, dela inte lösenord, synkronisera och säkerhetskopiera regelbundet, håll privata kopior separata och spara viktiga data före avinstallation.""",
        "nb" to """Kontroll av membran|Velg membranrapporten og registrer underlag, arbeidsforhold, materialer, forbruk, tørrfilm, resultat og bilder. Kontroller produsentens gjeldende anvisninger.
Formål|Tarkastus Pro oppretter, lagrer og deler inspeksjonsrapporter for byggearbeid.
Første oppstart og språk|Velg grensesnittspråk ved første oppstart. Engelsk er standard. Tilgjengelige språk vises i innstillingene. PDF-språket kan velges separat i rapporten. Egen tekst oversettes ikke automatisk. Landet der byggeprosjektet ligger bestemmer referanseprofilen og katalogen uavhengig av språk.
Premium · Google Play|Google Drive krever internett og et betalt Premium-abonnement via Google Play. Du trenger ingen Tarkastus-konto.
Biometrisk lås|Biometrisk beskyttelse er tilgjengelig på støttede enheter.
Startskjerm|Velg protokollen for membrankontroll. Tannhjulet åpner innstillinger og synkronisering.
Branntettingsprotokoll|Denne rapporten dokumenterer montering og målinger eller kontroll og vedlikehold. Velg objekt og ansvarlige, opprett en post per branntetting, dokumenter prosjektering og underlag, legg til før-/etterbilder og nummererte planmarkeringer. Registrer kontrollresultatet selv. Katalogen dokumenterer ikke systemgodkjenning. Maler kopierer ikke faktiske målinger eller godkjenninger.
Fuktrapport|Velg formål og metode. Legg til punkter og gjentatte målinger med faktisk skala, dybde, instrument og forhold. Kontroller kilde og usikkerhet før RH-sammenligning. Diagrammer sammenligner bare dokumenterte sammenlignbare serier; planfargen er ikke en godkjenning.
Førstegangsoppsett|Oppgi firma- og kontrolløropplysninger, kontaktinformasjon, logo, signatur, topptekst, bunntekst samt faste kunder og objekter. Logo og signatur kan importeres fra filer. Tomme valgfrie felt utelates fra PDF. Hver ansatt bruker egne personlige innstillinger.
Kunder og objekter|Lagre faste kunder og objekter for gjenbruk. Velg objekt når rapporten opprettes, og endre objektdetaljer ved behov, for eksempel leilighetsnummer.


Bilder|Ta bilde med kameraet eller velg fra galleriet. Kontroller at bildene gjelder riktig objekt og funn. Fjern unødvendige bilder fra rapporten. Bilder fra galleriet dupliseres ikke der.
PDF og lagring|Kontroller språk, opplysninger og bilder før du oppretter PDF. Filnavnet inneholder rapporttype og objektdetalj, for eksempel Kontroll av membran_B44.pdf. PDF lagres på enheten, åpnes i vanlige lesere og kan deles via Android. Synkroniserte PDF er tilgjengelige for brukere av fellesmappen.
Maler|Maler gjør det mulig å gjenbruke rapportopplysninger. Kontroller objekt, datoer, materialer, språk og resultater. Personlige maler synkroniseres ikke automatisk.
Delt Google Drive-mappe|Én ansatt oppretter en Google Drive-mappe og gir kolleger lese- og redigeringstilgang. Egen administratorapp er ikke nødvendig. Tilgang styres i Google Drive.
Delte PDF-filer|Velg en delt mappe og åpne PDF-filer her. Last opp ferdige PDF-filer i Google Drive-appen.
Private sikkerhetskopier|Velg en separat privat mappe utenfor firmaets fellesmappe. Opprett en ZIP-sikkerhetskopi. Velg arkiv og bekreft for å gjenopprette. Gjenoppretting kan erstatte lokale data; lag en ny kopi først. Ikke lagre private kopier i fellesmappen.
Uten internett|Premium gir materialkatalog, arbeid uten nett eller annonser og private kopier i Innstillinger → Google Drive.
Slette rapporter|Slett bare rapporter du ikke lenger trenger. Lokal sletting fjerner ikke nødvendigvis skykopien. Administrer ansattes tilgang via Google Drive.
Vanlige spørsmål|Ved telefonbytte: gjenopprett privat kopi og velg fellesmappen igjen. Kontroller nett og tillatelser ved synkroniseringsfeil. Fjern Drive-tilgang når en ansatt slutter.
Ansvar|Appen dokumenterer arbeid, men erstatter ikke faglig vurdering, byggeforskrifter eller produsentens anvisninger. Brukeren er ansvarlig for riktige opplysninger og funn.
Anbefalinger|Kontroller PDF-språk og data, lås telefonen, ikke del passord, synkroniser og sikkerhetskopier jevnlig, hold private kopier atskilt og lagre viktige data før avinstallering.""",
        "da" to """Kontrol af vådrumsmembran|Vælg membranrapporten og registrer underlag, arbejdsforhold, materialer, forbrug, tørfilm, resultat og billeder. Kontrollér producentens aktuelle anvisninger.
Formål|Tarkastus Pro opretter, gemmer og deler inspektionsrapporter for byggearbejde.
Første start og sprog|Vælg grænsefladens sprog ved første start. Engelsk er standard. Tilgængelige sprog vises i indstillingerne. PDF-sprog vælges særskilt i rapporten. Din egen tekst oversættes ikke automatisk. Byggepladsens land bestemmer referenceprofil og katalog uafhængigt af sprog.
Premium · Google Play|Google Drive kræver internet og et betalt Premium-abonnement via Google Play. En Tarkastus-konto er ikke nødvendig.
Biometrisk lås|Biometrisk beskyttelse er mulig på understøttede enheder.
Startskærm|Vælg protokollen for vådrumskontrol. Tandhjulet åbner indstillinger og synkronisering.
Brandtætningsprotokol|Denne rapport dokumenterer montering og målinger eller kontrol og vedligeholdelse. Vælg objekt og ansvarlige, opret en post pr. brandtætning, dokumentér projekt og dokumentation, tilføj før-/efterfotos og nummererede planmarkeringer. Registrér selv kontrolresultatet. Kataloget dokumenterer ikke systemgodkendelse. Skabeloner kopierer ikke faktiske målinger eller godkendelser.
Fugtrapport|Vælg formål og metode. Tilføj punkter og gentagne målinger med faktisk skala, dybde, instrument og forhold. Kontrollér kilde og usikkerhed før RH-sammenligning. Diagrammer sammenligner kun dokumenterede sammenlignelige serier; planfarven er ikke en godkendelse.
Første opsætning|Angiv firma- og inspektøroplysninger, kontaktoplysninger, logo, underskrift, sidehoved, sidefod samt faste kunder og byggepladser. Logo og underskrift kan importeres fra filer. Tomme valgfrie felter udelades fra PDF. Hver medarbejder har egne personlige indstillinger.
Kunder og byggepladser|Gem faste kunder og byggepladser til genbrug. Vælg byggeplads ved oprettelse af en rapport, og ret detaljer som lejlighedsnummer efter behov.


Fotos|Tag et foto med kameraet eller vælg et fra galleriet. Kontroller at billederne passer til byggeplads og observation. Fjern unødvendige billeder fra rapporten. Galleri-billeder duplikeres ikke i galleriet.
PDF og lagring|Kontroller sprog, oplysninger og billeder før oprettelse af PDF. Filnavnet indeholder rapporttype og byggepladsdetalje, fx Kontrol af vådrumsmembran_B44.pdf. PDF gemmes på enheden, åbnes i almindelige læsere og kan deles via Android. Synkroniserede PDF er tilgængelige for brugere af den delte mappe.
Skabeloner|Skabeloner genbruger forberedte rapportoplysninger. Kontroller byggeplads, datoer, materialer, sprog og resultater. Personlige skabeloner synkroniseres ikke automatisk.
Delt Google Drive-mappe|En medarbejder opretter en Google Drive-mappe og giver kolleger læse- og redigeringsadgang. En særskilt administratorapp er ikke nødvendig. Adgang styres i Google Drive.
Delte PDF-filer|Vælg en delt mappe, og åbn PDF-filer her. Upload færdige PDF-filer i Google Drive-appen.
Private sikkerhedskopier|Vælg en separat privat mappe uden for firmaets delte mappe. Opret en ZIP-sikkerhedskopi. Vælg arkiv og bekræft ved gendannelse. Gendannelse kan erstatte lokale data; lav en ny kopi først. Gem aldrig private kopier i den delte mappe.
Uden internet|Premium giver materialekatalog, offlinearbejde, ingen annoncer og private kopier under Indstillinger → Google Drive.
Sletning af rapporter|Slet kun rapporter, der ikke længere skal bruges. Lokal sletning fjerner ikke nødvendigvis kopien i skyen. Administrer medarbejderadgang i Google Drive.
Ofte stillede spørgsmål|Ved telefonskift: gendan privat backup og vælg delt mappe igen. Kontroller internet og rettigheder ved synkroniseringsproblemer. Fjern Drive-adgang, når en medarbejder stopper.
Ansvar|Appen hjælper med dokumentation, men erstatter ikke faglig vurdering, bygningsregler eller producentens anvisninger. Brugeren har ansvaret for korrekte oplysninger og observationer.
Anbefalinger|Kontroller PDF-sprog og oplysninger, lås telefonen, del ikke adgangskoder, synkroniser og sikkerhedskopiér regelmæssigt, hold private kopier adskilt, og gem vigtige data før afinstallation.""",
        "et" to """Hüdroisolatsiooni kontroll|Vali eraldi kontrollakt ning dokumenteeri aluspinnad, töötingimused, materjalid, kulu, kuiva kihi paksus, tulemus ja fotod. Kontrolli tootja kehtivaid juhiseid.
Eesmärk|Tarkastus Pro võimaldab koostada, salvestada ja jagada ehitustööde ülevaatusprotokolle.
Esmakäivitus ja keeled|Vali esmakäivitusel kasutajaliidese keel. Vaikimisi on inglise keel. Saadaval olevad keeled kuvatakse seadetes. PDF-i keelt saab aruandes eraldi valida. Sisestatud teksti automaatselt ei tõlgita. Objekti riik määrab viiteprofiili ja tootekataloogi keelest sõltumatult.
Premium · Google Play|Google Drive vajab internetti ja Google Play kaudu tasulist Premiumi tellimust. Tarkastuse kontot pole vaja.
Biomeetriline lukustus|Toetatud seadmetel saab kasutada biomeetrilist kaitset.
Avaleht|Vali hüdroisolatsiooni kontrollakt. Hammasrattaikoon avab seaded ja sünkroonimise.
Tuletõkkeläbiviikude protokoll|See protokoll dokumenteerib tuletõkkeläbiviikude paigaldust ja mõõtmisi või kontrolli ja hooldust. Vali objekt ja vastutavad isikud, lisa iga läbiviigu kohta kirje, dokumenteeri projekt ja sobivus, lisa enne/pärast fotod ning nummerdatud plaanimärked. Kontrollija sisestab tulemuse ise. Kataloog ei tõenda süsteemi sobivust. Mallid ei kopeeri tegelikke mõõtmisi ega heakskiite.
Niiskusraport|Vali eesmärk ja meetod. Lisa punktid ja kordusmõõtmised tegeliku skaala, sügavuse, seadme ja tingimustega. Kontrolli enne RH võrdlust allikat ja määramatust. Graafikud võrdlevad ainult dokumenteeritud võrreldavaid seeriaid; plaani värv ei tähenda heakskiitu.
Esialgsed seaded|Sisesta ettevõtte ja kontrollija andmed, kontaktid, logo, allkiri, päis, jalus ning püsikliendid ja objektid. Logo ja allkirja saab failidest importida. Tühjad valikulised väljad jäetakse PDF-ist välja. Igal töötajal on isiklikud seaded.
Kliendid ja objektid|Salvesta püsikliendid ja objektid korduvaks kasutamiseks. Aruande koostamisel vali objekt ja muuda vajaduse korral täpsustust, näiteks korteri numbrit.


Fotod|Tee foto kaameraga või vali galeriist. Kontrolli, et pildid vastaksid objektile ja tähelepanekutele. Eemalda tarbetud fotod aruandest. Galeriist valitud pilte ei dubleerita galeriisse.
PDF ja salvestamine|Enne PDF-i loomist kontrolli keelt, andmeid ja pilte. Failinimi sisaldab aruande tüüpi ja objekti täpsustust, näiteks Hüdroisolatsiooni kontroll_B44.pdf. PDF salvestatakse seadmesse, avaneb tavalise lugejaga ja seda saab Androidis jagada. Sünkroonitud PDF-id on jagatud kausta liikmetele kättesaadavad.
Mallid|Mallidega saab ettevalmistatud andmeid uuesti kasutada. Kontrolli objekti, kuupäevi, materjale, keelt ja tulemusi. Isiklikke malle automaatselt ei sünkroonita.
Jagatud Google Drive'i kaust|Üks töötaja loob Google Drive'i kausta ja annab kolleegidele lugemis- ning muutmisõiguse. Eraldi administraatorirakendust pole vaja. Juurdepääsu hallatakse Google Drive'is.
Ühised PDF-id|Vali jagatud kaust ja ava PDF-id siin. Laadi valmis PDF-id üles Google Drive’i rakenduses.
Isiklikud varukoopiad|Vali ettevõtte jagatud kaustast eraldi isiklik kaust. Loo ZIP-varukoopia. Taastamiseks vali arhiiv ja kinnita toiming. Taastamine võib asendada kohalikud andmed; tee enne uus varukoopia. Ära salvesta isiklikke arhiive jagatud kausta.
Võrguühenduseta töö|Premium lisab materjalikataloogi, võrguühenduseta ja reklaamideta töö ning isiklikud varukoopiad jaotises Seaded → Google Drive.
Aruannete kustutamine|Kustuta ainult aruanded, mida enam vaja pole. Kohaliku faili kustutamine ei pruugi pilvekoopiat eemaldada. Töötajate õigusi halda Google Drive'is.
Korduma kippuvad küsimused|Telefoni vahetamisel taasta isiklik varukoopia ja vali jagatud kaust uuesti. Sünkroonimisprobleemide korral kontrolli internetti ja õigusi. Lahkunud töötajalt võta Drive'i ligipääs ära.
Vastutus|Rakendus aitab töid dokumenteerida, kuid ei asenda professionaalset hinnangut, ehitusnõudeid ega tootja juhiseid. Andmete ja tulemuste õigsuse eest vastutab kasutaja.
Soovitused|Kontrolli PDF-i keelt ja andmeid, lukusta telefon, ära jaga paroole, sünkrooni ja varunda regulaarselt, hoia isiklikud varukoopiad eraldi ning salvesta vajalikud andmed enne rakenduse eemaldamist.""",
        "lv" to """Hidroizolācijas pārbaude|Izvēlies īpašo pārbaudes aktu un norādi pamatnes, darba apstākļus, materiālus, patēriņu, sausās plēves biezumu, rezultātu un foto. Pārbaudi ražotāja aktuālos norādījumus.
Mērķis|Tarkastus Pro ļauj izveidot, glabāt un koplietot būvdarbu apskates protokolus.
Pirmā palaišana un valodas|Pirmajā palaišanas reizē izvēlieties saskarnes valodu. Noklusējums ir angļu valoda. Pieejamās valodas ir iestatījumos. PDF valodu var izvēlēties atsevišķi pārskatā. Ievadītais teksts netiek automātiski tulkots. Objekta valsts neatkarīgi no valodas nosaka atsauces profilu un katalogu.
Premium · Google Play|Google Drive ir nepieciešams internets un maksas Premium abonements pakalpojumā Google Play. Tarkastus konts nav vajadzīgs.
Biometriskā bloķēšana|Atbalstītajās ierīcēs pieejama biometriskā aizsardzība.
Sākuma ekrāns|Izvēlieties hidroizolācijas pārbaudes protokolu. Zobrata ikona atver iestatījumus un sinhronizāciju.
Ugunsdrošo blīvējumu protokols|Šis protokols dokumentē montāžu un mērījumus vai pārbaudi un apkopi. Izvēlieties objektu un atbildīgās personas, izveidojiet ierakstu katram blīvējumam, norādiet projektu un piemērotības pierādījumus, pievienojiet pirms/pēc foto un numurētas plāna atzīmes. Pārbaudītājs pats norāda rezultātu. Katalogs nepierāda sistēmas apstiprinājumu. Veidnes nekopē faktiskos mērījumus un apstiprinājumus.
Mitruma pārskats|Izvēlieties mērķi un metodi. Pievienojiet punktus un atkārtotus mērījumus ar faktisko skalu, dziļumu, ierīci un apstākļiem. Pirms RH salīdzinājuma pārbaudiet avotu un nenoteiktību. Grafiki salīdzina tikai dokumentētas salīdzināmas sērijas; plāna krāsa nav apstiprinājums.
Sākotnējie iestatījumi|Ievadiet uzņēmuma un inspektora datus, kontaktus, logotipu, parakstu, galveni, kājeni, pastāvīgos klientus un objektus. Logotipu un parakstu var importēt no failiem. Tukši neobligātie lauki netiek iekļauti PDF. Katram darbiniekam ir savi personīgie iestatījumi.
Klienti un objekti|Saglabājiet pastāvīgos klientus un objektus atkārtotai izmantošanai. Veidojot pārskatu, izvēlieties objektu un vajadzības gadījumā mainiet precizējumu, piemēram, dzīvokļa numuru.


Fotogrāfijas|Uzņemiet attēlu ar kameru vai izvēlieties galerijā. Pārbaudiet, vai attēli atbilst objektam un novērojumiem. Nevajadzīgos attēlus var izņemt no pārskata. Galerijas attēli tajā netiek dublēti.
PDF un glabāšana|Pirms PDF izveides pārbaudiet valodu, datus un attēlus. Faila nosaukumā ir pārskata veids un objekta precizējums, piemēram, Hidroizolācijas pārbaude_B44.pdf. PDF tiek glabāts ierīcē, atverams ar parastām programmām un koplietojams Android vidē. Sinhronizētie PDF ir pieejami koplietotās mapes dalībniekiem.
Veidnes|Veidnes ļauj atkārtoti izmantot sagatavotus pārskata datus. Pārbaudiet objektu, datumus, materiālus, valodu un rezultātus. Personīgās veidnes netiek automātiski sinhronizētas.
Koplietota Google Drive mape|Viens darbinieks izveido Google Drive mapi un piešķir kolēģiem lasīšanas un rediģēšanas tiesības. Atsevišķa administratora lietotne nav vajadzīga. Piekļuvi pārvalda Google Drive.
Koplietotie PDF|Izvēlieties koplietotu mapi un atveriet PDF failus šeit. Augšupielādējiet gatavos PDF failus lietotnē Google Drive.
Personīgās rezerves kopijas|Izvēlieties atsevišķu privātu mapi ārpus uzņēmuma koplietotās mapes. Izveidojiet ZIP rezerves kopiju. Atjaunošanai izvēlieties arhīvu un apstipriniet. Atjaunošana var aizstāt vietējos datus; pirms tam izveidojiet jaunu kopiju. Neglabājiet privātus arhīvus koplietotajā mapē.
Bez interneta|Premium nodrošina materiālu katalogu, darbu bez interneta un reklāmām un privātas rezerves kopijas sadaļā Iestatījumi → Google Drive.
Pārskatu dzēšana|Dzēsiet tikai vairs nevajadzīgus pārskatus. Vietējā faila dzēšana ne vienmēr izdzēš mākoņa kopiju. Darbinieku piekļuvi pārvaldiet Google Drive.
Biežākie jautājumi|Mainot tālruni, atjaunojiet privātu kopiju un vēlreiz izvēlieties koplietoto mapi. Sinhronizācijas problēmu gadījumā pārbaudiet internetu un atļaujas. Aizejošam darbiniekam atsauciet Drive piekļuvi.
Atbildība|Lietotne palīdz dokumentēt darbus, bet neaizstāj profesionālu vērtējumu, būvnormatīvus vai ražotāju instrukcijas. Par datu un rezultātu pareizību atbild lietotājs.
Ieteikumi|Pārbaudiet PDF valodu un datus, bloķējiet tālruni, neizpaudiet paroles, regulāri sinhronizējiet un veidojiet rezerves kopijas, glabājiet privātās kopijas atsevišķi un saglabājiet svarīgos datus pirms atinstalēšanas.""",
        "lt" to """Hidroizoliacijos patikra|Pasirink specialų aktą ir nurodyk pagrindus, darbo sąlygas, medžiagas, sąnaudas, sausos plėvelės storį, rezultatą ir nuotraukas. Patikrink gamintojo galiojančias instrukcijas.
Paskirtis|Tarkastus Pro leidžia kurti, saugoti ir bendrinti statybos darbų apžiūros protokolus.
Pirmasis paleidimas ir kalbos|Pirmą kartą paleidę pasirinkite sąsajos kalbą. Numatytoji yra anglų. Galimos kalbos nurodytos nustatymuose. PDF kalbą galima pasirinkti atskirai ataskaitoje. Įvestas tekstas automatiškai neverčiamas. Statybos objekto šalis nepriklausomai nuo kalbos lemia nuorodų profilį ir katalogą.
Premium · Google Play|Google Drive reikia interneto ir mokamos „Premium“ prenumeratos per Google Play. Tarkastus paskyra nereikalinga.
Biometrinis užraktas|paštu.
Pradžios ekranas|Pasirinkite hidroizoliacijos patikros protokolą. Krumpliaračio piktograma atver nustatymus ir sinchronizavimą.
Priešgaisrinių sandarinimų protokolas|Šis protokolas dokumentuoja montavimą ir matavimus arba patikrą ir priežiūrą. Pasirinkite objektą ir atsakingus asmenis, sukurkite kiekvieno sandarinimo įrašą, nurodykite projektą ir tinkamumo įrodymus, pridėkite nuotraukas prieš ir po bei numeruotas plano žymas. Tikrintojas pats įrašo rezultatą. Katalogas neįrodo sistemos tinkamumo. Šablonai nekopijuoja faktinių matavimų ir patvirtinimų.
Drėgmės ataskaita|Pasirinkite paskirtį ir metodą. Pridėkite taškus ir pakartotinius matavimus su faktine skale, gyliu, prietaisu ir sąlygomis. Prieš RH palyginimą patikrinkite šaltinį ir neapibrėžtį. Grafikai lygina tik dokumentuotas palyginamas serijas; plano spalva nėra patvirtinimas.
Pradiniai nustatymai|Įveskite įmonės ir inspektoriaus duomenis, kontaktus, logotipą, parašą, antraštę, poraštę, nuolatinius klientus ir objektus. Logotipą bei parašą galima importuoti iš failų. Tušti neprivalomi laukai PDF nerodomi. Kiekvienas darbuotojas turi savo asmeninius nustatymus.
Klientai ir objektai|Išsaugokite nuolatinius klientus ir objektus pakartotiniam naudojimui. Kurdami ataskaitą pasirinkite objektą ir prireikus patikslinkite, pavyzdžiui, buto numerį.


Nuotraukos|Fotografuokite kamera arba pasirinkite iš galerijos. Patikrinkite, ar nuotraukos atitinka objektą ir pastabas. Nereikalingas nuotraukas pašalinkite iš ataskaitos. Galerijos nuotraukos joje nedubliuojamos.
PDF ir saugojimas|Prieš kurdami PDF patikrinkite kalbą, duomenis ir nuotraukas. Failo pavadinime nurodomas ataskaitos tipas ir objekto patikslinimas, pvz., Hidroizoliacijos patikra_B44.pdf. PDF saugomi įrenginyje, atidaromi įprastomis programomis ir bendrinami per Android. Sinchronizuoti PDF prieinami bendro aplanko dalyviams.
Šablonai|Šablonai leidžia pakartotinai naudoti parengtus duomenis. Patikrinkite objektą, datas, medžiagas, kalbą ir rezultatus. Asmeniniai šablonai automatiškai nesinchronizuojami.
Bendras Google Drive aplankas|Vienas darbuotojas sukuria Google Drive aplanką ir suteikia kolegoms skaitymo bei redagavimo teises. Atskiros administratoriaus programos nereikia. Prieiga valdoma Google Drive.
Bendrinami PDF|Pasirinkite bendrinamą aplanką ir atidarykite PDF failus čia. Baigtus PDF failus įkelkite „Google Drive“ programėlėje.
Asmeninės atsarginės kopijos|Pasirinkite atskirą privatų aplanką už įmonės bendro aplanko ribų. Sukurkite ZIP atsarginę kopiją. Atkūrimui pasirinkite archyvą ir patvirtinkite. Atkūrimas gali pakeisti vietinius duomenis; prieš tai sukurkite naują kopiją. Nelaikykite asmeninių archyvų bendrame aplanke.
Darbas be interneto|Premium suteikia medžiagų katalogą, darbą be interneto ir reklamų bei privačias kopijas skiltyje Nustatymai → Google Drive.
Ataskaitų trynimas|Trinkite tik nebereikalingas ataskaitas. Ištrynus vietinį failą jo debesijos kopija gali likti. Darbuotojų prieigą valdykite Google Drive.
Dažniausi klausimai|Keičiant telefoną atkurkite asmeninę kopiją ir iš naujo pasirinkite bendrą aplanką. Jei sinchronizavimas neveikia, patikrinkite internetą ir teises. Išėjus darbuotojui atšaukite jo Drive prieigą.
Atsakomybė|Programa padeda dokumentuoti darbus, tačiau nepakeičia specialisto vertinimo, statybos reikalavimų ar gamintojų instrukcijų. Už duomenų ir rezultatų tikslumą atsako naudotojas.
Rekomendacijos|Patikrinkite PDF kalbą ir duomenis, užrakinkite telefoną, nesidalykite slaptažodžiais, reguliariai sinchronizuokite ir kurkite atsargines kopijas, laikykite asmenines kopijas atskirai ir prieš pašalindami programą išsaugokite svarbius duomenis.""",
        "fr" to """Contrôle de l’étanchéité|Choisissez le rapport dédié et renseignez supports, conditions, matériaux, consommation, épaisseur sèche, résultat et photos. Vérifiez les instructions du fabricant.
Objectif|Tarkastus Pro permet de créer, conserver et partager des rapports de contrôle de construction.
Premier lancement et langues|Choisissez la langue de l’interface au premier lancement. L’anglais est la langue par défaut. Les langues disponibles figurent dans les paramètres. La langue du PDF peut être choisie séparément dans chaque rapport. Le texte saisi ne se traduit pas automatiquement. Le pays du chantier détermine le profil de référence et le catalogue indépendamment de la langue.
Premium · Google Play|Google Drive nécessite Internet et un abonnement Premium payant via Google Play. Aucun compte Tarkastus n’est nécessaire.
Verrouillage biométrique|La protection biométrique est disponible sur les appareils compatibles.
Écran principal|Choisissez le rapport de contrôle d’étanchéité. La roue dentée ouvre les paramètres et la synchronisation.
Procès-verbal de calfeutrement coupe-feu|Ce procès-verbal documente la pose et les mesures ou le contrôle et la maintenance. Sélectionnez le chantier et les responsables, créez une entrée par calfeutrement, documentez le projet et les justificatifs, ajoutez des photos avant/après et des repères numérotés sur le plan. Le contrôleur saisit lui-même le résultat. Le catalogue ne prouve pas l'aptitude du système. Les modèles ne copient ni mesures réelles ni acceptations.
Rapport d’humidité|Choisissez l’objet et la méthode. Ajoutez les points et mesures répétées avec échelle, profondeur, appareil et conditions réels. Vérifiez la source et l’incertitude avant la comparaison RH. Les graphiques comparent uniquement les séries comparables documentées; la couleur du plan ne vaut pas approbation.
Configuration initiale|Renseignez les coordonnées de l’entreprise et du contrôleur, le logo, la signature, l’en-tête, le pied de page, les clients et les chantiers. Importez le logo et la signature depuis des fichiers. Les champs facultatifs vides sont omis du PDF. Chaque collaborateur conserve ses paramètres personnels.
Clients et chantiers|Enregistrez les clients et chantiers récurrents. Sélectionnez le chantier et adaptez ses détails, par exemple le numéro d’appartement.

Photos|Prenez une photo ou choisissez des images dans la galerie. Vérifiez leur correspondance avec les observations. Supprimez les images inutiles. Les images sélectionnées ne sont pas dupliquées dans la galerie. Vous pouvez annoter les photos et les classer avant/après.
PDF et stockage|Vérifiez la langue, les données et les photos avant de créer le PDF. Le nom du fichier contient le type de rapport et les détails du chantier. Les PDF sont enregistrés sur l’appareil, lisibles avec un lecteur standard et partageables via Android. Les PDF synchronisés sont accessibles aux membres du dossier partagé.
Modèles|Réutilisez les données préparées. Vérifiez le chantier, les dates, la langue et les résultats avant de créer un nouveau document. Les modèles personnels ne sont pas automatiquement synchronisés.
Dossier Google Drive partagé|Un collaborateur crée un dossier et accorde aux collègues les droits de lecture et de modification. Aucune application administrateur distincte n’est nécessaire. Gérez les accès dans Google Drive.
PDF partagés|Choisissez un dossier partagé et ouvrez les PDF ici. Importez les PDF finalisés depuis l’application Google Drive.
Sauvegardes personnelles|Choisissez un dossier privé distinct du dossier partagé de l’entreprise. Créez une archive ZIP. Pour restaurer, sélectionnez l’archive et confirmez. La restauration peut remplacer les données locales ; créez auparavant une nouvelle sauvegarde. Ne partagez pas vos archives personnelles.
Hors connexion|Premium ajoute le catalogue de matériaux, le travail hors ligne, l’absence de publicité et les sauvegardes privées dans Paramètres → Google Drive.
Suppression des rapports|Ne supprimez que les rapports inutiles. Une copie cloud peut subsister. Gérez les accès des collaborateurs dans Google Drive.
Questions fréquentes|En changeant de téléphone, restaurez la sauvegarde personnelle et sélectionnez à nouveau le dossier partagé. En cas de problème de synchronisation, vérifiez Internet et les autorisations. Révoquez les accès des collaborateurs sortants.
Responsabilité|L’application facilite la documentation mais ne remplace pas le jugement professionnel, les normes de construction ni les instructions des fabricants. L’utilisateur est responsable de l’exactitude des données.
Recommandations|Vérifiez les PDF, verrouillez votre téléphone, ne partagez pas vos mots de passe, synchronisez et sauvegardez régulièrement. Conservez les archives personnelles séparément et sauvegardez les données importantes avant de désinstaller.""",
        "es" to """Control de impermeabilización|Elija el informe específico y registre soportes, condiciones, materiales, consumo, espesor seco, resultado y fotos. Compruebe las instrucciones vigentes del fabricante.
Finalidad|Tarkastus Pro permite crear, guardar y compartir informes de inspección de construcción.
Primer inicio e idiomas|Elija el idioma de la interfaz al iniciar por primera vez. El inglés es el predeterminado. Los idiomas disponibles se muestran en los ajustes. El idioma del PDF se elige por separado en cada informe. El texto introducido no se traduce automáticamente. El país de la obra determina el perfil de referencia y el catálogo con independencia del idioma.
Premium · Google Play|Google Drive requiere internet y una suscripción Premium de pago en Google Play. No hace falta una cuenta de Tarkastus.
Bloqueo biométrico|Los dispositivos compatibles permiten protección biométrica.
Pantalla principal|Seleccione el informe de control de impermeabilización. El engranaje abre los ajustes y la sincronización.
Acta de sellado cortafuego|Esta acta documenta la instalación y las mediciones o la inspección y el mantenimiento. Seleccione obra y responsables, cree una entrada por sellado, indique el proyecto y las pruebas de idoneidad, añada fotos antes/después y marcas numeradas en planos. El inspector registra el resultado. El catálogo no acredita el sistema. Las plantillas no copian mediciones reales ni aceptaciones.
Informe de humedad|Seleccione finalidad y método. Añada puntos y mediciones repetidas con escala, profundidad, instrumento y condiciones reales. Compruebe fuente e incertidumbre antes de comparar RH. Los gráficos comparan solo series comparables documentadas; el color del plano no es una aprobación.
Configuración inicial|Introduzca los datos de empresa e inspector, contactos, logotipo, firma, encabezado, pie de página, clientes y obras. Importe logotipo y firma desde archivos. Los campos opcionales vacíos se omiten del PDF. Cada empleado conserva sus ajustes personales.
Clientes y obras|Guarde clientes y obras habituales. Seleccione la obra y adapte sus detalles, por ejemplo el número de vivienda.

Fotos|Tome fotos o elija imágenes de la galería. Compruebe que correspondan a las observaciones. Elimine las innecesarias. Las imágenes elegidas no se duplican en la galería. Puede anotarlas y clasificarlas como antes/después.
PDF y almacenamiento|Compruebe idioma, datos y fotos antes de crear el PDF. El nombre contiene el tipo de informe y los detalles de la obra. Los PDF se guardan en el dispositivo, se abren con lectores habituales y se comparten mediante Android. Los PDF sincronizados son accesibles a los miembros de la carpeta compartida.
Plantillas|Reutilice datos preparados. Revise obra, fechas, idioma y resultados antes de crear un documento nuevo. Las plantillas personales no se sincronizan automáticamente.
Carpeta compartida de Google Drive|Un empleado crea una carpeta y concede permisos de lectura y edición a sus compañeros. No hace falta una aplicación de administrador. Gestione el acceso en Google Drive.
PDF compartidos|Elige una carpeta compartida y abre los PDF aquí. Sube los PDF terminados con la aplicación Google Drive.
Copias personales|Elija una carpeta privada distinta de la carpeta compartida de la empresa. Cree un archivo ZIP. Para restaurar, seleccione el archivo y confirme. La restauración puede sustituir datos locales; cree antes una copia nueva. No comparta archivos personales.
Sin conexión|Premium añade el catálogo de materiales, el trabajo sin conexión ni anuncios y las copias privadas en Ajustes → Google Drive.
Eliminar informes|Elimine solo informes innecesarios. Puede quedar una copia en la nube. Gestione el acceso de empleados en Google Drive.
Preguntas frecuentes|Al cambiar de teléfono, restaure la copia personal y vuelva a seleccionar la carpeta compartida. Si falla la sincronización, compruebe Internet y permisos. Revoque el acceso de empleados que se marchen.
Responsabilidad|La aplicación facilita la documentación, pero no sustituye el criterio profesional, las normas de construcción ni las instrucciones de fabricantes. El usuario responde de la exactitud de los datos.
Recomendaciones|Revise los PDF, bloquee el teléfono, no comparta contraseñas, sincronice y haga copias periódicamente. Guarde las copias personales por separado y proteja los datos importantes antes de desinstalar.""",
        "it" to """Controllo dell’impermeabilizzazione|Selezionare il verbale dedicato e registrare supporti, condizioni, materiali, consumo, spessore secco, esito e foto. Verificare le istruzioni del produttore.
Scopo|Tarkastus Pro consente di creare, conservare e condividere verbali di ispezione edilizia.
Primo avvio e lingue|Scegli la lingua dell’interfaccia al primo avvio. La lingua predefinita è l’inglese. Le lingue disponibili sono indicate nelle impostazioni. La lingua del PDF si sceglie separatamente nel rapporto. Il testo inserito non viene tradotto automaticamente. Il paese del cantiere determina il profilo di riferimento e il catalogo indipendentemente dalla lingua.
Premium · Google Play|Google Drive richiede Internet e un abbonamento Premium a pagamento tramite Google Play. Non serve un account Tarkastus.
Blocco biometrico|I dispositivi compatibili offrono protezione biometrica.
Schermata principale|Seleziona il verbale di controllo dell’impermeabilizzazione. L’ingranaggio apre impostazioni e sincronizzazione.
Verbale di sigillatura antincendio|Il verbale documenta posa e misurazioni oppure controllo e manutenzione. Seleziona cantiere e responsabili, crea una voce per ogni sigillatura, documenta progetto e prove di idoneità, aggiungi foto prima/dopo e marcature numerate sui disegni. L'ispettore registra l'esito. Il catalogo non dimostra l'idoneità del sistema. I modelli non copiano misure effettive né accettazioni.
Rapporto di umidità|Scegli scopo e metodo. Aggiungi punti e misure ripetute con scala, profondità, strumento e condizioni effettivi. Verifica fonte e incertezza prima del confronto RH. I grafici confrontano solo serie documentate comparabili; il colore del piano non è un’approvazione.
Configurazione iniziale|Inserisci dati aziendali e del verificatore, contatti, logo, firma, intestazione, piè di pagina, clienti e cantieri. Importa logo e firma da file. I campi facoltativi vuoti sono omessi dal PDF. Ogni dipendente conserva le proprie impostazioni.
Clienti e cantieri|Salva clienti e cantieri ricorrenti. Seleziona il cantiere e modifica i dettagli, ad esempio il numero di appartamento.

Foto|Scatta foto o scegli immagini dalla galleria. Verifica che corrispondano alle osservazioni. Elimina quelle inutili. Le immagini selezionate non vengono duplicate nella galleria. Puoi annotarle e classificarle come prima/dopo.
PDF e archiviazione|Controlla lingua, dati e foto prima di creare il PDF. Il nome contiene tipo di rapporto e dettagli del cantiere. I PDF sono salvati sul dispositivo, leggibili con normali visualizzatori e condivisibili tramite Android. I PDF sincronizzati sono accessibili ai membri della cartella condivisa.
Modelli|Riutilizza dati già preparati. Controlla cantiere, date, lingua e risultati prima di creare un nuovo documento. I modelli personali non vengono sincronizzati automaticamente.
Cartella Google Drive condivisa|Un dipendente crea una cartella e concede ai colleghi accesso in lettura e modifica. Non serve una app amministratore separata. Gestisci gli accessi in Google Drive.
PDF condivisi|Scegli una cartella condivisa e apri qui i PDF. Carica i PDF definitivi dall’app Google Drive.
Backup personali|Scegli una cartella privata distinta da quella aziendale condivisa. Crea un archivio ZIP. Per ripristinare, seleziona l’archivio e conferma. Il ripristino può sostituire i dati locali; crea prima un nuovo backup. Non condividere gli archivi personali.
Offline|Premium aggiunge il catalogo dei materiali, il lavoro offline e senza annunci e i backup privati in Impostazioni → Google Drive.
Eliminazione rapporti|Elimina solo rapporti non più necessari. Una copia cloud può rimanere. Gestisci gli accessi dei dipendenti in Google Drive.
Domande frequenti|Cambiando telefono, ripristina il backup personale e seleziona nuovamente la cartella condivisa. Se la sincronizzazione non funziona, controlla Internet e autorizzazioni. Revoca l’accesso ai dipendenti che lasciano l’azienda.
Responsabilità|L’app facilita la documentazione ma non sostituisce il giudizio professionale, le norme edilizie o le istruzioni dei produttori. L’utente è responsabile della correttezza dei dati.
Raccomandazioni|Controlla i PDF, blocca il telefono, non condividere password, sincronizza e crea backup regolarmente. Conserva separatamente gli archivi personali e salva i dati importanti prima di disinstallare.""",
        "de" to """Abdichtungsprüfung|Wählen Sie den speziellen Bericht und erfassen Sie Untergründe, Arbeitsbedingungen, Materialien, Verbrauch, Trockenschichtdicke, Ergebnis und Fotos. Prüfen Sie die aktuellen Herstelleranweisungen.
Zweck|Tarkastus Pro dient zum Erstellen, Speichern und Teilen von Prüfberichten im Bauwesen.
Erster Start und Sprachen|Wählen Sie beim ersten Start die Sprache der Benutzeroberfläche. Englisch ist voreingestellt. Verfügbare Sprachen stehen in den Einstellungen. Die PDF-Sprache lässt sich im Bericht separat wählen. Eingegebener Text wird nicht automatisch übersetzt. Das Land der Baustelle bestimmt Referenzprofil und Katalog unabhängig von der Sprache.
Premium · Google Play|Google Drive setzt Internet und ein kostenpflichtiges Premium-Abo über Google Play voraus. Ein Tarkastus-Konto ist nicht nötig.
Biometrische Sperre|Unterstützte Geräte bieten biometrischen Schutz.
Startseite|Wählen Sie das Protokoll zur Abdichtungsprüfung. Das Zahnrad öffnet Einstellungen und Synchronisierung.
Abschottungsprotokoll|Dieses Protokoll dokumentiert Montage und Messungen oder Prüfung und Wartung. Wählen Sie Objekt und Verantwortliche, erfassen Sie jede Abschottung einzeln, dokumentieren Sie Planung und Eignungsnachweise und ergänzen Sie Vorher-/Nachher-Fotos und nummerierte Planmarkierungen. Der Prüfer erfasst das Ergebnis selbst. Der Katalog belegt keine Systemzulassung. Vorlagen übernehmen keine tatsächlichen Messungen oder Freigaben.
Feuchtebericht|Wählen Sie Zweck und Methode. Erfassen Sie Messpunkte und Wiederholungen mit tatsächlicher Skala, Tiefe, Gerät und Bedingungen. Prüfen Sie Quelle und Unsicherheit vor dem RH-Vergleich. Diagramme vergleichen nur dokumentierte vergleichbare Reihen; die Planfarbe ist keine Freigabe.
Ersteinrichtung|Erfassen Sie Firmen- und Prüferdaten, Kontakte, Logo, Unterschrift, Kopf- und Fußzeile, Auftraggeber und Objekte. Importieren Sie Logo und Unterschrift aus Dateien. Leere optionale Felder werden im PDF ausgelassen. Jeder Mitarbeiter behält eigene Einstellungen.
Auftraggeber und Objekte|Speichern Sie wiederkehrende Auftraggeber und Objekte. Wählen Sie das Objekt und passen Sie Details wie die Wohnungsnummer an.

Fotos|Nehmen Sie Fotos auf oder wählen Sie Bilder aus der Galerie. Prüfen Sie die Zuordnung zu den Feststellungen. Entfernen Sie unnötige Bilder. Ausgewählte Bilder werden in der Galerie nicht dupliziert. Fotos lassen sich markieren und als Vorher/Nachher einordnen.
PDF und Speicherung|Prüfen Sie Sprache, Daten und Fotos vor der PDF-Erstellung. Der Dateiname enthält Berichtsart und Objektdetails. PDFs werden auf dem Gerät gespeichert, lassen sich mit üblichen PDF-Programmen öffnen und über Android teilen. Synchronisierte PDFs sind für Mitglieder des freigegebenen Ordners zugänglich.
Vorlagen|Verwenden Sie vorbereitete Daten erneut. Prüfen Sie Objekt, Termine, Sprache und Ergebnisse vor dem Erstellen eines neuen Dokuments. Persönliche Vorlagen werden nicht automatisch synchronisiert.
Freigegebener Google-Drive-Ordner|Ein Mitarbeiter erstellt einen Ordner und gewährt Kollegen Lese- und Schreibrechte. Eine separate Administrator-App ist nicht erforderlich. Verwalten Sie Zugriffe in Google Drive.
Geteilte PDFs|Wählen Sie einen freigegebenen Ordner und öffnen Sie hier PDFs. Laden Sie fertige PDFs in der Google Drive App hoch.
Persönliche Sicherungen|Wählen Sie einen privaten Ordner außerhalb des freigegebenen Firmenordners. Erstellen Sie ein ZIP-Archiv. Wählen Sie zur Wiederherstellung das Archiv und bestätigen Sie. Die Wiederherstellung kann lokale Daten ersetzen; erstellen Sie vorher eine neue Sicherung. Teilen Sie persönliche Archive nicht.
Offline-Arbeit|Premium bietet den Materialkatalog, Arbeit offline und ohne Werbung sowie private Sicherungen unter Einstellungen → Google Drive.
Berichte löschen|Löschen Sie nur nicht mehr benötigte Berichte. Eine Cloud-Kopie kann bestehen bleiben. Verwalten Sie Mitarbeiterzugriffe in Google Drive.
Häufige Fragen|Stellen Sie beim Telefonwechsel die persönliche Sicherung wieder her und wählen Sie den freigegebenen Ordner erneut. Prüfen Sie bei Synchronisierungsproblemen Internet und Berechtigungen. Entziehen Sie ausgeschiedenen Mitarbeitern den Zugriff.
Verantwortung|Die App unterstützt die Dokumentation, ersetzt aber weder fachliche Beurteilung noch Bauvorschriften oder Herstelleranweisungen. Der Nutzer ist für die Richtigkeit der Daten verantwortlich.
Empfehlungen|Prüfen Sie PDFs, sperren Sie das Telefon, teilen Sie keine Passwörter und synchronisieren und sichern Sie regelmäßig. Bewahren Sie persönliche Archive getrennt auf und sichern Sie wichtige Daten vor der Deinstallation.""",
        "pl" to """Kontrola hydroizolacji|Wybierz specjalny protokół i zapisz podłoża, warunki pracy, materiały, zużycie, grubość suchej warstwy, wynik i zdjęcia. Sprawdź aktualne instrukcje producenta.
Przeznaczenie|Tarkastus Pro umożliwia tworzenie, przechowywanie i udostępnianie protokołów kontroli budowlanych.
Pierwsze uruchomienie i języki|Wybierz język interfejsu przy pierwszym uruchomieniu. Domyślny jest angielski. Dostępne języki są wymienione w ustawieniach. Język PDF można wybrać osobno w raporcie. Wprowadzony tekst nie jest automatycznie tłumaczony. Kraj budowy określa profil odniesienia i katalog niezależnie od języka.
Premium · Google Play|Google Drive wymaga internetu i płatnej subskrypcji Premium w Google Play. Konto Tarkastus nie jest potrzebne.
Blokada biometryczna|Obsługiwane urządzenia oferują ochronę biometryczną.
Ekran główny|Wybierz protokół kontroli hydroizolacji. Ikona koła zębatego otwiera ustawienia i synchronizację.
Protokół uszczelnień przeciwpożarowych|Ten protokół dokumentuje montaż i pomiary lub kontrolę i konserwację. Wybierz obiekt i odpowiedzialnych, utwórz wpis dla każdego uszczelnienia, udokumentuj projekt i dowody przydatności, dodaj zdjęcia przed/po i numerowane oznaczenia na planach. Inspektor sam wpisuje wynik. Katalog nie potwierdza przydatności systemu. Szablony nie kopiują rzeczywistych pomiarów ani akceptacji.
Raport wilgotności|Wybierz cel i metodę. Dodaj punkty i powtórne pomiary z rzeczywistą skalą, głębokością, przyrządem i warunkami. Przed porównaniem RH sprawdź źródło i niepewność. Wykresy porównują tylko udokumentowane porównywalne serie; kolor na planie nie oznacza zatwierdzenia.
Konfiguracja początkowa|Wprowadź dane firmy i kontrolera, kontakty, logo, podpis, nagłówek, stopkę, klientów i obiekty. Wczytaj logo i podpis z plików. Puste pola opcjonalne są pomijane w PDF. Każdy pracownik zachowuje własne ustawienia.
Klienci i obiekty|Zapisz stałych klientów i obiekty. Wybierz obiekt i dostosuj szczegóły, np. numer mieszkania.

Zdjęcia|Zrób zdjęcie lub wybierz obrazy z galerii. Sprawdź ich zgodność z uwagami. Usuń zbędne zdjęcia. Wybrane obrazy nie są powielane w galerii. Można dodawać adnotacje i klasyfikować zdjęcia jako przed/po.
PDF i przechowywanie|Sprawdź język, dane i zdjęcia przed utworzeniem PDF. Nazwa pliku zawiera typ raportu i szczegóły obiektu. PDF są zapisywane na urządzeniu, otwierane w zwykłych czytnikach i udostępniane przez Androida. Zsynchronizowane PDF są dostępne dla użytkowników wspólnego folderu.
Szablony|Wykorzystuj ponownie przygotowane dane. Sprawdź obiekt, daty, język i wyniki przed utworzeniem dokumentu. Szablony osobiste nie są automatycznie synchronizowane.
Wspólny folder Dysku Google|Jeden pracownik tworzy folder i przyznaje współpracownikom prawa odczytu i edycji. Osobna aplikacja administratora nie jest potrzebna. Zarządzaj dostępem na Dysku Google.
Udostępnione PDF-y|Wybierz udostępniony folder i otwieraj tutaj PDF-y. Przesyłaj gotowe PDF-y za pomocą aplikacji Dysk Google.
Osobiste kopie zapasowe|Wybierz prywatny folder poza wspólnym folderem firmy. Utwórz archiwum ZIP. Aby przywrócić dane, wybierz archiwum i potwierdź. Przywracanie może zastąpić dane lokalne; wcześniej utwórz nową kopię. Nie udostępniaj osobistych archiwów.
Praca offline|Premium dodaje katalog materiałów, pracę bez internetu i reklam oraz prywatne kopie w sekcji Ustawienia → Google Drive.
Usuwanie raportów|Usuwaj tylko zbędne raporty. Kopia w chmurze może pozostać. Zarządzaj dostępem pracowników na Dysku Google.
Częste pytania|Przy zmianie telefonu przywróć osobistą kopię i ponownie wybierz wspólny folder. Przy problemach z synchronizacją sprawdź Internet i uprawnienia. Odbierz dostęp odchodzącym pracownikom.
Odpowiedzialność|Aplikacja wspomaga dokumentację, ale nie zastępuje oceny specjalisty, przepisów budowlanych ani instrukcji producentów. Użytkownik odpowiada za poprawność danych.
Zalecenia|Sprawdzaj PDF, blokuj telefon, nie udostępniaj haseł, regularnie synchronizuj i twórz kopie. Przechowuj osobiste archiwa oddzielnie i zabezpiecz ważne dane przed odinstalowaniem."""
    )
}

private val proCatalogCountryNotes = mapOf(
    "en" to "If you haven’t selected the construction site’s country, you can only enter materials manually in new reports, even with an active Premium trial. To use a catalog where available, select the site’s actual country in {path}, then create a new report. Existing reports keep their original country setting.",
    "fi" to "Jos et ole valinnut rakennuskohteen maata, materiaalit voi syöttää uusiin raportteihin vain käsin, vaikka Premium-kokeilujakso olisi käynnissä. Jos maalle on saatavilla tuoteluettelo, valitse kohteen todellinen maa kohdassa {path} ja luo uusi raportti. Aiemmin luotujen raporttien maa-asetus ei muutu.",
    "sv" to "Om du inte har valt byggobjektets land kan du bara ange material manuellt i nya rapporter, även under en aktiv provperiod för Premium. Om det finns en katalog för landet väljer du objektets faktiska land under {path} och skapar en ny rapport. Befintliga rapporter behåller sin ursprungliga landsinställning.",
    "nb" to "Hvis du ikke har valgt landet der byggeprosjektet ligger, kan du bare legge inn materialer manuelt i nye rapporter, også under en aktiv prøveperiode for Premium. Hvis det finnes en katalog for landet, velger du byggeprosjektets faktiske land under {path} og oppretter en ny rapport. Eksisterende rapporter beholder den opprinnelige landinnstillingen.",
    "da" to "Hvis du ikke har valgt landet for byggeprojektet, kan du kun indtaste materialer manuelt i nye rapporter, også under en aktiv prøveperiode med Premium. Hvis der findes et katalog for landet, skal du vælge projektets faktiske land under {path} og oprette en ny rapport. Eksisterende rapporter beholder deres oprindelige landeindstilling.",
    "et" to "Kui ehitusobjekti riik on valimata, saab uutesse aruannetesse materjale lisada ainult käsitsi, ka aktiivse Premiumi prooviperioodi ajal. Kui riigi jaoks on kataloog olemas, vali objekti tegelik riik menüüs {path} ja loo uus aruanne. Olemasolevate aruannete riigiseadistus ei muutu.",
    "lv" to "Ja būvobjekta valsts nav izvēlēta, jaunos pārskatos materiālus var ievadīt tikai manuāli arī aktīva Premium izmēģinājuma perioda laikā. Ja attiecīgajai valstij ir pieejams katalogs, sadaļā {path} izvēlieties objekta faktisko valsti un izveidojiet jaunu pārskatu. Esošajos pārskatos valsts iestatījums nemainās.",
    "lt" to "Jei statybos objekto šalis nepasirinkta, naujose ataskaitose medžiagas galima įvesti tik rankiniu būdu, net jei galioja bandomasis „Premium“ laikotarpis. Jei tos šalies katalogas pasiekiamas, skiltyje {path} pasirinkite faktinę objekto šalį ir sukurkite naują ataskaitą. Esamų ataskaitų šalies nustatymas nesikeičia.",
    "ru" to "Если страна строительного объекта не выбрана, в новых отчётах материалы можно вводить только вручную, даже во время пробного Premium. Если для страны есть каталог, выберите фактическую страну объекта в разделе «{path}» и создайте новый отчёт. В уже созданных отчётах настройка страны не изменится.",
    "fr" to "Si le pays du chantier n’est pas sélectionné, la saisie des matériaux dans les nouveaux rapports se fait uniquement à la main, même pendant un essai Premium actif. Si un catalogue existe pour ce pays, sélectionnez le pays réel du chantier dans {path}, puis créez un nouveau rapport. Les rapports existants conservent leur réglage de pays d’origine.",
    "es" to "Si no has seleccionado el país de la obra, solo puedes introducir los materiales manualmente en los informes nuevos, incluso durante una prueba de Premium activa. Si hay un catálogo para ese país, selecciona el país real de la obra en {path} y crea un informe nuevo. Los informes existentes conservan su configuración de país original.",
    "it" to "Se non hai selezionato il paese del cantiere, nei nuovi rapporti puoi inserire i materiali solo manualmente, anche durante un periodo di prova Premium attivo. Se è disponibile un catalogo per quel paese, seleziona il paese effettivo del cantiere in {path} e crea un nuovo rapporto. I rapporti esistenti conservano l’impostazione originale del paese.",
    "de" to "Wenn kein Land für das Bauobjekt ausgewählt wurde, lassen sich Materialien in neuen Berichten nur manuell eingeben, auch während eines laufenden Premium-Testzeitraums. Ist für das Land ein Katalog verfügbar, wähle unter {path} das tatsächliche Land des Bauobjekts und erstelle einen neuen Bericht. Bestehende Berichte behalten ihre ursprüngliche Ländereinstellung.",
    "pl" to "Jeśli nie wybrano kraju obiektu budowlanego, w nowych protokołach materiały można wprowadzać tylko ręcznie, również podczas aktywnego okresu próbnego Premium. Jeśli dla danego kraju jest dostępny katalog, wybierz rzeczywisty kraj obiektu w sekcji {path} i utwórz nowy protokół. Ustawienie kraju w istniejących protokołach pozostaje bez zmian.",
    "pt" to "Se não tiver selecionado o país da obra, só pode introduzir materiais manualmente nos novos relatórios, mesmo durante um período experimental Premium ativo. Se existir um catálogo para esse país, selecione o país onde a obra decorre em {path} e crie um novo relatório. Os relatórios existentes mantêm a definição de país original.",
    "cs" to "Pokud není vybrána země stavby, lze v nových protokolech zadávat materiály pouze ručně, a to i během aktivního zkušebního období Premium. Pokud je pro danou zemi dostupný katalog, vyberte v nabídce {path} skutečnou zemi stavby a vytvořte nový protokol. Nastavení země se v existujících protokolech nezmění.",
    "ro" to "Dacă nu ați selectat țara în care se află șantierul, materialele pot fi introduse doar manual în rapoartele noi, chiar și în perioada de încercare Premium activă. Dacă există un catalog pentru acea țară, selectați țara reală a șantierului în {path}, apoi creați un raport nou. Rapoartele existente păstrează setarea inițială a țării.",
    "hu" to "Ha nincs kiválasztva az építkezés országa, az új jegyzőkönyvekbe az anyagok csak kézzel vihetők be, még aktív Premium próbaidőszak alatt is. Ha az országhoz elérhető katalógus, válaszd ki az építkezés tényleges országát a {path} menüpontban, majd hozz létre új jegyzőkönyvet. A meglévő jegyzőkönyvek országbeállítása nem változik.",
    "el" to "Αν δεν έχετε επιλέξει τη χώρα του εργοταξίου, μπορείτε να καταχωρίζετε υλικά μόνο χειροκίνητα στις νέες εκθέσεις, ακόμη και κατά τη διάρκεια ενεργής δοκιμής Premium. Αν υπάρχει κατάλογος για τη συγκεκριμένη χώρα, επιλέξτε τη χώρα όπου βρίσκεται το εργοτάξιο στο μενού {path} και δημιουργήστε νέα έκθεση. Οι υπάρχουσες εκθέσεις διατηρούν την αρχική ρύθμιση χώρας.",
    "sk" to "Ak nie je vybratá krajina stavby, v nových protokoloch možno materiály zadávať len ručne, a to aj počas aktívneho skúšobného obdobia Premium. Ak je pre danú krajinu dostupný katalóg, vyberte skutočnú krajinu stavby v ponuke {path} a vytvorte nový protokol. Nastavenie krajiny v existujúcich protokoloch sa nezmení.",
    "bg" to "Ако не е избрана държавата на строителния обект, в новите протоколи материалите могат да се въвеждат само ръчно, дори при активен пробен период на Premium. Ако за тази държава има каталог, изберете действителната държава на обекта в {path} и създайте нов протокол. Настройката за държава в съществуващите протоколи не се променя.",
    "hr" to "Ako nije odabrana država u kojoj se nalazi gradilište, u nova izvješća materijale je moguće unositi samo ručno, čak i tijekom aktivnog probnog razdoblja za Premium. Ako za tu državu postoji katalog, odaberite stvarnu državu gradilišta u izborniku {path} i izradite novo izvješće. Postavka države u postojećim izvješćima ostaje nepromijenjena.",
    "sl" to "Če država gradbišča ni izbrana, lahko v nova poročila materiale vnašate samo ročno, tudi med aktivnim preskusnim obdobjem Premium. Če je za državo na voljo katalog, v meniju {path} izberite državo, v kateri je gradbišče, in ustvarite novo poročilo. Nastavitev države v obstoječih poročilih se ne spremeni.",
    "uk" to "Якщо країну будівельного об’єкта не вибрано, у нових звітах матеріали можна вводити лише вручну, навіть під час активного пробного періоду Premium. Якщо для країни є каталог, виберіть фактичну країну об’єкта в розділі «{path}» і створіть новий звіт. Налаштування країни в наявних звітах не зміниться.",
    "is" to "Ef land byggingarstaðarins hefur ekki verið valið er aðeins hægt að færa efni inn handvirkt í nýjar skýrslur, jafnvel á virku prufutímabili Premium. Ef vörulisti er í boði fyrir landið skaltu velja landið þar sem byggingarstaðurinn er í {path} og búa til nýja skýrslu. Fyrri skýrslur halda óbreyttri landsstillingu.",
)
