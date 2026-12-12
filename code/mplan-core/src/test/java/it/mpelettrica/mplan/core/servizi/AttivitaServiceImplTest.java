package it.mpelettrica.mplan.core.servizi;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.mpelettrica.mplan.api.Attivita;
import it.mpelettrica.mplan.api.Contatto;
import it.mpelettrica.mplan.api.DatiAttivita;
import it.mpelettrica.mplan.api.ErroreValidazione;
import it.mpelettrica.mplan.api.PersistenzaException;
import it.mpelettrica.mplan.api.StatoAttivita;
import it.mpelettrica.mplan.api.ValidazioneException;
import it.mpelettrica.mplan.core.dominio.ValidatoreAttivita;
import it.mpelettrica.mplan.core.supporto.AttivitaRepositoryInMemoria;
import it.mpelettrica.mplan.core.supporto.ContattoRepositoryInMemoria;
import it.mpelettrica.mplan.core.supporto.GestoreTransazioniInMemoria;
import it.mpelettrica.mplan.core.supporto.Orologi;
import it.mpelettrica.mplan.core.supporto.OsservatoreRegistratore;
import it.mpelettrica.mplan.core.supporto.OsservatoreRegistratore.Avviso;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("AttivitaServiceImpl (FUN.4-FUN.9, FUN.12)")
class AttivitaServiceImplTest {

    private static final LocalDate GIORNO = LocalDate.of(2026, 12, 14);

    private final AttivitaRepositoryInMemoria attivita = new AttivitaRepositoryInMemoria();
    private final ContattoRepositoryInMemoria contatti = new ContattoRepositoryInMemoria();
    private final GestoreTransazioniInMemoria transazioni = new GestoreTransazioniInMemoria(attivita, contatti);
    private final OsservatoreRegistratore osservatore = new OsservatoreRegistratore();
    private final AttivitaServiceImpl servizio = new AttivitaServiceImpl(attivita, contatti, transazioni,
            new ValidatoreAttivita(), Orologi.FISSO);

    private Contatto contatto;

    /** Prima di ogni test salva un contatto e iscrive l'osservatore che annota gli avvisi. */
    @BeforeEach
    void prepara() {
        contatto = new Contatto(UUID.randomUUID(), "Mario", "Rossi", null, List.of(), null, null, null);
        contatti.metti(contatto);
        servizio.aggiungiOsservatore(osservatore);
    }

    /**
     * Prepara i dati di un'attività.
     *
     * @param titolo titolo
     * @param data data, anche {@code null}
     * @return i dati
     */
    private static DatiAttivita dati(String titolo, LocalDate data) {
        DatiAttivita dati = new DatiAttivita();
        dati.setTitolo(titolo);
        dati.setData(data);
        return dati;
    }

    /**
     * Salva un'attività già esistente nello stato indicato; se è annullata le dà anche un motivo.
     *
     * @param stato stato dell'attività
     * @return l'attività salvata
     */
    private Attivita esistente(StatoAttivita stato) {
        String motivo = stato == StatoAttivita.ANNULLATA ? "Pioggia" : null;
        Attivita a = new Attivita(UUID.randomUUID(), contatto.id(), "Sopralluogo", GIORNO, LocalTime.of(9, 0),
                "Descrizione", null, stato, motivo);
        attivita.metti(a);
        return a;
    }

    /**
     * Rilegge dal repository l'attività salvata.
     *
     * @param id identificativo dell'attività
     * @return l'attività com'è nel repository
     */
    private Attivita salvata(UUID id) {
        return attivita.trova(id).orElseThrow();
    }

    /**
     * Restituisce i campi con errore di un'eccezione. Stream: {@code ErroreValidazione::campo}
     * prende il campo di ogni errore.
     *
     * @param e eccezione da leggere
     * @return i nomi dei campi con errore
     */
    private static List<String> campi(ValidazioneException e) {
        return e.getErrori().stream().map(ErroreValidazione::campo).toList();
    }

    @Nested
    @DisplayName("creazione (FUN.4)")
    class Creazione {

