# BANGER FIT NEW GENERATION — SECURITY

Verze 1.0 | 2026-12-16 | ETAPA 03 | návrh ke schválení

Vstupy: schválené PRODUCT_SPEC.md a ARCHITECTURE.md, související DATA_MODEL.md. Bezpečnostní koncepce je návrh, nikoli výsledek penetračního testu, certifikace nebo ověřené implementace. Neobsahuje skutečné osobní údaje, klíče ani přihlašovací údaje. Vlastník projektu nemá automatický přístup k datům uživatelky.

## 1. Bezpečnostní cíle a hranice důvěry

- SE-01: místní zpracování jako výchozí. Žádné povinné účty, server, reklamy, analytické SDK ani externí AI v MVP.
- SE-02: nejmenší nezbytný rozsah dat a oprávnění; oddělený účel a rozhodnutí uživatelky. Povolení Androidu není totéž co informovaný souhlas.
- SE-03: ochrana dat v klidu a při přenosu, kontrola integrity a původu obsahu a aktualizací.
- SE-04: bezpečné obnovení dat na jiném telefonu bez závislosti na jediném zařízení; žádné výchozí nešifrované cloudové kopie.
- SE-05: společná bezpečnostní pravidla pro doporučení; uživatelka může návrh odmítnout, odpočinout si nebo aktivitu ukončit.
- SE-06: bezpečný vývoj, oddělení dev/test/stable a minimum tajemství. Původní aplikace ani její infrastruktura se nemění.

Důvěryhodné prostředí: app-private sandbox, Android Keystore a podepsaný vlastní kód na podporovaném zařízení. Health Connect je autorizovaný systémový zdroj, jeho obsah není automaticky přesný. Garmin, budoucí ETA, stažené balíčky, exporty, AI odpovědi a obnovené soubory jsou vstupy přes hranici důvěry; vše validovat. OS/zařízení mohou být kompromitovány. Nelze slíbit ochranu proti privilegovanému malwaru, root přístupu, odemčenému napadenému telefonu ani fotografování displeje. Aplikace nebude tvrdit, že sandbox či biometrie samy o sobě představují úplné šifrování.

## 2. Klasifikace údajů

| Třída | Příklady | Výchozí uložení a přístup |
|---|---|---|
| Veřejný obsah | katalog, licence, ověřené ilustrace | verzované balíčky, read-only |
| Technické | verze APK, kód chyby | lokálně, omezená retence, allowlist |
| Soukromé | jméno/alias, plán, preference, vlastní historie | šifrovaná lokální DB, profilová izolace |
| Citlivé | spánek, tep, subjektivní pohoda, zdravotní importy a souhrny | šifrovaná lokální DB, selektivní souhlas a minimalizace |
| Tajemství | DB klíč, backup recovery secret, import token, podpisový klíč | oddělené zabezpečené úložiště podle účelu; nikdy v Git/logu/exportu |

Žádné povinné tělesné měření, detailní zdravotní anamnézy, diagnózy, lékařské dokumenty, identifikátory zařízení mimo skutečnou potřebu, poloha/trasy, kontakty nebo profilování vzhledu. Biometrii vyhodnocuje OS; aplikace nezískává ani neukládá otisky nebo obraz obličeje. Citlivé informace se získávají jen od samotné uživatelky dobrovolně. Majitel, vývojář, AI a testovací prostředí nevidí její data automaticky.

## 3. Threat model a kontrolní opatření

