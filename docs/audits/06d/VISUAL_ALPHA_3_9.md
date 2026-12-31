# Visual Alpha 3.9 — kontrola před testem na telefonu

31. 12. 2026 · PR #6 · pouze vizuální vývojová větev

## Podklady a rozsah

[Foundation #238](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52862218893), druhý pokus, commit d2265a4cd646f5249a7f85cc88bc711ba5703d4a, artefakt 18287599542. Do 0d4ad8c8e44a64138a400a8112f1293daff1c17b přibyly pouze dokumenty. Kontrola používá existující důkazy. První pokus nedokončil zachycení titulní obrazovky. Příčina zůstává otevřená.

XML z API 35 uvádí 28 testů bez chyb a vynechání. Kontrola PNG pomocí Pillow Image.verify a sha256sum potvrdila 27 různých souborů, 24 na výšku 320 × 640 a 3 na šířku 640 × 320. Vizuální kontrola celé sady a detail šesti českých tmavých obrazovek. Soukromé obrázky nejsou součástí tohoto auditu.

## Pozorování

| Obrazovka | Výsledek a omezení |
|---|---|
| Domů | Pohyb a Odpočinek jsou vedle sebe, při 200 % pod sebou. Odkaz na deník pak vyžaduje posun pro úplné zobrazení. |
| Plán | Sedm dnů ve dvou řadách. Vybrané pondělí odpovídá detailu Chůze. Chybí světlý a zvětšený snímek. |
| Trenérka | Portrét odpovídá domovské kartě. Hlavní volba je zvýrazněná. Tlačítko Domů opakuje spodní navigaci. Chybí světlý a zvětšený snímek. |
| Aktivity | Čtyři celé karty při standardním písmu. Při 200 % jsou celé tři. Posun a zápis všech čtyř kategorií pokrývají samostatné testy. Rozbalená Chůze má vlastní tlačítko pro zápis. |
| Přehled | Prázdný stav nabízí výběr. Po zápisu je vidět Chůze 1 z 1 i odebrání. Na šířku je zachycen posunutý výřez. |
| Nastavení | Výběr vzhledu a přepínač portrétu jsou při běžné velikosti viditelné. Při 200 % dostupnost ověřuje test, samostatný snímek 200 % chybí. |

Na šířku byly zachyceny pouze Domů, Přehled a Nastavení. Snímky po posunu neprokazují shodu polohy na pixel. Testy posunu nenahrazují ruční vyzkoušení gest ani TalkBack.

## Rozhodnutí

V kontrolovaném rozsahu nebyla zjištěna překážka přípravy vývojového APK 4.0. Před předáním ověřit oddělené ID balíčku, původ sestavení, podpis, oprávnění a kontrolní součet. Na telefonu projít obě témata, velké písmo, posun do konce, otočení a čtení ovládacích prvků. Použít pouze ukázková data. Bez schválení vydání či sloučení.
