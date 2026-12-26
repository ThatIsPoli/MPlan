# MPlan – Testing

**Documento 5 – Testing** (Software Testing)
Corso di Ingegneria del Software, A.A. 2026/27

| Versione | Data | Modifiche |
|---|---|---|
| 1.0.0 | 26/12/2026 | Versione iniziale: strategia di test, casi di test JUnit, copertura JaCoCo, difetti corretti, prove manuali e tracciabilità `T-<ID>` |

> **Stato:** completo per tutta la suite automatica e tutte le prove manuali (completate con successo); resta solo l'accettazione finale con il committente (`PM-7`, Documento 3, 12.3) prima della consegna finale (`v1.0.0`).

---

## Indice

1. Strategia e organizzazione dei test
2. Casi di test JUnit implementati
3. Copertura del codice (JaCoCo)
4. Difetti scoperti e verifica di regressione
5. Prove manuali e confini dei test automatici
6. Tracciabilità requisito → test (`T-<ID>`)

---

## 1. Strategia e organizzazione dei test

I test automatici di **MPlan** sono stati scritti in **JUnit 6.0.3** dopo l'implementazione dell'applicazione, con l'obiettivo di verificare il comportamento dei cinque moduli Maven, individuare eventuali anomalie residue e prevenire regressioni durante le modifiche e il refactoring.

Tutti i test si trovano nella cartella separata `src/test/java` di ciascun modulo, negli stessi package del codice di produzione, così da poter verificare direttamente anche le classi e i metodi package-private senza usare reflection (come `ControlliTesto`, `Testi`, `SezioneDatiAttivita` e `MPlanApplication.portaOccupata`).

I test si eseguono con `mvn test` dalla cartella `code/` (oppure da Eclipse sul progetto padre `mplan-parent` o tramite *Run As → JUnit Test*) e girano automaticamente su GitHub Actions a ogni pull request verso `main`. Non usano percorsi assoluti (`VIN.2`), non dipendono dall'orologio di sistema (`D9`) e non richiedono servizi esterni (`VIN.3`).

Per valutare l'adeguatezza della suite usiamo criteri **white-box** misurati automaticamente da **JaCoCo** durante la build Maven: copertura delle istruzioni e copertura dei rami (*branch*). La copertura dei rami è un criterio più forte di quella delle istruzioni, perché eseguendo entrambi gli esiti di ogni condizione si coprono anche tutte le istruzioni raggiungibili. Un intervento sul codice è considerato verificato quando:

- tutti i test della suite passano (**0 fallimenti, 0 errori, 0 saltati**);
- la compilazione non produce warning;
- la copertura su istruzioni e branch dei moduli testabili in isolamento supera il 95% sulle istruzioni e l'85% sui branch, con giustificazione delle parti non coperte;
- ogni requisito della v1 ha almeno un metodo di verifica nella tabella di tracciabilità (sezione 6).

---

## 2. Casi di test JUnit implementati

L'esecuzione completa della suite su JDK 27 ha **esito positivo**: **55 file di test** (**378 test eseguiti**), **0 fallimenti, 0 errori, 0 saltati**.

### 2.1 Riepilogo per modulo

| Modulo Maven | File di test | Test eseguiti | Come viene testato | Esito |
|---|---:|---:|---|---|
| `mplan-api` | 8 | 37 | Test di unità sui record immutabili, oggetti di input ed eccezioni | Superato |
| `mplan-core` | 12 *(+ 7 classi supporto)* | 162 | Test di unità isolati senza GUI né database, con repository e transazioni in memoria e `Clock` fisso (`Orologi.FISSO`) | Superato |
| `mplan-persistence` | 10 | 59 | Test di unità su mapper e infrastruttura; test di integrazione su **SQLite reale** (`:memory:` e file temporaneo `@TempDir`) | Superato |
| `mplan-ui-vaadin` | 22 *(+ 6 classi supporto)* | 101 | Test su componenti e schermate con **Vaadin Browserless Test** (in JVM senza browser) e stub dei servizi in memoria | Superato |
| `mplan-app` | 3 | 19 | Test di unità su configurazione/porta/browser headless; integrazione verticale su SQLite reale su disco (`@TempDir`) | Superato |
| **Totale** | **55** | **378** | **Suite completa eseguita con `mvn test` e in CI** | **Superato** |

