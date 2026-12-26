package it.mpelettrica.mplan.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.context.support.GenericApplicationContext;

import it.mpelettrica.mplan.api.AgendaService;
import it.mpelettrica.mplan.api.Attivita;
import it.mpelettrica.mplan.api.AttivitaService;
import it.mpelettrica.mplan.api.Contatto;
import it.mpelettrica.mplan.api.ContattoService;
import it.mpelettrica.mplan.api.DatiAttivita;
import it.mpelettrica.mplan.api.DatiContatto;
import it.mpelettrica.mplan.api.PersistenzaException;
import it.mpelettrica.mplan.api.TipoContatto;
import it.mpelettrica.mplan.core.dominio.TipoModifica;
import it.mpelettrica.mplan.core.dominio.VoceRegistro;
import it.mpelettrica.mplan.core.repository.AttivitaRepository;
import it.mpelettrica.mplan.core.repository.ContattoRepository;
import it.mpelettrica.mplan.core.repository.GestoreTransazioni;
import it.mpelettrica.mplan.core.repository.RegistroRepository;
import it.mpelettrica.mplan.persistence.PersistenzaFactory;

/**
 * Test di {@link ConfigurazioneMPlan}: i metodi {@code @Bean} vengono chiamati a mano,
 * senza contesto di Spring, con un database SQLite in una cartella temporanea (D2, Q6).
 */
@DisplayName("Configurazione di MPlan")
class ConfigurazioneMPlanTest {

    private static final LocalDate OGGI = LocalDate.of(2026, 12, 10);

    @TempDir
    Path cartella;

    private ConfigurazioneMPlan configurazione;

    private Clock clock;

    /** Prima di ogni test crea una configurazione nuova e un orologio fermo al 10 dicembre 2026. */
    @BeforeEach
    void preparaConfigurazione() {
        configurazione = new ConfigurazioneMPlan();
        ZoneId zona = ZoneId.of("Europe/Rome");
        clock = Clock.fixed(OGGI.atStartOfDay(zona).toInstant(), zona);
    }

    /** Controlla che l'orologio del programma usi il fuso orario del sistema. */
    @Test
    @DisplayName("L'orologio usa il fuso orario del sistema")
    void clockConFusoDelSistema() {
        Clock sistema = configurazione.clock();

        assertEquals(ZoneId.systemDefault(), sistema.getZone());
        assertTrue(Math.abs(sistema.millis() - Instant.now().toEpochMilli()) < 60_000);
    }

    /** Controlla che {@code persistenzaFactory} crei la cartella e il file del database. */
    @Test
    @DisplayName("Crea la cartella e il file del database")
    void persistenzaCreaCartellaEDatabase() {
        Path file = cartella.resolve("dati").resolve("annidata").resolve("mplan.db");

        PersistenzaFactory factory = configurazione.persistenzaFactory(file.toString());

        assertNotNull(factory);
        assertTrue(Files.isDirectory(file.getParent()));
        assertTrue(Files.exists(file));
    }

    /**
     * Controlla che, se la cartella del database non si può creare, arrivi una
     * {@link PersistenzaException}. Al posto della cartella c'è un file normale con lo stesso nome.
     * Lambda: la creazione della factory che deve fallire.
     *
     * @throws IOException se il file che blocca la cartella non si crea
     */
    @Test
    @DisplayName("Cartella del database non creabile")
    void cartellaNonCreabile() throws IOException {
        Path blocco = Files.createFile(cartella.resolve("blocco"));
        String percorso = blocco.resolve("mplan.db").toString();

        PersistenzaException e = assertThrows(PersistenzaException.class,
                () -> configurazione.persistenzaFactory(percorso));
        assertTrue(e.getMessage().startsWith("Impossibile creare la cartella del database"));
    }

    /** Controlla che un secondo avvio sullo stesso database trovi i dati salvati prima. */
    @Test
    @DisplayName("Il secondo avvio conserva i dati esistenti")
    void secondoAvvioConservaDati() {
        String percorso = cartella.resolve("mplan.db").toString();
        ContattoService primo = creaContattoService(configurazione.persistenzaFactory(percorso));
        Contatto creato = primo.crea(datiContatto("Mario"));

        ContattoService secondo = creaContattoService(configurazione.persistenzaFactory(percorso));

        assertEquals(List.of(creato), secondo.elenca());
    }

