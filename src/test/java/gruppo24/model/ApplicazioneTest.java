package gruppo24.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import gruppo24.exception.AulaInUsoException;
import gruppo24.exception.DocenteInUsoException;
import gruppo24.exception.ElementoDuplicatoException;
import gruppo24.exception.ElementoNonTrovatoException;
import gruppo24.exception.SovrapposizioneAulaException;
import gruppo24.exception.SovrapposizioneDocenteException;
import gruppo24.exception.SovrapposizioneException;

/**
 * Test di integrazione per la facade {@link Applicazione} e l'intero livello Model.
 */
class ApplicazioneTest {

    /**
     * Percorso del file di archivio usato da {@link Archivio}.
     * Allineare questa costante al percorso definito in Archivio.java prima di eseguire.
     */
    private static final String PERCORSO_ARCHIVIO = "archivio.txt";

    private Applicazione app;
    private Aula aulaA1;
    private Aula aulaB2;
    private Docente docRossi;
    private Docente docBianchi;

    @BeforeEach
    void setUp() {
        pulisciFileArchivio();
        app = new Applicazione();
        aulaA1 = new Aula("A1", "Aula Magna", Edificio.EDIFICIO_F, 0, 200);
        aulaB2 = new Aula("B2", "Laboratorio Informatica", Edificio.EDIFICIO_F3, 1, 50);
        docRossi = new Docente("Mario", "Rossi", "mrossi@unisa.it");
        docBianchi = new Docente("Anna", "Bianchi", "abianchi@unisa.it");
    }

    @AfterEach
    void tearDown() {
        pulisciFileArchivio();
    }

    private void pulisciFileArchivio() {
        try {
            Files.deleteIfExists(Paths.get(PERCORSO_ARCHIVIO));
        } catch (IOException ignored) {
            // Ignora eventuali errori di pulizia tra un test e l'altro
        }
    }

    // =========================================================================
    // 1. AVVIO E PERSISTENZA SU FILE (RF-PER-01, RF-PER-02, RNF-04)
    // =========================================================================

    @Test
    @DisplayName("avvia: senza file esistente parte a vuoto senza sollevare eccezioni")
    void testAvvioSenzaFile() throws Exception {
        app.avvia();

        assertTrue(app.getTutteAule().isEmpty());
        assertTrue(app.getTuttiDocentiOrdinati().isEmpty());
        assertTrue(app.getPrenotazioniOrdinate(true).isEmpty());
    }

    @Test
    @DisplayName("persistenza: le modifiche vengono salvate su file e ricaricate da una nuova istanza")
    void testPersistenzaSalvataggioERicaricamento() throws Exception {
        app.inserisciAula(aulaA1);
        app.inserisciDocente(docRossi);
        LocalDate data = LocalDate.of(2026, 12, 15);
        app.inserisciPrenotazioneSingola(
                aulaA1, docRossi, TipoAttivita.Lezione, "Ingegneria del Software",
                data, LocalTime.of(8, 30), LocalTime.of(10, 30));

        int codiceInserito = app.getPrenotazioniOrdinate(true).get(0).getCodice();

        // Nuova istanza di Applicazione che ricarica dal file salvato
        Applicazione nuovaApp = new Applicazione();
        nuovaApp.avvia();

        assertEquals(1, nuovaApp.getTutteAule().size());
        assertEquals("A1", nuovaApp.cercaAulaPerCodice("A1").getCodice());
        assertEquals(Edificio.EDIFICIO_F, nuovaApp.cercaAulaPerCodice("A1").getEdificio());
        assertEquals(1, nuovaApp.getTuttiDocentiOrdinati().size());
        assertEquals("mrossi@unisa.it", nuovaApp.cercaDocentePerEmail("mrossi@unisa.it").getEmail());
        assertEquals(1, nuovaApp.getPrenotazioniOrdinate(true).size());
        assertEquals(codiceInserito, nuovaApp.getPrenotazioniOrdinate(true).get(0).getCodice());
    }

    // =========================================================================
    // 2. GESTIONE AULE E DOCENTI TRAMITE FACADE (RF-AUL-*, RF-DOC-*)
    // =========================================================================

    @Test
    @DisplayName("aule: inserimento, duplicati, modifica e ricerche")
    void testGestioneAule() throws Exception {
        app.inserisciAula(aulaA1);
        app.inserisciAula(aulaB2);

        assertThrows(ElementoDuplicatoException.class,
                () -> app.inserisciAula(new Aula("A1", "Duplicata", Edificio.EDIFICIO_E, 1, 30)));

        app.modificaAula("B2", new Aula("B2", "Lab Reti", Edificio.EDIFICIO_F3, 1, 60));
        assertEquals("Lab Reti", app.cercaAulaPerCodice("B2").getNome());
        assertEquals(Edificio.EDIFICIO_F3, app.cercaAulaPerCodice("B2").getEdificio());
        assertEquals(1, app.cercaAulePerCapienzaMinima(100).size());
        assertEquals(1, app.cercaAulePerNome("Lab").size());

        assertThrows(ElementoNonTrovatoException.class, () -> app.cercaAulaPerCodice("INESISTENTE"));
    }

