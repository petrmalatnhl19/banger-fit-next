# BANGER FIT NEW GENERATION — DATA_MODEL

Verze 1.0 | 2026-12-16 | ETAPA 03 | návrh ke schválení

Vstupy: schválené PRODUCT_SPEC.md 1.0 a ARCHITECTURE.md 1.0. Tento dokument je logický kontrakt, nikoli vytvořená databáze nebo SQL migrace. Původní projekt zůstává nedotčen. Bez skutečných osobních údajů.

## 1. Rozhodnutí a hranice

- DM-01: Room/SQLite jako lokální zdroj pravdy pro uživatelská data. DataStore pouze pro jednoduché nastavení zobrazení; žádné duplicitní autoritativní hodnoty.
- DM-02: jeden aktivní lokální profil v MVP; stabilní UUID umožní budoucí přenos. Žádné účty, serverová DB ani víceuživatelská synchronizace v MVP.
- DM-03: katalog je samostatný verzovaný, validovaný, neměnný obsah (JSON + média); Room může vytvořit odvozený index. Uživatelská historie odkazuje na stabilní ID a revizi, nikoli na aktuální pozici v katalogu.
- DM-04: oddělit plán, návrh změny a skutečný průběh. Dokončení nesmí přepisovat plán ani vzniknout dvakrát.
- DM-05: Health Connect pouze čtení, P1. Rozsah je určen souhlasem, skutečnou dostupností a podporou; žádná domnělá data. ETA, cloud, další platformy podmíněně P3.
- DM-06: uživatelské údaje a soukromé souhrny se neodesílají do AI; budoucí přenos jen po nové schvalovací bráně.
- DM-07: explicitní verze databáze, obsahového formátu, pravidel trenérky, zálohy a výpočtů; nezávislé na verzi APK.
- DM-08: minimalizace údajů, přednostně agregáty před detailními časovými řadami. Žádné povinné tělesné metriky, kalorické cíle, GPS trasy, kontakty nebo zdravotní diagnózy.

## 2. Konvence datového slovníku

PK = primární klíč, FK = cizí klíč, UQ = unikátní omezení, ? = NULL povoleno. Všechny ostatní atributy jsou povinné, pokud není uvedeno jinak. `id`, `profile_id`, `*_id` uživatelských entit: UUID v kanonickém textovém tvaru, generované offline; externí ID neprůhledný text, nepoužívat jako vlastní PK. Katalogová ID jsou neměnné neprůhledné řetězce. Enum kódy jsou stabilní, nikdy ordinal; neznámý kód nesmí spustit aktivitu. Revize je kladné celé číslo; změna významu cviku vyžaduje nové ID. BOOLEAN reprezentován 0/1. Čas `*_at`, `*_utc` je INTEGER epoch ms UTC; `local_date` ISO YYYY-MM-DD, `zone_id` IANA, `offset_min` pokud doložen. Plánované budoucí termíny jsou lokální datum a volitelný čas + zóna; skutečné události jsou instanty. Délka INTEGER ms, vzdálenost INTEGER m, tep INTEGER bpm (pouze schválený typ), kroky INTEGER počet; desetinné veličiny explicitní jednotka a validace konečnosti. NULL znamená neznámé nebo nepřístupné, nikoli nulu. Všechny časy ukončení >= zahájení. Datum a zóna se u historických událostí nemění při cestování. Uživatel může měnit zobrazení časové zóny, ne zdrojovou skutečnost.

`P0/P1/P2` označuje plánované pořadí realizace, ne fyzickou existenci tabulky. P3 rozšíření nemá předem vytvořené prázdné tabulky. Každý profilový záznam patří pouze jednomu profilu, včetně vazeb mezi tabulkami; repository ověřuje vlastnictví v transakci. V MVP existuje nejvýše jeden aktivní profil; další profily až po zvláštní kontrole izolace.

## 3. Datový slovník — osobní data

