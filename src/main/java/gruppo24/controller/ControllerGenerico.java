package gruppo24.controller;

import gruppo24.model.Applicazione;
import java.net.URL;

import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Control;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.TextAlignment;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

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

    /** Percorso del foglio di stile CSS applicato alle finestre Alert. */
    private static final String PERCORSO_CSS = "/css/style.css";

    // --- Riferimenti al Model ---

    /** Riferimento unico alla facade del livello Model. */
    protected Applicazione applicazione;

    // --- Aggiornamento automatico ---
    
    /** Timer che esegue l'aggiornamento della vista a ogni cambio di minuto. */
    private Timeline aggiornamentoAutomatico;

    /** Minuto in cui è stato eseguito l'ultimo aggiornamento automatico. */
    private LocalTime minutoUltimoAggiornamento;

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
        this.applicazione = applicazione;
        
        inizializzaDati();
    }

    // --- Finestre di notifica e conferma (Alert) ---

    /**
     * @brief Mostra una finestra di dialogo di errore bloccante.
     * @param messaggio Testo descrittivo dell'errore da visualizzare all'operatore.
     */
    protected void mostraErrore(String messaggio) {
        creaAlert(Alert.AlertType.ERROR, "Errore", messaggio).showAndWait();
    }

    /**
     * @brief Mostra una finestra di dialogo informativa o di conferma operazione.
     * @param messaggio Testo informativo da visualizzare all'operatore.
     */
    protected void mostraInfo(String messaggio) {
        creaAlert(Alert.AlertType.INFORMATION, "Informazione", messaggio).showAndWait();
    }

    /**
     * @brief Mostra una finestra di conferma preventiva prima di un'azione
     *        irreversibile.
     * @param messaggio Domanda o riepilogo dell'operazione da confermare.
     * @return {@code true} se l'operatore conferma, {@code false} se annulla.
     */
    protected boolean chiediConferma(String messaggio) {
        Alert alert = creaAlert(Alert.AlertType.CONFIRMATION, "Conferma operazione", messaggio);
        return alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    // --- Validazione grafica dei campi (CSS) ---

    /**
     * @brief Evidenzia graficamente un campo di input non valido.
     * @param campo Controllo JavaFX a cui applicare lo stile di errore.
     */
    protected void segnaErrore(Control campo) {
        if(campo != null && !campo.getStyleClass().contains(CLASSE_ERRORE))
            campo.getStyleClass().add(CLASSE_ERRORE);
    }

    /**
     * @brief Rimuove l'evidenziazione di errore da uno o più campi di input.
     * @param campi Elenco variabile di controlli JavaFX da ripristinare.
     */
    protected void pulisciErrori(Control... campi) {
        for (Control c : campi){
            if(c != null)
                c.getStyleClass().removeAll(CLASSE_ERRORE);
        }
    }

    // --- Aggiornamento automatico della vista ---

    /**
     * @brief Esegue un'azione a ogni cambio di minuto, finché la vista è visualizzata.
     *
     * L'ora viene controllata ogni secondo e l'azione viene eseguita solo quando cambia il minuto.
     * Il timer si ferma quando il nodo indicato viene tolto dalla finestra (cambio di sezione)
     * oppure quando la sua finestra viene chiusa (finestre di dialogo).
     *
     * @param nodo   Elemento della vista usato per capire se è ancora visualizzata.
     * @param azione Operazione da eseguire a ogni cambio di minuto.
     */
    protected void avviaAggiornamentoOgniMinuto(Node nodo, Runnable azione) {

        minutoUltimoAggiornamento = LocalTime.now().truncatedTo(ChronoUnit.MINUTES);

        // Ogni secondo si confronta il minuto attuale con quello dell'ultimo aggiornamento
        aggiornamentoAutomatico = new Timeline(new KeyFrame(Duration.seconds(1), evento -> {

            // Se la finestra che contiene il nodo è stata chiusa, il timer si ferma
            if (nodo.getScene() != null && nodo.getScene().getWindow() != null
                    && !nodo.getScene().getWindow().isShowing()) {
                aggiornamentoAutomatico.stop();
                return;
            }

            LocalTime minutoAttuale = LocalTime.now().truncatedTo(ChronoUnit.MINUTES);

            if (!minutoAttuale.equals(minutoUltimoAggiornamento)) {
                minutoUltimoAggiornamento = minutoAttuale;
                azione.run();
            }
        }));

        // Una Timeline esegue un solo ciclo: in questo modo i cicli si ripetono finché il timer non viene fermato
        aggiornamentoAutomatico.setCycleCount(Animation.INDEFINITE);
        aggiornamentoAutomatico.play();

        // Il timer si ferma quando il nodo esce dalla finestra e riparte se torna visibile
        nodo.sceneProperty().addListener((osservabile, vecchiaScena, nuovaScena) -> {
            if (nuovaScena == null) {
                aggiornamentoAutomatico.stop();
            } else {
                aggiornamentoAutomatico.play();
            }
        });
    }

    // =========================================================================
    // 4. METODI DI SUPPORTO INTERNI
    // =========================================================================

    // --- Costruzione Alert a Card verticale ---

    /**
     * @brief Crea una finestra {@link Alert} stilizzata come card verticale.
     * @param tipo      Tipologia dell'avviso (ERROR, CONFIRMATION, INFORMATION).
     * @param titolo    Titolo mostrato sotto l'icona e nella barra della finestra.
     * @param messaggio Testo descrittivo del messaggio.
     * @return Istanza di {@link Alert} pronta per essere visualizzata.
     */
    private Alert creaAlert(Alert.AlertType tipo, String titolo, String messaggio) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titolo);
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

        Node icona = creaIconaAlert(tipo);

        Label lblTitolo = new Label(titolo);
        lblTitolo.getStyleClass().addAll("alert-card-title", classeTitoloAlert(tipo));
        VBox.setMargin(lblTitolo, new Insets(16, 0, 0, 0));

        Region spacerSopra = new Region();
        spacerSopra.setMinHeight(18);
        VBox.setVgrow(spacerSopra, Priority.ALWAYS);

        Label lblMessaggio = new Label(messaggio);
        lblMessaggio.getStyleClass().add("alert-card-message");
        lblMessaggio.setWrapText(true);
        lblMessaggio.setMinHeight(Region.USE_PREF_SIZE);
        lblMessaggio.setTextAlignment(TextAlignment.CENTER);
        lblMessaggio.setAlignment(Pos.CENTER);
        lblMessaggio.setMaxWidth(276);

        Region spacerSotto = new Region();
        spacerSotto.setMinHeight(18);
        VBox.setVgrow(spacerSotto, Priority.ALWAYS);

        Node barraAzioni = creaPulsantiAlert(alert, tipo);

        VBox card = new VBox(0, icona, lblTitolo, spacerSopra, lblMessaggio, spacerSotto, barraAzioni);
        card.setAlignment(Pos.TOP_CENTER);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setPrefHeight(Region.USE_COMPUTED_SIZE);
        card.setMinHeight(340);
        card.getStyleClass().add("alert-card-box");

        pane.setContent(card);
        return alert;
    }

    /**
     * @brief Restituisce la classe CSS del titolo abbinata al tipo di Alert.
     */
    private String classeTitoloAlert(Alert.AlertType tipo) {
        if (tipo == Alert.AlertType.ERROR) {
            return "alert-title-error";
        } else if (tipo == Alert.AlertType.CONFIRMATION) {
            return "alert-title-confirm";
        }
        return "alert-title-info";
    }

    /**
     * @brief Crea il badge circolare con icona vettoriale per l'intestazione della
     *        card.
     */
    private Node creaIconaAlert(Alert.AlertType tipo) {
        SVGPath svg = new SVGPath();
        svg.getStyleClass().add("alert-card-svg");
        String classeColore;

        if (tipo == Alert.AlertType.ERROR) {
            svg.setContent("M0 0 L22 22 M22 0 L0 22");
            classeColore = "alert-icon-error";
        } else if (tipo == Alert.AlertType.CONFIRMATION) {
            svg.setContent("M0 11 L8 19 L24 3");
            classeColore = "alert-icon-confirm";
        } else {
            svg.setContent("M0 0 V1 M0 7 V22");
            classeColore = "alert-icon-info";
        }

        StackPane badge = new StackPane(svg);
        badge.getStyleClass().addAll("alert-card-icon-badge", classeColore);
        return badge;
    }

    /**
     * @brief Crea i pulsanti di conferma/chiusura in fondo alla card.
     */
    private Node creaPulsantiAlert(Alert alert, Alert.AlertType tipo) {
        if (tipo == Alert.AlertType.CONFIRMATION) {
            Button btnAnnulla = new Button("Annulla");
            btnAnnulla.getStyleClass().add("alert-card-btn-cancel");
            btnAnnulla.setMaxWidth(Double.MAX_VALUE);
            btnAnnulla.setCancelButton(true);
            btnAnnulla.setOnAction(e -> {
                alert.setResult(ButtonType.CANCEL);
                alert.close();
            });

            Button btnOk = new Button("Conferma");
            btnOk.getStyleClass().add("alert-card-btn-confirm");
            btnOk.setMaxWidth(Double.MAX_VALUE);
            btnOk.setDefaultButton(true);
            btnOk.setOnAction(e -> {
                alert.setResult(ButtonType.OK);
                alert.close();
            });

            HBox.setHgrow(btnAnnulla, Priority.ALWAYS);
            HBox.setHgrow(btnOk, Priority.ALWAYS);
            HBox box = new HBox(10, btnAnnulla, btnOk);
            box.setMaxWidth(Double.MAX_VALUE);
            return box;
        }

        Button btnOk = new Button("OK");
        btnOk.getStyleClass().add(tipo == Alert.AlertType.ERROR
                ? "alert-card-btn-error"
                : "alert-card-btn-info");
        btnOk.setMaxWidth(Double.MAX_VALUE);
        btnOk.setDefaultButton(true);
        btnOk.setOnAction(e -> {
            alert.setResult(ButtonType.OK);
            alert.close();
        });
        return btnOk;
    }
}