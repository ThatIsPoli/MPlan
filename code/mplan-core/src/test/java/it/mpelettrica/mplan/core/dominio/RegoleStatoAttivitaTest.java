package it.mpelettrica.mplan.core.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.mpelettrica.mplan.api.StatoAttivita;
import java.util.EnumSet;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

@DisplayName("RegoleStatoAttivita (FUN.6.2, FUN.6.3)")
class RegoleStatoAttivitaTest {

    private static final Set<String> AMMESSE = Set.of(
            "DA_FARE>PARZIALE",
            "DA_FARE>COMPLETATA",
            "PARZIALE>COMPLETATA",
            "DA_FARE>ANNULLATA",
            "PARZIALE>ANNULLATA");

    /** Prova tutte le coppie di stati: sono ammesse solo le cinque transizioni della specifica. */
    @Test
    @DisplayName("ammette solo le cinque transizioni della specifica")
    void soloTransizioniAmmesse() {
        int ammesse = 0;
        for (StatoAttivita da : StatoAttivita.values()) {
            for (StatoAttivita a : StatoAttivita.values()) {
                boolean attesa = AMMESSE.contains(da + ">" + a);
                assertEquals(attesa, RegoleStatoAttivita.puoPassareA(da, a), da + " -> " + a);
                if (attesa) {
                    ammesse++;
                }
            }
        }
        assertEquals(5, ammesse);
    }

    /**
     * Controlla che nessuno stato possa passare a se stesso.
     *
     * @param stato stato di partenza e di arrivo
     */
    @ParameterizedTest
    @EnumSource(StatoAttivita.class)
    @DisplayName("non ammette il passaggio allo stesso stato")
    void nessunaTransizioneVersoSeStesso(StatoAttivita stato) {
        assertFalse(RegoleStatoAttivita.puoPassareA(stato, stato));
    }

    /** Controlla che un'attività completata non si possa annullare. */
    @Test
    @DisplayName("un'attività completata non può essere annullata")
    void completataNonAnnullabile() {
        assertFalse(RegoleStatoAttivita.puoPassareA(StatoAttivita.COMPLETATA, StatoAttivita.ANNULLATA));
    }

    /**
     * Controlla che da annullata non si possa andare in nessun altro stato.
     *
     * @param verso stato di arrivo
     */
    @ParameterizedTest
    @EnumSource(StatoAttivita.class)
    @DisplayName("un'attività annullata non torna ad altri stati")
    void annullataDefinitiva(StatoAttivita verso) {
        assertFalse(RegoleStatoAttivita.puoPassareA(StatoAttivita.ANNULLATA, verso));
    }

    /** Controlla che solo un'attività annullata non sia modificabile. */
    @Test
    @DisplayName("solo l'attività annullata non è modificabile")
    void modificabile() {
        for (StatoAttivita stato : EnumSet.complementOf(EnumSet.of(StatoAttivita.ANNULLATA))) {
            assertTrue(RegoleStatoAttivita.modificabile(stato), stato.name());
        }
        assertFalse(RegoleStatoAttivita.modificabile(StatoAttivita.ANNULLATA));
    }

    /**
     * Controlla che gli stati {@code null} vengano rifiutati. Lambda: le chiamate che devono
     * fallire.
     */
    @Test
    @DisplayName("rifiuta gli stati null")
    void rifiutaNull() {
        assertThrows(NullPointerException.class,
                () -> RegoleStatoAttivita.puoPassareA(null, StatoAttivita.PARZIALE));
        assertThrows(NullPointerException.class,
                () -> RegoleStatoAttivita.puoPassareA(StatoAttivita.DA_FARE, null));
        assertThrows(NullPointerException.class, () -> RegoleStatoAttivita.modificabile(null));
    }
}
