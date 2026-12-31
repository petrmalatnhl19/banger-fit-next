# BANGER FIT — vizuální audit 3.2

30. 12. 2026 • Pouze dokumentace. [Foundation 3.1](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52825864662) • eec0d4a29c432f233dbc7be04bb287d945fea324

Ověřen archiv SHA-256, 25 snímků, výsledek 21/21 testů bez přeskočení. Porovnáno šest českých obrazovek v tmavém režimu na emulátoru 320 × 640 s trojicí návrhů. Doplňková kontrola dostupných českých snímků světlého motivu, většího písma a širokého okna. Pokrytí variant není úplné. Telefon ani TalkBack neověřeny.

Zachovat navigaci podle DESIGN_SYSTEM.md, označení vývojového náhledu, možnost skrýt portrét a oddělení ukázkových dat. Předlohy se liší v navigaci a rozsahu. Žádné simulované zdravotní údaje pro vyplnění prostoru.

## Doporučené pořadí

1. Plán, Trenér a Přehled — odstranit zavádějící popisky a zvýraznit dostupné akce.
2. Domů, Aktivity a Nastavení — omezit opakování, zachovat čitelnost a jednotné obrázky pro stejnou aktivitu.
3. Ověřit i světlý motiv a 200% písmo pro Plán, Trenéra, Aktivity a naplněný Přehled. Zkontrolovat posun k poslední akci, dotykové cíle alespoň 48 dp a fyzický telefon.

## Domů — Co dnes otevřít?

`home-cs-dark.png`

Krajina a dvojice Pohyb a Odpočinek už dávají obrazovce vlastní tvář. Nad nimi má ale první místo počet ukázkových záznamů, který je při spuštění nulový.

Přesunout volbu Pohyb a Odpočinek hned pod krajinu. Prázdný deník nabídnout jako odkaz. Po přidání aktivity ukázat počet.

**Kontrola.** Obě volby i cesta do deníku jsou dostupné bez posunu při běžném písmu.

## Plán — Týden na prvním místě

`plan-cs-dark.png`

Karta „Zatím bez plánu“ má větší váhu než výběr dnů. Uživatel tak může přehlédnout, že na dny lze klepnout.

Dát nad dny krátký nadpis „Ukázkový týden“. Upozornění, že vlastní plán zatím nelze uložit, přesunout pod detail dne. Zachovat rozlišení odpočinku a pohybu.

**Kontrola.** Všech sedm dnů i detail jsou vidět při šířce 320 dp a běžném písmu. Ukázka nepůsobí jako osobní plán.

## Trenér — Otázka bez možnosti odpovědět

`coach-cs-dark.png`

„Jak se dnes cítíš?“ vypadá jako začátek rozhovoru. Karta ale odpověď nepřijme a několik vět popisuje budoucí funkce.

Použít jednotné označení „Trenérka“. Vedle portrétu ukázat, co jde otevřít už teď. Nabídnout Aktivity a ukázkový týden. Zachovat vysvětlení, že osobní rady jsou vypnuté.

**Kontrola.** Obě volby mají funkční cíl. Skrytí portrétu nezanechá prázdné místo.

## Aktivity — Ilustrace už plní svůj účel

`activities-cs-dark.png`

Všechny čtyři kategorie jsou vidět. Úvodní věta a výzva k výběru se významově překrývají. Předloha ukazuje knihovnu cviků, což je jiná funkce.

Zachovat obrázky a volbu celým řádkem. Úvod zkrátit na „Vyber typ ukázkové aktivity“. Po výběru zvýraznit vazbu mezi řádkem a detailem.

**Kontrola.** Po rozbalení je jasné, ke které aktivitě patří tlačítko. Lze dosáhnout i na poslední volbu.

## Přehled — Co znamená plný pruh?

`journal-cs-dark.png`

Jediná chůze vyplní celý pruh. Bez popisu může vypadat jako splněný cíl. Ve spodní části je na první pohled vidět jen část dalšího tlačítka.

Pojmenovat graf „Podíl záznamů podle aktivity“. Uvést počet z celku. Zkrátit opakované texty a posunout přidání další aktivity blíž k souhrnu.

**Kontrola.** Jedna chůze ze dvou položek zabere polovinu pruhu. Smazáním posledního záznamu graf zmizí.

## Nastavení — Vysvětlit dočasnost voleb

`settings-cs-dark.png`

Volby motivu a přepínač portrétu jsou čitelné. Při větším písmu je nutné k přepínači posunout obsah. Úvod neříká, jak dlouho nastavení vydrží.

Ponechat plné názvy a velké dotykové plochy. Místo obecného úvodu uvést, že nastavení platí pro tento náhled a po novém spuštění se může obnovit výchozí stav.

**Kontrola.** Při zvětšeném písmu lze přepínač zobrazit posunem a vypnout portrét v obou sekcích.
