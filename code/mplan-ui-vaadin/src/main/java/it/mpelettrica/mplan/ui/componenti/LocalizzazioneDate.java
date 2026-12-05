package it.mpelettrica.mplan.ui.componenti;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Result;
import com.vaadin.flow.data.converter.Converter;

/**
 * Raccoglie la localizzazione italiana del selettore di data, la lettura delle date e degli
 * orari scritti dall'utente e la formattazione delle date e degli orari mostrati nelle schermate.
 * <p>
 * Evita di ripetere in ogni schermata i nomi dei mesi, dei giorni, i formati
 * {@code gg/mm/aaaa} e {@code hh:mm} e i messaggi per l'input non interpretabile (DAT.5).
 * La classe non e' istanziabile: espone solo metodi statici.
 */
public final class LocalizzazioneDate {

    /** Formato delle date mostrato dai selettori. */
    private static final String FORMATO_DATA = "dd/MM/yyyy";

    /** Messaggio mostrato per una data scritta male o inesistente (DAT.2.2, DAT.5). */
    public static final String DATA_NON_VALIDA = "Data non valida: usa il formato gg/mm/aaaa.";

    /** Locale italiano usato in tutta l'interfaccia. */
    public static final Locale ITALIANO = Locale.ITALY;

    private static final DateTimeFormatter FORMATO_DATA_BREVE =
            DateTimeFormatter.ofPattern(FORMATO_DATA, ITALIANO);

    private static final DateTimeFormatter FORMATO_DATA_INPUT =
            DateTimeFormatter.ofPattern("d/M/uuuu", ITALIANO).withResolverStyle(ResolverStyle.STRICT);

    private static final DateTimeFormatter FORMATO_DATA_ESTESA =
            DateTimeFormatter.ofPattern("EEEE dd/MM/yyyy", ITALIANO);

    private static final DateTimeFormatter FORMATO_GIORNO_MESE =
            DateTimeFormatter.ofPattern("dd/MM", ITALIANO);

    private static final DateTimeFormatter FORMATO_ORA =
            DateTimeFormatter.ofPattern("HH:mm", ITALIANO);

    /** Messaggio mostrato per un orario scritto male o fuori scala (DAT.2.3, DAT.5). */
    private static final String ORA_NON_VALIDA = "Ora non valida: usa il formato hh:mm, ad esempio 08:30.";

    /** Ore da 0 a 23 e minuti da 00 a 59, separati da due punti o da un punto. */
    private static final Pattern FORMATO_ORA_SCRITTA = Pattern.compile("([01]?[0-9]|2[0-3])[:.]([0-5][0-9])");

    private static final List<String> MESI = List.of(
            "gennaio", "febbraio", "marzo", "aprile", "maggio", "giugno",
            "luglio", "agosto", "settembre", "ottobre", "novembre", "dicembre");

    private static final List<String> MESI_BREVI = List.of(
            "gen", "feb", "mar", "apr", "mag", "giu",
            "lug", "ago", "set", "ott", "nov", "dic");

    private static final List<String> GIORNI_BREVI = List.of(
            "dom", "lun", "mar", "mer", "gio", "ven", "sab");

    private LocalizzazioneDate() {
    }

    /**
     * Interpreta una data scritta dall'utente nel formato {@code gg/mm/aaaa} (accettando anche
     * giorno o mese a una cifra).
     *
     * @param testo il testo digitato; puo' essere {@code null} o vuoto
     * @return la data se valida, oppure vuoto se non interpretabile
     */
    public static Optional<LocalDate> parseData(String testo) {
        if (testo == null || testo.isBlank()) {
            return Optional.empty();
        }
        try {
            return Optional.of(LocalDate.parse(testo.strip(), FORMATO_DATA_INPUT));
        } catch (DateTimeParseException e) {
            return Optional.empty();
        }
    }

    /**
     * Restituisce i nomi italiani dei mesi (da gennaio a dicembre).
     *
     * @return lista immutabile di 12 mesi
     */
    public static List<String> mesi() {
        return MESI;
    }

    /**
     * Restituisce le abbreviazioni italiane dei giorni della settimana (da domenica a sabato).
     *
     * @return lista immutabile di 7 abbreviazioni
     */
    public static List<String> giorniBrevi() {
        return GIORNI_BREVI;
    }

    /**
     * Prepara un campo di testo per l'orario: suggerimento {@code hh:mm} e solo cifre e separatori
     * digitabili. Il valore va letto con {@link #convertitoreOra()}.
     *
     * @param campo il campo dell'orario da configurare; non {@code null}
     */
    public static void applicaOra(TextField campo) {
        campo.setPlaceholder("hh:mm");
        campo.setAllowedCharPattern("[0-9:.]");
        campo.setClearButtonVisible(true);
    }

