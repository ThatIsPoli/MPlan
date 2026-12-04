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

> **Stato:** bozza. Le sezioni 1, 2 e 3 sono compilate. Mancano le immagini dei diagrammi di comunicazione, di attività, dei package, dei componenti, di deployment e delle classi, e i valori delle metriche (3.7): si aggiungono quando il codice è definitivo.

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

*Figura 1.1 – Creare un contatto azienda (UC2, diagramma di sequenza).* L'utente sceglie il tipo *azienda* (FUN.1.4): se codice fiscale e partita IVA sono già scritti e diversi il form li lascia separati, altrimenti usa un solo campo (primo `alt`). Al salvataggio il form chiama prima `valida()`: il validatore controlla ogni telefono (`loop`) e poi i codici in base al tipo (secondo `alt`). Se ci sono errori il form li mostra e si ferma (primo `break`, DAT.5). Altrimenti chiama `crea()`, che valida di nuovo e, se rifiuta i dati, lancia `ValidazioneException` (secondo `break`, D4). Il contatto è costruito e salvato con i suoi telefoni dentro una transazione (`critical`, D5); se per un'azienda è compilato un solo codice, viene copiato nell'altro campo (`opt`), quindi nel contatto creato codice fiscale e partita IVA coincidono (invariante su `nuovo`). Il messaggio che termina nel punto nero è la scrittura nel log, che non ha risposta. Il ritorno alla schermata precedente è un'altra interazione, solo richiamata qui (`ref`): il form chiama `indietro()` del `Navigatore` (3.4).