    @Test
    @DisplayName("docenti: inserimento, ordinamento, cambio e-mail e duplicati")
    void testGestioneDocenti() throws Exception {
        app.inserisciDocente(docRossi);
        app.inserisciDocente(docBianchi);

        List<Docente> ordinati = app.getTuttiDocentiOrdinati();
        assertEquals(2, ordinati.size());
        assertEquals("Bianchi", ordinati.get(0).getCognome());
        assertEquals("Rossi", ordinati.get(1).getCognome());

        // Cambio e-mail verso indirizzo già occupato
        assertThrows(ElementoDuplicatoException.class,
                () -> app.modificaDocente("mrossi@unisa.it", new Docente("Antonio", "Bianchi", "abianchi@unisa.it")));

        // Cambio e-mail valido
        app.modificaDocente("mrossi@unisa.it", new Docente("Paolo", "Rossi", "prossi@unisa.it"));
        assertNotNull(app.cercaDocentePerEmail("prossi@unisa.it"));
        assertEquals(1, app.cercaDocentiPerCognome("ros").size());
    }

    // =========================================================================
    // 3. PRENOTAZIONI, SOVRAPPOSIZIONI E DISPONIBILITÀ (RF-PRC-*, RNF-05, RNF-06)
    // =========================================================================

    @Test
    @DisplayName("prenotazioni singole: controllo disponibilità e blocco sovrapposizioni aula/docente")
    void testPrenotazioniSingoleESovrapposizioni() throws Exception {
        app.inserisciAula(aulaA1);
        app.inserisciAula(aulaB2);
        app.inserisciDocente(docRossi);
        app.inserisciDocente(docBianchi);

        LocalDate data = LocalDate.of(2026, 12, 16);
        app.inserisciPrenotazioneSingola(
                aulaA1, docRossi, TipoAttivita.Lezione, "Analisi I",
                data, LocalTime.of(8, 30), LocalTime.of(10, 30));

        // Nella fascia 09:30-11:30 resta libera solo B2
        List<Aula> libere = app.auleDisponibili(data, LocalTime.of(9, 30), LocalTime.of(11, 30));
        assertEquals(1, libere.size());
        assertEquals("B2", libere.get(0).getCodice());

        // Conflitto stessa aula (RNF-05)
        assertThrows(SovrapposizioneAulaException.class, () -> app.inserisciPrenotazioneSingola(
                aulaA1, docBianchi, TipoAttivita.Esame, "Fisica",
                data, LocalTime.of(9, 30), LocalTime.of(11, 30)));

        // Conflitto stesso docente su aula diversa (RNF-06)
        assertThrows(SovrapposizioneDocenteException.class, () -> app.inserisciPrenotazioneSingola(
                aulaB2, docRossi, TipoAttivita.Seminario, "Seminario AI",
                data, LocalTime.of(9, 30), LocalTime.of(10, 30)));
    }

    @Test
    @DisplayName("prenotazione ricorrente: inserimento serie e rifiuto atomico su conflitto parziale")
    void testPrenotazioneRicorrenteAtomicita() throws Exception {
        app.inserisciAula(aulaA1);
        app.inserisciDocente(docRossi);
        app.inserisciDocente(docBianchi);

        // Occupa la seconda settimana (22 dicembre)
        app.inserisciPrenotazioneSingola(
                aulaA1, docBianchi, TipoAttivita.Esame, "Appello",
                LocalDate.of(2026, 12, 22), LocalTime.of(14, 30), LocalTime.of(16, 30));

        // Serie su 3 martedì (15, 22, 29 dicembre): deve fallire atomicamente senza inserire neanche il 15 o il 29
        assertThrows(SovrapposizioneException.class, () -> app.inserisciPrenotazioneRicorrente(
                aulaA1, docRossi, TipoAttivita.Lezione, "Programmazione",
                LocalDate.of(2026, 12, 15), LocalTime.of(14, 30), LocalTime.of(16, 30),
                LocalDate.of(2026, 12, 29)));
        assertEquals(1, app.getPrenotazioniOrdinate(true).size());

        // Serie su 3 mercoledì liberi (16, 23, 30 dicembre): inserisce tutte e 3 le occorrenze
        app.inserisciPrenotazioneRicorrente(
                aulaA1, docRossi, TipoAttivita.Lezione, "Programmazione",
                LocalDate.of(2026, 12, 16), LocalTime.of(14, 30), LocalTime.of(16, 30),
                LocalDate.of(2026, 12, 30));

        List<Prenotazione> serie = app.filtraPrenotazioniPerDocente("mrossi@unisa.it", true);
        assertEquals(3, serie.size());
        assertNotNull(serie.get(0).getIdSerie());
    }

