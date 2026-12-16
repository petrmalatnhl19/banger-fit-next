# BANGER FIT NEW GENERATION — MASTER ARCHITECTURE 1.0

Datum: 2026-12-16 | Etapa 02 | Stav: návrh ke schválení, technické prototypy dosud neprovedeny

Vstup: PRODUCT_SPEC.md 1.0, schválený vlastníkem včetně MVP a priorit. Původní projekt je mimo rozsah. Tento dokument nezakládá repozitář, nevytváří aplikační kód a nepovoluje finanční výdaje.

## 1. Rozhodnutí a hranice

| ADR | Doporučení | Stav |
|---|---|---|
| ADR-001 | Kotlin + Jetpack Compose, Android first | návrh |
| ADR-002 | Modulární monolit, local-first, bez povinného backendu | návrh |
| ADR-003 | Room nad SQLite, DataStore pro nekritické preference | návrh |
| ADR-004 | Předrenderované 3D klipy + Media3 pro MVP; runtime 3D kandidát | podmíněno prototypem |
| ADR-005 | Offline pravidlové jádro; volitelná AI až později | návrh |
| ADR-006 | Health Connect read-only, vlastní importní adaptér | podmíněno ověřením zařízení |
| ADR-007 | Oddělené build varianty a data, podepsané aktualizace | návrh |
| ADR-008 | Lokální ochrana a přenosná šifrovaná záloha | návrh; kryptografický detail etapa 03 |

Žádná síťová služba není nutná pro základní profil, plán, knihovnu, session, historii a pravidlovou trenérku. iOS je budoucí možnost; nebudovat nyní multiplatformní UI ani synchronizační server. Pro cílovou dospělou populaci: žádný tlak na vzhled, restriktivní doporučení, penalizace, diagnózy či automatické zvyšování náročnosti na základě zdravotních čísel. Bezpečné a odborně ověřené instrukce, dobrovolné údaje, odpočinek jako rovnocenná možnost.

## 2. Výběr platformy

Hodnocení 0–10 je úsudek pro tento projekt, nikoli benchmark. Váhy: Android/Health Connect 25 %, offline/spolehlivost 20 %, grafika 15 %, údržba 20 %, iOS 10 %, složitost/náklady 10 %.

| Varianta | Android | Offline | Grafika | Údržba | iOS | Složitost | Skóre /100 |
|---|---:|---:|---:|---:|---:|---:|---:|
| Kotlin/Compose | 10 | 10 | 9 | 9 | 5 | 8 | 89.5 |
| Flutter | 8 | 9 | 9 | 8 | 10 | 7 | 84.5 |
| React Native | 7 | 8 | 8 | 7 | 10 | 7 | 76.5 |
| Capacitor | 6 | 7 | 7 | 7 | 9 | 7 | 69.5 |
| PWA | 2 | 6 | 6 | 7 | 9 | 9 | 58.0 |

Kotlin zjednodušuje přímé použití nativních API. Flutter má kvalitní multiplatformní UI a offline architekturu, avšak pro specifické systémové funkce může vyžadovat platform channels. React Native obdobně využívá nativní moduly; Capacitor pluginy a webové UI. PWA sama nemá přímé nativní Health Connect API. Pokud se iOS stane bezprostředním cílem, znovu posoudit Flutter nebo Kotlin Multiplatform; logiku držet bez Android importů, ale KMP nyní nezavádět. Skutečné rychlosti a spotřeba nejsou změřeny.

Min SDK návrh 28 (Android 9); Health Connect od Android 9, na Android 14+ systémová součást, dříve samostatná aplikace. Dostupnost ověřovat za běhu. Target/compile SDK, JDK, AGP, Kotlin, Compose BOM, Gradle wrapper a KSP zafixovat kompatibilními stabilními verzemi při etapě 06 podle tehdy aktuální dokumentace; nepoužívat dynamické verze. Minimum API potvrdit podle cílového telefonu a bezpečnostní politiky. Pro soukromé vydání prioritně aktuálně zabezpečený telefon, ne příslib všech starých zařízení.

## 3. Stack a data

