package it.mpelettrica.mplan.ui.testsupport;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

import it.mpelettrica.mplan.api.Attivita;
import it.mpelettrica.mplan.api.AttivitaService;
import it.mpelettrica.mplan.api.DatiAttivita;
import it.mpelettrica.mplan.api.ErroreValidazione;
import it.mpelettrica.mplan.api.StatoAttivita;
import it.mpelettrica.mplan.api.ValidazioneException;

/**
 * Test stub in memoria per {@link AttivitaService} (test top-down di {@code mplan-ui-vaadin}).
 */
public final class AttivitaServiceStub implements AttivitaService {

    static final Comparator<Attivita> ORDINE_CRONOLOGICO = Comparator
            .comparing((Attivita a) -> a.data())
            .thenComparing(a -> a.ora() == null ? 0 : 1)
            .thenComparing(a -> a.ora(), Comparator.nullsFirst(Comparator.naturalOrder()));

    private final Map<UUID, Attivita> archivio = new LinkedHashMap<>();

    private final ContattoServiceStub contattoService;

    private final Supplier<LocalDate> fornitoreOggi;

    private RuntimeException erroreDaLanciareInLettura;

    private RuntimeException erroreDaLanciareInScrittura;

    private List<ErroreValidazione> erroriValidazioneForzati;

    public AttivitaServiceStub(ContattoServiceStub contattoService, Supplier<LocalDate> fornitoreOggi) {
        this.contattoService = contattoService;
        this.fornitoreOggi = fornitoreOggi;
    }

    public Attivita aggiungiDiretta(Attivita attivita) {
        archivio.put(attivita.id(), attivita);
        return attivita;
    }

    public List<Attivita> tutte() {
        return List.copyOf(archivio.values());
    }

    public void impostaErroreLettura(RuntimeException errore) {
        this.erroreDaLanciareInLettura = errore;
    }

    public void impostaErroreScrittura(RuntimeException errore) {
        this.erroreDaLanciareInScrittura = errore;
    }

    public void impostaErroriValidazioneForzati(List<ErroreValidazione> errori) {
        this.erroriValidazioneForzati = errori == null ? null : List.copyOf(errori);
    }

    @Override
    public Optional<Attivita> trova(UUID id) {
        Objects.requireNonNull(id, "id obbligatorio");
        lanciaSePresente(erroreDaLanciareInLettura);
        return Optional.ofNullable(archivio.get(id));
    }

    @Override
    public Attivita crea(UUID idContatto, DatiAttivita dati) {
        Objects.requireNonNull(idContatto, "idContatto obbligatorio");
        Objects.requireNonNull(dati, "dati obbligatori");
        lanciaSePresente(erroreDaLanciareInScrittura);
        if (contattoService.trova(idContatto).isEmpty()) {
            throw new IllegalArgumentException("Contatto inesistente: " + idContatto);
        }
        List<ErroreValidazione> errori = valida(dati);
        if (!errori.isEmpty()) {
            throw new ValidazioneException(errori);
        }
        LocalDate data = dati.getData() != null ? dati.getData() : fornitoreOggi.get();
        Attivita creata = new Attivita(
                UUID.randomUUID(),
                idContatto,
                pulisci(dati.getTitolo()),
                data,
                dati.getOra(),
                pulisci(dati.getDescrizione()),
                pulisci(dati.getNote()),
                StatoAttivita.DA_FARE,
                null);
        archivio.put(creata.id(), creata);
        return creata;
    }

    @Override
    public Attivita modifica(UUID id, DatiAttivita dati) {
        Attivita esistente = trovaEsistente(id);
        return modifica(id, dati, esistente.stato(), esistente.motivoAnnullamento());
    }

    @Override
    public Attivita modifica(UUID id, DatiAttivita dati, StatoAttivita nuovoStato, String motivoAnnullamento) {
        Objects.requireNonNull(id, "id obbligatorio");
        Objects.requireNonNull(dati, "dati obbligatori");
        Objects.requireNonNull(nuovoStato, "nuovoStato obbligatorio");
        lanciaSePresente(erroreDaLanciareInScrittura);

        Attivita esistente = trovaEsistente(id);
        if (esistente.stato() == StatoAttivita.ANNULLATA) {
            throw new IllegalStateException("Attività annullata non modificabile");
        }
        if (nuovoStato != esistente.stato() && !transizioneAmmessa(esistente.stato(), nuovoStato)) {
            throw new IllegalStateException("Transizione non ammessa: " + esistente.stato() + " -> " + nuovoStato);
        }

        List<ErroreValidazione> errori = new ArrayList<>(valida(dati));
        String motivoPulito = null;
        if (nuovoStato == StatoAttivita.ANNULLATA) {
            motivoPulito = pulisci(motivoAnnullamento);
            if (motivoPulito == null) {
                errori.add(new ErroreValidazione("motivo", "Il motivo dell'annullamento è obbligatorio."));
            } else if (motivoPulito.length() > 1000) {
                errori.add(new ErroreValidazione("motivo", "Motivo: al massimo 1000 caratteri."));
            }
        }
        if (!errori.isEmpty()) {
            throw new ValidazioneException(errori);
        }

        LocalDate data = dati.getData() != null ? dati.getData() : fornitoreOggi.get();
        Attivita aggiornata = new Attivita(
                esistente.id(),
                esistente.idContatto(),
                pulisci(dati.getTitolo()),
                data,
                dati.getOra(),
                pulisci(dati.getDescrizione()),
                pulisci(dati.getNote()),
                nuovoStato,
                nuovoStato == StatoAttivita.ANNULLATA ? motivoPulito : null);
        archivio.put(id, aggiornata);
        return aggiornata;
    }

