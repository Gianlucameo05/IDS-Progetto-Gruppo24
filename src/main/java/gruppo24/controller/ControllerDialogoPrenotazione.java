package gruppo24.controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;

import gruppo24.exception.ErroreArchivioException;
import gruppo24.exception.SovrapposizioneException;
import gruppo24.model.Aula;
import gruppo24.model.Docente;
import gruppo24.model.TipoAttivita;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.collections.FXCollections;

/**
 * @brief Controller della finestra di dialogo per l'inserimento di una
 *        prenotazione.
 *
 *        Consente di registrare sia una prenotazione singola sia una serie
 *        ricorrente
 *        settimanale fino a una data di termine, delegando il controllo delle
 *        sovrapposizioni ad {@link gruppo24.model.Applicazione}.
 */
public class ControllerDialogoPrenotazione extends ControllerFinestraDialogo {

    /** Formato con cui vanno scritte le ore di inizio e di fine (es. 09:30). */
    private static final DateTimeFormatter FORMATO_ORA = DateTimeFormatter.ofPattern("HH:mm");

    // =========================================================================
    // 1. COMPONENTI FXML
    // =========================================================================

    // --- Selezione aula, docente e attività ---

    /** Menu a tendina per selezionare l'aula da prenotare. */
    @FXML
    private ComboBox<Aula> cmbAula;

    /** Menu a tendina per selezionare il docente responsabile. */
    @FXML
    private ComboBox<Docente> cmbDocente;

    /** Menu a tendina per selezionare il tipo di attività. */
    @FXML
    private ComboBox<TipoAttivita> cmbTipoAttivita;

    /** Campo di testo per la denominazione dell'attività (es. nome del corso). */
    @FXML
    private TextField txtDenominazione;

    // --- Data, fascia oraria e ricorrenza ---

    /**
     * Selettore della data (o della prima occorrenza in caso di serie ricorrente).
     */
    @FXML
    private DatePicker dpData;

    /** Campo di testo per l'ora di inizio (es. HH:mm). */
    @FXML
    private TextField txtOraInizio;

    /** Campo di testo per l'ora di fine (es. HH:mm). */
    @FXML
    private TextField txtOraFine;

    /** Casella di spunta per abilitare la prenotazione ricorrente settimanale. */
    @FXML
    private CheckBox chkRicorrente;

    /**
     * Selettore della data di termine, attivo solo se {@link #chkRicorrente} è
     * selezionata.
     */
    @FXML
    private DatePicker dpDataTermine;

    // =========================================================================
    // 2. METODI EREDITATI (da ControllerGenerico)
    // =========================================================================

    // --- Inizializzazione e gestione dati ---

    /**
     * @brief Popola i menu a tendina con aule, docenti e tipi attività dal Model
     *        e configura l'abilitazione del campo data di termine.
     */
    @Override
    protected void inizializzaDati() {

        // Vengono riempiti i tre menu a tendina: aule e docenti presi dall'archivio, tipi di attività presi dall'enum
        cmbAula.setItems(FXCollections.observableArrayList(applicazione.getTutteAule()));
        cmbDocente.setItems(FXCollections.observableArrayList(applicazione.getTuttiDocentiOrdinati()));
        cmbTipoAttivita.setItems(FXCollections.observableArrayList(TipoAttivita.values()));

        // Il campo della data di termine viene disattivato perché serve solo per le prenotazioni ricorrenti
        aggiornaModalitaRicorrente();

        // Calendario senza numeri di settimana; domeniche e festivi in rosso e non selezionabili
        dpData.setShowWeekNumbers(false);
        dpDataTermine.setShowWeekNumbers(false);
        dpData.setDayCellFactory(CELLE_GIORNO);
        dpDataTermine.setDayCellFactory(CELLE_GIORNO);

        // Vengono tolte dai campi le eventuali segnalazioni di errore rimaste da un tentativo precedente
        pulisciErrori(cmbAula, cmbDocente, cmbTipoAttivita, txtDenominazione, dpData, txtOraInizio, txtOraFine, dpDataTermine);
    }

    // =========================================================================
    // 3. GESTORI EVENTI INTERFACCIA (@FXML)
    // =========================================================================

    // --- Gestione modalità ricorrente ---

    /**
     * @brief Abilita o disabilita il selettore della data di termine in base alla
     *        checkbox di ricorrenza.
     */
    @FXML
    private void aggiornaModalitaRicorrente() {
        
        // Il campo della data di termine è attivo solo quando la casella "ricorrente" è spuntata
        dpDataTermine.setDisable(!chkRicorrente.isSelected());

        // Se la casella non è spuntata, la data di termine viene cancellata insieme all'eventuale segnalazione di errore
        if(!chkRicorrente.isSelected()) {
            dpDataTermine.setValue(null);   
            pulisciErrori(dpDataTermine);
        }
    }

    // --- Conferma e annullamento ---

