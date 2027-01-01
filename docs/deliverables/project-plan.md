# MPlan – Project Plan

**Documento 1 – Project Plan** (Software Engineering Management)
Corso di Ingegneria del Software, A.A. 2026/27

| Versione | Data | Modifiche |
|---|---|---|
| 0.1.0 | 15/10/2026 | Prima bozza del Project Plan |
| 0.1.1 | 17/10/2026 | Correzione di alcune imprecisioni |
| 0.2.0 | 18/10/2026 | Rivisitazione integrale del documento |
| 0.2.1 | 24/10/2026 | Aggiunte le caratteristiche ISO/IEC 9126 mancanti negli obiettivi di qualità (9.1). |
| 0.2.2 | 05/11/2026 | Allineamento con la specifica dei requisiti (9.1), rimosso il riferimento alle consegne in 1.2, correzione di refusi. |
| 0.3.0 | 05/11/2026 | Aggiunta di log4j |
| 0.3.1 | 14/11/2026 | Moduli Maven precisati nei risultati attesi (1.3); etichette delle issue rimandate al Documento 2 (2.3). |
| 0.3.2 | 16/11/2026 | Aggiunto jOOQ per l'accesso ai dati (8.3, 10.1). |
| 0.3.3 | 19/11/2026 | GUI web con Vaadin e Spring Boot al posto di Swing (1.3, 6.4, 8.3, 10.1); sicurezza allineata alla specifica (9.1). |
| 1.0.0 | 19/11/2026 | Rimozione di contenuti superflui. Aggiunto Vaadin |
| 1.0.1 | 04/12/2026 | Sicurezza spostata sotto la funzionalità come nella ISO/IEC 9126; nella qualità in uso la sicurezza riguarda i danni al lavoro della ditta (9.1). |
| 1.0.2 | 23/12/2026 | Agenda con le tre viste (1.2); sintesi del progetto (1.5); revisione delle Pull Request con le eccezioni concordate e nessuna modifica diretta su `main` (2.2, 4.2, 5.3, 9.2); scadenza della M6 (2.3); strumenti aggiunti e versione di JUnit (10.1); durata e competenze (7); prima consegna al committente (13.2); ripetizioni tolte e termini chiariti (1.1, 4.1, 5.3, 6.4, 8.2, 8.4, 9.1). |
| 1.0.3 | 01/01/2027 | Revisione finale: intestazione uniformata agli altri documenti; deliverable resi indipendenti dai dettagli implementativi (1.3); consegna aggiornata con l'accettazione finale (13.1, 13.2); chiarita la revisione delle Pull Request (2.2, 4.2, 9.2) e i file `.project` (4.2); esito dei rischi (6.1, 6.2, 6.4); Javazzar in progettazione (8.2); qualità allineate alla specifica (9.1); risorse software aggiornate (10.1). |

---

## Indice

1. Introduction
2. Process Model
3. Organization of the Project
4. Standards, Guidelines and Procedures
5. Management Activities
6. Potential Risks
7. Staffing
8. Methods and Techniques
9. Quality Assurance
10. Resources
11. Budget and Schedule
12. Changes
13. Delivery

## 1. Introduction

### 1.1 Background e contesto

MPlan nasce nel corso di Ingegneria del Software (A.A. 2026/27). Il committente, MP elettrica s.a.s., esegue interventi presso clienti privati e cantieri. Oggi segna gli appuntamenti su un calendario, ma non ha uno strumento per tenere traccia di cosa è stato fatto, cosa resta da fare e quali materiali servono per le visite successive.

### 1.2 Obiettivi del progetto

1. Realizzare la versione 1 di MPlan: applicazione per PC (Windows) con archivio dati locale, per gestire clienti, cantieri e attività, con storico per contatto e agenda giornaliera, settimanale e mensile.
2. Consegnare entro gennaio 2027 i documenti e i diagrammi UML richiesti dal corso.
3. Applicare in modo documentato le tecniche del corso: requisiti, modellazione, progettazione, test, manutenzione e gestione del progetto.

### 1.3 Risultati attesi (Deliverable)