### 2.2 Descrizione dei casi di test principali

Per evitare un elenco dispersivo di tutte le 55 classi, la tabella seguente raggruppa i casi di test implementati per area funzionale, indicando le classi coinvolte, i comportamenti verificati e i requisiti coperti:

| Area | Classi di test principali | Casi verificati | Requisiti (`T-<ID>`) |
|---|---|---|---|
| **Contratti, record ed eccezioni (`mplan-api`)** | `ContattoTest`, `AttivitaTest`, `DatiContattoTest`, `DatiAttivitaTest`, `VoceAgendaTest`, `ErroreValidazioneTest`, `ValidazioneExceptionTest`, `PersistenzaExceptionTest` | Campi obbligatori `null` rifiutati (`NullPointerException`), facoltativi ammessi, copie difensive e immutabilità di liste (`telefoni`, `errori`), natura non controllata e formattazione messaggi delle eccezioni | `T-DAT.1`..`T-DAT.5`, `T-NFR.2` |
| **Validazione dati (`mplan-core`)** | `ValidatoreContattoTest`, `ValidatoreAttivitaTest`, `ControlliTestoTest`, `TestiTest` | Campi obbligatori mancanti/spazi, lunghezze massime (100/101 nome, cognome, titolo; 200/201 indirizzo; 5000/5001 descrizione e note), telefoni con `+` e 6–15 cifre (duplicati ignorando spazi), regole CF/P.IVA per privato e azienda, segnalazione congiunta di più errori | `T-DAT.1`..`T-DAT.2`, `T-DAT.5`, `T-FUN.1`, `T-FUN.4.2` |
| **Servizi contatti (`mplan-core`)** | `ContattoServiceImplTest` | Creazione e modifica con normalizzazione spazi e CF maiuscolo, copia reciproca CF↔P.IVA solo per aziende con un campo compilato, rifiuto dati invalidi senza aprire transazioni, rollback su guasto DB, ordinamento alfabetico rubrica (insensibile a maiuscole e accenti) | `T-FUN.1`..`T-FUN.3`, `T-DAT.1.5`..`1.7`, `T-NFR.2` |
| **Stati, attività e storico (`mplan-core`)** | `RegoleStatoAttivitaTest`, `AttivitaServiceImplTest`, `OrdinamentoAttivitaTest` | Tutte le 16 coppie di stati (solo le 5 transizioni ammesse, `COMPLETATA` non annullabile, `ANNULLATA` finale e non modificabile), creazione minima con data odierna da `Clock`, modifica dati e stato congiunta, motivo annullamento (vuoto, 1000 e 1001 caratteri), storico ordinato per data e senza orario prima | `T-FUN.4`..`T-FUN.9`, `T-FUN.12`, `T-DAT.2`, `T-DAT.3` |
| **Agenda e registro modifiche (`mplan-core`)** | `AgendaServiceImplTest`, `OsservabileAttivitaTest`, `RegistroModificheTest` | Attività di tutti i contatti nel periodo `[da, a]` (estremi compresi, giorni esterni esclusi), periodo vuoto o invertito, presenza attività annullate, pattern Observer (notifiche per modifica/stato/annullamento, nessuna notifica alla creazione, rollback se un osservatore fallisce) | `T-FUN.10`, `T-FUN.12.1`, `T-FUN.13`, `T-DAT.4` |
| **Mapping e infrastruttura DB (`mplan-persistence`)** | `ContattoMapperTest`, `AttivitaMapperTest`, `VoceRegistroMapperTest`, `ContestoTransazioneTest`, `TraduttoreEccezioniTest` | Conversione bidirezionale tra record jOOQ e record `mplan-api` (inclusi dati corrotti → `PersistenzaException`), isolamento `ThreadLocal` tra thread e ripristino su eccezione, traduzione errori SQLite/jOOQ | `T-DAT.1`..`T-DAT.4`, `T-NFR.2` |
| **Repository SQLite, transazioni ed efficienza (`mplan-persistence`)** | `PersistenzaFactoryEInizializzatoreSchemaTest`, `GestoreTransazioniJooqTest`, `JooqContattoRepositoryTest`, `JooqAttivitaRepositoryTest`, `JooqRegistroRepositoryTest` | Creazione idempotente di `schema.sql`, `PRAGMA foreign_keys = ON`, persistenza su file al riavvio, commit/rollback atomico e savepoint annidati, vincoli PK/FK/`CHECK` sul motivo di annullamento, estremi di `perPeriodo`, assenza metodi di eliminazione fisica, lettura di **5.000 attività in `< 2 s`** | `T-FUN.1`..`T-FUN.5`, `T-FUN.12.2`, `T-FUN.13`, `T-FUN.15`, `T-NFR.2`, `T-NFR.3`, `T-VIN.3` |
| **Componenti e utilità GUI (`mplan-ui-vaadin`)** | `LocalizzazioneDateTest`, `VistaAgendaTest`, `DialogoAnnullamentoTest`, `BarraStatoAttivitaTest`, `EditorTelefoniTest`, `SelettoreDataTest`, `ElencoAttivitaTest`, `VistaSettimanaAgendaTest`, `VistaMeseAgendaTest`, `SezioneDatiAttivitaTest`, `SupportoAttivitaTest`, `ElementoAttivabileTest`, `IconeMPlanTest` | Parsing/formattazione date e orari (incluso separatore `.` e anni bisestili), limiti del motivo di annullamento (`0`, `1000`, `1001`), righe dinamiche telefoni con prefisso `+39` ed esteri, selettore data con popover, viste settimana/mese, campi form attività e filtraggio errori già segnalati, soglia lista lunga (`12`/`13`) | `T-DAT.1.4`, `T-DAT.2.2`..`2.3`, `T-DAT.3.1`, `T-DAT.5`, `T-GUI.3`..`T-GUI.8` |
| **Schermate, navigazione ed errori GUI (`mplan-ui-vaadin`)** | `HomeViewTest`, `SchedaContattoViewTest`, `FormContattoViewTest`, `FormAttivitaViewTest`, `AgendaViewTest`, `NavigatoreTest`, `LayoutPrincipaleTest`, `GestoreErroriUITest`, `VistaErroreE404Test` | Filtro rubrica (anche telefoni senza spazi), apertura da click/Invio/Spazio, creazione/modifica contatti e attività con preservazione input su errore (`DAT.5`), campi fiscali azienda/privato, sola lettura su `ANNULLATA`, dialogo conferma uscita con modifiche, viste agenda e memoria periodo al ritorno, pulsante `Indietro`, creazione attività dalla Home in `< 6` click, pagine 404/500 e chiusura dalla barra superiore | `T-FUN.1`..`T-FUN.12`, `T-GUI.1`..`T-GUI.8`, `T-NFR.1.1`, `T-NFR.2` |
| **Avvio, cablaggio e configurazione (`mplan-app`)** | `ConfigurazioneMPlanTest`, `MPlanApplicationTest`, `AperturaBrowserTest` | Creazione bean, collegamento `RegistroModifiche` ad `AttivitaService`, persistenza al riavvio su file SQLite di contatti, attività annullate e registro, rilevamento porta occupata/libera su `127.0.0.1`, controllo `application.properties` (`server.address=127.0.0.1`, database in `${user.home}`), comportamento `AperturaBrowser` in ambiente headless | `T-FUN.13`, `T-FUN.15`, `T-NFR.2`, `T-NFR.4`, `T-NFR.6`, `T-NFR.7`, `T-VIN.2` |

