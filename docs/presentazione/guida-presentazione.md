# Guida alla presentazione di MPlan

Base per prepararsi all'orale: chi parla, quanto, cosa dire e dove sono i pattern nel codice. È un appunto interno, non fa parte della consegna.

Le slide sono in [MPlan-presentazione.pdf](MPlan-presentazione.pdf).

## 1. Regole da ricordare

- Massimo **20 minuti in due**, demo compresa. Poi circa 10 minuti di domande.
- Il prof vuole sapere **cosa abbiamo fatto di quello che era richiesto**, non come funziona ogni schermata.
- Può chiedere di far partire l'applicazione o i test, quindi il PC deve essere pronto.
- Ognuno deve saper rispondere anche sulle parti dell'altro.

## 2. Tempi

Dieci minuti a testa. I tempi sono calcolati su 9 minuti e mezzo ciascuno, così resta mezzo minuto di margine per uno.

| Slide | Titolo | Chi | Tempo | Orologio |
|---|---|---|---|---|
| 1 | Titolo | Matteo | 0:20 | 0:20 |
| 2 | Obiettivo | Matteo | 1:00 | 1:20 |
| 3 | Difficoltà incontrate | Matteo | 1:20 | 2:40 |
| 4 | Paradigma e tools | Michele | 1:00 | 3:40 |
| 5 | Software configuration management | Michele | 1:00 | 4:40 |
| 6 | Software life cycle | Michele | 1:00 | 5:40 |
| 7 | Requisiti | Matteo | 1:45 | 7:25 |
| 8 | Architettura | Matteo | 1:30 | 8:55 |
| 9 | Design pattern | Matteo | 2:15 | 11:10 |
| 10 | Modellazione | Michele | 1:15 | 12:25 |
| 11 | Implementazione | Michele | 1:05 | 13:30 |
| 12 | Testing | Michele | 1:00 | 14:30 |
| 13 | Manutenzione | Matteo | 1:20 | 15:50 |
| 14 | Demo | Michele | 3:10 | 19:00 |

**Totale:** Matteo 9:30, Michele 9:30.

**Se siete in ritardo:** a fine slide 9 l'orologio deve segnare circa 11 minuti. Se segna più di 12, accorciate la 10 e la 11 e tenete intera la demo.

La divisione si può cambiare: basta scambiare slide che durano uguale.

## 3. Cosa dire, slide per slide

I testi sono un esempio. Non vanno letti né imparati a memoria: servono a capire l'ordine e la durata.

### Slide 1. Titolo (Matteo, 0:20)

> Buongiorno, siamo Matteo Poli e Michele Bisignano. Il nostro progetto si chiama MPlan ed è un'applicazione per una piccola ditta di impianti elettrici. Vi raccontiamo come l'abbiamo realizzata e alla fine facciamo una breve demo.

### Slide 2. Obiettivo (Matteo, 1:00)

**Da far capire:** il committente è vero e aveva un problema preciso.

> Il committente è MP elettrica, una ditta che fa interventi sia da clienti privati sia nei cantieri. Prima usava solo un calendario con gli appuntamenti. Il calendario dice quando c'è un lavoro, ma non raccoglie i dati del cliente e non fa vedere i lavori già fatti.
>
> Con MPlan clienti, cantieri e interventi stanno in un posto solo. Per ogni cliente c'è lo storico delle attività, e l'agenda mostra il giorno, la settimana o il mese.
>
> L'applicazione gira su un PC Windows e i dati restano su quel PC. Per la prima versione abbiamo scelto un solo utente, così abbiamo potuto concentrarci sulle funzioni che servivano davvero. La prima versione è già stata consegnata e il committente l'ha accettata.

### Slide 3. Difficoltà incontrate (Matteo, 1:20)

**Da far capire:** per ogni difficoltà, come l'abbiamo gestita.

