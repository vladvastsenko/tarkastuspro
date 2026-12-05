package fi.vladi.valvontapoytakirja

/** Staged first-launch, guide captions and local material warnings. */
internal data class PendingGuideAndCatalogLabels(
    val reminder:GuideReminderLabels,
    val fullGuide:String,
    val quickGuide:String,
    val foilAdhesive:String,
    val materialReview:String
)
internal val pendingGuideAndCatalogLabels=mapOf(
    "nl" to PendingGuideAndCatalogLabels(GuideReminderLabels("Lees de gebruikershandleiding","Neem de tijd om de functies van de app te leren kennen en de instellingen aan uw werkwijze aan te passen.","Gebruikershandleiding openen","Niet meer tonen","Doorgaan","De link kon niet worden geopend. Open de link in uw browser."),"Volledige gebruikershandleiding","Snelstartgids","Lijm voor afdichtingsfolie","De geregistreerde materialen vallen buiten de gedocumenteerde opties of vereisen aanvullende gegevens. Controleer de combinatie aan de hand van de verwerkingsvoorschriften."),
    "pt" to PendingGuideAndCatalogLabels(GuideReminderLabels("Leia o manual do utilizador","Leia atentamente as instruções. É necessário algum tempo para conhecer as funcionalidades da aplicação e configurar as definições de acordo com as suas necessidades.","Abrir manual do utilizador","Não mostrar novamente","Continuar","Não foi possível abrir a ligação. Abra-a no navegador."),"Manual completo do utilizador","Guia rápido","Cola de montagem da membrana","Os materiais registados não estão entre as opções documentadas ou precisam de mais informações. Verifique a combinação nas instruções de instalação."),
    "cs" to PendingGuideAndCatalogLabels(GuideReminderLabels("Přečtěte si uživatelskou příručku","Pečlivě si přečtěte pokyny. Seznámení s funkcemi aplikace a přizpůsobení nastavení vašim potřebám vyžaduje určitý čas.","Otevřít uživatelskou příručku","Znovu nezobrazovat","Pokračovat","Odkaz se nepodařilo otevřít. Otevřete jej v prohlížeči."),"Úplná uživatelská příručka","Stručný návod","Montážní lepidlo pro hydroizolační fólii","Zaznamenané materiály nejsou mezi dokumentovanými možnostmi nebo vyžadují další údaje. Ověřte kombinaci podle montážního návodu."),
    "ro" to PendingGuideAndCatalogLabels(GuideReminderLabels("Citiți ghidul utilizatorului","Citiți cu atenție instrucțiunile. Este nevoie de timp pentru a vă familiariza cu funcțiile aplicației și a adapta setările nevoilor dumneavoastră.","Deschideți ghidul utilizatorului","Nu mai afișați","Continuați","Linkul nu a putut fi deschis. Deschideți-l în browser."),"Ghidul complet al utilizatorului","Ghid rapid","Adeziv de montaj pentru membrană","Materialele înregistrate nu fac parte din opțiunile documentate sau necesită date suplimentare. Verificați combinația conform instrucțiunilor de montaj."),
    "hu" to PendingGuideAndCatalogLabels(GuideReminderLabels("Olvassa el a használati útmutatót","Kérjük, figyelmesen olvassa el az útmutatót. Az alkalmazás funkcióinak megismerése és a beállítások testreszabása időt igényel.","Használati útmutató megnyitása","Ne jelenjen meg újra","Folytatás","A hivatkozás nem nyitható meg. Nyissa meg a böngészőben."),"Teljes használati útmutató","Rövid útmutató","Vízszigetelő fólia szerelőragasztója","A rögzített anyagok nem szerepelnek a dokumentált lehetőségek között, vagy további adatok szükségesek. Ellenőrizze a kombinációt a szerelési útmutató szerint."),
    "el" to PendingGuideAndCatalogLabels(GuideReminderLabels("Διαβάστε τον οδηγό χρήσης","Διαβάστε προσεκτικά τις οδηγίες. Χρειάζεται χρόνος για να γνωρίσετε τις λειτουργίες της εφαρμογής και να προσαρμόσετε τις ρυθμίσεις στις ανάγκες σας.","Άνοιγμα οδηγού χρήσης","Να μην εμφανιστεί ξανά","Συνέχεια","Δεν ήταν δυνατό το άνοιγμα του συνδέσμου. Ανοίξτε τον στο πρόγραμμα περιήγησης."),"Πλήρης οδηγός χρήσης","Σύντομος οδηγός","Κόλλα τοποθέτησης στεγανωτικής μεμβράνης","Τα καταγεγραμμένα υλικά δεν περιλαμβάνονται στις τεκμηριωμένες επιλογές ή απαιτούν πρόσθετα στοιχεία. Ελέγξτε τον συνδυασμό με βάση τις οδηγίες εγκατάστασης."),
    "sk" to PendingGuideAndCatalogLabels(GuideReminderLabels("Prečítajte si používateľskú príručku","Pozorne si prečítajte pokyny. Oboznámenie sa s funkciami aplikácie a prispôsobenie nastavení vašim potrebám si vyžaduje určitý čas.","Otvoriť používateľskú príručku","Viac nezobrazovať","Pokračovať","Odkaz sa nepodarilo otvoriť. Otvorte ho v prehliadači."),"Úplná používateľská príručka","Stručný návod","Montážne lepidlo na hydroizolačnú fóliu","Zaznamenané materiály nie sú medzi dokumentovanými možnosťami alebo vyžadujú ďalšie údaje. Overte kombináciu podľa montážneho návodu."),
    "bg" to PendingGuideAndCatalogLabels(GuideReminderLabels("Прочетете ръководството за потребителя","Прочетете внимателно инструкциите. Необходимо е време, за да се запознаете с функциите на приложението и да настроите приложението според нуждите си.","Отваряне на ръководството","Не показвай отново","Продължаване","Връзката не можа да се отвори. Отворете я в браузъра."),"Пълно ръководство за потребителя","Кратко ръководство","Монтажно лепило за хидроизолационна мембрана","Записаните материали не са сред документираните варианти или изискват допълнителни данни. Проверете комбинацията според инструкциите за монтаж."),
    "hr" to PendingGuideAndCatalogLabels(GuideReminderLabels("Pročitajte korisnički priručnik","Pažljivo pročitajte upute. Potrebno je neko vrijeme za upoznavanje funkcija aplikacije i prilagodbu postavki vašim potrebama.","Otvori korisnički priručnik","Ne prikazuj ponovno","Nastavi","Poveznicu nije moguće otvoriti. Otvorite je u pregledniku."),"Potpuni korisnički priručnik","Kratke upute","Montažno ljepilo za hidroizolacijsku membranu","Zabilježeni materijali nisu među dokumentiranim opcijama ili zahtijevaju dodatne podatke. Provjerite kombinaciju prema uputama za ugradnju."),
    "sl" to PendingGuideAndCatalogLabels(GuideReminderLabels("Preberite uporabniški priročnik","Pozorno preberite navodila. Za seznanitev s funkcijami aplikacije in prilagoditev nastavitev vašim potrebam je potreben čas.","Odpri uporabniški priročnik","Ne prikaži več","Nadaljuj","Povezave ni bilo mogoče odpreti. Odprite jo v brskalniku."),"Celoten uporabniški priročnik","Kratka navodila","Montažno lepilo za hidroizolacijsko membrano","Zabeleženi materiali niso med dokumentiranimi možnostmi ali zahtevajo dodatne podatke. Preverite kombinacijo po navodilih za vgradnjo."),
    "uk" to PendingGuideAndCatalogLabels(GuideReminderLabels("Прочитайте посібник користувача","Уважно ознайомтеся з інструкціями. Потрібен час, щоб вивчити функції застосунку й налаштувати його відповідно до ваших потреб.","Відкрити посібник користувача","Більше не показувати","Продовжити","Не вдалося відкрити посилання. Відкрийте його в браузері."),"Повний посібник користувача","Коротка інструкція","Монтажний клей для гідроізоляційної мембрани","Записані матеріали не входять до документованих варіантів або потребують додаткових даних. Перевірте поєднання за інструкцією з монтажу."),
    "is" to PendingGuideAndCatalogLabels(GuideReminderLabels("Lestu notendahandbókina","Lestu leiðbeiningarnar vandlega. Það tekur nokkurn tíma að kynnast eiginleikum forritsins og laga stillingarnar að þínum þörfum.","Opna notendahandbók","Ekki sýna aftur","Halda áfram","Ekki tókst að opna tengilinn. Opnaðu hann í vafranum."),"Ítarleg notendahandbók","Stuttar leiðbeiningar","Lím til uppsetningar vatnsþéttihimnu","Skráð efni eru utan skjalfestra valkosta eða þarfnast frekari upplýsinga. Athugaðu samsetninguna samkvæmt uppsetningarleiðbeiningunum.")
)

