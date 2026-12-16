# BANGER FIT – VISUAL PROTOTYPES 1.0

Etapa 05 · 16. 12. 2026 · návrh ke schválení. Navazuje na PRODUCT_SPEC.md, ARCHITECTURE.md, DATA_MODEL.md, SECURITY.md a DESIGN_SYSTEM.md. Žádný nový repozitář, produkční kód ani změna původní aplikace.

## 1. Výstupy a autorita
- `BANGER_VISUAL_PREVIEW.html`: samostatný offline proklikávací prototyp, autoritativní pro návrh navigace a stavů; není Android aplikací.
- `prototypes/visual-concept.png`: obrazový koncept atmosféry, nikoli zdroj přesných rozměrů, textů, dat nebo instruktážních pohybů.
- `prototypes/dashboard-dark.png`: zachycený náhled předchozího běhu prototypu.
- `VISUAL_VALIDATION.json`: kontrola v Chromium; HTML načteno jako obsah stránky, protože přímá file:// navigace je v testovacím prostředí blokována.
- Závazné barvy, typografie a komponenty: DESIGN_SYSTEM.md. V případě konfliktu má schválená specifikace přednost před vizualizací.

## 2. Mapa obrazovek
| Stav | Účel | Priorita |
|---|---|---|
| home | Denní dashboard, vstupy do plánu, coach a přehledů | P0 |
| onboarding | Lokální profil, dobrovolné preference, přeskočení integrace | P0 |
| plan | Denní/týdenní plán a potvrzování změn | P0; měsíc P1 |
| coach | Lokální trenérka, vysvětlení, alternativy | P0; externí AI/animovaný avatar P2 |
| activities | Katalog a vyhledávání | P0; pokročilé filtry P1 |
| exercise | Detail a pozice pro ověřené médium | P0 |
| session | Přehrávač, pauza, časovač jako demonstrační hodnota | P0 |
| rest | Přestávka | P0 |
| restore | Obnova až po výslovném potvrzení | P0 |
| complete | Souhrn, nepovinná zpětná vazba | P0 |
| insights | Přehledy a společné statistiky | P0; rozšířené P1 |
| history | Prázdný stav a historie | P0 |
| recovery | Odpočinek, dobrovolná zpětná vazba | P0 základ; pokročilé P1 |
| devices | Integrace a diagnostika, bez tvrzení o připojení | P1 |
| academy | Kategorie ověřeného vzdělávání | P1 |
| privacy | Souhlasy, paměť, záloha, odstranění | P0 |
| settings | Motiv, profil, soukromí, odkazy na další sekce | P0 |
| messages | Centrum zpráv, klidové hodiny | P1; základní připomínky P0 |
| support | Nápověda, diagnostika a verze | P0 základ; rozšíření P1 |

## 3. Navigace a interakce
Spodní lišta Domů / Plán / Coach / Aktivity / Přehled. Nastavení a další sekce dostupné ze vstupních obrazovek. V režimu aktivity je lišta skrytá. Základní průchod: dashboard → coach → katalog → detail → simulace přehrávače → pauza/odpočinek → souhrn → historie. Obnova zobrazuje volbu pokračovat nebo ukončit, nikdy automatický start. Tlačítka se zástupnou funkcí výslovně oznamují demonstraci; nejde o ukládání ani reálné změny.

## 4. Vizuální identita trenérky
Stylizovaná dospělá ženská postava v běžném sportovním tričku a neutrálním prostředí; profesionální, klidná a přístupná. Bez důrazu na tělesný vzhled, bez srovnávání postav. Fialové akcenty a jednotný symbol značky. Minimalistický textový režim plnohodnotný. Obrazový koncept je pouze reference; finální 3D model, rig, animovaný avatar a hlas nejsou vytvořeny. Před publikací prověřit licenci, konzistenci postavy, srozumitelnost a volitelnost.

## 5. BANGER MOTION
Náhled média nahoře, název, ovládání, čitelný stav, čas, následující krok, pauza a ukončení. Oddělit přehrávač od Session Engine. Základní offline sada; nejprve 3–5 referenčních animací pro technický test, pak 12–16 ověřených cviků pro MVP a 40–60 pro rozšíření. Předrenderované klipy jsou schválený směr, nikoli otestovaný formát. Pohyby a instrukce z obrazového konceptu nejsou odborně validované a nesmějí být použity jako hotový návod. Před vydáním ověřit správnost, čitelnost, varianty, licence, výkon a synchronizaci. Zástupné médium v HTML není skutečná animace.

## 6. Přístupnost a soukromí
Použít přesné tokeny Design Systemu, systémové zvětšení textu, 48 dp dotykové cíle v Androidu, čitelné stavy nezávislé na barvě a možnost omezení animací. Prototyp nepoužívá osobní údaje, skutečná měření, oprávnění zařízení, síťové API ani perzistentní úložiště. Chybějící údaje nesmí být prezentovány jako nuly nebo skutečná skóre. Žádný tlak na vzhled, výkon či odpočinek. Obrazová maketa obsahuje ilustrační texty a nesprávný den v týdnu u 16. 12.; skutečné UI použije systémové datum a lokalizaci.

## 7. Kontrola a omezení
Opakovaná kontrola HTML v headless Chromium: 19 stavů × 2 motivy × 2 šířky (360 a 480 CSS px) = 76/76; kontrolována existence hlavního nadpisu a absence horizontálního přetečení dokumentu. Ověřeno otevření trenérky, pauza/pokračování, přechod do odpočinku a zpět, simulovaná obnova, přepnutí motivu. Bez zachycených JS chyb a externích HTTP(S) požadavků v testu. Nejde o kompletní vizuální regresní sadu, TalkBack, Android test, ověření skutečné obnovy po restartu, animací, časovače, integrací nebo zabezpečení. Přímé otevření lokálního souboru na cílovém telefonu nebylo ověřeno.

## 8. Předání do etapy 06
Po schválení založit nový soukromý repozitář oddělený od původního projektu, importovat schválenou dokumentaci, vytvořit AGENTS.md, ROADMAP.md, PROJECT_STATE.md a další dokumenty dle standardu, navrhnout CI a oddělené build varianty. Ověřit náklady a dostupná oprávnění. Prototyp HTML nezačleňovat do produkčního Android zdrojového kódu. Zahájit izolované technické zkoušky podle ARCHITECTURE.md; žádné skutečné zdravotní údaje v testech. Všechny pokročilé funkce zachovat v roadmapě, neimplementovat je před základy.
