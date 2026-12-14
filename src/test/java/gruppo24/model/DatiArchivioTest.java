package gruppo24.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * @brief Test della classe DatiArchivio: costruttore e getter delle tre liste.
 */
public class DatiArchivioTest {

    /**
     * @brief Le liste ricevute dal costruttore vengono restituite dai getter.
     */
    @Test
    public void testListePiene() {
        List<Aula> aule = new ArrayList<>();
        aule.add(new Aula("A01", "Aula Magna", Edificio.EDIFICIO_F, 0, 200));
        List<Docente> docenti = new ArrayList<>();
        docenti.add(new Docente("Mario", "Rossi", "m.rossi@unisa.it"));
        List<Prenotazione> prenotazioni = new ArrayList<>();

        DatiArchivio dati = new DatiArchivio(aule, docenti, prenotazioni);

        assertSame(aule, dati.getAule());
        assertSame(docenti, dati.getDocenti());
        assertSame(prenotazioni, dati.getPrenotazioni());
    }

    /**
     * @brief Se DatiArchivio riceve liste null, le sostituisce con liste vuote.
     */
    @Test
    public void testListeNull() {
        DatiArchivio dati = new DatiArchivio(null, null, null);

        assertNotNull(dati.getAule());
        assertNotNull(dati.getDocenti());
        assertNotNull(dati.getPrenotazioni());

        assertTrue(dati.getAule().isEmpty());
        assertTrue(dati.getDocenti().isEmpty());
        assertTrue(dati.getPrenotazioni().isEmpty());
    }
}
