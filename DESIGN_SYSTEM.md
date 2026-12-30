# BANGER FIT NEW GENERATION — DESIGN_SYSTEM

Verze: 1.0 (návrh ke schválení)  
Datum: 2026-12-16  
Etapa: 04 — Purple Luxury + Wellness Soft  
Návaznost: PRODUCT_SPEC.md (UI-01–03, MOT-01–02, COA-02), ARCHITECTURE.md, DATA_MODEL.md, SECURITY.md; schválené bloky A–K.

## 1. Vizuální strategie

Prémiová, klidná, výrazná značka pro pohyb a odpočinek. Purple Luxury: tmavé švestkové plochy, orchidejový akcent, velkorysá typografie. Wellness Soft: světle levandulové plochy, zaoblené tvary, šalvějové a pudrové dekorativní prvky. Technologický charakter patří do statistik, nikoli do agresivní motivace. Běžné obrazovky mají maximálně jeden dominantní akcent. Bez neonového šumu, překrytí textu ilustrací, reklamních či herních prvků vytvářejících tlak.

Značka: BANGER FIT; NEW GENERATION je volitelný podpis vizuálního konceptu, ne povinný text každé obrazovky. Personalizované oslovení a název uvnitř aplikace se odvozují z lokálního profilu. Název launcheru zůstává standardně BANGER FIT, dynamický název je otevřený technický požadavek. Žádné skutečné osobní či zdravotní údaje v návrhových souborech. Czech-first, překlady přes resources.

## 2. Logo a launcher ikona

Vizuální koncept je v `design-assets/brand-concept.png`: stylizovaná stuha B, vyjadřující plynulý pohyb a kontinuitu, doplněná slovním logem BANGER FIT. Grafický koncept vznikl generováním obrázku; samostatná SVG jsou ručně konstruované vektorové aproximace stejného motivu, nikoli přesný převod konceptu. Ke schválení se předkládá jeden směr, nikoli právně nebo technicky certifikovaná značka.

| Soubor | Použití |
|---|---|
| `brand-mark.svg` | samostatný symbol, transparentní pozadí |
| `logo-dark.svg`, `logo-light.svg` | vodorovné logo pro daný motiv, text zatím živý |
| `icon-foreground.svg`, `icon-background.svg` | oddělené návrhové vrstvy adaptive icon |
| `icon-monochrome.svg` | jednobarevný návrh pro themed icon |
| `icon-preview.svg` | orientační zaoblený náhled |

Pravidla: zachovat poměr stran, neměnit křivky či barvy lokálně, ochranný prostor kolem značky min. 1/4 výšky symbolu, slovní logo při čitelné šířce přibližně 160 dp a více; pod ní jen znak s dostupným názvem. Pro běžný text nelze používat logo jako font. Před finálním exportem převést schválený wordmark na křivky nebo zafixovat licencovaný font. Android adaptive vrstvy 108 × 108 dp, podstatný motiv v centrální bezpečné oblasti 66 × 66 dp (konzervativně uvnitř centrálního kruhu), pozadí přes celý formát. Bez vložené systémové masky do foreground/background. Monochrome pro podporované verze. Před vydáním ověřit kruh, squircle, zaoblený čtverec, launcher, tmavý/světlý systém a malou velikost, export Android resources a případně Play 512 × 512 dle aktuálních pravidel. Nevytváříme manifest ani APK v této etapě. Ověřit podobnost s existujícími značkami a ochranné známky před veřejným vydáním.

## 3. Barevné tokeny

| Token | Dark | Light |
|---|---|---|
| `background` | `#100B1A` | `#F8F3FA` |
| `surface` | `#21182F` | `#FFFFFF` |
| `raised` | `#302140` | `#F0E7F5` |
| `text` | `#F5EFFB` | `#24152F` |
| `muted` | `#C3B1D7` | `#655373` |
| `primary` | `#C399F7` | `#6A389B` |
| `onPrimary` | `#211033` | `#FFFFFF` |
| `outline` | `#876D9D` | `#806A91` |
| `success` | `#A8D9BE` | `#276547` |
| `warning` | `#F4CF91` | `#795019` |
| `error` | `#FFB3C0` | `#9B294A` |
| `info` | `#A9C9FF` | `#315B93` |
| `onSuccess` | `#15261E` | `#FFFFFF` |
| `onWarning` | `#2F2111` | `#FFFFFF` |
| `onError` | `#361520` | `#FFFFFF` |
| `onInfo` | `#12213A` | `#FFFFFF` |