| ID | Riziko | Opatření | Reziduální riziko / priorita |
|---|---|---|---|
| TH-01 | Ztracený nebo půjčený telefon | systémový zámek, šifrování DB, volitelný app lock, skryté náhledy | odemčený telefon a root; vysoká |
| TH-02 | Únik DB/WAL/cache/záloh | app-private soubory, šifrovaná DB, explicitní vyloučení záloh OS, test všech vedlejších souborů | systémové chování a exporty; vysoká |
| TH-03 | Ztráta klíče | přenosná recovery záloha, test jiného zařízení, žádné automatické resetování DB | ztráta recovery secretu i zařízení je nevratná; vysoká |
| TH-04 | Poškozená či podvržená záloha | AEAD, limity, validace, staging, atomická obnova | kompromitované recovery tajemství; vysoká |
| TH-05 | Nechtěný sběr či reimport | účelový opt-in, OS kontrola, import generation, odvolání a purge | externí kopie mimo aplikaci; vysoká |
| TH-06 | Podvržený obsah nebo aktualizace | podpis manifestu/APK, ověření hash, omezení formátů, kompatibilita | kompromitovaný podpisový klíč; vysoká |
| TH-07 | Únik přes log, notifikaci, screenshot nebo hlas | generické oznámení, redakce, žádné raw payloady, volitelný privacy screen | záměrný export, zvuk slyšitelný okolím; střední |
| TH-08 | AI vymyslí či navrhne nevhodnou aktivitu | lokální pravidla, ověřený katalog, validovaný návrh, žádný automatický zápis | omezená přesnost wellness doporučení; vysoká |
| TH-09 | Supply chain / únik klíčů z CI | pinning, dependency review, izolovaný release, minimální oprávnění | zranitelnost upstreamu; vysoká |
| TH-10 | Poškození dat migrací nebo pádem | transakce, test migrací, konzistentní šifrovaná záloha | chyba neodhalená testy; vysoká |
| TH-11 | Přístup jiné aplikace / škodlivý intent | neexportované komponenty, validace vstupů a URI, explicitní záměry | OS zranitelnost; střední |
| TH-12 | Nekontrolované náklady a přenos dat | MVP bez placeného backendu; budoucí serverové limity a souhlas | budoucí změna cen/podmínek; střední |

Před release znovu posoudit model hrozeb; otevřená vysoká rizika blokují zpracování skutečných dat. Ani soukromá APK není výjimkou z technických bezpečnostních bran.

## 4. Šifrování lokálních dat a klíče

Doporučení: Room nad šifrovanou SQLite databází. SQLCipher for Android Community Edition je kandidát, nikoli již integrovaná knihovna. Dodavatel dokumentuje podporu Room a aktualizované možnosti Room 3; konkrétní stabilní kombinaci, licence, nativní ABI, minSdk, podporu 16 KB page size, aktualizace a výkon ověřit ve SPIKE-04/01. Nevolit verzi pouze podle čísla. Pokud kandidát neprojde, zastavit import skutečných údajů a předložit náhradní řešení (např. ověřené šifrování jednotlivých citlivých polí s posouzením metadat/indexů). Nikdy bez vědomého schválení nepřejít na plaintext.

DB klíč: kryptograficky náhodných 256 bitů z OS CSPRNG. Pouze pro tuto databázi, jedinečný pro instalaci a prostředí. Zabalit klíč pomocí AES-GCM klíče v Android Keystore; použít jedinečný nonce podle API a autentizovaný kontext (účel, verze klíče, prostředí). Wrapped key uložit app-private, nikdy do běžné zálohy. Keystore klíč je nepřenositelný mezi telefony. Hardware-backed/StrongBox pokud dostupné a ověřené, nikoli předpokládané. Odemčený DB klíč držet jen po nezbytnou dobu v paměti, best-effort vymazání bufferů, nepromítat do výjimek. Nezapisovat dešifrovanou DB, dočasné soubory, journal/WAL ani náhledy do sdíleného prostoru. Měření a kontrola fyzických souborů součástí gate.

Ochrana uložených dat je nezávislá na volitelné UI bráně. Pro P1 automatický import používá klíč dostupný po odemčení zařízení dle podporovaných OS podmínek; před prvním odemčením po restartu se práce odloží. Biometrické uzamčení aplikace chrání běžný přístup přes UI, nikoliv samo o sobě kryptograficky každý background přístup. Pokud později požadujeme klíč vázaný na každé ověření, automatická práce při zamčení musí být pozastavena; nelze slibovat obě funkce bez posouzení.