| Entita | Pole (včetně PK a FK) | Omezení / vlastník | Priorita |
|---|---|---|---|
| profile | id PK, display_name?, experience_code?, adult_confirmed, onboarding_state, created_at, updated_at | jediný aktivní profil; bez data narození, bez povinného jména | P0 |
| preferences | profile_id PK FK profile, available_minutes?, schedule_zone, coach_style, audio_enabled, updated_at | aktuální preference, délka kladná nebo NULL; bezpečné defaulty | P0 |
| availability | id PK, profile_id FK, weekday, local_start?, local_end?, preferred | validní den a interval; nepředstavuje povinnost | P0 |
| activity_preference | profile_id FK, activity_type_id, preference_code | PK(profile_id, activity_type_id), katalogová reference | P0 |
| equipment_owned | profile_id FK, equipment_id | složené PK; katalogová reference | P0 |
| consent_event | id PK, profile_id FK, purpose_code, scope_code, notice_version, decision, occurred_at, event_sequence | události grant/revoke; aktuální stav odvozen poslední událostí s transakční sekvencí; bez citlivého textu | P0 |
| check_in | id PK, profile_id FK, session_id? FK activity_session, phase, occurred_at, local_date, zone_id, energy_code?, comfort_code?, perceived_effort_code?, note? | dobrovolné; žádné diagnózy ani povinné hodnocení; při odstranění session vazbu zrušit | P0 |
| coach_memory | id PK, profile_id FK, key_code, typed_value, source_code, confirmed_at?, updated_at | povolené typy a klíče, UQ(profile_id,key_code); editovatelné a mazatelné; nepřenášet celé konverzace | P0/P1 |
| wellbeing_entry | id PK, profile_id FK, occurred_at, local_date, zone_id, mood_code?, rest_note? | nepovinný deník, bez povinné škály | P1 |
| dashboard_card | profile_id FK, card_code, position, visible | PK(profile_id,card_code); pořadí validovat | P1 |
| favorite_exercise | profile_id FK, exercise_id | složené PK; katalogová reference | P1 |

Profil, preferences a consent jsou nezávislé: změna stylu nebo času není souhlas ke zpracování údajů. Volitelné poznámky mají omezenou délku, jsou lokální a nesmí se kopírovat do diagnostiky ani do externích modelů. V P0 není volný text nezbytný pro rozhodování.

## 4. Datový slovník — plán a skutečné aktivity

| Entita | Pole | Omezení / vlastník | Priorita |
|---|---|---|---|
| routine | id PK, profile_id FK, title, created_at, archived_at?, favorite | vlastní sestava; archivace místo přepisu historie | P1 |
| routine_revision | id PK, routine_id FK, revision, created_at | UQ(routine_id,revision); neměnná revize | P1 |
| routine_step | id PK, routine_revision_id FK, position, exercise_id?, exercise_revision?, variant_id?, step_kind, planned_ms?, planned_reps? | UQ(revision,position); typ odpočinku může mít exercise_id a exercise_revision NULL; právě příslušný způsob časování | P1 |
| plan_item | id PK, profile_id FK, local_date, local_time?, zone_id, activity_type_id, status, current_revision, created_at, updated_at | stav PLANNED/ACCEPTED/SKIPPED/CANCELLED; odpočinek samostatná možnost; bez penalizace | P0 |
| plan_revision | id PK, plan_item_id FK, revision, source_code, rule_version?, reason_code?, accepted_at?, created_at, local_date, local_time?, zone_id, activity_type_id, routine_revision_id? FK | UQ(plan_item_id,revision); jen přijatá revize může být current_revision, termín v plan_item je index/projekce aktualizovaná atomicky | P0 |
| plan_step | id PK, plan_revision_id FK, position, exercise_id?, exercise_revision?, variant_id?, step_kind, planned_ms?, planned_reps? | UQ(plan_revision_id,position); neměnný snapshot, katalogové reference; odpočinek bez cviku | P0 |
| coach_proposal | id PK, profile_id FK, plan_item_id? FK, base_revision?, proposed_payload, reason_codes, rules_version, created_at, expires_at?, status, resolved_at? | omezené verzované schéma návrhu, PENDING/ACCEPTED/REJECTED/EXPIRED; kontrola souhlasu a revize před potvrzením; návrh není plán | P0 |
| activity_session | id PK, profile_id FK, plan_revision_id? FK, activity_type_id, source_kind, state, started_at?, ended_at?, local_date, zone_id, active_ms, origin_ref?, created_at, updated_at | APP/MANUAL/IMPORT; origin_ref NULL pro lokální; UQ(profile_id,origin_ref) pro import; stav viz §7; max. jedna nedokončená vedená session na profil | P0/P1 |
| session_step | id PK, session_id FK, position, exercise_id?, exercise_revision?, variant_id?, title_snapshot?, media_revision?, step_kind, planned_ms?, planned_reps?, actual_ms?, actual_reps?, result | UQ(session_id,position); neměnná identita a plánovaný snapshot; skutečný výsledek oddělen | P0 |
| session_checkpoint | session_id PK FK, step_position, phase, elapsed_active_ms, elapsed_phase_ms, sequence_no, saved_at, session_rules_version | nejnovější konzistentní checkpoint, monotónní sequence_no, bez závislosti na čase po rebootu | P0 |
| activity_correction | id PK, session_id FK, revision, changed_at, allowed_patch, reason? | UQ(session_id,revision); pouze ruční/lokální dokončený záznam; žádný přepis importované zdrojové hodnoty | P1 |
| activity_match | id PK, profile_id FK, left_session_id FK, right_session_id FK, state, decided_at? | kanonické pořadí dvojice, UQ(profile_id,left,right); potvrzené slučování pouze logické, ne fyzický přepis dat | P1 |