I principali risultati attesi sono:

- Applicazione MPlan funzionante per PC Windows (con archivio dati locale e interfaccia grafica per le funzionalità principali) e relativo codice sorgente.
- Suite di test automatici.
- Documentazione di progetto (Documenti 1–6) e modelli UML.
- Presentazione finale in formato PDF per l'esame orale.
- Release finale identificata dal tag Git `v1.0.0`, con installer per Windows.

### 1.4 Responsabili del progetto

I responsabili del progetto sono **Matteo Poli** e **Michele Bisignano**.

### 1.5 Sintesi

In circa tre mesi un team di due persone realizza, con un processo ispirato a Scrum, un'applicazione Java che permette a MP elettrica s.a.s. di sapere cosa è stato fatto e cosa resta da fare per ogni cliente. Lo stesso lavoro, con i suoi documenti, è il progetto d'esame del corso.

---

## 2. Process Model

### 2.1 Modello di sviluppo adottato

Il progetto adotta un approccio agile ispirato a **Scrum**, con iterazioni settimanali e rilascio incrementale delle funzionalità.

### 2.2 Organizzazione degli sprint

- **Durata dello sprint:** una settimana.
- **Incontro settimanale:** ogni giovedì, con una sessione congiunta di tre ore dedicata alla pianificazione, alla revisione del codice e alla retrospettiva.
- **Daily Scrum:** allineamento quotidiano di 15 minuti, dalle 10:15 alle 10:30, compatibilmente con gli impegni accademici dei componenti del team.
- **Gestione del lavoro:** assegnazione delle attività e monitoraggio dell'avanzamento tramite issue e board Kanban.
- **Revisione:** prima del merge ogni pull request è sempre controllata dall'altro membro, tramite review su GitHub oppure con controllo e accordo diretto tra i due componenti (9.2).
 
### 2.3 Milestone di progetto

Le milestone sono su GitHub con relativa scadenza. Le consegne settimanali sono **issue** assegnate alla milestone e classificate con un'etichetta di tipo (Documento 2, sezione 3.2).

| Milestone | Inizio | Scadenza | Si considera raggiunta quando |
| :--- | :--- | :--- | :--- |
| **M0** – Setup del repository | 01/10/2026 | 08/10/2026 | Creazione e configurazione del repository GitHub. |
| **M1** – Ingegneria dei requisiti | 08/10/2026 | 22/10/2026 | Specifica dei requisiti pubblicata nel repository. |
| **M2** – Design | 22/10/2026 | 26/11/2026 | Tutti i diagrammi UML e il Documento di Design sono nel repository e approvati dall'altro membro. |
| **M3** – Sviluppo del codice | 19/11/2026 | 09/12/2026 | UC2–UC10 funzionano da GUI; il codice è unito in `main` e compila con Maven. |
| **M4** – Sviluppo dei test | 19/11/2026 | 16/12/2026 | Test JUnit superati e Documento di Testing con tracciabilità. |
| **M5** – Manutenzione | 16/12/2026 | 23/12/2026 | Modifica applicata, test ancora superati e Documento di Maintenance. |
| **M6** – Revisione dei documenti e consegna | 23/12/2026 | 08/01/2027 | Revisione incrociata completata, tracciabilità controllata, consegna effettuata. |


---

## 3. Organization of the Project

### 3.1 Organizzazione di riferimento

- **Organizzazione accademica:** Università degli Studi di Bergamo.
- **Docenti di riferimento:** Prof. A. Gargantini e Dott.ssa S. Bonfanti.
- **Organizzazione utente:** MP elettrica s.a.s.
- **Referente operativo:** rappresentante dell'azienda coinvolto nell'elicitazione e nella convalida dei requisiti.

### 3.2 Ruoli nel team

**Matteo Poli**

- Product Owner / Customer Representative: raccolta e chiarificazione dei requisiti, definizione delle priorità e supporto alla validazione funzionale.
- Developer: implementazione delle funzionalità, test e documentazione.

**Michele Bisignano**

