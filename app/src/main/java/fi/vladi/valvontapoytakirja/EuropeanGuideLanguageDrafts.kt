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
Premium · Google Play|O Google Drive requer Internet e uma subscrição Premium paga pelo Google Play. Não é necessária uma conta Tarkastus.
Bloqueio biométrico|Os dispositivos compatíveis permitem proteção biométrica opcional.
Ecrã inicial|Escolha um relatório de impermeabilização, selagens corta-fogo, humidade ou formato livre. No documento final da obra, selecione e ordene os relatórios guardados para criar um PDF único com índice.
Relatório de selagens corta-fogo|Registe a instalação e medições ou a inspeção e manutenção das selagens. Selecione a obra e os responsáveis, crie uma entrada por selagem, documente o projeto e a respetiva prova, adicione fotografias antes/depois e plantas numeradas. Registe a conclusão do inspetor. O catálogo não comprova a aprovação do sistema. Os modelos não copiam medições efetivas nem aprovações.
Relatório de humidade|Selecione a finalidade do relatório e o método de medição. Adicione pontos e medições repetidas com a escala, profundidade, aparelho e condições reais. Verifique a fonte e a incerteza antes de avaliar limites de HR. Os gráficos comparam apenas séries comparáveis documentadas. A cor na planta não representa aprovação.
Configuração inicial|Introduza os dados da empresa e do inspetor, contactos, logótipo, assinatura, cabeçalho, rodapé, clientes habituais e obras. Importe o logótipo e a assinatura de ficheiros. Os campos opcionais vazios são omitidos dos PDFs. Cada colaborador mantém as suas definições pessoais.
Clientes e obras|Guarde clientes e obras habituais para os reutilizar. Selecione a obra ao criar o relatório e altere os dados específicos, como o número de apartamento, quando necessário.
Fotografias|Utilize a opção de tirar fotografia ou de escolher fotografias da galeria. Confirme se correspondem à obra e às observações. Remova fotografias indesejadas do relatório. As fotografias da galeria não são duplicadas na própria galeria.
PDF e armazenamento|Na pré-visualização, verifique o idioma, os dados e as fotografias. O nome do PDF de impermeabilização inclui o título e o detalhe da obra. O país não é impresso. Guarde e partilhe o PDF pelo Android.
Modelos|Os modelos permitem reutilizar dados preparados. Verifique obra, datas, materiais, idioma e resultados antes de criar um novo relatório. Os modelos pessoais não são partilhados automaticamente.
Pasta partilhada do Google Drive|Um colaborador cria uma pasta no Google Drive e concede acesso de leitura e edição aos colegas. Não é necessária uma aplicação administrativa separada. A gestão do acesso é feita no Google Drive.
PDF partilhados|Em Definições → Google Drive, escolha a pasta e abra os PDF finais. Carregue-os na aplicação Google Drive. Relatórios editáveis, fotografias e modelos não são sincronizados.
Cópias de segurança privadas|Guarde ou restaure o ZIP em Definições → Google Drive → Cópias de segurança pessoais. Após confirmação, o restauro substitui os dados atuais. Crie primeiro uma nova cópia privada.
Utilização offline|O Premium acrescenta o catálogo de materiais, trabalho sem Internet nem anúncios e cópias privadas em Definições → Google Drive.
Eliminação de relatórios|Utilize a opção de eliminar apenas depois de confirmar que o documento já não é necessário. Eliminar um ficheiro local não implica necessariamente eliminar a cópia na nuvem. Controle o acesso dos colaboradores através do Google Drive.
Perguntas frequentes|No telefone novo, restaure o ZIP e volte a escolher a pasta PDF. Se não abrir, verifique a ligação, a conta Google e as permissões da pasta.
Responsabilidade|A aplicação documenta o trabalho, mas não substitui o juízo profissional, as normas de construção nem as instruções dos fabricantes. O utilizador é responsável pela exatidão das informações e conclusões registadas.
Recomendações|Verifique o PDF antes de o partilhar e faça uma cópia privada antes de desinstalar."""

internal val pendingCzechUserGuide="""Kontrola hydroizolace|Zvolte protokol kontroly hydroizolace. Zaznamenejte podklady, podmínky, materiály, spotřebu, tloušťku suché vrstvy, výsledek a fotografie. Ověřte aktuální pokyny výrobce.
Účel|Tarkastus Pro slouží k vytváření, ukládání a sdílení stavebních kontrolních protokolů.
První spuštění a jazyky|Vyberte jazyk rozhraní. Výchozí je angličtina. Jazyk PDF lze změnit nezávisle na rozhraní. Vlastní text se nepřekládá. Země stavby určuje referenční profil a katalogy nezávisle na jazyku.
Premium · Google Play|Google Drive vyžaduje internet a placené předplatné Premium přes Google Play. Účet Tarkastus není potřeba.
Biometrický zámek|Podporovaná zařízení umožňují biometrickou ochranu.
Úvodní obrazovka|Vyberte protokol o hydroizolaci, požárních ucpávkách, vlhkosti nebo protokol s volnou strukturou. V závěrečném dokumentu stavby vyberte a seřaďte uložené protokoly a vytvořte jeden PDF soubor s obsahem.
Požární ucpávky|Zvolte montáž nebo kontrolu a údržbu. Pro každý prostup zaznamenejte projekt, doklady, skutečné údaje, fotografie před a po a očíslovaný plán. Výsledek určuje kontrolující osoba; katalog nenahrazuje doklad o požární odolnosti. Šablony nepřenášejí měření a schválení.
Vlhkost|Vyberte účel a metodu. U bodů a opakovaných měření zaznamenejte stupnici, hloubku, přístroj a podmínky. Před porovnáním RH ověřte zdroj a nejistotu. Grafy porovnávají jen srovnatelné série; barva v plánu neznamená schválení.
Počáteční nastavení|Vyplňte údaje firmy a kontrolující osoby, kontakty, logo, podpis, záhlaví, zápatí, zákazníky a stavby. Logo a podpis lze načíst ze souboru. Prázdná volitelná pole se v PDF nezobrazují.
Objednatelé a stavby|Uložte pravidelné objednatele a stavby. Při tvorbě protokolu vyberte stavbu a upravte například číslo bytu.
Fotografie|Použijte fotoaparát nebo galerii. Ověřte vztah snímků ke stavbě a zjištěním. Nepotřebné fotografie odeberte z protokolu.
PDF a ukládání|V náhledu zkontrolujte jazyk, údaje a fotografie. Název PDF kontroly hydroizolace obsahuje název protokolu a upřesnění stavby. Země se netiskne. Soubor uložte a sdílejte přes Android.
Šablony|Znovu použijte připravené údaje. Před uložením ověřte stavbu, data, materiály, jazyk a výsledek. Osobní šablony se automaticky nesdílejí.
Sdílená složka Google Drive|Vlastník vytvoří složku a udělí kolegům právo čtení a úprav. Přístup spravujte v Google Drive.
Sdílené soubory PDF|V Nastavení → Google Drive vyberte složku a otevřete hotové PDF. Nahrávejte je v aplikaci Google Drive. Editovatelné protokoly, fotografie a šablony se nesynchronizují.
Soukromé zálohy|Uložte nebo obnovte ZIP v Nastavení → Google Drive → Osobní zálohy. Obnova po potvrzení nahradí stávající data. Nejdříve vytvořte novou soukromou zálohu.
Práce offline|Premium přidává katalog materiálů, práci offline a bez reklam a soukromé zálohy v nabídce Nastavení → Google Drive.
Mazání protokolů|Před smazáním ověřte, že dokument již nepotřebujete. Smazání místního souboru nemusí smazat cloudovou kopii. Přístup kolegů spravujte v Google Drive.
Časté dotazy|Na novém telefonu obnovte ZIP a znovu vyberte složku PDF. Pokud se neotevře, ověřte připojení, účet Google a oprávnění ke složce.
Odpovědnost|Aplikace dokumentuje práci, nenahrazuje odborný úsudek, předpisy ani pokyny výrobců. Za správnost údajů odpovídá uživatel.
Doporučení|Před sdílením zkontrolujte PDF a před odinstalováním vytvořte soukromou zálohu."""

internal val pendingRomanianUserGuide="""Inspecția hidroizolației|Alegeți raportul dedicat. Înregistrați suporturile, condițiile, materialele, consumul, grosimea peliculei uscate, rezultatul și fotografiile. Verificați instrucțiunile actuale ale producătorului.
Scop|Tarkastus Pro creează, stochează și distribuie rapoarte de inspecție în construcții.
Prima utilizare și limbile|Alegeți limba interfeței; implicit este engleza. Limba PDF poate fi schimbată separat. Textul introdus nu este tradus automat. Țara șantierului determină profilul de referință și cataloagele, independent de limbă.
Premium · Google Play|Google Drive necesită internet și un abonament Premium plătit prin Google Play. Nu este necesar un cont Tarkastus.
Blocare biometrică|Dispozitivele compatibile permit protecție biometrică.
Ecran principal|Alegeți raportul de hidroizolație, etanșări antifoc, umiditate sau cu format liber. În documentul final al șantierului, selectați și ordonați rapoartele salvate pentru a genera un singur PDF cu cuprins.
Etanșări antifoc|Alegeți montajul sau inspecția și întreținerea. Documentați fiecare străpungere, proiectul, dovezile, măsurătorile, fotografiile înainte și după și planurile numerotate. Inspectorul stabilește rezultatul; catalogul nu dovedește aprobarea. Șabloanele nu copiază măsurători efective ori aprobări.
Umiditate|Alegeți scopul și metoda. Adăugați puncte și măsurători repetate cu scara, adâncimea, aparatul și condițiile reale. Verificați sursa și incertitudinea înainte de compararea UR. Graficele compară doar serii comparabile; culoarea în plan nu reprezintă aprobare.
Configurare inițială|Introduceți datele firmei și inspectorului, contactele, sigla, semnătura, antetul, subsolul, clienții și șantierele. Încărcați sigla și semnătura din fișiere. Câmpurile opționale goale sunt omise din PDF.
Clienți și șantiere|Salvați clienții și șantierele obișnuite. Selectați șantierul și modificați detalii precum numărul apartamentului.
Fotografii|Utilizați camera sau galeria. Verificați legătura imaginilor cu șantierul și constatările. Eliminați imaginile nedorite din raport.
PDF și stocare|Verificați limba, datele și fotografiile în previzualizare. Denumirea PDF-ului de hidroizolație conține titlul și detaliul șantierului. Țara nu se tipărește. Salvați și partajați PDF-ul din Android.
Șabloane|Reutilizați datele pregătite. Verificați șantierul, datele, materialele, limba și rezultatul. Șabloanele personale nu se distribuie automat.
Dosar partajat Google Drive|Proprietarul creează dosarul și acordă colegilor drept de citire și editare. Gestionați accesul în Google Drive.
PDF-uri partajate|Alegeți dosarul și deschideți PDF-urile finale în Setări → Google Drive. Încărcați-le prin aplicația Google Drive. Rapoartele editabile, fotografiile și șabloanele nu sunt sincronizate.
Copii de siguranță private|Salvați sau restaurați ZIP-ul din Setări → Google Drive → Copii de siguranță personale. După confirmare, restaurarea înlocuiește datele actuale. Creați întâi o copie privată nouă.
Lucru offline|Premium adaugă catalogul de materiale, lucrul fără internet și reclame și copiile private din Setări → Google Drive.
Ștergerea rapoartelor|Verificați că documentul nu mai este necesar înainte de ștergere. Ștergerea locală nu elimină neapărat copia din cloud. Gestionați accesul colegilor în Google Drive.
Întrebări frecvente|Pe telefonul nou restaurați ZIP-ul și selectați din nou dosarul PDF. Dacă nu se deschide, verificați conexiunea, contul Google și permisiunile dosarului.
Responsabilitate|Aplicația documentează lucrările, nu înlocuiește judecata profesională, reglementările sau instrucțiunile producătorilor. Utilizatorul răspunde de corectitudinea datelor.
Recomandări|Verificați PDF-ul înainte de partajare și faceți o copie privată înainte de dezinstalare."""

internal val pendingHungarianUserGuide="""Vízszigetelési ellenőrzés|Válassza a vízszigetelési jegyzőkönyvet. Rögzítse az aljzatot, körülményeket, anyagokat, fogyást, száraz rétegvastagságot, eredményt és fényképeket. Ellenőrizze a gyártó aktuális utasításait.
Cél|A Tarkastus Pro építési ellenőrzési jegyzőkönyvek létrehozására, tárolására és megosztására szolgál.
Első indítás és nyelvek|Válassza ki a felület nyelvét. Az alapértelmezés angol. A PDF nyelve külön módosítható. A beírt szöveg nem fordul le automatikusan. Az építkezés országa a nyelvtől függetlenül határozza meg a referenciaprofilt és katalógusokat.
Premium · Google Play|A Google Drive-hoz internet és Google Playen fizetett Premium-előfizetés kell. Tarkastus-fiók nem szükséges.
Biometrikus zárolás|Támogatott eszközökön biometrikus védelem használható.
Kezdőképernyő|Válasszon vízszigetelési, tűzgátló lezárási, nedvességi vagy szabad formátumú jelentést. A helyszín záródokumentumában jelölje ki és rendezze sorba a mentett jelentéseket, hogy egyetlen tartalomjegyzékes PDF készüljön.
Tűzgátló lezárások|Válassza a szerelést vagy az ellenőrzést és karbantartást. Minden átvezetéshez rögzítse a tervet, igazolásokat, tényleges adatokat, előtte-utána képeket és számozott rajzokat. Az ellenőr határozza meg az eredményt. A katalógus nem igazolja a rendszer megfelelőségét. A sablon nem másolja a tényleges méréseket és jóváhagyásokat.
Nedvesség|Válassza ki a célt és módszert. Adja meg a mérési pontokat, ismételt méréseket, skálát, mélységet, műszert és körülményeket. RH-határérték összehasonlítása előtt ellenőrizze a forrást és bizonytalanságot. A grafikon csak összehasonlítható sorozatokat mutat; a terv színe nem jóváhagyás.
Kezdeti beállítás|Adja meg a cég és ellenőr adatait, elérhetőségeket, logót, aláírást, fejlécet, láblécet, megrendelőket és helyszíneket. Logó és aláírás fájlból tölthető be. Az üres opcionális mezők kimaradnak a PDF-ből.
Megrendelők és helyszínek|Mentse el a rendszeres megrendelőket és helyszíneket. Új jegyzőkönyvnél válassza ki a helyszínt, és szükség esetén módosítsa például a lakásszámot.
Fényképek|Használja a kamerát vagy galériát. Ellenőrizze, hogy a képek a helyszínhez és megfigyelésekhez tartoznak. Távolítsa el a felesleges képeket a jegyzőkönyvből.
PDF és tárolás|Az előnézetben ellenőrizze a nyelvet, az adatokat és a képeket. A vízszigetelési PDF neve a jelentés címét és a helyszín pontosítását tartalmazza. Az ország nem kerül a dokumentumba. Mentse és ossza meg Androidon.
Sablonok|Használja újra az előkészített adatokat. Ellenőrizze a helyszínt, dátumokat, anyagokat, nyelvet és eredményt. A személyes sablonok nem osztódnak meg automatikusan.
Megosztott Google Drive-mappa|A tulajdonos létrehozza a mappát, olvasási és szerkesztési jogot ad a kollégáknak. A hozzáférést a Google Drive-ban kezelje.
Megosztott PDF-ek|A Beállítások → Google Drive menüben válasszon mappát, és nyissa meg a kész PDF-eket. Feltöltéshez használja a Google Drive alkalmazást. A szerkeszthető jelentések, képek és sablonok nem szinkronizálódnak.
Személyes mentések|A ZIP mentése és visszaállítása: Beállítások → Google Drive → Személyes biztonsági mentések. A jóváhagyott visszaállítás lecseréli az aktuális adatokat. Előbb készítsen friss privát mentést.
Offline használat|A Premium anyagkatalógust, offline és reklámmentes munkát, valamint privát mentéseket kínál a Beállítások → Google Drive menüben.
Törlés|Törlés előtt győződjön meg arról, hogy a dokumentum nem szükséges. A helyi törlés nem feltétlenül törli a felhőmásolatot. A kollégák hozzáférését a Google Drive-ban kezelje.
Gyakori kérdések|Új telefonon állítsa vissza a ZIP-et, és válassza ki újra a PDF-mappát. Ha nem nyílik meg, ellenőrizze a kapcsolatot, a Google-fiókot és a mappa jogosultságait.
Felelősség|Az alkalmazás dokumentálja a munkát, nem helyettesíti a szakmai döntést, előírásokat vagy gyártói utasításokat. Az adatok pontosságáért a felhasználó felel.
Ajánlások|Megosztás előtt ellenőrizze a PDF-et, eltávolítás előtt pedig készítsen privát mentést."""

internal val pendingSlovakUserGuide="""Kontrola hydroizolácie|Zvoľte protokol kontroly hydroizolácie. Zaznamenajte podklady, podmienky, materiály, spotrebu, hrúbku suchej vrstvy, výsledok a fotografie. Overte aktuálne pokyny výrobcu.
Účel|Tarkastus Pro slúži na vytváranie, ukladanie a zdieľanie stavebných kontrolných protokolov.
Prvé spustenie a jazyky|Vyberte jazyk rozhrania. Predvolená je angličtina. Jazyk PDF možno meniť nezávisle. Vlastný text sa neprekladá. Krajina stavby určuje referenčný profil a katalógy nezávisle od jazyka.
Premium · Google Play|Google Drive vyžaduje internet a platené predplatné Premium cez Google Play. Účet Tarkastus nie je potrebný.
Biometrický zámok|Podporované zariadenia umožňujú biometrickú ochranu.
Úvodná obrazovka|Vyberte protokol o hydroizolácii, požiarnych upchávkach, vlhkosti alebo voľný protokol. V záverečnom dokumente stavby vyberte a zoraďte uložené protokoly a vytvorte jeden súbor PDF s obsahom.
Požiarne upchávky|Vyberte montáž alebo kontrolu a údržbu. Pri každom prestupe zaznamenajte projekt, doklady, skutočné merania, fotografie pred a po a očíslovaný plán. Výsledok určí kontrolujúca osoba. Katalóg nenahrádza dôkaz o požiarnej odolnosti. Šablóny neprenášajú merania a schválenia.
Vlhkosť|Vyberte účel a metódu. Zaznamenajte body, opakované merania, stupnicu, hĺbku, prístroj a podmienky. Pred porovnaním RH overte zdroj a neistotu. Grafy porovnávajú len porovnateľné série; farba v pláne neznamená schválenie.
Úvodné nastavenie|Zadajte údaje firmy a kontrolujúcej osoby, kontakty, logo, podpis, záhlavie, pätu, objednávateľov a stavby. Logo a podpis načítajte zo súboru. Prázdne voliteľné polia sa v PDF nezobrazujú.
Objednávatelia a stavby|Uložte pravidelných objednávateľov a stavby. Pri vytváraní protokolu vyberte stavbu a upravte napríklad číslo bytu.
Fotografie|Použite fotoaparát alebo galériu. Overte, že snímky patria k stavbe a zisteniam. Nepotrebné fotografie odstráňte z protokolu.
PDF a ukladanie|V náhľade skontrolujte jazyk, údaje a fotografie. Názov PDF kontroly hydroizolácie obsahuje názov protokolu a spresnenie stavby. Krajina sa netlačí. Uložte a zdieľajte PDF cez Android.
Šablóny|Opakovane použite pripravené údaje. Overte stavbu, dátumy, materiály, jazyk a výsledok. Osobné šablóny sa automaticky nezdieľajú.
Zdieľaný priečinok Google Drive|Vlastník vytvorí priečinok a udelí kolegom právo čítať a upravovať. Prístup spravujte v Google Drive.
Zdieľané súbory PDF|V Nastavenia → Google Drive vyberte priečinok a otvárajte hotové PDF. Nahrávajte ich v aplikácii Google Drive. Upraviteľné protokoly, fotografie a šablóny sa nesynchronizujú.
Súkromné zálohy|Uložte alebo obnovte ZIP v Nastavenia → Google Drive → Osobné zálohy. Obnova po potvrdení nahradí aktuálne údaje. Najprv vytvorte novú súkromnú kópiu.
Práca offline|Premium pridáva katalóg materiálov, prácu bez internetu a reklám a súkromné zálohy v časti Nastavenia → Google Drive.
Odstraňovanie|Pred odstránením overte, že dokument už nepotrebujete. Odstránenie miestneho súboru nemusí odstrániť cloudovú kópiu. Prístup kolegov spravujte v Google Drive.
Časté otázky|Na novom telefóne obnovte ZIP a znova vyberte priečinok PDF. Ak sa neotvorí, overte pripojenie, účet Google a oprávnenia k priečinku.
Zodpovednosť|Aplikácia dokumentuje prácu, nenahrádza odborný úsudok, predpisy ani pokyny výrobcov. Za správnosť údajov zodpovedá používateľ.
Odporúčania|Pred zdieľaním skontrolujte PDF a pred odinštalovaním vytvorte súkromnú zálohu."""

internal val pendingGreekUserGuide="""Έλεγχος στεγάνωσης|Επιλέξτε την ειδική έκθεση στεγάνωσης. Καταγράψτε υποστρώματα, συνθήκες, υλικά, κατανάλωση, πάχος ξηρής στρώσης, αποτέλεσμα και φωτογραφίες. Ελέγξτε τις ισχύουσες οδηγίες του κατασκευαστή.
Σκοπός|Το Tarkastus Pro δημιουργεί, αποθηκεύει και κοινοποιεί εκθέσεις επιθεώρησης κατασκευών.
Πρώτη χρήση και γλώσσες|Επιλέξτε τη γλώσσα διεπαφής. Προεπιλογή είναι τα αγγλικά. Η γλώσσα του PDF αλλάζει ανεξάρτητα. Το κείμενο του χρήστη δεν μεταφράζεται αυτόματα. Η χώρα του έργου καθορίζει τα προφίλ αναφοράς και τους καταλόγους ανεξάρτητα από τη γλώσσα.
Premium · Google Play|Το Google Drive απαιτεί διαδίκτυο και συνδρομή Premium επί πληρωμή μέσω Google Play. Δεν χρειάζεται λογαριασμός Tarkastus.
Βιομετρικό κλείδωμα|Οι συμβατές συσκευές υποστηρίζουν βιομετρική προστασία.
Αρχική οθόνη|Επιλέξτε έκθεση στεγάνωσης, πυροφραγών, υγρασίας ή ελεύθερης μορφής. Στο τελικό έγγραφο του έργου, επιλέξτε και ταξινομήστε τις αποθηκευμένες εκθέσεις για να δημιουργήσετε ένα PDF με πίνακα περιεχομένων.
Πυροφραγές|Επιλέξτε εγκατάσταση ή επιθεώρηση και συντήρηση. Για κάθε διέλευση καταγράψτε μελέτη, τεκμηρίωση, πραγματικές μετρήσεις, φωτογραφίες πριν και μετά και αριθμημένα σχέδια. Ο επιθεωρητής καθορίζει το αποτέλεσμα. Ο κατάλογος δεν αποδεικνύει έγκριση. Τα πρότυπα δεν αντιγράφουν πραγματικές μετρήσεις ή εγκρίσεις.
Υγρασία|Επιλέξτε σκοπό και μέθοδο. Προσθέστε σημεία και επαναληπτικές μετρήσεις με κλίμακα, βάθος, όργανο και συνθήκες. Ελέγξτε πηγή και αβεβαιότητα πριν από σύγκριση RH. Τα διαγράμματα συγκρίνουν μόνο συγκρίσιμες σειρές. Το χρώμα στο σχέδιο δεν σημαίνει έγκριση.
Αρχική ρύθμιση|Εισαγάγετε στοιχεία εταιρείας και επιθεωρητή, επαφές, λογότυπο, υπογραφή, κεφαλίδα, υποσέλιδο, πελάτες και έργα. Φορτώστε λογότυπο και υπογραφή από αρχεία. Τα κενά προαιρετικά πεδία παραλείπονται από το PDF.
Πελάτες και έργα|Αποθηκεύστε τους τακτικούς πελάτες και έργα. Επιλέξτε έργο κατά τη δημιουργία έκθεσης και ενημερώστε λεπτομέρειες όπως τον αριθμό διαμερίσματος.
Φωτογραφίες|Χρησιμοποιήστε την κάμερα ή τη συλλογή. Ελέγξτε ότι οι εικόνες αντιστοιχούν στο έργο και στις παρατηρήσεις. Αφαιρέστε ανεπιθύμητες εικόνες.
PDF και αποθήκευση|Ελέγξτε τη γλώσσα, τα στοιχεία και τις φωτογραφίες στην προεπισκόπηση. Το όνομα του PDF στεγάνωσης περιλαμβάνει τον τίτλο και τη διευκρίνιση του έργου. Η χώρα δεν εκτυπώνεται. Αποθηκεύστε και κοινοποιήστε το PDF μέσω Android.
Πρότυπα|Χρησιμοποιήστε ξανά τα προετοιμασμένα στοιχεία. Ελέγξτε έργο, ημερομηνίες, υλικά, γλώσσα και αποτέλεσμα. Τα προσωπικά πρότυπα δεν κοινοποιούνται αυτόματα.
Κοινός φάκελος Google Drive|Ο κάτοχος δημιουργεί φάκελο και δίνει δικαιώματα ανάγνωσης και επεξεργασίας στους συναδέλφους. Διαχειριστείτε την πρόσβαση στο Google Drive.
Κοινόχρηστα PDF|Στις Ρυθμίσεις → Google Drive, επιλέξτε τον φάκελο και ανοίξτε τα τελικά PDF. Μεταφορτώστε τα από την εφαρμογή Google Drive. Οι επεξεργάσιμες εκθέσεις, φωτογραφίες και πρότυπα δεν συγχρονίζονται.
Ιδιωτικά αντίγραφα ασφαλείας|Αποθηκεύστε ή επαναφέρετε ZIP από Ρυθμίσεις → Google Drive → Προσωπικά αντίγραφα ασφαλείας. Μετά την επιβεβαίωση η επαναφορά αντικαθιστά τα τρέχοντα δεδομένα. Δημιουργήστε πρώτα νέο προσωπικό αντίγραφο.
Χρήση εκτός σύνδεσης|Το Premium προσθέτει κατάλογο υλικών, εργασία εκτός σύνδεσης και χωρίς διαφημίσεις και ιδιωτικά αντίγραφα στις Ρυθμίσεις → Google Drive.
Διαγραφή εκθέσεων|Βεβαιωθείτε ότι δεν χρειάζεστε το έγγραφο πριν το διαγράψετε. Η τοπική διαγραφή δεν διαγράφει απαραίτητα το αντίγραφο cloud. Διαχειριστείτε την πρόσβαση συναδέλφων στο Google Drive.
Συχνές ερωτήσεις|Στο νέο τηλέφωνο επαναφέρετε το ZIP και επιλέξτε ξανά τον φάκελο PDF. Αν δεν ανοίγει, ελέγξτε τη σύνδεση, τον λογαριασμό Google και τα δικαιώματα του φακέλου.
Ευθύνη|Η εφαρμογή τεκμηριώνει την εργασία, αλλά δεν αντικαθιστά την επαγγελματική κρίση, τους κανονισμούς ή τις οδηγίες κατασκευαστών. Ο χρήστης ευθύνεται για την ακρίβεια των δεδομένων.
Συστάσεις|Ελέγξτε το PDF πριν το κοινοποιήσετε και κρατήστε προσωπικό αντίγραφο πριν την απεγκατάσταση."""

internal val pendingBulgarianUserGuide="""Проверка на хидроизолация|Изберете специализирания протокол. Запишете основите, условията, материалите, разхода, дебелината на сухия слой, резултата и снимките. Проверете актуалните инструкции на производителя.
Цел|Tarkastus Pro създава, съхранява и споделя протоколи за строителни проверки.
Първо стартиране и езици|Изберете език на интерфейса. По подразбиране е английски. Езикът на PDF се променя отделно. Въведеният текст не се превежда автоматично. Държавата на обекта определя референтните профили и каталозите независимо от езика.
Premium · Google Play|Google Drive изисква интернет и платен абонамент Premium през Google Play. Не е необходим акаунт в Tarkastus.
Биометрично заключване|Поддържаните устройства позволяват биометрична защита.
Начален екран|Изберете протокол за хидроизолация, противопожарни уплътнения, влажност или свободен отчет. Във финалния документ за обекта изберете и подредете запазените отчети, за да създадете един PDF със съдържание.
Противопожарни уплътнения|Изберете монтаж или проверка и поддръжка. За всяко преминаване документирайте проекта, доказателствата, действителните измервания, снимки преди и след и номерирани планове. Инспекторът определя резултата. Каталогът не доказва одобрение. Шаблоните не копират действителни измервания или одобрения.
Влажност|Изберете целта и метода. Добавете точки и повторни измервания със скала, дълбочина, уред и условия. Проверете източника и неопределеността преди сравнение на RH. Графиките сравняват само съпоставими серии. Цветът на плана не означава одобрение.
Първоначални настройки|Въведете данните за фирмата и инспектора, контакти, лого, подпис, колонтитули, възложители и обекти. Заредете лого и подпис от файлове. Празните незадължителни полета се пропускат в PDF.
Възложители и обекти|Запазете редовните възложители и обекти. Изберете обект при създаване на протокол и променете например номера на апартамента.
Снимки|Използвайте камерата или галерията. Проверете дали снимките съответстват на обекта и констатациите. Премахнете ненужните снимки от протокола.
PDF и съхранение|Проверете езика, данните и снимките в прегледа. Името на PDF за хидроизолация съдържа заглавието и уточнението на обекта. Държавата не се отпечатва. Запазете и споделете PDF през Android.
Шаблони|Използвайте отново подготвените данни. Проверете обекта, датите, материалите, езика и резултата. Личните шаблони не се споделят автоматично.
Споделена папка Google Drive|Собственикът създава папка и предоставя права за четене и редактиране на колегите. Управлявайте достъпа в Google Drive.
Споделени PDF файлове|В Настройки → Google Drive изберете папка и отваряйте готовите PDF файлове. Качвайте ги в приложението Google Drive. Редактируемите отчети, снимките и шаблоните не се синхронизират.
Лични резервни копия|Запазете или възстановете ZIP от Настройки → Google Drive → Лични резервни копия. След потвърждение възстановяването заменя текущите данни. Първо направете ново лично копие.
Работа офлайн|Premium добавя каталог на материалите, работа без интернет и реклами и лични копия в Настройки → Google Drive.
Изтриване на протоколи|Преди изтриване проверете дали документът вече не е необходим. Локалното изтриване не премахва непременно облачното копие. Управлявайте достъпа на колегите в Google Drive.
Често задавани въпроси|На нов телефон възстановете ZIP и изберете отново папката с PDF. Ако не се отваря, проверете връзката, акаунта в Google и правата за папката.
Отговорност|Приложението документира работата, но не замества професионалната преценка, нормативите или инструкциите на производителите. Потребителят отговаря за точността на данните.
Препоръки|Проверете PDF преди споделяне и направете лично копие преди деинсталиране."""

internal val pendingCroatianUserGuide="""Kontrola hidroizolacije|Odaberite namjenski izvještaj. Zabilježite podloge, uvjete, materijale, potrošnju, debljinu suhog sloja, rezultat i fotografije. Provjerite aktualne upute proizvođača.
Svrha|Tarkastus Pro izrađuje, pohranjuje i dijeli izvještaje o građevinskim pregledima.
Prvo pokretanje i jezici|Odaberite jezik sučelja. Zadani je engleski. Jezik PDF-a može se mijenjati zasebno. Uneseni tekst ne prevodi se automatski. Država gradilišta određuje referentne profile i kataloge neovisno o jeziku.
Premium · Google Play|Google Drive zahtijeva internet i plaćenu pretplatu Premium putem Google Playa. Račun Tarkastus nije potreban.
Biometrijsko zaključavanje|Podržani uređaji omogućuju biometrijsku zaštitu.
Početni zaslon|Odaberite izvještaj o hidroizolaciji, protupožarnim brtvama ili vlažnosti, ili izvještaj slobodnog formata. U završnom dokumentu gradilišta odaberite i poredajte spremljene izvještaje te izradite jedan PDF sa sadržajem.
Protupožarne brtve|Odaberite ugradnju ili pregled i održavanje. Za svaki prodor dokumentirajte projekt, dokaze, stvarna mjerenja, fotografije prije i poslije te numerirane nacrte. Nadzorna osoba utvrđuje rezultat. Katalog nije dokaz odobrenja. Predlošci ne kopiraju stvarna mjerenja ni odobrenja.
Vlažnost|Odaberite svrhu i metodu. Dodajte točke i ponovljena mjerenja sa skalom, dubinom, uređajem i uvjetima. Prije usporedbe RH provjerite izvor i nesigurnost. Grafovi uspoređuju samo usporedive serije. Boja na nacrtu ne znači odobrenje.
Početne postavke|Unesite podatke tvrtke i nadzorne osobe, kontakte, logotip, potpis, zaglavlje, podnožje, naručitelje i gradilišta. Učitajte logotip i potpis iz datoteka. Prazna neobvezna polja izostavljaju se iz PDF-a.
Naručitelji i gradilišta|Spremite redovite naručitelje i gradilišta. Pri izradi izvještaja odaberite gradilište i izmijenite primjerice broj stana.
Fotografije|Koristite kameru ili galeriju. Provjerite odgovaraju li slike gradilištu i zapažanjima. Uklonite nepotrebne fotografije iz izvještaja.
PDF i pohrana|U pretpregledu provjerite jezik, podatke i fotografije. Naziv PDF-a kontrole hidroizolacije sadrži naslov i detalj objekta. Država se ne ispisuje. Spremite i podijelite PDF putem Androida.
Predlošci|Ponovno upotrijebite pripremljene podatke. Provjerite gradilište, datume, materijale, jezik i rezultat. Osobni predlošci ne dijele se automatski.
Zajednička mapa Google Drive|Vlasnik izrađuje mapu i dodjeljuje kolegama prava čitanja i uređivanja. Upravljajte pristupom u Google Driveu.
Dijeljeni PDF-ovi|U Postavke → Google Drive odaberite mapu i otvorite dovršene PDF-ove. Prenesite ih u aplikaciji Google Drive. Izvještaji koji se mogu uređivati, fotografije i predlošci ne sinkroniziraju se.
Privatne sigurnosne kopije|Spremite ili vratite ZIP u Postavke → Google Drive → Osobne sigurnosne kopije. Nakon potvrde vraćanje zamjenjuje trenutačne podatke. Prvo napravite novu privatnu kopiju.
Rad izvan mreže|Premium dodaje katalog materijala, rad bez interneta i oglasa te privatne kopije u Postavke → Google Drive.
Brisanje izvještaja|Prije brisanja provjerite da dokument više nije potreban. Lokalno brisanje ne briše nužno kopiju u oblaku. Upravljajte pristupom kolega u Google Driveu.
Česta pitanja|Na novom telefonu vratite ZIP i ponovno odaberite mapu PDF-ova. Ako se ne otvara, provjerite vezu, Google račun i dozvole mape.
Odgovornost|Aplikacija dokumentira rad, ali ne zamjenjuje stručnu procjenu, propise ili upute proizvođača. Korisnik odgovara za točnost podataka.
Preporuke|Provjerite PDF prije dijeljenja i napravite privatnu kopiju prije deinstalacije."""

internal val pendingSlovenianUserGuide="""Pregled hidroizolacije|Izberite namensko poročilo. Zabeležite podlage, pogoje, materiale, porabo, debelino suhega sloja, rezultat in fotografije. Preverite veljavna navodila proizvajalca.
Namen|Tarkastus Pro ustvarja, shranjuje in deli poročila o gradbenih pregledih.
Prvi zagon in jeziki|Izberite jezik vmesnika. Privzeta je angleščina. Jezik PDF-ja lahko spremenite ločeno. Vneseno besedilo se ne prevaja samodejno. Država gradbišča določa referenčne profile in kataloge neodvisno od jezika.
Premium · Google Play|Google Drive zahteva internet in plačljivo naročnino Premium prek Google Play. Račun Tarkastus ni potreben.
Biometrično zaklepanje|Podprte naprave omogočajo biometrično zaščito.
Začetni zaslon|Izberite poročilo o hidroizolaciji, požarnih tesnitvah, vlažnosti ali poročilo v prosti obliki. V končnem dokumentu gradbišča izberite in razvrstite shranjena poročila ter ustvarite en PDF s kazalom.
Požarne tesnitve|Izberite vgradnjo ali pregled in vzdrževanje. Za vsak preboj dokumentirajte projekt, dokazila, dejanske meritve, fotografije pred in po ter oštevilčene risbe. Rezultat določi nadzornik. Katalog ni dokaz odobritve. Predloge ne kopirajo dejanskih meritev ali odobritev.
Vlažnost|Izberite namen in metodo. Dodajte točke in ponovne meritve z lestvico, globino, merilnikom in pogoji. Pred primerjavo RH preverite vir in negotovost. Grafi primerjajo le primerljive serije. Barva na risbi ne pomeni odobritve.
Začetne nastavitve|Vnesite podatke podjetja in nadzornika, stike, logotip, podpis, glavo, nogo, naročnike in gradbišča. Logotip in podpis naložite iz datotek. Prazna neobvezna polja se v PDF-ju izpustijo.
Naročniki in gradbišča|Shranite redne naročnike in gradbišča. Pri ustvarjanju poročila izberite gradbišče in spremenite podrobnosti, na primer številko stanovanja.
Fotografije|Uporabite kamero ali galerijo. Preverite, ali slike ustrezajo gradbišču in ugotovitvam. Odstranite nepotrebne fotografije iz poročila.
PDF in shranjevanje|V predogledu preverite jezik, podatke in fotografije. Ime PDF-ja pregleda hidroizolacije vsebuje naslov in podrobnost objekta. Država se ne izpiše. Shranite in delite PDF prek Androida.
Predloge|Ponovno uporabite pripravljene podatke. Preverite gradbišče, datume, materiale, jezik in rezultat. Osebne predloge se ne delijo samodejno.
Skupna mapa Google Drive|Lastnik ustvari mapo in sodelavcem dodeli pravice branja in urejanja. Dostop upravljajte v storitvi Google Drive.
PDF-ji v skupni rabi|V Nastavitve → Google Drive izberite mapo in odprite dokončane PDF-je. Naložite jih v aplikaciji Google Drive. Uredljiva poročila, fotografije in predloge se ne sinhronizirajo.
Zasebne varnostne kopije|Shranite ali obnovite ZIP v Nastavitve → Google Drive → Osebne varnostne kopije. Potrjena obnova zamenja trenutne podatke. Najprej ustvarite novo zasebno kopijo.
Delo brez povezave|Premium doda katalog materialov, delo brez interneta in oglasov ter zasebne kopije v Nastavitve → Google Drive.
Brisanje poročil|Pred brisanjem preverite, da dokumenta ne potrebujete več. Lokalno brisanje ne izbriše nujno kopije v oblaku. Dostop sodelavcev upravljajte v storitvi Google Drive.
Pogosta vprašanja|Na novem telefonu obnovite ZIP in znova izberite mapo PDF. Če se ne odpre, preverite povezavo, Google Račun in dovoljenja mape.
Odgovornost|Aplikacija dokumentira delo, ne nadomešča pa strokovne presoje, predpisov ali navodil proizvajalcev. Uporabnik odgovarja za točnost podatkov.
Priporočila|Pred deljenjem preglejte PDF in pred odstranitvijo aplikacije naredite zasebno kopijo."""

internal val pendingUkrainianUserGuide="""Контроль гідроізоляції|Виберіть спеціалізований звіт. Запишіть основи, умови, матеріали, витрату, товщину сухого шару, результат і фотографії. Перевірте актуальні інструкції виробника.
Призначення|Tarkastus Pro створює, зберігає та поширює звіти про будівельні огляди.
Перший запуск і мови|Виберіть мову інтерфейсу. Типова мова — англійська. Мову PDF можна змінювати окремо. Введений текст автоматично не перекладається. Країна об’єкта визначає довідкові профілі й каталоги незалежно від мови.
Premium · Google Play|Для Google Drive потрібні інтернет і платна підписка Premium через Google Play. Обліковий запис Tarkastus не потрібен.
Біометричне блокування|Сумісні пристрої підтримують біометричний захист.
Головний екран|Виберіть контроль гідроізоляції, звіт про протипожежні ущільнення, вологість або звіт у довільній формі. У підсумковому документі об’єкта виберіть і впорядкуйте збережені звіти, щоб створити один PDF зі змістом.
Протипожежні ущільнення|Виберіть монтаж або огляд і технічне обслуговування. Для кожної проходки документуйте проєкт, докази, фактичні вимірювання, фото до і після та нумеровані плани. Результат визначає інспектор. Каталог не підтверджує схвалення системи. Шаблони не копіюють фактичні вимірювання та схвалення.
Вологість|Виберіть мету й метод. Додайте точки й повторні вимірювання зі шкалою, глибиною, приладом та умовами. Перед порівнянням RH перевірте джерело й невизначеність. Графіки порівнюють лише порівнянні серії. Колір на плані не означає схвалення.
Початкове налаштування|Введіть дані підприємства й інспектора, контакти, логотип, підпис, колонтитули, замовників та об’єкти. Завантажте логотип і підпис із файлів. Порожні необов’язкові поля не відображаються в PDF.
Замовники й об’єкти|Збережіть постійних замовників та об’єкти. Під час створення звіту виберіть об’єкт і змініть деталі, наприклад номер квартири.
Фотографії|Використовуйте камеру або галерею. Перевірте, чи відповідають зображення об’єкту й зауваженням. Видаліть непотрібні фото зі звіту.
PDF і зберігання|У попередньому перегляді перевірте мову, дані й фотографії. Назва PDF контролю гідроізоляції містить назву звіту й уточнення об’єкта. Країна не друкується. Збережіть PDF і поділіться ним через Android.
Шаблони|Повторно використовуйте підготовлені дані. Перевірте об’єкт, дати, матеріали, мову й результат. Особисті шаблони не поширюються автоматично.
Спільна папка Google Drive|Власник створює папку й надає колегам права читання та редагування. Керуйте доступом у Google Drive.
Спільні PDF|У Налаштування → Google Drive виберіть папку й відкривайте готові PDF. Завантажуйте їх через застосунок Google Drive. Редаговані звіти, фотографії та шаблони не синхронізуються.
Особисті резервні копії|Збережіть або відновіть ZIP у Налаштування → Google Drive → Особисті резервні копії. Після підтвердження відновлення замінює поточні дані. Спершу зробіть нову приватну копію.
Робота офлайн|Premium додає каталог матеріалів, роботу без інтернету й реклами та приватні копії в розділі Налаштування → Google Drive.
Видалення звітів|Перед видаленням перевірте, чи документ більше не потрібен. Локальне видалення не обов’язково видаляє хмарну копію. Керуйте доступом колег у Google Drive.
Поширені запитання|На новому телефоні відновіть ZIP і знову виберіть папку PDF. Якщо вона не відкривається, перевірте підключення, обліковий запис Google і права на папку.
Відповідальність|Застосунок документує роботу, але не замінює професійного судження, норм чи інструкцій виробників. За точність даних відповідає користувач.
Рекомендації|Перевірте PDF перед поширенням і зробіть особисту копію перед видаленням застосунку."""

internal val pendingIcelandicUserGuide="""Skoðun vatnsþéttingar|Veldu sérstaka vatnsþéttingarskýrslu. Skráðu undirlag, aðstæður, efni, efnismagn, þykkt þurrar himnu, niðurstöðu og ljósmyndir. Athugaðu gildandi leiðbeiningar framleiðanda.
Tilgangur|Tarkastus Pro býr til, geymir og deilir skoðunarskýrslum vegna byggingarframkvæmda.
Fyrsta ræsing og tungumál|Veldu tungumál viðmóts. Enska er sjálfgefin. Tungumáli PDF-skjals má breyta sjálfstætt. Innsláttur þýðist ekki sjálfkrafa. Land verkstaðar ræður viðmiðunarsniðum og vörulistum óháð tungumáli.
Premium · Google Play|Google Drive krefst netsambands og greiddrar Premium-áskriftar í Google Play. Tarkastus-reikningur er óþarfur.
Líffræðileg læsing|Studd tæki bjóða lífkennissannvottun.
Heimaskjár|Veldu skýrslu um vatnsþéttingu, brunaþéttingu, raka eða skýrslu á frjálsu formi. Í lokaskjali verksins velurðu og raðar vistuðum skýrslum og býrð til eitt PDF-skjal með efnisyfirliti.
Brunaþéttingar|Veldu uppsetningu eða skoðun og viðhald. Skráðu hönnun, sönnunargögn, raunmælingar, ljósmyndir fyrir og eftir og númeraðar teikningar fyrir hvert gegnumtak. Eftirlitsmaður ákveður niðurstöðu. Vörulisti sannar ekki samþykki kerfis. Sniðmát afrita ekki raunmælingar eða samþykki.
Raki|Veldu tilgang og mæliaðferð. Bættu við mælipunktum og endurteknum mælingum með kvarða, dýpt, tæki og aðstæðum. Athugaðu heimild og óvissu fyrir samanburð RH. Gröf bera aðeins saman samanburðarhæfar raðir. Litur á teikningu táknar ekki samþykki.
Upphafsstillingar|Sláðu inn upplýsingar um fyrirtæki og eftirlitsmann, tengiliði, merki, undirskrift, haus, fót, verkkaupa og verkstaði. Hlaðið upp merki og undirskrift úr skrám. Auðum valfrjálsum reitum er sleppt í PDF.
Verkkaupar og verkstaðir|Vistaðu reglulega verkkaupa og verkstaði. Veldu verkstað við skýrslugerð og breyttu nánari upplýsingum, til dæmis íbúðarnúmeri.
Ljósmyndir|Notaðu myndavél eða myndasafn. Gakktu úr skugga um að myndir eigi við verkstað og athuganir. Fjarlægðu óþarfa myndir úr skýrslunni.
PDF og geymsla|Athugaðu tungumál, gögn og ljósmyndir í forskoðun. Skráarheiti vatnsþéttingar inniheldur heiti skýrslu og nánari lýsingu verkstaðar. Landið er ekki prentað. Vistaðu og deildu PDF með Android.
Sniðmát|Endurnýttu undirbúin gögn. Athugaðu verkstað, dagsetningar, efni, tungumál og niðurstöðu. Persónulegum sniðmátum er ekki deilt sjálfkrafa.
Sameiginleg Google Drive-mappa|Eigandi býr til möppu og veitir samstarfsfólki les- og ritheimildir. Stjórnaðu aðgangi í Google Drive.
Sameiginleg PDF-skjöl|Í Stillingar → Google Drive velurðu möppu og opnar fullbúin PDF-skjöl. Hladdu þeim upp í Google Drive-forritinu. Breytanlegar skýrslur, myndir og sniðmát samstillast ekki.
Persónuleg öryggisafrit|Vistaðu eða endurheimtu ZIP í Stillingar → Google Drive → Persónuleg öryggisafrit. Endurheimt skiptir út núverandi gögnum eftir staðfestingu. Taktu fyrst nýtt einkaafrit.
Notkun án nets|Premium bætir við efnisskrá, vinnu án nets og auglýsinga og einkafritum í Stillingar → Google Drive.
Eyðing skýrslna|Gakktu úr skugga um að skjalið sé ekki lengur nauðsynlegt áður en þú eyðir því. Staðbundin eyðing eyðir ekki endilega skýjaafritinu. Stjórnaðu aðgangi samstarfsfólks í Google Drive.
Algengar spurningar|Í nýjum síma endurheimtirðu ZIP og velur PDF-möppuna aftur. Ef hún opnast ekki skaltu athuga tengingu, Google-reikning og heimildir.
Ábyrgð|Forritið skráir vinnu en kemur ekki í stað faglegrar dómgreindar, byggingarreglna eða leiðbeininga framleiðenda. Notandi ber ábyrgð á réttmæti gagna.
Ráðleggingar|Athugaðu PDF áður en þú deilir og taktu einkaafrit áður en þú fjarlægir forritið."""

internal val pendingUserGuidesByLanguage=mapOf(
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
