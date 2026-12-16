# BANGER FIT NEW GENERATION — PRODUCT_SPEC

Verze: 1.0 (návrh k produktovému schválení)  
Datum: 2026-12-16  
Etapa: 01 — Master Product Specification  
Vstup: dokončený produktový rozhovor A–K  
Původní projekt: https://github.com/petrmalatnhl19/banger-fit-vera (pouze inspirace, bez změn)

## 1. Produktová vize a hranice

BANGER FIT je soukromá personalizovaná Android aplikace pro dospělou uživatelku, později potenciálně veřejná wellness platforma pro dospělé. Pomáhá s pohybem, odpočinkem, zdravými návyky, plánováním a srozumitelným přehledem vlastních aktivit. Uživatelka má kontrolu nad plánem, souhlasy a údaji. Nejde o diagnostický prostředek ani náhradu odborné péče. Nepoužívá tlak na vzhled, výkon, penalizaci, povinné série ani dohánění zameškaného pohybu. Další věkové skupiny jen po samostatném bezpečnostním posouzení.

První platforma Android; budoucí iOS je možnost, nikoli závazek kompatibility existujícího kódu. Základní funkce fungují offline a bez účtu. Osobní data primárně lokálně; cloud a externí AI volitelné až po schválení nákladů a ochrany dat. Čeština jako první jazyk; překlady oddělené od logiky. Značka BANGER FIT s personalizovaným názvem uvnitř aplikace; změna názvu na ploše je technicky otevřená.

## 2. Prioritizace

- P0: nutné pro první bezpečné použitelné soukromé MVP.
- P1: první rozšíření po stabilizaci MVP; zahrnuje cílovou počáteční knihovnu a integrace.
- P2: pokročilé funkce dlouhodobé vize.
- P3: podmíněné budoucí rozšíření; není autorizováno k implementaci bez splnění podmínek.

Priorita je návrh autora specifikace, nikoliv změna již schválených produktových požadavků. Počet cviků 40–60 je cílem první rozšířené knihovny, nikoli navrženého malého MVP. MVP s 12–16 odborně zkontrolovanými cviky je návrh k potvrzení. Žádné datum vydání ani rozpočet nejsou závazně schváleny.

## 3. Funkční požadavky (traceabilita A–K)

