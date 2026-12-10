# Note tecniche sui test di `mplan-persistence` e `mplan-ui-vaadin` (per Documento 5)

Queste note raccolgono la progettazione, l'esecuzione, i difetti emersi in TDD, la copertura misurata e i confini di verifica delle suite di test introdotte per i moduli `mplan-persistence` e `mplan-ui-vaadin` sul branch `98-test-mplan-persistence-e-mplan-ui-vaadin`.

---

## 1. Riepilogo esecuzione suite e compilazione

- **JDK e build Maven**: compilazione ed esecuzione con JDK 27 (`javac 27.0.1.1`, `<maven.compiler.release>27</maven.compiler.release>`) tramite reactor Maven (`mvn -pl mplan-persistence,mplan-ui-vaadin -am test`).
- **Esito complessivo**: **152 test eseguiti, 0 fallimenti, 0 errori, 0 saltati** (`BUILD SUCCESS`).
  - `mplan-persistence`: **10** classi di test, **57** test superati.
  - `mplan-ui-vaadin`: **21** classi di test + **6** classi di supporto in `it.mpelettrica.mplan.ui.testsupport`, **95** test superati.
- **Verifica warning compilatori**:
  - Eclipse Compiler for Java (`org.eclipse.jdt.core.compiler.batch` `3.46.150.v20260915-1555`, `--release 27`, con `.settings/org.eclipse.jdt.core.prefs` e `-warn:+unused`) su `src/main/java` e `src/test/java` di entrambi i moduli: **0 warning**.
  - `javac -Xlint:all,-serial,-path --release 27`: **0 warning** su entrambi i moduli.
  - Sono stati eliminati anche i 5 warning individuati in prima battuta (`HomeViewTest` 3 cast ridondanti + `@SuppressWarnings("unchecked")`; `LocalizzazioneDate` variabile catch inutilizzata sostituita con `_`; `AmbienteTestUI` operatore diamond). Il metodo `SelettoreData.setReadOnly` resta invariato per compatibilità ECJ tra `HasValue` e `HasValueAndElement`.

---

## 2. Coerenza con la teoria di testing (Capitolo 13)

Le suite sono state progettate applicando sistematicamente i principi del *Capitolo 13 – Testing* (libro e slide 2025):

