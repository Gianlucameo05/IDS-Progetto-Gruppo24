package gruppo24.model;

import gruppo24.exception.*;

/**
 * @brief Coordina le operazioni dell'utente su aule, docenti e prenotazioni. Contiene i tre gestori e l'archivio. 
 * Dopo ogni operazione che modifica i dati salva automaticamente su file (RF-PER-01).
 */
public class Applicazione {
    private GestoreAule gestoreAule;
    private GestoreDocenti gestoreDocenti;
    private GestorePrenotazioni gestorePrenotazioni;
    private Archivio archivio;

    /**
     * @brief Crea l'applicazione con i gestori vuoti e l'archivio.
     */
    public Applicazione() {
        this.gestoreAule = new GestoreAule();
        this.gestoreDocenti = new GestoreDocenti();
        this.gestorePrenotazioni = new GestorePrenotazioni();
        this.archivio = new Archivio();
    }

    /**
     * @brief Carica i dati dall'archivio all'avvio (RF-PER-02).
     * Se il file non esiste, l'applicazione parte senza dati.
     * 
     * @throws ErroreArchivioException  se il file non è leggibile; l'applicazione parte senza dati
     */
    public void avvia() throws ErroreArchivioException {
    }
}
