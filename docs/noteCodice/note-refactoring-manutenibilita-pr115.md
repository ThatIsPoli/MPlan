# Note tecniche sulle modifiche di manutenibilità e refactoring (PR #115)

Queste note documentano gli interventi volti ad aumentare la manutenibilità, la leggibilità e la testabilità del codice integrati in `main` con la pull request **#115** (merge `6b58511` dal branch `105-test-modifica-dei-test`, 17/12/2026), comprendente due commit di Matteo Poli:

1. **`0f456be`** (`feat: refactoring`): estrazione della classe package-private `SezioneDatiAttivita` da `FormAttivitaView` nel modulo `mplan-ui-vaadin`.
2. **`6960b91`** (`test: sistemati i test dopo la review e tolto il piano della settimana`): miglioramenti di testabilità e documentazione in `mplan-app`, revisione/ampliamento dei test in `mplan-api`, `mplan-core` e `mplan-app`, e rimozione della nota transitoria `docs/uml/piano-activity-communication.md`.

---

## 1. Refactoring della UI: estrazione di `SezioneDatiAttivita` (`0f456be`)

### 1.1 Problema e motivazione

Prima del refactoring, `FormAttivitaView` (`it.mpelettrica.mplan.ui.schermate`) concentrava due gruppi distinti di responsabilità:

- **Coordinamento della schermata e del flusso operativo**: parametri di rotta (`BeforeEnterObserver`), titolo pagina con nome contatto, caricamento attività esistente o preparazione nuova attività, barra dello stato (`BarraStatoAttivita`), anteprima motivo di annullamento, orchestrazione del salvataggio su `AttivitaService`, notifiche, navigazione indietro e conferma di uscita (`BeforeLeaveObserver`).
- **Gestione di dettaglio dei 5 campi dati dell'attività (`DAT.2`)**: istanziazione e configurazione grafica dei controlli (`Titolo`, `Data`, `Ora`, `Descrizione`, `Note`), configurazione del `Binder<DatiAttivita>`, conversione dell'orario (`LocalizzazioneDate.convertitoreOra()`), mappatura e filtraggio degli errori di validazione (`DAT.5`), lettura del DTO `DatiAttivita` e tracciamento dello stato iniziale (`StatoForm`) per il rilevamento delle modifiche non salvate.

Poiché in `FormContattoView` la stessa separazione era già stata applicata delegando i campi fiscali a `SezioneFiscaleContatto` e i recapiti a `EditorTelefoni`, il collega ha estratto la parte relativa ai campi dati dell'attività in una nuova classe dedicata package-private: **`SezioneDatiAttivita`**.

### 1.2 Ripartizione delle responsabilità (Prima / Dopo)

| Responsabilità | Prima (`5390c2c`) | Dopo (`6b58511`) |
|---|---|---|
| Ciclo di vita rotta (`beforeEnter`, `beforeLeave`), notifiche e `Navigatore` | `FormAttivitaView` | `FormAttivitaView` |
| Stato attività, `BarraStatoAttivita`, `riquadroMotivo`, abilitazione pulsante `Salva` | `FormAttivitaView` | `FormAttivitaView` |
| Chiamate a `AttivitaService`, `ContattoService`, `AgendaService` | `FormAttivitaView` | `FormAttivitaView` |
| Campi `Titolo`, `Data`, `Ora`, `Descrizione`, `Note` e costante `LUNGHEZZA_TESTO` | `FormAttivitaView` | `SezioneDatiAttivita` |
| Costruzione delle tre sezioni `FormLayout` (`Quando`, `Cosa`, `Note e materiali`) | `FormAttivitaView` (`creaForm`) | `SezioneDatiAttivita` (`componenti()`) |
| `Binder<DatiAttivita>`, `LocalizzazioneDate`, `SelettoreData`, `convertiOra` | `FormAttivitaView` | `SezioneDatiAttivita` |
| Mappatura errori `campiPerNome`, `filtraErroriGiaSegnalati`, focus sul primo errore | `FormAttivitaView` | `SezioneDatiAttivita` |
| Snapshot iniziale (`StatoForm`) e verifica modifiche nei campi (`haModifiche`) | `FormAttivitaView` | `SezioneDatiAttivita` |

### 1.3 Interfaccia interna di `SezioneDatiAttivita`

`SezioneDatiAttivita` è dichiarata `final class` package-private in `it.mpelettrica.mplan.ui.schermate` (visibile solo alle classi dello stesso package, come `SezioneFiscaleContatto` e `SupportoForm`). Espone a `FormAttivitaView` il costruttore `SezioneDatiAttivita(Supplier<LocalDate>)` e **14 metodi package-private** coerenti con il ciclo del form:

- **Costruzione UI e popolamento**: `componenti()`, `mostra(Attivita)`, `preparaNuova(LocalDate)`, `mettiFuocoSulTitolo()`, `setSolaLettura(boolean)`.
- **Validazione, lettura e segnalazione errori**: `valida()`, `leggiDati()`, `mostraErroriNonGiaSegnalati(List<ErroreValidazione>)`, `mostraErrori(List<ErroreValidazione>)`, `evidenziaPrimoNonValido()`, `pulisciErrori()`.
- **Rilevamento modifiche non salvate**: `memorizzaStatoIniziale()`, `haStatoIniziale()`, `haModifiche()`.

I dettagli interni (`convertiOra`, `filtraErroriGiaSegnalati`, `leggiStatoForm`, `mappaCampi`, `configuraCampi`, `configuraBinder`, `copiaInDati`, `nullSeVuoto`, `testoOVuoto` e il record privato `StatoForm`) restano incapsulati come `private`.

In `FormAttivitaView`, `haModificheNonSalvate()` si riduce a combinare i due sottostati (`barraStato.haCambioStatoPendente() || sezioneDati.haModifiche()`), e `salva()` coordina pulizia errori, validazione sintattica/di dominio ed eventuale gestione di `ValidazioneException` delegando l'aggiornamento grafico a `sezioneDati`.

### 1.4 Confronto quantitativo prima / dopo

Le misure seguenti sono state rilevate confrontando direttamente il sorgente alla revisione precedente (`5390c2c`) e allo stato corrente su `main` (`6b58511`):

| Metrica statica | `FormAttivitaView` (prima) | `FormAttivitaView` (dopo) | Variazione `FormAttivitaView` | Nuova `SezioneDatiAttivita` |
|---|---:|---:|---:|---:|
| Righe totali del file | 452 | 304 | −148 (−32,7%) | 288 |
| Righe di codice effettive *(escluse righe vuote e commenti)* | 343 | 217 | −126 (−36,7%) | 173 |
| Direttive `import` | 42 | 29 | −13 (−31,0%) | 19 |
| Campi d'istanza | 20 | 13 | −7 | 8 |
| Costanti `private static final` | 3 | 2 | −1 | 1 |
| Tipi/record annidati | 1 (`StatoForm`) | 0 | −1 | 1 (`StatoForm`) |
| Costruttore + metodi | 27 (1 + 26) | 16 (1 + 15) | −11 (−40,7%) | 24 (1 + 14 package-private + 9 privati) |

> **Nota di revisione:** il metodo helper `private static String testoOVuoto(String)` è presente sia in `FormAttivitaView` (usato per `motivoAnnullamento` / `motivoAnnullamentoScelto`) sia in `SezioneDatiAttivita` (usato in `leggiStatoForm`). In un'eventuale rifinitura futura può essere centralizzato (ad esempio in `SupportoForm`) per eliminare questa piccola duplicazione di 3 righe.

---

## 2. Miglioramenti di testabilità, visibilità e pulizia in `mplan-app` e test (`6960b91`)

Oltre all'estrazione UI, la PR #115 introduce modifiche mirate alla manutenibilità e alla qualità dei test:

1. **Eliminazione della reflection nei test di `mplan-app` (`MPlanApplication` / `MPlanApplicationTest`)**:
   - `MPlanApplication.portaOccupata(String, int)` è stato portato da `private static` a visibilità **package-private** (`static boolean`), documentando esplicitamente nel Javadoc che la visibilità di package serve a consentirne la verifica nei test.
   - In `MPlanApplicationTest` è stato rimosso il metodo ausiliario basato su `java.lang.reflect.Method` e `setAccessible(true)` (`portaOccupata` invocato via reflection con `throws Exception`): i test `portaOccupataRiconosciuta()` e `portaLiberaNonOccupata()` ora chiamano direttamente `MPlanApplication.portaOccupata(...)` con controllo statico a tempo di compilazione e dichiarando solo `throws IOException`.
   - Aggiunto inoltre il test `paginaConIconaMPlan()` tramite la sottoclasse locale `ImpostazioniRegistrate extends AppShellSettings` per verificare `MPlanApplication.configurePage(...)` senza avviare Vaadin/Spring.