Dekorativní akcenty: orchid #9655D5, blush #F0D8D1, sage #B7CBBE, plum #4D216C. Pouze pro ilustrace a dekorace, ne automaticky text či stavové indikátory. Semantické barvy odlišují stavy; barva sama nikdy nenese informaci. `onPrimary` je text/ikona na primárním tlačítku, `onSuccess` atd. na příslušné plné barvě. Outline pro ovládací prvky; dekorativní oddělovače nemusí být ovládací hranice. Gradienty a sklo výhradně za dekoracemi, obsah nad neprůhlednou podkladovou plochou s ověřeným kontrastem. Žádné svévolné hex hodnoty ve feature UI. Dynamic color není výchozí, aby neporušil značku; budoucí volitelný motiv jen s validovaným mapováním.

Kontrastní cíle: běžný text ≥ 4,5:1, velký text ≥ 3:1 (preferujeme 4,5), důležité netextové hranice a grafické prvky ≥ 3:1. Vypočteno 58/58 testovaných dvojic PASS, detaily `design-assets/DESIGN_VALIDATION.md`. Není to audit obrazovek, průhlednosti, grafů ani reálného telefonu. Disabled stav musí být srozumitelný i bez barvy. Loading nevyjadřovat pouze animací.

## 4. Typografie a lokalizace

Výchozí rodina: systémový sans-serif Androidu (typicky Roboto), bez povinného síťového fontu. Wordmark je samostatný asset. České znaky, číslice, diakritika a dlouhé překlady musí fungovat. Velikosti sp respektují font scale; uživatelská hustota nesnižuje cíle dotyku ani systémové zvětšení. Časovač, data a grafy preferují tabulární číslice, pokud je font podporuje; jinak zajistit stabilitu layoutu. Velké texty bez vynuceného ořezu. Text caps pouze krátká značka/štítek, nikoli celé instrukce.

| Role | Velikost / řádkování (sp) | Váha |
|---|---:|---:|
| display | 32 / 40 | 700 |
| headline | 26 / 34 | 600 |
| title | 20 / 28 | 600 |
| cardTitle | 18 / 24 | 600 |
| body | 16 / 24 | 400 |
| bodySmall | 14 / 20 | 400 |
| label | 14 / 20 | 500 |
| caption | 12 / 18 | 400 |
| timer | 48 / 56 | 600 |

## 5. Rozestupy, tvary, ikonografie

Mřížka 4 dp, povolené základní rozestupy 4/8/12/16/20/24/32/40/48/64 dp. Okraje kompaktního telefonu 16 dp, mezery karet 12–16 dp, vnitřek karty 16–20 dp; hero 24 dp. Radius 8 malé prvky, 12 controls, 20 karty, 28 hero, plný pill jen pro štítky a vybrané akce. Vynechat tvrdé stíny; použít plochu a okraj, jemné zvýraznění jen tam, kde pomáhá hierarchii. Ikony 20/24/32 dp, konzistentní outline, bez míchání stylů; jeden licencovaný zdroj, vlastní značkové symboly odděleně. Interaktivní plocha minimálně 48 × 48 dp, nesmí se překrývat. Dekorativní ikony bez zbytečného TalkBack popisu, samostatné ikony s významovým názvem.

## 6. Layout, navigace a dashboard

