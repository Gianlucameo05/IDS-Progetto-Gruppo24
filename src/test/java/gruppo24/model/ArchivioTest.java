package gruppo24.model;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import gruppo24.exception.ErroreArchivioException;

/**
 * @brief Test delle classi Archivio e DatiArchivio.
 */
public class ArchivioTest {

    private File fileProva;
    private Archivio archivio;

    /**
     * @brief Eseguito prima di ogni test: prepara un archivio su un file di prova.
     */
    @BeforeEach
    public void setUp() {
        // Il file di prova sta nella cartella target, così il vero archivio.txt non viene toccato
        fileProva = new File("target/archivio_test.txt");
        // Ogni test parte senza file, così i test non si influenzano tra loro
        fileProva.delete();
        archivio = new Archivio(fileProva);
    }

    /**
     * @brief Eseguito dopo ogni test: cancella il file di prova.
     */
    @AfterEach
    public void tearDown() {
        fileProva.delete();
    }

    /**
     * @brief Se il file non esiste, carica() non lancia eccezioni e restituisce liste vuote (RNF-04).
     */
    @Test
    public void testCaricaFileInesistente() throws ErroreArchivioException {
        DatiArchivio dati = archivio.carica();

        assertTrue(dati.getAule().isEmpty());
        assertTrue(dati.getDocenti().isEmpty());
        assertTrue(dati.getPrenotazioni().isEmpty());
    }

    /**
     * @brief Se DatiArchivio riceve liste null, le sostituisce con liste vuote.
     */
    @Test
    public void testDatiArchivioConListeNull() {
        DatiArchivio dati = new DatiArchivio(null, null, null);

        assertNotNull(dati.getAule());
        assertNotNull(dati.getDocenti());
        assertNotNull(dati.getPrenotazioni());

        assertTrue(dati.getAule().isEmpty());
        assertTrue(dati.getDocenti().isEmpty());
        assertTrue(dati.getPrenotazioni().isEmpty());
    }
}