    /**
     * Controlla che un secondo avvio sullo stesso database ritrovi anche attività annullate con
     * motivo e relative voci nel registro delle modifiche (FUN.13, FUN.15, NFR.2).
     */
    @Test
    @DisplayName("Il secondo avvio conserva attività annullate e registro modifiche")
    void secondoAvvioConservaAttivitaERegistro() {
        String percorso = cartella.resolve("mplan.db").toString();
        PersistenzaFactory primaFactory = configurazione.persistenzaFactory(percorso);
        GestoreTransazioni primeTransazioni = configurazione.gestoreTransazioni(primaFactory);
        ContattoRepository primiContatti = configurazione.contattoRepository(primaFactory);
        AttivitaRepository primeAttivita = configurazione.attivitaRepository(primaFactory);
        RegistroRepository primoRegistro = configurazione.registroRepository(primaFactory);
        ContattoService primoContattoService = configurazione.contattoService(primiContatti, primeTransazioni);
        AttivitaService primoAttivitaService = configurazione.attivitaService(primeAttivita, primiContatti,
                primeTransazioni, primoRegistro, clock);

        Contatto contatto = primoContattoService.crea(datiContatto("Elena"));
        Attivita creata = primoAttivitaService.crea(contatto.id(), datiAttivita("Controllo impianto"));
        Attivita annullata = primoAttivitaService.annulla(creata.id(), "Cantiere fermo");

        PersistenzaFactory secondaFactory = configurazione.persistenzaFactory(percorso);
        GestoreTransazioni secondeTransazioni = configurazione.gestoreTransazioni(secondaFactory);
        ContattoRepository secondiContatti = configurazione.contattoRepository(secondaFactory);
        AttivitaRepository secondeAttivita = configurazione.attivitaRepository(secondaFactory);
        RegistroRepository secondoRegistro = configurazione.registroRepository(secondaFactory);
        AttivitaService secondoAttivitaService = configurazione.attivitaService(secondeAttivita, secondiContatti,
                secondeTransazioni, secondoRegistro, clock);

        assertEquals(List.of(annullata), secondoAttivitaService.storico(contatto.id()));
        List<VoceRegistro> voci = secondoRegistro.trovaPerAttivita(creata.id());
        assertEquals(1, voci.size());
        assertEquals(TipoModifica.ANNULLAMENTO, voci.get(0).tipo());
        assertEquals("Cantiere fermo", voci.get(0).motivo());
    }

    /**
     * Controlla che {@code RegistroModifiche} sia collegato al servizio delle attività, quindi che
     * le modifiche finiscano nel registro.
     */
    @Test
    @DisplayName("Il registro osserva il servizio delle attività")
    void registroCollegatoAlServizioAttivita() {
        PersistenzaFactory factory = configurazione.persistenzaFactory(cartella.resolve("mplan.db").toString());
        GestoreTransazioni transazioni = configurazione.gestoreTransazioni(factory);
        ContattoRepository contatti = configurazione.contattoRepository(factory);
        AttivitaRepository attivita = configurazione.attivitaRepository(factory);
        RegistroRepository registro = configurazione.registroRepository(factory);
        ContattoService contattoService = configurazione.contattoService(contatti, transazioni);
        AttivitaService attivitaService = configurazione.attivitaService(attivita, contatti, transazioni,
                registro, clock);

        Contatto contatto = contattoService.crea(datiContatto("Luigi"));
        Attivita creata = attivitaService.crea(contatto.id(), datiAttivita("Sopralluogo"));
        attivitaService.segnaCompletata(creata.id());

        List<VoceRegistro> voci = registro.trovaPerAttivita(creata.id());
        assertEquals(1, voci.size());
        assertEquals(TipoModifica.CAMBIO_STATO, voci.get(0).tipo());
        assertEquals(OGGI, voci.get(0).quando().toLocalDate());
    }

    /** Controlla che l'agenda usi l'orologio ricevuto per sapere che giorno è oggi. */
    @Test
    @DisplayName("L'agenda usa l'orologio ricevuto")
    void agendaUsaOrologio() {
        PersistenzaFactory factory = configurazione.persistenzaFactory(cartella.resolve("mplan.db").toString());

        AgendaService agenda = configurazione.agendaService(configurazione.attivitaRepository(factory),
                configurazione.contattoRepository(factory), clock);

        assertEquals(OGGI, agenda.oggi());
    }

    /**
     * Controlla che venga creato l'oggetto che chiude l'applicazione. {@code chiudi()} non si
     * chiama, perché alla fine spegne la JVM con {@code System.exit}.
     */
    @Test
    @DisplayName("Crea la chiusura dell'applicazione")
    void chiusuraApplicazioneCreata() {
        try (GenericApplicationContext contesto = new GenericApplicationContext()) {
            assertInstanceOf(ChiusuraApplicazioneImpl.class, configurazione.chiusuraApplicazione(contesto));
        }
    }

    /** Controlla che venga creato l'oggetto che apre il browser. */
    @Test
    @DisplayName("Crea l'apertura del browser")
    void aperturaBrowserCreata() {
        assertInstanceOf(AperturaBrowser.class, configurazione.aperturaBrowser(8642));
    }

    /**
     * Crea il servizio dei contatti come lo crea Spring, con repository e transazioni della
     * factory.
     *
     * @param factory factory del database di prova
     * @return il servizio dei contatti
     */
    private ContattoService creaContattoService(PersistenzaFactory factory) {
        return configurazione.contattoService(configurazione.contattoRepository(factory),
                configurazione.gestoreTransazioni(factory));
    }

    /**
     * Prepara i dati di un contatto privato.
     *
     * @param nome nome del contatto
     * @return i dati del contatto
     */
    private static DatiContatto datiContatto(String nome) {
        DatiContatto dati = new DatiContatto();
        dati.setNome(nome);
        dati.setTipo(TipoContatto.PRIVATO);
        return dati;
    }

    /**
     * Prepara i dati di un'attività di oggi.
     *
     * @param titolo titolo dell'attività
     * @return i dati dell'attività
     */
    private static DatiAttivita datiAttivita(String titolo) {
        DatiAttivita dati = new DatiAttivita();
        dati.setTitolo(titolo);
        dati.setData(OGGI);
        return dati;
    }
}
