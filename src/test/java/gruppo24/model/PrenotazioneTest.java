package gruppo24.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Test di unità per {@link Prenotazione}.
 *
 * Prenotazione è una classe "semplice" (dati + qualche regola), quindi qui i test sono
 * brevi e indipendenti dal gestore. Le date sono FISSE (a differenza di
 * GestorePrenotazioniTest) perché nessuno dei metodi testati guarda l'orologio: la data
 * di riferimento viene sempre passata come parametro.
 *
 * Gli strumenti JUnit usati sono gli stessi spiegati in GestorePrenotazioniTest
 * (@Test, @BeforeEach, assertEquals, assertTrue...). In più:
 *   - assertSame(a,b)     : verifica che siano LO STESSO oggetto in memoria (non solo uguali).
 *   - assertNotEquals(a,b): verifica che siano diversi.
 */
class PrenotazioneTest {

    private static final LocalDate DATA = LocalDate.of(2027, 1, 11); // un lunedì feriale
    private static final LocalTime INIZIO = LocalTime.of(9, 30);
    private static final LocalTime FINE = LocalTime.of(11, 30);

    private Aula aula;
    private Docente docente;
    private Prenotazione p; // prenotazione "standard" 09:30-11:30 usata dalla maggior parte dei test

    /** Rieseguito prima di ogni test: crea una prenotazione pulita con codice 7 e SERIE-2. */
    @BeforeEach
    void setUp() {
        aula = new Aula("A01", "Aula A01", Edificio.EDIFICIO_A, 0, 100);
        docente = new Docente("Mario", "Rossi", "mrossi@unisa.it");
        p = new Prenotazione(7, DATA, INIZIO, FINE, docente, TipoAttivita.Seminario, "IDS", aula, "SERIE-2");
    }

    // ==================================================================
    // COSTRUTTORE E GETTER
    // ==================================================================

    @Test
    @DisplayName("I getter restituiscono i valori passati al costruttore")
    void getter() {
        // Ogni getter deve restituire esattamente ciò che è stato messo nel costruttore.
        // È il test più "banale", ma protegge da errori di battitura (es. campi scambiati).
        assertEquals(7, p.getCodice());
        assertEquals(DATA, p.getData());
        assertEquals(INIZIO, p.getOraInizio());
        assertEquals(FINE, p.getOraFine());
        assertSame(docente, p.getDocente());   // stesso oggetto, non una copia
        assertEquals(TipoAttivita.Seminario, p.getTipoAttivita());
        assertEquals("IDS", p.getDenominazione());
        assertSame(aula, p.getAula());
        assertEquals("SERIE-2", p.getIdSerie());
    }

    @Test
    @DisplayName("Una prenotazione singola ha idSerie nullo")
    void idSerieNulloPerSingola() {
        // Convenzione del progetto: idSerie == null significa "prenotazione singola".
        // La GUI si basa su questo per abilitare/disabilitare "Cancella Future Serie".
        Prenotazione singola = new Prenotazione(1, DATA, INIZIO, FINE, docente, TipoAttivita.Lezione, "IDS", aula,
                null);
        assertNull(singola.getIdSerie());
    }

    // ==================================================================
    // isFutura: serve a cancellaFutureDellaSerie
    // ==================================================================

    @Test
    @DisplayName("isFutura: vera solo se la data è strettamente successiva al riferimento")
    void isFutura() {
        // Tre casi: riferimento il giorno prima (la prenotazione è futura), lo stesso giorno
        // (NON futura: "dopo" è stretto) e il giorno dopo (nel passato).
        assertTrue(p.isFutura(DATA.minusDays(1)));
        assertFalse(p.isFutura(DATA));
        assertFalse(p.isFutura(DATA.plusDays(1)));
    }

    // ==================================================================
    // isConclusa: confronto con un momento preciso (data + ora)
    // ==================================================================

    @Test
    @DisplayName("isConclusa: giorno precedente al riferimento -> conclusa")
    void isConclusa_giornoPrecedente() {
        // Se "adesso" è il giorno dopo (anche a mezzanotte), la prenotazione è finita.
        assertTrue(p.isConclusa(DATA.plusDays(1).atTime(0, 0)));
    }

