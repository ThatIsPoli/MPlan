# Il modulo ui di MPlan, spiegato semplice

Questo documento spiega i due class diagram di `mplan-ui-vaadin` del file StarUML (`docs/uml/mplan.mdj`): `mplan-ui-vaadin-schermate` e `mplan-ui-vaadin-componenti`. Dice cosa fa ogni classe della GUI, come si passa da una schermata all'altra e come si mostrano gli errori.

## 1. A cosa serve ui

`mplan-ui-vaadin` è l'interfaccia grafica: mostra i dati, raccoglie ciò che l'utente scrive e chiama i servizi. È scritta in Java con Vaadin Flow 25 (design, D7) e non contiene regole: validazione, stati e ordinamento stanno nel core.

Dipende solo da `mplan-api`: conosce le interfacce dei servizi, i record e le eccezioni, ma non le classi di `core` e `persistence`. I servizi li riceve nel costruttore da Spring, che li prende da `mplan-app` (D2). Nessun altro modulo usa le sue classi, quindi si può cambiare senza toccare il resto (design, 3.7).

## 2. I quattro package

| Package | Contiene |
|---|---|
| `ui.schermate` | Le cinque schermate, le due sezioni dei form e gli aiuti comuni ai form |
| `ui.componenti` | I pezzi grafici usati dalle schermate |
| `ui.navigazione` | `Navigatore`, che gestisce gli spostamenti, e `VistaAgenda` |
| `ui.infrastruttura` | La barra superiore, la gestione degli errori e le pagine di errore |

Le dipendenze vanno in un verso solo: `schermate` usa `componenti` e `navigazione`, e `infrastruttura` solo per indicare la cornice della pagina in `@Route`; `infrastruttura` usa `componenti` e `navigazione`; `componenti` e `navigazione` non usano gli altri package della GUI.

## 3. Le schermate

Ogni schermata estende `VerticalLayout` di Vaadin e ha un indirizzo, scritto nell'annotazione `@Route`. Implementa `BeforeEnterObserver`: Vaadin chiama `beforeEnter` a ogni ingresso, e lì la schermata carica i dati aggiornati.

| Schermata | Cosa fa | Cosa usa |
|---|---|---|
| `HomeView` | La rubrica: elenco dei contatti, ricerca e nuovo contatto (GUI.2) | `ContattoService`, `Navigatore` |
| `SchedaContattoView` | I dati compilati di un contatto e lo storico delle sue attività (GUI.4) | `ContattoService`, `AttivitaService`, `Navigatore`, `ElencoAttivita` |
| `FormContattoView` | Crea o modifica un contatto (GUI.3) | `ContattoService`, `Navigatore`, `EditorTelefoni`, `SezioneFiscaleContatto` |
| `FormAttivitaView` | Crea, modifica o cambia di stato un'attività (GUI.5) | I tre servizi, `Navigatore`, `BarraStatoAttivita`, `SezioneDatiAttivita` |
| `AgendaView` | L'agenda per giorno, settimana o mese (GUI.7) | `AgendaService`, `Navigatore`, `SelettoreData`, `ElencoAttivita`, `VistaSettimanaAgenda`, `VistaMeseAgenda` |

**La ricerca della Home** filtra l'elenco già caricato con `elenca()`: non fa un'altra lettura dal database.

**I due form** funzionano allo stesso modo:

1. `beforeEnter` riempie i campi con i dati dell'oggetto, oppure li lascia vuoti per uno nuovo.
2. Con `Salva` il form legge i campi e chiama `valida(dati)` del servizio.
3. Se ci sono errori li mostra sui campi e lascia i dati scritti (DAT.5); altrimenti chiama `crea` o `modifica` e torna alla schermata di provenienza.

Implementano anche `BeforeLeaveObserver`: se l'utente esce con modifiche non salvate, viene chiesta una conferma. Per saperlo il form confronta i campi con i valori iniziali, conservati nel record privato `StatoForm`.

**Le sezioni dei form.** `SezioneFiscaleContatto` e `SezioneDatiAttivita` contengono i campi e i loro controlli, così i due form tengono solo il flusso della pagina. `SezioneFiscaleContatto` mostra codice fiscale e partita IVA, oppure un solo campo per le aziende. `SezioneDatiAttivita` è nata con il refactoring del 17/12/2026 (Documento 6, 4.2). `SupportoForm` raccoglie i metodi che servono a tutti e due i form, come mostrare gli errori sui campi e chiedere conferma prima di uscire.

**Lo stato di un'attività** si sceglie nella `BarraStatoAttivita`, ma resta in bozza finché non si preme `Salva`. Il form allora chiama `modifica(id, dati, nuovoStato, motivoAnnullamento)`, che salva dati e stato insieme. Un'attività annullata si apre in sola lettura (FUN.6.2).

**La data di oggi** arriva sempre da `agendaService.oggi()`, mai dall'orologio del PC: così nei test si può usare una data fissa (D9).

## 4. I componenti

