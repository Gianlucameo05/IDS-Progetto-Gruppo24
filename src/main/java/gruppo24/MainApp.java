package gruppo24;

import java.net.URL;

import gruppo24.controller.ControllerFinestraPrincipale;
import gruppo24.controller.PercorsoFXML;
import gruppo24.exception.ErroreArchivioException;
import gruppo24.model.Applicazione;
import javafx.application.Application;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;

/**
 * @brief Classe di avvio dell'applicazione JavaFX.
 *
 * Inizializza il livello Model tramite {@link gruppo24.model.Applicazione},
 * carica la finestra principale da FXML e configura lo Stage primario.
 */
public class MainApp extends Application {

    /** Percorso dell'icona dell'applicazione. */
    private static final String PERCORSO_ICONA = "/images/logo_applicazione.png";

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
        
        // Come prima istruzione, così l'icona è applicata anche all'Alert di errore iniziale
        impostaIconaApplicazione();

        // Dobbiamo inizializzare l'oggetto Applicazione, l'interfaccia tra la GUI e il model
        Applicazione applicazione = new Applicazione();

        // Inizializziamo tutte le operazioni di caricamento primarie 
        try {
            applicazione.avvia();
        } catch (ErroreArchivioException e) {
            // Si è verificato un errore nel caricamento pertanto mostriamo un Alert di errore 
            mostraAlertErrore(e.getMessage() + "L'applicazione si avvierà con archivio vuoto");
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
        primaryStage.setMaximized(true);
        primaryStage.show();
    }

    /**
     * @brief Mostra una finestra di dialogo di errore stilizzata come card verticale.
     * @param messaggio Testo descrittivo dell'errore da visualizzare all'operatore.
     */
    private void mostraAlertErrore(String messaggio) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle("Errore");
        alert.setHeaderText(null);
        alert.setGraphic(null);

        DialogPane pane = alert.getDialogPane();
        pane.getStyleClass().removeAll("alert", "error", "confirmation", "information");
        pane.getStyleClass().add("alert-card");
        pane.setPadding(Insets.EMPTY);
        pane.setPrefWidth(340);
        pane.setMinWidth(340);
        pane.setMaxWidth(340);

        URL cssUrl = getClass().getResource(PERCORSO_CSS);
        if (cssUrl != null) {
            pane.getStylesheets().add(cssUrl.toExternalForm());
        }

        for (ButtonType bt : pane.getButtonTypes()) {
            Node btn = pane.lookupButton(bt);
            if (btn != null) {
                btn.setVisible(false);
                btn.setManaged(false);
            }
        }

        SVGPath svg = new SVGPath();
        svg.getStyleClass().add("alert-card-svg");
        svg.setContent("M0 0 L22 22 M22 0 L0 22");

        StackPane icona = new StackPane(svg);
        icona.getStyleClass().addAll("alert-card-icon-badge", "alert-icon-error");

        Label lblTitolo = new Label("Errore");
        lblTitolo.getStyleClass().addAll("alert-card-title", "alert-title-error");
        VBox.setMargin(lblTitolo, new Insets(16, 0, 0, 0));

        Region spacerSopra = new Region();
        spacerSopra.setMinHeight(18);
        VBox.setVgrow(spacerSopra, Priority.ALWAYS);

        Label lblMessaggio = new Label(messaggio);
        lblMessaggio.getStyleClass().add("alert-card-message");
        lblMessaggio.setWrapText(true);
        lblMessaggio.setTextAlignment(TextAlignment.CENTER);
        lblMessaggio.setAlignment(Pos.CENTER);
        lblMessaggio.setMaxWidth(276);

        Region spacerSotto = new Region();
        spacerSotto.setMinHeight(18);
        VBox.setVgrow(spacerSotto, Priority.ALWAYS);

        Button btnOk = new Button("OK");
        btnOk.getStyleClass().add("alert-card-btn-error");
        btnOk.setMaxWidth(Double.MAX_VALUE);
        btnOk.setDefaultButton(true);
        btnOk.setOnAction(e -> {
            alert.setResult(ButtonType.OK);
            alert.close();
        });

        VBox card = new VBox(0, icona, lblTitolo, spacerSopra, lblMessaggio, spacerSotto, btnOk);
        card.setAlignment(Pos.TOP_CENTER);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setPrefHeight(340);
        card.setMinHeight(340);
        card.getStyleClass().add("alert-card-box");

        pane.setContent(card);
        alert.showAndWait();
    }

    /**
     * @brief Configura l'icona dell'applicazione.
     *
     * Registra un listener che imposta l'icona su ogni finestra (Stage primario,
     * Alert, Dialog e popup) nel momento in cui viene aperta, e imposta l'icona
     * nel Dock su macOS.
     */
    @SuppressWarnings("restriction")
    private void impostaIconaApplicazione() {
        URL iconUrl = getClass().getResource(PERCORSO_ICONA);
        if (iconUrl == null) {
            return;
        }

        // Icona delle finestre (Windows / Linux): l'immagine è caricata una sola volta e riusata
        Image icona = new Image(iconUrl.toExternalForm());
        com.sun.javafx.stage.StageHelper.getStages().addListener((ListChangeListener<Stage>) change -> {
            while (change.next()) {
                if (change.wasAdded()) {
                    for (Stage stage : change.getAddedSubList()) {
                        if (stage.getIcons().isEmpty()) {
                            stage.getIcons().add(icona);
                        }
                    }
                }
            }
        });

        // Icona nel Dock su macOS (JDK 8, via reflection per restare compatibile con Windows)
        if (System.getProperty("os.name").toLowerCase().contains("mac")) {
            try {
                java.awt.Image awtImage = java.awt.Toolkit.getDefaultToolkit().getImage(iconUrl);
                Class<?> appClass = Class.forName("com.apple.eawt.Application");
                Object macApp = appClass.getMethod("getApplication").invoke(null);
                appClass.getMethod("setDockIconImage", java.awt.Image.class).invoke(macApp, awtImage);
            } catch (Exception ignored) {
                // Se il JDK in uso non espone l'API macOS, l'app prosegue normalmente
            }
        }
    }

    /**
     * @brief Punto di ingresso standard dell'applicazione.
     * @param args Argomenti passati da riga di comando.
     */
    public static void main(String[] args) {
        launch(args);
    }
}