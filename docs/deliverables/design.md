# MPlan – Design

**Documento 4 – Design** (Modelling, Software Architecture, Software Design)
Corso di Ingegneria del Software, A.A. 2026/27

| Versione | Data | Modifiche |
|---|---|---|
| 0.1.0 | 01/11/2026 | Prima bozza della sezione Software Architecture |
| 0.2.0 | 02/11/2026 | Architettura a 5 moduli Maven con `mplan-api`; eccezioni e `ErroreValidazione` spostati in `mplan-api`; salvaguardia dei costruttori delle entità; corretta la regola su cosa blocca il compilatore; aggiunti appunti non definitivi per la stesura nelle sezioni 1 e 3 |
| 0.2.1 | 03/11/2026 | Riduzione dei contenuti |
| 0.2.2 | 04/11/2026 | Sezione 2: numerazione dei paragrafi e dei riferimenti alle decisioni, scenari Q2, Q4 e Q7 allineati alla specifica dei requisiti 0.3.3, struttura dei progetti Eclipse e Maven |
| 0.3.0 | 05/11/2026 | Rivisitazione dell'organizzazione del modulo Maven |
| 0.3.1 | 05/11/2026 | Un solo modulo Maven con cinque package: aggiornati D2, vista dei package e verifica delle dipendenze; corretta la risposta di Q4 |
| 0.3.2 | 06/11/2026 | Sezione 2: ritorno a cinque moduli Maven; database SQLite con accesso ai dati tramite jOOQ al posto di H2 con JDBC |
| 0.3.3 | 08/11/2026 | Sezione 2: schema SQL unico per generazione jOOQ e creazione al primo avvio; tipo dei componenti per modulo; architettura interna degli strati (2.5.1); corretto refuso in 2.3 |
| 0.3.4 | 12/11/2026 | Allineamento alla specifica dei requisiti 0.4.0 (storico senza filtro per periodo, agenda con scelta della data); Q5, Q6 e 2.6 corretti da H2 a SQLite; aggiornati gli appunti delle sezioni 1 e 3 |
| 0.3.5 | 14/11/2026 | Sezione 2: generazione degli identificativi e record `VoceAgenda` per l'agenda (D3); validatore come interfaccia, controllo del contatto di un'attività ed eccezioni per le operazioni non ammesse (D4); aggiornate la vista a moduli e la tracciabilità |
| 0.3.6 | 16/11/2026 | Sezione 2 allineata ai diagrammi di core e persistence: scenari Q2 e Q3, sostituibilità e installabilità sotto la portabilità come nella specifica (Q3, Q6), `PersistenzaFactory` (D2, 2.4), regole di stato (D3), regole di validazione solo nel core e costruttori delle entità limitati ai campi obbligatori, motivo dell'annullamento (D3, D4), `Clock` (D9), package radice e verifica delle dipendenze (2.4); tolti gli appunti delle sezioni 1 e 3 |
| 0.3.7 | 19/11/2026 | GUI web con Vaadin al posto di Swing: scheda D7, scenari Q2, Q3, Q6 e Q8, D2, D4 e D8; librerie (2.3), vista a moduli con `mplan-ui-vaadin` (2.4), componenti e connettori (2.5), deployment (2.6) e tracciabilità (2.7) aggiornati |
| 0.3.8 | 19/11/2026 | Contratto di `mplan-api` completato con il suo class diagram: entità come record di Java (D3), errori per campo dentro `ValidazioneException` (D4), interfaccia `ChiusuraApplicazione` per il comando `chiudi` della Home (D2, D7, 2.4) |
| 0.3.9 | 19/11/2026 | Class diagram di `mplan-app`: classi per l'avvio, la configurazione, la chiusura e l'apertura del browser (D2, D7, 2.4); percorso del database in `application.properties` (2.6) |
| 0.4.0 | 03/12/2026 | Sezione 1: diagramma di sequenza della creazione di un contatto azienda (1.1) |
| 0.5.0 | 04/12/2026 | Sezione 1: elenco dei diagrammi con la loro posizione, cartella delle immagini, diagramma di sequenza corretto (ritorni delle chiamate sincrone con il loro nome, azioni dell'utente asincrone, barre di attivazione, invariante su `nuovo`), suoi elementi, requisiti di UC2 e richiamo (`ref`) della navigazione (1.1), diagrammi di comunicazione (1.2) e di attività (1.3) da disegnare. Sezione 3: diagrammi delle classi e generazione del codice (3.1), organizzazione delle classi (3.2), design pattern (3.3), design della GUI con la decisione D10 e `SezioneFiscaleContatto` (3.2, 3.4), uso di Java (3.5), complessità ciclomatica (3.6), metriche previste (3.7); D7 e D10 rimandano a 3.4 |
| 0.5.1 | 04/12/2026 | Revisione e snellimento del documento: rimosse ridondanze, corretti scenari ADD (2.1), aggiunti principi di design (3.2) e Contesto/Forze nei pattern (3.3) |
| 0.5.2 | 04/12/2026 | Correzioni dopo la revisione: ripristinati la cronologia delle versioni, le schede D3, D4 e D10, le decisioni D8 e D9, la generazione del codice (3.1), il secondo calcolo della complessità (3.6) e le parti tolte dai pattern (3.3) e dall'uso di Java (3.5); NFR.7 sotto la funzionalità (sicurezza) come in ISO/IEC 9126, con un suo scenario (Q8) e l'usabilità in Q9 (2.1); esempio dello stile a strati (2.5). Diagramma di sequenza: `break` estesi a tutte le linee di vita, guardia `else`, nomi dei messaggi `get` e `info` e log come messaggio perso asincrono (1.1) |
| 0.6.0 | 05/12/2026 | Allineamento al codice (branch `85-modifica-contatti`) e alla specifica 0.5.0: agenda multi-vista (`AgendaView`, `VistaAgenda`, `VistaSettimanaAgenda`, `VistaMeseAgenda`, `AgendaService.attivitaDelPeriodo`), salvataggio congiunto di dati e stato (`AttivitaService.modifica` a 4 parametri, `BarraStatoAttivita`, `DialogoAnnullamento`), validazione telefoni `+39` / 6–15 cifre e C.F./P.IVA aziende, nuove classi di supporto in core e ui, layout responsive (`GUI.1.3`), azioni rapide scheda contatto (`GUI.4.4`) e tracciabilità aggiornata |
| 0.6.1 | 08/12/2026 | Snellimento e revisione PR #90: aggiornati i rimandi al Documento 3 (`sezione 4` e `9.3`), chiarita l'alternativa in D4, rimossi `NFR.8` (spostato in `FUT.11`) e i riferimenti scolastici in D7 e 3.3, completata la descrizione del pattern Observer (3.3) |
| 0.6.2 | 14/12/2026 | Sezione 1: diagramma di comunicazione dell'avvio di MPlan, composizione dei moduli e caricamento iniziale della Home (1.2, `Mplan-communication`, Figura 1.2) e aggiornamento della tabella dei diagrammi |
| 0.6.3 | 14/12/2026 | Riallineamento dei diagrammi delle classi in `docs/uml/mplan.mdj` al codice attuale (6 diagrammi, con `mplan-ui-vaadin` diviso in `mplan-ui-vaadin-componenti` e `mplan-ui-vaadin-schermate`), aggiornamento delle sezioni 1, 3.1 e 3.4, e rimozione della nota di lavoro `docs/noteCodice/differenze-class-diagram.md` |
| 0.6.4 | 18/12/2026 | Sezione 2.5: diagramma dei componenti di MPlan (strati, sottosistemi interni, porte, interfacce ball-and-socket, connettori di assemblaggio e delega, dipendenze `«use»`; `Mplan-component-diagram`, Figura 2.5) e aggiornamento dei riferimenti in sezione 1 e nello stato del documento |

> **Stato:** bozza. Le sezioni 1, 2 e 3 sono compilate. Mancano il diagramma di deployment, le immagini dei diagrammi delle classi (3.1), il grafo del flusso di controllo (3.6) e i valori delle metriche (3.7): si aggiungono quando il codice è definitivo.

---

## Indice

1. Modelling
2. Software Architecture
3. Software Design

---

## 1. Modelling

I diagrammi UML sono disegnati con StarUML v5 in un solo progetto, `docs/uml/mplan.mdj`, che contiene un modello per ogni tipo di diagramma (`Mplan-use-case-diagram`, `Mplan-fsm`, `Mplan-sequence`, `Mplan-communication`, `Mplan-activity`, `Mplan-package-diagram`, `Mplan-component-diagram`, `Mplan-class-diagram`). Le immagini sono esportate da StarUML nella cartella **`docs/uml/export/`**, con lo stesso nome del diagramma nel progetto. I diagrammi sono distribuiti nei documenti in cui servono; la tabella indica dove si trova ciascuno.

| Diagramma | Cosa mostra | Dove si trova |
|---|---|---|
| Casi d'uso | Casi d'uso di MPlan e loro relazioni | Documento 3, Figura 4.1 |
| Macchina a stati | Stati di un'attività | Documento 3, Figura 8.1 |
| Macchina a stati | Navigazione tra le schermate della GUI | Documento 3, Figura 8.2 |
| Sequenza | Creazione di un contatto azienda (UC2) | 1.1, Figura 1.1 |
| Sequenza | Gestione di una change request (processo di sviluppo) | Documento 2, Figura 3.1 |
| Comunicazione | Avvio di MPlan, composizione dei moduli e caricamento iniziale della Home | 1.2, Figura 1.2 |
| Attività | Gestione operativa della giornata dall'Agenda agli interventi (UC6, UC8–UC10) | 1.3, Figura 1.3 |
| Package | Moduli Maven e loro package | 2.4, Figura 2.4 |
| Componenti | Strati, sottosistemi interni, interfacce e connettori | 2.5, Figura 2.5 |
| Deployment | PC, JVM, browser e file del database | 2.6 |
| Classi | Sei diagrammi per i cinque moduli Maven (`mplan-ui-vaadin` in due viste: `componenti` e `schermate`) | 3.1 |

Il diagramma di deployment è ancora da disegnare: nel testo c'è uno spazio riservato. Le immagini dei diagrammi delle classi si aggiungono quando il codice è definitivo (3.1).

### 1.1 Creare un contatto azienda

![Diagramma di sequenza della creazione di un contatto azienda](../uml/export/mplan-sequence-contatto-azienda.jpg)

*Figura 1.1 – Creare un contatto azienda (UC2, diagramma di sequenza).* L'utente sceglie il tipo *azienda* (FUN.1.4): se codice fiscale e partita IVA sono già scritti e diversi restano separati, altrimenti usa un campo unico (primo `alt`). Al salvataggio il form chiama prima `valida()`, che verifica telefoni (`loop`) e codici fiscali (secondo `alt`); in caso di errore mostra i messaggi e si ferma (primo `break`, DAT.5). Altrimenti chiama `crea()`, che rivalida (lanciando `ValidazioneException` nel secondo `break`, D4) e salva contatto e telefoni in transazione (`critical`, D5), copiando l'unico codice compilato nell'altro campo (`opt`, invariante `{codiceFiscale = partitaIva}`). La scrittura nel log è un messaggio perso asincrono; il ritorno finale richiama `indietro()` del `Navigatore` (`ref`, 3.4).

Le linee di vita di servizio, transazioni e repository usano le interfacce (`ContattoService`, `GestoreTransazioni`, `ContattoRepository`), implementate da `ContattoServiceImpl`, `GestoreTransazioniJooq` e `JooqContattoRepository`. Il diagramma impiega attore, barre di attivazione, messaggi sincroni con ritorni (valore o effetto), asincroni (azioni utente e avviso), di creazione (`nuovo`) e persi (log), frammenti `alt`, `loop`, `break`, `opt`, `critical`, invariante di stato e `ref`, coprendo i requisiti di UC2 (FUN.1.2, FUN.1.4, FUN.15, DAT.1.4–1.7, DAT.5; collegamento requisito → caso d'uso, Documento 3, sezione 4).

### 1.2 Avvio di MPlan e composizione dei moduli

![Diagramma di comunicazione dell'avvio di MPlan](../uml/export/mplan-communication-avvio.jpg)

*Figura 1.2 – Avvio di MPlan, composizione dei moduli e caricamento iniziale della Home (diagramma di comunicazione).* Si usa il diagramma di comunicazione (non quello di temporizzazione, mancando vincoli in tempo reale, D1) per mostrare le collaborazioni tra le classi interne dei quattro moduli (`mplan-app`, `mplan-persistence`, `mplan-core`, `mplan-ui-vaadin`) dall'avvio autonomo fino alla prima apertura della Rubrica (`NFR.4`, `NFR.6`, `D2`): controllo della porta locale su `127.0.0.1` (`NFR.7`, `Q8`), ramo di secondo avvio (`[occupata]`) oppure avvio completo (`[!occupata]`) con inizializzazione dello schema SQLite (`D6`, `Q6`), creazione di repository, transazioni e servizi (`P4`, `P2`, `D5`), collegamento dell'osservatore (`P1`, `FUN.13`), apertura del browser (`D7`) e instradamento tramite `: Router` di Vaadin verso `HomeView`, che carica i contatti (`FUN.3`, `GUI.2`), e `LayoutPrincipale`.

Il diagramma impiega attore, oggetti `NomeOggetto:NomeClasse`, link multi-messaggio, autocollegamento, numerazione decimale gerarchica, guardie mutualmente esclusive, iterazione `*[...]`, valore di ritorno inline, messaggi `«create»` e nota UML sulle semplificazioni adottate (senza frecce di risposta, come previsto dalla notazione).

### 1.3 Gestione operativa della giornata

![Diagramma di attività della gestione operativa della giornata](../uml/export/mplan-activity-giornata.jpg)

*Figura 1.3 – Gestione operativa della giornata (UC6, UC8, UC9 e UC10, diagramma di attività).* A inizio giornata l'utente apre l'agenda, che legge e mostra le attività del periodo nella vista scelta. Da qui può cambiare vista o data, chiudere la giornata oppure aprire un'attività; con una data non valida resta sulla vista che stava guardando. Quando apre un'attività l'interfaccia ne controlla lo stato: se è annullata la mostra solo in lettura, altrimenti apre il form. Nel form l'utente modifica i dati e, se l'attività è *da fare* o *parziale*, può scegliere un nuovo stato, in qualsiasi ordine e quante volte vuole; se sceglie *annullata* deve scrivere un motivo valido oppure tornare indietro. Dopo Salva il core valida i dati: con errori si torna al form, altrimenti salva l'attività e, nella stessa transazione, registra la modifica nel registro delle modifiche se dati o stato sono cambiati (`RegistroModifiche`, pattern Observer, 3.3); poi l'interfaccia mostra la notifica. Se l'utente esce dal form a metà, le modifiche vengono scartate. Tornando all'agenda, dopo il salvataggio, l'uscita o la sola lettura, le attività vengono rilette.

Le partizioni separano utente, interfaccia e core con la persistenza. Il diagramma usa nodo iniziale e finale, un evento temporale, decisioni e fusioni (anche per i cicli), nodi oggetto, una regione interrompibile con l'evento di uscita e il connettore C per tornare al form dopo un errore.

---

## 2. Software Architecture

Questa sezione descrive la struttura su larga scala di MPlan e le decisioni che l'hanno determinata, in tre viste: moduli, componenti e connettori, allocazione.

### 2.1 Qualità e scenari

Le qualità seguono ISO/IEC 9126 e sono elencate in ordine di priorità. Secondo il metodo ADD (van Vliet, 11.2), gli scenari sono formulati a partire dai requisiti come input per le decisioni architetturali, ciascuno con il proprio criterio di verifica.

| ID | Caratteristica (ISO 9126) | Requisiti | Scenario (Stimolo e Contesto) | Risposta attesa (Criterio di verifica) |
|---|---|---|---|---|
| **Q1** | **Manutenibilità** *(Testabilità)* | NFR.5, VIN.5 | Esecuzione automatica dei test sui casi d'uso UC2–UC10 durante la build. | Le funzioni su contatti, attività e agenda sono eseguibili e verificabili in isolamento, senza avviare l'interfaccia grafica né dipendere da disco o dall'orologio di sistema. |
| **Q2** | **Manutenibilità** *(Modificabilità)* | NFR.5, VIN.1 | Modifica di un vincolo di validazione (DAT.5) oppure estensione dell'interfaccia utente. | La modifica rimane confinata al solo modulo interessato (logica applicativa per la validazione, presentazione per l'interfaccia), senza impatti sugli altri moduli. |
| **Q3** | **Portabilità** *(Sostituibilità)* | NFR.5, VIN.3 | Sostituzione del motore di database embedded. | La sostituzione richiede solo un nuovo modulo di persistenza conforme ai contratti interni, lasciando invariati logica applicativa e interfaccia utente. |
| **Q4** | **Affidabilità** | NFR.2, FUN.15, DAT.5 | Chiusura forzata del programma subito dopo un salvataggio, oppure errore durante un'operazione di scrittura. | Alla riapertura tutte le attività salvate sono presenti (0 dati persi); un'operazione interrotta da un errore non lascia dati parziali (rollback atomico). |
| **Q5** | **Efficienza** | NFR.3 | Apertura di una scheda contatto con uno storico di almeno 5.000 attività. | Tempo di risposta inferiore a 2,0 secondi su macchina di riferimento Windows 11 con archivio locale. |
| **Q6** | **Portabilità** *(Installabilità)* | NFR.4, NFR.6, VIN.3 | Installazione e primo avvio su un PC Windows 11 con la sola JVM Java 27 e il browser di sistema, senza servizi esterni né connessione a Internet. | L'applicazione si avvia in autonomia, inizializza automaticamente l'archivio dati locale ed esegue i casi d'uso UC2–UC10 offline. |
| **Q7** | **Funzionalità** | FUN.12.2, FUN.15.1, DAT.3.1 | Un utente richiede l'annullamento di un'attività già registrata. | L'attività non viene eliminata ma resta nello storico con stato `ANNULLATA` e motivo obbligatorio. |
| **Q8** | **Funzionalità** *(Sicurezza)* | NFR.7 | Da un altro computer della stessa rete si prova ad aprire l'applicazione. | L'interfaccia non si apre: nessun dato lascia il PC e nessuna connessione da altri computer viene accettata. |
| **Q9** | **Qualità in uso** | NFR.1, NFR.1.1, NFR.1.2 | L'utente compila una nuova attività (UC7) commettendo errori di digitazione. | Il sistema segnala ogni errore accanto al campo sbagliato e l'utente lo corregge senza perdere i dati già inseriti. |

### 2.2 Decisioni architetturali

**D1 – Architettura a strati con inversione delle dipendenze**

| Elemento | Descrizione |
|---|---|
| Problema | Strutturare il sistema in modo che sia modificabile e testabile senza GUI (Q1, Q2) |
| Decisione | Un unico programma eseguibile con tre strati: presentazione, logica applicativa (core), persistenza. La presentazione dipende solo dal contratto pubblico (`mplan-api`), che il core implementa; la persistenza implementa le interfacce dei repository definite nel core |
| Stato | Approvato |
| Presupposti | Un solo PC, un solo utente alla volta, nessun requisito in tempo reale (A1) |
| Alternative | Microservizi; monolite con accesso diretto ai dati dalla GUI |
| Motivazione | La separazione in strati rende il core testabile da solo e aumenta la manutenibilità |
| Implicazioni | Ogni azione dell'utente attraversa tutti gli strati, con un piccolo costo prestazionale irrilevante per NFR.3 |

**D2 – Contratto pubblico in `mplan-api` e cinque moduli Maven**

| Elemento | Descrizione |
|---|---|
| Problema | Impedire che core, GUI e persistenza si accoppino e che la GUI raggiunga i dati senza passare dai servizi (Q1, Q2, Q3) |
| Decisione | Il sistema è diviso in cinque moduli Maven: `mplan-api` (contratto pubblico: servizi, entità, input ed eccezioni), `mplan-core` (logica e interfacce repository), `mplan-persistence`, `mplan-ui-vaadin` e `mplan-app`. Tra i moduli del progetto, `mplan-ui-vaadin` dipende **solo** da `mplan-api` e `mplan-core` non dipende dalla persistenza; le dipendenze sono verificate dal compilatore |
| Stato | Approvato |
| Presupposti | Il team sa usare Maven con più moduli |
| Alternative | Un solo modulo Maven con cinque package, con le dipendenze verificate da un controllo automatico; quattro moduli, con la GUI che dipende da `mplan-core` |
| Motivazione | Con `mplan-api` il compilatore impedisce alla GUI di accedere al database o ai repository: può usare solo i servizi, che si possono anche sostituire nei test della GUI |
| Implicazioni | Maggiore configurazione Maven. Tutto ciò che la GUI deve usare o intercettare deve risiedere in `mplan-api`. Creazione e collegamento degli oggetti sono centralizzati nel solo modulo `mplan-app`; `mplan-api`, `mplan-core` e `mplan-persistence` restano indipendenti da Spring |

**D3 – Entità immutabili e dati di input separati**

| Elemento | Descrizione |
|---|---|
| Problema | Impedire che la GUI modifichi lo stato di contatti e attività aggirando le regole (FUN.6.2, FUN.6.3, FUN.12.2) |
| Decisione | Il core restituisce alla GUI entità **immutabili** (`Contatto`, `Attivita` come record Java in `mplan-api`, P3), il cui costruttore controlla solo i `null` dei campi obbligatori (`Objects.requireNonNull` → `NullPointerException`). La GUI invia i dati modificabili in `DatiContatto` e `DatiAttivita`; ogni modifica passa dai servizi. Per l'agenda il core restituisce `VoceAgenda` tramite `AgendaService.attivitaDelPeriodo(da, a)` (GUI.7.1) |
| Stato | Approvato |
| Presupposti | Gli oggetti sono piccoli e la loro copia non pesa su NFR.3 |
| Alternative | Entità modificabili con setter; DTO che duplicano le entità |
| Motivazione | Separa input potenzialmente errati da entità valide; i controlli `null` rispecchiano i `NOT NULL` dello schema senza bloccare la lettura se cambiano regole di validazione (D4, Q2); le transizioni di stato restano centralizzate in `RegoleStatoAttivita` |
| Implicazioni | Gli ID sono assegnati dal servizio con `UUID.randomUUID()` alla creazione (non serve un generatore iniettabile come `Clock`, D9); l'unicità è garantita dalla chiave primaria |

**D4 – Validazione e gestione degli errori**

| Elemento | Descrizione |
|---|---|
| Problema | Applicare DAT.5 in un solo punto e gestire i guasti della persistenza senza coinvolgere il core in JDBC (Q2, Q4) |
| Decisione | La validazione vive nel core tramite `Validatore<T>` (con `valida()` esposto in `mplan-api` per restituire `ErroreValidazione` per campo): `ValidatoreContatto` verifica lunghezze, telefoni (`+` iniziale e 6–15 cifre, spazi ignorati nei duplicati) e coerenza C.F./P.IVA per aziende. Dati o motivi di annullamento non validi in `crea`, `modifica` o `annulla` lanciano `ValidazioneException` (DAT.3.1, DAT.5); il core verifica anche l'esistenza del contatto (DAT.2.6, testabile in memoria senza DB). Nella GUI restano solo il parsing sintattico `String → LocalDate/LocalTime` (`SelettoreData`, `LocalizzazioneDate`, necessario perché `DatiAttivita` è tipizzato) e un controllo anticipato del motivo in `DialogoAnnullamento`, fermo restando che il core è l'unico garante al salvataggio. Operazioni non ammesse (id inesistente, transizioni vietate, FUN.6.2–6.3) lanciano `IllegalArgumentException` o `IllegalStateException`; i guasti DB sono incapsulati in `PersistenzaException` (tutti definiti in `mplan-api`) |
| Stato | Approvato |
| Presupposti | I dati sono piccoli e la validazione è veloce |
| Alternative | Validazione completa anche nella GUI; eccezioni controllate; codici di errore |
| Motivazione | Un errore di validazione è un evento normale che la GUI sa mostrare, quindi è un risultato. Un guasto del database non è gestibile dal chiamante: serve solo annullare, avvisare e registrare, in un unico punto. Le eccezioni controllate legherebbero il JDBC al core |
| Implicazioni | Il compilatore non segnala gli errori non gestiti: si compensa con un solo gestore degli errori nella GUI (il gestore degli errori di Vaadin, D7), con i test dei guasti e con la transazione che in caso di errore esegue sempre il rollback. La GUI può mostrare gli errori durante la digitazione chiamando `valida()` |

**Altre decisioni**

| ID | Decisione | Motivazione breve |
|---|---|---|
| D5 | Transazioni come astrazione nel core, con implementazione nella persistenza (jOOQ e JDBC) | Atomicità senza che il core conosca `Connection` (Q4) |
| D6 | Accesso ai dati con jOOQ sopra il driver JDBC di SQLite, dietro l'interfaccia repository. Lo schema è descritto in un unico file `schema.sql` in `mplan-persistence`: Maven lo usa per generare le classi jOOQ (senza database acceso) e l'applicazione lo esegue al primo avvio per creare le tabelle | La logica non scrive SQL: le query sono codice Java con controllo dei tipi e le classi generate restano solo in `mplan-persistence`; una sola descrizione dello schema evita disallineamenti (Q6); JPA richiederebbe più studio e annotazioni |
| D7 | GUI web con Vaadin, usata dal browser dello stesso PC (scheda sotto la tabella) | Tutta la GUI in Java, nessun servizio da installare e la stessa interfaccia per cellulare e più dispositivi (FUT.1, FUT.2) |
| D8 | Test di unità sul core (repository in memoria) e test di integrazione su persistence (SQLite in memoria); collaudo manuale per la GUI | Verifica di logica e query SQL (Q1, Q3). La GUI contiene solo presentazione e si collauda con le prove d'uso della specifica (9.3); se resta tempo si aggiungono test JUnit delle schermate con i test di Vaadin senza browser |
| D9 | Orologio iniettabile (`Clock`) nei costruttori delle classi del core che usano la data (servizi delle attività e dell'agenda, registro delle modifiche) | Rende i test su date e agenda deterministici e indipendenti dall'ora del PC (Q1) |
| D10 | Pattern interno alla GUI: una classe per schermata, che fa da vista e da controllore; descritto nel Software Design (3.4) | Non è una decisione architetturale |

**D7 – GUI web con Vaadin**

| Elemento | Descrizione |
|---|---|
| Problema | Scegliere la tecnologia della GUI rispettando i vincoli tecnici di progetto (VIN.1, VIN.3, NFR.6) senza precludere l'uso futuro da cellulare e più dispositivi (FUT.1, FUT.2) |
| Decisione | La GUI è un'applicazione web scritta in Java con Vaadin (Flow) in `mplan-ui-vaadin`. `mplan-app` avvia con Spring Boot un server web interno, in ascolto solo su `127.0.0.1`, utilizzato dal browser dello stesso PC |
| Stato | Approvato; sostituisce la scelta iniziale di Swing |
| Presupposti | Sul PC c'è un browser aggiornato (A2); un solo utente alla volta (A1) |
| Alternative | Swing (GUI desktop da riscrivere per FUT.1 e FUT.2); JSP o servlet Jakarta EE (richiedono HTML e JavaScript per le parti dinamiche) |
| Motivazione | Schermate e presentazione restano interamente in Java (VIN.1) e il server interno evita servizi esterni da installare (NFR.6, VIN.3). Il tema Aura integrato con `tema.css` (palette neutra chiara, font `Geist` e `Geist Mono` locali e logo `icona.png`) realizza il layout responsive (`GUI.1.3`). Per FUT.1 e FUT.2 basterà esporre il server in rete e aggiungere l'accesso (FUT.3) senza riscrivere la GUI |
| Implicazioni | Il server accetta connessioni solo dallo stesso PC (NFR.7, Q8). `MPlanApplication` avvia il server e `ConfigurazioneMPlan` collega gli oggetti (D2) leggendo `application.properties`; il frontend Vaadin è compilato nella build Maven (basta la JVM, Q6). `AperturaBrowser` apre il browser all'avvio; `ChiusuraApplicazione` / `ChiusuraApplicazioneImpl` gestiscono la chiusura dal pulsante della barra superiore (D10, 3.4) |

### 2.3 Librerie esterne (VIN.4)

| Libreria | Uso |
|---|---|
| SQLite (driver JDBC) | Database relazionale embedded, in un file locale (VIN.3) |
| jOOQ | Accesso ai dati da codice Java, con generazione delle classi dallo schema (D6) |
| jooq-meta-extensions | Solo in fase di build: permette a jOOQ di leggere `schema.sql` per generare le classi (D6) |
| log4j2 | Registrazione delle operazioni e degli errori nel file di log; con Spring Boot tramite `spring-boot-starter-log4j2` (D7) |
| Vaadin (Flow) | GUI web scritta in Java (D7) |
| Spring Boot | Avvio del programma con il server web interno e creazione e collegamento degli oggetti (D2, D7) |
| JUnit 5 | Test di unità (VIN.5) |

Le versioni sono fissate nel `pom.xml` padre in `code/`; Vaadin e Spring Boot sono nelle versioni compatibili con Java 27.

### 2.4 Vista a moduli

Punto di vista: **scomposizione e strati** (Tabella 11.3). Interessa a sviluppatori e manutentori.

| Modulo Maven | Package radice | Contenuto | Tipo | Dipende da |
|---|---|---|---|---|
| `mplan-api` | `it.mpelettrica.mplan.api` | Contratto pubblico: interfacce dei servizi e di chiusura, entità immutabili, oggetti di input, errori ed eccezioni | gestore | nessun modulo |
| `mplan-core` | `it.mpelettrica.mplan.core` | Implementazione dei servizi, regole di dominio, validazione, registro modifiche e interfacce dei repository e delle transazioni | computazionale | `mplan-api` |
| `mplan-persistence` | `it.mpelettrica.mplan.persistence` | Implementazione di repository e transazioni con jOOQ/SQLite, `schema.sql`, inizializzazione schema e factory di persistenza | memoria | `mplan-core`, `mplan-api` |
| `mplan-ui-vaadin` | `it.mpelettrica.mplan.ui` | Schermate Vaadin, componenti riutilizzabili, navigazione e gestione errori della GUI | controllore | `mplan-api` |
| `mplan-app` | `it.mpelettrica.mplan.app` | Avvio con Spring Boot, composizione e collegamento degli oggetti, apertura del browser e configurazione applicativa | controllore | tutti i moduli |

Ogni modulo è un progetto Maven ed Eclipse (con `.project` e `src/test/java` separato) sotto `code/`, aggregati da un POM padre senza `.project` nella radice del repository (VIN.2, VIN.8).

**Regole di dipendenza:** `mplan-ui-vaadin` → `mplan-api` ← `mplan-core` ← `mplan-persistence`; `mplan-app` → tutti. Il compilatore impedisce alla GUI di accedere al database o al core e impedisce al core di importare jOOQ, SQLite, Vaadin o Spring; che `java.sql` resti confinato in `mplan-persistence` si verifica con la revisione del codice.

![Diagramma dei package di MPlan](../uml/export/mplan-package-diagram.jpg)

*Figura 2.4 – Package di MPlan e loro dipendenze (diagramma dei package).* Ogni modulo Maven è rappresentato dal suo package radice dentro `it.mpelettrica.mplan`: `ui`, `core` e `persistence` contengono i loro sottopackage, mentre `api` e `app` non ne hanno. Le frecce sono dipendenze «import»: tra moduli collegano i package radice, dentro un modulo collegano i sottopackage. Il diagramma conferma le regole di dipendenza: `ui` usa solo `api`, `core` usa solo `api`, `persistence` usa `core` e `api`, `app` usa `core`, `persistence` e `api`, e `api` non dipende da nessun package del progetto. `persistence.jooq` contiene il codice generato da jOOQ a partire da `schema.sql`. Le dipendenze sono state verificate sul codice compilato con STAN (grafo *Composition*, analisi di `src/main/java` dei cinque moduli): non ci sono cicli tra package.

### 2.5 Vista componenti e connettori: stile a strati

Punto di vista: **componenti e connettori** (Tabella 11.4), descritto con lo schema degli stili della sezione 11.4. Interessa a sviluppatori e manutentori.

| Voce | Descrizione |
|---|---|
| **Stile** | A strati (*layered*), con visibilità limitata e inversione delle dipendenze: a runtime ogni strato chiama quello immediatamente inferiore tramite interfacce; in compilazione le dipendenze puntano verso `mplan-api` e `mplan-core` |
| **Problema** | Le funzioni si possono organizzare gerarchicamente in presentazione, logica e dati, con un solo verso di chiamata |
| **Contesto** | Applicazione in un solo processo sul PC, con un server web interno usato dal browser dello stesso PC; un solo utente alla volta (A1) |
| **Modello di sistema** | Il sistema è una gerarchia di tre strati. La GUI vede solo il contratto pubblico (`mplan-api`), implementato dal core; la persistenza non è chiamata dalla GUI e implementa interfacce definite nel core |
| **Componenti** | *Presentazione*: schermate Vaadin eseguite nel server e mostrate dal browser, di tipo *controllore*. *Logica*: servizi di dominio, regole di stato e validazione, di tipo *computazionale*. *Persistenza*: repository con jOOQ e database SQLite, di tipo *memoria* |
| **Connettori** | Richieste HTTP locali tra browser e server gestite da Vaadin; chiamata di procedura tra presentazione e servizi (`mplan-api`) e tra servizi e repository (`mplan-core`); accesso ai dati con jOOQ/JDBC verso SQLite |
| **Struttura di controllo** | Ogni azione dell'utente nel browser diventa una richiesta al server, eseguita in modo sincrono attraverso schermate, servizi e repository; Vaadin serializza le richieste della sessione |
| **Varianti** | Visibilità limitata al solo strato adiacente, con persistenza dipendente dal core per inversione delle dipendenze |
| **Esempi** | Modello a sette strati ISO OSI (libro, 11.4) |

![Diagramma dei componenti di MPlan](../uml/export/mplan-component-diagram.jpg)

*Figura 2.5 – Architettura a strati, interfacce e connettori di MPlan (diagramma dei componenti).* Il diagramma rappresenta la vista a runtime dei quattro moduli attivi (`mplan-ui-vaadin`, `mplan-core`, `mplan-persistence` e `mplan-app`) insieme ai due componenti di confine (`Browser` e `Database SQLite`), disposti secondo lo stile a strati. Il modulo `mplan-api` non compare come rettangolo separato perché a runtime vive nei contratti pubblici esposti e richiesti tramite notazione *ball-and-socket*: `ContattoService`, `AttivitaService` e `AgendaService` (forniti da `mplan-core` secondo il pattern Façade, P2) e `ChiusuraApplicazione` (fornito da `mplan-app`, `ChiusuraApplicazioneImpl`), insieme ai record immutabili e alle eccezioni condivise (D2, D3, D4). Analogamente, l'inversione delle dipendenze (D1, D5) è resa visibile dalle interfacce di `core.repository` (`GestoreTransazioni`, `ContattoRepository`, `AttivitaRepository`, `RegistroRepository`), richieste da `mplan-core` (socket) e fornite da `mplan-persistence` (lollipop). All'esterno, il `Browser` richiede il connettore `HTTP (127.0.0.1)` esposto sullo strato di presentazione (`mplan-ui-vaadin` fornisce le pagine e le viste Vaadin servite al browser, mentre il server web interno Spring Boot con `vaadin-spring-boot-starter` e `server.address=127.0.0.1` è avviato e configurato da `mplan-app`, D7, NFR.7: la porta HTTP resta su `mplan-ui-vaadin` per preservare la lettura a strati mantenendo `mplan-app` separato come *composition root*), mentre `mplan-persistence` accede a `Database SQLite` tramite `JDBC / SQL` (D6).

I tre moduli di strato sono scomposti internamente per ruoli, collegando le **porte** esterne ai sotto-componenti tramite **connettori di delega** (*delegation connector*): in `mplan-ui-vaadin`, la porta `httpServer` delega sia a `Schermate` (viste `@Route` che ricevono le richieste HTTP) sia a `InfrastrutturaUI` (cornice `LayoutPrincipale`, gestione errori e porta `chiusura`); `Schermate` consuma i tre servizi e usa (`«use»`) sia `InfrastrutturaUI` (`layout = LayoutPrincipale.class`) sia `ComponentiENavigazione` (usato anche da `InfrastrutturaUI`). In `mplan-core`, `ServiziApplicativi` realizza i tre servizi, si collega internamente con **connettori di assemblaggio** (*assembly connector*) a `RegoleDominio` (`Validatore<T>`) e a `RegistroModifiche` (`OsservatoreAttivita`, pattern Observer, P1) e usa direttamente `RegoleDominio` (`«use»`, per `RegoleStatoAttivita` e `OrdinamentoAttivita`); `RegistroModifiche` delega verso `RegistroRepository` e usa `RegoleDominio` (`«use»`, per `VoceRegistro` e `TipoModifica`). In `mplan-persistence`, `PersistenzaFactory` (P4) crea e configura la connessione JDBC a SQLite (`SQLiteDataSource` e `DataSourceConnectionProvider`) e costruisce `InfrastrutturaDB` e `RepositoryJooq`; `InfrastrutturaDB` realizza `GestoreTransazioni` e gestisce transazioni e inizializzazione dello schema sul canale aperto dalla factory (per questo la porta `jdbcClient` delega sia a `PersistenzaFactory` sia a `InfrastrutturaDB`); `RepositoryJooq` realizza i tre repository usando `InfrastrutturaDB` e `MappingJooq`. Infine `mplan-app` agisce da *composition root* e host applicativo (`MPlanApplication`, `ConfigurazioneMPlan`, `AperturaBrowser`), collegato agli altri moduli e al `Browser` mediante dipendenze `«use»`. Il diagramma impiega componenti (`«component»`, semplici e composti), porte, interfacce fornite (lollipop) e richieste (socket) in notazione *ball-and-socket*, connettori di assemblaggio, connettori di delega e dipendenze d'uso (`«use»`).

### 2.6 Vista di allocazione: deployment

Punto di vista: **distribuzione** (Tabella 11.5). Interessa a sviluppatori e committente per **installabilità**, **sicurezza dei dati**, che restano sul PC, e **prestazioni** (IEEE 1471).

| Elemento | Descrizione |
|---|---|
| Nodo | Un PC con Windows 11 e un browser aggiornato (A1, A2) |
| Processo | Una sola JVM (Java 27) che esegue l'artefatto applicativo Spring Boot (che integra i cinque moduli Maven) con il server web interno (D7) |
| Browser | Il browser del PC mostra le schermate e comunica con la JVM all'indirizzo locale |
| Dati | File del database SQLite nella cartella `MPlan` dell'utente, configurato in `application.properties` senza percorsi assoluti nel codice (VIN.2) |
| Log | File di log nella cartella dell'applicazione, scritto da log4j2 |
| Comunicazioni | Solo tra browser e JVM sullo stesso PC su `127.0.0.1`; nessuna connessione verso altri host o verso Internet (NFR.6, NFR.7) |

*[Spazio riservato: diagramma di deployment, StarUML]*

### 2.7 Tracciabilità requisiti → architettura

| Requisito | Elemento architetturale |
|---|---|
| NFR.5, VIN.5 | D1, D2, D8, D9; Q1, Q2, Q3 |
| NFR.2, FUN.15 | D4, D5, D6; Q4 |
| NFR.3 | D6; Q5 |
| NFR.4, NFR.6, NFR.7, VIN.3 | D7; vista di allocazione (2.6); SQLite; Q6, Q8 |
| DAT.5, DAT.2.6, NFR.1 | D4; Q9 |
| FUN.6.2, FUN.6.3, FUN.12.2, GUI.7.1 | D3; Q7 |
| VIN.1, VIN.2 | D2, D7; vista a moduli (2.4) |
| GUI.1.3, GUI.4.4 | D7, D10; Design della GUI (3.4) |
| FUT.1, FUT.2, FUT.5–FUT.11 | D1, D2, D7 |
| VIN.4 | Librerie esterne (2.3) |

---

## 3. Software Design

Questa sezione descrive il design delle classi dentro i moduli della sezione 2: i diagrammi delle classi e la generazione del codice, l'organizzazione e i principi progettuali, i design pattern, la struttura della GUI, l'uso di Java, il calcolo della complessità ciclomatica e le metriche del codice.

### 3.1 Diagrammi delle classi e generazione del codice

Il modello `Mplan-class-diagram` in StarUML contiene sei diagrammi delle classi (uno per ciascuno dei moduli `mplan-api`, `mplan-core`, `mplan-persistence`, `mplan-app` e due per `mplan-ui-vaadin`: `mplan-ui-vaadin-componenti` e `mplan-ui-vaadin-schermate`) con package, tipi, record (`«record»`) e relazioni. La divisione della vista grafica della GUI in due diagrammi separa il package `ui.componenti` da `ui.schermate`, `ui.infrastruttura` e `ui.navigazione`, riducendo la densità delle immagini e mantenendo dipendenze strettamente unidirezionali, senza modificare la gerarchia dei package nel modello per la generazione del codice. Da questi diagrammi è stata generata la prima versione del codice con Javazzar (26/11/2026, branch `79-generazione-codice-javazar`), poi completata a mano (corpi dei metodi, import espliciti, Javadoc, campi `final`, annotazioni Spring, conversione dei `record`, rimozione dei getter/setter privati generati).

I diagrammi delle classi in `docs/uml/mplan.mdj` sono riallineati allo stato attuale del codice sorgente (le classi jOOQ generate da `schema.sql` restano segnaposto). Per semplicità, nei diagrammi delle classi si è scelto di non riportare i metodi getter e setter standard (come quelli di `DatiContatto` e `DatiAttivita`), in quanto vengono generati automaticamente da Eclipse. Per mantenere i diagrammi leggibili a livello di design, i metodi privati non sono riportati nei moduli non grafici (dove il comportamento è già espresso dalle firme pubbliche e package-private) e compaiono solo in `mplan-ui-vaadin`, limitatamente a quelli che rappresentano azioni utente, gestione di eventi o aggiornamenti significativi dello stato della vista (escludendo gli helper puramente implementativi); allo stesso modo, non sono riportate le costanti private di supporto (come `LOGGER`).

*[Spazio riservato: sei diagrammi delle classi (`mplan-api-full.jpg`, `mplan-core-full.jpg`, `mplan-persistence-full.jpg`, `mplan-app-full.jpg`, `mplan-ui-vaadin-componenti-full.jpg`, `mplan-ui-vaadin-schermate-full.jpg`), esportati da StarUML in `docs/uml/export/`.]*

### 3.2 Organizzazione delle classi e principi di progettazione

| Package | Classi principali | Responsabilità |
|---|---|---|
| `api` | `ContattoService`, `AttivitaService`, `AgendaService`; `Contatto`, `Attivita`, `VoceAgenda`, `ErroreValidazione` (record); `DatiContatto`, `DatiAttivita`; `StatoAttivita`, `TipoContatto`; `ValidazioneException`, `PersistenzaException`; `ChiusuraApplicazione` | Contratto tra la GUI e il resto del programma (D2, D3, D4) |
| `core.dominio` | `Validatore<T>`, `ValidatoreContatto`, `ValidatoreAttivita`, `RegoleStatoAttivita`, `OrdinamentoAttivita`, `VoceRegistro`, `TipoModifica`, `ControlliTesto` *(package-private)* | Regole di validazione (DAT.5), controlli condivisi sui testi, transizioni di stato (FUN.6.3), ordine di storico e agenda, voci del registro delle modifiche |
| `core.repository` | `ContattoRepository`, `AttivitaRepository`, `RegistroRepository`, `GestoreTransazioni` | Interfacce verso la persistenza (D1, D5) |
| `core.servizi` | `ContattoServiceImpl`, `AttivitaServiceImpl`, `AgendaServiceImpl`, `OsservabileAttivita`, `OsservatoreAttivita`, `RegistroModifiche`, `Testi` *(package-private)* | Casi d'uso: validano i dati, aprono la transazione, usano i repository e avvisano il registro |
| `persistence` | `PersistenzaFactory` | Punto d'ingresso del modulo: configura SQLite e jOOQ, crea lo schema, le transazioni e i repository |
| `persistence.infrastruttura` | `GestoreTransazioniJooq`, `ContestoTransazione`, `InizializzatoreSchema`, `TraduttoreEccezioni` | Transazioni, creazione delle tabelle, traduzione degli errori in `PersistenzaException` |
| `persistence.mapping`, `persistence.repository` | `ContattoMapper`, `AttivitaMapper`, `VoceRegistroMapper`; `JooqContattoRepository`, `JooqAttivitaRepository`, `JooqRegistroRepository` | Conversione tra righe delle tabelle e record; query con jOOQ |
| `ui.schermate` | Una classe per schermata (`HomeView`, `SchedaContattoView`, `FormContattoView`, `FormAttivitaView`, `AgendaView`), `SezioneFiscaleContatto` e `SupportoForm` *(package-private)* | Schermate e loro eventi (3.4) |
| `ui.componenti` | `ElencoAttivita`, `EditorTelefoni`, `BarraStatoAttivita`, `DialogoAnnullamento`, `SelettoreData`, `VistaSettimanaAgenda`, `VistaMeseAgenda`, `LocalizzazioneDate`, `IconeMPlan`, `ElementoAttivabile` e `SupportoAttivita` *(package-private)* | Parti riutilizzabili, viste agenda e utilità grafiche usate da più schermate |
| `ui.navigazione` | `Navigatore`, `VistaAgenda` | Passaggio da una schermata all'altra, ritorno a quella di provenienza (GUI.1.1) e viste dell'agenda |
| `ui.infrastruttura` | `LayoutPrincipale`, `GestoreErroriUI`, `VistaErrore`, `VistaPaginaNonTrovata` | Cornice con barra superiore e gestione centralizzata degli errori (D4) |
| `app` | `MPlanApplication`, `ConfigurazioneMPlan`, `ChiusuraApplicazioneImpl`, `AperturaBrowser` | Avvio, creazione e collegamento degli oggetti, chiusura, apertura del browser (D7) |

Le dipendenze tra le classi seguono le regole della sezione 2.4. Ogni classe riceve nel costruttore gli oggetti con cui collabora, come interfacce (anche il `Clock` dei servizi che usano la data, D9), e nessuna crea da sé i servizi o i repository che usa: gli oggetti sono creati e collegati in un solo punto, `ConfigurazioneMPlan`.

**Principi progettuali applicati (van Vliet, 12.1):**
- **Astrazione (12.1.1):** *astrazione procedurale* nei metodi dei servizi che incapsulano i casi d'uso e *astrazione dei dati* tramite i tipi astratti/interfacce di `mplan-api` e `core.repository`, che separano specifica e implementazione.
- **Modularità – Coesione e Accoppiamento (12.1.2):** i record immutabili di `mplan-api` realizzano *coesione dei dati*, mentre servizi, validatori, regole di stato e mapper perseguono *coesione funzionale* (una responsabilità unica per componente). Le interazioni si limitano ad *accoppiamento dei dati* e *per struttura* (*data* e *stamp coupling*: passaggio di valori semplici, record e oggetti di input), evitando *accoppiamento comune* (nessuna variabile globale condivisa) e *del contenuto*.
- **Information Hiding (12.1.3, Parnas):** ciascun modulo incapsula un proprio "segreto" dietro interfacce ristrette e modificatori di visibilità minimi: `mplan-persistence` nasconde schema SQL, jOOQ e JDBC; `mplan-core` nasconde algoritmi di validazione e transizioni di stato; `ui.navigazione` nasconde la pila delle schermate visitate.

### 3.3 Design pattern

I pattern sono quelli del catalogo di Lethbridge e Laganière (*Object-Oriented Software Engineering*, capitolo 6). Ognuno è descritto con lo schema del libro (contesto, problema, forze e soluzione), a cui si aggiungono le differenze dal modello del libro e le conseguenze della scelta.

**P1 – Observer**

| Elemento | Descrizione |
|---|---|
| Contesto | Un servizio di dominio esegue operazioni che devono attivare azioni secondarie in altri componenti (come il registro delle modifiche, FUN.13) |
| Problema | Notificare modifiche, cambi di stato e annullamenti di un'attività senza accoppiare `AttivitaServiceImpl` alle classi che reagiscono |
| Forze | Occorre estendere facilmente le reazioni agli eventi mantenendo basso l'accoppiamento e garantendo l'atomicità nella stessa transazione (Q4) |
| Soluzione (ruoli e funzionamento) | `«Observable»`: classe astratta `OsservabileAttivita` (lista osservatori, `aggiungiOsservatore`, `notificaModifica`, `notificaCambioStato`, `notificaAnnullamento`), estesa da `AttivitaServiceImpl`. `«Observer»`: interfaccia `OsservatoreAttivita`, implementata da `RegistroModifiche`; `ConfigurazioneMPlan` aggiunge il registro al servizio con `aggiungiOsservatore`. Dopo ogni salvataggio di modifica, cambio stato o annullamento (non alla creazione) il servizio notifica gli osservatori |
| Differenze dal modello del libro | Al posto di un solo `update`, l'osservatore ha un metodo tipizzato per evento (`attivitaModificata`, `statoCambiato`, `attivitaAnnullata`) |
| Conseguenze | Il servizio conosce solo l'interfaccia `OsservatoreAttivita`, quindi un altro osservatore si aggiunge in `ConfigurazioneMPlan` senza toccare il servizio. La notifica avviene nella stessa transazione del salvataggio, quindi attività e voce del registro si salvano insieme o non si salvano (Q4). La lista osservatori è una `CopyOnWriteArrayList` perché il servizio è condiviso tra sessioni |

**P2 – Facade**

| Elemento | Descrizione |
|---|---|
| Contesto | La GUI deve accedere alle funzionalità di un sottosistema `mplan-core` composto da servizi, validatori, regole di stato, transazioni, repository e osservatori |
| Problema | Semplificare l'accesso al core da parte della GUI riducendo le dipendenze tra package e moduli |
| Forze | La presentazione non deve dipendere dai dettagli interni della logica né rischiare modifiche a cascata quando il core evolve (Q2) |
| Soluzione (ruoli e funzionamento) | `«Facade»`: le interfacce `ContattoService`, `AttivitaService` e `AgendaService` in `mplan-api`, implementate in `core.servizi`. Per ogni azione utente la schermata chiama un solo metodo del servizio (es. `crea(dati)` in Figura 1.1), che coordina validazione, transazione, salvataggio e notifiche |
| Conseguenze | La GUI dipende solo da `mplan-api` (D2) e il compilatore le impedisce di usare le classi dietro la facciata. Il core può cambiare senza toccare la GUI (Q2) e, per provare le schermate, i servizi si possono sostituire con servizi finti |

**P3 – Immutable**

| Elemento | Descrizione |
|---|---|
| Contesto | Entità e risultati di lettura attraversano il confine tra persistenza, core e GUI e sono condivisi tra più componenti |
| Problema | Impedire che un componente modifichi lo stato di un'entità dopo la creazione, aggirando regole di validazione e di stato (D3) |
| Forze | L'immutabilità deve essere garantita senza scappatoie (incluse le collezioni interne), mantenendo la possibilità di modificare i dati tramite i servizi |
| Soluzione (ruoli e funzionamento) | Le entità `Contatto` e `Attivita` e gli altri dati restituiti dal core (`VoceAgenda`, `VoceRegistro`, `ErroreValidazione`) sono record di Java. I campi di un record sono `final` e si assegnano solo nel costruttore, che controlla i campi obbligatori; nessun metodo li cambia. `Contatto` copia la lista dei telefoni con `List.copyOf`, che crea una lista non modificabile. Per cambiare un'attività il servizio crea un nuovo record con i nuovi valori (ad esempio con `copiaConStato` in `AttivitaServiceImpl`) e salva quello |
| Conseguenze | Un'entità letta dalla GUI non può cambiare mentre la schermata la mostra e si può condividere tra sessioni senza sincronizzazione. I dati scritti dall'utente stanno invece in `DatiContatto` e `DatiAttivita`, che sono modificabili perché la GUI li collega ai campi del form (D3) |

**P4 – Factory**

| Elemento | Descrizione |
|---|---|
| Contesto | Il modulo `mplan-app` deve istanziare repository e gestore transazioni implementati in `mplan-persistence` |
| Problema | Permettere a `ConfigurazioneMPlan` di creare gli oggetti di persistenza senza conoscere jOOQ, il driver SQLite e le relative classi concrete (D2) |
| Forze | Occorre centralizzare la configurazione della persistenza limitando i punti da modificare in caso di cambio database (Q3) |
| Soluzione (ruoli e funzionamento) | `PersistenzaFactory` configura SQLite e jOOQ dall'URL del database, inizializza lo schema e crea `JooqContattoRepository`, `JooqAttivitaRepository`, `JooqRegistroRepository` e `GestoreTransazioniJooq`, restituendoli come interfacce di `mplan-core` |
| Differenze dal modello del libro | Nel modello del libro la factory realizza un'interfaccia `«Factory»` definita dal chiamante e ha un solo metodo, che crea sottoclassi di una stessa `«GenericClass»`. Qui le differenze sono tre: avendo una sola persistenza, `PersistenzaFactory` è una classe concreta senza interfaccia (con un secondo DB il nuovo modulo offrirà la propria factory, limitando le modifiche alla sola `ConfigurazioneMPlan`); i prodotti sono quattro (tre repository e il gestore delle transazioni), ognuno con un proprio metodo `crea…` e una propria interfaccia del core, senza una superclasse comune, perché sono oggetti diversi per natura e un padre comune sarebbe artificiale (per questo la soluzione è più vicina all'Abstract Factory, che crea una famiglia di oggetti collegati); la factory si occupa anche di configurare SQLite e jOOQ e di creare lo schema, per tenere in un solo punto tutto ciò che dipende dal database (Q3) |
| Conseguenze | jOOQ e JDBC restano confinati in `mplan-persistence`; `mplan-app` lavora solo con tipi del core e di `mplan-api` |

**Altri pattern**

| Pattern | Dove | Motivazione breve |
|---|---|---|
| Delegation | `ContattoServiceImpl.valida` delega a `Validatore<T>.valida`; i metodi `trova` dei servizi delegano al repository; `FormContattoView` delega i campi fiscali a `SezioneFiscaleContatto` (`inizializza`, `applicaADati`, `filtraEAdattaErrori`) e i numeri di telefono a `EditorTelefoni` (`impostaNumeri`, `getNumeri`), che tiene come attributi | Riusa il comportamento tramite associazione anziché ereditarietà, rispettando la Legge di Demetra e consentendo la sostituzione nei test. Nel form, la logica dei campi fiscali e dei telefoni resta in classi proprie e la schermata non cresce |
| Façade | `Navigatore` offre alle schermate metodi semplici (`vaiAHome`, `vaiASchedaContatto`, `vaiAAgenda`, `indietro`…) e nasconde le rotte di Vaadin, la costruzione degli indirizzi con i parametri e la pila delle pagine visitate | Le schermate non conoscono le rotte né il meccanismo di navigazione di Vaadin: se cambia un indirizzo o il modo di tornare indietro si modifica solo `Navigatore` |
| Adapter | I repository `Jooq…Repository` adattano l'API di jOOQ alle interfacce `*Repository` del core (con i mapper per convertire righe e record); `TraduttoreEccezioni` trasforma gli errori di jOOQ in `PersistenzaException` | Permette al core di lavorare con i propri metodi e tipi (`aggiungi`, `trova`, `aggiorna`) senza dipendere da jOOQ (D6) |

*Nota su Singleton:* servizi, repository e factory esistono in una sola istanza perché Spring chiama una sola volta ogni metodo `@Bean` di `ConfigurazioneMPlan`; il `Navigatore` esiste una volta per ogni scheda del browser (`@UIScope`). Le classi hanno un costruttore pubblico e nessun `getInstance()` statico: così i test creano istanze proprie con repository in memoria e un `Clock` fisso (Q1, D8, D9). Così si evita anche il difetto del singleton classico, che in pratica è una variabile globale.

*Nota su Player-Role:* un contatto può essere un privato o un'azienda (`TipoContatto`) e il tipo si può cambiare dal form, quindi il caso ricorda il Player-Role. Non lo applichiamo perché la differenza tra i due tipi è piccola: cambiano solo i dati fiscali (codice fiscale e partita IVA) e alcune regole di validazione in `ValidatoreContatto`, mentre un contatto non ha mai due ruoli insieme. Classi ruolo separate aggiungerebbero complessità al record, al mapper e allo schema senza un vantaggio concreto; se in futuro i due tipi avranno dati e comportamenti propri, il pattern si potrà introdurre.

### 3.4 Design della GUI

La sezione 2 ha rimandato a questa sezione il pattern interno alla GUI (D10).

**D10 – Una classe per schermata, che fa da vista e da controllore**

| Elemento | Descrizione |
|---|---|
| Problema | Organizzare le schermate Vaadin in modo semplice da capire e da modificare, sapendo che la logica sta tutta nel core (D1) |
| Decisione | Ogni schermata estende un layout Vaadin (`@Route`), riceve servizi `mplan-api` e `Navigatore` nel costruttore, gestisce gli eventi dei componenti e mostra i risultati o gli errori sui campi (DAT.5). I componenti condivisi risiedono in `ui.componenti` (`ElencoAttivita`, `VistaSettimanaAgenda`, `VistaMeseAgenda`, `SelettoreData`, `EditorTelefoni` con prefisso `+39`, `BarraStatoAttivita` e `DialogoAnnullamento` per lo stato in bozza fino a `Salva`), mentre le utilità dei form restano in `ui.schermate` (`SezioneFiscaleContatto` per il campo unificato `P.IVA / C.F.` con fallback a due campi se discordanti; `SupportoForm` per errori e conferma uscita su navigazione esterna attivata tramite `BeforeLeaveObserver` sui form). `SchedaContattoView` offre le azioni rapide (`Clipboard` e link `tel:`, GUI.4.4). `LayoutPrincipale` (barra superiore), `Navigatore` e `GestoreErroriUI` (D4) servono tutte le schermate; `tema.css` garantisce il layout responsive (`GUI.1.3`) |
| Stato | Approvato |
| Alternative | Model-View-Presenter, con una classe di presentazione separata per ogni schermata; Model-View-Controller con controller separati |
| Motivazione | Le schermate contengono solo presentazione: regole, validazione e accesso ai dati sono già dietro i servizi (P2). Una classe in più per ogni schermata raddoppierebbe le classi della GUI senza togliere logica dalle viste. È anche il modo in cui Vaadin organizza le schermate |
| Implicazioni | La GUI si collauda con le prove d'uso della specifica; se resta tempo si aggiungono test JUnit delle schermate con i test di Vaadin senza browser (D8) |

**Navigazione.** Il `Navigatore` è un oggetto di Spring con ambito `@UIScope`, cioè uno per ogni scheda del browser. Ha un metodo `vaiA…` per ogni schermata e tiene una pila con gli indirizzi delle schermate visitate: prima di aprire una schermata mette in cima quella attuale, e `indietro()` riapre l'ultima, oppure la Home se la pila è vuota (`indietroOppureScheda(idContatto)` ripiega sulla scheda contatto quando un'attività è aperta da indirizzo diretto). Memorizza inoltre `dataAgenda` e `vistaAgenda` (Giorno, Settimana o Mese), così tornando all'agenda da un'attività si ritrovano lo stesso periodo e la stessa vista (FUN.10.4). Il `Navigatore` apre le schermate dal loro indirizzo e non importa le loro classi: le rotte sono costanti del `Navigatore`, usate anche nelle `@Route` delle schermate, quindi `ui.navigazione` non dipende da `ui.schermate` e tra i due package non c'è un ciclo.

### 3.5 Uso di Java

Le prime cinque righe riguardano l'organizzazione del codice (package, visibilità, astrazione, riuso, costrutti del linguaggio); le ultime due riguardano eccezioni e concorrenza.

| Aspetto | Uso in MPlan |
|---|---|
| **Package (coesione, accoppiamento, assenza di cicli)** | Package organizzati per responsabilità con dipendenze unidirezionali (2.4, 3.2). Dove servirebbe un riferimento inverso si usano interfacce (`core.repository`) o costanti di rotta (`Navigatore`), prevenendo cicli tra package |
| **Visibilità e Information Hiding** | Campi `private` e ove possibile `final`; metodi `notifica…` `protected`; classi di utilità (`ControlliTesto`, `Testi`) package-private; classi non estensibili `final` e classi statiche con costruttore privato |
| **Astrazione (interfacce e classi astratte)** | Servizi, repository, `GestoreTransazioni` e `Validatore<T>` sono interfacce; `OsservabileAttivita` è classe astratta perché incapsula lo stato della lista osservatori |
| **Riuso (ereditarietà e polimorfismo con `@Override`)** | Ereditarietà usata solo per relazioni *is-a* (`AttivitaServiceImpl` estende `OsservabileAttivita`, schermate/componenti estendono layout Vaadin, eccezioni estendono `RuntimeException`); `@Override` su tutte le implementazioni e ridefinizioni |
| **Costrutti moderni di Java** | `record` per entità immutabili (P3); `enum` (`StatoAttivita`, `TipoContatto`, `TipoModifica`, `VistaAgenda`) con `EnumMap`/`EnumSet` in `RegoleStatoAttivita`; generici (`Validatore<T>`, `<T> T inTransazione(Supplier<T>)`); lambda, stream (`sorted`, `map`, `toList`) e `Comparator`; `Optional` nei metodi `trova`; `switch` con frecce (`case … ->`) |
| **Eccezioni** | Solo eccezioni non controllate (D4): `ValidazioneException` e `PersistenzaException` di `mplan-api`; `IllegalArgumentException` e `IllegalStateException` di Java per gli errori di programmazione |
| **Concorrenza** | I servizi sono condivisi da tutte le sessioni e non hanno stato modificabile, salvo la lista degli osservatori (`CopyOnWriteArrayList`); il `Collator` per l'ordine della rubrica, che non è sicuro tra thread, si crea a ogni chiamata |

### 3.6 Complessità ciclomatica

Si calcola la complessità ciclomatica di McCabe di due metodi di `GestoreErroriUI`, il gestore degli errori della GUI (D4). Il grafo del flusso di controllo ha un nodo per ogni istruzione o blocco e un arco per ogni passaggio possibile; per un metodo il grafo è uno solo (P = 1) e la complessità è M = E − N + 2P = E − N + 2. Il libro scrive la stessa misura come CV = e − n + p + 1, che con un solo grafo (p = 1) dà lo stesso valore.

Il primo metodo cerca un tipo di eccezione lungo la catena delle cause:

```java
private static <T extends Throwable> Optional<T> trovaCausa(Throwable errore, Class<T> tipo) {
    Throwable corrente = errore;
    while (corrente != null) {
        if (tipo.isInstance(corrente)) {
            return Optional.of(tipo.cast(corrente));
        }
        if (corrente.getCause() == corrente) {
            break;
        }
        corrente = corrente.getCause();
    }
    return Optional.empty();
}
```

*[Da completare: grafo del flusso di controllo (CFG) di `trovaCausa`]*

| Nodo | Istruzione |
|---|---|
| 1 | `Throwable corrente = errore;` |
| 2 | `while (corrente != null)` |
| 3 | `if (tipo.isInstance(corrente))` |
| 4 | `return Optional.of(tipo.cast(corrente));` |
| 5 | `if (corrente.getCause() == corrente)` |
| 6 | `corrente = corrente.getCause();` |
| 7 | `return Optional.empty();` |
| 8 | Uscita dal metodo |

Archi: 1→2; 2→3 (condizione vera) e 2→7 (falsa); 3→4 e 3→5; 4→8; 5→7 (`break`) e 5→6; 6→2; 7→8. Sono 10 archi e 8 nodi, quindi M = 10 − 8 + 2 = **4**. Lo stesso valore si ottiene contando le condizioni (il `while` e i due `if`) e aggiungendo 1. I quattro percorsi indipendenti sono: errore `null` (1-2-7-8); tipo trovato subito (1-2-3-4-8); eccezione che ha se stessa come causa (1-2-3-5-7-8); passaggio alla causa successiva (1-2-3-5-6-2-…). Sono anche i quattro casi minimi da coprire con i test di questo metodo.

Il secondo metodo, `messaggioPer`, sceglie il messaggio per l'utente con quattro `if` in sequenza, ognuno con il suo `return`, e un `return` finale. Il grafo ha 10 nodi (quattro condizioni, cinque `return` e l'uscita) e 13 archi, quindi M = 13 − 10 + 2 = **5**, pari alle quattro condizioni più 1. La lambda dentro lo stream degli errori è un metodo a parte e non cambia il calcolo.

