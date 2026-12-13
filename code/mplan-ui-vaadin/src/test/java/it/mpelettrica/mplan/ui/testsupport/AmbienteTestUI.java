package it.mpelettrica.mplan.ui.testsupport;

import java.time.LocalDate;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

import com.vaadin.browserless.BrowserlessApplicationContext;
import com.vaadin.browserless.BrowserlessUIContext;
import com.vaadin.browserless.ComponentTester;
import com.vaadin.flow.component.ClickEvent;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.ComponentUtil;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.internal.JacksonUtils;

import it.mpelettrica.mplan.ui.navigazione.Navigatore;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.BooleanNode;
import tools.jackson.databind.node.ObjectNode;

/**
 * Ambiente di test browserless isolato per {@code mplan-ui-vaadin}: contiene gli stub
 * dei servizi {@code mplan-api}, il contesto applicativo Vaadin e una finestra pronta all'uso.
 */
public final class AmbienteTestUI implements AutoCloseable {

    private static final ThreadLocal<AmbienteTestUI> CORRENTE = new ThreadLocal<>();

    private final ContattoServiceStub contatti;

    private final AttivitaServiceStub attivita;

    private final AgendaServiceStub agenda;

    private final ChiusuraApplicazioneStub chiusura;

    private final Map<UI, Navigatore> navigatoriPerUi = new IdentityHashMap<>();

    private final Navigatore navigatorePredefinito = new Navigatore();

    private final BrowserlessApplicationContext app;

    private final BrowserlessUIContext window;

    public AmbienteTestUI() {
        this.contatti = new ContattoServiceStub();
        AtomicReference<AgendaServiceStub> rifAgenda = new AtomicReference<>();
        this.attivita = new AttivitaServiceStub(
                this.contatti,
                () -> rifAgenda.get() != null ? rifAgenda.get().oggi() : LocalDate.of(2026, 12, 10));
        this.agenda = new AgendaServiceStub(this.contatti, this.attivita);
        rifAgenda.set(this.agenda);
        this.chiusura = new ChiusuraApplicazioneStub();
        CORRENTE.set(this);
        this.app = BrowserlessApplicationContext.create(builder -> builder
                .withViewPackages("it.mpelettrica.mplan.ui")
                .withLookupServices(MPlanTestInstantiatorFactory.class)
                .withCloseHook(CORRENTE::remove));
        this.window = this.app.newUser().newWindow();
    }

    static AmbienteTestUI corrente() {
        return CORRENTE.get();
    }

    public BrowserlessApplicationContext app() {
        return app;
    }

    public BrowserlessUIContext window() {
        return window;
    }

    public ContattoServiceStub contatti() {
        return contatti;
    }

    public AttivitaServiceStub attivita() {
        return attivita;
    }

    public AgendaServiceStub agenda() {
        return agenda;
    }

    public ChiusuraApplicazioneStub chiusura() {
        return chiusura;
    }

    public Navigatore navigatore() {
        return navigatoreCorrente(window.getUI());
    }

    public Navigatore navigatoreCorrente(UI ui) {
        if (ui == null) {
            return navigatorePredefinito;
        }
        return navigatoriPerUi.computeIfAbsent(ui, _ -> new Navigatore());
    }

    /**
     * Simula la pressione di un tasto su un componente su cui e' registrato uno shortcut con
     * {@code listenOn(target)}.
     *
     * @param uiContext contesto UI browserless attivo
     * @param target    componente che riceve l'evento tastiera
     * @param tasto     tasto da simulare
     */
    public static void simulaTastoSu(BrowserlessUIContext uiContext, Component target, Key tasto) {
        uiContext.activate();
        uiContext.roundTrip();
        String prefissoChiave = "(["
                + tasto.getKeys().stream().map(k -> "'" + k + "'").collect(Collectors.joining(","))
                + "].indexOf(event.code) !== -1 || ";
        ObjectNode eventData = new ObjectNode(JacksonUtils.getMapper().getNodeFactory()) {
            private static final long serialVersionUID = 1L;

            private boolean matches(String fieldName) {
                return fieldName != null
                        && fieldName.startsWith(prefissoChiave)
                        && fieldName.contains("!event.getModifierState('Shift')");
            }

            @Override
            public boolean has(String fieldName) {
                if (fieldName != null && fieldName.startsWith("([")) {
                    return matches(fieldName);
                }
                return super.has(fieldName);
            }

            @Override
            public JsonNode get(String fieldName) {
                if (fieldName != null && fieldName.startsWith("([")) {
                    return BooleanNode.valueOf(matches(fieldName));
                }
                return super.get(fieldName);
            }
        };
        eventData.put("event.key", tasto.getKeys().getFirst());
        new ComponentTester<>(target) {
            private void invia() {
                fireDomEvent("keydown", eventData);
            }
        }.invia();
    }

    /**
     * Simula un clic su un componente restituito da un {@code VirtualListTester} (che non e'
     * attaccato alla {@code UI}).
     *
     * @param componente componente virtuale su cui inviare l'evento clic
     */
    public static void cliccaComponenteVirtuale(Component componente) {
        ComponentUtil.fireEvent(componente, new ClickEvent<>(componente, true, 0, 0, 0, 0, 0, 0, false, false, false, false));
    }

    @Override
    public void close() {
        try {
            app.close();
        } finally {
            CORRENTE.remove();
        }
    }
}
