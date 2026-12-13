# Note tecniche sui test di `mplan-persistence` e `mplan-ui-vaadin` (per Documento 5)

Queste note raccolgono la progettazione, l'esecuzione, i difetti emersi in TDD e in fase di review, la copertura misurata e i confini di verifica delle suite di test introdotte per i moduli `mplan-persistence` e `mplan-ui-vaadin` sul branch `98-test-mplan-persistence-e-mplan-ui-vaadin`.

---

## 1. Riepilogo esecuzione suite e compilazione

- **JDK e build Maven**: compilazione ed esecuzione con JDK 27 (`<maven.compiler.release>27</maven.compiler.release>`) tramite reactor Maven (`mvn -pl mplan-persistence,mplan-ui-vaadin -am test`), più verifica di compilazione dell'intero reactor (`mvn test-compile`, incluso `mplan-app`).
- **Esito complessivo**: **157 test eseguiti, 0 fallimenti, 0 errori, 0 saltati** (`BUILD SUCCESS`).
  - `mplan-persistence`: **10** classi di test, **59** test superati.
  - `mplan-ui-vaadin`: **21** classi di test + **6** classi di supporto in `it.mpelettrica.mplan.ui.testsupport`, **98** test superati.
- **Verifica warning compilatori**:
  - `javac --release 27 -Xlint:all,-serial,-path -Xdoclint:all,-missing` su `src/main/java` e `src/test/java` di entrambi i moduli: **0 warning**.
  - Eclipse Compiler for Java (`org.eclipse.jdt.core.compiler.batch` `3.46.150.v20260915-1555`, `--release 27`, con `.settings/org.eclipse.jdt.core.prefs` e `-warn:+unused`) su `src/main/java` e `src/test/java` di entrambi i moduli: **0 warning di codice**.
  - Il metodo `SelettoreData.setReadOnly` resta invariato per compatibilità ECJ tra `HasValue` e `HasValueAndElement`.

---

## 2. Coerenza con la teoria di testing (Capitolo 13)

Le suite applicano i principi del *Capitolo 13 – Testing* (libro e slide 2025):