/** Draft offline guide; verify current feature descriptions before promotion. */
internal val pendingPortugueseUserGuide="""Inspeção da impermeabilização|Selecione o relatório específico de impermeabilização no menu de novo relatório. Registe os suportes, condições de trabalho, materiais, consumo, espessura da película seca, resultado e fotografias. Consulte as instruções atuais do fabricante.
Finalidade|O Tarkastus Pro permite criar, guardar e partilhar relatórios de inspeção de obras.
Primeira utilização e idiomas|Selecione o idioma da interface na primeira utilização. O inglês é o idioma predefinido. Consulte a lista de idiomas disponíveis nas definições. Por predefinição, o PDF utiliza o idioma da aplicação, mas pode alterar o idioma do relatório no formulário. O texto introduzido pelo utilizador não é traduzido automaticamente. O país da obra é independente dos idiomas e determina os perfis de referência e os catálogos aplicáveis.
Início de sessão|Para trabalhar localmente, pode continuar como convidado, registar-se por e-mail ou iniciar sessão com Google. Siga os pedidos de verificação do endereço de e-mail apresentados pela aplicação. A sincronização na nuvem requer uma conta autenticada e as permissões aplicáveis.
Palavra-passe e segurança|Use o ícone do olho para mostrar ou ocultar a palavra-passe. Pode recuperar uma palavra-passe esquecida por e-mail. Os dispositivos compatíveis permitem proteção biométrica opcional. A aplicação destina-se a uma pessoa por telefone pessoal. Terminar sessão não elimina relatórios, fotografias ou definições locais.
Ecrã inicial|Selecione o tipo de relatório pretendido. O ícone de engrenagem abre as definições e a sincronização.
Relatório de selagens corta-fogo|Registe a instalação e medições ou a inspeção e manutenção das selagens. Selecione a obra e os responsáveis, crie uma entrada por selagem, documente o projeto e a respetiva prova, adicione fotografias antes/depois e plantas numeradas. Registe a conclusão do inspetor. O catálogo não comprova a aprovação do sistema. Os modelos não copiam medições efetivas nem aprovações.
Relatório de humidade|Selecione a finalidade do relatório e o método de medição. Adicione pontos e medições repetidas com a escala, profundidade, aparelho e condições reais. Verifique a fonte e a incerteza antes de avaliar limites de HR. Os gráficos comparam apenas séries comparáveis documentadas. A cor na planta não representa aprovação.
Configuração inicial|Introduza os dados da empresa e do inspetor, contactos, logótipo, assinatura, cabeçalho, rodapé, clientes habituais e obras. Importe o logótipo e a assinatura de ficheiros. Os campos opcionais vazios são omitidos dos PDFs. Cada colaborador mantém as suas definições pessoais.
Clientes e obras|Guarde clientes e obras habituais para os reutilizar. Selecione a obra ao criar o relatório e altere os dados específicos, como o número de apartamento, quando necessário.
Fotografias|Utilize a opção de tirar fotografia ou de escolher fotografias da galeria. Confirme se correspondem à obra e às observações. Remova fotografias indesejadas do relatório. As fotografias da galeria não são duplicadas na própria galeria.
PDF e armazenamento|Verifique idioma, dados e fotografias antes de gerar o PDF. O nome do ficheiro inclui o tipo de relatório e a identificação específica, por exemplo valvontapoytakirja_B44.pdf. Os PDFs são guardados no dispositivo, abrem em leitores comuns e podem ser partilhados através do Android. Os PDFs de trabalho sincronizados estão acessíveis aos membros da pasta partilhada.
Modelos|Os modelos permitem reutilizar dados preparados. Verifique obra, datas, materiais, idioma e resultados antes de criar um novo relatório. Os modelos pessoais não são partilhados automaticamente.
Pasta partilhada do Google Drive|Um colaborador cria uma pasta no Google Drive e concede acesso de leitura e edição aos colegas. Cada pessoa instala a aplicação, inicia sessão e seleciona a pasta nas definições de sincronização. Não é necessária uma aplicação administrativa separada. A gestão do acesso é feita no Google Drive.
Sincronização|A pasta partilhada permite sincronizar clientes, obras, relatórios de trabalho, fotografias associadas e PDFs. As definições pessoais, assinaturas e modelos não são sincronizados separadamente. Ligue-se à Internet, verifique a pasta e inicie a sincronização. Sincronize antes e depois do trabalho partilhado. As versões em conflito são conservadas para reduzir a perda de dados. A sincronização não substitui uma cópia de segurança.
Cópias de segurança privadas|Escolha uma pasta privada separada da pasta partilhada da empresa. Crie uma cópia ZIP na secção de cópias de segurança. Para restaurar, selecione um arquivo e confirme. O restauro pode substituir dados locais; crie primeiro uma nova cópia de segurança. Não guarde cópias privadas na pasta partilhada.
Utilização offline|Crie e edite relatórios locais sem ligação permanente à Internet. O registo, início de sessão, recuperação da palavra-passe e sincronização requerem Internet. Sincronize quando a ligação regressar.
Eliminação de relatórios|Utilize a opção de eliminar apenas depois de confirmar que o documento já não é necessário. Eliminar um ficheiro local não implica necessariamente eliminar a cópia na nuvem. Controle o acesso dos colaboradores através do Google Drive.
Perguntas frequentes|O registo é opcional para trabalho local. Consulte as opções da subscrição na aplicação para as funcionalidades Premium. O idioma do PDF pode ser diferente do idioma da interface. O texto introduzido não é traduzido. Os PDFs abrem sem a aplicação. A assinatura incluída num PDF partilhado é visível aos destinatários. Terminar sessão mantém os dados locais. Ao mudar de telefone, restaure uma cópia privada e selecione novamente a pasta partilhada. Se houver problemas de sincronização, verifique a Internet e as permissões. Revogue o acesso ao Drive de colaboradores que saiam da equipa.
Responsabilidade|A aplicação documenta o trabalho, mas não substitui o juízo profissional, as normas de construção nem as instruções dos fabricantes. O utilizador é responsável pela exatidão das informações e conclusões registadas.
Recomendações|Verifique o idioma e os dados do PDF; bloqueie o telefone; não partilhe palavras-passe; sincronize regularmente e crie cópias de segurança privadas; mantenha as cópias fora da pasta partilhada; guarde os dados necessários antes de desinstalar a aplicação."""

internal val pendingCzechUserGuide="""Kontrola hydroizolace|Zvolte protokol kontroly hydroizolace. Zaznamenejte podklady, podmínky, materiály, spotřebu, tloušťku suché vrstvy, výsledek a fotografie. Ověřte aktuální pokyny výrobce.
Účel|Tarkastus Pro slouží k vytváření, ukládání a sdílení stavebních kontrolních protokolů.
První spuštění a jazyky|Vyberte jazyk rozhraní. Výchozí je angličtina. Jazyk PDF lze změnit nezávisle na rozhraní. Vlastní text se nepřekládá. Země stavby určuje referenční profil a katalogy nezávisle na jazyku.
Přihlášení|Pro místní práci pokračujte jako host nebo se přihlaste e-mailem či přes Google. Postupujte podle výzev k ověření e-mailu. Cloudová synchronizace vyžaduje účet a příslušná oprávnění.
Heslo a zabezpečení|Ikonou oka zobrazíte heslo. Zapomenuté heslo obnovíte e-mailem. Podporovaná zařízení umožňují biometrickou ochranu. Odhlášení nemaže místní data.
Úvodní obrazovka|Vyberte typ protokolu. Ozubené kolo otevře nastavení a synchronizaci.
Požární ucpávky|Zvolte montáž nebo kontrolu a údržbu. Pro každý prostup zaznamenejte projekt, doklady, skutečné údaje, fotografie před a po a očíslovaný plán. Výsledek určuje kontrolující osoba; katalog nenahrazuje doklad o požární odolnosti. Šablony nepřenášejí měření a schválení.
Vlhkost|Vyberte účel a metodu. U bodů a opakovaných měření zaznamenejte stupnici, hloubku, přístroj a podmínky. Před porovnáním RH ověřte zdroj a nejistotu. Grafy porovnávají jen srovnatelné série; barva v plánu neznamená schválení.
Počáteční nastavení|Vyplňte údaje firmy a kontrolující osoby, kontakty, logo, podpis, záhlaví, zápatí, zákazníky a stavby. Logo a podpis lze načíst ze souboru. Prázdná volitelná pole se v PDF nezobrazují.
Objednatelé a stavby|Uložte pravidelné objednatele a stavby. Při tvorbě protokolu vyberte stavbu a upravte například číslo bytu.
Fotografie|Použijte fotoaparát nebo galerii. Ověřte vztah snímků ke stavbě a zjištěním. Nepotřebné fotografie odeberte z protokolu.
PDF a ukládání|Před exportem ověřte jazyk, údaje a fotografie. Název souboru obsahuje typ protokolu a upřesnění stavby. PDF lze otevřít a sdílet běžnými prostředky Androidu; synchronizované pracovní PDF vidí členové sdílené složky.
Šablony|Znovu použijte připravené údaje. Před uložením ověřte stavbu, data, materiály, jazyk a výsledek. Osobní šablony se automaticky nesdílejí.
Sdílená složka Google Drive|Vlastník vytvoří složku a udělí kolegům právo čtení a úprav. Každý se přihlásí a vybere složku v nastavení synchronizace. Přístup spravujte v Google Drive.
Synchronizace|Sdílená složka slouží k synchronizaci objednatelů, staveb, pracovních protokolů, fotografií a PDF. Osobní nastavení a podpisy se samostatně nesynchronizují. Ověřte připojení a složku. Konfliktní verze se uchovávají. Synchronizace nenahrazuje zálohu.
Soukromé zálohy|Zvolte soukromou složku oddělenou od firemní. Vytvořte ZIP. Obnova může nahradit místní data; nejprve vytvořte čerstvou zálohu.
Práce offline|Místní protokoly lze vytvářet bez trvalého připojení. Registrace, přihlášení, obnova hesla a synchronizace vyžadují internet.
Mazání protokolů|Před smazáním ověřte, že dokument již nepotřebujete. Smazání místního souboru nemusí smazat cloudovou kopii. Přístup kolegů spravujte v Google Drive.
Časté dotazy|Pro místní práci není účet povinný. Funkce Premium ověřte v aplikaci. PDF lze otevřít bez aplikace; sdílený podpis je viditelný příjemcům. Při výměně telefonu obnovte soukromou zálohu a znovu vyberte sdílenou složku.
Odpovědnost|Aplikace dokumentuje práci, nenahrazuje odborný úsudek, předpisy ani pokyny výrobců. Za správnost údajů odpovídá uživatel.
Doporučení|Kontrolujte PDF, zamykejte telefon, nesdílejte hesla, pravidelně zálohujte mimo sdílenou složku a před odinstalací uložte potřebná data."""

