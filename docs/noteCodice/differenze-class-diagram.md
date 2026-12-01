# Differenze tra codice e class diagram

Confronto tra il codice di `code/` (branch `83-miglioramento-grafica`) e il class diagram `docs/uml/mplan.mdj`. Il class diagram è stato modificato una sola volta, con approvazione: il 26/11/2026 è stato tolto il campo `menu` di `HomeView` (vedi sotto). Per tutto il resto questo documento elenca cosa cambia, così il team può decidere se aggiornarlo.

## Come è stato fatto il confronto

- Dal file `mplan.mdj` sono state estratte con uno script le 61 classi, interfacce ed enum dei package `it.mpelettrica.mplan.*`. Per ognuna si sono presi campi, operazioni (visibilità, parametri, ritorno, `static`), generalizzazioni, realizzazioni, associazioni navigabili, stereotipi e letterali.
- Lo stesso elenco è stato letto dalle classi compilate (`target/classes`) con `javap -p`.
- Sono stati confrontati i membri del modello uno per uno e cercati i membri non privati presenti solo nel codice. Le classi jOOQ generate sono escluse, perché nel diagramma sono solo segnaposto.
- Lo script è servito solo per il confronto ed è stato cancellato; non resta niente nel repository.

## Esito in breve

| Modulo | Esito |
|---|---|
| mplan-api | Conforme |
| mplan-core | Conforme, più 2 classi di supporto package-private |
| mplan-persistence | Conforme |
| mplan-app | Conforme, più 1 metodo package-private e un'interfaccia di Vaadin |
| mplan-ui-vaadin | 6 classi in più (3 dal branch 83), membri aggiunti e tolti, alcune firme cambiate, compresi i costruttori pubblici di `FormAttivitaView` e `HomeView` (sotto) |

Già allineati al diagramma, quindi **non** sono differenze:
- i record `Contatto`, `Attivita`, `ErroreValidazione`, `VoceAgenda` e `VoceRegistro` (nel modello hanno lo stereotipo «record»);
- i generici `Validatore<T>` e `<T> T inTransazione(Supplier<T>)`;
- i letterali di `StatoAttivita`, `TipoContatto` e `TipoModifica`;
- `AttivitaServiceImpl extends OsservabileAttivita`;
- tutte le realizzazioni delle interfacce.

## Differenze

### 1. Classi presenti solo nel codice

| Classe | Visibilità | Motivo | Proposta per il diagramma |
|---|---|---|---|
| `core.dominio.ControlliTesto` | package-private, `final` | Controlli comuni ai due validatori: obbligatorietà, lunghezza massima, formato. Evita codice duplicato. | Facoltativa: classe di utilità del package `dominio`, usata da `ValidatoreContatto` e `ValidatoreAttivita`. |
| `core.servizi.Testi` | package-private, `final` | Normalizzazione dei testi comune ai servizi (`pulisci`, `nullSeVuoto`). | Facoltativa, come sopra, nel package `servizi`. |
| `ui.componenti.LocalizzazioneDate` | public, `final` | Legge e formatta le date e le ore in un solo punto: date `gg/mm/aaaa`, nomi italiani di mesi e giorni, campo dell'ora (`TextField` con convertitore `hh:mm`), messaggio di data non valida. | Da aggiungere: la usano `SelettoreData`, `FormAttivitaView`, `AgendaGiornalieraView`, `ElencoAttivita` e `HomeView`. |
| `ui.componenti.SelettoreData` | public | Campo della data con calendario proprio (`extends CustomField<LocalDate>`). Sostituisce il `DatePicker` di Vaadin nell'agenda e nel form attività. | Da aggiungere: usa `LocalizzazioneDate` e `IconeMPlan`. |
| `ui.componenti.IconeMPlan` | public, `final` | Icone SVG dell'applicazione: solo metodi statici che restituiscono uno `Span`. | Da aggiungere: la usano quasi tutte le schermate e i componenti (sezione 4). |
| `ui.infrastruttura.LayoutPrincipale` | public | Cornice comune a tutte le schermate, con la barra superiore: Rubrica, Agenda e chiusura dell'applicazione (`extends VerticalLayout implements RouterLayout, AfterNavigationObserver`). | Da aggiungere: usa `Navigatore`, `ChiusuraApplicazione` e `IconeMPlan`. |
| `ui.infrastruttura.VistaErrore` | public | Pagina d'errore dell'applicazione (`extends VerticalLayout implements HasErrorParameter<Exception>`). Mostra il messaggio e il codice dell'errore al posto della pagina predefinita di Vaadin. Sostituisce i `try/catch` ripetuti nelle schermate. | Da aggiungere: usa `GestoreErroriUI` e `Navigatore`. |
| `ui.infrastruttura.VistaPaginaNonTrovata` | public | Pagina "Pagina non trovata" in italiano per gli indirizzi inesistenti (`extends VerticalLayout implements HasErrorParameter<NotFoundException>`). Serve perché Vaadin usa sempre la pagina d'errore più specifica: per `NotFoundException` la sua `RouteNotFoundError`, in inglese, vinceva su `VistaErrore`. Una classe non può gestire due tipi di eccezione con `HasErrorParameter`. | Da aggiungere accanto a `VistaErrore`: usa `Navigatore`. |

