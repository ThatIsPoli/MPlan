package it.mpelettrica.mplan.core.servizi;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.mpelettrica.mplan.api.Attivita;
import it.mpelettrica.mplan.api.StatoAttivita;
import it.mpelettrica.mplan.core.supporto.OsservatoreRegistratore;
import it.mpelettrica.mplan.core.supporto.OsservatoreRegistratore.Avviso;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("OsservabileAttivita (pattern Observer)")
class OsservabileAttivitaTest {

    /**
     * Soggetto minimo: serve perché {@link OsservabileAttivita} è astratta. I metodi di notifica sono
     * {@code protected} e si possono chiamare perché il test è nello stesso package.
     */
    private static final class Soggetto extends OsservabileAttivita {
    }

    private static final Attivita ATTIVITA = new Attivita(UUID.randomUUID(), UUID.randomUUID(), "Titolo",
            LocalDate.of(2026, 12, 10), null, null, null, StatoAttivita.PARZIALE, null);

    private final Soggetto soggetto = new Soggetto();

    /** Controlla che senza osservatori le notifiche non diano errori. Lambda: le tre notifiche. */
    @Test
    @DisplayName("senza osservatori le notifiche non danno errori")
    void senzaOsservatori() {
        assertDoesNotThrow(() -> {
            soggetto.notificaModifica(ATTIVITA);
            soggetto.notificaCambioStato(ATTIVITA, StatoAttivita.DA_FARE);
            soggetto.notificaAnnullamento(ATTIVITA, "motivo");
        });
    }

    /** Controlla che ogni notifica arrivi a tutti gli osservatori con i suoi dati. */
    @Test
    @DisplayName("ogni notifica arriva a tutti gli osservatori con i suoi dati")
    void notificaTuttiGliOsservatori() {
        OsservatoreRegistratore primo = new OsservatoreRegistratore();
        OsservatoreRegistratore secondo = new OsservatoreRegistratore();
        soggetto.aggiungiOsservatore(primo);
        soggetto.aggiungiOsservatore(secondo);

        soggetto.notificaModifica(ATTIVITA);
        soggetto.notificaCambioStato(ATTIVITA, StatoAttivita.DA_FARE);
        soggetto.notificaAnnullamento(ATTIVITA, "pioggia");

        List<Avviso> attesi = List.of(
                new Avviso("modifica", ATTIVITA, null),
                new Avviso("cambioStato", ATTIVITA, StatoAttivita.DA_FARE),
                new Avviso("annullamento", ATTIVITA, "pioggia"));
        assertEquals(attesi, primo.avvisi());
        assertEquals(attesi, secondo.avvisi());
    }

    /**
     * Controlla che l'eccezione di un osservatore non venga catturata e fermi quelli dopo. Lambda:
     * la notifica che deve fallire.
     */
    @Test
    @DisplayName("l'eccezione di un osservatore non viene catturata e ferma i successivi")
    void eccezioneOsservatorePropagata() {
        OsservatoreRegistratore guasto = new OsservatoreRegistratore();
        RuntimeException errore = new IllegalStateException("guasto");
        guasto.guastaAvvisi(errore);
        OsservatoreRegistratore successivo = new OsservatoreRegistratore();
        soggetto.aggiungiOsservatore(guasto);
        soggetto.aggiungiOsservatore(successivo);

        RuntimeException lanciata = assertThrows(RuntimeException.class,
                () -> soggetto.notificaModifica(ATTIVITA));
        assertSame(errore, lanciata);
        assertTrue(successivo.avvisi().isEmpty());
    }

    /**
     * Controlla che un osservatore {@code null} venga rifiutato. Lambda: l'iscrizione che deve
     * fallire.
     */
    @Test
    @DisplayName("rifiuta un osservatore null")
    void rifiutaOsservatoreNull() {
        assertThrows(NullPointerException.class, () -> soggetto.aggiungiOsservatore(null));
    }
}