internal val pendingRomanianUserGuide="""Inspecția hidroizolației|Alegeți raportul dedicat. Înregistrați suporturile, condițiile, materialele, consumul, grosimea peliculei uscate, rezultatul și fotografiile. Verificați instrucțiunile actuale ale producătorului.
Scop|Tarkastus Pro creează, stochează și distribuie rapoarte de inspecție în construcții.
Prima utilizare și limbile|Alegeți limba interfeței; implicit este engleza. Limba PDF poate fi schimbată separat. Textul introdus nu este tradus automat. Țara șantierului determină profilul de referință și cataloagele, independent de limbă.
Autentificare|Lucrați local ca vizitator sau autentificați-vă prin e-mail ori Google. Urmați solicitările de verificare a adresei. Sincronizarea în cloud necesită cont și permisiuni aplicabile.
Parolă și securitate|Folosiți pictograma ochiului pentru afișarea parolei. Resetați parola prin e-mail. Dispozitivele compatibile permit protecție biometrică. Deconectarea nu șterge datele locale.
Ecran principal|Selectați tipul raportului. Pictograma roată dințată deschide setările și sincronizarea.
Etanșări antifoc|Alegeți montajul sau inspecția și întreținerea. Documentați fiecare străpungere, proiectul, dovezile, măsurătorile, fotografiile înainte și după și planurile numerotate. Inspectorul stabilește rezultatul; catalogul nu dovedește aprobarea. Șabloanele nu copiază măsurători efective ori aprobări.
Umiditate|Alegeți scopul și metoda. Adăugați puncte și măsurători repetate cu scara, adâncimea, aparatul și condițiile reale. Verificați sursa și incertitudinea înainte de compararea UR. Graficele compară doar serii comparabile; culoarea în plan nu reprezintă aprobare.
Configurare inițială|Introduceți datele firmei și inspectorului, contactele, sigla, semnătura, antetul, subsolul, clienții și șantierele. Încărcați sigla și semnătura din fișiere. Câmpurile opționale goale sunt omise din PDF.
Clienți și șantiere|Salvați clienții și șantierele obișnuite. Selectați șantierul și modificați detalii precum numărul apartamentului.
Fotografii|Utilizați camera sau galeria. Verificați legătura imaginilor cu șantierul și constatările. Eliminați imaginile nedorite din raport.
PDF și stocare|Verificați limba, datele și fotografiile înainte de export. Numele fișierului include tipul raportului și identificarea șantierului. PDF-urile pot fi deschise și distribuite prin Android; membrii dosarului partajat au acces la PDF-urile de lucru sincronizate.
Șabloane|Reutilizați datele pregătite. Verificați șantierul, datele, materialele, limba și rezultatul. Șabloanele personale nu se distribuie automat.
Dosar partajat Google Drive|Proprietarul creează dosarul și acordă colegilor drept de citire și editare. Fiecare se autentifică și selectează dosarul din setările sincronizării. Gestionați accesul în Google Drive.
Sincronizare|Dosarul partajat sincronizează clienți, șantiere, rapoarte de lucru, fotografii și PDF-uri. Setările personale și semnăturile nu se sincronizează separat. Verificați conexiunea și dosarul. Versiunile în conflict sunt păstrate. Sincronizarea nu înlocuiește copiile de siguranță.
Copii de siguranță private|Alegeți un dosar privat separat. Creați o copie ZIP. Restaurarea poate înlocui datele locale; creați mai întâi o copie nouă.
Lucru offline|Rapoartele locale pot fi create fără conexiune permanentă. Înregistrarea, autentificarea, resetarea parolei și sincronizarea necesită internet.
Ștergerea rapoartelor|Verificați că documentul nu mai este necesar înainte de ștergere. Ștergerea locală nu elimină neapărat copia din cloud. Gestionați accesul colegilor în Google Drive.
Întrebări frecvente|Contul este opțional pentru lucrul local. Consultați funcțiile Premium în aplicație. PDF-urile se deschid fără aplicație; semnătura partajată este vizibilă destinatarilor. La schimbarea telefonului restaurați copia privată și selectați din nou dosarul partajat.
Responsabilitate|Aplicația documentează lucrările, nu înlocuiește judecata profesională, reglementările sau instrucțiunile producătorilor. Utilizatorul răspunde de corectitudinea datelor.
Recomandări|Verificați PDF-ul, blocați telefonul, nu partajați parolele, efectuați copii regulate în afara dosarului partajat și salvați datele înainte de dezinstalare."""

internal val pendingHungarianUserGuide="""Vízszigetelési ellenőrzés|Válassza a vízszigetelési jegyzőkönyvet. Rögzítse az aljzatot, körülményeket, anyagokat, fogyást, száraz rétegvastagságot, eredményt és fényképeket. Ellenőrizze a gyártó aktuális utasításait.
Cél|A Tarkastus Pro építési ellenőrzési jegyzőkönyvek létrehozására, tárolására és megosztására szolgál.
Első indítás és nyelvek|Válassza ki a felület nyelvét. Az alapértelmezés angol. A PDF nyelve külön módosítható. A beírt szöveg nem fordul le automatikusan. Az építkezés országa a nyelvtől függetlenül határozza meg a referenciaprofilt és katalógusokat.
Bejelentkezés|Helyi munkához használja a vendég módot, vagy jelentkezzen be e-maillel vagy Google-fiókkal. Kövesse az e-mail megerősítésére vonatkozó kéréseket. A felhőszinkronizáláshoz fiók és megfelelő jogosultság kell.
Jelszó és biztonság|A szem ikon megjeleníti a jelszót. Elfelejtett jelszó e-mailben állítható vissza. Támogatott eszközökön biometrikus védelem használható. A kijelentkezés nem törli a helyi adatokat.
Kezdőképernyő|Válassza ki a jegyzőkönyv típusát. A fogaskerék megnyitja a beállításokat és szinkronizálást.
Tűzgátló lezárások|Válassza a szerelést vagy az ellenőrzést és karbantartást. Minden átvezetéshez rögzítse a tervet, igazolásokat, tényleges adatokat, előtte-utána képeket és számozott rajzokat. Az ellenőr határozza meg az eredményt. A katalógus nem igazolja a rendszer megfelelőségét. A sablon nem másolja a tényleges méréseket és jóváhagyásokat.
Nedvesség|Válassza ki a célt és módszert. Adja meg a mérési pontokat, ismételt méréseket, skálát, mélységet, műszert és körülményeket. RH-határérték összehasonlítása előtt ellenőrizze a forrást és bizonytalanságot. A grafikon csak összehasonlítható sorozatokat mutat; a terv színe nem jóváhagyás.
Kezdeti beállítás|Adja meg a cég és ellenőr adatait, elérhetőségeket, logót, aláírást, fejlécet, láblécet, megrendelőket és helyszíneket. Logó és aláírás fájlból tölthető be. Az üres opcionális mezők kimaradnak a PDF-ből.
Megrendelők és helyszínek|Mentse el a rendszeres megrendelőket és helyszíneket. Új jegyzőkönyvnél válassza ki a helyszínt, és szükség esetén módosítsa például a lakásszámot.
Fényképek|Használja a kamerát vagy galériát. Ellenőrizze, hogy a képek a helyszínhez és megfigyelésekhez tartoznak. Távolítsa el a felesleges képeket a jegyzőkönyvből.
PDF és tárolás|Exportálás előtt ellenőrizze a nyelvet, adatokat és képeket. A fájlnév tartalmazza a jegyzőkönyv típusát és a helyszín részletét. A PDF Androidon megnyitható és megosztható; a szinkronizált munkadokumentumok a megosztott mappa tagjai számára láthatók.
Sablonok|Használja újra az előkészített adatokat. Ellenőrizze a helyszínt, dátumokat, anyagokat, nyelvet és eredményt. A személyes sablonok nem osztódnak meg automatikusan.
Megosztott Google Drive-mappa|A tulajdonos létrehozza a mappát, olvasási és szerkesztési jogot ad a kollégáknak. Mindenki bejelentkezik és kiválasztja a mappát a szinkronizálási beállításokban. A hozzáférést a Google Drive-ban kezelje.
Szinkronizálás|A közös mappa megrendelőket, helyszíneket, munkajegyzőkönyveket, fényképeket és PDF-eket szinkronizál. A személyes beállítások és aláírások nem szinkronizálódnak külön. Ellenőrizze a kapcsolatot és mappát. Az ütköző verziók megmaradnak. A szinkronizálás nem biztonsági mentés.
Személyes mentések|Válasszon külön privát mappát. Készítsen ZIP-mentést. A visszaállítás felülírhatja a helyi adatokat; először készítsen friss mentést.
Offline használat|Helyi jegyzőkönyvek folyamatos internet nélkül készíthetők. Regisztrációhoz, bejelentkezéshez, jelszó-visszaállításhoz és szinkronizáláshoz internet szükséges.
Törlés|Törlés előtt győződjön meg arról, hogy a dokumentum nem szükséges. A helyi törlés nem feltétlenül törli a felhőmásolatot. A kollégák hozzáférését a Google Drive-ban kezelje.
Gyakori kérdések|Helyi munkához a regisztráció opcionális. A Premium funkcióit ellenőrizze az alkalmazásban. A PDF alkalmazás nélkül megnyitható, a megosztott aláírás látható. Telefoncsere esetén állítsa vissza a privát mentést és válassza ki újra a megosztott mappát.
Felelősség|Az alkalmazás dokumentálja a munkát, nem helyettesíti a szakmai döntést, előírásokat vagy gyártói utasításokat. Az adatok pontosságáért a felhasználó felel.
Ajánlások|Ellenőrizze a PDF-et, zárolja a telefont, ne ossza meg a jelszavakat, rendszeresen mentsen a közös mappán kívül, és eltávolítás előtt mentse az adatokat."""

