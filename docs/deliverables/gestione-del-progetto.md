# MPlan – Gestione del progetto

**Documento 2 – Gestione del progetto** (Software Life Cycle, Configuration Management, Persone e organizzazione del team)
Corso di Ingegneria del Software, A.A. 2026/27

| Versione | Data | Modifiche |
|---|---|---|
| 0.1.0 | 15/10/2026 | Versione iniziale |
| 0.1.1 | 17/10/2026 | Aggiornamento rispetto al Project Plan, alla specifica dei requisiti e al modo di lavorare sulle issue |
| 0.1.2 | 18/10/2026 | Milestone dettagliate, sprint backlog in tabella, procedura di lavoro sulle issue |
| 0.1.3 | 18/10/2026 | Piccole correzioni e specificazione di MDA |
| 0.1.4 | 05/11/2026 | Sprint backlog aggiornato con gli sprint 3, 4, 5 e 6 |
| 0.1.5 | 12/11/2026 | Sprint backlog dello sprint 6 definito; stato dello sprint 5 aggiornato |
| 0.1.6 | 12/11/2026 | Sprint 6: controllo incrociato dei documenti completato da entrambi |
| 0.1.7 | 14/11/2026 | Etichette delle issue allineate a quelle usate su GitHub; tolto il rimando agli stati dei requisiti |
| 0.1.8 | 16/11/2026 | Sprint 6: package del core al posto di livelli; ID dei requisiti collegati ai commit tramite issue e branch (3.3, 3.4); attività svolte dai membri aggiornate (4.1); rimandi alla tabella dello sprint backlog corretti (2.2, 4.3) |
| 0.1.9 | 19/11/2026 | Chiusura dello sprint 6 e sprint backlog dello sprint 7; attività svolte dai membri aggiornate (4.1); piccole correzioni (2.4, 2.5, 3.1, 3.3) |
| 0.1.10 | 19/11/2026 | Sprint 7: GUI con Vaadin al posto di Swing (2.4) |
| 0.1.11 | 26/11/2026 | Sprint 8: Implementazione del codice |
| 0.1.12 | 30/11/2026 | Gestione di una change request con un diagramma di sequenza realizzato in StarUML (3.2, Figura 3.1) |
| 0.1.13 | 30/11/2026 | Differenze tra processo previsto ed effettivo (2.6) e stato della milestone M2 (2.3); sprint backlog dello sprint 8 aggiornato (2.4); generazione e scrittura del codice (2.5); valutazione dell'impatto nel flusso di lavoro (3.2); attività svolte dai membri e schema organizzativo (4.1, 4.2); comunicazione (4.4) |
| 0.1.14 | 03/12/2026 | Chiusura dello sprint 8 e sprint backlog dello sprint 9 (2.4) |
| 0.1.15 | 04/12/2026 | Figura 3.1 corretta: ritorno con nome di ogni chiamata sincrona, barre di attivazione e chiusura della issue come avviso all'assegnatario (3.2); diagramma di sequenza dell'applicazione completato nello Sprint 9 (2.4, 2.6); rimando alla generazione del codice nel Documento 4 (2.5); attività svolte (4.1) |
| 0.1.16 | 10/12/2026 | Chiusura dello sprint 9 e sprint backlog dello sprint 10 (2.4); diagrammi di attività e di comunicazione pianificati (2.6); attività svolte (4.1) |
| 0.1.17 | 17/12/2026 | Chiusura dello sprint 10 e sprint backlog dello sprint 11, con la prima release per il committente (2.4); diagrammi di attività e di comunicazione completati (2.6); attività svolte (4.1) |
| 0.1.18 | 23/12/2026 | Chiusura dello sprint 11 e sprint backlog dello sprint 12 (2.4); diagrammi dei package e dei componenti completati, settimana di Natale e slittamento delle milestone M4 e M5 (2.3, 2.6); attività svolte (4.1) |
| 0.1.19 | 23/12/2026 | Milestone M6: consegna finale dopo la manutenzione, con scadenza 08/01/2027 (2.3, 2.6); approccio MDA spiegato, con la figura del libro, e confrontato con quello seguito (2.5); regole sul ramo principale e sulla revisione (2.1, 2.2, 2.6, 3.2); strumenti aggiunti (3.1); passo della revisione chiarito (3.2); ID dei requisiti nelle issue (3.4); ripetizioni tolte (4.2, 4.4) |

