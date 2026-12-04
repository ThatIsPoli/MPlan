# MPlan – Design

**Documento 4 – Design** (Modelling, Software Architecture, Software Design)
Corso di Ingegneria del Software, A.A. 2026/27

| Versione | Data | Modifiche |
|---|---|---|
| 0.1.0 | 01/11/2026 | Prima bozza della sezione Software Architecture |
| 0.2.0 | 04/11/2026 | Architettura a cinque moduli Maven con `mplan-api` e scenari allineati alla specifica dei requisiti |
| 0.3.0 | 19/11/2026 | Persistenza SQLite con jOOQ, GUI web locale con Vaadin/Spring Boot e allineamento ai class diagram dei moduli |
| 0.4.0 | 03/12/2026 | Sezione 1: diagramma di sequenza della creazione di un contatto azienda (UC2) |
| 0.5.0 | 04/12/2026 | Compilate le sezioni 1 (Modelling) e 3 (Software Design): classi, pattern, GUI, uso di Java, complessità e metriche |
| 0.5.1 | 04/12/2026 | Revisione e snellimento del documento: rimosse ridondanze, corretti scenari ADD (2.1), aggiunti principi di design (3.2) e Contesto/Forze nei pattern (3.3) |

> **Stato:** bozza. Le sezioni 1, 2 e 3 sono compilate. Mancano le immagini dei diagrammi di comunicazione, di attività, dei package, dei componenti, di deployment, delle classi e del grafo di controllo, l'elenco delle classi generate da StarUML e i valori delle metriche (3.7): si aggiungono quando il codice è definitivo.

---

## Indice

1. Modelling
2. Software Architecture
3. Software Design

---

## 1. Modelling

I diagrammi UML sono disegnati con StarUML v5 in un solo progetto, `docs/uml/mplan.mdj`, che contiene un modello per ogni tipo di diagramma (`Mplan-use-case-diagram`, `Mplan-fsm`, `Mplan-sequence`, `Mplan-class-diagram`). Le immagini sono esportate da StarUML nella cartella **`docs/uml/export/`**, con lo stesso nome del diagramma nel progetto. Come permette il regolamento del corso, i diagrammi sono distribuiti nei documenti in cui servono; la tabella indica dove si trova ciascuno.

| Diagramma | Cosa mostra | Dove si trova |
|---|---|---|
| Casi d'uso | Casi d'uso di MPlan e loro relazioni | Documento 3, Figura 4.1 |
| Macchina a stati | Stati di un'attività | Documento 3, Figura 8.1 |
| Macchina a stati | Navigazione tra le schermate della GUI | Documento 3, Figura 8.2 |
| Sequenza | Creazione di un contatto azienda (UC2) | 1.1, Figura 1.1 |
| Sequenza | Gestione di una change request (processo di sviluppo) | Documento 2, Figura 3.1 |
| Comunicazione | Annullamento di un'attività (UC10) | 1.2 |
| Attività | Percorso di un'attività, da quando viene fissata a quando si chiude (UC7–UC10) | 1.3 |
| Package | Moduli Maven e loro package | 2.4 |
| Componenti | Strati e connettori | 2.5 |
| Deployment | PC, JVM, browser e file del database | 2.6 |
| Classi | Un diagramma per ogni modulo Maven | 3.1 |

I diagrammi di comunicazione, di attività, dei package, dei componenti e di deployment sono ancora da disegnare: nel testo c'è uno spazio riservato. Le immagini dei diagrammi delle classi si aggiungono quando il codice è definitivo (3.1).

### 1.1 Creare un contatto azienda

![Diagramma di sequenza della creazione di un contatto azienda](../uml/export/mplan-sequence-contatto-azienda.jpg)

*Figura 1.1 – Creare un contatto azienda (UC2, diagramma di sequenza).* L'utente seleziona il tipo *azienda* (FUN.1.4) e `FormContattoView` delega a `SezioneFiscaleContatto` l'eventuale unificazione di codice fiscale e partita IVA (primo `alt`). Al salvataggio il form invoca `valida()` su `ContattoServiceImpl` e `ValidatoreContatto` (`loop` sui telefoni, secondo `alt` sui codici fiscali) e si arresta in caso di errori (primo `break`, DAT.5) o su `ValidazioneException` da `crea()` (secondo `break`, D4). In transazione su `GestoreTransazioniJooq` (`critical`, D5), il servizio crea `nuovo` — copiando l'eventuale unico codice fiscale/partita IVA (`opt`, invariante `{codiceFiscale = partitaIva}`) — e lo salva tramite `JooqContattoRepository`; invia poi il messaggio di log verso il logger esterno (messaggio perso) e richiama il ritorno alla schermata precedente (`ref`, 3.4).