- Scrum Master / Agile Coordinator: coordinamento delle attività, gestione della board Kanban, monitoraggio dei vincoli temporali e accademici.
- Developer: implementazione delle funzionalità, test e documentazione.

Entrambi i componenti partecipano con un approccio paritetico allo sviluppo, alla progettazione, alle revisioni e alla stesura della documentazione.

---

## 4. Standards, Guidelines and Procedures

### 4.1 Convenzioni di codifica

Il codice Java deve rispettare le convenzioni di denominazione e formattazione comunemente adottate nell'ecosistema Java.

**Codice Java**:
- Classi e interfacce: `UpperCamelCase`.
- Metodi e variabili: `lowerCamelCase`.
- Costanti: `UPPER_SNAKE_CASE`.
- Packages: nomi in minuscolo.
- Attributi: visibilità privata, salvo necessità progettuali motivate.
- Commenti: Javadoc su tutti i membri ed elementi pubblici (classi, interfacce, metodi e costanti).
- Incapsulamento e information hiding: i dettagli interni non sono visibili fuori dalla classe o dal modulo.
- Una sola responsabilità per ogni classe e per ogni metodo.
- Gestione esplicita delle condizioni di errore e delle eccezioni.

### 4.2 Gestione del versionamento

Il codice e la documentazione vengono gestiti mediante Git e GitHub.

Le procedure adottate sono:

- Utilizzo di un branch dedicato per ogni issue: sul branch principale `main` non si caricano modifiche direttamente.
- Apertura di Pull Request per integrare le modifiche nel branch principale.
- Revisione sempre svolta dall'altro componente del team prima del merge, tramite review su GitHub oppure con controllo e accordo diretto (9.2).
- Esecuzione dei controlli di compilazione e test prima del merge.
- Aggiornamento della documentazione quando vengono modificate funzionalità, interfacce o architettura.
- Utilizzo di tag Git per identificare le versioni significative.

Il file `.gitignore` deve escludere i file temporanei e gli artefatti di compilazione, tra cui `target/` e `*.class`, senza escludere i file `.project` dei moduli Eclipse (escludendo invece un eventuale `.project` nella radice del repository). I file di configurazione del progetto necessari alla collaborazione devono essere versionati in modo consapevole.

### 4.3 Standard della documentazione

La documentazione viene mantenuta in formato Markdown all'interno del repository.

I principali riferimenti sono:

- IEEE 830 come riferimento per la struttura della specifica dei requisiti software.
- UML per la modellazione strutturale e comportamentale.

---

## 5. Management Activities

### 5.1 Gestione delle priorità

Le priorità vengono stabilite considerando:

- Rispetto della scadenza dell'esame.
- Completamento dei requisiti funzionali essenziali.
- Qualità della progettazione e della documentazione.
- Affidabilità della persistenza e dei test.


### 5.2 Monitoraggio dell'avanzamento

L'avanzamento viene monitorato mediante GitHub Projects, utilizzando issue e una board Kanban.

### 5.3 Verifica e chiusura delle attività

Le issue vengono chiuse dopo il completamento del lavoro e la verifica dei relativi criteri di accettazione.

La revisione settimanale consente di verificare gli incrementi realizzati, aggiornare la board e pianificare lo sprint successivo.

---

## 6. Potential Risks

### 6.1 Ampliamento incontrollato del perimetro (Scope Creep)

**Descrizione:** il dominio della gestione delle attività di una società può includere numerose funzionalità aggiuntive non necessarie agli obiettivi iniziali.

**Impatto:** ritardi, aumento della complessità e riduzione del tempo disponibile per test e documentazione.

**Mitigazione:** Assegnazione delle priorità con metodo MoSCoW in funzione del tempo residuo. **Esito:** rischio mitigato; le funzionalità non essenziali sono state classificate come *Won't* (Documento 3, sezione 7) e il solo requisito *Could* non realizzato (`FUN.14`) è rimasto fuori dalla v1.

### 6.2 Disallineamento tra modelli UML e codice

**Descrizione:** modifiche implementative possono rendere obsoleti i diagrammi di progettazione.