### 2.3 Esempi commentati di casi di test

**1. Cammini indipendenti e test parametrico in `mplan-core` (`AttivitaServiceImplTest.Annullamento`)**

Copre tutti e tre i percorsi indipendenti di `problemaDelMotivo` (complessità ciclomatica $M = 3$, Documento 4, 3.6): motivo mancante/vuoto, motivo oltre 1000 caratteri e motivo valido fino a 1000 caratteri (`DAT.3.1`).

```java
@ParameterizedTest
@NullSource
@ValueSource(strings = {"", "   "})
@DisplayName("rifiuta il motivo assente o vuoto")
void rifiutaMotivoVuoto(String motivo) {
    Attivita a = esistente(StatoAttivita.DA_FARE);
    ValidazioneException e = assertThrows(ValidazioneException.class,
            () -> servizio.annulla(a.id(), motivo));
    assertEquals(List.of(new ErroreValidazione("motivo", "Motivo: campo obbligatorio")), e.getErrori());
    assertEquals(a, salvata(a.id()));
    assertTrue(osservatore.avvisi().isEmpty());
}

@Test
@DisplayName("accetta un motivo di 1000 caratteri e rifiuta quello di 1001")
void limiteMotivo() {
    Attivita a = esistente(StatoAttivita.DA_FARE);
    ValidazioneException e = assertThrows(ValidazioneException.class,
            () -> servizio.annulla(a.id(), "m".repeat(1001)));
    assertEquals(List.of(new ErroreValidazione("motivo", "Motivo: al massimo 1000 caratteri")),
            e.getErrori());
    assertEquals(1000, servizio.annulla(a.id(), "m".repeat(1000)).motivoAnnullamento().length());
}
```