    // =========================================================================
    // 4. CONSULTAZIONE, FILTRI E CANCELLAZIONE SERIE (RF-PRG-*)
    // =========================================================================

    @Test
    @DisplayName("filtri e cancellazione occorrenze future di una serie ricorrente")
    void testFiltriECancellazioneSerie() throws Exception {
        app.inserisciAula(aulaA1);
        app.inserisciAula(aulaB2);
        app.inserisciDocente(docRossi);
        app.inserisciDocente(docBianchi);

        app.inserisciPrenotazioneRicorrente(
                aulaA1, docRossi, TipoAttivita.Lezione, "Basi di Dati",
                LocalDate.of(2026, 12, 17), LocalTime.of(8, 30), LocalTime.of(10, 30),
                LocalDate.of(2026, 12, 31));

        app.inserisciPrenotazioneSingola(
                aulaB2, docBianchi, TipoAttivita.Esame, "Sistemi Operativi",
                LocalDate.of(2026, 12, 18), LocalTime.of(14, 30), LocalTime.of(16, 30));

        // Ordinamento crescente vs decrescente
        List<Prenotazione> cresc = app.getPrenotazioniOrdinate(true);
        List<Prenotazione> decresc = app.getPrenotazioniOrdinate(false);
        assertEquals(4, cresc.size());
        assertEquals(cresc.get(0).getData(), decresc.get(3).getData());

        // Filtri per aula, docente e combinato
        List<Prenotazione> perAula = app.filtraPrenotazioniPerAula("A1", true);
        assertEquals(3, perAula.size());
        assertEquals(1, app.filtraPrenotazioniPerDocente("abianchi@unisa.it", true).size());
        assertEquals(3, app.filtraPrenotazioni("A1", "mrossi@unisa.it", true).size());
        assertThrows(ElementoNonTrovatoException.class, () -> app.filtraPrenotazioniPerAula("NO", true));

        // Anteprima e cancellazione future dopo il 17 dicembre (rimuove 24 e 31, lascia il 17)
        String idSerie = perAula.get(0).getIdSerie();
        List<Prenotazione> future = app.getFutureDellaSerie(idSerie, LocalDate.of(2026, 12, 17));
        assertEquals(2, future.size());

        app.cancellaFutureDellaSerie(idSerie, LocalDate.of(2026, 12, 17));
        assertEquals(2, app.getPrenotazioniOrdinate(true).size());

        app.cancellaFutureDellaSerie(idSerie, LocalDate.of(2026, 12, 24));
        assertEquals(2, app.getPrenotazioniOrdinate(true).size());
    }

    // =========================================================================
    // 5. INTEGRITÀ REFERENZIALE SU ELIMINAZIONE AULA E DOCENTE (Test n. 3)
    // =========================================================================

    @Test
    @DisplayName("integrità referenziale: blocca eliminazione di aula/docente con prenotazioni e sblocca dopo cancellazione")
    void testIntegritaReferenzialeEliminazione() throws Exception {
        app.inserisciAula(aulaA1);
        app.inserisciDocente(docRossi);

        app.inserisciPrenotazioneSingola(
                aulaA1, docRossi, TipoAttivita.Lezione, "Reti",
                LocalDate.of(2026, 12, 18), LocalTime.of(11, 30), LocalTime.of(13, 30));

        int codicePrenotazione = app.getPrenotazioniOrdinate(true).get(0).getCodice();

        // Tentativo di eliminazione con prenotazione attiva -> rifiutato
        assertThrows(DocenteInUsoException.class, () -> app.eliminaDocente("mrossi@unisa.it"));
        assertThrows(AulaInUsoException.class, () -> app.eliminaAula("A1"));
        assertFalse(app.getTuttiDocentiOrdinati().isEmpty());
        assertFalse(app.getTutteAule().isEmpty());

        // Cancellazione della prenotazione -> sblocca entrambe le eliminazioni e salva su file
        app.cancellaPrenotazione(codicePrenotazione);
        app.eliminaDocente("mrossi@unisa.it");
        app.eliminaAula("A1");

        assertTrue(app.getTuttiDocentiOrdinati().isEmpty());
        assertTrue(app.getTutteAule().isEmpty());

        // Verifica che anche il file su disco rifletta le eliminazioni
        Applicazione verificaArchivio = new Applicazione();
        verificaArchivio.avvia();
        assertTrue(verificaArchivio.getTuttiDocentiOrdinati().isEmpty());
        assertTrue(verificaArchivio.getTutteAule().isEmpty());
    }
}