Le quattro classi iniziali sono state approvate prima dell'implementazione; `VistaPaginaNonTrovata` è stata approvata dopo il controllo visivo. `SelettoreData`, `IconeMPlan` e `LayoutPrincipale` arrivano dal branch 83.

### 2. Membri aggiunti, non privati

| Classe | Membro | Motivo |
|---|---|---|
| `ui.navigazione.Navigatore` | `public static final String PARAMETRO_CONTATTO`, `PARAMETRO_ATTIVITA`, `FORMATO_UUID` | Nomi e formato dei parametri delle rotte, usati nelle annotazioni `@Route` delle schermate. Le annotazioni accettano solo costanti. |
| `ui.navigazione.Navigatore` | `public static final String ROTTA_HOME`, `ROTTA_SCHEDA_CONTATTO`, `ROTTA_NUOVO_CONTATTO`, `ROTTA_MODIFICA_CONTATTO`, `ROTTA_NUOVA_ATTIVITA`, `ROTTA_ATTIVITA`, `ROTTA_AGENDA` | Modelli delle rotte, usati nelle `@Route` delle schermate e dal `Navigatore`, che naviga per indirizzo. Così `ui.navigazione` non importa più `ui.schermate` e sparisce il ciclo tra i due package. |
| `ui.navigazione.Navigatore` | `public void indietroOppureScheda(UUID)` | "Indietro" dal Form attività aperto da indirizzo diretto, senza schermata di provenienza: torna alla Scheda del contatto dell'attività e non alla Home. |
| `ui.schermate.FormContattoView` | `static` package-private `mostraErroriSuiCampi`, `pulisciErroriSuiCampi`, `creaTitoloSezione`, `creaSezione`, `creaRiquadroForm`, `confermaUscitaConModifiche(BeforeLeaveEvent)` | Parti comuni ai due form, riusate da `FormAttivitaView` invece di ripeterle (compreso il dialogo di conferma uscita con modifiche non salvate). Non serve una classe nuova. |
| `ui.schermate.FormContattoView` | `implements BeforeLeaveObserver` (`beforeLeave(BeforeLeaveEvent)`) | Chiede conferma prima di lasciare il form dalla barra superiore se ci sono modifiche non salvate. |
| `ui.schermate.FormAttivitaView` | `implements BeforeLeaveObserver` (`beforeLeave(BeforeLeaveEvent)`) | Come sopra, per il form dell'attività. |
| `ui.componenti.BarraStatoAttivita` | `public void impostaControlloModifiche(BooleanSupplier)` | Collega il controllo sulle modifiche non salvate di `FormAttivitaView` all'apertura del dialogo di annullamento. |
| `ui.componenti.DialogoAnnullamento` | `public DialogoAnnullamento(UUID, AttivitaService, Runnable, boolean)` | Overload che mostra un avviso nel dialogo quando l'attività ha modifiche non salvate che andrebbero perse con l'annullamento. |
| `ui.schermate.HomeView` | `static String nomeTipo(TipoContatto)` (package-private) | Testo in italiano del tipo di contatto, riusato da scheda e form contatto. |
| `ui.schermate.HomeView` | `static String nomeCompleto(Contatto)` (package-private) | Nome e cognome del contatto in un solo punto, usato da Home, scheda e form attività. |
| `ui.componenti.LocalizzazioneDate` | `public static final Locale ITALIANO` | Lingua italiana usata da date, ore e ricerca della Home, senza ridefinirla altrove. |
| `ui.componenti.LocalizzazioneDate` | `public static final String DATA_NON_VALIDA` | Messaggio di data non valida, uguale in agenda e form attività. |
| `ui.componenti.LocalizzazioneDate` | `public static Optional<LocalDate> parseData(String)`, `public static List<String> mesi()`, `public static List<String> giorniBrevi()` | Lettura della data scritta e nomi italiani, usati da `SelettoreData`. |
| `ui.componenti.LocalizzazioneDate` | `public static void applicaOra(TextField)`, `public static Converter<String, LocalTime> convertitoreOra()` | Formato del campo dell'ora, con il convertitore `hh:mm` usato dal `Binder` del Form attività. |
| `ui.componenti.LocalizzazioneDate` | `public static String formattaData(LocalDate)`, `public static String formattaDataEstesa(LocalDate)`, `public static String formattaOra(LocalTime)` | Date e ore scritte allo stesso modo negli elenchi, nell'agenda e nei titoli. |
| `ui.componenti.SelettoreData` | `public SelettoreData(Supplier<LocalDate>)`, `impostaAriaLabel(String): void`, `haTestoNonValido(): boolean`, `focus(): void`, `setInvalid(boolean): void`, `setReadOnly(boolean): void`, `isReadOnly(): boolean`, `# generateModelValue(): LocalDate`, `# setPresentationValue(LocalDate): void` | Classe nuova (rimossi costruttore vuoto e `impostaPrefisso` non utilizzati). |
| `ui.componenti.IconeMPlan` | `public static Span`: `utenti()`, `utenti(int)`, `calendario()`, `calendario(int)`, `spegni()`, `piu()`, `cerca()`, `cerca(int)`, `frecciaIndietro()`, `modifica()`, `chevronSinistra()`, `chevronSinistra(int)`, `chevronDestra()`, `chevronDestra(int)`, `cestino()`, `avviso()` | Classe nuova. Il parametro `int` è la dimensione dell'icona. |
| `ui.infrastruttura.LayoutPrincipale` | `public LayoutPrincipale(Navigatore, ChiusuraApplicazione)`, `showRouterLayoutContent(HasElement): void`, `afterNavigation(AfterNavigationEvent): void` | Classe nuova. |
| `ui.componenti.ElencoAttivita` | `static Badge creaBadgeStato(StatoAttivita)` (package-private) | Badge colorato dello stato, riusato da `BarraStatoAttivita`. |
| `ui.infrastruttura.GestoreErroriUI` | `static String nuovoCodice()`, `static String messaggioPer(Throwable)` (package-private) | Codice dell'errore e messaggio per l'utente, condivisi con `VistaErrore`. |
| `app.MPlanApplication` | `static URI costruisciUri(String, int)` (package-private) | Indirizzo locale dell'app, usato sia al primo sia al secondo avvio. |