**2. Rollback atomico su SQLite reale in `mplan-persistence` (`GestoreTransazioniJooqTest`)**

Verifica che un errore di chiave esterna dentro una transazione annulli anche le scritture precedenti (`NFR.2`, Documento 4, Q4).

```java
@Test
void erroreDatabaseDentroTransazioneEsegueRollbackELanciaPersistenzaException() {
    Contatto valido = contatto("Mario");
    Attivita conContattoInesistente = new Attivita(
            UUID.randomUUID(), UUID.randomUUID(), "Attività invalida",
            LocalDate.of(2026, 12, 10), null, null, null, StatoAttivita.DA_FARE, null);

    assertThrows(PersistenzaException.class, () -> transazioni.inTransazione(() -> {
        contattoRepo.aggiungi(valido);
        attivitaRepo.aggiungi(conContattoInesistente);
    }));

    assertTrue(contattoRepo.tutti().isEmpty());
}
```

**3. Flusso tra schermate senza browser in `mplan-ui-vaadin` (`AgendaViewTest`)**

Verifica la creazione di un'attività dalla Home in 3 click (entro il limite `NFR.1.1` di ≤ 6 click, esclusa la digitazione del titolo).

```java
@Test
void flussoRapidoCreazioneAttivitaDaHomeInMenoDiSeiAzioni() {
    env.window().navigate(HomeView.class);

    env.window().findGrid(Contatto.class).clickRow(0);
    env.window().findButton().withText("Nuova attività").click();
    env.window().findTextField().withLabel("Titolo").setValue("Intervento rapido");
    env.window().findButton().withText("Salva").click();

    assertInstanceOf(SchedaContattoView.class, env.window().getCurrentView());
    VirtualList<?> lista = env.window().find(VirtualList.class).single();
    assertEquals(1, env.window().test(lista).size());
    Div riga = (Div) env.window().test(lista).getItemComponent(0);
    assertTrue(env.window().findSpan().inside(riga).withText("Intervento rapido").exists());
}
```

---

## 3. Copertura del codice (JaCoCo)

La copertura è calcolata automaticamente da **JaCoCo 0.8.16** a ogni `mvn test` (report HTML in `code/<modulo>/target/site/jacoco/index.html`). Nel modulo `mplan-persistence`, oltre alle 11 classi scritte dal team, sono presenti classi generate automaticamente da **jOOQ** a partire da `schema.sql` (nel package `persistence.jooq`), che includono molti metodi di libreria mai usati dall'applicazione. Per questo nelle tabelle separiamo il **codice scritto dal team (senza le classi generate da jOOQ)** dal totale lordo che comprende anche il codice generato da jOOQ (stesso criterio adottato per le metriche del Documento 4, 3.7).

Sul metodo `AttivitaServiceImpl.problemaDelMotivo` (grafo del flusso di controllo nel Documento 4, Figura 3.7, $M = 3$), la copertura è **100% istruzioni e 100% branch**, con tutti e tre i percorsi indipendenti verificati in `AttivitaServiceImplTest`.

### 3.1 Copertura per modulo

