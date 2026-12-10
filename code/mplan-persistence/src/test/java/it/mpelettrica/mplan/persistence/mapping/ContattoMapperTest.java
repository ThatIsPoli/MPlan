package it.mpelettrica.mplan.persistence.mapping;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import it.mpelettrica.mplan.api.Contatto;
import it.mpelettrica.mplan.api.PersistenzaException;
import it.mpelettrica.mplan.api.TipoContatto;
import it.mpelettrica.mplan.persistence.jooq.tables.records.ContattoRecord;
import it.mpelettrica.mplan.persistence.jooq.tables.records.TelefonoContattoRecord;

/**
 * Test di unità per {@link ContattoMapper}: conversioni round-trip e gestione dati corrotti.
 */
class ContattoMapperTest {

    @ParameterizedTest
    @EnumSource(TipoContatto.class)
    void roundTripConTuttiICampiValorizzati(TipoContatto tipo) {
        UUID id = UUID.randomUUID();
        List<String> telefoni = List.of("+39 035 123456", "+39 333 9876543");
        Contatto originale = new Contatto(
                id,
                "Mario",
                "Rossi",
                "Via Roma 10, Bergamo",
                telefoni,
                "RSSMRA80A01A794X",
                "01234567890",
                tipo);

        ContattoRecord record = ContattoMapper.aRecord(originale);
        Contatto ricostruito = ContattoMapper.daRecord(record, telefoni);

        assertEquals(originale, ricostruito);
        assertEquals(id.toString(), record.getId());
        assertEquals(tipo.name(), record.getTipo());
    }

    @Test
    void roundTripConCampiFacoltativiNullETelefoniVuoti() {
        UUID id = UUID.randomUUID();
        Contatto originale = new Contatto(id, "Cantiere Nord", null, null, List.of(), null, null, null);

        ContattoRecord record = ContattoMapper.aRecord(originale);
        Contatto ricostruito = ContattoMapper.daRecord(record, List.of());

        assertEquals(originale, ricostruito);
        assertNull(record.getCognome());
        assertNull(record.getIndirizzo());
        assertNull(record.getCodiceFiscale());
        assertNull(record.getPartitaIva());
        assertNull(record.getTipo());
    }

    @Test
    void aRecordTelefoniMantieneOrdineEIdContatto() {
        UUID id = UUID.randomUUID();

        assertEquals(List.of(), ContattoMapper.aRecordTelefoni(id, List.of()));

        List<TelefonoContattoRecord> uno = ContattoMapper.aRecordTelefoni(id, List.of("+39 333111222"));
        assertEquals(1, uno.size());
        assertEquals(id.toString(), uno.getFirst().getIdContatto());
        assertEquals("+39 333111222", uno.getFirst().getNumero());

        List<TelefonoContattoRecord> molti = ContattoMapper.aRecordTelefoni(
                id, List.of("+39 111", "+39 222", "+44 333"));
        assertEquals(List.of("+39 111", "+39 222", "+44 333"),
                molti.stream().map(TelefonoContattoRecord::getNumero).toList());
    }

    @Test
    void daRecordConRecordNullLanciaPersistenzaException() {
        PersistenzaException ex = assertThrows(
                PersistenzaException.class,
                () -> ContattoMapper.daRecord(null, List.of()));
        assertNotNull(ex.getCause());
    }

    @Test
    void daRecordConIdNonValidoLanciaPersistenzaException() {
        ContattoRecord record = recordValido();
        record.setId("non-un-uuid");

        assertThrows(PersistenzaException.class, () -> ContattoMapper.daRecord(record, List.of()));
    }

    @Test
    void daRecordConIdNullLanciaPersistenzaException() {
        ContattoRecord record = recordValido();
        record.setId(null);

        assertThrows(PersistenzaException.class, () -> ContattoMapper.daRecord(record, List.of()));
    }

    @Test
    void daRecordConNomeNullLanciaPersistenzaException() {
        ContattoRecord record = recordValido();
        record.setNome(null);

        assertThrows(PersistenzaException.class, () -> ContattoMapper.daRecord(record, List.of()));
    }

    @Test
    void daRecordConTelefoniNullLanciaPersistenzaException() {
        ContattoRecord record = recordValido();

        assertThrows(PersistenzaException.class, () -> ContattoMapper.daRecord(record, null));
    }

    @Test
    void daRecordConTipoSconosciutoLanciaPersistenzaException() {
        ContattoRecord record = recordValido();
        record.setTipo("FORNITORE");

        assertThrows(PersistenzaException.class, () -> ContattoMapper.daRecord(record, List.of()));
    }

    private static ContattoRecord recordValido() {
        ContattoRecord record = new ContattoRecord();
        record.setId(UUID.randomUUID().toString());
        record.setNome("Mario");
        return record;
    }
}
