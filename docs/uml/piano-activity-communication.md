# Piano operativo – Activity Diagram e Communication Diagram

Documento di coordinamento per realizzare in parallelo su due branch separati i due diagrammi comportamentali mancanti in `docs/deliverables/design.md` (§1.2 e §1.3), evitando conflitti sul file StarUML `docs/uml/mplan.mdj`.

---

## 1. Scelte condivise e ripartizione del lavoro

Per evitare sovrapposizioni con i diagrammi già presenti (`mplan-fsm-attività`, `mplan-fsm-navigazione-gui`, `mplan-sequence-contatto-azienda`, `mplan-sequence-change-request`) e coprire tutti i 5 moduli Maven e i 4 design pattern (`P1–P4`), abbiamo scelto:

| Autore | Diagramma | Argomento | Modello StarUML | File immagine esportato | Sezione `design.md` |
|---|---|---|---|---|---|
| **Michele Bisignano** | **Communication Diagram** *(C3)* | Avvio di MPlan, controllo istanza unica (`127.0.0.1`), inizializzazione persistenza SQLite (`PersistenzaFactory` + `InizializzatoreSchema`), wiring dei moduli/Observer e apertura browser | `Mplan-communication` | `docs/uml/export/mplan-communication-avvio.jpg` | §1.2 |
| **Matteo Poli** | **Activity Diagram** *(A1)* | Gestione operativa della giornata: consultazione Agenda multi-vista (`UC6`) e svolgimento/aggiornamento/annullamento interventi (`UC8–UC10`) con validazione, protezione uscita e notifica Observer | `Mplan-activity` | `docs/uml/export/mplan-activity-giornata.jpg` | §1.3 |

---

## 2. Traccia dei due diagrammi (elementi *UML @ Classroom*)

### 2.1 Communication Diagram – Avvio di MPlan e composizione moduli *(Michele Bisignano)*

**Classi reali di riferimento:** `MPlanApplication`, `ConfigurazioneMPlan`, `PersistenzaFactory`, `InizializzatoreSchema`, `ContestoTransazione`, `AttivitaServiceImpl`, `RegistroModifiche`, `AperturaBrowser` (`mplan-app`, `mplan-persistence`, `mplan-core`).

**Requisiti e pattern coperti:** `NFR.4`, `NFR.6`, `NFR.7`, `Q6`, `Q8`, `D2`, `D6`, `D7`, `D9`, **Factory (`P4`)**, **Observer (`P1`)**.

**Elementi UML da includere:**
- **Frame:** `sd mplan-communication-avvio`
- **Partecipanti / Lifelines (topologia a stella intorno a `ConfigurazioneMPlan`):** `: Utente`, `: MPlanApplication`, `: ConfigurazioneMPlan`, `: PersistenzaFactory`, `: InizializzatoreSchema`, `: DSLContext` (SQLite), `: AttivitaServiceImpl` *(e gli altri servizi/repository creati dalla factory)*, `: RegistroModifiche`, `: AperturaBrowser`, `: Desktop` (OS/Browser).
  - *Nota aperta da valutare in fase di disegno:* decidere se rappresentare nel diagramma solo i collaboratori chiave (lasciando gli altri bean di `ConfigurazioneMPlan` descritti nel testo di `design.md` per maggiore leggibilità) oppure includere tutti i bean creati (tutti e 3 i servizi, tutti e 3 i repository, `GestoreTransazioni`, `Clock` e `ChiusuraApplicazioneImpl`).