| Principio teorico (Cap. 13) | Applicazione concreta nelle suite |
| :--- | :--- |
| **Test di unità vs integrazione** | In `mplan-persistence`: test di unità puri su `ContattoMapper`, `AttivitaMapper`, `VoceRegistroMapper`, `ContestoTransazione`, `TraduttoreEccezioni`; test di integrazione su SQLite reale temporaneo (`@TempDir`) per `PersistenzaFactory`, `InizializzatoreSchema`, `GestoreTransazioniJooq` e i tre repository jOOQ. In `mplan-ui-vaadin`: test di unità su utility e componenti isolati (`BrowserlessUIContext.forComponent(...)`), test di integrazione UI sulle schermate complete (`@Route`) e sulla navigazione con `Navigatore` e `LayoutPrincipale`. |
| **Black-Box: Equivalence Class Partitioning (ECP) e Boundary Value Analysis (BVA ON-OFF)** | `DialogoAnnullamentoTest` verifica i limiti `0` (vuoto/soli spazi), `1000` (ON valido, trimmato) e `1001` (OFF invalido) sul motivo di annullamento. `EditorTelefoniTest` verifica numeri vuoti, validi italiani con/senza spazio dopo `+39`, esteri con `+` senza spazio e prefissi invalidi. `SelettoreDataTest` verifica parsing `gg/mm/aaaa`, testo invalido con ripristino e selettori giorno/mese/ora/minuto. `HomeViewTest` verifica soglia `<= 15` vs `>= 16` righe (`mplan-tabella-contatti-limitata`). |
| **Black-Box: Tabelle decisionali e transizioni di stato** | `SezioneFiscaleContatto` e `FormContattoViewTest` verificano la matrice `TipoContatto` (`PRIVATO` / `AZIENDA`) × stato campi (`CF` / `PIVA` uguali, uno vuoto, entrambi compilati diversi, ripristino senza modifica vs svuotamento). `BarraStatoAttivitaTest` e `FormAttivitaViewTest` verificano tutte le transizioni di stato (`PROGRAMMATA` ↔ `IN_CORSO` ↔ `COMPLETATA` ↔ `ANNULLATA` tramite `DialogoAnnullamento`) e la regola di sola lettura sugli stati finali. |
| **White-Box e copertura JaCoCo (istruzioni e branch)** | I report JaCoCo hanno guidato il completamento dei rami scoperti (es. catch di `DataAccessException` in `mplan-persistence`, adattamento errori fiscali in modalità unificata e modifica azienda in `FormContattoViewTest`). |
| **TDD (Red -> Green -> Refactor) e regressione** | I 5 difetti di produzione emersi durante la scrittura e l'esecuzione delle suite sono stati prima fissati con test rossi riproducibili, poi risolti nel codice applicativo mantenendo intatti i vincoli architetturali (nessun ciclo tra package, `mplan-ui-vaadin` dipendente solo da `mplan-api`), infine rieseguiti sull'intera suite di regressione. |
| **Test doubles / Stub vs sistema reale** | `mplan-ui-vaadin` isola il layer UI tramite stub in memoria (`ContattoServiceStub`, `AttivitaServiceStub`, `AgendaServiceStub`, `ChiusuraApplicazioneStub`) registrati via `MPlanTestInstantiatorFactory`, evitando dipendenze da Spring Boot/SQLite e consentendo iniezione controllata di errori (`ValidazioneException`, `PersistenzaException`, `ElementoNonTrovatoException`, runtime non gestite). `mplan-persistence` testa invece query SQL, vincoli `CHECK`/FK/cascade e transazioni/rollback su un vero file SQLite in `@TempDir`. |
| **Assenza di test smell** | Nessuna asserzione fragile su timing/sleep (`Thread.sleep`), nessun path assoluto hardcodato, stato isolato `@BeforeEach` / `@AfterEach` / `@TempDir`, nomi parlanti in italiano coerenti con il dominio. |

---

## 3. Struttura dei test e tracciabilità verso requisiti e casi `T-<ID>`

### 3.1 `mplan-persistence` (10 classi, 57 test)

| Classe di test | Tipo | Ambito e casi `T-<ID>` / requisiti verificati | Test |
| :--- | :--- | :--- | :---: |
| `mapping/ContattoMapperTest` | Unità | Round-trip record jOOQ <-> `Contatto`, telefoni multipli, valori null/opzionali (`DAT.1`, `FUN.1`, `FUN.3`) | 10 |
| `mapping/AttivitaMapperTest` | Unità | Mapping `Attivita` + `VoceAttivita`, `StatoAttivita`, assenza ora (`oraInizio == null`), motivo annullamento (`DAT.2`) | 10 |
| `mapping/VoceRegistroMapperTest` | Unità | Mapping `VoceRegistro` e operazioni registro (`DAT.3`, `NFR`) | 6 |
| `infrastruttura/ContestoTransazioneTest` | Unità | Isolamento contesto transazionale per thread, binding/cleanup DSLContext (`NFR.2`) | 6 |
| `infrastruttura/TraduttoreEccezioniTest` | Unità | Traduzione `SQLiteException`/`SQLException` -> `PersistenzaException` (`T-PER`, `NFR.2`) | 3 |
| `PersistenzaFactoryEInizializzatoreSchemaTest` | Integrazione + Unità | Creazione directory/DB SQLite, applicazione DDL `schema.sql`, `PRAGMA foreign_keys = ON`, errore connessione su `DataAccessException` | 4 |
| `infrastruttura/GestoreTransazioniJooqTest` | Integrazione SQLite | Commit automatico, rollback su eccezione checked/runtime, riutilizzo transazione annidata (`T-TX`) | 4 |
| `repository/JooqContattoRepositoryTest` | Integrazione SQLite | CRUD contatti, ordine rubrica case-insensitive, gestione telefoni figli, errore connessione su `DataAccessException` (`T-CON-01..06`, `FUN.1..4`) | 5 |
| `repository/JooqAttivitaRepositoryTest` | Integrazione SQLite | CRUD attività per contatto e finestra temporale agenda, ordinamento per data/ora, cambio stato e motivo (`T-ATT-01..06`, `FUN.5..10`) | 6 |
| `repository/JooqRegistroRepositoryTest` | Integrazione SQLite | Append e consultazione cronologica `VoceRegistro` (`T-REG`, `FUN.11`) | 3 |