> La prima difficoltà è stata trovarsi. Il metodo che abbiamo scelto prevede un incontro ogni giovedì, ma nella settimana delle prove parziali è saltato e a Natale ci siamo visti una volta sola. In quei periodi ci siamo divisi i compiti prima e ci siamo sentiti con i messaggi.
>
> La seconda sono state le tecnologie. Vaadin, Spring Boot e jOOQ non li conoscevamo, quindi ognuno li ha studiati mentre lavorava al progetto.
>
> La terza sono i diagrammi. Nel piano dovevano essere tutti pronti a fine novembre, ma alcuni argomenti non erano ancora stati spiegati a lezione. Li abbiamo completati negli sprint successivi, dopo averli visti in aula.
>
> L'ultima è l'interfaccia. All'inizio avevamo scelto Swing, ma il committente in futuro vorrebbe usare MPlan anche dal cellulare. Per questo siamo passati a Vaadin, che funziona nel browser. Abbiamo cambiato idea prima di scrivere le schermate, quindi abbiamo dovuto aggiornare solo i documenti e i moduli del progetto. Adesso Michele vi spiega gli strumenti.

### Slide 4. Paradigma e tools (Michele, 1:00)

**Da far capire:** ogni strumento ha avuto un uso preciso.

> Abbiamo programmato a oggetti, in Java 27. Per la modellazione abbiamo usato UML, con un approccio in parte MDA: dal diagramma delle classi abbiamo generato la prima versione del codice, con il plugin Javazzar di StarUML. L'abbiamo fatto una volta sola, poi il codice l'abbiamo completato a mano. Per questo diciamo "in parte".
>
> Per sviluppare abbiamo usato Eclipse e Maven, per i diagrammi StarUML.
>
> Per la qualità abbiamo usato JUnit per i test, JaCoCo per misurare quanto codice coprono e STAN per controllare le dipendenze e trovare le classi troppo grandi. SonarLint segnala i problemi mentre si scrive. Per lavorare insieme abbiamo usato Git e GitHub.

### Slide 5. Software configuration management (Michele, 1:00)

**Da far capire:** ogni modifica segue sempre la stessa strada.

> Per ogni lavoro apriamo una issue, che dice cosa bisogna fare. Dalla issue creiamo un branch dedicato e lavoriamo lì, quindi il ramo principale contiene sempre una versione che funziona.
>
> Quando il lavoro è pronto apriamo una pull request. A quel punto GitHub Actions compila il progetto e lancia da solo tutti i test. L'altro membro del gruppo controlla le modifiche e poi si uniscono al main. La review l'abbiamo fatta quasi sempre: per alcune modifiche piccole ci siamo messi d'accordo a voce.
>
> Così di ogni modifica resta scritto chi l'ha fatta, quando e perché. Anche i documenti e i diagrammi seguono la stessa strada del codice.

**[DA COMPLETARE]** Aggiungere una frase con i numeri finali di commit, issue e pull request.

### Slide 6. Software life cycle (Michele, 1:00)

**Da far capire:** cosa abbiamo preso da Scrum e cosa è andato diversamente dal piano.

> Abbiamo seguito Scrum, adattato a due persone. Matteo era il Product Owner: parlava con il committente e decideva le priorità. Io ero lo Scrum Master: seguivo il processo e la board. Tutti e due abbiamo sviluppato.
>
> Gli sprint duravano una settimana, da giovedì a giovedì. All'inizio sceglievamo i compiti, alla fine guardavamo insieme il risultato e cosa migliorare. Il punto della situazione stava su una board Kanban di GitHub.
>
> Rispetto al piano ci sono state delle differenze: alcuni diagrammi e documenti sono arrivati più tardi e qualche incontro è saltato. Le abbiamo scritte tutte nel documento sulla gestione del progetto.

### Slide 7. Requisiti (Matteo, 1:45)

**Da far capire:** i requisiti arrivano dal committente e hanno una priorità.

> I requisiti li abbiamo raccolti con un'intervista al committente, l'8 ottobre. È durata circa tre quarti d'ora e l'abbiamo registrata, così abbiamo potuto riascoltarla. Il 12 novembre abbiamo rivisto le risposte con il committente, per essere sicuri di aver capito bene.
>
> Da lì abbiamo scritto la specifica, ispirata allo standard IEEE 830. I requisiti sono 108 e ognuno ha un codice, che ritroviamo nel design e nei test: così per ogni requisito si sa come è stato realizzato e come si verifica.
>
> Per le priorità abbiamo usato MoSCoW: 86 sono Must, 6 Should, 5 Could e 11 Won't. I Won't sono le cose che abbiamo deciso di lasciare fuori dalla prima versione. Scriverle è stato utile, perché ha chiarito subito cosa il committente non doveva aspettarsi.
>
> Un esempio di regola nata dall'intervista: un'attività non si cancella mai, si può solo annullare, e bisogna scrivere il motivo.
>
> Nella figura vedete i dieci casi d'uso. L'attore è uno solo, l'utente, perché la prima versione è per una persona. I principali sono gestire i contatti, gestire le attività con il loro stato e consultare l'agenda.

