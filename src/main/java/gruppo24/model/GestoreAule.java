package gruppo24.model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import gruppo24.exception.*;

/**
 * @brief Gestisce l'insieme delle aule del dipartimento.
 */
public class GestoreAule {
    private final Map<String, Aula> mappaAule;

    /**
     * @brief Crea un gestore senza aule.
     */
    public GestoreAule(){
        this.mappaAule = new LinkedHashMap<>();
    }

    /**
     * @brief Inserisce una nuova aula.
     * 
     * @param aula  l'aula da inserire  
     * @throws ElementoDuplicatoException  se esiste già un'aula con lo stesso codice
     */
    public void inserisci(Aula aula) throws ElementoDuplicatoException {
        throw new UnsupportedOperationException();
    }

    /**
     * @brief Modifica i dati di un'aula esistente
     * 
     * @param codice  il codice dell'aula da modificare
     * @param nuoviDati  l'aula con i nuovi dati
     * @throws ElementoNonTrovatoException  se non esiste un'aula con quel codice
     */
    public void modifica (String codice, Aula nuoviDati) throws ElementoNonTrovatoException {
        throw new UnsupportedOperationException();
    }

    /**
     * @brief Elimina un'aula.
     * 
     * @param codice  il codice dell'aula da eliminare
     * @throws ElementoNonTrovatoException  se non esiste un'aula con quel codice
     */
    public void elimina (String codice) throws ElementoNonTrovatoException {
        throw new UnsupportedOperationException();
    }

    /**
     * @brief Restituisce tutte le aule.
     * 
     * @return  la lista di tutte le aule
     */
    public List<Aula> getTutte(){
        throw new UnsupportedOperationException();
    }

    /**
     * @brief Cerca un'aula per codice.
     * 
     * @param codice  il codice da cercare
     * @return  l'aula trovata, oppure null se non esiste
     */
    public Aula cercaPerCodice(String codice) {
        throw new UnsupportedOperationException();
    }

    /**
     * @brief Cerca le aule per nome.
     * 
     * @param nome il nome da cercare
     * @return la lista delle aule trovate, vuota se non ce ne sono
     */
    public List<Aula> cercaPerNome(String nome) {
        throw new UnsupportedOperationException();
    }

    /**
     * @brief Cerca le aule con una capienza minima.
     * @param capienza la capienza minima richiesta
     * @return la lista delle aule con capienza maggiore o uguale, vuota se non ce ne sono
     */
    public List<Aula> cercaPerCapienzaMinima(int capienza) {
        throw new UnsupportedOperationException();
    }

    /**
     * @brief Carica le aule lette dall'archivio all'avvio.
     * 
     * @param aule la lista di aule da caricare
     */
    public void carica(List<Aula> aule) {
        throw new UnsupportedOperationException();
    }
}