Il diagramma utilizza linee di vita con attore, barre di attivazione, messaggi sincroni con ritorno nominato, asincroni (azioni utente e avviso finale), di creazione (`nuovo`) e persi (`LOG.info`), frammenti `alt`, `loop`, `break`, `opt`, `critical`, invariante di stato e `ref`. Realizza UC2 e i relativi requisiti (FUN.1.2, FUN.1.4, FUN.15, DAT.1.4–DAT.1.7, DAT.5; Documento 3, 9.3).

### 1.2 Annullare un'attività

*[Spazio riservato: diagramma di comunicazione, StarUML]*

Tra il diagramma di comunicazione e quello di temporizzazione si usa il primo: MPlan non ha vincoli di tempo da mostrare (nessun requisito in tempo reale, D1). Il diagramma mostrerà il salvataggio di un'attività annullata (UC10, FUN.12): il form dell'attività chiama il servizio, che in una transazione carica l'attività, controlla che la transizione sia ammessa (`RegoleStatoAttivita`), salva la nuova versione e avvisa il registro delle modifiche, che scrive la voce con il motivo (FUN.13). È lo scambio di messaggi del pattern Observer (3.3), visto come collegamenti tra oggetti con i messaggi numerati.

### 1.3 Percorso di un'attività

*[Spazio riservato: diagramma di attività, StarUML]*

Il diagramma descriverà il percorso di un'attività dal punto di vista del lavoro della ditta: l'utente fissa l'intervento (UC7), lo svolge nel giorno previsto, aggiorna descrizione e note (UC8) e ne cambia lo stato (UC9), finché l'attività è completata oppure annullata con il motivo (UC10). Le partizioni separano le azioni dell'utente da quelle di MPlan. Si useranno i nodi iniziale e finali, le decisioni e le fusioni sull'esito dell'intervento, una biforcazione con la sua riunione per le azioni che MPlan esegue insieme a ogni salvataggio, un nodo oggetto per l'attività con il suo stato e un evento temporale per il giorno dell'intervento.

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
| **Q7** | **Funzionalità** *(Integrità e Sicurezza)* | FUN.12.2, FUN.15.1, DAT.3.1, NFR.7 | Annullamento di un'attività già registrata; tentativo di accesso ai dati dall'esterno della macchina locale. | L'attività non viene eliminata ma resta nello storico con stato `ANNULLATA` e motivo obbligatorio; nessun dato lascia la macchina locale e nessuna connessione esterna è accettata. |
| **Q8** | **Qualità in uso** | NFR.1, NFR.1.1, NFR.1.2 | L'utente compila una nuova attività (UC7) commettendo errori di digitazione. | Il sistema segnala in modo chiaro ogni errore in corrispondenza del singolo campo errato, consentendo la correzione immediata senza perdere i dati già inseriti. |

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
| Alternative | Un solo modulo Maven con cinque package; quattro moduli, con la GUI che dipende da `mplan-core` |
| Motivazione | Con `mplan-api` il compilatore impedisce alla GUI di accedere al database o ai repository: può usare solo i servizi, che si possono anche sostituire nei test della GUI |
| Implicazioni | Maggiore configurazione Maven. Tutto ciò che la GUI deve usare o intercettare deve risiedere in `mplan-api`. Creazione e collegamento degli oggetti sono centralizzati nel solo modulo `mplan-app`; `mplan-api`, `mplan-core` e `mplan-persistence` restano indipendenti da Spring |

**D7 – GUI web con Vaadin**