    /**
     * Restituisce il convertitore tra il testo dell'orario e l'orario: un testo vuoto vale
     * "nessun orario"; un testo fuori formato o fuori scala (ad esempio {@code 25:99}) e' un errore
     * con il messaggio "Ora non valida: usa il formato hh:mm", invece di essere corretto in silenzio.
     *
     * @return il convertitore da usare nel {@code Binder}
     */
    public static Converter<String, LocalTime> convertitoreOra() {
        return Converter.from(LocalizzazioneDate::leggiOra,
                ora -> ora == null ? "" : formattaOra(ora));
    }

    /**
     * Formatta una data nel formato breve {@code gg/mm/aaaa}.
     *
     * @param data la data da formattare; non {@code null}
     * @return la data formattata, ad esempio {@code 26/11/2026}
     */
    public static String formattaData(LocalDate data) {
        return FORMATO_DATA_BREVE.format(data);
    }

    /**
     * Formatta una data con il nome del giorno della settimana.
     *
     * @param data la data da formattare; non {@code null}
     * @return la data formattata, ad esempio {@code giovedì 26/11/2026}
     */
    public static String formattaDataEstesa(LocalDate data) {
        return FORMATO_DATA_ESTESA.format(data);
    }

    /**
     * Formatta mese e anno in italiano, ad esempio {@code dicembre 2026}.
     *
     * @param mese mese e anno da formattare; non {@code null}
     * @return nome del mese e anno
     */
    public static String formattaMeseAnno(YearMonth mese) {
        return MESI.get(mese.getMonthValue() - 1) + " " + mese.getYear();
    }

    /**
     * Formatta l'abbreviazione del giorno della settimana con iniziale maiuscola, ad esempio {@code Lun}.
     *
     * @param giorno giorno della settimana; non {@code null}
     * @return abbreviazione italiana di tre lettere
     */
    public static String formattaGiornoSettimanaBreve(DayOfWeek giorno) {
        String breve = GIORNI_BREVI.get(giorno.getValue() % 7);
        return Character.toUpperCase(breve.charAt(0)) + breve.substring(1);
    }

    /**
     * Formatta giorno e mese in forma compatta ({@code gg/mm}), ad esempio {@code 03/12}.
     *
     * @param data la data da formattare; non {@code null}
     * @return giorno e mese nel formato {@code gg/mm}
     */
    public static String formattaGiornoMese(LocalDate data) {
        return FORMATO_GIORNO_MESE.format(data);
    }

    /**
     * Formatta una data in forma compatta per l'intestazione settimanale, ad esempio {@code Lun 03/12}.
     *
     * @param data la data da formattare; non {@code null}
     * @return giorno abbreviato e {@code gg/mm}
     */
    public static String formattaGiornoBreve(LocalDate data) {
        return formattaGiornoSettimanaBreve(data.getDayOfWeek()) + " " + formattaGiornoMese(data);
    }

    /**
     * Formatta l'intervallo di una settimana dal lunedi' alla domenica.
     *
     * @param lunedi primo giorno della settimana; non {@code null}
     * @param domenica ultimo giorno della settimana; non {@code null}
     * @return intervallo compatto, ad esempio {@code 1 – 7 dic 2026}, {@code 30 nov – 6 dic 2026}
     *     o {@code 28 dic 2026 – 3 gen 2027}
     */
    public static String formattaIntervalloSettimana(LocalDate lunedi, LocalDate domenica) {
        String meseFine = MESI_BREVI.get(domenica.getMonthValue() - 1);
        if (lunedi.getYear() == domenica.getYear() && lunedi.getMonth() == domenica.getMonth()) {
            return lunedi.getDayOfMonth() + " – " + domenica.getDayOfMonth()
                    + " " + meseFine + " " + domenica.getYear();
        }
        String meseInizio = MESI_BREVI.get(lunedi.getMonthValue() - 1);
        if (lunedi.getYear() == domenica.getYear()) {
            return lunedi.getDayOfMonth() + " " + meseInizio
                    + " – " + domenica.getDayOfMonth() + " " + meseFine + " " + domenica.getYear();
        }
        return lunedi.getDayOfMonth() + " " + meseInizio + " " + lunedi.getYear()
                + " – " + domenica.getDayOfMonth() + " " + meseFine + " " + domenica.getYear();
    }

    /**
     * Formatta un orario nel formato {@code hh:mm}.
     *
     * @param ora l'orario da formattare; non {@code null}
     * @return l'orario formattato, ad esempio {@code 09:30}
     */
    public static String formattaOra(LocalTime ora) {
        return FORMATO_ORA.format(ora);
    }

    private static Result<LocalTime> leggiOra(String testo) {
        String ripulito = testo == null ? "" : testo.strip();
        if (ripulito.isEmpty()) {
            return Result.ok(null);
        }
        Matcher parti = FORMATO_ORA_SCRITTA.matcher(ripulito);
        if (!parti.matches()) {
            return Result.error(ORA_NON_VALIDA);
        }
        return Result.ok(LocalTime.of(Integer.parseInt(parti.group(1)), Integer.parseInt(parti.group(2))));
    }
}
