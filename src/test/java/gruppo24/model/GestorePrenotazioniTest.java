package gruppo24.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import gruppo24.exception.*;

/**
 * @brief Suite di test unitari JUnit 5 per la classe {@link GestorePrenotazioni}.
 *
 * Verifica tutte le funzionalità del gestore: inserimento di prenotazioni singole
 * e ricorrenti, controllo delle sovrapposizioni su aula e docente,
 * validazione dei vincoli temporali (orari consentiti, date future, giorni chiusi),
 * consultazione ordinata, filtri, cancellazione singola/serie e riallineamento
 * dei contatori dopo il caricamento da archivio.
 */
class GestorePrenotazioniTest {

    // Orari "ai :30" perché validaOrario() accetta solo inizio/fine con minuti = 30,
    // tra le 08:30 (apertura) e le 19:30 (chiusura). I nomi indicano l'ora: H0930 = 09:30.
    private static final LocalTime H0830 = LocalTime.of(8, 30);
    private static final LocalTime H0930 = LocalTime.of(9, 30);
    private static final LocalTime H1030 = LocalTime.of(10, 30);
    private static final LocalTime H1130 = LocalTime.of(11, 30);
    private static final LocalTime H1230 = LocalTime.of(12, 30);
    private static final LocalTime H1330 = LocalTime.of(13, 30);
    private static final LocalTime H1830 = LocalTime.of(18, 30);
    private static final LocalTime H1930 = LocalTime.of(19, 30);

    // Oggetti di prova, ricreati da zero prima di ogni test.
    private GestorePrenotazioni gestore;
    private Aula a01;
    private Aula b12;
    private Docente rossi;
    private Docente bianchi;
    private LocalDate lunedi;

    /** Eseguito prima di ogni @Test: azzera lo stato così i test sono indipendenti. */
    @BeforeEach
    void setUp() {
        gestore = new GestorePrenotazioni();
        a01 = new Aula("A01", "Aula A01", Edificio.EDIFICIO_A, 0, 100);
        b12 = new Aula("B12", "Aula B12", Edificio.EDIFICIO_B, 1, 50);
        // Le email devono rispettare il formato [iniziale nome][cognome]@unisa.it
        rossi = new Docente("Mario", "Rossi", "mrossi@unisa.it");
        bianchi = new Docente("Luca", "Bianchi", "lbianchi@unisa.it");
        lunedi = primoLunediUtile();
    }

    // ==================================================================
    // METODI DI SUPPORTO (non sono test: servono a evitare ripetizioni)
    // ==================================================================

    /** Trova un lunedì tra circa 30 giorni tale che le 4 settimane successive siano tutte giorni aperti. */
    private static LocalDate primoLunediUtile() {
        LocalDate d = LocalDate.now().plusDays(30).with(TemporalAdjusters.nextOrSame(DayOfWeek.MONDAY));
        while (!quattroSettimaneLavorative(d)) {
            d = d.plusWeeks(1); // se capita una festività, scorriamo di una settimana
        }
        return d;
    }

    /** true se inizio, +1, +2 e +3 settimane non sono giorni di chiusura (domeniche/festivi). */
    private static boolean quattroSettimaneLavorative(LocalDate inizio) {
        for (int i = 0; i < 4; i++) {
            if (Prenotazione.isGiornoChiuso(inizio.plusWeeks(i))) {
                return false;
            }
        }
        return true;
    }

    /** Scorciatoia: inserisce una prenotazione singola di tipo Lezione "IDS". */
    private Prenotazione singola(Aula a, Docente d, LocalDate data, LocalTime in, LocalTime fin)
            throws SovrapposizioneException {
        return gestore.inserisciSingola(a, d, TipoAttivita.Lezione, "IDS", data, in, fin);
    }

    /** Scorciatoia: inserisce una serie settimanale 09:30-11:30 dalla data "prima" a "termine". */
    private List<Prenotazione> ricorrente(Aula a, Docente d, LocalDate prima, LocalDate termine)
            throws SovrapposizioneException {
        return gestore.inserisciRicorrente(a, d, TipoAttivita.Lezione, "IDS", prima, H0930, H1130, termine);
    }

    /** Estrae i soli codici da una lista di prenotazioni, per confrontare facilmente l'ordine. */
    private static List<Integer> codici(List<Prenotazione> lista) {
        List<Integer> r = new ArrayList<>();
        for (Prenotazione p : lista) {
            r.add(p.getCodice());
        }
        return r;
    }

    // ==================================================================
    // STATO INIZIALE
    // ==================================================================

    @Test
    @DisplayName("Un gestore nuovo non contiene prenotazioni")
    void gestoreNuovo_vuoto() {
        // Il costruttore deve partire da zero: nessuna prenotazione, in nessuna delle due viste.
        assertTrue(gestore.getTutte().isEmpty());
        assertTrue(gestore.getTutteOrdinate(true).isEmpty());
    }

    // ==================================================================
    // inserisciSingola
    // Casi: inserimento valido, conflitti (aula/docente), validazioni dei parametri.
    // ==================================================================

    @Test
    @DisplayName("inserisciSingola: crea la prenotazione con codice progressivo e idSerie nullo")
    void inserisciSingola_valida() throws Exception {
        // ACT: due inserimenti validi (aule e docenti diversi, quindi nessun conflitto)
        Prenotazione p1 = gestore.inserisciSingola(a01, rossi, TipoAttivita.Esame, "ASD", lunedi, H0930, H1130);
        Prenotazione p2 = singola(b12, bianchi, lunedi, H0930, H1130);

        // ASSERT: i codici sono progressivi a partire da 1...
        assertEquals(1, p1.getCodice());
        assertEquals(2, p2.getCodice());
        // ...una singola non appartiene a nessuna serie...
        assertNull(p1.getIdSerie());
        // ...e tutti i dati passati sono stati memorizzati senza alterazioni.
        assertEquals(a01, p1.getAula());
        assertEquals(rossi, p1.getDocente());
        assertEquals(TipoAttivita.Esame, p1.getTipoAttivita());
        assertEquals("ASD", p1.getDenominazione());
        assertEquals(lunedi, p1.getData());
        assertEquals(H0930, p1.getOraInizio());
        assertEquals(H1130, p1.getOraFine());
        assertEquals(2, gestore.getTutte().size());
    }

