package gruppo24.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import gruppo24.exception.ElementoDuplicatoException;
import gruppo24.exception.ElementoNonTrovatoException;

/**
 * Unit test per la classe {@link GestoreDocenti}.
 */
class GestoreDocentiTest {

    private GestoreDocenti gestore;
    private Docente marioRossi;
    private Docente annaBianchi;
    private Docente luigiRossi;

    @BeforeEach
    void setUp() {
        gestore = new GestoreDocenti();
        marioRossi = new Docente("Mario", "Rossi", "mrossi@unisa.it");
        annaBianchi = new Docente("Anna", "Bianchi", "abianchi@unisa.it");
        luigiRossi = new Docente("Luigi", "Rossi", "lrossi@unisa.it");
    }

    // =========================================================================
    // 1. STATO INIZIALE E INSERIMENTO
    // =========================================================================

    @Test
    @DisplayName("Costruttore: inizializza il gestore con elenco vuoto")
    void testCostruttoreVuoto() {
        assertTrue(gestore.getTuttiOrdinati().isEmpty());
    }

    @Test
    @DisplayName("inserisci: aggiunge correttamente docenti con e-mail distinte")
    void testInserisciValido() throws ElementoDuplicatoException {
        gestore.inserisci(marioRossi);
        gestore.inserisci(annaBianchi);

        assertEquals(2, gestore.getTuttiOrdinati().size());
        assertEquals(marioRossi, gestore.cercaPerEmail("mrossi@unisa.it"));
        assertEquals(annaBianchi, gestore.cercaPerEmail("abianchi@unisa.it"));
    }

    @Test
    @DisplayName("inserisci: docente nullo lancia IllegalArgumentException")
    void testInserisciNull() {
        assertThrows(IllegalArgumentException.class, () -> gestore.inserisci(null));
    }

    @Test
    @DisplayName("inserisci: e-mail duplicata (anche case-insensitive o con spazi) lancia ElementoDuplicatoException")
    void testInserisciDuplicatoCaseInsensitive() throws ElementoDuplicatoException {
        gestore.inserisci(marioRossi);

        Docente duplicatoMaiuscolo = new Docente("Marco", "Rossi", "MROSSI@UNISA.IT");
        Docente duplicatoConSpazi = new Docente("Marco", "Rossi", "  mrossi@unisa.it  ");

        assertThrows(ElementoDuplicatoException.class, () -> gestore.inserisci(duplicatoMaiuscolo));
        assertThrows(ElementoDuplicatoException.class, () -> gestore.inserisci(duplicatoConSpazi));
        assertEquals(1, gestore.getTuttiOrdinati().size());
    }

    // =========================================================================
    // 2. MODIFICA
    // =========================================================================

    @Test
    @DisplayName("modifica: parametri nulli lanciano IllegalArgumentException")
    void testModificaParametriNull() {
        assertThrows(IllegalArgumentException.class, () -> gestore.modifica(null, marioRossi));
        assertThrows(IllegalArgumentException.class, () -> gestore.modifica("mrossi@unisa.it", null));
    }

    @Test
    @DisplayName("modifica: docente inesistente lancia ElementoNonTrovatoException")
    void testModificaNonTrovato() {
        assertThrows(ElementoNonTrovatoException.class,
                () -> gestore.modifica("inesistente@unisa.it", marioRossi));
    }

    @Test
    @DisplayName("modifica: aggiornamento anagrafica con stessa e-mail mantiene allineato il riferimento esistente")
    void testModificaStessaEmailInPlace() throws Exception {
        gestore.inserisci(marioRossi);

        Docente nuoviDati = new Docente("Marco", "Rossi", "MROSSI@UNISA.IT");
        gestore.modifica("mrossi@unisa.it", nuoviDati);

        Docente aggiornato = gestore.cercaPerEmail("mrossi@unisa.it");
        assertSame(marioRossi, aggiornato);
        assertEquals("Marco", aggiornato.getNome());
        assertEquals("Rossi", aggiornato.getCognome());
        assertEquals("MROSSI@UNISA.IT", aggiornato.getEmail());
    }

    @Test
    @DisplayName("modifica: cambio e-mail verso indirizzo libero reindicizza la chiave senza duplicati")
    void testModificaCambioEmailValido() throws Exception {
        gestore.inserisci(marioRossi);

        Docente nuoviDati = new Docente("Paolo", "Rossi", "prossi@unisa.it");
        gestore.modifica("mrossi@unisa.it", nuoviDati);

        assertNull(gestore.cercaPerEmail("mrossi@unisa.it"));
        Docente trovato = gestore.cercaPerEmail("prossi@unisa.it");
        assertNotNull(trovato);
        assertSame(marioRossi, trovato);
        assertEquals("Paolo", trovato.getNome());
        assertEquals("prossi@unisa.it", trovato.getEmail());
    }