| Oblast | Kandidát | Důvod / omezení |
|---|---|---|
| UI | Compose + Material 3 + vlastní tokeny | společné komponenty, dark/light/system, sémantika a přístupnost |
| Stav | ViewModel + StateFlow, coroutines | jednosměrný tok dat, lifecycle-aware UI |
| Navigace | Jetpack Navigation Compose | centrální navigační graf; žádná logika session v navigaci |
| Persistence | Room + SQLite | transakce, relační data, kontrola SQL při sestavení, migrace |
| Nastavení | DataStore | malé nekritické preference; ne tajné klíče a zdravotní historie |
| DI | jednoduchá konstruktorová injekce v app | Hilt až pokud růst skutečně vyžaduje |
| Obsah | verzovaný JSON katalog a lokální assety | validace schématu, stabilní ID, licence, verze |
| Media | Media3 ExoPlayer | lokální klipy, rychlost, pauza, opakování; ověřit přesnost synchronizace |
| Hlas | Android TextToSpeech nebo lokální nahrávky | ověřit český offline hlas; textový fallback |
| Pozadí | WorkManager, systémová oznámení | oportunistické provádění; žádná garance přesné minuty |
| Ochrana | Android Keystore, BiometricPrompt | klíče a systémové ověření; detail šifrování etapa 03 |
| Testy | JUnit, AndroidX Test, Compose UI test, Room migration test, Macrobenchmark | skutečný telefon nutný pro výkon a systémové integrace |

SQLite je databázový engine, Room jeho nadstavba; nejde o vzájemně nezávislé databáze. Přímé SQLite by přidalo ruční mapování a větší prostor pro chyby. JSON soubory vhodné pro obsah, nikoli transakční historii. DataStore nenahradí relační databázi. Supabase/Postgres i Firebase/Firestore jsou kandidáti pro budoucí účty/sync, nikoli základ; cloud vyžaduje autentizaci, řízení přístupu, konflikty, odstranění a rozpočet. Room sám nezajišťuje aplikační šifrování databáze; zhodnotit hrozby a případný kompatibilní šifrovaný SQLite driver v etapě 03. Nezaměňovat sandbox, systémové šifrování a biometrickou bránu s plným šifrováním databáze.

## 4. Modulární monolit a závislosti

Fyzické Gradle moduly pro MVP: :app, :core:domain (čistý Kotlin), :core:data (Room + repository implementace), :core:designsystem (Compose komponenty), :core:platform (Android adaptéry), :feature:home, :feature:activities (katalog + session), :feature:planner, :feature:coach, :feature:insights, :feature:settings (profil, privacy, backup). Jde o výchozí návrh 11 modulů; při zbytečné režii spojit UI moduly do menšího počtu s package hranicemi. Health integrace a Academy až v příslušných etapách; nevytvářet prázdné moduly pro budoucnost. :core:platform může být zpočátku balíček :app či :core:data, pokud tím nevznikne cyklus. Doménové porty definují kontrakty podle potřeb, nikoli univerzální abstrakce pro každou třídu.

- app: composition root, navigace, lifecycle, build varianty; spojuje implementace a UI.
- feature moduly: obrazovky, ViewModel, UI state, události; závisí na domain a designsystem, případně na úzkých platformních kontraktech, nikdy přímo na DAO. Žádné vzájemné feature závislosti; navigaci propojí app.
- domain: modely, pravidla, use cases, repository porty, SessionReducer, bezpečnostní rozhodnutí, statistické agregace. Bez Androidu, UI, SQL, HTTP a vendor SDK.
- data: implementace portů, transakce, DAO, entity, mapování, validace katalogu; závisí na domain. Importní orchestrátor používá porty; adaptéry platformy nesmějí vytvořit cyklus.
- designsystem: tokeny, typografie, znovupoužitelné komponenty, motion pravidla; žádná aplikační logika.
- platform: media, TTS, notifikace, worker, biometrie, souborové API, později Health Connect; závisí na domain kontraktech. Orchestrace pracovníků injektována přes app.

Směr kompilace: app -> features/data/platform; features -> domain/designsystem; data/platform -> domain. domain a designsystem neimportují feature ani app. Konkrétní platformní implementace lze propojit v composition root. UI event -> ViewModel -> use case -> repository -> Room -> Flow -> UI. Databáze je autorita pro uložený stav, ne ViewModel. Aktivní časování vlastní session controller s čistým reducerem; databáze vlastní trvalé checkpointy. Žádná globální mutable singleton data.