| Elemento | Descrizione |
|---|---|
| Problema | Scegliere la tecnologia della GUI rispettando i vincoli del corso (VIN.1, VIN.3, NFR.6) senza precludere l'uso futuro da cellulare e più dispositivi (FUT.1, FUT.2) |
| Decisione | La GUI è un'applicazione web scritta in Java con Vaadin (Flow) in `mplan-ui-vaadin`. `mplan-app` avvia con Spring Boot un server web interno, in ascolto solo su `127.0.0.1`, utilizzato dal browser dello stesso PC |
| Stato | Approvato; sostituisce la scelta iniziale di Swing |
| Presupposti | Sul PC c'è un browser aggiornato (A2); un solo utente alla volta (A1) |
| Alternative | Swing (GUI desktop da riscrivere per FUT.1 e FUT.2); JSP o servlet Jakarta EE (richiedono HTML e JavaScript per le parti dinamiche) |
| Motivazione | Schermate e presentazione restano interamente in Java (VIN.1), Vaadin è tra le tecnologie web indicate dal corso e il server interno evita servizi esterni da installare (NFR.6, VIN.3). Per FUT.1 e FUT.2 basterà esporre il server in rete e aggiungere l'accesso (FUT.3) senza riscrivere la GUI |
| Implicazioni | Il server accetta connessioni solo dallo stesso PC (NFR.7, Q7). Vaadin è dipendenza di `mplan-ui-vaadin` e Spring Boot di `mplan-app` (con `spring-boot-starter-log4j2` per mantenere log4j2). Le risorse frontend sono compilate in fase di build Maven, quindi sul PC del committente basta la JVM (Q6). Il pattern interno alla GUI è descritto in 3.4 |

**Altre decisioni trasversali**

| ID | Decisione | Motivazione breve |
|---|---|---|
| D3 | Entità di dominio immutabili in `mplan-api`, separate dagli oggetti di input modificabili (dettagli in 3.3, P3) | Impedisce alla GUI di modificare lo stato di contatti e attività aggirando le regole di validazione e di stato (FUN.6.2, FUN.6.3, FUN.12.2, GUI.7.1) |
| D4 | Validazione centralizzata nel solo core con errori per campo; errori di persistenza incapsulati in eccezioni non controllate di `mplan-api` | Applica DAT.5 in un unico punto (Q2, Q8) e mantiene il core disaccoppiato da JDBC e dal database (Q4) |
| D5 | Transazioni come astrazione nel core, con implementazione nella persistenza | Atomicità e rollback senza che il core conosca `Connection` o JDBC (Q4) |
| D6 | Accesso ai dati con jOOQ sopra il driver JDBC di SQLite, generato da un unico file `schema.sql` in `mplan-persistence` | Database embedded senza servizi esterni (Q6, VIN.3), query tipizzate confinate nella persistenza (Q3, Q5) e unico schema tra build e primo avvio |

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

Le versioni sono fissate nei `pom.xml`. *[Da completare: aggiornare questa nota al presente quando Vaadin e Spring Boot sono fissati stabilmente nei `pom.xml` nella versione compatibile con Java 27.]*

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

**Regole di dipendenza:** `mplan-ui-vaadin` → `mplan-api` ← `mplan-core` ← `mplan-persistence`; `mplan-app` → tutti. Il compilatore impedisce alla GUI di accedere al database o al core e impedisce al core di importare jOOQ, SQLite, Vaadin o Spring; che `java.sql` resti confinato in `mplan-persistence` si verifica in code review.

*[Spazio riservato: diagramma dei package, StarUML]*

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

*[Spazio riservato: diagramma dei componenti, StarUML]*

### 2.6 Vista di allocazione: deployment

Punto di vista: **distribuzione** (Tabella 11.5). Interessa a sviluppatori, sistemisti e committente per **installabilità**, **sicurezza/isolamento locale dei dati** e **prestazioni** (IEEE 1471).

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
| NFR.5, VIN.5 | D1, D2; Q1, Q2, Q3 |
| NFR.2, FUN.15 | D4, D5, D6; Q4 |
| NFR.3 | D6; Q5 |
| NFR.4, NFR.6, NFR.7, VIN.3 | D7; vista di allocazione (2.6); SQLite; Q6, Q7 |
| DAT.5, DAT.2.6, NFR.1 | D4; Q8 |
| FUN.6.2, FUN.6.3, FUN.12.2, GUI.7.1 | D3; Q7 |
| VIN.1, VIN.2 | D2, D7; vista a moduli (2.4) |
| FUT.1, FUT.2 | D7 |
| VIN.4 | Librerie esterne (2.3) |

---

## 3. Software Design

Questa sezione descrive il design delle classi dentro i moduli della sezione 2: i diagrammi delle classi e la generazione del codice, l'organizzazione e i principi progettuali, i design pattern, la struttura della GUI, l'uso di Java, il calcolo della complessità ciclomatica e le metriche del codice.