| Classe | Cosa fa |
|---|---|
| `ElencoAttivita` | Elenco di attività, usato per lo storico (`mostraStorico`) e per l'agenda di un giorno (`mostraAgenda`). Disegna solo le righe visibili, quindi resta veloce anche con molte attività (NFR.3) |
| `VistaSettimanaAgenda`, `VistaMeseAgenda` | Le griglie dell'agenda per settimana e per mese |
| `SelettoreData` | Campo data in formato `gg/mm/aaaa`, con un calendario a comparsa |
| `EditorTelefoni` | Le righe con prefisso e numero di telefono di un contatto (DAT.1.4) |
| `BarraStatoAttivita` | Lo stato di un'attività e i pulsanti per cambiarlo |
| `DialogoAnnullamento` | La finestra che chiede il motivo dell'annullamento (GUI.6). La apre `BarraStatoAttivita` |
| `ElementoAttivabile` | Un riquadro che si può premere anche da tastiera |
| `SupportoAttivita`, `LocalizzazioneDate`, `IconeMPlan` | Metodi statici per etichette di stato, date in italiano e icone |

I componenti non chiamano i servizi. Quando succede qualcosa avvisano la schermata con una funzione ricevuta nel costruttore, per esempio `alClick` in `ElencoAttivita` e `allaConferma` in `DialogoAnnullamento`. Così lo stesso componente si usa in più schermate.

## 5. La navigazione

`Navigatore` ha un metodo per ogni schermata (`vaiAHome`, `vaiASchedaContatto`, `vaiAAgenda` e gli altri), così le schermate non devono costruire gli indirizzi. Solo quando il contatto o l'attività richiesti non esistono la schermata rimanda alla Home da sola, con `forwardTo` di Vaadin. È un oggetto di Spring con `@UIScope`: ce n'è uno per ogni scheda del browser.

- **Tornare indietro.** Prima di ogni spostamento mette l'indirizzo attuale in una pila (`pilaRotte`). `indietro()` riprende l'ultimo; se la pila è vuota va alla Home. `indietroOppureScheda(idContatto)` in quel caso va alla scheda del contatto.
- **Ricordare l'agenda.** Conserva l'ultimo giorno e l'ultima vista mostrati (`dataAgenda`, `vistaAgenda`). Tornando da un'attività si ritrova l'agenda com'era (GUI.1.1), mentre dalla barra superiore si apre su oggi (FUN.10.4).

`VistaAgenda` è l'enumerazione con `GIORNO`, `SETTIMANA` e `MESE`. Il suo metodo `sposta` dice di quanto si muovono le frecce.

## 6. La barra superiore e gli errori

**`LayoutPrincipale`** è la cornice di tutte le schermate: contiene la barra con Rubrica, Agenda e la chiusura dell'applicazione. Per chiudere chiama `chiudi()` di `ChiusuraApplicazione`, realizzata in `mplan-app`.

Gli errori si trattano in due modi (D4):

- **Dati sbagliati:** il form li mostra sui campi.
- **Errori imprevisti:** li raccoglie `GestoreErroriUI`, che scrive il dettaglio nel log con un codice e mostra all'utente un messaggio semplice con lo stesso codice. Se l'errore capita mentre si apre una schermata, compare `VistaErrore`. Se l'indirizzo non esiste, compare `VistaPaginaNonTrovata`.

## 7. I pattern

I pattern sono descritti nel design (3.3). Nella GUI si trovano:

| Pattern | Dove |
|---|---|
| Facade | `Navigatore` nasconde alle schermate gli indirizzi e la pila delle pagine visitate |
| Delegation | Le schermate affidano parti del lavoro a sezioni e componenti, per esempio `FormAttivitaView` a `SezioneDatiAttivita` |
| Observer | Con i listener di Vaadin: `BeforeEnterObserver`, `BeforeLeaveObserver`, `ErrorHandler` |

Il Singleton non è usato: con un solo `Navigatore` per tutti, due schede del browser userebbero la stessa pila di schermate.

## 8. Come si leggono i diagrammi

Le notazioni sono quelle del core (punti 5 e 6 di `core-spiegazione.md`). Gli elementi grigi vengono da `mplan-api`, da Vaadin o dall'altro diagramma. I diagrammi sono due perché uno solo sarebbe illeggibile: il primo mostra schermate, navigazione e infrastruttura, il secondo i componenti.

I record privati `StatoForm`, `RigaTelefono` e `VoceElenco` sono disegnati come classi vicine a quella che li contiene.

## 9. Esempio completo: annullare un'attività dall'agenda

1. `AgendaView` mostra le attività lette con `attivitaDelPeriodo(da, a)`. L'utente ne preme una e `Navigatore` apre `FormAttivitaView`.
2. `beforeEnter` legge l'attività con `attivitaService.trova(id)` e riempie i campi.
3. L'utente preme "Annulla attività". `BarraStatoAttivita` apre `DialogoAnnullamento`, che chiede il motivo.
4. Dopo la conferma la barra segna lo stato come "da salvare" e il form mostra il motivo.
5. L'utente preme `Salva`. Il form chiama `valida(dati)` e poi `modifica(id, dati, ANNULLATA, motivo)`.
6. `Navigatore` torna all'agenda, che si riapre sullo stesso giorno e sulla stessa vista.