**Impatto:** documentazione non attendibile e maggiori difficoltà di manutenzione.

**Mitigazione:** aggiornamento dei diagrammi in caso di modifiche architetturali e controllo della coerenza durante le Pull Request. **Esito:** rischio mitigato; i diagrammi delle classi sono stati riallineati al codice dopo la stabilizzazione e dopo il refactoring di `FormAttivitaView` (Documento 6, sezione 5), producendo anche le versioni semplificate (Documento 4, 3.1).

### 6.3 Mancata validazione dei requisiti con il committente

**Descrizione:** presenza di dubbi e punti aperti sui requisiti non ancora formalmente chiariti e approvati dal committente.

**Impatto:** progettazione e sviluppo basati su assunzioni errate, con conseguente necessità di modifiche pesanti del codice e del design.

**Mitigazione:** risoluzione e chiarimento dei punti aperti entro l'apertura della milestone M3 – Sviluppo del codice. **Esito:** rischio mitigato; tutti i punti aperti sono stati risolti e la revisione dei requisiti con il committente ha avuto esito positivo il 12/11/2026.

### 6.4 Mancanza di familiarità con i framework

**Descrizione:** limitata esperienza pratica dei membri del team con alcune librerie Java, in particolare con Vaadin e Spring Boot, scelti per la GUI web, e con jOOQ, scelto per l'accesso ai dati (Documento 4, D6 e D7).

**Impatto:** rallentamento dello sviluppo, codice disordinato o poco manutenibile e potenziale mancato rispetto delle stime di tempo per l'interfaccia.

**Mitigazione:** mantenimento di un codice essenziale, studio individuale per colmare eventuali lacune e, all'inizio della M3, una prima schermata (la Home) collegata ai servizi, per verificare subito la configurazione di Vaadin e Spring Boot prima di scrivere le altre schermate. **Esito:** rischio mitigato; lo studio individuale e la verifica iniziale della Home collegata ai servizi hanno consentito di completare l'applicazione e i test entro la consegna.

---

## 7. Staffing

Il team è composto da due persone, presenti per tutta la durata del progetto, dal 01/10/2026 all'08/01/2027. I ruoli sono descritti in 3.2 e l'impegno stimato in 11.1.

Le competenze richieste sono la programmazione in Java, la modellazione UML e l'uso di Git. Vaadin, Spring Boot e jOOQ non erano conosciuti all'inizio: ogni membro li ha studiati per conto proprio durante il progetto (6.4).

---

## 8. Methods and Techniques

### 8.1 Analisi dei requisiti

I requisiti vengono elicitati mediante un'intervista strutturata al referente dell'organizzazione utente e successivamente formalizzati in un documento dedicato.

### 8.2 Progettazione

La progettazione viene realizzata utilizzando StarUML v5 (use case, class, state, activity, sequence, package, component, communication); dal diagramma delle classi viene generata una prima struttura del codice Java tramite l'estensione Javazzar (Documento 2, 2.5).

### 8.3 Implementazione

Il sistema viene implementato in Java, utilizzando Eclipse come ambiente di sviluppo, Apache Maven per la compilazione e la gestione delle dipendenze, SQLite per la gestione del database, jOOQ per l'accesso ai dati, Vaadin per la GUI web e Spring Boot per avviare il programma con il server web interno.


### 8.4 Controllo della configurazione

Versioni e modifiche si gestiscono con Git e GitHub, con le procedure descritte in 4.2 e 12.

---

## 9. Quality Assurance

### 9.1 Obiettivi di qualità

Gli obiettivi di qualità sono definiti secondo le caratteristiche di qualità del prodotto (ISO/IEC 9126-1) e della qualità in uso (ISO/IEC 9126-4) dello standard ISO/IEC 9126. I criteri di verifica sono nella sezione 10 del Documento 3.

**Funzionalità**

