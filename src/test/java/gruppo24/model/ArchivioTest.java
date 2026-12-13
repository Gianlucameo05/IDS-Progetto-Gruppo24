package gruppo24.model;

import static org.junit.jupiter.api.Assertions.*;
import java.io.File;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;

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

    /**
     * @brief Salva 2 aule, 2 docenti e 2 prenotazioni, le ricarica dal file
     *        e controlla che siano tornate uguali (RF-PER-01, RF-PER-02).
     */
    @Test
    public void testSalvaECarica() throws ErroreArchivioException {
        // ===== 1. Preparazione dei dati =====
        Aula aula1 = new Aula("A01", "Aula Magna", Edificio.EDIFICIO_F, 0, 200);
        Aula aula2 = new Aula("B12", "Laboratorio Info", Edificio.EDIFICIO_F2, 1, 45);

        Docente docente1 = new Docente("Mario", "Rossi", "m.rossi@unisa.it");
        Docente docente2 = new Docente("Anna", "Bianchi", "a.bianchi@unisa.it");

        // Una prenotazione singola (idSerie null) e una di una serie ricorrente (idSerie "SERIE-1")
        Prenotazione singola = new Prenotazione(1, LocalDate.of(2026, 12, 10),
                LocalTime.of(9, 0), LocalTime.of(11, 0),
                docente1, TipoAttivita.Lezione, "Ingegneria del Software", aula1, null);
        Prenotazione ricorrente = new Prenotazione(2, LocalDate.of(2026, 12, 11),
                LocalTime.of(14, 0), LocalTime.of(16, 0),
                docente2, TipoAttivita.Esame, "Algoritmi", aula2, "SERIE-1");

        List<Aula> aule = new ArrayList<>();
        aule.add(aula1);
        aule.add(aula2);

        List<Docente> docenti = new ArrayList<>();
        docenti.add(docente1);
        docenti.add(docente2);

        List<Prenotazione> prenotazioni = new ArrayList<>();
        prenotazioni.add(singola);
        prenotazioni.add(ricorrente);

        // ===== 2. Salvataggio e ricaricamento =====
        archivio.salva(aule, docenti, prenotazioni);
        DatiArchivio dati = archivio.carica();

        // ===== 3. Controlli =====
        // Il numero di elementi letti è uguale a quello salvato
        assertEquals(2, dati.getAule().size());
        assertEquals(2, dati.getDocenti().size());
        assertEquals(2, dati.getPrenotazioni().size());

        // Tutti i campi della prima aula sono stati riletti correttamente
        Aula aulaLetta = dati.getAule().get(0);
        assertEquals("A01", aulaLetta.getCodice());
        assertEquals("Aula Magna", aulaLetta.getNome());
        assertEquals(Edificio.EDIFICIO_F, aulaLetta.getEdificio());
        assertEquals(0, aulaLetta.getPiano());
        assertEquals(200, aulaLetta.getCapienza());

        // Tutti i campi del primo docente sono stati riletti correttamente
        Docente docenteLetto = dati.getDocenti().get(0);
        assertEquals("Mario", docenteLetto.getNome());
        assertEquals("Rossi", docenteLetto.getCognome());
        assertEquals("m.rossi@unisa.it", docenteLetto.getEmail());

        // Prenotazione singola: tutti i campi, e idSerie torna null
        Prenotazione singolaLetta = dati.getPrenotazioni().get(0);
        assertEquals(1, singolaLetta.getCodice());
        assertEquals(LocalDate.of(2026, 12, 10), singolaLetta.getData());
        assertEquals(LocalTime.of(9, 0), singolaLetta.getOraInizio());
        assertEquals(LocalTime.of(11, 0), singolaLetta.getOraFine());
        assertEquals(TipoAttivita.Lezione, singolaLetta.getTipoAttivita());
        assertEquals("Ingegneria del Software", singolaLetta.getDenominazione());
        assertNull(singolaLetta.getIdSerie());

        // Prenotazione ricorrente: l'idSerie viene riletto
        Prenotazione ricorrenteLetta = dati.getPrenotazioni().get(1);
        assertEquals("SERIE-1", ricorrenteLetta.getIdSerie());

        // Ogni prenotazione punta agli STESSI oggetti Aula e Docente presenti nelle liste lette
        assertSame(dati.getAule().get(0), singolaLetta.getAula());
        assertSame(dati.getDocenti().get(0), singolaLetta.getDocente());
        assertSame(dati.getAule().get(1), ricorrenteLetta.getAula());
        assertSame(dati.getDocenti().get(1), ricorrenteLetta.getDocente());
    }

    /**
     * @brief Se nel file una capienza non è un numero, carica() lancia ErroreArchivioException (RNF-04).
     */
    @Test
    public void testCaricaCapienzaNonNumerica() throws IOException {
        // Si scrive a mano un file con la capienza "abc" al posto di un numero
        List<String> righe = Arrays.asList(
                "[AULE]",
                "codice; nome; edificio; piano; capienza",
                "A01;Aula Magna;EDIFICIO_F;0;abc");
        Files.write(fileProva.toPath(), righe, StandardCharsets.UTF_8);

        // carica() deve accorgersi dell'errore e lanciare ErroreArchivioException
        assertThrows(ErroreArchivioException.class, () -> archivio.carica());
    }

    /**
     * @brief Se una prenotazione si riferisce a un'aula che non esiste nel file,
     *        carica() lancia ErroreArchivioException (RNF-04).
     */
    @Test
    public void testCaricaPrenotazioneConAulaInesistente() throws IOException {
        // Nel file c'è solo l'aula A01, ma la prenotazione si riferisce all'aula Z99
        List<String> righe = Arrays.asList(
                "[AULE]",
                "codice; nome; edificio; piano; capienza",
                "A01;Aula Magna;EDIFICIO_F;0;200",
                "[DOCENTI]",
                "nome; cognome; email",
                "Mario;Rossi;m.rossi@unisa.it",
                "[PRENOTAZIONI]",
                "codice; codiceAula; emailDocente; tipoAttivita; denominazione; data; oraInizio; oraFine; idSerie",
                "1;Z99;m.rossi@unisa.it;Lezione;Algoritmi;2026-12-10;09:00;11:00;");
        Files.write(fileProva.toPath(), righe, StandardCharsets.UTF_8);

        assertThrows(ErroreArchivioException.class, () -> archivio.carica());
    }

    /**
     * @brief Se il file non si può scrivere (cartella inesistente),
     *        salva() lancia ErroreArchivioException (RF-PER-01).
     */
    @Test
    public void testSalvaPercorsoNonValido() {
        // Archivio che punta a un file dentro una cartella che non esiste
        Archivio archivioNonValido = new Archivio(new File("target/cartella_inesistente/archivio.txt"));

        // Anche con liste vuote, il file non si può creare: salva() deve lanciare ErroreArchivioException
        assertThrows(ErroreArchivioException.class,
                () -> archivioNonValido.salva(new ArrayList<>(), new ArrayList<>(), new ArrayList<>()));
    }

    /**
     * @brief Se nel file una prenotazione ha una data impossibile,
     *        carica() lancia ErroreArchivioException (RNF-04).
     */
    @Test
    public void testCaricaDataNonValida() throws IOException {
        // La data 2026-13-45 non esiste (mese 13, giorno 45)
        List<String> righe = Arrays.asList(
                "[AULE]",
                "codice; nome; edificio; piano; capienza",
                "A01;Aula Magna;EDIFICIO_F;0;200",
                "[DOCENTI]",
                "nome; cognome; email",
                "Mario;Rossi;m.rossi@unisa.it",
                "[PRENOTAZIONI]",
                "codice; codiceAula; emailDocente; tipoAttivita; denominazione; data; oraInizio; oraFine; idSerie",
                "1;A01;m.rossi@unisa.it;Lezione;Algoritmi;2026-13-45;09:00;11:00;");
        Files.write(fileProva.toPath(), righe, StandardCharsets.UTF_8);

        assertThrows(ErroreArchivioException.class, () -> archivio.carica());
    }

    /**
     * @brief Se nel file un'aula ha un edificio che non esiste, carica() lancia ErroreArchivioException (RNF-04).
     */
    @Test
    public void testCaricaEdificioNonValido() throws IOException {
        // EDIFICIO_Z non è tra gli edifici previsti
        List<String> righe = Arrays.asList(
                "[AULE]",
                "codice; nome; edificio; piano; capienza",
                "A01;Aula Magna;EDIFICIO_Z;0;200");
        Files.write(fileProva.toPath(), righe, StandardCharsets.UTF_8);

        assertThrows(ErroreArchivioException.class, () -> archivio.carica());
    }
}