package it.mpelettrica.mplan.core.servizi;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.mpelettrica.mplan.api.Attivita;
import it.mpelettrica.mplan.api.Contatto;
import it.mpelettrica.mplan.api.StatoAttivita;
import it.mpelettrica.mplan.api.VoceAgenda;
import it.mpelettrica.mplan.core.supporto.AttivitaRepositoryInMemoria;
import it.mpelettrica.mplan.core.supporto.ContattoRepositoryInMemoria;
import it.mpelettrica.mplan.core.supporto.Orologi;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("AgendaServiceImpl (FUN.10)")
class AgendaServiceImplTest {

    private static final LocalDate LUNEDI = LocalDate.of(2026, 12, 7);
    private static final LocalDate MARTEDI = LUNEDI.plusDays(1);
    private static final LocalDate DOMENICA = LUNEDI.plusDays(6);

    private final AttivitaRepositoryInMemoria attivita = new AttivitaRepositoryInMemoria();
    private final ContattoRepositoryInMemoria contatti = new ContattoRepositoryInMemoria();
    private final AgendaServiceImpl agenda = new AgendaServiceImpl(attivita, contatti, Orologi.FISSO);

    private Contatto rossi;
    private Contatto cantiere;

    /** Prima di ogni test salva due contatti: uno con il cognome e uno senza. */
    @BeforeEach
    void preparaContatti() {
        rossi = new Contatto(UUID.randomUUID(), "Mario", "Rossi", null, List.of(), null, null, null);
        cantiere = new Contatto(UUID.randomUUID(), "Cantiere Via Verdi", null, null, List.of(), null, null, null);
        contatti.metti(rossi);
        contatti.metti(cantiere);
    }

    /**
     * Salva un'attività da fare del contatto, nel giorno e all'ora indicati.
     *
     * @param contatto contatto dell'attività
     * @param data giorno dell'attività
     * @param ora ora dell'attività, anche {@code null}
     * @return l'attività salvata
     */
    private Attivita metti(Contatto contatto, LocalDate data, LocalTime ora) {
        Attivita a = new Attivita(UUID.randomUUID(), contatto.id(), "Lavoro", data, ora, null, null,
                StatoAttivita.DA_FARE, null);
        attivita.metti(a);
        return a;
    }

    /**
     * Controlla che vengano restituite le attività di tutti i contatti in ordine di data e orario.
     * Stream: {@code VoceAgenda::attivita} prende l'attività da ogni voce.
     */
    @Test
    @DisplayName("restituisce le attività di tutti i contatti in ordine di data e orario")
    void ordineDelPeriodo() {
        Attivita martediAlle10 = metti(rossi, MARTEDI, LocalTime.of(10, 0));
        Attivita lunediAlle15 = metti(cantiere, LUNEDI, LocalTime.of(15, 0));
        Attivita martediSenzaOra = metti(cantiere, MARTEDI, null);
        Attivita lunediAlle8 = metti(rossi, LUNEDI, LocalTime.of(8, 0));

        List<Attivita> ordinate = agenda.attivitaDelPeriodo(LUNEDI, DOMENICA).stream()
                .map(VoceAgenda::attivita).toList();

        assertEquals(List.of(lunediAlle8, lunediAlle15, martediSenzaOra, martediAlle10), ordinate);
    }

    /**
     * Controlla che gli estremi del periodo siano compresi e i giorni fuori esclusi. Stream: prende
     * l'attività da ogni voce.
     */
    @Test
    @DisplayName("comprende gli estremi del periodo ed esclude i giorni fuori")
    void estremiCompresi() {
        Attivita primo = metti(rossi, LUNEDI, null);
        Attivita ultimo = metti(rossi, DOMENICA, null);
        metti(rossi, LUNEDI.minusDays(1), null);
        metti(rossi, DOMENICA.plusDays(1), null);

        assertEquals(List.of(primo, ultimo),
                agenda.attivitaDelPeriodo(LUNEDI, DOMENICA).stream().map(VoceAgenda::attivita).toList());
    }