### 3.2 `mplan-ui-vaadin` (21 classi di test + 6 in `testsupport`, 95 test)

Infrastruttura di supporto (`it.mpelettrica.mplan.ui.testsupport`):
- `ContattoServiceStub`, `AttivitaServiceStub`, `AgendaServiceStub`, `ChiusuraApplicazioneStub`
- `MPlanTestInstantiatorFactory`: factory Vaadin registrata via `BrowserlessApplicationContext` (`withLookupServices`) per istanziare viste e componenti con `Navigatore` scoped alla singola `UI`.
- `AmbienteTestUI`: bundle isolato per singolo test, con helper `simulaTastoSu(BrowserlessUIContext, Component, Key)` (payload `keydown` compatibile con i filtri `ShortcutRegistration` di Vaadin 25 `!event.getModifierState('Shift')`) e `cliccaComponenteVirtuale(Component)` per `VirtualList`.

| Classe di test | Tipo | Requisiti / `T-<ID>` coperti | Test |
| :--- | :--- | :--- | :---: |
| `navigazione/VistaAgendaTest` | Unità | Costanti parametro query e conversione `VistaAgenda` (`GIORNO`, `SETTIMANA`, `MESE`) | 5 |
| `navigazione/NavigatoreTest` | Integrazione UI | Stack di navigazione `pilaRotte`, ripieghi (`indietro`, `indietroOppureScheda`), preservazione stato e pila se uscita da form annullata via `BeforeLeaveObserver` (`T-NAV`, `GUI.2..10`) | 5 |
| `infrastruttura/GestoreErroriUITest` | Unità UI | Gestione uniforme `ElementoNonTrovatoException`, `PersistenzaException`, `ValidazioneException`, eccezioni inattese (`NFR.2`) | 4 |
| `infrastruttura/LayoutPrincipaleTest` | Integrazione UI | Topbar (`Rubrica`, `Agenda`, titolo), evidenziazione rotta attiva, azione `Esci` con e senza conferma modifica form (`GUI.1`, `FUN.12`) | 3 |
| `infrastruttura/VistaErroreE404Test` | Integrazione UI | Rotta sconosciuta (`VistaPaginaNonTrovata`), errore runtime (`VistaErrore`), link di rientro a `HomeView` (`GUI.11`) | 3 |
| `componenti/LocalizzazioneDateTest` | Unità | Formattazione/parsing date e orari italiani, nomi mesi e giorni (`GUI.8`, `GUI.10`) | 31 |
| `componenti/IconeMPlanTest` | Unità | Factory SVG `IconeMPlan` con dimensioni/attributi accessibili | 1 |
| `componenti/SupportoAttivitaTest` | Unità | Colori badge, etichette stato e formattazione sintetica attività (`FUN.8`, `GUI.5`) | 3 |
| `componenti/ElementoAttivabileTest` | Unità UI | Attributi ARIA (`tabIndex=0`, `role=button`, `aria-label`), attivazione con click, `Key.ENTER` e `Key.SPACE` (`NFR.4`, `GUI.2.3`) | 2 |
| `componenti/DialogoAnnullamentoTest` | Unità UI | Validazione BVA (`0`, `1000` ON, `1001` OFF), precompilazione motivo, annullamento dialogo senza callback (`FUN.8`, `GUI.7`) | 2 |
| `componenti/BarraStatoAttivitaTest` | Unità UI | Transizioni di stato consentite/inibite e apertura `DialogoAnnullamento` (`FUN.8`, `GUI.7`) | 2 |
| `componenti/EditorTelefoniTest` | Unità UI | Aggiunta/rimozione righe, default `+39`, round-trip numeri italiani ed esteri con/senza spazio, evidenziazione errori per riga (`FUN.1`, `GUI.4`) | 3 |
| `componenti/SelettoreDataTest` | Unità UI | Selezione giorno/ora, toggle opzione orario, parsing testo manuale e stato sola lettura (`GUI.6`) | 4 |
| `componenti/ElencoAttivitaTest` | Unità UI | Rendering `VirtualList` con/senza ora, motivo annullamento, stato vuoto e click apertura attività (`GUI.5`, `GUI.10`) | 3 |
| `componenti/VistaSettimanaAgendaTest` | Unità UI | Colonne settimanali lun-dom, stato vuoto e apertura card attività (`FUN.10.2`, `GUI.10`) | 1 |
| `componenti/VistaMeseAgendaTest` | Unità UI | Griglia mensile multi-settimana, fuori mese, badge giorno corrente e apertura giorno (`FUN.10.3`, `GUI.10`) | 2 |
| `schermate/HomeViewTest` | Integrazione UI | Elenco ordinato, filtro live e contatore, click, shortcut tastiera `Invio`/`Spazio`, reset focus dopo filtro, classe tabella `> 15` righe (`T-UI-01..03`, `GUI.2`) | 4 |
| `schermate/SchedaContattoViewTest` | Integrazione UI | Dettaglio contatto, assenza contatto/reindirizzamento, azioni modifica/nuova attività/elimina con conferma, lista attività (`T-UI-04..06`, `GUI.3`, `GUI.5`) | 4 |
| `schermate/FormContattoViewTest` | Integrazione UI | Creazione contatto minimo e azienda, modifica esistente e rotta inesistente, preservazione input su errori/eccezioni, toggle fiscale unificato/separato e svuotamento, `Indietro` senza dialogo vs topbar con dialogo (`T-UI-07..10`, `GUI.4`, `DAT.5`) | 6 |
| `schermate/FormAttivitaViewTest` | Integrazione UI | Creazione attività contatto e da parametri rotta, modifica e cambio stato con dialogo annullamento, sola lettura su stato finale, preservazione errori, `Indietro` senza dialogo vs topbar con dialogo (`T-UI-11..14`, `GUI.6`, `GUI.7`) | 4 |
| `schermate/AgendaViewTest` | Integrazione UI | Switch `Giorno`/`Settimana`/`Mese`, navigazione precedente/oggi/successivo, memoria data/vista al ritorno da attività e reset da topbar (`T-UI-15..17`, `FUN.10`, `GUI.8..10`) | 3 |

