package it.mpelettrica.mplan.ui.testsupport;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

import it.mpelettrica.mplan.api.AgendaService;
import it.mpelettrica.mplan.api.Attivita;
import it.mpelettrica.mplan.api.Contatto;
import it.mpelettrica.mplan.api.VoceAgenda;

/**
 * Test stub in memoria per {@link AgendaService} (test top-down di {@code mplan-ui-vaadin}).
 */
public final class AgendaServiceStub implements AgendaService {

    private final ContattoServiceStub contattoService;

    private final AttivitaServiceStub attivitaService;

    private LocalDate oggi = LocalDate.of(2026, 12, 10);

    private RuntimeException erroreDaLanciare;

    public AgendaServiceStub(ContattoServiceStub contattoService, AttivitaServiceStub attivitaService) {
        this.contattoService = contattoService;
        this.attivitaService = attivitaService;
    }

    public void impostaOggi(LocalDate oggi) {
        this.oggi = Objects.requireNonNull(oggi);
    }

    public void impostaErrore(RuntimeException errore) {
        this.erroreDaLanciare = errore;
    }

    @Override
    public List<VoceAgenda> attivitaDelPeriodo(LocalDate da, LocalDate a) {
        Objects.requireNonNull(da, "da obbligatorio");
        Objects.requireNonNull(a, "a obbligatorio");
        if (a.isBefore(da)) {
            throw new IllegalArgumentException("Fine periodo precedente all'inizio");
        }
        if (erroreDaLanciare != null) {
            throw erroreDaLanciare;
        }
        return attivitaService.tutte().stream()
                .filter(att -> !att.data().isBefore(da) && !att.data().isAfter(a))
                .sorted(AttivitaServiceStub.ORDINE_CRONOLOGICO)
                .map(this::aVoceAgenda)
                .toList();
    }

    @Override
    public LocalDate oggi() {
        return oggi;
    }

    private VoceAgenda aVoceAgenda(Attivita attivita) {
        Contatto contatto = contattoService.trova(attivita.idContatto())
                .orElseThrow(() -> new IllegalStateException("Contatto mancante per attività: " + attivita.id()));
        String nome = contatto.cognome() == null || contatto.cognome().isBlank()
                ? contatto.nome()
                : contatto.nome() + " " + contatto.cognome();
        return new VoceAgenda(nome, attivita);
    }
}
