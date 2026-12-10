package it.mpelettrica.mplan.ui.testsupport;

import java.util.stream.Stream;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.di.DefaultInstantiator;
import com.vaadin.flow.di.Instantiator;
import com.vaadin.flow.di.InstantiatorFactory;
import com.vaadin.flow.server.VaadinService;
import com.vaadin.flow.server.VaadinServiceInitListener;

import it.mpelettrica.mplan.ui.infrastruttura.GestoreErroriUI;
import it.mpelettrica.mplan.ui.infrastruttura.LayoutPrincipale;
import it.mpelettrica.mplan.ui.infrastruttura.VistaErrore;
import it.mpelettrica.mplan.ui.infrastruttura.VistaPaginaNonTrovata;
import it.mpelettrica.mplan.ui.navigazione.Navigatore;
import it.mpelettrica.mplan.ui.schermate.AgendaView;
import it.mpelettrica.mplan.ui.schermate.FormAttivitaView;
import it.mpelettrica.mplan.ui.schermate.FormContattoView;
import it.mpelettrica.mplan.ui.schermate.HomeView;
import it.mpelettrica.mplan.ui.schermate.SchedaContattoView;

/**
 * Factory di {@link Instantiator} per i test browserless di MPlan senza container Spring:
 * inietta gli stub dei servizi e un {@link Navigatore} isolato per ogni {@link UI}.
 */
public final class MPlanTestInstantiatorFactory implements InstantiatorFactory {

    @Override
    public Instantiator createInstantitor(VaadinService service) {
        return new MPlanTestInstantiator(service);
    }

    private static final class MPlanTestInstantiator extends DefaultInstantiator {

        private static final long serialVersionUID = 1L;

        MPlanTestInstantiator(VaadinService service) {
            super(service);
        }

        @Override
        public Stream<VaadinServiceInitListener> getServiceInitListeners() {
            return Stream.concat(super.getServiceInitListeners(), Stream.of(new GestoreErroriUI()));
        }

        @Override
        public <T> T getOrCreate(Class<T> type) {
            AmbienteTestUI ambiente = AmbienteTestUI.corrente();
            if (ambiente == null) {
                return super.getOrCreate(type);
            }
            Object istanza = creaIstanzaGestita(type, ambiente);
            if (istanza != null) {
                return type.cast(istanza);
            }
            return super.getOrCreate(type);
        }

        @Override
        public <T extends Component> T createComponent(Class<T> componentClass) {
            AmbienteTestUI ambiente = AmbienteTestUI.corrente();
            if (ambiente != null) {
                Object istanza = creaIstanzaGestita(componentClass, ambiente);
                if (istanza != null) {
                    return componentClass.cast(istanza);
                }
            }
            return super.createComponent(componentClass);
        }

        private static Object creaIstanzaGestita(Class<?> tipo, AmbienteTestUI ambiente) {
            Navigatore navigatore = ambiente.navigatoreCorrente(UI.getCurrent());
            if (tipo == Navigatore.class) {
                return navigatore;
            }
            if (tipo == LayoutPrincipale.class) {
                return new LayoutPrincipale(navigatore, ambiente.chiusura());
            }
            if (tipo == HomeView.class) {
                return new HomeView(ambiente.contatti(), navigatore);
            }
            if (tipo == SchedaContattoView.class) {
                return new SchedaContattoView(ambiente.contatti(), ambiente.attivita(), navigatore);
            }
            if (tipo == FormContattoView.class) {
                return new FormContattoView(ambiente.contatti(), navigatore);
            }
            if (tipo == FormAttivitaView.class) {
                return new FormAttivitaView(
                        ambiente.attivita(), ambiente.contatti(), ambiente.agenda(), navigatore);
            }
            if (tipo == AgendaView.class) {
                return new AgendaView(ambiente.agenda(), navigatore);
            }
            if (tipo == VistaErrore.class) {
                return new VistaErrore(navigatore);
            }
            if (tipo == VistaPaginaNonTrovata.class) {
                return new VistaPaginaNonTrovata(navigatore);
            }
            return null;
        }
    }
}