internal val pendingSlovakUserGuide="""Kontrola hydroizolácie|Zvoľte protokol kontroly hydroizolácie. Zaznamenajte podklady, podmienky, materiály, spotrebu, hrúbku suchej vrstvy, výsledok a fotografie. Overte aktuálne pokyny výrobcu.
Účel|Tarkastus Pro slúži na vytváranie, ukladanie a zdieľanie stavebných kontrolných protokolov.
Prvé spustenie a jazyky|Vyberte jazyk rozhrania. Predvolená je angličtina. Jazyk PDF možno meniť nezávisle. Vlastný text sa neprekladá. Krajina stavby určuje referenčný profil a katalógy nezávisle od jazyka.
Prihlásenie|Na miestnu prácu pokračujte ako hosť alebo sa prihláste e-mailom či cez Google. Postupujte podľa výziev na overenie e-mailu. Synchronizácia v cloude vyžaduje účet a príslušné oprávnenia.
Heslo a zabezpečenie|Ikona oka zobrazí heslo. Zabudnuté heslo obnovíte e-mailom. Podporované zariadenia umožňujú biometrickú ochranu. Odhlásenie nemaže miestne údaje.
Úvodná obrazovka|Vyberte typ protokolu. Ozubené koliesko otvorí nastavenia a synchronizáciu.
Požiarne upchávky|Vyberte montáž alebo kontrolu a údržbu. Pri každom prestupe zaznamenajte projekt, doklady, skutočné merania, fotografie pred a po a očíslovaný plán. Výsledok určí kontrolujúca osoba. Katalóg nenahrádza dôkaz o požiarnej odolnosti. Šablóny neprenášajú merania a schválenia.
Vlhkosť|Vyberte účel a metódu. Zaznamenajte body, opakované merania, stupnicu, hĺbku, prístroj a podmienky. Pred porovnaním RH overte zdroj a neistotu. Grafy porovnávajú len porovnateľné série; farba v pláne neznamená schválenie.
Úvodné nastavenie|Zadajte údaje firmy a kontrolujúcej osoby, kontakty, logo, podpis, záhlavie, pätu, objednávateľov a stavby. Logo a podpis načítajte zo súboru. Prázdne voliteľné polia sa v PDF nezobrazujú.
Objednávatelia a stavby|Uložte pravidelných objednávateľov a stavby. Pri vytváraní protokolu vyberte stavbu a upravte napríklad číslo bytu.
Fotografie|Použite fotoaparát alebo galériu. Overte, že snímky patria k stavbe a zisteniam. Nepotrebné fotografie odstráňte z protokolu.
PDF a ukladanie|Pred exportom overte jazyk, údaje a fotografie. Názov súboru obsahuje typ protokolu a spresnenie stavby. PDF možno otvoriť a zdieľať v Androide; synchronizované pracovné PDF vidia členovia zdieľaného priečinka.
Šablóny|Opakovane použite pripravené údaje. Overte stavbu, dátumy, materiály, jazyk a výsledok. Osobné šablóny sa automaticky nezdieľajú.
Zdieľaný priečinok Google Drive|Vlastník vytvorí priečinok a udelí kolegom právo čítať a upravovať. Každý sa prihlási a vyberie priečinok v nastaveniach synchronizácie. Prístup spravujte v Google Drive.
Synchronizácia|Zdieľaný priečinok synchronizuje objednávateľov, stavby, pracovné protokoly, fotografie a PDF. Osobné nastavenia a podpisy sa samostatne nesynchronizujú. Overte pripojenie a priečinok. Konfliktné verzie sa uchovávajú. Synchronizácia nenahrádza zálohu.
Súkromné zálohy|Vyberte samostatný súkromný priečinok. Vytvorte ZIP. Obnovenie môže nahradiť miestne údaje; najprv vytvorte novú zálohu.
Práca offline|Miestne protokoly možno vytvárať bez trvalého pripojenia. Registrácia, prihlásenie, obnovenie hesla a synchronizácia vyžadujú internet.
Odstraňovanie|Pred odstránením overte, že dokument už nepotrebujete. Odstránenie miestneho súboru nemusí odstrániť cloudovú kópiu. Prístup kolegov spravujte v Google Drive.
Časté otázky|Na miestnu prácu účet nie je povinný. Funkcie Premium overte v aplikácii. PDF možno otvoriť bez aplikácie; zdieľaný podpis je viditeľný príjemcom. Pri výmene telefónu obnovte súkromnú zálohu a znovu vyberte zdieľaný priečinok.
Zodpovednosť|Aplikácia dokumentuje prácu, nenahrádza odborný úsudok, predpisy ani pokyny výrobcov. Za správnosť údajov zodpovedá používateľ.
Odporúčania|Kontrolujte PDF, zamykajte telefón, nezdieľajte heslá, pravidelne zálohujte mimo zdieľaného priečinka a pred odinštalovaním uložte údaje."""

