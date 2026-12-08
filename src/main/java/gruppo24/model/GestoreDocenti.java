package gruppo24.model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import gruppo24.exception.*;

/**
 * @brief Gestisce la collezione dei docenti registrati nel sistema.
 *
 *        Fornisce le operazioni di inserimento, modifica, eliminazione,
 *        ricerca,
 *        ordinamento e caricamento in memoria dei docenti, garantendo
 *        l'univocità
 *        dell'indirizzo e-mail istituzionale.
 */
public class GestoreDocenti {

    // Attributo d'istanza, final, evitiamo che la reference alla collezione venga
    // modificata
    private final Map<String, Docente> mappaDocenti;

    /**
     * @brief Costruttore predefinito.
     *
     *        Inizializza la collezione interna dei docenti come mappa vuota.
     */
    public GestoreDocenti() {
        this.mappaDocenti = new LinkedHashMap<>();
    }

    /**
     * @brief Metodo di servizio che normalizza una email passata come parametro 
     * 
     * @param email email da normalizzare 
     * @return email normalizzata da usare come key nella map 
     */
    private String normalizzaEmail(String email) {
        return email.toLowerCase().trim();
    }

    /**
     * @brief Inserisce un nuovo docente nella collezione.
     *
     * @param docente Oggetto Docente da registrare nel sistema.
     * @throws ElementoDuplicatoException Se esiste già un docente registrato con la
     *                                    stessa e-mail istituzionale.
     */
    public void inserisci(Docente docente) throws ElementoDuplicatoException {

        // Verifica preliminare sulla variabile docente e la relativa email
        if (docente == null || docente.getEmail() == null || docente.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("Il docente da inseire e la sua email non possono essere nulli o vuoti");
        }

        // Normalizzazione della email
        String emailNormalizzata = normalizzaEmail(docente.getEmail());

        // Verifica di presenza della chiave (email) all'interno della mappa 
        if (this.mappaDocenti.containsKey(emailNormalizzata)) {
            throw new ElementoDuplicatoException();
        }

        // Arrivati a questo punto possiamo passare all'inserimento 
        this.mappaDocenti.put(emailNormalizzata, docente);

    }

    /**
     * @brief Modifica i dati di un docente già presente in collezione.
     *
     * @param email     Indirizzo e-mail istituzionale attuale del docente da
     *                  modificare.
     * @param nuoviDati Oggetto Docente contenente i dati aggiornati.
     * @throws ElementoNonTrovatoException Se non esiste alcun docente con l'e-mail
     *                                     specificata.
     * @throws ElementoDuplicatoException  Se la nuova e-mail istituzionale
     *                                     appartiene già a un altro docente.
     */
    public void modifica(String email, Docente nuoviDati) throws ElementoNonTrovatoException, ElementoDuplicatoException {
        throw new UnsupportedOperationException();

    }

    /**
     * @brief Rimuove un docente dalla collezione tramite la sua e-mail
     *        istituzionale.
     *
     * @param email Indirizzo e-mail istituzionale del docente da eliminare.
     * @throws ElementoNonTrovatoException Se non esiste alcun docente con l'e-mail
     *                                     specificata.
     */
    public void elimina(String email) throws ElementoNonTrovatoException {
        throw new UnsupportedOperationException();

    }

    /**
     * @brief Restituisce l'elenco completo dei docenti ordinato alfabeticamente.
     *
     *        L'ordinamento viene effettuato per cognome e, a parità di cognome, per
     *        nome.
     *
     * @return Lista dei docenti ordinata per cognome e nome.
     */
    public List<Docente> getTuttiOrdinati() { // Per cognome e poi per nome
        throw new UnsupportedOperationException();

    }

    /**
     * @brief Ricerca un docente tramite il suo indirizzo e-mail istituzionale.
     *
     * @param email Indirizzo e-mail istituzionale del docente da cercare.
     * @return L'istanza di Docente corrispondente, oppure null se non viene trovato
     *         alcun docente.
     */
    public Docente cercaPerEmail(String email) { // Ritorna null se non esiste
        throw new UnsupportedOperationException();

    }

    /**
     * @brief Ricerca tutti i docenti che hanno il cognome specificato.
     *
     * @param cognome Cognome da ricercare.
     * @return Lista dei docenti con il cognome indicato, oppure una lista vuota se
     *         non viene trovata alcuna corrispondenza.
     */
    public List<Docente> cercaPerCognome(String cognome) { // Ritorna una lista se nessuno ha quel cognome
        throw new UnsupportedOperationException();

    }

    /**
     * @brief Popola la collezione interna con una lista di docenti fornita
     *        dall'esterno.
     *
     *        Utilizzato in fase di avvio per caricare in memoria i docenti
     *        letti dall'archivio persistente.
     *
     * @param docenti Lista di oggetti Docente da caricare nel gestore.
     */
    public void carica(List<Docente> docenti) {
        throw new UnsupportedOperationException();

    }
}