P0 používá plan_step i bez routine. V každém kroku `step_kind` rozhoduje o validních polích; pro pohyb musí být reference cviku úplná, pro odpočinek chybí. Reps jsou volitelné uživatelské záznamy, nikoli automatická kvóta. Šablona, plán, session a korekce nesmí používat stejnou mutovatelnou instanci. Zpětná změna plánu nepřepíše dokončený záznam. U importu se změny propagují z importního záznamu, opravy uživatelky pouze jako samostatná poznámka / rozhodnutí o duplicitě.

## 5. Katalog obsahu — nezávislý na profilu

Logické kolekce verzovaného manifestu; implementace JSON a odvozený index, ne povinně samostatné Room tabulky. Všechny referenční vazby se validují před aktivací balíčku.

| Kolekce | Klíč a povinná pole | Pravidla | Priorita |
|---|---|---|---|
| activity_type | id, localized_names, revision | stabilní taxonomie 13 schválených typů; aktivovat jen ověřené | P0/P1 |
| equipment | id, localized_names, revision | jednotná taxonomie vybavení | P0 |
| exercise | (id,revision), activity_type_id, difficulty_code, instructions_by_locale, safety_codes, muscle_group_ids, review_id, status | schválený obsah; historie revizí, nikdy znovu nepoužít ID | P0 |
| exercise_variant | (id,revision), exercise_id, exercise_revision, equipment_ids, instructions_by_locale, review_id | kompatibilní pohybová varianta | P0/P1 |
| exercise_alternative | exercise_id, exercise_revision, alternative_id, rationale_code | bez self-reference; záměrné obousměrné alternativy povoleny | P0 |
| muscle_group | id, localized_names | anatomická taxonomie, bez hodnocení vzhledu | P0 |
| character | id, revision, display_name, asset_refs, review_id | přirozené proporce, každá animace zvlášť ověřena | P0/P2 |
| media_asset | id, revision, exercise_id?, exercise_revision?, variant_id?, character_id?, view_code, media_kind, locale?, duration_ms?, byte_size, sha256, relative_path, mime_type, license_id, review_id | UQ(id,revision); jen allowlist formátů; chybějící médium má bezpečný fallback | P0/P1 |
| content_pack | id, revision, schema_version, min_app_version, manifest_hash, signing_key_id, size_bytes, asset_refs | autentizovaný manifest; aktivní ukazatel pouze po ověření všech souborů | P0 lokální/P1 download |
| source_reference | id, title, url?, publisher, accessed_at?, source_date? | citovatelnost; bez soukromých údajů | P0 |
| license | id, license_code, attribution, source_ref, redistribution_allowed, terms_version | kontrola práva distribuce a odvozenin | P0 |
| content_review | id, target_type, target_id, target_revision, status, evidence_refs, reviewed_at?, reviewer_role, valid_until? | DRAFT/TECH_CHECKED/EXPERT_APPROVED/RETIRED; vydání dle schvalovací brány, záznam revize | P0 |
| academy_article | id, revision, localized_title, localized_body, source_refs, license_id, review_id, related_exercise_ids | odborné zdroje, sanitizace zobrazení, bez spustitelného obsahu | P1 |

Katalogové reference z osobní DB nejsou SQLite FK přes soubory. Kontrola se provádí v repository a validátoru; staré revize se zachovají nebo zůstane minimální textový snapshot s bezpečným označením, že instrukce již nejsou dostupné. Vyřazený nebo neověřený obsah nesmí spustit nový vedený pohyb. Katalog neobsahuje skutečná uživatelská data ani šifrovací klíče.