Compact (<600 dp) jedna hlavní kolona; dvojice menších karet jen pokud text zůstane čitelný, jinak jedna. Medium 600–839 dp a expanded ≥840 dp: rozšíření plochy, grid nebo list/detail, případně navigation rail. Rozhodovat podle skutečné velikosti okna, nejen telefonu. Respektovat system bars, cutout, klávesnici, edge-to-edge, orientaci a systémovou navigaci. Spodní menu: Domů, Plán, Coach, Aktivity, Přehled. Coach je vizuálně zvýrazněná, ale má stejné navigační chování a sémantiku jako ostatní; žádné překrývání obsahu. Zprávy, Zařízení, Academy, nastavení, soukromí a podpora z kontextu nebo top baru. Aktivní session má vlastní fokusovaný layout s bezpečnou pauzou, viditelným ukončením a potvrzením rizikové akce. Dashboard P0: dnešní návrh, Coach, historie/odpočinek. P1: uspořádání karet a skrytí; důležité systémové informace nezmizí jen kvůli skrytí karty. Žádný dashboard nekopíruje data z jiné feature; bere UI state.

## 7. Společné komponenty a jejich kontrakty

Všechny komponenty mají pouze prezentační odpovědnost, data/state a callback dodává feature. Používat Material 3 s vlastními tokeny. Žádné repository, Health Connect, časování session ani rozhodovací pravidla uvnitř komponent. Komponenty vytvářet podle potřeby; nepředimplementovat budoucí knihovnu.

| Název | Obsah / kontrakt | Povinné stavy | Priorita |
|---|---|---|---|
| BangerScaffold, TopBar, NavigationBar | title, nav items, current, onNavigate, insets | vybraný, default, back | P0 |
| BangerButton (primary/secondary/text/icon) | label, icon, enabled, busy, onClick | default, pressed, focused, disabled, busy | P0 |
| BangerCard / SectionHeader | title, supporting text, optional action/slot | static, clickable, focused, loading | P0 |
| BangerTextField / Choice / Switch | value, label, supporting error, onChange | empty, focus, invalid, disabled | P0 |
| ConsentRow / PermissionCard | purpose, status, next action | not granted, granted, revoked, unavailable | P0/P1 |
| CoachMessage / RecommendationCard | message, reason, alternatives, onAccept/onDecline | suggestion, accepted, declined, offline | P0 |
| PlanCard / CalendarCell | date, plan status, actions | planned, rest, changed, skipped, empty | P0/P1 |
| ExerciseCard / MediaPreview | catalog title, thumbnail, alt, source state | available, missing, loading, offline | P0 |
| SessionPlayer / SessionControls | step, remaining, phase, callbacks | ready, active, paused, rest, restored, stopped | P0 |
| StatCard / Chart | value, unit, period, source, timestamp, description | known, unavailable, stale, loading, empty | P0/P1 |
| HistoryRow / FeedbackSheet | recorded event, voluntary response | complete, partial, skipped, edit, cancel | P0 |
| Notice / EmptyState / ErrorState | reason, severity, optional retry/action | info, offline, warning, error, empty | P0 |
| ConfirmDialog / Sheet / Snackbar | action, description, cancel, undo where valid | focus, dismiss, busy | P0 |
| DeviceStatusCard / SyncIndicator | permission, source, status, last sync | off, granted, stale, failed, sync | P1 |
| ContentPackCard / ArticleCard | metadata, version, status, actions | available, cached, downloading, failed | P1 |

Každá interakce se testuje klávesnicí/externím vstupem, TalkBack a velkým textem podle relevance. Žádné skryté akce dostupné pouze gestem. Dialogy pro odstranění/export soukromých údajů uvádějí rozsah a důsledek; po úspěchu konkrétní stav. Chyby neslibují vyřešení, které nenastalo.

## 8. BANGER COACH — vizuální a komunikační identita

Ženská stylizovaná profesionální postava, přirozené proporce, jednoduché sportovní oblečení, klidné neutrální výrazy, konzistentní prostředí; žádné idealizované tělo, váhové srovnávání ani před/po. V MVP minimalistická značka a text, volitelné hlasové instrukce podle schválené specifikace. Animovaná trenérka a další vizuální varianty P2. V etapě 05 navrhnout referenční postavu, statické portréty a způsob animace; nejde o hotový 3D model. Uživatelka může vypnout avatar, hlas i proaktivní zprávy. Žádná reakce vytvářející závazek nebo stud. Každý návrh má srozumitelné vysvětlení, alternativu a odmítnutí. Explicitně označit stav offline nebo použití volitelné externí AI, nepředstírat odbornou kvalifikaci nebo diagnózu.

## 9. BANGER MOTION — instrukce a animace