| ID | Zdroj | Požadavek a akceptace | Priorita |
|---|---|---|---|
| PROF-01 | A,B,J,K | Lokální profil, úvodní dotazník a základní rozhovor s trenérkou; editace a přeskočení nepovinných položek bez zablokování aplikace. | P0 |
| PROF-02 | B | Individuální preference, zkušenosti všech úrovní, čas, energie, vybavení, odpočinek; změny se promítnou do návrhů, ne do historie. | P0/P1 |
| PROF-03 | B | Rozšiřitelný katalog vybavení; 13 typů aktivit: domácí cvičení, chůze, běh, kolo, jóga, pilates, mobilita, protahování, tanec, dechová/relaxační cvičení, posilování, plavání, regenerace. MVP podporuje omezený validovaný podvýběr; ostatní postupně. | P0/P1 |
| PLAN-01 | E | Denní a týdenní adaptivní plán, ruční úprava, odpočinek, potvrzení významných změn; vynechání bez penalizace. | P0 |
| PLAN-02 | E | Měsíční kalendář, vlastní a oblíbené sestavy, vyhledávání a historie změn plánu. | P1 |
| PLAN-03 | B,E | Dobrovolná zpětná vazba před/po aktivitě, dostupný čas a preference; při chybějících údajích bezpečný základní režim. | P0 |
| CAT-01 | D,K | Jeden katalog se stabilními ID; názvy, kategorie, varianty, vybavení, instrukce, zapojené svalové skupiny, upozornění, zdroje, licence, verze a stav odborné kontroly. Automatická validace odhalí neúplný záznam. | P0 |
| CAT-02 | D | 40–60 cviků v první rozšířené knihovně; pokročilé filtry, oblíbené, alternativy podle zkušeností a možností. MVP má 12–16 cviků, jednoduché filtry a bezpečné alternativy. | P0/P1 |
| MOT-01 | A,D,E | Statické 3D náhledy a plynulé animace, animované série, více úhlů dle cviku, regulace rychlosti. MVP obsahuje validované animace v základní offline sadě. | P0/P1 |
| MOT-02 | D,G | Více volitelných postav s přirozenými proporcemi; jednotný styl. Společná kostra/retargeting je pouze kandidát k ověření; pohyb každé varianty musí být správný. | P2 |
| SES-01 | D,E | Jednotný stav aktivity: příprava, průběh, pauza, odpočinek, dokončení/ukončení; synchronizace animace, času a hlasu; ruční/automatický přechod, náhled dalšího cviku, zvuk/vibrace volitelné. | P0 |
| SES-02 | E | Průběžné lokální uložení; restart či přerušení nezpůsobí duplicitu ani ztrátu potvrzených dat; nabídka obnovy, nikoli automatické pokračování po pádu. Zachování aktivní obrazovky volitelně. | P0 |
| SES-03 | E,F | Ruční záznam venkovní aktivity, později import; skutečný záznam oddělen od plánu. | P0/P1 |
| COA-01 | A,B,C | Offline pravidlová trenérka, přizpůsobení doporučení, vysvětlení a alternativy; možnost odmítnutí; bezpečnost má přednost. | P0 |
| COA-02 | C | Ženská identita a hlas, přizpůsobitelný styl, animovaná postava nebo minimalistický režim; volitelné předčítání a hlasové instrukce. MVP minimalistická podoba a základní hlasové instrukce. | P0/P2 |
| COA-03 | C,H,I | Ranní a denní doporučení, týdenní vyhodnocení, transparentní historie změn, dobrovolná editovatelná paměť; měsíční souhrny později. | P0/P1 |
| COA-04 | C,J | Volitelná konverzační AI a hlasový vstup, vyměnitelný poskytovatel, lokální jádro funkční bez API. Externí model nesmí obcházet pravidla ani přímo měnit plán, přistupovat k datům či provádět akce bez kontroly. | P2 |
| DEV-01 | F | Health Connect jako integrační základ; pouze čtení povolených údajů; Garmin Connect jako předpokládaný zdroj, ověřit konkrétní zařízení a typy dat. | P1 |
| DEV-02 | F | Import při otevření, ručně a na pozadí dle oprávnění a systémových možností; evidence zdroje, času vzniku/importu, validity, deduplikace a poslední synchronizace. | P1 |
| DEV-03 | F | Centrum zařízení, diagnostika, selektivní oprávnění, odvolání a odstranění importovaných dat; funkčnost bez zařízení; žádné vymyšlené údaje. Odstranění z BANGER FIT neznamená automaticky odstranění z Health Connect či Garminu. | P1 |
| DEV-04 | F | ETA/VITAL BODY PLUS pouze po ověření podporované integrační cesty; další kompatibilní zařízení později. | P3 |
| INS-01 | H | Historie aktivit, denní/týdenní souhrn, podrobnosti a opravy vlastních záznamů; importované údaje mají viditelný původ. | P0 |
| INS-02 | H | Interaktivní grafy, den/týden/měsíc/rok/vlastní období, kalendář, vyhledávání a filtrování včetně zdroje; nastavitelné pořadí a viditelnost karet. | P1 |
| INS-03 | H | Samostatný přehled spánku, odpočinku a subjektivní pohody; pouze skutečně dostupné údaje ze zařízení, dobrovolný deník, souhrny s omezeními dat. | P1 |
| INS-04 | A,H | Volitelné osobní milníky a pohybové výzvy bez tlaku, včetně ocenění odpočinku. Bez veřejných žebříčků a povinných sérií. | P2 |
| INS-05 | H,K | Lokální export vybraných vlastních údajů; oddělit čitelný export od šifrované obnovitelné zálohy. Výslovné upozornění na citlivost exportu. | P0 |
| UI-01 | G | Purple Luxury + Wellness Soft, technologické prvky statistik, nová značka, logo, ikona a úvodní obrazovka. Tmavý/světlý/systémový motiv ze společných tokenů. | P0 |
| UI-02 | G | Spodní navigace s výrazným vstupem do Coach; jednotné komponenty, kontrast, zvětšení textu, čitelné chybové stavy, omezení animací a různé displeje. | P0 |
| UI-03 | G,H | Nastavitelné karty dashboardu, motivy, hustota zobrazení, jemné světelné/skleněné efekty a plynulé přechody, pokud nezhorší výkon či přístupnost. | P1 |
| NOT-01 | I | Lokální připomínky aktivit a odpočinku, opt-in, klidové hodiny, respektování Nerušit, kategorie, limit četnosti, vypnutí, citlivý obsah skrytý ve výchozím stavu. | P0 |
| NOT-02 | I | Ranní/večerní zprávy, týdenní souhrny, dobrovolná připomínka pití, synchronizační chyby, centrum zpráv a historie. | P1 |
| NOT-03 | I | Odložení, přesunutí, změna či vynechání z oznámení; ověření aktuálnosti, deduplikace, adaptivní komunikace; hlasové odpovědi v aplikaci volitelné. | P1/P2 |
| EDU-01 | A,K | BANGER ACADEMY: odborně podložené materiály o pohybu, spánku, regeneraci a návycích; zdroj, licence, datum revize; propojení s katalogem a Coach. Základní bezpečnostní nápověda v MVP. | P0/P1 |
| SEC-01 | F,J,K | Centrum soukromí, dobrovolné souhlasy, minimální oprávnění, odstranění a export, volitelné biometrické uzamčení nebo systémový PIN. Žádné zdravotní údaje v GitHubu, logách ani testovacích datech. | P0 |
| SEC-02 | F,J | Ruční/automatická šifrovaná záloha, bezpečná obnova a možnost uložení mimo telefon na zvoleném místě; plán obnovy klíče, autentizace, integrity a migrací. Automatické zálohy pouze v povoleném režimu. | P0/P1 |
| SEC-03 | C,K | Společné bezpečnostní zásady pro plán, cviky a trenérku; při bezpečnostní nejistotě nepokračovat v nevhodné aktivitě, nabídnout odpočinek či vhodnou odbornou pomoc; žádné diagnózy, předpisy nebo nátlak. | P0 |
| OPS-01 | J,K | Nový soukromý repozitář, development/testing/production, oddělené aplikace a data, CI, podepisování, migrace, verzování a ověřené aktualizace; žádný zásah do původního projektu. | P0 |
| OPS-02 | J,K | Lokální diagnostika bez osobních údajů; bezpečný export po kontrole uživatelem; skutečná anonymita se neprohlašuje bez ověření. | P0/P1 |
| OPS-03 | D,J,K | Verzované obsahové balíčky, offline jádro, kontrola integrity a kompatibility, bezpečný návrat ke starší funkční sadě; budoucí administrační UI jen dle potřeby. | P1/P3 |
| OPS-04 | J | APK nejprve soukromě, kontrola verzí a bezpečná instalace v mezích Androidu; Google Play později, bez obcházení systémových potvrzení. | P0/P3 |
| OPS-05 | J,K | Bez povinných nákladů, schválení výdajů, účty/cloud/iOS a veřejné vydání podmíněny samostatným rozhodnutím a bezpečnostní kontrolou. | P3 |
| HELP-01 | K | Úvodní průvodce, kontextová nápověda, centrum podpory; diagnostická informace oddělená od zdravotních dat. | P0/P1 |