| Modulo Maven | Istruzioni coperte | Branch coperti | Righe coperte |
|---|---:|---:|---:|
| `mplan-api` | 338 / 338 (**100,0%**) | 4 / 4 (**100,0%**) | 89 / 89 (**100,0%**) |
| `mplan-core` | 1.554 / 1.557 (**99,8%**) | 112 / 116 (**96,6%**) | 359 / 361 (**99,4%**) |
| `mplan-persistence` *(solo codice scritto dal team, senza jOOQ generato)* | 948 / 969 (**97,8%**) | 28 / 30 (**93,3%**) | 240 / 245 (**98,0%**) |
| `mplan-ui-vaadin` | 9.619 / 9.800 (**98,2%**) | 469 / 534 (**87,8%**) | 2.084 / 2.111 (**98,7%**) |
| `mplan-app` | 189 / 318 (**59,4%**) | 2 / 10 (**20,0%**) | 50 / 89 (**56,2%**) |
| **Totale codice scritto dal team (escluse classi generate da jOOQ)** | **12.648 / 12.982 (97,4%)** | **615 / 694 (88,6%)** | **2.822 / 2.895 (97,5%)** |
| *Solo `mplan-persistence` incluse classi generate da jOOQ* | *1.723 / 2.980 (57,8%)* | *32 / 58 (55,2%)* | *395 / 607 (65,1%)* |
| *Totale complessivo (incluse classi generate da jOOQ)* | *13.423 / 14.993 (89,5%)* | *619 / 722 (85,7%)* | *2.977 / 3.257 (91,4%)* |

### 3.2 Dettaglio per package e motivi delle parti non coperte

| Package | Istruzioni | Branch | Righe | Parti non coperte |
|---|---:|---:|---:|---|
| `api` | 100,0% | 100,0% | 100,0% | Nessuna |
| `core.dominio` | 99,8% | 93,8% | 99,1% | 3 controlli difensivi non raggiungibili in `ValidatoreContatto` (`DatiContatto.getTelefoni()` non è mai `null` e `ControlliTesto.pulisci` non restituisce `""`) |
| `core.servizi` | 99,8% | 98,5% | 99,6% | 1 controllo difensivo `telefoni == null` non raggiungibile in `ContattoServiceImpl` |
| `persistence` | 95,0% | 100,0% | 93,3% | Solo `catch (SQLException)` all'apertura `:memory:` in `PersistenzaFactory` |
| `persistence.infrastruttura` | 94,3% | 83,3% | 95,5% | Risorsa `/schema.sql` assente e `IOException` di lettura dal classpath in `InizializzatoreSchema` |
| `persistence.mapping` | 100,0% | 100,0% | 100,0% | Nessuna |
| `persistence.repository` | 100,0% | 100,0% | 100,0% | Nessuna |
| `ui.infrastruttura` | 100,0% | 95,8% | 100,0% | Solo controllo `contenuto == null` in `LayoutPrincipale` |
| `ui.navigazione` | 98,7% | 85,0% | 98,9% | Rami difensivi su rotte duplicate consecutive in `pilaRotte` |
| `ui.schermate` | 98,5% | 89,2% | 99,1% | Callback JS `Clipboard` in `SchedaContattoView`; setter del `Binder` non invocati e controlli null in `SezioneDatiAttivita` (83,3% branch) |
| `ui.componenti` | 97,4% | 85,7% | 98,0% | `ElencoAttivita.descrizioneAccessibile` (88,0% I / 70,6% B) e `SelettoreData.generateModelValue`, invocati solo dal browser reale; controlli null in `EditorTelefoni` |
| `app` | 59,4% | 20,0% | 56,2% | `MPlanApplication.main`, `gestisciSecondoAvvio` e `ChiusuraApplicazioneImpl.chiudi` chiamano `System.exit` (fermerebbero la JVM dei test); `AperturaBrowser` usa `Desktop.browse` solo con grafica attiva |

---

## 4. Difetti scoperti e verifica di regressione

Durante la stesura e la revisione dei test sono emerse **8 anomalie reali**, tutte corrette e coperte da test automatici che ne impediscono la ricomparsa:

