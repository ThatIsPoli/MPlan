package it.mpelettrica.mplan.persistence.infrastruttura;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicReference;

import org.jooq.DSLContext;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Test di unità per {@link ContestoTransazione}: gestione {@code ThreadLocal}, annidamento e isolamento tra thread.
 */
class ContestoTransazioneTest {

    private DSLContext dslBase;
    private DSLContext dslTransazione1;
    private DSLContext dslTransazione2;
    private ContestoTransazione contesto;

    @BeforeEach
    void prepara() {
        dslBase = DSL.using(SQLDialect.SQLITE);
        dslTransazione1 = DSL.using(SQLDialect.SQLITE);
        dslTransazione2 = DSL.using(SQLDialect.SQLITE);
        contesto = new ContestoTransazione(dslBase);
    }

    @Test
    void dslCorrenteSenzaTransazioneRestituisceDslBase() {
        assertSame(dslBase, contesto.dslCorrente());
    }

    @Test
    void eseguiConContestoSupplierImpostaERipristinaDsl() {
        String risultato = contesto.eseguiConContesto(dslTransazione1, () -> {
            assertSame(dslTransazione1, contesto.dslCorrente());
            return "ok";
        });

        assertEquals("ok", risultato);
        assertSame(dslBase, contesto.dslCorrente());
    }

    @Test
    void eseguiConContestoRunnableImpostaERipristinaDsl() {
        contesto.eseguiConContesto(dslTransazione1, () -> assertSame(dslTransazione1, contesto.dslCorrente()));

        assertSame(dslBase, contesto.dslCorrente());
    }

    @Test
    void annidamentoRipristinaCanalePrecedenteFinoAlBase() {
        contesto.eseguiConContesto(dslTransazione1, () -> {
            assertSame(dslTransazione1, contesto.dslCorrente());

            contesto.eseguiConContesto(dslTransazione2, () -> assertSame(dslTransazione2, contesto.dslCorrente()));

            assertSame(dslTransazione1, contesto.dslCorrente());
        });

        assertSame(dslBase, contesto.dslCorrente());
    }

    @Test
    void eccezioneRipristinaComunqueCanalePrecedente() {
        assertThrows(IllegalStateException.class, () -> contesto.eseguiConContesto(dslTransazione1, () -> {
            assertSame(dslTransazione1, contesto.dslCorrente());
            throw new IllegalStateException("errore simulato");
        }));

        assertSame(dslBase, contesto.dslCorrente());
    }

    @Test
    void contestiDiThreadDiversiSonoIsolati() throws InterruptedException {
        CyclicBarrier barriera = new CyclicBarrier(2);
        AtomicReference<DSLContext> vistoNelThreadFiglio = new AtomicReference<>();
        AtomicReference<Throwable> erroreThreadFiglio = new AtomicReference<>();

        Thread threadFiglio = new Thread(() -> {
            try {
                contesto.eseguiConContesto(dslTransazione2, () -> {
                    attendiBarriera(barriera);
                    vistoNelThreadFiglio.set(contesto.dslCorrente());
                });
            } catch (Throwable t) {
                erroreThreadFiglio.set(t);
            }
        });
        threadFiglio.start();

        contesto.eseguiConContesto(dslTransazione1, () -> {
            attendiBarriera(barriera);
            assertSame(dslTransazione1, contesto.dslCorrente());
        });

        threadFiglio.join(TimeUnit.SECONDS.toMillis(5));
        if (erroreThreadFiglio.get() != null) {
            throw new AssertionError("Errore imprevisto nel thread secondario", erroreThreadFiglio.get());
        }
        assertSame(dslTransazione2, vistoNelThreadFiglio.get());
        assertSame(dslBase, contesto.dslCorrente());
    }

    private static void attendiBarriera(CyclicBarrier barriera) {
        try {
            barriera.await(5, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        } catch (BrokenBarrierException | TimeoutException e) {
            throw new IllegalStateException("Errore sincronizzazione thread", e);
        }
    }
}
