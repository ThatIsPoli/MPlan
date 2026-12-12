package it.mpelettrica.mplan.core.supporto;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

/**
 * Orologio fisso condiviso dai test (Design D9): giovedì 10 dicembre 2026, ore 8:30.
 */
public final class Orologi {

    public static final LocalDateTime ADESSO = LocalDateTime.of(2026, 12, 10, 8, 30);
    public static final LocalDate OGGI = ADESSO.toLocalDate();
    public static final Clock FISSO = Clock.fixed(ADESSO.toInstant(ZoneOffset.UTC), ZoneOffset.UTC);

    /** Classe di sole costanti: non si crea. */
    private Orologi() {
    }
}
