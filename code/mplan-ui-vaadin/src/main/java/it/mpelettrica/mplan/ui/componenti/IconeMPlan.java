package it.mpelettrica.mplan.ui.componenti;

import com.vaadin.flow.component.html.Span;

/**
 * Icone vettoriali a tratto uniforme dell'interfaccia MPlan.
 * <p>
 * Tutte le icone condividono lo stesso stile lineare ({@code stroke-width="2"}) e usano
 * {@code currentColor} per adattarsi automaticamente al colore del pulsante o del contenitore.
 */
public final class IconeMPlan {

    private static final int DIMENSIONE_STANDARD = 15;

    private static final int DIMENSIONE_BARRA_ALTA = 16;

    private static final int DIMENSIONE_STATO = 22;

    private static final String MODELLO_SVG = """
            <svg xmlns="http://www.w3.org/2000/svg" width="%d" height="%d" viewBox="0 0 24 24" \
            fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" \
            stroke-linejoin="round" focusable="false" aria-hidden="true">%s</svg>""";

    private IconeMPlan() {
    }

    /**
     * Icona utenti per la sezione Rubrica ({@value #DIMENSIONE_STANDARD} px).
     *
     * @return il componente icona
     */
    public static Span utenti() {
        return utenti(DIMENSIONE_STANDARD);
    }

    /**
     * Icona utenti con dimensione personalizzata (ad esempio negli stati vuoti).
     *
     * @param dimensione larghezza e altezza in pixel
     * @return il componente icona
     */
    public static Span utenti(int dimensione) {
        return crea(dimensione, """
                <path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2"/>\
                <circle cx="9" cy="7" r="4"/>\
                <path d="M22 21v-2a4 4 0 0 0-3-3.87"/>\
                <path d="M16 3.13a4 4 0 0 1 0 7.75"/>""");
    }

    /**
     * Icona calendario per la sezione Agenda e i selettori data ({@value #DIMENSIONE_STANDARD} px).
     *
     * @return il componente icona
     */
    public static Span calendario() {
        return calendario(DIMENSIONE_STANDARD);
    }

    /**
     * Icona calendario con dimensione personalizzata.
     *
     * @param dimensione larghezza e altezza in pixel
     * @return il componente icona
     */
    public static Span calendario(int dimensione) {
        return crea(dimensione, """
                <rect width="18" height="18" x="3" y="4" rx="2"/>\
                <path d="M16 2v4M8 2v4M3 10h18"/>""");
    }

    /**
     * Icona spegnimento per il pulsante di chiusura nella barra superiore ({@value #DIMENSIONE_BARRA_ALTA} px).
     *
     * @return il componente icona
     */
    public static Span spegni() {
        return crea(DIMENSIONE_BARRA_ALTA, """
                <path d="M12 2v10"/>\
                <path d="M18.4 6.6a9 9 0 1 1-12.77.04"/>""");
    }

    /**
     * Icona piu' per i pulsanti di creazione ({@value #DIMENSIONE_STANDARD} px).
     *
     * @return il componente icona
     */
    public static Span piu() {
        return crea(DIMENSIONE_STANDARD, "<path d=\"M5 12h14M12 5v14\"/>");
    }

    /**
     * Icona lente di ricerca ({@value #DIMENSIONE_STANDARD} px).
     *
     * @return il componente icona
     */
    public static Span cerca() {
        return cerca(DIMENSIONE_STANDARD);
    }

    /**
     * Icona lente di ricerca con dimensione personalizzata.
     *
     * @param dimensione larghezza e altezza in pixel
     * @return il componente icona
     */
    public static Span cerca(int dimensione) {
        return crea(dimensione, """
                <circle cx="11" cy="11" r="8"/>\
                <path d="m21 21-4.3-4.3"/>""");
    }

    /**
     * Icona freccia sinistra per i pulsanti "Indietro" ({@value #DIMENSIONE_STANDARD} px).
     *
     * @return il componente icona
     */
    public static Span frecciaIndietro() {
        return crea(DIMENSIONE_STANDARD, "<path d=\"m12 19-7-7 7-7M19 12H5\"/>");
    }