| Principio teorico (Cap. 13) | Applicazione concreta nelle suite |
| :--- | :--- |
| **Test di unità vs integrazione** | In `mplan-persistence`: test di unità puri su `ContattoMapper`, `AttivitaMapper`, `VoceRegistroMapper`, `ContestoTransazione`, `TraduttoreEccezioni`; test di integrazione bottom-up su SQLite reale (`:memory:` e file temporaneo `@TempDir`) per `PersistenzaFactory`, `InizializzatoreSchema`, `GestoreTransazioniJooq` e i tre repository jOOQ. In `mplan-ui-vaadin`: test di unità su utility e componenti isolati (`BrowserlessUIContext.forComponent(...)`), test di integrazione top-down sulle schermate complete (`@Route`) e sulla navigazione con `Navigatore` e `LayoutPrincipale`. |
| **Black-Box: Equivalence Class Partitioning (ECP) e Boundary Value Analysis (BVA ON-OFF)** | `DialogoAnnullamentoTest` verifica i limiti `0` (vuoto/soli spazi), `1000` (ON valido, trimmato) e `1001` (OFF invalido) sul motivo di annullamento (`DAT.3.1`). `LocalizzazioneDateTest` verifica classi di equivalenza e limiti ON-OFF di date (anni bisestili, fine mese) e orari (`00:00`, `23:59`, `24:00`, `12:60`, punto come separatore). `JooqAttivitaRepositoryTest` verifica i confini ON-OFF di `perPeriodo` (`da - 1`, `da`, `a`, `a + 1`, intervallo invertito). `ElencoAttivitaTest` verifica la soglia lista lunga `12` (ON) vs `13` (OFF); `HomeViewTest` verifica la soglia `<= 15` vs `>= 16` righe (`mplan-tabella-scroll-limitata`). |
| **Black-Box: Tabelle decisionali e transizioni di stato** | `SezioneFiscaleContatto` e `FormContattoViewTest` verificano la matrice `TipoContatto` (`PRIVATO` / `AZIENDA` / `Non indicato`) × stato campi (`CF` / `PIVA` uguali, uno vuoto, entrambi compilati diversi, ripristino senza modifica, svuotamento, passaggio da `AZIENDA` a `PRIVATO` con CF 16 caratteri). `BarraStatoAttivitaTest` e `FormAttivitaViewTest` verificano le transizioni di stato (`DA_FARE`, `PARZIALE`, `COMPLETATA`, `ANNULLATA`, Tabella 8.1), la modificabilità dei testi su `COMPLETATA` e la sola lettura su `ANNULLATA` (`FUN.6.2`). |
| **White-Box e copertura JaCoCo (istruzioni e branch)** | I report JaCoCo guidano la copertura dei cammini ciclomatici (es. `GestoreErroriUI.trovaCausa` e `messaggioPer`, catch di `DataAccessException` su connessione non raggiungibile in `GestoreTransazioniJooq` e `JooqContattoRepository`, adattamento errori fiscali in modalità unificata, chiusura dialogo uscita con `Esc`). |
| **TDD (Red -> Green -> Refactor) e regressione** | Gli 8 difetti reali emersi tra sviluppo dei test e code review sono stati coperti da test di regressione riproducibili e risolti rispettando i vincoli architetturali (nessun ciclo tra package, `mplan-ui-vaadin` dipendente solo da `mplan-api`). |
| **Test doubles / Stub vs sistema reale** | `mplan-ui-vaadin` isola la GUI tramite stub in memoria allineati ai contratti di `mplan-core` (`ContattoServiceStub`, `AttivitaServiceStub`, `AgendaServiceStub`, `ChiusuraApplicazioneStub`) registrati via `MPlanTestInstantiatorFactory`, consentendo l'iniezione controllata di errori (`ValidazioneException`, `PersistenzaException`, `IllegalStateException`, `IllegalArgumentException`). `mplan-persistence` verifica invece query SQL, vincoli `CHECK`/FK/PK e transazioni/rollback su SQLite reale. |
| **Assenza di test smell** | Nessuna attesa fragile (`Thread.sleep`), nessun path assoluto hardcodato (`VIN.2`), isolamento per test via `@BeforeEach` / `@AfterEach` / `@TempDir`, nomi parlanti in italiano coerenti con il dominio. |

---

## 3. Struttura dei test e tracciabilità verso requisiti e segnaposto `T-<ID>` (`specifica-requisiti.md` §9.3)

### 3.1 `mplan-persistence` (10 classi, 59 test)