| # | Componente | Problema rilevato | Correzione e verifica |
|---|---|---|---|
| 1 | `InizializzatoreSchema`, `JooqContattoRepository` | Errori `DataAccessException` di jOOQ in acquisizione connessione (directory DB inesistente) non venivano tradotti in `PersistenzaException` | Aggiunta cattura con log `ERROR` e rilancio come `PersistenzaException` (`PersistenzaFactoryEInizializzatoreSchemaTest`, `GestoreTransazioniJooqTest`, `JooqContattoRepositoryTest`) |
| 2 | `Navigatore`, `SupportoForm` | `pilaRotte` e stato agenda venivano aggiornati prima dei `BeforeLeaveObserver`; annullando l'uscita da un form restava agganciato un listener pendente | Aggiornamenti spostati all'ingresso effettivo e aggiunta di `annullaNavigazionePendente()` (`NavigatoreTest`, `FormContattoViewTest`) |
| 3 | `HomeView` | Mancava lo shortcut da tastiera `Spazio` sulla rubrica e `contattoConFocus` restava valorizzato dopo il filtro | Aggiunto `Key.SPACE` sulla `Grid` e azzeramento del focus al ricaricamento/filtro (`HomeViewTest`) |
| 4 | `HomeView` | La ricerca rubrica non trovava telefoni salvati con spazi se cercati senza spazi (`DAT.1.4`, `FUN.3.1`) e gestiva solo `cognome == null` | Confronto aggiuntivo dei telefoni senza spazi e controllo `isBlank()` sul cognome (`HomeViewTest`) |
| 5 | `EditorTelefoni`, `FormContattoView` | I numeri esteri senza spazio (es. `+441234567890`) ricevevano il prefisso `+39`; su errore solo telefonico il cursore non si spostava sul campo | Prefisso lasciato vuoto per numeri che iniziano con `+` diverso da `+39` e aggiunto `focusPrimoErrore()` (`EditorTelefoniTest`, `FormContattoViewTest`) |
| 6 | `SezioneFiscaleContatto` | Passando da `PRIVATO` (con P.IVA) ad `AZIENDA`, svuotando `P.IVA / C.F.` e tornando a `PRIVATO`, ricompariva la vecchia P.IVA | Propagato anche lo svuotamento in `esciModalitaAzienda()` (`FormContattoViewTest`) |
| 7 | `SelettoreData`, `AgendaView` | In agenda ("Vai a una data"), svuotando il campo dopo una data invalida veniva rimosso lo stato di errore nonostante la data sia obbligatoria | Introdotta `SelettoreData.impostaObbligatoria(boolean)` attiva in `AgendaView` (`SelettoreDataTest`, `AgendaViewTest`) |
| 8 | `ContattoServiceStub` *(test support)* | Messaggi di errore fiscali, campo errore e normalizzazione maiuscola del C.F. nello stub non coincidevano con `mplan-core` | Stub riallineato ai contratti reali di `ValidatoreContatto` e `ContattoServiceImpl` (`FormContattoViewTest`) |

**Verifica di regressione:** l'intera suite gira in circa 20–25 secondi, quindi viene rieseguita integralmente dopo ogni modifica. Dopo il refactoring di `FormAttivitaView` con estrazione di `SezioneDatiAttivita` (Documento 6, 4.2 e 6), tutti i test preesistenti sono stati superati senza alcuna modifica, confermando che il comportamento dell'applicazione non è cambiato; sono poi stati aggiunti test mirati su `SezioneDatiAttivita` e sui casi rimasti scoperti.

---

## 5. Prove manuali e confini dei test automatici

Vaadin Browserless Test esegue la logica server in JVM senza browser reale, e i test JUnit non eseguono `System.exit` né l'apertura di finestre di sistema. Restano quindi verificati manualmente su PC Windows 11 con browser reale:

- resa visiva CSS e adattamento responsive su finestra stretta (`GUI.1.3`);
- posizionamento client-side dello scroll di `VirtualList` in fondo allo storico (`FUN.9.1`) e cronologia nativa del browser;
- Web Clipboard API (`Copia indirizzo`) e link `tel:` (`GUI.4.4`);
- apertura automatica del browser, gestione del secondo avvio e arresto del processo tramite `Chiudi applicazione` (`GUI.1.2`);
- installazione con l'installer Windows, uso offline e accettazione con il committente (`NFR.1`, `NFR.4`, `NFR.6`).

Tutte le prove manuali pianificate (`PM-1`–`PM-6`) sono state **completate con successo**; resta solo la sessione di accettazione finale con il committente (`PM-7`, Documento 3, 12.3).

