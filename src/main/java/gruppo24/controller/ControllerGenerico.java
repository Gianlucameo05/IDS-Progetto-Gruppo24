package gruppo24.controller;

import gruppo24.model.Applicazione;
import javafx.scene.control.Control;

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
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Mostra una finestra di dialogo informativa o di conferma operazione.
     * @param messaggio Testo informativo da visualizzare all'operatore.
     */
    protected void mostraInfo(String messaggio) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Mostra una finestra di conferma preventiva prima di un'azione
     *        irreversibile.
     * @param messaggio Domanda o riepilogo dell'operazione da confermare.
     * @return {@code true} se l'operatore conferma, {@code false} se annulla.
     */
    protected boolean chiediConferma(String messaggio) {
        throw new UnsupportedOperationException("Da implementare");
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
}