    @Test
    @DisplayName("Test 1 - fasce adiacenti nella stessa aula non si sovrappongono")
    void inserisciSingola_fasceAdiacenti() throws Exception {
        singola(a01, rossi, lunedi, H0930, H1130);
        // 11:30 è l'ora di FINE della prima e di INIZIO della seconda. L'intervallo è
        // semiaperto [inizio, fine): la fine è esclusa, quindi NON c'è conflitto.
        assertDoesNotThrow(() -> singola(a01, bianchi, lunedi, H1130, H1330));
        assertEquals(2, gestore.getTutte().size());
    }

    @Test
    @DisplayName("Test 1 - stessa aula con fascia sovrapposta: SovrapposizioneAulaException")
    void inserisciSingola_conflittoAula() throws Exception {
        singola(a01, rossi, lunedi, H0930, H1130);

        // Altro docente (Bianchi) ma stessa aula e fascia 10:30-12:30 che interseca 09:30-11:30:
        // deve scattare il conflitto d'AULA.
        SovrapposizioneAulaException ex = assertThrows(SovrapposizioneAulaException.class,
                () -> singola(a01, bianchi, lunedi, H1030, H1230));
        // Il messaggio deve indicare la data, così l'utente capisce quale conflitto c'è.
        assertTrue(ex.getMessage().contains(lunedi.toString()));
        // Il tentativo fallito non deve aver inserito nulla.
        assertEquals(1, gestore.getTutte().size());
    }

    @Test
    @DisplayName("Test 1 - stesso docente in un'altra aula con fascia sovrapposta: SovrapposizioneDocenteException")
    void inserisciSingola_conflittoDocente() throws Exception {
        singola(a01, rossi, lunedi, H0930, H1130);

        // Aula diversa (B12) ma stesso docente (Rossi) nella stessa fascia: conflitto di DOCENTE.
        SovrapposizioneDocenteException ex = assertThrows(SovrapposizioneDocenteException.class,
                () -> gestore.inserisciSingola(b12, rossi, TipoAttivita.Seminario, "AI", lunedi, H1030, H1230));
        assertTrue(ex.getMessage().contains(lunedi.toString()));
        assertEquals(1, gestore.getTutte().size());
    }

    @Test
    @DisplayName("Se aula e docente sono entrambi in conflitto viene segnalata l'aula")
    void inserisciSingola_conflittoAulaEDocente_vinceAula() throws Exception {
        singola(a01, rossi, lunedi, H0930, H1130);
        // Stessa aula E stesso docente: trovaConflitto() controlla prima l'aula, quindi vince lei.
        // Questo test "blocca" la priorità: se qualcuno la cambia per sbaglio, il test se ne accorge.
        assertThrows(SovrapposizioneAulaException.class, () -> singola(a01, rossi, lunedi, H1030, H1230));
    }

    @Test
    @DisplayName("Aula e docente diversi nella stessa fascia: nessun conflitto")
    void inserisciSingola_stessaFasciaRisorseDiverse() throws Exception {
        singola(a01, rossi, lunedi, H0930, H1130);
        // Controprova: la stessa fascia oraria è lecita se aula e docente sono diversi.
        // Serve a verificare che il gestore non rifiuti "troppo" (falsi positivi).
        assertDoesNotThrow(() -> singola(b12, bianchi, lunedi, H0930, H1130));
    }

    @Test
    @DisplayName("Stessa aula e stessa fascia in un giorno diverso: nessun conflitto")
    void inserisciSingola_giornoDiverso() throws Exception {
        singola(a01, rossi, lunedi, H0930, H1130);
        // Stessa aula, stesso docente, stesso orario ma una settimana dopo: nessun conflitto.
        assertDoesNotThrow(() -> singola(a01, rossi, lunedi.plusWeeks(1), H0930, H1130));
    }

    @Test
    @DisplayName("Un inserimento rifiutato per conflitto non consuma il codice progressivo")
    void inserisciSingola_conflittoNonConsumaCodice() throws Exception {
        singola(a01, rossi, lunedi, H0930, H1130);              // codice 1
        assertThrows(SovrapposizioneAulaException.class, () -> singola(a01, bianchi, lunedi, H0930, H1130));

        // Dopo un tentativo fallito il prossimo codice deve essere 2, non 3: non devono
        // esserci "buchi" nella numerazione (il codice si incrementa solo se si inserisce davvero).
        Prenotazione p = singola(b12, bianchi, lunedi, H0930, H1130);
        assertEquals(2, p.getCodice());
    }

    @Test
    @DisplayName("Orari limite consentiti (08:30-09:30 e 18:30-19:30) sono accettati")
    void inserisciSingola_orariLimiteValidi() {
        // Test "ai bordi": il primo slot possibile della giornata e l'ultimo devono funzionare.
        assertDoesNotThrow(() -> singola(a01, rossi, lunedi, H0830, H0930));
        assertDoesNotThrow(() -> singola(a01, rossi, lunedi, H1830, H1930));
    }