### Slide 8. Architettura (Matteo, 1:30)

**Da far capire:** gli strati sono separati davvero, e lo controlla il compilatore.

> L'architettura è a strati: in alto l'interfaccia, in mezzo la logica, in basso i dati.
>
> La regola è che ogni strato usa quello sotto solo tramite interfacce. L'interfaccia grafica conosce solo il modulo api, che contiene i servizi e i dati condivisi. La logica sta nel core e non dipende né da Vaadin né dal database: il core dice di cosa ha bisogno, con delle interfacce, e il modulo della persistenza le realizza.
>
> Ogni strato è un modulo Maven. Quindi se una schermata provasse a usare direttamente il database, il progetto non compilerebbe: la regola non dipende dalla nostra attenzione.
>
> I vantaggi sono due. Possiamo provare il core senza interfaccia e senza database, e in futuro si può aggiungere la versione per cellulare senza riscrivere la logica.
>
> Nella figura c'è il diagramma dei componenti, con le interfacce offerte e richieste da ogni parte.

### Slide 9. Design pattern (Matteo, 2:15)

**Da far capire:** ogni pattern risolve un problema nostro. Le classi sono segnate nella sezione 4.

> Abbiamo usato quattro pattern principali.
>
> Il primo è Observer. Quando un'attività cambia, bisogna scriverlo nel registro delle modifiche. Il servizio delle attività però non conosce il registro: avvisa solo chi si è iscritto. Il registro è uno degli osservatori, e domani se ne può aggiungere un altro, per esempio per una notifica, senza toccare il servizio. Il salvataggio e la voce del registro stanno nella stessa transazione, quindi o si salvano tutti e due o nessuno.
>
> Il secondo è Facade. L'interfaccia grafica vede solo tre servizi: contatti, attività e agenda. Quando si preme Salva la schermata chiama un solo metodo. Dietro ci sono i controlli, la transazione e il salvataggio, ma la schermata non lo sa.
>
> Il terzo è Immutable. Contatti e attività sono record di Java: dopo la creazione non cambiano più. Per modificare un'attività se ne crea una nuova con i valori aggiornati. Così nessuna schermata può cambiare i dati saltando i controlli.
>
> Il quarto è Factory. Una sola classe crea gli oggetti che parlano con il database e li restituisce come interfacce. Se un giorno cambiasse il database, si interverrebbe solo in quel modulo.
>
> Abbiamo controllato il risultato con STAN: non ci sono segnalazioni rosse né dipendenze circolari tra i package. Restano undici segnalazioni gialle, che abbiamo guardato e scelto di lasciare, perché dividere altre classi non avrebbe reso il codice più chiaro.

### Slide 10. Modellazione (Michele, 1:15)

**Da far capire:** ogni diagramma è servito a qualcosa.

> Abbiamo usato otto tipi di diagrammi UML. I casi d'uso vengono dai requisiti. Sequenza, comunicazione, attività e stati spiegano il comportamento. Classi, package e componenti descrivono la struttura.
>
> Ne facciamo vedere due. A sinistra c'è la macchina a stati di un'attività. Nasce "da fare" e può diventare parziale, completata o annullata. Da parziale può essere completata o annullata. Quando è completata o annullata lo stato non cambia più. Nel codice ci sono esattamente queste regole.
>
> A destra c'è il diagramma dei package: le frecce dicono chi usa chi e non formano mai un ciclo. L'abbiamo confrontato con le dipendenze calcolate da STAN sul codice.
>
> I diagrammi delle classi sono sei e su una slide non si leggerebbero, ma li abbiamo qui se volete vederli. Quando il codice è cambiato li abbiamo aggiornati.

### Slide 11. Implementazione (Michele, 1:05)

**Da far capire:** cosa c'è e cosa abbiamo lasciato fuori.