internal val pendingGreekUserGuide="""Έλεγχος στεγάνωσης|Επιλέξτε την ειδική έκθεση στεγάνωσης. Καταγράψτε υποστρώματα, συνθήκες, υλικά, κατανάλωση, πάχος ξηρής στρώσης, αποτέλεσμα και φωτογραφίες. Ελέγξτε τις ισχύουσες οδηγίες του κατασκευαστή.
Σκοπός|Το Tarkastus Pro δημιουργεί, αποθηκεύει και κοινοποιεί εκθέσεις επιθεώρησης κατασκευών.
Πρώτη χρήση και γλώσσες|Επιλέξτε τη γλώσσα διεπαφής. Προεπιλογή είναι τα αγγλικά. Η γλώσσα του PDF αλλάζει ανεξάρτητα. Το κείμενο του χρήστη δεν μεταφράζεται αυτόματα. Η χώρα του έργου καθορίζει τα προφίλ αναφοράς και τους καταλόγους ανεξάρτητα από τη γλώσσα.
Σύνδεση|Για τοπική εργασία συνεχίστε ως επισκέπτης ή συνδεθείτε με e-mail ή Google. Ακολουθήστε τα αιτήματα επαλήθευσης e-mail. Ο συγχρονισμός στο cloud απαιτεί λογαριασμό και τις αντίστοιχες άδειες.
Κωδικός και ασφάλεια|Το εικονίδιο ματιού εμφανίζει τον κωδικό. Η επαναφορά γίνεται μέσω e-mail. Οι συμβατές συσκευές υποστηρίζουν βιομετρική προστασία. Η αποσύνδεση δεν διαγράφει τα τοπικά δεδομένα.
Αρχική οθόνη|Επιλέξτε τον τύπο έκθεσης. Το γρανάζι ανοίγει τις ρυθμίσεις και τον συγχρονισμό.
Πυροφραγές|Επιλέξτε εγκατάσταση ή επιθεώρηση και συντήρηση. Για κάθε διέλευση καταγράψτε μελέτη, τεκμηρίωση, πραγματικές μετρήσεις, φωτογραφίες πριν και μετά και αριθμημένα σχέδια. Ο επιθεωρητής καθορίζει το αποτέλεσμα. Ο κατάλογος δεν αποδεικνύει έγκριση. Τα πρότυπα δεν αντιγράφουν πραγματικές μετρήσεις ή εγκρίσεις.
Υγρασία|Επιλέξτε σκοπό και μέθοδο. Προσθέστε σημεία και επαναληπτικές μετρήσεις με κλίμακα, βάθος, όργανο και συνθήκες. Ελέγξτε πηγή και αβεβαιότητα πριν από σύγκριση RH. Τα διαγράμματα συγκρίνουν μόνο συγκρίσιμες σειρές. Το χρώμα στο σχέδιο δεν σημαίνει έγκριση.
Αρχική ρύθμιση|Εισαγάγετε στοιχεία εταιρείας και επιθεωρητή, επαφές, λογότυπο, υπογραφή, κεφαλίδα, υποσέλιδο, πελάτες και έργα. Φορτώστε λογότυπο και υπογραφή από αρχεία. Τα κενά προαιρετικά πεδία παραλείπονται από το PDF.
Πελάτες και έργα|Αποθηκεύστε τους τακτικούς πελάτες και έργα. Επιλέξτε έργο κατά τη δημιουργία έκθεσης και ενημερώστε λεπτομέρειες όπως τον αριθμό διαμερίσματος.
Φωτογραφίες|Χρησιμοποιήστε την κάμερα ή τη συλλογή. Ελέγξτε ότι οι εικόνες αντιστοιχούν στο έργο και στις παρατηρήσεις. Αφαιρέστε ανεπιθύμητες εικόνες.
PDF και αποθήκευση|Ελέγξτε γλώσσα, στοιχεία και φωτογραφίες πριν από την εξαγωγή. Το όνομα αρχείου περιλαμβάνει τον τύπο έκθεσης και το στοιχείο έργου. Τα PDF ανοίγουν και κοινοποιούνται μέσω Android. Τα συγχρονισμένα PDF είναι ορατά στα μέλη του κοινού φακέλου.
Πρότυπα|Χρησιμοποιήστε ξανά τα προετοιμασμένα στοιχεία. Ελέγξτε έργο, ημερομηνίες, υλικά, γλώσσα και αποτέλεσμα. Τα προσωπικά πρότυπα δεν κοινοποιούνται αυτόματα.
Κοινός φάκελος Google Drive|Ο κάτοχος δημιουργεί φάκελο και δίνει δικαιώματα ανάγνωσης και επεξεργασίας στους συναδέλφους. Κάθε χρήστης συνδέεται και επιλέγει τον φάκελο στις ρυθμίσεις συγχρονισμού. Διαχειριστείτε την πρόσβαση στο Google Drive.
Συγχρονισμός|Ο κοινός φάκελος συγχρονίζει πελάτες, έργα, εκθέσεις εργασίας, φωτογραφίες και PDF. Προσωπικές ρυθμίσεις και υπογραφές δεν συγχρονίζονται χωριστά. Ελέγξτε σύνδεση και φάκελο. Οι αντικρουόμενες εκδόσεις διατηρούνται. Ο συγχρονισμός δεν αντικαθιστά το αντίγραφο ασφαλείας.
Ιδιωτικά αντίγραφα ασφαλείας|Επιλέξτε ξεχωριστό ιδιωτικό φάκελο. Δημιουργήστε ZIP. Η επαναφορά μπορεί να αντικαταστήσει τα τοπικά δεδομένα· δημιουργήστε πρώτα νέο αντίγραφο.
Χρήση εκτός σύνδεσης|Οι τοπικές εκθέσεις δημιουργούνται χωρίς συνεχή σύνδεση. Εγγραφή, σύνδεση, επαναφορά κωδικού και συγχρονισμός χρειάζονται διαδίκτυο.
Διαγραφή εκθέσεων|Βεβαιωθείτε ότι δεν χρειάζεστε το έγγραφο πριν το διαγράψετε. Η τοπική διαγραφή δεν διαγράφει απαραίτητα το αντίγραφο cloud. Διαχειριστείτε την πρόσβαση συναδέλφων στο Google Drive.
Συχνές ερωτήσεις|Ο λογαριασμός είναι προαιρετικός για τοπική εργασία. Ελέγξτε τις λειτουργίες Premium στην εφαρμογή. Τα PDF ανοίγουν χωρίς την εφαρμογή. Η κοινοποιημένη υπογραφή είναι ορατή στους παραλήπτες. Σε νέο τηλέφωνο επαναφέρετε ιδιωτικό αντίγραφο και επιλέξτε ξανά τον κοινό φάκελο.
Ευθύνη|Η εφαρμογή τεκμηριώνει την εργασία, αλλά δεν αντικαθιστά την επαγγελματική κρίση, τους κανονισμούς ή τις οδηγίες κατασκευαστών. Ο χρήστης ευθύνεται για την ακρίβεια των δεδομένων.
Συστάσεις|Ελέγχετε τα PDF, κλειδώνετε το τηλέφωνο, μη μοιράζεστε κωδικούς, δημιουργείτε τακτικά ιδιωτικά αντίγραφα εκτός του κοινού φακέλου και αποθηκεύστε τα δεδομένα πριν την απεγκατάσταση."""

internal val pendingBulgarianUserGuide="""Проверка на хидроизолация|Изберете специализирания протокол. Запишете основите, условията, материалите, разхода, дебелината на сухия слой, резултата и снимките. Проверете актуалните инструкции на производителя.
Цел|Tarkastus Pro създава, съхранява и споделя протоколи за строителни проверки.
Първо стартиране и езици|Изберете език на интерфейса. По подразбиране е английски. Езикът на PDF се променя отделно. Въведеният текст не се превежда автоматично. Държавата на обекта определя референтните профили и каталозите независимо от езика.
Вход|За локална работа продължете като гост или влезте с имейл или Google. Следвайте указанията за потвърждение на имейла. Облачното синхронизиране изисква акаунт и съответните разрешения.
Парола и сигурност|Иконата с око показва паролата. Забравената парола се възстановява чрез имейл. Поддържаните устройства позволяват биометрична защита. Изходът не изтрива локалните данни.
Начален екран|Изберете вида на протокола. Зъбното колело отваря настройките и синхронизирането.
Противопожарни уплътнения|Изберете монтаж или проверка и поддръжка. За всяко преминаване документирайте проекта, доказателствата, действителните измервания, снимки преди и след и номерирани планове. Инспекторът определя резултата. Каталогът не доказва одобрение. Шаблоните не копират действителни измервания или одобрения.
Влажност|Изберете целта и метода. Добавете точки и повторни измервания със скала, дълбочина, уред и условия. Проверете източника и неопределеността преди сравнение на RH. Графиките сравняват само съпоставими серии. Цветът на плана не означава одобрение.
Първоначални настройки|Въведете данните за фирмата и инспектора, контакти, лого, подпис, колонтитули, възложители и обекти. Заредете лого и подпис от файлове. Празните незадължителни полета се пропускат в PDF.
Възложители и обекти|Запазете редовните възложители и обекти. Изберете обект при създаване на протокол и променете например номера на апартамента.
Снимки|Използвайте камерата или галерията. Проверете дали снимките съответстват на обекта и констатациите. Премахнете ненужните снимки от протокола.
PDF и съхранение|Проверете езика, данните и снимките преди експортиране. Името на файла съдържа вида на протокола и уточнение на обекта. PDF файловете се отварят и споделят чрез Android. Синхронизираните работни PDF файлове са достъпни за членовете на споделената папка.
Шаблони|Използвайте отново подготвените данни. Проверете обекта, датите, материалите, езика и резултата. Личните шаблони не се споделят автоматично.
Споделена папка Google Drive|Собственикът създава папка и предоставя права за четене и редактиране на колегите. Всеки влиза и избира папката в настройките за синхронизиране. Управлявайте достъпа в Google Drive.
Синхронизиране|Споделената папка синхронизира възложители, обекти, работни протоколи, снимки и PDF. Личните настройки и подписи не се синхронизират отделно. Проверете връзката и папката. Конфликтните версии се запазват. Синхронизирането не замества резервното копие.
Лични резервни копия|Изберете отделна лична папка. Създайте ZIP архив. Възстановяването може да замени локалните данни; първо създайте ново копие.
Работа офлайн|Локалните протоколи се създават без постоянна връзка. Регистрацията, входът, възстановяването на паролата и синхронизирането изискват интернет.
Изтриване на протоколи|Преди изтриване проверете дали документът вече не е необходим. Локалното изтриване не премахва непременно облачното копие. Управлявайте достъпа на колегите в Google Drive.
Често задавани въпроси|Акаунтът не е задължителен за локална работа. Проверете функциите Premium в приложението. PDF се отваря без приложението; споделеният подпис е видим за получателите. При смяна на телефона възстановете личното копие и изберете отново споделената папка.
Отговорност|Приложението документира работата, но не замества професионалната преценка, нормативите или инструкциите на производителите. Потребителят отговаря за точността на данните.
Препоръки|Проверявайте PDF, заключвайте телефона, не споделяйте пароли, създавайте редовно лични копия извън споделената папка и запазете данните преди деинсталиране."""