## 4. Informační architektura a obrazovky

| Navigační oblast | Obrazovky | První rozsah |
|---|---|---|
| Domů | Denní přehled, stav plánu, návrh aktivity/odpočinku, stav importu | P0; nastavitelné karty P1 |
| Plán | Den, týden, detail návrhu, potvrzení změny, měsíc, vlastní sestavy | den/týden P0; ostatní P1 |
| Coach | Rozhovor, návrhy, důvody, alternativy, zpětná vazba, paměť a nastavení | pravidlový průvodce P0; AI/avatar P2 |
| Aktivity | Katalog, detail cviku, filtry, průvodce, pauza, dokončení, ruční záznam | základ P0; rozšíření P1/P2 |
| Přehled | Historie, detail aktivity, grafy, spánek a regenerace, deník, souhrny | historie P0; komplexní přehled P1 |
| Nastavení | Profil, vzhled, oznámení, zařízení, soukromí, zabezpečení, zálohy, export, diagnostika | základ P0; zařízení P1 |
| Další | Úvodní průvodce, zprávy, Academy, nápověda, informace o verzi | základní nápověda P0; rozšíření P1 |

## 5. Hlavní uživatelské scénáře a akceptace

1. První spuštění: bez registrace, srozumitelné vysvětlení, nepovinné položky lze přeskočit. Bez zařízení a internetu lze otevřít plán a katalog.
2. Denní plán: uživatelka vybere dostupný čas a preference; trenérka nabídne aktivitu nebo odpočinek s vysvětlením. Odmítnutí nezmění historii ani nevytvoří penalizaci.
3. Průvodce: validovaná offline sestava, animace, časovač a hlas odpovídají aktuálnímu kroku. Pauza zastaví průběh, ukončení respektuje volbu uživatelky.
4. Přerušení: po restartu lze obnovit potvrzený průběh, odmítnout obnovu nebo ukončit. Jeden identifikátor session zabrání dvojímu záznamu.
5. Import: po udělení oprávnění se načtou pouze povolené údaje, opakovaný import nevytvoří duplicity; zamítnutí/odvolání nezablokuje aplikaci. Žádná data se nevymýšlejí.
6. Historie: plánovaný a provedený stav se nezaměňují. Úprava ručního záznamu nepoškodí zdroj importovaných záznamů.
7. Ochrana údajů: uživatelka vidí souhlasy a může exportovat/smazat lokální data. Po smazání zrušit související oznámení a zabránit nechtěnému obnovení z automatického importu bez rozhodnutí uživatelky. Externí zdroje a starší zálohy řešit zvlášť.
8. Záloha a obnova: šifrovaný soubor lze ověřit a obnovit na jiném zařízení s oprávněným přístupem; poškozený soubor nebo nesprávný klíč nesmí přepsat existující data.
9. Aktualizace: ověřený podepsaný balíček; migrace zachová data, neúspěch nezničí historii. Strategie návratu nesmí předpokládat libovolný downgrade databáze.
10. Oznámení: respektují souhlas, klidové hodiny a vypnutí; po změně plánu se zastaralé připomínky zruší. Nejsou zaručeny přesné časy při systémových omezeních.