> Il codice è diviso in cinque moduli Maven: api, core, persistence, l'interfaccia Vaadin e app, che mette insieme gli altri e avvia tutto con Spring Boot. I dati stanno in un file SQLite e li leggiamo con jOOQ, che controlla le query quando si compila.
>
> Abbiamo realizzato la gestione dei contatti, le attività con i loro stati, lo storico, l'agenda e il registro delle modifiche.
>
> Non abbiamo fatto due cose. La notifica di fine giornata era opzionale, quindi abbiamo dato la precedenza al resto. L'uso dal cellulare era previsto fin dall'inizio per una versione futura, e Vaadin ci lascia la strada aperta.
>
> Per il committente c'è un installer per Windows, che contiene già Java.

### Slide 12. Testing (Michele, 1:00)

**Da far capire:** cosa è automatico, cosa si prova a mano e perché.

> I test automatici sono fatti con JUnit 6: sono 378 test, tutti superati, e provano la logica, il salvataggio nel database e anche le schermate, senza aprire il browser. Partono da soli a ogni pull request.
>
> Sul codice scritto a mano coprono il 97,4 per cento delle istruzioni e l'88,6 per cento dei rami. Il modulo più basso è quello di avvio: contiene l'apertura del browser e la chiusura del programma, che sono difficili da provare in automatico. Le abbiamo provate a mano.
>
> A mano abbiamo provato anche l'uso vero dell'applicazione, per esempio quanto è chiara una schermata e il layout su finestra stretta. Ogni requisito ha il suo modo di verifica, allineato tra specifica e documento di testing.

**[DA COMPLETARE]** Aggiornare la Slide 12 nel PDF `MPlan-presentazione.pdf` con i dati definitivi del Documento 5 (`378 test, 0 fallimenti; 97,4% istruzioni, 88,6% rami`).

### Slide 13. Manutenzione (Matteo, 1:20)

**Da far capire:** un caso vero, con il prima e il dopo.

> Dopo la prima consegna abbiamo analizzato il codice con STAN. C'era una sola segnalazione rossa, sulla schermata per creare e modificare un'attività. Era una classe troppo grande: gestiva sia la pagina sia tutti i campi da compilare.
>
> Abbiamo spostato i campi e i loro controlli in una classe nuova. La schermata adesso segue solo il flusso della pagina. Le righe sono passate da 363 a 203 e i campi da 23 a 15, e la segnalazione rossa è sparita.
>
> È un refactoring: il programma fa le stesse cose di prima. Per esserne sicuri abbiamo rilanciato i test che c'erano già, senza modificarli, e sono passati tutti.
>
> Alla fine abbiamo aggiornato anche i diagrammi delle classi, perché chi lavorerà sul programma deve potersi fidare dei documenti. Dal punto di vista della teoria è manutenzione preventiva. Abbiamo fatto anche manutenzione perfettiva, per esempio aggiungendo le viste a settimana e a mese nell'agenda. Ora Michele vi fa vedere l'applicazione.

### Slide 14. Demo (Michele, 3:10)

**Da far capire:** il giro completo, da un cliente nuovo al lavoro finito.

Michele parla, Matteo può usare il mouse.

| Passo | Cosa fare | Cosa dire | Tempo |
|---|---|---|---|
| 1. Contatto | Dalla rubrica **Nuovo contatto**. Scrivere nome, cognome, indirizzo e telefono, scegliere il tipo **Privato**, poi **Salva** | "Questa è la rubrica, la schermata iniziale. Solo il nome è obbligatorio" | 0:50 |
| 2. Attività | Aprire il contatto dalla rubrica, poi **Nuova attività**. Premere **Salva** senza titolo per mostrare l'errore, scrivere il titolo, lasciare la data di oggi che è già inserita, poi **Salva** | "Se manca qualcosa il programma lo dice accanto al campo. L'attività nasce da fare" | 1:00 |
| 3. Stato | Aprire l'attività dallo storico, **Segna completata**, far notare che è ancora da salvare, poi **Salva** | "Lo stato cambia solo quando si salva, così un clic sbagliato non fa danni" | 0:40 |
| 4. Agenda | Aprire **Agenda** dal menu, mostrare il giorno di oggi e passare alla settimana | "Il lavoro di oggi è qui, con il suo stato. Con questo abbiamo finito, grazie" | 0:40 |