    /**
     * @brief Valida i campi e registra la prenotazione singola o ricorrente tramite
     *        {@link #applicazione}.
     */
    @FXML
    private void conferma() {
        
        // Se i dati inseriti non sono validi la finestra resta aperta e non viene salvato niente
        if(!validaCampi()) {
            return;
        }

        // Vengono letti i valori inseriti: le due ore vengono trasformate da testo in orario
        Aula aula = cmbAula.getValue();
        Docente docente = cmbDocente.getValue();
        TipoAttivita tipo = cmbTipoAttivita.getValue();
        String denominazione = txtDenominazione.getText().trim();
        LocalDate data = dpData.getValue();
        LocalTime oraInizio = LocalTime.parse(txtOraInizio.getText().trim(), FORMATO_ORA);
        LocalTime oraFine = LocalTime.parse(txtOraFine.getText().trim(), FORMATO_ORA);

        try {
            if (!chkRicorrente.isSelected()) {
                // Prenotazione singola
                applicazione.inserisciPrenotazioneSingola(aula, docente, tipo, denominazione, data, oraInizio, oraFine);
                mostraInfo("Prenotazione singola registrata con successo.");
            } else {
                // Prenotazione ricorrente: una occorrenza a settimana, dalla data fino alla data di termine compresa
                LocalDate dataTermine = dpDataTermine.getValue();
                applicazione.inserisciPrenotazioneRicorrente(aula, docente, tipo, denominazione, data, oraInizio, oraFine, dataTermine);
                long occorrenze = ChronoUnit.WEEKS.between(data, dataTermine) + 1;
                mostraInfo("Prenotazione ricorrente registrata con successo: create " + occorrenze + " occorrenze.");
            }

            // L'inserimento è riuscito e la finestra viene chiusa
            confermaEChiudi(txtDenominazione);

        } catch (SovrapposizioneException e) {
            // L'aula o il docente sono già occupati in quella fascia: la finestra resta aperta
            mostraErrore(e.getMessage());
        } catch (ErroreArchivioException | IllegalArgumentException e) {
            mostraErrore(e.getMessage());
        }
    }

    /**
     * @brief Annulla l'operazione e chiude la finestra di dialogo senza salvare
     *        modifiche.
     */
    @FXML
    private void annulla() {
        
        // La finestra viene chiusa senza salvare. Il campo indicato serve solo a individuare quale finestra chiudere
        chiudiFinestra(txtDenominazione);
    }

    // =========================================================================
    // 4. METODI DI SUPPORTO INTERNI
    // =========================================================================

    // --- Validazione input ---

    /**
     * @brief Verifica la completezza dei campi obbligatori, la validità della
     *        fascia oraria
     *        e la coerenza della data di termine in caso di ricorrenza.
     * @return {@code true} se tutti i campi sono validi, {@code false} altrimenti.
     */
    private boolean validaCampi() {
        
        // Vengono tolte le segnalazioni di errore rimaste da un tentativo precedente
        pulisciErrori(cmbAula, cmbDocente, cmbTipoAttivita, txtDenominazione, dpData, txtOraInizio, txtOraFine, dpDataTermine); 

        boolean valido = true;

        // Aula, docente, tipo di attività e data devono essere stati scelti
        if (cmbAula.getValue() == null) {
            segnaErrore(cmbAula);
            valido = false;
        }
        if (cmbDocente.getValue() == null) {
            segnaErrore(cmbDocente);
            valido = false;
        }
        if (cmbTipoAttivita.getValue() == null) {
            segnaErrore(cmbTipoAttivita);
            valido = false;
        }
        if (dpData.getValue() == null) {
            segnaErrore(dpData);
            valido = false;
        }

        // La denominazione non può essere vuota
        if (txtDenominazione.getText().trim().isEmpty()) {
            segnaErrore(txtDenominazione);
            valido = false;
        }

        // Le due ore devono essere scritte nel formato HH:mm (per esempio 09:30)
        LocalTime oraInizio = null;
        LocalTime oraFine = null;

        try {
            oraInizio = LocalTime.parse(txtOraInizio.getText().trim(), FORMATO_ORA);
        } catch (DateTimeParseException e) {
            segnaErrore(txtOraInizio);
            valido = false;
        }

        try {
            oraFine = LocalTime.parse(txtOraFine.getText().trim(), FORMATO_ORA);
        } catch (DateTimeParseException e) {
            segnaErrore(txtOraFine);
            valido = false;
        }

        // Se entrambe le ore sono valide, l'ora di fine deve venire dopo l'ora di inizio
        if (oraInizio != null && oraFine != null && !oraFine.isAfter(oraInizio)) {
            segnaErrore(txtOraFine);
            valido = false;
        }

        // Per una prenotazione ricorrente la data di termine è obbligatoria e non può precedere la data
        if (chkRicorrente.isSelected()) {
            LocalDate data = dpData.getValue();
            LocalDate dataTermine = dpDataTermine.getValue();

            if (dataTermine == null) {
                segnaErrore(dpDataTermine);
                valido = false;
            } else if (data != null && dataTermine.isBefore(data)) {
                segnaErrore(dpDataTermine);
                valido = false;
            }
        }

        // Se almeno un controllo non è andato a buon fine viene mostrato un unico messaggio
        if (!valido) {
            mostraErrore("Compilare tutti i campi obbligatori: le ore vanno scritte nel formato HH:mm, "
                    + "l'ora di fine deve seguire l'ora di inizio e la data di termine non può precedere la data.");
        }

        return valido;
    }
}