        /** Controlla che basti il titolo: data di oggi, nessun orario, stato da fare. */
        @Test
        @DisplayName("basta il titolo: data di oggi, nessun orario, stato da fare (FUN.4.2, DAT.3)")
        void bastaIlTitolo() {
            Attivita creata = servizio.crea(contatto.id(), dati("Sopralluogo", null));

            assertEquals("Sopralluogo", creata.titolo());
            assertEquals(Orologi.OGGI, creata.data());
            assertNull(creata.ora());
            assertEquals(StatoAttivita.DA_FARE, creata.stato());
            assertNull(creata.motivoAnnullamento());
            assertEquals(contatto.id(), creata.idContatto());
            assertEquals(Optional.of(creata), attivita.trova(creata.id()));
        }

        /** Controlla che i testi vengano salvati puliti e quelli vuoti come {@code null}. */
        @Test
        @DisplayName("salva i testi puliti e quelli vuoti come assenti")
        void pulisceITesti() {
            DatiAttivita dati = dati("  Posa prese  ", GIORNO);
            dati.setOra(LocalTime.of(14, 30));
            dati.setDescrizione("   ");
            dati.setNote(" 3 prese ");

            Attivita creata = servizio.crea(contatto.id(), dati);

            assertEquals("Posa prese", creata.titolo());
            assertEquals(GIORNO, creata.data());
            assertEquals(LocalTime.of(14, 30), creata.ora());
            assertNull(creata.descrizione());
            assertEquals("3 prese", creata.note());
        }

        /** Controlla che la creazione non avvisi gli osservatori. */
        @Test
        @DisplayName("la creazione non viene notificata agli osservatori")
        void nessunaNotifica() {
            servizio.crea(contatto.id(), dati("Sopralluogo", GIORNO));
            assertTrue(osservatore.avvisi().isEmpty());
        }

        /**
         * Controlla che un titolo vuoto venga rifiutato senza aprire transazioni. Lambda: la
         * creazione che deve fallire.
         */
        @Test
        @DisplayName("rifiuta il titolo vuoto senza aprire transazioni (DAT.5)")
        void rifiutaTitoloVuoto() {
            ValidazioneException e = assertThrows(ValidazioneException.class,
                    () -> servizio.crea(contatto.id(), dati(" ", null)));
            assertEquals(List.of("titolo"), campi(e));
            assertTrue(attivita.tutte().isEmpty());
            assertEquals(0, transazioni.aperte());
        }

        /**
         * Controlla che un contatto inesistente venga rifiutato. Lambda: la creazione che deve
         * fallire.
         */
        @Test
        @DisplayName("rifiuta un contatto inesistente (DAT.2.6)")
        void rifiutaContattoInesistente() {
            assertThrows(IllegalArgumentException.class,
                    () -> servizio.crea(UUID.randomUUID(), dati("Sopralluogo", GIORNO)));
            assertTrue(attivita.tutte().isEmpty());
            assertEquals(1, transazioni.annullate());
        }

        /**
         * Controlla che un guasto del database arrivi al chiamante così com'è. Lambda: la creazione
         * che deve fallire.
         */
        @Test
        @DisplayName("un guasto del database arriva al chiamante invariato")
        void guastoDatabase() {
            PersistenzaException guasto = new PersistenzaException("disco pieno");
            attivita.guastaScritture(guasto);
            assertSame(guasto, assertThrows(PersistenzaException.class,
                    () -> servizio.crea(contatto.id(), dati("Sopralluogo", GIORNO))));
            assertTrue(attivita.tutte().isEmpty());
        }
    }

    @Nested
    @DisplayName("modifica dei dati (FUN.5)")
    class Modifica {