**Prima dell'orale:**

- Usare un database di prova, non quello vero del committente. L'opzione da aggiungere all'avvio è `--mplan.database=C:/percorso/prova.db`.
- Inserire prima qualche contatto e qualche attività, così l'agenda non è vuota.
- Avviare MPlan prima di entrare e lasciarlo aperto. L'indirizzo è `http://127.0.0.1:8642`.
- Tenere aperto anche Eclipse, nel caso il prof chieda i test. Per lanciarli da riga di comando: `mvn test` dalla cartella `code/`.

**Se qualcosa non parte:** avere pronte quattro schermate salvate, una per passo, e raccontare la demo su quelle. Non perdere più di 30 secondi a sistemare.

## 4. I pattern nei diagrammi delle classi

Nelle immagini ogni pattern ha un colore: **rosso** Observer, **blu** Facade, **verde** Immutable, **viola** Factory, **arancione** Adapter.

### 4.1 Observer

**In una frase:** il servizio avvisa chi è interessato, senza sapere chi è.

![Observer nel modulo core](immagini/pattern-observer.jpg)

| Ruolo nel pattern | Classe | Modulo |
|---|---|---|
| Soggetto | `OsservabileAttivita` (classe astratta) | core |
| Soggetto concreto | `AttivitaServiceImpl` | core |
| Osservatore | `OsservatoreAttivita` (interfaccia) | core |
| Osservatore concreto | `RegistroModifiche` | core |

- **Come funziona:** dopo il salvataggio di una modifica, di un cambio di stato o di un annullamento, il servizio chiama `notificaModifica`, `notificaCambioStato` o `notificaAnnullamento`. Alla creazione non avvisa nessuno.
- **Dove si collegano:** in `ConfigurazioneMPlan`, con `aggiungiOsservatore`.
- **Differenza dal libro:** al posto di un solo `update` c'è un metodo per ogni evento, quindi l'osservatore sa subito cosa è successo.

### 4.2 Facade

**In una frase:** tre interfacce semplici davanti a tutta la logica.

![Facade nel modulo api](immagini/pattern-facade.jpg)

| Ruolo nel pattern | Classe | Modulo |
|---|---|---|
| Facade | `ContattoService`, `AttivitaService`, `AgendaService` | api |
| Chi la realizza | `ContattoServiceImpl`, `AttivitaServiceImpl`, `AgendaServiceImpl` | core |
| Cosa nasconde | validatori, regole di stato, transazioni, repository, osservatori | core |
| Chi la usa | le schermate | ui-vaadin |

- **Un altro esempio:** nell'interfaccia grafica `Navigatore` nasconde gli indirizzi delle pagine e il modo di tornare indietro.

### 4.3 Immutable

**In una frase:** dopo la creazione i dati non cambiano, se ne crea una copia nuova.

![Immutable nel modulo api](immagini/pattern-immutable.jpg)

| Ruolo nel pattern | Classe | Modulo |
|---|---|---|
| Immutable | `Contatto`, `Attivita`, `VoceAgenda`, `ErroreValidazione` | api |
| Immutable | `VoceRegistro` | core |

- **Come si ottiene:** sono record di Java, quindi i campi si assegnano solo nel costruttore. La lista dei telefoni è copiata con `List.copyOf`, così non si può cambiare nemmeno dall'esterno.
- **Come si modifica un'attività:** il servizio crea un nuovo record, per esempio con `copiaConStato`, e salva quello.
- **Cosa non lo è:** `DatiContatto` e `DatiAttivita` si possono modificare, perché contengono quello che l'utente sta scrivendo nel form.

### 4.4 Factory

**In una frase:** una sola classe crea gli oggetti che parlano con il database.

![Factory nel modulo persistence](immagini/pattern-factory.jpg)

| Ruolo nel pattern | Classe | Modulo |
|---|---|---|
| Factory | `PersistenzaFactory` | persistence |
| Oggetti creati | `JooqContattoRepository`, `JooqAttivitaRepository`, `JooqRegistroRepository`, `GestoreTransazioniJooq` | persistence |
| Tipi restituiti | `ContattoRepository`, `AttivitaRepository`, `RegistroRepository`, `GestoreTransazioni` | core |
| Chi la usa | `ConfigurazioneMPlan` | app |