> **Stato:** bozza. I punti segnati **[DA COMPLETARE]** sono ancora parziali o da confermare.

---

## Indice

1. Introduzione
2. Ciclo di vita del software
3. Configuration management
4. Persone e organizzazione del team

---

## 1. Introduzione

Questo documento descrive come il team gestisce lo sviluppo di **MPlan**: il processo seguito, gli strumenti con cui si tiene sotto controllo il codice e i documenti, e l'organizzazione del lavoro tra le persone.

---

## 2. Ciclo di vita del software

### 2.1 Processo seguito

Il team segue un approccio agile ispirato a **Scrum**, adattato a un gruppo di due persone, con iterazioni settimanali e rilascio incrementale (Project Plan, sezione 2.1). Il lavoro è diviso in **sprint** di una settimana, da un giovedì al giovedì successivo. Il giovedì il team si incontra di persona per pianificare lo sprint, fare il punto della situazione e iniziare il lavoro. All'inizio di ogni sprint ogni membro prende uno o più compiti come responsabile; al termine il lavoro è rivisto dall'altro membro, tranne piccole eccezioni (3.2).

### 2.2 Ruoli ed eventi di Scrum

| Ruolo | Chi | Compito |
|---|---|---|
| Product Owner / Customer Representative | Matteo Poli | Rappresenta le esigenze del committente (MP elettrica s.a.s.), decide le priorità dei compiti e dei requisiti |
| Scrum Master / Agile Coordinator | Michele Bisignano | Cura il rispetto del processo, gestisce la board Kanban e rimuove gli ostacoli |
| Sviluppatori | Entrambi i membri | Svolgono i compiti dello sprint |

| Evento o artefatto di Scrum | Come lo svolgiamo |
|---|---|
| Sprint planning | Ogni giovedì, nella sessione congiunta di tre ore (Project Plan, 2.2), si scelgono i compiti dello sprint e si assegnano le issue ai membri |
| Daily scrum | Allineamento quotidiano di 15 minuti, dalle 10:15 alle 10:30, compatibilmente con gli impegni accademici (Project Plan, 2.2) |
| Sprint review | Ogni giovedì si fa il punto sul lavoro svolto; inoltre il lavoro è rivisto dall'altro membro nella pull request (3.2) |
| Sprint retrospective | Svolta nella sessione del giovedì (Project Plan, 2.2) |
| Backlog | Come backlog si usa la specifica dei requisiti, ordinata con le priorità MoSCoW (Documento 3, sezione 6). Lo sprint backlog di ogni sprint è la tabella di 2.4, compilata man mano con i compiti scelti dalla specifica |

### 2.3 Milestone

Le milestone sono su GitHub con le loro scadenze (Project Plan, 2.3):