    @Test
    @DisplayName("isConclusa: giorno successivo al riferimento -> non conclusa")
    void isConclusa_giornoSuccessivo() {
        // Se "adesso" è il giorno prima (anche alle 23:59), non è ancora iniziata.
        assertFalse(p.isConclusa(DATA.minusDays(1).atTime(23, 59)));
    }

    @Test
    @DisplayName("isConclusa: stesso giorno, dipende dall'ora di fine")
    void isConclusa_stessoGiorno() {
        assertFalse(p.isConclusa(LocalDateTime.of(DATA, LocalTime.of(10, 0))));  // in corso
        assertFalse(p.isConclusa(LocalDateTime.of(DATA, LocalTime.of(11, 29)))); // un minuto prima della fine
        assertTrue(p.isConclusa(LocalDateTime.of(DATA, FINE)));                  // esattamente alle 11:30: conclusa
        assertTrue(p.isConclusa(LocalDateTime.of(DATA, LocalTime.of(15, 0))));   // dopo la fine
    }

    // ==================================================================
    // siSovrappone: il cuore del controllo conflitti
    // Intervalli semiaperti [inizio, fine): l'ora di fine è ESCLUSA.
    // La prenotazione di riferimento è sempre 09:30-11:30 del giorno DATA.
    // ==================================================================

    @Test
    @DisplayName("siSovrappone: stessa fascia, parziale, contenuta o contenente -> true")
    void siSovrappone_casiPositivi() {
        assertTrue(p.siSovrappone(DATA, INIZIO, FINE));                               // identica
        assertTrue(p.siSovrappone(DATA, LocalTime.of(8, 30), LocalTime.of(10, 30)));  // si accavalla sull'inizio
        assertTrue(p.siSovrappone(DATA, LocalTime.of(10, 30), LocalTime.of(12, 30))); // si accavalla sulla fine
        assertTrue(p.siSovrappone(DATA, LocalTime.of(10, 30), LocalTime.of(11, 30))); // contenuta dentro
        assertTrue(p.siSovrappone(DATA, LocalTime.of(8, 30), LocalTime.of(13, 30)));  // contiene la prenotazione
    }

    @Test
    @DisplayName("siSovrappone: fasce adiacenti (fine esclusa) -> false")
    void siSovrappone_adiacenti() {
        // Il caso più delicato: si "toccano" solo in un istante, ma non si sovrappongono.
        assertFalse(p.siSovrappone(DATA, LocalTime.of(8, 30), INIZIO));  // finisce quando inizia la prenotazione
        assertFalse(p.siSovrappone(DATA, FINE, LocalTime.of(13, 30)));   // inizia quando finisce la prenotazione
    }

    @Test
    @DisplayName("siSovrappone: fasce completamente separate -> false")
    void siSovrappone_separate() {
        assertFalse(p.siSovrappone(DATA, LocalTime.of(14, 30), LocalTime.of(16, 30))); // nel pomeriggio
        assertFalse(p.siSovrappone(DATA, LocalTime.of(8, 30), LocalTime.of(9, 0)));    // molto prima
    }

    @Test
    @DisplayName("siSovrappone: data diversa -> false anche con la stessa fascia")
    void siSovrappone_dataDiversa() {
        // Stesso orario ma in un altro giorno: non c'è mai sovrapposizione.
        assertFalse(p.siSovrappone(DATA.plusDays(1), INIZIO, FINE));
        assertFalse(p.siSovrappone(DATA.minusWeeks(1), INIZIO, FINE));
    }

    // ==================================================================
    // isGiornoChiuso (metodo statico: si chiama su Prenotazione, non su un oggetto)
    // ==================================================================

    @Test
    @DisplayName("isGiornoChiuso: la domenica le aule sono chiuse")
    void isGiornoChiuso_domenica() {
        assertTrue(Prenotazione.isGiornoChiuso(LocalDate.of(2027, 1, 3)));
        assertTrue(Prenotazione.isGiornoChiuso(LocalDate.of(2027, 1, 10)));
    }