### 3.1 Diagrammi delle classi e generazione del codice

Il modello `Mplan-class-diagram` del progetto StarUML contiene cinque diagrammi delle classi, uno per modulo Maven (`mplan-api`, `mplan-core`, `mplan-persistence`, `mplan-ui-vaadin`, `mplan-app`), con package, classi, interfacce, enum, record (stereotipo `«record»`), attributi/operazioni con visibilità e relazioni di generalizzazione, realizzazione, associazione e dipendenza.

La prima versione dello scheletro Java è stata generata dai diagrammi di StarUML tramite l'estensione **Javazzar** (26/11/2026, branch `79-generazione-codice-javazar`) e poi completata manualmente con corpi dei metodi, import, Javadoc, campi `final`, annotazioni Spring e conversione dei tipi `«record»` in record Java. Le classi generate da jOOQ a partire da `schema.sql` (D6) figurano nel diagramma di `mplan-persistence` solo come segnaposto.

*[Da completare: elenco esplicito delle classi generate da StarUML e di quelle aggiunte a mano durante lo sviluppo, insieme alle immagini dei cinque diagrammi delle classi riallineati al codice definitivo.]*

### 3.2 Organizzazione delle classi e principi di progettazione

| Package | Classi principali | Responsabilità |
|---|---|---|
| `api` | `ContattoService`, `AttivitaService`, `AgendaService`; `Contatto`, `Attivita`, `VoceAgenda`, `ErroreValidazione` (record); `DatiContatto`, `DatiAttivita`; `StatoAttivita`, `TipoContatto`; `ValidazioneException`, `PersistenzaException`; `ChiusuraApplicazione` | Contratto tra la GUI e il resto del programma (D2, D3, D4) |
| `core.dominio` | `Validatore<T>`, `ValidatoreContatto`, `ValidatoreAttivita`, `RegoleStatoAttivita`, `OrdinamentoAttivita`, `VoceRegistro`, `TipoModifica` | Regole di validazione (DAT.5), transizioni di stato (FUN.6.3), ordine di storico e agenda, voci del registro delle modifiche |
| `core.repository` | `ContattoRepository`, `AttivitaRepository`, `RegistroRepository`, `GestoreTransazioni` | Interfacce verso la persistenza (D1, D5) |
| `core.servizi` | `ContattoServiceImpl`, `AttivitaServiceImpl`, `AgendaServiceImpl`, `OsservabileAttivita`, `OsservatoreAttivita`, `RegistroModifiche` | Casi d'uso: validano i dati, aprono la transazione, usano i repository e avvisano il registro |
| `persistence` | `PersistenzaFactory` | Punto d'ingresso del modulo: configura SQLite e jOOQ, crea lo schema, le transazioni e i repository |
| `persistence.infrastruttura` | `GestoreTransazioniJooq`, `ContestoTransazione`, `InizializzatoreSchema`, `TraduttoreEccezioni` | Transazioni, creazione delle tabelle, traduzione degli errori in `PersistenzaException` |
| `persistence.mapping`, `persistence.repository` | `ContattoMapper`, `AttivitaMapper`, `VoceRegistroMapper`; `JooqContattoRepository`, `JooqAttivitaRepository`, `JooqRegistroRepository` | Conversione tra righe delle tabelle e record; query con jOOQ |
| `ui.schermate` | Una classe per schermata (Home, Scheda contatto, Form contatto, Form attività, Agenda) e `SezioneFiscaleContatto` (Figura 1.1) | Schermate e loro eventi (3.4) |
| `ui.componenti` | `ElencoAttivita`, `EditorTelefoni`, `BarraStatoAttivita`, `DialogoAnnullamento`, `SelettoreData` | Parti usate da più schermate |
| `ui.navigazione` | `Navigatore` | Passaggio da una schermata all'altra e ritorno a quella di provenienza (GUI.1.1) |
| `ui.infrastruttura` | `LayoutPrincipale`, `GestoreErroriUI`, `VistaErrore`, `VistaPaginaNonTrovata` | Cornice con barra superiore e gestione centralizzata degli errori (D4) |
| `app` | `MPlanApplication`, `ConfigurazioneMPlan`, `ChiusuraApplicazioneImpl`, `AperturaBrowser` | Avvio, creazione e collegamento degli oggetti, chiusura, apertura del browser (D7) |

