# Differenze tra codice e class diagram

Confronto verificato tra il codice in `code/` (branch `85-modifica-contatti`) e il class diagram in `docs/uml/mplan.mdj`. Questo documento elenca tutte le differenze rispetto allo stato attuale del codice per guidare il successivo riallineamento dei diagrammi delle classi in StarUML.

## Come è stato fatto il confronto

- Da `docs/uml/mplan.mdj` sono stati estratti classi, interfacce, enum, attributi e operazioni dei package `it.mpelettrica.mplan.*`.
- L'elenco è stato confrontato con i file sorgente `.java` in `code/`.
- Le classi jOOQ generate da `schema.sql` (`AttivitaRecord`, `ContattoRecord`, `TelefonoContattoRecord`, `VoceRegistroRecord`) sono escluse dal confronto perché nel diagramma sono segnaposto.

## Esito in breve

| Modulo | Esito |
|---|---|
| `mplan-api` | Conforme nella struttura; aggiornati `AgendaService` (`attivitaDelPeriodo`) e `AttivitaService` (overload `modifica` a 4 parametri). |
| `mplan-core` | Conforme nella struttura; `AttivitaRepository` e `AgendaServiceImpl` aggiornati a `perPeriodo` / `attivitaDelPeriodo`, `AttivitaServiceImpl` con overload `modifica`, più due classi di supporto package-private (`ControlliTesto`, `Testi`). |
| `mplan-persistence` | Conforme nella struttura; `JooqAttivitaRepository` aggiornato a `perPeriodo`, e `PersistenzaFactory` usa `ConnectionProvider` oltre a `DataSource`. |
| `mplan-app` | Conforme nella struttura; `MPlanApplication` implementa `AppShellConfigurator` (`configurePage`), aggiunge `costruisciUri` (package-private) e usa `AperturaBrowser` per il secondo avvio. |
| `mplan-ui-vaadin` | Rinominata `AgendaGiornalieraView` → `AgendaView`, aggiunte 10 classi/enum `public` e 4 classi package-private, aggiornati costruttori, tipi dei campi e firme dei componenti. |

Elementi già allineati al diagramma (quindi **non** sono differenze):
- i record `Contatto`, `Attivita`, `ErroreValidazione`, `VoceAgenda` e `VoceRegistro`;
- i generici `Validatore<T>` e `<T> T inTransazione(Supplier<T>)`;
- i letterali degli enum `StatoAttivita`, `TipoContatto` e `TipoModifica`;
- `AttivitaServiceImpl extends OsservabileAttivita`;
- tutte le realizzazioni delle interfacce dei servizi e dei repository.

---

## 1. Classi rinominate o presenti solo nel codice

### 1.1 Classe rinominata
- `ui.schermate.AgendaGiornalieraView` (in `mplan.mdj`) → **`ui.schermate.AgendaView`** (`@Route("agenda")`, in `code/`).

### 1.2 Nuove classi / enum `public` (da aggiungere al diagramma)

| Classe / Enum | Tipo | Ruolo |
|---|---|---|
| `ui.schermate.AgendaView` | `public final class` | Vista principale dell'agenda con selettore per `GIORNO`, `SETTIMANA`, `MESE`. |
| `ui.navigazione.VistaAgenda` | `public enum` | Valori `GIORNO`, `SETTIMANA`, `MESE` con etichette e calcolo spostamento periodo. |
| `ui.componenti.VistaSettimanaAgenda` | `public final class` | Griglia settimanale dell'agenda. |
| `ui.componenti.VistaMeseAgenda` | `public final class` | Calendario mensile responsive dell'agenda. |
| `ui.componenti.SelettoreData` | `public final class` | Campo data personalizzato (`extends CustomField<LocalDate>`). |
| `ui.componenti.LocalizzazioneDate` | `public final class` | Localizzazione italiana, parsing e formattazione di date e orari (`convertitoreOra`). |
| `ui.componenti.IconeMPlan` | `public final class` | Icone SVG centralizzate per l'interfaccia. |
| `ui.infrastruttura.LayoutPrincipale` | `public final class` | Cornice comune (`RouterLayout`, `AfterNavigationObserver`) con barra superiore e pulsante di chiusura. |
| `ui.infrastruttura.VistaErrore` | `public final class` | Pagina di errore runtime (`HasErrorParameter<Exception>`). |
| `ui.infrastruttura.VistaPaginaNonTrovata` | `public final class` | Pagina 404 in italiano (`HasErrorParameter<NotFoundException>`). |

### 1.3 Nuove classi package-private (facoltative nel diagramma)