- **M0 – Setup del repository** (01/10/2026 – 08/10/2026): creazione e configurazione del repository GitHub, con la struttura delle cartelle `code/` e `docs/`, il `.gitignore`, la licenza MIT e il `README`.
- **M1 – Ingegneria dei requisiti** (08/10/2026 – 22/10/2026): intervista al committente e documenti che la raccolgono; specifica dei requisiti (Documento 3), con casi d'uso e diagramma UML in StarUML, pubblicata nel repository. Nello stesso periodo si produce anche il Project Plan.
- **M2 – Design** (22/10/2026 – 26/11/2026): tutti i diagrammi UML richiesti (casi d'uso, classi, stati, sequenza, comunicazione, attività, componenti, package) e il Documento di Design, con architettura (almeno due viste) e design pattern, nel repository e approvati dall'altro membro. Alla scadenza mancavano alcuni diagrammi, completati negli sprint successivi (2.6).
- **M3 – Sviluppo del codice** (19/11/2026 – 09/12/2026): i casi d'uso UC2–UC10 funzionano dall'interfaccia grafica; il codice, con una prima versione generata dal diagramma delle classi con StarUML e completata a mano, è unito in `main` e compila con Maven.
- **M4 – Sviluppo dei test** (19/11/2026 – 16/12/2026): test JUnit di unità superati e Documento di Testing con la descrizione dei test, la misura di copertura calcolata con JaCoCo e la tracciabilità requisito → test (specifica, 9.3).
- **M5 – Manutenzione** (16/12/2026 – 23/12/2026): una modifica applicata al software con la procedura di 3.2, test ancora superati e Documento di Maintenance, con le attività di refactoring svolte.
- **M6 – Revisione dei documenti e consegna** (23/12/2026 – 08/01/2027): dopo la manutenzione, revisione e controllo finale di tutti i documenti, tracciabilità controllata, release finale con tag `v1.0.0` e consegna finale al committente e al docente. La prima consegna al committente è la release 0.1.0 del 17/12/2026 (2.4). La release finale deve essere pronta almeno cinque giorni prima dell'appello (Project Plan, 13.1).

Lo sprint backlog di ogni sprint è una tabella, compilata all'inizio dello sprint scegliendo i compiti dalla specifica e aggiornata man mano.

### 2.4 Sprint Backlog

| Sprint | Periodo | Sprint backlog | Responsabile | Stato |
|---|---|---|---|---|
| Sprint 1 | 08/10/2026 – 15/10/2026 | Diagramma UML dei casi d'uso | Scrum Master | Completato |
| | | Specifica dei requisiti (Documento 3) | Product Owner | Completato |
| Sprint 2 | 15/10/2026 – 22/10/2026 | Project Plan (Documento 1) | Scrum Master | Completato |
| | | Gestione del progetto (Documento 2, questo documento) | Product Owner | Completato |
| Sprint 3 | 22/10/2026 – 29/10/2026 | Bozza leggera della struttura del diagramma delle classi | Product Owner | Completato |
| | | Controllo generale dei documenti | Scrum Master | Completato |
| Sprint 4 | 29/10/2026 – 05/11/2026 | Qualità del software nella specifica dei requisiti allineate a ISO/IEC 9126 (Documento 3, versione 0.3.2) | Product Owner | Completato |
| | | Obiettivi di qualità nel Project Plan allineati a ISO/IEC 9126 (Documento 1, versione 0.2.1) | Product Owner | Completato |
| | | Software Architecture (Documento 4, sezione 2) | Scrum Master | Completato |
| Sprint 5 | 05/11/2026 – 12/11/2026 | Macchine a stati finiti (Documento 3, sezioni 8.1 e 8.2) e loro realizzazione in StarUML | Product Owner | Completato |
| | | Creazione dello scheletro dei moduli Maven (file `pom.xml` e dipendenze), senza package né classi | Scrum Master | Completato |
| Sprint 6 | 12/11/2026 – 19/11/2026 | Diagramma delle classi di `mplan-core` (package repository, dominio e servizi) in StarUML, con la sua descrizione | Product Owner | Completato |
| | | Diagramma delle classi di `mplan-persistence` e dei suoi package, e inizializzazione di SQLite | Scrum Master | Completato |
| | | Controllo incrociato dei documenti prodotti finora, per trovare eventuali contraddizioni | Entrambi | Completato |
| Sprint 7 | 19/11/2026 – 26/11/2026 | Diagrammi delle classi di `mplan-api` e `mplan-app` in StarUML | Product Owner | Completato |
| | | Diagramma delle classi di `mplan-ui-vaadin` in StarUML | Scrum Master | Completato |
| | | Passaggio della GUI da Swing a Vaadin nei documenti e nei moduli Maven | Product Owner | Completato |
| Sprint 8 | 26/11/2026 – 03/12/2026 | Scrittura del codice | Product Owner e Scrum Master | Completato |
| | | Grafica dell'interfaccia, con selettore e validazione delle date | Scrum Master | Completato |
| | | Revisione della specifica dei requisiti (Documento 3) e di questo documento, allineati al codice e alla grafica | Product Owner | Completato |
| | | Diagramma di sequenza della change request in StarUML (3.2) | Product Owner | Completato |
| Sprint 9 | 03/12/2026 – 10/12/2026 | Modifiche al codice richieste dalla revisione dell'applicazione del 03/12/2026 (contatti, agenda e stati delle attività) | Scrum Master | Completato |
| | | Correzione dei documenti dopo le modifiche | Scrum Master | Completato |
| | | Revisione estetica della grafica dell'interfaccia | Scrum Master | Completato |
| | | Revisione delle modifiche e rimozione delle bozze delle schermate dalla specifica | Product Owner | Completato |
| | | Diagramma di sequenza dell'applicazione in StarUML (Documento 4, 1.1) e notazione corretta in quello della change request (3.2) | Product Owner | Completato |
| | | Completamento del Documento 4 (Design) | Product Owner | Prosegue nello Sprint 10 |
| Sprint 10 | 10/12/2026 – 17/12/2026 | Test JUnit di `mplan-app`, `mplan-api` e `mplan-core` (VIN.5) | Product Owner | Completato |
| | | Test JUnit di `mplan-persistence` e `mplan-ui-vaadin` (VIN.5) | Scrum Master | Completato |
| | | Diagramma di attività in StarUML (Documento 4, 1.3) | Product Owner | Completato |
| | | Diagramma di comunicazione in StarUML (Documento 4, 1.2) | Scrum Master | Completato |
| | | Revisione incrociata dei test | Entrambi | Completato |
| | | Rifinitura dei test dopo la revisione e la spiegazione del docente | Entrambi | Rimandata a uno sprint successivo |
| | | Aggiornamento del diagramma delle classi dopo le modifiche al codice | Scrum Master | Prosegue nello Sprint 11 |
| Sprint 11 | 17/12/2026 – 22/12/2026 | Prima release su GitHub per il committente (Project Plan, 13.2), versione 0.1.0 con installer per Windows: l'applicazione funziona, mentre il diagramma delle classi aggiornato e la rifinitura dei test entrano nella release successiva | Scrum Master | Completato |
| | | Aggiornamento del diagramma delle classi dopo le modifiche al codice | Scrum Master | Completato |
| | | Refactoring di `FormAttivitaView` per la metrica fuori soglia segnalata da STAN, con l'estrazione di `SezioneDatiAttivita` | Product Owner | Completato |
| | | Allineamento del diagramma delle classi al refactoring | Product Owner | Completato |
| | | Diagramma dei package in StarUML (Documento 4, 2.4), con verifica delle dipendenze in STAN | Product Owner | Completato |
| | | Diagramma dei componenti in StarUML (Documento 4, 2.5) | Scrum Master | Completato |
| | | Assistenza al committente nell'uso dell'applicazione durante la settimana, spiegandogli come funziona | Product Owner | Completato |
| Sprint 12 | 22/12/2026 – 31/12/2026 | Nuovo controllo di tutti i test JUnit e Documento di Testing (milestone M4) | Scrum Master | In corso **[DA COMPLETARE]** |
| | | Documento di Maintenance (milestone M5) | Product Owner | Completato |
| | | Revisione di tutti i documenti: coerenza tra loro, con la specifica e con il codice | Product Owner | Completato |
| Sprint 13 e successivi | Dal 31/12/2026, ogni giovedì | Da compilare all'inizio di ogni sprint | Assegnato a inizio sprint | **[DA COMPLETARE]** |

### 2.5 Approccio basato su modelli (MDA)

Il team segue in parte l'approccio **MDA** (*Model Driven Architecture*; van Vliet, 3.5). Nello sviluppo tradizionale il codice si scrive a mano a partire dal modello e la manutenzione si fa sul codice. Nell'MDA il codice si genera dal modello e anche la manutenzione si fa sul modello.

![Manutenzione sul codice e manutenzione sul modello](../uml/export/mda-van-vliet-figura-3-7.png)

*Figura 2.1 – A sinistra lo sviluppo tradizionale, con la manutenzione sul codice; a destra l'MDA, con la manutenzione sul modello (fonte: van Vliet, Figura 3.7).*

I modelli dell'MDA diventano via via più concreti, fino al codice:

| Modello | Cosa descrive | In MPlan |
|---|---|---|
| **CIM**, indipendente dal calcolo | I requisiti | Specifica dei requisiti e casi d'uso (Documento 3) |
| **PIM**, indipendente dalla piattaforma | Le funzioni del sistema, senza dettagli tecnici | Macchine a stati (Documento 3, 8.1 e 8.2) |
| **PSM**, specifico della piattaforma | Il sistema con i dettagli della tecnologia usata | Diagramma delle classi, con i tipi di Java, Vaadin e jOOQ (Documento 4, 3.1) |
| **Codice** | Il programma | Prima versione generata dal diagramma delle classi, poi completata a mano |

I diagrammi sono realizzati con StarUML v5.1.0. Il passaggio dal diagramma delle classi al codice è stato automatico: lo ha fatto **Javazzar**, un'estensione di StarUML (prima chiamata Rebel), che ha generato la struttura delle classi. I corpi dei metodi sono scritti dal team (Documento 4, 3.1).

Ci sono due differenze rispetto all'MDA completa:

- il passaggio da PIM a PSM, che dovrebbe essere automatico, è stato fatto a mano;
- il codice è stato generato una volta sola, il 26/11/2026. Da allora la manutenzione si fa sul codice, come a sinistra nella Figura 2.1, e poi si aggiornano i diagrammi e i documenti che ne parlano (Documento 6, sezione 5).

Per la scrittura del codice il team si è basato sulle proprie conoscenze e ha usato in modo mirato anche strumenti di intelligenza artificiale (AI), solo per facilitare il lavoro pratico: le scelte di progetto sono state prese dal team, che ha guidato e supervisionato l'uso di questi strumenti.

### 2.6 Differenze tra processo previsto ed effettivo

Il processo seguito è quello previsto dal Project Plan, con queste differenze:

| Aspetto | Previsto (Project Plan) | Effettivo |
|---|---|---|
| Daily scrum | Allineamento quotidiano di 15 minuti (2.2) | Svolto nella maggior parte dei giorni di lezione, non nel fine settimana né nella settimana delle prove parziali; quando non era possibile incontrarsi, il team si è allineato tramite messaggi |
| Incontro del giovedì e retrospettiva | Ogni settimana (2.2) | Svolti ogni settimana, tranne quella delle prove parziali e quella di Natale |
| Settimana di Natale | Sprint da giovedì a giovedì, con l'incontro del giovedì (2.1) | Per le festività il team si è potuto incontrare solo martedì 22/12/2026: quel giorno si è chiuso lo Sprint 11 e si è pianificato lo Sprint 12, con due giorni di anticipo. Nel resto della settimana ognuno ha lavorato sul proprio compito e l'allineamento si è svolto tramite messaggi |
| Board Kanban | Monitoraggio dell'avanzamento con issue e board (2.2) | Usata durante il progetto; in alcuni periodi l'aggiornamento non è stato puntuale |
| Revisione delle pull request | Revisione obbligatoria a ogni pull request (fino alla versione 1.0.1) | Svolta quasi sempre; per le modifiche minori l'approvazione è stata concordata direttamente tra i due membri, senza una revisione dettagliata. La regola è stata aggiornata nel Project Plan (9.2) |
| Richieste di modifica | Valutazione dell'impatto e approvazione di entrambi (12) | Svolte, nei commenti delle issue oppure di persona |
| Milestone M2 – Design | Tutti i diagrammi UML entro il 26/11/2026 (2.3) | Alla scadenza mancavano i diagrammi di sequenza dell'applicazione, comunicazione, attività, componenti e package, perché gli argomenti non erano ancora stati trattati a lezione. Il diagramma di sequenza è stato completato nello Sprint 9 (Documento 4, 1.1), quelli di comunicazione e di attività nello Sprint 10 (Documento 4, 1.2 e 1.3), quelli dei package e dei componenti nello Sprint 11 (Documento 4, 2.4 e 2.5) |
| Milestone M4, M5 e M6 | Documento di Testing entro il 16/12/2026, Documento di Maintenance entro il 23/12/2026 e consegna entro il 01/01/2027 (2.3) | I test JUnit sono stati scritti nello Sprint 10 e il refactoring indicato da STAN è stato svolto nello Sprint 11, ma i due documenti sono passati allo Sprint 12, insieme a un nuovo controllo di tutti i test. Il Documento di Maintenance è stato completato nello stesso sprint; Documento di Testing: **[DA COMPLETARE]**. La scadenza della consegna finale è passata all'08/01/2027 |
| Interfaccia grafica | Swing, scelta iniziale del team | Sostituita con Vaadin nello Sprint 7, in vista dell'uso futuro da cellulare (specifica dei requisiti, FUT.1; Documento 4, D7) |

---

## 3. Configuration management

### 3.1 Strumenti

| Strumento | Uso |
|---|---|
| GitHub | Versionamento del codice e dei documenti, issue, branch, pull request, revisioni e milestone |
| GitHub Projects | Kanban board per i compiti dello sprint (Project Plan, 2.2) |
| StarUML | Modelli UML; il file di progetto è nel repository |
| Eclipse e Maven | Sviluppo e gestione delle dipendenze |
| STAN | Plug-in di Eclipse per le metriche del codice e le dipendenze tra i package (Documento 4, 3.7) |
| JaCoCo | Copertura dei test, calcolata durante la build Maven |
| GitHub Actions | Esegue i test a ogni pull request e crea l'installer per Windows delle release |
| GitHub Desktop | Fetch, pull e push del repository |

Il repository è condiviso con il docente e con l'esercitatrice.

### 3.2 Flusso di lavoro

1. **Issue.** Per ogni compito, o richiesta di modifica, si crea una issue con un'etichetta di tipo, collegata a una milestone. Le etichette usate su GitHub sono `documentation`, per documenti e diagrammi UML, e `implementation`, per il codice. Una delle due persone ne è la responsabile; l'altra può lavorarci e dare consigli.
2. **Branch.** Si lavora sul branch della issue, il cui nome inizia con il numero della issue seguito da un nome breve (ad esempio `12-nome-del-branch`). Una persona può avere più issue, quindi più branch attivi contemporaneamente. Per una richiesta di modifica, prima di iniziare si valuta l'impatto su requisiti, UML, codice e test, nei commenti della issue o di persona.
3. **Commit.** Il lavoro è salvato con commit sul branch. Anche l'altro membro può aggiungerne, per piccole correzioni.
4. **Pull request.** Quando il lavoro è finito si apre una pull request verso il ramo principale e si indica l'altro membro come reviewer.
5. **Revisione.** Se servono correzioni, il reviewer le scrive nella pull request, il responsabile le fa sullo stesso branch e il reviewer ricontrolla; altrimenti approva. Il confronto può avvenire anche nei commenti della issue.
6. **Merge e chiusura.** Dopo l'approvazione la pull request è unita al ramo principale e la issue è chiusa.

![Diagramma di sequenza della gestione di una change request](../uml/export/mplan-sequence-change-request.jpg)

*Figura 3.1 – Gestione di una change request (diagramma di sequenza).* I due ruoli sono svolti dai membri del team e cambiano da una issue all'altra. Prima di modificare, l'assegnatario valuta l'impatto della richiesta su requisiti, UML, codice e test (Project Plan, 12). Il blocco `loop` si ripete finché il reviewer chiede correzioni; se non ne servono si passa subito all'approvazione. Ogni operazione che una persona fa su GitHub è una chiamata sincrona (punta piena) con il suo ritorno tratteggiato, che dice cosa restituisce GitHub; gli avvisi che GitHub manda alle persone sono messaggi asincroni (punta aperta).

Sul ramo principale `main` non si caricano modifiche direttamente: ogni modifica si fa sul branch di una issue ed entra in `main` con una pull request. La revisione dell'altro membro è richiesta quasi sempre; fanno eccezione le modifiche minori, per cui basta un accordo diretto tra i due membri.

### 3.3 Comandi usati

| Operazione | Comando |
|---|---|
| Aggiornare il workspace | `git pull` |
| Creare il branch di una issue | `git switch -c <numero>-<nome-del-branch>` |
| Registrare le modifiche | `git add <file>` e `git commit -m "<tipo: testo>"` |
| Caricare sul repository remoto le modifiche | `git push -u origin <branch>` |
| Rivedere, approvare e unire | pull request su GitHub |

In alternativa si può utilizzare l'applicativo GitHub Desktop con le sue azioni equivalenti.

### 3.4 Regole sul repository

- Codice e documenti sono in cartelle separate (`code/` e `docs/`).
- Il `.gitignore` esclude i file generati ma non il file `.project`.
- Il messaggio di commit ha la forma `tipo: testo` (ad esempio `docs: …` per i documenti). L'ID del requisito non si ripete nel commit: quando una modifica riguarda un requisito lo riporta la issue, a cui il commit è collegato tramite il branch (specifica dei requisiti, sezione 1.6).
- Le versioni significative sono identificate con tag Git; la release finale avrà il tag `v1.0.0` (Project Plan, 13.1).

### 3.5 Statistiche

| Dato | Valore |
|---|---|
| Commit per membro | **[DA COMPLETARE]** |
| Issue aperte / chiuse | **[DA COMPLETARE]** |
| Pull request aperte / unite | **[DA COMPLETARE]** |
| Revisioni svolte per membro | **[DA COMPLETARE]** |

### 3.6 Comunicazioni con il docente

Le richieste al docente si fanno con una issue a lui assegnata, come previsto dal regolamento: ad esempio l'approvazione del Project Plan, che va condiviso almeno un mese prima dell'esame.

---

## 4. Persone e organizzazione del team

### 4.1 Il team

| Membro | Ruolo in Scrum | Ruolo di sviluppo | Attività svolte |
|---|---|---|---|
| Matteo Poli | Product Owner / Customer Representative | Sviluppatore | Documenti: specifica dei requisiti (Documento 3), gestione del progetto (Documento 2), sezioni 1 e 3 del Design (Documento 4), Maintenance (Documento 6); revisione di tutti i documenti. Diagrammi: macchine a stati, diagrammi di sequenza, di attività e dei package, con l'analisi in STAN. Codice, diagramma delle classi e test JUnit di `mplan-core`, `mplan-api` e `mplan-app`; refactoring di `FormAttivitaView`. Assistenza al committente nell'uso dell'applicazione |
| Michele Bisignano | Scrum Master / Agile Coordinator | Sviluppatore | Documenti: Project Plan (Documento 1), sezione 2 del Design (Documento 4). Diagrammi: casi d'uso, di comunicazione e dei componenti. Codice, diagramma delle classi e test JUnit di `mplan-persistence` e `mplan-ui-vaadin`; grafica dell'interfaccia; release su GitHub con l'installer per Windows. **[DA COMPLETARE]** |

### 4.2 Schema organizzativo

Tra gli schemi organizzativi del libro di testo (van Vliet, capitolo 5) il team segue quello **agile** (*agile team*), organizzato con Scrum: due persone con uguali responsabilità, che si coordinano direttamente e decidono insieme, senza una gerarchia.

Di norma ogni compito ha un responsabile, ma entrambi possono contribuire alla stessa issue. I ruoli di Scrum (2.2) servono a organizzare il lavoro e non lo separano in modo rigido (Project Plan, 3.2).

### 4.3 Ripartizione del lavoro

Ogni sprint il lavoro si divide in compiti individuali, ciascuno con la propria issue, come nella tabella di 2.4. Un membro può svolgere più compiti nello stesso sprint.

### 4.4 Comunicazione

Oltre agli incontri previsti da Scrum (2.2), che si svolgono di persona in Università, il team si tiene in contatto con i messaggi e con i commenti delle issue e delle pull request su GitHub.