| Classe di test | Tipo | Ambito e segnaposto `T-<ID>` / requisiti coperti | Test |
| :--- | :--- | :--- | :---: |
| `mapping/ContattoMapperTest` | Unità | Round-trip `ContattoRecord`/`TelefonoContattoRecord` <-> `Contatto`, telefoni multipli, campi facoltativi `null`, dati corrotti -> `PersistenzaException` (`T-DAT.1`, `T-DAT.1.1..1.7`) | 10 |
| `mapping/AttivitaMapperTest` | Unità | Round-trip `AttivitaRecord` <-> `Attivita` per ogni `StatoAttivita`, formato ISO `yyyy-MM-dd` / `HH:mm:ss`, troncamento nanosecondi, `ora == null`, motivo annullamento, dati corrotti (`T-DAT.2`, `T-DAT.2.1..2.6`, `T-DAT.3`, `T-DAT.3.1`) | 10 |
| `mapping/VoceRegistroMapperTest` | Unità | Round-trip `VoceRegistroRecord` <-> `VoceRegistro` per ogni `TipoModifica`, `motivo == null`, dati corrotti (`T-DAT.4`, `T-FUN.13`) | 6 |
| `infrastruttura/ContestoTransazioneTest` | Unità | Gestione `ThreadLocal`, annidamento, ripristino su eccezione, isolamento tra thread (`T-NFR.2`) | 6 |
| `infrastruttura/TraduttoreEccezioniTest` | Unità + SQLite | Traduzione errori jOOQ/SQLite in `PersistenzaException` con conservazione causa e idempotenza (`T-NFR.2`) | 3 |
| `PersistenzaFactoryEInizializzatoreSchemaTest` | Integrazione SQLite | Creazione DB `:memory:`, `mode=memory` e file su `@TempDir`, idempotenza `schema.sql`, `PRAGMA foreign_keys = ON`, persistenza al riavvio, errore su directory inesistente (`T-FUN.15`, `T-NFR.2`, `T-NFR.6`, `T-VIN.3`) | 4 |
| `infrastruttura/GestoreTransazioniJooqTest` | Integrazione SQLite | Commit, rollback atomico su eccezioni applicative e DB, savepoint su transazioni annidate, traduzione `DataAccessException` su connessione non raggiungibile (`T-FUN.15`, `T-NFR.2`) | 5 |
| `repository/JooqContattoRepositoryTest` | Integrazione SQLite | CRUD contatti (`trova`, `tutti`, `aggiungi`, `aggiorna`), conservazione ordine inserimento telefoni (`rowid`), rollback atomico su ID o telefono duplicato, traduzione `DataAccessException` su connessione non raggiungibile (`T-FUN.1`, `T-FUN.2`, `T-FUN.3`, `T-DAT.1.4`, `T-NFR.2`) | 6 |
| `repository/JooqAttivitaRepositoryTest` | Integrazione SQLite | CRUD attività (`trova`, `perContatto`, `perPeriodo`, `aggiungi`, `aggiorna`), vincoli FK/PK/`CHECK` motivo annullamento, limiti ON-OFF su `perPeriodo`, efficienza `< 2 s` su 5.000 attività, assenza metodi di eliminazione fisica (`T-FUN.4`, `T-FUN.5`, `T-FUN.12.2`, `T-FUN.15.1`, `T-NFR.3`) | 6 |
| `repository/JooqRegistroRepositoryTest` | Integrazione SQLite | Append, ordinamento cronologico con spareggio su `id`, isolamento per attività, vincolo FK su attività inesistente (`T-FUN.13`, `T-DAT.4`) | 3 |

### 3.2 `mplan-ui-vaadin` (21 classi di test + 6 in `testsupport`, 98 test)

Infrastruttura di supporto (`it.mpelettrica.mplan.ui.testsupport`):
- `ContattoServiceStub`, `AttivitaServiceStub`, `AgendaServiceStub`, `ChiusuraApplicazioneStub` (allineati a regole, campi errore e normalizzazioni di `mplan-core`).
- `MPlanTestInstantiatorFactory`: factory Vaadin registrata via `BrowserlessApplicationContext` (`withLookupServices`) per istanziare viste e componenti con `Navigatore` scoped alla singola `UI` e `GestoreErroriUI`.
- `AmbienteTestUI`: bundle isolato per singolo test, con helper `simulaTastoSu(BrowserlessUIContext, Component, Key)` (payload `keydown` compatibile con i filtri `ShortcutRegistration` di Vaadin 25 `!event.getModifierState('Shift')`) e `cliccaComponenteVirtuale(Component)` per `VirtualList`.

