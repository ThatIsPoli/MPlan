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
| 0.6.0 | 05/12/2026 | Allineamento al codice (branch `85-modifica-contatti`) e alla specifica 0.5.0: agenda multi-vista (`AgendaView`, `VistaAgenda`, `VistaSettimanaAgenda`, `VistaMeseAgenda`, `AgendaService.attivitaDelPeriodo`), salvataggio congiunto di dati e stato (`AttivitaService.modifica` a 4 parametri, `BarraStatoAttivita`, `DialogoAnnullamento`), validazione telefoni `+39` / 6–15 cifre e C.F./P.IVA aziende, nuove classi di supporto in core e ui, layout responsive (`GUI.1.3`), azioni rapide scheda contatto (`GUI.4.4`), nota su `NFR.8` (REST API non realizzata in v1) e tracciabilità aggiornata |

> **Stato:** bozza. Le sezioni 1, 2 e 3 sono compilate. Mancano le immagini dei diagrammi di comunicazione, di attività, dei package, dei componenti, di deployment e delle classi, il grafo del flusso di controllo (3.6) e i valori delle metriche (3.7): si aggiungono quando il codice è definitivo.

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

*Figura 1.1 – Creare un contatto azienda (UC2, diagramma di sequenza).* L'utente sceglie il tipo *azienda* (FUN.1.4): se codice fiscale e partita IVA sono già scritti e diversi il form li lascia separati, altrimenti usa un solo campo (primo `alt`). Al salvataggio il form chiama prima `valida()`: il validatore controlla ogni telefono (`loop`) e poi i codici in base al tipo (secondo `alt`). Se ci sono errori il form li mostra e si ferma (primo `break`, DAT.5). Altrimenti chiama `crea()`, che valida di nuovo e, se rifiuta i dati, lancia `ValidazioneException` (secondo `break`, D4). Il contatto è costruito e salvato con i suoi telefoni dentro una transazione (`critical`, D5); se per un'azienda è compilato un solo codice, viene copiato nell'altro campo (`opt`), quindi nel contatto creato codice fiscale e partita IVA coincidono (invariante su `nuovo`). Il messaggio che termina nel punto nero è la scrittura nel log: è un messaggio perso, perché il logger che lo riceve non fa parte del diagramma. Il ritorno alla schermata precedente è un'altra interazione, solo richiamata qui (`ref`): il form chiama `indietro()` del `Navigatore` (3.4).