### 2bis. Membri tolti dal codice

| Classe | Membro tolto | Nel diagramma | Motivo |
|---|---|---|---|
| `ui.schermate.HomeView` | `- menu: Select<String>`, che conteneva la voce "Agenda giornaliera" e la voce "Chiudi applicazione" | Già tolto | Su richiesta dell'utente la tendina è sostituita da due pulsanti sempre visibili, "Agenda giornaliera" e "Chiudi applicazione". GUI.2.2 è stato aggiornato nella specifica (versione 0.4.5). Nel branch 83 i due pulsanti sono passati alla barra superiore (`LayoutPrincipale`). |
| `ui.schermate.FormAttivitaView` | `- mostraErrori(List<ErroreValidazione>): void` | **Ancora presente, da togliere** | Gli errori sui campi li mostra `FormContattoView.mostraErroriSuiCampi` (sezione 2), condiviso dai due form. In `FormContattoView` il metodo privato `mostraErrori` invece resta. |
| `ui.schermate.HomeView` | `- chiusuraApplicazione: ChiusuraApplicazione`, `- apriAgenda(): void`, `- chiudiApplicazione(): void` | **Ancora presenti, da togliere** | Spostati in `LayoutPrincipale`, dove `apriAgenda()` e `chiudiApplicazione()` sono metodi privati. |