Adresářový návrh (zatím pouze dokumentace): app/, core/{domain,data,designsystem,platform}/, feature/{home,activities,planner,coach,insights,settings}/, content/{catalog,licenses,manifests}/, tools/quality/, docs/adr/, gradle/libs.versions.toml, .github/workflows/. V každém modulu src/main, src/test; Android moduly src/androidTest, zdroje UI v res. Architekturu chrání Gradle graf a pravidla importů, ne jen názvy složek.

## 5. Zdroje pravdy a datové kontrakty

| Data | Autorita |
|---|---|
| Profil, souhlasy, preference relevantní pro pravidla | lokální Room, transakčně |
| Nekritické UI preference | DataStore |
| Cviky, varianty, média, instrukce | verzovaný katalog; lokální index odvozený z katalogu |
| Plán | Room, samostatné položky a revize |
| Průběh session | reducer + perzistentní checkpoint, jeden session ID |
| Skutečná historie | Room, dokončení idempotentní |
| Import | zdrojové ID + typ + původ, čas události, importu, aktualizace a validita |
| Statistiky | jeden agregátor nad uloženými záznamy, případná cache pouze odvozená |
| Oznámení | plánované záměry s unikátním ID, systémové doručení není autorita |

Stabilní ID nezávislé na názvech, UTC pro okamžiky a zóna/offset pro denní přehled; u spánku i intervaly. Plán oddělit od historie. Import a vlastní zápisy odlišit. Revize katalogu a sestavy zachovat pro interpretaci historie. Nejasný překryv importu s ruční aktivitou nepřepisovat automaticky. V etapě 03 specifikovat schéma, jedinečné klíče, retenční politiku, migrace a transakce.

## 6. BANGER MOTION a SESSION

Pro MVP preferovat skutečně 3D vytvořený obsah předrenderovaný do krátkých MP4 (H.264 jako kandidát), statické WebP náhledy, v jednotném stylu. Nejde o interaktivní 3D renderer. Důvod: předvídatelnější zobrazení, jednodušší přehrávání na telefonu, snadné ověření každého úhlu. Nevýhoda: další pohled/postava vyžaduje další asset a spotřebuje místo. Alternativní kandidát: glTF/GLB + Filament (Apache 2.0), skutečné runtime 3D, kostra a animace; vyšší integrační a výkonnostní riziko. Blender jako kandidát authoring nástroje; přesný exportní workflow a licence všech modelů ověřit. Lottie/Rive případně pro UI efekty, ne jako výchozí technologie anatomicky přesného 3D pohybu. Unity nyní ne, kvůli rozsahu engine a dodatečným nákladům/údržbě; bez kategorických tvrzení o výkonu.

Asset manifest: exerciseId, variantId, characterId, viewId, assetVersion, duration, hash, byteSize, mediaType, minAppVersion, reviewStatus, licence. Základní offline sada v instalaci, další balíčky se stahují až P1; staging, ověření podpisu manifestu a hashů, limity velikosti a bezpečné rozbalení, atomická aktivace a návrat ke staré sadě. Nepoužívat nepodepsané spustitelné pluginy. Historie odkazuje na verzi cviku, nikoli název souboru.

Session controller: monotónní hodiny pro běžící interval, explicitní stav Ready/Active/Rest/Paused/Completed/Aborted, čisté přechody a jednoznačné event ID. Media a TTS jsou výstupy stavu; jejich callback není autoritou dokončení. Uložit checkpoint při změně kroku/pauze, rozumně i během kroku. Po pádu nebo rebootu nabídnout obnovu uloženého kroku jako pauzu, nezapočítávat automaticky nepozorovaný čas. Žádné automatické dohánění. Audio focus, přerušení hovorem, nedostupný hlas, ztráta assetu -> bezpečná pauza nebo textový fallback. MVP předpokládá aktivitu v popředí, ne nepovolený trvalý background běh.

## 7. COACH, bezpečnost doporučení a AI