        /** Controlla che la modifica aggiorni i dati, lasci lo stato e avvisi gli osservatori. */
        @Test
        @DisplayName("aggiorna i dati, lascia lo stato e avvisa gli osservatori")
        void aggiornaDati() {
            Attivita a = esistente(StatoAttivita.PARZIALE);
            DatiAttivita dati = dati("Sopralluogo", GIORNO.plusDays(1));
            dati.setNote("Mancano 2 interruttori");

            Attivita modificata = servizio.modifica(a.id(), dati);

            assertEquals(GIORNO.plusDays(1), modificata.data());
            assertNull(modificata.ora());
            assertNull(modificata.descrizione());
            assertEquals("Mancano 2 interruttori", modificata.note());
            assertEquals(StatoAttivita.PARZIALE, modificata.stato());
            assertEquals(modificata, salvata(a.id()));
            assertEquals(List.of(new Avviso("modifica", modificata, null)), osservatore.avvisi());
        }

        /** Controlla che un'attività completata resti modificabile. */
        @Test
        @DisplayName("un'attività completata resta modificabile (Tabella 8.1)")
        void completataModificabile() {
            Attivita a = esistente(StatoAttivita.COMPLETATA);
            Attivita modificata = servizio.modifica(a.id(), dati("Nuovo titolo", GIORNO));
            assertEquals("Nuovo titolo", modificata.titolo());
            assertEquals(StatoAttivita.COMPLETATA, modificata.stato());
        }

        /** Controlla che, se i dati non cambiano, gli osservatori non vengano avvisati. */
        @Test
        @DisplayName("se i dati non cambiano nulla non avvisa gli osservatori (FUN.13)")
        void nessunCambiamento() {
            Attivita a = esistente(StatoAttivita.DA_FARE);
            DatiAttivita dati = dati(a.titolo(), a.data());
            dati.setOra(a.ora());
            dati.setDescrizione(a.descrizione());
            Attivita risultato = servizio.modifica(a.id(), dati);
            assertEquals(a, risultato);
            assertTrue(osservatore.avvisi().isEmpty());
        }

        /** Controlla che senza data venga usata quella di oggi. */
        @Test
        @DisplayName("senza data usa la data di oggi (DAT.2.2)")
        void senzaDataUsaOggi() {
            Attivita a = esistente(StatoAttivita.DA_FARE);
            assertEquals(Orologi.OGGI, servizio.modifica(a.id(), dati("Sopralluogo", null)).data());
        }

        /**
         * Controlla che un'attività annullata non si possa modificare. Lambda: la modifica che deve
         * fallire.
         */
        @Test
        @DisplayName("un'attività annullata non si può modificare (FUN.6.2)")
        void annullataNonModificabile() {
            Attivita a = esistente(StatoAttivita.ANNULLATA);
            assertThrows(IllegalStateException.class, () -> servizio.modifica(a.id(), dati("Altro", GIORNO)));
            assertEquals(a, salvata(a.id()));
            assertTrue(osservatore.avvisi().isEmpty());
        }

        /**
         * Controlla che un'attività inesistente venga rifiutata. Lambda: la modifica che deve
         * fallire.
         */
        @Test
        @DisplayName("rifiuta un'attività inesistente")
        void attivitaInesistente() {
            assertThrows(IllegalArgumentException.class,
                    () -> servizio.modifica(UUID.randomUUID(), dati("Sopralluogo", GIORNO)));
        }

        /**
         * Controlla che dati non validi vengano rifiutati e l'attività resti com'era. Lambda: la
         * modifica che deve fallire.
         */
        @Test
        @DisplayName("rifiuta dati non validi e lascia l'attività com'era")
        void datiNonValidi() {
            Attivita a = esistente(StatoAttivita.DA_FARE);
            DatiAttivita dati = dati("t".repeat(101), GIORNO);
            dati.setNote("n".repeat(5001));
            ValidazioneException e = assertThrows(ValidazioneException.class, () -> servizio.modifica(a.id(), dati));
            assertEquals(List.of("titolo", "note"), campi(e));
            assertEquals(a, salvata(a.id()));
        }

        /**
         * Controlla che, se un osservatore fallisce, la modifica venga annullata. Lambda: la
         * modifica che deve fallire.
         */
        @Test
        @DisplayName("se un osservatore fallisce la modifica viene annullata")
        void osservatoreGuastoAnnullaLaModifica() {
            Attivita a = esistente(StatoAttivita.DA_FARE);
            RuntimeException guasto = new PersistenzaException("registro non scrivibile");
            osservatore.guastaAvvisi(guasto);
            assertSame(guasto, assertThrows(PersistenzaException.class,
                    () -> servizio.modifica(a.id(), dati("Altro titolo", GIORNO))));
            assertEquals(a, salvata(a.id()));
            assertEquals(1, transazioni.annullate());
        }
    }

