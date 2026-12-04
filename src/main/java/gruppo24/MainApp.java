package gruppo24;

import javafx.application.Application;
import javafx.stage.Stage;

/**
 * @brief Classe di avvio dell'applicazione JavaFX.
 *
 * Inizializza il livello Model tramite {@link gruppo24.model.Applicazione},
 * carica la finestra principale da FXML e configura lo {@link Stage} primario.
 */
public class MainApp extends Application {

    /** Titolo mostrato nella barra della finestra principale. */
    private static final String TITOLO_APPLICAZIONE = "Gestione Prenotazione Aule";

    /** Percorso del foglio di stile CSS principale dell'interfaccia. */
    private static final String PERCORSO_CSS = "/css/style.css";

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
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Punto di ingresso standard dell'applicazione.
     * @param args Argomenti passati da riga di comando.
     */
    public static void main(String[] args) {
        launch(args);
    }
}