    @Override
    public Attivita segnaParziale(UUID id) {
        Objects.requireNonNull(id, "id obbligatorio");
        lanciaSePresente(erroreDaLanciareInScrittura);
        Attivita esistente = trovaEsistente(id);
        if (esistente.stato() != StatoAttivita.DA_FARE) {
            throw new IllegalStateException("Transizione non ammessa");
        }
        Attivita aggiornata = new Attivita(
                esistente.id(), esistente.idContatto(), esistente.titolo(), esistente.data(),
                esistente.ora(), esistente.descrizione(), esistente.note(), StatoAttivita.PARZIALE, null);
        archivio.put(id, aggiornata);
        return aggiornata;
    }

    @Override
    public Attivita segnaCompletata(UUID id) {
        Objects.requireNonNull(id, "id obbligatorio");
        lanciaSePresente(erroreDaLanciareInScrittura);
        Attivita esistente = trovaEsistente(id);
        if (!transizioneAmmessa(esistente.stato(), StatoAttivita.COMPLETATA)) {
            throw new IllegalStateException("Transizione non ammessa");
        }
        Attivita aggiornata = new Attivita(
                esistente.id(), esistente.idContatto(), esistente.titolo(), esistente.data(),
                esistente.ora(), esistente.descrizione(), esistente.note(), StatoAttivita.COMPLETATA, null);
        archivio.put(id, aggiornata);
        return aggiornata;
    }

    @Override
    public Attivita annulla(UUID id, String motivo) {
        Objects.requireNonNull(id, "id obbligatorio");
        lanciaSePresente(erroreDaLanciareInScrittura);
        Attivita esistente = trovaEsistente(id);
        if (!transizioneAmmessa(esistente.stato(), StatoAttivita.ANNULLATA)) {
            throw new IllegalStateException("Annullamento non ammesso");
        }
        String motivoPulito = pulisci(motivo);
        if (motivoPulito == null || motivoPulito.length() > 1000) {
            throw new ValidazioneException(List.of(new ErroreValidazione("motivo", "Motivo non valido")));
        }
        Attivita aggiornata = new Attivita(
                esistente.id(), esistente.idContatto(), esistente.titolo(), esistente.data(),
                esistente.ora(), esistente.descrizione(), esistente.note(), StatoAttivita.ANNULLATA, motivoPulito);
        archivio.put(id, aggiornata);
        return aggiornata;
    }

    @Override
    public List<Attivita> storico(UUID idContatto) {
        Objects.requireNonNull(idContatto, "idContatto obbligatorio");
        lanciaSePresente(erroreDaLanciareInLettura);
        return archivio.values().stream()
                .filter(a -> a.idContatto().equals(idContatto))
                .sorted(ORDINE_CRONOLOGICO)
                .toList();
    }

    @Override
    public List<ErroreValidazione> valida(DatiAttivita dati) {
        Objects.requireNonNull(dati, "dati obbligatori");
        if (erroriValidazioneForzati != null) {
            return erroriValidazioneForzati;
        }
        List<ErroreValidazione> errori = new ArrayList<>();
        String titolo = pulisci(dati.getTitolo());
        if (titolo == null) {
            errori.add(new ErroreValidazione("titolo", "Il titolo è obbligatorio."));
        } else if (titolo.length() > 100) {
            errori.add(new ErroreValidazione("titolo", "Al massimo 100 caratteri."));
        }
        String descrizione = pulisci(dati.getDescrizione());
        if (descrizione != null && descrizione.length() > 5000) {
            errori.add(new ErroreValidazione("descrizione", "Al massimo 5000 caratteri."));
        }
        String note = pulisci(dati.getNote());
        if (note != null && note.length() > 5000) {
            errori.add(new ErroreValidazione("note", "Al massimo 5000 caratteri."));
        }
        return List.copyOf(errori);
    }

    private Attivita trovaEsistente(UUID id) {
        Attivita esistente = archivio.get(id);
        if (esistente == null) {
            throw new IllegalArgumentException("Attività inesistente: " + id);
        }
        return esistente;
    }

    private static boolean transizioneAmmessa(StatoAttivita da, StatoAttivita a) {
        return switch (da) {
            case DA_FARE -> a == StatoAttivita.PARZIALE || a == StatoAttivita.COMPLETATA || a == StatoAttivita.ANNULLATA;
            case PARZIALE -> a == StatoAttivita.COMPLETATA || a == StatoAttivita.ANNULLATA;
            case COMPLETATA, ANNULLATA -> false;
        };
    }

    private static String pulisci(String valore) {
        if (valore == null) {
            return null;
        }
        String pulito = valore.strip();
        return pulito.isEmpty() ? null : pulito;
    }

    private static void lanciaSePresente(RuntimeException errore) {
        if (errore != null) {
            throw errore;
        }
    }
}
