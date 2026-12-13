package gruppo24.controller;

import java.io.IOException;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.control.TableView;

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

    /** Sezione attualmente caricata nell'area centrale. */
    private PercorsoFXML sezioneCorrente;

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
    private void vaiAHome() {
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
     * @param vista          Costante {@link PercorsoFXML} della sezione da visualizzare.
     * @param pulsanteAttivo Pulsante della sidebar da evidenziare come attivo.
     */
    private void caricaSezione(PercorsoFXML vista, Button pulsanteAttivo) {

        // Se la sezione richiesta è già aperta, non ricarica l'FXML
        if (vista == this.sezioneCorrente) {
            return;
        }

        try {
            // Crea il loader associato al file FXML della sezione richiesta.
            FXMLLoader loader = new FXMLLoader(getClass().getResource(vista.getPercorso()));

            // Carica la vista e la inserisce subito nell'area centrale della finestra.
            Parent nodo = loader.load();
            rootPane.setCenter(nodo);

            // Recupera il controller e gli fornisce il riferimento all'applicazione.
            ControllerSezione controller = loader.getController();
            controller.setApplicazione(this.applicazione);

            // Se la sezione è la Home, imposta l'azione per accedere
            // direttamente all'elenco completo delle prenotazioni.
            if (controller instanceof ControllerHome) {
                ((ControllerHome) controller).setOnMostraTuttePrenotazioni(() -> vaiAPrenotazioni());
            }

            // Rimuove la classe CSS che evidenzia il pulsante attivo
            // da tutti i pulsanti della sidebar.
            btnPrenotazioni.getStyleClass().remove(CLASSE_ATTIVO);
            btnAule.getStyleClass().remove(CLASSE_ATTIVO);
            btnDocenti.getStyleClass().remove(CLASSE_ATTIVO);
            btnHome.getStyleClass().remove(CLASSE_ATTIVO);

            // Evidenzia il pulsante corrispondente alla sezione selezionata.
            pulsanteAttivo.getStyleClass().add(CLASSE_ATTIVO);

            // Forza il riallineamento di header e righe dopo il layout finale della finestra.
            Platform.runLater(() -> {
                nodo.applyCss();
                nodo.layout();
                nodo.lookupAll(".table-view").forEach(n -> {
                    if (n instanceof TableView) {
                        ((TableView<?>) n).refresh();
                    }
                });
            });

        } catch (IOException e) {
            // Mostra un messaggio di errore se il caricamento della vista fallisce.
            mostraErrore("Errore nel caricamento della sezione: " + e.getMessage());
        }
    }
}