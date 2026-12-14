package gruppo24.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit test per la classe {@link Docente}.
 */
class DocenteTest {

    private Docente docente;

    @BeforeEach
    void setUp() {
        docente = new Docente("Mario", "Rossi", "m.rossi@unisa.it");
    }

    // =========================================================================
    // 1. COSTRUTTORE 
    // =========================================================================

    @Test
    @DisplayName("Costruttore valido: inizializza correttamente nome, cognome ed e-mail")
    void testCostruttoreValido() {
        assertEquals("Mario", docente.getNome());
        assertEquals("Rossi", docente.getCognome());
        assertEquals("m.rossi@unisa.it", docente.getEmail());
    }

    // =========================================================================
    // 2. SETTER
    // =========================================================================

    @Test
    @DisplayName("Setter validi: aggiornano correttamente nome, cognome ed e-mail")
    void testSetterValidi() {
        docente.setNome("Luigi");
        docente.setCognome("Bianchi");
        docente.setEmail("l.bianchi@unisa.it");

        assertEquals("Luigi", docente.getNome());
        assertEquals("Bianchi", docente.getCognome());
        assertEquals("l.bianchi@unisa.it", docente.getEmail());
    }

    // =========================================================================
    // 3. EQUALS E HASHCODE
    // =========================================================================

    @Test
    @DisplayName("equals: riflessività, confronto con null e con tipo diverso")
    void testEqualsCasiBase() {
        assertTrue(docente.equals(docente));
        assertFalse(docente.equals(null));
        assertFalse(docente.equals("m.rossi@unisa.it"));
    }

    @Test
    @DisplayName("equals e hashCode: stessa e-mail implica uguaglianza logica e stesso hash")
    void testEqualsEHashCodeStessaEmail() {
        Docente altro = new Docente("Marco", "Verdi", "m.rossi@unisa.it");

        assertEquals(docente, altro);
        assertEquals(altro, docente);
        assertEquals(docente.hashCode(), altro.hashCode());
    }

    @Test
    @DisplayName("equals e hashCode: confronto case-insensitive sull'e-mail")
    void testEqualsEHashCodeCaseInsensitive() {
        Docente maiuscolo = new Docente("Mario", "Rossi", "M.ROSSI@UNISA.IT");

        assertEquals(docente, maiuscolo);
        assertEquals(docente.hashCode(), maiuscolo.hashCode());
    }

    @Test
    @DisplayName("equals: e-mail diverse implicano docenti diversi")
    void testEqualsEmailDiverse() {
        Docente diverso = new Docente("Mario", "Rossi", "mario.rossi@unisa.it");

        assertNotEquals(docente, diverso);
    }
}