## 6. Datový slovník — integrace, komunikace a provoz

| Entita | Pole | Omezení / vlastník | Priorita |
|---|---|---|---|
| integration_source | id PK, profile_id FK, provider_code, source_package?, enabled, last_success_at?, last_attempt_at?, status_code | UQ(profile_id,provider_code,source_package) s explicitní normalizací NULL; skutečný zdroj aplikace není důkaz konkrétního modelu hodinek | P1 |
| import_record | id PK, profile_id FK, source_id FK, provider_namespace, external_id, type_code, start_at, end_at?, source_offset_min?, source_modified_at?, imported_at, validity_code, mapping_version | UQ(profile_id,provider_namespace,external_id) ; nepřepisovat zdrojový ID; pouze nezbytné záznamy | P1 |
| imported_activity | import_id PK FK import_record, activity_type_id, duration_ms?, distance_m? | detail povolených záznamů aktivit; neukládat trasu | P1 |
| imported_sleep | import_id PK FK import_record, duration_ms?, stage_summary? | pouze ověřené a potřebné hodnoty; žádný odhad spánku při chybění | P1 |
| health_daily_summary | id PK, profile_id FK, metric_code, local_date, zone_id, source_scope, value?, unit, computed_at, method_version, coverage_code, window_start_at, window_end_at | UQ(profile_id,metric_code,local_date,zone_id,source_scope,method_version); odvozený cache, nepoužívat k diagnóze | P1 |
| sync_checkpoint | profile_id FK, provider_code, record_type, scope_revision, changes_token?, last_success_at?, accessible_from_at?, status_code | složené PK(profile_id,provider_code,record_type); token lokální, nikdy v záloze | P1 |
| import_policy | profile_id FK, provider_code, record_type, mode, import_after_at?, generation | složené PK; BLOCKED/FROM_DATE/ALLOWED_HISTORY, po smazání zabrání tichému reimportu | P1 |
| notification_policy | profile_id FK, category_code, enabled, quiet_start?, quiet_end?, daily_limit, lockscreen_privacy | složené PK; explicitní opt-in; výchozí skrytí obsahu | P0 |
| notification_event | id PK, profile_id FK, category_code, dedupe_key, scheduled_at?, delivered_at?, status, expires_at?, template_code, related_id? | UQ(profile_id,dedupe_key); stav bez tvrzení o doručení, pokud jen předáno OS; text generovat z šablony | P0/P1 |
| coach_summary | id PK, profile_id FK, period_start, period_end, zone_id, summary_kind, rule_version, content_ref?, created_at, freshness_state | odvozený obsah, citlivý; UQ pro období/kind/verzi; po smazání zdroje invalidovat | P1 |
| milestone | id PK, profile_id FK, kind_code, achieved_at, source_ref? | dobrovolné, bez povinných sérií a tlaku; odpočinek je legitimní | P2 |
| backup_run | id PK, started_at, completed_at?, result_code, format_version, destination_kind | bez klíče, hesla, názvu osoby, cesty nebo obsahu; lokální omezená historie | P0/P1 |
| diagnostic_event | id PK, occurred_at, component_code, event_code, severity, app_version | technická allowlist; oddělený omezený log, žádné zdravotní hodnoty, externí ID, volný text ani tokeny | P0 |

Žádná tabulka pro externí AI chat v P0/P1. P2 volitelná konverzace vyžaduje zvláštní datový kontrakt a schválení; P3 ETA/účty/cloud mají samostatný návrh až po ověření. Předběžná metrika denního přehledu: počet kroků, dostupná délka spánku, aktivita a volitelný dostupný klidový tep, pouze pokud je doložen typ, zdroj, účel a souhlas. Neimportovat plošně srdeční vzorky, GPS ani tělesné údaje. Vlastní aktivita/odpočinek funguje bez integrace.

## 7. Vazby a transakce