Změna klíče: verzování klíčů, rekey nebo nový šifrovaný staging podle ověřené knihovny, transakční přepnutí, záloha a test pádu; neodstraňovat poslední funkční klíč před ověřením. Invalidace Keystore nebo selhání dešifrování vede do režimu obnovy, nikoli k automatickému smazání profilu. Při vymazání profilu zrušit práce, zneplatnit aktivní handles, odstranit data, lokální zálohy dle volby a příslušné klíče. Fyzickou neobnovitelnost každého bloku flash paměti nelze garantovat; minimalizovat plaintext a využít kryptografické znepřístupnění.

## 5. Přístup do aplikace a oprávnění

- Volitelná brána BiometricPrompt + systémový PIN/heslo podle API a schopností zařízení. Nevytvářet vlastní PIN databázi, nesbírat biometrická data. Ověřit kombinace authenticatorů na Android 9/10 a novějších; dostupný bezpečný systémový fallback, jinak funkci označit nedostupnou.
- Výchozí timeout app lock návrh po opuštění aplikace / 2 min neaktivity; při exportu, obnově, mazání či změně recovery nastavení nová autentizace, pokud je dostupná. Potvrzení u nevratných operací i bez app lock. Běžící cvičení nepřerušovat nečekaným dialogem; zamčený přístup k historii řešit odděleně.
- V MVP žádná health oprávnění, mikrofon, GPS, široké úložiště, kontakty ani Bluetooth. Oznámení pouze na vyžádání, Android 13+ runtime oprávnění. TextToSpeech preferuje offline hlas; bez dostupného hlasu zůstává text. Neposílat citlivý text do síťového TTS, nevybírat tichým fallbackem online službu.
- P1 Health Connect jen potřebné read typy, každý účel vysvětlit před systémovým dialogem. Pozadí a rozšířená historie samostatně, až když je skutečně potřeba. Žádné write typy. P2 hlasový vstup pouze při aktivním ovládání a novém souhlasu, žádné trvalé naslouchání; ověřit offline či explicitně informovat o síťovém zpracování.
- U každého importu a použití dat v doporučení kontrolovat vlastní souhlas i aktuální oprávnění. Odvolání zastaví práci a používání údajů; výběr mazání kopie samostatný. Při úplném smazání nebo omezení časového okna zachovat nejmenší blokovací politiku reimportu bez hodnot.

## 6. Centrum soukromí

Přehled podle účelů: lokální profil, dobrovolné check-in, import typu, použití importu pro Coach, background import, starší historie, oznámení, zálohování, export, volitelné externí služby. Každý účel: co se zpracovává, proč, zdroj, místo uložení, retence, kdo má přístup, vypnutí a důsledky. Opt-in bez předem zaškrtnutého souhlasu, verze informačního textu, možnost odmítnout bez ztráty základních funkcí. Oprávnění OS zobrazené odděleně od interního souhlasu.

Uživatelka může zobrazit a opravit vlastní záznamy, exportovat vybrané údaje, upravit/smazat paměť trenérky, odstranit import konkrétního typu či veškerá data. Importovanou zdrojovou hodnotu nelze lokálně vydávat za opravenou hodnotu Garminu. Mazání invaliduje odvozené cache, návrhy, souhrny a čekající notifikace. Po smazání nevytvářet skryté kopie kvůli diagnostice. Externí soubory, Health Connect a Garmin vyžadují vlastní odstranění; UI jasně vysvětlí rozsah. Při obnovení starší zálohy upozornit na návrat dříve odstraněných údajů, znovu potvrdit volbu importu. Automatická obnova nikdy bez potvrzení.

## 7. Přenositelné šifrované zálohy — návrh BANGER BACKUP v1