## 6. Navržený rozsah vydání

- Technické ověření (před rozsáhlým vývojem): malý prototyp animací 3–5 cviků, výkon na cílovém Androidu, synchronizace animace/hlas/čas, ověření Health Connect a datových typů, bezpečnost záloh. Prototyp není produkční kód ani potvrzení kompatibility.
- MVP 0.1: lokální profil, základní trenérka, denní/týdenní plán, 12–16 validovaných cviků, offline animace a průvodce, historie, základní přehled, připomínky, ochrana údajů a šifrovaná ruční záloha/obnova; stabilní testovací build a ověření na telefonu.
- 0.2–0.4: katalog rozšířený na 40–60 cviků, vlastní sestavy, pokročilé filtry a pohledy, měsíční kalendář, Health Connect (po ověření), automatická záloha, statistické centrum, zprávy, Academy a správa balíčků. Pořadí jednotlivých funkcí podle závislostí a rizik.
- 1.0: stabilní soukromé vydání se schválenými funkcemi P0/P1, bezpečnostní a výkonová kontrola, doložené testy. Pokročilá AI a avatar nejsou blokátory stabilního vydání.
- 1.x+: volitelná AI, hlasový vstup, animovaná trenérka, více instruktážních postav, rozšířená motivace bez nátlaku; samostatná kontrola nákladů a soukromí.
- Později podmíněně: ETA, účty/cloud, iOS, veřejné Google Play vydání, další jazyky a správa obsahu. Přesná čísla verzí jsou pracovní.

## 7. Nefunkční požadavky