| ID | Requisiti | Prova eseguita / prevista | Esito |
|---|---|---|---|
| **PM-1** | `NFR.4`, `NFR.6`, `VIN.3`, `GUI.1.2` | Installazione offline su Windows 11 con installer `0.1.0` (Java 27 incluso, nessun servizio esterno); avvio automatico nel browser su `http://127.0.0.1:8642` e chiusura del processo con `Chiudi applicazione` | **Superata** |
| **PM-2** | `GUI.1.3`, `GUI.4.4`, `FUN.9.1`, `NFR.1`, `NFR.1.2` | Prove d'uso su browser reale: esecuzione degli scenari `UC2–UC10` (≤ 2 min), controllo layout responsive a larghezza smartphone senza scroll orizzontale, storico posizionato in fondo all'apertura, `Copia indirizzo` e link `tel:` | **Superata** |
| **PM-3** | `NFR.2`, `FUN.15` | Salvataggio di dati, chiusura forzata del processo e verifica alla riapertura che tutti i dati salvati siano presenti (0 dati persi) | **Superata** |
| **PM-4** | `NFR.1`, `GUI.1`..`8` | Prima accettazione con il committente sulla release `0.1.0` (17/12/2026 – 22/12/2026): grafica e facilità d'uso (Documento 3, 12.3) | **Superata** |
| **PM-5** | `NFR.7` | Tentativo di apertura di `http://<IP-PC>:8642` da un secondo dispositivo nella stessa rete locale: connessione rifiutata, confermando l'ascolto solo su `127.0.0.1` *(già verificato anche in `MPlanApplicationTest`)* | **Superata** |
| **PM-6** | `NFR.3` | Apertura nel browser reale della scheda di un contatto con 5.000 attività salvate completata in `< 2 s` *(soglia verificata anche lato database/jOOQ in `JooqAttivitaRepositoryTest`)* | **Superata** |
| **PM-7** | `UC2–UC10`, `NFR.1` | Accettazione finale con il committente su tutti gli scenari principali dopo la manutenzione (Documento 3, 12.3) | **[DA COMPLETARE]** |

---

## 6. Tracciabilità requisito → test (`T-<ID>`)

La tabella conferma e completa la tracciabilità del Documento 3 (9.3) per tutti i requisiti della v1 (`FUN.14` non è realizzato nella v1; `FUT.1–FUT.11` sono evoluzioni future).