    @Nested
    @DisplayName("cambi di stato (FUN.6.1, FUN.6.3)")
    class CambiDiStato {

        /** Controlla il passaggio da da fare a parziale e l'avviso con lo stato precedente. */
        @Test
        @DisplayName("da fare passa a parziale e avvisa con lo stato precedente")
        void daFareAParziale() {
            Attivita a = esistente(StatoAttivita.DA_FARE);
            Attivita parziale = servizio.segnaParziale(a.id());
            assertEquals(StatoAttivita.PARZIALE, parziale.stato());
            assertEquals(parziale, salvata(a.id()));
            assertEquals(List.of(new Avviso("cambioStato", parziale, StatoAttivita.DA_FARE)), osservatore.avvisi());
        }

        /**
         * Controlla che da fare e parziale possano passare a completata.
         *
         * @param partenza stato di partenza
         */
        @ParameterizedTest
        @EnumSource(value = StatoAttivita.class, names = {"DA_FARE", "PARZIALE"})
        @DisplayName("da fare e parziale passano a completata")
        void versoCompletata(StatoAttivita partenza) {
            Attivita a = esistente(partenza);
            Attivita completata = servizio.segnaCompletata(a.id());
            assertEquals(StatoAttivita.COMPLETATA, completata.stato());
            assertEquals(a.titolo(), completata.titolo());
            assertEquals(List.of(new Avviso("cambioStato", completata, partenza)), osservatore.avvisi());
        }

        /**
         * Controlla che parziale non sia ammesso da parziale, completata o annullata. Lambda: il
         * cambio di stato che deve fallire.
         *
         * @param partenza stato di partenza
         */
        @ParameterizedTest
        @EnumSource(value = StatoAttivita.class, names = {"PARZIALE", "COMPLETATA", "ANNULLATA"})
        @DisplayName("parziale non è ammesso da parziale, completata o annullata")
        void parzialeNonAmmesso(StatoAttivita partenza) {
            Attivita a = esistente(partenza);
            assertThrows(IllegalStateException.class, () -> servizio.segnaParziale(a.id()));
            assertEquals(a, salvata(a.id()));
            assertTrue(osservatore.avvisi().isEmpty());
        }

        /**
         * Controlla che completata non sia ammesso da completata o annullata. Lambda: il cambio di
         * stato che deve fallire.
         *
         * @param partenza stato di partenza
         */
        @ParameterizedTest
        @EnumSource(value = StatoAttivita.class, names = {"COMPLETATA", "ANNULLATA"})
        @DisplayName("completata non è ammesso da completata o annullata")
        void completataNonAmmessa(StatoAttivita partenza) {
            Attivita a = esistente(partenza);
            assertThrows(IllegalStateException.class, () -> servizio.segnaCompletata(a.id()));
            assertEquals(a, salvata(a.id()));
        }

        /**
         * Controlla che un'attività inesistente venga rifiutata. Lambda: il cambio di stato che
         * deve fallire.
         */
        @Test
        @DisplayName("rifiuta un'attività inesistente")
        void attivitaInesistente() {
            assertThrows(IllegalArgumentException.class, () -> servizio.segnaCompletata(UUID.randomUUID()));
        }

        /**
         * Controlla che un guasto del database non produca avvisi. Lambda: il cambio di stato che
         * deve fallire.
         */
        @Test
        @DisplayName("un guasto del database non produce avvisi")
        void guastoDatabase() {
            Attivita a = esistente(StatoAttivita.DA_FARE);
            attivita.guastaScritture(new PersistenzaException("guasto"));
            assertThrows(PersistenzaException.class, () -> servizio.segnaParziale(a.id()));
            assertEquals(a, salvata(a.id()));
            assertTrue(osservatore.avvisi().isEmpty());
        }
    }