2. **Documentazione esplicita dei confini di testabilità (`ChiusuraApplicazioneImpl`)**:
   - Aggiunto al Javadoc di classe di `ChiusuraApplicazioneImpl` il motivo per cui `chiudi()` non è coperto da test di unità (`System.exit` terminerebbe la JVM di esecuzione dei test).
   - In `ConfigurazioneMPlanTest`, aggiunti i test `cartellaNonCreabile()` (copertura del ramo di errore su `PersistenzaException` quando un file blocca la creazione della directory DB) e `chiusuraApplicazioneCreata()` (verifica della creazione del bean `ChiusuraApplicazioneImpl` senza invocare `chiudi()`).

3. **Isolamento dello stato globale JVM nei test (`AperturaBrowserTest`)**:
   - In `AperturaBrowserTest`, `impostaSenzaGrafica()` (`@BeforeAll`) salva il valore precedente della proprietà di sistema `java.awt.headless` e `ripristinaGrafica()` (`@AfterAll`) lo ripristina (o rimuove la proprietà se assente). Ciò evita che il test contamini lo stato della JVM per altri test eseguiti nello stesso processo, eliminando un potenziale *test smell* (stato globale condiviso). È stato inoltre rimosso il test ridondante `senzaGraficaDesktopNonSupportato()`.