Totale `mplan-ui-vaadin`: **95** test eseguiti (`0` fallimenti, `0` errori, `0` saltati).

---

## 4. Difetti reali scoperti e risolti tramite TDD

1. **`mplan-persistence` – `InizializzatoreSchema` e `JooqContattoRepository`: mancata traduzione di `DataAccessException` in fase di acquisizione connessione**
   - *Sintomo*: errori jOOQ pre-SQL (`DataAccessException` su pool/connessione chiusa o invalida) sfuggivano ai blocchi `catch (SQLException)` e non venivano wrappati in `PersistenzaException`.
   - *Fix*: estesa la cattura di `org.jooq.exception.DataAccessException` in `InizializzatoreSchema.inizializza()` e nei metodi `tutti`, `aggiungi`, `aggiorna` di `JooqContattoRepository` traducendola in `PersistenzaException`.

2. **`mplan-ui-vaadin` – `Navigatore`: modifica anticipata di `pilaRotte` e memoria agenda prima della conferma `BeforeLeaveObserver`**
   - *Sintomo*: in `vaiAHome()` e `vaiAAgenda()`, chiamando `pilaRotte.clear()` o azzerando `dataAgenda`/`vistaAgenda` prima di `ui().navigate(...)`, se il form attivo posticipava la navigazione (`BeforeLeaveEvent.postpone()`) e l'utente annullava l'uscita, la pila di ritorno e il periodo/vista agenda risultavano ormai persi.
   - *Fix*: differito l'azzeramento tramite un listener `BeforeEnterListener` one-shot (`azioneNavigazionePendente`), che viene eseguito solo dopo il superamento dei `BeforeLeaveObserver` sulla rotta di destinazione e annullato alla successiva chiamata di navigazione (`annullaAzionePendente()`). Mantenuta l'aciclicità totale dei package (`Navigatore` controlla solo le costanti `ROTTA_*`, senza importare `ui.schermate`).