### 3. Firme, tipi e superclassi cambiati

| Classe | Nel diagramma | Nel codice | Motivo |
|---|---|---|---|
| `ui.componenti.ElencoAttivita` | `- creaRiga(UUID, String, StatoAttivita): void` | `- creaRiga(VoceElenco): Component` | La riga deve essere restituita per aggiungerla all'elenco. `VoceElenco` è un record privato che raccoglie id, testo e stato e serve sia allo storico sia all'agenda. |
| `ui.schermate.FormAttivitaView` | `- validaCampi(): List<ErroreValidazione>` | `- validaCampi(DatiAttivita): List<ErroreValidazione>` | I dati del form vengono letti una sola volta e poi passati alla validazione e al salvataggio. |
| `ui.schermate.FormContattoView` | `- validaCampi(): List<ErroreValidazione>` | `- validaCampi(DatiContatto): List<ErroreValidazione>` | Come sopra. |
| `ui.schermate.FormAttivitaView` | `- caricaAttivita(UUID): void` | `- caricaAttivita(UUID): boolean` | Restituisce `false` se l'attività non esiste, così `beforeEnter` rimanda alla Home senza costruire la schermata. |
| `ui.schermate.SchedaContattoView` | `- caricaScheda(): void` | `- caricaScheda(): boolean` | Come sopra, per il contatto. |
| `ui.schermate.FormAttivitaView` | `+ FormAttivitaView(AttivitaService, AgendaService, Navigatore)` | `+ FormAttivitaView(AttivitaService, ContattoService, AgendaService, Navigatore)` | Serve il contatto dell'attività: per controllare che esista quando si apre "Nuova attività" da indirizzo diretto e per mostrarne il nome nel titolo del form. Nessun servizio dell'api restituisce il contatto a partire dall'attività. Spring inietta il servizio in più senza altre modifiche. Il costruttore è pubblico, quindi va aggiornato nel diagramma. |
| `ui.schermate.FormAttivitaView` | `- campoOra: TimePicker` | `- campoOra: TextField` | Con un'ora fuori scala, ad esempio "25:99", il `TimePicker` di Vaadin 25.3 mostra un altro orario mentre il valore resta vuoto, così l'attività si salverebbe senza ora. Un `TextField` con un convertitore `hh:mm` dà un errore sul campo (DAT.5). |
| `ui.schermate.SchedaContattoView` | `- riquadroDati: Div` | `- riquadroDati: Card` | `Card` è il componente di Vaadin 25 per i riquadri: dà già bordo, ombra e raggio del tema, senza stile scritto a mano. |
| `ui.schermate.HomeView` | `+ HomeView(ContattoService, ChiusuraApplicazione, Navigatore)` | `+ HomeView(ContattoService, Navigatore)` | La chiusura è nella barra superiore. Il costruttore è pubblico, quindi va aggiornato nel diagramma. |
| `ui.componenti.BarraStatoAttivita` | `extends VerticalLayout` | `extends HorizontalLayout` | Lo stato e i pulsanti stanno sulla stessa riga. |
| `ui.schermate.AgendaGiornalieraView` | `- selettoreData: DatePicker` | `- selettoreData: SelettoreData` | Selettore della data proprio dell'applicazione. |
| `ui.schermate.FormAttivitaView` | `- campoData: DatePicker` | `- campoData: SelettoreData` | Come sopra. |

