package gruppo24.controller;

import java.io.IOException;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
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

    /** Pulsante della sidebar per accedere alla sezione Home. */
    @FXML 
    private Button btnHome;

    // =========================================================================
    // 2. METODI EREDITATI (implementati da ControllerGenerico)
    // =========================================================================

    // --- Inizializzazione e gestione dati ---

    /**
     * @brief Carica la sezione predefinita (Home) all'avvio della finestra.
     */
    @Override
    protected void inizializzaDati() {
        vaiAHome();
    }

    // =========================================================================
    // 3. GESTORI EVENTI INTERFACCIA (@FXML)
    // =========================================================================

    // --- Navigazione tra le sezioni ---

    /**
     * @brief Gestisce il clic sul pulsante di navigazione "Home".
     */
    @FXML 
    private void vaiAHome(){
        caricaSezione(PercorsoFXML.SEZIONE_HOME, btnHome);
    }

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

            if(controller instanceof ControllerHome)
                ((ControllerHome) controller).setOnMostraTuttePrenotazioni(() -> vaiAPrenotazioni());

            rootPane.setCenter(nodo);
            btnPrenotazioni.getStyleClass().remove(CLASSE_ATTIVO);
            btnAule.getStyleClass().remove(CLASSE_ATTIVO);
            btnDocenti.getStyleClass().remove(CLASSE_ATTIVO);
            btnHome.getStyleClass().remove(CLASSE_ATTIVO);

            pulsanteAttivo.getStyleClass().add(CLASSE_ATTIVO);

        } catch (IOException e) {
            mostraErrore("Errore nel caricamento della sezione: " + e.getMessage());
        }
        
    }
}