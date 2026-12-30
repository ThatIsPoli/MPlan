# MPlan – Maintenance

**Documento 6 – Maintenance** (Software Maintenance)
Corso di Ingegneria del Software, A.A. 2026/27

| Versione | Data | Modifiche |
|---|---|---|
| 1.0.0 | 23/12/2026 | Versione iniziale |
| 1.0.1 | 31/12/2026 | Chiarito il periodo delle modifiche (sezione 1) e aggiunto il rimando al Documento 5 (sezione 6) |

---

## Indice

1. Introduzione
2. Come gestiamo le modifiche
3. Modifiche svolte
4. Refactoring
5. Documentazione e reverse engineering
6. Verifica

---

## 1. Introduzione

Questo documento descrive la manutenzione di **MPlan**: che cosa è stato cambiato nel software già funzionante, perché, e come il codice è stato migliorato con il refactoring. Non è un elenco di tutte le modifiche: sono riportate le più importanti, con il loro motivo.

La prima consegna al committente è la release 0.1.0 del 17/12/2026, seguita dall'assistenza nell'uso dell'applicazione (Documento 2, 2.4). La manutenzione in senso stretto comincia da lì. Il documento comprende anche le modifiche fatte dal 03/12/2026 alla prima consegna, perché riguardano un'applicazione che funzionava già. La consegna finale, al committente e al docente, avviene dopo la manutenzione (Documento 2, 2.3).

---

## 2. Come gestiamo le modifiche

La procedura è quella del Documento 2 (3.2, Figura 3.1). Chi trova un problema o propone una modifica apre una issue; prima di iniziare si valuta che cosa viene toccato tra requisiti, UML, codice e test; poi si lavora su un branch e la modifica entra nel ramo principale con una pull request.

Una modifica al codice è considerata conclusa quando i test sono ancora superati e i documenti che ne parlano sono stati aggiornati.

---

## 3. Modifiche svolte

| Modifica | Perché | Tipo |
|---|---|---|
| Agenda con le viste giorno, settimana e mese | L'agenda mostrava un solo giorno alla volta e non dava un'idea del lavoro della settimana o del mese | Perfettiva |
| Stato e dati di un'attività salvati insieme, solo con "Salva" | Il cambio di stato era salvato subito, quindi con "Indietro" non si poteva più annullare | Perfettiva |
| Controlli sui contatti: numeri di telefono, prefisso `+39` già inserito, campo unico "P.IVA / C.F." per le aziende | Come numero di telefono era accettato qualsiasi testo fino a 20 caratteri; per un'azienda i due codici coincidono, quindi due campi separati non servivano | Perfettiva |
| Correzione di errori nell'interfaccia | Per esempio, la rubrica non trovava un numero di telefono salvato con gli spazi se lo si cercava senza | Correttiva |
| Refactoring del codice (sezione 4) | Codice ripetuto e una classe troppo grande rendevano più difficili le modifiche successive | Preventiva |
| Aggiornamento dei documenti e dei diagrammi (sezione 5) | Dopo le modifiche non corrispondevano più al codice | Preventiva |

I tipi sono quelli del libro (van Vliet, capitolo 14): la manutenzione **correttiva** ripara gli errori, la **perfettiva** aggiunge o migliora funzioni secondo le richieste degli utenti, la **preventiva** rende il software più facile da modificare, l'**adattiva** lo adegua a un ambiente cambiato.

Le prime tre modifiche nascono dalla revisione dell'applicazione del 03/12/2026, fatta dal team usando il programma. Non c'è stata manutenzione adattiva, perché l'ambiente in cui gira MPlan non è cambiato.

---

## 4. Refactoring

Il refactoring migliora la struttura del codice senza cambiare quello che fa il programma. Riportiamo i due interventi principali, entrambi nell'interfaccia grafica, che è il modulo più grande.

### 4.1 Codice ripetuto nell'agenda e nei form (04/12/2026)

