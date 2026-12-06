package gruppo24.controller;

import java.net.URL;
import gruppo24.model.Applicazione;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Control;
import javafx.scene.control.DialogPane;

/**
 * @brief Classe astratta di base per tutti i controller dell'interfaccia
 *        grafica.
 *
 *        Centralizza il riferimento all'interfaccia del Model la classe
 *        Applicazione({@link Applicazione}),
 *        centralizza inoltre la visualizzazione delle finestre di notifica
 *        standard e la gestione
 *        dell'evidenziazione grafica dei campi non validi.
 */
public abstract class ControllerGenerico {

    // =========================================================================
    // 1. COSTANTI E ATTRIBUTI
    // =========================================================================

    // --- Costanti grafiche (CSS) ---

    /** Classe CSS applicata ai campi di input che contengono valori non validi. */
    protected static final String CLASSE_ERRORE = "campo-errore";
    private static final String PERCORSO_CSS = "/css/style.css";
    private static final String CLASSE_ALERT_ERRORE = "alert-error";
    private static final String CLASSE_ALERT_INFO = "alert-info";
    private static final String CLASSE_ALERT_CONFERMA = "alert-confirm";

    // --- Riferimenti al Model ---

    /** Riferimento unico alla facade del livello Model. */
    protected Applicazione applicazione;

    // =========================================================================
    // 2. METODI ASTRATTI (da implementare nelle sottoclassi)
    // =========================================================================

    // --- Inizializzazione e gestione dati ---

    /**
     * @brief Metodo hook invocato automaticamente dopo l'iniezione di
     *        {@link #applicazione}.
     *
     *        Ogni sottoclasse concreta lo implementa per caricare i dati iniziali
     *        dal Model o configurare lo stato della propria vista.
     */
    protected abstract void inizializzaDati();

    // =========================================================================
    // 3. METODI CONCRETI (da implementare qui)
    // =========================================================================

    // --- Collegamento con il Model ---

    /**
     * @brief Inietta il riferimento al Model e avvia l'inizializzazione dei dati.
     * @param applicazione Istanza della facade {@link Applicazione} condivisa
     *                     dall'app.
     */
    public void setApplicazione(Applicazione applicazione) {
        throw new UnsupportedOperationException("Da implementare");
    }

    // --- Finestre di notifica e conferma (Alert) ---

    /**
     * @brief Mostra una finestra di dialogo di errore bloccante.
     * @param messaggio Testo descrittivo dell'errore da visualizzare all'operatore.
     */
    protected void mostraErrore(String messaggio) {
        creaAlert(Alert.AlertType.ERROR, "Errore", messaggio, CLASSE_ALERT_ERRORE).showAndWait();
    }

    /**
     * @brief Mostra una finestra di dialogo informativa o di conferma operazione.
     * @param messaggio Testo informativo da visualizzare all'operatore.
     */
    protected void mostraInfo(String messaggio) {
        creaAlert(Alert.AlertType.INFORMATION, "Informazione", messaggio, CLASSE_ALERT_INFO).showAndWait();
    }

    /**
     * @brief Mostra una finestra di conferma preventiva prima di un'azione
     *        irreversibile.
     * @param messaggio Domanda o riepilogo dell'operazione da confermare.
     * @return {@code true} se l'operatore conferma, {@code false} se annulla.
     */
    protected boolean chiediConferma(String messaggio) {
        Alert alert = creaAlert(Alert.AlertType.CONFIRMATION, "Conferma operazione", messaggio, CLASSE_ALERT_CONFERMA);
        return alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    // --- Validazione grafica dei campi (CSS) ---

    /**
     * @brief Evidenzia graficamente un campo di input non valido.
     * @param campo Controllo JavaFX a cui applicare lo stile di errore.
     */
    protected void segnaErrore(Control campo) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Rimuove l'evidenziazione di errore da uno o più campi di input.
     * @param campi Elenco variabile di controlli JavaFX da ripristinare.
     */
    protected void pulisciErrori(Control... campi) {
        throw new UnsupportedOperationException("Da implementare");
    }

    private Alert creaAlert(Alert.AlertType tipo, String titolo, String messaggio, String classeCss) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titolo);
        alert.setHeaderText(titolo);
        alert.setContentText(messaggio);

        DialogPane pane = alert.getDialogPane();
        URL cssUrl = getClass().getResource(PERCORSO_CSS);
        if (cssUrl != null) {
            pane.getStylesheets().add(cssUrl.toExternalForm());
        }
        pane.getStyleClass().add(classeCss);
        return alert;
    }
}