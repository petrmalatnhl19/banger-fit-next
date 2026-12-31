# Visual Alpha 4.8 – vyhodnocení prototypu

31. 12. 2026 · [PR #6](https://github.com/petrmalatnhl19/banger-fit-next/pull/6) · posuzovaná revize `fb2000d0ca029a9e89c43bb98f6417caf63fddaa`

**Rozhodnutí:** zachovat šest obrazovek jako základ pro další vývoj. Pokračovat technickou zkouškou s umělými daty. Přijetí na telefonu zůstává otevřené. Bez sloučení, vydání nebo zapnutí trvalého ukládání.

## Co lze převzít

| Obrazovka | Ověřený rozsah prototypu | Zbývající hranice |
|---|---|---|
| Domů | V běžném písmu na 640 × 320 jsou obě volby viditelné. | Při 200 % se k nim posouvá. Na telefonu zkontrolovat také stavovou lištu. |
| Plán | Volba sedmi dnů, detail a přechod do deníku při 200 %. | Týden je ukázkový, nevytváří záznamy. |
| Trenérka | Portrét a přechody na aktivity a plán. | Bez osobních doporučení. |
| Aktivity | Čtyři druhy, výběr a přidání při zvětšení. | Na malém displeji vyžaduje poslední volba posun. |
| Přehled | Počty, duplicity, odebrání a prázdný stav. | Ukázky jsou dočasné. Nikdy je nepřevádět na osobní historii. |
| Nastavení | Přepnutí motivu a portrétu, obnova při znovuvytvoření obrazovky. | Trvalé uložení po ukončení procesu tím není prokázáno. |

## Důkazy a jejich rozsah

- [#249](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52964526938) – zdroj QA 4.6, ověřený podpis a manifest QA. Majitel potvrdil instalaci a spuštění. Testy rozhraní proběhly na variantě debug.
- [#250](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52966321652) – 30/30 testů rozhraní, 32 snímků včetně obou velikostí písma na šířku.
- [#252](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52973359462) – 101 testů nástrojů včetně sedmi pro kontrolu důkazů. Režim ui-fast nespouštěl nový test telefonu.
- Bez oprávnění INTERNET. Spuštění offline vyžaduje praktickou zkoušku. TalkBack dosud neověřen.

## Krátká zkouška QA 4.6 na telefonu

Všechny následující body čekají na výsledek. Použít jen ukázková data.

1. Přepnout světlý a tmavý motiv. V obou přečíst čas a ikony v horní liště.
2. Otočit Domů na šířku. Otevřít Odpočinek, zavřít dialog a přes Pohyb přejít do Aktivit. Odpočinek sám nesmí přidat záznam.
3. Přidat jednu Chůzi. V Přehledu ověřit počet 1, odebrat ji a ověřit prázdný stav.
4. Bez Wi-Fi i mobilních dat ukončit a znovu otevřít QA. Otevřít Plán a Aktivity, poté vrátit připojení. Zachování ukázkového deníku není podmínkou.

Zapsat výsledek každého bodu zvlášť. Při chybě stačí název obrazovky a krok. Soukromé snímky nepatří do veřejného repozitáře.

## Doporučení pro přechod k funkcím

Na revizi PR #6 obsahuje settings.gradle.kts jen app, core:domain, core:designsystem a feature:home. [Studie PR #5](https://github.com/petrmalatnhl19/banger-fit-next/pull/5) má vlastní základ. [Předání studie](https://github.com/petrmalatnhl19/banger-fit-next/blob/0dd23791c7ecfbebd2fc790fc1d9fc1ab54b5fe6/experiments/native-provider-study/recovery-review-handoff.md) výslovně ponechává produkci pozastavenou.

1. V oddělené studii ověřit aktuální stav předání a chybějící část převést do sestavitelného Kotlinu. Na umělých datech prokázat, že opožděná úloha po obnově nemůže zapsat do nové generace. Ověřit i platný zápis, souběh a restart během přepnutí.
2. Před integrací doložit trvalý záznam stavu obnovy, bezpečné zacházení s klíči, chování při přerušení a testy Android/Room. Při nejasném stavu zastavit zápis a zachovat poslední ověřená data. Každý výsledek vázat na konkrétní revizi.
3. Až po uzavření datových a bezpečnostních podmínek navázat lokálním profilem podle PROF-01, poté ověřeným katalogem cviků. Bez předčasného zapojení zdravotních integrací nebo personalizace.