| Classe di test | Tipo | Ambito e segnaposto `T-<ID>` / requisiti coperti | Test |
| :--- | :--- | :--- | :---: |
| `navigazione/VistaAgendaTest` | Unità | Etichette italiane (`Giorno`/`Settimana`/`Mese`, precedente/successivo) e spostamento date con fine mese e bisestili (`T-FUN.10`, `T-FUN.10.1`, `T-GUI.7`) | 5 |
| `navigazione/NavigatoreTest` | Unità + Integrazione UI | Stack `pilaRotte`, `indietro` / `indietroOppureScheda`, reset data/vista agenda all'ingresso effettivo, conservazione stato e pulizia listener pendente quando l'uscita dal form viene annullata (`T-GUI.1.1`, `T-FUN.10.4`) | 6 |
| `infrastruttura/GestoreErroriUITest` | Unità + UI | Cammini ciclomatici di `trovaCausa` e `messaggioPer` (`PersistenzaException`, `ValidazioneException`, `IllegalStateException`, `IllegalArgumentException`, causa ciclica, `null`), notifica con codice errore (`T-DAT.5`, `T-NFR.2`) | 4 |
| `infrastruttura/LayoutPrincipaleTest` | Integrazione UI | Barra superiore (`Rubrica`, `Agenda`, brand), evidenziazione rotta attiva, click su `Agenda` già attiva senza reset, pulsante `Chiudi applicazione` con notifica (`T-GUI.1.1`, `T-GUI.1.2`, `T-GUI.2.2`) | 3 |
| `infrastruttura/VistaErroreE404Test` | Integrazione UI | Rotta sconosciuta (`VistaPaginaNonTrovata`, HTTP 404), errore di persistenza all'ingresso di una vista (`VistaErrore`, HTTP 500) e rientro a `HomeView` (`T-GUI.1.1`, `T-NFR.2`) | 4 |
| `componenti/LocalizzazioneDateTest` | Unità | Parsing/formattazione date (`gg/mm/aaaa`) e orari (`hh:mm`, punto `.`, limiti ON-OFF e bisestili), nomi mesi/giorni e intervalli settimana (`T-DAT.2.2`, `T-DAT.2.3`, `T-DAT.5`, `T-GUI.7`) | 31 |
| `componenti/IconeMPlanTest` | Unità | Factory SVG `IconeMPlan` con classe, `aria-hidden="true"` e markup SVG valido | 1 |
| `componenti/SupportoAttivitaTest` | Unità | Badge stato salvato/bozza, pallini stato, formattazione ora (`—` / `In giornata`), raggruppamento per giorno, descrizione accessibile e tooltip (`T-GUI.4.3`, `T-GUI.7.1`, `T-GUI.8`) | 3 |
| `componenti/ElementoAttivabileTest` | Unità UI | Attributi ARIA (`tabIndex=0`, `role=button`, `aria-label` opzionale), attivazione con click, `Key.ENTER` e `Key.SPACE` (`T-GUI.2.3`, `T-GUI.4.2`, `T-GUI.7.2`) | 2 |
| `componenti/DialogoAnnullamentoTest` | Unità UI | Validazione BVA (`0`/spazi, `1000` ON trimmato, `1001` OFF), precompilazione motivo, `Indietro` chiude senza confermare (`T-DAT.3.1`, `T-FUN.12`, `T-GUI.6`) | 2 |
| `componenti/BarraStatoAttivitaTest` | Unità UI | Transizioni visibili per ogni `StatoAttivita` (`DA_FARE`, `PARZIALE`, `COMPLETATA`, `ANNULLATA`), stato in bozza, `Annulla scelta` e integrazione con `DialogoAnnullamento` (`T-FUN.6.1..6.3`, `T-GUI.5.2`, `T-GUI.6`) | 2 |
| `componenti/EditorTelefoniTest` | Unità UI | Righe dinamiche, default `+39` su blur, round-trip numeri italiani ed esteri con/senza spazio, evidenziazione errori per riga e pulizia (`T-DAT.1.4`, `T-DAT.5`, `T-GUI.3`) | 3 |
| `componenti/SelettoreDataTest` | Unità UI | Digitazione valida/invalida (`31/02/2026`), popover calendario (navigazione mesi, scelta giorno, `Oggi`, `Chiudi`), sola lettura, svuotamento facoltativo vs obbligatorio (`T-DAT.2.2`, `T-DAT.5`, `T-GUI.5`, `T-GUI.7.3`) | 4 |
| `componenti/ElencoAttivitaTest` | Unità UI | Stato vuoto storico vs agenda, rendering `VirtualList` con/senza ora, classe annullata, motivo breve e troncamento `> 90` caratteri, soglia `12`/`13`, click apertura attività (`T-GUI.4.3`, `T-GUI.7.1`, `T-GUI.8`) | 3 |
| `componenti/VistaSettimanaAgendaTest` | Unità UI | 7 colonne lun-dom, evidenziazione oggi/selezionato/annullata, stato vuoto, apertura attività e giorno (`T-FUN.10.2`, `T-GUI.7`, `T-GUI.8`) | 1 |
| `componenti/VistaMeseAgendaTest` | Unità UI | Griglia mensile 4/5 settimane, giorni fuori mese, limite 2 chip + `+N altra/altre`, chip attività annullata, apertura attività e giorno (`T-FUN.10.2`, `T-GUI.7`, `T-GUI.8`) | 2 |
| `schermate/HomeViewTest` | Integrazione UI | Rubrica vuota e popolata, filtro live per nome/cognome/telefono (anche senza spazi)/CF/P.IVA, click riga, shortcut `Invio`/`Spazio`, reset focus dopo filtro, soglia `> 15` righe (`T-FUN.3`, `T-FUN.3.1`, `T-GUI.2`, `T-GUI.2.1`, `T-GUI.2.3`) | 4 |
| `schermate/SchedaContattoViewTest` | Integrazione UI | Contatto inesistente con redirect a Home, riquadro dati nascosto se solo nome, recapiti con link `tel:` e pulsante copia indirizzo, dati fiscali privato/azienda unificato o discordante, storico cliccabile, navigazione a `Modifica contatto` e `Nuova attività` (`T-FUN.9`, `T-GUI.4`, `T-GUI.4.1..4.4`) | 4 |
| `schermate/FormContattoViewTest` | Integrazione UI | Creazione minimo e azienda, modifica esistente e rotta inesistente, preservazione input su errori/eccezioni (`DAT.5`), adattamento messaggio fiscale `"P.IVA / C.F.: ..."`, matrice `PRIVATO`/`AZIENDA` (unificato, discordante, svuotamento, ripristino), errore solo telefono, `Indietro` senza dialogo vs topbar con dialogo (anche chiusura `Esc`) (`T-FUN.1`, `T-FUN.2`, `T-DAT.1.4..1.7`, `T-DAT.5`, `T-GUI.3`, `T-GUI.3.1`) | 6 |
| `schermate/FormAttivitaViewTest` | Integrazione UI | Contatto/attività inesistenti, creazione minima (data default oggi) e completa (ora con `.`), modifica congiunta dati e stato, `COMPLETATA` modificabile nei testi, `ANNULLATA` in sola lettura, `Annulla scelta`, preservazione input su errori, `Indietro` vs conferma uscita topbar (`T-FUN.4..6`, `T-FUN.8`, `T-FUN.12`, `T-DAT.2`, `T-DAT.3`, `T-DAT.5`, `T-GUI.5`, `T-GUI.5.1..5.2`, `T-GUI.6`) | 5 |
| `schermate/AgendaViewTest` | Integrazione UI | Apertura su oggi in vista Giorno, cambio viste `Giorno`/`Settimana`/`Mese`, frecce, `Oggi`, salto `Vai a una data` (valida, invalida e svuotata), memoria vista/periodo al ritorno da attività, flusso rapido creazione attività da Home in `<= 6` click (`T-FUN.10`, `T-FUN.10.1..10.4`, `T-FUN.11`, `T-GUI.7`, `T-GUI.7.1..7.3`, `T-NFR.1.1`) | 3 |