### 4. Elementi non rappresentati nel diagramma

Sono dettagli normali in un class diagram di progetto; si riportano per completezza.

- **Classi interne di `ElencoAttivita`**:
  - `Riga`: privata, `extends Div implements Focusable, HasAriaRole`. È la riga cliccabile e raggiungibile da tastiera.
  - `VoceElenco`: record privato.
- **Realizzazione in più**: `MPlanApplication implements AppShellConfigurator`, richiesta da Vaadin per le annotazioni a livello di applicazione (`@StyleSheet`, `@ColorScheme`) e per l'icona della pagina (`configurePage`).
- **Annotazioni di Spring e Vaadin**: `@SpringBootApplication`, `@EnableVaadin`, `@Configuration`, `@Bean`, `@Route` e `@RouteAlias` (con `layout = LayoutPrincipale.class`), `@ParentLayout`, `@PageTitle`, `@UIScope`, `@Component`, `@StyleSheet`, `@ColorScheme`.
- **Dipendenza in più**: `MPlanApplication` usa `AperturaBrowser` al secondo avvio. Se la porta 8642 è occupata, apre solo il browser. Nel diagramma non c'è la freccia.
- **Dipendenze diverse dal diagramma**:
  - nel codice e non nel diagramma:
    - `BarraStatoAttivita` → `ElencoAttivita`, per il badge dello stato;
    - `GestoreErroriUI` → `ValidazioneException` ed `ErroreValidazione`, per comporre il testo della notifica;
    - `ConfigurazioneMPlan` → `PersistenzaException`, che avvolge gli errori di avvio del database;
    - `ConfigurazioneMPlan` → `MPlanApplication`, per `costruisciUri`;
    - `PersistenzaFactory`, `AttivitaMapper`, `ContattoMapper` e `VoceRegistroMapper` → `PersistenzaException`;
    - `AttivitaServiceImpl` e `ContattoServiceImpl` → `ValidazioneException`;
    - `FormAttivitaView` → `Contatto`;
    - `SchedaContattoView` e `HomeView` → `TipoContatto`;
    - `AgendaGiornalieraView` e `FormAttivitaView` → `SelettoreData`; `SelettoreData` → `LocalizzazioneDate`;
    - `LayoutPrincipale`, `HomeView`, `SchedaContattoView`, `FormContattoView`, `FormAttivitaView`, `AgendaGiornalieraView`, `ElencoAttivita`, `EditorTelefoni`, `SelettoreData`, `VistaErrore` e `VistaPaginaNonTrovata` → `IconeMPlan`;
    - le cinque schermate, `VistaErrore` e `VistaPaginaNonTrovata` → `LayoutPrincipale`, tramite le annotazioni;
    - `FormAttivitaView` → `ContattoService`, vedi il costruttore nella sezione 3;
    - `FormAttivitaView` → `FormContattoView`, per le parti comuni dei form;
    - `FormAttivitaView`, `FormContattoView` e `SchedaContattoView` → `HomeView`, per `nomeCompleto` e `nomeTipo`. Le schermate usano `HomeView` anche per rimandare alla Home con `forwardTo(HomeView.class)`;
  - nel diagramma e non nel codice:
    - `BarraStatoAttivita` → `ValidazioneException`: l'errore del motivo lo gestisce `DialogoAnnullamento`;
    - `HomeView` → `ChiusuraApplicazione` (associazione del campo tolto, sezione 2bis), spostata in `LayoutPrincipale`;
    - `AgendaGiornalieraView` → `VoceAgenda`, che il codice non nomina;
    - `TraduttoreEccezioni` → package `api`: è nel modello ma non è disegnata, quella corretta verso `PersistenzaException` c'è già.