4. **Completamento copertura nei moduli `mplan-api` e `mplan-core` e pulizia repository**:
   - `DatiAttivitaTest` (nuova classe, 2 test): verifica stato iniziale nullo e round-trip getter/setter di `DatiAttivita`.
   - `DatiContattoTest`: aggiunto `datiImpostatiSiRileggono()` per tutti i campi anagrafici e fiscali di `DatiContatto`.
   - `VoceAgendaTest`: aggiunto `voceValida()` per verificare `nomeContatto()` e `attivita()`.
   - `ContattoServiceImplTest`: aggiunto `aziendaConEntrambiNonCopia()` (verifica che con CF e P.IVA entrambi valorizzati per un'azienda non avvenga copia ma solo normalizzazione degli spazi, `DAT.1.6`).
   - Rimozione del file di appunti obsoleto `docs/uml/piano-activity-communication.md` (superato dal completamento dei diagrammi nello Sprint 10).

---

## 3. Analisi rispetto a principi di design e qualità ISO/IEC 9126

### 3.1 Principi di progettazione e pattern (`design.md` §3.2–3.3)

- **Single Responsibility Principle (SRP)**: `FormAttivitaView` torna a occuparsi del coordinamento della vista (navigazione, titolo, barra di stato, orchestrazione del salvataggio), mentre `SezioneDatiAttivita` gestisce il sottoinsieme coeso dei 5 campi dati dell'attività e del relativo `Binder`.
- **Pattern Delegation**: applicato per composizione (`FormAttivitaView` detiene un riferimento `private final SezioneDatiAttivita sezioneDati`), in piena coerenza con la scelta architetturale già adottata in `FormContattoView` → `SezioneFiscaleContatto` e `EditorTelefoni`.
- **Information Hiding (Parnas) e visibilità minima**: `SezioneDatiAttivita` è `final` e package-private; il `Binder`, la mappa `campiPerNome`, i singoli widget Vaadin e il record `StatoForm` restano nascosti all'interno della classe. In `MPlanApplication`, la scelta della visibilità package-private per `portaOccupata` sostituisce un accesso riflessivo fragile mantenendo comunque il metodo non esposto al di fuori del package `it.mpelettrica.mplan.app`.
- **Stabilità dei confini architetturali**: nessun modulo esterno a `mplan-ui-vaadin` è stato toccato dal refactoring della UI; `mplan-ui-vaadin` continua a dipendere esclusivamente da `mplan-api` e `FormAttivitaView` mantiene inalterati rotta, costruttore pubblico e comportamento osservabile.

### 3.2 Sottocaratteristiche della Manutenibilità (ISO/IEC 9126)

| Sottocaratteristica ISO 9126 | Effetto concreto delle modifiche della PR #115 |
|---|---|
| **Analizzabilità** | Riduzione netta di dimensione e complessità locale in `FormAttivitaView` (−148 righe totali, −126 righe di codice effettive, −11 metodi, −13 import). Separazione chiara tra flusso di stato dell'attività e gestione dei campi dati. Javadoc espliciti sulle scelte di visibilità (`MPlanApplication`) e sui limiti di testabilità (`ChiusuraApplicazioneImpl`). |
| **Modificabilità** | Una variazione ai campi di `DAT.2`, al binding Vaadin, ai testi guida o al rilevamento delle modifiche nei campi interessa la sola `SezioneDatiAttivita`, senza toccare navigazione, `BarraStatoAttivita` o orchestrazione del salvataggio in `FormAttivitaView`. |
| **Stabilità** | Le modifiche interne a `FormAttivitaView` non alterano le firme pubbliche della vista né i contratti di `mplan-api`; i test di integrazione UI (`FormAttivitaViewTest`) passano senza richiedere adattamenti. |
| **Testabilità** | Rimossa la dipendenza da reflection in `MPlanApplicationTest`, garantito il ripristino di `java.awt.headless` in `AperturaBrowserTest` e aumentata la copertura su DTO di `mplan-api`, `ContattoServiceImpl` e `mplan-app`. |

---

## 4. Verifica della suite di test dopo il merge (`6b58511`)

La compilazione e l'esecuzione dell'intera suite Maven su `code/pom.xml` (JDK 27, stato `HEAD` = `6b58511`) si sono concluse con **esito positivo (exit code `0`)** e nessuna regressione:

| Modulo Maven | Classi di test | Test eseguiti | Fallimenti | Errori | Saltati |
|---|---:|---:|---:|---:|---:|
| `mplan-api` | 8 | 37 | 0 | 0 | 0 |
| `mplan-core` | 22 | 162 | 0 | 0 | 0 |
| `mplan-persistence` | 10 | 59 | 0 | 0 | 0 |
| `mplan-ui-vaadin` | 21 | 98 | 0 | 0 | 0 |
| `mplan-app` | 3 | 18 | 0 | 0 | 0 |
| **Totale reactor** | **64** | **374** | **0** | **0** | **0** |

In particolare, tutti i test browserless di `FormAttivitaViewTest` (5 test in `mplan-ui-vaadin`) continuano a verificare creazione, modifica congiunta di dati e stato, sola lettura su `ANNULLATA`, preservazione dell'input su errori di validazione e conferma uscita su modifiche non salvate.

---

## 5. Impatto su diagrammi UML e documentazione esistente

Le modifiche introdotte dalla PR #115 hanno i seguenti impatti sull'allineamento dei diagrammi in `docs/uml/mplan.mdj` e sui documenti già presenti in `docs/`:

1. **Class diagram di `mplan-ui-vaadin` (`docs/uml/mplan.mdj`) e `docs/noteCodice/differenze-class-diagram.md`**:
   - `SezioneDatiAttivita` è una classe `final` **package-private** dello stesso livello di dettaglio di `SezioneFiscaleContatto` e `SupportoForm` (classificate come *facoltative* in `differenze-class-diagram.md` §1.3).
   - Se nel diagramma di `mplan-ui-vaadin` si rappresentano le classi di supporto package-private (come già fatto per `SezioneFiscaleContatto` nel diagramma corrente), occorre:
     - aggiungere `SezioneDatiAttivita` in `ui.schermate` con relazione di composizione/delegazione da `FormAttivitaView` (`-sezioneDati`);
     - aggiornare `FormAttivitaView` rimuovendo i campi e metodi spostati (`campoTitolo`, `campoData`, `campoOra`, `campoDescrizione`, `campoNote`, `binder`, `campiPerNome`, `statoIniziale`, `StatoForm`, ecc.) e spostando le dipendenze dirette verso `SelettoreData` e `LocalizzazioneDate` su `SezioneDatiAttivita`.
   - Nella sezione 1.3 di `docs/noteCodice/differenze-class-diagram.md` andrà aggiunta `ui.schermate.SezioneDatiAttivita` accanto a `ui.schermate.SezioneFiscaleContatto`.
2. **Class diagram di `mplan-app`**:
   - Qualora il diagramma riporti anche i metodi non pubblici di `MPlanApplication`, `portaOccupata(String, int)` va aggiornato da visibilità privata (`-`) a package-private (`~`).
3. **Documenti progettuali e di consegna**:
   - `docs/deliverables/design.md`: aggiornare la tabella dei package (§3.2, riga `ui.schermate`), gli esempi del pattern *Delegation* (§3.3) e la descrizione del design GUI (§3.4) citando `SezioneDatiAttivita` accanto a `SezioneFiscaleContatto`.
   - `docs/designAndArchitecture/spiegazione class diagram/ui-spiegazione.md`: quando verrà riallineato all'ultima versione del codice, aggiornare il §3.4 e la valutazione SRP al §8.4 (superando il vecchio trade-off su `FormAttivitaView`).
   - **Documento 6 – Maintenance (Milestone M5)**: il contenuto di questa nota costituisce la base tecnica documentata per la sezione sul refactoring di manutenzione perfettiva/preventiva in vista della Milestone M5.