    @Test
    @DisplayName("inserisciSingola: parametri nulli o denominazione vuota -> IllegalArgumentException")
    void inserisciSingola_parametriNonValidi() {
        TipoAttivita t = TipoAttivita.Lezione;
        // Un assertThrows per ogni parametro, mettendo null un campo alla volta:
        // così se un controllo viene dimenticato nel codice, sappiamo esattamente quale.
        assertThrows(IllegalArgumentException.class,
                () -> gestore.inserisciSingola(null, rossi, t, "IDS", lunedi, H0930, H1130));   // aula
        assertThrows(IllegalArgumentException.class,
                () -> gestore.inserisciSingola(a01, null, t, "IDS", lunedi, H0930, H1130));     // docente
        assertThrows(IllegalArgumentException.class,
                () -> gestore.inserisciSingola(a01, rossi, null, "IDS", lunedi, H0930, H1130)); // tipo
        assertThrows(IllegalArgumentException.class,
                () -> gestore.inserisciSingola(a01, rossi, t, null, lunedi, H0930, H1130));     // denominazione null
        assertThrows(IllegalArgumentException.class,
                () -> gestore.inserisciSingola(a01, rossi, t, "   ", lunedi, H0930, H1130));    // denominazione solo spazi
        assertThrows(IllegalArgumentException.class,
                () -> gestore.inserisciSingola(a01, rossi, t, "IDS", null, H0930, H1130));      // data
        assertThrows(IllegalArgumentException.class,
                () -> gestore.inserisciSingola(a01, rossi, t, "IDS", lunedi, null, H1130));     // ora inizio
        assertThrows(IllegalArgumentException.class,
                () -> gestore.inserisciSingola(a01, rossi, t, "IDS", lunedi, H0930, null));     // ora fine
        // Nessuno dei tentativi falliti deve aver lasciato tracce.
        assertTrue(gestore.getTutte().isEmpty());
    }

    @Test
    @DisplayName("inserisciSingola: orario invertito o di durata zero -> IllegalArgumentException")
    void inserisciSingola_orarioIncoerente() {
        // Fine prima dell'inizio, e fine uguale all'inizio (durata zero): entrambi assurdi.
        assertThrows(IllegalArgumentException.class, () -> singola(a01, rossi, lunedi, H1130, H0930));
        assertThrows(IllegalArgumentException.class, () -> singola(a01, rossi, lunedi, H0930, H0930));
    }

    @Test
    @DisplayName("inserisciSingola: orari fuori fascia o non ai :30 -> IllegalArgumentException")
    void inserisciSingola_orarioFuoriRegole() {
        // Prima dell'apertura (08:30)
        assertThrows(IllegalArgumentException.class, () -> singola(a01, rossi, lunedi, LocalTime.of(8, 0), H0930));
        // Inizio dopo l'ultimo inizio consentito (18:30)
        assertThrows(IllegalArgumentException.class, () -> singola(a01, rossi, lunedi, H1930, LocalTime.of(20, 30)));
        // Fine dopo la chiusura (19:30)
        assertThrows(IllegalArgumentException.class, () -> singola(a01, rossi, lunedi, H1830, LocalTime.of(20, 30)));
        // Minuti diversi da :30 (inizio alle 09:00, poi fine alle 11:00)
        assertThrows(IllegalArgumentException.class, () -> singola(a01, rossi, lunedi, LocalTime.of(9, 0), H1030));
        assertThrows(IllegalArgumentException.class, () -> singola(a01, rossi, lunedi, H0930, LocalTime.of(11, 0)));
        assertTrue(gestore.getTutte().isEmpty());
    }

    @Test
    @DisplayName("inserisciSingola: data nel passato -> IllegalArgumentException")
    void inserisciSingola_dataPassata() {
        LocalDate ieri = LocalDate.now().minusDays(1);
        assertThrows(IllegalArgumentException.class, () -> singola(a01, rossi, ieri, H0930, H1130));
    }

    @Test
    @DisplayName("inserisciSingola: domenica -> IllegalArgumentException")
    void inserisciSingola_domenica() {
        LocalDate domenica = lunedi.minusDays(1); // il giorno prima di un lunedì è domenica
        assertEquals(DayOfWeek.SUNDAY, domenica.getDayOfWeek()); // controllo di sanità sul test stesso
        assertThrows(IllegalArgumentException.class, () -> singola(a01, rossi, domenica, H0930, H1130));
    }

    @Test
    @DisplayName("inserisciSingola: giorno festivo (Natale) -> IllegalArgumentException")
    void inserisciSingola_festivo() {
        // Prendiamo il prossimo 25 dicembre ancora nel futuro (altrimenti scatterebbe l'errore
        // "data passata" invece di quello "giorno chiuso" e il test proverebbe la cosa sbagliata).
        LocalDate natale = LocalDate.of(LocalDate.now().getYear(), 12, 25);
        if (!natale.isAfter(LocalDate.now().plusDays(1))) {
            natale = natale.plusYears(1);
        }
        final LocalDate giorno = natale; // le lambda richiedono variabili "final"
        assertThrows(IllegalArgumentException.class, () -> singola(a01, rossi, giorno, H0930, H1130));
    }

    // ==================================================================
    // inserisciRicorrente
    // Punto chiave: la regola "tutto o niente" (atomicità) della serie.
    // ==================================================================

    @Test
    @DisplayName("inserisciRicorrente: crea le occorrenze settimanali con lo stesso idSerie")
    void inserisciRicorrente_valida() throws Exception {
        // Da lunedì a lunedì+2 settimane inclusi = 3 occorrenze.
        List<Prenotazione> serie = ricorrente(a01, rossi, lunedi, lunedi.plusWeeks(2));

        assertEquals(3, serie.size());
        for (int i = 0; i < 3; i++) {
            Prenotazione p = serie.get(i);
            assertEquals(i + 1, p.getCodice());                 // codici consecutivi 1,2,3
            assertEquals(lunedi.plusWeeks(i), p.getData());     // una a settimana
            assertEquals(H0930, p.getOraInizio());              // stesso orario ogni volta
            assertEquals(H1130, p.getOraFine());
            assertEquals("SERIE-1", p.getIdSerie());            // stessa serie per tutte
            assertEquals(a01, p.getAula());
            assertEquals(rossi, p.getDocente());
        }
        assertEquals(3, gestore.getTutte().size());
    }

    @Test
    @DisplayName("inserisciRicorrente: ogni serie riceve un idSerie nuovo")
    void inserisciRicorrente_serieSuccessive() throws Exception {
        List<Prenotazione> s1 = ricorrente(a01, rossi, lunedi, lunedi.plusWeeks(1));
        List<Prenotazione> s2 = ricorrente(b12, bianchi, lunedi, lunedi.plusWeeks(1));

        assertEquals("SERIE-1", s1.get(0).getIdSerie());
        assertEquals("SERIE-2", s2.get(0).getIdSerie());
        // La prima serie ha usato i codici 1 e 2, quindi la seconda parte da 3.
        assertEquals(3, s2.get(0).getCodice());
    }

