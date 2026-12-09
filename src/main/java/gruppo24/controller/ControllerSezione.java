package gruppo24.controller;

import java.io.IOException;
import java.util.function.Consumer;
import java.net.URL;

import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;

/**
 * @brief Classe astratta per i controller delle sezioni principali con tabella.
 *
 *        Definisce il contratto di aggiornamento della tabella e centralizza
 *        l'apertura delle finestre di dialogo modali con iniezione automatica del Model.
 */
public abstract class ControllerSezione extends ControllerGenerico {

    // =========================================================================
    // 1. METODI ASTRATTI (da implementare nelle sottoclassi)
    // =========================================================================

    // --- Gestione e aggiornamento della tabella ---

    /**
     * @brief Ricarica i dati dal Model e aggiorna la tabella della sezione.
     */
    protected abstract void aggiornaTabella();

    // =========================================================================
    // 2. METODI CONCRETI (implementati in ControllerSezione)
    // =========================================================================

    // --- Apertura finestre di dialogo modali ---

    /**
     * @brief Apre una finestra di dialogo modale e aggiorna la tabella in caso di
     *        conferma.
     * @param <T>           Tipo concreto del controller del dialogo, sottoclasse di
     *                      {@link ControllerFinestraDialogo}.
     * @param vista         Percorso FXML del dialogo da aprire.
     * @param titolo        Titolo mostrato nella barra della finestra modale.
     * @param configuratore Operazione opzionale (può essere {@code null}) per
     *                      passare dati iniziali
     *                      al controller del dialogo prima della visualizzazione.
     * @return {@code true} se l'operatore ha confermato l'operazione nel dialogo,
     *         {@code false} altrimenti.
     */
    protected <T extends ControllerFinestraDialogo> boolean apriDialogo(PercorsoFXML vista, String titolo, Consumer<T> configuratore) {

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(vista.getPercorso()));
            Parent root = loader.load();

            T controller = loader.getController();
            controller.setApplicazione(this.applicazione);

            if (configuratore != null)
                configuratore.accept(controller);

            Stage stage = new Stage();

            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle(titolo);
            stage.setResizable(false);

            Scene scena = new Scene(root);

            URL cssUrl = getClass().getResource("/css/style.css");

            if (cssUrl != null)
                scena.getStylesheets().add(cssUrl.toExternalForm());

            stage.setScene(scena);

            stage.showAndWait();

            boolean confermato = controller.isConfermato();

            if (confermato)
                aggiornaTabella();

            return confermato;

        } catch (IOException e) {
            mostraErrore("Impossibile aprire la finestra: " + e.getMessage());
            return false;
        }
    }
}