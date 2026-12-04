# Registro delle modifiche ai requisiti UI (Restyling MPlan)

Questo documento tiene traccia delle scelte grafiche e strutturali apportate a `mplan-ui-vaadin` e `mplan-app` che modificano o integrano la specifica originale dei requisiti (Documento 3) e il design della GUI (Documento 4), spiegando **cosa** è cambiato, **come**, **dove** nel codice e **perché**.

---

## 1. Agenda multi-vista (Giorno / Settimana / Mese) (impatto su `FUN.10`, `FUN.11`, `GUI.7`)

- **Cosa cambia rispetto ai requisiti originari:**
  - Nella specifica originale (`FUN.10`, `FUN.11`, `GUI.7`) le viste settimanale e mensile dell'agenda erano state inizialmente rinviate o escluse dal perimetro della prima release.
  - Nel codice attuale (`branch 85-modifica-contatti`) l'agenda è stata estesa con un componente centralizzato `AgendaView` che integra un selettore a tendina (`Select<VistaAgenda>`) permettendo di passare agevolmente tra:
    - **Vista Giorno** (`AgendaGiornalieraView`): dettaglio giornaliero delle attività con barra di navigazione temporale `<` `Oggi` `>`.
    - **Vista Settimana** (`VistaSettimanaAgenda`): griglia settimanale con riepilogo delle attività distribuite sui giorni della settimana.
    - **Vista Mese** (`VistaMeseAgenda`): calendario mensile full-viewport e responsive.
- **Come:** introdotto `AgendaView` come vista principale di rotta con enum `VistaAgenda` (`GIORNO`, `SETTIMANA`, `MESE`), supportato dai servizi `AgendaService` ed estensioni dei repository (`attivitaDelPeriodo`).
- **Dove:**
  - `code/mplan-ui-vaadin/src/main/java/it/mpelettrica/mplan/ui/schermate/AgendaView.java`
  - `code/mplan-ui-vaadin/src/main/java/it/mpelettrica/mplan/ui/navigazione/VistaAgenda.java`
  - `code/mplan-ui-vaadin/src/main/java/it/mpelettrica/mplan/ui/componenti/VistaSettimanaAgenda.java`
  - `code/mplan-ui-vaadin/src/main/java/it/mpelettrica/mplan/ui/componenti/VistaMeseAgenda.java`
  - `code/mplan-api/src/main/java/it/mpelettrica/mplan/api/AgendaService.java`
- **Perché:** soddisfare pienamente la navigazione temporale multi-vista richiesta dall'operatività quotidiana dell'utente.

---

## 2. Calendario mensile full-viewport e mobile (`GUI.1`, `GUI.7`)

- **Cosa cambia rispetto ai requisiti:**
  - **Adattamento al viewport:** il calendario mensile si adatta interamente al viewport disponibile, garantendo **zero scroll verticale** su desktop e su mobile (`360 px`).
  - **Limiti di voci e overflow:** visualizzazione fino a `MAX_VOCI_MESE` voci per giorno su desktop, con troncamento pulito e indicatore `"+N altre"`.
  - **Conteggio mobile compatto:** indicazione numerica compatta `• N` distinta visivamente dal cerchio scuro che evidenzia il giorno odierno (`Oggi`).
  - **Selezioni e bordi:** cornice arrotondata `1 px` per il giorno attualmente selezionato, rimuovendo la barra rossa verticale precedente.
- **Come:** regole CSS dedicate in `tema.css` e layout flessibile in `VistaMeseAgenda.java`.
- **Dove:**
  - `code/mplan-ui-vaadin/src/main/resources/META-INF/resources/mplan-tema/tema.css`
  - `code/mplan-ui-vaadin/src/main/java/it/mpelettrica/mplan/ui/componenti/VistaMeseAgenda.java`
- **Perché:** garantire fruibilità impeccabile del calendario sia su grandi monitor desktop sia su schermi smartphone compatti senza debordare.

---

