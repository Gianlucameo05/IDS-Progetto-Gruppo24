package gruppo24.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.Parent;
import java.io.IOException;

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
        vaiAPrenotazioni();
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
        caricaSezione(PercorsoFXML.SEZIONE_PRENOTAZIONI, btnPrenotazioni);
    }

    /**
     * @brief Gestisce il clic sul pulsante di navigazione "Aule".
     */
    @FXML
    private void vaiAdAule() {
        caricaSezione(PercorsoFXML.SEZIONE_AULE, btnAule);
    }

    /**
     * @brief Gestisce il clic sul pulsante di navigazione "Docenti".
     */
    @FXML
    private void vaiADocenti() {
        caricaSezione(PercorsoFXML.SEZIONE_DOCENTI, btnDocenti);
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
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(vista.getPercorso()));
            Parent nodo = loader.load();

            ControllerSezione controller = loader.getController();
            controller.setApplicazione(this.applicazione);

            rootPane.setCenter(nodo);
            btnPrenotazioni.getStyleClass().remove(CLASSE_ATTIVO);
            btnAule.getStyleClass().remove(CLASSE_ATTIVO);
            btnDocenti.getStyleClass().remove(CLASSE_ATTIVO);

            pulsanteAttivo.getStyleClass().add(CLASSE_ATTIVO);

        } catch (IOException e) {
            mostraErrore("Errore nel caricamento della sezione: " + e.getMessage());
        }
        
    }

}