    @Test
    @DisplayName("inserisciRicorrente: la data termine è inclusa anche se non coincide con il giorno della settimana")
    void inserisciRicorrente_termineNonAllineato() throws Exception {
        // Termine = terzo lunedì + 3 giorni (un giovedì). Non esiste un quarto lunedì <= termine,
        // quindi le occorrenze sono comunque 3: l'ultima è il terzo lunedì.
        List<Prenotazione> serie = ricorrente(a01, rossi, lunedi, lunedi.plusWeeks(2).plusDays(3));
        assertEquals(3, serie.size());
        assertEquals(lunedi.plusWeeks(2), serie.get(2).getData());
    }

    @Test
    @DisplayName("inserisciRicorrente: termine uguale alla prima data -> una sola occorrenza")
    void inserisciRicorrente_unaOccorrenza() throws Exception {
        // Caso limite: la serie più corta possibile (il termine è incluso).
        List<Prenotazione> serie = ricorrente(a01, rossi, lunedi, lunedi);
        assertEquals(1, serie.size());
        assertEquals("SERIE-1", serie.get(0).getIdSerie());
    }

    @Test
    @DisplayName("Test 2 - conflitto d'aula su un'occorrenza: eccezione con la data e nessuna occorrenza inserita")
    void inserisciRicorrente_conflittoAula_atomico() throws Exception {
        LocalDate secondaData = lunedi.plusWeeks(1);
        // Prenotazione "ostacolo" che occupa l'aula solo nella seconda settimana.
        singola(a01, bianchi, secondaData, H0930, H1130);

        SovrapposizioneAulaException ex = assertThrows(SovrapposizioneAulaException.class,
                () -> ricorrente(a01, rossi, lunedi, lunedi.plusWeeks(2)));

        // Il messaggio elenca la data in conflitto...
        assertTrue(ex.getMessage().contains(secondaData.toString()));
        // ...e, soprattutto, ATOMICITÀ: nemmeno le occorrenze libere (prima e terza settimana)
        // sono state inserite. Resta solo l'ostacolo.
        assertEquals(1, gestore.getTutte().size());
    }

    @Test
    @DisplayName("Test 2 - rimosso il conflitto la serie viene inserita e riceve SERIE-1")
    void inserisciRicorrente_dopoRimozioneConflitto() throws Exception {
        Prenotazione ostacolo = singola(a01, bianchi, lunedi.plusWeeks(1), H0930, H1130); // codice 1
        assertThrows(SovrapposizioneAulaException.class,
                () -> ricorrente(a01, rossi, lunedi, lunedi.plusWeeks(2)));

        gestore.cancella(ostacolo.getCodice()); // tolgo il conflitto
        List<Prenotazione> serie = ricorrente(a01, rossi, lunedi, lunedi.plusWeeks(2));

        assertEquals(3, serie.size());
        // Il tentativo fallito NON ha consumato il numero di serie: la prima serie riuscita è SERIE-1.
        assertEquals("SERIE-1", serie.get(0).getIdSerie());
        // Il codice 1 era dell'ostacolo (ora cancellato), il fallimento non ha consumato codici:
        // la serie riceve 2, 3, 4.
        assertEquals(Arrays.asList(2, 3, 4), codici(serie));
    }

    @Test
    @DisplayName("inserisciRicorrente: conflitto di docente -> SovrapposizioneDocenteException, nulla inserito")
    void inserisciRicorrente_conflittoDocente_atomico() throws Exception {
        LocalDate terzaData = lunedi.plusWeeks(2);
        // Il docente Rossi è già impegnato in un'ALTRA aula (B12) nella terza settimana.
        singola(b12, rossi, terzaData, H1030, H1230);

        SovrapposizioneDocenteException ex = assertThrows(SovrapposizioneDocenteException.class,
                () -> ricorrente(a01, rossi, lunedi, lunedi.plusWeeks(2)));

        assertTrue(ex.getMessage().contains(terzaData.toString()));
        assertEquals(1, gestore.getTutte().size()); // di nuovo: nulla inserito
    }

    @Test
    @DisplayName("inserisciRicorrente: conflitti di aula e di docente su date diverse -> viene segnalata l'aula")
    void inserisciRicorrente_conflittiMisti_vinceAula() throws Exception {
        singola(a01, bianchi, lunedi.plusWeeks(1), H0930, H1130); // conflitto d'aula alla settimana 2
        singola(b12, rossi, lunedi.plusWeeks(2), H0930, H1130);   // conflitto di docente alla settimana 3

        // Quando ci sono entrambi i tipi di conflitto, il codice lancia prima quello d'aula.
        assertThrows(SovrapposizioneAulaException.class,
                () -> ricorrente(a01, rossi, lunedi, lunedi.plusWeeks(2)));
        assertEquals(2, gestore.getTutte().size());
    }

    @Test
    @DisplayName("inserisciRicorrente: serie che include una domenica -> IllegalArgumentException, nulla inserito")
    void inserisciRicorrente_conGiornoChiuso() {
        // Se la prima data è domenica, tutte le occorrenze cadono di domenica: serie rifiutata.
        LocalDate domenica = lunedi.minusDays(1);
        assertThrows(IllegalArgumentException.class, () -> ricorrente(a01, rossi, domenica, domenica.plusWeeks(2)));
        assertTrue(gestore.getTutte().isEmpty());
    }

