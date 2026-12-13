package gruppo24.controller;

/**
 * @brief Enumerazione dei percorsi dei file FXML dell'interfaccia grafica.
 *
 * Centralizza i riferimenti alle viste per evitare stringhe hard-coded nei controller.
 */
public enum PercorsoFXML {

    /** Percorso della finestra principale dell'applicazione. */
    FINESTRA_PRINCIPALE("/fxml/FinestraPrincipale.fxml"),
    /** Percorso della sezione Home (dashboard iniziale). */
    SEZIONE_HOME("/fxml/SezioneHome.fxml"),
    

    /** Percorso della sezione dedicata alle prenotazioni. */
    SEZIONE_PRENOTAZIONI("/fxml/SezionePrenotazioni.fxml"),

    /** Percorso della sezione dedicata alla gestione delle aule. */
    SEZIONE_AULE("/fxml/SezioneAule.fxml"),

    /** Percorso della sezione dedicata alla gestione dei docenti. */
    SEZIONE_DOCENTI("/fxml/SezioneDocenti.fxml"),

    /** Percorso della finestra di dialogo per l'inserimento di una prenotazione. */
    DIALOGO_PRENOTAZIONE("/fxml/DialogoPrenotazione.fxml"),

    /** Percorso della finestra di dialogo per l'inserimento o la modifica di un'aula. */
    DIALOGO_AULA("/fxml/DialogoAula.fxml"),

    /** Percorso della finestra di dialogo per l'inserimento o la modifica di un docente. */
    DIALOGO_DOCENTE("/fxml/DialogoDocente.fxml"),

    /** Percorso della finestra di dialogo per la ricerca delle aule disponibili. */
    DIALOGO_DISPONIBILITA("/fxml/DialogoDisponibilita.fxml"),

    /** Percorso della finestra di dialogo con lo storico delle prenotazioni concluse. */
    DIALOGO_STORICO("/fxml/DialogoStorico.fxml");

    /** Percorso relativo del file FXML nella cartella delle risorse. */
    private final String percorso;

    /**
     * @brief Associa il percorso del file FXML alla costante enumerativa.
     * @param percorso Percorso relativo della risorsa FXML.
     */
    PercorsoFXML(String percorso) {
        this.percorso = percorso;
    }

    /**
     * @brief Restituisce il percorso del file FXML associato alla costante.
     * @return Stringa contenente il percorso della risorsa FXML.
     */
    public String getPercorso() {
        return percorso;
    }
}