Čisté pravidlové use cases: preference a dobrovolná zpětná vazba -> kandidátní návrh -> kontrola schváleného obsahu a bezpečnostních pravidel -> vysvětlení a alternativy -> potvrzení -> zápis plánu. Žádné diagnózy, předpisy, tlak na vzhled, odvozování zdravotního stavu z chybějících dat. Uživatelka může návrh odmítnout. Bezpečnostní vrstva se použije i pro vlastní sestavy, importované návrhy a budoucí AI; nabídka odpočinku a odborné pomoci při nejistotě. Pravidla a verze evidovat, používat odborně ověřené materiály. Nevyžadovat žádné zdravotní údaje pro spuštění.

Pozdější CoachProvider port pouze pro volitelné konverzační rozšíření. Externí odpověď je nedůvěryhodný vstup: strukturovaná validace, whitelist operací, žádný přímý zápis, žádný přístup k DB, minimální kontext po výslovném souhlasu. Žádné tajné API klíče v APK. Pokud bude potřebný serverový proxy, samostatné schválení ochrany dat, autentizace, limitů, retenčních pravidel, nákladů a výpadků. V MVP žádné externí AI ani cloud. Volitelný avatar oddělený od rozhodování.

## 8. Health Connect a oznámení

Garmin Connect -> Health Connect -> read-only adaptér -> validace/deduplikace -> Room -> Insights. Integraci Garmin dokumentuje výrobce; přesná generace vívoactive a dostupné záznamy u konkrétní uživatelky neověřeny. Typy jako kroky, vzdálenost, tep, spánek a aktivity zkoumat samostatně, nepředpokládat Body Battery, HRV ani proprietární metriky. ETA VITAL BODY PLUS: veřejná podpora nalezena, přímá cesta Health Connect nepotvrzena; odložit, nevyvíjet neoficiální BLE parser. Google Fit API není vhodný nový základ. Žádný zápis do Health Connect. Počáteční přístup po konkrétním opt-in, kontrola oprávnění při každém čtení; background feature + samostatné oprávnění, historie nad standardní období pouze při podpoře a schválení. Změny/mazání záznamů, stránkování, token expiry, importní checkpoint a transakce. Po odvolání zastavit import a nabídnout odstranění lokálních kopií; zamezit nechtěnému reimportu. Agregace kroků respektuje překryvy a zdroj, nesčítat slepě všechna zařízení. Žádné osobní záznamy v CI.

WorkManager pro unikátní persistentní synchronizaci, ne sekundové časování. Periodická práce má minimální interval 15 min a může být odložena OS; synchronizace při otevření a ručně doplní pozadí. Notification scheduler: lokální záměry, kontrola souhlasu, četnosti, klidových hodin, aktuálnosti a deduplikace těsně před publikací. Android 13+ runtime oprávnění k oznámením, běžné připomínky bez nároku na přesný alarm. Respektovat Nerušit, citlivý obsah skrytý. Reconcile po rebootu a změně času/zóny. Žádná garance doručení v přesné minutě.

## 9. Bezpečnost, záloha, distribuce

Lokální app-private data, OS ochrana a volitelná BiometricPrompt/device credential brána. Android Keystore pro lokální klíče; hardware-backed jen pokud dostupné. Záloha musí být přenositelná na jiný telefon, nesmí záviset pouze na nepřenositelném Keystore klíči. Etapa 03 navrhne standardní auditované AEAD řešení, správu recovery tajemství, ověření integrity, verzovaný formát, bezpečné KDF, atomickou obnovu po validaci mimo aktivní DB. Systémové Auto Backup a device-to-device pravidla explicitně omezit pro citlivé soubory, ověřit na cílovém Androidu. Žádné citlivé logy; diagnostický export allowlist, bez raw exception payloadů. Zálohy starších dat a externí zdroje nejsou automaticky smazány s lokální kopií; informovat uživatelku.

Build varianty dev/test/stable: odlišné applicationId, ikona, databáze, oprávnění, žádná reálná data v testovací variantě. Jedno main + krátké feature větve, chráněný release proces dle možností plánu, tagy, neměnné artefakty, kontrolní součet a podpis. Nepotřebujeme tři dlouhodobé větve. Stabilní podpisový klíč chránit a bezpečně zálohovat; budoucí Play App Signing plánovat před prvním stabilním podpisem, aby se přechod nepřerušil. Aktualizace kontroluje verzi a důvěryhodný zdroj; Android potvrzuje instalaci. Rollback běžně opravnou novější verzí a otestovanými migracemi; downgrade APK není bezpečný rollback databáze. Žádné automatické vydání bez release gate.