- **Differenza dal libro:** la factory non ha un'interfaccia, perché la persistenza è una sola, e crea quattro oggetti diversi. Per questo è vicina all'Abstract Factory.
- **In arancione, Adapter:** gli stessi oggetti `Jooq…` adattano jOOQ alle interfacce del core. Il prof può farlo notare, quindi è meglio saperlo.

### 4.5 I diagrammi interi

Servono se il prof vuole vedere dove si trova un pattern rispetto al resto. Si aprono ingranditi con un clic.

**Modulo api** (Facade e Immutable)

![Diagramma delle classi del modulo api con i pattern](immagini/class-api.jpg)

**Modulo core** (Observer, Facade e Immutable)

![Diagramma delle classi del modulo core con i pattern](immagini/class-core.jpg)

**Modulo persistence** (Factory e Adapter)

![Diagramma delle classi del modulo persistence con i pattern](immagini/class-persistence.jpg)

I diagrammi di app e delle due parti dell'interfaccia sono in `docs/uml/export/`.

## 5. Domande probabili

| Domanda | Risposta breve |
|---|---|
| Perché non avete usato Singleton? | Servizi e repository esistono in una sola copia, ma ci pensa Spring. Così nei test possiamo creare copie nostre, cosa difficile con un `getInstance` statico |
| Un contatto può essere un privato o un'azienda: perché non Player-Role? | Cambiano solo i dati fiscali e qualche controllo, e un contatto non ha mai due ruoli insieme. Due classi in più avrebbero complicato il codice senza un vantaggio |
| Usate Delegation? | Sì. Per esempio `ContattoServiceImpl` affida i controlli a un `Validatore`, e i form affidano i loro campi a classi separate |
| Avete antipattern? | Ci sono piccoli difetti: per esempio il nome completo del contatto si calcola in due punti. Li conosciamo e li abbiamo lasciati, perché non causano errori |
| Fateci un esempio di complessità ciclomatica | `problemaDelMotivo`, che controlla il motivo di un annullamento: ha due `if`, quindi vale 3. Con archi e nodi: 7 - 6 + 2 = 3. I casi da provare sono tre: motivo mancante, troppo lungo, valido |
| Perché il modulo app è meno coperto dai test? | Contiene l'avvio, l'apertura del browser e la chiusura del programma. Sono parti difficili da provare con JUnit, quindi le abbiamo provate a mano |
| Avete seguito davvero MDA? | Solo in parte: il codice è stato generato una volta sola dal diagramma delle classi, poi è stato completato a mano |
| La review l'avete fatta sempre? | Quasi sempre. Per alcune modifiche piccole ci siamo accordati a voce, e lo abbiamo scritto nel documento |
| Perché SQLite? | L'applicazione gira su un solo PC con un solo utente. Non serve un server, i dati stanno in un file |
| Con Swing avevate già scritto qualcosa? | No, era solo la scelta iniziale. Abbiamo cambiato prima di scrivere le schermate |
| Che cos'è la scritta grigia dietro i diagrammi? | La mette StarUML quando non è registrato. Non fa parte dei diagrammi |
| Cosa fareste dopo? | L'uso dal cellulare e la notifica di fine giornata |

**Chi ha fatto cosa:**

| Persona | Documenti e diagrammi | Codice |
|---|---|---|
| Matteo | Requisiti, gestione del progetto, manutenzione e parte del design. Diagrammi di stati, sequenza, attività e package | api, core e app con i loro test, refactoring di `FormAttivitaView` |
| Michele | Project Plan, testing e parte del design. Diagrammi dei casi d'uso, di comunicazione e dei componenti | persistence e interfaccia grafica con i loro test, installer |

## 6. Da completare prima dell'orale

- **[DA COMPLETARE]** Slide 5: statistiche finali di GitHub.
- **[DA COMPLETARE]** Slide 12 nel PDF `MPlan-presentazione.pdf`: riportare i numeri finali del Documento 5 (`378 test`, `97,4%` istruzioni, `88,6%` rami).
- Provare tutto con il cronometro almeno due volte, demo compresa.
- Preparare il database di prova e le quattro schermate di riserva.