---

## 4. Difetti reali scoperti e risolti (TDD e code review)

1. **`mplan-persistence` – `InizializzatoreSchema` e `JooqContattoRepository`: mancata traduzione di `DataAccessException` in acquisizione connessione**
   - *Sintomo*: errori jOOQ pre-SQL (`DataAccessException` all'avvio transazione su path/connessione invalida) sfuggivano a `TraduttoreEccezioni` e non venivano tradotti in `PersistenzaException`.
   - *Fix*: aggiunta cattura di `DataAccessException` con logging `LOG.error` e rilancio come `PersistenzaException` in `InizializzatoreSchema.inizializza()` e in `JooqContattoRepository` (`tutti`, `aggiungi`, `aggiorna`), con test dedicati su directory inesistente anche per `GestoreTransazioniJooq`.

2. **`mplan-ui-vaadin` – `Navigatore` e `SupportoForm`: mutazione anticipata di `pilaRotte`/stato agenda e listener pendente residuo dopo annullamento uscita**
   - *Sintomo*: inizialmente `vaiAHome()` e `vaiAAgenda()` modificavano stato/pila prima dei `BeforeLeaveObserver`; inoltre, dopo il primo fix, annullando l'uscita (`Resta nel form` o `Esc`) il `BeforeEnterListener` pendente restava agganciato alla `UI` (azzerando stato agenda a una navigazione diretta successiva), mentre `tornaIndietroOppure` e gli altri `vaiA*` modificavano ancora `pilaRotte` prima dei `BeforeLeaveObserver`.
   - *Fix*: uniformati tutti i metodi di navigazione su `eseguiAllIngresso(...)` (one-shot `BeforeEnterListener`) ed esposto `Navigatore.annullaNavigazionePendente()`, invocato da `SupportoForm.confermaUscitaConModifiche` sia su `Resta nel form` sia su chiusura dialogo (`Esc`). Mantenuta l'aciclicità totale tra package (`ui.navigazione` non importa `ui.schermate`).

3. **`mplan-ui-vaadin` – `HomeView`: shortcut `Key.SPACE` mancante e `contattoConFocus` residuo dopo filtro/ricaricamento**
   - *Sintomo*: sulla `Grid<Contatto>` solo `Key.ENTER` apriva la scheda (`GUI.2.3`), non `Key.SPACE`; inoltre `contattoConFocus` restava valorizzato dopo `aggiornaElenco()`/`filtraContatti(...)`, potendo aprire un contatto filtrato fuori vista.
   - *Fix*: aggiunto shortcut `Key.SPACE` su `tabella` e azzerato `contattoConFocus = null` in `aggiornaElenco()` e `filtraContatti(String)`.

4. **`mplan-ui-vaadin` – `HomeView`: ricerca rubrica sensibile agli spazi nei numeri di telefono e `nomeCompleto` con cognome solo spazi**
   - *Sintomo*: i numeri salvati con spazi (es. `"+39 333 111 222"`, `DAT.1.4`) non venivano trovati cercando senza spazi (`"333111222"` o `"+39333111222"`, `FUN.3.1`).
   - *Fix*: in `HomeView.corrisponde` i numeri di telefono vengono confrontati anche rimuovendo gli spazi; allineato `HomeView.nomeCompleto` a `AgendaServiceImpl` (`cognome == null || cognome.isBlank()`).

5. **`mplan-ui-vaadin` – `EditorTelefoni` e `FormContattoView`: prefisso `+39` anteposto ai numeri esteri senza spazio e focus su errore solo telefonico**
   - *Sintomo*: ricaricando un numero estero senza spazio (es. `"+441234567890"`), `campoPrefisso` veniva popolato con `"+39"`; inoltre, se un salvataggio falliva solo sul telefono, il focus non veniva portato sul campo telefonico invalido.
   - *Fix*: mantenuto `campoPrefisso` vuoto per numeri che iniziano con `+` diversi da `+39` (anche al blur) e aggiunto `EditorTelefoni.focusPrimoErrore()` richiamato da `FormContattoView.mostraErrori` quando gli altri campi sono validi.

6. **`mplan-ui-vaadin` – `SezioneFiscaleContatto`: `campoPartitaIva` non svuotato all'uscita dalla modalità azienda**
   - *Sintomo*: passando da `PRIVATO` (con P.IVA) ad `AZIENDA`, svuotando `P.IVA / C.F.` e tornando a `PRIVATO`, `esciModalitaAzienda()` ripristinava la precedente `pivaPrimaDiAzienda`.
   - *Fix*: estesa la condizione di propagazione in `esciModalitaAzienda()` a `valore.isBlank() || valore.strip().matches("[0-9]{11}")`.

7. **`mplan-ui-vaadin` – `SelettoreData` e `AgendaView`: stato di errore rimosso svuotando il campo dopo una data invalida in agenda**
   - *Sintomo*: in `AgendaView` ("Vai a una data"), digitando una data invalida (es. `31/02/2026`, model `null`) e poi svuotando il campo (`""`), `SelettoreData` rimuoveva `invalid` e `setModelValue(null, true)` non notificava `ValueChangeListener` (valore già `null`), lasciando il campo vuoto senza errore nonostante la data sia obbligatoria in agenda.
   - *Fix*: introdotta `SelettoreData.impostaObbligatoria(boolean)` (attivata in `AgendaView`, lasciata `false` in `FormAttivitaView` per `DAT.2.2`), così che lo svuotamento mantenga l'errore `DATA_NON_VALIDA` dove richiesto.

8. **`mplan-ui-vaadin` (test support) – `ContattoServiceStub`: allineamento a `ValidatoreContatto` e `ContattoServiceImpl`**
   - *Sintomo*: lo stub usava testi di errore fiscali senza prefisso `"Codice fiscale: "` (impedendo la verifica reale di `SezioneFiscaleContatto.adattaMessaggio`), associava il mismatch CF/P.IVA a `"codiceFiscale"` anziché `"partitaIva"` e non normalizzava il C.F. in maiuscolo.
   - *Fix*: allineati messaggi, campo errore, gestione spazi nei telefoni e normalizzazione maiuscola del C.F. ai contratti reali di `mplan-core`, con asserzione puntuale su `"P.IVA / C.F.: 11 cifre per un'azienda"` in `FormContattoViewTest`.

---

## 5. Copertura JaCoCo rilevata (`jacoco.xml`)

### 5.1 `mplan-persistence`

Il bundle complessivo di `mplan-persistence` include sia le 11 classi scritte a mano sia i sorgenti generati da jOOQ sotto `it.mpelettrica.mplan.persistence.jooq`:

| Classe (codice scritto a mano) | Istruzioni coperte | Branch coperti | Righe coperte |
| :--- | :---: | :---: | :---: |
| `mapping/VoceRegistroMapper` | `48/48` (`100.0%`) | `0/0` (`100.0%`) | `13/13` (`100.0%`) |
| `mapping/AttivitaMapper` | `97/97` (`100.0%`) | `4/4` (`100.0%`) | `26/26` (`100.0%`) |
| `mapping/ContattoMapper` | `98/98` (`100.0%`) | `4/4` (`100.0%`) | `24/24` (`100.0%`) |
| `infrastruttura/TraduttoreEccezioni` | `28/28` (`100.0%`) | `2/2` (`100.0%`) | `8/8` (`100.0%`) |
| `infrastruttura/ContestoTransazione` | `62/62` (`100.0%`) | `4/4` (`100.0%`) | `18/18` (`100.0%`) |
| `infrastruttura/GestoreTransazioniJooq` | `46/46` (`100.0%`) | `0/0` (`100.0%`) | `13/13` (`100.0%`) |
| `repository/JooqRegistroRepository` | `33/33` (`100.0%`) | `0/0` (`100.0%`) | `9/9` (`100.0%`) |
| `repository/JooqAttivitaRepository` | `83/83` (`100.0%`) | `2/2` (`100.0%`) | `21/21` (`100.0%`) |
| `repository/JooqContattoRepository` | `225/225` (`100.0%`) | `2/2` (`100.0%`) | `56/56` (`100.0%`) |
| `PersistenzaFactory` | `134/141` (`95.0%`) | `6/6` (`100.0%`) | `28/30` (`93.3%`) |
| `infrastruttura/InizializzatoreSchema` | `93/106` (`87.7%`) | `4/6` (`66.7%`) | `24/27` (`88.9%`) |
| **Totale codice scritto a mano (11 classi)** | **`947/967` (`97.9%`)** | **`28/30` (`93.3%`)** | **`240/245` (`98.0%`)** |
| **Totale modulo (incluse classi generate jOOQ)** | **`1726/2982` (`57.9%`)** | **`32/58` (`55.2%`)** | **`395/601` (`65.7%`)** |

### 5.2 `mplan-ui-vaadin`

| Classe | Istruzioni coperte | Branch coperti | Righe coperte |
| :--- | :---: | :---: | :---: |
| **Totale modulo (28 classi analizzate)** | **`9517/9714` (`98.0%`)** | **`455/528` (`86.2%`)** | **`2055/2089` (`98.4%`)** |
| `componenti/BarraStatoAttivita`, `VistaSettimanaAgenda`, `SupportoAttivita`, `ElementoAttivabile`, `LocalizzazioneDate`, `IconeMPlan`, `navigazione/VistaAgenda`, `infrastruttura/GestoreErroriUI`, `VistaErrore`, `VistaPaginaNonTrovata` | `100.0%` | `100.0%` | `100.0%` |
| `infrastruttura/LayoutPrincipale` | `382/382` (`100.0%`) | `7/8` (`87.5%`) | `76/76` (`100.0%`) |
| `schermate/FormContattoView` | `671/673` (`99.7%`) | `24/26` (`92.3%`) | `150/150` (`100.0%`) |
| `schermate/SezioneFiscaleContatto` | `450/452` (`99.6%`) | `44/46` (`95.7%`) | `106/106` (`100.0%`) |
| `schermate/AgendaView` | `640/644` (`99.4%`) | `18/20` (`90.0%`) | `142/142` (`100.0%`) |
| `componenti/VistaMeseAgenda` | `520/525` (`99.0%`) | `18/18` (`100.0%`) | `94/94` (`100.0%`) |
| `componenti/DialogoAnnullamento` | `176/178` (`98.9%`) | `8/10` (`80.0%`) | `43/43` (`100.0%`) |
| `schermate/SupportoForm` | `350/355` (`98.6%`) | `14/18` (`77.8%`) | `80/81` (`98.8%`) |
| `navigazione/Navigatore` | `238/242` (`98.3%`) | `17/20` (`85.0%`) | `74/75` (`98.7%`) |
| `schermate/HomeView` | `667/679` (`98.2%`) | `35/38` (`92.1%`) | `137/137` (`100.0%`) |
| `schermate/FormAttivitaView` | `958/987` (`97.1%`) | `54/66` (`81.8%`) | `209/212` (`98.6%`) |
| `componenti/EditorTelefoni` | `540/557` (`96.9%`) | `40/56` (`71.4%`) | `129/135` (`95.6%`) |
| `schermate/SchedaContattoView` | `760/784` (`96.9%`) | `33/40` (`82.5%`) | `156/162` (`96.3%`) |
| `componenti/SelettoreData` | `801/833` (`96.2%`) | `31/40` (`77.5%`) | `183/190` (`96.3%`) |
| `componenti/ElencoAttivita` | `431/490` (`88.0%`) | `24/34` (`70.6%`) | `91/101` (`90.1%`) |

---

## 6. Confini di verifica di Vaadin Browserless Test

Vaadin Browserless Test esegue il ciclo di vita Flow lato server all'interno della JVM senza browser né servlet container reale. Restano quindi fuori perimetro da verificare manualmente su browser reale:
- Rendering visivo CSS, spaziature, troncamento testo e layout responsive su smartphone (`GUI.1.3`).
- Comportamento della cronologia del browser (`PopStateEvent` con pulsanti Indietro/Avanti del browser).
- API Clipboard lato browser (pulsante `Copia indirizzo` su `SchedaContattoView`, `GUI.4.4`) e avvio handler `tel:`.
- Interazioni puramente client-side non modellate dal round-trip JVM (es. scrolling fisico in `VirtualList` virtualizzato e interazione tra shortcut `Space` e scrolling nativo di `Grid`).
