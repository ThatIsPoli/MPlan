package it.mpelettrica.mplan.core.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import it.mpelettrica.mplan.api.Attivita;
import it.mpelettrica.mplan.api.StatoAttivita;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("OrdinamentoAttivita (FUN.9, FUN.9.2, FUN.10.2, FUN.10.3)")
class OrdinamentoAttivitaTest {

    private static final UUID CONTATTO = UUID.randomUUID();

    /**
     * Crea un'attività da fare con id, data e ora indicati.
     *
     * @param id identificativo scritto come testo, per decidere l'ordine tra attività pari
     * @param data data dell'attività
     * @param ora ora dell'attività, anche {@code null}
     * @return l'attività
     */
    private static Attivita attivita(String id, LocalDate data, LocalTime ora) {
        return new Attivita(UUID.fromString(id), CONTATTO, "titolo " + id, data, ora, null, null,
                StatoAttivita.DA_FARE, null);
    }

    /** Controlla l'ordine dell'agenda: data, poi senza orario prima, poi orario, poi id. */
    @Test
    @DisplayName("ordina per data, poi senza orario prima, poi per orario, poi per id")
    void ordinePerAgenda() {
        LocalDate ieri = LocalDate.of(2026, 12, 9);
        LocalDate oggi = LocalDate.of(2026, 12, 10);
        Attivita oggiAlle14 = attivita("00000000-0000-0000-0000-000000000001", oggi, LocalTime.of(14, 0));
        Attivita oggiAlle8 = attivita("00000000-0000-0000-0000-000000000002", oggi, LocalTime.of(8, 0));
        Attivita oggiSenzaOraB = attivita("00000000-0000-0000-0000-000000000004", oggi, null);
        Attivita oggiSenzaOraA = attivita("00000000-0000-0000-0000-000000000003", oggi, null);
        Attivita ieriAlle18 = attivita("00000000-0000-0000-0000-000000000005", ieri, LocalTime.of(18, 0));
        Attivita oggiAlle8Bis = attivita("00000000-0000-0000-0000-000000000006", oggi, LocalTime.of(8, 0));

        List<Attivita> lista = new ArrayList<>(
                List.of(oggiAlle14, oggiAlle8Bis, oggiAlle8, oggiSenzaOraB, ieriAlle18, oggiSenzaOraA));
        lista.sort(OrdinamentoAttivita.PER_AGENDA);

        assertEquals(List.of(ieriAlle18, oggiSenzaOraA, oggiSenzaOraB, oggiAlle8, oggiAlle8Bis, oggiAlle14),
                lista);
    }

    /** Controlla che lo storico usi lo stesso ordine dell'agenda. */
    @Test
    @DisplayName("lo storico usa lo stesso ordine dell'agenda")
    void storicoComeAgenda() {
        assertSame(OrdinamentoAttivita.PER_AGENDA, OrdinamentoAttivita.PER_STORICO);
    }
}