Cíl: důvěrnost a integrita i mimo telefon, obnovení na čistém zařízení, selhání bez poškození existujících dat. Žádná vlastní kryptografická primitiva. Použít standardní AEAD implementaci a verze formátu; konečné knihovny a binární wire format jsou SPIKE-04 a bezpečnostní review. Bezpečný recovery UX je povinná součást MVP.

### 7.1 Klíčový model

- Navržený primární režim: náhodné 256bitové recovery tajemství vytvořené CSPRNG při aktivaci záloh, uložené uživatelkou odděleně od zálohy (např. bezpečný správce hesel nebo bezpečně uložená obnovovací kopie). Neodvozovat z jejího jména, telefonu nebo systémového PIN. Zobrazit pouze po ověření a s jasnou instrukcí, neodesílat vývojáři ani AI.
- Pro každou zálohu náhodný jedinečný DEK 256 bitů. Datový payload šifrovat standardním AES-256-GCM s unikátním nonce; DEK zabalit pomocí klíče odvozeného z recovery tajemství standardním HKDF-SHA-256 (samostatný salt a doménový kontext pro backup wrapping), druhé AEAD s vlastním nonce. Metadata verze, algoritmu a identifikátoru svázat autentizovanými daty (AAD), pevně definované kanonické kódování; žádná neveřejná data v nešifrovaném headeru. Cílem je autentizace i metadat, ne pouhý hash.
- Pro automatické zálohy po zvláštním opt-in uložit recovery tajemství lokálně pouze zabalené Keystore klíčem s odděleným účelem. Ruční režim jej může vyžadovat od uživatelky. Recovery tajemství není součástí zálohy ani přiloženého nešifrovaného exportu. Keystore-only lokální kopie sama nestačí k obnově na jiném telefonu.
- Alternativa uživatelského hesla pouze pokud schválena po UX a bezpečnostní analýze: Argon2id s unikátním saltem a parametry benchmarkovanými na nejslabším podporovaném zařízení, limity pro import cizího headeru; žádné rychlé hashe ani vlastní KDF. MVP se nemusí rozšiřovat o tuto druhou cestu.
- Ztráta recovery tajemství a původního telefonu znamená, že zálohu nelze obnovit. Aplikace nemá zadní vrátka ani serverový recovery klíč. Rotace vytvoří nové recovery tajemství a novou ověřenou zálohu; starší zálohy zůstávají závislé na starém tajemství, uživatelka rozhodne o jejich odstranění.

### 7.2 Formát a proces vytvoření

Návrh envelope: magic + format_version + povolené algoritmy + salt + wrap nonce + wrapped DEK/tag + payload nonce + omezená deklarovaná délka + ciphertext/tag. Header bez jména, časů aktivit a zdravotních údajů; AAD autentizuje všechny významné parametry jednoznačnou serializací (AAD pro wrap nezahrnuje vlastní tag, AAD payload zahrnuje autentizovaná metadata i wrapped DEK). Žádné přepínání na neznámý algoritmus. Použít ověřenou knihovnu a nezávislou kontrolu formátu; u velkých souborů buď striktně omezený jednorázový AEAD, nebo ověřené streaming AEAD po samostatném posouzení, nikdy vlastní neověřené chunkování.

Payload: versioned manifest + konzistentní logický snapshot, minimální historické snapshoty, vybrané preference; bez DB klíče, recovery secretu, permission tokenů, import checkpointů, diagnostiky či spustitelného obsahu. Zdravotní importy, poznámky a deník pouze samostatnou volbou. Konzistentní čtení v Room transakci; šifrovat do app-private staging bez plaintext souboru. Zapsat cílový soubor přes systémový výběr umístění (SAF). Vyžádat pouze příslušný URI grant, nikoliv plošné oprávnění úložiště. Uživatelem zvolený poskytovatel může být cloudový; aplikace mu předává pouze ciphertext, ne klíč. Úspěch až po dokončení zápisu a ověření čitelnosti/integrity; u poskytovatele bez atomického rename ponechat předchozí ověřenou zálohu a nový soubor označit jako platný až po ověření. Automatická záloha P1 dle OS možností, není garantovaná na přesný čas. Návrh rotace 3 posledních ověřených souborů, mazat jen vlastní a až po potvrzené nové záloze; nezaručovat smazání u externího providera.

