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
| `ui.infrastruttura.VistaErrore` | `public class` | Pagina di errore runtime (`HasErrorParameter<Exception>`). |
| `ui.infrastruttura.VistaPaginaNonTrovata` | `public class` | Pagina 404 in italiano (`HasErrorParameter<NotFoundException>`). |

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
- **`SchedaContattoView`**: aggiunti pulsante di copia negli appunti (`Clipboard`) sull'indirizzo, link `tel:` cliccabili sui numeri di telefono e visualizzazione unificata `P.IVA / C.F.` per le aziende.
- **`FormContattoView`**: implementa `BeforeLeaveObserver`; delega la sezione fiscale a `SezioneFiscaleContatto` e gli errori/conferma uscita a `SupportoForm`.
- **`FormAttivitaView`**: implementa `BeforeLeaveObserver`; il costruttore riceve anche `ContattoService` oltre ad `AttivitaService`, `AgendaService`, `Navigatore`; `campoData` è `SelettoreData` (al posto di `DatePicker`); `campoOra` è `TextField` con convertitore `LocalizzazioneDate.convertitoreOra()` (al posto di `TimePicker`); il salvataggio usa `AttivitaService.modifica(id, dati, statoScelto, motivo)`.
- **`AgendaView`** (ex `AgendaGiornalieraView`): `@Route(Navigatore.ROTTA_AGENDA)`, gestisce le tre viste tramite `VistaAgenda`, `ElencoAttivita`, `VistaSettimanaAgenda`, `VistaMeseAgenda` e `SelettoreData`.
- **`BarraStatoAttivita`**: salvataggio differito dello stato in bozza; al posto di `impostaAttivita`, `segnaParziale` e `segnaCompletata` espone `impostaStatoSalvato(StatoAttivita)`, `getStatoScelto()`, `getMotivoAnnullamentoScelto()`, `haCambioStatoPendente()`.
- **`DialogoAnnullamento`**: non riceve `idAttivita` né chiama il servizio direttamente; espone i costruttori `DialogoAnnullamento(Consumer<String>)` e `DialogoAnnullamento(String, Consumer<String>)` che restituiscono il motivo confermato alla barra di stato.
- **`ElencoAttivita`**: `creaRiga` riceve `VoceElenco` (record privato) e restituisce `ElementoAttivabile` (`Component`).
- **`Navigatore`**: aggiunte le costanti pubbliche `PARAMETRO_CONTATTO`, `PARAMETRO_ATTIVITA`, `FORMATO_UUID`, `ROTTA_*` e i metodi `aggiornaVistaAgenda(VistaAgenda)`, `vistaAgenda()`, `indietroOppureScheda(UUID)`.
- Classi foglia e utility di UI (`HomeView`, `SchedaContattoView`, `FormContattoView`, `FormAttivitaView`, `AgendaView`, `EditorTelefoni`, `BarraStatoAttivita`, `DialogoAnnullamento`, `SelettoreData`, `LocalizzazioneDate`, `IconeMPlan`, `LayoutPrincipale`, `VistaSettimanaAgenda`, `VistaMeseAgenda`) dichiarate `final`.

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
   - Aggiungere le nuove classi/enum `public`: `VistaAgenda`, `VistaSettimanaAgenda`, `VistaMeseAgenda`, `SelettoreData`, `LocalizzazioneDate`, `IconeMPlan`, `LayoutPrincipale`, `VistaErrore`, `VistaPaginaNonTrovata`.
   - Aggiornare `HomeView` (togliere `ChiusuraApplicazione`, spostata su `LayoutPrincipale`), `FormAttivitaView` (aggiungere `ContattoService`, `SelettoreData`, `TextField`, `BeforeLeaveObserver`), `FormContattoView` (`BeforeLeaveObserver`), `BarraStatoAttivita`, `DialogoAnnullamento` e `Navigatore`.
4. **Elementi facoltativi**: valutare se includere le 6 classi package-private (`ControlliTesto`, `Testi`, `SezioneFiscaleContatto`, `SupportoForm`, `ElementoAttivabile`, `SupportoAttivita`) o lasciarle omesse come dettagli interni di implementazione.