Le linee di vita del servizio, delle transazioni e del repository sono le interfacce `ContattoService`, `GestoreTransazioni` e `ContattoRepository`, cioè i tipi che conosce chi le chiama; i loro metodi sono implementati da `ContattoServiceImpl`, `GestoreTransazioniJooq` e `JooqContattoRepository`. I messaggi scritti a parole (i controlli dei codici, la copia del codice e gli insert) riassumono alcune righe di codice dentro questi metodi. Il diagramma usa linee di vita con un attore, barre di attivazione, messaggi sincroni con il loro ritorno, asincroni (le azioni dell'utente e l'avviso finale), di creazione (l'oggetto `nuovo`) e persi (il log), i frammenti combinati `alt`, `loop`, `break`, `opt` e `critical`, un'invariante di stato (`{codiceFiscale = partitaIva}`) e un riferimento a un'altra interazione (`ref`). Sono numerati tutti i messaggi tranne i ritorni; ogni ritorno riporta il valore restituito oppure, per i metodi che non restituiscono niente, il loro effetto (per esempio `contatto inserito`). I due `break` coprono tutte le linee di vita, perché quando la loro condizione è vera salta tutto il resto dell'interazione.

Il diagramma realizza UC2 e mostra dove sono trattati i suoi requisiti: il tipo del contatto (FUN.1.4, DAT.1.7), i telefoni (DAT.1.4, `loop` del validatore), codice fiscale e partita IVA facoltativi e nel formato giusto (FUN.1.2, DAT.1.5, DAT.1.6, secondo `alt` e `opt`), i dati non validi (DAT.5, i due `break`) e il salvataggio persistente (FUN.15, `critical`). Per UC2 è il collegamento requisito → caso d'uso a cui rimanda la specifica (Documento 3, 9.3).

### 1.2 Annullare un'attività

*[Spazio riservato: diagramma di comunicazione, StarUML]*

Tra il diagramma di comunicazione e quello di temporizzazione si usa il primo: MPlan non ha vincoli di tempo da mostrare (nessun requisito in tempo reale, D1). Il diagramma mostrerà il salvataggio di un'attività annullata (UC10, FUN.12): dal form il salvataggio congiunto di dati e stato usa `AttivitaService.modifica(id, dati, ANNULLATA, motivo)` (mentre `annulla(id, motivo)` resta comunque nel contratto del servizio); il servizio in una transazione carica l'attività, controlla che la transizione sia ammessa (`RegoleStatoAttivita`), valida il motivo, salva la nuova versione e avvisa il registro delle modifiche, che scrive la voce con il motivo (FUN.13). È lo scambio di messaggi del pattern Observer (3.3), visto come collegamenti tra oggetti con i messaggi numerati.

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
| Decisione | Il core restituisce alla GUI entità di dominio **immutabili** (`Contatto`, `Attivita`), definite in `mplan-api` come record di Java (P3). Ogni cambiamento passa da un metodo del servizio. La GUI invia ciò che l'utente ha scritto in oggetti di input separati (`DatiContatto`, `DatiAttivita`), che possono contenere valori non validi. Le entità non contengono regole di validazione: il core le crea solo dopo aver validato i dati (D4) e il loro costruttore controlla soltanto che i campi obbligatori non siano `null` (`Objects.requireNonNull`), lanciando `NullPointerException` come per ogni errore di programmazione. Per l'agenda il core restituisce record immutabili `VoceAgenda` per il periodo richiesto (`AgendaService.attivitaDelPeriodo(da, a)`), con l'attività e il nome del contatto (GUI.7.1): la GUI non deve cercare il contatto di ogni attività |
| Stato | Approvato |
| Presupposti | Gli oggetti sono piccoli e la loro copia non pesa su NFR.3 |
| Alternative | Entità modificabili con setter; DTO che duplicano le entità |
| Motivazione | Un modulo compilato male può contenere valori non validi, un'entità creata dal core no: per questo l'input è separato. La GUI non può salvare un'entità costruita da sé, perché i servizi ricevono solo gli oggetti di input. Il controllo dei `null` nel costruttore impedisce che un errore nel core o nella persistenza crei un'entità incompleta e non blocca mai la lettura dei dati salvati, perché riguarda gli stessi campi che nello schema sono `NOT NULL`. Le regole di DAT.5 stanno solo nel validatore del core (D4), quindi i dati già salvati si rileggono anche se una regola cambia (Q2). Le transizioni di stato sono controllate in un solo punto del dominio (`RegoleStatoAttivita`, nel core), quindi nessun altro punto può aggirarle |
| Implicazioni | Due o tre classi in più; gli identificativi sono assegnati dal core, quindi un'entità non esiste mai senza id. Il servizio li genera con `UUID.randomUUID()` nel metodo `crea`: non serve un generatore iniettabile come il `Clock` (D9), perché nessuna regola dipende dal valore dell'id e nei test l'id si legge dall'entità restituita. L'unicità è garantita dalla chiave primaria della tabella, senza un controllo dei doppioni nel codice |

**D4 – Validazione e gestione degli errori**

| Elemento | Descrizione |
|---|---|
| Problema | Applicare DAT.5 in un solo punto e gestire i guasti della persistenza senza coinvolgere il core in JDBC (Q2, Q4) |
| Decisione | La validazione vive solo nel core. L'interfaccia del servizio (in `mplan-api`) offre un metodo `valida()` che valida senza salvare e restituisce gli errori **per campo** (`ErroreValidazione`: campo e motivo); il salvataggio usa lo stesso validatore, che i servizi ricevono come interfaccia (`Validatore<T>`) e non come classe concreta. In particolare `ValidatoreContatto` verifica lunghezze, telefoni (`+` iniziale e 6–15 cifre, spazi ignorati nel controllo duplicati) e coerenza di codice fiscale e partita IVA per le aziende. Se `crea` o `modifica` ricevono comunque dati non validi, o se `annulla` o `modifica(..., ANNULLATA, motivo)` ricevono un motivo vuoto o troppo lungo (DAT.3.1), il servizio lancia `ValidazioneException`, che contiene gli errori per campo e che la GUI mostra all'utente. Nella GUI restano soltanto il parsing sintattico `String → LocalDate/LocalTime` (`SelettoreData`, `LocalizzazioneDate`) — necessario perché `DatiAttivita` trasporta tipi già tipizzati — e un controllo anticipato del motivo nel dialogo di annullamento, fermo restando che il core è l'unico garante al salvataggio. Il core controlla anche che il contatto di una nuova attività esista (DAT.2.6): la regola si verifica con i test di unità sui repository in memoria (D8), quindi non può affidarsi alla chiave esterna del database. Le operazioni che la GUI non offre (attività su un contatto inesistente, modifica o transizione non ammessa di un'attività, FUN.6.2, FUN.6.3) sono errori di programmazione: il servizio lancia `IllegalArgumentException` o `IllegalStateException`, eccezioni standard di Java. I guasti della persistenza sono un'eccezione non controllata (`PersistenzaException`) che incapsula ogni errore di accesso ai dati (ad esempio `SQLException`). `ErroreValidazione`, `ValidazioneException` e `PersistenzaException` sono definiti in `mplan-api`, perché la GUI deve poterli leggere e intercettare |
| Stato | Approvato |
| Presupposti | I dati sono piccoli e la validazione è veloce |
| Alternative | Validazione anche nella GUI; eccezioni controllate; codici di errore |
| Motivazione | Un errore di validazione è un evento normale che la GUI sa mostrare, quindi è un risultato. Un guasto del database non è gestibile dal chiamante: serve solo annullare, avvisare e registrare, in un unico punto. Le eccezioni controllate legherebbero il JDBC al core |
| Implicazioni | Il compilatore non segnala gli errori non gestiti: si compensa con un solo gestore degli errori nella GUI (il gestore degli errori di Vaadin, D7), con i test dei guasti e con la transazione che in caso di errore esegue sempre il rollback. La GUI può mostrare gli errori durante la digitazione chiamando `valida()` |