    @Nested
    @DisplayName("annullamento (FUN.12, DAT.3.1)")
    class Annullamento {

        /**
         * Controlla l'annullamento da da fare e da parziale, con il motivo salvato pulito.
         *
         * @param partenza stato di partenza
         */
        @ParameterizedTest
        @EnumSource(value = StatoAttivita.class, names = {"DA_FARE", "PARZIALE"})
        @DisplayName("annulla da fare e parziale salvando il motivo pulito")
        void annullaConMotivo(StatoAttivita partenza) {
            Attivita a = esistente(partenza);
            Attivita annullata = servizio.annulla(a.id(), "  Cliente assente  ");
            assertEquals(StatoAttivita.ANNULLATA, annullata.stato());
            assertEquals("Cliente assente", annullata.motivoAnnullamento());
            assertEquals(annullata, salvata(a.id()));
            assertEquals(List.of(new Avviso("annullamento", annullata, "Cliente assente")), osservatore.avvisi());
        }

        /** Controlla che l'attività annullata resti nello storico. */
        @Test
        @DisplayName("l'attività annullata resta nello storico (FUN.12.1)")
        void restaNelloStorico() {
            Attivita a = esistente(StatoAttivita.DA_FARE);
            Attivita annullata = servizio.annulla(a.id(), "Pioggia");
            assertEquals(List.of(annullata), servizio.storico(contatto.id()));
        }

        /**
         * Controlla che un motivo assente o vuoto venga rifiutato. Lambda: l'annullamento che deve
         * fallire.
         *
         * @param motivo motivo da provare
         */
        @ParameterizedTest
        @NullSource
        @ValueSource(strings = {"", "   "})
        @DisplayName("rifiuta il motivo assente o vuoto")
        void rifiutaMotivoVuoto(String motivo) {
            Attivita a = esistente(StatoAttivita.DA_FARE);
            ValidazioneException e = assertThrows(ValidazioneException.class, () -> servizio.annulla(a.id(), motivo));
            assertEquals(List.of(new ErroreValidazione("motivo", "Motivo: campo obbligatorio")), e.getErrori());
            assertEquals(a, salvata(a.id()));
            assertTrue(osservatore.avvisi().isEmpty());
        }

        /**
         * Controlla il limite del motivo: 1000 caratteri sì, 1001 no. Lambda: l'annullamento che
         * deve fallire.
         */
        @Test
        @DisplayName("accetta un motivo di 1000 caratteri e rifiuta quello di 1001")
        void limiteMotivo() {
            Attivita a = esistente(StatoAttivita.DA_FARE);
            ValidazioneException e = assertThrows(ValidazioneException.class,
                    () -> servizio.annulla(a.id(), "m".repeat(1001)));
            assertEquals(List.of(new ErroreValidazione("motivo", "Motivo: al massimo 1000 caratteri")),
                    e.getErrori());
            assertEquals(1000, servizio.annulla(a.id(), "m".repeat(1000)).motivoAnnullamento().length());
        }

        /**
         * Controlla che un'attività completata o già annullata non si possa annullare. Lambda:
         * l'annullamento che deve fallire.
         *
         * @param partenza stato di partenza
         */
        @ParameterizedTest
        @EnumSource(value = StatoAttivita.class, names = {"COMPLETATA", "ANNULLATA"})
        @DisplayName("un'attività completata o già annullata non si annulla")
        void nonAnnullabile(StatoAttivita partenza) {
            Attivita a = esistente(partenza);
            assertThrows(IllegalStateException.class, () -> servizio.annulla(a.id(), "Motivo"));
            assertEquals(a, salvata(a.id()));
        }

        /**
         * Controlla che un'attività inesistente venga rifiutata. Lambda: l'annullamento che deve
         * fallire.
         */
        @Test
        @DisplayName("rifiuta un'attività inesistente")
        void attivitaInesistente() {
            assertThrows(IllegalArgumentException.class, () -> servizio.annulla(UUID.randomUUID(), "Motivo"));
        }
    }

    @Nested
    @DisplayName("modifica con cambio di stato in una sola operazione")
    class ModificaConStato {