P0 předrenderované 3D klipy a statické náhledy (technologický kandidát potvrzený až po spike). Jedna konzistentní scéna: čisté matné fialové neutrální pozadí, dostatečný kontrast končetin, přirozené proporce, celá postava v záběru, stabilní kamera. U každého cviku vhodný záběr (přední/boční podle obsahu), neutrální osvětlení, bez rušivých efektů nebo zdůrazňování vzhledu. Animace i text musí být odborně zkontrolovány před použitím; varianty postav a úhlů musí projít vlastní kontrolou. Katalog určuje ID, verzi, stav validace, alternativy a licenci. P0 referenční 3–5 animací, následně 12–16 ověřených cviků, P1 40–60. Offline základní balíček; chybějící médium zobrazí dostupný validovaný náhled a text nebo zabrání spuštění neúplné sestavy. Pauza, zpomalení, přeskok, odpočinek a ukončení jsou dostupné, bez automatického restartu po pádu. Session engine vlastní stav; UI nepoužívá svůj nezávislý časovač. Animace neslouží jako jediný zdroj instrukce.

## 10. Pohyb rozhraní a výkon

Tokeny 120 ms (rychlá odezva), 200 ms (standardní komponenta), 280 ms (přechod obrazovky), dekorativní přechod nejvýše 400 ms. Respektovat systémové animation scale a nastavení omezení animací. Reduced motion: žádné paralaxy, pulsující pozadí či opakující se dekorace, nahradit jemnou změnou stavu nebo okamžitým přechodem. Instruktážní pohyb je samostatně ovladatelný, ne dekorace. Nepoužívat trvale rozmazané velké plochy; shimmer vypnutelný a ukončený po načtení. Žádné blikání. Ověřit jank, spuštění, paměť, baterii a velikost instalace na cílovém telefonu; cíle z PRODUCT_SPEC, nikoli naměřené výsledky. Výchozí degradace efektů na solid surfaces, bez omezení hlavní funkce.

## 11. BANGER INSIGHTS — grafy a data

Grafy používají sémantickou paletu (primary + info + success, odlišné tvary/čáry/štítky); u více sérií povinná legenda a rozlišitelnost bez barvy. Žádné duhové skóre zdraví nebo nepodložené hodnocení těla. Důležité grafické prvky 3:1 proti podkladu; text 4,5:1. Čas, jednotky, interval, původ, aktuálnost a zóna jednoznačné. Nula není totéž jako chybějící údaj; nezobrazovat nulu při nepřipojených hodinkách. V případě neúplných dat mezera/explicitní nedostupnost, nikoli interpolace vydávaná za měření. Tabulková/textová alternativa k interaktivnímu grafu a dostupné jednotlivé body. Souhrny a karty využívají jednotné výpočty a vlastní data, nejsou diagnostikou. Žádné žebříčky ani tlak na výkon.

## 12. Přístupnost, soukromí a obsah

Android doporučuje 48 dp dotykové cíle; přebíráme kontrastní cíle WCAG 2.2 AA jako návrhový standard, nikoli prohlášení o úplné shodě. Systémové zvětšení textu až 200 % jako testovací minimum, dynamické zalomení, scroll při potřebě, čtečka obrazovky, smysluplné focus order, role a stateDescription. Zobrazovat chyby u konkrétních polí, neztratit zadané hodnoty, nabídnout dostupnou nápovědu. Stavové ikony s textem. Citlivé údaje nepatří do lock-screen oznámení, systémového náhledu či diagnostiky; privacy screen a případné zakrytí podle SECURITY.md. Volitelné souhlasy bez předvybraného povolení, plnohodnotná alternativa bez zařízení/AI. Nepožadovat zdravotní údaje od vlastníka projektu za uživatelku. Pro obrázky a ilustrace evidovat licenci, původ, autorství, revizi a přístupný popis podle DATA_MODEL. Žádné osobní fotografie bez souhlasu.

## 13. Implementační kontrakt a kvalita