internal val pendingCroatianUserGuide="""Kontrola hidroizolacije|Odaberite namjenski izvještaj. Zabilježite podloge, uvjete, materijale, potrošnju, debljinu suhog sloja, rezultat i fotografije. Provjerite aktualne upute proizvođača.
Svrha|Tarkastus Pro izrađuje, pohranjuje i dijeli izvještaje o građevinskim pregledima.
Prvo pokretanje i jezici|Odaberite jezik sučelja. Zadani je engleski. Jezik PDF-a može se mijenjati zasebno. Uneseni tekst ne prevodi se automatski. Država gradilišta određuje referentne profile i kataloge neovisno o jeziku.
Prijava|Za lokalni rad nastavite kao gost ili se prijavite e-poštom ili Googleom. Slijedite zahtjeve za potvrdu e-pošte. Sinkronizacija u oblaku zahtijeva račun i odgovarajuća dopuštenja.
Lozinka i sigurnost|Ikona oka prikazuje lozinku. Zaboravljenu lozinku obnovite e-poštom. Podržani uređaji omogućuju biometrijsku zaštitu. Odjava ne briše lokalne podatke.
Početni zaslon|Odaberite vrstu izvještaja. Zupčanik otvara postavke i sinkronizaciju.
Protupožarne brtve|Odaberite ugradnju ili pregled i održavanje. Za svaki prodor dokumentirajte projekt, dokaze, stvarna mjerenja, fotografije prije i poslije te numerirane nacrte. Nadzorna osoba utvrđuje rezultat. Katalog nije dokaz odobrenja. Predlošci ne kopiraju stvarna mjerenja ni odobrenja.
Vlažnost|Odaberite svrhu i metodu. Dodajte točke i ponovljena mjerenja sa skalom, dubinom, uređajem i uvjetima. Prije usporedbe RH provjerite izvor i nesigurnost. Grafovi uspoređuju samo usporedive serije. Boja na nacrtu ne znači odobrenje.
Početne postavke|Unesite podatke tvrtke i nadzorne osobe, kontakte, logotip, potpis, zaglavlje, podnožje, naručitelje i gradilišta. Učitajte logotip i potpis iz datoteka. Prazna neobvezna polja izostavljaju se iz PDF-a.
Naručitelji i gradilišta|Spremite redovite naručitelje i gradilišta. Pri izradi izvještaja odaberite gradilište i izmijenite primjerice broj stana.
Fotografije|Koristite kameru ili galeriju. Provjerite odgovaraju li slike gradilištu i zapažanjima. Uklonite nepotrebne fotografije iz izvještaja.
PDF i pohrana|Provjerite jezik, podatke i fotografije prije izvoza. Naziv datoteke sadrži vrstu izvještaja i oznaku gradilišta. PDF-ove možete otvoriti i dijeliti putem Androida. Sinkronizirani radni PDF-ovi dostupni su članovima zajedničke mape.
Predlošci|Ponovno upotrijebite pripremljene podatke. Provjerite gradilište, datume, materijale, jezik i rezultat. Osobni predlošci ne dijele se automatski.
Zajednička mapa Google Drive|Vlasnik izrađuje mapu i dodjeljuje kolegama prava čitanja i uređivanja. Svaki se prijavljuje i odabire mapu u postavkama sinkronizacije. Upravljajte pristupom u Google Driveu.
Sinkronizacija|Zajednička mapa sinkronizira naručitelje, gradilišta, radne izvještaje, fotografije i PDF-ove. Osobne postavke i potpisi ne sinkroniziraju se zasebno. Provjerite vezu i mapu. Sukobljene verzije čuvaju se. Sinkronizacija ne zamjenjuje sigurnosnu kopiju.
Privatne sigurnosne kopije|Odaberite zasebnu privatnu mapu. Izradite ZIP. Vraćanje može zamijeniti lokalne podatke; prvo izradite novu kopiju.
Rad izvan mreže|Lokalne izvještaje možete izrađivati bez stalne veze. Registracija, prijava, obnova lozinke i sinkronizacija zahtijevaju internet.
Brisanje izvještaja|Prije brisanja provjerite da dokument više nije potreban. Lokalno brisanje ne briše nužno kopiju u oblaku. Upravljajte pristupom kolega u Google Driveu.
Česta pitanja|Račun je neobvezan za lokalni rad. Funkcije Premium provjerite u aplikaciji. PDF se otvara bez aplikacije; dijeljeni potpis vidljiv je primateljima. Pri zamjeni telefona vratite privatnu kopiju i ponovno odaberite zajedničku mapu.
Odgovornost|Aplikacija dokumentira rad, ali ne zamjenjuje stručnu procjenu, propise ili upute proizvođača. Korisnik odgovara za točnost podataka.
Preporuke|Provjeravajte PDF, zaključavajte telefon, ne dijelite lozinke, redovito izrađujte privatne kopije izvan zajedničke mape i spremite podatke prije deinstalacije."""

internal val pendingSlovenianUserGuide="""Pregled hidroizolacije|Izberite namensko poročilo. Zabeležite podlage, pogoje, materiale, porabo, debelino suhega sloja, rezultat in fotografije. Preverite veljavna navodila proizvajalca.
Namen|Tarkastus Pro ustvarja, shranjuje in deli poročila o gradbenih pregledih.
Prvi zagon in jeziki|Izberite jezik vmesnika. Privzeta je angleščina. Jezik PDF-ja lahko spremenite ločeno. Vneseno besedilo se ne prevaja samodejno. Država gradbišča določa referenčne profile in kataloge neodvisno od jezika.
Prijava|Za lokalno delo nadaljujte kot gost ali se prijavite z e-pošto ali Googlom. Sledite pozivom za potrditev e-pošte. Sinhronizacija v oblaku zahteva račun in ustrezna dovoljenja.
Geslo in varnost|Ikona očesa prikaže geslo. Pozabljeno geslo obnovite z e-pošto. Podprte naprave omogočajo biometrično zaščito. Odjava ne izbriše lokalnih podatkov.
Začetni zaslon|Izberite vrsto poročila. Zobnik odpre nastavitve in sinhronizacijo.
Požarne tesnitve|Izberite vgradnjo ali pregled in vzdrževanje. Za vsak preboj dokumentirajte projekt, dokazila, dejanske meritve, fotografije pred in po ter oštevilčene risbe. Rezultat določi nadzornik. Katalog ni dokaz odobritve. Predloge ne kopirajo dejanskih meritev ali odobritev.
Vlažnost|Izberite namen in metodo. Dodajte točke in ponovne meritve z lestvico, globino, merilnikom in pogoji. Pred primerjavo RH preverite vir in negotovost. Grafi primerjajo le primerljive serije. Barva na risbi ne pomeni odobritve.
Začetne nastavitve|Vnesite podatke podjetja in nadzornika, stike, logotip, podpis, glavo, nogo, naročnike in gradbišča. Logotip in podpis naložite iz datotek. Prazna neobvezna polja se v PDF-ju izpustijo.
Naročniki in gradbišča|Shranite redne naročnike in gradbišča. Pri ustvarjanju poročila izberite gradbišče in spremenite podrobnosti, na primer številko stanovanja.
Fotografije|Uporabite kamero ali galerijo. Preverite, ali slike ustrezajo gradbišču in ugotovitvam. Odstranite nepotrebne fotografije iz poročila.
PDF in shranjevanje|Pred izvozom preverite jezik, podatke in fotografije. Ime datoteke vsebuje vrsto poročila in oznako gradbišča. PDF-je odprete in delite prek Androida. Sinhronizirani delovni PDF-ji so dostopni članom skupne mape.
Predloge|Ponovno uporabite pripravljene podatke. Preverite gradbišče, datume, materiale, jezik in rezultat. Osebne predloge se ne delijo samodejno.
Skupna mapa Google Drive|Lastnik ustvari mapo in sodelavcem dodeli pravice branja in urejanja. Vsak se prijavi in izbere mapo v nastavitvah sinhronizacije. Dostop upravljajte v storitvi Google Drive.
Sinhronizacija|Skupna mapa sinhronizira naročnike, gradbišča, delovna poročila, fotografije in PDF-je. Osebne nastavitve in podpisi se ne sinhronizirajo ločeno. Preverite povezavo in mapo. Različice v sporu se ohranijo. Sinhronizacija ne nadomesti varnostne kopije.
Zasebne varnostne kopije|Izberite ločeno zasebno mapo. Ustvarite ZIP. Obnovitev lahko nadomesti lokalne podatke; najprej ustvarite novo kopijo.
Delo brez povezave|Lokalna poročila lahko ustvarjate brez stalne povezave. Registracija, prijava, obnovitev gesla in sinhronizacija zahtevajo internet.
Brisanje poročil|Pred brisanjem preverite, da dokumenta ne potrebujete več. Lokalno brisanje ne izbriše nujno kopije v oblaku. Dostop sodelavcev upravljajte v storitvi Google Drive.
Pogosta vprašanja|Račun je neobvezen za lokalno delo. Funkcije Premium preverite v aplikaciji. PDF se odpre brez aplikacije; deljeni podpis je viden prejemnikom. Pri menjavi telefona obnovite zasebno kopijo in ponovno izberite skupno mapo.
Odgovornost|Aplikacija dokumentira delo, ne nadomešča pa strokovne presoje, predpisov ali navodil proizvajalcev. Uporabnik odgovarja za točnost podatkov.
Priporočila|Preverjajte PDF-je, zaklepajte telefon, ne delite gesel, redno ustvarjajte zasebne kopije zunaj skupne mape in pred odstranitvijo aplikacije shranite podatke."""