```mermaid
erDiagram
 PROFILE ||--|| PREFERENCES : has
 PROFILE ||--o{ PLAN_ITEM : owns
 PLAN_ITEM ||--o{ PLAN_REVISION : versions
 PLAN_REVISION ||--o{ PLAN_STEP : contains
 PLAN_REVISION o|--o{ ACTIVITY_SESSION : optional_origin
 PROFILE ||--o{ ACTIVITY_SESSION : owns
 ACTIVITY_SESSION ||--o{ SESSION_STEP : contains
 ACTIVITY_SESSION ||--o| SESSION_CHECKPOINT : resumes
 PROFILE ||--o{ CHECK_IN : supplies
 PROFILE ||--o{ CONSENT_EVENT : controls
 PROFILE ||--o{ COACH_PROPOSAL : receives
 PROFILE ||--o{ INTEGRATION_SOURCE : enables
 INTEGRATION_SOURCE ||--o{ IMPORT_RECORD : supplies
 IMPORT_RECORD ||--o| IMPORTED_ACTIVITY : details
 IMPORT_RECORD ||--o| IMPORTED_SLEEP : details
 PROFILE ||--o{ HEALTH_DAILY_SUMMARY : derives
```

Session stav: PREPARING -> ACTIVE <-> PAUSED; ACTIVE <-> REST podle kroků; po obnově INTERRUPTED -> explicitní RESUME nebo END. Terminální COMPLETED/CANCELLED/PARTIAL. Manuální/importovaná dokončená aktivita nevstupuje do vedeného automatu. Stav uložit na přechodu a periodicky během aktivity (návrh nejvýše 5 s; ověřit výkon a garantovat ztrátu nejvýše posledního neuloženého intervalu při havárii, ne absolutní nulovou ztrátu). Monotónní čas pro běžící session, po restartu použít uložené trvání, nikoliv dopočítávání od času telefonu. Přechod, checkpoint, dokončení a výsledky kroků atomicky. Idempotentní dokončení podle session ID a stavu, žádný nový záznam při opakovaném stisku. Při dokončení ukončit checkpoint. Jediný zdroj času pro animaci/hlas.

Plán: validace návrhu + kontrola aktuální revize + potvrzení + nová revize + přepnutí current_revision + přeplánování oznámení (outbox/reconcile podle potřeby) v konzistentním pořadí. Při závodu nabídnout nový návrh. Nekopírovat historii do nové revize session.

Mazání: profil CASCADE osobní data, předem zrušit work a oznámení, obnovovací/externí kopie mají zvláštní životní cyklus. Import CASCADE detail, odstranit propojenou importovanou session nebo její importní část, zachovat samostatnou manuální session; invalidovat přehledy a návrhy závislé na smazaných datech. Plán nebo rutina, na které odkazuje historie, archivovat (RESTRICT), případné úplné odstranění vlastního záznamu provést explicitní transakcí se snapshotem, nikoli slepým CASCADE. Všechny FK indexovat; SQLite/Room podporu konkrétních CHECK, triggerů a partial indexů ověřit v implementaci; kde omezení nelze reprezentovat, transakční repository + instrumentační test. Žádné paralelní zapisování mimo datovou vrstvu.

Indexy: plan_item(profile_id,local_date,status); plan_revision(plan_item_id,revision); session(profile_id,started_at), session(profile_id,state); check_in(profile_id,occurred_at); import_record(profile_id,type_code,start_at), externí unikátní klíč; health_daily_summary(profile_id,local_date,metric_code); notification_event(profile_id,status,scheduled_at); consent_event(profile_id,purpose_code,scope_code,occurred_at). Rovnost času u consent_event řešit monotónní lokální sekvencí `event_sequence` UQ(profile_id,event_sequence). Indexy měřit, ne přidávat bez reálného dotazu.

## 8. Health Connect — synchronizační kontrakt