    @Test
    @DisplayName("inserisciRicorrente: parametri non validi -> IllegalArgumentException")
    void inserisciRicorrente_parametriNonValidi() {
        TipoAttivita t = TipoAttivita.Lezione;
        LocalDate fine = lunedi.plusWeeks(2);

        // Come per la singola: un parametro alla volta messo a null/vuoto.
        assertThrows(IllegalArgumentException.class,
                () -> gestore.inserisciRicorrente(null, rossi, t, "IDS", lunedi, H0930, H1130, fine));  // aula
        assertThrows(IllegalArgumentException.class,
                () -> gestore.inserisciRicorrente(a01, null, t, "IDS", lunedi, H0930, H1130, fine));    // docente
        assertThrows(IllegalArgumentException.class,
                () -> gestore.inserisciRicorrente(a01, rossi, null, "IDS", lunedi, H0930, H1130, fine)); // tipo
        assertThrows(IllegalArgumentException.class,
                () -> gestore.inserisciRicorrente(a01, rossi, t, "", lunedi, H0930, H1130, fine));      // denominazione vuota
        assertThrows(IllegalArgumentException.class,
                () -> gestore.inserisciRicorrente(a01, rossi, t, null, lunedi, H0930, H1130, fine));    // denominazione null
        assertThrows(IllegalArgumentException.class,
                () -> gestore.inserisciRicorrente(a01, rossi, t, "IDS", null, H0930, H1130, fine));     // prima data
        assertThrows(IllegalArgumentException.class,
                () -> gestore.inserisciRicorrente(a01, rossi, t, "IDS", lunedi, H0930, H1130, null));   // termine
        assertThrows(IllegalArgumentException.class,
                () -> gestore.inserisciRicorrente(a01, rossi, t, "IDS", lunedi, null, H1130, fine));    // ora inizio
        assertThrows(IllegalArgumentException.class,
                () -> gestore.inserisciRicorrente(a01, rossi, t, "IDS", lunedi, H0930, null, fine));    // ora fine
        assertTrue(gestore.getTutte().isEmpty());
    }

    @Test
    @DisplayName("inserisciRicorrente: dataTermine precedente alla prima occorrenza -> IllegalArgumentException")
    void inserisciRicorrente_termineAntecedente() {
        // Un termine prima dell'inizio non ha senso (la serie sarebbe vuota).
        assertThrows(IllegalArgumentException.class, () -> ricorrente(a01, rossi, lunedi, lunedi.minusDays(1)));
    }

    @Test
    @DisplayName("inserisciRicorrente: orario non valido -> IllegalArgumentException")
    void inserisciRicorrente_orarioNonValido() {
        // Orario invertito...
        assertThrows(IllegalArgumentException.class,
                () -> gestore.inserisciRicorrente(a01, rossi, TipoAttivita.Lezione, "IDS", lunedi, H1130, H0930,
                        lunedi.plusWeeks(1)));
        // ...e minuti non ai :30.
        assertThrows(IllegalArgumentException.class,
                () -> gestore.inserisciRicorrente(a01, rossi, TipoAttivita.Lezione, "IDS", lunedi,
                        LocalTime.of(9, 0), H1030, lunedi.plusWeeks(1)));
    }

    @Test
    @DisplayName("inserisciRicorrente: prima occorrenza nel passato -> IllegalArgumentException")
    void inserisciRicorrente_dataPassata() {
        LocalDate ieri = LocalDate.now().minusDays(1);
        assertThrows(IllegalArgumentException.class, () -> ricorrente(a01, rossi, ieri, ieri.plusWeeks(2)));
    }

    // ==================================================================
    // cancella
    // ==================================================================

    @Test
    @DisplayName("cancella: rimuove la prenotazione indicata")
    void cancella_esistente() throws Exception {
        Prenotazione p1 = singola(a01, rossi, lunedi, H0930, H1130);
        Prenotazione p2 = singola(b12, bianchi, lunedi, H0930, H1130);

        gestore.cancella(p1.getCodice());

        // Resta solo p2 (equals di Prenotazione confronta il codice).
        assertEquals(Collections.singletonList(p2), gestore.getTutte());
    }

    @Test
    @DisplayName("cancella: libera la fascia, che torna prenotabile")
    void cancella_liberaLaFascia() throws Exception {
        Prenotazione p = singola(a01, rossi, lunedi, H0930, H1130);
        gestore.cancella(p.getCodice());
        // Dopo la cancellazione la stessa aula nella stessa fascia è di nuovo libera.
        assertDoesNotThrow(() -> singola(a01, bianchi, lunedi, H0930, H1130));
    }

    @Test
    @DisplayName("cancella: codice inesistente o già cancellato -> ElementoNonTrovatoException")
    void cancella_inesistente() throws Exception {
        assertThrows(ElementoNonTrovatoException.class, () -> gestore.cancella(99));

        // Anche cancellare due volte lo stesso codice è un errore la seconda volta.
        Prenotazione p = singola(a01, rossi, lunedi, H0930, H1130);
        gestore.cancella(p.getCodice());
        assertThrows(ElementoNonTrovatoException.class, () -> gestore.cancella(p.getCodice()));
    }

    // ==================================================================
    // cancellaFutureDellaSerie
    // ==================================================================

    @Test
    @DisplayName("Test 2 - cancellaFutureDellaSerie elimina solo le occorrenze successive al riferimento")
    void cancellaFuture_soloFuture() throws Exception {
        List<Prenotazione> serie = ricorrente(a01, rossi, lunedi, lunedi.plusWeeks(2));

        // Riferimento = martedì della prima settimana: la prima occorrenza (lunedì) è passata,
        // la seconda e la terza sono future.
        int rimosse = gestore.cancellaFutureDellaSerie("SERIE-1", lunedi.plusDays(2));

        assertEquals(2, rimosse);
        // Resta solo la prima occorrenza.
        assertEquals(Collections.singletonList(serie.get(0)), gestore.getTutte());
    }

    @Test
    @DisplayName("cancellaFutureDellaSerie: l'occorrenza alla data di riferimento non è futura e resta")
    void cancellaFuture_dataRiferimentoEsclusa() throws Exception {
        ricorrente(a01, rossi, lunedi, lunedi.plusWeeks(2));

        // Riferimento = data della seconda occorrenza: "futura" significa STRETTAMENTE dopo,
        // quindi la seconda resta e viene tolta solo la terza.
        int rimosse = gestore.cancellaFutureDellaSerie("SERIE-1", lunedi.plusWeeks(1));

        assertEquals(1, rimosse);
        assertEquals(2, gestore.getTutte().size());
    }