Ogni classe riceve nel costruttore i propri collaboratori come interfacce (compreso `Clock` nei servizi dipendenti dalla data, per la testabilità deterministica Q1); creazione e collegamento avvengono nel solo punto `ConfigurazioneMPlan`.

**Principi progettuali applicati (van Vliet, 12.1):**
- **Astrazione (12.1.1):** *astrazione procedurale* nei metodi dei servizi che incapsulano i casi d'uso e *astrazione dei dati* tramite i tipi astratti/interfacce di `mplan-api` e `core.repository`, che separano specifica e implementazione.
- **Modularità – Coesione e Accoppiamento (12.1.2):** i record immutabili di `mplan-api` realizzano *coesione dei dati*, mentre servizi, validatori, regole di stato e mapper perseguono *coesione funzionale* (una responsabilità unica per componente). Le interazioni si limitano ad *accoppiamento dei dati* e *a francobollo* (passaggio di scalari, record e oggetti di input), evitando *accoppiamento comune* (nessuna variabile globale condivisa) e *del contenuto*.
- **Information Hiding (12.1.3, Parnas):** ciascun modulo incapsula un proprio "segreto" dietro interfacce ristrette e modificatori di visibilità minimi: `mplan-persistence` nasconde schema SQL, jOOQ e JDBC; `mplan-core` nasconde algoritmi di validazione e transizioni di stato; `ui.navigazione` nasconde la pila delle schermate visitate.

### 3.3 Design pattern

I pattern sono tratti dal catalogo del corso (Lethbridge e Laganière, *Object-Oriented Software Engineering*, capitolo 6), descritti secondo *Contesto, Problema, Forze, Soluzione* e *Conseguenze*.

**P1 – Observer**

| Elemento | Descrizione |
|---|---|
| Contesto | Un servizio di dominio esegue operazioni che devono attivare azioni secondarie in altri componenti (come il registro delle modifiche, FUN.13) |
| Problema | Notificare modifiche, cambi di stato e annullamenti di un'attività senza accoppiare `AttivitaServiceImpl` alle classi che reagiscono |
| Forze | Occorre estendere facilmente le reazioni agli eventi mantenendo basso l'accoppiamento e garantendo l'atomicità nella stessa transazione (Q4) |
| Soluzione (ruoli e funzionamento) | `«Observable»`: classe astratta `OsservabileAttivita` (lista osservatori, `aggiungiOsservatore`, `notificaModifica`, `notificaCambioStato`, `notificaAnnullamento`). `«Observer»`: interfaccia `OsservatoreAttivita`. `AttivitaServiceImpl` estende `OsservabileAttivita`; `RegistroModifiche` implementa `OsservatoreAttivita` ed è registrato in `ConfigurazioneMPlan`. Al salvataggio (non alla creazione) il servizio invoca il metodo `notifica…` adatto |
| Differenze dal modello del corso | Al posto di un solo `update`, l'interfaccia dichiara tre metodi tipizzati (`attivitaModificata`, `statoCambiato`, `attivitaAnnullata`) che ricevono direttamente i dati dell'evento |
| Conseguenze | Nuovi osservatori si aggiungono in `ConfigurazioneMPlan` senza modificare il servizio; la notifica nella stessa transazione garantisce consistenza tra attività e registro |

**P2 – Facade**

| Elemento | Descrizione |
|---|---|
| Contesto | La GUI deve accedere alle funzionalità di un sottosistema `mplan-core` composto da servizi, validatori, regole di stato, transazioni, repository e osservatori |
| Problema | Semplificare l'accesso al core da parte della GUI riducendo le dipendenze tra package e moduli |
| Forze | La presentazione non deve dipendere dai dettagli interni della logica né rischiare modifiche a cascata quando il core evolve (Q2) |
| Soluzione (ruoli e funzionamento) | `«Facade»`: le interfacce `ContattoService`, `AttivitaService` e `AgendaService` in `mplan-api`, implementate in `core.servizi`. Per ogni azione utente la schermata chiama un solo metodo del servizio (es. `crea(dati)` in Figura 1.1), che coordina validazione, transazione, salvataggio e notifiche |
| Conseguenze | La GUI dipende solo da `mplan-api` (D2), il core può evolvere senza impatti sulle viste e i servizi sono sostituibili nei test della GUI |

**P3 – Immutable**

