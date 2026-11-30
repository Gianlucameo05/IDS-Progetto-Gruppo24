package gruppo24.model;

import java.util.List;

/**
 * @brief Contiene i dati letti dal file dell'archivio: aule, docenti e prenotazioni.
 * 
 */
public class DatiArchivio {
    private List<Aula> aule;
    private List<Docente> docenti;
    private List<Prenotazione> prenotazioni;

    /**
     * @brief Crea un oggetto con le tre liste di dati.
     * 
     * @param aule  la lista delle aule
     * @param docenti  la lista dei docenti
     * @param prenotazioni  la lista delle prenotazioni
     */
    public DatiArchivio(List<Aula> aule, List<Docente> docenti, List<Prenotazione> prenotazioni) {
        this.aule = aule;
        this.docenti = docenti;
        this.prenotazioni = prenotazioni;
    }
}