    @Test
    @DisplayName("cancellaFutureDellaSerie: non tocca altre serie né le prenotazioni singole")
    void cancellaFuture_nonTocaAltro() throws Exception {
        ricorrente(a01, rossi, lunedi, lunedi.plusWeeks(2));     // SERIE-1: da cancellare
        ricorrente(b12, bianchi, lunedi, lunedi.plusWeeks(2));   // SERIE-2: deve restare
        singola(a01, bianchi, lunedi.plusWeeks(3), H0930, H1130); // singola: deve restare

        // Riferimento prima dell'inizio: tutte e 3 le occorrenze di SERIE-1 sono future.
        int rimosse = gestore.cancellaFutureDellaSerie("SERIE-1", lunedi.minusDays(1));

        assertEquals(3, rimosse);
        assertEquals(4, gestore.getTutte().size()); // 3 di SERIE-2 + 1 singola
        for (Prenotazione p : gestore.getTutte()) {
            assertNotEquals("SERIE-1", p.getIdSerie());
        }
    }

    @Test
    @DisplayName("cancellaFutureDellaSerie: nessuna occorrenza futura, serie inesistente o parametri nulli -> 0")
    void cancellaFuture_casiZero() throws Exception {
        ricorrente(a01, rossi, lunedi, lunedi.plusWeeks(2));

        // Questo metodo non lancia eccezioni: in tutti i casi "vuoti" restituisce 0.
        assertEquals(0, gestore.cancellaFutureDellaSerie("SERIE-1", lunedi.plusWeeks(2))); // nulla dopo l'ultima
        assertEquals(0, gestore.cancellaFutureDellaSerie("SERIE-99", lunedi.minusDays(1))); // serie inesistente
        assertEquals(0, gestore.cancellaFutureDellaSerie(null, lunedi.minusDays(1)));       // idSerie null
        assertEquals(0, gestore.cancellaFutureDellaSerie("SERIE-1", null));                 // data null
        assertEquals(3, gestore.getTutte().size()); // e non è stato cancellato nulla
    }

    // ==================================================================
    // getTutteOrdinate
    // ==================================================================

    @Test
    @DisplayName("getTutteOrdinate: ordina per data e poi per ora di inizio (crescente e decrescente)")
    void getTutteOrdinate_dataEOra() throws Exception {
        // Inserisco volutamente in ordine "sparso" per essere sicuro che sia il metodo a ordinare.
        Prenotazione p1 = singola(a01, rossi, lunedi, H1130, H1330);
        Prenotazione p2 = singola(b12, bianchi, lunedi, H0930, H1130);
        Prenotazione p3 = singola(a01, rossi, lunedi.plusWeeks(1), H0930, H1130);

        // Crescente: stesso giorno prima 09:30 (p2) poi 11:30 (p1), poi la settimana dopo (p3).
        assertEquals(Arrays.asList(p2.getCodice(), p1.getCodice(), p3.getCodice()),
                codici(gestore.getTutteOrdinate(true)));
        // Decrescente: esattamente l'ordine inverso.
        assertEquals(Arrays.asList(p3.getCodice(), p1.getCodice(), p2.getCodice()),
                codici(gestore.getTutteOrdinate(false)));
    }

    @Test
    @DisplayName("getTutteOrdinate: a parità di data e inizio decide l'ora di fine")
    void getTutteOrdinate_oraFine() throws Exception {
        Prenotazione lunga = singola(a01, rossi, lunedi, H0930, H1130);
        Prenotazione corta = singola(b12, bianchi, lunedi, H0930, H1030);

        // Stesso giorno e stesso inizio: viene prima quella che finisce prima.
        assertEquals(Arrays.asList(corta.getCodice(), lunga.getCodice()), codici(gestore.getTutteOrdinate(true)));
    }

    @Test
    @DisplayName("getTutteOrdinate: a parità di data e orari decide il codice")
    void getTutteOrdinate_tieBreakerCodice() throws Exception {
        Prenotazione p1 = singola(a01, rossi, lunedi, H0930, H1130);
        Prenotazione p2 = singola(b12, bianchi, lunedi, H0930, H1130);

        // Tutto uguale tranne il codice: l'ordine deve essere deterministico (1 prima di 2).
        assertEquals(Arrays.asList(p1.getCodice(), p2.getCodice()), codici(gestore.getTutteOrdinate(true)));
        assertEquals(Arrays.asList(p2.getCodice(), p1.getCodice()), codici(gestore.getTutteOrdinate(false)));
    }

    @Test
    @DisplayName("getTutteOrdinate: la lista restituita non è modificabile")
    void getTutteOrdinate_nonModificabile() throws Exception {
        singola(a01, rossi, lunedi, H0930, H1130);
        List<Prenotazione> lista = gestore.getTutteOrdinate(true);
        // Il metodo restituisce Collections.unmodifiableList: chi la riceve non può alterarla.
        assertThrows(UnsupportedOperationException.class, () -> lista.add(null));
    }

    // ==================================================================
    // filtraPerAula / filtraPerDocente
    // ==================================================================

    @Test
    @DisplayName("filtraPerAula: restituisce solo le prenotazioni dell'aula, in ordine cronologico")
    void filtraPerAula_ok() throws Exception {
        Prenotazione tardi = singola(a01, rossi, lunedi.plusWeeks(1), H0930, H1130);
        Prenotazione presto = singola(a01, bianchi, lunedi, H0930, H1130);
        singola(b12, rossi, lunedi, H0930, H1130); // altra aula: deve essere esclusa

        assertEquals(Arrays.asList(presto, tardi), gestore.filtraPerAula(a01));
    }

    @Test
    @DisplayName("filtraPerAula: aula senza prenotazioni -> lista vuota; aula nulla -> IllegalArgumentException")
    void filtraPerAula_casiLimite() throws Exception {
        singola(a01, rossi, lunedi, H0930, H1130);

        assertTrue(gestore.filtraPerAula(b12).isEmpty()); // nessun risultato non è un errore
        assertThrows(IllegalArgumentException.class, () -> gestore.filtraPerAula(null));
    }

    @Test
    @DisplayName("filtraPerAula: la lista restituita non è modificabile")
    void filtraPerAula_nonModificabile() throws Exception {
        singola(a01, rossi, lunedi, H0930, H1130);
        List<Prenotazione> lista = gestore.filtraPerAula(a01);
        assertThrows(UnsupportedOperationException.class, () -> lista.add(null));
    }