internal val pendingUkrainianUserGuide="""Контроль гідроізоляції|Виберіть спеціалізований звіт. Запишіть основи, умови, матеріали, витрату, товщину сухого шару, результат і фотографії. Перевірте актуальні інструкції виробника.
Призначення|Tarkastus Pro створює, зберігає та поширює звіти про будівельні огляди.
Перший запуск і мови|Виберіть мову інтерфейсу. Типова мова — англійська. Мову PDF можна змінювати окремо. Введений текст автоматично не перекладається. Країна об’єкта визначає довідкові профілі й каталоги незалежно від мови.
Вхід|Для локальної роботи продовжуйте як гість або увійдіть через електронну пошту чи Google. Виконуйте запити на підтвердження електронної пошти. Хмарна синхронізація потребує облікового запису й відповідних дозволів.
Пароль і безпека|Значок ока показує пароль. Забутий пароль можна відновити електронною поштою. Сумісні пристрої підтримують біометричний захист. Вихід не видаляє локальні дані.
Головний екран|Виберіть тип звіту. Значок шестерні відкриває налаштування й синхронізацію.
Протипожежні ущільнення|Виберіть монтаж або огляд і технічне обслуговування. Для кожної проходки документуйте проєкт, докази, фактичні вимірювання, фото до і після та нумеровані плани. Результат визначає інспектор. Каталог не підтверджує схвалення системи. Шаблони не копіюють фактичні вимірювання та схвалення.
Вологість|Виберіть мету й метод. Додайте точки й повторні вимірювання зі шкалою, глибиною, приладом та умовами. Перед порівнянням RH перевірте джерело й невизначеність. Графіки порівнюють лише порівнянні серії. Колір на плані не означає схвалення.
Початкове налаштування|Введіть дані підприємства й інспектора, контакти, логотип, підпис, колонтитули, замовників та об’єкти. Завантажте логотип і підпис із файлів. Порожні необов’язкові поля не відображаються в PDF.
Замовники й об’єкти|Збережіть постійних замовників та об’єкти. Під час створення звіту виберіть об’єкт і змініть деталі, наприклад номер квартири.
Фотографії|Використовуйте камеру або галерею. Перевірте, чи відповідають зображення об’єкту й зауваженням. Видаліть непотрібні фото зі звіту.
PDF і зберігання|Перед експортом перевірте мову, дані й фотографії. Назва файлу містить тип звіту та уточнення об’єкта. PDF можна відкривати й поширювати через Android. Синхронізовані робочі PDF доступні учасникам спільної папки.
Шаблони|Повторно використовуйте підготовлені дані. Перевірте об’єкт, дати, матеріали, мову й результат. Особисті шаблони не поширюються автоматично.
Спільна папка Google Drive|Власник створює папку й надає колегам права читання та редагування. Кожен входить і вибирає папку в налаштуваннях синхронізації. Керуйте доступом у Google Drive.
Синхронізація|Спільна папка синхронізує замовників, об’єкти, робочі звіти, фотографії та PDF. Особисті налаштування й підписи окремо не синхронізуються. Перевірте з’єднання й папку. Конфліктні версії зберігаються. Синхронізація не замінює резервну копію.
Особисті резервні копії|Виберіть окрему приватну папку. Створіть ZIP. Відновлення може замінити локальні дані; спочатку створіть нову копію.
Робота офлайн|Локальні звіти можна створювати без постійного з’єднання. Реєстрація, вхід, відновлення пароля й синхронізація потребують інтернету.
Видалення звітів|Перед видаленням перевірте, чи документ більше не потрібен. Локальне видалення не обов’язково видаляє хмарну копію. Керуйте доступом колег у Google Drive.
Поширені запитання|Обліковий запис необов’язковий для локальної роботи. Перевіряйте функції Premium у застосунку. PDF відкривається без застосунку; підпис у спільному PDF видимий отримувачам. Змінюючи телефон, відновіть приватну копію й знову виберіть спільну папку.
Відповідальність|Застосунок документує роботу, але не замінює професійного судження, норм чи інструкцій виробників. За точність даних відповідає користувач.
Рекомендації|Перевіряйте PDF, блокуйте телефон, не діліться паролями, регулярно створюйте приватні копії поза спільною папкою та збережіть дані перед видаленням застосунку."""

internal val pendingIcelandicUserGuide="""Skoðun vatnsþéttingar|Veldu sérstaka vatnsþéttingarskýrslu. Skráðu undirlag, aðstæður, efni, efnismagn, þykkt þurrar himnu, niðurstöðu og ljósmyndir. Athugaðu gildandi leiðbeiningar framleiðanda.
Tilgangur|Tarkastus Pro býr til, geymir og deilir skoðunarskýrslum vegna byggingarframkvæmda.
Fyrsta ræsing og tungumál|Veldu tungumál viðmóts. Enska er sjálfgefin. Tungumáli PDF-skjals má breyta sjálfstætt. Innsláttur þýðist ekki sjálfkrafa. Land verkstaðar ræður viðmiðunarsniðum og vörulistum óháð tungumáli.
Innskráning|Haltu áfram sem gestur við staðbundna vinnu eða skráðu þig inn með netfangi eða Google. Fylgdu beiðnum um staðfestingu netfangs. Skýjasamstilling krefst reiknings og viðeigandi heimilda.
Lykilorð og öryggi|Augntáknið sýnir lykilorðið. Gleymt lykilorð má endurstilla með tölvupósti. Studd tæki bjóða lífkennissannvottun. Útskráning eyðir ekki staðbundnum gögnum.
Heimaskjár|Veldu tegund skýrslu. Tannhjólið opnar stillingar og samstillingu.
Brunaþéttingar|Veldu uppsetningu eða skoðun og viðhald. Skráðu hönnun, sönnunargögn, raunmælingar, ljósmyndir fyrir og eftir og númeraðar teikningar fyrir hvert gegnumtak. Eftirlitsmaður ákveður niðurstöðu. Vörulisti sannar ekki samþykki kerfis. Sniðmát afrita ekki raunmælingar eða samþykki.
Raki|Veldu tilgang og mæliaðferð. Bættu við mælipunktum og endurteknum mælingum með kvarða, dýpt, tæki og aðstæðum. Athugaðu heimild og óvissu fyrir samanburð RH. Gröf bera aðeins saman samanburðarhæfar raðir. Litur á teikningu táknar ekki samþykki.
Upphafsstillingar|Sláðu inn upplýsingar um fyrirtæki og eftirlitsmann, tengiliði, merki, undirskrift, haus, fót, verkkaupa og verkstaði. Hlaðið upp merki og undirskrift úr skrám. Auðum valfrjálsum reitum er sleppt í PDF.
Verkkaupar og verkstaðir|Vistaðu reglulega verkkaupa og verkstaði. Veldu verkstað við skýrslugerð og breyttu nánari upplýsingum, til dæmis íbúðarnúmeri.
Ljósmyndir|Notaðu myndavél eða myndasafn. Gakktu úr skugga um að myndir eigi við verkstað og athuganir. Fjarlægðu óþarfa myndir úr skýrslunni.
PDF og geymsla|Athugaðu tungumál, gögn og myndir fyrir útflutning. Skráarheitið inniheldur tegund skýrslu og auðkenni verkstaðar. PDF má opna og deila í Android. Samstillt vinnuskjöl eru aðgengileg meðlimum sameiginlegu möppunnar.
Sniðmát|Endurnýttu undirbúin gögn. Athugaðu verkstað, dagsetningar, efni, tungumál og niðurstöðu. Persónulegum sniðmátum er ekki deilt sjálfkrafa.
Sameiginleg Google Drive-mappa|Eigandi býr til möppu og veitir samstarfsfólki les- og ritheimildir. Hver skráir sig inn og velur möppuna í samstillingarstillingum. Stjórnaðu aðgangi í Google Drive.
Samstilling|Sameiginleg mappa samstillir verkkaupa, verkstaði, vinnuskýrslur, ljósmyndir og PDF. Persónulegar stillingar og undirskriftir samstillast ekki sérstaklega. Athugaðu tengingu og möppu. Útgáfur í árekstri eru varðveittar. Samstilling kemur ekki í stað öryggisafrits.
Persónuleg öryggisafrit|Veldu sérstaka einkamöppu. Búðu til ZIP-afrit. Endurheimt getur komið í stað staðbundinna gagna; búðu fyrst til nýtt afrit.
Notkun án nets|Staðbundnar skýrslur má búa til án stöðugrar nettengingar. Nýskráning, innskráning, endurstilling lykilorðs og samstilling þurfa internet.
Eyðing skýrslna|Gakktu úr skugga um að skjalið sé ekki lengur nauðsynlegt áður en þú eyðir því. Staðbundin eyðing eyðir ekki endilega skýjaafritinu. Stjórnaðu aðgangi samstarfsfólks í Google Drive.
Algengar spurningar|Reikningur er valfrjáls við staðbundna vinnu. Athugaðu Premium-eiginleika í forritinu. PDF opnast án forritsins og deild undirskrift er sýnileg viðtakendum. Við símaskipti skaltu endurheimta einkaafrit og velja sameiginlegu möppuna aftur.
Ábyrgð|Forritið skráir vinnu en kemur ekki í stað faglegrar dómgreindar, byggingarreglna eða leiðbeininga framleiðenda. Notandi ber ábyrgð á réttmæti gagna.
Ráðleggingar|Athugaðu PDF-skjöl, læstu símanum, deildu ekki lykilorðum, búðu reglulega til einkaafrit utan sameiginlegu möppunnar og vistaðu gögn fyrir fjarlægingu forritsins."""