1. Zjistit dostupnost SDK a feature flags, skutečná read oprávnění a vlastní souhlas pro konkrétní účel/typ; chybí-li, přejít do dostupného režimu. Samostatný opt-in pro pozadí a starší historii, žádná write permissions.
2. Serializovat import na profil, provider a typ (unique work + interní mutex). Získat changes token před počátečním čtením snapshotu; stránkovat v povoleném okně; upsert podle provider namespace + external ID. Poté zpracovat změny od tokenu, aby nevznikla mezera. Opakování bezpečné. Token platí pro přesný rozsah oprávnění a typ.
3. Změny/upserty a deletions zpracovat po dávkách v DB transakci společně s checkpointem; mapovat deletion podle externího ID (zdroj jej nemusí doplnit). Neposouvat token po neúspěšné dávce. Ověřit generaci import_policy a souhlas i před commitem. Neúspěšný import označit stavem, ne nahradit hodnotou 0.
4. Nevyužitý token může podle dokumentace vypršet za 30 dnů. Při expiraci vytvořit nový token, plně obnovit pouze skutečně dostupné schválené okno; mark-and-sweep s generation markerem až po úplném úspěšném snapshotu. Absence mimo dostupné okno nebo při odebrání oprávnění není důkaz smazání u zdroje. Takové záznamy označit neověřené / nedostupné a nevyužívat k doporučení; podle retenční politiky odstranit. Nikdy tiše nesmazat samostatný manuální záznam. Respektovat defaultní omezení historie a případné další oprávnění.
5. Při odvolání oprávnění zastavit import a používání dotčených dat trenérkou, invalidovat cache, nabídnout mazání lokálních kopií. Při explicitním odstranění nastavit BLOCKED nebo hranici import_after_at a zvýšit generation před mazáním; znovu povolit pouze výslovným rozhodnutím. Obnovená záloha nesmí automaticky povolit import. Health Connect a Garmin nejsou lokálním mazáním změněny.
6. Překryvy zdrojů: pro kroky a podporované agregace preferovat Health Connect Aggregate API. Jeho deduplikace se vztahuje na activity/sleep dle dokumentace; u dalších typů zdroje explicitně filtrovat a nesčítat neporovnatelné hodnoty. U aktivit nejprve shodné ID, pak kandidát časového překryvu + typ + dostupná délka; automaticky jen přesná identita, nejednoznačné páry k potvrzení. Jeden kanonický příspěvek do přehledu, zachovat původ.
7. Intervaly lokálních dnů převádět na UTC pomocí IANA zóny, zahrnout DST 23/25 h; agregáty vázat na přesné okno a metodiku. Změna zdrojů nebo korekce invaliduje dotčené dny, přepočet centrální. Poslední pokus a poslední úspěch odlišovat.

## 9. Oznámení, výpočty a zdroje pravdy

| Údaj | Autorita | Odvozené čtení |
|---|---|---|
| Profil/preference | Room | UI / Coach |
| Souhlas | consent_event + aktuální OS oprávnění | consent gate |
| Cviky | validovaný verzovaný manifest | index katalogu |
| Plán | přijatá plan_revision | kalendář / reminder |
| Skutečný průběh | activity_session + session_step + korekce | historie, statistiky |
| Záznamy zařízení | Health Connect jako externí zdroj; lokální import je kopie | přehled a povolené návrhy |
| Statistiky | centrální funkce nad platnými zdroji, cache lze smazat | dashboard / Coach / export |
| Notifikace | notification_policy + dedupe event | OS scheduling je odvozený, rekoncilovat po restartu |
| Nastavení vzhledu | DataStore | UI tokeny |

Statistika trvání používá skutečný aktivní čas (bez pauzy), odpočinek evidovat odděleně; importovaná doba má vlastní definici zdroje. Nezobrazovat nulu při neznámé době. Překrývající se aktivity nesčítat bez zvolené metodiky. Nepoužívat pořadí mezi lidmi, penalizaci, kompenzační aktivitu ani cíle vzhledu.

## 10. Migrace, zálohování a životní cyklus

První fyzické schéma 1 obsahuje pouze skutečně používané P0 entity, ne celý budoucí slovník. P1/P2 přidávat migrací bez změny stabilních ID. Export schema Room do Git (struktura, nikoli data); test každé vydané cesty od starších verzí k nové. Bez `fallbackToDestructiveMigration` u osobních dat. Vytvořit syntetické fixtures v dev/test, kontrola integrity FK, počtů a důležitých hodnot po migraci. Downgrade nepovolit implicitně; bezpečná oprava novější verzí nebo explicitní obnova kompatibilní zálohy.

Záloha je logický konzistentní snapshot vybraných verzovaných entit, ne kopie otevřené SQLite/WAL. Obsahuje osobní data pouze v povoleném rozsahu, katalogová ID/revize, potřebné neaktivní snapshoty a přenositelné preference. Vyloučit klíče, tokeny, diagnostiku, odvozené cache, OS permissions, spustitelný obsah, média znovu dostupná ke stažení. Health údaje a poznámky jen po samostatné volbě zahrnutí. Obnova z bezpečně ověřeného souboru nahradí profil až po náhledu a souhlasu; MVP nepodporuje slučování. Po obnově všechny integrační/online/notification grants znovu potvrdit; aktivní session obnovit pouze jako INTERRUPTED. Podrobnosti SECURITY.md.