    @Test
    @DisplayName("filtraPerDocente: restituisce solo le prenotazioni del docente, in ordine cronologico")
    void filtraPerDocente_ok() throws Exception {
        Prenotazione tardi = singola(a01, rossi, lunedi.plusWeeks(1), H0930, H1130);
        Prenotazione presto = singola(b12, rossi, lunedi, H0930, H1130);
        singola(a01, bianchi, lunedi, H1130, H1330); // altro docente: deve essere esclusa

        assertEquals(Arrays.asList(presto, tardi), gestore.filtraPerDocente(rossi));
    }

    @Test
    @DisplayName("filtraPerDocente: docente senza prenotazioni -> lista vuota; docente nullo -> IllegalArgumentException")
    void filtraPerDocente_casiLimite() throws Exception {
        singola(a01, rossi, lunedi, H0930, H1130);

        assertTrue(gestore.filtraPerDocente(bianchi).isEmpty());
        assertThrows(IllegalArgumentException.class, () -> gestore.filtraPerDocente(null));
    }

    @Test
    @DisplayName("filtraPerDocente: il docente è riconosciuto via email, senza distinguere maiuscole")
    void filtraPerDocente_emailCaseInsensitive() throws Exception {
        singola(a01, rossi, lunedi, H0930, H1130);
        // Oggetto Docente diverso ma con la stessa email scritta in maiuscolo: Docente.equals()
        // confronta le email ignorando maiuscole/minuscole, quindi il filtro lo deve trovare.
        Docente stessoDocente = new Docente("Mario", "Rossi", "MRossi@UNISA.it");

        assertEquals(1, gestore.filtraPerDocente(stessoDocente).size());
    }

    // ==================================================================
    // aulePerFascia (UC-PRC-01: "aule disponibili")
    // ==================================================================

    @Test
    @DisplayName("aulePerFascia: senza prenotazioni tutte le aule sono libere")
    void aulePerFascia_tutteLibere() {
        List<Aula> libere = gestore.aulePerFascia(Arrays.asList(a01, b12), lunedi, H0930, H1130);
        assertEquals(Arrays.asList(a01, b12), libere);
    }

    @Test
    @DisplayName("aulePerFascia: esclude le aule con una prenotazione sovrapposta")
    void aulePerFascia_escludeOccupate() throws Exception {
        singola(a01, rossi, lunedi, H0930, H1130);

        // Cerco 10:30-12:30: interseca la prenotazione di A01, quindi resta solo B12.
        assertEquals(Collections.singletonList(b12),
                gestore.aulePerFascia(Arrays.asList(a01, b12), lunedi, H1030, H1230));
    }

    @Test
    @DisplayName("aulePerFascia: fasce adiacenti e giorni diversi non rendono l'aula occupata")
    void aulePerFascia_adiacenteEGiornoDiverso() throws Exception {
        singola(a01, rossi, lunedi, H0930, H1130);
        List<Aula> aule = Collections.singletonList(a01);

        assertEquals(aule, gestore.aulePerFascia(aule, lunedi, H1130, H1330));          // inizia quando finisce
        assertEquals(aule, gestore.aulePerFascia(aule, lunedi, H0830, H0930));          // finisce quando inizia
        assertEquals(aule, gestore.aulePerFascia(aule, lunedi.plusWeeks(1), H0930, H1130)); // altro giorno
    }

    @Test
    @DisplayName("aulePerFascia: tutte occupate -> lista vuota")
    void aulePerFascia_nessunaLibera() throws Exception {
        singola(a01, rossi, lunedi, H0930, H1130);
        singola(b12, bianchi, lunedi, H0930, H1130);

        assertTrue(gestore.aulePerFascia(Arrays.asList(a01, b12), lunedi, H0930, H1130).isEmpty());
    }

    @Test
    @DisplayName("aulePerFascia: elenco aule nullo -> lista vuota")
    void aulePerFascia_elencoNullo() {
        // Se non ci sono aule da controllare, il metodo non esplode: restituisce lista vuota.
        assertTrue(gestore.aulePerFascia(null, lunedi, H0930, H1130).isEmpty());
    }

    @Test
    @DisplayName("aulePerFascia: data nulla o orario non valido -> IllegalArgumentException")
    void aulePerFascia_parametriNonValidi() {
        List<Aula> aule = Arrays.asList(a01, b12);
        assertThrows(IllegalArgumentException.class, () -> gestore.aulePerFascia(aule, null, H0930, H1130));
        assertThrows(IllegalArgumentException.class, () -> gestore.aulePerFascia(aule, lunedi, null, H1130));
        assertThrows(IllegalArgumentException.class, () -> gestore.aulePerFascia(aule, lunedi, H0930, null));
        assertThrows(IllegalArgumentException.class, () -> gestore.aulePerFascia(aule, lunedi, H1130, H0930));
    }

    @Test
    @DisplayName("aulePerFascia: la lista restituita non è modificabile")
    void aulePerFascia_nonModificabile() {
        List<Aula> libere = gestore.aulePerFascia(Arrays.asList(a01, b12), lunedi, H0930, H1130);
        assertThrows(UnsupportedOperationException.class, () -> libere.add(a01));
    }

    // ==================================================================
    // haPrenotazioni
    // Servono a Applicazione per impedire di eliminare aule/docenti ancora in uso.
    // ==================================================================

    @Test
    @DisplayName("haPrenotazioni(Aula): vero solo se l'aula ha almeno una prenotazione")
    void haPrenotazioniAula() throws Exception {
        assertFalse(gestore.haPrenotazioni(a01)); // prima: nessuna

        singola(a01, rossi, lunedi, H0930, H1130);

        assertTrue(gestore.haPrenotazioni(a01));
        assertFalse(gestore.haPrenotazioni(b12));          // un'altra aula resta libera
        assertFalse(gestore.haPrenotazioni((Aula) null));  // il cast serve a scegliere l'overload giusto
    }

