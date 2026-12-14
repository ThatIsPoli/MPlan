package it.mpelettrica.mplan.ui.testsupport;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import it.mpelettrica.mplan.api.Contatto;
import it.mpelettrica.mplan.api.ContattoService;
import it.mpelettrica.mplan.api.DatiContatto;
import it.mpelettrica.mplan.api.ErroreValidazione;
import it.mpelettrica.mplan.api.TipoContatto;
import it.mpelettrica.mplan.api.ValidazioneException;

/**
 * Test stub in memoria per {@link ContattoService} (test top-down di {@code mplan-ui-vaadin}).
 */
public final class ContattoServiceStub implements ContattoService {

    private static final Comparator<Contatto> ORDINE_RUBRICA = Comparator
            .comparing((Contatto c) -> c.nome().toLowerCase(Locale.ROOT))
            .thenComparing(c -> c.cognome() == null ? 1 : 0)
            .thenComparing(c -> c.cognome() == null ? "" : c.cognome().toLowerCase(Locale.ROOT));

    private final Map<UUID, Contatto> archivio = new LinkedHashMap<>();

    private RuntimeException erroreDaLanciareInLettura;

    private RuntimeException erroreDaLanciareInScrittura;

    private List<ErroreValidazione> erroriValidazioneForzati;

    public Contatto aggiungiDiretto(Contatto contatto) {
        archivio.put(contatto.id(), contatto);
        return contatto;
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
    public List<Contatto> elenca() {
        lanciaSePresente(erroreDaLanciareInLettura);
        return archivio.values().stream().sorted(ORDINE_RUBRICA).toList();
    }

    @Override
    public Optional<Contatto> trova(UUID id) {
        Objects.requireNonNull(id, "id obbligatorio");
        lanciaSePresente(erroreDaLanciareInLettura);
        return Optional.ofNullable(archivio.get(id));
    }

    @Override
    public Contatto crea(DatiContatto dati) {
        Objects.requireNonNull(dati, "dati obbligatori");
        lanciaSePresente(erroreDaLanciareInScrittura);
        List<ErroreValidazione> errori = valida(dati);
        if (!errori.isEmpty()) {
            throw new ValidazioneException(errori);
        }
        Contatto creato = costruisci(UUID.randomUUID(), dati);
        archivio.put(creato.id(), creato);
        return creato;
    }

    @Override
    public Contatto modifica(UUID id, DatiContatto dati) {
        Objects.requireNonNull(id, "id obbligatorio");
        Objects.requireNonNull(dati, "dati obbligatori");
        lanciaSePresente(erroreDaLanciareInScrittura);
        if (!archivio.containsKey(id)) {
            throw new IllegalArgumentException("Contatto inesistente: " + id);
        }
        List<ErroreValidazione> errori = valida(dati);
        if (!errori.isEmpty()) {
            throw new ValidazioneException(errori);
        }
        Contatto aggiornato = costruisci(id, dati);
        archivio.put(id, aggiornato);
        return aggiornato;
    }

    @Override
    public List<ErroreValidazione> valida(DatiContatto dati) {
        Objects.requireNonNull(dati, "dati obbligatori");
        if (erroriValidazioneForzati != null) {
            return erroriValidazioneForzati;
        }
        List<ErroreValidazione> errori = new ArrayList<>();
        String nome = pulisci(dati.getNome());
        if (nome == null) {
            errori.add(new ErroreValidazione("nome", "Il nome è obbligatorio."));
        } else if (nome.length() > 100) {
            errori.add(new ErroreValidazione("nome", "Al massimo 100 caratteri."));
        }
        String cognome = pulisci(dati.getCognome());
        if (cognome != null && cognome.length() > 100) {
            errori.add(new ErroreValidazione("cognome", "Al massimo 100 caratteri."));
        }
        String indirizzo = pulisci(dati.getIndirizzo());
        if (indirizzo != null && indirizzo.length() > 200) {
            errori.add(new ErroreValidazione("indirizzo", "Al massimo 200 caratteri."));
        }
        validaTelefoni(dati.getTelefoni(), errori);
        validaDatiFiscali(dati, errori);
        return List.copyOf(errori);
    }

    private static void validaTelefoni(List<String> telefoni, List<ErroreValidazione> errori) {
        List<String> visti = new ArrayList<>();
        for (String numero : telefoni) {
            String pulito = pulisci(numero);
            if (pulito == null) {
                errori.add(new ErroreValidazione("telefoni", "Telefono: il numero non può essere vuoto"));
                continue;
            }
            String compatto = pulito.replace(" ", "");
            if (!compatto.matches("\\+[0-9]{6,15}")) {
                errori.add(new ErroreValidazione(
                        "telefoni",
                        "Telefono \"" + pulito + "\": prefisso con + e da 6 a 15 cifre, solo numeri e spazi"));
                continue;
            }
            if (visti.contains(compatto)) {
                errori.add(new ErroreValidazione(
                        "telefoni",
                        "Telefono \"" + pulito + "\": numero ripetuto"));
            } else {
                visti.add(compatto);
            }
        }
    }

    private static void validaDatiFiscali(DatiContatto dati, List<ErroreValidazione> errori) {
        String cf = pulisci(dati.getCodiceFiscale());
        String piva = pulisci(dati.getPartitaIva());
        if (dati.getTipo() == TipoContatto.AZIENDA) {
            if (cf != null && !cf.matches("[0-9]{11}")) {
                errori.add(new ErroreValidazione("codiceFiscale", "Codice fiscale: 11 cifre per un'azienda"));
            }
            if (piva != null && !piva.matches("[0-9]{11}")) {
                errori.add(new ErroreValidazione("partitaIva", "Partita IVA: 11 cifre"));
            }
            if (cf != null && piva != null && piva.matches("[0-9]{11}") && !cf.equalsIgnoreCase(piva)) {
                errori.add(new ErroreValidazione(
                        "partitaIva", "Per un'azienda codice fiscale e partita IVA devono coincidere"));
            }
        } else {
            if (cf != null && !cf.matches("[A-Za-z0-9]{16}|[0-9]{11}")) {
                errori.add(new ErroreValidazione(
                        "codiceFiscale", "Codice fiscale: 16 caratteri alfanumerici oppure 11 cifre"));
            }
            if (piva != null && !piva.matches("[0-9]{11}")) {
                errori.add(new ErroreValidazione("partitaIva", "Partita IVA: 11 cifre"));
            }
        }
    }

    private static Contatto costruisci(UUID id, DatiContatto dati) {
        String cf = pulisci(dati.getCodiceFiscale());
        if (cf != null) {
            cf = cf.toUpperCase(Locale.ROOT);
        }
        String piva = pulisci(dati.getPartitaIva());
        if (dati.getTipo() == TipoContatto.AZIENDA) {
            if (cf == null && piva != null) {
                cf = piva;
            } else if (piva == null && cf != null) {
                piva = cf;
            }
        }
        List<String> telefoni = dati.getTelefoni().stream()
                .map(ContattoServiceStub::pulisci)
                .filter(Objects::nonNull)
                .toList();
        return new Contatto(
                id,
                pulisci(dati.getNome()),
                pulisci(dati.getCognome()),
                pulisci(dati.getIndirizzo()),
                telefoni,
                cf,
                piva,
                dati.getTipo());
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