Offline: základní profil, plán, katalog, průvodce, historie a pravidlová doporučení fungují v režimu letadlo. Odmítnutá oprávnění, chybějící údaje a neúspěšná synchronizace mají bezpečný náhradní režim.

Výkon: navržené měřitelné cíle k potvrzení na referenčním telefonu: studený start do 2,5 s v mediánu; plynulé animace s cílem 30+ fps; měřit p95 startu, propady snímků, paměť, velikost instalace a spotřebu baterie. Žádný z cílů dosud nebyl změřen. Konkrétní limity velikosti a baterie až po prototypu.

Přístupnost: systémová velikost textu, čtečka obrazovky, srozumitelný kontrast, ovládání bez závislosti na barvě a animaci, možnost omezení animací, textová alternativa k hlasu, české texty bez napevno vložených řetězců.

Spolehlivost: transakční zápisy, stabilní identifikátory, migrace, idempotentní import, ochrana před souběžnými zápisy; jedna metodika agregací pro všechny obrazovky a trenérku.

Bezpečnost: minimální oprávnění, žádné tajné klíče v klientovi/repozitáři, kontrola přenosu dat, podepsané aktualizace, zajištění záloh a důvěryhodných zdrojů obsahu. Externí AI ve výchozím stavu nemá přístup k citlivým datům; případný minimální přenos vyžaduje samostatný návrh a informovaný souhlas.

## 8. BANGER DEVELOPMENT STANDARD

Nejprve požadavky, architektura, potom implementace. Jeden zdroj pravdy pro cviky, plán, historii, statistické výpočty a pravidla. Oddělit UI, aplikační logiku, data, integrace a platformní funkce podle skutečné potřeby. KISS, DRY, SRP, SOLID přiměřeně, YAGNI. Pracovní názvy BANGER modulů nejsou požadavek na samostatné služby nebo Gradle moduly. Žádné mikroslužby/cloud bez důvodu.

Před změnou ověř stav větve, otevřené PR a aktuální PROJECT_STATE. Vlastnictví práce a rozsah evidovat; neprovádět paralelně překrývající se změny. Malé přezkoumatelné změny, izolované experimenty, automatické kontroly; sloučení pouze při splnění schválených podmínek. Zásadní změny, výdaje, nevratné operace, přístup k citlivým datům a původní projekt vyžadují výslovný souhlas. Stav plánováno/implementováno/otestováno/sloučeno/nasazeno/produkčně ověřeno vždy odděleně.

## 9. BANGER CODE QUALITY STANDARD

Kontrolní hranice ručně udržovaného kódu: HTML 300, CSS 400, JS/TS 400, Kotlin/Dart 500, UI komponenta 250, funkce 60 řádků; přísnější hranice platí při souběhu. Jsou spouštěčem přezkumu, ne důvodem mechanického dělení. Pro výjimku evidovat soubor/symbol, důvod, odpovědnost, riziko a další revizi. Generovaný kód a externí knihovny evidovat odděleně.

CI: formátování, lint, typová kontrola, kompilace, unit/integration/UI dle etapy, architektonické hranice, kruhové závislosti, velikost a složitost, duplicity, nepoužívaný kód, bezpečnost závislostí a tajných údajů, kontrola katalogu/assetů. Přesné nástroje a prahy komplexity či znaků zvolit v etapě 02; blokovat nové závažné porušení, nepoužívat bezdůvodné globální výjimky. Minimalizovat CSS !important, pokud se CSS použije. Po významné etapě report největších souborů, složitosti, závislostí, duplicit, velikosti aplikace a dluhu. Externí AI audity ověřovat proti skutečnému kódu.

## 10. Testovací strategie a výstupní brány

P0: unit testy pravidel, časovače, stavu session a agregací; integrační testy persistence, migrací a obnovy; UI test základních scénářů; offline, restart, zamítnutá oprávnění, výpadek, duplicitní import, změna plánu, aktualizace, ztráta dat a obnova. Health Connect testovat synteticky a později na oprávněném zařízení, nikdy nahráváním soukromých dat do CI. Instruktážní animace a obsah zkontrolovat proti odborným zdrojům před reálným používáním; kvalifikovaná odborná kontrola před veřejným vydáním.