**Problema.** Dopo l'aggiunta delle nuove viste dell'agenda, tre componenti (`ElencoAttivita`, `VistaSettimanaAgenda` e `VistaMeseAgenda`) contenevano lo stesso codice per aprire un'attività da tastiera. I form del contatto e dell'attività costruivano ognuno per conto proprio la stessa intestazione e gli stessi pulsanti. Inoltre i nomi e i colori degli stati si trovavano dentro `ElencoAttivita`, anche se servivano pure ad altri componenti. È il caso del *codice duplicato*: ogni correzione andava ripetuta in più punti, con il rischio di dimenticarne uno.

**Soluzione.** Il codice comune è stato spostato in un posto solo:

- `ElementoAttivabile`: un riquadro che si apre con il clic, con Invio o con Spazio;
- `SupportoAttivita`: nomi, colori ed etichette degli stati;
- `SupportoForm`, che esisteva già: intestazione e pulsanti dei due form.

**Risultato.** Una modifica a queste parti si fa una volta sola e vale per tutte le schermate. `ElencoAttivita` è passata da 356 a 219 righe e ora si occupa solo dell'elenco.

### 4.2 Una classe troppo grande: `FormAttivitaView` (17/12/2026)

**Problema.** Dopo la prima consegna il codice è stato analizzato con STAN. L'unica segnalazione rossa era su `FormAttivitaView`, la schermata per creare e modificare un'attività: il valore *Fat*, che conta i collegamenti tra i metodi e i campi della classe, era 128, sopra il limite di 120. È il caso della *classe grande*: la schermata gestiva sia il flusso della pagina (apertura, stato dell'attività, salvataggio, ritorno indietro) sia tutti i dettagli dei campi da compilare.

**Soluzione.** I campi, i loro controlli e il confronto con i valori iniziali sono passati in una nuova classe, `SezioneDatiAttivita`. `FormAttivitaView` tiene il flusso della pagina e delega il resto alla sezione. È la stessa soluzione già usata per il form del contatto con `SezioneFiscaleContatto`, quindi i due form ora sono organizzati allo stesso modo.

**Risultato.** I valori misurati con STAN prima e dopo:

| Misura | Prima | Dopo |
|---|---|---|
| Fat di `FormAttivitaView` | 128 (rosso) | 68 (giallo) |
| Righe di codice di `FormAttivitaView` (ELOC) | 363 (giallo) | 203 |
| Campi di `FormAttivitaView` | 23 (giallo) | 15 |
| Segnalazioni rosse in tutto il progetto | 1 | 0 |

Dal punto di vista del **debito tecnico** (van Vliet, 14.3.4), questo intervento ripaga subito il debito accumulato per consegnare in tempo la prima release (`0.1.0`), eliminando l'unica segnalazione rossa. Restano 11 segnalazioni gialle, cioè valori fuori da quelli consigliati ma ancora accettabili: abbiamo scelto consapevolmente di non intervenire su questo residuo, perché dividere altre classi solo per abbassare un numero non avrebbe reso il codice più chiaro.

---

## 5. Documentazione e reverse engineering

MPlan non parte da codice esistente, quindi non è stato necessario un lavoro di reverse engineering. La prima versione del codice è stata generata dal diagramma delle classi e poi completata a mano (Documento 2, 2.5; Documento 4, 3.1).

Con le modifiche il percorso è stato l'opposto: dal codice al diagramma. Finché il codice cambiava spesso, abbiamo tenuto un elenco delle differenze rispetto al diagramma delle classi. Quando si è stabilizzato, il diagramma è stato riallineato al codice, e poi aggiornato di nuovo dopo il refactoring di `FormAttivitaView`. Anche la specifica dei requisiti è stata aggiornata dopo la revisione del 03/12/2026.

Lo consideriamo parte della manutenzione: chi modifica il programma in futuro deve potersi fidare dei documenti, senza dover ricostruire tutto dal codice.

---

## 6. Verifica

Dopo il refactoring di `FormAttivitaView` tutti i test già scritti sono ancora superati, senza modificarli (Documento 5, sezione 4): il comportamento dell'applicazione non è cambiato.

L'analisi con STAN, ripetuta subito dopo, non riporta segnalazioni rosse né dipendenze circolari tra i package.