    @Test
    @DisplayName("modifica: cambio e-mail verso indirizzo già occupato lancia ElementoDuplicatoException senza alterare i dati")
    void testModificaCambioEmailDuplicata() throws Exception {
        gestore.inserisci(marioRossi);
        gestore.inserisci(annaBianchi);

        Docente conflitto = new Docente("Antonio", "Bianchi", "ABIANCHI@UNISA.IT");
        assertThrows(ElementoDuplicatoException.class,
                () -> gestore.modifica("mrossi@unisa.it", conflitto));

        // Lo stato precedente resta intatto
        assertNotNull(gestore.cercaPerEmail("mrossi@unisa.it"));
        assertEquals("Mario", gestore.cercaPerEmail("mrossi@unisa.it").getNome());
    }

    // =========================================================================
    // 3. ELIMINAZIONE
    // =========================================================================

    @Test
    @DisplayName("elimina: rimuove il docente esistente in modo case-insensitive")
    void testEliminaValido() throws Exception {
        gestore.inserisci(marioRossi);
        gestore.inserisci(annaBianchi);

        gestore.elimina("  MROSSI@UNISA.IT ");

        assertNull(gestore.cercaPerEmail("mrossi@unisa.it"));
        assertEquals(1, gestore.getTuttiOrdinati().size());
    }

    @Test
    @DisplayName("elimina: e-mail nulla o inesistente lancia ElementoNonTrovatoException")
    void testEliminaNonTrovatoONull() {
        assertThrows(ElementoNonTrovatoException.class, () -> gestore.elimina(null));
        assertThrows(ElementoNonTrovatoException.class, () -> gestore.elimina("nessuno@unisa.it"));
    }

    // =========================================================================
    // 4. ORDINAMENTO E RICERCHE
    // =========================================================================

    @Test
    @DisplayName("getTuttiOrdinati: ordina alfabeticamente per cognome e poi per nome (case-insensitive)")
    void testGetTuttiOrdinati() throws ElementoDuplicatoException {
        Docente brunoBianchi = new Docente("bruno", "bianchi", "bbianchi@unisa.it");

        gestore.inserisci(marioRossi);
        gestore.inserisci(annaBianchi);
        gestore.inserisci(luigiRossi);
        gestore.inserisci(brunoBianchi);

        List<Docente> ordinati = gestore.getTuttiOrdinati();
        assertEquals(Arrays.asList(annaBianchi, brunoBianchi, luigiRossi, marioRossi), ordinati);

        // Verifica copia difensiva: modificare la lista restituita non altera il gestore
        ordinati.clear();
        assertEquals(4, gestore.getTuttiOrdinati().size());
    }

    @Test
    @DisplayName("cercaPerEmail: gestisce null, assenza, maiuscole/minuscole e spazi")
    void testCercaPerEmail() throws ElementoDuplicatoException {
        gestore.inserisci(marioRossi);

        assertNull(gestore.cercaPerEmail(null));
        assertNull(gestore.cercaPerEmail("nessuno@unisa.it"));
        assertEquals(marioRossi, gestore.cercaPerEmail("  MROSSI@unisa.it "));
    }

    @Test
    @DisplayName("cercaPerCognome: filtro parziale case-insensitive ordinato; null o vuoto restituisce tutti")
    void testCercaPerCognome() throws ElementoDuplicatoException {
        gestore.inserisci(marioRossi);
        gestore.inserisci(annaBianchi);
        gestore.inserisci(luigiRossi);

        // Sottostringa parziale case-insensitive -> risultato ordinato [Rossi Luigi, Rossi Mario]
        List<Docente> risultatiRossi = gestore.cercaPerCognome("  rOs ");
        assertEquals(Arrays.asList(luigiRossi, marioRossi), risultatiRossi);

        // Nessuna corrispondenza -> lista vuota
        assertTrue(gestore.cercaPerCognome("Verdi").isEmpty());

        // Null o vuoto -> elenco completo ordinato
        assertEquals(Arrays.asList(annaBianchi, luigiRossi, marioRossi), gestore.cercaPerCognome(null));
        assertEquals(Arrays.asList(annaBianchi, luigiRossi, marioRossi), gestore.cercaPerCognome("   "));
    }

    // =========================================================================
    // 5. CARICAMENTO DA ARCHIVIO
    // =========================================================================

    @Test
    @DisplayName("carica: sostituisce i dati precedenti ignorando eventuali elementi null")
    void testCarica() throws ElementoDuplicatoException {
        gestore.inserisci(marioRossi);

        gestore.carica(Arrays.asList(annaBianchi, null, luigiRossi));

        assertNull(gestore.cercaPerEmail("mrossi@unisa.it"));
        assertEquals(Arrays.asList(annaBianchi, luigiRossi), gestore.getTuttiOrdinati());

        // Caricamento di lista null svuota il gestore senza eccezioni
        gestore.carica(null);
        assertEquals(Collections.emptyList(), gestore.getTuttiOrdinati());
    }
}