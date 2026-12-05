package fi.vladi.valvontapoytakirja

/** Staged translations: do not expose a locale in AppLanguage until every editor, resource and PDF is ready. */
internal val pendingEuropeanLanguageNames=linkedMapOf(
    "pt" to "Português",
    "cs" to "Čeština",
    "ro" to "Română",
    "hu" to "Magyar",
    "el" to "Ελληνικά",
    "sk" to "Slovenčina",
    "bg" to "Български",
    "hr" to "Hrvatski",
    "sl" to "Slovenščina",
    "uk" to "Українська",
    "is" to "Íslenska"
)
internal val pendingEuropeanLanguageFlags=mapOf(
    "pt" to "🇵🇹",
    "cs" to "🇨🇿",
    "ro" to "🇷🇴",
    "hu" to "🇭🇺",
    "el" to "🇬🇷",
    "sk" to "🇸🇰",
    "bg" to "🇧🇬",
    "hr" to "🇭🇷",
    "sl" to "🇸🇮",
    "uk" to "🇺🇦",
    "is" to "🇮🇸"
)

internal val pendingCountryTranslations=mapOf(
    "pt" to "País da obra|Manual / não especificado|Versão do perfil de referência|Apenas para referência. Verifique as normas locais, o projeto e as instruções dos produtos; não há conformidade automática.|Não existe referência local verificada para este tipo de relatório.|Alterar país / referências?|As medições são mantidas; os valores de referência, a validação e a assinatura anteriores podem ser repostos.|Confirmar|Cancelar|Predefinição apenas para novos relatórios",
    "cs" to "Země stavby|Ruční režim / neurčeno|Verze referenčního profilu|Pouze pro informaci. Ověřte místní předpisy, projekt a pokyny k výrobkům; nejde o automatické potvrzení shody.|Pro tento typ protokolu není ověřený místní zdroj.|Změnit zemi / podklady?|Naměřené hodnoty zůstanou zachovány; předchozí požadavky, ověření a podpis mohou být zrušeny.|Potvrdit|Zrušit|Výchozí pouze pro nové protokoly",
    "ro" to "Țara șantierului|Manual / nespecificat|Versiunea profilului de referință|Doar ca referință. Verificați reglementările locale, proiectul și instrucțiunile produselor; conformitatea nu este stabilită automat.|Nu există o referință locală verificată pentru acest tip de raport.|Schimbați țara / referințele?|Măsurătorile se păstrează; valorile cerințelor, verificarea și semnătura anterioare pot fi resetate.|Confirmați|Anulați|Implicit doar pentru rapoarte noi",
    "hu" to "Az építkezés országa|Kézi / nincs megadva|Hivatkozási profil verziója|Csak tájékoztatásul. Ellenőrizze a helyi előírásokat, a tervet és a termékutasításokat; nincs automatikus megfelelőség.|Ehhez a jegyzőkönyvtípushoz nincs ellenőrzött helyi hivatkozás.|Ország / hivatkozások módosítása?|A mérések megmaradnak; a korábbi követelményértékek, ellenőrzés és aláírás törlődhetnek.|Megerősítés|Mégse|Alapértelmezés csak új jegyzőkönyveknél",
    "el" to "Χώρα του έργου|Χειροκίνητα / δεν ορίστηκε|Έκδοση προφίλ αναφοράς|Μόνο ως αναφορά. Ελέγξτε τους τοπικούς κανόνες, τη μελέτη και τις οδηγίες προϊόντων· δεν υπάρχει αυτόματη πιστοποίηση συμμόρφωσης.|Δεν υπάρχει επαληθευμένη τοπική αναφορά για αυτόν τον τύπο έκθεσης.|Αλλαγή χώρας / αναφορών;|Οι μετρήσεις διατηρούνται· οι προηγούμενες τιμές απαιτήσεων, η επαλήθευση και η υπογραφή ενδέχεται να μηδενιστούν.|Επιβεβαίωση|Ακύρωση|Προεπιλογή μόνο για νέες εκθέσεις",
    "sk" to "Krajina stavby|Ručne / neurčené|Verzia referenčného profilu|Len informatívne. Overte miestne predpisy, projekt a pokyny k výrobkom; nejde o automatické potvrdenie zhody.|Pre tento typ protokolu nie je overený miestny zdroj.|Zmeniť krajinu / podklady?|Merania zostanú zachované; predchádzajúce požiadavky, overenie a podpis sa môžu zrušiť.|Potvrdiť|Zrušiť|Predvolené len pre nové protokoly",
    "bg" to "Държава на строителния обект|Ръчно / не е посочено|Версия на референтния профил|Само за справка. Проверете местните изисквания, проекта и инструкциите за продуктите; няма автоматично потвърждение за съответствие.|Няма проверен местен източник за този вид протокол.|Промяна на държавата / източниците?|Измерванията се запазват; предишните изисквания, проверката и подписът могат да бъдат нулирани.|Потвърждаване|Отказ|По подразбиране само за нови протоколи",
    "hr" to "Država gradilišta|Ručno / nije navedeno|Verzija referentnog profila|Samo informativno. Provjerite lokalne propise, projekt i upute za proizvode; nema automatske potvrde sukladnosti.|Nema provjerenog lokalnog izvora za ovu vrstu izvještaja.|Promijeniti državu / izvore?|Mjerenja ostaju sačuvana; prethodne zahtijevane vrijednosti, provjera i potpis mogu se poništiti.|Potvrdi|Odustani|Zadano samo za nove izvještaje",
    "sl" to "Država gradbišča|Ročno / ni določeno|Različica referenčnega profila|Samo za informacijo. Preverite lokalne predpise, projekt in navodila za izdelke; skladnost ni samodejno potrjena.|Za to vrsto poročila ni preverjenega lokalnega vira.|Spremeniti državo / vire?|Meritve se ohranijo; prejšnje zahtevane vrednosti, preverjanje in podpis se lahko ponastavijo.|Potrdi|Prekliči|Privzeto samo za nova poročila",
    "uk" to "Країна будівельного об’єкта|Вручну / не зазначено|Версія довідкового профілю|Лише для довідки. Перевірте місцеві норми, проєкт та інструкції до виробів; відповідність не підтверджується автоматично.|Для цього типу звіту немає перевіреного місцевого джерела.|Змінити країну / джерела?|Вимірювання зберігаються; попередні вимоги, перевірку й підпис може бути скинуто.|Підтвердити|Скасувати|За замовчуванням лише для нових звітів",
    "is" to "Land framkvæmdar|Handvirkt / ekki tilgreint|Útgáfa viðmiðunarsniðs|Aðeins til viðmiðunar. Athugaðu staðbundnar reglur, hönnun og vöruleiðbeiningar; samræmi er ekki staðfest sjálfkrafa.|Engin staðfest staðbundin heimild fyrir þessa tegund skýrslu.|Breyta landi / heimildum?|Mælingar haldast; fyrri kröfur, yfirferð og undirskrift kunna að verða endurstillt.|Staðfesta|Hætta við|Sjálfgefið aðeins fyrir nýjar skýrslur"
)

