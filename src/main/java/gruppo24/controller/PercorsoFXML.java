package gruppo24.controller;

public enum PercorsoFXML {

    FINESTRA_PRINCIPALE("/fxml/FinestraPrincipale.fxml"),
    SEZIONE_PRENOTAZIONI("/fxml/SezionePrenotazioni.fxml"),
    SEZIONE_AULE("/fxml/SezioneAule.fxml"),
    SEZIONE_DOCENTI("/fxml/SezioneDocenti.fxml"),
    DIALOGO_PRENOTAZIONE("/fxml/DialogoPrenotazione.fxml"),
    DIALOGO_AULA("/fxml/DialogoAula.fxml"),
    DIALOGO_DOCENTE("/fxml/DialogoDocente.fxml"),
    DIALOGO_DISPONIBILITA("/fxml/DialogoDisponibilita.fxml");

    private final String percorso;

    private PercorsoFXML(String percorso) {
        this.percorso = percorso;
    }

    public String getPercorso() {
        return percorso;
    }
    
}