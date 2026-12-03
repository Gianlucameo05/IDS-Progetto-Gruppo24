package gruppo24.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;

/**
 * @brief Controller della finestra principale dell'applicazione (App Shell).
 *
 *        Gestisce la barra di navigazione laterale e sostituisce dinamicamente
 *        la vista caricata nell'area centrale del {@link BorderPane}.
 */
public class ControllerFinestraPrincipale extends ControllerGenerico {

    // =========================================================================
    // 1. COSTANTI E COMPONENTI FXML
    // =========================================================================

    // --- Costanti grafiche (CSS) ---

    /** Classe CSS applicata al pulsante della sezione attualmente attiva. */
    private static final String CLASSE_ATTIVO = "nav-button-active";

    // --- Componenti dell'interfaccia (FXML) ---

    /** Contenitore principale a zone della finestra. */
    @FXML
    private BorderPane rootPane;

    /** Pulsante della sidebar per accedere alla sezione Prenotazioni. */
    @FXML
    private Button btnPrenotazioni;

    /** Pulsante della sidebar per accedere alla sezione Aule. */
    @FXML
    private Button btnAule;

    /** Pulsante della sidebar per accedere alla sezione Docenti. */
    @FXML
    private Button btnDocenti;

    // =========================================================================
    // 2. METODI EREDITATI (implementati da ControllerGenerico)
    // =========================================================================

    // --- Inizializzazione e gestione dati ---

    /**
     * @brief Carica la sezione predefinita (Prenotazioni) all'avvio della finestra.
     */
    @Override
    protected void inizializzaDati() {
        throw new UnsupportedOperationException("Da implementare");
    }

    // =========================================================================
    // 3. GESTORI EVENTI INTERFACCIA (@FXML)
    // =========================================================================

    // --- Navigazione tra le sezioni ---

    /**
     * @brief Gestisce il clic sul pulsante di navigazione "Prenotazioni".
     */
    @FXML
    private void vaiAPrenotazioni() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Gestisce il clic sul pulsante di navigazione "Aule".
     */
    @FXML
    private void vaiAdAule() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Gestisce il clic sul pulsante di navigazione "Docenti".
     */
    @FXML
    private void vaiADocenti() {
        throw new UnsupportedOperationException("Da implementare");
    }

    // =========================================================================
    // 4. METODI DI SUPPORTO INTERNI
    // =========================================================================

    // --- Caricamento dinamico delle viste ---

    /**
     * @brief Carica una sezione nell'area centrale e aggiorna lo stile della
     *        sidebar.
     * @param vista          Costante {@link PercorsoFXML} della sezione da
     *                       visualizzare.
     * @param pulsanteAttivo Pulsante della sidebar da evidenziare come attivo.
     */
    private void caricaSezione(PercorsoFXML vista, Button pulsanteAttivo) {
        throw new UnsupportedOperationException("Da implementare");
    }
}