Pozdější umístění: `core/designsystem` (theme, color, typography, spacing, shape, icons, components, motion, previews), případně zdroje značky v content/assets; konkrétní feature komponenty v jejich feature modulu. Jednotný MaterialTheme a vlastní tokeny přes úzké rozhraní. No feature imports v designsystem; žádná doménová logika. `DESIGN_TOKENS.json` je návrhový zdroj pro pozdější převod, ne běžící konfigurace. Výchozí dark/light/system volba; ukládat pouze zvolený motiv a hustotu do schváleného DataStore. Žádné paralelní UI pro každý motiv. Dodržovat limity souborů a funkčních jednotek z architektury. Dokumentační verze a změny tokenů schvalovat při zásadní změně identity.

## 14. Akceptační scénáře a předání do etapy 05

| ID | Ověření | Stav |
|---|---|---|
| DS-01 | Ploché barevné kombinace v obou motivech podle seznamu | PASS (58/58 výpočtů) |
| DS-02 | Syntaktická validita SVG a token JSON | PASS – struktura |
| DS-03 | Logo čitelné v malém rozměru, launcher masky, monochrome | naplánováno |
| DS-04 | System theme, ruční režim, restart a konzistentní komponenty | naplánováno |
| DS-05 | 48 dp cíle, TalkBack, focus order a font scale 200 % | naplánováno |
| DS-06 | Malý telefon, landscape, klávesnice, insets, medium/expanded | naplánováno |
| DS-07 | Contrast skutečných komponent, grafů a efektů | naplánováno |
| DS-08 | Offline, loading, error, empty, stale a chybějící média | naplánováno |
| DS-09 | Session synchronizace, pauza, obnova, reduced motion | naplánováno |
| DS-10 | Vizuální konzistence a odborná správnost instruktážních animací | naplánováno |
| DS-11 | Chování souhlasů, skrytí citlivých údajů, export/odstranění | naplánováno |
| DS-12 | Výkon a vizuální regresní testy na zařízení | naplánováno |

Etapa 05: prototypy onboarding/profil, Domů, Plán, Coach, Aktivity/katalog, detail cviku, aktivní session/pauza/odpočinek, Přehled a nastavení/soukromí; další obrazovky P1 dle potřeby. Ověřit oba motivy, klíčové chybové stavy, hierarchii, čitelnost a navigační scénáře. Připravit referenční postavu a storyboard animací, bez vydávání generovaného obrázku za odborně ověřenou instrukci. Finální assety a odborná validace budou následovat podle roadmapy. Teprve schválené prototypy budou předány do projektové infrastruktury.

## 15. Zdroje, omezení, stav

- Android adaptive icons: https://developer.android.com/develop/ui/compose/system/icon_design_adaptive
- Compose přístupnost: https://developer.android.com/develop/ui/compose/accessibility/api-defaults
- Android app accessibility: https://developer.android.com/guide/topics/ui/accessibility/apps
- Adaptive layout: https://developer.android.com/develop/adaptive-apps/guides/use-window-size-classes
- WCAG 2.2: https://www.w3.org/TR/WCAG22/ ; https://www.w3.org/WAI/WCAG22/Understanding/contrast-minimum ; https://www.w3.org/WAI/WCAG22/Understanding/non-text-contrast

Rozhodnutí autora: motiv stuhy B, konkrétní hex tokeny, systémový sans, rozměrová mřížka, typografická hierarchie, motion tokeny a katalog komponent; předkládáno ke schválení. Koncept board a vektorové skici se vizuálně mírně liší; po schválení sjednotit finální wordmark. Neproběhlo ověření ochranných známek, licencí případných budoucích externích assetů, skutečného launcheru, UI testy ani měření výkonu. Výchozí grafické návrhy nejsou finální Android resources. Nebyl vytvořen repozitář, produkční kód ani APK, nebyly použity skutečné zdravotní údaje ani placené externí služby. Předchozí dokumenty zůstaly beze změny. Další krok: schválení Design Systemu a etapa 05 VISUAL PROTOTYPES.

## Visual Alpha 3.7 — 2026-12-30

Shared `BangerShapes` tokens preserve existing geometry: hero 28, summary 24, card 20, control 16, artwork 14, compactArtwork 12, navigationItem 18 dp; navigationPanel top corners 20 dp. Nine home feature components migrated. No palette or typography changes.
