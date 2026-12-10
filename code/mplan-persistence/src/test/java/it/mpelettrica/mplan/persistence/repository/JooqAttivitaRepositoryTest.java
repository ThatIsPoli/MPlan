package it.mpelettrica.mplan.persistence.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import it.mpelettrica.mplan.api.Attivita;
import it.mpelettrica.mplan.api.Contatto;
import it.mpelettrica.mplan.api.PersistenzaException;
import it.mpelettrica.mplan.api.StatoAttivita;
import it.mpelettrica.mplan.core.repository.AttivitaRepository;
import it.mpelettrica.mplan.core.repository.ContattoRepository;
import it.mpelettrica.mplan.core.repository.GestoreTransazioni;
import it.mpelettrica.mplan.persistence.PersistenzaFactory;

/**
 * Test di integrazione bottom-up per {@link JooqAttivitaRepository}, inclusi vincoli SQL,
 * analisi ai limiti ON-OFF di {@code perPeriodo} e verifica di efficienza su 5.000 attività (Q5).
 */
class JooqAttivitaRepositoryTest {

    private GestoreTransazioni transazioni;
    private ContattoRepository contattoRepo;
    private AttivitaRepository attivitaRepo;
    private UUID idContatto1;
    private UUID idContatto2;

    @BeforeEach
    void prepara() {
        PersistenzaFactory factory = new PersistenzaFactory("jdbc:sqlite::memory:");
        factory.inizializzaSchema();
        transazioni = factory.creaGestoreTransazioni();
        contattoRepo = factory.creaContattoRepository();
        attivitaRepo = factory.creaAttivitaRepository();

        idContatto1 = UUID.randomUUID();
        idContatto2 = UUID.randomUUID();
        contattoRepo.aggiungi(new Contatto(idContatto1, "Cliente Uno", null, null, List.of(), null, null, null));
        contattoRepo.aggiungi(new Contatto(idContatto2, "Cliente Due", null, null, List.of(), null, null, null));
    }

    @Test
    void trovaSuDbVuotoRestituisceEmptyEAggiungiRispettaCampiEStati() {
        assertTrue(attivitaRepo.trova(UUID.randomUUID()).isEmpty());
        assertTrue(attivitaRepo.perContatto(idContatto1).isEmpty());

        Attivita completa = new Attivita(
                UUID.randomUUID(),
                idContatto1,
                "Installazione prese",
                LocalDate.of(2026, 12, 10),
                LocalTime.of(8, 30),
                "Soggiorno e cucina",
                "10 prese Bticino",
                StatoAttivita.DA_FARE,
                null);
        Attivita annullata = new Attivita(
                UUID.randomUUID(),
                idContatto1,
                "Sostituzione citofono",
                LocalDate.of(2026, 12, 11),
                null,
                null,
                null,
                StatoAttivita.ANNULLATA,
                "Lavoro rimandato dal cliente");

        attivitaRepo.aggiungi(completa);
        attivitaRepo.aggiungi(annullata);

        assertEquals(completa, attivitaRepo.trova(completa.id()).orElseThrow());
        assertEquals(annullata, attivitaRepo.trova(annullata.id()).orElseThrow());
        assertEquals(2, attivitaRepo.perContatto(idContatto1).size());
        assertTrue(attivitaRepo.perContatto(idContatto2).isEmpty());
    }

    @Test
    void aggiungiRispettaVincoliForeignKeyPrimaryKeyECheckAnnullamento() {
        Attivita contattoInesistente = new Attivita(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Orfana",
                LocalDate.of(2026, 12, 10),
                null,
                null,
                null,
                StatoAttivita.DA_FARE,
                null);
        assertThrows(PersistenzaException.class, () -> attivitaRepo.aggiungi(contattoInesistente));

        Attivita annullataSenzaMotivo = new Attivita(
                UUID.randomUUID(),
                idContatto1,
                "Senza motivo",
                LocalDate.of(2026, 12, 10),
                null,
                null,
                null,
                StatoAttivita.ANNULLATA,
                null);
        assertThrows(PersistenzaException.class, () -> attivitaRepo.aggiungi(annullataSenzaMotivo));

        Attivita annullataMotivoVuoto = new Attivita(
                UUID.randomUUID(),
                idContatto1,
                "Motivo solo spazi",
                LocalDate.of(2026, 12, 10),
                null,
                null,
                null,
                StatoAttivita.ANNULLATA,
                "   ");
        assertThrows(PersistenzaException.class, () -> attivitaRepo.aggiungi(annullataMotivoVuoto));

        UUID id = UUID.randomUUID();
        Attivita valida = nuovaAttivita(id, idContatto1, "Prima", LocalDate.of(2026, 12, 10));
        attivitaRepo.aggiungi(valida);
        assertThrows(PersistenzaException.class, () -> attivitaRepo.aggiungi(valida));
    }