        /**
         * Controlla che nuovi dati e nuovo stato producano un avviso di modifica e uno di cambio
         * stato.
         */
        @Test
        @DisplayName("nuovi dati e nuovo stato producono un avviso di modifica e uno di cambio stato")
        void datiEStato() {
            Attivita a = esistente(StatoAttivita.DA_FARE);
            Attivita nuova = servizio.modifica(a.id(), dati("Fatto", GIORNO), StatoAttivita.COMPLETATA, null);
            assertEquals("Fatto", nuova.titolo());
            assertEquals(StatoAttivita.COMPLETATA, nuova.stato());
            assertEquals(nuova, salvata(a.id()));
            assertEquals(List.of("modifica", "cambioStato"), osservatore.tipi());
            assertEquals(StatoAttivita.DA_FARE, osservatore.avvisi().get(1).dettaglio());
        }

        /**
         * Controlla che stessi dati e passaggio ad annullata producano solo l'avviso di
         * annullamento.
         */
        @Test
        @DisplayName("stessi dati e passaggio ad annullata producono solo l'avviso di annullamento")
        void soloAnnullamento() {
            Attivita a = esistente(StatoAttivita.PARZIALE);
            DatiAttivita dati = dati(a.titolo(), a.data());
            dati.setOra(a.ora());
            dati.setDescrizione(a.descrizione());
            Attivita nuova = servizio.modifica(a.id(), dati, StatoAttivita.ANNULLATA, " Pioggia ");
            assertEquals(StatoAttivita.ANNULLATA, nuova.stato());
            assertEquals("Pioggia", nuova.motivoAnnullamento());
            assertEquals(List.of(new Avviso("annullamento", nuova, "Pioggia")), osservatore.avvisi());
        }

        /**
         * Controlla che con lo stato invariato il motivo venga ignorato e parta solo l'avviso di
         * modifica.
         */
        @Test
        @DisplayName("lo stato invariato ignora il motivo e produce solo l'avviso di modifica")
        void statoInvariato() {
            Attivita a = esistente(StatoAttivita.DA_FARE);
            Attivita nuova = servizio.modifica(a.id(), dati("Altro", GIORNO), StatoAttivita.DA_FARE, "ignorato");
            assertEquals(StatoAttivita.DA_FARE, nuova.stato());
            assertNull(nuova.motivoAnnullamento());
            assertEquals(List.of("modifica"), osservatore.tipi());
        }

        /** Controlla che senza cambiamenti non parta nessun avviso. */
        @Test
        @DisplayName("senza cambiamenti non avvisa nessuno")
        void nessunCambiamento() {
            Attivita a = esistente(StatoAttivita.COMPLETATA);
            DatiAttivita dati = dati(a.titolo(), a.data());
            dati.setOra(a.ora());
            dati.setDescrizione(a.descrizione());
            assertEquals(a, servizio.modifica(a.id(), dati, StatoAttivita.COMPLETATA, null));
            assertTrue(osservatore.avvisi().isEmpty());
        }

        /**
         * Controlla che il passaggio ad annullata senza motivo venga rifiutato e non salvi i nuovi
         * dati. Lambda: la modifica che deve fallire.
         */
        @Test
        @DisplayName("il passaggio ad annullata senza motivo è rifiutato e non salva i nuovi dati")
        void annullataSenzaMotivo() {
            Attivita a = esistente(StatoAttivita.DA_FARE);
            ValidazioneException e = assertThrows(ValidazioneException.class,
                    () -> servizio.modifica(a.id(), dati("Altro", GIORNO), StatoAttivita.ANNULLATA, " "));
            assertEquals(List.of("motivo"), campi(e));
            assertEquals(a, salvata(a.id()));
        }

        /**
         * Controlla che una transizione non ammessa venga rifiutata. Lambda: la modifica che deve
         * fallire.
         */
        @Test
        @DisplayName("una transizione non ammessa è rifiutata")
        void transizioneNonAmmessa() {
            Attivita a = esistente(StatoAttivita.COMPLETATA);
            assertThrows(IllegalStateException.class,
                    () -> servizio.modifica(a.id(), dati("Altro", GIORNO), StatoAttivita.DA_FARE, null));
            assertEquals(a, salvata(a.id()));
            assertTrue(osservatore.avvisi().isEmpty());
        }