- *Accuratezza*: il sistema deve memorizzare correttamente ogni attività.
- *Adeguatezza*: il sistema deve soddisfare i requisiti specificati.
- *Integrità dei dati*: ogni operazione deve mantenere i dati coerenti e impedire modifiche incompatibili con le regole di business.
- *Sicurezza*: solo il team di lavoro del committente deve poter accedere ai dati; nella versione 1 i dati restano solo sul PC e l'applicazione accetta connessioni solo dallo stesso PC.

**Affidabilità**

- *Tolleranza ai guasti*: il sistema deve gestire gli input non validi e le condizioni di errore prevedibili senza terminazioni anomale non controllate.
- *Recuperabilità*: dopo una chiusura inattesa del programma i dati già salvati devono essere ancora presenti alla riapertura.

**Usabilità**

- *Apprendibilità*: gli utenti devono riuscire a usare le funzioni principali senza aiuto.
- *Operabilità*: creare un'attività deve richiedere pochi passaggi e poche informazioni da compilare.

**Efficienza**

- *Comportamento rispetto al tempo*: l'apertura della scheda di un contatto deve richiedere meno di 2 secondi con 5000 attività salvate in totale, anche se tutte dello stesso contatto (Documento 3, NFR.3).

**Manutenibilità**

- *Modificabilità*: l'architettura deve favorire la separazione delle responsabilità e il basso accoppiamento ricorrendo ad interfacce.
- *Testabilità*: le classi di dominio e i servizi devono poter essere verificati indipendentemente dall'interfaccia grafica e, quando possibile, dai dettagli del database.

**Portabilità**

- *Installabilità*: l'applicazione deve funzionare su Windows 11 offline, senza Java preinstallato né servizi esterni da installare (Documento 3, NFR.4, NFR.6).
- *Sostituibilità*: i componenti devono poter essere sostituiti attraverso interfacce dedicate.

**Qualità in uso**

- *Efficacia*: l'utente deve riuscire a registrare e a ritrovare ciò che ha fatto, eseguendo senza assistenza gli scenari principali dei casi d'uso.
- *Produttività*: registrare il lavoro deve costare poco tempo: creare un'attività dalla Home richiede al massimo 6 click e i casi d'uso UC6, UC7 e UC8 si completano in al massimo 2 minuti (Documento 3, NFR.1.1, NFR.1.2).
- *Sicurezza*: usare l'applicazione non deve causare danni al lavoro della ditta: un'attività registrata non deve andare persa né sparire dallo storico, perché serve per la fattura.
- *Soddisfazione*: il committente deve ritenere l'applicazione adatta al proprio lavoro e confermarlo all'accettazione finale (esito positivo del 31/12/2026, Documento 3, 12.3).

### 9.2 Organizzazione della qualità

La qualità viene verificata congiuntamente dai due componenti.

Chi sviluppa una modifica non è mai l'unico a controllarla: prima del merge ogni pull request viene sempre verificata dall'altro componente, tramite review registrata su GitHub oppure con controllo e accordo diretto tra i due membri (ad esempio in presenza sullo stesso PC o per modifiche minori). Le statistiche e le modalità effettive sono riportate nel Documento 2 (sezioni 2.6 e 3.5).

---

## 10. Resources

### 10.1 Risorse software

| Categoria | Strumento | Utilizzo |
| --- | --- | --- |
| Ambiente di sviluppo | Eclipse IDE | Scrittura, debug e verifica del codice Java |
| Linguaggio e runtime | Java Development Kit (JDK 27) | Compilazione ed esecuzione |
| Build automation | Apache Maven | Compilazione e gestione delle dipendenze |
| Modellazione | StarUML v5 | Creazione dei diagrammi UML |
| Generazione codice da UML | Javazzar | Estensione di StarUML per generare la struttura iniziale delle classi Java dal class diagram |
| Database | SQLite Database Engine | Persistenza relazionale embedded |
| Accesso ai dati | jOOQ | Query SQL scritte in Java, con classi generate dallo schema del database |
| Testing | JUnit 6.0.3 | Test di unità, di integrazione e delle schermate |
| Testing GUI | Vaadin Browserless Test | Test automatici di componenti e schermate Vaadin in JVM senza browser |
| Copertura dei test | JaCoCo | Misura di quanto codice è eseguito dai test |
| Metriche | STAN | Misure sul codice e dipendenze tra i package, da Eclipse |
| Versionamento | Git | Gestione delle versioni |
| Collaborazione | GitHub | Repository, issue, Pull Request e board Kanban |
| Automazione | GitHub Actions | Esecuzione dei test a ogni Pull Request e creazione dell'installer per Windows |
| Documentazione | Markdown | Redazione dei documenti tecnici |
| Logging | Apache Log4j 2 | Tracciamento eventi a runtime e gestione log applicativi |
| GUI | Vaadin | GUI web scritta in Java, usata dal browser del PC |
| Avvio e server web | Spring Boot | Avvio del programma e server web interno, raggiungibile solo dallo stesso PC |


