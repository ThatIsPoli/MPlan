package it.mpelettrica.mplan.persistence.mapping;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import it.mpelettrica.mplan.api.Attivita;
import it.mpelettrica.mplan.api.PersistenzaException;
import it.mpelettrica.mplan.api.StatoAttivita;
import it.mpelettrica.mplan.persistence.jooq.tables.records.AttivitaRecord;

/**
 * Test di unità per {@link AttivitaMapper}: conversioni round-trip, formato ISO e dati corrotti.
 */
class AttivitaMapperTest {

    @ParameterizedTest
    @EnumSource(StatoAttivita.class)
    void roundTripPerOgniStatoConCampiValorizzati(StatoAttivita stato) {
        UUID id = UUID.randomUUID();
        UUID idContatto = UUID.randomUUID();
        String motivo = stato == StatoAttivita.ANNULLATA ? "Cliente assente" : null;
        Attivita originale = new Attivita(
                id,
                idContatto,
                "Sostituzione quadro",
                LocalDate.of(2026, 12, 10),
                LocalTime.of(9, 30, 15),
                "Sostituzione magnetotermico",
                "Portare cavi 6mmq",
                stato,
                motivo);

        AttivitaRecord record = AttivitaMapper.aRecord(originale);
        Attivita ricostruita = AttivitaMapper.daRecord(record);

        assertEquals(originale, ricostruita);
        assertEquals("2026-12-10", record.getData());
        assertEquals("09:30:15", record.getOra());
        assertEquals(stato.name(), record.getStato());
    }

    @Test
    void aRecordTroncaNanosecondiDellOraAiSecondiEAccettaCampiNull() {
        UUID id = UUID.randomUUID();
        UUID idContatto = UUID.randomUUID();
        Attivita conNanosecondi = new Attivita(
                id,
                idContatto,
                "Verifica impianto",
                LocalDate.of(2026, 1, 5),
                LocalTime.of(14, 5, 9, 987654321),
                null,
                null,
                StatoAttivita.DA_FARE,
                null);

        AttivitaRecord record = AttivitaMapper.aRecord(conNanosecondi);
        assertEquals("14:05:09", record.getOra());
        Attivita ricostruita = AttivitaMapper.daRecord(record);
        assertEquals(LocalTime.of(14, 5, 9), ricostruita.ora());

        Attivita senzaOra = new Attivita(
                id,
                idContatto,
                "Sopralluogo",
                LocalDate.of(2026, 1, 5),
                null,
                null,
                null,
                StatoAttivita.DA_FARE,
                null);
        AttivitaRecord recordSenzaOra = AttivitaMapper.aRecord(senzaOra);
        assertNull(recordSenzaOra.getOra());
        assertEquals(senzaOra, AttivitaMapper.daRecord(recordSenzaOra));
    }

    @Test
    void daRecordConRecordNullLanciaPersistenzaException() {
        PersistenzaException ex = assertThrows(PersistenzaException.class, () -> AttivitaMapper.daRecord(null));
        assertNotNull(ex.getCause());
    }

    @Test
    void daRecordConIdOIdContattoCorrottiLanciaPersistenzaException() {
        AttivitaRecord idErrato = recordValido();
        idErrato.setId("abc");
        assertThrows(PersistenzaException.class, () -> AttivitaMapper.daRecord(idErrato));

        AttivitaRecord contattoErrato = recordValido();
        contattoErrato.setIdContatto("xyz");
        assertThrows(PersistenzaException.class, () -> AttivitaMapper.daRecord(contattoErrato));
    }

    @Test
    void daRecordConTitoloNullLanciaPersistenzaException() {
        AttivitaRecord record = recordValido();
        record.setTitolo(null);
        assertThrows(PersistenzaException.class, () -> AttivitaMapper.daRecord(record));
    }

    @Test
    void daRecordConDataOOraMalformateLanciaPersistenzaException() {
        AttivitaRecord dataErrata = recordValido();
        dataErrata.setData("10/12/2026");
        assertThrows(PersistenzaException.class, () -> AttivitaMapper.daRecord(dataErrata));

        AttivitaRecord dataNull = recordValido();
        dataNull.setData(null);
        assertThrows(PersistenzaException.class, () -> AttivitaMapper.daRecord(dataNull));

        AttivitaRecord oraErrata = recordValido();
        oraErrata.setOra("25:99");
        assertThrows(PersistenzaException.class, () -> AttivitaMapper.daRecord(oraErrata));
    }

    @Test
    void daRecordConStatoSconosciutoONullLanciaPersistenzaException() {
        AttivitaRecord statoErrato = recordValido();
        statoErrato.setStato("SOSPESA");
        assertThrows(PersistenzaException.class, () -> AttivitaMapper.daRecord(statoErrato));

        AttivitaRecord statoNull = recordValido();
        statoNull.setStato(null);
        assertThrows(PersistenzaException.class, () -> AttivitaMapper.daRecord(statoNull));
    }

    private static AttivitaRecord recordValido() {
        AttivitaRecord record = new AttivitaRecord();
        record.setId(UUID.randomUUID().toString());
        record.setIdContatto(UUID.randomUUID().toString());
        record.setTitolo("Titolo");
        record.setData("2026-12-10");
        record.setStato(StatoAttivita.DA_FARE.name());
        return record;
    }
}
