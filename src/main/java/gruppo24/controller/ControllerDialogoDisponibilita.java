package gruppo24.controller;

import gruppo24.model.Aula;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

/**
 * @brief Controller della finestra di dialogo per la ricerca delle aule
 *        disponibili.
 *
 *        Permette all'operatore di specificare una data e una fascia oraria per
 *        visualizzare l'elenco delle aule libere da prenotazioni in
 *        quell'intervallo.
 */
public class ControllerDialogoDisponibilita extends ControllerFinestraDialogo {

    // =========================================================================
    // 1. COMPONENTI FXML
    // =========================================================================
    //aggiunto formato delle ore inserite  
    private static final DateTimeFormatter FORMATO_ORA = DateTimeFormatter.ofPattern("HH:mm");
    // --- Campi di ricerca ---

    /** Selettore della data in cui verificare la disponibilità delle aule. */
    @FXML
    private DatePicker dpData;

    /** Campo di testo per l'ora di inizio della fascia oraria (es. HH:mm). */
    @FXML
    private TextField txtOraInizio;

    /** Campo di testo per l'ora di fine della fascia oraria (es. HH:mm). */
    @FXML
    private TextField txtOraFine;

    // --- Tabella risultati ---

    /**
     * Tabella che visualizza le aule presenti e, dopo la ricerca, quelle
     * disponibili.
     */
    @FXML
    private TableView<Aula> tabellaAuleDisponibili;

    /** Colonna del codice identificativo dell'aula. */
    @FXML
    private TableColumn<Aula, String> colCodice;

    /** Colonna del nome dell'aula. */
    @FXML
    private TableColumn<Aula, String> colNome;

    /** Colonna dell'edificio dell'aula. */
    @FXML
    private TableColumn<Aula, String> colEdificio;

    /** Colonna del piano dell'aula. */
    @FXML
    private TableColumn<Aula, Integer> colPiano;

    /** Colonna della capienza dell'aula. */
    @FXML
    private TableColumn<Aula, Integer> colCapienza;

    // =========================================================================
    // 2. METODI EREDITATI (da ControllerGenerico)
    // =========================================================================

    // --- Inizializzazione e gestione dati ---

    /**
     * @brief Configura la tabella dei risultati e mostra inizialmente le aule
     *        presenti in archivio.
     */
    @Override
    protected void inizializzaDati() {
                // preparo la tabella e mostro tutte le aule in archivio
        configuraTabella();
        tabellaAuleDisponibili.setItems(FXCollections.observableArrayList(applicazione.getTutteAule()));
    }

    // =========================================================================
    // 3. GESTORI EVENTI INTERFACCIA (@FXML)
    // =========================================================================

    // --- Ricerca e chiusura ---

    /**
     * @brief Valida data e fascia oraria e aggiorna la tabella con le aule
     *        disponibili.
     */
    @FXML
    private void cercaAuleDisponibili() {
        // se i campi non sono validi mi fermo
        if (!validaCampi()) {
            return;
        }
        LocalDate data = dpData.getValue();
        LocalTime inizio = leggiOra(txtOraInizio);
        LocalTime fine = leggiOra(txtOraFine);
        try {
            // chiedo al model le aule libere e le metto in tabella
            List<Aula> libere = applicazione.auleDisponibili(data, inizio, fine);
            tabellaAuleDisponibili.setItems(FXCollections.observableArrayList(libere));
            if (libere.isEmpty()) {
                mostraInfo("Nessuna aula disponibile nella fascia indicata.");
            }
        } catch (IllegalArgumentException e) {
            mostraErrore(e.getMessage());
        }
    }

    /**
     * @brief Chiude la finestra di ricerca disponibilità.
     */
    @FXML
    private void chiudi() {
        // chiudo senza confermare, qui non si modifica niente
        chiudiFinestra(tabellaAuleDisponibili);
    }

    // =========================================================================
    // 4. METODI DI SUPPORTO INTERNI
    // =========================================================================

    // --- Configurazione e validazione ---

    /**
     * @brief Associa le proprietà di {@link Aula} alle colonne della tabella dei
     *        risultati.
     */
    private void configuraTabella() {
                // collego ogni colonna al getter di Aula
        colCodice.setCellValueFactory(new PropertyValueFactory<>("codice"));
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colEdificio.setCellValueFactory(new PropertyValueFactory<>("edificio"));
        colPiano.setCellValueFactory(new PropertyValueFactory<>("piano"));
        colCapienza.setCellValueFactory(new PropertyValueFactory<>("capienza"));
    }

    /**
     * @brief Verifica che data, ora di inizio e ora di fine siano valide e
     *        coerenti.
     * @return {@code true} se i criteri di ricerca sono validi, {@code false}
     *         altrimenti.
     */
    private boolean validaCampi() {
                // tolgo eventuali errori della ricerca precedente
        pulisciErrori(dpData, txtOraInizio, txtOraFine);
        StringBuilder errori = new StringBuilder();

        if (dpData.getValue() == null) {
            segnaErrore(dpData);
            errori.append("Seleziona una data.\n");
        }
        LocalTime inizio = leggiOra(txtOraInizio);
        if (inizio == null) {
            segnaErrore(txtOraInizio);
            errori.append("Ora di inizio non valida (formato HH:MM).\n");
        }
        LocalTime fine = leggiOra(txtOraFine);
        if (fine == null) {
            segnaErrore(txtOraFine);
            errori.append("Ora di fine non valida (formato HH:MM).\n");
        }
        // la fine deve venire dopo l'inizio
        if (inizio != null && fine != null && !fine.isAfter(inizio)) {
            segnaErrore(txtOraFine);
            errori.append("L'ora di fine deve essere successiva all'ora di inizio.\n");
        }

        if (errori.length() > 0) {
            mostraErrore(errori.toString().trim());
            return false;
        }
        return true;
    }
        // legge l'ora dal campo, null se non è valida
    private LocalTime leggiOra(TextField campo) {
        String testo = campo.getText() == null ? "" : campo.getText().trim();
        try {
            return LocalTime.parse(testo, FORMATO_ORA);
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}