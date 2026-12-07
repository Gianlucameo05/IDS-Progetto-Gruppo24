package gruppo24;

import java.net.URL;

import gruppo24.controller.ControllerFinestraPrincipale;
import gruppo24.controller.PercorsoFXML;
import gruppo24.exception.ErroreArchivioException;
import gruppo24.model.Applicazione;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.stage.Stage;

/**
 * @brief Classe di avvio dell'applicazione JavaFX.
 *
 * Inizializza il livello Model tramite {@link gruppo24.model.Applicazione},
 * carica la finestra principale da FXML e configura lo Stage primario.
 */
public class MainApp extends Application {

    /** Titolo mostrato nella barra della finestra principale. */
    private static final String TITOLO_APPLICAZIONE = "Gestione Prenotazione Aule";

    /** Percorso del foglio di stile CSS principale dell'interfaccia. */
    private static final String PERCORSO_CSS = "/css/style.css";
    URL cssUrl = getClass().getResource(PERCORSO_CSS);

    /**
     * @brief Punto di ingresso del ciclo di vita JavaFX.
     *
     * Istanzia {@link gruppo24.model.Applicazione}, avvia il caricamento dell'archivio
     * gestendo eventuali errori di lettura in modo non bloccante, carica la vista
     * principale e inietta il Model nel relativo controller.
     *
     * @param primaryStage Finestra principale fornita dal runtime JavaFX.
     * @throws Exception Se si verifica un errore durante il caricamento della vista FXML.
     */
    @Override
    public void start(Stage primaryStage) throws Exception {

        // Dobbiamo inizializzare l'oggetto Applicazione, l'interfaccia tra la GUI e il model
        Applicazione applicazione = new Applicazione();

        // Inizializziamo tutte le operazioni di caricamento primarie 
        try {
            applicazione.avvia();
        } catch (ErroreArchivioException e) {
            // Si è verificato un errore nel caricamento pertanto mostriamo un Alert di errore 
            Alert alertErrore = new Alert(AlertType.ERROR);
            alertErrore.setTitle("Errore");
            alertErrore.setHeaderText("Errore d'archivio");
            alertErrore.setContentText(e.getMessage() + "\nL'applicazione si avvierà con archivio vuoto.");
        
            // Colleghiamo il css
            alertErrore.getDialogPane().getStylesheets().add(cssUrl.toExternalForm());
            alertErrore.showAndWait();
        }

        // Dopo che è stato premuto ok all'interno dell'Alert si passa avanti quindi carichiamo la finestra principale
        FXMLLoader loader = new FXMLLoader(getClass().getResource(PercorsoFXML.FINESTRA_PRINCIPALE.getPercorso()));
        Parent radice = loader.load();

        // Dopo che sono stati mostrati gli alert (se necessari) ed è stata ottenuta la radice della finestra princiaple passiamo l'oggetto applicazione al controllerFinestraPrincipale
        // Recuperiamo il controller a cui è stato collegato il file fxml appena caricato quindi scriviamo:
        ControllerFinestraPrincipale controllerFinestraPrincipale = loader.getController();
        controllerFinestraPrincipale.setApplicazione(applicazione);

        // Creiamo la scena passandogli la radice e colleghiamo il foglio di stile
        Scene scenaPrimaria = new Scene(radice);
        scenaPrimaria.getStylesheets().add(cssUrl.toExternalForm());

        // Settiamo lo stage, scena, titolo e show
        primaryStage.setScene(scenaPrimaria);
        primaryStage.setTitle(TITOLO_APPLICAZIONE);
        primaryStage.show();
    }

    /**
     * @brief Punto di ingresso standard dell'applicazione.
     * @param args Argomenti passati da riga di comando.
     */
    public static void main(String[] args) {
        launch(args);
    }
}