3. **`mplan-ui-vaadin` – `HomeView`: shortcut `Key.SPACE` mancante e focus riga residuo dopo filtro/ricaricamento**
   - *Sintomo*: nella rubrica (`Grid<Contatto>`), solo `Key.ENTER` apriva il contatto con focus (`GUI.2.3`), non `Key.SPACE`; inoltre `contattoConFocus` non veniva azzerato durante `aggiornaElenco()` e `filtraContatti(...)`, potendo aprire un contatto filtrato fuori vista alla pressione di `Invio`.
   - *Fix*: aggiunta la registrazione shortcut per `Key.SPACE` su `tabella` e reset `contattoConFocus = null` in `aggiornaElenco()` e `filtraContatti(String testo)`.

4. **`mplan-ui-vaadin` – `EditorTelefoni`: prefisso `+39` anteposto ai numeri esteri privi di spazio**
   - *Sintomo*: salvando o ricaricando un numero estero scritto senza spazio (es. `+441234567890`), `aggiungiRigaDaSalvato` e `aggiungiRiga` impostavano il campo prefisso visibile al valore predefinito `+39`, mostrando `+39` accanto al numero `+44...` invece di lasciarlo vuoto fino a diversa modifica.
   - *Fix*: riconosciuti i numeri con prefisso `+` privo di spazio diverso da `+39` passando `""` al prefisso e impedendo al `BlurListener` del prefisso di ripristinare `+39` finché `campoNumero` inizia con `+`.

5. **`mplan-ui-vaadin` – `SezioneFiscaleContatto`: `campoPartitaIva` non svuotato all'uscita dalla modalità azienda**
   - *Sintomo*: passando da `PRIVATO` (con `Partita IVA` valorizzata) ad `AZIENDA`, svuotando il campo unificato `P.IVA / C.F.` e tornando a `PRIVATO`, `esciModalitaAzienda()` conservava il precedente valore di `pivaPrimaDiAzienda` invece di svuotarlo.
   - *Fix*: estesa la condizione in `esciModalitaAzienda()` a `valore.isBlank() || valore.strip().matches("[0-9]{11}")` così da propagare anche lo svuotamento esplicito del campo unificato.

---

## 5. Copertura JaCoCo rilevata (`jacoco.xml`)

### 5.1 `mplan-persistence`
Il bundle complessivo di `mplan-persistence` include sia le classi scritte a mano sia i sorgenti generati da jOOQ sotto `it.mpelettrica.mplan.persistence.jooq` (che contengono path/metadati statici non invocati a runtime):

| Classe (codice scritto a mano) | Istruzioni coperte | Branch coperti | Righe coperte |
| :--- | :---: | :---: | :---: |
| `mapping/VoceRegistroMapper` | `48/48` (`100.0%`) | `0/0` (`100.0%`) | `13/13` |
| `mapping/AttivitaMapper` | `97/97` (`100.0%`) | `4/4` (`100.0%`) | `26/26` |
| `mapping/ContattoMapper` | `98/98` (`100.0%`) | `4/4` (`100.0%`) | `25/25` |
| `infrastruttura/TraduttoreEccezioni` | `28/28` (`100.0%`) | `2/2` (`100.0%`) | `8/8` |
| `infrastruttura/ContestoTransazione` | `62/62` (`100.0%`) | `4/4` (`100.0%`) | `19/19` |
| `repository/JooqRegistroRepository` | `33/33` (`100.0%`) | `0/0` (`100.0%`) | `9/9` |
| `repository/JooqAttivitaRepository` | `83/83` (`100.0%`) | `2/2` (`100.0%`) | `21/21` |
| `PersistenzaFactory` | `134/141` (`95.0%`) | `6/6` (`100.0%`) | `28/30` |
| `repository/JooqContattoRepository` | `185/206` (`89.8%`) | `2/2` (`100.0%`) | `46/50` |
| `infrastruttura/InizializzatoreSchema` | `94/108` (`87.0%`) | `4/6` (`66.7%`) | `24/27` |
| `infrastruttura/GestoreTransazioniJooq` | `35/46` (`76.1%`) | `0/0` (`100.0%`) | `10/13` |
| **Totale modulo (incluse classi generate jOOQ)** | **`1672/2961` (`56.5%`)** | **`32/58` (`55.2%`)** | **`384/603` (`63.7%`)** |