### 7.3 Obnova a ochrana před poškozením

1. Explicitní výběr souboru a recovery tajemství, autentizace dle dostupnosti. Žádné importování automaticky po otevření odkazu.
2. Kontrola typu, maximální velikosti, verze, délky, algoritmu a parametrů. Nevěřit vstupní cestě ani názvu. Omezit počet záznamů, hloubku JSON, velikost textu a dekompresi; odmítnout neznámý nebo budoucí formát. Bez spustitelných souborů.
3. Ověřit AEAD a úplnost ještě před použitím dešifrovaných údajů. Při chybě jednotná bezpečná zpráva, žádný únik hodnot. Pokud je nutný staging, musí být šifrovaný vlastním dočasným klíčem; nikdy plaintext v shared storage.
4. Zvalidovat schéma, ID, FK, enumy, revize, limity, chybějící obsah. Zobrazit stručný náhled rozsahu a upozornění na případný návrat dříve odstraněných údajů. Slučování profilů v MVP nepodporovat.
5. Před nahrazením vytvořit ověřenou bezpečnostní kopii současného stavu (pokud existuje), potvrdit operaci, zastavit background work a uzavřít DB. Obnovit do nové šifrované databáze s novým lokálním klíčem, ověřit integritu. Přepnout jednou transakční operací nebo crash-safe journaled swap s deterministickou obnovou. Starou kopii odstranit až po ověření funkčního otevření. Nedostatek prostoru či přerušení nesmí zničit původní DB.
6. Resetovat runtime souhlasy, import policy na BLOCKED, odstranit sync tokeny, znovu zkontrolovat oprávnění, notifikace a zónu. Přerušené aktivity nabídnout k obnově; nikdy automaticky nespouštět. Výsledek bez citlivého obsahu.

Android Auto Backup a device-to-device: nastavit `allowBackup` a explicitní vyloučení citlivých dat ve formátech pro starší i novější Android, využít noBackupFilesDir kde vhodné. Podle dokumentace se chování device-to-device může lišit podle výrobce; ověřit na skutečném telefonu. Nepovažovat jediný manifest flag za důkaz. Ověřit, že DB, wrapped key, tokeny, citlivé DataStore a staging se nepřenášejí. Přenositelné zálohy jsou jediná schválená cesta obnovy osobních dat v MVP.

## 8. Health Connect a síť

Datový protokol viz DATA_MODEL §8. P1 vyžaduje zvláštní gate: pouze schválené typy a účely; ověřit konkrétní Garmin a dostupné agregace, odvolání, výpadek, background permission a 30denní omezení tokenu/historie dle konkrétního API. Bez automatického importu všech typů. Žádný zápis do Health Connect; externí mazání se neprovádí. ETA zůstává nepovolený kandidát, neimplementovat neoficiální protokol ani nevyžadovat účet Garminu/ETA mimo oficiální cestu.

Síť MVP je nepotřebná pro hlavní funkce; omezit na skutečně potřebné úlohy, žádný cleartext HTTP, TLS se systémovou validací certifikátu, žádné vypnutí ověření. Content host a update endpoint allowlist, redirecty a velikosti kontrolovat, timeout/retry s limitem. Externí odkazy jasně oddělit. Nikdy nezahrnovat osobní údaje v URL. Bez tajného klíče v APK (lze extrahovat). P2 externí AI vyžaduje nové rozhodnutí o serverovém prostředníku nebo jiném bezpečném poskytovatelském modelu, minimálních datech, retenci, smluvních podmínkách a nákladech. Health Connect data defaultně a do samostatného právního a platformního posouzení neopouštějí zařízení ani ve formě odvozenin určených pro AI; souhlas s lokálním zpracováním není souhlas s externím přenosem. Žádné sdílení za účelem reklamy, trénování modelů nebo prodeje.

