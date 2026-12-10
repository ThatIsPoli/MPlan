package it.mpelettrica.mplan.persistence.mapping;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import it.mpelettrica.mplan.api.PersistenzaException;
import it.mpelettrica.mplan.core.dominio.TipoModifica;
import it.mpelettrica.mplan.core.dominio.VoceRegistro;
import it.mpelettrica.mplan.persistence.jooq.tables.records.VoceRegistroRecord;

/**
 * Test di unità per {@link VoceRegistroMapper}: conversioni round-trip e dati corrotti.
 */
class VoceRegistroMapperTest {

    @ParameterizedTest
    @EnumSource(TipoModifica.class)
    void roundTripPerOgniTipoModifica(TipoModifica tipo) {
        UUID idAttivita = UUID.randomUUID();
        LocalDateTime quando = LocalDateTime.of(2026, 12, 10, 14, 30, 45);
        VoceRegistro originale = new VoceRegistro(quando, idAttivita, tipo, "Dettaglio modifica");

        VoceRegistroRecord record = VoceRegistroMapper.aRecord(originale);
        VoceRegistro ricostruita = VoceRegistroMapper.daRecord(record);

        assertNull(record.getId());
        assertEquals(originale, ricostruita);
        assertEquals("2026-12-10T14:30:45", record.getQuando());
        assertEquals(tipo.name(), record.getTipo());
    }

    @Test
    void roundTripConMotivoNull() {
        VoceRegistro originale = new VoceRegistro(
                LocalDateTime.of(2026, 12, 10, 8, 0),
                UUID.randomUUID(),
                TipoModifica.CAMBIO_STATO,
                null);

        VoceRegistroRecord record = VoceRegistroMapper.aRecord(originale);
        VoceRegistro ricostruita = VoceRegistroMapper.daRecord(record);

        assertNull(record.getMotivo());
        assertEquals(originale, ricostruita);
    }

    @Test
    void daRecordConRecordNullLanciaPersistenzaException() {
        PersistenzaException ex = assertThrows(
                PersistenzaException.class,
                () -> VoceRegistroMapper.daRecord(null));
        assertNotNull(ex.getCause());
    }

    @Test
    void daRecordConCampiCorrottiLanciaPersistenzaException() {
        VoceRegistroRecord quandoErrato = recordValido();
        quandoErrato.setQuando("non-una-data");
        assertThrows(PersistenzaException.class, () -> VoceRegistroMapper.daRecord(quandoErrato));

        VoceRegistroRecord quandoNull = recordValido();
        quandoNull.setQuando(null);
        assertThrows(PersistenzaException.class, () -> VoceRegistroMapper.daRecord(quandoNull));

        VoceRegistroRecord idErrato = recordValido();
        idErrato.setIdAttivita("bad-uuid");
        assertThrows(PersistenzaException.class, () -> VoceRegistroMapper.daRecord(idErrato));

        VoceRegistroRecord tipoErrato = recordValido();
        tipoErrato.setTipo("ELIMINAZIONE");
        assertThrows(PersistenzaException.class, () -> VoceRegistroMapper.daRecord(tipoErrato));

        VoceRegistroRecord tipoNull = recordValido();
        tipoNull.setTipo(null);
        assertThrows(PersistenzaException.class, () -> VoceRegistroMapper.daRecord(tipoNull));
    }

    private static VoceRegistroRecord recordValido() {
        VoceRegistroRecord record = new VoceRegistroRecord();
        record.setQuando("2026-12-10T10:00:00");
        record.setIdAttivita(UUID.randomUUID().toString());
        record.setTipo(TipoModifica.MODIFICA.name());
        return record;
    }
}