internal val pendingCustomTranslations=mapOf(
    "pt" to "Criador de relatórios|Novo modelo|Modelos|Relatórios guardados|Título|Secção|Adicionar secção|Adicionar campo|Nome do campo|Obrigatório|Opções (uma por linha)|Valor predefinido|Guardar modelo|Preencher relatório|Guardar relatório|Exportar PDF|Voltar|Eliminar|Copiar|Subir|Descer|Adicionar imagem|Faltam campos obrigatórios|Guardado|Erro|Texto|Texto longo|Número|Data e hora|Caixa de seleção|Escolha única|Escolha múltipla|Fotografias|Assinatura|Cabeçalho|Tabela",
    "cs" to "Tvůrce protokolů|Nová šablona|Šablony|Uložené protokoly|Název|Oddíl|Přidat oddíl|Přidat pole|Název pole|Povinné|Možnosti (jedna na řádek)|Výchozí hodnota|Uložit šablonu|Vyplnit protokol|Uložit protokol|Exportovat PDF|Zpět|Odstranit|Kopírovat|Nahoru|Dolů|Přidat obrázek|Chybí povinná pole|Uloženo|Chyba|Text|Dlouhý text|Číslo|Datum a čas|Zaškrtávací políčko|Jedna volba|Více voleb|Fotografie|Podpis|Nadpis|Tabulka",
    "ro" to "Creator de rapoarte|Șablon nou|Șabloane|Rapoarte salvate|Titlu|Secțiune|Adăugați secțiune|Adăugați câmp|Numele câmpului|Obligatoriu|Opțiuni (una pe rând)|Valoare implicită|Salvați șablonul|Completați raportul|Salvați raportul|Exportați PDF|Înapoi|Ștergeți|Copiați|Sus|Jos|Adăugați imagine|Lipsesc câmpuri obligatorii|Salvat|Eroare|Text|Text lung|Număr|Dată și oră|Casetă de bifare|Alegere unică|Alegere multiplă|Fotografii|Semnătură|Antet|Tabel",
    "hu" to "Jegyzőkönyvkészítő|Új sablon|Sablonok|Mentett jegyzőkönyvek|Cím|Szakasz|Szakasz hozzáadása|Mező hozzáadása|Mező neve|Kötelező|Lehetőségek (soronként egy)|Alapérték|Sablon mentése|Jegyzőkönyv kitöltése|Jegyzőkönyv mentése|PDF exportálása|Vissza|Törlés|Másolás|Fel|Le|Kép hozzáadása|Hiányzó kötelező mezők|Mentve|Hiba|Szöveg|Hosszú szöveg|Szám|Dátum és idő|Jelölőnégyzet|Egy választás|Több választás|Fényképek|Aláírás|Fejléc|Táblázat",
    "el" to "Δημιουργία εκθέσεων|Νέο πρότυπο|Πρότυπα|Αποθηκευμένες εκθέσεις|Τίτλος|Ενότητα|Προσθήκη ενότητας|Προσθήκη πεδίου|Όνομα πεδίου|Υποχρεωτικό|Επιλογές (μία ανά γραμμή)|Προεπιλεγμένη τιμή|Αποθήκευση προτύπου|Συμπλήρωση έκθεσης|Αποθήκευση έκθεσης|Εξαγωγή PDF|Πίσω|Διαγραφή|Αντιγραφή|Πάνω|Κάτω|Προσθήκη εικόνας|Λείπουν υποχρεωτικά πεδία|Αποθηκεύτηκε|Σφάλμα|Κείμενο|Εκτενές κείμενο|Αριθμός|Ημερομηνία και ώρα|Πλαίσιο επιλογής|Μία επιλογή|Πολλαπλές επιλογές|Φωτογραφίες|Υπογραφή|Επικεφαλίδα|Πίνακας",
    "sk" to "Tvorca protokolov|Nová šablóna|Šablóny|Uložené protokoly|Názov|Sekcia|Pridať sekciu|Pridať pole|Názov poľa|Povinné|Možnosti (jedna na riadok)|Predvolená hodnota|Uložiť šablónu|Vyplniť protokol|Uložiť protokol|Exportovať PDF|Späť|Odstrániť|Kopírovať|Nahor|Nadol|Pridať obrázok|Chýbajú povinné polia|Uložené|Chyba|Text|Dlhý text|Číslo|Dátum a čas|Začiarkavacie políčko|Jedna voľba|Viac možností|Fotografie|Podpis|Nadpis|Tabuľka",
    "bg" to "Създаване на протоколи|Нов шаблон|Шаблони|Запазени протоколи|Заглавие|Раздел|Добавяне на раздел|Добавяне на поле|Име на полето|Задължително|Опции (по една на ред)|Стойност по подразбиране|Запазване на шаблона|Попълване на протокола|Запазване на протокола|Експортиране в PDF|Назад|Изтриване|Копиране|Нагоре|Надолу|Добавяне на изображение|Липсват задължителни полета|Запазено|Грешка|Текст|Дълъг текст|Число|Дата и час|Поле за отметка|Единичен избор|Множествен избор|Снимки|Подпис|Заглавка|Таблица",
    "hr" to "Izrada izvještaja|Novi predložak|Predlošci|Spremljeni izvještaji|Naslov|Odjeljak|Dodaj odjeljak|Dodaj polje|Naziv polja|Obvezno|Opcije (jedna po retku)|Zadana vrijednost|Spremi predložak|Ispuni izvještaj|Spremi izvještaj|Izvezi PDF|Natrag|Izbriši|Kopiraj|Gore|Dolje|Dodaj sliku|Nedostaju obvezna polja|Spremljeno|Pogreška|Tekst|Dugi tekst|Broj|Datum i vrijeme|Potvrdni okvir|Jedan odabir|Višestruki odabir|Fotografije|Potpis|Zaglavlje|Tablica",
    "sl" to "Ustvarjanje poročil|Nova predloga|Predloge|Shranjena poročila|Naslov|Razdelek|Dodaj razdelek|Dodaj polje|Ime polja|Obvezno|Možnosti (ena na vrstico)|Privzeta vrednost|Shrani predlogo|Izpolni poročilo|Shrani poročilo|Izvozi PDF|Nazaj|Izbriši|Kopiraj|Gor|Dol|Dodaj sliko|Manjkajo obvezna polja|Shranjeno|Napaka|Besedilo|Dolgo besedilo|Število|Datum in čas|Potrditveno polje|Ena izbira|Več izbir|Fotografije|Podpis|Glava|Tabela",
    "uk" to "Конструктор звітів|Новий шаблон|Шаблони|Збережені звіти|Назва|Розділ|Додати розділ|Додати поле|Назва поля|Обов’язкове|Варіанти (один на рядок)|Типове значення|Зберегти шаблон|Заповнити звіт|Зберегти звіт|Експортувати PDF|Назад|Видалити|Копіювати|Вгору|Вниз|Додати зображення|Не заповнено обов’язкові поля|Збережено|Помилка|Текст|Довгий текст|Число|Дата й час|Прапорець|Один варіант|Кілька варіантів|Фотографії|Підпис|Заголовок|Таблиця",
    "is" to "Skýrslugerð|Nýtt sniðmát|Sniðmát|Vistaðar skýrslur|Titill|Kafli|Bæta við kafla|Bæta við reit|Heiti reits|Áskilið|Valkostir (einn í hverri línu)|Sjálfgefið gildi|Vista sniðmát|Fylla út skýrslu|Vista skýrslu|Flytja út PDF|Til baka|Eyða|Afrita|Upp|Niður|Bæta við mynd|Áskilda reiti vantar|Vistað|Villa|Texti|Langur texti|Tala|Dagsetning og tími|Gátreitur|Eitt val|Fjölval|Ljósmyndir|Undirskrift|Fyrirsögn|Tafla",
    "nl" to "Rapportbouwer|Nieuw sjabloon|Sjablonen|Opgeslagen rapporten|Titel|Sectie|Sectie toevoegen|Veld toevoegen|Veldnaam|Verplicht|Opties (één per regel)|Standaardwaarde|Sjabloon opslaan|Rapport invullen|Rapport opslaan|Exporteren als PDF|Terug|Verwijderen|Kopiëren|Omhoog|Omlaag|Afbeelding toevoegen|Vul de verplichte velden in|Opgeslagen|Fout|Tekst|Lange tekst|Getal|Datum en tijd|Selectievakje|Eén keuze|Meerdere keuzes|Foto’s|Handtekening|Kop|Tabel"
)

