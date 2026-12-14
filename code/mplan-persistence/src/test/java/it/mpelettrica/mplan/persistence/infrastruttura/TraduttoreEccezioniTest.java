package it.mpelettrica.mplan.persistence.infrastruttura;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.reflect.Proxy;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.concurrent.atomic.AtomicReference;

import org.jooq.DSLContext;
import org.jooq.ExecuteContext;
import org.jooq.SQLDialect;
import org.jooq.conf.Settings;
import org.jooq.impl.DSL;
import org.jooq.impl.DefaultConfiguration;
import org.jooq.impl.DefaultExecuteListenerProvider;
import org.junit.jupiter.api.Test;

import it.mpelettrica.mplan.api.PersistenzaException;

/**
 * Test di unità e integrazione per {@link TraduttoreEccezioni}: traduzione errori jOOQ/JDBC e idempotenza.
 */
class TraduttoreEccezioniTest {

    @Test
    void traduceEccezioneGenericaInPersistenzaExceptionConservandoLaCausa() {
        TraduttoreEccezioni traduttore = new TraduttoreEccezioni();
        RuntimeException originale = new RuntimeException("errore SQL");
        AtomicReference<RuntimeException> corrente = new AtomicReference<>(originale);

        ExecuteContext ctx = proxyExecuteContext("SELECT * FROM TABELLA_INESISTENTE", corrente);
        traduttore.exception(ctx);

        PersistenzaException tradotta = assertInstanceOf(PersistenzaException.class, corrente.get());
        assertSame(originale, tradotta.getCause());
    }

    @Test
    void nonAvvolgeNuovamenteUnaPersistenzaExceptionGiaPresente() {
        TraduttoreEccezioni traduttore = new TraduttoreEccezioni();
        PersistenzaException originale = new PersistenzaException("errore già tradotto");
        AtomicReference<RuntimeException> corrente = new AtomicReference<>(originale);

        ExecuteContext ctx = proxyExecuteContext("SELECT 1", corrente);
        traduttore.exception(ctx);

        assertSame(originale, corrente.get());
    }

    @Test
    void intercettaErroreSqlRealeSuDslSqliteInMemoria() throws SQLException {
        try (var connessione = DriverManager.getConnection("jdbc:sqlite::memory:")) {
            DefaultConfiguration config = new DefaultConfiguration();
            config.set(connessione);
            config.set(SQLDialect.SQLITE);
            config.set(new Settings().withRenderSchema(false));
            config.set(new DefaultExecuteListenerProvider(new TraduttoreEccezioni()));

            DSLContext dsl = DSL.using(config);

            assertThrows(PersistenzaException.class, () -> dsl.execute("SELECT * FROM NON_ESISTE"));
        }
    }

    private static ExecuteContext proxyExecuteContext(String sql, AtomicReference<RuntimeException> eccezione) {
        return (ExecuteContext) Proxy.newProxyInstance(
                ExecuteContext.class.getClassLoader(),
                new Class<?>[] { ExecuteContext.class },
                (_, method, args) -> {
                    if ("exception".equals(method.getName()) && method.getParameterCount() == 0) {
                        return eccezione.get();
                    }
                    if ("exception".equals(method.getName()) && method.getParameterCount() == 1) {
                        eccezione.set((RuntimeException) args[0]);
                        return null;
                    }
                    if ("sql".equals(method.getName()) && method.getParameterCount() == 0) {
                        return sql;
                    }
                    return null;
                });
    }
}