## 9. Bezpečnost trenérky a obsahu

BANGER COACH je wellness průvodce, nikoli lékař. Pravidlové jádro kontroluje dostupnost a kvalitu údajů, uživatelské preference, schválený katalog a bezpečnostní omezení. Nevyvozuje diagnózy, nedoporučuje medikaci, nepředepisuje intenzitu na základě nejistých zdravotních metrik. Nepřisuzuje vinu, netlačí na vzhled, hmotnost, počítání kalorií ani dohánění aktivity. Odpočinek, zastavení a odmítnutí jsou vždy legitimní. Při varovných symptomech nebo nejistotě aktivitu zastavit a doporučit přiměřenou odbornou pomoc; aplikace není tísňový nebo monitorovací systém. Při chybějících datech nabídnout bezpečný základní režim či žádné doporučení.

Budoucí AI: výstup pouze návrh se striktním schématem a allowlist ID, bezpečnostní validace před zobrazením významného doporučení, žádný přímý přístup k DB, oprávněním, shellu, zařízení nebo změnám plánu. Žádné spoléhání na prompt jako jedinou ochranu. Text z obsahu a importu je nedůvěryhodný, ne instrukce pro AI. Přijetí návrhu výslovné. Přístupné vysvětlení zdroje, stáří a limitu údajů. Testovat škodlivé návrhy, zastaralé informace, chybějící data a odmítnutí uživatelkou. Hlasové instrukce synchronizované, vypnutelné, nezobrazovat či předčítat soukromé hodnoty ve výchozím nastavení.

Obsah: každý cvik, varianta, postava, úhel a animace má evidovaný zdroj, licenci, revizi a kontrolu. Technická a odborná kontrola referenčních animací před běžným používáním; kvalifikovaný odborník před veřejným vydáním. Balíčky pouze pasivní data a média; podepsaný manifest, důvěryhodný veřejný ověřovací klíč, kontrola SHA-256 souborů, velikostí a kompatibility. Ochrana proti path traversal, symlinkům, ZIP bombám a nepovoleným MIME. Atomická aktivace nové sady a zachování poslední platné; nepovolit návrat k odvolanému nebezpečnému obsahu. Žádný dynamicky stahovaný spustitelný kód.

## 10. Diagnostika, UI a komunikace

Allowlist diagnostických kódů, komponent a verzí. Žádný raw exception message, SQL bind values, clipboard, health záznam, externí ID, jméno, token, citlivý filesystem path, text konverzace nebo přesné časové údaje z aktivit. Debug logy a nástroje jen v dev/test se syntetickými daty. Export diagnostiky pouze výslovně, náhled a možnost odstranění položek. I technické údaje mohou být identifikující v kombinaci; neprohlašovat automaticky anonymitu, dokud není ověřena. Výchozí retence 14 dnů a omezená kapacita (návrh). Žádná automatická crash telemetrie v MVP.

Lockscreen zprávy generické, bez zdravotních hodnot. Respektovat DND a quiet hours. Notification PendingIntent explicitní a immutable, pokud není nezbytná mutabilita; ověřit stáří a vlastnictví akce před změnou plánu. Neexportované komponenty kromě nezbytných; žádné široce přístupné ContentProvider; FileProvider dočasný a úzce vymezený grant. Deep links a import validovat. Citlivé obrazovky zatemnit v recents, volitelně chránit screenshoty dle UX a OS; upozornit na omezení ochrany. Přístupnost a omezení animací nepodřídit skrytí informací před uživatelkou.

## 11. Supply chain, podpisy, vydávání

