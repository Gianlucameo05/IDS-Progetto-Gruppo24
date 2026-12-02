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

    /**
     * @brief Inserisce una nuova aula e salva i dati.
     * 
     * @param aula  l'aula da inserire
     * @throws ElementoDuplicatoException  se esiste già un'aula con lo stesso codice
     * @throws ErroreArchivioException  se il salvataggio su file non riesce
     */
    public void inserisciAula (Aula aula) throws ElementoDuplicatoException, ErroreArchivioException {
    }

    /**
     * @brief Modifica i dati di un'aula esistente e salva i dati.
     * 
     * @param codice  il codice dell'aula da modificare
     * @param nuoviDati  l'aula con i nuovi dati
     * @throws ElementoNonTrovatoException  se non esiste un'aula con quel codice
     * @throws ErroreArchivioException  se il salvataggio su file non riesce
     */
    public void modificaAula(String codice, Aula nuoviDati) throws ElementoNonTrovatoException, ErroreArchivioException {
    }

    /**
     * @brief Elimina un'aula senza prenotazioni e salva i dati (RF-AUL-03).
     * 
     * @param codice  il codice dell'aula da eliminare
     * @throws ElementoNonTrovatoException  se non esiste un'aula con quel codice
     * @throws AulaInUsoException  se l'aula ha prenotazioni
     * @throws ErroreArchivioException  se il salvataggio su file non riesce
     */
    public void eliminaAula(String codice) throws ElementoNonTrovatoException, AulaInUsoException, ErroreArchivioException {
    }
}