| Elemento | Descrizione |
|---|---|
| Contesto | Entità e risultati di lettura attraversano il confine tra persistenza, core e GUI e sono condivisi tra più componenti |
| Problema | Impedire che un componente modifichi lo stato di un'entità dopo la creazione, aggirando regole di validazione e di stato (D3) |
| Forze | L'immutabilità deve essere garantita senza scappatoie (incluse le collezioni interne), mantenendo la possibilità di modificare i dati tramite i servizi |
| Soluzione (ruoli e funzionamento) | `Contatto`, `Attivita`, `VoceAgenda`, `VoceRegistro` ed `ErroreValidazione` sono record Java con campi `final` validati per non-nullità nel costruttore e senza setter; `Contatto` protegge la lista telefoni con `List.copyOf`. Ogni aggiornamento produce una nuova istanza del record. I dati editabili dei form stanno in oggetti separati (`DatiContatto`, `DatiAttivita`) |
| Conseguenze | Gli oggetti restituiti dal core sono sicuri da condividere tra sessioni e non possono essere alterati dalla GUI |

**P4 – Factory**

| Elemento | Descrizione |
|---|---|
| Contesto | Il modulo `mplan-app` deve istanziare repository e gestore transazioni implementati in `mplan-persistence` |
| Problema | Permettere a `ConfigurazioneMPlan` di creare gli oggetti di persistenza senza conoscere jOOQ, il driver SQLite e le relative classi concrete (D2) |
| Forze | Occorre centralizzare la configurazione della persistenza limitando i punti da modificare in caso di cambio database (Q3) |
| Soluzione (ruoli e funzionamento) | `PersistenzaFactory` configura SQLite e jOOQ dall'URL del database, inizializza lo schema e crea `JooqContattoRepository`, `JooqAttivitaRepository`, `JooqRegistroRepository` e `GestoreTransazioniJooq`, restituendoli come interfacce di `mplan-core` |
| Differenze dal modello del corso | Nel modello del corso la factory realizza un'interfaccia `«Factory»` definita dal chiamante; avendo una sola persistenza, qui è una classe concreta senza interfaccia (con un secondo DB il nuovo modulo offrirà la propria factory, limitando le modifiche alla sola `ConfigurazioneMPlan`) |
| Conseguenze | jOOQ e JDBC restano confinati in `mplan-persistence`; `mplan-app` lavora solo con tipi del core e di `mplan-api` |

**Altri pattern**

| Pattern | Dove | Motivazione breve |
|---|---|---|
| Delegation | `ContattoServiceImpl.valida` delega a `Validatore<T>.valida`; i metodi `trova` dei servizi delegano al repository | Riusa il comportamento tramite associazione anziché ereditarietà, rispettando la Legge di Demetra e consentendo la sostituzione nei test |
| Adapter | I repository `Jooq…Repository` adattano l'API di jOOQ alle interfacce `*Repository` del core (con i mapper per convertire righe e record) | Permette al core di lavorare con i propri metodi e tipi (`aggiungi`, `trova`, `aggiorna`) senza dipendere da jOOQ (D6) |

*Nota su Singleton:* servizi, repository e factory esistono in una sola istanza perché gestiti da Spring (`@Bean` in `ConfigurazioneMPlan`, `@UIScope` per `Navigatore`), evitando il Singleton statico (`getInstance()`) che introduce stato globale e ostacola i test isolati (Q1).

### 3.4 Design della GUI

Per l'organizzazione interna della GUI si adotta lo stile **Model–View–Controller (MVC)** nella variante in cui **View e Controller sono strettamente accoppiati e realizzati dallo stesso oggetto** (van Vliet, 11.4, pag. 368). Ogni schermata è una classe Java (`@Route`) che estende un layout Vaadin, costruisce i componenti grafici e gestisce gli eventi utente, delegando il Modello al core tramite i servizi di `mplan-api` (P2). Poiché validazione e logica risiedono già dietro la facciata, separare un controller dedicato per ogni vista raddoppierebbe le classi senza beneficio. Gli elementi condivisi stanno in `ui.componenti`, mentre `LayoutPrincipale`, `Navigatore` e `GestoreErroriUI` supportano tutte le schermate.