    @Test
    void aggiornaModificaCampiELanciaEccezioniSuIdInesistenteOVincoliViolati() {
        UUID id = UUID.randomUUID();
        Attivita iniziale = nuovaAttivita(id, idContatto1, "Titolo iniziale", LocalDate.of(2026, 12, 10));
        attivitaRepo.aggiungi(iniziale);

        Attivita modificata = new Attivita(
                id,
                idContatto1,
                "Titolo aggiornato",
                LocalDate.of(2026, 12, 15),
                LocalTime.of(16, 45),
                "Nuova descrizione",
                "Nuove note",
                StatoAttivita.ANNULLATA,
                "Annullata per maltempo");
        attivitaRepo.aggiorna(modificata);
        assertEquals(modificata, attivitaRepo.trova(id).orElseThrow());

        Attivita senzaMotivo = new Attivita(
                id,
                idContatto1,
                "Titolo",
                LocalDate.of(2026, 12, 15),
                null,
                null,
                null,
                StatoAttivita.ANNULLATA,
                "");
        assertThrows(PersistenzaException.class, () -> attivitaRepo.aggiorna(senzaMotivo));

        Attivita inesistente = nuovaAttivita(UUID.randomUUID(), idContatto1, "Assente", LocalDate.of(2026, 12, 10));
        assertThrows(IllegalArgumentException.class, () -> attivitaRepo.aggiorna(inesistente));
    }

    @Test
    void perPeriodoRispettaConfiniOnOffGiornoSingoloEIntervalloInvertito() {
        LocalDate da = LocalDate.of(2026, 12, 10);
        LocalDate a = LocalDate.of(2026, 12, 16);

        Attivita primaOff = nuovaAttivita(UUID.randomUUID(), idContatto1, "OFF prima", da.minusDays(1));
        Attivita inizioOn = nuovaAttivita(UUID.randomUUID(), idContatto1, "ON inizio", da);
        Attivita interna = nuovaAttivita(UUID.randomUUID(), idContatto2, "Interna", da.plusDays(3));
        Attivita fineOn = nuovaAttivita(UUID.randomUUID(), idContatto1, "ON fine", a);
        Attivita dopoOff = nuovaAttivita(UUID.randomUUID(), idContatto2, "OFF dopo", a.plusDays(1));

        for (Attivita att : List.of(primaOff, inizioOn, interna, fineOn, dopoOff)) {
            attivitaRepo.aggiungi(att);
        }

        List<Attivita> nelPeriodo = attivitaRepo.perPeriodo(da, a);
        assertEquals(3, nelPeriodo.size());
        assertTrue(nelPeriodo.containsAll(List.of(inizioOn, interna, fineOn)));

        List<Attivita> giornoSingolo = attivitaRepo.perPeriodo(da, da);
        assertEquals(List.of(inizioOn), giornoSingolo);

        assertTrue(attivitaRepo.perPeriodo(a, da).isEmpty());
        assertTrue(attivitaRepo.perPeriodo(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 31)).isEmpty());
    }

    @Test
    void querySu5000AttivitaRispettaSogliaDiEfficienzaInferioreA2Secondi() {
        LocalDate base = LocalDate.of(2026, 1, 1);
        transazioni.inTransazione(() -> {
            for (int i = 0; i < 5_000; i++) {
                attivitaRepo.aggiungi(nuovaAttivita(
                        UUID.randomUUID(),
                        idContatto1,
                        "Attività " + i,
                        base.plusDays(i % 365)));
            }
        });

        long inizioMs = System.nanoTime();
        List<Attivita> storico = attivitaRepo.perContatto(idContatto1);
        List<Attivita> periodo = attivitaRepo.perPeriodo(base, base.plusDays(30));
        long durataMs = (System.nanoTime() - inizioMs) / 1_000_000L;

        assertEquals(5_000, storico.size());
        assertFalse(periodo.isEmpty());
        assertTrue(durataMs < 2_000L, "Lettura di 5.000 attività troppo lenta: " + durataMs + " ms");
    }

    @Test
    void repositoryNonEsponeMetodiDiEliminazioneFisica() {
        boolean haMetodiEliminazione = Arrays.stream(JooqAttivitaRepository.class.getMethods())
                .map(m -> m.getName().toLowerCase())
                .anyMatch(nome -> nome.contains("elimina") || nome.contains("cancella") || nome.contains("delete")
                        || nome.contains("rimuovi"));
        assertFalse(haMetodiEliminazione);
    }

    private static Attivita nuovaAttivita(UUID id, UUID idContatto, String titolo, LocalDate data) {
        return new Attivita(id, idContatto, titolo, data, null, null, null, StatoAttivita.DA_FARE, null);
    }
}