internal val pendingDutchUserGuide="""Controle van waterdichting|Kies het inspectierapport voor waterdichting. Leg de ondergrond, de werkomstandigheden, de gebruikte materialen, het verbruik en de droge laagdikte vast. Noteer het resultaat en voeg foto's toe. Raadpleeg de actuele verwerkingsvoorschriften van de fabrikant.
Doel|Met Tarkastus Pro kunt u inspectierapporten voor bouwprojecten opstellen, bewaren en delen.
Eerste gebruik en taal|Kies bij het eerste gebruik de taal van de app. De standaardtaal is Engels. U kunt de taal van het PDF-rapport afzonderlijk instellen. Zelf ingevoerde tekst wordt niet automatisch vertaald. Het land van de bouwplaats bepaalt welke referentieprofielen en catalogi worden gebruikt.
Aanmelden|Voor lokaal gebruik kunt u als gast doorgaan. U kunt ook een account aanmaken met uw e-mailadres of inloggen met Google. Volg de aanwijzingen om uw e-mailadres te bevestigen. Voor synchronisatie hebt u een account en toegang tot de gedeelde map nodig.
Wachtwoord en beveiliging|Tik op het oogje om uw wachtwoord te tonen of te verbergen. U kunt een vergeten wachtwoord per e-mail herstellen. Op geschikte apparaten is biometrische beveiliging beschikbaar. Bij het uitloggen blijven lokale rapporten, foto's en instellingen bewaard.
Startscherm|Kies het gewenste rapporttype. Via het tandwiel opent u de instellingen en de synchronisatie.
Brandwerende doorvoeringen|Kies voor registratie van de uitvoering of voor inspectie en onderhoud. Maak per doorvoering een afzonderlijke registratie. Leg het ontwerp, de onderbouwing en de werkelijke maten vast. Voeg foto's van vóór en na de uitvoering toe en nummer de doorvoeringen op de tekening. De inspecteur legt het oordeel vast. Vermelding in de catalogus bewijst geen goedkeuring. Sjablonen nemen geen meetresultaten of goedkeuringen over.
Vochtmetingen|Kies het doel en de meetmethode. Registreer per meetpunt de metingen en herhaalmetingen met schaal, diepte, meetinstrument en omstandigheden. Controleer de bron en de meetonzekerheid voordat u een grenswaarde voor de relatieve vochtigheid toepast. Vergelijk in grafieken alleen overeenkomstige meetreeksen. De kleur op de plattegrond geeft geen goedkeuring aan.
Basisinstellingen|Vul de bedrijfs- en inspecteursgegevens, contactgegevens, koptekst en voettekst in. Importeer het logo en de handtekening uit bestanden. Lege optionele velden verschijnen niet in het PDF-rapport. Iedere medewerker beheert de eigen instellingen.
Opdrachtgevers en bouwlocaties|Sla vaste opdrachtgevers en bouwlocaties op voor hergebruik. Kies bij het opstellen van een rapport de juiste locatie en pas zo nodig gegevens aan, zoals het appartementsnummer.
Foto's|Maak een foto met de camera of kies foto's uit de galerij. Controleer of elke foto bij de juiste locatie en waarneming hoort. Verwijder overbodige foto's uit het rapport. Geselecteerde galerijfoto's worden niet opnieuw in de galerij opgeslagen.
PDF en opslag|Controleer de taal, gegevens en foto's voordat u het PDF-bestand maakt. De bestandsnaam bevat het rapporttype en de locatieaanduiding. U kunt het bestand op het apparaat openen en via Android delen. Leden van de gedeelde map hebben toegang tot gesynchroniseerde werkbestanden.
Sjablonen|Gebruik een sjabloon om eerder ingevulde gegevens opnieuw te gebruiken. Controleer steeds de locatie, datums, materialen, taal en resultaten. Persoonlijke sjablonen worden niet automatisch gedeeld.
Gedeelde map in Google Drive|Een medewerker maakt de map aan en geeft collega's lees- en schrijfrechten. Iedere medewerker meldt zich aan en kiest de map in de synchronisatie-instellingen. Beheer de toegangsrechten in Google Drive.
Synchronisatie|Via de gedeelde map synchroniseert u opdrachtgevers, locaties, werkrapporten, bijbehorende foto's en PDF-bestanden. Persoonlijke instellingen, handtekeningen en sjablonen worden niet afzonderlijk gesynchroniseerd. Controleer de verbinding en de map. Synchroniseer voor en na gezamenlijk werk. Bij een conflict blijven de versies behouden. Maak ook afzonderlijke reservekopieën.
Persoonlijke reservekopieën|Kies een privémap buiten de gedeelde bedrijfsmap. Maak een ZIP-bestand via de functie voor reservekopieën. Bij herstel kunnen lokale gegevens worden vervangen. Maak eerst een actuele reservekopie en selecteer en bevestig daarna het archief dat u wilt terugzetten.
Werken zonder internet|U kunt lokale rapporten zonder internetverbinding maken en bewerken. Registreren, inloggen, wachtwoordherstel en synchronisatie vereisen internet. Synchroniseer zodra u weer verbinding hebt.
Rapporten verwijderen|Controleer vóór het verwijderen of u het document nog nodig hebt. Na een lokale verwijdering kan de kopie in de gedeelde map blijven bestaan. Beheer de toegang van medewerkers via Google Drive.
Veelgestelde vragen|Lokaal werken kan zonder account. Bekijk de Premium-functies in de app. Ontvangers kunnen een PDF-bestand zonder de app openen en een opgenomen handtekening zien. Stapt u over op een andere telefoon, zet dan uw persoonlijke reservekopie terug en selecteer opnieuw de gedeelde map. Controleer bij synchronisatieproblemen de verbinding en toegangsrechten. Trek de toegang tot Drive in wanneer iemand het team verlaat.
Verantwoordelijkheid|De app legt het werk vast. Houd rekening met de geldende bouwvoorschriften en de instructies van de fabrikant. De gebruiker is verantwoordelijk voor de juistheid van de ingevoerde gegevens en voor de eigen vakinhoudelijke beoordeling.
Praktische tips|Controleer het PDF-rapport, vergrendel uw telefoon en houd uw wachtwoord geheim. Synchroniseer geregeld en bewaar persoonlijke reservekopieën buiten de gedeelde map. Stel de benodigde gegevens veilig voordat u de app verwijdert."""

internal val pendingUserGuidesByLanguage=mapOf(
    "nl" to pendingDutchUserGuide,
    "pt" to pendingPortugueseUserGuide,
    "cs" to pendingCzechUserGuide,
    "ro" to pendingRomanianUserGuide,
    "hu" to pendingHungarianUserGuide,
    "el" to pendingGreekUserGuide,
    "sk" to pendingSlovakUserGuide,
    "bg" to pendingBulgarianUserGuide,
    "hr" to pendingCroatianUserGuide,
    "sl" to pendingSlovenianUserGuide,
    "uk" to pendingUkrainianUserGuide,
    "is" to pendingIcelandicUserGuide
)
