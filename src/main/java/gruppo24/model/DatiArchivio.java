package gruppo24.model;

import java.util.List;

/**
 * @brief Contiene i dati letti dal file dell'archivio: aule, docenti e prenotazioni.
 */
public class DatiArchivio {
    private final List<Aula> aule;
    private final List<Docente> docenti;
    private final List<Prenotazione> prenotazioni;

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

    /**
     * @brief Restituisce le aule.
     * 
     * @return  la lista delle aule
     */
    public List<Aula> getAule() {
        return aule;
    }

    /**
     * @brief Restituisce i docenti.
     * 
     * @return  la lista dei docenti
     */
    public List<Docente> getDocenti() {
        return docenti;
    }

    /**
     * @brief Restituisce le prenotazioni.
     * 
     * @return  la lista delle prenotazioni
     */
    public List<Prenotazione> getPrenotazioni() {
        return prenotazioni;
    }
}