### 10.2 Risorse umane

Le risorse umane sono costituite dai due sviluppatori del progetto, che condividono le attività di analisi, progettazione, implementazione, testing e documentazione.

### 10.3 Risorse economiche

Nessun costo previsto.

### 10.4 Risorse hardware

Un PC Windows 11 per sviluppatore.

---

## 11. Budget and Schedule

### 11.1 Allocazione dello sforzo

Il budget complessivo previsto, ripartito tra i due componenti del team, è indicato nella tabella.

| Area di attività | Percentuale | Ore stimate |
| --- | --- | --- |
| Analisi, specifica, modellazione e documentazione | 70% | 56 |
| Codifica Java, integrazione e test | 30% | 24 |
| **Totale** | **100%** | **80** |


### 11.2 Pianificazione temporale

Il progetto adotta sprint settimanali con pianificazione e revisione il giovedì.

Le attività sono organizzate secondo le milestone nella sezione 2.3 di questo documento. 

La pianificazione dettagliata degli sprint viene mantenuta su GitHub Projects ricorrendo alle issues. Il codice e la documentazione devono essere congelati almeno cinque giorni prima dell'appello.

---

## 12. Changes

Le richieste di modifica e i nuovi requisiti emersi durante lo sviluppo vengono gestiti in modo controllato.

La procedura prevede:

1. Apertura di una issue su GitHub con etichetta e creazione del relativo branch.
2. Valutazione dell'impatto: si indicano requisiti, UML, codice, test.
3. Approvazione da parte di entrambi i membri.
4. Implementazione e verifica attraverso Pull Request.
5. Aggiornamento dei documenti e dei diagrammi interessati.
6. Chiusura della issue.

---

## 13. Delivery

### 13.1 Consegna per l'esame

La consegna accademica comprende:

- Repository GitHub aggiornato.
- Release finale identificata dal tag `v1.0.0`, con installer per Windows.
- Codice sorgente Java e configurazione Maven.
- Documentazione tecnica completa.
- Diagrammi UML e relativi file sorgente StarUML.
- Suite di test JUnit 6 e copertura misurata con JaCoCo (report generabile con `mvn test` e riassunto nel Documento 5, sezione 3).
- Presentazione finale in formato PDF.

La release deve essere preparata almeno cinque giorni prima dell'appello.

Durante l'esame orale verrà effettuata una dimostrazione dal vivo delle funzionalità principali, accompagnata dalla presentazione del progetto e dall'esecuzione della suite di test, nel rispetto del limite di 20 minuti previsto.

### 13.2 Consegna al committente

La prima consegna a MP elettrica s.a.s. è la release `0.1.0` del 17/12/2026, con un installer per Windows, seguita dall'affiancamento sull'uso dell'applicazione (Documento 2, 2.4) e dall'accettazione finale con esito positivo il 31/12/2026 (Documento 3, 12.3). La consegna della release finale `v1.0.0` (stesso comportamento funzionale con il refactoring interno di manutenzione, Documento 6, 4.2, e installer per Windows) avviene il 07/01/2027, in chiusura della milestone M6 (2.3).

- **Installazione e configurazione**: installazione assistita sul dispositivo usato dal committente.
- **Formazione e affiancamento**: svolta con il committente dopo la prima consegna sulle operazioni principali (Documento 2, 2.4).
