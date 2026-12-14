package it.mpelettrica.mplan.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import it.mpelettrica.mplan.api.Attivita;
import it.mpelettrica.mplan.api.Contatto;
import it.mpelettrica.mplan.api.PersistenzaException;
import it.mpelettrica.mplan.api.StatoAttivita;
import it.mpelettrica.mplan.api.TipoContatto;
import it.mpelettrica.mplan.core.dominio.TipoModifica;
import it.mpelettrica.mplan.core.dominio.VoceRegistro;
import it.mpelettrica.mplan.core.repository.AttivitaRepository;
import it.mpelettrica.mplan.core.repository.ContattoRepository;
import it.mpelettrica.mplan.core.repository.RegistroRepository;

/**
 * Test di integrazione bottom-up per {@link PersistenzaFactory} e
 * {@link it.mpelettrica.mplan.persistence.infrastruttura.InizializzatoreSchema}.
 */
class PersistenzaFactoryEInizializzatoreSchemaTest {

    @Test
    void inizializzaSchemaInMemoriaCreaTabelleEFabbricaCollaboratori() {
        PersistenzaFactory factory = new PersistenzaFactory("jdbc:sqlite::memory:");
        factory.inizializzaSchema();

        assertNotNull(factory.creaGestoreTransazioni());
        ContattoRepository contatti = factory.creaContattoRepository();
        AttivitaRepository attivita = factory.creaAttivitaRepository();
        RegistroRepository registro = factory.creaRegistroRepository();

        assertTrue(contatti.tutti().isEmpty());
        // Verifica che PRAGMA foreign_keys = ON sia attivo: un'attività con contatto inesistente deve fallire.
        Attivita orfana = new Attivita(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Orfana",
                LocalDate.of(2026, 12, 10),
                null,
                null,
                null,
                StatoAttivita.DA_FARE,
                null);
        assertThrows(PersistenzaException.class, () -> attivita.aggiungi(orfana));
        assertTrue(registro.trovaPerAttivita(orfana.id()).isEmpty());
    }

    @Test
    void supportaUrlConModeMemoryEIdempotenzaSchema() {
        String url = "jdbc:sqlite:file:mplan_mem_" + UUID.randomUUID() + "?mode=memory";
        PersistenzaFactory factory = new PersistenzaFactory(url);
        factory.inizializzaSchema();

        Contatto contatto = new Contatto(
                UUID.randomUUID(),
                "Elena",
                "Verdi",
                "Via Mazzini 3",
                List.of("+39 3331234567"),
                null,
                null,
                TipoContatto.PRIVATO);
        factory.creaContattoRepository().aggiungi(contatto);

        // Seconda esecuzione dello schema: non deve fallire né cancellare dati esistenti (NFR.6 / Q6).
        factory.inizializzaSchema();

        assertEquals(List.of(contatto), factory.creaContattoRepository().tutti());
    }

    @Test
    void persistenzaSuFileSopravviveAlRiavvioDellaFactory(@TempDir Path dirTemp) {
        String url = "jdbc:sqlite:" + dirTemp.resolve("mplan-test.db");

        UUID idContatto = UUID.randomUUID();
        Contatto contatto = new Contatto(
                idContatto,
                "Impianti Srl",
                null,
                "Via Industria 8",
                List.of("+39 035 998877"),
                "12345678901",
                "12345678901",
                TipoContatto.AZIENDA);
        UUID idAttivita = UUID.randomUUID();
        Attivita att = new Attivita(
                idAttivita,
                idContatto,
                "Manutenzione cabina",
                LocalDate.of(2026, 12, 10),
                LocalTime.of(10, 15),
                "Controllo annuale",
                "Guanti isolanti",
                StatoAttivita.PARZIALE,
                null);
        VoceRegistro voce = new VoceRegistro(
                LocalDateTime.of(2026, 12, 10, 11, 0),
                idAttivita,
                TipoModifica.CAMBIO_STATO,
                null);

        PersistenzaFactory primaSessione = new PersistenzaFactory(url);
        primaSessione.inizializzaSchema();
        primaSessione.creaContattoRepository().aggiungi(contatto);
        primaSessione.creaAttivitaRepository().aggiungi(att);
        primaSessione.creaRegistroRepository().aggiungi(voce);

        // Simulazione di un riavvio completo con nuova PersistenzaFactory sullo stesso file.
        PersistenzaFactory secondaSessione = new PersistenzaFactory(url);
        secondaSessione.inizializzaSchema();

        assertEquals(contatto, secondaSessione.creaContattoRepository().trova(idContatto).orElseThrow());
        assertEquals(att, secondaSessione.creaAttivitaRepository().trova(idAttivita).orElseThrow());
        assertEquals(List.of(voce), secondaSessione.creaRegistroRepository().trovaPerAttivita(idAttivita));
        assertFalse(secondaSessione.creaContattoRepository().tutti().isEmpty());
    }

    @Test
    void urlConDirectoryInesistenteLanciaPersistenzaExceptionAllInizializzazione(@TempDir Path dirTemp) {
        String urlInesistente = "jdbc:sqlite:" + dirTemp.resolve("cartella-assente").resolve("mplan.db");
        PersistenzaFactory factory = new PersistenzaFactory(urlInesistente);

        assertThrows(PersistenzaException.class, factory::inizializzaSchema);
    }
}
