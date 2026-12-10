package it.mpelettrica.mplan.core.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.mpelettrica.mplan.api.DatiContatto;
import it.mpelettrica.mplan.api.ErroreValidazione;
import it.mpelettrica.mplan.api.TipoContatto;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("ValidatoreContatto (DAT.1, DAT.5)")
class ValidatoreContattoTest {

    private final ValidatoreContatto validatore = new ValidatoreContatto();

    private static DatiContatto conNome(String nome) {
        DatiContatto dati = new DatiContatto();
        dati.setNome(nome);
        return dati;
    }

    private List<String> campiConErrore(DatiContatto dati) {
        return validatore.valida(dati).stream().map(ErroreValidazione::campo).toList();
    }

    @Test
    @DisplayName("accetta un contatto completo e valido")
    void accettaContattoCompleto() {
        DatiContatto dati = conNome("Mario");
        dati.setCognome("Rossi");
        dati.setIndirizzo("Via Roma 1, Mantova");
        dati.setTelefoni(List.of("+39 333 1234567", "+390376123456"));
        dati.setCodiceFiscale("RSSMRA80A01E897X");
        dati.setPartitaIva("01234567890");
        dati.setTipo(TipoContatto.PRIVATO);
        assertTrue(validatore.valida(dati).isEmpty());
    }

    @Test
    @DisplayName("per creare un contatto basta il nome, il tipo è facoltativo")
    void bastaIlNome() {
        assertTrue(validatore.valida(conNome("Cantiere Via Verdi")).isEmpty());
    }

    @Test
    @DisplayName("rifiuta dati null")
    void rifiutaDatiNull() {
        assertThrows(NullPointerException.class, () -> validatore.valida(null));
    }

    @Test
    @DisplayName("la lista degli errori non è modificabile")
    void erroriNonModificabili() {
        List<ErroreValidazione> errori = validatore.valida(conNome(null));
        assertThrows(UnsupportedOperationException.class, errori::clear);
    }

    @Nested
    @DisplayName("nome, cognome e indirizzo (DAT.1.1-DAT.1.3)")
    class Testi {

        @ParameterizedTest
        @ValueSource(strings = {"", "   "})
        @DisplayName("rifiuta il nome vuoto o di soli spazi")
        void rifiutaNomeVuoto(String nome) {
            assertEquals(List.of(new ErroreValidazione("nome", "Nome: campo obbligatorio")),
                    validatore.valida(conNome(nome)));
        }

        @Test
        @DisplayName("rifiuta il nome assente")
        void rifiutaNomeAssente() {
            assertEquals(List.of("nome"), campiConErrore(conNome(null)));
        }

        @Test
        @DisplayName("accetta il nome di 100 caratteri e rifiuta quello di 101")
        void limiteNome() {
            assertTrue(validatore.valida(conNome("a".repeat(100))).isEmpty());
            assertEquals(List.of(new ErroreValidazione("nome", "Nome: al massimo 100 caratteri")),
                    validatore.valida(conNome("a".repeat(101))));
        }

        @Test
        @DisplayName("accetta il cognome di 100 caratteri e rifiuta quello di 101")
        void limiteCognome() {
            DatiContatto dati = conNome("Mario");
            dati.setCognome("b".repeat(100));
            assertTrue(validatore.valida(dati).isEmpty());
            dati.setCognome("b".repeat(101));
            assertEquals(List.of("cognome"), campiConErrore(dati));
        }

        @Test
        @DisplayName("accetta l'indirizzo di 200 caratteri e rifiuta quello di 201")
        void limiteIndirizzo() {
            DatiContatto dati = conNome("Mario");
            dati.setIndirizzo("c".repeat(200));
            assertTrue(validatore.valida(dati).isEmpty());
            dati.setIndirizzo("c".repeat(201));
            assertEquals(List.of("indirizzo"), campiConErrore(dati));
        }

        @Test
        @DisplayName("segnala insieme gli errori di più campi")
        void segnalaPiuCampi() {
            DatiContatto dati = conNome(" ");
            dati.setCognome("b".repeat(101));
            dati.setIndirizzo("c".repeat(201));
            dati.setPartitaIva("123");
            assertEquals(List.of("nome", "cognome", "indirizzo", "partitaIva"), campiConErrore(dati));
        }
    }

    @Nested
    @DisplayName("telefoni (DAT.1.4)")
    class Telefoni {

        private List<ErroreValidazione> conTelefoni(String... telefoni) {
            DatiContatto dati = conNome("Mario");
            dati.setTelefoni(Arrays.asList(telefoni));
            return validatore.valida(dati);
        }

        @ParameterizedTest
        @ValueSource(strings = {"+123456", "+123456789012345", "+39 0376 123456", " +39 333 1234567 "})
        @DisplayName("accetta numeri con + e da 6 a 15 cifre, spazi ammessi")
        void accettaNumeriValidi(String numero) {
            assertTrue(conTelefoni(numero).isEmpty());
        }

        @ParameterizedTest
        @ValueSource(strings = {"+12345", "+1234567890123456", "3331234567", "+39-333-1234567",
            "+39 333 12a4567", "++39333123456"})
        @DisplayName("rifiuta numeri senza +, troppo corti, troppo lunghi o con altri caratteri")
        void rifiutaNumeriNonValidi(String numero) {
            List<ErroreValidazione> errori = conTelefoni(numero);
            assertEquals(1, errori.size());
            assertEquals("telefoni", errori.get(0).campo());
            assertTrue(errori.get(0).motivo().contains(numero.strip()));
        }