**Altre decisioni**

| ID | Decisione | Motivazione breve |
|---|---|---|
| D5 | Transazioni come astrazione nel core, con implementazione nella persistenza (jOOQ e JDBC) | Atomicità senza che il core conosca `Connection` (Q4) |
| D6 | Accesso ai dati con jOOQ sopra il driver JDBC di SQLite, dietro l'interfaccia repository. Lo schema è descritto in un unico file `schema.sql` in `mplan-persistence`: Maven lo usa per generare le classi jOOQ (senza database acceso) e l'applicazione lo esegue al primo avvio per creare le tabelle | La logica non scrive SQL: le query sono codice Java con controllo dei tipi e le classi generate restano solo in `mplan-persistence`; una sola descrizione dello schema evita disallineamenti (Q6); JPA richiederebbe più studio e annotazioni |
| D7 | GUI web con Vaadin, usata dal browser dello stesso PC (scheda sotto la tabella) | Tutta la GUI in Java, nessun servizio da installare e la stessa interfaccia per cellulare e più dispositivi (FUT.1, FUT.2) |
| D8 | Test di unità sul core (repository in memoria) e test di integrazione su persistence (SQLite in memoria); collaudo manuale per la GUI | Verifica di logica e query SQL (Q1, Q3). La GUI contiene solo presentazione e si collauda con le prove d'uso della specifica (9.4); se resta tempo si aggiungono test JUnit delle schermate con i test di Vaadin senza browser |
| D9 | Orologio iniettabile (`Clock`) nei costruttori delle classi del core che usano la data (servizi delle attività e dell'agenda, registro delle modifiche) | Rende i test su date e agenda deterministici e indipendenti dall'ora del PC (Q1) |
| D10 | Pattern interno alla GUI: una classe per schermata, che fa da vista e da controllore; descritto nel Software Design (3.4) | Non è una decisione architetturale |

**D7 – GUI web con Vaadin**

| Elemento | Descrizione |
|---|---|
| Problema | Scegliere la tecnologia della GUI rispettando i vincoli del corso (VIN.1, VIN.3, NFR.6) senza precludere l'uso futuro da cellulare e più dispositivi (FUT.1, FUT.2) |
| Decisione | La GUI è un'applicazione web scritta in Java con Vaadin (Flow) in `mplan-ui-vaadin`. `mplan-app` avvia con Spring Boot un server web interno, in ascolto solo su `127.0.0.1`, utilizzato dal browser dello stesso PC |
| Stato | Approvato; sostituisce la scelta iniziale di Swing |
| Presupposti | Sul PC c'è un browser aggiornato (A2); un solo utente alla volta (A1) |
| Alternative | Swing (GUI desktop da riscrivere per FUT.1 e FUT.2); JSP o servlet Jakarta EE (richiedono HTML e JavaScript per le parti dinamiche) |
| Motivazione | Schermate e presentazione restano interamente in Java (VIN.1), Vaadin è tra le tecnologie web indicate dal corso e il server interno evita servizi esterni da installare (NFR.6, VIN.3). Il tema Aura integrato con `tema.css` (palette neutra chiara, font `Inter` locale e logo `icona.png`) realizza il layout responsive (`GUI.1.3`). Per FUT.1 e FUT.2 basterà esporre il server in rete e aggiungere l'accesso (FUT.3) senza riscrivere la GUI; analogamente, la separazione dietro `mplan-api` (D2) consente di affiancare in futuro un controller REST (`NFR.8`, non esposto nella v1) senza modificare il core |
| Implicazioni | Il server accetta connessioni solo dallo stesso PC (NFR.7, Q8). `MPlanApplication` avvia il server e `ConfigurazioneMPlan` crea e collega gli oggetti (D2), con le impostazioni in `application.properties`. Vaadin è dipendenza di `mplan-ui-vaadin` e Spring Boot di `mplan-app` (con `spring-boot-starter-log4j2` per mantenere log4j2). Le risorse frontend sono compilate in fase di build Maven, quindi sul PC del committente basta la JVM (Q6). All'avvio `AperturaBrowser` apre il browser sull'indirizzo locale dell'applicazione; il comando `chiudi` della Home (Tabella 8.2 della specifica) arresta il server e quindi l'applicazione, tramite l'interfaccia `ChiusuraApplicazione` di `mplan-api`, implementata da `ChiusuraApplicazioneImpl` in `mplan-app`. Il pattern interno alla GUI è descritto in 3.4 (D10) |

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
| **Esempi** | Modello a sette strati ISO OSI (libro, 11.4) |

*[Spazio riservato: diagramma dei componenti, StarUML]*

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
| NFR.8 | D1, D2 (predisposizione architetturale, non esposto in v1) |
| FUT.1, FUT.2, FUT.5–FUT.10 | D1, D2, D7 |
| VIN.4 | Librerie esterne (2.3) |

---

## 3. Software Design

Questa sezione descrive il design delle classi dentro i moduli della sezione 2: i diagrammi delle classi e la generazione del codice, l'organizzazione e i principi progettuali, i design pattern, la struttura della GUI, l'uso di Java, il calcolo della complessità ciclomatica e le metriche del codice.

### 3.1 Diagrammi delle classi e generazione del codice

Il modello `Mplan-class-diagram` del progetto StarUML contiene cinque diagrammi delle classi, uno per modulo Maven (`mplan-api`, `mplan-core`, `mplan-persistence`, `mplan-ui-vaadin`, `mplan-app`), con package, classi, interfacce, enum, record (stereotipo `«record»`), attributi/operazioni con visibilità e relazioni di generalizzazione, realizzazione, associazione e dipendenza.

Da questi diagrammi è stata generata la prima versione del codice Java con Javazzar, un'estensione di StarUML per la generazione del codice (26/11/2026, branch `79-generazione-codice-javazar`): per ogni classe, interfaccia ed enum dei diagrammi Javazzar ha prodotto il file con package, dichiarazione, campi e firme dei metodi, e in testa al file resta la sua intestazione. I file generati sono stati poi completati a mano: corpi dei metodi, import espliciti, Javadoc, campi `final` assegnati nel costruttore e annotazioni di Spring. Sono stati tolti i getter e i setter privati aggiunti dal generatore, e le classi con lo stereotipo «record» sono diventate record di Java.

Durante lo sviluppo alcune classi sono state aggiunte dopo la generazione e scritte a mano; l'elenco completo delle differenze rispetto a `docs/uml/mplan.mdj` è mantenuto in `docs/noteCodice/differenze-class-diagram.md` per guidare il riallineamento dei diagrammi delle classi quando il codice è definitivo. Le classi che jOOQ genera da `schema.sql` (D6) nel diagramma di `mplan-persistence` sono solo segnaposto.

*[Spazio riservato: diagrammi delle classi dei cinque moduli, StarUML. Le immagini si aggiungono quando il codice è definitivo, dopo aver riallineato i diagrammi al codice.]*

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

I pattern sono quelli del catalogo visto a lezione (Lethbridge e Laganière, *Object-Oriented Software Engineering*, capitolo 6). Ognuno è descritto con lo schema del libro (contesto, problema, forze e soluzione), a cui si aggiungono le differenze dal modello del corso e le conseguenze della scelta.

**P1 – Observer**

| Elemento | Descrizione |
|---|---|
| Contesto | Un servizio di dominio esegue operazioni che devono attivare azioni secondarie in altri componenti (come il registro delle modifiche, FUN.13) |
| Problema | Notificare modifiche, cambi di stato e annullamenti di un'attività senza accoppiare `AttivitaServiceImpl` alle classi che reagiscono |
| Forze | Occorre estendere facilmente le reazioni agli eventi mantenendo basso l'accoppiamento e garantendo l'atomicità nella stessa transazione (Q4) |
| Soluzione (ruoli e funzionamento) | `«Observable»`: classe astratta `OsservabileAttivita` (lista osservatori, `aggiungiOsservatore`, `notificaModifica`, `notificaCambioStato`, `notificaAnnullamento`). `«Observer»`: interfaccia `OsservatoreAttivita`. `AttivitaServiceImpl` estende `OsservabileAttivita`; `RegistroModifiche` implementa `OsservatoreAttivita` e scrive le voci con `RegistroRepository`. `ConfigurazioneMPlan` crea il servizio e gli aggiunge il registro con `aggiungiOsservatore`. Dopo aver salvato l'attività il servizio chiama il metodo `notifica…` adatto, che avvisa tutti gli osservatori. La creazione di un'attività non è notificata, perché il registro tiene traccia solo dei cambiamenti |
| Differenze dal modello del corso | Al posto di un solo metodo `update`, l'osservatore ha un metodo per ogni evento (`attivitaModificata`, `statoCambiato`, `attivitaAnnullata`): ognuno riceve i dati che gli servono, come lo stato precedente o il motivo, già con il loro tipo |
| Conseguenze | Il servizio conosce solo l'interfaccia `OsservatoreAttivita`: un altro osservatore si aggiunge in `ConfigurazioneMPlan` senza toccare il servizio. La notifica avviene nella stessa transazione del salvataggio, quindi attività e voce del registro si salvano insieme o non si salvano (Q4). La lista degli osservatori è una `CopyOnWriteArrayList`, perché il servizio è uno solo ed è usato da tutte le sessioni del browser |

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
| Differenze dal modello del corso | Nel modello del corso la factory realizza un'interfaccia `«Factory»` definita dal chiamante; avendo una sola persistenza, qui è una classe concreta senza interfaccia (con un secondo DB il nuovo modulo offrirà la propria factory, limitando le modifiche alla sola `ConfigurazioneMPlan`) |
| Conseguenze | jOOQ e JDBC restano confinati in `mplan-persistence`; `mplan-app` lavora solo con tipi del core e di `mplan-api` |

**Altri pattern**

| Pattern | Dove | Motivazione breve |
|---|---|---|
| Delegation | `ContattoServiceImpl.valida` delega a `Validatore<T>.valida`; i metodi `trova` dei servizi delegano al repository | Riusa il comportamento tramite associazione anziché ereditarietà, rispettando la Legge di Demetra e consentendo la sostituzione nei test |
| Adapter | I repository `Jooq…Repository` adattano l'API di jOOQ alle interfacce `*Repository` del core (con i mapper per convertire righe e record); `TraduttoreEccezioni` trasforma gli errori di jOOQ in `PersistenzaException` | Permette al core di lavorare con i propri metodi e tipi (`aggiungi`, `trova`, `aggiorna`) senza dipendere da jOOQ (D6) |

*Nota su Singleton:* servizi, repository e factory esistono in una sola istanza perché Spring chiama una sola volta ogni metodo `@Bean` di `ConfigurazioneMPlan`; il `Navigatore` esiste una volta per ogni scheda del browser (`@UIScope`). Le classi hanno un costruttore pubblico e nessun `getInstance()` statico: così i test creano istanze proprie con repository in memoria e un `Clock` fisso (Q1, D8, D9). Il corso stesso avverte che un singleton è in pratica una variabile globale.

### 3.4 Design della GUI

La sezione 2 ha rimandato a questa sezione il pattern interno alla GUI (D10).

**D10 – Una classe per schermata, che fa da vista e da controllore**

| Elemento | Descrizione |
|---|---|
| Problema | Organizzare le schermate Vaadin in modo semplice da capire e da modificare, sapendo che la logica sta tutta nel core (D1) |
| Decisione | Ogni schermata è una classe Java che estende un layout di Vaadin, ha una propria rotta (`@Route`) e riceve nel costruttore i servizi di `mplan-api` e il `Navigatore`. La classe costruisce i componenti e gestisce i loro eventi: legge i campi, chiama il servizio e mostra il risultato oppure gli errori sui campi (DAT.5). Le parti usate da più schermate sono componenti di `ui.componenti`, ad esempio `ElencoAttivita` per lo storico e per l'agenda, `VistaSettimanaAgenda` e `VistaMeseAgenda` per le viste di `AgendaView`, `SelettoreData` per l'inserimento e la selezione delle date e `EditorTelefoni` con riquadro prefisso (default `+39`); le parti legate ai form restano in `ui.schermate`, come `SezioneFiscaleContatto` (campo unificato `P.IVA / C.F.` per le aziende con fallback a due campi per dati storici discordanti) e `SupportoForm` (gestione errori sui campi e conferma di uscita su navigazione esterna via `BeforeLeaveObserver`). `BarraStatoAttivita` e `DialogoAnnullamento` mantengono il cambio di stato in bozza finché `FormAttivitaView` non esegue il salvataggio congiunto; `SchedaContattoView` espone le azioni rapide (`Clipboard` per l'indirizzo e link `tel:` sui telefoni, GUI.4.4). Tre classi servono a tutte le schermate: `LayoutPrincipale`, la cornice con la barra superiore; `Navigatore`, che porta da una schermata all'altra; `GestoreErroriUI`, l'unico gestore degli errori non intercettati (D4). Il foglio di stile `tema.css` assicura il layout responsive (`GUI.1.3`) |
| Stato | Approvato |
| Alternative | Model-View-Presenter, con una classe di presentazione separata per ogni schermata; Model-View-Controller con controller separati |
| Motivazione | Le schermate contengono solo presentazione: regole, validazione e accesso ai dati sono già dietro i servizi (P2). Una classe in più per ogni schermata raddoppierebbe le classi della GUI senza togliere logica dalle viste. È anche il modo in cui Vaadin organizza le schermate |
| Implicazioni | La GUI si collauda con le prove d'uso della specifica; se resta tempo si aggiungono test JUnit delle schermate con i test di Vaadin senza browser (D8) |

**Navigazione.** Il `Navigatore` è un oggetto di Spring con ambito `@UIScope`, cioè uno per ogni scheda del browser. Ha un metodo `vaiA…` per ogni schermata e tiene una pila con gli indirizzi delle schermate visitate: prima di aprire una schermata mette in cima quella attuale, e `indietro()` riapre l'ultima, oppure la Home se la pila è vuota (`indietroOppureScheda(idContatto)` ripiega sulla scheda contatto quando un'attività è aperta da indirizzo diretto). Memorizza inoltre `dataAgenda` e `vistaAgenda` (Giorno, Settimana o Mese), così tornando all'agenda da un'attività si ritrovano lo stesso periodo e la stessa vista (FUN.10.4). Il `Navigatore` apre le schermate dal loro indirizzo e non importa le loro classi: le rotte sono costanti del `Navigatore`, usate anche nelle `@Route` delle schermate, quindi `ui.navigazione` non dipende da `ui.schermate` e tra i due package non c'è un ciclo.

### 3.5 Uso di Java

Le prime cinque righe seguono i criteri con cui il corso valuta l'uso di Java; le ultime due riguardano eccezioni e concorrenza.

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