| Metodo | Nodi (N) | Archi (E) | M |
|---|---|---|---|
| `trovaCausa` | 8 | 10 | 4 |
| `messaggioPer` | 10 | 13 | 5 |

Entrambi i valori sono sotto la soglia di 10 proposta da McCabe: i metodi si leggono e si provano senza fatica.

### 3.7 Metriche del codice

Le metriche si misurano sul codice definitivo, insieme all'aggiornamento dei diagrammi delle classi, così i valori corrispondono a ciò che si consegna. Gli strumenti sono STAN, come plug-in di Eclipse, e SonarLint, già indicato nel Project Plan per l'analisi statica.

| Livello | Metriche | Cosa si controlla |
|---|---|---|
| Package | Accoppiamento afferente ed efferente (Ca, Ce), instabilità (I), astrattezza (A), distanza dalla sequenza principale (D) | I package da cui dipendono gli altri (`api`, `core.repository`) devono essere stabili; GUI e `app` possono essere instabili, perché nessuno dipende da loro |
| Classi | WMC, DIT, NOC, CBO, RFC, LCOM | Classi troppo grandi o troppo accoppiate, in particolare servizi e schermate |
| Metodi | Complessità ciclomatica, righe di codice | Metodi da spezzare o da coprire con più test |
| Struttura | Cicli tra package e tra classi | Nessun ciclo (2.4, 3.5) |

*[Da completare: valori misurati sul codice definitivo con STAN e SonarLint, definizione della distanza dalla sequenza principale `D = |A + I − 1|` e commento critico dei risultati (LCOM ideale = 0, DIT influenzato dalla gerarchia Vaadin, correlazione delle metriche con LOC).]*