    /**
     * Icona matita per il pulsante di modifica ({@value #DIMENSIONE_STANDARD} px).
     *
     * @return il componente icona
     */
    public static Span modifica() {
        return crea(DIMENSIONE_STANDARD, """
                <path d="M12 20h9"/>\
                <path d="M16.5 3.5a2.12 2.12 0 0 1 3 3L7 19l-4 1 1-4Z"/>""");
    }

    /**
     * Icona chevron sinistro ({@value #DIMENSIONE_STANDARD} px).
     *
     * @return il componente icona
     */
    public static Span chevronSinistra() {
        return chevronSinistra(DIMENSIONE_STANDARD);
    }

    /**
     * Icona chevron sinistro con dimensione personalizzata.
     *
     * @param dimensione larghezza e altezza in pixel
     * @return il componente icona
     */
    public static Span chevronSinistra(int dimensione) {
        return crea(dimensione, "<path d=\"m15 18-6-6 6-6\"/>");
    }

    /**
     * Icona chevron destro ({@value #DIMENSIONE_STANDARD} px).
     *
     * @return il componente icona
     */
    public static Span chevronDestra() {
        return chevronDestra(DIMENSIONE_STANDARD);
    }

    /**
     * Icona chevron destro con dimensione personalizzata.
     *
     * @param dimensione larghezza e altezza in pixel
     * @return il componente icona
     */
    public static Span chevronDestra(int dimensione) {
        return crea(dimensione, "<path d=\"m9 18 6-6-6-6\"/>");
    }

    /**
     * Icona cestino per rimuovere una riga ({@value #DIMENSIONE_STANDARD} px).
     *
     * @return il componente icona
     */
    public static Span cestino() {
        return crea(DIMENSIONE_STANDARD,
                "<path d=\"M3 6h18M19 6v14c0 1-1 2-2 2H7c-1 0-2-1-2-2V6M8 6V4c0-1 1-2 2-2h4c1 0 2 1 2 2v2\"/>");
    }

    /**
     * Icona copia per copiare un testo negli appunti ({@value #DIMENSIONE_STANDARD} px).
     *
     * @return il componente icona
     */
    public static Span copia() {
        return crea(DIMENSIONE_STANDARD, """
                <rect width="14" height="14" x="8" y="8" rx="2" ry="2"/>\
                <path d="M4 16c-1.1 0-2-.9-2-2V4c0-1.1.9-2 2-2h10c1.1 0 2 .9 2 2"/>""");
    }

    /**
     * Icona cornetta telefonica per i collegamenti di chiamata ({@value #DIMENSIONE_STANDARD} px).
     *
     * @return il componente icona
     */
    public static Span telefono() {
        return crea(DIMENSIONE_STANDARD,
                "<path d=\"M22 16.92v3a2 2 0 0 1-2.18 2 19.79 19.79 0 0 1-8.63-3.07 "
                        + "19.5 19.5 0 0 1-6-6 19.79 19.79 0 0 1-3.07-8.67A2 2 0 0 1 4.11 2h3"
                        + "a2 2 0 0 1 2 1.72 12.84 12.84 0 0 0 .7 2.81 2 2 0 0 1-.45 2.11L8.09 9.91"
                        + "a16 16 0 0 0 6 6l1.27-1.27a2 2 0 0 1 2.11-.45 12.84 12.84 0 0 0 2.81.7"
                        + "A2 2 0 0 1 22 16.92z\"/>");
    }

    /**
     * Icona triangolo di avviso per le schermate di errore ({@value #DIMENSIONE_STATO} px).
     *
     * @return il componente icona
     */
    public static Span avviso() {
        return crea(DIMENSIONE_STATO, """
                <path d="m21.73 18-8-14a2 2 0 0 0-3.48 0l-8 14A2 2 0 0 0 4 21h16a2 2 0 0 0 1.73-3Z"/>\
                <path d="M12 9v4"/>\
                <path d="M12 17h.01"/>""");
    }

    private static Span crea(int dimensione, String tracciati) {
        Span icona = new Span();
        icona.addClassName("mplan-icona-svg");
        icona.getElement().setAttribute("aria-hidden", "true");
        icona.getElement().setProperty("innerHTML",
                MODELLO_SVG.formatted(dimensione, dimensione, tracciati));
        return icona;
    }
}