- **Getter e setter**: quelli di `DatiContatto` e `DatiAttivita`. Nel diagramma i campi sono privati e i metodi d'accesso sono sottintesi.
- **Membri privati di supporto**: costanti `LOGGER` e metodi privati di supporto in quasi tutte le classi. L'elenco è nelle note di ogni modulo (`mplan-*.md` in questa cartella).
- **Costruttori privati**: `RegoleStatoAttivita` e `OrdinamentoAttivita` sono `final` con costruttore privato, perché hanno solo membri statici.
- **Connessione di `PersistenzaFactory`**: usa un `ConnectionProvider` di jOOQ, con `DataSourceConnectionProvider` per i file e una connessione unica per `:memory:`. Non cambia nessuna firma del diagramma.

## Cosa conviene riportare nel diagramma

Elenco completo delle modifiche a `mplan.mdj` perché il diagramma rispecchi il codice, in ordine di importanza. Il codice è completo e l'elenco è stato ricontrollato il 30/11/2026 con un nuovo confronto automatico sulle classi compilate. Se il codice cambia ancora, conviene ricontrollare le firme prima di modificare il diagramma.

**Da fare**

1. **Classi nuove** nel package `ui`, con i membri pubblici e le relazioni:
   - `VistaErrore` in `infrastruttura`, che usa `GestoreErroriUI` e `Navigatore`;
   - `VistaPaginaNonTrovata` in `infrastruttura`, che usa `Navigatore`;
   - `LayoutPrincipale` in `infrastruttura`, che usa `Navigatore`, `ChiusuraApplicazione` e `IconeMPlan`;
   - `LocalizzazioneDate` in `componenti`, con `ITALIANO`, `DATA_NON_VALIDA` e i nove metodi statici della sezione 2, usata da `SelettoreData`, `FormAttivitaView`, `AgendaGiornalieraView`, `ElencoAttivita` e `HomeView`;
   - `SelettoreData` e `IconeMPlan` in `componenti`.
2. **Costruttore di `FormAttivitaView`**: `+ FormAttivitaView(AttivitaService, ContattoService, AgendaService, Navigatore)`, nell'ordine del codice, più l'associazione `- contattoService: ContattoService`, disegnata come quelle verso gli altri servizi. **Costruttore di `HomeView`**: `+ HomeView(ContattoService, Navigatore)`.
3. **Firme private**:
   - `FormAttivitaView`: `validaCampi(DatiAttivita): List<ErroreValidazione>` e `caricaAttivita(UUID): boolean`;
   - `FormContattoView`: `validaCampi(DatiContatto): List<ErroreValidazione>`;
   - `SchedaContattoView`: `caricaScheda(): boolean`;
   - `ElencoAttivita`: `creaRiga(VoceElenco): Component`.
4. **Tipi e superclassi**: `FormAttivitaView.campoOra: TextField`, `FormAttivitaView.campoData: SelettoreData`, `AgendaGiornalieraView.selettoreData: SelettoreData`, `SchedaContattoView.riquadroDati: Card`, `BarraStatoAttivita extends HorizontalLayout`.
5. **Membri da togliere** (sezione 2bis): `FormAttivitaView.mostraErrori(List<ErroreValidazione>)`; in `HomeView` `chiusuraApplicazione`, `apriAgenda()` e `chiudiApplicazione()`.
6. **`Navigatore`**: le dieci costanti pubbliche e il metodo `+ indietroOppureScheda(UUID): void` (sezione 2).
7. **Dipendenze**:
   - da aggiungere: quelle elencate nella sezione 4 come presenti nel codice e non nel diagramma;
   - da togliere: `BarraStatoAttivita → ValidazioneException`, `HomeView → ChiusuraApplicazione`, `AgendaGiornalieraView → VoceAgenda`;
   - da togliere dal modello (non è disegnata): `TraduttoreEccezioni → api`.

**Facoltativo**

- `ControlliTesto` e `Testi`, classi di supporto package-private.
- `AppShellConfigurator` su `MPlanApplication` e la dipendenza `MPlanApplication → AperturaBrowser`.
- I metodi statici package-private della sezione 2: quelli di `FormContattoView`, `HomeView`, `ElencoAttivita`, `GestoreErroriUI` e `MPlanApplication`.

Le modifiche a `mplan.mdj` vanno fatte solo dopo l'approvazione del team.
