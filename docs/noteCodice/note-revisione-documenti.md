# Note sulla revisione dei documenti (23/12/2026)

Queste note raccolgono le modifiche fatte ai documenti insieme al Documento 6: cosa c'era prima, cosa c'è ora e perché. I testi sono estratti dai file; i puntini (…) indicano le parti saltate.

I criteri seguiti sono:

- togliere le contraddizioni tra i documenti, e tra i documenti e il codice;
- controllare la specifica con i sette peccati di Meyer (van Vliet, 9.3.1), indicati nella colonna "Perché";
- togliere le ripetizioni e i dettagli inutili;
- non citare numeri di issue, branch e pull request: sono stati tolti anche dalle tabelle delle versioni dei Documenti 3 e 4;
- usare immagini per gli schemi, salvate in `docs/uml/export/`;
- segnare con la sigla DA COMPLETARE le parti ancora parziali o da confermare.

---

## 1. Documento 1: Project Plan

| Dove | Prima | Dopo | Perché |
|---|---|---|---|
| 1.1 Contesto | e oggi non ha uno strumento per tenere traccia di cosa è stato fatto | Oggi segna gli appuntamenti su un calendario, ma non ha uno strumento per tenere traccia di cosa è stato fatto | Il Documento 3 dice che usa un calendario: si contraddicevano |
| 1.2 Obiettivi | con storico per contatto e agenda giornaliera. | con storico per contatto e agenda giornaliera, settimanale e mensile. | L'agenda ha tre viste |
| 1.5 Sintesi | Realizzazione di un applicativo al fine di supportare la schedulazione del lavoro della società MP elettrica s.a.s. | In circa tre mesi un team di due persone realizza, con un processo ispirato a Scrum, un'applicazione Java che permette a MP elettrica s.a.s. di sapere cosa è stato fatto e cosa resta da fare per ogni cliente. | Ripeteva la 1.1; il libro chiede una vera sintesi |
| 2.2 Revisione | revisione incrociata ad ogni pull request. | revisione incrociata delle pull request, tranne piccole eccezioni concordate (9.2). | È come abbiamo lavorato davvero |
| 2.3 Milestone M6 | 23/12/2026 · 01/01/2027 | 23/12/2026 · 08/01/2027 | Su GitHub la scadenza era già l'08/01/2027: ora coincidono |
| 4.1 Codice | Incapsulamento e information hiding applicati in modo rigoroso. | Incapsulamento e information hiding: i dettagli interni non sono visibili fuori dalla classe o dal modulo. | "Rigoroso" non si può verificare |
| 4.1 Codice | Metodi e classi con responsabilità chiare e ben definite. | Una sola responsabilità per ogni classe e per ogni metodo. | Frase vaga |
| 4.2 Branch | Utilizzo di branch dedicati per lo sviluppo delle funzionalità. | Utilizzo di un branch dedicato per ogni issue: sul branch principale `main` non si caricano modifiche direttamente. | Regola sul main uguale in tutti i documenti |
| 4.2 Revisione | Revisione obbligatoria da parte dell'altro componente del team. | Revisione da parte dell'altro componente del team, tranne piccole eccezioni concordate (9.2). | Coerente con la 2.2 |
| 5.3 Monitoraggio | Le Pull Request vengono sottoposte a revisione da parte dell'altro componente del team. La revisione settimanale | La revisione settimanale consente di verificare gli incrementi realizzati | Ripetizione: la regola è già in 2.2, 4.2 e 9.2 |
| 6.4 Rischi | in particolare con Vaadin e Spring Boot, scelti per la GUI web (Documento 4, D7). | in particolare con Vaadin e Spring Boot, scelti per la GUI web, e con jOOQ, scelto per l'accesso ai dati (Documento 4, D6 e D7). | Coerente con lo Staffing |
| 7 Staffing | Il team è composto da due persone, con l'impegno stimato in 11.1. | Il team è composto da due persone, presenti per tutta la durata del progetto, dal 01/10/2026 all'08/01/2027. … Le competenze richieste sono la programmazione in Java, la modellazione UML e l'uso di Git. | Il libro chiede anche durata e competenze |
| 8.2 Progettazione | component, communication/timing). | component, communication). | Abbiamo scelto il diagramma di comunicazione |
| 8.4 Implementazione | Git e GitHub vengono utilizzati per gestire versioni, modifiche e integrazione del codice. | Versioni e modifiche si gestiscono con Git e GitHub, con le procedure descritte in 4.2 e 12. | Ripeteva altre sezioni |
| 9.1 Integrità | durante qualsiasi operazione deve essere preservata la coerenza dei dati e impedire modifiche | ogni operazione deve mantenere i dati coerenti e impedire modifiche | Frase corretta nella forma |
| 9.1 Apprendibilità | le persone del team devono riuscire a usare le funzioni principali | gli utenti devono riuscire a usare le funzioni principali | "Team" sembrava indicare noi due |
| 9.1 Tempi | meno di 2 secondi con almeno 5000 attività salvate. | meno di 2 secondi con 5000 attività salvate in totale (Documento 3, NFR.3). | Stessa soglia in tutti i documenti |
| 9.2 Controlli | La persona che sviluppa una modifica non può essere l'unico revisore della relativa Pull Request. | Fanno eccezione le modifiche minori, per cui basta un accordo diretto tra i due componenti. | Review quasi sempre richiesta |
| 10.1 Strumenti | Testing · JUnit 5 · Test unitari e di integrazione | Testing · JUnit 6.0.3 · Test di unità, di integrazione e delle schermate | Versione reale; mancavano i test delle schermate |
| 10.1 Strumenti | *(non c'era)* | Copertura dei test · JaCoCo · … · Metriche · STAN · … · Automazione · GitHub Actions | Li usiamo, ma non erano elencati |
| 13.1 Consegna | Suite di test JUnit 5 e report | Suite di test JUnit 6 e report | Versione reale |
| 13.2 Consegna al committente | è prevista come attività distinta dalla consegna accademica e subordinata alla disponibilità di un pacchetto eseguibile verificato. | La prima consegna a MP elettrica s.a.s. è la release 0.1.0 del 17/12/2026, con un installer per Windows. La consegna finale avviene dopo la manutenzione, nella milestone M6 (2.3). | La prima consegna è già avvenuta |
| 13.1 Copertura | report di copertura, se generato. | report di copertura generato da JaCoCo. | JaCoCo lo genera a ogni esecuzione dei test, e il docente chiede una misura di copertura |
| 13.1 Presentazione | in formato PPTX o PDF. | in formato PDF. | Scelta fatta |

## 2. Documento 2: Gestione del progetto

| Dove | Prima | Dopo | Perché |
|---|---|---|---|
| 2.1 Processo | al termine di ogni compito il lavoro è rivisto dall'altro membro. | al termine il lavoro è rivisto dall'altro membro, tranne piccole eccezioni (3.2). | Review quasi sempre richiesta |
| 2.2 Backlog | ordinata con le priorità MoSCoW (sezione 6). | ordinata con le priorità MoSCoW (Documento 3, sezione 6). | Rimando che non diceva a quale documento |
| 2.3 Milestone M2 | sequenza, comunicazione o timing, attività | sequenza, comunicazione, attività | Abbiamo scelto il diagramma di comunicazione |
| 2.3 Milestone M6 | (23/12/2026 – 01/01/2027): revisione incrociata di tutti i documenti | (23/12/2026 – 08/01/2027): dopo la manutenzione, revisione e controllo finale di tutti i documenti … consegna finale al committente e al docente. | La consegna finale viene dopo la manutenzione e il controllo dei documenti |
| 2.4 Sprint backlog | Dagli sprint di sviluppo ogni compito cita gli ID dei requisiti che realizza. | *(tolto)* | Non era vero: molti compiti non li citano |
| 2.5 MDA | Per questo progetto utilizziamo il modello MDA basato sullo sviluppo della documentazione in maniera circolare. | Il team segue in parte l'approccio MDA (Model Driven Architecture; van Vliet, 3.5). Nello sviluppo tradizionale il codice si scrive a mano a partire dal modello e la manutenzione si fa sul codice. | Non diceva cos'è l'MDA né come l'abbiamo usata |
| 2.5 Figura e modelli | *(non c'era)* | Figura 2.1 – A sinistra lo sviluppo tradizionale, con la manutenzione sul codice; a destra l'MDA, con la manutenzione sul modello (fonte: van Vliet, Figura 3.7). | Figura del libro e tabella CIM, PIM, PSM e codice con gli esempi di MPlan |
| 2.5 Rigenerazione | ed infine ricreare il codice. | il codice è stato generato una volta sola, il 26/11/2026. Da allora la manutenzione si fa sul codice | Con Javazzar il codice è stato generato una volta sola |
| 2.6 Revisione | Svolta di norma; per le modifiche minori | Svolta quasi sempre; per le modifiche minori … La regola è stata aggiornata nel Project Plan (9.2) | Spiega la differenza tra previsto ed effettivo |
| 2.6 Milestone M2 | che si realizzano man mano che gli argomenti sono trattati a lezione. | perché gli argomenti non erano ancora stati trattati a lezione. | Ora sono finiti: è il motivo del ritardo |
| 2.6 Milestone M6 | Milestone M4 e M5 | La scadenza della consegna finale è passata all'08/01/2027 | Registra lo spostamento |
| 3.1 Strumenti | (Project Plan, 2.1) | (Project Plan, 2.2) | Rimando sbagliato |
| 3.1 Strumenti | *(non c'era)* | STAN · Plug-in di Eclipse per le metriche del codice … · JaCoCo · … · GitHub Actions | Strumenti usati ma non elencati |
| 3.2 Passo 5, revisione | se non servono commenti, si completa insieme il lavoro rimasto. | Se servono correzioni, il reviewer le scrive nella pull request, il responsabile le fa sullo stesso branch e il reviewer ricontrolla; altrimenti approva. | Non si capiva chi facesse cosa |
| 3.2 Ramo principale | Il ramo principale `main` è protetto: non si fa push diretto e ogni modifica entra con una pull request approvata dall'altro membro | Sul ramo principale `main` non si caricano modifiche direttamente: ogni modifica si fa sul branch di una issue ed entra in `main` con una pull request. | Stessa regola in tutti i documenti: niente modifiche dirette e review quasi sempre richiesta |
| 3.4 Commit | L'ID del requisito o del documento non si ripete nel titolo né nella descrizione del commit | quando una modifica riguarda un requisito lo riporta la issue | Più breve, e non promette l'ID in ogni issue |
| 4.2 Responsabilità | ogni compito ha un solo responsabile ed è sempre rivisto dall'altro membro | Ogni compito ha la propria issue e un responsabile (2.4), ma entrambi possono contribuire alla stessa issue. | Ripetizione, e "sempre" non era vero |
| 4.3 (prima 4.4) Comunicazione | Il team si incontra di persona ogni giovedì (2.1) e prevede un allineamento quotidiano di 15 minuti (2.2) | Oltre agli incontri previsti da Scrum (2.2), che si svolgono di persona in Università, il team si tiene in contatto con i messaggi | Ripeteva la 2.1 e la 2.2 |
| 2.3 Milestone M4 | la misura di copertura (se generata) | la misura di copertura calcolata con JaCoCo | Come nel Project Plan, 13.1 |
| 2.4 Sprint 12 | Documento di Maintenance: In corso | Completato | Il documento è finito |
| 2.4 Sprint 12 | *(non c'era)* | Revisione di tutti i documenti | È un lavoro fatto in questo sprint |
| 4.1 Attività svolte | *(non c'era)* | Maintenance (Documento 6); revisione di tutti i documenti. | Lavori di questo sprint |
| 3.2 Figura 3.1 | Ogni operazione che una persona fa su GitHub è una chiamata sincrona (punta piena) con il suo ritorno tratteggiato | *(tolto)* | È notazione UML, si vede dal diagramma; tolta anche la valutazione dell'impatto, che è già nel passo 2 |
| 3.3 Comandi | In alternativa si può utilizzare l'applicativo GitHub Desktop con le sue azioni equivalenti. | *(tolto)* | GitHub Desktop è già nella tabella degli strumenti (3.1) |
| 4.1 Attività svolte | Colonna "Ruolo di sviluppo", con "Sviluppatore" per entrambi | *(tolta)* | È già nella 2.2 |
| 4.3 Ripartizione del lavoro | Ogni sprint il lavoro si divide in compiti individuali, ciascuno con la propria issue, come nella tabella di 2.4. | *(tolta, unita alla 4.2)* | Ripeteva la 2.4; la Comunicazione passa da 4.4 a 4.3 |
| Tabella delle versioni | Testi lunghi, con tutti i dettagli di ogni modifica | Una frase breve per ogni versione; le versioni ci sono tutte | Più leggibile: i dettagli sono già nelle sezioni |

## 3. Documento 3: Specifica dei requisiti

| Dove | Prima | Dopo | Perché |
|---|---|---|---|
| 1.2 Obiettivi | interfaccia grafica responsive, visualizzabile anche su schermo di smartphone; | l'interfaccia si adatta anche alle finestre strette (layout responsive). | Contraddizione: nella v1 il telefono non può collegarsi (NFR.7) |
| 1.3 Glossario | *(non c'era)* | Team · Usato da solo, indica sempre il team di sviluppo di MPlan | Ambiguità: "team" aveva due significati |
| 2.3 Scelte | alla v0.4.0 era prevista la sola vista giornaliera; nella v0.5.0 sono state reintrodotte | Il calendario generale chiesto dal committente è un'agenda con le viste giornaliera, settimanale e mensile | La storia sta già nella tabella delle versioni |
| 3.5 Assunzione A1 | usato a turno dal team senza account distinti | usato a turno dagli utenti senza account distinti | Ambiguità su "team" |
| 3.5 Assunzione A2 | Il PC esegue Windows 11 con il browser di sistema e Java 27 | Java non va installato, perché è incluso nell'installer; se l'installer non si può usare, il programma si compila dal codice (Documento 4, 2.6) | L'installer contiene già Java |
| 3.6 v1 | (quelli C solo se resta tempo) | La v1 comprende i requisiti con priorità M, S e C di questa specifica, tranne FUN.14. | Contraddizione: i requisiti C sono già fatti |
| 4.1 UC2 | se uno o più campi obbligatori mancano o hanno formato errato (DAT.5) | se un campo obbligatorio manca o un formato è errato (DAT.5) | Vale per tutti i formati, come in DAT.5 |
| 5 Requisiti | Legenda: priorità M/S/C/W = Must/Should/Could/Won't. | *(tolto)* | Rumore: è già nella 1.5 |
| FUN.1.4 | indicare con un flag se il contatto è un privato | indicare se il contatto è un privato | Sovraspecificazione: dice come, non cosa |
| FUN.2 | necessario per correggere i dati (UC3, GUI.3); non discusso esplicitamente. | necessario per correggere i dati. | Rumore |
| FUN.3 | l'elenco di tutti i contatti salvati (clienti e cantieri). | l'elenco di tutti i contatti salvati (clienti e cantieri), in ordine alfabetico per nome e poi per cognome. | Silenzio: l'ordine non era scritto |
| FUN.4.3 | l'orario serve solo a ordinare le attività (FUN.9, FUN.10.2). | l'orario serve solo a ordinare le attività. | Riferimento in avanti |
| FUN.5 | (vedi FUN.6.2 per le attività annullate) | purché non sia annullata. | Riferimento in avanti |
| FUN.6 | e lo considera opzionale; | e considera opzionale indicare lo stato; | Ambiguità: non si capiva cosa fosse opzionale |
| FUN.7 | Un lavoro che dura più giorni deve essere rappresentato da più attività | Il sistema deve permettere di registrare un lavoro di più giorni con più attività dello stesso contatto | Obbligava l'utente, non il sistema: non si poteva verificare |
| FUN.8.1 | deve essere scritta nell'attività del giorno stesso, non in quella del giorno dopo. | L'utente deve poter scrivere ciò che serve per la visita successiva nelle note dell'attività del giorno stesso | Come FUN.7 |
| FUN.9.2 | quelle con orario, come nell'agenda (FUN.10.3). | quelle senza orario devono precedere quelle con orario. | Riferimento in avanti |
| FUN.10 | rispetto alla v0.4.0 sono state aggiunte anche le viste settimanale e mensile | ha citato le viste giornaliera e mensile (D6.1); quella settimanale è stata aggiunta dal team. | Storia tolta e motivo corretto |
| FUN.10.1 | senza limiti né nel passato né nel futuro. | nel passato e nel futuro, anche dove non ci sono attività. | Pio desiderio: "senza limiti" non si può verificare |
| FUN.13 | nella v1, senza account distinti, l'autore non si può registrare (vedi FUT.4). | Nella v1 il registro è salvato insieme agli altri dati e non ha una schermata per consultarlo. | Silenzio: non si diceva che il registro non si vede |
| GUI.1.1 | si torna alla schermata di provenienza e, passando per le schermate intermedie, alla Home. | da ogni schermata si torna alla schermata di provenienza. | Ripetizione: la Home è già nella barra superiore |
| GUI.1.3 | visualizzabile da telefono senza scorrimento orizzontale della pagina), fermo restando che l'accesso remoto da cellulare è un'evoluzione futura (FUT.1). | dovrebbe adattarsi alla larghezza della finestra, fino a quella di uno smartphone, senza scorrimento orizzontale della pagina. | Contraddizione e rimpianto: prometteva e poi limitava |
| GUI.4.4 | copiare negli appunti alcuni campi utili (come l'indirizzo) | un pulsante per copiare l'indirizzo e, accanto a ogni numero di telefono, un collegamento per chiamarlo. | Ambiguità: "alcuni campi utili" |
| NFR.1.2 | Ogni persona del team dovrebbe completare | Ogni utente dovrebbe completare | Sono i dipendenti della ditta, non noi |
| NFR.3 | meno di 2 secondi con almeno 5000 attività salvate. | con 5000 attività salvate in totale, anche se tutte dello stesso contatto. | Ambiguità: è quello che prova il test |
| 6.2 Priorità S | oppure proposta del team da confermare | oppure proposta del team | Contraddizione: non ci sono più punti da confermare |
| 7.1 FUT.1 | in rete/mobilità (oltre al layout responsive già presente nella v1, GUI.1.3). | potrà essere usato da cellulare, collegandosi in rete. | Ripetizione |
| 7.1 FUT.2 | ad esempio da ogni persona del team con il proprio dispositivo. | ad esempio da ogni utente con il proprio. | Ambiguità su "team" (vale anche per FUT.4) |
| 7.2 Esclusioni | *(non c'era)* | Eliminazione di un contatto · Il suo storico deve restare consultabile (FUN.15.1) | Silenzio: la funzione non c'è e non era scritto |
| 8 Diagrammi | (classi, sequenza, comunicazione o timing, attività | Gli altri diagrammi UML e la cartella delle immagini sono nel Documento 4 (sezione 1). | Abbiamo scelto il diagramma di comunicazione, e l'elenco completo è già nel Documento 4 |
| 10.1 Usabilità | Prova d'uso: una persona del team crea un'attività | Prova d'uso: un utente crea un'attività (UC7) … con la finestra larga quanto uno smartphone la pagina non scorre in orizzontale | Come NFR.1.2 e GUI.1.3 |
| 10.1 Portabilità | su un PC Windows 11 con la sola Java installata | su un PC Windows 11 senza Java, dopo aver usato l'installer | L'installer include Java |
| 12.3 Accettazione | *(non c'era)* | 17/12/2026 – 22/12/2026 · Prima release (0.1.0): grafica e facilità d'uso · Committente e Product Owner · Positivo: accettate senza richieste di modifica | Il committente ha accettato grafica e facilità d'uso della prima release |
| 10.1 Manutenibilità | per ogni requisito Must funzionale esiste almeno un test JUnit | per ogni requisito Must funzionale esiste almeno un test JUnit, tranne quelli verificati con una prova d'uso (9.3) | Contraddizione: in 9.3 FUN.9.1, che è Must, ha solo una prova d'uso |
| 9.3 Requisiti e test | 97 righe, una per requisito, con l'identificatore `T-<ID requisito>` | 13 righe, raggruppate per metodo di verifica | L'identificatore si ricava sempre dall'ID del requisito. I metodi non sono cambiati: vanno confermati con il Documento 5 |
| 1.2 Ambito | Rientra nella prima versione (v1): rubrica di clienti e cantieri; … | La prima versione (v1) realizza queste funzioni su un PC Windows, senza account distinti | Le funzioni sono già nel paragrafo sopra e in 3.2 |
| 1.3 Glossario | Agenda: … si apre sul giorno corrente in vista giornaliera; con frecce si passa al periodo precedente o successivo | Schermata che mostra le attività di tutti i contatti nelle viste giornaliera, settimanale e mensile. | I dettagli sono in FUN.10 e FUN.11; tolta anche la frase su committente e cliente, già definiti nella tabella |
| 1.4, 2.1, 2.2 | Il testo completo è a pagamento · nomi dei file dell'intervista · I temi non emersi (costi, magazzino, giacenze, soglie) restano fuori dall'ambito | *(tolti)* | Superfluo il primo, già in 1.4 e 7.2 gli altri |
| 2.3 Scelte | si apre su oggi in vista giornaliera, si cambia periodo con le frecce e si può andare direttamente a una data. | *(tolto)* | È in FUN.10 e FUN.11 |
| 3.6 Versioni | Tabella con v1, evoluzioni e fuori scope | Una frase con i rimandi a 7.1 e 7.2 | Ripeteva la 1.2 e la sezione 7 |
| 4.1 Scenari | Lo stesso flusso alternativo sugli errori in UC2, UC3, UC7 e UC8 | Flusso alternativo comune a UC2, UC3, UC7 e UC8: | Scritto una volta sola |
| FUN.6.3, GUI.1.1, NFR.5 | la Figura 8.1 illustra queste transizioni. · la Figura 8.2 illustra queste regole. · Il criterio di verifica è in 10.1. | *(tolti)* | Non spiegavano il requisito |
| 7.1 Evoluzioni | Le evoluzioni saranno specificate in dettaglio quando verranno pianificate. | *(tolto)* | Frase ovvia |
| 7.2 Esclusioni | Una riga per la durata di un'attività e una per l'orario di fine | Durata di un'attività (mezza giornata, giornata intera) e orario di fine | Stesso motivo per entrambe (DAT.2.3) |
| 10.2 Sicurezza (*safety*) | Test: dopo una chiusura forzata successiva a un salvataggio le attività salvate sono tutte presenti | Gli stessi test di affidabilità e funzionalità (10.1) | Ripeteva i criteri della 10.1 |
| Tabella delle versioni | Testi lunghi, con tutti i dettagli di ogni modifica | Una frase breve per ogni versione; le versioni ci sono tutte | Più leggibile: i dettagli sono già nelle sezioni |

## 4. Documento 4: Design

| Dove | Prima | Dopo | Perché |
|---|---|---|---|
| Stato | bozza. Le sezioni 1, 2 e 3 sono compilate. | completo, da ricontrollare nella revisione finale dei documenti (Documento 2, 2.3). | Le parti mancanti ora ci sono |
| 1 Modelling | *(non c'era)* | Le sigle usate nel documento sono: Q per gli scenari di qualità (2.1), D per le decisioni (2.2; D10, sul design della GUI, in 3.4) e P per i design pattern (3.3). | Riferimento in avanti: si usavano prima di spiegarle |
| 1.3 Diagramma di attività | Quando apre un'attività l'interfaccia ne controlla lo stato | Il diagramma segue la giornata dell'utente: … 2. Apertura di un'attività. L'interfaccia ne controlla lo stato | Stesso contenuto, diviso in 5 passi |
| 2.1 Q5 | con uno storico di almeno 5.000 attività. | con 5000 attività salvate, tutte dello stesso contatto. | Uguale a NFR.3 |
| 2.1 Q6 | con la sola JVM Java 27 e il browser di sistema | Installazione con l'installer e primo avvio su un PC Windows 11 con il solo browser di sistema, senza Java | L'installer include Java |
| 2.2 D8 | se resta tempo si aggiungono test JUnit delle schermate | test delle schermate con gli strumenti di Vaadin, senza browser | I test delle schermate esistono già (corretto anche in D10) |
| 2.3 Librerie | JUnit 5 · Test di unità (VIN.5) | JUnit 6.0.3 · Test di unità e di integrazione (VIN.5, D8) · … · Vaadin Browserless Test | Versione reale e libreria che mancava |
| 2.4 Moduli | aggregati da un POM padre senza `.project` nella radice del repository | dove si trova anche il POM padre che li raccoglie; nella radice del repository non c'è nessun `.project` | Non corrispondeva al repository |
| 2.4 Figura 2.4 | *(non c'era)* | `app` avvia anche `ui`, ma senza importarne le classi, quindi tra i due non c'è una freccia. | Sembrava in contraddizione con la tabella dei moduli |
| 2.5 Componenti | Il diagramma rappresenta la vista a runtime dei quattro moduli attivi | Il diagramma mostra a runtime i quattro moduli attivi, disposti a strati, e i due componenti di confine | Due paragrafi da 413 parole ora sono un elenco per modulo |
| 2.6 Deployment | [Spazio riservato: diagramma di deployment, StarUML] | la versione minima è Java 22, la prima con le variabili senza nome (`_`) usate nel codice. I test sono superati con Java 23, 25 e 27 | La vista è descritta a parole, con installer e versioni di Java |
| 2.6 Log | File di log nella cartella dell'applicazione | File di log nella cartella `MPlan\logs` dell'utente | È così nel codice |
| 3.1 Diagrammi delle classi | [Spazio riservato: sei diagrammi delle classi | Figura 3.1 – Diagramma delle classi di `mplan-api`: | Inserite le sei immagini (Figure 3.1–3.6) |
| 3.2 Classi | `SezioneFiscaleContatto` e `SupportoForm` (package-private) | `SezioneFiscaleContatto`, `SezioneDatiAttivita` e `SupportoForm` (package-private) | Mancava la classe del refactoring (anche in 3.3 e 3.4) |
| 3.3 Pattern | Façade | Facade | Stesso nome in tutto il documento |
| 3.3 Facade di `Navigatore` | Le schermate non conoscono le rotte né il meccanismo di navigazione di Vaadin | Per spostarsi le schermate chiamano `Navigatore`; il rinvio alla Home quando un dato non esiste usa `forwardTo` di Vaadin | Tre schermate chiamano `forwardTo` direttamente |
| 3.4 GUI | La sezione 2 ha rimandato a questa sezione il pattern interno alla GUI (D10). | *(tolto)* | Rumore |
| 3.6 Metodo di esempio | Due metodi di `GestoreErroriUI`: `trovaCausa` (M = 4) e `messaggioPer` (M = 5) | Un solo metodo di `AttivitaServiceImpl`: `problemaDelMotivo` (M = 3) | Più semplice da spiegare e legato a un requisito (DAT.3.1); al prof basta una piccola parte |
| 3.6 Grafo | [Da completare: grafo del flusso di controllo (CFG) di `trovaCausa`] | Figura 3.7 – Grafo del flusso di controllo di `problemaDelMotivo`. | Aggiunto il grafo, nello stile delle slide |
| 3.6 Formula | M = E − N + 2P = E − N + 2. Il libro scrive la stessa misura come CV = e − n + p + 1 | la complessità è M = E − N + P + 1, dove E è il numero di archi, N il numero di nodi e P il numero di grafi | Una formula sola, quella del libro |
| 3.7 Metriche | [Da completare: valori misurati sul codice definitivo con STAN e SonarLint | Le misure sono fatte con STAN, plug-in di Eclipse, sul codice di produzione (`src/main/java`) dei cinque moduli | Ora ci sono i valori veri: Ca, Ce, I, A, D, cicli e complessità media |
| 1 Modelli | Elenco degli otto modelli StarUML (`Mplan-use-case-diagram`, `Mplan-fsm`, …) | che contiene un modello per ogni tipo di diagramma. | Si vedono aprendo il file |
| 1.2, 2.5 Notazione | Il diagramma impiega attore, oggetti `NomeOggetto:NomeClasse`, link multi-messaggio … · Elementi usati nel diagramma: componenti (`«component»`, semplici e composti) | *(tolti)* | È notazione. L'elenco resta per sequenza e attività, dove il docente chiede di usare molti elementi |
| 2.2 D4 | `ValidatoreContatto` verifica lunghezze, telefoni (`+` iniziale e 6–15 cifre, spazi ignorati nei duplicati) e coerenza C.F./P.IVA per aziende. | `ValidatoreContatto` e `ValidatoreAttivita` applicano le regole dei requisiti DAT. | Le regole sono nel Documento 3, 5.2 |
| 2.2 D7 | (palette neutra chiara, font `Geist` e `Geist Mono` locali e logo `icona.png`) | *(tolto)* | Dettagli di grafica, non di architettura |
| 2.2 D10 | Riga nella tabella "Altre decisioni" | *(tolta)* | Diceva da sola di non essere una decisione architetturale; la scheda di D10 resta in 3.4 |
| 2.4 Figura 2.4 | `ui` usa solo `api`, `core` usa solo `api`, `persistence` usa `core` e `api` | Il diagramma conferma le regole di dipendenza | Le regole sono scritte subito sopra |
| 2.6 Deployment | Riga "Browser" separata | Solo tra il browser, che mostra le schermate, e la JVM sullo stesso PC (`127.0.0.1`) | Unita alla riga "Comunicazioni" |
| 3, 3.5 | Elenco di cosa contiene la sezione 3 · Le prime cinque righe riguardano l'organizzazione del codice | *(tolti)* | Riassumevano quello che si legge subito dopo |
| 3.1 Diagrammi delle classi | Per mantenere i diagrammi leggibili a livello di design, i metodi privati non sono riportati nei moduli non grafici … | Per tenerli leggibili non riportano: … i metodi getter e setter standard, generati da Eclipse; | Stesso contenuto in un elenco breve |
| 3.3 Pattern | Differenze di `PersistenzaFactory` dal modello del libro; metodi usati nella delega (`inizializza`, `applicaADati`, …) | la soluzione è vicina all'Abstract Factory | Frasi più corte: i metodi sono nei diagrammi delle classi |
| 3.4 D10 | I componenti condivisi risiedono in `ui.componenti` (`ElencoAttivita`, `VistaSettimanaAgenda`, …) | I componenti condivisi sono in `ui.componenti`, le parti usate solo dai form in `ui.schermate` (3.2). | L'elenco delle classi è già in 3.2 |
| Tabella delle versioni | Testi lunghi, con tutti i dettagli di ogni modifica | Una frase breve per ogni versione; le versioni ci sono tutte | Più leggibile: i dettagli sono già nelle sezioni |

## 5. Documento 6: Maintenance (nuovo)

| Dove | Prima | Dopo | Perché |
|---|---|---|---|
| 1 Introduzione | *(non c'era)* | La prima consegna al committente è la release 0.1.0 del 17/12/2026, seguita dall'assistenza nell'uso dell'applicazione | Dice da dove parte la manutenzione |
| 2 Gestione delle modifiche | *(non c'era)* | La procedura è quella del Documento 2 (3.2, Figura 3.1). | Rimando, per non ripetere |
| 3 Modifiche svolte | *(non c'era)* | Agenda con le viste giorno, settimana e mese · L'agenda mostrava un solo giorno alla volta | Tabella con cosa, perché e tipo |
| 3 Tipi | *(non c'era)* | la manutenzione correttiva ripara gli errori, la perfettiva aggiunge o migliora funzioni | Silenzio: i tipi erano usati senza spiegarli |
| 4 Refactoring | *(non c'era)* | Fat di `FormAttivitaView` · 128 (rosso) · 68 (giallo) | I due interventi, con problema, soluzione e risultato |
| 5 Reverse engineering | *(non c'era)* | MPlan non parte da codice esistente, quindi non è stato necessario un lavoro di reverse engineering. | Il prof lo cita: si spiega perché non riguarda MPlan |

## 6. README

| Dove | Prima | Dopo | Perché |
|---|---|---|---|
| Presentazione | MPlan è un sistema per la verifica delle attività e la gestione dei clienti per gli interventi elettrici | MPlan è un'applicazione per gestire i clienti e gli interventi elettrici | Più semplice e diretto |
| Stato | in sviluppo, fase di implementazione. | prima versione consegnata al committente; in corso la manutenzione e la revisione dei documenti. | Era rimasto fermo a prima della consegna |
| Tecnologie | JUnit 5 per i test | JUnit 6.0.3 per i test | È la versione con cui girano i test |
| Documenti | *(non c'era)* | Documento 5: Testing (in preparazione) … Documento 6: Maintenance | Mancavano nell'elenco |
| Installazione | *(non c'era)* | Se l'installer non funziona sul proprio PC, si può compilare il codice come spiegato sotto. | Dice cosa fare se il PC non supporta l'installer |
| Compilazione | Non servono altri programmi: il database è un file SQLite creato al primo avvio | Per usare un Java precedente (dal 22 in poi) va abbassato il valore `release` in `code/pom.xml`. | Indica fino a che versione di Java è compatibile |
| Eclipse | Usa `MPlanApplication` e passa a Java `--enable-native-access=ALL-UNNAMED` | *(tolto)* | Dettagli troppo tecnici per il README |
| Come si lavora | il lavoro entra in `main` con una pull request approvata dall'altro membro | su `main` non si fanno push diretti: il lavoro ci arriva con una pull request, quasi sempre rivista dall'altro membro | La review è richiesta quasi sempre, non sempre |

## 7. Riassunto dell'intervista

| Dove | Prima | Dopo | Perché |
|---|---|---|---|
| Stato | bozza da validare con il cliente e con il team | validato con il cliente e con il team (12/11/2026); le decisioni della sezione 4 sono aggiornate al Documento 3, 2.3 | La revisione con il committente è stata fatta il 12/11 |
| 4 Applicazione | Applicazione desktop per PC (Windows), mono-utente. | Applicazione per PC (Windows), mono-utente, usata dal browser dello stesso PC. | La GUI è web, non desktop |
| 4 Calendario | non si realizza un calendario con viste a mese o a settimana. | il calendario generale è un'agenda con le viste giornaliera, settimanale e mensile. | Contraddiceva la specifica e il codice |

## 8. Versione di JUnit nei `pom.xml`

| Dove | Prima | Dopo | Perché |
|---|---|---|---|
| Versione di JUnit | `<junit.jupiter.version>5.11.0</junit.jupiter.version>` | `<junit.jupiter.version>6.0.3</junit.jupiter.version>` | Spring Boot imponeva già la 6.0.3: ora la versione dichiarata è quella usata |
| Commenti nei `pom.xml` dei moduli | `<!-- Testing: JUnit 5 (VIN.5) -->` | `<!-- Testing: JUnit 6 (VIN.5) -->` | Stessa correzione nei cinque moduli |

## 9. Spiegazioni del class diagram

Le spiegazioni erano state scritte prima del codice: ora descrivono il codice attuale.

| Dove | Prima | Dopo | Perché |
|---|---|---|---|
| api, app, core, persistence | Sezione finale "Cosa resta da fare" | *(tolta)* | I lavori elencati sono già stati fatti |
| api, core | `attivitaDelGiorno(giorno)` | `attivitaDelPeriodo(da, a)` | L'agenda ha anche le viste settimanale e mensile |
| core, persistence | `perGiorno(giorno)` | `perPeriodo(da, a)` | Stesso motivo, nei repository |
| api, core | *(non c'era)* | `modifica(id, dati, nuovoStato, motivoAnnullamento)` | Il form salva dati e stato insieme |
| api, app | La chiusura si sceglie dalla Home | La chiusura è nella barra superiore, in ogni schermata | È così nell'applicazione e nella specifica |
| app | "il `main` di prova che c'è adesso nel codice" | Controllo del secondo avvio: apre solo il browser e termina | Il `main` di prova non c'è più |
| pattern | `alCambioStato` | `alCambioScelta` | Nome usato nel codice |
| pattern | `PER_STORICO` e `PER_AGENDA` sono due `Comparator` intercambiabili | Strategy solo tramite `Comparator`; i due ordini oggi sono uguali | Nel codice `PER_STORICO` è lo stesso oggetto di `PER_AGENDA` |
| pattern, ui | `Navigatore` nasconde la navigazione di Vaadin | Nasconde gli indirizzi e la pila delle pagine visitate | Come nel Documento 4, 3.3 |
| ui | Descriveva `AgendaGiornalieraView`, Vaadin 24 e la disposizione del vecchio diagramma | Riscritta sulle classi attuali e sui due diagrammi, nello stile delle altre | Parlava di classi che non esistono più |
