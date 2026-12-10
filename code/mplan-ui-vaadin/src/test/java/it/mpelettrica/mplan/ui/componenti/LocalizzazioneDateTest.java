package it.mpelettrica.mplan.ui.componenti;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Result;
import com.vaadin.flow.data.binder.ValueContext;
import com.vaadin.flow.data.converter.Converter;

/**
 * Test di unità per {@link LocalizzazioneDate}: classi di equivalenza, analisi ai limiti ON-OFF
 * su date (bisestili/giorni del mese) e orari, formattazione italiana.
 */
class LocalizzazioneDateTest {

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = { "   ", "non una data", "31/04/2026", "29/02/2025", "2026-12-10", "00/01/2026" })
    void parseDataRifiutaValoriVuotiONonValidi(String input) {
        assertTrue(LocalizzazioneDate.parseData(input).isEmpty());
    }

    @ParameterizedTest
    @CsvSource({
            "10/12/2026, 2026, 12, 10",
            "5/3/2026, 2026, 3, 5",
            " 29/02/2024 , 2024, 2, 29",
            "01/01/2026, 2026, 1, 1",
            "31/12/2026, 2026, 12, 31"
    })
    void parseDataAccettaDateValideConUnaODueCifreEBisestili(String input, int anno, int mese, int giorno) {
        Optional<LocalDate> risultato = LocalizzazioneDate.parseData(input);
        assertEquals(Optional.of(LocalDate.of(anno, mese, giorno)), risultato);
    }

    @Test
    void mesiEGiorniBreviHannoDimensioneEContenutoItaliano() {
        assertEquals(12, LocalizzazioneDate.mesi().size());
        assertEquals("gennaio", LocalizzazioneDate.mesi().getFirst());
        assertEquals("dicembre", LocalizzazioneDate.mesi().getLast());

        assertEquals(7, LocalizzazioneDate.giorniBrevi().size());
        assertEquals("dom", LocalizzazioneDate.giorniBrevi().getFirst());
        assertEquals("sab", LocalizzazioneDate.giorniBrevi().getLast());
    }

    @Test
    void applicaOraConfiguraPlaceholderFiltroEClearButton() {
        TextField campo = new TextField();
        LocalizzazioneDate.applicaOra(campo);

        assertEquals("hh:mm", campo.getPlaceholder());
        assertEquals("[0-9:.]", campo.getAllowedCharPattern());
        assertTrue(campo.isClearButtonVisible());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = { "   " })
    void convertitoreOraConTestoVuotoRestituisceNull(String input) {
        Converter<String, LocalTime> conv = LocalizzazioneDate.convertitoreOra();
        Result<LocalTime> res = conv.convertToModel(input, new ValueContext());
        assertFalse(res.isError());
        assertNull(res.getOrThrow(IllegalStateException::new));
    }

    @ParameterizedTest
    @CsvSource({
            "00:00, 0, 0",
            "23:59, 23, 59",
            "9.30, 9, 30",
            "08:05, 8, 5",
            " 14.00 , 14, 0"
    })
    void convertitoreOraAccettaValoriAiLimitiEConPunto(String input, int ora, int minuto) {
        Converter<String, LocalTime> conv = LocalizzazioneDate.convertitoreOra();
        Result<LocalTime> res = conv.convertToModel(input, new ValueContext());
        assertFalse(res.isError());
        assertEquals(LocalTime.of(ora, minuto), res.getOrThrow(IllegalStateException::new));
    }

    @ParameterizedTest
    @ValueSource(strings = { "24:00", "12:60", "-1:00", "9", "abc", "12:5" })
    void convertitoreOraRifiutaOrariFuoriScalaOMalformati(String input) {
        Converter<String, LocalTime> conv = LocalizzazioneDate.convertitoreOra();
        Result<LocalTime> res = conv.convertToModel(input, new ValueContext());
        assertTrue(res.isError());
    }

    @Test
    void convertitoreOraConvertToPresentationGestisceNullEOrario() {
        Converter<String, LocalTime> conv = LocalizzazioneDate.convertitoreOra();
        assertEquals("", conv.convertToPresentation(null, new ValueContext()));
        assertEquals("09:05", conv.convertToPresentation(LocalTime.of(9, 5), new ValueContext()));
    }

    @Test
    void formattatoriRestituisconoStringheItalianeAttese() {
        LocalDate data = LocalDate.of(2026, 12, 10);

        assertEquals("10/12/2026", LocalizzazioneDate.formattaData(data));
        assertEquals("giovedì 10/12/2026", LocalizzazioneDate.formattaDataEstesa(data));
        assertEquals("dicembre 2026", LocalizzazioneDate.formattaMeseAnno(YearMonth.of(2026, 12)));
        assertEquals("Lun", LocalizzazioneDate.formattaGiornoSettimanaBreve(DayOfWeek.MONDAY));
        assertEquals("Dom", LocalizzazioneDate.formattaGiornoSettimanaBreve(DayOfWeek.SUNDAY));
        assertEquals("10/12", LocalizzazioneDate.formattaGiornoMese(data));
        assertEquals("08:05", LocalizzazioneDate.formattaOra(LocalTime.of(8, 5)));

        assertEquals("7 – 13 dic 2026",
                LocalizzazioneDate.formattaIntervalloSettimana(LocalDate.of(2026, 12, 7), LocalDate.of(2026, 12, 13)));
        assertEquals("30 nov – 6 dic 2026",
                LocalizzazioneDate.formattaIntervalloSettimana(LocalDate.of(2026, 11, 30), LocalDate.of(2026, 12, 6)));
        assertEquals("28 dic 2026 – 3 gen 2027",
                LocalizzazioneDate.formattaIntervalloSettimana(LocalDate.of(2026, 12, 28), LocalDate.of(2027, 1, 3)));
    }
}
