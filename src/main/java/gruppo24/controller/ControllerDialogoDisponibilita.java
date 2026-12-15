package gruppo24.controller;

import gruppo24.model.Aula;
import gruppo24.model.Prenotazione;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.List;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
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

    /** Formato delle serie inserite */ 
    private static final DateTimeFormatter FORMATO_ORA = DateTimeFormatter.ofPattern("HH:mm");

    /** Primo orario d'inizio consentito. */
    private static final LocalTime PRIMO_INIZIO = LocalTime.of(8, 30);

    /** Ultimo orario d'inizio consentito. */
    private static final LocalTime ULTIMO_INIZIO = LocalTime.of(18, 30);
    
    /** Ultimo orario di fine consentito. */
    private static final LocalTime ULTIMA_FINE = LocalTime.of(19, 30);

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

    @FXML
    private Label lblTitolo;

    @FXML
    private Label lblSottotitolo;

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

    // ========================================================================
    // 0.5 METODI DI SERVIZIO 
    // ========================================================================

    /**
    * @brief Precompila data e fascia oraria ed esegue subito la ricerca delle aule disponibili.
    * @param data Data della ricerca.
    * @param oraInizio Ora di inizio della fascia oraria.
    * @param oraFine Ora di fine della fascia oraria.
    */
    public void precompilaECerca(LocalDate data, LocalTime oraInizio, LocalTime oraFine) {
        if (data == null || oraInizio == null || oraFine == null || !oraFine.isAfter(oraInizio)) {
            return;
        }

        DateTimeFormatter formatoOra = DateTimeFormatter.ofPattern("HH:mm");
        this.dpData.setValue(data);
        this.txtOraInizio.setText(oraInizio.format(formatoOra));
        this.txtOraFine.setText(oraFine.format(formatoOra));

        pulisciErrori(this.dpData, this.txtOraInizio, this.txtOraFine);

        this.lblTitolo.setText("Aule Disponibili Ora: ");
        this.lblSottotitolo.setText("Risultati filtrati per la fascia " + oraInizio + " - " + oraFine +" (puoi modificare i criteri qui sotto)");

        List<Aula> disponibili = this.applicazione.auleDisponibili(data, oraInizio, oraFine);
        tabellaAuleDisponibili.setPlaceholder(new Label("Nessuna aula disponibile."));
        this.tabellaAuleDisponibili.setItems(FXCollections.observableArrayList(disponibili));
        this.tabellaAuleDisponibili.refresh();
    }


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

        // Calendario senza numeri di settimana; domeniche e festivi in rosso e non selezionabili
        dpData.setShowWeekNumbers(false);
        dpData.setDayCellFactory(CELLE_GIORNO);
        pulisciErrori(dpData, txtOraInizio, txtOraFine);
        tabellaAuleDisponibili.setItems(
                FXCollections.observableArrayList(applicazione.getTutteAule()));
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
        LocalTime oraInizio = LocalTime.parse(txtOraInizio.getText().trim(), FORMATO_ORA);
        LocalTime oraFine = LocalTime.parse(txtOraFine.getText().trim(), FORMATO_ORA);

        this.lblSottotitolo.setText("Risultati filtrati per la fascia " + oraInizio + " - " + oraFine +" (puoi modificare i criteri qui sotto)");
        List<Aula> disponibili = applicazione.auleDisponibili(dpData.getValue(), oraInizio, oraFine);
        tabellaAuleDisponibili.setPlaceholder(new Label("Nessuna aula disponibile."));
        tabellaAuleDisponibili.setItems(FXCollections.observableArrayList(disponibili));

        if (disponibili.isEmpty()) {
            mostraInfo("Nessuna aula disponibile nella data e fascia oraria indicate.");
        }
    }

    /**
     * @brief Chiude la finestra di ricerca disponibilità.
     */
    @FXML
    private void chiudi() {
        // chiudo senza confermare, qui non si modifica niente
        chiudiFinestra(dpData);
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
        tabellaAuleDisponibili.setPlaceholder(new Label("Inserisci data e fascia oraria per cercare le aule libere."));
    }
    

    /**
     * @brief Verifica che data, ora di inizio e ora di fine siano valide e coerenti.
     * 
     * @return {@code true} se i criteri di ricerca sono validi, {@code false} altrimenti.
     */
    private boolean validaCampi() {
        // tolgo eventuali errori della ricerca precedente
        pulisciErrori(dpData, txtOraInizio, txtOraFine);
        
        StringBuilder errori = new StringBuilder();

        // data: obbligatoria, non passata, non domenica/festivo
        LocalDate data = dpData.getValue();

        if (data == null) {
            segnaErrore(dpData);
            errori.append("Seleziona una data.\n");
        
        } else if (data.isBefore(LocalDate.now())) {
            segnaErrore(dpData);
            errori.append("Non è possibile cercare aule in una data passata.\n");
        
        } else if (Prenotazione.isGiornoChiuso(data)) {
            segnaErrore(dpData);
            errori.append("Le aule sono chiuse di domenica e nei giorni festivi.\n");
        }

        // ora di inizio: formato, minuti a :30, fascia 08:30-18:30
        LocalTime inizio = leggiOra(txtOraInizio);
        
        if (inizio == null) {
            segnaErrore(txtOraInizio);
            errori.append("Ora di inizio non valida (formato HH:mm).\n");
        
        } else if (inizio.getMinute() != 30) {
            segnaErrore(txtOraInizio);
            errori.append("L'ora di inizio deve essere a :30 (es. 09:30).\n");
        
        } else if (inizio.isBefore(PRIMO_INIZIO) || inizio.isAfter(ULTIMO_INIZIO)) {
            segnaErrore(txtOraInizio);
            errori.append("L'ora di inizio deve essere tra le 08:30 e le 18:30.\n");
        
        } else if (data != null && data.equals(LocalDate.now())
                && inizio.isBefore(LocalTime.now().truncatedTo(ChronoUnit.MINUTES))) {
        
            // se la data è oggi, l'inizio non può essere già trascorso
            segnaErrore(txtOraInizio);
            errori.append("L'ora di inizio è già trascorsa.\n");
        }

        // ora di fine: formato, minuti a :30, entro le 19:30
        LocalTime fine = leggiOra(txtOraFine);

        if (fine == null) {
            segnaErrore(txtOraFine);
            errori.append("Ora di fine non valida (formato HH:mm).\n");

        } else if (fine.getMinute() != 30) {
            segnaErrore(txtOraFine);
            errori.append("L'ora di fine deve essere a :30 (es. 11:30).\n");

        } else if (fine.isAfter(ULTIMA_FINE)) {
            segnaErrore(txtOraFine);
            errori.append("L'ora di fine non può essere successiva alle 19:30.\n");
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
    
     /**
     * @brief Legge un'ora da un campo di testo nel formato HH:mm.
     *
     * @param campo il campo da leggere.
     * @return l'ora letta, oppure null se il campo è vuoto o non è nel formato HH:mm.
     */
    private LocalTime leggiOra(TextField campo) {
        String testo = campo.getText() == null ? "" : campo.getText().trim();
        if (testo.isEmpty()) {
            return null;
        }
        try {
            return LocalTime.parse(testo, FORMATO_ORA);
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}