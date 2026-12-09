package gruppo24.controller;

import javafx.scene.Node;
import javafx.stage.Stage;

/**
 * @brief Classe astratta per i controller delle finestre di dialogo modali.
 *
 *        Gestisce lo stato di conferma dell'operazione e la chiusura dello
 *        Stage associato, permettendo alla sezione chiamante di sapere
 *        se aggiornare la propria tabella.
 */
public abstract class ControllerFinestraDialogo extends ControllerGenerico {

    // =========================================================================
    // 1. ATTRIBUTI DI STATO
    // =========================================================================

    // --- Esito dell'interazione ---

    /**
     * Indica se l'operatore ha confermato con successo l'operazione nel dialogo.
     */
    private boolean confermato;

    // =========================================================================
    // 2. METODI CONCRETI (implementati in ControllerFinestraDialogo)
    // =========================================================================

    // --- Lettura dell'esito (interfaccia pubblica) ---

    /**
     * @brief Restituisce l'esito dell'interazione nella finestra di dialogo.
     * @return {@code true} se l'operazione è stata confermata, {@code false} se
     *         annullata.
     */
    public boolean isConfermato() {
        return confermato;
    }

    // --- Gestione chiusura finestra ---

    /**
     * @brief Imposta l'esito come confermato e chiude la finestra di dialogo.
     * @param nodo Un qualsiasi nodo grafico appartenente alla finestra da chiudere.
     */
    protected void confermaEChiudi(Node nodo) {
        confermato = true;
        chiudiFinestra(nodo);
    }

    /**
     * @brief Chiude la finestra di dialogo senza confermare l'operazione (es. clic
     *        su Annulla).
     * @param nodo Un qualsiasi nodo grafico appartenente alla finestra da chiudere.
     */
    protected void chiudiFinestra(Node nodo) {
               // se il nodo non è in una finestra non c'è niente da chiudere
        if (nodo == null || nodo.getScene() == null) {
            return;
        }
        // risalgo dal nodo alla finestra e la chiudo
        Stage stage = (Stage) nodo.getScene().getWindow();
        if (nodo != null && nodo.getScene() != null
                && nodo.getScene().getWindow() instanceof Stage) {
            Stage stage = (Stage) nodo.getScene().getWindow();
            stage.close();
        }
    }
}