        /**
         * Controlla che un'attività annullata venga rifiutata anche se lo stato resta annullata.
         * Lambda: la modifica che deve fallire.
         */
        @Test
        @DisplayName("un'attività annullata è rifiutata anche se lo stato resta annullata")
        void annullataBloccata() {
            Attivita a = esistente(StatoAttivita.ANNULLATA);
            assertThrows(IllegalStateException.class,
                    () -> servizio.modifica(a.id(), dati("Altro", GIORNO), StatoAttivita.ANNULLATA, "Pioggia"));
            assertEquals(a, salvata(a.id()));
        }

        /**
         * Controlla che dati non validi vengano rifiutati prima di aprire la transazione. Lambda:
         * la modifica che deve fallire.
         */
        @Test
        @DisplayName("dati non validi sono rifiutati prima di aprire la transazione")
        void datiNonValidi() {
            Attivita a = esistente(StatoAttivita.DA_FARE);
            assertThrows(ValidazioneException.class,
                    () -> servizio.modifica(a.id(), dati("", GIORNO), StatoAttivita.COMPLETATA, null));
            assertEquals(0, transazioni.aperte());
        }

        /**
         * Controlla che, se un osservatore fallisce, non vengano salvati né i dati né lo stato.
         * Lambda: la modifica che deve fallire.
         */
        @Test
        @DisplayName("se un osservatore fallisce né i dati né lo stato vengono salvati")
        void osservatoreGuasto() {
            Attivita a = esistente(StatoAttivita.DA_FARE);
            osservatore.guastaAvvisi(new IllegalStateException("guasto"));
            assertThrows(IllegalStateException.class,
                    () -> servizio.modifica(a.id(), dati("Altro", GIORNO), StatoAttivita.COMPLETATA, null));
            assertEquals(a, salvata(a.id()));
            assertEquals(1, transazioni.annullate());
        }

        /**
         * Controlla che i parametri {@code null} vengano rifiutati. Lambda: le chiamate che devono
         * fallire.
         */
        @Test
        @DisplayName("rifiuta i parametri null")
        void rifiutaNull() {
            UUID id = esistente(StatoAttivita.DA_FARE).id();
            DatiAttivita dati = dati("Altro", GIORNO);
            assertThrows(NullPointerException.class,
                    () -> servizio.modifica(null, dati, StatoAttivita.PARZIALE, null));
            assertThrows(NullPointerException.class,
                    () -> servizio.modifica(id, null, StatoAttivita.PARZIALE, null));
            assertThrows(NullPointerException.class, () -> servizio.modifica(id, dati, null, null));
        }
    }

    @Nested
    @DisplayName("storico e validazione (FUN.9)")
    class StoricoEValidazione {

        /**
         * Controlla che lo storico contenga solo le attività del contatto, dalla più vecchia alla
         * più recente. Lambda: l'aggiunta che deve fallire, perché la lista non si modifica.
         */
        @Test
        @DisplayName("lo storico contiene solo le attività del contatto, dalla più vecchia alla più recente")
        void storicoOrdinato() {
            Contatto altro = new Contatto(UUID.randomUUID(), "Luigi", null, null, List.of(), null, null, null);
            contatti.metti(altro);
            Attivita futura = new Attivita(UUID.randomUUID(), contatto.id(), "Futura", GIORNO.plusDays(10),
                    null, null, null, StatoAttivita.DA_FARE, null);
            Attivita conOra = new Attivita(UUID.randomUUID(), contatto.id(), "Con ora", GIORNO,
                    LocalTime.of(8, 0), null, null, StatoAttivita.COMPLETATA, null);
            Attivita senzaOra = new Attivita(UUID.randomUUID(), contatto.id(), "Senza ora", GIORNO,
                    null, null, null, StatoAttivita.ANNULLATA, "Pioggia");
            Attivita vecchia = new Attivita(UUID.randomUUID(), contatto.id(), "Vecchia", GIORNO.minusYears(2),
                    null, null, null, StatoAttivita.COMPLETATA, null);
            Attivita diAltri = new Attivita(UUID.randomUUID(), altro.id(), "Altro", GIORNO,
                    null, null, null, StatoAttivita.DA_FARE, null);
            for (Attivita a : List.of(futura, conOra, diAltri, senzaOra, vecchia)) {
                attivita.metti(a);
            }

            List<Attivita> storico = servizio.storico(contatto.id());

            assertEquals(List.of(vecchia, senzaOra, conOra, futura), storico);
            assertThrows(UnsupportedOperationException.class, () -> storico.add(futura));
        }

