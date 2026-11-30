package gruppo24.model;

import java.util.ArrayList;
import java.util.List;

import gruppo24.exception.*;

public class GestoreDocenti {

    // Attributo d'istanza, final, evitiamo che la reference alla collezione venga
    // modificata
    private final List<Docente> listaDocenti;

    // Costruttore vuoto, implicito, in cui si inizializza la collection
    public GestoreDocenti() {

        // Implementiamo un ArrayList temporanea per non avere errori dal compilatore
        this.listaDocenti = new ArrayList<>();

    };

    // Metodi di gestione della collezione di Docenti
    public void inserisci(Docente docente) throws ElementoDuplicatoException {
        throw new UnsupportedOperationException();
    };

    public void modifica(String email, Docente nuoviDati) throws ElementoNonTrovatoException, ElementoDuplicatoException {
        throw new UnsupportedOperationException();
    };

    public void elimina(String email) throws ElementoNonTrovatoException {
        throw new UnsupportedOperationException();
    };

    // Metodi di ordinamento e ricerca
    public List<Docente> getTuttiOrdinati() { // Per cognome e poi per nome
        return null;
    };

    public Docente cercaPerEmail(String email) { // Ritorna null se non esiste
        return null;

    };

    public List<Docente> cercaPerCognome(String cognome) { // Ritorna una lista se nessuno ha quel cognome
        return null;
    };

    // Metodo di caricamento nel Gestore Docenti: carica nella collection d'istanza gli oggetti della lista passata dall'esterno
    public void carica(List<Docente> docenti) {

    };
}
