package it.mpelettrica.mplan.core.servizi;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import it.mpelettrica.mplan.api.Attivita;
import it.mpelettrica.mplan.api.Contatto;
import it.mpelettrica.mplan.api.DatiAttivita;
import it.mpelettrica.mplan.api.StatoAttivita;
import it.mpelettrica.mplan.core.dominio.TipoModifica;
import it.mpelettrica.mplan.core.dominio.ValidatoreAttivita;
import it.mpelettrica.mplan.core.dominio.VoceRegistro;
import it.mpelettrica.mplan.core.supporto.AttivitaRepositoryInMemoria;
import it.mpelettrica.mplan.core.supporto.ContattoRepositoryInMemoria;
import it.mpelettrica.mplan.core.supporto.GestoreTransazioniInMemoria;
import it.mpelettrica.mplan.core.supporto.Orologi;
import it.mpelettrica.mplan.core.supporto.RegistroRepositoryInMemoria;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@DisplayName("RegistroModifiche (FUN.13, DAT.4)")
class RegistroModificheTest {

    private final RegistroRepositoryInMemoria registro = new RegistroRepositoryInMemoria();
    private final RegistroModifiche osservatore = new RegistroModifiche(registro, Orologi.FISSO);

    /**
     * Crea un'attività con lo stato e il motivo indicati.
     *
     * @param stato stato dell'attività
     * @param motivo motivo dell'annullamento, anche {@code null}
     * @return l'attività
     */
    private static Attivita attivita(StatoAttivita stato, String motivo) {
        return new Attivita(UUID.randomUUID(), UUID.randomUUID(), "Titolo", LocalDate.of(2026, 12, 10),
                null, null, null, stato, motivo);
    }

    /** Controlla che una modifica venga registrata senza motivo e con data e ora dell'orologio. */
    @Test
    @DisplayName("registra una modifica senza motivo, con data e ora dell'orologio")
    void registraModifica() {
        Attivita a = attivita(StatoAttivita.DA_FARE, null);
        osservatore.attivitaModificata(a);
        assertEquals(List.of(new VoceRegistro(Orologi.ADESSO, a.id(), TipoModifica.MODIFICA, null)),
                registro.voci());
    }

    /**
     * Controlla che un cambio di stato venga registrato con lo stato di partenza e quello di
     * arrivo.
     *
     * @param precedente stato di partenza
     * @param attuale stato di arrivo
     * @param descrizione testo atteso nella voce
     */
    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({
        "DA_FARE, PARZIALE, Stato cambiato da da fare a parziale",
        "DA_FARE, COMPLETATA, Stato cambiato da da fare a completata",
        "PARZIALE, COMPLETATA, Stato cambiato da parziale a completata",
        "PARZIALE, ANNULLATA, Stato cambiato da parziale a annullata"
    })
    @DisplayName("registra un cambio di stato descrivendo stato di partenza e di arrivo")
    void registraCambioStato(StatoAttivita precedente, StatoAttivita attuale, String descrizione) {
        Attivita a = attivita(attuale, null);
        osservatore.statoCambiato(a, precedente);
        assertEquals(List.of(new VoceRegistro(Orologi.ADESSO, a.id(), TipoModifica.CAMBIO_STATO, descrizione)),
                registro.voci());
    }

    /** Controlla che un annullamento venga registrato con il suo motivo. */
    @Test
    @DisplayName("registra un annullamento con il suo motivo")
    void registraAnnullamento() {
        Attivita a = attivita(StatoAttivita.ANNULLATA, "Cliente assente");
        osservatore.attivitaAnnullata(a, "Cliente assente");
        assertEquals(List.of(new VoceRegistro(Orologi.ADESSO, a.id(), TipoModifica.ANNULLAMENTO,
                "Cliente assente")), registro.voci());
    }

    /**
     * Controlla che il costruttore rifiuti i parametri {@code null}. Lambda: le creazioni che
     * devono fallire.
     */
    @Test
    @DisplayName("rifiuta parametri null nel costruttore")
    void costruttoreRifiutaNull() {
        assertThrows(NullPointerException.class, () -> new RegistroModifiche(null, Orologi.FISSO));
        assertThrows(NullPointerException.class, () -> new RegistroModifiche(registro, null));
    }

    /**
     * Controlla, con il servizio vero, che modifiche e annullamenti finiscano nel registro e la
     * creazione no. Stream: {@code VoceRegistro::tipo} prende il tipo di ogni voce.
     */
    @Test
    @DisplayName("collegato al servizio registra modifiche e annullamenti ma non la creazione")
    void integrazioneConServizio() {
        ContattoRepositoryInMemoria contatti = new ContattoRepositoryInMemoria();
        Contatto contatto = new Contatto(UUID.randomUUID(), "Mario", null, null, List.of(), null, null, null);
        contatti.metti(contatto);
        AttivitaRepositoryInMemoria archivio = new AttivitaRepositoryInMemoria();
        AttivitaServiceImpl servizio = new AttivitaServiceImpl(archivio, contatti,
                new GestoreTransazioniInMemoria(archivio, registro), new ValidatoreAttivita(), Orologi.FISSO);
        servizio.aggiungiOsservatore(osservatore);

        DatiAttivita dati = new DatiAttivita();
        dati.setTitolo("Sopralluogo");
        Attivita creata = servizio.crea(contatto.id(), dati);
        assertEquals(List.of(), registro.voci());

        dati.setNote("Servono 3 prese");
        servizio.modifica(creata.id(), dati);
        servizio.segnaParziale(creata.id());
        servizio.annulla(creata.id(), "Lavoro sospeso");

        List<VoceRegistro> voci = registro.trovaPerAttivita(creata.id());
        assertEquals(List.of(TipoModifica.MODIFICA, TipoModifica.CAMBIO_STATO, TipoModifica.ANNULLAMENTO),
                voci.stream().map(VoceRegistro::tipo).toList());
        assertEquals("Lavoro sospeso", voci.get(2).motivo());
    }
}
