package gruppo24.model;

import java.text.Normalizer;
import java.util.ArrayList;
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
     *        L'e-mail istituzionale deve avere il formato
     *        [iniziale nome][cognome]@unisa.it, ricavato da nome e cognome
     *        in minuscolo e senza accenti, spazi o apostrofi
     *        (es. Mario Rossi -> mrossi@unisa.it). Per distinguere eventuali
     *        omonimi è ammesso un numero prima della chiocciola
     *        (es. mrossi2@unisa.it).
     *
     * @param docente Oggetto Docente da registrare nel sistema.
     * @throws ElementoDuplicatoException Se esiste già un docente registrato con la
     *                                    stessa e-mail istituzionale.
     * 
     * @throws IllegalArgumentException   Se il docente, la sua e-mail, il nome o il
     *                                    cognome sono nulli o vuoti, oppure se
     *                                    l'e-mail non rispetta il formato richiesto.
     */
    public void inserisci(Docente docente) throws ElementoDuplicatoException {

        // Verifica preliminare sulla variabile docente e la relativa email
        if (docente == null || docente.getEmail() == null || docente.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("Il docente da inserire e la sua email non possono essere nulli o vuoti");
        }

        // Nome e cognome servono per costruire l'email attesa, quindi non devono essere nulli
        if (docente.getNome() == null || docente.getCognome() == null) {
            throw new IllegalArgumentException("Nome e cognome del docente non possono essere nulli.");
        }

        // Ripuliamo nome e cognome: la forma NFD separa le lettere dai loro accenti, poi
        // [^A-Za-z] elimina in un colpo solo accenti, spazi, apostrofi e trattini.
        // Il risultato contiene solo lettere minuscole a-z (es. "D'Amico" -> "damico")
        String nomePulito = Normalizer.normalize(docente.getNome(), Normalizer.Form.NFD)
                .replaceAll("[^A-Za-z]", "").toLowerCase();

        String cognomePulito = Normalizer.normalize(docente.getCognome(), Normalizer.Form.NFD)
                .replaceAll("[^A-Za-z]", "").toLowerCase();

        // Se dopo la pulizia non resta nessuna lettera non si può costruire l'email attesa
        if (nomePulito.isEmpty() || cognomePulito.isEmpty()) {
            throw new IllegalArgumentException("Nome e cognome devono contenere almeno una lettera.");
        }

        // Costruiamo la parte iniziale dell'email attesa: [iniziale nome][cognome]
        String prefissoAtteso = nomePulito.charAt(0) + cognomePulito;

        // Espressione regolare completa: \\d* ammette un numero opzionale per gli omonimi
        // e \\. è un punto letterale (senza escape varrebbe "qualsiasi carattere").
        // Non c'è rischio di caratteri speciali nella regex perché il prefisso contiene solo a-z
        String formatoEmail = prefissoAtteso + "\\d*@unisa\\.it";

        // matches() richiede che l'intera stringa rispetti il formato, non solo una parte
        if (!normalizzaEmail(docente.getEmail()).matches(formatoEmail)) {
            throw new IllegalArgumentException(
                "L'email deve essere nel formato [iniziale nome][cognome]@unisa.it (atteso: "
                + prefissoAtteso + "@unisa.it).");
        }

        // Normalizzazione della email
        String chiave = normalizzaEmail(docente.getEmail());

        // Verifica di presenza della chiave (email) all'interno della mappa 
        if (this.mappaDocenti.containsKey(chiave)) {
            throw new ElementoDuplicatoException();
        }

        // Arrivati a questo punto possiamo passare all'inserimento 
        this.mappaDocenti.put(chiave, docente);

    }

    /**
     * @brief Modifica i dati di un docente già presente in collezione.
     *
     *        La nuova e-mail istituzionale deve avere il formato
     *        [iniziale nome][cognome]@unisa.it, ricavato dal nuovo nome e dal
     *        nuovo cognome in minuscolo e senza accenti, spazi o apostrofi
     *        (es. Mario Rossi -> mrossi@unisa.it). Per distinguere eventuali
     *        omonimi è ammesso un numero prima della chiocciola
     *        (es. mrossi2@unisa.it).
     *
     * @param email     Indirizzo e-mail istituzionale attuale del docente da
     *                  modificare.
     * 
     * @param nuoviDati Oggetto Docente contenente i dati aggiornati.
     * 
     * @throws ElementoNonTrovatoException Se non esiste alcun docente con l'e-mail
     *                                     specificata.
     * 
     * @throws ElementoDuplicatoException  Se la nuova e-mail istituzionale
     *                                     appartiene già a un altro docente.
     * 
     * @throws IllegalArgumentException    Se l'e-mail o i nuovi dati sono nulli o
     *                                     vuoti, oppure se la nuova e-mail non
     *                                     rispetta il formato richiesto.
     */
    public void modifica(String email, Docente nuoviDati) throws ElementoNonTrovatoException, ElementoDuplicatoException {

        // Verifica preliminare
        if (email == null || nuoviDati == null || nuoviDati.getEmail() == null || nuoviDati.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("L'email e i nuovi dati del docente non possono essere nulli o vuoti.");
        }

        // Nome e cognome servono per costruire l'email attesa, quindi non devono essere nulli
        if (nuoviDati.getNome() == null || nuoviDati.getCognome() == null) {
            throw new IllegalArgumentException("Nome e cognome del docente non possono essere nulli.");
        }

        // Ripuliamo nome e cognome: la forma NFD separa le lettere dai loro accenti, poi
        // [^A-Za-z] elimina in un colpo solo accenti, spazi, apostrofi e trattini.
        // Il risultato contiene solo lettere minuscole a-z (es. "D'Amico" -> "damico")
        String nomePulito = Normalizer.normalize(nuoviDati.getNome(), Normalizer.Form.NFD)
                .replaceAll("[^A-Za-z]", "").toLowerCase();

        String cognomePulito = Normalizer.normalize(nuoviDati.getCognome(), Normalizer.Form.NFD)
                .replaceAll("[^A-Za-z]", "").toLowerCase();

        // Se dopo la pulizia non resta nessuna lettera non si può costruire l'email attesa
        if (nomePulito.isEmpty() || cognomePulito.isEmpty()) {
            throw new IllegalArgumentException("Nome e cognome devono contenere almeno una lettera.");
        }

        // Costruiamo la parte iniziale dell'email attesa: [iniziale nome][cognome]
        String prefissoAtteso = nomePulito.charAt(0) + cognomePulito;

        // Espressione regolare completa: \\d* ammette un numero opzionale per gli omonimi
        // e \\. è un punto letterale (senza escape varrebbe "qualsiasi carattere").
        // Non c'è rischio di caratteri speciali nella regex perché il prefisso contiene solo a-z
        String formatoEmail = prefissoAtteso + "\\d*@unisa\\.it";

        // matches() richiede che l'intera stringa rispetti il formato, non solo una parte
        if (!normalizzaEmail(nuoviDati.getEmail()).matches(formatoEmail)) {
            throw new IllegalArgumentException(
                "L'email deve essere nel formato [iniziale nome][cognome]@unisa.it (atteso: "
                + prefissoAtteso + "@unisa.it).");
        }

        // Normalizziamo l'email e otteniamo la chiave di ricerca
        String chiave = normalizzaEmail(email);

        // Cerchiamo nella mappa se esiste un docente corrispondente da modificare
        if (!this.mappaDocenti.containsKey(chiave)) {
            throw new ElementoNonTrovatoException();
        }

        // Controllo di non duplicazione in caso di cambio e-mail
        String nuovaChiave = normalizzaEmail(nuoviDati.getEmail());
        if (!chiave.equals(nuovaChiave) && this.mappaDocenti.containsKey(nuovaChiave)) {
            throw new ElementoDuplicatoException();
        }

        // Aggiorniamo tutti i campi sull'istanza esistente (così le prenotazioni restano allineate)
        Docente docente = this.mappaDocenti.get(chiave);
        docente.setCognome(nuoviDati.getCognome());
        docente.setNome(nuoviDati.getNome());
        docente.setEmail(nuoviDati.getEmail());

        // Se la chiave normalizzata è cambiata, spostiamo il docente sotto la nuova chiave
        if (!chiave.equals(nuovaChiave)) {
            this.mappaDocenti.remove(chiave);
            this.mappaDocenti.put(nuovaChiave, docente);
        }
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

        // Verifica preliminare prima di normalizzare
        if (email == null) {
            throw new ElementoNonTrovatoException();
        }

        String chiaveDiRicerca = normalizzaEmail(email);
        if (!this.mappaDocenti.containsKey(chiaveDiRicerca)) {
            throw new ElementoNonTrovatoException();
        }

        // Rimozione dalla mappa
        this.mappaDocenti.remove(chiaveDiRicerca);

    }

    /**
     * @brief Restituisce l'elenco completo dei docenti ordinato alfabeticamente.
     *
     *        L'ordinamento viene effettuato per cognome e, a parità di cognome, per
     *        nome.
     *
     * @return Lista dei docenti ordinata per cognome e nome.
     */
    public List<Docente> getTuttiOrdinati() {

        // Creiamo e popoliamo la lista tramite il metodo values() messo a disposizione da Map
        List<Docente> listaOrdinata = new ArrayList<>(this.mappaDocenti.values());

        listaOrdinata.sort((docente1, docente2) -> {
            int confrontoCognome = docente1.getCognome().compareToIgnoreCase(docente2.getCognome());

            if (confrontoCognome == 0) {
                return docente1.getNome().compareToIgnoreCase(docente2.getNome());
            }
            return confrontoCognome;
        });

        return listaOrdinata;

    }

    /**
     * @brief Ricerca un docente tramite il suo indirizzo e-mail istituzionale.
     *
     * @param email Indirizzo e-mail istituzionale del docente da cercare.
     * @return L'istanza di Docente corrispondente, oppure null se non viene trovato
     *         alcun docente.
     */
    public Docente cercaPerEmail(String email) {

        // Verifica prelimianre 
        if (email == null || email.trim().isEmpty()) {
            return null;
        }

        // Normalizzmao la chiave e restituiamo il rispettivo doce se esiste 
        String chiave = normalizzaEmail(email);
        if (this.mappaDocenti.containsKey(chiave)) {
            return this.mappaDocenti.get(chiave);
        }

        // Altrimenti ritorniamo null
        return null;

    }

    /**
     * @brief Ricerca tutti i docenti che hanno il cognome specificato.
     *
     * @param cognome Cognome da ricercare.
     * @return Lista dei docenti con il cognome indicato, oppure una lista vuota se
     *         non viene trovata alcuna corrispondenza.
     */
    public List<Docente> cercaPerCognome(String cognome) {

        // Verifica preliminare, in caso restituiamo comunqe la lista ordinata per cognome e nome 
        if (cognome == null || cognome.trim().isEmpty()) {
            return getTuttiOrdinati();
        }

        // Scorriamo direttamente getTuttiOrdinati() così la lista finale resta già ordinato per cognome e nome
        List<Docente> listaPerCognome = new ArrayList<>();
        String cognomeNormalizzato = cognome.toLowerCase().trim();

        for (Docente d : getTuttiOrdinati()) {
            if (d.getCognome().toLowerCase().trim().contains(cognomeNormalizzato)) {
                listaPerCognome.add(d);
            }
        }

        return listaPerCognome;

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

        // Puliamo la mappa corrente per far spazio ai dati persistenti
        this.mappaDocenti.clear();

        // Se la lista di docenti non è vuota (non iniziamo con file vuoto) aggiungiamo tutti i docenti alla Map
        if (docenti != null) {
            for (Docente d : docenti) {
                if (d != null && d.getEmail() != null && !d.getEmail().trim().isEmpty()) {
                    this.mappaDocenti.put(normalizzaEmail(d.getEmail()), d);
                }
            }
        }

    }
}