        @Test
        @DisplayName("rifiuta un numero vuoto nella lista")
        void rifiutaNumeroVuoto() {
            assertEquals(List.of(new ErroreValidazione("telefoni", "Telefono: il numero non può essere vuoto")),
                    conTelefoni("  "));
        }

        @Test
        @DisplayName("rifiuta lo stesso numero ripetuto, anche se scritto con spazi diversi")
        void rifiutaNumeroRipetuto() {
            List<ErroreValidazione> errori = conTelefoni("+39 333 1234567", "+393331234567");
            assertEquals(List.of(new ErroreValidazione("telefoni",
                    "Telefono \"+393331234567\": numero ripetuto")), errori);
        }

        @Test
        @DisplayName("segnala un errore per ogni numero non valido")
        void unErrorePerNumero() {
            assertEquals(4, conTelefoni("123", "+39 1", "+390376123456", "+390376123456", "+39 1 2").size());
        }

        @Test
        @DisplayName("accetta la lista vuota")
        void accettaNessunTelefono() {
            assertTrue(conTelefoni().isEmpty());
        }
    }

    @Nested
    @DisplayName("codice fiscale e partita IVA per un privato o senza tipo (DAT.1.5, DAT.1.6)")
    class DatiFiscaliPrivato {

        private List<String> campi(TipoContatto tipo, String codiceFiscale, String partitaIva) {
            DatiContatto dati = conNome("Mario");
            dati.setTipo(tipo);
            dati.setCodiceFiscale(codiceFiscale);
            dati.setPartitaIva(partitaIva);
            return campiConErrore(dati);
        }

        @ParameterizedTest
        @ValueSource(strings = {"RSSMRA80A01E897X", "rssmra80a01e897x", "01234567890", " RSSMRA80A01E897X "})
        @DisplayName("accetta 16 caratteri alfanumerici oppure 11 cifre")
        void accettaCodiceFiscale(String codiceFiscale) {
            assertEquals(List.of(), campi(TipoContatto.PRIVATO, codiceFiscale, null));
            assertEquals(List.of(), campi(null, codiceFiscale, null));
        }

        @ParameterizedTest
        @ValueSource(strings = {"RSSMRA80A01E897", "RSSMRA80A01E897XY", "0123456789A", "RSSMRA80A01E897-"})
        @DisplayName("rifiuta un codice fiscale di formato errato")
        void rifiutaCodiceFiscale(String codiceFiscale) {
            assertEquals(List.of("codiceFiscale"), campi(TipoContatto.PRIVATO, codiceFiscale, null));
        }

        @ParameterizedTest
        @ValueSource(strings = {"0123456789", "012345678901", "0123456789A"})
        @DisplayName("rifiuta una partita IVA che non è di 11 cifre")
        void rifiutaPartitaIva(String partitaIva) {
            assertEquals(List.of("partitaIva"), campi(null, null, partitaIva));
        }

        @Test
        @DisplayName("per un privato codice fiscale e partita IVA possono essere diversi")
        void privatoConDatiDiversi() {
            assertEquals(List.of(), campi(TipoContatto.PRIVATO, "RSSMRA80A01E897X", "01234567890"));
        }

        @Test
        @DisplayName("codice fiscale e partita IVA vuoti sono ammessi")
        void datiFiscaliVuoti() {
            assertEquals(List.of(), campi(TipoContatto.PRIVATO, "  ", ""));
        }
    }

    @Nested
    @DisplayName("codice fiscale e partita IVA per un'azienda (DAT.1.5, DAT.1.6)")
    class DatiFiscaliAzienda {

        private List<ErroreValidazione> azienda(String codiceFiscale, String partitaIva) {
            DatiContatto dati = conNome("Elettrica Srl");
            dati.setTipo(TipoContatto.AZIENDA);
            dati.setCodiceFiscale(codiceFiscale);
            dati.setPartitaIva(partitaIva);
            return validatore.valida(dati);
        }

        @Test
        @DisplayName("accetta codice fiscale e partita IVA uguali di 11 cifre")
        void accettaDatiCoincidenti() {
            assertTrue(azienda("01234567890", " 01234567890 ").isEmpty());
        }

        @Test
        @DisplayName("accetta uno solo dei due campi compilato")
        void accettaUnSoloCampo() {
            assertTrue(azienda("01234567890", null).isEmpty());
            assertTrue(azienda(null, "01234567890").isEmpty());
        }

        @Test
        @DisplayName("rifiuta un codice fiscale di 16 caratteri")
        void rifiutaCodiceFiscaleDaPersona() {
            List<ErroreValidazione> errori = azienda("RSSMRA80A01E897X", null);
            assertEquals(List.of(new ErroreValidazione("codiceFiscale",
                    "Codice fiscale: 11 cifre per un'azienda")), errori);
        }

        @Test
        @DisplayName("rifiuta codice fiscale e partita IVA diversi")
        void rifiutaDatiDiversi() {
            assertEquals(List.of(new ErroreValidazione("partitaIva",
                    "Per un'azienda codice fiscale e partita IVA devono coincidere")),
                    azienda("01234567890", "09876543210"));
        }

        @Test
        @DisplayName("rifiuta una partita IVA di formato errato senza segnalare anche l'incoerenza")
        void partitaIvaErrata() {
            assertEquals(List.of(new ErroreValidazione("partitaIva", "Partita IVA: 11 cifre")),
                    azienda("01234567890", "123"));
        }
    }
}
