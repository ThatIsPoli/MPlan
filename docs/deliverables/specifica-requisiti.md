# MPlan – Specifica dei requisiti software

**Documento 3 – Requisiti** (Requirements Engineering e Software Quality)
Corso di Ingegneria del Software, A.A. 2026/27

| Versione | Data | Modifiche |
|---|---|---|
| 0.1.0 | 10/10/2026 | Versione iniziale |
| 0.1.1 | 11/10/2026 | Sistemazione di alcuni errori |
| 0.2.0 | 16/10/2026 | Conferma dei punti da verificare |
| 0.2.1 | 17/10/2026 | Piccole correzioni sintattiche e relative ad ambiguità |
| 0.3.0 | 17/10/2026 | Inserimento dello use case diagram  |
| 0.3.1 | 18/10/2026 | Risolto l'ultimo punto aperto: la fatturazione non è svolta dal sistema |
| 0.3.2 | 24/10/2026 | Qualità del software allineate a ISO/IEC 9126 |
| 0.3.3 | 05/11/2026 | Macchine a stati complete (8.1 e 8.2) |
| 0.4.0 | 12/11/2026 | Storico del contatto come elenco cronologico in stile chat (FUN.9, FUN.9.1, FUN.9.2, GUI.4.3); eliminato il requisito sul filtro dello storico per mese o giorno, con rinumerazione dei figli di FUN.9; calendario generale realizzato come agenda giornaliera che si apre sul giorno corrente (FUN.10.4) e permette di andare a una data indicando giorno, mese e anno (FUN.11, GUI.7.3); correzioni di ambiguità, contraddizioni e rimandi in avanti |
| 0.4.1 | 14/11/2026 | Rimossi i simboli di affidabilità della fonte (! e @), non più usati: tutti i punti aperti sono stati confermati dal committente |
| 0.4.2 | 14/11/2026 | Corretto il riferimento al libro di testo (1.4); tolti i rimandi a un riferimento eliminato (1.5, 1.6, 5.3); spiegazione degli identificatori completata (1.6); sostituibilità aggiunta alla portabilità (10.1) |
| 0.4.3 | 16/11/2026 | Commit collegati all'ID tramite issue e branch (1.7); evento `modifica(dati)` al posto di `aggiorna(dati)` nella macchina a stati dell'attività, come il metodo del servizio (8.1) |
| 0.4.4 | 19/11/2026 | Interfaccia grafica usata dal browser dello stesso PC (1.3, 3.1, A2); sicurezza riformulata: i dati non escono dal PC e l'applicazione accetta connessioni solo dallo stesso PC (NFR.7, 9.4, 10.2); criterio di portabilità con il browser già incluso in Windows 11 (10.1) |
| 0.4.5 | 26/11/2026 | L'agenda giornaliera si apre con un pulsante della Home al posto del menu a tendina (GUI.2.2, scenario di UC6) |
| 0.4.6 | 30/11/2026 | Aggiornate le Figure 4.1, 8.1 e 8.2 e, di conseguenza, le Tabelle 8.1 e 8.2: barra superiore presente in ogni schermata, ritorno dall'agenda alla schermata di provenienza. Bozze grafiche della scheda contatto e della Home al posto degli schemi indicativi (Figure 8.3 e 8.4) |
| 0.4.7 | 30/11/2026 | Tolta la Figura 3.1 (l'architettura è nel Documento 4); scenari allineati all'applicazione: tolto quello di UC1, caso d'uso astratto, e aggiornati UC3, UC4, UC6, UC7, UC8, UC9 e UC10 (4, 4.1) |
| 0.4.8 | 30/11/2026 | Requisiti allineati all'applicazione: barra superiore e chiusura (GUI.1.1, GUI.1.2, GUI.2.2, glossario), attività negli elenchi e nel form (GUI.4.3, GUI.5, GUI.7.1), agenda (FUN.10.4, GUI.7.3), ricerca (FUN.3.1), formati e valori ammessi (DAT.1.4, DAT.2.2, DAT.2.3, DAT.5); FUN.14 non realizzato nella v1; riferimenti alle bozze nel piano di validazione (12.1) |
| 0.4.9 | 04/12/2026 | Riservatezza dei dati (NFR.7) spostata dalla qualità in uso alla funzionalità, come sicurezza (*security*), secondo ISO/IEC 9126; nella qualità in uso la sicurezza (*safety*) è il rischio di danni al lavoro della ditta (10.1, 10.2) |
| 0.5.0 | 05/12/2026 | Allineamento al codice: agenda multi-vista Giorno/Settimana/Mese (FUN.10, FUN.11, GUI.7, UC6), regole dati su telefoni con prefisso `+` e coincidenza C.F./P.IVA per aziende (DAT.1.4–1.6, DAT.5), salvataggio congiunto di dati e stato al clic su Salva (UC9, UC10, GUI.5, GUI.6, Tabella 8.1), layout responsive per smartphone (GUI.1.3, Should), azioni rapide Chiama e Copia (GUI.4.4, Could), nuovi requisiti futuri FUT.5–FUT.11 (cloud, calendari esterni, Google Maps, backup/esportazione, notifiche push, rubrica telefono, REST API) |
| 0.5.1 | 08/12/2026 | Snellimento dopo la revisione: rimossi rumore, rimandi in avanti nelle sezioni 1–3, `Reg.` e riferimenti al regolamento del corso; ripristinate le frasi su IEEE 830 (1.1), le fonti delle assunzioni (3.5) e la definizione di v1 (3.6); spostato REST API in `FUT.11` (W); aggiornati Tabella 8.1, didascalie delle Figure 8.1 e 8.2 e rimandi a `9.3` |
| 0.5.2 | 10/12/2026 | Tolte le bozze della scheda contatto e della Home (Figure 8.3 e 8.4) e il relativo PDF; aggiornati i rimandi in 5.3 e 8; nella prova su carta (12.1) le bozze sono disegnate a mano e non pubblicate |
| 0.5.3 | 23/12/2026 | Java incluso nell'installer (A2, 10.1); accettazione della grafica e della facilità d'uso della prima release (12.3); tolta la storia delle versioni dal testo (2.3, FUN.10); diagramma di comunicazione indicato in modo univoco (8). Controllo con i sette peccati di Meyer: termine "team" definito nel glossario (1.3), layout responsive reso coerente con NFR.7 (1.2, 2.3, GUI.1.3), requisiti riscritti senza ambiguità, ripetizioni e rimandi inutili (3.6, 4.1, 5, FUN.1.4–FUN.13, GUI.1.1, GUI.4.4, NFR.1.2, NFR.3, 6.2, 7, 10.1) ed eliminazione dei contatti tra le esclusioni (7.2) |

---

## Indice

1. Introduzione
2. Elicitazione dei requisiti
3. Descrizione generale
4. Casi d'uso
5. Requisiti specifici
   - 5.1 Requisiti funzionali (FUN)
   - 5.2 Requisiti sui dati (DAT)
   - 5.3 Requisiti della GUI (GUI)
   - 5.4 Requisiti non funzionali (NFR)
   - 5.5 Vincoli (VIN)
6. Priorità dei requisiti (MoSCoW)
7. Requisiti futuri e fuori scope
8. Modelli di comportamento
9. Tracciabilità
10. Qualità del software
11. Punti aperti
12. Validazione e accettazione

---

## 1. Introduzione

### 1.1 Scopo del documento

Questo documento specifica i requisiti del software **MPlan**, in forma ispirata allo standard IEEE 830 (distinzione tra requisiti funzionali, di interfaccia, non funzionali e vincoli di progetto). Si rivolge al team di sviluppo e al committente. Le sezioni 2 (elicitazione) e 4 (casi d'uso) sono aggiunte rispetto allo standard IEEE 830, di cui il documento mantiene i contenuti: i requisiti sono identificati in modo univoco, classificati per importanza (sezione 6), tracciabili (sezione 9) e, dove possibile, verificabili (sezioni 10 e 12).

### 1.2 Ambito del prodotto

MPlan è un'applicazione per tenere traccia dei **clienti e dei cantieri** di un'azienda che esegue interventi presso terzi, e di tutte le **attività** svolte o da svolgere per ciascuno di essi. Permette di registrare cosa c'è da fare, cosa è stato fatto e quali materiali servono per le visite successive, di consultare lo storico di ogni contatto e di vedere le attività di ogni periodo in un'agenda (viste giornaliera, settimanale e mensile).

**Rientra nella prima versione (v1):**
- rubrica di clienti e cantieri;
- creazione, aggiornamento e annullamento delle attività, con note sui materiali in testo libero;
- storico per contatto e agenda con viste giornaliera, settimanale e mensile;
- interfaccia grafica che si adatta anche alle finestre strette (layout responsive);
- salvataggio persistente dei dati sul PC;
- funzionamento su PC (Windows), senza account distinti.

**Non rientra nella v1** (vedi sezione 7): gestione di magazzino, giacenze, soglie minime e costi dei materiali; compilazione ed emissione delle fatture; ruoli e utente master; accesso effettivo da cellulare in mobilità e da più dispositivi; autenticazione; hosting su cloud; sincronizzazione con calendari esterni e rubrica del telefono; controllo della posizione con Google Maps; backup automatico/esportazione e notifiche push.

### 1.3 Definizioni e abbreviazioni

| Termine | Definizione |
|---|---|
| Committente | L'azienda che ha commissionato il software e che è stata intervistata (MP elettrica s.a.s.) |
| Cliente | Persona o azienda per cui il committente svolge interventi |
| Utente | Persona del team di lavoro del committente che usa l'applicazione |
| Team | Usato da solo, indica sempre il team di sviluppo di MPlan |
| Contatto | Voce della rubrica: un cliente (privato o azienda) oppure un cantiere. Clienti e cantieri sono salvati nella stessa lista |
| Cantiere | Luogo o lavoro, anche prolungato nel tempo, trattato come un contatto. Comprende i condomini e i lavori generali non riferiti a un singolo cliente. |
| Rubrica | L'elenco di tutti i contatti, mostrato nella Home |
| Attività (o intervento) | Lavoro svolto o da svolgere presso un contatto in una data, con titolo, descrizione e note |
| Titolo | Descrizione breve (poche parole) di cosa c'è da fare |
| Descrizione | Testo, compilato dopo l'intervento, su ciò che è stato fatto |
| Note | Testo libero su ciò che manca o serve per la visita successiva, inclusi i materiali |
| Orario | Ora indicativa di inizio di un'attività, usata per ordinare le attività nella giornata. Non c'è un orario di fine |
| Stato | Condizione di un'attività: da fare, parziale, completata, annullata |
| Annullamento | Marcatura di un'attività come annullata, con un motivo, senza eliminarla dallo storico |
| Storico | Elenco di tutte le attività di un contatto, in ordine cronologico come i messaggi di una chat: la più vecchia in alto, la più recente in basso. È il "registro delle attività" del contatto; non va confuso con il registro delle modifiche |
| Scheda contatto | Schermata con i dati principali di un contatto e, sotto, il suo storico |
| Form contatto | Modulo per inserire un nuovo contatto o modificarne uno esistente |
| Form attività | Modulo per inserire una nuova attività o modificarne una esistente, compreso il cambio di stato |
| Agenda | Schermata che mostra le attività di tutti i contatti nelle viste giornaliera, settimanale e mensile; si apre sul giorno corrente in vista giornaliera; con frecce si passa al periodo precedente o successivo e, indicando giorno, mese e anno, si va direttamente a una data mantenendo la vista attiva. Realizza il "calendario generale" chiesto dal committente |
| Home | Schermata iniziale: contiene la rubrica |
| Barra superiore | Barra presente in ogni schermata, con i comandi per aprire la rubrica e l'agenda e per chiudere l'applicazione |
| Registro delle modifiche | Elenco delle modifiche e degli annullamenti delle attività, con data, tipo e motivo |
| CF / P.IVA | Codice fiscale / Partita IVA |
| GUI | Interfaccia grafica dell'applicazione, che si usa dal browser del PC |
| v1 | Prima versione, oggetto di questa specifica |
| MoSCoW | Tecnica di priorità: Must, Should, Could, Won't |

Nel documento "committente" indica sempre l'azienda che commissiona il software, mentre "cliente" indica sempre chi riceve gli interventi.

### 1.4 Riferimenti

- *Requisiti per il progetto di ingegneria del software, A.A. 2026/27*, v1.0.0 (A. Gargantini, S. Bonfanti).
- H. van Vliet, *Software Engineering: Principles and Practice*, 3ª ed., Wiley, 2008.
- IEEE Std 830-1998, *Recommended Practice for Software Requirements Specifications*, IEEE, 1998: <https://ieeexplore.ieee.org/document/720574>. Il testo completo è a pagamento; lo standard è stato sostituito da ISO/IEC/IEEE 29148:2011.
- ISO/IEC 9126-1:2001, *Software engineering – Product quality – Part 1: Quality model*, e ISO/IEC TR 9126-4:2004, *Part 4: Quality in use metrics*. Sono stati sostituiti da ISO/IEC 25010, ma sono il modello di qualità scelto nel Project Plan (9.1).
- Intervista di elicitazione del 08/10/2026: `intervista-01-domande-risposte.md`, `intervista-01-riassunto-esigenze-cliente.md`.

### 1.5 Convenzioni

**Numerazione dei requisiti.** L'ID ha la forma `XXX.n.y` (`XXX` = tipo, `n` = requisito, `y` = sotto-requisito da 1 a 9).

| Codice | Tipo / Identificatore | Significato / Dove è definito |
|---|---|---|
| `FUN` / `DAT` / `GUI` | Requisiti funzionali, sui dati, di interfaccia grafica | Sezioni 5.1, 5.2, 5.3 |
| `NFR` / `VIN` / `FUT` | Requisiti non funzionali, vincoli, requisiti futuri (non in v1) | Sezioni 5.4, 5.5, 7.1 |
| `On` / `An` / `UCn` | Obiettivo (2.4), Assunzione (3.5), Caso d'uso (4) | Sezioni indicate |
| `Dx.y` / `T-<ID>` | Domanda intervista (`intervista-01-domande-risposte.md`), Test previsto | Intervista, Sezione 9.3 |

**Colonne delle tabelle.** Ogni riga ha: ID, requisito con eventuale *rationale* (indicato solo dove non ovvio), priorità MoSCoW (**M**ust, **S**hould, **C**ould, **W**on't) e fonte (`Dx.y`, `Ox`, `Team`, `Impl.` = requisito implicito, necessario per rendere coerenti quelli emersi, oppure requisito realizzato nella tabella GUI). La tabella dei dati (5.2) aggiunge *Valori ammessi / predefinito*.

### 1.6 Gestione dei requisiti

1. una modifica a un requisito parte da una issue che ne cita l'ID;
2. i commit si fanno sul branch di quella issue, così su GitHub restano collegati al suo ID;
3. un requisito eliminato viene tolto dal documento e i requisiti successivi dello stesso livello vengono rinumerati e aggiornati in tutti i documenti;
4. ogni modifica del documento è annotata nella tabella delle versioni.

---

## 2. Elicitazione dei requisiti

### 2.1 Tecnica usata e documenti prodotti

I requisiti sono stati raccolti con un'**intervista strutturata** al committente (08/10/2026) da due membri del team; domande, risposte e sintesi sono raccolte nei due file citati in 1.4 (`intervista-01-domande-risposte.md` e `intervista-01-riassunto-esigenze-cliente.md`).

### 2.2 Limiti e come sono stati gestiti

- Le parti incomplete dell'intervista sono state integrate con gli appunti del team; le risposte inizialmente parziali o proposte sono state confermate dal committente (sezione 11).
- Per le richieste mutate durante l'intervista (come il calendario) vale l'ultima versione, con le scelte descritte in 2.3.
- I temi non emersi (costi, magazzino, giacenze, soglie) restano fuori dall'ambito (sezione 7).

### 2.3 Scelte del team dopo l'intervista

- La **v1** è un'applicazione per PC **senza account distinti**, con **archivio dati locale**; **utente master** e ruoli sono esclusi.
- La **GUI** si adatta anche alle finestre strette, ma nella v1 si usa solo dal PC: l'uso da cellulare e da più dispositivi, in rete o su cloud, è un'evoluzione futura.
- Il calendario generale chiesto dal committente è un'**agenda** con le viste giornaliera, settimanale e mensile: si apre su oggi in vista giornaliera, si cambia periodo con le frecce e si può andare direttamente a una data. Lo **storico** di un contatto è invece un elenco cronologico in stile chat, senza selezione di mese e anno.
- Ogni attività ha **un solo orario indicativo**, senza orario di fine.

### 2.4 Obiettivi del committente

Nell'intervista il committente ha indicato quattro obiettivi di alto livello, tracciati nella colonna *Fonte* dei requisiti specifici (sezione 5).

| ID | Obiettivo |
|---|---|
| O1 | Sapere cosa è stato fatto e cosa resta da fare per ogni cliente |
| O2 | Riassumere il lavoro della giornata |
| O3 | Preparare i materiali per il giorno dopo |
| O4 | Ritrovare a fine mese gli interventi, per la fatturazione |

---

## 3. Descrizione generale

### 3.1 Prospettiva del prodotto

MPlan è un'applicazione autonoma per PC che conserva i dati in locale e non dipende da servizi esterni. È composta da interfaccia grafica (usata dal browser dello stesso PC), logica applicativa e archivio dati locale (architettura nel Documento 4, sezione 2; evoluzioni nella sezione 7.1). Prima di MPlan il committente segna gli appuntamenti su un calendario; non sono emersi altri strumenti usati durante o a fine giornata.

### 3.2 Funzioni del prodotto

1. Gestire la rubrica di clienti e cantieri.
2. Registrare le attività per ogni contatto (titolo, data, orario indicativo, descrizione, note su materiali).
3. Aggiornare lo stato di un'attività (da fare, parziale, completata) e annullarla con motivo.
4. Consultare lo storico di un contatto e l'agenda (viste giornaliera, settimanale e mensile).
5. Conservare i dati in modo persistente per anni.

### 3.3 Utenti

Gli utenti sono le persone del team di lavoro del committente, che nella v1 usano lo stesso PC a turno senza account distinti. Il committente privilegia la semplicità e la rapidità d'uso con pochi passaggi.

### 3.4 Vincoli generali

Il progetto adotta questi vincoli tecnici: Java, progetti Eclipse con Maven, database embedded, nessun servizio esterno, test JUnit, UML con StarUML, repository GitHub (dettaglio in 5.5).

### 3.5 Assunzioni e dipendenze

| ID | Assunzione |
|---|---|
| A1 | L'applicazione è installata su un solo PC, usato a turno dagli utenti senza account distinti né accessi contemporanei; i dati risiedono solo su quel PC (D8.1, D8.2; assunzione del team) |
| A2 | Il PC esegue Windows 11 con il browser di sistema. Java non va installato, perché è incluso nell'installer; se l'installer non si può usare, il programma si compila dal codice (Documento 4, 2.6) |
| A3 | I dati sono inseriti a mano: non esiste un archivio da importare (D2.2) |
| A4 | Un lavoro su cantiere lungo si registra con un'attività per ogni giorno lavorato (D3.6) |
| A5 | Le note su ciò che serve per la visita successiva si scrivono nell'attività del giorno stesso (D4.2) |

### 3.6 Ripartizione per versione

| Versione | Contenuto |
|---|---|
| **v1** | Requisiti con priorità M, S e C di questa specifica, tranne FUN.14: per PC, layout responsive, senza account distinti, archivio dati locale |
| **Evoluzioni** | Sezione 7.1: cellulare, più dispositivi, password unica, cloud, sincronizzazione calendari e rubrica telefono, Google Maps, backup/esportazione, notifiche push, REST API |
| **Fuori scope** | Sezione 7.2: utente master, magazzino, giacenze, costi, fatturazione |

---

## 4. Casi d'uso

![Diagramma dei Casi d'Uso del sistema MPlan](../uml/export/mplan-use-case-diagram.jpg)
*Figura 4.1: Diagramma dei Casi d'Uso di MPlan.*

I casi d'uso sono descritti con i soli termini del glossario (1.3). La colonna *Requisiti collegati* rimanda ai requisiti della sezione 5, che li dettagliano.

| ID | Caso d'uso | Descrizione | Requisiti collegati |
|---|---|---|---|
| **UC1** | Gestire contatto | *(Caso d'uso astratto)* Gestione dell'anagrafica di un cliente o cantiere nella rubrica. Specializzato da UC2 e UC3. | FUN.1, FUN.2, DAT.1, GUI.3 |
| **UC2** | Creare contatto | L'utente inserisce a mano un nuovo cliente o cantiere specificandone i dati anagrafici principali. | FUN.1, FUN.1.1, FUN.1.2, FUN.1.3, FUN.1.4, DAT.1, DAT.5, GUI.2.1, GUI.3, GUI.3.1 |
| **UC3** | Modificare contatto | L'utente corregge o aggiorna le informazioni anagrafiche di un contatto selezionato dalla rubrica. | FUN.2, DAT.1, DAT.5, GUI.3, GUI.3.1 |
| **UC4** | Selezionare contatto | L'utente individua e seleziona un contatto dalla rubrica (Home) per visualizzarne la scheda, modificarne i dati o associargli una nuova attività. | FUN.3, FUN.3.1, GUI.2, GUI.2.3 |
| **UC5** | Consultare storico contatto | Dalla scheda di un contatto selezionato, l'utente consulta i dati del contatto (incluse eventuali azioni rapide di chiamata o copia) e l'elenco cronologico (in stile chat) delle attività svolte e programmate. | FUN.9, FUN.9.1, FUN.9.2, GUI.4, GUI.4.2, GUI.4.3, GUI.4.4 |
| **UC6** | Consultare agenda | Da qualunque schermata, l'utente apre l'agenda per visualizzare le attività di tutti i contatti nelle viste giornaliera, settimanale o mensile, navigando con le frecce tra i periodi o andando direttamente a una data. | FUN.10, FUN.10.1, FUN.10.2, FUN.10.3, FUN.10.4, FUN.11, DAT.5, GUI.2.2, GUI.7, GUI.7.1, GUI.7.2, GUI.7.3 |
| **UC7** | Creare attività | L'utente inserisce un nuovo intervento associato a un contatto selezionato, specificando titolo, data, orario indicativo ed eventuali note/materiali. | FUN.4, FUN.4.1, FUN.4.2, FUN.4.3, FUN.7, FUN.8, FUN.8.1, DAT.2, DAT.3, DAT.5, GUI.4.1, GUI.5, GUI.5.1 |
| **UC8** | Modificare attività | L'utente apre un'attività esistente e ne aggiorna i dati, di solito la descrizione dell'intervento svolto e le note con i materiali necessari. | FUN.5, FUN.5.1, FUN.8, FUN.8.1, FUN.13, DAT.2, DAT.4, DAT.5, GUI.4.2, GUI.5, GUI.7.2 |
| **UC9** | Aggiornare stato attività | *Estensione di UC8:* quando un'attività è in stato *da fare* o *parziale*, l'utente seleziona lo stato *parziale* o *completata* e conferma il salvataggio nel form. | FUN.6, FUN.6.1, FUN.6.3, DAT.3, GUI.5.2 |
| **UC10** | Annullare attività | *Estensione di UC8:* quando un'attività è in stato *da fare* o *parziale*, l'utente sceglie l'annullamento inserendo obbligatoriamente il motivo e conferma il salvataggio nel form per marcarla in modo permanente come *annullata*. | FUN.6.2, FUN.6.3, FUN.12, FUN.12.1, FUN.12.2, FUN.13, DAT.3, DAT.3.1, DAT.4, GUI.6, GUI.8 |

---

### 4.1 Scenari principali

Gli scenari descrivono il flusso nominale di interazione per ciascun caso d'uso, escluso UC1 che è astratto e si realizza con UC2 e UC3, e costituiscono la base per i criteri di accettazione (sezione 12).

| ID | Scenario principale | Risultato atteso |
|---|---|---|
| **UC2** | 1. Dalla Home l'utente seleziona "Nuovo contatto".<br>2. Compila i dati anagrafici inserendo almeno la denominazione/nome obbligatorio (DAT.1.1).<br>3. Conferma il salvataggio.<br>*Flusso alternativo:* se un campo obbligatorio manca o un formato è errato (DAT.5), il sistema segnala l'errore e mantiene i dati inseriti senza salvare. | Il nuovo contatto viene memorizzato con persistenza e compare nell'elenco della rubrica. |
| **UC3** | 1. L'utente individua il contatto tramite la rubrica (include UC4).<br>2. Dalla scheda contatto seleziona "Modifica contatto".<br>3. Aggiorna i campi anagrafici desiderati e conferma il salvataggio.<br>*Flusso alternativo:* se un campo obbligatorio manca o un formato è errato (DAT.5), il sistema segnala l'errore e mantiene i dati inseriti senza salvare. | La scheda e la rubrica mostrano i dati del contatto aggiornati. |
| **UC4** | 1. Dalla schermata Home l'utente visualizza l'elenco della rubrica.<br>2. Scorre l'elenco (o lo restringe con la ricerca, FUN.3.1) e clicca sulla riga del contatto desiderato. | Il contatto viene selezionato, rendendo disponibili le sue informazioni per l'apertura della scheda (UC5), la modifica anagrafica (UC3) o la creazione di attività (UC7). |
| **UC5** | 1. L'utente seleziona un contatto dalla rubrica (include UC4).<br>2. Si apre la scheda contatto: in alto compaiono i dati anagrafici (con azioni rapide per copiare l'indirizzo o avviare una chiamata, GUI.4.4), sotto lo storico degli interventi, posizionato sulle attività più recenti (in fondo all'elenco).<br>3. L'utente scorre l'elenco verso l'alto per vedere man mano le attività precedenti. | Sono consultabili tutte e sole le attività del contatto, in ordine cronologico dalla più vecchia (in alto) alla più recente (in basso), come i messaggi di una chat. |
| **UC6** | 1. Da qualunque schermata l'utente seleziona "Agenda" nella barra superiore.<br>2. L'applicazione mostra il giorno corrente nella vista giornaliera con le attività di tutti i contatti ordinate per orario di inizio (e quelle senza orario in cima).<br>3. L'utente può cambiare vista tra giorno, settimana e mese, premere le frecce per passare al periodo precedente o successivo, oppure selezionare un giorno dalle viste settimanale/mensile per aprirne il dettaglio giornaliero.<br>*Flusso alternativo (data specifica o Oggi):* 3a. L'utente indica giorno, mese e anno nel selettore della data (o preme "Oggi"); l'agenda mostra quel periodo mantenendo la vista attiva. Se la data non è valida, il sistema segnala l'errore e resta sul periodo visualizzato (DAT.5). | L'agenda si aggiorna mostrando le attività del periodo e della vista selezionati. |
| **UC7** | 1. L'utente seleziona il contatto per cui creare l'attività (include UC4).<br>2. Dalla scheda contatto seleziona "Nuova attività".<br>3. Inserisce il titolo obbligatorio dell'intervento; data odierna preimpostata, orario, descrizione e note facoltativi.<br>4. Conferma il salvataggio.<br>*Flusso alternativo:* se un campo obbligatorio manca o un formato è errato (DAT.5), il sistema segnala l'errore e mantiene i dati inseriti senza salvare. | L'attività nasce con stato *da fare* e viene registrata sia nello storico del contatto sia nell'agenda del giorno corrispondente. |
| **UC8** | 1. L'utente apre un'attività esistente e non annullata tramite lo storico (UC5) o tramite l'agenda (UC6).<br>2. Compila o aggiorna la descrizione dei lavori svolti e le note sui materiali mancanti; se serve corregge anche titolo, data e orario.<br>3. Conferma il salvataggio.<br>*Flusso alternativo:* se un campo obbligatorio manca o un formato è errato (DAT.5), il sistema segnala l'errore e mantiene i dati inseriti senza salvare. Se l'attività è annullata si può solo consultare (FUN.6.2). | I dati aggiornati dell'attività vengono memorizzati e rimangono consultabili. |
| **UC9** | *(Punto di estensione: cambio stato in UC8)*<br>1. L'utente apre un'attività con stato *da fare* o *parziale*; il sistema mostra lo stato e i pulsanti dei soli cambi ammessi (FUN.6.3).<br>2. L'utente seleziona "Segna parziale" (solo da *da fare*) o "Segna completata" (scelta in bozza, annullabile prima di salvare).<br>3. L'utente conferma il salvataggio del form ("Salva").<br>*Flusso alternativo:* se l'utente esce o chiude l'applicazione senza premere "Salva", né i dati né il cambio di stato vengono salvati. | Lo stato dell'attività (insieme a eventuali modifiche ai dati) viene salvato e recepito sia nello storico che nell'agenda. |
| **UC10** | *(Punto di estensione: annullamento in UC8)*<br>1. L'utente apre un'attività con stato *da fare* o *parziale* e seleziona "Annulla attività".<br>2. Il sistema richiede la motivazione obbligatoria dell'annullamento e una conferma esplicita nel dialogo dedicato (GUI.6).<br>3. L'utente inserisce la motivazione, conferma il dialogo e poi conferma il salvataggio definitivo nel form ("Salva").<br>*Flusso alternativo:* se la motivazione è vuota o supera il limite il sistema segnala l'errore e non procede; se l'utente torna indietro o chiude l'applicazione senza premere "Salva", l'attività resta com'era. | L'attività viene contrassegnata in modo definitivo come *annullata* con la relativa motivazione; non viene eliminata ma resta visibile con marcatura grafica dedicata (GUI.8). |

---

## 5. Requisiti specifici

### 5.1 Requisiti funzionali (FUN)

| ID | Requisito / Rationale | Pri. | Fonte |
|---|---|---|---|
| **FUN.1** | Il sistema deve permettere di creare un contatto (cliente o cantiere) inserendone i dati a mano.<br>*Rationale:* il committente non ha un archivio da importare. | M | D2.2 |
| FUN.1.1 | Per ogni contatto il sistema deve poter memorizzare nome, cognome, indirizzo, telefoni, codice fiscale, partita IVA e tipo; obbligatorietà e formati sono in DAT.1 (5.2). | M | D2.1 |
| FUN.1.2 | Codice fiscale e partita IVA devono essere facoltativi.<br>*Rationale:* il committente li vuole "se possibile"; servono per la fatturazione. | M | D2.1 |
| FUN.1.3 | Un cantiere deve essere trattato come un contatto e salvato nella stessa rubrica dei clienti.<br>*Rationale:* i lavori in uno stesso luogo si registrano con il nome del luogo, senza una struttura separata. | M | D2.4, D2.5, D5.3 |
| FUN.1.4 | Il sistema potrebbe permettere di indicare se il contatto è un privato o un'azienda.<br>*Rationale:* distinzione utile ma non fondamentale. | C | D2.3 |
| **FUN.2** | Il sistema deve permettere di modificare i dati di un contatto esistente.<br>*Rationale:* necessario per correggere i dati. | M | Impl. |
| **FUN.3** | Il sistema deve mostrare la rubrica: l'elenco di tutti i contatti salvati (clienti e cantieri), in ordine alfabetico per nome e poi per cognome. | M | D5.3 |
| FUN.3.1 | Il sistema potrebbe permettere di cercare un contatto per nome, cognome, telefono, codice fiscale o partita IVA.<br>*Rationale:* la rubrica cresce negli anni; non discusso. | C | Impl. |
| **FUN.4** | Il sistema deve permettere di creare un'attività associata a un contatto. | M | D3.1, D5.1 |
| FUN.4.1 | Un'attività deve poter contenere titolo, data, orario indicativo, descrizione, note e il contatto a cui appartiene; obbligatorietà e formati sono in DAT.2 (5.2). | M | D3.1 |
| FUN.4.2 | Per creare un'attività deve bastare inserire il titolo: la data ha un valore predefinito (DAT.2.2), l'orario è facoltativo (DAT.2.3), il contatto è quello della scheda aperta, e descrizione e note si compilano dopo.<br>*Rationale:* il titolo dice cosa c'è da fare, il resto si scrive a lavoro svolto. | M | D3.3 |
| FUN.4.3 | L'orario di un'attività deve essere indicativo e facoltativo, nel formato di DAT.2.3.<br>*Rationale:* il committente non chiede precisione oraria; l'orario serve solo a ordinare le attività. | M | D3.2, Team |
| **FUN.5** | Il sistema deve permettere di modificare i dati di un'attività esistente, purché non sia annullata. | M | D3.4 |
| FUN.5.1 | Dopo l'intervento l'utente deve poter compilare e aggiornare descrizione e note, anche più volte. | M | D3.3, D3.4, O1, O2 |
| **FUN.6** | Ogni attività deve avere uno stato tra: *da fare*, *parziale*, *completata*, *annullata*.<br>*Rationale:* il committente ha citato *completata*, *parziale* e *annullata* e considera opzionale indicare lo stato; lo stato iniziale *da fare* è stato aggiunto dal team perché ogni attività nasce prima dell'intervento. | M | D3.5, Impl., O1 |
| FUN.6.1 | L'utente deve poter segnare un'attività come *parziale* o *completata*. | M | D3.5 |
| FUN.6.2 | Lo stato *annullata* deve essere definitivo: un'attività annullata non può essere modificata né tornare ad altri stati.<br>*Rationale:* semplifica lo storico, che resta una registrazione fedele di ciò che è avvenuto. | M | Impl. |
| FUN.6.3 | Il sistema deve ammettere solo queste transizioni di stato: da *da fare* a *parziale*; da *da fare* o *parziale* a *completata*; da *da fare* o *parziale* ad *annullata*. Un'attività *completata* non può essere annullata.<br>*Rationale:* la Figura 8.1 illustra queste transizioni. | M | Impl. |
| **FUN.7** | Il sistema deve permettere di registrare un lavoro di più giorni con più attività dello stesso contatto, una per ogni giorno lavorato.<br>*Rationale:* il committente non ha chiesto una funzione di pianificazione di cantiere. | M | D3.6 |
| **FUN.8** | Il sistema deve permettere di annotare materiali usati, mancanti o necessari come testo libero nelle note dell'attività. | M | D4.1, O1, O3 |
| FUN.8.1 | L'utente deve poter scrivere ciò che serve per la visita successiva nelle note dell'attività del giorno stesso, senza creare quella del giorno dopo. | M | D4.2, O3 |
| **FUN.9** | Il sistema deve mostrare lo storico di un contatto: l'elenco di tutte le sue attività (di qualunque stato e data), a scorrimento verticale, in ordine cronologico crescente di data e orario, dalla più vecchia in alto alla più recente in basso, come i messaggi di una chat.<br>*Rationale:* il committente vuole vedere cosa è stato fatto per ogni cliente e, a fine mese, ritrovare gli interventi per la fatturazione scorrendo l'elenco. La fattura è compilata a mano dall'utente, fuori dal sistema (7.2). Il formato a elenco, al posto di un calendario con viste a mese o a giorno, è una scelta del team. | M | D5.1, D5.2, O1, O4, Team |
| FUN.9.1 | All'apertura della scheda lo storico deve essere posizionato in fondo all'elenco, sulle attività più recenti; scorrendo verso l'alto l'utente deve vedere man mano le attività precedenti, fino alla prima registrata.<br>*Rationale:* come in una chat, la parte più consultata è la più recente. Le attività programmate con data futura sono le ultime dell'elenco. | M | D5.2, O4, Team |
| FUN.9.2 | Nello storico, tra le attività dello stesso giorno, quelle senza orario devono precedere quelle con orario. | M | Impl. |
| **FUN.10** | Il sistema deve fornire un'agenda che mostra le attività di tutti i contatti nelle viste giornaliera, settimanale e mensile.<br>*Rationale:* il committente vuole un calendario generale con le attività di tutti i clienti (D6.2) e ha citato le viste giornaliera e mensile (D6.1); quella settimanale è stata aggiunta dal team. | M | D6.1, D6.2, O2, Team |
| FUN.10.1 | L'utente deve poter passare al periodo precedente o successivo (giorno, settimana o mese in base alla vista attiva) con apposite frecce, nel passato e nel futuro, anche dove non ci sono attività. | M | D6.1, Team |
| FUN.10.2 | Nella vista giornaliera le attività devono essere mostrate in un elenco a scorrimento verticale, in ordine crescente di orario; nelle viste settimanale e mensile le attività devono essere distribuite sui giorni del periodo con lo stesso ordinamento giornaliero e la selezione di un giorno deve aprire la vista giornaliera. | M | D6.1, Team |
| FUN.10.3 | Le attività senza orario devono essere mostrate all'inizio del giorno, prima di quelle con orario. L'ordine tra attività senza orario, o con lo stesso orario, non è vincolato.<br>*Rationale:* l'orario è facoltativo (DAT.2.3): un'attività senza orario non ha una posizione nell'ordine per orario e va collocata in un punto prevedibile. | M | Impl. |
| FUN.10.4 | A ogni apertura l'agenda deve mostrare il giorno corrente (data del PC) nella vista giornaliera; da questo l'utente si sposta con le frecce (FUN.10.1), cambia vista (FUN.10) o sceglie una data (FUN.11). Quando si torna all'agenda da un'attività aperta dall'agenda, devono essere mantenuti la vista e il periodo che si stavano guardando. | M | Team |
| **FUN.11** | Il sistema deve permettere di andare direttamente a un giorno specifico dell'agenda indicando giorno, mese e anno, mantenendo la vista attiva. Dal periodo raggiunto l'utente deve poter continuare a spostarsi con le frecce (FUN.10.1). Una data non valida è trattata come in DAT.5.<br>*Rationale:* con le sole frecce l'utente dovrebbe premerle molte volte per raggiungere giorni lontani. | M | Team |
| **FUN.12** | Il sistema deve permettere di annullare un'attività *da fare* o *parziale* indicando un motivo. | M | D7.1 |
| FUN.12.1 | Un'attività annullata deve restare nello storico e nell'agenda, contrassegnata come annullata e con il motivo registrato. | M | D7.1 |
| FUN.12.2 | Il sistema non deve permettere di eliminare definitivamente un'attività.<br>*Rationale:* lo storico deve restare completo per ritrovare gli interventi da fatturare e per la consultazione negli anni. | M | D7.1 |
| **FUN.13** | Il sistema dovrebbe registrare le modifiche e gli annullamenti delle attività, con data, tipo di modifica e motivo.<br>Nella v1 il registro è salvato insieme agli altri dati e non ha una schermata per consultarlo.<br>*Rationale:* senza account distinti l'autore della modifica non si può registrare. | S | D7.2 |
| **FUN.14** | Il sistema potrebbe mostrare una notifica a fine giornata per ricordare di compilare le note.<br>*Rationale:* il committente la considera opzionale. Non è realizzato nella v1. | C | D9.3 |
| **FUN.15** | Il sistema deve salvare i dati in modo persistente e ritrovarli alla riapertura dell'applicazione. | M | D9.2 |
| FUN.15.1 | Lo storico deve restare consultabile per anni: nessun dato deve essere cancellato automaticamente. | M | D9.2 |

### 5.2 Requisiti sui dati (DAT)

Definiscono attributi, formati e valori ammessi. Dove un campo è indicato come obbligatorio o facoltativo e per le lunghezze massime e i valori predefiniti, la scelta è un'assunzione del team (`Impl.`).

| ID | Requisito / Rationale | Valori ammessi / predefinito | Pri. | Fonte |
|---|---|---|---|---|
| **DAT.1** | **Contatto.** Il sistema deve poter memorizzare per ogni contatto gli attributi seguenti. | – | M | D2.1 |
| DAT.1.1 | *Nome* (o denominazione, per aziende e cantieri). | Testo, obbligatorio, massimo 100 caratteri | M | Impl. |
| DAT.1.2 | *Cognome*. | Testo, facoltativo, massimo 100 caratteri | M | D2.1, Impl. |
| DAT.1.3 | *Indirizzo*. | Testo, facoltativo, massimo 200 caratteri | M | D2.1, Impl. |
| DAT.1.4 | *Telefono*: uno o più numeri. | Facoltativo; ogni numero deve includere il prefisso internazionale con `+` iniziale (predefinito `+39`) e da 6 a 15 cifre complessive (spazi ammessi per leggibilità, ignorati nel controllo duplicati); lo stesso numero non può essere ripetuto nel contatto | M | D2.1, Impl. |
| DAT.1.5 | *Codice fiscale*. | Facoltativo; 16 caratteri alfanumerici (persone fisiche) oppure 11 cifre (aziende ed enti). Per i contatti di tipo *azienda* sono ammesse solo 11 cifre e il valore deve coincidere con la partita IVA | M | D2.1 |
| DAT.1.6 | *Partita IVA*. | Facoltativa; 11 cifre. Per i contatti di tipo *azienda*, se è compilato uno solo tra codice fiscale e partita IVA viene copiato automaticamente nell'altro campo | M | D2.1 |
| DAT.1.7 | *Tipo*: privato oppure azienda. | Facoltativo; nessun valore predefinito | C | D2.3 |
| **DAT.2** | **Attività.** Il sistema deve poter memorizzare per ogni attività gli attributi seguenti. | – | M | D3.1 |
| DAT.2.1 | *Titolo*. | Testo breve, obbligatorio, massimo 100 caratteri | M | D3.1, D3.3 |
| DAT.2.2 | *Data*. | Data di calendario (gg/mm/aaaa), obbligatoria; predefinita: data corrente, che vale anche se il campo è lasciato vuoto | M | D3.1, Impl. |
| DAT.2.3 | *Orario indicativo* di inizio. Non è previsto un orario di fine. | Ora del giorno (hh:mm), facoltativa; predefinita: vuota. In inserimento sono ammessi anche l'ora a una cifra e il punto al posto dei due punti (ad esempio 9.30) | M | D3.2, Team |
| DAT.2.4 | *Descrizione*. | Testo libero, facoltativo alla creazione, massimo 5000 caratteri | M | D3.3, Impl. |
| DAT.2.5 | *Note*: vi si annotano anche i materiali (FUN.8). | Testo libero, facoltativo, massimo 5000 caratteri | M | D3.1, D4.1 |
| DAT.2.6 | *Contatto* a cui appartiene l'attività. | Riferimento obbligatorio a un contatto esistente | M | D5.1 |
| **DAT.3** | **Stato.** Lo stato di un'attività deve assumere uno dei valori *da fare*, *parziale*, *completata*, *annullata*. | Predefinito alla creazione: *da fare* | M | D3.5, Impl. |
| DAT.3.1 | Il *motivo di annullamento* è obbligatorio quando lo stato è *annullata*, altrimenti vuoto. | Testo, massimo 1000 caratteri | M | D7.1 |
| **DAT.4** | **Registro modifiche.** Ogni voce dovrebbe contenere data e ora, attività interessata, tipo di modifica e motivo (se presente). | Motivo facoltativo | S | D7.2 |
| **DAT.5** | **Dati non validi.** Quando un dato inserito non rispetta i vincoli di questa sezione (campo obbligatorio vuoto, lunghezza oltre il massimo, numero di telefono non conforme o ripetuto, formato non valido di codice fiscale, partita IVA, incoerenza fiscale per azienda, data o orario non validi), il sistema non deve salvarlo, deve mostrare un messaggio che indica il campo e il motivo e deve conservare gli altri dati inseriti nel modulo perché possano essere corretti. | – | M | Impl. |

### 5.3 Requisiti della GUI (GUI)

Le schermate e le transizioni sono illustrate nella Figura 8.2. La colonna *Fonte* indica anche i requisiti funzionali che la GUI realizza.

| ID | Requisito / Rationale | Pri. | Fonte |
|---|---|---|---|
| **GUI.1** | L'applicazione deve avere le schermate: *Home* (rubrica), *Form contatto*, *Scheda contatto*, *Form attività*, *Agenda*. | M | D5.3, D5.1, D6.2; FUN.3, FUN.9, FUN.10 |
| GUI.1.1 | La navigazione deve rispettare queste regole: dalla barra superiore, presente in ogni schermata, si accede alla Home e all'Agenda; dalla Home si accede alla Scheda contatto e al Form contatto (nuovo contatto); dalla Scheda contatto si accede al Form contatto (modifica) e al Form attività; dall'Agenda si accede al Form attività; da ogni schermata si torna alla schermata di provenienza.<br>*Rationale:* la Figura 8.2 illustra queste regole. | M | Impl. |
| GUI.1.2 | Da ogni schermata deve essere possibile chiudere l'applicazione.<br>*Rationale:* chiudere la scheda del browser non ferma il programma. | M | Impl. |
| GUI.1.3 | **Layout responsive.** L'interfaccia grafica dovrebbe adattarsi alla larghezza della finestra, fino a quella di uno smartphone, senza scorrimento orizzontale della pagina.<br>*Rationale:* prepara l'uso da cellulare, che nella v1 non è possibile perché si accettano connessioni solo dallo stesso PC (NFR.7). | S | Team |
| **GUI.2** | **Home.** La schermata iniziale deve mostrare la rubrica: l'elenco di tutti i contatti e cantieri salvati. | M | D5.3; FUN.3 |
| GUI.2.1 | Dalla Home deve essere possibile creare un nuovo contatto. | M | D2.2; FUN.1 |
| GUI.2.2 | Una voce della barra superiore, visibile dalla Home e da ogni altra schermata, deve permettere di aprire l'agenda.<br>*Rationale:* nell'intervista il committente ha indicato un menu a tendina (D6.2); il team ha scelto una voce sempre visibile, più rapida da trovare e da usare (NFR.1). | M | D6.2, Team; FUN.10 |
| GUI.2.3 | La selezione di un contatto nella rubrica deve aprirne la scheda. | M | D5.1; FUN.9 |
| **GUI.3** | **Form contatto.** Un modulo deve permettere di inserire o modificare i dati di un contatto. | M | D2.1, D2.2; FUN.1, FUN.2 |
| GUI.3.1 | I campi facoltativi non devono impedire il salvataggio se vuoti. | M | D2.1; FUN.1.2, DAT.1 |
| **GUI.4** | **Scheda contatto.** In alto devono comparire il nome e gli altri dati del contatto (DAT.1) che sono stati compilati e, subito sotto, il suo storico (FUN.9). La scheda non deve offrire la selezione di mese o anno. | M | D5.1, Team; FUN.9 |
| GUI.4.1 | La scheda deve offrire l'opzione di creare una nuova attività con i campi di DAT.2. | M | D5.1; FUN.4 |
| GUI.4.2 | Dallo storico deve essere possibile aprire un'attività per consultarla o modificarla. | M | Impl.; FUN.5 |
| GUI.4.3 | Ogni attività nello storico dovrebbe mostrare data, orario (se presente), titolo e stato; se è annullata, anche il motivo. | S | Impl.; FUN.9 |
| GUI.4.4 | **Azioni rapide.** La scheda contatto potrebbe offrire un pulsante per copiare l'indirizzo e, accanto a ogni numero di telefono, un collegamento per chiamarlo.<br>*Rationale:* la chiamata parte solo se sul dispositivo c'è un programma per telefonare. | C | Team; GUI.4 |
| **GUI.5** | **Form attività.** Un modulo deve permettere di inserire o modificare titolo, data, orario, descrizione e note. Per un'attività esistente il modulo deve mostrare anche lo stato, che si sceglie con i comandi di GUI.5.2 e GUI.6 e diventa definitivo al salvataggio del form. | M | D3.1, D3.2; FUN.4, FUN.5 |
| GUI.5.1 | Per salvare una nuova attività il form deve applicare le regole di FUN.4.2. | M | D3.3; FUN.4.2 |
| GUI.5.2 | Dal form deve essere possibile selezionare lo stato *parziale* o *completata*, confermandolo con il salvataggio del form. | M | D3.5; FUN.6.1 |
| **GUI.6** | **Annullamento.** L'opzione di annullamento deve chiedere il motivo (DAT.3.1) e una conferma prima di impostare lo stato *annullata*, che diventa definitivo al salvataggio del form. | M | D7.1; FUN.12 |
| **GUI.7** | **Agenda.** La schermata deve realizzare l'agenda (FUN.10) con il selettore delle viste (giorno, settimana, mese) e le frecce per cambiare periodo (FUN.10.1). | M | D6.2; FUN.10 |
| GUI.7.1 | Ogni attività nell'agenda dovrebbe mostrare orario (se presente), contatto, titolo e stato; se è annullata, anche il motivo. | S | Impl.; FUN.10 |
| GUI.7.2 | Dall'agenda deve essere possibile aprire un'attività per consultarla o modificarla. | M | Impl.; FUN.5 |
| GUI.7.3 | L'agenda deve offrire, accanto alle frecce, un comando per indicare giorno, mese e anno e andare a quel periodo mantenendo la vista attiva; il comando propone come valore iniziale il giorno visualizzato. Un pulsante deve riportare al giorno corrente. | M | Team; FUN.11 |
| **GUI.8** | Le attività annullate devono essere distinguibili visivamente dalle altre nell'agenda e nello storico. | M | D7.1; FUN.12.1 |

### 5.4 Requisiti non funzionali (NFR)

| ID | Requisito / Rationale | Pri. | Fonte |
|---|---|---|---|
| **NFR.1** | **Usabilità.** L'applicazione deve essere semplice da usare, con poche informazioni da compilare. Il requisito è reso misurabile da NFR.1.1 e NFR.1.2 e verificato con una prova d'uso con il committente (sezione 10).<br>*Rationale:* il committente chiede poche informazioni da scrivere e nessuna complicazione. | M | D9.4 |
| NFR.1.1 | Il sistema deve permettere di creare un'attività dalla Home in ≤ 6 click, esclusa la digitazione del titolo. | M | D3.3, D9.4 |
| NFR.1.2 | Ogni utente dovrebbe completare ciascuno dei casi d'uso UC6, UC7 e UC8 in ≤ 2 minuti senza aiuto. | S | D9.4 |
| **NFR.2** | **Affidabilità.** Dopo ogni operazione di salvataggio i dati devono essere scritti in modo persistente, così da non perderli in caso di chiusura inattesa.<br>*Rationale:* il lavoro di una giornata non deve andare perso. | M | Team |
| **NFR.3** | **Efficienza.** L'apertura di una scheda contatto deve richiedere meno di 2 secondi con 5000 attività salvate in totale, anche se tutte dello stesso contatto.<br>*Rationale:* il committente vuole consultare la storia per anni (D9.2). | M | Team |
| **NFR.4** | **Portabilità.** L'applicazione deve funzionare su Windows 11. | M | D9.1 |
| **NFR.5** | **Manutenibilità.** Le funzioni su contatti, attività e agenda devono essere eseguibili senza la GUI, così che il sistema possa evolvere verso l'uso da cellulare e da più dispositivi (FUT.1, FUT.2) sostituendo o aggiungendo solo l'interfaccia. Il criterio di verifica è in 10.1. | M | D9.1, Team |
| **NFR.6** | **Funzionamento offline.** L'applicazione deve funzionare senza connessione a Internet e senza servizi da installare. | M | D9.2 |
| **NFR.7** | **Sicurezza.** I dati devono essere salvati solo in locale e non devono essere inviati ad altri computer; l'applicazione deve accettare connessioni solo dallo stesso PC (A1).<br>*Rationale:* il committente ha detto che solo il suo team di lavoro deve accedere tramite pc. | M | D8.2 |

### 5.5 Vincoli (VIN)

Non descrivono il comportamento del software ma sono vincoli di progetto decisi dal team (secondo IEEE 830).

| ID | Requisito / Rationale | Pri. | Fonte |
|---|---|---|---|
| **VIN.1** | Il sistema deve essere scritto in Java, usando le caratteristiche del linguaggio: package, interfacce, classi astratte, collection, costrutti moderni. | M | Team |
| **VIN.2** | Il codice deve essere organizzato in progetti Eclipse con Maven, test in una cartella separata e nessun riferimento a percorsi assoluti. | M | Team |
| **VIN.3** | Il database deve essere embedded; non devono essere necessari servizi esterni da installare. | M | Team |
| **VIN.4** | Le dipendenze esterne devono essere gestite con Maven (ad esempio log4j). | M | Team |
| **VIN.5** | Il sistema deve avere casi di test JUnit di unità, con descrizione nella documentazione. | M | Team |
| **VIN.6** | Lo sviluppo deve usare GitHub con commit di tutti i membri, branch, issue, pull request e code review; il `.gitignore` deve escludere i file generati ma non il `.project`. | M | Team |
| **VIN.7** | La modellazione deve usare StarUML e il progetto StarUML deve essere caricato nel repository. | M | Team |
| **VIN.8** | Nel repository il codice deve essere separato dai documenti (`code/` e `docs/`). | M | Team |

---

## 6. Priorità dei requisiti (MoSCoW)

### 6.1 Scelta della tecnica

Per classificare i requisiti si usa **MoSCoW** (Must, Should, Could, Won't). Il **modello di Kano** non è stato scelto perché richiede, per ogni funzione, un questionario al committente sulla soddisfazione in presenza e in assenza della funzione, mentre si dispone di una sola intervista. MoSCoW permette invece di decidere in modo semplice cosa deve entrare nella v1.

### 6.2 Criteri

| Priorità | Criterio |
|---|---|
| **M** – Must | Indispensabile per la v1: emerso dal committente, deciso dal team o necessario per rendere coerenti gli altri requisiti |
| **S** – Should | Importante ma non indispensabile: miglioramento implicito oppure proposta del team |
| **C** – Could | Utile ma non fondamentale, oppure idea la cui utilità per il committente è ancora incerta |
| **W** – Won't | Non nella v1: rimandato (sezione 7.1) o escluso (sezione 7.2) |

Nel testo dei requisiti il verbo segue la priorità: *deve* per i Must, *dovrebbe* per i Should, *potrebbe* per i Could.

### 6.3 Riepilogo

| Tipo | Must | Should | Could | Won't | Totale |
|---|---|---|---|---|---|
| FUN – Funzionali | 33 | 1 | 3 | – | 37 |
| DAT – Dati | 17 | 1 | 1 | – | 19 |
| GUI – Interfaccia | 20 | 3 | 1 | – | 24 |
| NFR – Non funzionali | 8 | 1 | – | – | 9 |
| VIN – Vincoli | 8 | – | – | – | 8 |
| FUT – Futuri | – | – | – | 11 | 11 |
| **Totale** | **86** | **6** | **5** | **11** | **108** |

---

## 7. Requisiti futuri e fuori scope

### 7.1 Evoluzioni previste (Won't nella v1)

| ID | Requisito | Pri. | Fonte |
|---|---|---|---|
| FUT.1 | Il sistema potrà essere usato da cellulare, collegandosi in rete. | W | D9.1 |
| FUT.2 | Il sistema potrà essere usato da più dispositivi sugli stessi dati, ad esempio da ogni utente con il proprio. | W | D9.1 |
| FUT.3 | L'accesso da più dispositivi potrà essere protetto da una password unica generale, da non condividere con estranei al sistema. | W | D8.3 |
| FUT.4 | Quando gli utenti avranno account distinti, il registro delle modifiche indicherà anche chi ha effettuato ciascuna modifica. | W | D7.2 |
| FUT.5 | L'applicazione web e il database potranno essere ospitati su cloud anziché sul solo PC locale. | W | Team |
| FUT.6 | Le attività dell'agenda potranno essere sincronizzate con il calendario esterno del committente o del cliente (Google Calendar o Calendario Apple/iPhone); non incluso nella v1 perché richiede servizi esterni e l'invio dei dati fuori dal PC (NFR.6, NFR.7). | W | Team |
| FUT.7 | Il sistema potrà verificare e visualizzare la posizione di contatti e cantieri tramite Google Maps (non incluso nella v1 per rispettare NFR.6 offline e NFR.7). | W | Team |
| FUT.8 | Il sistema potrà eseguire backup automatici ed esportare i dati (ad esempio un riepilogo mensile degli interventi a supporto della fatturazione). | W | Team |
| FUT.9 | Il sistema potrà inviare notifiche push e promemoria automatici su smartphone (evoluzione di FUN.14, D9.3). | W | Team |
| FUT.10 | I contatti della rubrica potranno essere sincronizzati con la rubrica del telefono. | W | Team |
| FUT.11 | Il sistema potrà esporre un'interfaccia conforme al protocollo REST API su HTTP/JSON per l'integrazione con futuri client esterni o servizi terzi (FUT.1, FUT.5, FUT.6). | W | Team |

Le evoluzioni saranno specificate in dettaglio quando verranno pianificate.

### 7.2 Esclusioni

| Funzione esclusa | Motivo |
|---|---|
| Utente master, ruoli e permessi | Decisione del team: la v1 è senza account distinti (D8.1) |
| Gestione del magazzino: giacenze, soglie minime, riordino, costi dei materiali | Non emersa nell'intervista (D4.3) |
| Compilazione ed emissione delle fatture | Confermato: la fatturazione non è svolta dal sistema. L'utente compila a mano la fattura mensile a partire dallo storico del contatto (FUN.9) |
| Lista dei materiali generata automaticamente | Il committente chiede per ora solo una nota (D4.2) |
| Gestione dell'accesso del team di lavoro (credenziali, permessi) | Il committente ha detto che solo il suo team di lavoro deve poter accedere tramite pc (D8.2). Non è necessaria in una v1 senza account distinti; vedi NFR.7 e FUT.3 |
| Filtro dello storico per periodo e selezione di mese e anno nella scheda contatto | Lo storico si scorre (FUN.9.1); la scelta di una data è solo nell'agenda (FUN.11). |
| Mezza giornata e giornata intera come durata di un'attività | Sostituite da un solo orario indicativo (DAT.2.3); modifica rispetto a D3.2 |
| Orario di fine delle attività | Non previsto (DAT.2.3) |
| Eliminazione definitiva delle attività | Si usa l'annullamento (FUN.12.2) |
| Eliminazione di un contatto | Il suo storico deve restare consultabile (FUN.15.1) |

---

## 8. Modelli di comportamento

I diagrammi di stato (8.1 e 8.2) sono realizzati con StarUML, salvati in `docs/uml/` ed esportati in `docs/uml/export/`. Gli altri diagrammi (classi, sequenza, comunicazione, attività, componenti, package) fanno parte del Documento 4 (Design).

### 8.1 Stati di un'attività

![Diagramma di stato dell'attività](../uml/export/mplan-fsm-attività.jpg)

*Figura 8.1 – Stati di un'attività (illustra FUN.5, FUN.6, FUN.12, DAT.3, DAT.5 e FUN.13; transizioni nella forma `evento(parametri) [guardia] / effetto`, macchina di Mealy; Aperta è uno stato composto che raggruppa da fare e parziale).*

*Tabella 8.1 – Transizioni dell'attività.*

| Stato di origine | Evento [guardia] | Effetto | Stato di arrivo |
|---|---|---|---|
| (iniziale) | crea(dati) [dati validi] | salva l'attività con stato *da fare* | Aperta (*da fare*) |
| Aperta (*da fare*, *parziale*) | modifica(dati) [dati validi] | salva; registra la modifica | stato invariato |
| Aperta (*da fare*, *parziale*) | modifica(dati, nuovoStato, motivo) [dati validi, transizione ammessa, motivo non vuoto se annullata] | salva dati e stato insieme; registra la modifica se cambiano i dati e il cambio di stato o l'annullamento | stato scelto |
| *Da fare* | segnaParziale | salva lo stato *parziale*; registra il cambio di stato | *Parziale* |
| Aperta (*da fare*, *parziale*) | segnaCompletata | salva lo stato *completata*; registra il cambio di stato | *Completata* |
| Aperta (*da fare*, *parziale*) | annulla(motivo) [motivo non vuoto e conferma] | salva lo stato *annullata* e il motivo; registra l'annullamento | *Annullata* |
| *Completata* | modifica(dati) [dati validi] | salva; registra la modifica | *Completata* |
| *Annullata* | qualunque evento | nessuno: il servizio lo rifiuta (FUN.6.2) | *Annullata* (finale) |

### 8.2 Navigazione tra le schermate

![Diagramma di navigazione tra le schermate della GUI](../uml/export/mplan-fsm-navigazione-gui.jpg)

*Figura 8.2 – Schermate della GUI (illustra GUI.1, GUI.1.1, GUI.1.2, GUI.2.2 e DAT.5).* *MPlanAperta* è uno stato composto e le transizioni che partono dal suo bordo (`apriRubrica`, `apriAgenda`, `chiudi`) sono i comandi della barra superiore.

*Tabella 8.2 – Casi particolari della navigazione.*

| Elemento | Descrizione |
|---|---|
| `[aperto da Home]`, `[aperto da scheda]`, `[aperto da agenda]` | La schermata da cui è stato aperto il Form contatto o il Form attività, memorizzata all'apertura. Il Form contatto si apre dalla Home (`nuovoContatto`) o dalla Scheda contatto (`modificaContatto`); il Form attività dalla Scheda contatto (`nuovaAttivita`, `apriAttivita`) o dall'Agenda (`apriAttivita`) |
| `selezionaContatto(c)` | Memorizza il contatto scelto, mostrato poi nella Scheda contatto |
| `salva(dati)` [dati non validi] | La guardia è falsa: l'evento è scartato, si resta nel Form contatto o nel Form attività e si mostrano gli errori (DAT.5) |
| `apriRubrica`, `apriAgenda` | Aprono la Home e l'Agenda dalla barra superiore. Se la schermata è già aperta, non cambia nulla |
| `indietro` | Torna alla schermata di provenienza; dal Form contatto e dal Form attività torna senza salvare. Dall'Agenda torna alla Home se è stata aperta da lì (`[aperta da Home]`), altrimenti alla schermata da cui è stata aperta. Se il Form attività è stato aperto direttamente dal suo indirizzo, si torna alla Scheda contatto |
| `chiudi` | Chiude l'applicazione, da ogni schermata |

---

## 9. Tracciabilità

### 9.1 Domande dell'intervista → requisiti

| Domanda | Requisiti |
|---|---|
| D1.1 | Sezione 3.1 (contesto attuale) |
| D1.2 | Obiettivi O1–O4 (sezione 2.4) |
| D2.1 | DAT.1, DAT.1.2, DAT.1.3, DAT.1.4, DAT.1.5, DAT.1.6, FUN.1.1, FUN.1.2, GUI.3, GUI.3.1 |
| D2.2 | FUN.1, GUI.2.1, GUI.3 |
| D2.3 | DAT.1.7, FUN.1.4 |
| D2.4 | FUN.1.3 |
| D2.5 | FUN.1.3 |
| D3.1 | DAT.2, DAT.2.1, DAT.2.2, DAT.2.5, FUN.4, FUN.4.1, GUI.5 |
| D3.2 | DAT.2.3, FUN.4.3, GUI.5 |
| D3.3 | DAT.2.1, DAT.2.4, FUN.4.2, FUN.5.1, GUI.5.1, NFR.1.1 |
| D3.4 | FUN.5, FUN.5.1 |
| D3.5 | DAT.3, FUN.6, FUN.6.1, GUI.5.2 |
| D3.6 | FUN.7 |
| D4.1 | DAT.2.5, FUN.8 |
| D4.2 | FUN.8.1 |
| D4.3 | Fuori scope (7.2) |
| D5.1 | DAT.2.6, FUN.4, FUN.9, GUI.1, GUI.2.3, GUI.4, GUI.4.1 |
| D5.2 | FUN.9, FUN.9.1 |
| D5.3 | FUN.1.3, FUN.3, GUI.1, GUI.2 |
| D6.1 | FUN.10, FUN.10.1, FUN.10.2 |
| D6.2 | FUN.10, GUI.1, GUI.2.2, GUI.7 |
| D7.1 | DAT.3.1, FUN.12, FUN.12.1, FUN.12.2, GUI.6, GUI.8 |
| D7.2 | DAT.4, FUN.13, FUT.4 |
| D8.1 | Sezione 2.3, assunzione A1 e fuori scope (7.2) |
| D8.2 | NFR.7 |
| D8.3 | FUT.3 |
| D9.1 | FUT.1, FUT.2, NFR.4, NFR.5 |
| D9.2 | FUN.15, FUN.15.1, NFR.6 |
| D9.3 | FUN.14 |
| D9.4 | NFR.1, NFR.1.1, NFR.1.2 |

### 9.2 Requisiti senza una domanda d'origine

| Fonte | Requisiti |
|---|---|
| Decisione del team (`Team`) | FUN.10.4, FUN.11, GUI.1.3, GUI.4.4, GUI.7.3, NFR.2, NFR.3, VIN.1, VIN.2, VIN.3, VIN.4, VIN.5, VIN.6, VIN.7, VIN.8 |
| Requisito implicito (`Impl.`) | DAT.1.1, DAT.5, FUN.2, FUN.3.1, FUN.6.2, FUN.6.3, FUN.9.2, FUN.10.3, GUI.1.1, GUI.1.2, GUI.4.2, GUI.4.3, GUI.7.1, GUI.7.2 |

### 9.3 Tracciabilità in avanti: requisito → test

Ogni requisito ha un identificatore di test segnaposto `T-<ID requisito>` e un metodo di verifica proposto. I casi di test saranno descritti nel Documento 5 (Testing) mantenendo questi identificatori, così da poter rispondere alla domanda "quale requisito copre questo test?". I requisiti futuri (FUT) non sono verificati nella v1.

**[DA COMPLETARE]** Identificatori e metodi della tabella sono provvisori: vanno confermati con i test del Documento 5.

| Requisito | Test (segnaposto) | Metodo proposto |
|---|---|---|
| FUN.1 | T-FUN.1 | Test di sistema |
| FUN.1.1 | T-FUN.1.1 | Test di sistema |
| FUN.1.2 | T-FUN.1.2 | Test di sistema |
| FUN.1.3 | T-FUN.1.3 | Test di sistema |
| FUN.1.4 | T-FUN.1.4 | Test di sistema |
| FUN.2 | T-FUN.2 | Test di sistema |
| FUN.3 | T-FUN.3 | Test di sistema |
| FUN.3.1 | T-FUN.3.1 | Test di sistema |
| FUN.4 | T-FUN.4 | Test di sistema |
| FUN.4.1 | T-FUN.4.1 | Test di sistema |
| FUN.4.2 | T-FUN.4.2 | Test di sistema |
| FUN.4.3 | T-FUN.4.3 | Test di sistema |
| FUN.5 | T-FUN.5 | Test di sistema |
| FUN.5.1 | T-FUN.5.1 | Test di sistema |
| FUN.6 | T-FUN.6 | Test di sistema |
| FUN.6.1 | T-FUN.6.1 | Test di sistema |
| FUN.6.2 | T-FUN.6.2 | Test di sistema |
| FUN.6.3 | T-FUN.6.3 | Test di sistema |
| FUN.7 | T-FUN.7 | Test di sistema |
| FUN.8 | T-FUN.8 | Test di sistema |
| FUN.8.1 | T-FUN.8.1 | Test di sistema |
| FUN.9 | T-FUN.9 | Test di sistema |
| FUN.9.1 | T-FUN.9.1 | Prova d'uso |
| FUN.9.2 | T-FUN.9.2 | Test di unità |
| FUN.10 | T-FUN.10 | Test di sistema |
| FUN.10.1 | T-FUN.10.1 | Test di sistema |
| FUN.10.2 | T-FUN.10.2 | Test di sistema |
| FUN.10.3 | T-FUN.10.3 | Test di sistema |
| FUN.10.4 | T-FUN.10.4 | Test di sistema |
| FUN.11 | T-FUN.11 | Test di sistema |
| FUN.12 | T-FUN.12 | Test di sistema |
| FUN.12.1 | T-FUN.12.1 | Test di sistema |
| FUN.12.2 | T-FUN.12.2 | Test di sistema |
| FUN.13 | T-FUN.13 | Test di sistema |
| FUN.14 | T-FUN.14 | Nessuno: non realizzato nella v1 |
| FUN.15 | T-FUN.15 | Test di sistema |
| FUN.15.1 | T-FUN.15.1 | Test di sistema |
| DAT.1 | T-DAT.1 | Test di unità |
| DAT.1.1 | T-DAT.1.1 | Test di unità |
| DAT.1.2 | T-DAT.1.2 | Test di unità |
| DAT.1.3 | T-DAT.1.3 | Test di unità |
| DAT.1.4 | T-DAT.1.4 | Test di unità |
| DAT.1.5 | T-DAT.1.5 | Test di unità |
| DAT.1.6 | T-DAT.1.6 | Test di unità |
| DAT.1.7 | T-DAT.1.7 | Test di unità |
| DAT.2 | T-DAT.2 | Test di unità |
| DAT.2.1 | T-DAT.2.1 | Test di unità |
| DAT.2.2 | T-DAT.2.2 | Test di unità |
| DAT.2.3 | T-DAT.2.3 | Test di unità |
| DAT.2.4 | T-DAT.2.4 | Test di unità |
| DAT.2.5 | T-DAT.2.5 | Test di unità |
| DAT.2.6 | T-DAT.2.6 | Test di unità |
| DAT.3 | T-DAT.3 | Test di unità |
| DAT.3.1 | T-DAT.3.1 | Test di unità |
| DAT.4 | T-DAT.4 | Test di unità |
| DAT.5 | T-DAT.5 | Test di unità |
| GUI.1 | T-GUI.1 | Prova d'uso |
| GUI.1.1 | T-GUI.1.1 | Prova d'uso |
| GUI.1.2 | T-GUI.1.2 | Prova d'uso |
| GUI.1.3 | T-GUI.1.3 | Prova d'uso |
| GUI.2 | T-GUI.2 | Prova d'uso |
| GUI.2.1 | T-GUI.2.1 | Prova d'uso |
| GUI.2.2 | T-GUI.2.2 | Prova d'uso |
| GUI.2.3 | T-GUI.2.3 | Prova d'uso |
| GUI.3 | T-GUI.3 | Prova d'uso |
| GUI.3.1 | T-GUI.3.1 | Prova d'uso |
| GUI.4 | T-GUI.4 | Prova d'uso |
| GUI.4.1 | T-GUI.4.1 | Prova d'uso |
| GUI.4.2 | T-GUI.4.2 | Prova d'uso |
| GUI.4.3 | T-GUI.4.3 | Prova d'uso |
| GUI.4.4 | T-GUI.4.4 | Prova d'uso |
| GUI.5 | T-GUI.5 | Prova d'uso |
| GUI.5.1 | T-GUI.5.1 | Prova d'uso |
| GUI.5.2 | T-GUI.5.2 | Prova d'uso |
| GUI.6 | T-GUI.6 | Prova d'uso |
| GUI.7 | T-GUI.7 | Prova d'uso |
| GUI.7.1 | T-GUI.7.1 | Prova d'uso |
| GUI.7.2 | T-GUI.7.2 | Prova d'uso |
| GUI.7.3 | T-GUI.7.3 | Prova d'uso |
| GUI.8 | T-GUI.8 | Prova d'uso |
| NFR.1 | T-NFR.1 | Prova d'uso |
| NFR.1.1 | T-NFR.1.1 | Prova d'uso |
| NFR.1.2 | T-NFR.1.2 | Prova d'uso |
| NFR.2 | T-NFR.2 | Test di sistema |
| NFR.3 | T-NFR.3 | Test di efficienza |
| NFR.4 | T-NFR.4 | Prova su PC Windows |
| NFR.5 | T-NFR.5 | Ispezione |
| NFR.6 | T-NFR.6 | Prova su PC Windows |
| NFR.7 | T-NFR.7 | Ispezione e prova su PC Windows |
| VIN.1 | T-VIN.1 | Ispezione |
| VIN.2 | T-VIN.2 | Ispezione |
| VIN.3 | T-VIN.3 | Ispezione |
| VIN.4 | T-VIN.4 | Ispezione |
| VIN.5 | T-VIN.5 | Ispezione |
| VIN.6 | T-VIN.6 | Ispezione |
| VIN.7 | T-VIN.7 | Ispezione |
| VIN.8 | T-VIN.8 | Ispezione |

---

## 10. Qualità del software

Le qualità seguono lo standard ISO/IEC 9126, come il Project Plan (9.1): le sei caratteristiche del prodotto (parte 1) e le quattro della qualità in uso (parte 4). Per ciascuna si indica perché conta in questo contesto, dove è richiesta e con quale criterio si decide se è soddisfatta o no.

### 10.1 Qualità del prodotto (ISO/IEC 9126-1)

| Qualità | Perché conta per MPlan | Requisiti | Criterio di verifica |
|---|---|---|---|
| **Funzionalità** | Il software deve fare ciò che serve (adeguatezza), memorizzare correttamente i dati (accuratezza) e tenere lo storico completo, perché serve per ritrovare gli interventi da fatturare (integrità dei dati): per questo non si eliminano le attività. Solo il team di lavoro del committente deve accedere ai dati (D8.2): i dati restano sul PC (sicurezza, *security*). Nella v1 l'interoperabilità non è necessaria perché MPlan non scambia dati con altri sistemi (vedi FUT.11) | Requisiti funzionali Must; DAT.5; FUN.12.2, FUN.15.1, DAT.3.1; NFR.7 | Test: ogni requisito funzionale Must ha un test superato (9.3) e gli scenari UC2–UC10 danno il risultato atteso (4.1). Dopo l'annullamento l'attività è ancora nello storico con stato *annullata* e motivo, e nessuna funzione dell'applicazione elimina un'attività. Ispezione: nella v1 i dati risiedono solo sul PC, l'applicazione accetta connessioni solo dallo stesso PC (indirizzo locale) e non invia dati ad altri computer. Prova: da un altro computer della stessa rete l'interfaccia non si apre |
| **Affidabilità** | Il lavoro di una giornata non deve andare perso (recuperabilità) e un dato non valido non deve far chiudere il programma (tolleranza ai guasti) | NFR.2, FUN.15, DAT.5 | Test: dopo una chiusura forzata successiva a un salvataggio, tutte le attività salvate sono presenti alla riapertura (0 attività perse). Un dato non valido produce un messaggio di errore senza chiusura anomala |
| **Usabilità** | Il committente vuole poche informazioni da compilare e nessuna complicazione (D9.4): il software deve essere facile da capire e da usare, anche in una finestra stretta (GUI.1.3) | NFR.1, FUN.4.2, GUI.1.3, GUI.5.1 | Prova d'uso: un utente crea un'attività (UC7), la aggiorna (UC8) e consulta l'agenda (UC6) senza assistenza; con la finestra larga quanto uno smartphone la pagina non scorre in orizzontale |
| **Efficienza** | Lo storico cresce per anni (comportamento nel tempo) | NFR.3 | Test: l'apertura di una scheda contatto richiede meno di 2 secondi con 5000 attività salvate, tutte dello stesso contatto |
| **Manutenibilità** | È prevista l'evoluzione a cellulare e più dispositivi (modificabilità) e le funzioni si verificano con test JUnit (testabilità, VIN.5) | NFR.5, VIN.5 | Ispezione: le funzioni su contatti, attività e agenda si eseguono da test automatici senza avviare la GUI; per ogni requisito Must funzionale esiste almeno un test JUnit e la copertura è riportata nel Documento 5 |
| **Portabilità** | Funzionamento su Windows senza installare servizi esterni (installabilità) e possibilità di sostituire un componente, ad esempio il database, senza modificare il resto (sostituibilità) | NFR.4, NFR.5, NFR.6, VIN.3 | Prova: su un PC Windows 11 senza Java, dopo aver usato l'installer, l'applicazione si avvia, l'interfaccia si apre nel browser già incluso nel sistema e si eseguono UC2–UC10 senza connessione a Internet. Ispezione: la logica usa l'archivio dei dati solo tramite interfacce, quindi un'altra implementazione si collega senza cambiare la logica né la GUI |

### 10.2 Qualità in uso (ISO/IEC 9126-4)

| Qualità | Perché conta per MPlan | Requisiti | Criterio di verifica |
|---|---|---|---|
| **Efficacia** | L'utente deve riuscire a registrare e a ritrovare ciò che ha fatto | UC2–UC10; FUN.4, FUN.9, FUN.10 | Accettazione: il committente esegue senza assistenza gli scenari principali della sezione 4.1 e il risultato atteso si verifica (12.2) |
| **Produttività** | Registrare il lavoro deve costare poco tempo | NFR.1.1, NFR.1.2 | Prova d'uso: creare un'attività dalla Home richiede al massimo 6 click e UC6, UC7 e UC8 si completano in al massimo 2 minuti (NFR.1.1, NFR.1.2) |
| **Sicurezza** (*safety*) | Usare l'applicazione non deve danneggiare il lavoro della ditta: un intervento registrato non deve andare perso né sparire dallo storico, perché serve per la fattura. MPlan non comanda dispositivi e non può causare danni a persone o cose | FUN.15, NFR.2, FUN.12.2 | Test: dopo una chiusura forzata successiva a un salvataggio le attività salvate sono tutte presenti (10.1, affidabilità) e un'attività annullata resta nello storico con il suo motivo (10.1, funzionalità) |
| **Soddisfazione** | Il committente deve ritenere il software adatto al proprio lavoro | NFR.1 | Accettazione finale: il committente conferma che l'applicazione è adatta all'uso e l'esito è scritto nel registro della validazione (12.3) |

---

## 11. Punti aperti

Tutti i punti aperti sono stati risolti.

---

## 12. Validazione e accettazione

Per validare si controlla con il committente che i requisiti siano quelli giusti; per verificare si controlla che siano scritti bene e realizzati correttamente (sezioni 9.3 e 10).

### 12.1 Piano di validazione

| Attività | Come | Con chi | Quando |
|---|---|---|---|
| Revisione dei requisiti | Si presentano al committente il riassunto delle esigenze e le priorità (sezione 6) | Committente e due membri del team | Prima di iniziare il Design |
| Prova su carta | Si mostrano le bozze delle schermate, disegnate a mano su carta e non pubblicate nel repository, e il modulo cartaceo di esempio, e si percorrono gli scenari di UC2–UC10 | Committente e due membri del team | Dopo la revisione dei requisiti |
| Accettazione finale | Si eseguono sul software gli scenari della sezione 4.1 e si confermano le modifiche alle schermate successive alla revisione (GUI.1.1, GUI.2.2) | Committente e team | Alla consegna |

### 12.2 Criteri di accettazione

Gli scenari principali della sezione 4.1 sono i criteri di accettazione. Un caso d'uso è accettato quando il committente riesce a eseguire lo scenario senza assistenza e si verifica il risultato atteso.

### 12.3 Registro della validazione

| Data | Oggetto | Partecipanti | Esito |
|---|---|---|---|
| 12/11/2026 | Revisione dei requisiti | Committente e due membri del team | Positivo |
| 12/11/2026 | Prova su carta | Committente e due membri del team | Positivo |
| 17/12/2026 – 22/12/2026 | Prima release (0.1.0): grafica e facilità d'uso | Committente e Product Owner | Positivo: accettate senza richieste di modifica |
| **[DA COMPLETARE]** | Accettazione finale | **[DA COMPLETARE]** | **[DA COMPLETARE]** |

La validazione e la verifica dei requisiti sono state svolte alla versione 0.4.0 (12/11/2026).