### 5.2 `mplan-ui-vaadin`
| Classe | Istruzioni coperte | Branch coperti | Righe coperte |
| :--- | :---: | :---: | :---: |
| **Totale modulo (28 classi analizzate)** | **`9389/9610` (`97.7%`)** | **`431/506` (`85.2%`)** | **`2031/2072` (`98.0%`)** |
| `componenti/BarraStatoAttivita`, `VistaSettimanaAgenda`, `SupportoAttivita`, `ElementoAttivabile`, `LocalizzazioneDate`, `IconeMPlan`, `navigazione/VistaAgenda`, `infrastruttura/GestoreErroriUI`, `VistaErrore`, `VistaPaginaNonTrovata` | `100.0%` | `100.0%` | `100.0%` |
| `infrastruttura/LayoutPrincipale` | `382/382` (`100.0%`) | `7/8` (`87.5%`) | `76/76` |
| `schermate/FormContattoView` | `659/661` (`99.7%`) | `22/24` (`91.7%`) | `148/148` |
| `schermate/AgendaView` | `637/641` (`99.4%`) | `18/20` (`90.0%`) | `141/141` |
| `componenti/DialogoAnnullamento` | `176/178` (`98.9%`) | `8/10` (`80.0%`) | `43/43` |
| `componenti/VistaMeseAgenda` | `518/525` (`98.7%`) | `17/18` (`94.4%`) | `94/94` |
| `schermate/HomeView` | `626/638` (`98.1%`) | `27/28` (`96.4%`) | `128/128` |
| `componenti/EditorTelefoni` | `517/528` (`97.9%`) | `37/50` (`74.0%`) | `124/126` |
| `schermate/SupportoForm` | `338/347` (`97.4%`) | `13/16` (`81.2%`) | `77/81` |
| `schermate/SezioneFiscaleContatto` | `439/452` (`97.1%`) | `40/46` (`87.0%`) | `103/106` |
| `schermate/FormAttivitaView` | `952/981` (`97.0%`) | `54/66` (`81.8%`) | `209/212` |
| `schermate/SchedaContattoView` | `760/784` (`96.9%`) | `33/40` (`82.5%`) | `156/162` |
| `componenti/SelettoreData` | `787/819` (`96.1%`) | `29/38` (`76.3%`) | `178/185` |
| `navigazione/Navigatore` | `236/251` (`94.0%`) | `15/20` (`75.0%`) | `79/84` |
| `componenti/ElencoAttivita` | `429/490` (`87.6%`) | `23/34` (`67.6%`) | `90/101` |

---

## 6. Confini di verifica di Vaadin Browserless Test

Vaadin Browserless Test esegue il ciclo di vita Flow lato server all'interno della JVM senza browser né servlet container reale. Restano quindi fuori perimetro da verificare manualmente o con test E2E su browser reale:
- Rendering visivo CSS, spaziature, troncamento testo e media query responsive (desktop vs mobile).
- Comportamento della cronologia del browser (`PopStateEvent` con pulsanti Indietro/Avanti del browser).
- Esecuzione JS di `window.close()` alla chiusura dell'applicazione tramite azione `Esci`.
- Interazioni puramente client-side non modellate dal round-trip JVM (es. navigazione da tastiera tra celle di `Grid` nativa o scrolling fisico in `VirtualList` virtualizzato).