    /** Controlla che nell'agenda compaiano anche le attività annullate. */
    @Test
    @DisplayName("mostra anche le attività annullate (FUN.12.1)")
    void comprendeAnnullate() {
        Attivita annullata = new Attivita(UUID.randomUUID(), rossi.id(), "Lavoro", LUNEDI, null, null, null,
                StatoAttivita.ANNULLATA, "Pioggia");
        attivita.metti(annullata);
        assertEquals(List.of(new VoceAgenda("Mario Rossi", annullata)), agenda.attivitaDelPeriodo(LUNEDI, LUNEDI));
    }

    /**
     * Controlla il nome associato a ogni attività: nome e cognome, o solo il nome se manca il
     * cognome. Stream: {@code VoceAgenda::nomeContatto} prende il nome da ogni voce.
     */
    @Test
    @DisplayName("associa a ogni attività nome e cognome del contatto, o solo il nome se manca il cognome")
    void nomeDelContatto() {
        Contatto cognomeVuoto = new Contatto(UUID.randomUUID(), "Luigi", "  ", null, List.of(), null, null, null);
        contatti.metti(cognomeVuoto);
        metti(rossi, LUNEDI, LocalTime.of(8, 0));
        metti(cantiere, LUNEDI, LocalTime.of(9, 0));
        metti(cognomeVuoto, LUNEDI, LocalTime.of(10, 0));
        metti(rossi, LUNEDI, LocalTime.of(11, 0));

        assertEquals(List.of("Mario Rossi", "Cantiere Via Verdi", "Luigi", "Mario Rossi"),
                agenda.attivitaDelPeriodo(LUNEDI, LUNEDI).stream().map(VoceAgenda::nomeContatto).toList());
    }

    /**
     * Controlla che un periodo senza attività dia una lista vuota e non modificabile. Lambda:
     * l'aggiunta che deve fallire.
     */
    @Test
    @DisplayName("un periodo senza attività dà una lista vuota e non modificabile")
    void periodoVuoto() {
        List<VoceAgenda> voci = agenda.attivitaDelPeriodo(LUNEDI, LUNEDI);
        assertTrue(voci.isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> voci.add(null));
    }

    /**
     * Controlla che un periodo con la data finale prima di quella iniziale venga rifiutato. Lambda:
     * la chiamata che deve fallire.
     */
    @Test
    @DisplayName("rifiuta un periodo con la data finale prima di quella iniziale")
    void rifiutaPeriodoRovesciato() {
        assertThrows(IllegalArgumentException.class, () -> agenda.attivitaDelPeriodo(MARTEDI, LUNEDI));
    }

    /**
     * Controlla che venga segnalata un'attività di un contatto che non esiste. Lambda: la chiamata
     * che deve fallire.
     */
    @Test
    @DisplayName("segnala un'attività il cui contatto non esiste")
    void contattoInesistente() {
        Contatto sconosciuto = new Contatto(UUID.randomUUID(), "X", null, null, List.of(), null, null, null);
        metti(sconosciuto, LUNEDI, null);
        assertThrows(IllegalStateException.class, () -> agenda.attivitaDelPeriodo(LUNEDI, LUNEDI));
    }

    /** Controlla che oggi sia la data dell'orologio. */
    @Test
    @DisplayName("oggi è la data dell'orologio (FUN.10.4)")
    void oggiDallOrologio() {
        assertEquals(Orologi.OGGI, agenda.oggi());
    }

    /**
     * Controlla che i parametri {@code null} vengano rifiutati. Lambda: le chiamate che devono
     * fallire.
     */
    @Test
    @DisplayName("rifiuta i parametri null")
    void rifiutaNull() {
        assertThrows(NullPointerException.class, () -> agenda.attivitaDelPeriodo(null, LUNEDI));
        assertThrows(NullPointerException.class, () -> agenda.attivitaDelPeriodo(LUNEDI, null));
        assertThrows(NullPointerException.class, () -> new AgendaServiceImpl(null, contatti, Orologi.FISSO));
        assertThrows(NullPointerException.class, () -> new AgendaServiceImpl(attivita, null, Orologi.FISSO));
        assertThrows(NullPointerException.class, () -> new AgendaServiceImpl(attivita, contatti, null));
    }
}