## 10. CI a BANGER CODE QUALITY

Gradle wrapper + version catalog, kompatibilní stabilní verze, dependency locking/verification dle možností. PR: kompilace, Android lint, formát ktlint (nebo jeden kompatibilní ekvivalent), detekt, unit testy, validace katalogu a architektury. Integrační/migrační testy Room a Compose instrumented testy na emulátoru; dražší benchmarky na skutečném zařízení při release. Syntetická data. Kontrola secretů, zranitelností a licencí závislostí (např. OSV-Scanner po ověření), pinning CI akcí, minimální oprávnění tokenů, žádná tajemství v nedůvěryhodných PR. Zvolit konkrétní verze v etapě 06. CI artefakty krátká retence, žádné zdravotní údaje.

Hranice podle schválené specifikace: HTML 300, CSS 400, JS/TS 400, Kotlin/Dart 500, UI komponenta 250, funkce 60 řádků. Pro Kotlin předběžně také 40 000 znaků/soubor jako review trigger, cyklomatická složitost > 10 jako review trigger; detekt a AST metriky, explicitně definovat způsob počítání. Duplicity sledovat vhodným CPD nástrojem (např. PMD CPD pokud podporovaná verze Kotlin); nepoužívaný kód Android lint/detekt s typovou analýzou podle možností. Závažné nové porušení blokovat, soft hranice vyžadují zdokumentované výjimky (symbol, důvod, vlastník, datum revize). Nezavádět automaticky všechny kandidáty; nejprve ověřit kompatibilitu a falešné nálezy. Generovaný a vendorizovaný kód samostatně. Po každé etapě evidence largest files, komplexita, duplicity, graf modulů, závislosti, velikost APK a dluh. Jedna aktivní práce na dané oblasti; PROJECT_STATE, otevřené PR, změny v malých dávkách.

## 11. Technické ověření a výstupní brány

Níže jsou plánované, nikoli provedené zkoušky. Prototypy až po schválení a v izolaci, bez reálných údajů do udělení souhlasu. Etapa 02A může využít lokální disposable prototyp bez nového repozitáře; případně až 06 s výslovným schválením. Před rozsáhlou implementací musí projít relevantní brány.

| ID | Zkouška | Akceptace / důkaz |
|---|---|---|
| SPIKE-01 | Toolchain + Compose | čistý reprodukovatelný build, instalace dev APK na cílovém telefonu, přesná verze SDK/AGP |
| SPIKE-02 | 3–5 referenčních animací, MP4 vs GLB podle potřeby | anatomická kontrola před používáním; měření plynulosti, RAM, teploty, baterie, velikosti; 30+ fps jako navržený cíl; zvolit nejjednodušší vyhovující formát |
| SPIKE-03 | Session + hlas offline | pauza, seek, změna rychlosti, výpadek TTS, rotace, restart, bez duplicity; navržená odchylka kroku do 250 ms měřit a upravit |
| SPIKE-04 | Room + bezpečná záloha | transakce, migrace bez ztráty, špatné heslo a poškození odmítnuto, obnova na jiném zařízení; žádná implicitní cloudová kopie |
| SPIKE-05 | Health Connect | feature flags, skutečný typ dat na povoleném zařízení, odmítnutí/odvolání, opakovaný import, foreground i background dle OS; záznam verze a typu, nikoli hodnot |
| SPIKE-06 | Notifikace/aktualizace | odmítnuté oprávnění, klidové hodiny, reboot, upgrade s daty, oddělené varianty, ověřený podpis |
| SPIKE-07 | Přístupnost/výkon | TalkBack, zvětšení písma, omezení animací, kontrast, cold start medián <=2.5 s návrh, p95 zaznamenat; benchmark na release-like buildu |

