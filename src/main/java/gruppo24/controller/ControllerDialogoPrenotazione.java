package gruppo24.controller;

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
        throw new UnsupportedOperationException("Da implementare");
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
        throw new UnsupportedOperationException("Da implementare");
    }
}