package it.mpelettrica.mplan.ui.testsupport;

import it.mpelettrica.mplan.api.ChiusuraApplicazione;

/**
 * Test stub per {@link ChiusuraApplicazione} che registra quante volte viene invocata la chiusura.
 */
public final class ChiusuraApplicazioneStub implements ChiusuraApplicazione {

    private int chiamate;

    @Override
    public void chiudi() {
        chiamate++;
    }

    public int chiamate() {
        return chiamate;
    }
}