Nový soukromý repo až po schválení. Používat syntetická data. AGENTS a quality gate zakazují ukládání tajemství, osobních záznamů, DB souborů, recovery secretů, release keystore a záloh do Git. `.gitignore` není jediná ochrana: secret scanning a review, po úniku okamžitá revokace/rotace, odstranění z historie jen schválenou bezpečnou cestou. Závislosti pinovat a kontrolovat licence i CVE, Gradle wrapper ověřit, CI akce pinovat na důvěryhodné revize; job permissions nejmenší, nezpřístupnit release secrets nedůvěryhodným PR. Rozpočtové limity před aktivací CI.

Dev/test/stable rozdílné applicationId, klíče, data, oprávnění, logovací režimy. Stabilní release klíč dlouhodobě chráněný, zálohovaný odděleně, přístup omezený; neukládat na běžný disk ani veřejný artefakt. Soukromý APK release ověřit podpis a hash, důvěryhodný kanál, potvrzení Androidu; žádné obcházení instalace. Před prvním stabilním podpisem posoudit budoucí Play App Signing a možnost stejného podpisu/identity. Rollback novější opravnou verzí a otestovanými migracemi; ne běžným downgradem. Release artefakty pouze technické, krátká retence podle potřeby. Otevřený vysoký bezpečnostní problém nebo neúspěšná migrace blokuje vydání.

## 12. Budoucí veřejné vydání a právní brána

První soukromá aplikace určená pro dospělou uživatelku; veřejná verze pouze pro dospělé, jiné věkové skupiny až samostatně. Před zveřejněním ověřit skutečné role správce/zpracovatele a působnost GDPR; zdravotní údaje jsou zvláštní kategorie. Posoudit právní základ podle čl. 6 i výjimku čl. 9, minimalizaci a privacy by design (čl. 5, 25), práva na přístup/opravu/mazání a přenositelnost (čl. 15–20 dle použitelnosti), bezpečnost (čl. 32), incidenty (čl. 33–34 dle podmínek) a nutnost DPIA (čl. 35). Soukromé použití a případná domácí výjimka nejsou automatickou výjimkou pro komerční provoz, externí přenosy nebo veřejné vydání. Toto není právní certifikace; právní posouzení je samostatná release gate.

Google Play: aktuální Health Apps declaration, Data Safety, privacy policy, disclosures a oprávnění odpovídající skutečným účelům; před vydáním znovu ověřit pravidla Health Connect a předávání dat. Wellness tvrzení bez medicínských diagnóz; samostatně posoudit zamýšlený účel a případná pravidla zdravotnických prostředků. Licence veškerého obsahu a odborné posouzení instruktážních materiálů povinné před veřejným vydáním. Bez reklamy či obchodování se zdravotními údaji. Externí AI, cloud a účty nejsou schváleny k aktivaci; změna přístupu k citlivým datům i náklady vyžadují nový souhlas vlastníka a relevantní souhlas uživatelky.

## 13. Bezpečnostní akceptační testy — zatím plán