Brána etapy: splněné požadavky, důkazy testů, bezpečnost, architektura, technický dluh, dokumentace, známé problémy, návrat/obnova, další krok. Dokumentační etapa má dokumentační kontrolu a neaplikovatelné runtime testy výslovně označené. Produkční brána navíc skutečný instalovatelný build a ověření na telefonu. Zelená CI není dokladem produkční funkčnosti.

## 11. Roadmapa a dokumentace

00 rozhovor (dokončen), 01 specifikace (návrh), 02 architektura a technické ověření, 03 data a bezpečnost, 04 Design System, 05 prototypy, 06 nový repozitář a CI, 07 základ/navigace, 08 profil, 09 katalog, 10 plán a průvodce, 11 Coach, 12 statistiky, 13 integrace, 14 notifikace/zálohy/synchronizace, 15 komplexní testování, 16 vydání, 17 dlouhodobý rozvoj. Pořadí implementačních kroků upravit podle závislostí; bezpečnostní a zálohovací minimum musí předcházet reálným osobním datům.

Dokumentace budoucího repozitáře: AGENTS.md, README.md, PRODUCT_SPEC.md, ARCHITECTURE.md, ROADMAP.md, PROJECT_STATE.md, CHANGELOG.md, DATA_MODEL.md, DESIGN_SYSTEM.md, TESTING.md, SECURITY.md, DEPLOYMENT.md, KNOWN_ISSUES.md, TECHNICAL_DEBT.md, INTEGRATIONS.md a ADR. Udržovat jeden autoritativní dokument pro každou oblast, odkazy místo duplicit. PROJECT_STATE eviduje verzi, etapu, commit/větev/PR, výsledky testů, rozpracování, blokátory a další krok. Pravidelný MASTER QUALITY AUDIT zahrnuje architekturu, funkčnost, data, bezpečnost, design, výkon, automatizaci, dokumentaci a dluh.

## 12. Otevřená rozhodnutí a rizika

| Riziko | Opatření / brána |
|---|---|
| Rozsah produktu | MVP a etapové dodávání; žádná implementace všech funkcí současně. |
| 3D animace, více postav, správnost pohybu | Referenční sada, porovnání předrenderovaných a runtime animací, kontrola výkonu a odborná validace; formát zatím nezvolen. |
| Health Connect/Garmin | Ověřit aktuální dokumentaci, konkrétní generaci, skutečný přenos, oprávnění a chování na pozadí; žádné tvrzení o přístupu ke konkrétním datům bez ověření. |
| ETA | Kompatibilita nepotvrzena; není podmínkou MVP ani první stabilní verze. |
| AI | Posouzení poskytovatele, ceny, přenosu dat, bezpečnostního rozhraní a zneužití; offline alternativa. |
| Šifrovaná obnova | Návrh správy klíčů, obnovy mimo telefon, integrity a migrací; test na jiném zařízení. |
| Android distribuce | Ověřit podepisování, bezpečný upgrade, systémová omezení, oddělení testovací a produkční aplikace. |
| Veřejné vydání | Samostatné posouzení aktuálních pravidel platformy, ochrany osobních údajů, práv obsahu a odborné správnosti. |
| Provozní náklady | Ověřit ceny až při architektuře; žádné výdaje bez souhlasu. |
| iOS | Budoucí možnost; nebudovat multiplatformní abstrakce bez prokázaného přínosu. |

## 13. Stav a rozhodovací brána

Etapa 00: produktový rozhovor A–K dokončen. Etapa 01: návrh specifikace sestaven; čeká na schválení vlastníkem. Rozdělení P0–P3, velikost MVP, pracovní verze a výkonnostní cíle jsou doporučená rozhodnutí autora, nikoli potvrzené požadavky. Technický výběr, databázový model, přesné náklady a designové prototypy budou samostatné etapy. Žádný repozitář, kód, infrastruktura, produkční změna ani skutečné runtime testy nebyly provedeny. Další krok po schválení: ETAPA 02 — Master Architecture, porovnání technologií a plán ověření kritických předpokladů. Původní projekt se nemění.