    @Test
    @DisplayName("isGiornoChiuso: festività nazionali a data fissa")
    void isGiornoChiuso_festivitaFisse() {
        // Coppie {mese, giorno}: Capodanno, Epifania, 25 aprile, 1 maggio, 2 giugno,
        // Ferragosto, Ognissanti, Immacolata, Natale, Santo Stefano.
        int[][] festivi = { { 1, 1 }, { 1, 6 }, { 4, 25 }, { 5, 1 }, { 6, 2 }, { 8, 15 }, { 11, 1 }, { 12, 8 },
                { 12, 25 }, { 12, 26 } };
        // Controlliamo ogni festività per ogni anno dal 2026 al 2030.
        for (int anno = 2026; anno <= 2030; anno++) {
            for (int[] f : festivi) {
                LocalDate d = LocalDate.of(anno, f[0], f[1]);
                // Il terzo argomento è il messaggio mostrato se il test fallisce: dice QUALE data.
                assertTrue(Prenotazione.isGiornoChiuso(d), "Dovrebbe essere chiuso il " + d);
            }
        }
    }

    @Test
    @DisplayName("isGiornoChiuso: lunedì di Pasqua dal 2026 al 2030")
    void isGiornoChiuso_pasquetta() {
        // La Pasquetta cambia ogni anno, quindi nel codice è una lista esplicita per il 2026-2030.
        LocalDate[] pasquette = { LocalDate.of(2026, 4, 6), LocalDate.of(2027, 3, 29), LocalDate.of(2028, 4, 17),
                LocalDate.of(2029, 4, 2), LocalDate.of(2030, 4, 22) };
        for (LocalDate d : pasquette) {
            assertTrue(Prenotazione.isGiornoChiuso(d), "Dovrebbe essere chiuso il " + d);
        }
    }

    @Test
    @DisplayName("isGiornoChiuso: giorni feriali e sabato sono aperti")
    void isGiornoChiuso_giorniAperti() {
        // Controprova: il metodo non deve dichiarare chiusi giorni normali.
        assertFalse(Prenotazione.isGiornoChiuso(LocalDate.of(2027, 1, 11)));  // lunedì
        assertFalse(Prenotazione.isGiornoChiuso(LocalDate.of(2026, 12, 15))); // martedì
        assertFalse(Prenotazione.isGiornoChiuso(LocalDate.of(2027, 1, 2)));   // sabato (aperto!)
        assertFalse(Prenotazione.isGiornoChiuso(LocalDate.of(2027, 3, 30)));  // il giorno dopo Pasquetta
    }

    @Test
    @DisplayName("isGiornoChiuso: data nulla -> false")
    void isGiornoChiuso_null() {
        // Il metodo è difensivo: con null non lancia NullPointerException, risponde false.
        assertFalse(Prenotazione.isGiornoChiuso(null));
    }

    // ==================================================================
    // equals / hashCode
    // Due prenotazioni sono "uguali" se hanno lo stesso CODICE, qualunque sia il resto.
    // È importante perché le liste e le mappe usano equals/hashCode per confrontare gli oggetti.
    // ==================================================================

    @Test
    @DisplayName("equals: uguali se hanno lo stesso codice, qualunque sia il resto")
    void equals_stessoCodice() {
        // Un'altra prenotazione con codice 7 ma TUTTO il resto diverso.
        Prenotazione altra = new Prenotazione(7, DATA.plusDays(3), LocalTime.of(14, 30), LocalTime.of(15, 30),
                new Docente("Luca", "Bianchi", "lbianchi@unisa.it"), TipoAttivita.Esame, "ASD",
                new Aula("B12", "Aula B12", Edificio.EDIFICIO_B, 1, 50), null);

        assertEquals(p, altra);
        // Contratto di Java: oggetti uguali devono avere lo stesso hashCode.
        assertEquals(p.hashCode(), altra.hashCode());
    }

    @Test
    @DisplayName("equals: codici diversi -> diverse anche con tutti gli altri campi uguali")
    void equals_codiceDiverso() {
        // Tutti i campi identici tranne il codice (8 invece di 7): non sono la stessa prenotazione.
        Prenotazione altra = new Prenotazione(8, DATA, INIZIO, FINE, docente, TipoAttivita.Seminario, "IDS", aula,
                "SERIE-2");
        assertNotEquals(p, altra);
    }

    @Test
    @DisplayName("equals: riflessiva, null e oggetti di altro tipo")
    void equals_casiParticolari() {
        assertEquals(p, p);                 // un oggetto è sempre uguale a sé stesso
        assertNotEquals(null, p);           // mai uguale a null
        assertNotEquals("prenotazione", p); // mai uguale a un oggetto di un'altra classe
    }
}