| Identificatore | Requisiti | Metodo effettivo | Classi di test / prove | Esito |
|---|---|---|---|---|
| `T-FUN.1`..`T-FUN.2` | Creazione e modifica contatto (clienti e cantieri, campi facoltativi, tipo) | Unità + Integrazione DB + UI | `ContattoServiceImplTest`, `ValidatoreContattoTest`, `JooqContattoRepositoryTest`, `FormContattoViewTest` | Superato |
| `T-FUN.3`, `T-FUN.3.1` | Rubrica ordinata e ricerca per nome, cognome, telefono, CF, P.IVA | Unità + Integrazione DB + UI | `ContattoServiceImplTest`, `JooqContattoRepositoryTest`, `HomeViewTest` | Superato |
| `T-FUN.4`..`T-FUN.5.1`, `T-FUN.7`..`T-FUN.8.1` | Creazione/modifica attività, lavori su più giorni, descrizione e note | Unità + Integrazione DB + UI | `AttivitaServiceImplTest`, `ValidatoreAttivitaTest`, `JooqAttivitaRepositoryTest`, `FormAttivitaViewTest` | Superato |
| `T-FUN.6`..`T-FUN.6.3` | Stati attività, transizioni ammesse/vietate, definitività `ANNULLATA` | Unità + UI | `RegoleStatoAttivitaTest`, `AttivitaServiceImplTest`, `BarraStatoAttivitaTest`, `FormAttivitaViewTest` | Superato |
| `T-FUN.9`, `T-FUN.9.2` | Storico cronologico e attività senza orario prima | Unità + UI | `OrdinamentoAttivitaTest`, `AttivitaServiceImplTest`, `SchedaContattoViewTest`, `ElencoAttivitaTest` | Superato |
| `T-FUN.9.1` | Storico posizionato in fondo all'apertura | Prova d'uso su browser | `PM-2` | Superato |
| `T-FUN.10`..`T-FUN.11` | Agenda (giorno/settimana/mese), frecce, salto a data, memoria vista/periodo | Unità + Integrazione DB + UI | `AgendaServiceImplTest`, `OrdinamentoAttivitaTest`, `JooqAttivitaRepositoryTest`, `VistaAgendaTest`, `NavigatoreTest`, `VistaSettimanaAgendaTest`, `VistaMeseAgendaTest`, `AgendaViewTest` | Superato |
| `T-FUN.12`..`T-FUN.12.2` | Annullamento con motivo, permanenza in storico/agenda, nessuna eliminazione fisica | Unità + Integrazione DB + UI | `AttivitaServiceImplTest`, `AgendaServiceImplTest`, `JooqAttivitaRepositoryTest`, `DialogoAnnullamentoTest`, `FormAttivitaViewTest` | Superato |
| `T-FUN.13` | Registro delle modifiche e degli annullamenti | Unità + Integrazione DB | `RegistroModificheTest`, `OsservabileAttivitaTest`, `JooqRegistroRepositoryTest`, `ConfigurazioneMPlanTest` | Superato |
| `T-FUN.14` | Notifica a fine giornata (Could) | — | Non realizzato nella v1 | Escluso v1 |
| `T-FUN.15`, `T-FUN.15.1` | Persistenza al riavvio e conservazione storica | Integrazione DB + Prova manuale | `PersistenzaFactoryEInizializzatoreSchemaTest`, `JooqAttivitaRepositoryTest`, `ConfigurazioneMPlanTest`, `PM-3` | Superato |
| `T-DAT.1`..`T-DAT.5` | Attributi, formati, lunghezze, stato, registro e gestione dati non validi | Unità + Integrazione DB + UI | Suite `mplan-api`, `ValidatoreContattoTest`, `ValidatoreAttivitaTest`, `ControlliTestoTest`, `VoceRegistroTest`, mapper DB, `LocalizzazioneDateTest`, `DialogoAnnullamentoTest`, `EditorTelefoniTest`, `SelettoreDataTest`, `SezioneDatiAttivitaTest`, `FormContattoViewTest`, `FormAttivitaViewTest`, `GestoreErroriUITest` | Superato |
| `T-GUI.1`..`T-GUI.8` | Schermate, navigazione, barra superiore, rubrica, form, scheda, agenda, responsive (`GUI.1.3`), azioni rapide (`GUI.4.4`), annullamento | Unità UI + Integrazione UI + Prova d'uso | Suite `mplan-ui-vaadin`, `PM-1`, `PM-2`, `PM-4` | Superato |
| `T-NFR.1`..`T-NFR.1.2` | Usabilità, creazione attività in ≤ 6 click, `UC6–UC8` in ≤ 2 minuti | Integrazione UI + Prova d'uso + Accettazione | `AgendaViewTest`, `PM-2`, `PM-4`, `PM-7` (**[DA COMPLETARE]**) | Parziale |
| `T-NFR.2` | Affidabilità, persistenza e rollback atomico | Unità + Integrazione DB + Prova manuale | `PersistenzaExceptionTest`, `ContattoServiceImplTest`, `AttivitaServiceImplTest`, `ContestoTransazioneTest`, `TraduttoreEccezioniTest`, `GestoreTransazioniJooqTest`, `JooqContattoRepositoryTest`, `ConfigurazioneMPlanTest`, `GestoreErroriUITest`, `VistaErroreE404Test`, `PM-3` | Superato |
| `T-NFR.3` | Efficienza `< 2 s` con 5.000 attività dello stesso contatto | Test efficienza DB + Prova browser | `JooqAttivitaRepositoryTest`, `PM-6` | Superato |
| `T-NFR.4`, `T-NFR.6` | Portabilità su Windows 11 e funzionamento offline | Integrazione + Prova installazione | `AperturaBrowserTest`, `PersistenzaFactoryEInizializzatoreSchemaTest`, `ConfigurazioneMPlanTest`, `PM-1` | Superato |
| `T-NFR.5` | Funzioni eseguibili senza GUI | Ispezione + Unità | Struttura moduli Maven (Documento 4, 2.4 e 3.7) e suite isolata `mplan-core` | Superato |
| `T-NFR.7` | Dati locali e ascolto solo su `127.0.0.1` | Unità + Ispezione + Prova rete | `MPlanApplicationTest`, ispezione `application.properties`, `PM-5` | Superato |
| `T-VIN.1`..`T-VIN.8` | Vincoli tecnici e organizzativi di progetto | Ispezione + CI | Repository GitHub, progetti Eclipse/Maven, StarUML, build CI | Superato |