I messaggi sono i metodi di `FormContattoView`, `SezioneFiscaleContatto`, `ContattoServiceImpl`, `ValidatoreContatto`, `GestoreTransazioniJooq` e `JooqContattoRepository`; quelli scritti a parole (i controlli dei codici, la copia del codice e gli insert) riassumono alcune righe di codice dentro questi metodi. Il diagramma usa linee di vita con un attore, barre di attivazione, messaggi sincroni con il loro ritorno, asincroni (le azioni dell'utente e l'avviso finale), di creazione (l'oggetto `nuovo`) e persi (il log), i frammenti combinati `alt`, `loop`, `break`, `opt` e `critical`, un'invariante di stato (`{codiceFiscale = partitaIva}`) e un riferimento a un'altra interazione (`ref`). Sono numerati tutti i messaggi tranne i ritorni; ogni ritorno riporta il valore restituito oppure, per i metodi che non restituiscono niente, il loro effetto (per esempio `contatto inserito`).

Il diagramma realizza UC2 e mostra dove sono trattati i suoi requisiti: il tipo del contatto (FUN.1.4, DAT.1.7), i telefoni (DAT.1.4, `loop` del validatore), codice fiscale e partita IVA facoltativi e nel formato giusto (FUN.1.2, DAT.1.5, DAT.1.6, secondo `alt` e `opt`), i dati non validi (DAT.5, i due `break`) e il salvataggio persistente (FUN.15, `critical`). Per UC2 è il collegamento requisito → caso d'uso a cui rimanda la specifica (Documento 3, 9.3).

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

Le qualità seguono ISO/IEC 9126 e sono elencate in ordine di priorità. Secondo il metodo ADD (van Vliet, 11.2), per ciascuna è definito uno scenario con il relativo criterio di accettazione.


| ID | Caratteristica (ISO 9126) | Requisiti | Scenario (Stimolo e Contesto) | Risposta attesa (Criterio di verifica) |
|---|---|---|---|---|
| **Q1** | **Manutenibilità** *(Testabilità)* | NFR.5, VIN.5 | Esecuzione automatica dei test sui casi d'uso UC2–UC10 durante la build Maven. | Le funzioni su contatti, attività e agenda si eseguono da test JUnit senza avviare la GUI né accedere al disco, simulando date arbitrarie con `Clock` (D9). |
| **Q2** | **Manutenibilità** *(Modificabilità)* | NFR.5, VIN.1 | Modifica di un vincolo di validazione (DAT.5), estensione dell'interfaccia utente. | Si modifica un solo modulo: `mplan-core` per il vincolo di validazione, `mplan-ui-vaadin` per l'interfaccia; gli altri moduli rimangono invariati. |
| **Q3** | **Portabilità** *(Sostituibilità)* | NFR.5, VIN.3 | Sostituzione del motore di database embedded. | Si scrive un nuovo modulo Maven implementando le interfacce dei repository e delle transazioni; `mplan-api`, `mplan-core` e `mplan-ui-vaadin` rimangono invariati. |
| **Q4** | **Affidabilità** | NFR.2, FUN.15, DAT.5 | Chiusura forzata del programma subito dopo un salvataggio, oppure errore durante un'operazione di scrittura. | Alla riapertura tutte le attività salvate sono presenti (0 attività perse); un'operazione interrotta da un errore non lascia dati parziali (rollback della transazione). |
| **Q5** | **Efficienza** | NFR.3 | Apertura di una scheda contatto con uno storico di almeno 5.000 attività. | Tempo di risposta inferiore a 2,0 secondi su macchina di riferimento Windows 11 con database SQLite locale. |
| **Q6** | **Portabilità** *(Installabilità)* | NFR.4, NFR.6, VIN.3 | Installazione e primo avvio dell'applicazione su un PC Windows 11 con la sola JVM Java 27 installata e il browser già incluso nel sistema. | L'applicazione si avvia, crea automaticamente lo schema SQLite su file locale, apre l'interfaccia nel browser ed esegue i casi d'uso UC2–UC10, anche senza connessione a Internet. |
| **Q7** | **Funzionalità** | FUN.12.2, FUN.15.1, DAT.3.1 | Un utente richiede l'annullamento di un'attività già registrata. | L'attività non viene eliminata dal database; resta nello storico con stato `ANNULLATA`, motivo obbligatorio. |
| **Q8** | **Qualità in uso** | NFR.1, NFR.1.1, NFR.1.2, NFR.7 | L'utente crea una nuova attività (UC7) o gestisce gli errori di digitazione. | Il metodo `valida()` restituisce gli errori per singolo campo; nessun dato esce dalla macchina locale: il server interno accetta connessioni solo dall'indirizzo locale `127.0.0.1` (D7). |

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
| Decisione | Il sistema è diviso in cinque moduli Maven: `mplan-api` (contratto pubblico: interfacce dei servizi, entità, oggetti di input, errori ed eccezioni), `mplan-core` (implementazione dei servizi e interfacce dei repository), `mplan-persistence`, `mplan-ui-vaadin` e `mplan-app`. `mplan-ui-vaadin` dipende **solo** da `mplan-api` tra i moduli del progetto. Le dipendenze sono verificate dal compilatore |
| Stato | Approvato |
| Presupposti | Il team sa usare Maven con più moduli |
| Alternative | Un solo modulo Maven con cinque package, con le dipendenze verificate da un controllo automatico; quattro moduli, con la GUI che dipende da `mplan-core` |
| Motivazione | Con `mplan-api` il compilatore impedisce alla GUI sia di accedere al database (jOOQ, driver SQLite) sia di usare i repository: può usare solo i servizi. Le interfacce dei servizi permettono inoltre di testare la GUI con servizi finti |
| Implicazioni | Maggiore configurazione Maven. Tutto ciò che la GUI deve vedere, chiamare o intercettare (entità, input, `ChiusuraApplicazione`, `ErroreValidazione`, `ValidazioneException`, `PersistenzaException`) deve stare in `mplan-api`. La creazione e il collegamento degli oggetti (servizi, repository, transazioni) sono affidati alla classe di configurazione di Spring Boot `ConfigurazioneMPlan` nel modulo `mplan-app` (D7), che ottiene repository e transazioni da `PersistenzaFactory` di `mplan-persistence` senza usare jOOQ; `mplan-api`, `mplan-core` e `mplan-persistence` non usano Spring |

**D3 – Entità immutabili e dati di input separati**

| Elemento | Descrizione |
|---|---|
| Problema | Impedire che la GUI modifichi lo stato di contatti e attività aggirando le regole (FUN.6.2, FUN.6.3, FUN.12.2) |
| Decisione | Il core restituisce alla GUI entità di dominio **immutabili** (`Contatto`, `Attivita`), definite in `mplan-api` come record di Java. Ogni cambiamento passa da un metodo del servizio. La GUI invia ciò che l'utente ha scritto in oggetti di input separati (`DatiContatto`, `DatiAttivita`), che possono contenere valori non validi. Le entità non contengono regole di validazione: il core le crea solo dopo aver validato i dati (D4) e il loro costruttore controlla soltanto che i campi obbligatori non siano `null` (`Objects.requireNonNull`), lanciando `NullPointerException` come per ogni errore di programmazione. Per l'agenda il core restituisce un record immutabile `VoceAgenda`, con l'attività e il nome del contatto (GUI.7.1): la GUI non deve cercare il contatto di ogni attività |
| Stato | Approvato |
| Presupposti | Gli oggetti sono piccoli e la loro copia non pesa su NFR.3 |
| Alternative | Entità modificabili con setter; DTO che duplicano le entità |
| Motivazione | Un modulo compilato male può contenere valori non validi, un'entità creata dal core no: per questo l'input è separato. La GUI non può salvare un'entità costruita da sé, perché i servizi ricevono solo gli oggetti di input. Il controllo dei `null` nel costruttore impedisce che un errore nel core o nella persistenza crei un'entità incompleta e non blocca mai la lettura dei dati salvati, perché riguarda gli stessi campi che nello schema sono `NOT NULL`. Le regole di DAT.5 stanno solo nel validatore del core (D4), quindi i dati già salvati si rileggono anche se una regola cambia (Q2). Le transizioni di stato sono controllate in un solo punto del dominio (`RegoleStatoAttivita`, nel core), quindi nessun altro punto può aggirarle |
| Implicazioni | Due o tre classi in più; gli identificativi sono assegnati dal core, quindi un'entità non esiste mai senza id. Il servizio li genera con `UUID.randomUUID()` nel metodo `crea`: non serve un generatore iniettabile come il `Clock` (D9), perché nessuna regola dipende dal valore dell'id e nei test l'id si legge dall'entità restituita. L'unicità è garantita dalla chiave primaria della tabella, senza un controllo dei doppioni nel codice |

**D4 – Validazione e gestione degli errori**

| Elemento | Descrizione |
|---|---|
| Problema | Applicare DAT.5 in un solo punto e gestire i guasti della persistenza senza coinvolgere il core in JDBC (Q2, Q4) |
| Decisione | La validazione vive solo nel core. L'interfaccia del servizio (in `mplan-api`) offre un metodo `valida()` che valida senza salvare e restituisce gli errori **per campo** (`ErroreValidazione`: campo e motivo); il salvataggio usa lo stesso validatore, che i servizi ricevono come interfaccia (`Validatore<T>`) e non come classe concreta. Se `crea` o `modifica` ricevono comunque dati non validi, o se `annulla` riceve un motivo vuoto o troppo lungo (DAT.3.1), il servizio lancia `ValidazioneException`, che contiene gli errori per campo e che la GUI mostra all'utente. Il core controlla anche che il contatto di una nuova attività esista (DAT.2.6): la regola si verifica con i test di unità sui repository in memoria (D8), quindi non può affidarsi alla chiave esterna del database. Le operazioni che la GUI non offre (attività su un contatto inesistente, modifica o transizione non ammessa di un'attività, FUN.6.2, FUN.6.3) sono errori di programmazione: il servizio lancia `IllegalArgumentException` o `IllegalStateException`, eccezioni standard di Java. I guasti della persistenza sono un'eccezione non controllata (`PersistenzaException`) che incapsula ogni errore di accesso ai dati (ad esempio `SQLException`). `ErroreValidazione`, `ValidazioneException` e `PersistenzaException` sono definiti in `mplan-api`, perché la GUI deve poterli leggere e intercettare |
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
| Problema | Scegliere la tecnologia della GUI rispettando il regolamento del corso (VIN.1, VIN.3, NFR.6) senza chiudere la strada all'uso da cellulare e da più dispositivi (FUT.1, FUT.2) |
| Decisione | La GUI è un'applicazione web scritta in Java con Vaadin (Flow), nel modulo `mplan-ui-vaadin`. Il programma avvia con Spring Boot un server web interno, in ascolto solo sull'indirizzo locale `127.0.0.1`, e l'utente usa le schermate dal browser dello stesso PC. Ogni schermata è una classe Java con una propria rotta (`@Route`) e riceve nel costruttore i servizi di `mplan-api` |
| Stato | Approvato; sostituisce la scelta iniziale di Swing |
| Presupposti | Sul PC c'è un browser aggiornato (A2); un solo utente alla volta (A1) |
| Alternative | Swing (scelta iniziale: GUI desktop senza server, da rifare per FUT.1 e FUT.2); JSP o servlet di Jakarta EE (pagine in HTML, con JavaScript per le parti dinamiche come gli errori mostrati durante la digitazione) |
| Motivazione | Schermate e logica di presentazione si scrivono solo in Java (VIN.1) e Vaadin è tra le tecnologie web indicate dal corso. Un'interfaccia web si usa anche da cellulare e da altri dispositivi: per FUT.1 e FUT.2 basterà aprire il server alla rete e aggiungere l'accesso (FUT.3), senza riscrivere la GUI. Il server è dentro il programma, quindi non c'è alcun servizio da installare (NFR.6, VIN.3). La GUI continua a dipendere solo da `mplan-api` (D2, NFR.5) |
| Implicazioni | Il server accetta connessioni solo dallo stesso PC (NFR.7, Q8). `mplan-app` diventa un'applicazione Spring Boot: `MPlanApplication` avvia il server e `ConfigurazioneMPlan` crea e collega gli oggetti (D2), con le impostazioni in `application.properties`. Vaadin è una dipendenza di `mplan-ui-vaadin` e Spring Boot di `mplan-app`; Spring Boot registra i log con Logback, quindi si usa `spring-boot-starter-log4j2` per tenere log4j2. La build usa Node.js, che il plugin Maven di Vaadin scarica da solo: le schermate sono preparate durante la build e sul PC del committente basta Java (Q6). All'avvio `AperturaBrowser` apre il browser sull'indirizzo locale dell'applicazione; il comando `chiudi` della Home (Tabella 8.2 della specifica) arresta il server e quindi l'applicazione, tramite l'interfaccia `ChiusuraApplicazione` di `mplan-api`, implementata da `ChiusuraApplicazioneImpl` in `mplan-app`. La navigazione tra le schermate (GUI.1.1) usa le rotte di Vaadin; il pattern interno alla GUI è descritto in 3.4 (D10) |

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

Le versioni sono fissate nei `pom.xml`. Vaadin e Spring Boot si aggiungono ai `pom.xml` con il codice della GUI, nelle versioni compatibili con Java 27.

### 2.4 Vista a moduli

Punto di vista: **scomposizione e strati** (Tabella 11.3). Interessa a sviluppatori e manutentori.

| Modulo Maven | Package radice | Contenuto | Tipo | Dipende da |
|---|---|---|---|---|
| `mplan-api` | `it.mpelettrica.mplan.api` | Contratto pubblico: interfacce dei servizi, `ChiusuraApplicazione`, entità di dominio immutabili e `VoceAgenda` (record), oggetti di input, `ErroreValidazione`, `ValidazioneException`, `PersistenzaException` | gestore | nessun modulo |
| `mplan-core` | `it.mpelettrica.mplan.core` | Implementazione dei servizi, regole di dominio e validatore, interfacce dei repository e delle transazioni | computazionale | `mplan-api` |
| `mplan-persistence` | `it.mpelettrica.mplan.persistence` | Implementazione dei repository e delle transazioni con jOOQ e SQLite, `schema.sql`, creazione dello schema e `PersistenzaFactory` | memoria | `mplan-core`, `mplan-api` |
| `mplan-ui-vaadin` | `it.mpelettrica.mplan.ui` | Schermate Vaadin con le loro rotte (GUI.1) e loro logica di presentazione | controllore | `mplan-api` |
| `mplan-app` | `it.mpelettrica.mplan.app` | `MPlanApplication` (avvio con Spring Boot e server web interno), `ConfigurazioneMPlan` (creazione e collegamento degli oggetti), `ChiusuraApplicazioneImpl` (comando `chiudi`), `AperturaBrowser` e impostazioni in `application.properties` | controllore | tutti i moduli |

**Progetti Eclipse e struttura del repository:** ogni modulo è un progetto Maven e un progetto Eclipse (con il proprio `.project`), sotto la cartella `code/`; un POM padre li aggrega. I test di ogni modulo stanno in una cartella separata dai sorgenti (`src/test/java`), nella radice del repository non c'è alcun `.project` e i documenti stanno in `docs/` (VIN.2, VIN.8).

**Regole di dipendenza:** `mplan-ui-vaadin` → `mplan-api` ← `mplan-core` ← `mplan-persistence`; `mplan-app` → tutti.

**Cosa blocca il compilatore:** poiché `mplan-ui-vaadin` dipende solo da `mplan-api`, la GUI non può compilare riferimenti né al database (jOOQ, driver SQLite, `mplan-persistence`) né ai repository e alle altre classi di `mplan-core`: può usare solo le interfacce dei servizi e i tipi del contratto. Allo stesso modo `mplan-core` non può importare jOOQ né il driver SQLite, che sono dipendenze del solo `mplan-persistence`, né Vaadin o Spring Boot. JDBC (`java.sql`) fa parte del JDK e il compilatore non lo blocca: che resti in `mplan-persistence` si verifica con la revisione del codice.

*[Spazio riservato: diagramma dei package, StarUML]*

### 2.5 Vista componenti e connettori: stile a strati

Punto di vista: **componenti e connettori** (Tabella 11.4), descritto con lo schema degli stili della sezione 11.4. Interessa a sviluppatori e manutentori.

| Voce | Descrizione |
|---|---|
| **Stile** | A strati (*layered*), con visibilità limitata e inversione delle dipendenze: a runtime ogni strato chiama quello immediatamente inferiore tramite interfacce; in compilazione le dipendenze puntano verso `mplan-api` e `mplan-core` |
| **Problema** | Le funzioni si possono organizzare gerarchicamente in presentazione, logica e dati, con un solo verso di chiamata |
| **Contesto** | Applicazione in un solo processo sul PC, con un server web interno usato dal browser dello stesso PC; un solo utente alla volta (A1) |
| **Modello di sistema** | Il sistema è una gerarchia di tre strati. La GUI vede solo il contratto pubblico (`mplan-api`), implementato dal core; la persistenza non è chiamata dalla GUI e implementa interfacce definite nel core |
| **Componenti** | *Presentazione*: schermate Vaadin (Home, Form contatto, Scheda contatto, Form attività, Agenda giornaliera), eseguite nel server e mostrate dal browser, di tipo *controllore*. *Logica*: servizi dei contatti, delle attività e dell'agenda, dominio con le regole di stato e validatore, di tipo *computazionale*. *Persistenza*: repository con jOOQ e database SQLite, di tipo *memoria* |
| **Connettori** | Richieste HTTP all'indirizzo locale tra il browser e le schermate, gestite da Vaadin; chiamata di procedura tra presentazione e servizi (interfacce di `mplan-api`) e tra servizi e repository (interfacce di `mplan-core`); accesso ai dati con jOOQ e JDBC tra repository e SQLite |
| **Struttura di controllo** | Ogni azione dell'utente nel browser diventa una richiesta al server, che la esegue in modo sincrono attraverso schermate, servizi e repository; Vaadin esegue le richieste di una sessione una alla volta |
| **Varianti** | Visibilità limitata al solo strato adiacente. Qui la persistenza dipende dal core e non viceversa, a differenza dello strato classico |
| **Esempi** | Modello a sette strati ISO OSI (libro, 11.4) |


*[Spazio riservato: diagramma dei componenti, StarUML]*

### 2.6 Vista di allocazione: deployment

Punto di vista: **distribuzione** (Tabella 11.5), con le risorse hardware.

| Elemento | Descrizione |
|---|---|
| Nodo | Un PC con Windows 11 e un browser (A1, A2) |
| Processo | Una sola JVM (Java 27) che esegue il programma, formato dai package `app`, `api`, `core`, `persistence` e `ui`, con il server web interno di Spring Boot (D7) |
| Browser | Il browser del PC mostra le schermate e comunica con la JVM all'indirizzo locale |
| Dati | File del database SQLite nella cartella `MPlan` dell'utente, con il percorso in `application.properties` di `mplan-app` e senza percorsi assoluti nel codice (VIN.2) |
| Log | File di log in una cartella dell'applicazione, scritto da log4j2 |
| Comunicazioni | Solo tra il browser e la JVM sullo stesso PC, all'indirizzo `127.0.0.1`; nessuna connessione verso altri computer o verso Internet (NFR.6, NFR.7) |

*[Spazio riservato: diagramma di deployment, StarUML]*

### 2.7 Tracciabilità requisiti → architettura

| Requisito | Elemento architetturale |
|---|---|
| NFR.5, VIN.5 | D1, D2, D9; Q1 |
| NFR.2, FUN.15 | D4, D5, D6; Q4 |
| NFR.3 | D6; Q5 |
| NFR.4, NFR.6, NFR.7, VIN.3 | D7; vista di allocazione; SQLite |
| DAT.5, DAT.2.6 | D4 |
| FUN.6.2, FUN.6.3, FUN.12.2 | D3 |
| GUI.7.1 | D3 |
| VIN.1, VIN.2 | D2, D7; vista a moduli |
| FUT.1, FUT.2 | D7 |
| VIN.4 | Librerie esterne |

---

## 3. Software Design

Questa sezione descrive il design delle classi dentro i moduli della sezione 2: come sono nate dai diagrammi delle classi, come sono organizzate, quali design pattern applicano, com'è fatta la GUI e quali strumenti di Java usano. Chiude con il calcolo della complessità ciclomatica di due metodi e con le metriche del codice.

### 3.1 Diagrammi delle classi e generazione del codice

Il modello `Mplan-class-diagram` del progetto StarUML contiene cinque diagrammi delle classi, uno per modulo Maven: `mplan-api`, `mplan-core`, `mplan-persistence`, `mplan-ui-vaadin` e `mplan-app`. Ogni diagramma mostra i package del modulo con classi, interfacce, enum e record (questi ultimi con lo stereotipo «record»), i loro attributi e operazioni con la visibilità, e le relazioni di generalizzazione, realizzazione, associazione e dipendenza.

Da questi diagrammi è stata generata la prima versione del codice Java con Javazzar, un'estensione di StarUML per la generazione del codice (26/11/2026, branch `79-generazione-codice-javazar`): per ogni classe, interfaccia ed enum dei diagrammi Javazzar ha prodotto il file con package, dichiarazione, campi e firme dei metodi, e in testa al file resta la sua intestazione. I file generati sono stati poi completati a mano: corpi dei metodi, import espliciti, Javadoc, campi `final` assegnati nel costruttore e annotazioni di Spring. Sono stati tolti i getter e i setter privati aggiunti dal generatore, e le classi con lo stereotipo «record» sono diventate record di Java.

Durante lo sviluppo alcune classi sono state aggiunte dopo la generazione e scritte a mano; a sua volta il diagramma delle classi viene corretto per corrispondere al codice definitivo. Le classi che jOOQ genera da `schema.sql` (D6) nel diagramma di `mplan-persistence` sono solo segnaposto.

*[Spazio riservato: diagrammi delle classi dei cinque moduli, StarUML. Le immagini si aggiungono quando il codice è definitivo, dopo aver riallineato i diagrammi al codice.]*

### 3.2 Organizzazione delle classi

| Package | Classi principali | Responsabilità |
|---|---|---|
| `api` | `ContattoService`, `AttivitaService`, `AgendaService`; `Contatto`, `Attivita`, `VoceAgenda`, `ErroreValidazione` (record); `DatiContatto`, `DatiAttivita`; `StatoAttivita`, `TipoContatto`; `ValidazioneException`, `PersistenzaException`; `ChiusuraApplicazione` | Contratto tra la GUI e il resto del programma (D2, D3, D4) |
| `core.dominio` | `Validatore<T>`, `ValidatoreContatto`, `ValidatoreAttivita`, `RegoleStatoAttivita`, `OrdinamentoAttivita`, `VoceRegistro`, `TipoModifica` | Regole di validazione (DAT.5), transizioni di stato (FUN.6.3), ordine di storico e agenda, voci del registro delle modifiche |
| `core.repository` | `ContattoRepository`, `AttivitaRepository`, `RegistroRepository`, `GestoreTransazioni` | Interfacce verso la persistenza (D1, D5) |
| `core.servizi` | `ContattoServiceImpl`, `AttivitaServiceImpl`, `AgendaServiceImpl`, `OsservabileAttivita`, `OsservatoreAttivita`, `RegistroModifiche` | Casi d'uso: validano i dati, aprono la transazione, usano i repository e avvisano il registro |
| `persistence` | `PersistenzaFactory` | Punto d'ingresso del modulo: configura SQLite e jOOQ, crea lo schema, le transazioni e i repository |
| `persistence.infrastruttura` | `GestoreTransazioniJooq`, `ContestoTransazione`, `InizializzatoreSchema`, `TraduttoreEccezioni` | Transazioni, creazione delle tabelle, traduzione degli errori in `PersistenzaException` |
| `persistence.mapping`, `persistence.repository` | `ContattoMapper`, `AttivitaMapper`, `VoceRegistroMapper`; `JooqContattoRepository`, `JooqAttivitaRepository`, `JooqRegistroRepository` | Conversione tra righe delle tabelle e record; query con jOOQ |
| `ui.schermate` | Una classe per schermata: Home, Scheda contatto, Form contatto, Form attività, Agenda; `SezioneFiscaleContatto`, la parte del form contatto con codice fiscale e partita IVA (Figura 1.1) | Schermate e loro eventi (3.4) |
| `ui.componenti` | `ElencoAttivita`, `EditorTelefoni`, `BarraStatoAttivita`, `DialogoAnnullamento`, `SelettoreData` | Parti usate da più schermate |
| `ui.navigazione` | `Navigatore` | Passaggio da una schermata all'altra e ritorno a quella di provenienza (GUI.1.1) |
| `ui.infrastruttura` | `LayoutPrincipale`, `GestoreErroriUI`, `VistaErrore`, `VistaPaginaNonTrovata` | Cornice con la barra superiore, gestione degli errori (D4) |
| `app` | `MPlanApplication`, `ConfigurazioneMPlan`, `ChiusuraApplicazioneImpl`, `AperturaBrowser` | Avvio, creazione e collegamento degli oggetti, chiusura, apertura del browser (D7) |

Le dipendenze tra le classi seguono le regole della sezione 2.4. Ogni classe riceve nel costruttore gli oggetti con cui collabora, come interfacce, e nessuna crea da sé i servizi o i repository che usa: gli oggetti sono creati e collegati in un solo punto, `ConfigurazioneMPlan`.

### 3.3 Design pattern

I pattern sono quelli del catalogo visto a lezione (Lethbridge e Laganière, *Object-Oriented Software Engineering*, capitolo 6). Per ognuno si indicano il problema, le classi che hanno i ruoli del pattern e le conseguenze.

**P1 – Observer**

| Elemento | Descrizione |
|---|---|
| Problema | A ogni modifica, cambio di stato o annullamento di un'attività bisogna scrivere una voce nel registro delle modifiche (FUN.13), senza che il servizio delle attività dipenda dal registro |
| Ruoli | «Observable»: `OsservabileAttivita`, classe astratta con la lista degli osservatori, il metodo `aggiungiOsservatore` e i metodi `notificaModifica`, `notificaCambioStato` e `notificaAnnullamento`. «Observer»: l'interfaccia `OsservatoreAttivita`. L'osservato concreto è `AttivitaServiceImpl`, che estende `OsservabileAttivita`; l'osservatore concreto è `RegistroModifiche`, che scrive le voci con `RegistroRepository` |
| Funzionamento | `ConfigurazioneMPlan` crea il servizio e gli aggiunge il registro con `aggiungiOsservatore`. Dopo aver salvato l'attività il servizio chiama il metodo `notifica…` adatto, che avvisa tutti gli osservatori. La creazione di un'attività non è notificata, perché il registro tiene traccia solo dei cambiamenti |
| Differenze dal modello del corso | Al posto di un solo metodo `update`, l'osservatore ha un metodo per ogni evento (`attivitaModificata`, `statoCambiato`, `attivitaAnnullata`): ognuno riceve i dati che gli servono, come lo stato precedente o il motivo, già con il loro tipo |
| Conseguenze | Il servizio conosce solo l'interfaccia `OsservatoreAttivita`: un altro osservatore si aggiunge in `ConfigurazioneMPlan` senza toccare il servizio. La notifica avviene nella stessa transazione del salvataggio, quindi attività e voce del registro si salvano insieme o non si salvano (Q4). La lista degli osservatori è una `CopyOnWriteArrayList`, perché il servizio è uno solo ed è usato da tutte le sessioni del browser |

**P2 – Facade**

| Elemento | Descrizione |
|---|---|
| Problema | La GUI deve eseguire i casi d'uso senza conoscere validatori, transazioni, repository e osservatori del core |
| Ruoli | «Facade»: le interfacce `ContattoService`, `AttivitaService` e `AgendaService` di `mplan-api`, implementate in `core.servizi`. Dietro la facciata ci sono i validatori, `RegoleStatoAttivita`, `OrdinamentoAttivita`, i repository, `GestoreTransazioni` e il registro delle modifiche |
| Funzionamento | Per ogni azione dell'utente la schermata chiama un solo metodo del servizio, ad esempio `crea(dati)`; il servizio valida i dati, apre la transazione, costruisce l'entità, la salva e avvisa gli osservatori. La Figura 1.1 mostra questo percorso per la creazione di un contatto |
| Conseguenze | La GUI dipende solo da `mplan-api` (D2) e il compilatore le impedisce di usare le classi dietro la facciata. Il core può cambiare senza toccare la GUI (Q2) e, per provare le schermate, i servizi si possono sostituire con servizi finti |

**P3 – Immutable**

| Elemento | Descrizione |
|---|---|
| Problema | Le entità passano dal core alla GUI e alla persistenza: nessuno deve poterle cambiare aggirando le regole di stato e di validazione (D3) |
| Ruoli | Le entità `Contatto` e `Attivita` e gli altri dati restituiti dal core (`VoceAgenda`, `VoceRegistro`, `ErroreValidazione`), tutti record di Java |
| Funzionamento | I campi di un record sono `final` e si assegnano solo nel costruttore, che controlla i campi obbligatori; nessun metodo li cambia. `Contatto` copia la lista dei telefoni con `List.copyOf`, che crea una lista non modificabile. Per cambiare un'attività il servizio crea un nuovo record con i nuovi valori (ad esempio con `copiaConStato` in `AttivitaServiceImpl`) e salva quello |
| Conseguenze | Un'entità letta dalla GUI non può cambiare mentre la schermata la mostra e si può condividere tra sessioni senza sincronizzazione. I dati scritti dall'utente stanno invece in `DatiContatto` e `DatiAttivita`, che sono modificabili perché la GUI li collega ai campi del form (D3) |

**P4 – Factory**

| Elemento | Descrizione |
|---|---|
| Problema | `ConfigurazioneMPlan` deve ottenere repository e transazioni senza conoscere jOOQ, il driver SQLite e le classi che li usano (D2) |
| Ruoli | `PersistenzaFactory` crea gli oggetti e `ConfigurazioneMPlan` li richiede. Gli oggetti creati sono `JooqContattoRepository`, `JooqAttivitaRepository`, `JooqRegistroRepository` e `GestoreTransazioniJooq`, restituiti come interfacce del core |
| Funzionamento | Il costruttore della factory configura SQLite e jOOQ a partire dall'URL del database; `inizializzaSchema` crea le tabelle al primo avvio; `creaGestoreTransazioni`, `creaContattoRepository`, `creaAttivitaRepository` e `creaRegistroRepository` restituiscono gli oggetti, tutti collegati alla stessa configurazione |
| Differenze dal modello del corso | Nel modello del corso la factory realizza un'interfaccia «Factory» definita da chi chiede gli oggetti. Qui c'è una sola persistenza, quindi la factory è una sola classe concreta, senza interfaccia. Con un altro database (Q3) il nuovo modulo avrà la sua factory e in `ConfigurazioneMPlan` cambieranno solo i metodi che la creano e la usano |
| Conseguenze | Le classi di jOOQ e di JDBC restano in `mplan-persistence`: di questo modulo `mplan-app` usa solo `PersistenzaFactory`, che lavora con tipi del core e di `mplan-api` |

**Altri pattern**

| Pattern | Dove | Motivazione breve |
|---|---|---|
| Delegation | `ContattoServiceImpl.valida` chiama soltanto `valida` del validatore; i metodi `trova` dei servizi chiamano il metodo con lo stesso nome del repository | Il servizio usa il validatore senza ereditarlo. Il validatore arriva nel costruttore come interfaccia (D4), quindi nei test si può sostituire |
| Adapter | I repository `Jooq…Repository` adattano jOOQ alle interfacce dei repository del core, con i mapper che convertono righe e record; `TraduttoreEccezioni` trasforma gli errori di jOOQ in `PersistenzaException` | Il core chiama metodi con i propri nomi e tipi (`aggiungi`, `trova`, `aggiorna`) e non vede jOOQ (D6) |
| Singleton (non usato nella forma del corso) | Servizi, repository e factory esistono in una sola istanza perché Spring chiama una sola volta ogni metodo `@Bean` di `ConfigurazioneMPlan`; il `Navigatore` esiste una volta per ogni scheda del browser (`@UIScope`) | Le classi hanno un costruttore pubblico e nessun `getInstance()` statico: così i test creano istanze proprie con repository in memoria e un `Clock` fisso (Q1, D8, D9). Il corso stesso avverte che un singleton è in pratica una variabile globale |

### 3.4 Design della GUI

La sezione 2 ha rimandato a questa sezione il pattern interno alla GUI (D10).

**D10 – Una classe per schermata, che fa da vista e da controllore**

| Elemento | Descrizione |
|---|---|
| Problema | Organizzare le schermate Vaadin in modo semplice da capire e da modificare, sapendo che la logica sta tutta nel core (D1) |
| Decisione | Ogni schermata è una classe Java che estende un layout di Vaadin, ha una propria rotta (`@Route`) e riceve nel costruttore i servizi di `mplan-api` e il `Navigatore`. La classe costruisce i componenti e gestisce i loro eventi: legge i campi, chiama il servizio e mostra il risultato oppure gli errori sui campi (DAT.5). Le parti usate da più schermate sono componenti di `ui.componenti`, ad esempio `ElencoAttivita` per lo storico e per l'agenda; una parte usata da una sola schermata resta nel suo package, come `SezioneFiscaleContatto` per il form contatto (Figura 1.1). Tre classi servono a tutte le schermate: `LayoutPrincipale`, la cornice con la barra superiore; `Navigatore`, che porta da una schermata all'altra; `GestoreErroriUI`, l'unico gestore degli errori non intercettati (D4) |
| Stato | Approvato |
| Alternative | Model-View-Presenter, con una classe di presentazione separata per ogni schermata; Model-View-Controller con controller separati |
| Motivazione | Le schermate contengono solo presentazione: regole, validazione e accesso ai dati sono già dietro i servizi (P2). Una classe in più per ogni schermata raddoppierebbe le classi della GUI senza togliere logica dalle viste. È anche il modo in cui Vaadin organizza le schermate |
| Implicazioni | La GUI si collauda con le prove d'uso della specifica; se resta tempo si aggiungono test JUnit delle schermate con i test di Vaadin senza browser (D8) |

**Navigazione.** Il `Navigatore` è un oggetto di Spring con ambito `@UIScope`, cioè uno per ogni scheda del browser. Ha un metodo `vaiA…` per ogni schermata e tiene una pila con gli indirizzi delle schermate visitate: prima di aprire una schermata mette in cima quella attuale, e `indietro()` riapre l'ultima, oppure la Home se la pila è vuota. Così ogni form torna alla schermata da cui è stato aperto, come chiede GUI.1.1 (Figura 8.2 del Documento 3). Il `Navigatore` apre le schermate dal loro indirizzo e non importa le loro classi: le rotte sono costanti del `Navigatore`, usate anche nelle `@Route` delle schermate, quindi `ui.navigazione` non dipende da `ui.schermate` e tra i due package non c'è un ciclo.

### 3.5 Uso di Java

| Aspetto | Uso in MPlan |
|---|---|
| Interfacce e classi astratte | Servizi, repository, `GestoreTransazioni` e `Validatore<T>` sono interfacce: chi li usa non conosce l'implementazione. `OsservabileAttivita` è una classe astratta perché ha uno stato, la lista degli osservatori, che un'interfaccia non può avere |
| Ereditarietà e `@Override` | L'ereditarietà si usa solo dove c'è un vero legame "è un": `AttivitaServiceImpl` estende `OsservabileAttivita`, schermate e componenti estendono i layout di Vaadin, le eccezioni estendono `RuntimeException`. I metodi che implementano un'interfaccia o ridefiniscono un metodo hanno `@Override` |
| Visibilità | Campi `private` e, dove possibile, `final`; i metodi `notifica…` sono `protected`, quindi visibili solo alle sottoclassi; le classi di supporto (`ControlliTesto`, `Testi`) sono visibili solo nel loro package; le classi che non devono essere estese sono `final` e quelle con soli metodi statici hanno il costruttore privato |
| Record ed enum | Entità e risultati del core sono record (P3). Stati e tipi sono enum (`StatoAttivita`, `TipoContatto`, `TipoModifica`); la tabella delle transizioni di stato è una `EnumMap` di `EnumSet` (`RegoleStatoAttivita`) |
| Generici | `Validatore<T>` vale per contatti e attività; `<T> T inTransazione(Supplier<T>)` restituisce il risultato dell'operazione eseguita nella transazione con il suo tipo |
| Lambda, riferimenti a metodi e stream | L'operazione da eseguire nella transazione è una lambda (Figura 1.1); ordinamenti e conversioni usano gli stream (`sorted`, `map`, `toList`) e i `Comparator` di `OrdinamentoAttivita` |
| `Optional` | I metodi `trova` restituiscono `Optional` invece di `null`: chi chiama deve gestire il caso del contatto o dell'attività che non esiste |
| `switch` con frecce | Le scelte in base a un enum, ad esempio il testo di uno stato, usano lo `switch` con `case … ->`, senza `break` |
| Eccezioni | Solo eccezioni non controllate (D4): `ValidazioneException` e `PersistenzaException` di `mplan-api`; `IllegalArgumentException` e `IllegalStateException` di Java per gli errori di programmazione |
| Concorrenza | I servizi sono condivisi da tutte le sessioni e non hanno stato modificabile, salvo la lista degli osservatori (`CopyOnWriteArrayList`); il `Collator` per l'ordine della rubrica, che non è sicuro tra thread, si crea a ogni chiamata |
| Package | Le dipendenze tra package hanno un solo verso (2.4). Dove servirebbe un riferimento all'indietro si usa un'interfaccia (i repository del core) o un indirizzo (le rotte del `Navigatore`), così non si formano cicli |

### 3.6 Complessità ciclomatica

Si calcola la complessità ciclomatica di McCabe di due metodi di `GestoreErroriUI`, il gestore degli errori della GUI (D4). Il grafo del flusso di controllo ha un nodo per ogni istruzione o blocco e un arco per ogni passaggio possibile; per un metodo il grafo è uno solo (P = 1) e la complessità è M = E − N + 2P = E − N + 2.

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

*[Da completare: valori misurati sul codice definitivo]*