Předběžný asset model pro 50 cviků x 2 úhly x 2 postavy x 1 MB/klip = 200 MB, bez náhledů a hlasu; 1 MB je modelový předpoklad, nikoli měření. Proto MVP jedna instruktážní postava, vybrané úhly a základní offline sada, další balíčky později. Konkrétní limit APK a drift upravit na základě měření a uživatelského přínosu. Pokud MP4 selže, porovnat runtime GLB/Filament; neprovádět masovou tvorbu grafiky před volbou.

## 12. Náklady a stav

Cíl povinného měsíčního backendu MVP 0 Kč: žádná externí AI, cloud DB ani server. To není záruka celkové nulové ceny: CI soukromých repozitářů má limity podle plánu, mohou vzniknout náklady na odbornou kontrolu, licence, zařízení nebo distribuční infrastrukturu. GitHub Actions má zahrnutou kvótu a účtuje nadlimitní použití podle plánu; skutečný účet a nastavení zatím neověřeny. Před aktivací CI ověřit limity, ochranu proti útratě, dostupnost branch rules a artefaktů. Supabase nenakupovat. Externí AI, obsahový hosting, Play a iOS samostatná kalkulace a schválení, ne odhad vydávaný za závaznou cenu.

Stav: dokumentační návrh; specifikace schválena vlastníkem. Nebyl vytvořen repozitář, aplikace, databáze, klíče, účet ani produkční kód. Neběžel build, runtime test ani měření; stav původního projektu nebyl auditován ani měněn. Otevřeno: model telefonu a Garmin, ETA, renderovací formát, kompatibilní toolchain, šifrování a recovery, přesné náklady. Další krok: schválit ADR 001–008 jako návrh s podmínkami, ETAPA 03 DATA & SECURITY, poté design/prototypy a izolované technické ověření před rozsáhlou implementací. Architektura se změní pouze na základě důkazů a se schválením zásadních změn.

## 13. Oficiální zdroje kontrolované 2026-12-16

- Android architektura: https://developer.android.com/topic/architecture/recommendations ; https://developer.android.com/topic/modularization/patterns ; https://developer.android.com/topic/architecture/data-layer/offline-first
- Flutter: https://docs.flutter.dev/resources/architectural-overview ; https://docs.flutter.dev/app-architecture/design-patterns/offline-first
- React Native: https://reactnative.dev/docs/native-platform ; Capacitor: https://next.capacitorjs.com/docs/plugins/web
- Room: https://developer.android.com/training/data-storage/room ; SQLite: https://developer.android.com/training/data-storage/sqlite.html
- DataStore: https://developer.android.com/topic/libraries/architecture/datastore ; Supabase: https://supabase.com/docs/guides/database/overview ; https://supabase.com/pricing
- Media3: https://developer.android.com/media/implement/playback-app ; https://developer.android.com/media/media3/session/player ; Filament: https://github.com/google/filament
- TTS: https://developer.android.com/reference/android/speech/tts/Voice
- Health Connect: https://developer.android.com/health-and-fitness/health-connect ; https://developer.android.com/health-and-fitness/health-connect/features/availability ; https://developer.android.com/health-and-fitness/health-connect/sync-data
- Garmin: https://support.garmin.com/lv-LV/?faq=JToBEy0jfe6pIygark2Ui5 (výsledek oficiálního vyhledávání; úplný US článek se nepodařilo načíst)
- ETA: https://www.eta.cz/vitalbodyplus/ (přímé Health Connect nepotvrzeno)
- Android pozadí: https://developer.android.com/develop/background-work/background-tasks/persistent/getting-started/define-work ; https://developer.android.com/about/versions/14/changes/schedule-exact-alarms ; https://developer.android.com/develop/ui/compose/notifications/notification-permission
- Android ochrana: https://developer.android.com/privacy-and-security/keystore ; https://developer.android.com/identity/data/autobackup ; https://developer.android.com/studio/publish/app-signing
- CI: https://docs.github.com/en/actions/concepts/billing-and-usage ; https://docs.github.com/en/billing/reference/product-usage-included ; https://detekt.dev/docs/rules/complexity/

Dokumentace potvrzuje dostupnost popsaných technologií, nikoliv funkčnost v BANGER FIT. Blender exportní stránka nebyla dostupná; konkrétní pipeline zůstává k ověření.
