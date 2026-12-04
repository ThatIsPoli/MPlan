# Differenze tra codice e class diagram

Confronto tra il codice di `code/` (branch `85-modifica-contatti`) e il class diagram `docs/uml/mplan.mdj`. Questo documento elenca cosa cambia rispetto allo stato attuale del codice, così il team può decidere se aggiornarlo.

## Come è stato fatto il confronto

- Dal file `mplan.mdj` sono state estratte le classi, le interfacce e gli enum dei package `it.mpelettrica.mplan.*`. Per ognuna si sono presi campi, operazioni, generalizzazioni, realizzazioni, associazioni navigabili, stereotipi e letterali.
- Lo stesso elenco è stato confrontato con le classi compilate e i file sorgente in `code/`.
- Le classi jOOQ generate sono escluse, perché nel diagramma sono solo segnaposto.

## Esito in breve

| Modulo | Esito |
|---|---|
| mplan-api | Conforme (aggiornato con `attivitaDelPeriodo` e firma di `modifica`) |
| mplan-core | Conforme, più classi di supporto package-private (`ControlliTesto`, `Testi`, ecc.) |
| mplan-persistence | Conforme (`JooqAttivitaRepository.perPeriodo`, ecc.) |
| mplan-app | Conforme, più metodo `costruisciUri` e `AppShellConfigurator` |
| mplan-ui-vaadin | Numerose classi in più (es. `VistaAgenda`, `VistaSettimanaAgenda`, `VistaMeseAgenda`, `EditorTelefoni`, `DialogoAnnullamento`, `BarraStatoAttivita`, `SezioneFiscaleContatto`, `SupportoForm`, `ElementoAttivabile`, `SupportoAttivita`, ecc.), rinomine (es. `AgendaGiornalieraView` -> `AgendaView`), membri aggiunti/rimossi e firme cambiate |

Già allineati al diagramma, quindi **non** sono differenze:
- i record `Contatto`, `Attivita`, `ErroreValidazione`, `VoceAgenda` e `VoceRegistro`;
- i generici `Validatore<T>` e `<T> T inTransazione(Supplier<T>)`;
- i letterali di `StatoAttivita`, `TipoContatto` e `TipoModifica`;
- `AttivitaServiceImpl extends OsservabileAttivita`;
- tutte le realizzazioni delle interfacce.

## Differenze

### 1. Classi presenti solo nel codice / Rinominate

| Classe | Visibilità | Motivo / Ruolo | Proposta per il diagramma |
|---|---|---|---|
| `ui.schermate.AgendaView` (già `AgendaGiornalieraView`) | public | Vista principale dell'agenda con supporto a più viste (`VistaAgenda`: GIORNO, SETTIMANA, MESE). | Da rinominare nel diagramma (`AgendaGiornalieraView` -> `AgendaView`, `@Route("agenda")`). |
| `ui.navigazione.VistaAgenda` (enum) | public | Enum delle viste agenda: `GIORNO`, `SETTIMANA`, `MESE`. | Da aggiungere nel package `ui.navigazione` o `ui.componenti`. |
| `ui.componenti.VistaSettimanaAgenda` | public | Componente Vaadin per la visualizzazione settimanale dell'agenda. | Da aggiungere. |
| `ui.componenti.VistaMeseAgenda` | public | Componente Vaadin per la visualizzazione mensile dell'agenda. | Da aggiungere. |
| `ui.componenti.EditorTelefoni` | public | Componente Vaadin per la gestione dinamica dei numeri di telefono del contatto. | Da aggiungere. |
| `ui.componenti.DialogoAnnullamento` | public | Dialogo di conferma per l'annullamento di un'attività (richiede motivo obbligatorio). | Da aggiungere. |
| `ui.componenti.BarraStatoAttivita` | public | Barra di stato dell'attività (pulsanti per stato parziale, completato, annullato, salvataggio). | Da aggiungere. |
| `ui.componenti.ElementoAttivabile` | package-private / public | Supporto interazione elementi UI. | Facoltativa. |
| `ui.componenti.SupportoAttivita` | package-private / public | Utility per formattazione/gestione attività in UI. | Facoltativa. |
| `ui.schermate.SezioneFiscaleContatto` | public / package-private | Sezione P.IVA / C.F. unificata/gestita per aziende e privati nel form contatto. | Da aggiungere o censire. |
| `ui.schermate.SupportoForm` | package-private / public | Metodi comuni di supporto ai form (gestione errori campi, conferma uscita con modifiche). | Facoltativa. |
| `core.dominio.ControlliTesto` | package-private, `final` | Controlli comuni ai validatori (obbligatorietà, lunghezza massima, formato). | Facoltativa. |
| `core.servizi.Testi` | package-private, `final` | Normalizzazione dei testi (`pulisci`, `nullSeVuoto`). | Facoltativa. |
| `ui.componenti.LocalizzazioneDate` | public, `final` | Gestione date, ore, localizzazione italiana, parsing e formattazione. | Da aggiungere. |
| `ui.componenti.SelettoreData` | public | Campo data personalizzato (`extends CustomField<LocalDate>`). | Da aggiungere. |
| `ui.componenti.IconeMPlan` | public, `final` | Icone SVG centralizzate per l'applicazione. | Da aggiungere. |
| `ui.infrastruttura.LayoutPrincipale` | public | Cornice comune con barra superiore (`extends VerticalLayout implements RouterLayout, AfterNavigationObserver`). | Da aggiungere. |
| `ui.infrastruttura.VistaErrore` | public | Gestione errori (`extends VerticalLayout implements HasErrorParameter<Exception>`). | Da aggiungere. |
| `ui.infrastruttura.VistaPaginaNonTrovata` | public | Gestione 404 in italiano (`extends VerticalLayout implements HasErrorParameter<NotFoundException>`). | Da aggiungere. |