- **Numerazione decimale gerarchica** (`1`, `1.1`, `1.2a`, `1.2b`, `1.2b.1`, `1.2b.1.1`, …).
- **Guardie alternative:**
  - `[porta occupata]` → secondo avvio: crea `AperturaBrowser(uri)`, apre il browser su `http://127.0.0.1:<porta>` e termina (`System.exit(0)`);
  - `[porta libera]` → avvio completo del contesto Spring Boot tramite `ConfigurazioneMPlan`;
  - `[browser disponibile]` vs `[browser non disponibile]` in `AperturaBrowser.apri()` (apertura browser vs log dell'indirizzo).
- **Iterazione:** `* [per ogni istruzione DDL]: execute(statement)` in `InizializzatoreSchema.inizializza()` dentro transazione jOOQ.
- **Creazione (`«create»`):** `PersistenzaFactory`, `ContestoTransazione`, `InizializzatoreSchema`, repository/servizi, `RegistroModifiche`, `AperturaBrowser`.
- **Self-message:** es. `verificaPrimoAvvio()`, `creaCartella(file)`, `dividiInStatement(script)`.
- **Wiring Observer:** `aggiungiOsservatore(registroModifiche)` su `AttivitaServiceImpl`.

---

### 2.2 Activity Diagram – Gestione operativa della giornata dall'Agenda agli interventi *(Matteo Poli)*

**Classi reali di riferimento:** `AgendaView`, `Navigatore`, `SelettoreData`, `ElencoAttivita`, `VistaSettimanaAgenda`, `VistaMeseAgenda`, `AgendaService`, `FormAttivitaView`, `BarraStatoAttivita`, `DialogoAnnullamento`, `SupportoForm`, `AttivitaService`, `ValidatoreAttivita`, `GestoreTransazioni`, `RegoleStatoAttivita`, `AttivitaRepository`, `RegistroModifiche`, `RegistroRepository`.

**Requisiti e pattern coperti:** `UC6`, `UC8`, `UC9`, `UC10`, `FUN.5–6`, `FUN.8`, `FUN.10–13`, `DAT.2–5`, `GUI.5–8`, `D4`, `D5`, **Facade (`P2`)**, **Observer (`P1`)**, **Immutable (`P3`)**.

**Elementi UML da includere:**
- **Partizioni (Swimlanes):** `Utente` | `Interfaccia (Vaadin)` | `Core & Persistenza`.
- **Nodo iniziale** e distinzione tra **Activity Final** (chiusura del flusso completo) e **Flow Final** (es. chiusura del ramo di sola lettura per attività già `ANNULLATA` o del ramo secondario di log).
- **Decision / Merge:**
  - scelta della vista agenda (`[GIORNO]` / `[SETTIMANA]` / `[MESE]`) o salto diretto a una data (`SelettoreData`, con ramo `[data non valida]` → messaggio errore sul campo);
  - controllo stato dell'attività aperta (`[stato = ANNULLATA]` → sola lettura vs `[modificabile]`);
  - scelta cambio stato (`nessun cambio` / `PARZIALE` / `COMPLETATA` / `ANNULLATA` con dialogo motivo e validazione `[motivo valido]`);
  - validazione al clic su `Salva` (`Binder` + `ValidatoreAttivita`: `[errori presenti]` → evidenzia campi e rientra in modifica vs `[dati validi]`).
- **Time Event (clessidra):** attesa della giornata / fascia oraria dell'intervento.
- **Interruptible Activity Region + Interrupting Edge (fulmine):** nella fase di compilazione del form attività, l'evento *navigazione esterna (`beforeLeave`)* interrompe la regione e chiede conferma uscita con modifiche non salvate (`SupportoForm`).
- **Fork / Join:** azioni eseguibili in parallelo (es. compilazione descrizione lavori ∥ annotazione note/materiali per visita successiva, oppure post-salvataggio: mostra notifica UI ∥ registrazione log).
- **Object Nodes con stato:** `dati : DatiAttivita`, `attivita : Attivita [da fare / parziale / completata / annullata]`, `voce : VoceRegistro`.
- **Send Signal / Accept Event:** invio notifica di modifica / cambio stato / annullamento dal servizio e ricezione da parte di `RegistroModifiche` (pattern **Observer**) nella stessa transazione.

---

## 3. Regole per lavorare in parallelo su StarUML (`mplan.mdj`) senza conflitti

Il file `docs/uml/mplan.mdj` è un unico JSON da ~91.700 righe: se entrambi lo modifichiamo su due branch e proviamo a fare un merge testuale con Git, il conflitto è garantito e rischia di corrompere il JSON.

Seguiamo invece il flusso ufficiale **Export / Import Fragment (`.mfj`)** di StarUML v5.

### Regole durante il lavoro (valide per entrambi)
1. Ognuno lavora sul **proprio branch** aperto dalla propria issue.
2. Ognuno apre `docs/uml/mplan.mdj` in StarUML e crea il **proprio `UMLModel` dedicato** sotto la radice `mplan-uml`:
   - Michele: `Mplan-communication`
   - Matteo: `Mplan-activity`
3. **Non modificare nessun altro modello** già presente in `mplan.mdj` (`Mplan-use-case-diagram`, `Mplan-fsm`, `Mplan-sequence`, `Mplan-class-diagram`).
4. **Regola importante per rendere il Fragment autocontenuto:** nei lifeline/elementi del nuovo diagramma scrivere i nomi dei tipi come testo locale al proprio modello (senza collegare riferimenti `$ref` esterni alle classi dentro `Mplan-class-diagram`), esattamente come già fatto in `mplan-sequence-contatto-azienda`.

---

### Procedura quando uno dei due finisce per primo

#### Chi finisce per PRIMO *(Persona A)*
1. Salva `docs/uml/mplan.mdj` in StarUML.
2. Esporta l'immagine del proprio diagramma in `docs/uml/export/` con il nome concordato in tabella.
3. Aggiorna in `docs/deliverables/design.md` la propria sezione (§1.2 o §1.3) e la relativa riga nella tabella della sezione `1`.
4. Fa `git add`, `git commit`, `git push` sul proprio branch e apre la Pull Request verso `main`.
5. Avvisa l'altro appena la PR è stata integrata in `main`.

#### Chi finisce per SECONDO *(Persona B – dopo che la PR di A è in `main`)*
1. **PRIMA di aggiornare il branch da `main`**, apre il proprio `docs/uml/mplan.mdj` in StarUML.
2. Nel *Model Explorer* (pannello a destra) seleziona il **proprio `UMLModel`** (`Mplan-communication` oppure `Mplan-activity`).
3. Esporta il frammento da **File → Export → Fragment...** e salva il file `.mfj` **fuori dal repository** (es. sul Desktop, così non rischia di finire in un commit).
4. **Chiude StarUML.**
5. Aggiorna il proprio branch con le modifiche di `main`.
   - **Non risolvere a mano** eventuali conflitti su `docs/uml/mplan.mdj`: sostituire direttamente `docs/uml/mplan.mdj` con la versione integra proveniente da `main` (es. durante il conflitto `git checkout --theirs docs/uml/mplan.mdj`, oppure prima dell'aggiornamento `git checkout origin/main -- docs/uml/mplan.mdj`).
   - Se compare un piccolo conflitto testuale su `docs/deliverables/design.md` (perché §1.2 e §1.3 sono adiacenti), risolverlo tenendo **entrambe** le sezioni aggiornate e entrambe le righe nella tabella di §1.
6. Riapre `docs/uml/mplan.mdj` (ora aggiornato con il diagramma di Persona A) in StarUML.
7. Nel *Model Explorer* seleziona il nodo radice del progetto **`mplan-uml`**, poi clicca **File → Import → Fragment...** e seleziona il file `.mfj` salvato al passo 3.
8. Controlla visivamente che in `mplan.mdj` compaiano **entrambi** i nuovi modelli (`Mplan-communication` e `Mplan-activity`) e che entrambi i diagrammi si aprano senza errori, poi salva `docs/uml/mplan.mdj`.
9. Verifica di avere la propria immagine `.jpg` in `docs/uml/export/`, aggiorna/controlla `docs/deliverables/design.md`, elimina il `.mfj` temporaneo, fa commit, push e apre la PR.

---

## 4. Checklist finale prima della PR

- [ ] Nessun file `.mfj` o temporaneo è stato committato nel repository.
- [ ] `docs/uml/mplan.mdj` si apre in StarUML v5 senza errori e contiene il nuovo modello.
- [ ] L'immagine esportata è in `docs/uml/export/` con il nome esatto referenziato in `docs/deliverables/design.md`.
- [ ] `docs/deliverables/design.md` ha tabella (§1) e paragrafo (§1.2 / §1.3) aggiornati e coerenti con il diagramma.
