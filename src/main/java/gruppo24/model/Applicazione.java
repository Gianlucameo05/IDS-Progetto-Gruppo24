package gruppo24.model;

import gruppo24.exception.*;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * @brief Coordina le operazioni dell'utente su aule, docenti e prenotazioni. Contiene i tre gestori e l'archivio. 
 * Dopo ogni operazione che modifica i dati salva automaticamente su file (RF-PER-01).
 */
public class Applicazione {
    private final GestoreAule gestoreAule;
    private final GestoreDocenti gestoreDocenti;
    private final GestorePrenotazioni gestorePrenotazioni;
    private final Archivio archivio;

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
        throw new UnsupportedOperationException();
    }

    /**
     * @brief Inserisce una nuova aula e salva i dati.
     * 
     * @param aula  l'aula da inserire
     * @throws ElementoDuplicatoException  se esiste già un'aula con lo stesso codice
     * @throws ErroreArchivioException  se il salvataggio su file non riesce
     */
    public void inserisciAula(Aula aula) throws ElementoDuplicatoException, ErroreArchivioException {
        throw new UnsupportedOperationException();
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
        throw new UnsupportedOperationException();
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
        throw new UnsupportedOperationException();
    }

    /**
     * @brief Inserisce un nuovo docente e salva i dati.
     * 
     * @param docente  il docente da inserire
     * @throws ElementoDuplicatoException  se esiste già un docente con la stessa e-mail
     * @throws ErroreArchivioException  se il salvataggio su file non riesce
     */
    public void inserisciDocente(Docente docente) throws ElementoDuplicatoException, ErroreArchivioException {
        throw new UnsupportedOperationException();
    }

    /**
     * @brief Modifica i dati di un docente esistente e salva i dati.
     * 
     * @param email  l'e-mail attuale del docente da modificare
     * @param nuoviDati  il docente con i nuovi dati
     * @throws ElementoNonTrovatoException  se non esiste un docente con quell'e-mail
     * @throws ElementoDuplicatoException  se la nuova e-mail è già usata da un altro docente
     * @throws ErroreArchivioException  se il salvataggio su file non riesce
     */
    public void modificaDocente(String email, Docente nuoviDati) throws ElementoNonTrovatoException, ElementoDuplicatoException, ErroreArchivioException {
        throw new UnsupportedOperationException();
    }

    /**
     * @brief Elimina un docente senza prenotazioni e salva i dati (RF-DOC-04).
     * 
     * @param email  l'e-mail del docente da eliminare
     * @throws ElementoNonTrovatoException  se non esiste un docente con quell'e-mail
     * @throws DocenteInUsoException  se il docente ha prenotazioni
     * @throws ErroreArchivioException  se il salvataggio su file non riesce
     */
    public void eliminaDocente(String email) throws ElementoNonTrovatoException, DocenteInUsoException, ErroreArchivioException {
        throw new UnsupportedOperationException();
    }

    /**
     * @brief Inserisce una prenotazione singola e salva i dati.
     * 
     * @param aula  l'aula da prenotare
     * @param docente  il docente responsabile
     * @param tipo  il tipo di attività
     * @param denominazione  il nome del corso o dell'evento
     * @param data  la data della prenotazione
     * @param oraInizio  l'ora di inizio
     * @param oraFine  l'ora di fine, successiva all'ora di inizio
     * @throws SovrapposizioneException  se l'aula è occupata o il docente è impegnato nella fascia
     * @throws ErroreArchivioException  se il salvataggio su file non riesce
     */
    public void inserisciPrenotazioneSingola(Aula aula, Docente docente, TipoAttivita tipo, String denominazione, LocalDate data, LocalTime oraInizio, LocalTime oraFine) throws SovrapposizioneException, ErroreArchivioException {
        throw new UnsupportedOperationException();
    }

    /**
     * @brief Inserisce una serie di prenotazioni settimanali e salva i dati.
     * 
     * @param aula  l'aula da prenotare
     * @param docente  il docente responsabile
     * @param tipo  il tipo di attività
     * @param denominazione  il nome del corso o dell'evento
     * @param dataPrimaOccorrenza  la data della prima occorrenza
     * @param oraInizio  l'ora di inizio di ogni occorrenza
     * @param oraFine  l'ora di fine di ogni occorrenza
     * @param dataTermine  la data dell'ultima occorrenza possibile, inclusa
     * @throws SovrapposizioneException  se almeno un'occorrenza è in conflitto; non viene inserita nessuna occorrenza
     * @throws ErroreArchivioException  se il salvataggio su file non riesce
     */
    public void inserisciPrenotazioneRicorrente(Aula aula, Docente docente, TipoAttivita tipo, String denominazione, LocalDate dataPrimaOccorrenza, LocalTime oraInizio, LocalTime oraFine, LocalDate dataTermine) throws SovrapposizioneException, ErroreArchivioException {
        throw new UnsupportedOperationException();
    }

    /**
     * @brief Cancella una singola prenotazione e salva i dati.
     * 
     * @param codice  il codice della prenotazione da cancellare
     * @throws ElementoNonTrovatoException  se non esiste una prenotazione con quel codice
     * @throws ErroreArchivioException  se il salvataggio su file non riesce
     */
    public void cancellaPrenotazione(int codice) throws ElementoNonTrovatoException, ErroreArchivioException {
        throw new UnsupportedOperationException();
    }

    /**
     * @brief Cancella le occorrenze future di una serie e salva i dati. 
     * 
     * @param idSerie  l'identificativo della serie
     * @param dataRiferimento  la data oltre la quale le occorrenze vengono cancellate
     * @throws ErroreArchivioException  se il salvataggio su file non riesce
     */
    public void cancellaFutureDellaSerie(String idSerie, LocalDate dataRiferimento) throws ErroreArchivioException {
        throw new UnsupportedOperationException();
    }
}