**Navigazione.** Il `Navigatore` (`@UIScope`, un'istanza per scheda del browser) mantiene una pila degli indirizzi visitati e implementa `indietro()` riportando l'utente alla schermata di provenienza (o alla Home se la pila è vuota), come richiesto da GUI.1.1 (Figura 8.2 del Documento 3). Le rotte sono definite come costanti in `Navigatore` e referenziate nelle `@Route` delle schermate: `ui.navigazione` non importa `ui.schermate`, evitando dipendenze cicliche tra i due package.

### 3.5 Uso di Java

| Criterio (requisiti del corso) | Applicazione in MPlan |
|---|---|
| **Package (coesione, accoppiamento, assenza di cicli)** | Package organizzati per responsabilità con dipendenze unidirezionali (2.4, 3.2). Dove servirebbe un riferimento inverso si usano interfacce (`core.repository`) o costanti di rotta (`Navigatore`), prevenendo cicli tra package |
| **Visibilità e Information Hiding** | Campi `private` e ove possibile `final`; metodi `notifica…` `protected`; classi di utilità (`ControlliTesto`, `Testi`) package-private; classi non estensibili `final` e classi statiche con costruttore privato |
| **Astrazione (interfacce e classi astratte)** | Servizi, repository, `GestoreTransazioni` e `Validatore<T>` sono interfacce; `OsservabileAttivita` è classe astratta perché incapsula lo stato della lista osservatori |
| **Riuso (ereditarietà e polimorfismo con `@Override`)** | Ereditarietà usata solo per relazioni *is-a* (`AttivitaServiceImpl` estende `OsservabileAttivita`, schermate/componenti estendono layout Vaadin, eccezioni estendono `RuntimeException`); `@Override` su tutte le implementazioni e ridefinizioni |
| **Costrutti moderni di Java** | `record` per entità immutabili (P3); `enum` (`StatoAttivita`, `TipoContatto`, `TipoModifica`) con `EnumMap`/`EnumSet` in `RegoleStatoAttivita`; generici (`Validatore<T>`, `<T> T inTransazione(Supplier<T>)`); lambda, stream (`sorted`, `map`, `toList`) e `Comparator`; `Optional` nei metodi `trova`; `switch` con frecce (`case … ->`) |

### 3.6 Complessità ciclomatica

Si calcola la complessità ciclomatica di McCabe del metodo `trovaCausa` di `GestoreErroriUI` (D4), che cerca un tipo di eccezione lungo la catena delle cause. Il grafo del flusso di controllo ha un nodo per ogni istruzione o blocco e un arco per ogni passaggio possibile; per un metodo il grafo è uno solo (P = 1) e la complessità è M = E − N + 2P = E − N + 2.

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

Archi: 1→2; 2→3 (condizione vera) e 2→7 (falsa); 3→4 e 3→5; 4→8; 5→7 (`break`) e 5→6; 6→2; 7→8. Con 10 archi e 8 nodi si ottiene **M = 10 − 8 + 2 = 4** (pari alle 3 decisioni — il `while` e i due `if` — più 1). I quattro percorsi linearmente indipendenti sono: errore `null` (1-2-7-8); tipo trovato subito (1-2-3-4-8); eccezione che ha se stessa come causa (1-2-3-5-7-8); passaggio alla causa successiva (1-2-3-5-6-2-…).

Il valore è ampiamente sotto la soglia di 10 suggerita da McCabe.

### 3.7 Metriche del codice

Le metriche si misurano sul codice definitivo, insieme all'aggiornamento dei diagrammi delle classi, usando **STAN** (plug-in di Eclipse) e **SonarLint**.

| Livello | Metriche | Cosa si controlla |
|---|---|---|
| Package | Accoppiamento afferente ed efferente (Ca, Ce), instabilità (I), astrattezza (A), distanza dalla sequenza principale (D) | I package da cui dipendono gli altri (`api`, `core.repository`) devono essere stabili; GUI e `app` possono essere instabili, perché nessuno dipende da loro |
| Classi | WMC, DIT, NOC, CBO, RFC, LCOM | Classi troppo grandi o troppo accoppiate, in particolare servizi e schermate |
| Metodi | Complessità ciclomatica, righe di codice | Metodi da spezzare o da coprire con più test |
| Struttura | Cicli tra package e tra classi | Nessun ciclo (2.4, 3.5) |

*[Da completare: valori misurati sul codice definitivo con STAN e SonarLint, definizione della distanza dalla sequenza principale `D = |A + I − 1|` e commento critico dei risultati (LCOM ideale = 0, DIT influenzato dalla gerarchia Vaadin, correlazione delle metriche con LOC).]*