| ID | Test | Povinný výsledek |
|---|---|---|
| SEC-T01 | Prohlídka DB/WAL/cache po uložení syntetických údajů | žádný čitelný citlivý obsah mimo autorizovaný proces |
| SEC-T02 | Ztracený/invalidovaný Keystore klíč | recovery režim, žádné tiché vytvoření prázdné DB |
| SEC-T03 | Biometrie a fallback na podporovaných Android verzích | autorizovaný přístup, bezpečné odmítnutí, žádné uložení PIN |
| SEC-T04 | Záloha/obnova na čistém druhém zařízení | shodné povolené údaje bez původního Keystore klíče |
| SEC-T05 | Chybné recovery tajemství, pozměněný header/tag, useknutý soubor | odmítnout, aktivní DB nezměněna |
| SEC-T06 | Nedostatek místa / pád při záloze či swapu | poslední funkční kopie zachována |
| SEC-T07 | Podvržený velký soubor, neznámý formát, škodlivá cesta | odmítnutí bez vyčerpání zdrojů nebo extrakce |
| SEC-T08 | Android cloud backup a device transfer | žádná neautorizovaná citlivá kopie; ověřit reálné chování |
| SEC-T09 | Odvolání souhlasu za běžícího importu | žádný pozdní commit či použití dat |
| SEC-T10 | Smazání importu/profilu + restart + sync | žádné nechtěné obnovení, odvozeniny a work odstraněny |
| SEC-T11 | Log/diagnostic export/lockscreen/recents | žádné syntetické citlivé hodnoty ani tokeny |
| SEC-T12 | Podvržený obsah, podpis, URI, APK | odmítnutí, zachování důvěryhodného stavu |
| SEC-T13 | Škodlivý/zastaralý návrh Coach nebo neověřený cvik | bezpečný fallback, žádná automatická změna |
| SEC-T14 | Dev/test vs stable | oddělená data, klíče a identita |
| SEC-T15 | Kontrola sítě v offline MVP / volitelné funkce | žádný nezveřejněný přenos osobních údajů |
| SEC-T16 | Kontrola závislostí, CI a release | žádný nevyřešený kritický nález, tajemství oddělena |
| SEC-T17 | Základní funkce bez oprávnění/zařízení/online služeb | aplikace funguje, žádné opakované vynucování souhlasu |
| SEC-T18 | Vymazání paměti Coach a revokace účelu | žádné zbylé použití smazané preference či souhrnu |

Testy s reálnými daty pouze s dobrovolným souhlasem uživatelky, preferovat syntetické záznamy. V každém release zaznamenat přesné prostředí, test, výsledek a důkaz bez citlivých údajů. Dokumentační kontrola nenahrazuje test šifrování ani bezpečnostní audit.

## 14. Otevřená rozhodnutí a zdroje

Navržené (ke schválení): šifrovaná Room DB, SQLCipher jako kandidát; náhodné přenositelné recovery tajemství jako primární režim; 14 dnů diagnostika, 30 dnů notifikace, 90 dnů detailních importů, 3 ověřené zálohy jako výchozí retenční návrhy; automatické zálohy P1; volitelný app lock s oddělenou ochranou DB. Otevřeno: stabilní kompatibilní knihovny a formát backup envelope, recovery UX, chování Androidu/OEM, skutečné typy Garmin, ETA, právní posouzení a externí AI. Všechny kryptografické a integrační brány jsou dosud neprovedené. Žádný repo, klíč, DB, účet ani produkční kód nevznikl. Žádné finanční výdaje.

Oficiální a odborné zdroje kontrolované 2026-12-16:
- Android Keystore: https://developer.android.com/privacy-and-security/keystore
- Android kryptografie: https://developer.android.com/privacy-and-security/cryptography
- Android bezpečnostní checklist: https://developer.android.com/privacy-and-security/security-tips
- Android Auto Backup: https://developer.android.com/identity/data/autobackup
- Android Health Connect: https://developer.android.com/health-and-fitness/health-connect/sync-data ; https://developer.android.com/health-and-fitness/health-connect/get-started
- SQLCipher oficiální informace: https://www.zetetic.net/sqlcipher/sqlcipher-for-android-community/ ; https://www.zetetic.net/blog/2026/08/18/sqlcipher-4.18.0-release/
- OWASP Cryptographic Storage: https://cheatsheetseries.owasp.org/cheatsheets/Cryptographic_Storage_Cheat_Sheet.html
- OWASP Password Storage: https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html
- GDPR: https://eur-lex.europa.eu/eli/reg/2016/679
- Google Play: https://support.google.com/googleplay/android-developer/answer/16558241 ; https://support.google.com/googleplay/android-developer/answer/16679511 ; https://support.google.com/googleplay/android-developer/answer/14738291

Dokumentace ověřuje popsané možnosti a pravidla. Neprokazuje kompatibilitu zvolených verzí v BANGER FIT ani právní soulad konkrétního budoucího produktu.