## 3. Telefoni con riquadro prefisso dedicato (`EditorTelefoni`) (impatto su `DAT.1.4–1.7`, `GUI.4`)

- **Cosa cambia rispetto alla specifica:**
  - Inserimento di un **riquadro separato per il prefisso telefonico** (`EditorTelefoni`) anziché un campo stringa unico o non strutturato.
  - **Default `+39`** ripristinato automaticamente in caso di campo vuoto su blur o salvataggio.
  - **Prefisso obbligatorio** con validazione rigorosa basata su espressione regolare (`^\+[0-9]{6,15}$` per l'intero numero con prefisso).
  - **Controllo duplicati intelligente:** il sistema rileva i numeri duplicati ignorando gli spazi inseriti dall'utente, ma **conservando intatti gli spazi** digitati dall'utente per la leggibilità.
- **Come:** implementazione del componente `EditorTelefoni.java` e aggiornamento delle regole di validazione in `ValidatoreContatto.java`.
- **Dove:**
  - `code/mplan-ui-vaadin/src/main/java/it/mpelettrica/mplan/ui/componenti/EditorTelefoni.java`
  - `code/mplan-core/src/main/java/it/mpelettrica/mplan/core/dominio/ValidatoreContatto.java`
- **Perché:** standardizzare l'inserimento dei numeri telefonici internazionali/nazionali prevenendo errori di formato e duplicati involontari.

---

## 4. Aziende (`TipoContatto.AZIENDA`): Partita IVA e Codice Fiscale unificati (impatto su `DAT.1.4–1.7`, `GUI.4`)

- **Cosa cambia rispetto ai requisiti originali:**
  - Per i contatti di tipo Azienda (`TipoContatto.AZIENDA`), i campi Partita IVA e Codice Fiscale sono **unificati in un singolo campo `"P.IVA / C.F."` a 11 cifre**.
  - Il sistema **rifiuta i codici fiscali da 16 caratteri** inseriti per le aziende, copiando automaticamente il valore inserito su entrambi i campi sottostanti del dominio (`codiceFiscale` e `partitaIva`).
  - È previsto un **fallback a 2 campi / 2 righe** solo nel caso in cui i dati storici preesistenti nel database risultino discordanti.
- **Come:** logica centralizzata in `SezioneFiscaleContatto.java` e gestione del form in `FormContattoView.java`.
- **Dove:**
  - `code/mplan-ui-vaadin/src/main/java/it/mpelettrica/mplan/ui/schermate/SezioneFiscaleContatto.java`
  - `code/mplan-ui-vaadin/src/main/java/it/mpelettrica/mplan/ui/schermate/FormContattoView.java`
- **Perché:** rispecchiare la prassi fiscale comune per le aziende italiane (spesso coincidenti o gestite tramite P.IVA a 11 cifre) semplificando l'inserimento anagrafico.

---

## 5. Scheda Contatto (`SchedaContattoView`) (impatto su `GUI.3`, `GUI.4`)

- **Cosa cambia:**
  - Aggiunto il **pulsante di copia indirizzo negli appunti** (`Clipboard`) per incollare rapidamente l'indirizzo in mappe o documenti.
  - **Link telefonici cliccabili (`tel:`)** per avviare chiamate dirette da dispositivi compatibili.
  - Visualizzazione unificata del campo `"P.IVA / C.F."` per i contatti aziendali.
- **Come e dove:**
  - `code/mplan-ui-vaadin/src/main/java/it/mpelettrica/mplan/ui/schermate/SchedaContattoView.java`
  - `code/mplan-ui-vaadin/src/main/java/it/mpelettrica/mplan/ui/componenti/IconeMPlan.java`
- **Perché:** aumentare l'interattività e l'utilità immediata della scheda contatto in ambiente operativo.

---

## 6. Form Attività (`FormAttivitaView`) e gestione stati (impatto su `GUI.5.2`, `GUI.6`, `FUN.6.2`)

- **Cosa cambia:**
  - **Salvataggio differito dello stato:** il cambio di stato dell'attività non viene salvato istantaneamente ma rimane in bozza fino al click esplicito sul pulsante `"Salva"`.
  - Evidenziazione visiva tramite badge `"<Stato> · da salvare"`, pulsante di stato selezionato evidenziato e pulsante `"Annulla scelta"`.
  - **Pulizia visiva:** rimozione dei testi di aiuto superflui sotto i campi `Data` e `Ora`.
- **Come e dove:**
  - `code/mplan-ui-vaadin/src/main/java/it/mpelettrica/mplan/ui/schermate/FormAttivitaView.java`
  - `code/mplan-ui-vaadin/src/main/java/it/mpelettrica/mplan/ui/componenti/BarraStatoAttivita.java`
- **Perché:** evitare modifiche accidentali dello stato delle attività e dare piena libertà di revisione prima del salvataggio definitivo.

---

## 7. Logo aziendale e Barra superiore persistente (impatto su `GUI.2`, `GUI.2.2`)

- **Cosa cambia:**
  - Sostituita l'icona provvisoria con il logo ufficiale **MP** (`icona.png`).
  - Presenza di una **barra superiore persistente** su tutte le schermate (Rubrica, Agenda, Form, Schede, Pagine di errore) con logo MP, nome app, navigazione rapida **Rubrica** / **Agenda** e pulsante di chiusura discreto (`POWER_OFF`).
- **Dove:**
  - `code/mplan-ui-vaadin/src/main/java/it/mpelettrica/mplan/ui/infrastruttura/LayoutPrincipale.java`
  - `code/mplan-app/src/main/java/it/mpelettrica/mplan/app/MPlanApplication.java`

---

## 8. Sistema grafico, palette e tipografia (stile Cal.com + Vercel)

- **Cosa cambia:**
  - Palette neutra chiara (`#f4f4f5` sfondo, `#ffffff` superfici, `#e4e4e7` bordi) con **nero antracite (`#18181b`)** per le azioni primarie e rosso MP per accenti e avvisi.
  - Tipografia basata su `Inter` locale (`NFR.6` rispettato, nessuna chiamata esterna).
  - Rimozione di `text-transform: uppercase` dai pulsanti per una lettura più naturale.
- **Dove:** `code/mplan-ui-vaadin/src/main/resources/META-INF/resources/mplan-tema/tema.css`.

---

## 9. Selettore data personalizzato e calendario non auto-chiudente (`GUI.5`, `GUI.7.3`, `DAT.5`)

- **Cosa cambia:**
  - Sostituito il `DatePicker` standard con il componente `SelettoreData` (`gg/mm/aaaa`).
  - Il calendario a comparsa non si chiude automaticamente al click su un giorno o su `Oggi`, permettendo correzioni immediate prima della chiusura esplicita (click esterno, `Esc` o `Chiudi`).
- **Dove:** `code/mplan-ui-vaadin/src/main/java/it/mpelettrica/mplan/ui/componenti/SelettoreData.java`.

---

## 10. Audit di conformità e stato del branch (Audit: `branch 85-modifica-contatti`)

- **Data audit:** Dicembre 2026 (`branch 85-modifica-contatti`).
- **Requisiti impattati e verificati:** `FUN.10`, `FUN.11`, `DAT.1.4–1.7`, `DAT.5`, `GUI.1`, `GUI.2`, `GUI.2.2`, `GUI.3`, `GUI.4`, `GUI.5`, `GUI.5.2`, `GUI.6`, `GUI.7`, `GUI.7.3`, `GUI.8`, `GUI.9`, `NFR.3`, `NFR.6`.
- **Vincoli rispettati:** Modificato **solo** il file `docs/noteCodice/modifiche-requisiti-ui.md`. Nessun file in `docs/deliverables/`, `docs/uml/` o `code/` è stato alterato. Nessun comando `git merge`, `git commit` o `git push` è stato eseguito.