        /**
         * Controlla che {@code valida} usi la data di oggi se manca e non salvi niente. Stream:
         * {@code ErroreValidazione::campo} prende il campo di ogni errore.
         */
        @Test
        @DisplayName("valida considera la data di oggi se manca e non salva nulla")
        void validaConDataPredefinita() {
            assertTrue(servizio.valida(dati("Sopralluogo", null)).isEmpty());
            assertEquals(List.of("titolo"),
                    servizio.valida(dati(null, null)).stream().map(ErroreValidazione::campo).toList());
            assertEquals(0, transazioni.aperte());
        }

        /** Controlla che {@code valida} non modifichi i dati ricevuti. */
        @Test
        @DisplayName("valida non modifica i dati ricevuti")
        void validaNonModificaIDati() {
            DatiAttivita dati = dati("Sopralluogo", null);
            servizio.valida(dati);
            assertNull(dati.getData());
        }

        /** Controlla che {@code trova} restituisca l'attività, oppure un Optional vuoto. */
        @Test
        @DisplayName("trova restituisce l'attività o un Optional vuoto")
        void trova() {
            Attivita a = esistente(StatoAttivita.DA_FARE);
            assertEquals(Optional.of(a), servizio.trova(a.id()));
            assertEquals(Optional.empty(), servizio.trova(UUID.randomUUID()));
        }

        /**
         * Controlla che i parametri {@code null} vengano rifiutati. Lambda: le chiamate che devono
         * fallire.
         */
        @Test
        @DisplayName("rifiuta i parametri null")
        void rifiutaNull() {
            assertThrows(NullPointerException.class, () -> servizio.trova(null));
            assertThrows(NullPointerException.class, () -> servizio.storico(null));
            assertThrows(NullPointerException.class, () -> servizio.valida(null));
            assertThrows(NullPointerException.class, () -> servizio.crea(null, dati("x", GIORNO)));
            assertThrows(NullPointerException.class, () -> servizio.crea(contatto.id(), null));
            assertThrows(NullPointerException.class, () -> servizio.modifica(null, dati("x", GIORNO)));
            assertThrows(NullPointerException.class, () -> servizio.segnaParziale(null));
            assertThrows(NullPointerException.class, () -> servizio.segnaCompletata(null));
            assertThrows(NullPointerException.class, () -> servizio.annulla(null, "Motivo"));
        }

        /**
         * Controlla che il costruttore rifiuti i parametri {@code null}. Lambda: le creazioni che
         * devono fallire.
         */
        @Test
        @DisplayName("il costruttore rifiuta i parametri null")
        void costruttoreRifiutaNull() {
            ValidatoreAttivita v = new ValidatoreAttivita();
            assertThrows(NullPointerException.class,
                    () -> new AttivitaServiceImpl(null, contatti, transazioni, v, Orologi.FISSO));
            assertThrows(NullPointerException.class,
                    () -> new AttivitaServiceImpl(attivita, null, transazioni, v, Orologi.FISSO));
            assertThrows(NullPointerException.class,
                    () -> new AttivitaServiceImpl(attivita, contatti, null, v, Orologi.FISSO));
            assertThrows(NullPointerException.class,
                    () -> new AttivitaServiceImpl(attivita, contatti, transazioni, null, Orologi.FISSO));
            assertThrows(NullPointerException.class,
                    () -> new AttivitaServiceImpl(attivita, contatti, transazioni, v, null));
        }
    }
}