| Classe | Modulo | Ruolo |
|---|---|---|
| `core.dominio.ControlliTesto` | `mplan-core` | Controlli condivisi sui testi (obbligatorietà, lunghezza massima, formato). |
| `core.servizi.Testi` | `mplan-core` | Normalizzazione dei testi (`pulisci`, `nullSeVuoto`). |
| `ui.schermate.SezioneFiscaleContatto` | `mplan-ui-vaadin` | Gestione campi C.F. e P.IVA (campo unificato `P.IVA / C.F.` per aziende, fallback a due campi se discordanti). |
| `ui.schermate.SupportoForm` | `mplan-ui-vaadin` | Impaginazione form, visualizzazione errori sui campi e conferma uscita su navigazione esterna. |
| `ui.componenti.ElementoAttivabile` | `mplan-ui-vaadin` | Contenitore `Div` attivabile da tastiera (`Focusable`, `HasAriaRole`, `HasAriaLabel`). |
| `ui.componenti.SupportoAttivita` | `mplan-ui-vaadin` | Formattazione e badge stato condivisi tra elenco attività e barra di stato. |

---

## 2. Differenze su metodi, costruttori, modificatori e dipendenze per modulo

### `mplan-api`
- `AgendaService`: `attivitaDelGiorno(LocalDate)` sostituita da `List<VoceAgenda> attivitaDelPeriodo(LocalDate da, LocalDate a)`.
- `AttivitaService`: aggiunto l'overload `Attivita modifica(UUID id, DatiAttivita dati, StatoAttivita nuovoStato, String motivoAnnullamento)`.
- Dettagli minori di compilazione (non rilevanti per il diagramma): costruttori vuoti espliciti su `DatiContatto`/`DatiAttivita`, `serialVersionUID` sulle eccezioni.

### `mplan-core`
- `AttivitaRepository`: `perGiorno(LocalDate)` sostituita da `List<Attivita> perPeriodo(LocalDate da, LocalDate a)`.
- `AgendaServiceImpl`: `attivitaDelGiorno(LocalDate)` sostituita da `public List<VoceAgenda> attivitaDelPeriodo(LocalDate da, LocalDate a)`.
- `AttivitaServiceImpl`: aggiunto l'overload `public Attivita modifica(UUID id, DatiAttivita dati, StatoAttivita nuovoStato, String motivoAnnullamento)`; notifica al registro solo se i dati o lo stato cambiano effettivamente.
- `ValidatoreContatto`: validazione telefono con `+` iniziale e 6–15 cifre (spazi ammessi e ignorati nel controllo duplicati); per `TipoContatto.AZIENDA` codice fiscale ammesso solo a 11 cifre e coincidente con `partitaIva`.
- `ContattoServiceImpl`: per `TipoContatto.AZIENDA`, copia automatica tra `codiceFiscale` e `partitaIva` quando uno solo è compilato.
- `RegoleStatoAttivita` e `OrdinamentoAttivita`: dichiarate `final` con costruttore privato.

### `mplan-persistence`
- `JooqAttivitaRepository`: `perGiorno(LocalDate)` sostituita da `public List<Attivita> perPeriodo(LocalDate da, LocalDate a)` (query con `BETWEEN`); `aggiorna` lancia `IllegalArgumentException` se non aggiorna alcuna riga (id inesistente).
- `PersistenzaFactory`: oltre a `SQLiteDataSource` per file, usa `ConnectionProvider` (`DefaultConnectionProvider`) per mantenere aperta la connessione unica nel caso `:memory:`.

### `mplan-app`
- `MPlanApplication`: implementa `AppShellConfigurator` (`public void configurePage(AppShellSettings)` per la favicon `mplan-tema/icona.png`); aggiunto metodo statico package-private `costruisciUri(String indirizzo, int porta)`; nel controllo del secondo avvio utilizza `AperturaBrowser` (dipendenza non disegnata nel diagramma).

