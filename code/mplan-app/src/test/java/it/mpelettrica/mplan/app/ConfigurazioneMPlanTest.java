package it.mpelettrica.mplan.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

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

import it.mpelettrica.mplan.api.AgendaService;
import it.mpelettrica.mplan.api.Attivita;
import it.mpelettrica.mplan.api.AttivitaService;
import it.mpelettrica.mplan.api.Contatto;
import it.mpelettrica.mplan.api.ContattoService;
import it.mpelettrica.mplan.api.DatiAttivita;
import it.mpelettrica.mplan.api.DatiContatto;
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

    @BeforeEach
    void preparaConfigurazione() {
        configurazione = new ConfigurazioneMPlan();
        ZoneId zona = ZoneId.of("Europe/Rome");
        clock = Clock.fixed(OGGI.atStartOfDay(zona).toInstant(), zona);
    }

    @Test
    @DisplayName("L'orologio usa il fuso orario del sistema")
    void clockConFusoDelSistema() {
        Clock sistema = configurazione.clock();

        assertEquals(ZoneId.systemDefault(), sistema.getZone());
        assertTrue(Math.abs(sistema.millis() - Instant.now().toEpochMilli()) < 60_000);
    }

    @Test
    @DisplayName("Crea la cartella e il file del database")
    void persistenzaCreaCartellaEDatabase() {
        Path file = cartella.resolve("dati").resolve("annidata").resolve("mplan.db");

        PersistenzaFactory factory = configurazione.persistenzaFactory(file.toString());

        assertNotNull(factory);
        assertTrue(Files.isDirectory(file.getParent()));
        assertTrue(Files.exists(file));
    }

    @Test
    @DisplayName("Il secondo avvio conserva i dati esistenti")
    void secondoAvvioConservaDati() {
        String percorso = cartella.resolve("mplan.db").toString();
        ContattoService primo = creaContattoService(configurazione.persistenzaFactory(percorso));
        Contatto creato = primo.crea(datiContatto("Mario"));

        ContattoService secondo = creaContattoService(configurazione.persistenzaFactory(percorso));

        assertEquals(List.of(creato), secondo.elenca());
    }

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

    @Test
    @DisplayName("L'agenda usa l'orologio ricevuto")
    void agendaUsaOrologio() {
        PersistenzaFactory factory = configurazione.persistenzaFactory(cartella.resolve("mplan.db").toString());

        AgendaService agenda = configurazione.agendaService(configurazione.attivitaRepository(factory),
                configurazione.contattoRepository(factory), clock);

        assertEquals(OGGI, agenda.oggi());
    }

    @Test
    @DisplayName("Crea l'apertura del browser")
    void aperturaBrowserCreata() {
        assertInstanceOf(AperturaBrowser.class, configurazione.aperturaBrowser(8642));
    }

    private ContattoService creaContattoService(PersistenzaFactory factory) {
        return configurazione.contattoService(configurazione.contattoRepository(factory),
                configurazione.gestoreTransazioni(factory));
    }

    private static DatiContatto datiContatto(String nome) {
        DatiContatto dati = new DatiContatto();
        dati.setNome(nome);
        dati.setTipo(TipoContatto.PRIVATO);
        return dati;
    }

    private static DatiAttivita datiAttivita(String titolo) {
        DatiAttivita dati = new DatiAttivita();
        dati.setTitolo(titolo);
        dati.setData(OGGI);
        return dati;
    }
}