    @Test
    @DisplayName("haPrenotazioni(Docente): vero solo se il docente ha almeno una prenotazione")
    void haPrenotazioniDocente() throws Exception {
        assertFalse(gestore.haPrenotazioni(rossi));

        singola(a01, rossi, lunedi, H0930, H1130);

        assertTrue(gestore.haPrenotazioni(rossi));
        assertFalse(gestore.haPrenotazioni(bianchi));
        assertFalse(gestore.haPrenotazioni((Docente) null));
    }

    @Test
    @DisplayName("haPrenotazioni: dopo la cancellazione dell'ultima prenotazione torna falso")
    void haPrenotazioni_dopoCancellazione() throws Exception {
        Prenotazione p = singola(a01, rossi, lunedi, H0930, H1130);
        gestore.cancella(p.getCodice());

        // Una volta cancellata l'unica prenotazione, aula e docente tornano eliminabili.
        assertFalse(gestore.haPrenotazioni(a01));
        assertFalse(gestore.haPrenotazioni(rossi));
    }

    // ==================================================================
    // getTutte
    // ==================================================================

    @Test
    @DisplayName("getTutte: restituisce tutte le prenotazioni in una lista non modificabile")
    void getTutte_nonModificabile() throws Exception {
        Prenotazione p = singola(a01, rossi, lunedi, H0930, H1130);

        List<Prenotazione> tutte = gestore.getTutte();

        assertEquals(Collections.singletonList(p), tutte);
        assertThrows(UnsupportedOperationException.class, () -> tutte.add(p));
    }

    // ==================================================================
    // carica (Test 3 della specifica: riallineamento dei contatori)
    // Dopo aver letto l'archivio da file, i nuovi codici non devono ripetere quelli esistenti.
    // ==================================================================

    /** Crea una prenotazione "come se arrivasse dal file": codice e idSerie decisi da noi. */
    private Prenotazione caricata(int codice, String idSerie) {
        return new Prenotazione(codice, lunedi, H0930, H1130, rossi, TipoAttivita.Lezione, "IDS", a01, idSerie);
    }

    @Test
    @DisplayName("Test 3 - dopo carica() i contatori di codice e serie si riallineano")
    void carica_riallineaContatori() throws Exception {
        // Carico una prenotazione con codice 5 appartenente a SERIE-3.
        gestore.carica(Collections.singletonList(caricata(5, "SERIE-3")));

        // La prossima singola deve avere codice 6 (non 1, che causerebbe collisioni)...
        Prenotazione nuova = singola(b12, bianchi, lunedi.plusWeeks(1), H0930, H1130);
        assertEquals(6, nuova.getCodice());

        // ...e la prossima serie deve chiamarsi SERIE-4 (non SERIE-1).
        List<Prenotazione> serie = ricorrente(b12, bianchi, lunedi.plusWeeks(2), lunedi.plusWeeks(3));
        assertEquals("SERIE-4", serie.get(0).getIdSerie());
    }

    @Test
    @DisplayName("carica: il massimo vince indipendentemente dall'ordine della lista")
    void carica_ordineQualsiasi() throws Exception {
        // Il codice più alto (10) e la serie più alta (7) sono su elementi diversi e non in fondo:
        // il metodo deve usare Math.max e non limitarsi all'ultimo elemento letto.
        gestore.carica(Arrays.asList(caricata(10, "SERIE-2"), caricata(3, "SERIE-7")));

        Prenotazione nuova = singola(b12, bianchi, lunedi.plusWeeks(1), H0930, H1130);
        assertEquals(11, nuova.getCodice());

        List<Prenotazione> serie = ricorrente(b12, bianchi, lunedi.plusWeeks(2), lunedi.plusWeeks(2));
        assertEquals("SERIE-8", serie.get(0).getIdSerie());
    }

    @Test
    @DisplayName("carica: sostituisce le prenotazioni esistenti e azzera i contatori con una lista vuota")
    void carica_sostituisceEAzzera() throws Exception {
        ricorrente(a01, rossi, lunedi, lunedi.plusWeeks(1)); // creo dati e avanzo i contatori
        gestore.carica(Collections.<Prenotazione>emptyList());

        // Il vecchio contenuto è sparito...
        assertTrue(gestore.getTutte().isEmpty());

        // ...e i contatori sono ripartiti da 1.
        Prenotazione p = singola(a01, rossi, lunedi, H0930, H1130);
        assertEquals(1, p.getCodice());
        List<Prenotazione> serie = ricorrente(b12, bianchi, lunedi, lunedi);
        assertEquals("SERIE-1", serie.get(0).getIdSerie());
    }

    @Test
    @DisplayName("carica: ignora gli elementi nulli")
    void carica_ignoraNulli() {
        Prenotazione p = caricata(1, null);
        gestore.carica(Arrays.asList(null, p, null)); // una lista "sporca" non deve far crashare

        assertEquals(Collections.singletonList(p), gestore.getTutte());
    }

    @Test
    @DisplayName("carica: un idSerie senza prefisso SERIE- non altera il contatore delle serie")
    void carica_idSerieConPrefissoDiverso() throws Exception {
        // "ALTRO-9" non inizia con "SERIE-": non va interpretato come numero di serie.
        gestore.carica(Collections.singletonList(caricata(1, "ALTRO-9")));

        List<Prenotazione> serie = ricorrente(b12, bianchi, lunedi.plusWeeks(1), lunedi.plusWeeks(1));
        assertEquals("SERIE-1", serie.get(0).getIdSerie());
    }

    @Test
    @DisplayName("carica: le prenotazioni caricate partecipano al controllo delle sovrapposizioni")
    void carica_prenotazioniCaricateCreanoConflitti() {
        gestore.carica(Collections.singletonList(caricata(1, null)));

        // Una prenotazione letta dal file deve "occupare" aula e docente come una inserita a mano.
        assertThrows(SovrapposizioneAulaException.class, () -> singola(a01, bianchi, lunedi, H0930, H1130));
        assertThrows(SovrapposizioneDocenteException.class, () -> singola(b12, rossi, lunedi, H1030, H1230));
    }
}