Návrh retence: ruční historie a plán do smazání uživatelkou; import detailů maximálně 90 dnů jako výchozí návrh P1, agregované přehledy do smazání nebo podle zvolené retence; při odstranění zdrojové kopie z důvodu odvolání/deletion invalidovat příslušné odvozeniny, u běžného promazání detailu ponechat jen explicitně povolený agregát s označením původu. Diagnostika max. 14 dnů/omezený počet, oznámení 30 dnů, automatické zálohy návrh 3 posledních verzí; ověřit s vlastníkem a uživatelkou. Mazání externích exportů a záloh mimo kontrolu aplikace nelze garantovat. Export CSV/JSON pouze výslovně vybraných údajů, bez tokenů; varování před nešifrovaným souborem, sanitizace vzorců CSV, UTF-8 a verzované sloupce.

## 11. Akceptační testy (plánované)

| ID | Scénář | Očekávaný výsledek |
|---|---|---|
| DM-T01 | Stejné ID, dvakrát dokončit session | Jeden záznam, konzistentní stav |
| DM-T02 | Ukončení procesu během kroku/odpočinku | Obnovit poslední commit, explicitní nabídka pokračování |
| DM-T03 | Současná změna plánu | Zastaralý návrh odmítnut, historie beze změny |
| DM-T04 | Starší revize/odstraněný cvik | Historie čitelná, neplatný obsah nelze spustit |
| DM-T05 | Migrace všech vydaných schémat | FK a hodnoty zachovány, žádné destruktivní fallbacky |
| DM-T06 | Opakovaná stránka HC, chyba uprostřed dávky | Žádné duplicity, token nepostoupí bez commitu |
| DM-T07 | Expirace tokenu, deletion, omezené okno | Korektní reconcile; nedostupnost není smazání |
| DM-T08 | Souhlas odvolán při běžícím importu | Bez pozdního commitu, žádné používání dotčených údajů |
| DM-T09 | Smazání a opětovná synchronizace | Žádný tichý reimport, odvozeniny invalidovány |
| DM-T10 | Překryv Garmin a ručního záznamu | Žádné automatické dvojí započtení potvrzené duplicity |
| DM-T11 | DST, změna časové zóny, půlnoc | Správné intervaly a zachovaná historie |
| DM-T12 | NULL a neznámý enum | Bez vymyšlených hodnot, bezpečný fallback |
| DM-T13 | Smazání profilu a restart | Žádná aktivní osobní data/naplánované práce; externí kopie vysvětleny |
| DM-T14 | Podvržený manifest / neznámá reference | Odmítnutí balíčku, stará validní sada zůstává |
| DM-T15 | Obnova zálohy na jiném zařízení | Shodné ID a validní data, souhlasy a tokeny nereaktivovány |

## 12. Traceabilita a stav

PROF-01..03 → §3; PLAN-01..03/SES-01..03 → §4,7; CAT-01..02/MOT-01..02/EDU-01 → §5; COA-01..04 → §3,4,6 a SECURITY.md; DEV-01..04 → §6,8; INS-01..05 → §4,6,9,10; UI-01..03 → §3,9 a etapa 04; NOT-01..03 → §6,9; SEC-01..03 → §3,7,10 a SECURITY.md; OPS-01..05/HELP-01 → §5,10,11 a SECURITY.md. Stav: návrh ke schválení, bez implementace a runtime testů. Přesná fyzická schémata, kompatibilita Room/šifrování, skutečné metriky a doby retence vyžadují ověření. Žádné změny repozitáře. Další krok po schválení: ETAPA 04 Design System; SPIKE-04/05 před zpracováním reálných údajů.

## 13. Zdroje ověřené 2026-12-16

- Room migrace: https://developer.android.com/training/data-storage/room/migrating-db-versions
- Room testování: https://developer.android.com/training/data-storage/room/testing-db
- Health Connect změny: https://developer.android.com/health-and-fitness/health-connect/sync-data
- Health Connect agregace: https://developer.android.com/health-and-fitness/health-connect/aggregate-data
- Health Connect oprávnění: https://developer.android.com/health-and-fitness/health-connect/get-started ; https://developer.android.com/codelabs/health-connect

Zdroje potvrzují API a obecné zásady, nikoli fungování dosud neexistující implementace.