### `mplan-ui-vaadin`
- **`HomeView`**: rimossa la dipendenza da `ChiusuraApplicazione` e i metodi `apriAgenda` / `chiudiApplicazione` (spostati nella barra superiore in `LayoutPrincipale`).
- **`SchedaContattoView`**: `riquadroDati` passa da `Div` a `Card`; `caricaScheda()` restituisce `boolean` (anziché `void`); aggiunti pulsante di copia negli appunti (`Clipboard`) sull'indirizzo, link `tel:` cliccabili sui numeri di telefono e visualizzazione unificata `P.IVA / C.F.` per le aziende; nuove dipendenze verso `HomeView` (`HomeView.nomeCompleto`, `HomeView.creaTagTipo`, `forwardTo(HomeView.class)`) e `IconeMPlan` (la dipendenza verso `Attivita` resta attiva in `caricaScheda`).
- **`FormContattoView`**: implementa `BeforeLeaveObserver`; rimossi `validaCampi()`, `campoCodiceFiscale` e `campoPartitaIva`, sostituiti da `sezioneFiscale: SezioneFiscaleContatto`; delega errori e conferma uscita a `SupportoForm`; nuove dipendenze verso `HomeView` (`HomeView::nomeTipo`, `forwardTo(HomeView.class)`), `SezioneFiscaleContatto` e `SupportoForm`.
- **`FormAttivitaView`**: implementa `BeforeLeaveObserver`; rimossi `validaCampi()` e `mostraErrori(List<ErroreValidazione>)` (delegati a `SupportoForm.mostraErroriSuiCampi`); `caricaAttivita(UUID)` restituisce `boolean` (anziché `void`); aggiunto il campo `contattoService: ContattoService` e il relativo parametro nel costruttore; `campoData` è `SelettoreData` (al posto di `DatePicker`); `campoOra` è `TextField` con convertitore `LocalizzazioneDate.convertitoreOra()` (al posto di `TimePicker`); il salvataggio usa `AttivitaService.modifica(id, dati, statoScelto, motivo)`; nuove dipendenze verso `HomeView` (`HomeView.nomeCompleto`), `Contatto`, `LocalizzazioneDate`, `SelettoreData` e `SupportoForm`.
- **`AgendaView`** (ex `AgendaGiornalieraView`): `@Route(Navigatore.ROTTA_AGENDA)`, gestisce le tre viste tramite `VistaAgenda`, `ElencoAttivita`, `VistaSettimanaAgenda`, `VistaMeseAgenda` e `SelettoreData`.
- **`EditorTelefoni`**: al posto di `campiNumero: List<TextField>` usa `righeTelefono: List<RigaTelefono>` (record privato con prefisso e numero); aggiunti i campi `righe: VerticalLayout`, `areaErrori: Div` e le costanti `PREFISSO_PREDEFINITO` (`"+39"`) e `FORMATO_PREFISSO`; `aggiungiRiga(String)` diventa `aggiungiRiga(String, String)`.
- **`BarraStatoAttivita`**: estende `HorizontalLayout` (nel diagramma `VerticalLayout`); costruttore `BarraStatoAttivita(Runnable)` al posto di `(AttivitaService, Runnable)`; rimossi i campi `attivitaService` (con l'associazione verso `AttivitaService`), `idAttivita`, `statoCorrente` e `alCambioStato`, e la dipendenza verso `ValidazioneException`; aggiunti i campi `statoSalvato`, `statoScelto`, `motivoAnnullamentoScelto`, `alCambioScelta` e la dipendenza verso `SupportoAttivita`; `aggiornaPulsanti()` diventa `aggiornaPulsanti(boolean)`; al posto di `impostaAttivita`, `segnaParziale` e `segnaCompletata` espone `impostaStatoSalvato(StatoAttivita)`, `getStatoScelto()`, `getMotivoAnnullamentoScelto()`, `haCambioStatoPendente()`.
- **`DialogoAnnullamento`**: rimossi dal diagramma i campi `idAttivita`, `attivitaService` (con l'associazione verso `AttivitaService`) e `alCompletamento`, il costruttore `DialogoAnnullamento(UUID, AttivitaService, Runnable)` e le dipendenze verso `ErroreValidazione` e `ValidazioneException`; al posto di `alCompletamento` c'è `allaConferma: Consumer<String>` con i costruttori `DialogoAnnullamento(Consumer<String>)` e `DialogoAnnullamento(String, Consumer<String>)`.
- **`ElencoAttivita`**: `creaRiga` riceve `VoceElenco` (record privato) e restituisce `ElementoAttivabile` (`Component`).
- **`Navigatore`**: aggiunte le costanti pubbliche `PARAMETRO_CONTATTO`, `PARAMETRO_ATTIVITA`, `FORMATO_UUID`, `ROTTA_*` e i metodi `aggiornaVistaAgenda(VistaAgenda)`, `vistaAgenda()`, `indietroOppureScheda(UUID)`.
- Classi foglia e utility di UI (`HomeView`, `SchedaContattoView`, `FormContattoView`, `FormAttivitaView`, `AgendaView`, `EditorTelefoni`, `ElencoAttivita`, `BarraStatoAttivita`, `DialogoAnnullamento`, `SelettoreData`, `LocalizzazioneDate`, `IconeMPlan`, `LayoutPrincipale`, `VistaErrore`, `VistaPaginaNonTrovata`, `VistaSettimanaAgenda`, `VistaMeseAgenda`) dichiarate `final`.

---

## 3. Checklist operativa per aggiornare `docs/uml/mplan.mdj`

1. **`mplan-api` e `mplan-core` e `mplan-persistence`**:
   - Aggiornare `AgendaService` / `AgendaServiceImpl` da `attivitaDelGiorno(LocalDate)` a `attivitaDelPeriodo(LocalDate, LocalDate)`.
   - Aggiornare `AttivitaRepository` / `JooqAttivitaRepository` da `perGiorno(LocalDate)` a `perPeriodo(LocalDate, LocalDate)`.
   - Aggiungere l'overload `modifica(UUID, DatiAttivita, StatoAttivita, String)` in `AttivitaService` e `AttivitaServiceImpl`.
2. **`mplan-app`**:
   - Aggiungere la realizzazione di `AppShellConfigurator` (`configurePage`) e la dipendenza verso `AperturaBrowser` in `MPlanApplication`.
3. **`mplan-ui-vaadin`**:
   - Rinominare `AgendaGiornalieraView` in `AgendaView`.
   - Aggiungere le nuove classi/enum `public`: `VistaAgenda`, `VistaSettimanaAgenda`, `VistaMeseAgenda`, `SelettoreData`, `LocalizzazioneDate`, `IconeMPlan`, `LayoutPrincipale`, `VistaErrore` (`final`), `VistaPaginaNonTrovata` (`final`).
   - Aggiornare `HomeView` (togliere `ChiusuraApplicazione`, spostata su `LayoutPrincipale`).
   - Aggiornare `SchedaContattoView`: `riquadroDati: Card`, `caricaScheda(): boolean`, nuove dipendenze verso `HomeView` e `IconeMPlan`.
   - Aggiornare `FormContattoView`: `BeforeLeaveObserver`, togliere `validaCampi()`, `campoCodiceFiscale` e `campoPartitaIva`, aggiungere `sezioneFiscale: SezioneFiscaleContatto` e dipendenze verso `HomeView`, `SezioneFiscaleContatto`, `SupportoForm`.
   - Aggiornare `FormAttivitaView`: `BeforeLeaveObserver`, togliere `validaCampi()` e `mostraErrori(...)`, aggiungere campo e parametro `contattoService: ContattoService`, `caricaAttivita(UUID): boolean`, `SelettoreData`, `TextField` per ora, e dipendenze verso `HomeView`, `Contatto`, `LocalizzazioneDate`, `SelettoreData`, `SupportoForm`.
   - Aggiornare `EditorTelefoni`: `righeTelefono` al posto di `campiNumero`, campi `righe` e `areaErrori`, `aggiungiRiga(String, String)`.
   - Aggiornare `BarraStatoAttivita`: `extends HorizontalLayout`, costruttore `(Runnable)`, rimuovere `attivitaService` (+ associazione), `idAttivita`, `statoCorrente`, `alCambioStato`, `ValidazioneException`, aggiungere `statoSalvato`, `statoScelto`, `motivoAnnullamentoScelto`, `alCambioScelta`, `SupportoAttivita`, `aggiornaPulsanti(boolean)` e i nuovi metodi pubblici.
   - Aggiornare `DialogoAnnullamento`: rimuovere `idAttivita`, `attivitaService` (+ associazione), `alCompletamento`, vecchio costruttore e dipendenze verso `ErroreValidazione`/`ValidazioneException`; aggiungere `allaConferma: Consumer<String>` e i nuovi costruttori.
   - Aggiornare `Navigatore` (costanti rotte, `vistaAgenda`, `aggiornaVistaAgenda`, `indietroOppureScheda`) e marcare `final` tutte le classi foglia elencate sopra (incluse `ElencoAttivita`, `VistaErrore`, `VistaPaginaNonTrovata`).
4. **Elementi facoltativi**: valutare se includere le 6 classi package-private (`ControlliTesto`, `Testi`, `SezioneFiscaleContatto`, `SupportoForm`, `ElementoAttivabile`, `SupportoAttivita`) o lasciarle omesse come dettagli interni di implementazione.
5. **Nota sui requisiti nel diagramma**: rimuovere la nota nel class diagram di `mplan-ui-vaadin` che cita `GUI.1–GUI.8` (il collegamento con i requisiti sta già nelle tabelle della specifica).