### 2. Membri aggiunti / rimossi (non privati)

- **`mplan-api`**:
  - `AgendaService`: metodo `List<VoceAgenda> attivitaDelPeriodo(LocalDate da, LocalDate a)`.
  - `AttivitaService`: metodo `void modifica(UUID id, DatiAttivita dati, StatoAttivita stato, String motivoAnnullamento)`.
- **`mplan-core`**:
  - `AttivitaRepository`: metodo `List<Attivita> perPeriodo(LocalDate da, LocalDate a)`.
  - `AgendaServiceImpl`: metodo `public List<VoceAgenda> attivitaDelPeriodo(LocalDate da, LocalDate a)`.
  - `AttivitaServiceImpl`: metodo di modifica con stato e motivo in un'unica transazione.
  - `ValidatoreContatto` e `ContattoServiceImpl`: gestione validazione telefono (da 6 a 15 cifre, solo numeri, spazi e `+` iniziale) e unificazione P.IVA / C.F. azienda.
- **`mplan-persistence`**:
  - `JooqAttivitaRepository`: implementazione `perPeriodo` con `BETWEEN` e aggiornamento contestuale di dati e stato.
- **`mplan-ui-vaadin`**:
  - `AgendaView` (ex `AgendaGiornalieraView`): supporto alle viste `VistaAgenda` (GIORNO, SETTIMANA, MESE).
  - `FormAttivitaView` e `FormContattoView`: implementazione `BeforeLeaveObserver`, validazione centralizzata con `SupportoForm`.
  - `BarraStatoAttivita`: metodo `public void impostaControlloModifiche(BooleanSupplier)`.
  - `DialogoAnnullamento`: overload con parametri per avviso modifiche non salvate.

### 3. Firme, modificatori `final`, tipi e dipendenze

- Modificatore `final` su classi foglia e utility Vaadin (es. `IconeMPlan`, `LocalizzazioneDate`, `ControlliTesto`, `Testi`).
- `AgendaView`: `@Route("agenda")` (rinominata da `AgendaGiornalieraView`).
- Costruttori pubblici aggiornati in `FormAttivitaView`, `HomeView`, `AgendaView`.
- Tipi di campi aggiornati (es. `SelettoreData` al posto di `DatePicker`, `TextField` per l'ora con convertitore `hh:mm`).

---

## Cosa conviene riportare nel diagramma (`docs/uml/mplan.mdj`)

Per allineare il class diagram `docs/uml/mplan.mdj` allo stato attuale del codice (`code/`, branch `85-modifica-contatti`), procedere operativamente come segue:

1. **Rinominare ed aggiornare le schermate e viste principali**:
   - Rinominare `AgendaGiornalieraView` in `AgendaView` nel package `ui.schermate` (con rotta `@Route("agenda")`).
   - Aggiungere l'enum `VistaAgenda` e le classi di vista `VistaSettimanaAgenda` e `VistaMeseAgenda`.
2. **Aggiungere le nuove classi pubbliche di supporto e componenti UI**:
   - `SelettoreData`, `IconeMPlan`, `LocalizzazioneDate` nel package `ui.componenti`.
   - `EditorTelefoni`, `DialogoAnnullamento`, `BarraStatoAttivita`, `SezioneFiscaleContatto` nei rispettivi package `ui.componenti` o `ui.schermate`.
   - `LayoutPrincipale`, `VistaErrore`, `VistaPaginaNonTrovata` nel package `ui.infrastruttura`.
3. **Aggiornare le firme di servizi e repository**:
   - In `AgendaService` (e `AgendaServiceImpl`): sostituire/aggiungere `attivitaDelPeriodo(LocalDate, LocalDate)`.
   - In `AttivitaService` (e `AttivitaServiceImpl`): aggiornare la firma di `modifica(UUID, DatiAttivita, StatoAttivita, String)`.
   - In `AttivitaRepository` (e `JooqAttivitaRepository`): aggiornare `perPeriodo(LocalDate, LocalDate)`.
4. **Aggiornare costruttori e dipendenze pubbliche**:
   - Verificare i costruttori pubblici di `FormAttivitaView`, `HomeView`, `AgendaView` e le relative dipendenze iniettate (`ContattoService`, `AgendaService`, `AttivitaService`, `Navigatore`).
5. **Elementi facoltativi (package-private / utility interne)**:
   - Le classi package-private come `ControlliTesto`, `Testi`, `SupportoForm`, `ElementoAttivabile`, `SupportoAttivita` possono essere omesse o inserite come note/classi di supporto a seconda del livello di dettaglio desiderato nel diagramma UML.

